package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Elias's spells while he still draws circles for them: stages 1, 3 and 4. The same ones come back every time, only worse. An attack
 * here only starts its moves. Everything in it happens on his Brain's clock, in the seconds its animation was made with, so a second
 * one can go on at the same time.
 */
final class EliasMagic {
	private static final Beasts.Touch NOTHING = (brain, player) -> {
	}, FLAT = (brain, player) -> Status.put(player, Status.STUN, 14, 1, 0, null);

	private final Elias fight;

	EliasMagic(Elias fight) {
		this.fight = fight;
	}

	// ---- What he can do when ----

	Attack[] first() {
		return new Attack[] {lance(1).weight(1.3), gravitic(1).weight(1.2), runes(1), spatial(1).every(420).weight(0.7), discharge(1), ward(1).every(420).weight(0.8)};
	}

	Attack[] second() {
		return new Attack[] {lance(3), gravitic(3), runes(3), spatial(3).every(440).weight(0.6), discharge(3), ward(3).every(520).weight(0.6), scripture(3).every(200).weight(1.2), unmaking(3).every(240).weight(1.2),
				reflection().every(180).weight(1.2), blink().every(130).weight(1.4), read().every(420), sees().every(700), struggles().every(1200).weight(1.5)};
	}

	Attack[] third() {
		return new Attack[] {lance(4).weight(1.2), gravitic(4).weight(1.2), runes(4), discharge(4), scripture(4).every(200).weight(1.2), unmaking(4).every(300), blink().every(120)};
	}

	/** Nothing dangerous is coming from him while he does one of these, so something else can. */
	boolean isPlain(String doing) {
		return doing.isEmpty() || doing.equals("ward") || doing.equals("spatial");
	}

	private static final Set<String> ALONE = Set.of("discharge", "read", "sees", "struggle", "pain", "oblivion", "silence", "blink", "unbound", "ward");

	private int nextSide, near;

	void clear() {
		warding = false;
		books.forEach(Book::closes);
		books.clear();
		near = 0;
		reading = false;
		nextSide = 0;
	}

	String hint() {
		return switch (fight.brain().doing()) {
			case "scripture" -> books.isEmpty() ? "" : "Hit the book to close it";
			case "read" -> "Hurt him before he finishes the page";
			default -> "";
		};
	}

	/** Every tick he's fought. */
	void tick() {
		Brain brain = fight.brain();
		boolean close = fight.players().stream().anyMatch(player -> player.distanceTo(brain.mob) < 7);
		near = close ? near + 1 : Math.max(0, near - 3);
		String doing = brain.doing();
		int stage = fight.stage();
		if (stage == 5 || doing.isEmpty() || ALONE.contains(doing)) {
			return;
		}
		if (nextSide == 0) {
			nextSide = fight.ticks + 80;
		}
		if (fight.ticks < nextSide) {
			return;
		}
		nextSide = fight.ticks + (stage == 1 ? 300 : stage == 3 ? 170 : 110);
		if (stage == 4) { // always two of them
			if (doing.equals("gravitic")) {
				chain(brain, 4);
			} else if (doing.equals("runes")) {
				waves(brain, 4, 6);
			} else if (fight.random() < 0.5) {
				waves(brain, 4, 8);
			} else {
				chain(brain, 4);
				chain(brain, 4);
			}
		} else if (doing.equals("gravitic")) {
			fight.players().stream().findAny().ifPresent(player -> pillar(brain, player.position(), stage));
		} else {
			waves(brain, stage, stage == 1 ? 3 : 5);
		}
	}

	// ---- Pieces ----

	/** seconds is how long the whole move takes, resting included. */
	Attack cast(String name, double seconds, Consumer<Brain> action) {
		return new Attack(name, Elias.ticks(seconds), 1, 4).clip(name, 0).range(0, 90).onWarn(brain -> {
			action.accept(brain);
			if (fight.inspired) {
				Foe.later(Elias.ticks(seconds), () -> fight.inspired = false);
			}
		});
	}

	private static double[] direction(double angle) {
		return new double[] {Math.cos(angle), Math.sin(angle)};
	}

	/** Which way he looks, as an angle where 0 is +x and a quarter turn is +z. */
	static double ahead(Brain brain) {
		return Math.toRadians(brain.yaw + 90);
	}

	static float yawOf(double angle) {
		return (float) Math.toDegrees(angle) - 90;
	}

	static void after(Brain brain, double seconds, Runnable action) {
		brain.after(Math.max(1, Elias.ticks(seconds)), action);
	}

