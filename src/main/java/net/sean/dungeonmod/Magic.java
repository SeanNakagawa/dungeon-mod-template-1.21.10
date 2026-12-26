package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.spells.Spells;

/**
 * What the mage's spells do. What they look like is in the spells package, and every number here is a placeholder.
 * Times are seconds since the cast, taken from the look, so a hit lands when it looks like it does.
 * strength is compared to one normal hit of the weapon in their hand.
 */
public final class Magic {
	private static final double RANGE = 18;
	private static final Map<String, School> SCHOOLS = new HashMap<>();

	private Magic() {
	}

	/** One spell on its way. */
	private static final class Cast {
		final Hero hero;
		final String id;
		final School school;
		final int rarity; // 0 to 3, from the weapon
		final Vec3 feet, ahead;
		Vec3 aim;
		double from;
		List<Mob> targets = new ArrayList<>();
		String choices = "";
		int flags;

		Cast(Hero hero, String id) {
			this(hero, id, hero.ahead());
		}

		/** ahead is the way it goes, flat. */
		Cast(Hero hero, String id, Vec3 ahead) {
			this.hero = hero;
			this.id = id;
			this.ahead = ahead;
			school = SCHOOLS.get(id);
			rarity = look(hero);
			feet = hero.player.position();
			aim = feet.add(ahead.scale(6));
		}

		/** Runs when it gets to that second. */
		void at(double second, Runnable action) {
			hero.after(Math.max(0, (int) Math.round((second - from) * 20)), action);
		}

		/** Every tick between two seconds, counting from 0. */
		void during(double start, double end, IntConsumer action) {
			int ticks = (int) Math.round((end - start) * 20);
			at(start, () -> hero.repeat(ticks, action));
		}

		void sound(double second, SoundEvent sound, float volume, float pitch) {
			at(second, () -> hero.soundAt(aim, sound, volume, pitch));
		}

		void here(double second, SoundEvent sound, float volume, float pitch) {
			at(second, () -> hero.sound(sound, volume, pitch));
		}

		List<Mob> around(double radius) {
			return Spell.around(hero.world(), aim, radius);
		}

		boolean hit(Mob mob, double strength) {
			return hit(mob, strength, null, 0);
		}

		boolean hit(Mob mob, double strength, Status status, int ticks) {
			if (!mob.isAlive()) {
				return false;
			}
			Hit hit = Hit.magic(school, strength);
			return Combat.hit(hero, mob, status == null ? hit : hit.with(status, ticks));
		}

		/** Everyone in a circle around the aim, thrown out from its middle. */
		int blast(double radius, double strength, Status status, int ticks, double out, double up) {
			int count = 0;
			for (Mob mob : around(radius)) {
				Hit hit = Hit.magic(school, strength).push(Spell.away(aim, mob).scale(out).add(0, up, 0));
				count += Combat.hit(hero, mob, status == null ? hit : hit.with(status, ticks)) ? 1 : 0;
			}
			Crates.around(hero.player, aim, radius);
			return count;
		}

		/** Lets everyone nearby see it. */
		void show(int shot, double until, double rise, List<Float> path) {
			Vec3 flat = aim.subtract(feet).multiply(1, 0, 1);
			Net.cast(hero.player, new Net.Cast(hero.player.getId(), id, rarity, shot, (float) from, (float) until, feet.x, feet.y, feet.z, yaw(), (float) flat.length(), (float) rise, flags,
					targets.stream().map(net.minecraft.world.entity.Entity::getId).toList(), path, choices));
		}

		void show() {
			show(-1, 99, aim.y - feet.y, List.of());
		}

		private float yaw() {
			return (float) Math.toDegrees(Math.atan2(-ahead.x, ahead.z));
		}

		/** The same spell goes on, but looks different from here. */
		void change(String choices) {
			this.choices = choices;
			int before = flags;
			flags |= Net.Cast.AGAIN;
			show();
			flags = before;
		}
	}

	/** Common and Uncommon look plain, Rare has more, Epic and up have everything. */
	static int look(Hero hero) {
		Rarity rarity = Gear.rarity(hero.player.getMainHandItem());
		return Math.max(0, Math.min(3, rarity.ordinal() - 1));
	}

	/** Starts one where they aim, on the ground, with the enemies closest to that. */
	private static Cast begin(Hero hero, String id, double radius, int most) {
		Cast cast = new Cast(hero, id);
		Vec3 aim = Spell.aimedGround(hero, RANGE), way = aim.subtract(cast.feet).multiply(1, 0, 1);
		double least = Spells.least(id);
		if (way.length() < least) { // no room for it any closer
			Vec3 to = cast.feet.add((way.length() < 0.3 ? cast.ahead : way.normalize()).scale(least));
			aim = new Vec3(to.x, floor(hero, to.add(0, 1.2, 0)).y, to.z);
			way = aim.subtract(cast.feet).multiply(1, 0, 1);
		}
		Cast turned = new Cast(hero, id, way.normalize());
		turned.aim = aim;
		Vec3 middle = aim;
		turned.targets = new ArrayList<>(Spell.around(hero.world(), aim, radius).stream().sorted(Comparator.comparingDouble(mob -> mob.distanceToSqr(middle))).limit(most).toList());
		hero.play(Move.CAST);
		return turned;
	}

	private static Vec3 floor(Hero hero, Vec3 at) {
		return hero.world().clip(new ClipContext(at, at.add(0, -12, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, hero.player)).getLocation();
	}

	/** Holds someone in the air. Bosses and whoever can't be moved stay where they are. */
	private static void lift(Cast cast, Mob mob, double start, double end, double height) {
		if (Brain.isSteady(mob)) {
			return;
		}
		double[] ground = {mob.getY()};
		cast.at(start, () -> {
			ground[0] = mob.getY();
			Status.put(mob, Status.STUN, (int) ((end - start) * 20) + 4, 1, 0, cast.hero);
		});
		cast.during(start, end, tick -> {
			if (mob.isAlive()) {
				double want = ground[0] + height * Math.min(1, tick / 12.0) + Math.sin(tick * 0.25 + mob.getId()) * 0.12;
				mob.setDeltaMovement(mob.getDeltaMovement().x * 0.6, Math.max(-0.4, Math.min(0.5, (want - mob.getY()) * 0.35)) + 0.06, mob.getDeltaMovement().z * 0.6);
				mob.resetFallDistance();
				mob.needsSync = true;
			}
		});
	}

	/** Around in a circle and closer. */
	private static void swirl(Cast cast, double start, double end, double radius, double speed, double pull) {
		cast.during(start, end, tick -> {
			for (Mob mob : cast.around(radius)) {
				Vec3 out = Spell.away(cast.aim, mob), side = new Vec3(-out.z, 0, out.x);
				double far = mob.position().subtract(cast.aim).horizontalDistance();
				if (Brain.isSteady(mob)) {
					continue;
				}
				Vec3 way = side.scale(speed).add(out.scale(-pull * Math.min(1, far / 3)));
				mob.setDeltaMovement(way.x, mob.getDeltaMovement().y, way.z);
				mob.needsSync = true;
			}
		});
	}

	private static void heal(Cast cast, Vec3 at, double radius, float amount) {
		for (ServerPlayer ally : Spell.allies(cast.hero.world(), at, radius)) {
			cast.hero.mend(ally, amount);
		}
	}

	/** A copy of the player that stands there for a while. */
	private static void copy(Cast cast, Vec3 at, float yaw, double start, double end) {
		ServerPlayer player = cast.hero.player;
		cast.at(start, () -> {
			Copy copy = new Copy(player);
			copy.snapTo(at.x, at.y, at.z, yaw, 0);
			copy.setYHeadRot(yaw);
			copy.setYBodyRot(yaw);
			for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
				copy.setItemSlot(slot, player.getItemBySlot(slot).copy());
			}
			player.level().addFreshEntity(copy);
			COPIES.put(copy, now + (int) ((end - start) * 20));
		});
	}

	private static final Map<Mannequin, Integer> COPIES = new HashMap<>();
	private static int now;

	/** Looks like whoever it was made from. */
	private static final class Copy extends Mannequin {
		Copy(ServerPlayer of) {
			super(EntityTypes.MANNEQUIN, of.level());
			entityData.set(DATA_PROFILE, ResolvableProfile.createResolved(of.getGameProfile()));
			setPermanentlyInvulnerable(true);
			setNoGravity(true);
		}

		@Override
		public boolean shouldBeSaved() {
			return false;
		}
	}

	public static void tickAll() {
		now++;
		COPIES.entrySet().removeIf(entry -> {
			if (entry.getValue() <= now) {
				entry.getKey().discard();
				return true;
			}
			return false;
		});
	}

	public static int copies() {
		return COPIES.size();
	}

	public static void clearAll() {
		COPIES.keySet().forEach(Mannequin::discard);
		COPIES.clear();
	}

	// ---- Basic attacks ----

	/** first: when its first shot leaves. flies: how long until it gets there. */
	private record Flick(String id, double first, double second, double third, double flies, double lasts, SoundEvent sound, float pitch, SoundEvent hit) {
	}

