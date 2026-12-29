package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.IntConsumer;

import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Floor 8. She was young for a very long time, on other people's lives. First those have to go, then she's fought while she ages, and
 * at a third of her health somebody has to make her look at herself. Places in here are on the ballroom's plan, see Ballroom.
 * In a scene, Actors play her part and the body is hidden.
 */
final class Aurelia extends BeastFights.Fight {
	enum Part {
		/** She can't be hurt while four people under the ceiling keep her young. */
		YOUTH,
		/** The scene where she comes down. */
		FALL,
		/** Down to 66%. */
		YOUNG,
		/** The scene where she looks at her hands. */
		AGE,
		/** Down to 33%. */
		AGING,
		/** Her one safe Desperate Rejuvenation, which goes wrong. */
		YEARS,
		/** Can't be hurt until every mirror is bare. */
		CLOTHS,
		/** The scene in front of the great one. */
		MIRROR,
		/** It comes flying. */
		THROW,
		/** Down to nothing. */
		LAST,
		END
	}

	private static final Vec3 STAGE = Ballroom.at(0, 4, -25);
	private static final double[] FLOORS = {0, 0.66, 0.33};
	private static final int[] COLORS = {0x9A6BEA, 0xC0509A, 0xA9C274};
	private static final int GOLD = 0xF2C95A;
	private static final float SIZE = 1.45F;
	/** What a hit has to do, at level 1, to count as a heavy one. Two of those never land within a second. */
	private static final float HEAVY = 22;
	private static final Beasts.Touch NOTHING = (brain, player) -> {
	};

	private Part part = Part.YOUTH;
	private int since, age;
	private boolean over;

	@Override
	protected void start() {
		Beast her = beast("aurelia_1", 1, 0.24);
		her.teleportTo(STAGE.x, STAGE.y, STAGE.z);
		her.stand("calm");
		Brain.of(her).seal(true).only(1, bolts(), curse().every(150), servants().every(300), curtain().every(260), gaze().every(170)).pause(36);
		ballroom = scenery("ballroom", 0, 0, 0, 0, "idle");
		scenery("ballroom_clock", 0, 0, 0, 0, "idle");
		mirror = scenery("great_mirror", 0, 9, -29.1, 0, "idle");
		locks = scenery("locks", 0, 4, -28.9, 0, "n4");
		for (int side = -1; side <= 1; side += 2) {
			cloths.add(new Cloth("cloth_side", side * 23.6, 0, -8.4, side * 90, 3));
			cloths.add(new Cloth("cloth_side", side * 23.6, 0, 7.6, side * 90, 3));
		}
		great = new Cloth("cloth_great", 0, 4, -28.9, 0, 4);
		cloths.add(great);
		vessels.add(new Vessel(0, "vessel_a", -19.2, 0.85, -1.2, -14.2));
		vessels.add(new Vessel(1, "vessel_b", 19.2, 0.85, -13.5, 14.2));
		vessels.add(new Vessel(2, "vessel_a", 18.6, 6.85, 13, 14.2));
		vessels.add(new Vessel(3, "vessel_b", -17, 6.45, 24.4, -12.6));
		root = scenery("vessel_root", 0, 0, 0, 0, "idle");
		hold = knot(Ballroom.at(17.6, 0.3, 15.7), 0.03, 1 << 28, () -> {
			if (vessels.get(2).cut) {
				return;
			}
			root.discard();
			for (double high = 0.5; high < 15; high += 1.2) {
				bits(Ballroom.at(17.6, high, 15.8), Blocks.MUDDY_MANGROVE_ROOTS, 10, 0.3, 0.15);
			}
			sound(Ballroom.at(17.6, 1, 15.7), SoundEvents.ROOTED_DIRT_BREAK, 2, 0.5);
			vessels.get(2).falling = 0.01;
			hurtVessel = ticks;
		});
	}

	// ---- Pieces ----

	private Actor ballroom, mirror, locks, root;
	private Beast hold;
	private Cloth great;
	private final List<Vessel> vessels = new ArrayList<>();
	private final List<Cloth> cloths = new ArrayList<>();
	private final List<Curtain> curtains = new ArrayList<>();
	private final List<Beast> servants = new ArrayList<>();
	private final List<Shard> shards = new ArrayList<>();
	/** Models that belong to one attack or one scene, and go when it's over. */
	private final List<Actor> props = new ArrayList<>();

	/** yaw is Minecraft's. Everything that was modeled on the plan stands right at 0. */
	private Actor scenery(String look, double x, double y, double z, float yaw, String move) {
		return Actor.place(level, look, Ballroom.at(x, y, z), yaw, move);
	}

	private Actor prop(String look, Vec3 at, float yaw, String move) {
		Actor prop = Actor.place(level, look, at, yaw, move);
		props.add(prop);
		return prop;
	}

	private void gone(Actor prop) {
		props.remove(prop);
		prop.discard();
	}

	private Actor herself(int age, Vec3 at, float yaw, String move) {
		return prop("aurelia_" + (age + 1), at, yaw, move).size(SIZE);
	}

	private static float yaw(Vec3 from, Vec3 to) {
		return (float) Math.toDegrees(Math.atan2(-(to.x - from.x), to.z - from.z));
	}

	private static Vec3 way(float yaw) {
		double rad = Math.toRadians(yaw);
		return new Vec3(-Math.sin(rad), 0, Math.cos(rad));
	}

	private static double clamp(double value, double least, double most) {
		return Math.max(least, Math.min(most, value));
	}

	private static double ease(double part) {
		double p = clamp(part, 0, 1);
		return p * p * (3 - 2 * p);
	}

	private void sound(Vec3 at, SoundEvent sound, double volume, double pitch) {
		level.playSound(null, at.x, at.y, at.z, sound, SoundSource.HOSTILE, (float) volume, (float) pitch);
	}