	/** One line that burns: first only a thin one, then all of it. Whatever is solid stops it. */
	private void beam(Brain brain, Vec3 from, double angle, double shown, double when, double wide, int stage, float damage, double push) {
		after(brain, shown, () -> {
			double[] way = direction(angle);
			Vec3 end = from.add(way[0] * 34, 0, way[1] * 34);
			HitResult wall = fight.level.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, brain.mob));
			Vec3 to = wall.getType() == HitResult.Type.MISS ? end : wall.getLocation();
			double left = when - shown;
			Area area = Area.lane(from.x, from.z, yawOf(angle), wide * 1.7, from.distanceTo(to));
			brain.mark(area, Elias.ticks(left), Net.HARM);
			Rite.send(fight.level, Rite.BEAM, null, from, left + 0.7, from.x, from.y, from.z, to.x, to.y, to.z, wide, left, stage);
			after(brain, left, () -> {
				fight.strike(brain, area, damage, new Vec3(way[0], 0, way[1]).scale(push).add(0, push > 0 ? 0.3 : 0, 0), NOTHING);
				fight.sound(from, SoundEvents.WARDEN_SONIC_BOOM, 0.5, 1.7);
			});
		});
	}

	// ---- Rift Lance ----

	private Attack lance(int stage) {
		return cast("rift", 5.4, brain -> {
			Vec3 from = brain.mob.position().add(0, 1.5, 0);
			double ahead = ahead(brain);
			Rite.circle(new Vec3(0, 1.6, 0.9), 1.9, stage).stand(0).follow(brain.mob).open(0.2, 1).fill(0, 0.1, 1.5).spin(1.2).shatter(3.7, 0.7).send(fight.level);
			brain.sound(SoundEvents.BEACON_POWER_SELECT, 1.6F, 0.6F);
			if (stage == 1) {
				for (int i = 0; i < 9; i++) {
					double a = ahead + (i % 2 > 0 ? -1 : 1) * Math.ceil(i / 2.0) * 0.29 + (i % 2 > 0 ? 0.02 : 0);
					beam(brain, from, a, 0.6 + i * 0.1, 1.6 + i * 0.2, 0.5, stage, 15, 0);
				}
			} else if (stage == 3) { // two fans that turn against each other
				for (int i = 0; i < 14; i++) {
					double a = ahead + (i % 2 > 0 ? -1 : 1) * (-0.95 + i / 2 * 0.32);
					beam(brain, from, a, 0.5 + i / 2 * 0.2, 1.6 + i / 2 * 0.27, 0.55, stage, 16, 0);
				}
			} else {
				for (int i = 0; i < 16; i++) {
					beam(brain, from, ahead + i * 7 * Math.PI / 8, 0.4 + i * 0.09, 1.5 + i * 0.13, 0.85, stage, 18, 1.1);
				}
			}
		});
	}

	// ---- Gravitic Collapse ----

	private Attack gravitic(int stage) {
		return cast("gravitic", 5.4, brain -> {
			brain.sound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.8F, 0.5F);
			waves(brain, stage, 11);
		});
	}

	/** Circles in three waves. In every wave one or two are for somebody, and the rest are for where they'd like to go. */
	private void waves(Brain brain, int stage, int many) {
		double wide = stage == 4 ? 4.2 : 3.3;
		int waves = Math.min(3, (many + 2) / 3);
		for (int wave = 0; wave < waves; wave++) {
			int count = many / waves + (wave < many % waves ? 1 : 0);
			after(brain, 0.4 + wave * 0.75, () -> {
				List<ServerPlayer> some = fight.some(2);
				List<Vec3> taken = new ArrayList<>();
				for (int i = 0; i < count; i++) {
					Vec3 middle = some.isEmpty() ? brain.mob.position() : some.get(i % some.size()).position(), at = middle;
					for (int tries = 0; i >= some.size() && tries < 12; tries++) {
						double turn = fight.random() * Math.PI * 2, far = 3.5 + fight.random() * 9;
						at = middle.add(Math.cos(turn) * far, 0, Math.sin(turn) * far);
						Vec3 spot = at;
						if (taken.stream().allMatch(other -> other.distanceTo(spot) > wide * 1.3)) {
							break;
						}
					}
					at = fight.keep(at);
					taken.add(at);
					crush(brain, at, wide, stage);
				}
			});
		}
	}

	private void crush(Brain brain, Vec3 at, double wide, int stage) {
		double when = 1.4, turn = fight.random() * Math.PI * 2;
		// In stage 3 they slide into place. The mark is where they'll be.
		Vec3 slides = stage == 3 ? new Vec3(Math.cos(turn), 0, Math.sin(turn)).scale(1.7) : Vec3.ZERO, from = at.subtract(slides.scale(when));
		Area area = Area.circle(at.x, at.z, wide);
		brain.mark(area, Elias.ticks(when), Net.HARM);
		Rite.circle(from, wide, stage).open(0, 0.5).fill(0.15, 0.5, when).drift(slides, 0).shatter(when + 0.15, 0.5).send(fight.level);
		Rite.send(fight.level, Rite.CRUSH, null, at, when + 0.9, from.x, from.y, from.z, wide, when, stage, slides.x, slides.z);
		after(brain, when, () -> {
			fight.strike(brain, area, stage == 4 ? 22 : 19, Vec3.ZERO, stage == 4 ? FLAT : NOTHING);
			fight.sound(at, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.6);
		});
	}

	// ---- Forbidden Runes ----

	private Attack runes(int stage) {
		return cast("runes", 6.6, brain -> {
			brain.sound(SoundEvents.ENCHANTMENT_TABLE_USE, 1.8F, 0.6F);
			if (stage == 1) {
				for (int i = 0; i < 3 + fight.players().size() / 2; i++) {
					int number = i;
					after(brain, 0.3 + i * 0.5, () -> someone(number).ifPresent(at -> pillar(brain, at, stage)));
				}
			} else {
				chain(brain, stage);
				after(brain, 1.2, () -> chain(brain, stage));
			}
			double turn = fight.random() * Math.PI;
			after(brain, 2.6, () -> someone(0).ifPresent(at -> across(brain, at, turn, stage)));
			after(brain, stage == 1 ? 3.2 : 2.6, () -> someone(1).ifPresent(at -> across(brain, at, turn + Math.PI / 2 + (stage == 1 ? 0 : 0.3), stage)));
			after(brain, 4.4, () -> someone(0).ifPresent(at -> {
				float yaw = (float) (Math.round(fight.random() * 4) * 90);
				if (stage < 4) {
					corridor(brain, at, yaw, stage);
					return;
				}
				Vec3 side = Elias.way(yaw + 90).scale(fight.random() < 0.5 ? 1 : -1); // it walks, so you walk
				for (int i = 0; i < 3; i++) {
					Vec3 there = at.add(side.scale(i * 2.6));
					after(brain, 0.01 + i * 0.75, () -> corridor(brain, there, yaw, stage));
				}
			}));
		});
	}

	/** Where one of them is, or a few steps next to them once everyone has had one. */
	private java.util.Optional<Vec3> someone(int number) {
		List<ServerPlayer> all = fight.players();
		if (all.isEmpty()) {
			return java.util.Optional.empty();
		}
		Vec3 at = all.get((number + fight.ticks / 7) % all.size()).position();
		return java.util.Optional.of(number < all.size() ? at : fight.keep(at.add(fight.random() * 9 - 4.5, 0, fight.random() * 9 - 4.5)));
	}

	private void pillar(Brain brain, Vec3 near, int stage) {
		Vec3 at = fight.floor(near);
		double when = 1.2, wide = stage == 4 ? 2.8 : 2.3;
		Area area = Area.circle(at.x, at.z, wide);
		brain.mark(area, Elias.ticks(when), Net.HARM);
		Rite.circle(at, wide, stage).open(0, 0.4).fill(0.2, 0.6, when).shatter(when + 0.6, 0.5).send(fight.level);
		Rite.send(fight.level, Rite.PILLAR, null, at, when + 0.95, at.x, at.y, at.z, wide, when, stage);
		after(brain, when, () -> {
			fight.strike(brain, area, 17, new Vec3(0, 0.6, 0), NOTHING);
			fight.sound(at, SoundEvents.BEACON_ACTIVATE, 1.2, 1.8);
		});
	}

	/** One after the other, from him to somebody and past them. */
	private void chain(Brain brain, int stage) {
		someone(0).ifPresent(at -> {
			Vec3 from = brain.mob.position(), way = at.subtract(from).multiply(1, 0, 1);
			double far = way.length();
			for (int i = 0; i < 6; i++) {
				Vec3 spot = from.add(way.normalize().scale(far - 8 + i * 4));
				if (fight.keep(spot).multiply(1, 0, 1).distanceTo(spot.multiply(1, 0, 1)) < 1) {
					after(brain, 0.05 + i * 0.22, () -> pillar(brain, spot, stage));
				}
			}
		});
	}

	/** A line through somewhere, from one end of the place to the other. */
	private void across(Brain brain, Vec3 through, double angle, int stage) {
		double[] way = direction(angle);
		double when = 1.2;
		Vec3 from = through.add(way[0] * -22, 1.2 - through.y + Library.now().middle.y, way[1] * -22), to = from.add(way[0] * 44, 0, way[1] * 44);
		Area area = Area.lane(from.x, from.z, yawOf(angle), 1.8, 44);
		Net.mark(fight.level, area, Library.now().middle.y, Elias.ticks(when), Net.HARM, true);
		Rite.circle(through.add(way[0] * -15, 1.6, way[1] * -15), 1.6, stage).stand(yawOf(angle)).open(0, 0.4).shatter(when + 0.6, 0.4).send(fight.level);
		Rite.send(fight.level, Rite.BEAM, null, through, when + 0.7, from.x, from.y, from.z, to.x, to.y, to.z, 0.9, when, stage);
		after(brain, when, () -> {
			fight.strike(brain, area, 17, Vec3.ZERO, NOTHING);
			fight.sound(through, SoundEvents.WARDEN_SONIC_BOOM, 0.6, 1.5);
		});
	}

	/** Everything goes off except a way through it. */
	private void corridor(Brain brain, Vec3 through, float yaw, int stage) {
		Vec3 way = Elias.way(yaw), side = Elias.way(yaw + 90);
		double when = 1, wide = 13, off = 3.4 + wide / 2;
		for (int one = -1; one <= 1; one += 2) {
			Vec3 middle = fight.floor(through.add(side.scale(off * one))), from = middle.subtract(way.scale(16));
			Area area = Area.lane(from.x, from.z, yaw, wide, 32);
			Net.mark(fight.level, area, Library.now().middle.y, Elias.ticks(when), Net.HARM, true);
			Rite.send(fight.level, Rite.CORRIDOR, null, through, when + 0.9, middle.x, Library.now().middle.y, middle.z, wide, 32, yaw, when, stage, 0, 0);
			after(brain, when, () -> fight.strike(brain, area, 19, new Vec3(0, 0.5, 0), NOTHING));
		}
		after(brain, when, () -> fight.sound(through, SoundEvents.TRIDENT_THUNDER.value(), 0.8, 0.7));
	}

	// ---- Spatial Distortion ----

	/** It doesn't hurt. It only makes everything else harder. */
	private Attack spatial(int stage) {
		return cast("spatial", 2.2, brain -> {
			ServerPlayer target = brain.target();
			brain.sound(SoundEvents.PORTAL_TRIGGER, 0.7F, 1.6F);
			Rite.send(fight.level, Rite.ARCS, brain.mob, brain.mob.position(), 1.4, 0, 1.6, 1.2, 3, 9, Rite.SKY, 0.05);
			after(brain, 0.8, () -> {
				for (ServerPlayer player : fight.players()) {
					if ((stage > 1 || player == target) && player.distanceTo(brain.mob) < 26 && !Hero.of(player).isSafe()) {
						Status.put(player, Status.WARPED, 120, 1, 0, null);
						Rite.send(fight.level, Rite.ARCS, player, player.position(), 0.7, 0, 1, 0, 1.6, 7, Rite.SKY, 0.04);
					}
				}
			});
		}).when(brain -> fight.players().stream().noneMatch(player -> Status.has(player, Status.WARPED)));
	}

	// ---- Arcane Discharge ----

	private Attack discharge(int stage) {
		return cast("discharge", 3.6, brain -> {
			near = 0;
			Vec3 at = brain.mob.position();
			Rite.circle(at, 12, stage).open(0.1, 0.4).fill(0.1, 0.5, 1.1).spin(2).grow(11, 0, 1.1).shatter(1.1, 0.6).send(fight.level);
			Rite.send(fight.level, Rite.DISCHARGE, null, at, 2.3, at.x, at.y, at.z, 12, 1.1, stage);
			Area area = Area.circle(at.x, at.z, 12);
			brain.mark(area, 22, Net.HARM);
			brain.sound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 2, 1.4F);
			after(brain, 1.1, () -> {
				fight.blast(brain, area, 26, 1.5);
				brain.sound(SoundEvents.GENERIC_EXPLODE.value(), 2, 0.7F);
				if (stage != 4) {
					return;
				}
				Area wider = Area.ring(at.x, at.z, 12, 19); // running just far enough isn't enough any more
				brain.mark(wider, 10, Net.HARM);
				Rite.send(fight.level, Rite.DISCHARGE, null, at, 1.7, at.x, at.y, at.z, 19, 0.5, stage);
				after(brain, 0.5, () -> {
					fight.blast(brain, wider, 19, 1.2);
					brain.sound(SoundEvents.GENERIC_EXPLODE.value(), 2, 0.9F);
				});
			});
		}).weight(60).when(brain -> near >= 60);
	}

	// ---- Unstable Ward ----

	private boolean warding;
	private final boolean[] plates = new boolean[4];
	private int taken;

	private static double plate(int which) {
		return (which - 1.5) * 0.95;
	}

	/** Four plates in front of him that go out by turns. */
	private Attack ward(int stage) {
		return cast("ward", 7, brain -> {
			taken = 0;
			brain.sound(SoundEvents.BEACON_POWER_SELECT, 1.6F, 0.8F);
			for (int beat = 0; beat < 5; beat++) {
				after(brain, 0.6 + beat * 0.9, () -> {
					warding = true;
					for (int i = 0; i < plates.length; i++) {
						plates[i] = fight.random() > 0.24;
						if (plates[i]) {
							double a = plate(i);
							Rite.circle(new Vec3(Math.sin(a) * 2.3, 1.6, Math.cos(a) * 2.3), 1.35, stage).stand(-Math.toDegrees(a)).follow(brain.mob).open(0, 0.2).fill(0.2, 0.34, 0.3).spin(0.8).last(1).send(fight.level);
						}
					}
					brain.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1, 0.8F);
				});
			}
			after(brain, 5.1, () -> breaks(brain, false));
		}).when(brain -> fight.ticks - lastHurt < 60);
	}

	private void breaks(Brain brain, boolean early) {
		if (!warding) {
			return;
		}
		warding = false;
		Vec3 at = brain.mob.position().add(0, 1.6, 0);
		Rite.burst(fight.level, at.add(brain.ahead().scale(1.8)), 0, 80, 7, 0.8, 0.2, fight.stage() == 1 ? Rite.SKY : Rite.FADED, false, 0, 0, 1.5, 1);
		brain.sound(SoundEvents.GLASS_BREAK, 2, 0.7F);
		if (!early) {
			return;
		}
		brain.forget();
		((Beast) brain.mob).play("stagger");
		brain.breathe(44);
		if (fight.stage() == 3) { // pieces of it
			for (int i = 0; i < 7; i++) {
				Bolt.from(brain.mob).at(at).speed(0.7).size(0.3).range(14).color(0xAAA5A8).look(Items.AMETHYST_SHARD, Net.Prop.TUMBLE, 1.2).quiet().onHit((player, far) -> brain.hurt((ServerPlayer) player, 8, Vec3.ZERO))
						.fire(Elias.way(brain.yaw + (i - 3) * 18));
			}
		}
	}

	float soften(Hero hero, Hit hit) {
		if (!warding) {
			return 1;
		}
		Brain brain = fight.brain();
		double turned = Math.toRadians(brain.yaw - Elias.yaw(brain.mob.position(), hero.player.position()));
		turned = Math.atan2(Math.sin(turned), Math.cos(turned));
		for (int i = 0; i < plates.length; i++) {
			if (!plates[i] || Math.abs(turned - plate(i)) > 0.5) {
				continue;
			}
			Vec3 out = hero.player.position().subtract(brain.mob.position()).multiply(1, 0, 1).normalize(), rim = brain.mob.position().add(out.scale(2.3)).add(0, 1.6, 0);
			Rite.burst(fight.level, rim, 0, 16, 5, 0.5, 0.14, Rite.SKY, false, 0, 0, 0, 0);
			fight.sound(rim, SoundEvents.SHIELD_BLOCK.value(), 0.8, 1.6);
			if (hit.kind == Formulas.Kind.PROJECTILE) {
				Bolt.from(brain.mob).at(rim).speed(0.55).size(0.15).range(6).gravity(0.05).look(Items.ARROW, Net.Prop.TUMBLE, 1).quiet().only(anyone -> false).fire(out.add((fight.random() - 0.5) * 2, 0.7, 0));
			}
			if (++taken >= 12) {
				Foe.later(1, () -> breaks(brain, true));
			}
			return 0.3F;
		}
		return 1;
	}

	// ---- Scripture of Ruin ----

	private final List<Book> books = new ArrayList<>();

	private final class Book {
		private final Beast body;
		private int hits, last;
		private boolean closed;

		private Book(Vec3 at) {
			body = ((Beast) Dungeon.spawn(fight.level, Beast.TYPE, at, ItemStack.EMPTY)).become("open_book");
			Foe.strip(body);
			body.setCustomName(Component.literal("Scripture"));
			body.setNoAi(true);
			body.setNoGravity(true);
			Dungeon.set(body, Attributes.MAX_HEALTH, 100000);
			Dungeon.set(body, Attributes.KNOCKBACK_RESISTANCE, 1);
			body.setHealth(body.getMaxHealth());
		}

		private void closes() {
			if (!closed) {
				closed = true;
				Rite.burst(fight.level, body.position().add(0, 0.4, 0), 0, 40, 4, 1.2, 0.2, Rite.WOOD, false, 0.3, 6, 0.5, 0.2);
				fight.sound(body.position(), SoundEvents.BOOK_PUT, 2, 0.6);
				body.discard();
			}
		}
	}

	/** Someone hit something that isn't him. */
	void landed(Mob mob) {
		for (Book book : List.copyOf(books)) {
			if (book.body != mob) {
				continue;
			}
			mob.setHealth(mob.getMaxHealth());
			if (fight.ticks - book.last >= 3) {
				book.last = fight.ticks;
				book.hits++;
				fight.bits(mob.position().add(0, 0.6, 0), Blocks.BOOKSHELF, 8, 0.4, 0.1);
			}
			if (book.hits >= 8) {
				book.closes();
				books.remove(book);
				if (books.isEmpty() && fight.brain().doing().equals("scripture")) {
					fight.brain().forget();
					fight.beast().play("stagger");
					fight.brain().breathe(44);
				}
			}
		}
	}

	private Attack scripture(int stage) {
		int many = stage == 4 ? 2 : 1;
		return cast("scripture", 6.2, brain -> {
			books.forEach(Book::closes);
			books.clear();
			brain.sound(SoundEvents.BOOK_PAGE_TURN, 2, 0.5F);
			double ahead = ahead(brain);
			for (int number = 0; number < many; number++) {
				double[] way = direction(ahead + (many == 1 ? 0 : number == 0 ? -1.2 : 1.2));
				Vec3 at = brain.mob.position().add(way[0] * 1.9, 1.4, way[1] * 1.9);
				int turns = number == 0 ? 1 : -1;
				after(brain, 0.3, () -> {
					Book book = new Book(at);
					books.add(book);
					for (int tick = 0; tick < 100; tick++) {
						int now = tick;
						brain.after(1 + tick, () -> {
							Elias.turn(book.body, brain.yaw + turns * now * 4);
							if (now % 5 == 0 && !book.closed) {
								fight.sound(at, SoundEvents.BOOK_PAGE_TURN, 0.8, 1.6);
							}
						});
					}
					for (int i = 0; i < 14; i++) {
						int letter = i;
						after(brain, 0.9 + i * 0.22, () -> {
							if (!book.closed) {
								throwLetter(brain, at, ahead - turns * letter * 0.76, letter, stage);
							}
						});
					}
					after(brain, 4.9, () -> {
						book.closes();
						books.remove(book);
					});
				});
			}
		});
	}

	private void throwLetter(Brain brain, Vec3 book, double angle, int number, int stage) {
		double far = 4.5 + fight.random() * 9;
		Vec3 at = fight.keep(brain.mob.position().add(Math.cos(angle) * far, 0, Math.sin(angle) * far));
		if (number % 4 == 3 && !fight.players().isEmpty()) {
			at = fight.floor(fight.some(1).getFirst().position());
		}
		Vec3 to = at;
		double lands = 0.55, when = 0.8, wide = stage == 4 ? 2.4 : 2.1;
		Rite.send(fight.level, Rite.LETTER, null, to, lands, book.x, book.y + 0.5, book.z, to.x, to.y + 0.1, to.z, lands);
		after(brain, lands, () -> {
			Area area = Area.circle(to.x, to.z, wide);
			brain.mark(area, Elias.ticks(when), Net.HARM);
			Rite.circle(to, wide, stage).open(0, 0.25).fill(0.2, 0.6, when).shatter(when, 0.5).send(fight.level);
			after(brain, when, () -> {
				fight.strike(brain, area, 14, new Vec3(0, 0.35, 0), NOTHING);
				Rite.burst(fight.level, to.add(0, 0.4, 0), 0, 30, 6, 0.6, 0.24, stage == 4 ? Rite.CRIMSON : Rite.FADED, false, 1, 4, 0, 0);
				fight.sound(to, SoundEvents.FIREWORK_ROCKET_BLAST, 1, 0.6);
			});
		});
	}

	// ---- Unmaking ----

	/** Three things next to each other come apart, hang there, and go across the room. They don't come back. */
	private Attack unmaking(int stage) {
		return cast("unmaking", 5.2, brain -> {
			List<double[]> from = new ArrayList<>(); // x, z, and which way
			List<Elias.Piece> shelves = stage == 4 ? List.of() : fight.shelves();
			ServerPlayer target = brain.target();
			double tz = target == null ? 0 : target.getZ(), side;
			if (stage == 4) {
				side = fight.random() < 0.5 ? -1 : 1;
				for (int i = -1; i <= 1; i++) {
					from.add(new double[] {side * 27, tz + i * 7.5});
				}
			} else {
				if (shelves.isEmpty()) {
					side = fight.random() < 0.5 ? -1 : 1;
					for (int i = -1; i <= 1; i++) {
						from.add(new double[] {side * 26.5, tz + i * 7});
					}
				} else {
					side = Math.signum(shelves.get((int) (fight.random() * shelves.size())).x);
					shelves.stream().filter(piece -> Math.signum(piece.x) == side).sorted(Comparator.comparingDouble(piece -> Math.abs(piece.z - tz))).limit(3).forEach(piece -> {
						from.add(new double[] {piece.x, piece.z});
						after(brain, 0.5, piece::unmake);
					});
				}
			}
			float yaw = side < 0 ? -90 : 90;
			Vec3 way = Elias.way(yaw);
			brain.sound(SoundEvents.WARDEN_SONIC_CHARGE, 2, 0.6F);
			for (double[] one : from) {
				Vec3 at = fight.at(one[0], 0, one[1]);
				double when = 2.6;
				after(brain, 0.4, () -> Rite.send(fight.level, Rite.UNMAKE, null, fight.main().position(), when + 1.8, at.x, at.y, at.z, 7.5, 5, yaw, 52, when, stage == 4 ? 1 : 0));
				Area[] parts = {Area.lane(at.x, at.z, yaw, 4.8, 26), Area.lane(at.x + way.x * 26, at.z, yaw, 4.8, 28)};
				after(brain, 1.2, () -> Net.mark(fight.level, Area.lane(at.x, at.z, yaw, 4.8, 54), at.y, 36, Net.HARM, true));
				for (int i = 0; i < parts.length; i++) {
					Area part = parts[i];
					after(brain, 3 + i * 0.3, () -> {
						for (ServerPlayer player : brain.inside(part)) {
							if (!sheltered(at, player)) {
								fight.harm(brain, player, 22, way.scale(1.1).add(0, 0.3, 0));
							}
						}
					});
				}
				after(brain, 3, () -> fight.sound(at.add(way.scale(14)), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 2, 0.6));
			}
		});
	}

	/** Behind something that's still whole. */
	private boolean sheltered(Vec3 from, ServerPlayer player) {
		Vec3 body = player.position().add(0, 1, 0), start = new Vec3(from.x + Math.signum(body.x - from.x) * 3.2, body.y, body.z);
		return fight.level.clip(new ClipContext(start, body, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() != HitResult.Type.MISS;
	}

	// ---- Dark Reflection ----

	/** Three of him fly at where people stood when it began, and come back the same way. */
	private Attack reflection() {
		return cast("reflection", 6.2, brain -> {
			Vec3 from = fight.floor(brain.mob.position());
			List<ServerPlayer> some = fight.some(3);
			double[] yaws = new double[3];
			for (int i = 0; i < 3; i++) {
				yaws[i] = some.isEmpty() ? brain.yaw + i * 40 : Elias.yaw(from, some.get(i % some.size()).position()) + (i < some.size() ? 0 : (i % 2 == 0 ? 24 : -24));
			}
			double begins = 1.1, takes = 1.25, back = 2.8, home = 0.55, far = 25;
			brain.sound(SoundEvents.WARDEN_SONIC_CHARGE, 2, 0.8F);
			after(brain, begins, () -> Rite.send(fight.level, Rite.REFLECTION, null, from, back + home + 0.1, from.x, from.y + 1.1, from.z, far, takes, back, yaws[0], yaws[1], yaws[2]));
			for (int i = 0; i < 3; i++) {
				Vec3 way = Elias.way(yaws[i]);
				Area lane = Area.lane(from.x, from.z, (float) yaws[i], 5, far + 1);
				double start = begins + i * 0.6;
				after(brain, start - 0.9, () -> brain.mark(lane, 18, Net.HARM));
				after(brain, begins + back - 0.8, () -> brain.mark(lane, 16, Net.HARM));
				after(brain, start, () -> fight.sound(from, SoundEvents.PHANTOM_SWOOP, 2, 0.5));
				flies(brain, from, way, start, takes, far, false);
				flies(brain, from, way, begins + back, home, far, true);
			}
		});
	}

	private void flies(Brain brain, Vec3 from, Vec3 way, double start, double takes, double far, boolean back) {
		Set<ServerPlayer> done = new HashSet<>();
		int all = Elias.ticks(takes);
		for (int tick = 0; tick <= all; tick++) {
			double part = Elias.ease(tick / (double) all), along = far * (back ? 1 - part : part);
			Vec3 at = from.add(way.scale(along));
			brain.after(Elias.ticks(start) + tick, () -> {
				for (ServerPlayer player : brain.inside(Area.circle(at.x, at.z, 2.5))) {
					if (done.add(player)) {
						fight.harm(brain, player, back ? 14 : 21, way.scale(back ? -0.5 : 0.8).add(0, 0.3, 0));
					}
				}
			});
		}
	}

	// ---- What he does besides ----

	private float hurt;
	private int lastHurt = -200;
	private boolean reading;

	/** Someone hurt him. */
	void hurt(float damage) {
		lastHurt = fight.ticks;
		if (!reading) {
			return;
		}
		hurt += damage;
		if (hurt > fight.main().getMaxHealth() * 0.02F) {
			reading = false;
			Foe.later(1, () -> {
				Brain brain = fight.brain();
				if (brain != null && brain.doing().equals("read")) {
					brain.forget();
					fight.beast().play("stagger");
					brain.breathe(40);
					fight.sound(fight.main().position(), SoundEvents.BOOK_PUT, 2, 0.5);
				}
			});
		}
	}

	/** Falls apart here, and together again somewhere else: next to his books, or behind you. */
	private Attack blink() {
		return new Attack("blink", 8, 12, 2).clip("vanish", 0).range(0, 90).onWarn(brain -> brain.sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.6F, 0.6F)).onStrike(brain -> {
			ServerPlayer target = brain.target();
			moves(brain, fight.around(target == null ? fight.at(0, 0, 0) : target.position(), 7, 15));
		});
	}

	void moves(Brain brain, Vec3 to) {
		Mob him = brain.mob;
		Rite.burst(fight.level, him.position().add(0, 1.2, 0), 0, 40, 3, 0.8, 0.2, Rite.DARK, false, 0.4, 0, 0.6, 1.4);
		him.teleportTo(to.x, to.y, to.z);
		him.setDeltaMovement(Vec3.ZERO);
		brain.face();
		((Beast) him).play("appear");
		brain.sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.6F, 0.8F);
	}

	/** He looks something up. If nobody stops him, he has understood it. */
	private Attack read() {
		return cast("read", 2.4, brain -> {
			hurt = 0;
			reading = true;
			Actor book = fight.prop("held_book", brain.mob.position().add(brain.ahead().scale(0.7)), brain.yaw, "pages");
			brain.sound(SoundEvents.BOOK_PAGE_TURN, 2, 1.6F);
			Rite.motes(fight.level, brain.mob, new Vec3(0, 1.4, 0.7), 2.2, 0.6, 1.2, 24, 0.1, Rite.FADED);
			Foe.later(46, () -> fight.gone(book));
			after(brain, 2.2, () -> {
				if (reading) {
					reading = false;
					fight.inspired = true;
					brain.sound(SoundEvents.ENCHANTMENT_TABLE_USE, 2, 0.5F);
				}
			});
		});
	}

	/** She's there, or he thinks so. For a moment nothing else is. */
	private Attack sees() {
		return cast("sees", 5, brain -> {
			Vec3 at = fight.around(brain.mob.position().add(brain.ahead().scale(6)), 0, 3);
			brain.yaw = Elias.yaw(brain.mob.position(), at);
			Elias.turn(brain.mob, brain.yaw);
			Actor her = fight.prop("elizabeth", at, Elias.yaw(at, brain.mob.position()), "haunt");
			fight.sound(at, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6, 0.6);
			Foe.later(140, () -> fight.gone(her));
		});
	}

	/** It's too much for one head. */
	private Attack struggles() {
		return cast("struggle", 5, brain -> {
			fight.speak("Get out of my head...", "I KNOW, I KNOW!");
			brain.sound(SoundEvents.WARDEN_HEARTBEAT, 2, 0.8F);
			Rite.send(fight.level, Rite.TENDRILS, brain.mob, brain.mob.position(), 4.4, 0, 1.7, 0, 2.2);
		});
	}
}