	/** One shot at whoever they aim at, or at the wall behind. Returns the ticks until the next. */
	private static int flick(Hero hero, Gear.Weapon weapon, int step, Flick flick, Consumer<Shot> action) {
		int shot = step % 3;
		Cast cast = new Cast(hero, flick.id);
		Vec3 eye = hero.player.getEyePosition(), look = hero.look();
		double start = shot == 0 ? flick.first : shot == 1 ? flick.second : flick.third;
		cast.from = start - 0.1;
		Mob first = Aim.find(hero.player, Aim.Side.ENEMY, weapon.type().reach) instanceof Mob mob ? mob : null;
		Vec3 spot;
		if (first != null) {
			spot = first.position();
			int more = flick.id.equals("static-lash") ? new int[] {0, 1, 2, 4}[cast.rarity] : cast.rarity == 3 ? 2 : 0; // the rarest ones reach a few more
			cast.targets.add(first);
			Spell.around(hero.world(), spot, 5).stream().filter(mob -> mob != first).sorted(Comparator.comparingDouble(mob -> mob.distanceToSqr(first))).limit(more).forEach(cast.targets::add);
		} else {
			spot = Spell.straight(hero, weapon.type().reach);
		}
		Vec3 way = spot.subtract(cast.feet).multiply(1, 0, 1);
		Cast sent = new Cast(hero, flick.id, way.length() < 0.2 ? cast.ahead : way.normalize());
		sent.from = cast.from;
		sent.targets = cast.targets;
		sent.aim = way.length() < Spells.least(flick.id) ? sent.feet.add(sent.ahead.scale(Spells.least(flick.id))).add(0, spot.y - sent.feet.y, 0) : spot;
		double lands = start + flick.flies;
		// The Rip only opens when it hits somebody.
		sent.show(shot, flick.id.equals("rip") && first == null ? lands : lands + flick.lasts, first != null ? 0 : spot.y - sent.feet.y - 1.25, List.of());
		hero.play(weapon.type() == WeaponType.TOME ? Move.READ : Move.CAST);
		hero.sound(flick.sound, 0.6F, flick.pitch);
		for (int i = 0; i < sent.targets.size(); i++) {
			Mob mob = sent.targets.get(i);
			double less = i == 0 ? 1 : 0.5;
			sent.at(lands + i * 0.04, () -> {
				if (mob.isAlive()) {
					hero.soundAt(mob.position(), flick.hit, 0.7F, 1.2F);
					action.accept(new Shot(sent, weapon, mob, less));
				}
			});
		}
		if (first == null) {
			sent.at(lands, () -> Crates.around(hero.player, spot, 1.2));
		}
		return Arsenal.swing(hero, weapon);
	}

	private record Shot(Cast cast, Gear.Weapon weapon, Mob mob, double part) {
		void hit(double strength, Status status, int ticks, double push) {
			Hit hit = Hit.magic(cast.school, strength * part).using(weapon).push(cast.ahead.scale(push).add(0, 0.05, 0));
			Combat.hit(cast.hero, mob, status == null ? hit : hit.with(status, ticks));
		}
	}

	/** What the new staffs, wands and tomes do with left click. Casts puts them with their right click. */
	static void basics() {
		school(School.FIRE, "cinder-flick", "flame-dance", "salamander", "firebird");
		school(School.WATER, "bubblecatch", "koi-pond", "frostbloom", "high-tide", "white-silence");
		school(School.NATURE, "whirlseed", "rootsnare", "swarm-song", "ember-dandelion", "toadstool-hop", "heartwood");
		school(School.DARK, "dusk-crescent", "candle-thief", "puppet-strings", "nightstep", "long-night");
		school(School.ARCANE, "glyphdart", "loose-pages", "runewheel", "ward", "grand-seal");
		school(School.STORM, "static-lash", "stray-spark", "thunderhead", "eye-of-the-storm");
		school(School.GRAVITY, "pocket-moon", "fall-up", "worldpull");
		school(School.TIME, "second-hand", "echoes", "twelve-strikes");
		school(School.COSMIC, "comet-skip", "constellation", "pocket-galaxy");
		school(School.VOID, "rip", "missing-pieces", "broken-sky");
		school(School.BLOOD, "siphon", "heartbeat", "red-harvest");

		Flick cinder = new Flick("cinder-flick", 0.3, 0.85, 1.4, 0.3, 0.7, SoundEvents.FIRECHARGE_USE, 1.7F, SoundEvents.FIRE_EXTINGUISH);
		basic("cinder-flick", "Cinder Flick. Flicks a coal that pops and burns. A Legendary one throws three.", "bubblecatch", (hero, weapon, step) -> flick(hero, weapon, step, cinder, shot -> shot.hit(1, Status.BURN, 40, 0.12)));
		Flick seed = new Flick("whirlseed", 0.28, 0.84, 1.4, 0.46, 1.5, SoundEvents.ENDER_DRAGON_FLAP, 2F, SoundEvents.AZALEA_LEAVES_BREAK);
		basic("whirlseed", "Whirlseed. Flicks a spinning seed that grows a plant on whoever it hits. Venom does the rest.", "rootsnare", (hero, weapon, step) -> flick(hero, weapon, step, seed, shot -> shot.hit(1, Status.POISON, 60, 0.05)));
		Flick crescent = new Flick("dusk-crescent", 0.3, 0.95, 1.6, 0.42, 0.6, SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, SoundEvents.PHANTOM_BITE);
		basic("dusk-crescent", "Dusk Crescent. Throws a blade of dusk out and back. It cuts everyone on its curve, both ways.", "candle-thief", (hero, weapon, step) -> crescent(hero, weapon, step, crescent));
		Flick glyph = new Flick("glyphdart", 0.42, 1.02, 1.62, 0.26, 0.8, SoundEvents.ENCHANTMENT_TABLE_USE, 1.8F, SoundEvents.AMETHYST_BLOCK_BREAK);
		basic("glyphdart", "Glyphdart. Writes glowing letters that snap forward and stamp whoever you aim at.", "loose-pages", (hero, weapon, step) -> flick(hero, weapon, step, glyph, shot -> shot.hit(1, null, 0, 0.1)));
		Flick lash = new Flick("static-lash", 0.28, 0.86, 1.44, 0.02, 0.55, SoundEvents.LIGHTNING_BOLT_IMPACT, 2F, SoundEvents.FIREWORK_ROCKET_TWINKLE);
		basic("static-lash", "Static Lash. A snap of lightning that hits at once. Rarer ones jump to more enemies.", "stray-spark", (hero, weapon, step) -> flick(hero, weapon, step, lash, shot -> shot.hit(1, null, 0, 0.05)));
		Flick moon = new Flick("pocket-moon", 0.42, 1.12, 1.82, 0.34, 0.6, SoundEvents.TRIDENT_THROW.value(), 0.5F, SoundEvents.MACE_SMASH_GROUND);
		basic("pocket-moon", "Pocket Moon. Slings a tiny heavy moon. Slow, but it hits like a rock and slows whoever it hits.", "second-hand", (hero, weapon, step) -> flick(hero, weapon, step, moon, shot -> shot.hit(1, Status.SLOW, 30, 0.35)));
		Flick comet = new Flick("comet-skip", 0.32, 0.92, 1.52, 0.46, 1.2, SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, SoundEvents.AMETHYST_CLUSTER_BREAK);
		basic("comet-skip", "Comet Skip. Skims a little comet over the floor. It bursts into stars on whoever it reaches.", "second-hand", (hero, weapon, step) -> flick(hero, weapon, step, comet, shot -> shot.hit(1, null, 0, 0.12)));
		Flick rip = new Flick("rip", 0.28, 0.9, 1.52, 0.38, 0.95, SoundEvents.ENDERMAN_TELEPORT, 0.6F, SoundEvents.WOOL_BREAK);
		basic("rip", "Rip. Throws a piece of nothing. The first enemy it hits gets the air torn open, and it cuts again as it shuts.", "siphon", (hero, weapon, step) -> flick(hero, weapon, step, rip, shot -> {
			shot.hit(0.6, null, 0, 0.05);
			shot.cast.at(shot.cast.from + 0.1 + 0.38 + 0.38, () -> {
				if (shot.mob.isAlive()) {
					shot.hit(0.5, Status.EXPOSED, 30, 0);
				}
			});
		}));
	}

	private static void school(School school, String... ids) {
		for (String id : ids) {
			SCHOOLS.put(id, school);
		}
	}

	private static void basic(String id, String description, String secondary, Casts.Primary primary) {
		Casts.add(id, description, primary, secondary);
	}