	private void bits(Vec3 at, Block block, int many, double wide, double speed) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, block.defaultBlockState()), at.x, at.y, at.z, many, wide, wide, wide, speed);
	}

	private void petals(Vec3 at, int many) {
		level.sendParticles(ParticleTypes.CHERRY_LEAVES, at.x, at.y + 1.6, at.z, many, 0.8, 1.2, 0.8, 0.1);
		level.sendParticles(new DustParticleOptions(COLORS[age], 2), at.x, at.y + 1.4, at.z, many / 2, 0.6, 1, 0.6, 0);
	}

	private void spark(Vec3 at, int many, double wide) {
		glint(at, COLORS[age], many, wide);
	}

	private void glint(Vec3 at, int color, int many, double wide) {
		level.sendParticles(new DustParticleOptions(color, 1.8F), at.x, at.y, at.z, many, wide, wide, wide, 0);
	}

	private Brain brain() {
		return Brain.of(main());
	}

	private void next(Part to) {
		part = to;
		since = 0;
	}

	private void turn(Mob mob, float yaw) {
		mob.setYRot(yaw);
		mob.yBodyRot = mob.yHeadRot = yaw;
	}

	/** How high the floor is under someone. */
	private static double floor(Vec3 at) {
		return Ballroom.floor(at);
	}

	// ---- What keeps it fair ----

	/** Who has a mark under them, or a cloth in their hands, and until when. One at a time is enough. */
	private final Map<UUID, Integer> marked = new HashMap<>(), heavy = new HashMap<>();

	private boolean isFree(ServerPlayer player) {
		return marked.getOrDefault(player.getUUID(), 0) <= ticks && holds(player) == null;
	}

	private void harm(Brain brain, ServerPlayer player, float damage, Vec3 push) {
		if (damage >= HEAVY && !Hero.of(player).isSafe()) {
			if (ticks - heavy.getOrDefault(player.getUUID(), -100) < 20) {
				return;
			}
			heavy.put(player.getUUID(), ticks);
		}
		brain.hurt(player, damage, push);
	}

	/** A circle on the floor that goes off. */
	private void burst(Brain brain, Vec3 at, double radius, int warn, float damage, double push, Block bits, Beasts.Touch touch) {
		Area area = Area.circle(at.x, at.z, radius);
		Net.mark(level, area, floor(at), warn, Net.HARM, true);
		brain.after(warn, () -> {
			strike(brain, area, damage, push, touch);
			Beasts.column(level, new Vec3(at.x, floor(at), at.z), radius, bits);
		});
	}

	private void strike(Brain brain, Area area, float damage, double push, Beasts.Touch touch) {
		for (ServerPlayer player : brain.inside(area)) {
			boolean safe = Hero.of(player).isSafe();
			harm(brain, player, damage, Spell.away(new Vec3(area.x(), 0, area.z()), player).scale(push).add(0, 0.35, 0));
			if (!safe) {
				touch.on(brain, player);
			}
		}
	}

	/** Nothing that was still going on goes on. Before every scene, and whenever she's interrupted. */
	private void clear() {
		Bolt.clearAll();
		brain().forget();
		beast().rest();
		List.copyOf(props).forEach(this::gone);
		curtains.forEach(Curtain::drop);
		curtains.clear();
		marked.clear();
		shards.forEach(Shard::back);
		fold();
		wardSoon = false;
	}

	private void hide(Vec3 at) {
		clear();
		Beast body = beast();
		body.play("hidden");
		body.teleportTo(at.x, at.y, at.z);
		body.setDeltaMovement(Vec3.ZERO);
		brain().halt(true).seal(true);
		Status.cleanse(body);
	}

	private void appear(Vec3 at, String stance) {
		Beast body = beast();
		body.setNoGravity(false);
		body.become("aurelia_" + (age + 1)).stand(stance);
		body.teleportTo(at.x, at.y, at.z);
		turn(body, 180);
		body.play("");
		brain().halt(false).seal(false);
	}

	/** Everyone next to each other, looking her way. */
	private void line(double x, double z) {
		List<ServerPlayer> all = Dungeon.fighters(level);
		for (int i = 0; i < all.size(); i++) {
			Dungeon.place(all.get(i), level, Ballroom.at(clamp(x + (i - (all.size() - 1) / 2.0) * 2.2, -14, 14), 0, z));
		}
	}

	private void film(String id, Vec3 at, IntConsumer cue, Runnable then) {
		if (mustWatch()) {
			Cutscenes.playAll(id, Dungeon.fighters(level), at, 0, then);
		} else {
			Cutscenes.play(id, Dungeon.fighters(level), at, 0, then);
		}
		Cutscenes.during(cue);
	}

	// ---- Tick by tick ----

	@Override
	protected void tick() {
		since++;
		knots();
		curtains.removeIf(Curtain::isOver);
		servants.removeIf(servant -> !servant.isAlive() || servant.isRemoved());
		if (dialUntil > 0 && ticks >= dialUntil) {
			fold();
		}
		watch();
		switch (part) {
			case YOUTH -> youth();
			case YOUNG, AGING, LAST -> fighting();
			case YEARS -> {
				brain().seal(true);
				if (since == 1) {
					brain().start(years(true));
				}
			}
			case CLOTHS -> cloths();
			case THROW -> thrown();
			default -> {
			}
		}
	}

	private void fighting() {
		String doing = brain().doing();
		float least = floorOf(part) * main().getMaxHealth();
		if (main().getHealth() <= least + 0.01F && least > 0) {
			main().setHealth(least);
			if (part == Part.YOUNG) {
				grows();
			} else {
				goes();
			}
			return;
		}
		if (!doing.equals("drain") && !doing.equals("rejuvenation") && !beast().look().equals("aurelia_" + (age + 1))) {
			beast().become("aurelia_" + (age + 1)); // the young face doesn't stay
		}
		if (dialUntil == 0 && surrounded && !doing.startsWith("ward")) {
			fold();
		}
		if (part != Part.LAST && !brain().isAttacking() && !Status.isHelpless(main())) {
			boolean steady = ticks - lastHit < 15 && ticks - hitSince > 100;
			if ((wardSoon || steady) && ticks >= wardReady) {
				wardSoon = false;
				hitSince = ticks;
				wardReady = ticks + 300;
				brain().start(age == 1 && level.getRandom().nextBoolean() ? breaks() : ward());
				return;
			}
		}
		chase(main(), part == Part.YOUNG ? 9 : 5);
		if (ticks % 6 == 0 && !brain().isAttacking()) {
			spark(main().position().add(0, 0.2, 0), 2, 0.5);
		}
	}

	private static float floorOf(Part part) {
		return (float) (part == Part.YOUNG ? FLOORS[1] : part == Part.AGING ? FLOORS[2] : 0);
	}

	// ---- The Dial: what stands between her and everyone ----

	private int dialUntil;
	private boolean surrounded, wardSoon;
	private int wardReady, lastHit = -100, hitSince;
	private final Map<UUID, Integer> pushed = new HashMap<>();

	/** until is how many ticks until it folds itself away, or 0 for when somebody says so. */
	private void dial(String move, float yaw, double size, int until) {
		beast().surround("dial_" + (age + 1), move, yaw, size);
		surrounded = true;
		dialUntil = until == 0 ? 0 : ticks + until;
	}

	private void fold() {
		if (surrounded) {
			beast().surround("", "", 0, 1);
		}
		surrounded = false;
		dialUntil = 0;
	}

	private int answered;

	@Override
	void warded(Hero hero, Mob mob, Hit hit) {
		if (mob != main() || part == Part.END || Cutscenes.isPlaying() || beast().move().equals("hidden")) {
			return;
		}
		ServerPlayer player = hero.player;
		Vec3 heart = mob.position().add(0, 2.4, 0), to = player.getEyePosition().subtract(heart).normalize(), rim = heart.add(to.scale(2.1));
		spark(rim, 10, 0.3);
		if (ticks - answered > 4) {
			answered = ticks;
			sound(rim, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6, 0.6 + level.getRandom().nextDouble() * 0.2);
			sound(rim, SoundEvents.SHIELD_BLOCK.value(), 0.7, 1.5);
			if (part == Part.YOUTH) {
				if (dialUntil - ticks < 14) {
					dial("hit", yaw(mob.position(), player.position()), 1, 24);
				}
				vessels.stream().filter(vessel -> !vessel.cut).forEach(Vessel::answer);
			} else if (brain().doing().equals("ward")) {
				dial("hit", yaw(mob.position(), player.position()), 1, 0);
			}
		}
		if (hit.kind == Formulas.Kind.PROJECTILE) { // off it goes, and it hurts nobody
			Bolt.from(mob).at(rim).speed(0.55).size(0.15).range(6).gravity(0.05).look(Items.ARROW, Net.Prop.TUMBLE, 1).quiet().only(anyone -> false).fire(to.add(0, 0.7, 0));
		} else if (player.distanceTo(mob) < 5.5 && ticks - pushed.getOrDefault(player.getUUID(), -100) >= 20) {
			pushed.put(player.getUUID(), ticks);
			hero.push(Spell.away(mob.position(), player).scale(0.95).add(0, 0.3, 0));
			hero.noFallFor(40);
		}
	}

	@Override
	void landed(Hero hero, Mob mob, float damage) {
		if (mob == main()) {
			if (ticks - lastHit > 15) {
				hitSince = ticks;
			}
			lastHit = ticks;
			return;
		}
		for (Vessel vessel : vessels) {
			if (vessel.body == mob) {
				hurtVessel = ticks;
				last = vessel;
				vessel.hit();
				servants.forEach(servant -> Foe.hurtBy(servant, hero, 200)); // they know who they're here for
			}
		}
	}

	/** She closes it around herself for two seconds, and it folds away as neatly as it came. */
	private Attack ward() {
		return new Attack("ward", 40, 6, 6).clip("ward_in", 0).range(0, 70).when(brain -> false).onWarn(brain -> {
			brain.seal(true);
			dial("open", brain.yaw, 1, 0);
			brain.sound(SoundEvents.BEACON_POWER_SELECT, 1.2F, 1.5F);
		}).onWarning((brain, tick) -> {
			if (tick == 8) {
				beast().play("ward");
				dial("ward", brain.yaw, 1, 0);
			}
		}).onStrike(brain -> {
			brain.seal(false);
			beast().rest();
			dial("close", brain.yaw, 1, 10);
			brain.sound(SoundEvents.BEACON_DEACTIVATE, 1, 1.6F);
		});
	}

	/** Or it doesn't. The outer ring falls out of step first, and then all of it comes apart. */
	private Attack breaks() {
		return new Attack("ward_breaks", 40, 62, 8).clip("ward_in", 0).range(0, 70).when(brain -> false).onWarn(brain -> {
			brain.seal(true);
			dial("open", brain.yaw, 1, 0);
			brain.sound(SoundEvents.BEACON_POWER_SELECT, 1.2F, 1);
		}).onWarning((brain, tick) -> {
			if (tick == 8) {
				beast().play("ward");
				dial("slip", brain.yaw, 1, 0);
			}
			if (tick == 16) {
				brain.aim = Area.circle(brain.mob.getX(), brain.mob.getZ(), 5);
				brain.mark(brain.aim, 24, Net.HARM);
			}
			if (tick > 10 && tick % 6 == 0) {
				brain.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.6F - tick * 0.025F);
			}
		}).onStrike(brain -> {
			brain.seal(false);
			dialUntil = ticks + 13;
			strike(brain, brain.aim, 20, 1, NOTHING);
			Spell.ripple(level, brain.mob.position(), 5, COLORS[age]);
			brain.sound(SoundEvents.GLASS_BREAK, 2, 0.6F);
			beast().play("stumble");
			Status.put(brain.mob, Status.EXPOSED, 60, 1, 0, null);
		});
	}

	// ---- One: the people under the ceiling ----

	private Vessel last;
	private int hurtVessel;

	private final class Vessel {
		final int number;
		final String look;
		final double x, z, drape;
		final float yaw;
		final Beast body;
		double y, falling;
		boolean bare, cut;
		int shaken, brightUntil, sent;
		float bright = 1;

		Vessel(int number, String look, double x, double y, double z, double drape) {
			this.number = number;
			this.look = look;
			this.x = x;
			this.y = y;
			this.z = z;
			this.drape = drape;
			yaw = x < 0 ? -51.6F : 51.6F; // a little toward the way in
			body = ((Beast) Dungeon.spawn(level, Beast.TYPE, at(), ItemStack.EMPTY)).become(look);
			Foe.strip(body);
			body.setCustomName(Component.literal("Life Vessel"));
			body.setNoAi(true);
			body.setNoGravity(true);
			turn(body, yaw);
			Dungeon.set(body, Attributes.MAX_HEALTH, main().getMaxHealth() * 0.1);
			Dungeon.set(body, Attributes.KNOCKBACK_RESISTANCE, 1);
			body.setHealth(body.getMaxHealth());
			stream(1, 14);
		}

		Vec3 at() {
			return Ballroom.at(x, y, z);
		}

		Vec3 chest() {
			return at().add(way(yaw).scale(-0.45)).add(0, 3.55, 0);
		}

		Vec3 end() {
			return Ballroom.at(x < 0 ? -1.4 : 1.4, 5.4, -24.8);
		}

		void stream(double bright, double seconds) {
			Grow.LIFE.from(level, Grow.KEYED + 9500 + number, chest(), end(), bright, seconds);
			sent = ticks;
		}

		/** Her shield drinks from it. The light runs back, and shows where it comes from. */
		void answer() {
			Grow.PULSE.to(level, end(), chest(), 1.3, 1.1);
			brighten(1.7F, 14);
		}

		void brighten(float much, int time) {
			bright = much;
			brightUntil = ticks + time;
			stream(bright, 14);
		}

		void hit() {
			glint(chest(), bare ? GOLD : 0x625039, bare ? 8 : 4, 0.4);
			if (ticks - shaken > 6) {
				shaken = ticks;
				body.play(bare ? "hit_bare" : "hit");
				bits(chest(), Blocks.MUDDY_MANGROVE_ROOTS, bare ? 5 : 14, 0.6, 0.15);
				if (bare) {
					brighten(0.35F + level.getRandom().nextFloat() * 0.3F, 7);
				}
			}
		}

		void tick() {
			if (cut) {
				return;
			}
			if (!body.isAlive() || body.isRemoved()) {
				ends();
				return;
			}
			if (falling > 0) {
				falling += 0.05;
				y -= falling;
				if (y <= 0.85) {
					y = 0.85;
					falling = 0;
					body.play("crack");
					bits(at(), Blocks.MUDDY_MANGROVE_ROOTS, 40, 1, 0.2);
					sound(at(), SoundEvents.ROOTED_DIRT_BREAK, 2, 0.5);
				}
				stream(bright, 14);
			}
			Vec3 at = at();
			if (body.position().distanceTo(at) > 0.01) {
				body.setPos(at.x, at.y, at.z);
				body.setDeltaMovement(Vec3.ZERO);
				body.needsSync = true;
			}
			if (!bare && body.getHealth() <= body.getMaxHealth() * 2 / 3) {
				bare = true;
				body.stand("bare");
				body.play("crack");
				bits(chest(), Blocks.MUDDY_MANGROVE_ROOTS, 120, 1.1, 0.3);
				sound(chest(), SoundEvents.CREAKING_DEATH, 1.6, 0.6);
				sound(chest(), SoundEvents.ROOTED_DIRT_BREAK, 2, 0.6);
			}
			float still = bare ? 0.55F + 0.45F * body.getHealth() / (body.getMaxHealth() * 2 / 3) : 1;
			if (brightUntil > 0 && ticks >= brightUntil) {
				brightUntil = 0;
				bright = still;
				stream(bright, 14);
			} else if (ticks - sent > 200) {
				stream(bright, 14);
			}
		}

		/** The roots let go, and there isn't much left to fall. */
		void ends() {
			cut = true;
			Vec3 at = at(), chest = chest();
			Actor rest = Actor.place(level, look, at, yaw, "cut").size(1.25F);
			Foe.later(118, () -> rest.play("dead"));
			for (int i = 0; i < 5; i++) {
				double high = i * 0.7;
				Foe.later(24 + i * 14, () -> level.sendParticles(ParticleTypes.WHITE_ASH, chest.x, chest.y - high, chest.z, 60, 0.5, 0.7, 0.5, 0.01));
			}
			Grow.LIFE.from(level, Grow.KEYED + 9500 + number, end(), end(), 0, 0); // nothing runs through it anymore
			Grow.PULSE.to(level, chest, end(), 2, 0.7);
			glint(chest, GOLD, 60, 0.7);
			glint(end(), GOLD, 40, 0.6);
			sound(chest, SoundEvents.WARDEN_HEARTBEAT, 2, 0.6);
			sound(chest, SoundEvents.VINE_BREAK, 2, 0.5);
			sound(STAGE, SoundEvents.WITCH_HURT, 1.6, 1.3);
			if (number == 2) {
				hold.discard();
				root.discard();
			}
			curtains.stream().filter(curtain -> curtain.of == this).forEach(Curtain::drop);
			int dead = (int) vessels.stream().filter(vessel -> vessel.cut).count();
			Ballroom.snuff(level, dead - 1);
			ballroom.play("out_" + dead);
			vessels.stream().filter(vessel -> !vessel.cut).forEach(vessel -> vessel.brighten(1.9F, 40));
			brain().pause(36 - dead * 5);
			if (dead == vessels.size()) {
				next(Part.FALL);
				late(2, Aurelia.this::falls);
			}
		}
	}

	private void late(int ticks, Runnable action) {
		Foe.later(ticks, action);
	}

	private void youth() {
		brain().seal(true);
		if (main().position().distanceTo(STAGE) > 0.05) {
			main().setPos(STAGE.x, STAGE.y, STAGE.z);
			main().setDeltaMovement(Vec3.ZERO);
		}
		if (ticks % 70 == 0 && !brain().isAttacking() && !players().isEmpty()) {
			main().setTarget(pick(players()));
		}
		if (ticks % 30 == 0) { // one heart for all of them
			vessels.stream().filter(vessel -> !vessel.cut).forEach(vessel -> sound(vessel.chest(), SoundEvents.WARDEN_HEARTBEAT, 0.7, 0.8));
		}
		for (Vessel vessel : List.copyOf(vessels)) {
			vessel.tick();
			if (part != Part.YOUTH) {
				return;
			}
		}
	}

	@Override
	IntConsumer intro() {
		return tick -> {
			if (tick % 30 == 0) {
				vessels.forEach(vessel -> sound(vessel.chest(), SoundEvents.WARDEN_HEARTBEAT, 0.8, 0.8));
			}
			if (tick == 92) {
				Grow.PULSE.to(level, vessels.getFirst().chest(), vessels.getFirst().end(), 1.8, 2);
			}
			if (tick == 140) {
				sound(STAGE, SoundEvents.BELL_RESONATE, 1.4, 1.2);
			}
		};
	}

	// ---- What she does ----

	/** Three small ones when she's young. One huge one she can hardly hold when she's not. */
	private Attack bolts() {
		return Beasts.move("bolt", 0.9, 2.6).range(0, 70).weight(1.6).follow().onWarning((brain, tick) -> spark(brain.mob.getEyePosition().add(brain.ahead().scale(0.8)), 2, 0.2)).onStrike(brain -> {
			volley(brain, age == 0 ? 3 : age == 1 ? 2 : 1);
			if (both()) {
				brain.after(12, () -> clocks(brain));
			}
		});
	}

	private int casts;

	/** Whether her other hand joins in this time. More often the older she is, and never while she's still up on her platform. */
	private boolean both() {
		casts++;
		return switch (part) {
			case YOUNG, CLOTHS -> casts % 3 == 0;
			case AGING -> casts % 2 == 0;
			case LAST -> casts % 3 != 0;
			default -> false;
		};
	}

	private void volley(Brain brain, int many) {
		for (int i = 0; i < many; i++) {
			int turn = i;
			brain.after(1 + i * (part == Part.YOUTH ? 9 : 5), () -> {
				ServerPlayer target = brain.target();
				if (target == null) {
					return;
				}
				Set<LivingEntity> struck = new HashSet<>(); // nobody gets the hit and what's around it
				Vec3 from = brain.mob.getEyePosition().add(brain.ahead().scale(0.9)), look = target.getBoundingBox().getCenter().subtract(from).normalize();
				brain.sound(SoundEvents.ILLUSIONER_CAST_SPELL, 1.2F, 1.5F - age * 0.4F);
				for (Vec3 way : age == 2 ? List.of(look) : Spell.fan(look, 3, 26 + turn * 14)) {
					Bolt bolt = Bolt.from(brain.mob).at(from).speed(age == 2 ? 0.62 : 0.85).size(age == 2 ? 1.1 : 0.4).range(62).color(COLORS[age]);
					java.util.function.BiConsumer<LivingEntity, Double> lands = (player, far) -> {
						struck.add(player);
						harm(brain, (ServerPlayer) player, age == 2 ? 34 : 15, way.scale(age == 2 ? 1.1 : 0.3).add(0, age == 2 ? 0.35 : 0, 0));
					};
					java.util.function.Consumer<Vec3> ends = spot -> splash(brain, spot, struck);
					bolt.onHit(lands).onEnd(ends).fire(way);
					if (part == Part.LAST) { // she can't throw straight anymore
						for (int t = 2; t < 44; t += 2) {
							double off = Math.sin(t * 0.32) * 0.3;
							brain.after(t, () -> {
								bolt.turn(brain.mob, way.add(-way.z * off, 0, way.x * off), lands);
								bolt.onEnd(ends);
							});
						}
					}
				}
			});
		}
	}

	/** From the time she starts to age they burst where they end, and the huge one takes up a lot of room. */
	private void splash(Brain brain, Vec3 at, Set<LivingEntity> struck) {
		if (age == 0) {
			return;
		}
		double wide = age == 2 ? 3.2 : 1.9;
		spark(at, age == 2 ? 60 : 16, wide * 0.4);
		sound(at, SoundEvents.AMETHYST_BLOCK_BREAK, 1.4, age == 2 ? 0.5 : 0.9);
		if (age == 2) {
			Spell.ripple(level, new Vec3(at.x, floor(at), at.z), wide, COLORS[2]);
		}
		for (ServerPlayer player : brain.players()) {
			if (player.getBoundingBox().getCenter().distanceTo(at) < wide && struck.add(player)) {
				harm(brain, player, age == 2 ? 18 : 8, Spell.away(at, player).scale(0.4).add(0, 0.2, 0));
			}
		}
	}

	/** A clock closes around everyone. When the last hour is gone, it goes off. The older she is, the less it keeps time. */
	private Attack curse() {
		return Beasts.move("curse", 0.8, 3).range(0, 70).onStrike(brain -> {
			clocks(brain);
			if (both()) {
				brain.after(14, () -> volley(brain, 1));
			}
		});
	}

	private void clocks(Brain brain) {
		brain.sound(SoundEvents.BELL_RESONATE, 1.4F, 1.4F - age * 0.3F);
		for (ServerPlayer player : players()) {
			if (marked.getOrDefault(player.getUUID(), 0) > ticks) {
				continue;
			}
			marked.put(player.getUUID(), ticks + 52);
			for (int hour = 0; hour < 12; hour++) {
				double turn = hour * Math.PI / 6;
				int now = hour, off = age == 0 || hour == 11 ? 0 : level.getRandom().nextInt(4) - 1;
				brain.after(Math.max(1, 1 + hour * 3 + off), () -> {
					spark(player.position().add(Math.sin(turn) * 1.6, 0.3, Math.cos(turn) * 1.6), 3, 0.08);
					if (age > 0 || now % 3 == 0) {
						brain.soundAt(player.getX(), player.getZ(), SoundEvents.UI_BUTTON_CLICK.value(), 0.8F, 1.4F);
					}
				});
			}
			brain.after(38, () -> burst(brain, player.position(), 3.1, 13, 26, 0.3, Blocks.AMETHYST_BLOCK, (b, hit) -> Status.put(hit, Status.CURSED, 100, 1, 0, null)));
		}
	}

	private int made;

	/** Never more than four of them, and they come to wherever somebody is cutting her off. */
	private Attack servants() {
		return Beasts.move("summon", 1, 3.2).range(0, 70).when(brain -> servants.size() < 3).onStrike(brain -> {
			brain.sound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.6F, 1.2F);
			int many = Math.min(4 - servants.size(), players().size() > 2 ? 3 : 2);
			Vessel near = part == Part.YOUTH && last != null && !last.cut && ticks - hurtVessel < 200 ? last : null;
			Vec3 me = Ballroom.plan(brain.mob.position());
			for (int i = 0; i < many; i++) {
				double side = i - (many - 1) / 2.0;
				Vec3 at = near != null ? Ballroom.at(near.x * 0.62, near.number == 3 ? 5 : 0, clamp(near.z + side * 2.4, -11.5, near.number == 3 ? 28 : 18))
						: part == Part.YOUTH ? Ballroom.at(side * 7, 0, -10) : Ballroom.at(clamp(me.x + side * 5, -13, 13), 0, clamp(me.z + 2.5, -11, 18));
				Beasts.Kind kind = Beasts.SERVANTS.get(made++ % Beasts.SERVANTS.size());
				Foe foe = Dungeon.raise(level, kind, kind.looks.getFirst(), at, Math.max(1, strength - 2), Dungeon.layout().boss.id, 0.7F);
				((Beast) foe.mob).play("spawn");
				Brain.of(foe.mob).breathe(26);
				servants.add((Beast) foe.mob);
				spark(at.add(0, 1, 0), 30, 0.5);
				sound(at, SoundEvents.AMETHYST_BLOCK_CHIME, 1.4, 0.8);
			}
		});
	}

	/** Whatever she made falls apart without her. */
	private void dismiss() {
		for (Beast servant : List.copyOf(servants)) {
			if (servant.isAlive()) {
				servant.kill(level);
			}
		}
		servants.clear();
	}

	/** Seven blocks of drape across the way to somebody, in three pieces that can each be cut down. */
	private final class Curtain {
		final Vessel of;
		final List<Beast> pieces = new ArrayList<>();
		final double x;
		final int until = ticks + 160;
		final Map<UUID, Boolean> sides = new HashMap<>();

		Curtain(Vessel of) {
			this.of = of;
			x = of.drape;
			for (int i = -1; i <= 1; i++) {
				Beast piece = ((Beast) Dungeon.spawn(level, Beast.TYPE, Ballroom.at(x, of.number == 3 ? 5 : 0, clamp(of.z, -30, 25.3) + i * 2.35), ItemStack.EMPTY)).become("curtain");
				Foe.strip(piece);
				piece.setCustomName(Component.literal("Drawn Curtain"));
				piece.setNoAi(true);
				turn(piece, x < 0 ? -90 : 90);
				Dungeon.set(piece, Attributes.MAX_HEALTH, Math.max(4, main().getMaxHealth() * 0.01));
				piece.setHealth(piece.getMaxHealth());
				piece.play("in");
				pieces.add(piece);
			}
			sound(pieces.get(1).position(), SoundEvents.WOOL_BREAK, 2, 0.5);
		}

		boolean isOver() {
			if (ticks >= until) {
				drop();
			}
			pieces.removeIf(piece -> !piece.isAlive() || piece.isRemoved());
			for (Beast piece : pieces) { // nobody walks through it
				for (ServerPlayer player : players()) {
					Vec3 at = Ballroom.plan(player.position()), here = Ballroom.plan(piece.position());
					double off = at.x - x;
					if (Math.abs(at.z - here.z) > 1.35 || Math.abs(at.y - here.y) > 4 || Math.abs(off) > 2) {
						continue;
					}
					boolean was = sides.computeIfAbsent(player.getUUID(), id -> off > 0);
					if (off > 0 != was || Math.abs(off) < 0.6) {
						Hero.of(player).push(new Vec3(was ? -0.45 : 0.45, 0.08, 0)); // the plan is turned around
					}
				}
			}
			for (ServerPlayer player : players()) {
				if (Math.abs(Ballroom.plan(player.position()).x - x) > 2) {
					sides.remove(player.getUUID());
				}
			}
			return pieces.isEmpty();
		}

		void drop() {
			for (Beast piece : List.copyOf(pieces)) {
				if (piece.isAlive()) {
					piece.kill(level);
				}
			}
		}
	}

	private Attack curtain() {
		return new Attack("curtain", 21, 20, 6).clip("curtain", 0).range(0, 70).when(brain -> curtains.size() < 2 && covered() != null).onWarn(brain -> {
			Vessel vessel = covered();
			if (vessel != null) {
				for (int i = -3; i <= 3; i++) {
					spark(Ballroom.at(vessel.drape, (vessel.number == 3 ? 5 : 0) + 0.2, vessel.z + i), 6, 0.2);
				}
			}
			brain.sound(SoundEvents.WOOL_HIT, 1.6F, 0.5F);
		}).onStrike(brain -> {
			Vessel vessel = covered();
			if (vessel != null) {
				curtains.add(new Curtain(vessel));
			}
		});
	}

	/** The one somebody is at, if there's no drape in front of it yet. */
	private Vessel covered() {
		Vessel at = last != null && !last.cut && ticks - hurtVessel < 120 ? last : vessels.stream().filter(vessel -> !vessel.cut && players().stream().anyMatch(player -> player.position().distanceTo(vessel.at()) < 9)).findFirst().orElse(null);
		return at == null || curtains.stream().anyMatch(curtain -> curtain.of == at) ? null : at;
	}

	/** Where everyone has been standing, and since when. */
	private record Spot(Vec3 at, int since) {
	}

	private final Map<UUID, Spot> spots = new HashMap<>();

	private void watch() {
		for (ServerPlayer player : players()) {
			Spot spot = spots.get(player.getUUID());
			if (spot == null || spot.at.distanceTo(player.position()) > 2) {
				spots.put(player.getUUID(), new Spot(player.position(), ticks));
			}
		}
	}

	private ServerPlayer still() {
		return players().stream().filter(player -> isFree(player) && spots.containsKey(player.getUUID()) && ticks - spots.get(player.getUUID()).since >= 60).findFirst().orElse(null);
	}

	/** She looks at whoever thinks they can just stand there. */
	private Attack gaze() {
		Vec3[] at = {Vec3.ZERO};
		Actor[] eye = {null};
		return new Attack("gaze", 24, 20, 6).clip("gaze", 0).range(0, 70).weight(3).when(brain -> still() != null).onWarn(brain -> {
			ServerPlayer player = still() == null ? brain.target() : still();
			if (player == null) {
				return;
			}
			at[0] = new Vec3(player.getX(), floor(player.position()), player.getZ());
			marked.put(player.getUUID(), ticks + 26);
			eye[0] = prop("gaze", at[0], yaw(at[0], brain.mob.position()), "ready").size(1.4F);
			Net.mark(level, Area.circle(at[0].x, at[0].z, 1.7), at[0].y, 24, Net.HARM, true);
			sound(at[0], SoundEvents.BEACON_ACTIVATE, 1.4, 1.8);
		}).onWarning((brain, tick) -> {
			brain.yaw = yaw(brain.mob.position(), at[0]);
			turn(brain.mob, brain.yaw);
		}).onStrike(brain -> {
			if (eye[0] == null) {
				return;
			}
			Actor ring = eye[0];
			ring.play("fire");
			late(9, () -> gone(ring));
			Vec3 from = brain.mob.getEyePosition(), to = at[0].add(0, 0.9, 0);
			HitResult wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, brain.mob));
			boolean blocked = wall.getType() != HitResult.Type.MISS;
			Net.line(level, 0, from, blocked ? wall.getLocation() : at[0], 0.6, 0xE0000000 | COLORS[age], 9);
			Net.line(level, 0, from, blocked ? wall.getLocation() : at[0], 0.25, 0xFFF4ECFF, 9);
			sound(at[0], SoundEvents.WARDEN_SONIC_BOOM, 1, 1.6);
			if (!blocked) {
				strike(brain, Area.circle(at[0].x, at[0].z, 1.7), 36, 0.6, NOTHING);
				Beasts.column(level, at[0], 1.7, Blocks.AMETHYST_BLOCK);
			}
			eye[0] = null;
		});
	}

	/** Somewhere on the dance floor, away from everybody. */
	private Vec3 away() {
		for (int i = 0; i < 24; i++) {
			Vec3 at = Ballroom.at((level.getRandom().nextDouble() - 0.5) * 26, 0, -9 + level.getRandom().nextDouble() * 26);
			if (players().stream().allMatch(player -> player.position().distanceTo(at) > 7)) {
				return at;
			}
		}
		return Ballroom.MIDDLE;
	}

	/** Comes apart in ribbons and petals, and steps out of them somewhere else. */
	private Attack vanish() {
		return Beasts.move("vanish", 1.1, 2.4).range(0, 40).when(brain -> brain.target() != null && brain.target().distanceTo(brain.mob) < 7).weight(3).onWarning((brain, tick) -> {
			if (tick == 8) {
				brain.seal(true);
			}
			if (tick > 5) {
				petals(brain.mob.position(), 6);
			}
		}).onStrike(brain -> {
			Vec3 was = brain.mob.position(), to = away();
			petals(was, 60);
			if (age > 0) {
				burst(brain, was, 4, 14, 24, 0.7, Blocks.CHERRY_LEAVES, NOTHING);
			}
			brain.mob.teleportTo(to.x, to.y, to.z);
			brain.face();
			petals(to, 60);
			brain.sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.4F, 1.2F - age * 0.3F);
			brain.after(8, () -> brain.seal(false));
			wardSoon = part != Part.LAST;
		});
	}

	/** Takes years from everyone near her. They don't stay with her anymore, but for as long as it lasts she looks like it. */
	private Attack drain() {
		return new Attack("drain", 22, 62, 14).clip("drain", 0).range(0, 15).onWarn(brain -> Net.mark(level, Area.circle(brain.mob.getX(), brain.mob.getZ(), 10.5), floor(brain.mob.position()), 84, Net.HARM, false)).onActive((brain, tick) -> {
			if (tick == 2 && age > 0) {
				beast().become("aurelia_1");
				petals(brain.mob.position(), 20);
			}
			if (tick == 60 && age > 0) {
				beast().become("aurelia_" + (age + 1));
				petals(brain.mob.position(), 30);
				brain.sound(SoundEvents.WITCH_HURT, 1.4F, 0.7F);
			}
			if (age > 0 && tick == 26) { // running from her isn't enough anymore
				volley(brain, 1);
			}
			if (tick % 2 != 0) {
				return;
			}
			Vec3 heart = brain.mob.position().add(0, 2, 0);
			for (ServerPlayer player : brain.players()) {
				if (player.distanceTo(brain.mob) < 10.5 && brain.mob.hasLineOfSight(player) && !Hero.of(player).isSafe()) {
					Net.line(level, player.getId() * 4 + 3, player.getBoundingBox().getCenter(), heart, 0.05 + age * 0.03, 0xC0000000 | COLORS[age], 3);
					if (tick % 10 == 0) {
						brain.hurt(player, 7, Vec3.ZERO);
						Status.put(player, Status.WEAK, 60, 1, 0, null);
					}
				}
			}
		});
	}

	/**
	 * She turns the clock back over the whole ring until it slips, and then all the years come back at once. The first time nothing
	 * can stop her, and it's what makes her ancient. After that only the ones in the broken glass turn young.
	 */
	private Attack years(boolean first) {
		return Beasts.move("rejuvenation", 6.5, 8).range(0, 70).onWarn(brain -> {
			say("Desperate Rejuvenation", first ? "Get out of the ring before it slips" : "Hurt her while it slips, then get out of the ring");
			Net.mark(level, Area.circle(Ballroom.MIDDLE.x, Ballroom.MIDDLE.z, 13), Ballroom.MIDDLE.y, 130, Net.HARM, true);
			petals(brain.mob.position(), 60);
			brain.mob.teleportTo(Ballroom.MIDDLE.x, Ballroom.MIDDLE.y, Ballroom.MIDDLE.z);
			petals(Ballroom.MIDDLE, 80);
			if (first) {
				dial("open", brain.yaw, 1, 12);
			}
		}).onWarning((brain, tick) -> {
			if (tick == 30 || tick == 100) {
				if (first) {
					beast().become(tick == 30 ? "aurelia_1" : "aurelia_2");
					petals(Ballroom.MIDDLE, 40);
				} else {
					shards.forEach(shard -> shard.model.play(tick == 30 ? "young" : "idle"));
				}
			}
			if (!first && tick == 36) {
				clocks(brain);
			}
			if (tick == 100) {
				brain.sound(SoundEvents.GLASS_BREAK, 1.6F, 0.5F);
				if (!first) {
					Status.put(brain.mob, Status.EXPOSED, 110, 1, 0, null);
				}
			}
			for (int i = 0; i < 12; i++) { // twelve hours that run the wrong way
				double turn = i * Math.PI / 6 - tick * 0.035 - Math.max(0, tick - 90) * 0.06;
				if (tick < 90 || i < 12 - (tick - 90) / 3) {
					spark(Ballroom.MIDDLE.add(Math.sin(turn) * 12, 0.4 + (tick + i) % 5 * 0.4, Math.cos(turn) * 12), 2, 0.1);
				}
			}
			if (tick % 20 == 0) {
				brain.sound(SoundEvents.BELL_BLOCK, 2, 1.8F - tick * 0.008F);
			}
		}).onStrike(brain -> {
			age = 2;
			beast().become("aurelia_3");
			strike(brain, Area.circle(Ballroom.MIDDLE.x, Ballroom.MIDDLE.z, 13), 52, 1.5, NOTHING);
			Spell.ripple(level, Ballroom.MIDDLE, 13, COLORS[2]);
			shake(brain, 8);
			petals(Ballroom.MIDDLE, 200);
			if (first) {
				late(28, () -> {
					if (part == Part.YEARS) {
						covers();
					}
				});
			}
		});
	}

	// ---- Two: she comes down ----

	private void falls() {
		hide(STAGE);
		dismiss();
		line(0, 5);
		Actor her = herself(0, STAGE, 180, "calm");
		Vec3 end = Ballroom.at(0, 0, -5);
		film("aurelia_fall", Ballroom.MIDDLE, tick -> {
			if (tick == 2) {
				glint(STAGE.add(0, 1.5, 0), GOLD, 80, 1);
				sound(STAGE, SoundEvents.CHAIN_BREAK, 1.6, 0.6);
			}
			if (tick == 6) {
				prop("dial_1", STAGE, 180, "flicker");
				sound(STAGE, SoundEvents.BEACON_DEACTIVATE, 2, 1.2);
			}
			if (tick == 20) {
				her.play("reel");
			}
			if (tick == 44) {
				props.stream().filter(prop -> prop.look().equals("dial_1")).findFirst().ifPresent(this::gone);
			}
			if (tick == 54) {
				her.play("walk");
			}
			if (tick >= 54 && tick <= 200) {
				double z = -24 + 19 * (tick - 54) / 146.0, y = 4 * clamp((-13 - z) / 8, 0, 1);
				Vec3 at = Ballroom.at(0, y, z);
				her.setPos(at.x, at.y, at.z);
				if (tick % 11 == 0) {
					sound(at, SoundEvents.WOOL_STEP, 1.2, 0.8);
				}
			}
			if (tick == 200) {
				her.play("idle");
			}
		}, () -> {
			gone(her);
			next(Part.YOUNG);
			appear(end, "idle");
			brain().only(1, bolts(), curse().every(120), servants().every(320), vanish().every(140), drain().every(260), ward()).pause(24).breathe(26);
			wardReady = ticks + 160;
			say(boss.name(), "Nobody holds her up anymore");
		});
	}

	// ---- Three and four: she grows older ----

	private void grows() {
		next(Part.AGE);
		Vec3 plan = Ballroom.plan(main().position()), at = Ballroom.at(clamp(plan.x, -11, 11), 0, clamp(plan.z, -9, 14));
		late(1, () -> {
			hide(at);
			Actor[] her = {herself(0, at, 180, "idle")};
			film("aurelia_age", at, tick -> {
				if (tick == 6) {
					age = 1;
					petals(at, 80);
					gone(her[0]);
					her[0] = herself(1, at, 180, "hands");
					sound(at, SoundEvents.WITCH_HURT, 1.6, 0.8);
				}
			}, () -> {
				gone(her[0]);
				age = 1;
				next(Part.AGING);
				appear(at, "idle");
				Dungeon.set(main(), Attributes.MOVEMENT_SPEED, 0.29);
				brain().only(1, bolts(), curse().every(110), servants().every(300), vanish().every(120), drain().every(220), gaze().every(160), ward(), breaks()).pause(17).breathe(24);
				wardReady = ticks + 100;
			});
		});
	}

	private void goes() {
		next(Part.YEARS);
		clear();
		dismiss();
		Status.cleanse(main());
		brain().only(1, years(true)).seal(true);
	}

	// ---- Five: what's under the cloth ----

	private final class Cloth {
		final Actor model;
		final double x, z, most;
		final int rows;
		final Map<UUID, Hand> hands = new HashMap<>();
		int torn;
		double pulled, shown;
		boolean bare;

		Cloth(String look, double x, double y, double z, float yaw, int rows) {
			this.x = x;
			this.z = z;
			this.rows = rows;
			most = rows * 3 + 5;
			model = scenery(look, x, y, z, yaw, "idle");
		}

		/** How far out into the room someone is from it, and how far to its side. */
		double out(ServerPlayer player) {
			Vec3 at = Ballroom.plan(player.position());
			return x == 0 ? at.z - z : Math.abs(x) - at.x * Math.signum(x);
		}

		double aside(ServerPlayer player) {
			Vec3 at = Ballroom.plan(player.position());
			return Math.abs(x == 0 ? at.x : at.z - z);
		}

		boolean isNear(ServerPlayer player) {
			double out = out(player), reach = 1.5 + 2.2 * (torn + pulled);
			return !bare && (this != great || left() == 0) && out > -0.5 && out < Math.max(3.4, reach + 1.6) && aside(player) < (this == great ? 4.6 : 2.9);
		}

		void tick() {
			hands.entrySet().removeIf(hand -> {
				ServerPlayer player = players().stream().filter(one -> one.getUUID().equals(hand.getKey())).findFirst().orElse(null);
				Hand grip = hand.getValue();
				boolean lost = player == null || ticks - grip.last > 4 || player.getHealth() < grip.health - player.getMaxHealth() * 0.12F || out(player) > most || aside(player) > 6;
				if (!lost) {
					grip.health = player.getHealth();
				}
				return lost;
			});
			if (hands.isEmpty() && pulled > 0) { // it falls back to the pins that still hold
				pulled = Math.max(0, pulled - 0.06);
			}
			double now = torn + pulled;
			if (!bare && Math.abs(now - shown) > 0.02) {
				shown = now;
				model.play("pull", now, 0);
			}
		}

		void pull(ServerPlayer player) {
			Hand grip = hands.computeIfAbsent(player.getUUID(), id -> new Hand(out(player), player.getHealth()));
			grip.last = ticks;
			Hero.of(player).quietBuff("cloth", StatBlock.of(Stat.MOVE_SPEED, -60), 8);
			double out = out(player);
			if (out > grip.out) {
				pulled += Math.min(0.12, (out - grip.out) / 3);
				grip.out = out;
				if (ticks % 7 == 0) {
					sound(model.position().add(0, 2, 0), SoundEvents.WOOL_STEP, 1.2, 0.5);
				}
			}
			if (pulled >= 1) {
				tear();
			}
		}

		void tear() {
			pulled = 0;
			torn++;
			Vec3 at = model.position().add(0, 1 + torn * 2.4, 0);
			bits(at, Blocks.GOLD_BLOCK, 24, 1.2, 0.2);
			sound(at, SoundEvents.CHAIN_BREAK, 1.6, 1.3);
			sound(at, SoundEvents.WOOL_BREAK, 2, 0.6);
			lastTorn = ticks;
			if (torn >= rows) {
				bare = true;
				hands.clear();
				shown = rows;
				model.play("fall");
				late(24, () -> model.play("heap"));
				sound(at, SoundEvents.WOOL_FALL, 2, 0.4);
				bared(this);
			}
		}
	}

	private static final class Hand {
		double out;
		float health;
		int last;

		Hand(double out, float health) {
			this.out = out;
			this.health = health;
		}
	}

	private int lastTorn;

	/** How many of the four on the walls are still covered. */
	private int left() {
		return (int) cloths.stream().filter(cloth -> cloth != great && !cloth.bare).count();
	}

	private Cloth holds(ServerPlayer player) {
		return cloths.stream().filter(cloth -> cloth.hands.containsKey(player.getUUID())).findFirst().orElse(null);
	}

	@Override
	boolean canGrab(ServerPlayer player) {
		return part == Part.CLOTHS && Dungeon.isUp(player) && (holds(player) != null || cloths.stream().anyMatch(cloth -> cloth.isNear(player)));
	}

	@Override
	void grab(ServerPlayer player) {
		if (part != Part.CLOTHS || ticks < slipped.getOrDefault(player.getUUID(), 0)) {
			return;
		}
		Cloth cloth = holds(player);
		if (cloth == null) {
			cloth = cloths.stream().filter(one -> one.isNear(player)).findFirst().orElse(null);
		}
		if (cloth != null) {
			cloth.pull(player);
		}
	}

	private final Map<UUID, Integer> slipped = new HashMap<>();

	@Override
	void letGo(ServerPlayer player) {
		Cloth cloth = holds(player);
		if (cloth != null) {
			cloth.hands.remove(player.getUUID());
			slipped.put(player.getUUID(), ticks + 8);
		}
	}

	/** She didn't raise it, but it's back: everything she ever cast, loose around her. */
	private void covers() {
		next(Part.CLOTHS);
		clear();
		age = 2;
		lastTorn = ticks;
		Beast her = beast();
		her.become("aurelia_3").stand("storm");
		her.setNoGravity(true);
		dial("storm", 0, 1, 0);
		cloths.forEach(cloth -> cloth.model.play("wind"));
		for (Cloth cloth : cloths) {
			glint(cloth.model.position().add(way(cloth.model.getYRot()).scale(-0.8)).add(0, 0.8, 0), 0xE8EAF4, 14, 0.7);
		}
		sound(Ballroom.MIDDLE, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 2, 0.5);
		sound(Ballroom.MIDDLE, SoundEvents.GLASS_BREAK, 2, 0.5);
		Spell.ripple(level, Ballroom.MIDDLE, 9, COLORS[2]);
		brain().only(1, bolts(), curse().every(110), runes().every(170).weight(1.4)).seal(true).pause(26).breathe(40);
	}

	private double stormy() {
		return 1 + (4 - left()) * 0.16;
	}

	private void cloths() {
		Beast her = beast();
		brain().seal(true);
		if (!surrounded && !brain().doing().equals("runes")) {
			dial("storm", 0, stormy(), 0);
		}
		for (Cloth cloth : List.copyOf(cloths)) {
			cloth.tick();
			if (part != Part.CLOTHS) {
				return;
			}
		}
		// Drifts after whoever is closest, and stays between everyone and the great one once that's what is left.
		Vec3 now = Ballroom.plan(her.position()), to;
		ServerPlayer near = brain().target();
		if (left() == 0) {
			to = new Vec3(Math.sin(ticks * 0.02) * 2.5, 0, -18);
		} else if (near == null) {
			to = Vec3.ZERO;
		} else {
			Vec3 them = Ballroom.plan(near.position()), from = now.subtract(them).multiply(1, 0, 1);
			to = them.add((from.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : from.normalize()).scale(9));
			to = new Vec3(clamp(to.x, -11, 11), 0, clamp(to.z, -10, 15));
		}
		double high = Math.max(Ballroom.floor(to.x, to.z, false), Ballroom.floor(now.x, now.z, false)) + 1.1 + Math.sin(ticks * 0.07) * 0.2;
		if (!brain().isAttacking() || brain().doing().equals("bolt")) {
			Vec3 step = new Vec3(to.x - now.x, 0, to.z - now.z);
			if (step.length() > 0.5) {
				now = now.add(step.normalize().scale(0.1));
			}
			if (!brain().isAttacking()) {
				brain().face();
			}
		}
		Vec3 at = Ballroom.at(now.x, now.y + clamp(high - now.y, -0.12, 0.12), now.z);
		her.setPos(at.x, at.y, at.z);
		her.setDeltaMovement(Vec3.ZERO);
		her.needsSync = true;
	}

	private void bared(Cloth cloth) {
		if (cloth == great) {
			next(Part.MIRROR);
			late(1, this::looks);
			return;
		}
		int left = left();
		locks.play("n" + left);
		Vec3 lock = Ballroom.at(0, 9, -27.8);
		glint(lock, COLORS[2], 50, 1.4);
		sound(lock, SoundEvents.AMETHYST_BLOCK_BREAK, 2, 0.6);
		List.copyOf(props).forEach(this::gone);
		brain().forget().pause(26 - (4 - left) * 3);
		marked.clear();
		dial("storm", 0, stormy(), 0);
		brain().start(recoil(cloth));
		if (left == 0) {
			say("The last lock goes out", "The great mirror is behind her");
		}
	}

	/** She saw herself. */
	private Attack recoil(Cloth cloth) {
		return new Attack("recoil", 48, 4, 4).clip("recoil", 0).onWarn(brain -> brain.sound(SoundEvents.WITCH_DEATH, 1.8F, 0.6F)).onWarning((brain, tick) -> {
			brain.yaw = yaw(brain.mob.position(), cloth.model.position());
			turn(brain.mob, brain.yaw);
		});
	}

	/** The storm stops for a second, and then all of it flies out along twelve lines and is dragged back along the same ones. */
	private Attack runes() {
		Vec3[] from = {Vec3.ZERO};
		Actor[] loose = {null};
		List<Set<ServerPlayer>> done = List.of(new HashSet<>(), new HashSet<>());
		return new Attack("runes", 21, 42, 8).clip("runes", 0).range(0, 70).onWarn(brain -> {
			Vec3 at = Ballroom.plan(brain.mob.position());
			from[0] = Ballroom.at(at.x, 0, Math.max(-11, at.z));
			done.forEach(Set::clear);
			fold();
			loose[0] = prop("loose", from[0], 0, "warn");
			for (int i = 0; i < 12; i++) {
				Vec3 start = from[0].add(way(i * 30).scale(2));
				Area line = Area.lane(start.x, start.z, i * 30, 1.2, 18.5);
				Net.mark(level, line, from[0].y, 21, Net.HARM, true);
				Net.mark(level, line, from[0].y, 63, Net.HARM, false);
			}
			brain.sound(SoundEvents.BEACON_DEACTIVATE, 1.8F, 0.6F);
		}).onStrike(brain -> {
			loose[0].play("fly");
			brain.sound(SoundEvents.TRIDENT_THROW.value(), 2, 0.6F);
		}).onActive((brain, tick) -> {
			double now = flight(tick / 20.0), was = flight(Math.max(0, tick - 1) / 20.0);
			for (ServerPlayer player : brain.players()) {
				double dx = player.getX() - from[0].x, dz = player.getZ() - from[0].z, far = Math.hypot(dx, dz);
				if (player.getY() > from[0].y + 2.3 || far < Math.min(now, was) - 0.6 || far > Math.max(now, was) + 0.6) {
					continue;
				}
				double turn = Math.toDegrees(Math.atan2(-dx, dz)), off = Math.abs(turn - Math.round(turn / 30) * 30);
				if (Math.sin(Math.toRadians(off)) * far < 0.85 && done.get(tick < 20 ? 0 : 1).add(player)) {
					harm(brain, player, 16, new Vec3(dx, 0, dz).normalize().scale(tick < 20 ? 0.5 : -0.5).add(0, 0.2, 0));
				}
			}
			if (tick == 20) {
				brain.sound(SoundEvents.TRIDENT_RETURN, 2, 0.6F);
			}
			if (tick == 40) {
				gone(loose[0]);
				dial("storm", 0, stormy(), 0);
			}
		});
	}

	/** How far out they are, that many seconds after she let go. The model does the same. */
	private static double flight(double t) {
		return t < 0.9 ? 3 + 17 * t / 0.9 : t < 1.1 ? 20 : Math.max(3, 20 - 17 * (t - 1.1) / 0.9);
	}

	// ---- Six: she looks ----

	private void looks() {
		hide(STAGE);
		line(0, 9);
		beast().setNoGravity(false);
		Vec3 start = Ballroom.at(0, 2.2, -1), there = Ballroom.at(0, 4, -26), wall = Ballroom.at(0, 9, -29.1), up = Ballroom.at(0, 10.6, -26.5);
		Actor her = herself(2, start, 180, "storm"), rings = prop("dial_3", start, 0, "storm");
		Actor[] other = {null};
		locks.discard();
		film("aurelia_mirror", Ballroom.MIDDLE, tick -> {
			if (tick == 6) {
				mirror.play("open");
			}
			if (tick >= 8 && tick <= 24) {
				her.setYRot((float) (180 - 180 * ease((tick - 8) / 16.0)));
			}
			if (tick == 24) {
				her.play("fly");
				sound(start, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 2, 0.6);
			}
			if (tick >= 24 && tick <= 62) {
				double f = ease((tick - 24) / 38.0), arc = Math.sin(f * Math.PI);
				Vec3 at = Ballroom.at(arc * 2.4, 2.2 + 1.8 * f + arc * 2.6, -1 - 25 * f);
				her.setPos(at.x, at.y, at.z);
				rings.setPos(at.x, at.y, at.z);
			}
			if (tick == 58) {
				rings.play("sink");
			}
			if (tick == 62) {
				her.play("land");
				other[0] = herself(2, Ballroom.at(0, 4, -32.2), 180, "mirror_m");
				sound(there, SoundEvents.MACE_SMASH_GROUND, 1.4, 0.6);
				bits(there, Blocks.QUARTZ_BLOCK, 40, 0.8, 0.2);
			}
			if (tick == 80) {
				her.play("mirror");
				other[0].play("mirror_m");
			}
			if (tick == 206) {
				rings.play("rise");
				sound(there, SoundEvents.BEACON_ACTIVATE, 2, 0.5);
			}
			if (tick == 236) {
				mirror.play("idle");
				gone(other[0]);
			}
			if (tick == 240) {
				rings.play("burst");
				Spell.ripple(level, there, 14, COLORS[2]);
				Spell.ripple(level, Ballroom.MIDDLE, 24, COLORS[2]);
				spark(there.add(0, 2, 0), 200, 3);
				ballroom.play("swing");
				sound(there, SoundEvents.WARDEN_SONIC_BOOM, 3, 0.5);
				sound(there, SoundEvents.WITCH_DEATH, 2, 0.5);
			}
			if (tick == 262) {
				gone(rings);
			}
			if (tick >= 280 && tick <= 298) {
				her.setYRot((float) (180 * ease((tick - 280) / 18.0)));
			}
			if (tick == 284) {
				her.play("lift");
				mirror.play("shake");
				sound(wall, SoundEvents.DEEPSLATE_BREAK, 2, 0.4);
			}
			if (tick == 292) {
				tornOut();
			}
			if (tick >= 292) {
				Vec3 at = wall.lerp(up, ease((tick - 292) / 28.0));
				mirror.setPos(at.x, at.y, at.z);
			}
			if (tick == 312) {
				her.play("lift_hold");
			}
		}, () -> {
			List.copyOf(props).stream().filter(prop -> prop != her).forEach(this::gone);
			tornOut();
			mirror.setPos(up.x, up.y, up.z);
			her.setPos(there.x, there.y, there.z);
			her.setYRot(180);
			her.play("lift_hold");
			late(140, () -> ballroom.play("out_4"));
			next(Part.THROW);
			say("She has seen enough", "Get out of its way, or put a pillar in it");
		});
	}

	private boolean torn;

	private void tornOut() {
		if (torn) {
			return;
		}
		torn = true;
		mirror.play("held");
		Ballroom.close(level);
		Vec3 wall = Ballroom.at(0, 8, -28.8);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, HallBlocks.BALLROOM_PLASTER.defaultBlockState()), wall.x, wall.y, wall.z, 160, 3, 4, 0.4, 0.3);
		sound(wall, SoundEvents.DEEPSLATE_BREAK, 3, 0.4);
		sound(wall, SoundEvents.ANVIL_LAND, 1.2, 0.5);
	}

	private static final int LOCKED = 40, LEAVES = 54;
	private float aimed = 180;
	private double flown, low;

	/** The mirror, whole. It looks at someone for two seconds, then it stops looking, and then it's on its way. */
	private void thrown() {
		if (mirror.isRemoved()) {
			if (since == 60) {
				last();
			}
			return;
		}
		Vec3 up = Ballroom.at(0, 10.6, -26.5), under = Ballroom.at(0, 0, -26.5);
		Actor her = props.stream().filter(prop -> prop.look().equals("aurelia_3")).findFirst().orElse(null);
		if (since <= LOCKED) {
			ServerPlayer near = players().stream().min(java.util.Comparator.comparingDouble(player -> player.position().distanceTo(under))).orElse(null);
			if (near != null) {
				float want = yaw(under, near.position()), turn = net.minecraft.util.Mth.wrapDegrees(want - aimed);
				aimed += (float) clamp(turn, -6, 6);
				low = floor(near.position()) - Ballroom.MIDDLE.y + 2.6;
			}
			mirror.setYRot(aimed + 180);
			if (since == 4) {
				mirror.play("you");
				sound(up, SoundEvents.BEACON_ACTIVATE, 2, 0.6);
			}
			if (since % 2 == 0 && since < LOCKED) {
				Net.mark(level, Area.lane(under.x, under.z, aimed, 5, 60), Ballroom.MIDDLE.y, 3, Net.HARM, false);
			}
			if (since == LOCKED) {
				Net.mark(level, Area.lane(under.x, under.z, aimed, 5, 60), Ballroom.MIDDLE.y, LEAVES - LOCKED + 12, Net.HARM, true);
				sound(up, SoundEvents.BELL_BLOCK, 3, 0.5);
			}
			return;
		}
		if (since == LEAVES - 4 && her != null) {
			her.play("hurl");
			Actor thrower = her;
			late(28, () -> {
				if (!thrower.isRemoved()) {
					thrower.play("last");
				}
			});
		}
		if (since < LEAVES) {
			return;
		}
		if (since == LEAVES) {
			mirror.play("tumble");
			sound(up, SoundEvents.TRIDENT_THROW.value(), 3, 0.4);
		}
		for (int i = 0; i < 3; i++) { // small steps, so nothing slips through
			flown += 0.7;
			Vec3 at = under.add(way(aimed).scale(flown)).add(0, 10.6 - (10.6 - low) * clamp(flown / 20, 0, 1), 0), plan = Ballroom.plan(at);
			ServerPlayer hit = players().stream().filter(player -> Math.abs(player.getY() + 1 - at.y) < 3.6 && inWay(player, at)).findFirst().orElse(null);
			if (hit != null || Math.abs(plan.x) > 22 || plan.z > 28 || Ballroom.isPillar(plan.x, plan.z, 1.9)) {
				shatters(at, hit);
				return;
			}
			mirror.setPos(at.x, at.y, at.z);
		}
	}

	private boolean inWay(ServerPlayer player, Vec3 at) {
		Vec3 way = way(aimed), off = player.position().subtract(at);
		return Math.abs(off.x * way.x + off.z * way.z) < 1 && Math.abs(off.x * way.z - off.z * way.x) < 2.7;
	}

	private void shatters(Vec3 at, ServerPlayer hit) {
		mirror.discard();
		since = 0;
		sound(at, SoundEvents.GLASS_BREAK, 3, 0.5);
		sound(at, SoundEvents.GENERIC_EXPLODE.value(), 2, 1.2);
		bits(at, Blocks.GLASS, 220, 1.6, 0.6);
		bits(at, Blocks.GOLD_BLOCK, 60, 1.6, 0.4);
		if (hit != null && !Hero.of(hit).isSafe()) { // whoever isn't close to full health doesn't get up from this
			float damage = hit.getMaxHealth() * 0.92F;
			Hero.of(hit).push(way(aimed).scale(1.6).add(0, 0.5, 0));
			Net.number(level, hit, Math.round(damage * Formulas.SHOWN), Combat.CRIT, 0xFF5A5A, Combat.NO_ICON);
			hit.hurtServer(level, level.damageSources().genericKill(), damage);
		}
		for (ServerPlayer player : players()) {
			double far = player.position().distanceTo(at);
			if (player != hit && far < 7.5) {
				brain().hurt(player, (float) (30 - 20 * clamp(far / 7, 0, 1)), Spell.away(at, player).scale(0.6).add(0, 0.3, 0));
			}
		}
		Vec3 plan = Ballroom.plan(at);
		for (int i = 0; i < 12; i++) {
			double turn = i * 2.4, far = i == 0 ? 0 : 1.4 + i * 0.42;
			double x = clamp(plan.x + Math.cos(turn) * far, i == 0 ? -11 : -13.5, i == 0 ? 11 : 13.5), z = clamp(plan.z + Math.sin(turn) * far, -8.5, i == 0 ? 11 : 19);
			shards.add(new Shard(Ballroom.at(x, 0, z), i == 0 ? 0 : level.getRandom().nextInt(360), i == 0 ? 1.9F : 1 + level.getRandom().nextFloat() * 0.5F));
		}
	}

	// ---- Seven: the last of her ----

	private final class Shard {
		final Vec3 at;
		final Actor model;

		Shard(Vec3 at, float yaw, float size) {
			this.at = at;
			model = Actor.place(level, "shard", at, yaw, "idle").size(size);
		}

		void back() {
			model.setPos(at.x, at.y, at.z);
			model.play("idle");
		}
	}

	private void last() {
		List.copyOf(props).forEach(this::gone);
		next(Part.LAST);
		appear(Ballroom.at(0, 4, -25), "last");
		main().setHealth((float) (main().getMaxHealth() * FLOORS[2]));
		Dungeon.set(main(), Attributes.MOVEMENT_SPEED, 0.3);
		brain().only(1, bolts().weight(2), curse().every(100), vanish().every(110), drain().every(210), years(false).every(560).weight(3), gaze().every(150), recall().every(230).weight(2.4)).pause(13).breathe(24);
	}

	/** Every piece of it still shows her. She drags them all back to the empty frame, and near the end they don't stay there. */
	private Attack recall() {
		Vec3 frame = Ballroom.at(0, 8, -28.6);
		List<Set<ServerPlayer>> done = List.of(new HashSet<>(), new HashSet<>());
		return new Attack("recall", 36, 54, 8).clip("recall", 0).range(0, 70).when(brain -> !shards.isEmpty()).onWarn(brain -> {
			done.forEach(Set::clear);
			boolean twice = brain.mob.getHealth() < brain.mob.getMaxHealth() * 0.15F;
			brain.counter = twice ? 1 : 0;
			for (Shard shard : shards) {
				Area line = Area.lane(shard.at.x, shard.at.z, yaw(shard.at, frame), 1.55, frame.subtract(shard.at).horizontalDistance());
				Net.mark(level, line, Ballroom.MIDDLE.y, 36, Net.HARM, true);
				Net.mark(level, line, Ballroom.MIDDLE.y, twice ? 88 : 60, Net.HARM, false);
			}
			brain.sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.8F, 0.6F);
		}).onWarning((brain, tick) -> {
			if (tick == 6) {
				shards.forEach(shard -> shard.model.play("rattle"));
			}
			if (tick > 6 && tick % 4 == 0) {
				shards.forEach(shard -> sound(shard.at, SoundEvents.GLASS_HIT, 0.5, 1.4));
			}
		}).onStrike(brain -> {
			shards.forEach(shard -> shard.model.play("fly"));
			brain.sound(SoundEvents.TRIDENT_THROW.value(), 2, 0.8F);
			Status.put(brain.mob, Status.EXPOSED, 48, 1, 0, null);
		}).onActive((brain, tick) -> {
			boolean twice = brain.counter == 1;
			if (tick <= 24) {
				move(brain, frame, tick / 24.0, 0, done.getFirst());
			}
			if (tick == 24) {
				bits(frame, Blocks.GLASS, 90, 2, 0.3);
				sound(frame, SoundEvents.GLASS_BREAK, 2, 0.6);
				shards.forEach(shard -> shard.model.play(twice ? "fly" : "hidden"));
			}
			if (twice && tick > 28 && tick <= 52) {
				move(brain, frame, 1 - (tick - 28) / 24.0, 1, done.getLast());
			}
			if (tick == (twice ? 52 : 44)) {
				for (Shard shard : shards) {
					shard.back();
					glint(shard.at.add(0, 0.3, 0), 0xDDE2F6, 5, 0.3);
				}
			}
		});
	}

	private void move(Brain brain, Vec3 frame, double part, int pass, Set<ServerPlayer> done) {
		for (Shard shard : shards) {
			Vec3 flat = shard.at.lerp(new Vec3(frame.x, shard.at.y, frame.z), part);
			double z = Ballroom.plan(flat).z, up = z < -11 ? Math.min(6.5, (-11 - z) * 0.45) : 0;
			shard.model.setPos(flat.x, flat.y + up, flat.z);
			for (ServerPlayer player : brain.players()) {
				if (Math.hypot(player.getX() - flat.x, player.getZ() - flat.z) < 1.4 && Math.abs(player.getY() - flat.y - up) < 2.2 && done.add(player)) {
					harm(brain, player, 18, frame.subtract(shard.at).multiply(1, 0, 1).normalize().scale(pass == 0 ? 0.6 : -0.6).add(0, 0.25, 0));
				}
			}
		}
	}

	private void dies() {
		Vec3 glass = shards.isEmpty() ? Ballroom.MIDDLE : shards.getFirst().at, z = Ballroom.plan(glass), from = Ballroom.at(z.x, 0, z.z - 2.8);
		hide(from);
		line(z.x, z.z + 7.5);
		Actor her = herself(2, from, 180, "crawl");
		film("aurelia_death", glass, tick -> {
			if (tick == 12) {
				sound(from, SoundEvents.WITCH_DEATH, 1.6, 0.5);
			}
			if (tick == 26 || tick == 52 || tick == 74 || tick == 96) {
				sound(from, SoundEvents.WOOL_STEP, 1.4, 0.5);
			}
			if (tick == 82 && !shards.isEmpty()) {
				shards.getFirst().model.play("young");
				sound(glass, SoundEvents.AMETHYST_BLOCK_CHIME, 1.4, 1.6);
			}
			if (tick == 106 && !shards.isEmpty()) {
				shards.getFirst().model.play("idle");
				sound(glass, SoundEvents.CANDLE_EXTINGUISH, 1.6, 0.6);
			}
			if (tick == 116) {
				petals(from.add(0, -1, 0), 90);
			}
			if (tick == 138) {
				Ballroom.snuff(level, 4);
				sound(glass, SoundEvents.CANDLE_EXTINGUISH, 2, 0.8);
			}
			if (tick == 141) {
				her.play("lie");
			}
		}, () -> {
			her.play("lie");
			Ballroom.snuff(level, 4);
			over = true;
			brain().seal(false);
			main().teleportTo(from.x, from.y, from.z);
			main().kill(level);
		});
	}

	@Override
	boolean refuseDeath(Mob mob) {
		if (mob != main() || over) {
			return false;
		}
		mob.setHealth(Math.max(1, floorOf(part) * mob.getMaxHealth()));
		if (part == Part.LAST) {
			next(Part.END);
			brain().halt(true).seal(true);
			late(1, this::dies); // not in the middle of somebody's swing
		}
		return true;
	}

	@Override
	boolean isLast(Mob mob) {
		return mob == main() && over;
	}

	// ---- What the bar says ----

	@Override
	protected List<Double> marks() {
		return List.of(FLOORS[1], FLOORS[2]);
	}

	@Override
	protected void dress(Bar bar) {
		bar.color = COLORS[age];
	}

	@Override
	protected String hint() {
		String doing = brain() == null ? "" : brain().doing();
		return switch (part) {
			case YOUTH -> ticks - hurtVessel > 500 ? "Follow the light" : "";
			case YOUNG, AGING -> doing.equals("drain") ? "Get away from her" : doing.startsWith("ward") ? "Wait for it to open" : "";
			case YEARS -> "Get out of the ring";
			case CLOTHS -> left() == 0 ? "Pull down the great one" : ticks - lastTorn > 400 ? "She can't look at the mirrors" : "";
			case THROW -> "Get out of its way";
			case LAST -> doing.equals("drain") ? "Get away from her" : doing.equals("rejuvenation") ? "Hurt her now, then get out" : "";
			default -> "";
		};
	}

	@Override
	public String part() {
		return part.name();
	}

	/** One vessel, or one cloth, further. */
	@Override
	public void hurry() {
		if (part == Part.YOUTH) {
			vessels.stream().filter(vessel -> !vessel.cut).findFirst().ifPresent(vessel -> vessel.body.kill(level));
		} else if (part == Part.CLOTHS) {
			cloths.stream().filter(cloth -> !cloth.bare).findFirst().ifPresent(cloth -> {
				while (!cloth.bare) {
					cloth.tear();
				}
			});
		}
	}
}