	/** It goes out and comes back, so it asks who's on its curve on the way. */
	private static int crescent(Hero hero, Gear.Weapon weapon, int step, Flick flick) {
		int shot = step % 3;
		Cast cast = new Cast(hero, flick.id);
		double start = shot == 0 ? flick.first : shot == 1 ? flick.second : flick.third;
		cast.from = start - 0.08;
		cast.flags = Net.Cast.FREE;
		cast.aim = cast.feet.add(cast.ahead.scale(7));
		Vec3 look = hero.look();
		double rise = Math.max(-1.5, Math.min(4, look.y / Math.max(0.3, look.horizontalDistance()) * 7));
		cast.show(shot, start + 1.35, rise, List.of());
		hero.play(Move.CAST);
		hero.sound(flick.sound, 0.7F, flick.pitch);
		int blades = new int[] {1, 1, 2, 3}[cast.rarity];
		Vec3 right = new Vec3(-cast.ahead.z, 0, cast.ahead.x);
		List<Set<Mob>> cut = List.of(new HashSet<>(), new HashSet<>());
		cast.during(start, start + 0.95 + (blades - 1) * 0.06, tick -> {
			for (int blade = 0; blade < blades; blade++) { // the same curve the look flies
				double u = (tick / 20.0 - blade * 0.06) / 0.95, a = u * Math.PI, side = (shot + blade) % 2 == 1 ? -1 : 1, wide = 1.9 + blade * 0.55, far = 8.6 + blade * 0.5;
				if (u < 0 || u > 1) {
					continue;
				}
				double x = side * Math.pow(Math.sin(a), 0.8) * wide * Math.cos(a * 0.5) * 1.5 - side * Math.sin(a) * (1 - Math.cos(a)) * 0.35 * wide, z = 1.2 + Math.sin(a) * far;
				Vec3 at = cast.feet.add(right.scale(x)).add(cast.ahead.scale(z)).add(0, 1.25 + rise * Math.min(1, z / 7), 0);
				for (Mob mob : hero.world().getEntitiesOfClass(Mob.class, AABB.ofSize(at, 2.2, 2.6, 2.2), Spell::isTarget)) {
					if (cut.get(u < 0.5 ? 0 : 1).add(mob)) {
						hero.soundAt(mob.position(), flick.hit, 0.6F, 1.3F);
						Combat.hit(hero, mob, Hit.magic(cast.school, 0.65).using(weapon).push(cast.ahead.scale(u < 0.5 ? 0.12 : -0.12)));
					}
				}
			}
		});
		return Arsenal.swing(hero, weapon);
	}

	// ---- Everything on a button ----

	private static void spell(String id, String name, int mana, double seconds, String description, Consumer<Hero> cast, String... details) {
		Abilities.add(Ability.of(id, name, id.replace('-', '_'), 0xFFFFFF, mana, (int) (seconds * 20), description, cast));
		Abilities.explain(id, SCHOOLS.get(id), details);
	}

	private static void ultimate(String id, String name, String description, Consumer<Hero> cast, String... details) {
		Abilities.add(Ability.ultimate(id, name, id.replace('-', '_'), 0xFFFFFF, description, cast));
		Abilities.explain(id, SCHOOLS.get(id), details);
	}

	static void register() {
		basics();
		// ---- Right clicks of the new magic weapons ----
		spell("bubblecatch", "Bubblecatch", 20, 7, "Blow bubbles that swallow up to three enemies, float them off the floor and pop.", Magic::bubblecatch,
				"Up to 3 enemies near your aim, more with an Epic or Legendary weapon", "They float for 2 seconds and can't act", "The pop hurts and soaks them", "Bosses get hurt but don't float");
		spell("rootsnare", "Rootsnare", 18, 6, "Roots run along the floor, hold the enemies in place, squeeze and burst into bloom.", Magic::rootsnare,
				"Everyone within 3.5 blocks of your aim is stuck for 1.5 seconds", "Hurts when it grabs them, and harder when it blooms", "Leaves them poisoned");
		spell("candle-thief", "Candle Thief", 20, 6, "Draw the little light everyone carries out of them, hold it, and blow it out.", Magic::candleThief,
				"Up to 4 enemies near your aim", "They're weakened while you hold their light, and deal less damage", "Blowing it out hurts and curses them");
		spell("loose-pages", "Loose Pages", 20, 5, "Pages fold into a bird that flies through everyone in a line. A second later, runes slam down on each of them.", Magic::loosePages,
				"Goes 15 to 20 blocks, further with a rarer weapon", "Hits everyone on the way", "One second later the runes over their heads come down and hit again, harder");
		spell("stray-spark", "Stray Spark", 25, 8, "Let go of a slow ball of lightning. It goes through enemies and bounces off every wall for 5 seconds.", Magic::straySpark,
				"Moves in a straight line, 4 blocks a second", "Hurts whoever it touches, and can touch them again after it has left", "Really bounces off the walls that are there");
		spell("second-hand", "Second Hand", 22, 7, "A clock opens under the enemies and its hand sweeps around once. Whoever it passes loses a second.", Magic::secondHand,
				"3.5 blocks around your aim", "The hand takes 2 seconds to go around, and hits each enemy as it passes", "They stand still for a second, then move slowly");
		spell("siphon", "Siphon", 15, 7, "Hook up to three enemies with thin red ribbons and drink. The damage comes back to you as health.", Magic::siphon,
				"4 pulls over 2 seconds", "Heals you for a quarter of the damage", "More enemies means more health");

		// ---- Fire ----
		spell("flame-dance", "Flame Dance", 30, 8, "Flames wake up around you, circle the enemies and dive in, one after another.", Magic::flameDance,
				"2 flames, up to 7 with a Legendary weapon", "Each one picks an enemy near your aim", "Every dive burns for 3 seconds");
		spell("salamander", "Salamander", 30, 9, "A hare of living fire races rings around the enemies, then leaps into the middle.", Magic::salamander,
				"Runs around your aim for 2 seconds and burns everyone it passes", "The leap at the end hits everyone in the ring", "With a Legendary weapon every footprint flares up at the end");
		ultimate("firebird", "Firebird", "A bird of fire hatches, circles the enemies, and the ring of fire behind it closes until everything meets in the middle.", Magic::firebird,
				"Everyone within 6 blocks of your aim", "The closing ring drags them in and burns", "Then it all goes up at once");

		// ---- Water ----
		spell("koi-pond", "Koi Pond", 35, 12, "A pond opens under the fight. It heals teammates who stand in it, and fish leap through the enemies.", Magic::koiPond,
				"3.5 blocks around your aim, for 4 seconds", "Teammates in it heal a little every half second", "The fish only go for enemies, and soak them");
		spell("frostbloom", "Frostbloom", 32, 10, "A flower of ice opens under the enemies, snaps shut and explodes the moment the petals meet.", Magic::frostbloom,
				"3.2 blocks around your aim", "Chills them when it opens", "Explodes after 2 seconds and freezes whoever is still there");
		ultimate("high-tide", "High Tide", "Water spreads over the floor, swirls the enemies together, then breaks over them.", Magic::highTide,
				"6 blocks around your aim", "Drags everyone around in a circle for 2 seconds and soaks them", "Then the wave breaks for heavy damage. Lightning hits soaked enemies harder");
		ultimate("white-silence", "White Silence", "Lights cross the sky, a snowflake grows over the floor and everything stops. Then one clear note breaks all of it.", Magic::whiteSilence,
				"7 blocks around your aim", "Everyone is frozen for 3 seconds", "The note at the end shatters it for heavy damage", "Bosses keep moving but take the hit");

		// ---- Nature ----
		spell("swarm-song", "Swarm Song", 28, 9, "Hum a tune and small creatures fly out of your staff and pester everything.", Magic::swarmSong,
				"Up to 8 enemies near your aim", "Three small stings each, with poison", "They do a little less damage while they're being pestered");
		spell("ember-dandelion", "Ember Dandelion", 30, 10, "Blow a dandelion off your staff. The petals hurt enemies, and take root as flowers that heal.", Magic::dandelion,
				"The petals fly forward at once and burn whoever they reach", "They heal teammates they pass", "The flowers around your aim heal whoever stands beside them for 2.5 seconds");
		spell("toadstool-hop", "Toadstool Hop", 15, 6, "A big mushroom shoots up under your feet and throws you the way you're moving.", Magic::toadstool,
				"Goes the way you're walking, and forward if you stand still", "8 to 12 blocks, further with a rarer weapon", "No fall damage. It doesn't hurt anyone either");
		ultimate("heartwood", "Heartwood", "A tree of light grows, shoots sharp sticks at every enemy around it, and heals whoever stands close.", Magic::heartwood,
				"Stands for 6 seconds where you aim", "Sticks fly at everyone within 9 blocks. Rarer weapons shoot 2 or 3 rounds", "Three heals for teammates within 6 blocks: a big one, then two small ones");

		// ---- Dark ----
		spell("puppet-strings", "Puppet Strings", 32, 11, "Violet threads drop out of the dark, lift the enemies like puppets, make them dance and drop them.", Magic::puppets,
				"Up to 5 enemies near your aim", "They hang in the air for 1.7 seconds and can't act", "The drop hurts. Bosses get the damage but can't be lifted");
		spell("nightstep", "Nightstep", 25, 10, "Sink into your shadow and climb out behind the enemies. They go for the copy of you that stays behind.", Magic::nightstep,
				"Nothing can hurt you while you're under", "Your copy stays for 2 seconds, and enemies near it go after that", "With an Epic or Legendary weapon the copy explodes");
		ultimate("long-night", "The Long Night", "The light goes out. Moths pour in from every side, whirl together, rise, and slam down.", Magic::longNight,
				"6 blocks around your aim", "Everyone inside is cursed while the moths whirl", "The slam hits all of them at once");

		// ---- Arcane ----
		spell("runewheel", "Runewheel", 30, 8, "A magic circle draws itself under the enemies, winds up like a spring and goes off.", Magic::runewheel,
				"3.5 blocks around your aim", "Takes 2.7 seconds, and then hits hard", "Leaves whoever is left exposed: they take more damage");
		spell("ward", "Ward", 25, 12, "A thin round ward in front of you. Enemy shots break on it, and yours go through.", Magic::ward,
				"Lasts 4 seconds and turns with you", "Stops every shot that comes from the front", "Also gives you a small shield for everything else");
		ultimate("grand-seal", "The Grand Seal", "Circles of glowing letters write themselves across the sky. They line up like a lock, and it opens.", Magic::grandSeal,
				"6 blocks around your aim", "Takes 4.4 seconds to line up. Enemies inside are slowed", "Then one enormous beam, the hardest single hit there is");

		// ---- Storm ----
		spell("thunderhead", "Thunderhead", 32, 10, "Breathe out a small cloud. It rains on the enemies, grumbles and lets go.", Magic::thunderhead,
				"3.5 blocks around your aim", "The rain soaks them and hurts a little", "Lightning strikes two of them along the way, and all of them at the end");
		ultimate("eye-of-the-storm", "Eye of the Storm", "Clouds wheel together and reach down. The twister lifts everyone, and then the whole storm lets go.", Magic::eyeOfTheStorm,
				"6 blocks around your aim", "Everyone is lifted and spun for 2.5 seconds, and struck by lightning", "Then it all lets go for heavy damage");

		// ---- Gravity ----
		spell("fall-up", "Fall Up", 32, 11, "Turn gravity over in one spot. Enemies drift up, hang there, and then remember to fall.", Magic::fallUp,
				"3.5 blocks around your aim", "They hang in the air for 2 seconds and can't act", "Landing hurts and slows them. Bosses are too heavy to lift");
		ultimate("worldpull", "Worldpull", "Press the air together until everything nearby starts to circle it, faster and closer. Then it all comes back out.", Magic::worldpull,
				"8 blocks around your aim", "Pulls everyone in for 3 seconds and hurts them a little as they go around", "Then throws them out for heavy damage");

		// ---- Time ----
		spell("echoes", "Echoes", 35, 14, "The last few seconds step out of you and keep shooting at whoever is close while you walk away.", Magic::echoes,
				"1 echo, up to 5 with a Legendary weapon", "They stay where you cast it for 5 seconds", "Each one shoots the enemies nearest to it, about 5 times");
		ultimate("twelve-strikes", "Twelve Strikes", "A clock of light winds itself up and the whole fight stops. At twelve, every blow you saved up lands at once.", Magic::twelveStrikes,
				"7 blocks around your aim", "Enemies stand still for 2.4 seconds", "Half of all the damage they take in that time lands again at the end, on top of the strike itself");

		// ---- Cosmic ----
		spell("constellation", "Constellation", 30, 9, "Pin stars to the air and join the dots. The finished picture falls on the enemies like a net.", Magic::constellation,
				"3.5 blocks around your aim", "The net falls after 2.6 seconds", "Whoever it catches is stuck for 2 seconds");
		ultimate("pocket-galaxy", "Pocket Galaxy", "One spark unfolds into a whole galaxy, with planets on their paths and enemies floating between them.", Magic::pocketGalaxy,
				"6 blocks around your aim", "Enemies float, and planets hit them on the way past", "Then the planets come down, one on each of them");

		// ---- Void ----
		spell("missing-pieces", "Missing Pieces", 32, 11, "Take a few cubes out of the world, enemies and all, until the world snaps back into the gaps.", Magic::missingPieces,
				"Up to 5 enemies near your aim", "They're gone for 1.6 seconds. They can't act, and nobody can hit them", "The snap at the end hurts and leaves them exposed");
		ultimate("broken-sky", "Broken Sky", "Hit the air above the fight and it cracks like a window. The pieces drop, and whatever is behind it notices you.", Magic::brokenSky,
				"6 blocks around your aim", "Pieces drop on one enemy after another for 2 seconds", "Then the hole swallows and spits everything out for heavy damage");

		// ---- Blood ----
		spell("heartbeat", "Heartbeat", 28, 9, "A heart grows and roots itself into the floor. Every beat runs into whoever stands on its veins.", Magic::heartbeat,
				"4 blocks around your aim", "Three beats, and each one hits everybody", "A little of it comes back to you as health");
		ultimate("red-harvest", "Red Harvest", "A blade rises out of the red and swings three times. Then wings burst out of your back, and all the life it took is yours.", Magic::redHarvest,
				"6 blocks around your aim, three swings", "The life it steals is saved up while it swings", "Then you get all of it at once, float, and nothing can hurt you until you land", "If it hit nobody there are no wings");
	}

	// ---- One by one ----

	private static void bubblecatch(Hero hero) {
		Cast cast = begin(hero, "bubblecatch", 4, 3);
		cast.show();
		cast.here(0, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, 1, 1.4F);
		for (int i = 0; i < cast.targets.size(); i++) {
			Mob mob = cast.targets.get(i);
			double catches = 0.72 + i * 0.1, pops = 2.95 + i * 0.11;
			lift(cast, mob, catches, pops, 1.6);
			cast.at(pops, () -> {
				hero.soundAt(mob.position(), SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 2, 0.8F);
				cast.hit(mob, 1.9, Status.SOAKED, 100);
			});
		}
	}

	private static void rootsnare(Hero hero) {
		Cast cast = begin(hero, "rootsnare", 3.5, 5);
		cast.show();
		cast.here(0.1, SoundEvents.AZALEA_LEAVES_PLACE, 1, 0.7F);
		cast.at(0.62, () -> cast.around(3.5).forEach(mob -> {
			cast.hit(mob, 0.6);
			Status.put(mob, Status.ROOT, 32, 1, 0, hero);
		}));
		cast.sound(1.8, SoundEvents.ROOTS_BREAK, 1, 0.7F);
		cast.at(2.15, () -> {
			hero.soundAt(cast.aim, SoundEvents.FLOWERING_AZALEA_BREAK, 1.4F, 0.8F);
			cast.blast(3.5, 1.4, Status.POISON, 80, 0.15, 0.2);
		});
	}

	private static void candleThief(Hero hero) {
		Cast cast = begin(hero, "candle-thief", 4.5, 4);
		cast.show();
		cast.sound(0.3, SoundEvents.CANDLE_AMBIENT, 2, 1);
		cast.at(0.95, () -> cast.targets.forEach(mob -> Status.put(mob, Status.WEAK, 80, 1, 0, hero)));
		cast.here(2.1, SoundEvents.CANDLE_EXTINGUISH, 2, 0.8F);
		for (int i = 0; i < cast.targets.size(); i++) {
			Mob mob = cast.targets.get(i);
			cast.at(2.24 + i * 0.07, () -> {
				cast.hit(mob, 1.8, Status.CURSED, 80);
				hero.soundAt(mob.position(), SoundEvents.PHANTOM_BITE, 0.8F, 0.8F);
			});
		}
	}

	private static void loosePages(Hero hero) {
		Cast cast = new Cast(hero, "loose-pages");
		hero.play(Move.READ);
		double far = new double[] {15, 16.5, 18, 20}[cast.rarity], leaves = 0.36, speed = 15;
		cast.flags = Net.Cast.FREE;
		cast.aim = cast.feet.add(cast.ahead.scale(far));
		Area lane = Area.lane(cast.feet.x, cast.feet.z, hero.player.getYRot(), 1.7, far);
		cast.targets = new ArrayList<>(Spell.inside(hero.world(), lane, cast.feet.y).stream().filter(hero.player::hasLineOfSight).sorted(Comparator.comparingDouble(mob -> mob.distanceToSqr(cast.feet))).limit(8).toList());
		cast.show(-1, 99, 0, List.of());
		cast.here(0, SoundEvents.BOOK_PAGE_TURN, 1, 1.2F);
		cast.here(leaves, SoundEvents.PHANTOM_FLAP, 0.8F, 1.6F);
		for (Mob mob : cast.targets) {
			double there = leaves + Math.max(0, mob.position().subtract(cast.feet).dot(cast.ahead) - 1.5) / speed;
			cast.at(there, () -> {
				cast.hit(mob, 0.8);
				hero.soundAt(mob.position(), SoundEvents.BOOK_PAGE_TURN, 1, 0.8F);
			});
			cast.at(there + 1, () -> {
				cast.hit(mob, 1.4, Status.SLOW, 30);
				hero.soundAt(mob.position(), SoundEvents.AMETHYST_BLOCK_BREAK, 1.2F, 0.6F);
			});
		}
	}

	private static void straySpark(Hero hero) {
		Cast cast = new Cast(hero, "stray-spark");
		hero.play(Move.CAST);
		cast.flags = Net.Cast.FREE | Net.Cast.STAYS;
		Vec3 right = new Vec3(-cast.ahead.z, 0, cast.ahead.x);
		double leaves = 0.4, speed = 4, lasts = 5, left = speed * lasts, time = leaves;
		Vec3 at = cast.feet.add(cast.ahead.scale(0.9)).add(0, 1.3, 0), way = cast.ahead;
		List<Float> path = new ArrayList<>(); // seconds, x, z, and which way the wall faces
		List<double[]> legs = new ArrayList<>();
		corner(cast, right, path, time, at, 0);
		for (int i = 0; i < 24 && left > 0.05; i++) {
			BlockHitResult wall = hero.world().clip(new ClipContext(at, at.add(way.scale(left + 0.45)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, hero.player));
			boolean hit = wall.getType() != HitResult.Type.MISS;
			double far = hit ? Math.max(0, wall.getLocation().distanceTo(at) - 0.45) : left;
			Vec3 next = at.add(way.scale(far));
			legs.add(new double[] {time, time + far / speed, at.x, at.z, next.x, next.z});
			time += far / speed;
			left -= far;
			at = next;
			Vec3 normal = hit ? new Vec3(wall.getDirection().getStepX(), 0, wall.getDirection().getStepZ()) : Vec3.ZERO;
			corner(cast, right, path, time, at, Math.atan2(normal.dot(right), -normal.dot(cast.ahead)));
			if (!hit || normal.lengthSqr() < 0.5) {
				if (hit) {
					break;
				}
				continue;
			}
			way = way.subtract(normal.scale(2 * way.dot(normal))).normalize();
			double when = time;
			Vec3 spot = at;
			cast.at(when, () -> hero.soundAt(spot, SoundEvents.FIREWORK_ROCKET_TWINKLE, 1, 1.4F));
		}
		cast.show(-1, 99, 0, path);
		cast.here(0, SoundEvents.TRIDENT_THUNDER.value(), 0.5F, 2);
		Set<Mob> on = new HashSet<>();
		double y = cast.feet.y;
		cast.during(leaves, leaves + lasts, tick -> {
			double t = leaves + tick / 20.0;
			for (double[] leg : legs) {
				if (t >= leg[0] && t <= leg[1]) {
					double u = leg[1] <= leg[0] ? 0 : (t - leg[0]) / (leg[1] - leg[0]);
					Vec3 ball = new Vec3(leg[2] + (leg[4] - leg[2]) * u, y + 1.3, leg[3] + (leg[5] - leg[3]) * u);
					List<Mob> touched = hero.world().getEntitiesOfClass(Mob.class, AABB.ofSize(ball, 1.6, 2.4, 1.6), Spell::isTarget);
					for (Mob mob : touched) {
						if (on.add(mob)) {
							cast.hit(mob, 1.2);
							hero.soundAt(ball, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.4F, 2);
						}
					}
					on.removeIf(mob -> !touched.contains(mob) && mob.position().distanceTo(ball) > 2.4);
					if (tick % 10 == 0) {
						hero.soundAt(ball, SoundEvents.BEE_LOOP, 0.25F, 2);
					}
					return;
				}
			}
		});
	}

	private static void corner(Cast cast, Vec3 right, List<Float> path, double time, Vec3 at, double faces) {
		Vec3 far = at.subtract(cast.feet);
		path.add((float) time);
		path.add((float) far.dot(right));
		path.add((float) -far.dot(cast.ahead));
		path.add((float) faces);
	}

	private static void secondHand(Hero hero) {
		Cast cast = begin(hero, "second-hand", 3.6, 8);
		cast.show();
		cast.sound(0, SoundEvents.BELL_BLOCK, 0.6F, 1.8F);
		Vec3 right = new Vec3(-cast.ahead.z, 0, cast.ahead.x);
		for (int i = 0; i < 4; i++) {
			cast.sound(0.5 + i * 0.46, SoundEvents.NOTE_BLOCK_HAT.value(), 1.4F, i % 2 == 0 ? 1.2F : 0.9F);
		}
		for (Mob mob : cast.targets) {
			Vec3 off = mob.position().subtract(cast.aim);
			double turn = Math.atan2(off.dot(right), off.dot(cast.ahead)); // twelve is away from the caster, and it goes clockwise
			double part = (turn < 0 ? turn + Math.PI * 2 : turn) / (Math.PI * 2);
			cast.at(0.5 + part * 1.85, () -> {
				cast.hit(mob, 1.3, Status.SLOW, 70);
				Status.put(mob, Status.STUN, 20, 1, 0, hero);
				hero.soundAt(mob.position(), SoundEvents.NOTE_BLOCK_BELL.value(), 0.8F, 1.6F);
			});
		}
	}

	private static void siphon(Hero hero) {
		Cast cast = begin(hero, "siphon", 5, new int[] {2, 2, 3, 4}[look(hero)]);
		cast.show();
		cast.here(0.35, SoundEvents.CHAIN_PLACE, 0.7F, 1.6F);
		for (int i = 0; i < cast.targets.size(); i++) {
			Mob mob = cast.targets.get(i);
			for (double second : new double[] {0.4, 0.95, 1.45, 1.95}) {
				cast.at(second + i * 0.06, () -> {
					float before = mob.getHealth();
					if (cast.hit(mob, 0.55)) {
						drink(hero, before - mob.getHealth(), 0.25F);
						hero.sound(SoundEvents.GENERIC_DRINK.value(), 0.3F, 1.3F);
					}
				});
			}
		}
	}

	/** Part of the damage as health. taken is in game health. */
	private static void drink(Hero hero, float taken, float part) {
		if (taken > 0 && hero.player.getHealth() < hero.player.getMaxHealth()) {
			hero.mend(hero.player, Math.min(60, taken * Formulas.SHOWN * part));
		}
	}

	private static void flameDance(Hero hero) {
		int flames = new int[] {2, 3, 5, 7}[look(hero)];
		Cast cast = begin(hero, "flame-dance", 5, 7);
		cast.show();
		cast.here(0, SoundEvents.FIRECHARGE_USE, 0.8F, 1.3F);
		for (int i = 0; i < flames; i++) {
			int each = i;
			cast.at(2.1 + i * 0.09, () -> {
				if (!cast.targets.isEmpty()) {
					Mob mob = cast.targets.get(each % cast.targets.size());
					hero.soundAt(mob.position(), SoundEvents.BLAZE_SHOOT, 0.6F, 1.2F);
					cast.hit(mob, 1.5, Status.BURN, 60);
				}
			});
		}
	}

	private static void salamander(Hero hero) {
		Cast cast = begin(hero, "salamander", 4.6, 6);
		cast.show();
		cast.here(0.3, SoundEvents.FIRECHARGE_USE, 0.8F, 1.6F);
		for (int i = 0; i < 6; i++) {
			cast.sound(0.6 + i * 0.35, SoundEvents.RABBIT_JUMP, 1.4F, 0.8F);
		}
		Set<Mob> burned = new HashSet<>();
		cast.during(0.9, 2.6, tick -> {
			if (tick % 6 == 0) { // one after another, the way it runs
				cast.around(4.6).stream().filter(mob -> !burned.contains(mob)).findFirst().ifPresent(mob -> {
					burned.add(mob);
					cast.hit(mob, 1.2, Status.BURN, 80);
				});
			}
		});
		cast.at(2.72, () -> {
			hero.soundAt(cast.aim, SoundEvents.FIREWORK_ROCKET_BLAST, 1, 0.8F);
			cast.blast(3, 1.3, Status.BURN, 60, 0.3, 0.2);
		});
		if (cast.rarity == 3) {
			cast.at(2.99, () -> cast.blast(4.8, 0.8, Status.BURN, 60, 0, 0));
		}
	}

	private static void firebird(Hero hero) {
		Cast cast = begin(hero, "firebird", 6, 8);
		cast.show();
		cast.here(0, SoundEvents.FIRE_AMBIENT, 1.5F, 0.8F);
		cast.sound(1.05, SoundEvents.TURTLE_EGG_CRACK, 1.5F, 0.7F);
		cast.sound(1.4, SoundEvents.PHANTOM_FLAP, 1.5F, 0.6F);
		swirl(cast, 2.7, 3.8, 7, 0.1, 0.32);
		cast.at(3.43, () -> cast.blast(6.5, 1.5, Status.BURN, 100, 0, 0));
		cast.at(3.87, () -> {
			hero.soundAt(cast.aim, SoundEvents.GENERIC_EXPLODE.value(), 1.4F, 0.8F);
			cast.blast(6.5, 4.2, Status.BURN, 100, 0.7, 0.45);
		});
	}

	private static void koiPond(Hero hero) {
		Cast cast = begin(hero, "koi-pond", 3.8, 8);
		cast.show();
		cast.sound(0.3, SoundEvents.PLAYER_SPLASH, 1, 1);
		cast.during(0.6, 4, tick -> {
			if (tick % 10 == 0) {
				heal(cast, cast.aim, 3.8, 4 + cast.rarity);
			}
		});
		int fish = new int[] {3, 4, 6, 8}[cast.rarity];
		for (int i = 0; i < fish; i++) {
			int each = i;
			cast.at(1.78 + i * Math.min(0.26, 1.5 / fish), () -> {
				List<Mob> near = cast.around(3.8);
				if (!near.isEmpty()) {
					Mob mob = near.get(each % near.size());
					hero.soundAt(mob.position(), SoundEvents.DOLPHIN_JUMP, 1, 1.2F);
					cast.hit(mob, 1.3, Status.SOAKED, 80);
				}
			});
		}
	}

	private static void frostbloom(Hero hero) {
		Cast cast = begin(hero, "frostbloom", 3.2, 8);
		cast.show();
		cast.sound(0.35, SoundEvents.PLAYER_HURT_FREEZE, 0.7F, 1.5F);
		cast.at(0.9, () -> cast.around(3.2).forEach(mob -> cast.hit(mob, 0.5, Status.CHILL, 60)));
		cast.at(2.16, () -> {
			hero.soundAt(cast.aim, SoundEvents.GLASS_BREAK, 1.5F, 0.8F);
			cast.blast(3.4, 2.4, Status.FREEZE, 24, 0.2, 0.15);
		});
	}

	private static void highTide(Hero hero) {
		Cast cast = begin(hero, "high-tide", 6, 8);
		cast.show();
		cast.sound(0.4, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.5F, 0.6F);
		swirl(cast, 1.1, 3.2, 6.8, 0.3, 0.14);
		cast.during(1.1, 3.2, tick -> {
			if (tick % 14 == 0) {
				cast.around(6.5).forEach(mob -> cast.hit(mob, 0.25, Status.SOAKED, 140));
			}
		});
		cast.at(3.31, () -> {
			hero.soundAt(cast.aim, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2, 0.5F);
			hero.soundAt(cast.aim, SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 0.6F);
			cast.blast(6.5, 4.8, Status.SOAKED, 140, 0.5, 0.5);
		});
	}

	private static void whiteSilence(Hero hero) {
		Cast cast = begin(hero, "white-silence", 7, 8);
		cast.show();
		cast.sound(0.6, SoundEvents.AMETHYST_BLOCK_CHIME, 2, 0.6F);
		cast.at(1.4, () -> {
			hero.soundAt(cast.aim, SoundEvents.PLAYER_HURT_FREEZE, 1.3F, 0.6F);
			cast.around(7).forEach(mob -> Status.put(mob, Status.FREEZE, 54, 1, 0, hero));
		});
		cast.at(4.1, () -> {
			hero.soundAt(cast.aim, SoundEvents.BELL_BLOCK, 2, 1.4F);
			hero.soundAt(cast.aim, SoundEvents.GLASS_BREAK, 2, 0.6F);
			cast.blast(7, 5, Status.CHILL, 100, 0.25, 0.25);
		});
	}

	private static void swarmSong(Hero hero) {
		Cast cast = begin(hero, "swarm-song", 4.5, 8);
		cast.show();
		cast.here(0, SoundEvents.NOTE_BLOCK_FLUTE.value(), 1, 1.2F);
		cast.here(0.3, SoundEvents.NOTE_BLOCK_FLUTE.value(), 1, 1.6F);
		cast.here(0.6, SoundEvents.NOTE_BLOCK_FLUTE.value(), 1, 1.4F);
		cast.sound(1.3, SoundEvents.BEE_LOOP_AGGRESSIVE, 1, 1.2F);
		cast.at(1.5, () -> cast.targets.forEach(mob -> Status.put(mob, Status.WEAK, 40, 1, 0, hero)));
		for (int i = 0; i < cast.targets.size(); i++) {
			Mob mob = cast.targets.get(i);
			for (double second : new double[] {1.65, 2.35, 2.95}) {
				cast.at(second + i * 0.08, () -> {
					cast.hit(mob, 0.75, Status.POISON, 60);
					hero.soundAt(mob.position(), SoundEvents.BEE_STING, 0.5F, 1.3F);
				});
			}
		}
	}

	private static void dandelion(Hero hero) {
		Cast cast = begin(hero, "ember-dandelion", 4.5, 8);
		cast.show();
		cast.here(0, SoundEvents.BREEZE_IDLE_GROUND, 0.8F, 1.6F);
		for (int i = 0; i < cast.targets.size(); i++) {
			Mob mob = cast.targets.get(i);
			cast.at(0.76 + i * 0.1, () -> cast.hit(mob, 1.5, Status.BURN, 40));
		}
		cast.at(0.5, () -> {
			for (ServerPlayer ally : Spell.allies(hero.world(), cast.feet.lerp(cast.aim, 0.5), cast.feet.distanceTo(cast.aim) / 2 + 1)) {
				Vec3 off = ally.position().subtract(cast.feet);
				if (ally != hero.player && Math.abs(off.dot(new Vec3(-cast.ahead.z, 0, cast.ahead.x))) < 2) { // the petals go past them
					hero.mend(ally, 14);
				}
			}
		});
		cast.sound(0.9, SoundEvents.FLOWERING_AZALEA_PLACE, 1.4F, 1.2F);
		cast.during(1, 3.4, tick -> {
			if (tick % 12 == 0) {
				heal(cast, cast.aim, 3.5, 6);
			}
		});
	}

	private static void toadstool(Hero hero) {
		Cast cast = new Cast(hero, "toadstool-hop", hero.heading());
		cast.flags = Net.Cast.FREE | Net.Cast.STAYS;
		cast.aim = cast.feet.add(cast.ahead.scale(7));
		cast.show(-1, 99, 0, List.of());
		hero.play(Move.CAST);
		cast.here(0, SoundEvents.FUNGUS_PLACE, 1.4F, 0.6F);
		double far = 8 + cast.rarity * 1.4, fast = Math.sqrt(far * 0.08 * 0.62); // 45 degrees, about this many blocks
		cast.at(0.42, () -> {
			Vec3 way = hero.heading();
			hero.push(way.scale(fast * 1.25).add(0, fast * 1.15, 0));
			hero.noFallFor(100);
			hero.sound(SoundEvents.SLIME_JUMP, 1.2F, 0.7F);
			hero.sound(SoundEvents.BREEZE_JUMP, 0.8F, 1.2F);
		});
	}

	private static void heartwood(Hero hero) {
		Cast cast = begin(hero, "heartwood", 9, 8);
		cast.show();
		cast.sound(0.3, SoundEvents.ROOTED_DIRT_PLACE, 1.4F, 0.7F);
		cast.sound(1.2, SoundEvents.CHERRY_WOOD_PLACE, 2, 0.5F);
		int rounds = new int[] {1, 1, 2, 3}[cast.rarity];
		double[] volleys = {2.95, 4.3, 5.65}, heals = {3.1, 4.45, 5.8};
		for (int i = 0; i < rounds; i++) {
			double strength = i == 0 ? 1.7 : 1.1;
			int sticks = i == 0 ? 2 : 1;
			for (int j = 0; j < sticks; j++) {
				cast.at(volleys[i] + 0.15 + j * 0.08, () -> {
					hero.soundAt(cast.aim, SoundEvents.CROSSBOW_SHOOT, 1.2F, 0.8F);
					cast.around(9).forEach(mob -> cast.hit(mob, strength, Status.BLEED, 60));
				});
			}
		}
		for (int i = 0; i < heals.length; i++) {
			float amount = i == 0 ? 50 : 14;
			cast.at(heals[i], () -> {
				hero.soundAt(cast.aim, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.5F, 1.2F);
				heal(cast, cast.aim, 6, amount);
			});
		}
	}

	private static void puppets(Hero hero) {
		Cast cast = begin(hero, "puppet-strings", 4.5, 5);
		cast.show();
		cast.sound(0.2, SoundEvents.CHAIN_PLACE, 1, 0.5F);
		for (int i = 0; i < 4; i++) {
			cast.sound(1.5 + i * 0.3, SoundEvents.NOTE_BLOCK_HARP.value(), 1, 0.6F + (i * 5 % 4) * 0.15F);
		}
		for (Mob mob : cast.targets) {
			lift(cast, mob, 1.05, 2.78, 1.8);
			cast.at(2.84, () -> {
				mob.setDeltaMovement(0, -1, 0);
				cast.hit(mob, 2.4, Status.CURSED, 80);
				hero.soundAt(mob.position(), SoundEvents.MACE_SMASH_GROUND, 0.8F, 0.8F);
			});
		}
	}

	private static void nightstep(Hero hero) {
		Cast cast = begin(hero, "nightstep", 5, 5);
		ServerPlayer player = hero.player;
		cast.flags = Net.Cast.STAYS;
		cast.show();
		Vec3 behind = cast.aim.add(cast.ahead.scale(3.9)), to = null;
		for (double back = 0; back < 6 && to == null; back += 0.5) { // the closest open spot, and never through a wall
			Vec3 spot = floor(hero, behind.subtract(cast.ahead.scale(back)).add(0, 1.2, 0));
			boolean open = player.level().noCollision(player, player.getBoundingBox().move(spot.subtract(player.position()).add(0, 0.05, 0)))
					&& player.level().clip(new ClipContext(cast.feet.add(0, 1.2, 0), spot.add(0, 1.2, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
			to = open ? spot : null;
		}
		Vec3 end = to == null ? cast.feet : to;
		cast.here(0.2, SoundEvents.SCULK_CLICKING, 1, 0.6F);
		hero.busyFor(28);
		hero.safeFor(32);
		cast.at(0.45, () -> {
			player.setInvisible(true);
			hero.quietBuff("under", StatBlock.of(Stat.MOVE_SPEED, -95), 20);
			copy(cast, cast.feet, player.getYRot(), 0.45, 2.9);
			for (Mob mob : Spell.around(hero.world(), cast.feet, 14)) {
				Foe.lure(mob, cast.feet, 48);
			}
		});
		cast.at(1.45, () -> {
			player.teleportTo(end.x, end.y, end.z);
			player.setInvisible(false);
			hero.soundAt(end, SoundEvents.ENDERMAN_TELEPORT, 0.8F, 0.6F);
		});
		cast.at(2.9, () -> {
			hero.soundAt(cast.feet, cast.rarity >= 2 ? SoundEvents.GENERIC_EXPLODE.value() : SoundEvents.FIRE_EXTINGUISH, 1, 1.2F);
			if (cast.rarity >= 2) {
				for (Mob mob : Spell.around(hero.world(), cast.feet, 3.2)) {
					Combat.hit(hero, mob, Hit.magic(cast.school, 2.2).push(Spell.away(cast.feet, mob).scale(0.6).add(0, 0.3, 0)).with(Status.CURSED, 80));
				}
			}
		});
	}

	private static void longNight(Hero hero) {
		Cast cast = begin(hero, "long-night", 6, 8);
		cast.show();
		cast.sound(0, SoundEvents.AMBIENT_CAVE.value(), 2, 0.6F);
		cast.sound(0.8, SoundEvents.PHANTOM_AMBIENT, 1.4F, 1.5F);
		cast.sound(2, SoundEvents.PHANTOM_FLAP, 2, 1.8F);
		cast.at(1.8, () -> cast.around(6).forEach(mob -> cast.hit(mob, 0.4, Status.CURSED, 120)));
		cast.at(3.77, () -> {
			hero.soundAt(cast.aim, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.4F, 0.6F);
			cast.blast(6.2, 5.4, Status.WEAK, 100, 0.3, 0.3);
		});
	}

	private static void runewheel(Hero hero) {
		Cast cast = begin(hero, "runewheel", 3.5, 8);
		cast.show();
		cast.sound(0.2, SoundEvents.ENCHANTMENT_TABLE_USE, 1.4F, 0.8F);
		cast.sound(1.7, SoundEvents.BEACON_POWER_SELECT, 1, 1.4F);
		cast.at(2.67, () -> {
			hero.soundAt(cast.aim, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1.3F, 0.7F);
			cast.blast(3.7, 2.9, Status.EXPOSED, 80, 0.2, 0.45);
		});
	}

	private static void ward(Hero hero) {
		Cast cast = new Cast(hero, "ward");
		School held = Gear.held(hero.player).school();
		cast.choices = "school=" + (held == null ? School.ARCANE : held).name().toLowerCase(java.util.Locale.ROOT);
		cast.flags = Net.Cast.FREE | Net.Cast.TURNS;
		cast.show(-1, 99, 0, List.of());
		hero.play(Move.CAST);
		hero.shield(25, 80);
		cast.here(0, SoundEvents.BEACON_ACTIVATE, 0.8F, 1.7F);
		double wide = new double[] {1.25, 1.6, 2, 2.5}[cast.rarity];
		cast.during(0.3, 4.1, tick -> {
			Vec3 ahead = hero.ahead(), middle = hero.player.position().add(0, 1.2, 0).add(ahead.scale(1.7));
			for (Bolt bolt : List.copyOf(Bolt.flying())) {
				Vec3 off = bolt.position().subtract(middle);
				double through = off.dot(ahead);
				// Anything that's about to cross the disc from outside.
				if (bolt.owner() instanceof Mob && bolt.velocity().dot(ahead) < 0 && through > -0.4 && through < 0.6 + bolt.velocity().length() && off.subtract(ahead.scale(through)).length() < wide + 0.3) {
					bolt.swallow();
					hero.soundAt(bolt.position(), SoundEvents.SHIELD_BLOCK.value(), 0.8F, 1.6F);
				}
			}
		});
		cast.here(4.1, SoundEvents.GLASS_BREAK, 0.5F, 1.4F);
	}

	private static void grandSeal(Hero hero) {
		Cast cast = begin(hero, "grand-seal", 6, 8);
		cast.show();
		cast.sound(0.4, SoundEvents.ENCHANTMENT_TABLE_USE, 2, 0.6F);
		cast.sound(2.8, SoundEvents.BEACON_POWER_SELECT, 1.4F, 0.7F);
		cast.sound(3.75, SoundEvents.IRON_DOOR_CLOSE, 1.4F, 0.6F);
		cast.during(1.2, 4.3, tick -> {
			if (tick % 20 == 0) {
				cast.around(6).forEach(mob -> Status.put(mob, Status.SLOW, 30, 1, 0, hero));
			}
		});
		cast.at(4.38, () -> {
			hero.soundAt(cast.aim, SoundEvents.TRIDENT_THUNDER.value(), 1.4F, 0.6F);
			hero.soundAt(cast.aim, SoundEvents.BEACON_ACTIVATE, 2, 0.5F);
			cast.blast(6, 6.5, Status.EXPOSED, 100, 0.2, 0.6);
		});
	}

	private static void thunderhead(Hero hero) {
		Cast cast = begin(hero, "thunderhead", 3.6, 8);
		cast.show();
		cast.here(0, SoundEvents.BREEZE_IDLE_GROUND, 0.8F, 0.8F);
		cast.sound(1.4, SoundEvents.WEATHER_RAIN, 0.6F, 1.4F);
		cast.during(1.5, 3.1, tick -> {
			if (tick % 8 == 0) {
				cast.around(3.6).forEach(mob -> cast.hit(mob, 0.18, Status.SOAKED, 80));
			}
		});
		for (int i = 0; i < 2; i++) {
			int each = i;
			cast.at(i == 0 ? 1.67 : 2.77, () -> {
				List<Mob> near = cast.around(3.6);
				if (!near.isEmpty()) {
					Mob mob = near.get(each % near.size());
					hero.soundAt(mob.position(), SoundEvents.LIGHTNING_BOLT_IMPACT, 0.8F, 1.6F);
					cast.hit(mob, 1);
				}
			});
		}
		cast.at(3.17, () -> {
			hero.soundAt(cast.aim, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.7F, 1.4F);
			cast.blast(3.8, 1.8, null, 0, 0.15, 0.2);
		});
	}

	private static void eyeOfTheStorm(Hero hero) {
		Cast cast = begin(hero, "eye-of-the-storm", 6, 10);
		cast.show();
		cast.sound(0.4, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.6F, 0.6F);
		cast.sound(1.3, SoundEvents.BREEZE_WHIRL, 2, 0.6F);
		for (Mob mob : cast.targets) {
			lift(cast, mob, 1.9, 4.45, 2.6);
		}
		swirl(cast, 1.3, 4.4, 7, 0.34, 0.12);
		for (int i = 0; i < 4; i++) {
			cast.at(2.4 + i * 0.5, () -> {
				hero.soundAt(cast.aim, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.8F, 1.3F);
				cast.around(6.5).forEach(mob -> cast.hit(mob, 0.45));
			});
		}
		cast.at(4.51, () -> {
			hero.soundAt(cast.aim, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.2F, 0.9F);
			cast.blast(6.8, 4.6, null, 0, 0.7, 0.3);
		});
	}

	private static void fallUp(Hero hero) {
		Cast cast = begin(hero, "fall-up", 3.6, 8);
		cast.show();
		cast.sound(0.2, SoundEvents.BEACON_DEACTIVATE, 1, 0.6F);
		for (Mob mob : cast.targets) {
			lift(cast, mob, 0.6, 2.7, 2.3);
			cast.at(2.72, () -> {
				if (!Brain.isSteady(mob)) {
					mob.setDeltaMovement(0, -1.3, 0);
					mob.needsSync = true;
				}
			});
		}
		cast.at(2.88, () -> {
			hero.soundAt(cast.aim, SoundEvents.MACE_SMASH_GROUND, 1.2F, 0.6F);
			cast.targets.forEach(mob -> cast.hit(mob, 2.3, Status.SLOW, 60));
			Crates.around(hero.player, cast.aim, 3.6);
		});
	}

	private static void worldpull(Hero hero) {
		Cast cast = begin(hero, "worldpull", 8, 10);
		cast.show();
		cast.sound(0, SoundEvents.WARDEN_HEARTBEAT, 2, 0.6F);
		cast.sound(1.7, SoundEvents.WARDEN_SONIC_CHARGE, 1.2F, 0.7F);
		swirl(cast, 1.7, 4.3, 9, 0.34, 0.26);
		for (int i = 0; i < 4; i++) {
			cast.at(2.2 + i * 0.5, () -> cast.around(4).forEach(mob -> cast.hit(mob, 0.35)));
		}
		cast.at(4.56, () -> {
			hero.soundAt(cast.aim, SoundEvents.GENERIC_EXPLODE.value(), 1.6F, 0.5F);
			cast.blast(8, 5.2, Status.SLOW, 80, 1.3, 0.6);
		});
	}

	private static void echoes(Hero hero) {
		Cast cast = begin(hero, "echoes", 12, 8);
		cast.flags = Net.Cast.STAYS | Net.Cast.FROZEN;
		cast.show();
		int echoes = new int[] {1, 2, 3, 5}[cast.rarity];
		Vec3 right = new Vec3(-cast.ahead.z, 0, cast.ahead.x);
		float yaw = cast.yaw();
		for (int i = 0; i < 2; i++) { // your own two strikes
			int each = i;
			cast.at(0.8 + i * 0.55, () -> {
				if (!cast.targets.isEmpty()) {
					cast.hit(cast.targets.get(each % cast.targets.size()), 0.9);
				}
			});
			cast.here(0.5 + i * 0.55, SoundEvents.SAND_BREAK, 1, 1.4F);
		}
		for (int i = 0; i < echoes; i++) {
			double side = (i % 2 == 0 ? 1 : -1) * Math.ceil((i + 1) / 2.0), born = 0.75 + i * 0.1;
			Vec3 stand = floor(hero, cast.feet.add(right.scale(side * 1.5)).subtract(cast.ahead.scale(Math.abs(side) * 0.4)).add(0, 1, 0));
			copy(cast, stand, yaw, born, 5.45);
			for (double second = born + 0.5 + i * 0.13; second < 5.2; second += 0.82) {
				cast.at(second + 0.3, () -> cast.targets.stream().filter(Mob::isAlive).filter(mob -> mob.position().distanceTo(stand) < 16).min(Comparator.comparingDouble(mob -> mob.position().distanceTo(stand)))
						.ifPresent(mob -> {
							cast.hit(mob, 0.6);
							hero.soundAt(stand, SoundEvents.SAND_HIT, 1, 1.5F);
						}));
			}
		}
	}

	private static void twelveStrikes(Hero hero) {
		Cast cast = begin(hero, "twelve-strikes", 7, 8);
		cast.show();
		cast.sound(0.5, SoundEvents.BELL_RESONATE, 1.5F, 0.7F);
		Map<Mob, Float> before = new HashMap<>();
		cast.at(2.2, () -> {
			hero.soundAt(cast.aim, SoundEvents.BELL_BLOCK, 2, 0.6F);
			for (Mob mob : cast.around(7)) {
				before.put(mob, mob.getHealth());
				Status.put(mob, Status.STUN, 49, 1, 0, hero);
			}
		});
		for (int i = 0; i < 12; i++) {
			cast.sound(2.3 + i * 0.19, SoundEvents.NOTE_BLOCK_HAT.value(), 1.4F, 0.8F + i * 0.08F);
		}
		cast.at(4.63, () -> {
			hero.soundAt(cast.aim, SoundEvents.BELL_BLOCK, 2, 1);
			hero.soundAt(cast.aim, SoundEvents.GENERIC_EXPLODE.value(), 1, 1.1F);
			before.forEach((mob, health) -> {
				if (mob.isAlive()) {
					float saved = Math.max(0, health - mob.getHealth()) * 0.5F;
					cast.hit(mob, 4.2);
					if (saved > 0 && mob.isAlive()) { // and everything it took meanwhile, half of it again
						Combat.hit(hero, mob, Hit.magic(cast.school, Math.min(8, saved * Formulas.SHOWN / Math.max(1, Gear.held(hero.player).damage()))));
					}
				}
			});
		});
	}

	private static void constellation(Hero hero) {
		Cast cast = begin(hero, "constellation", 3.6, 8);
		cast.show();
		for (int i = 0; i < 6; i++) {
			cast.sound(0.1 + i * 0.2, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.8F + i * 0.18F);
		}
		cast.at(2.61, () -> {
			hero.soundAt(cast.aim, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.6F, 0.7F);
			for (Mob mob : cast.around(3.8)) {
				cast.hit(mob, 2.4);
				Status.put(mob, Status.ROOT, 40, 1, 0, hero);
			}
			Crates.around(hero.player, cast.aim, 3.8);
		});
	}

	private static void pocketGalaxy(Hero hero) {
		Cast cast = begin(hero, "pocket-galaxy", 6, 8);
		cast.show();
		cast.sound(0.2, SoundEvents.AMETHYST_BLOCK_RESONATE, 2, 0.6F);
		cast.sound(0.8, SoundEvents.PORTAL_TRIGGER, 0.4F, 1.6F);
		for (Mob mob : cast.targets) {
			lift(cast, mob, 1.8, 4.3, 1.3);
		}
		swirl(cast, 1.8, 4.2, 6.5, 0.16, 0);
		for (int i = 0; i < cast.targets.size(); i++) {
			Mob mob = cast.targets.get(i);
			for (double second : new double[] {2.41, 3.25}) {
				cast.at(second + (i % 3) * 0.28, () -> cast.hit(mob, 0.8));
			}
			cast.at(4.49 + i * 0.07, () -> {
				hero.soundAt(mob.position(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1, 0.7F);
				cast.hit(mob, 3.9, Status.BURN, 60);
			});
		}
		cast.at(4.5, () -> Crates.around(hero.player, cast.aim, 6));
	}

	private static void missingPieces(Hero hero) {
		Cast cast = begin(hero, "missing-pieces", 4, 5);
		cast.show();
		cast.sound(0.4, SoundEvents.ENDERMAN_TELEPORT, 1, 0.5F);
		for (Mob mob : cast.targets) {
			if (Brain.isSteady(mob)) {
				continue;
			}
			cast.at(0.45, () -> {
				mob.setInvisible(true);
				mob.setPermanentlyInvulnerable(true);
				Status.put(mob, Status.STUN, 36, 1, 0, hero);
			});
			cast.at(2.03, () -> {
				mob.setInvisible(false);
				mob.setPermanentlyInvulnerable(false);
			});
		}
		cast.at(2.07, () -> {
			hero.soundAt(cast.aim, SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 1.5F);
			cast.targets.forEach(mob -> cast.hit(mob, 2.6, Status.EXPOSED, 80));
			Crates.around(hero.player, cast.aim, 3.5);
		});
	}

	private static void brokenSky(Hero hero) {
		Cast cast = begin(hero, "broken-sky", 6, 8);
		cast.show();
		cast.sound(1.05, SoundEvents.GLASS_BREAK, 2, 0.5F);
		for (int i = 0; i < 6; i++) {
			int each = i;
			cast.at(1.95 + i * 0.3, () -> {
				List<Mob> near = cast.around(6);
				if (!near.isEmpty()) {
					Mob mob = near.get(each % near.size());
					hero.soundAt(mob.position(), SoundEvents.GLASS_BREAK, 1.2F, 0.8F);
					cast.hit(mob, 1.2);
				}
			});
		}
		cast.sound(3, SoundEvents.WARDEN_LISTENING_ANGRY, 1.6F, 0.6F);
		swirl(cast, 4.5, 5.5, 7, 0.05, 0.3);
		cast.at(5.76, () -> {
			hero.soundAt(cast.aim, SoundEvents.WARDEN_SONIC_BOOM, 1.2F, 0.7F);
			cast.blast(6.5, 4.8, Status.EXPOSED, 100, 0.8, 0.5);
		});
	}

	private static void heartbeat(Hero hero) {
		Cast cast = begin(hero, "heartbeat", 4, 8);
		cast.show();
		for (double second : new double[] {0.97, 1.72, 2.47}) {
			cast.at(second, () -> {
				hero.soundAt(cast.aim, SoundEvents.WARDEN_HEARTBEAT, 2, 1);
				for (Mob mob : cast.around(4.2)) {
					float before = mob.getHealth();
					if (cast.hit(mob, 0.95, Status.BLEED, 60)) {
						drink(hero, before - mob.getHealth(), 0.06F);
					}
				}
			});
		}
	}

	private static void redHarvest(Hero hero) {
		Cast cast = begin(hero, "red-harvest", 6, 8);
		cast.flags = Net.Cast.FLOATS;
		cast.show();
		cast.sound(0.4, SoundEvents.HONEY_BLOCK_PLACE, 2, 0.5F);
		float[] saved = {0};
		for (double second : new double[] {1.89, 2.74, 3.59}) {
			cast.at(second, () -> {
				hero.soundAt(cast.aim, SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
				for (Mob mob : cast.around(6.2)) {
					float before = mob.getHealth();
					if (cast.hit(mob, 1.9, Status.BLEED, 80)) {
						saved[0] += Math.max(0, before - mob.getHealth()) * Formulas.SHOWN * 0.15F;
					}
				}
				Crates.around(hero.player, cast.aim, 6);
			});
		}
		cast.at(4.2, () -> {
			if (saved[0] <= 0) {
				cast.change("now=misses");
			}
		});
		cast.at(5.35, () -> {
			if (saved[0] > 0) {
				hero.sound(SoundEvents.ELYTRA_FLYING, 0.4F, 1.6F);
				hero.sound(SoundEvents.TOTEM_USE, 0.8F, 0.7F);
				hero.mend(hero.player, Math.min(200, saved[0]));
				hero.safeFor(40);
				hero.noFallFor(80);
				double ground = hero.player.getY();
				hero.repeat(34, tick -> {
					double want = ground + 1.6 * Math.min(1, tick / 10.0), up = (want - hero.player.getY()) * 0.3;
					hero.push(new Vec3(hero.player.getDeltaMovement().x * 0.5, up + 0.07, hero.player.getDeltaMovement().z * 0.5));
				});
			}
		});
	}
}
