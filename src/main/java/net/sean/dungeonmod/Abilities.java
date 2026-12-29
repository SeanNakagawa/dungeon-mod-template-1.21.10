package net.sean.dungeonmod;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Every ability, by id. The weapon in your hand decides left and right click, and your class and skill tree decide
 * the rest. The berserker's and the melee weapons' are real. Everything marked Placeholder is there to test the system and be replaced.
 */
public final class Abilities {
	private static final Map<String, Ability> ALL = new LinkedHashMap<>();
	private static final int RED = 0xF0452F, ARCANE = 0x9B7BFF, FROST = 0x8FE3FF, FIRE = 0xFF7A2A, GREEN = 0x7BE07A, GOLD = 0xFFD35C;

	private static final Map<String, School> SCHOOLS = new java.util.HashMap<>();
	private static final Map<String, List<String>> DETAILS = new java.util.HashMap<>();

	/** Which kind of magic it is, or null. */
	public static School school(String id) {
		return SCHOOLS.get(id);
	}

	/** Exactly what it does, a line at a time, for whoever wants to know more than the short version. */
	public static List<String> details(String id) {
		return DETAILS.getOrDefault(id, List.of());
	}

	static void explain(String id, School school, String... details) {
		if (school != null) {
			SCHOOLS.put(id, school);
		}
		DETAILS.put(id, List.of(details));
	}

	// ---- Right click, by weapon. What they do is in Arms. A weapon that isn't here has none yet. ----

	public static final String FLURRY = "blade_flurry", RUSH = "phantom_rush", CYCLONE = "chain_cyclone", STANCE = "defensive_stance",
			SHATTER = "earthshatter", LANCE = "lance_dash", HOOKS = "hook_arts", HAUL = "hook_and_haul",
			FOCUS = "eagles_focus", VOLLEY = "volley", PIERCING = "piercing_bolt", OVERLOAD = "overload", FAN = "fan_of_bolts", ANCHOR = "anchor_shot", SCOPE = "scope", SIGHTS = "iron_sights", RENDING = "rend_knives", RECALL = "recall", BACKDRAFT = "backdraft", CLUSTER = "cluster_payload";

	static {
		add(Ability.of(FLURRY, "Blade Flurry", "sword", 0xFF6A5A, 0, 160, "A burst of strikes that carries you forward and ends with both blades. Every two that land add a stack of Momentum.", hero -> hero.arms.secondary()));
		add(Ability.of(RUSH, "Phantom Rush", "dash", 0xB79CFF, 0, 140, "Dash the way you're moving, through everyone. They bleed. Again within a second takes you back where you were. It only starts to recharge after that.", hero -> hero.arms.secondary()));
		add(Ability.of(CYCLONE, "Chain Cyclone", "cyclone", 0xE9EDF5, 0, 120, "Hold to spin it up, let go for a wide sweep. The longer you hold, the wider and further.", hero -> hero.arms.secondary()));
		add(Ability.of(STANCE, "Defensive Stance", "shield", 0xBFD8FF, 0, 0, "Hold to block what comes from the front, for as long as your Guard Integrity lasts. Left click while blocking hits back.", hero -> hero.arms.secondary()));
		add(Ability.of(FOCUS, "Eagle's Focus", "eye", 0xFFE9B8, 0, 200, "Aim for 5 seconds: the view closes in, weak points light up, your shots don't stray and headshots do a little more. You're slower. Right click again to stop.", hero -> hero.shots.secondary()));
		add(Ability.of(VOLLEY, "Volley", "arrows", 0xD9E8C8, 0, 100, "A quick fan of nine arrows. Each one finds its own target.", hero -> hero.shots.secondary()));
		add(Ability.of(PIERCING, "Piercing Bolt", "bolt", 0x7FD4FF, 0, 160, "Loads a special bolt. Your next shot hits harder, ignores most armor and goes through everyone in line.", hero -> hero.shots.secondary()));
		add(Ability.of(OVERLOAD, "Overload", "clock", 0xFF9A4A, 0, 280, "4 seconds of firing faster and faster, with extra bolts. Then it has to cool down for a moment.", hero -> hero.shots.secondary()));
		add(Ability.of(FAN, "Fan of Bolts", "arrows", 0xFFC46A, 0, 120, "Hold to cross them and pull back, let go to fling a wall of bolts. The longer you hold, the tighter the spread. It's tightest after 1.5 seconds, and fires by itself after 3.", hero -> hero.shots.secondary()));
		add(Ability.of(ANCHOR, "Anchor Shot", "ring", 0xBFD8FF, 0, 240, "A huge bolt that flies on with up to three enemies stuck on it and knocks everyone else aside. It blows up when it's full, meets a wall or a boss, or after 5 seconds.", hero -> hero.shots.secondary()));
		add(Ability.of(SCOPE, "Scope", "target", 0xE9EDF5, 0, 0, "Right click to look through the scope, and again to stop. Shots go exactly where the reticle is.", hero -> hero.shots.secondary()));
		add(Ability.of(SIGHTS, "Iron Sights", "target", 0xD9C9A8, 0, 0, "Right click to aim down the pistol's own sights, and again to stop.", hero -> hero.shots.secondary()));
		add(Ability.of(RENDING, "Rend", "charge", 0xFF6A5A, 0, 160, "For 5 seconds you throw 15% faster, and everything you throw stays in. Then it all rips back out to you and hits just as hard a second time. Right click again to pull early.", hero -> hero.shots.secondary()));
		add(Ability.of(RECALL, "Recall", "ring", 0xBFE6FF, 0, 0, "Calls the chakram back from wherever it is, a little faster than it left. Everyone on the way gets cut again.", hero -> hero.shots.secondary()));
		add(Ability.of(BACKDRAFT, "Backdraft", "flame", 0xFF7A2A, 0, 150, "One big burst of fire. It throws enemies back and leaves the ground burning.", hero -> hero.shots.secondary()));
		add(Ability.of(CLUSTER, "Cluster Payload", "meteor", 0xFF8A3A, 0, 180, "A grenade that splits into six smaller ones just before it goes off.", hero -> hero.shots.secondary()));
		add(Ability.of(HAUL, "Hook and Haul", "charge", 0xD8DEE8, 0, 120, "Hook the nearest enemy ahead and heave it to your feet, off balance. Each axe takes one. Left click right after goes straight to the slam. Bosses are too heavy, so they pull you in instead.", hero -> hero.arms.secondary()));
		add(Ability.of(SHATTER, "Earthshatter", "meteor", 0xFFB03A, 0, 80, "Slam the ground. It uses up all your Momentum, and every stage makes it wider and harder.", hero -> hero.arms.secondary()));
		add(Ability.of(LANCE, "Lance Dash", "charge", 0xE9D3A8, 0, 120, "Hold to charge. A and D steer. The tip cuts and catches up to five enemies, and you take 20% less damage. Let go to throw them off bleeding, or left click to finish: a few are ripped back into a cut, four or five are a vault. With nobody on it, either one is a stab.", hero -> hero.arms.secondary()));
		add(Ability.of(HOOKS, "Hook Arts", "cyclone", 0xFF6A5A, 0, 0, "Hold, then: let go to guard (65%). Left click links the swords and spins (75%). Ability 1 throws them as a grapple, let go of it to launch (90%). Ability 2 throws an enemy over your shoulder (95%). Your left click hits fill the meter.", hero -> hero.arms.secondary()));
	}

	// ---- Berserker ----

	static {
		add(Ability.of("red_cyclone", "Red Cyclone", "cyclone", 0xFFFFFF, 40, 160, "Spin through everything, dragging it in, then blast it out.", hero -> {
			hero.busyFor(36);
			hero.play(Move.CYCLONE);
			hero.repeat(36, tick -> {
				ServerPlayer player = hero.player;
				ServerLevel level = player.level();
				double angle = tick * 1.7;
				for (int i = 0; i < 3; i++) {
					double a = angle + i * 2.09;
					level.sendParticles(ParticleTypes.FLAME, player.getX() + Math.cos(a) * 2.6, player.getY() + 1, player.getZ() + Math.sin(a) * 2.6, 2, 0.1, 0.1, 0.1, 0.01);
				}
				boolean last = tick == 35;
				if (tick % 3 != 0 && !last) {
					return;
				}
				level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX() + Math.cos(angle) * 1.8, player.getY() + 1.1, player.getZ() + Math.sin(angle) * 1.8, 1, 0, 0, 0, 0);
				hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.5F, last ? 0.7F : 1.4F);
				for (Mob mob : Spell.around(level, player.position(), hero.reach(3.4))) {
					Vec3 out = Spell.away(player.position(), mob);
					Combat.hit(hero, mob, Hit.melee(last ? 1.6 : 0.5).push(last ? out.scale(1.2).add(0, 0.4, 0) : out.scale(-0.12)));
				}
			});
		}));
		add(Ability.of("blood_rage", "Blood Rage", "rage", 0xFFFFFF, 0, 320, "Pay a fifth of your health for damage, speed and healing on hit. Lasts 8 seconds.", hero -> {
			hero.spendHealth(0.2F);
			hero.buff("blood_rage", StatBlock.of(Stat.ATTACK_POWER, 40, Stat.ATTACK_SPEED, 35, Stat.MOVE_SPEED, 20, Stat.LIFESTEAL, 6), 160);
			hero.play(Move.RAGE);
			hero.repeat(160, tick -> {
				if (tick % 2 == 0) {
					hero.world().sendParticles(ParticleTypes.FLAME, hero.player.getX(), hero.player.getY() + 1, hero.player.getZ(), 2, 0.3, 0.5, 0.3, 0.01);
				}
			});
			hero.after(7, () -> {
				hero.sound(SoundEvents.RAVAGER_ROAR, 0.8F, 1.2F);
				hero.world().sendParticles(ParticleTypes.LAVA, hero.player.getX(), hero.player.getY() + 1, hero.player.getZ(), 20, 0.4, 0.6, 0.4, 0);
				for (Mob mob : Spell.around(hero.world(), hero.player.position(), hero.reach(4.5))) {
					Combat.hit(hero, mob, Hit.melee(0.5).push(Spell.away(hero.player.position(), mob).scale(1.1).add(0, 0.3, 0)));
				}
			});
		}));
		add(Ability.ultimate("worldbreaker", "Worldbreaker", "worldbreaker", 0xFFFFFF, "Front flip into the ground. Three shockwaves.", hero -> {
			hero.play(Move.LEAP);
			hero.sound(SoundEvents.PLAYER_ATTACK_CRIT, 1, 0.6F);
			hero.whenLanded(55, () -> {
				hero.play(Move.LAND);
				hero.safeFor(15);
				Vec3 center = hero.player.position();
				for (int wave = 0; wave < 3; wave++) {
					int step = wave;
					hero.after(1 + wave * 5, () -> {
						double radius = hero.reach(3.5 + step * 2);
						hero.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 1 - step * 0.12F);
						if (step == 0) {
							hero.world().sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y + 0.5, center.z, 1, 0, 0, 0, 0);
						}
						groundBurst(hero.world(), center, radius, 60);
						for (Mob mob : Spell.around(hero.world(), center, radius)) {
							Combat.hit(hero, mob, Hit.melee(step == 0 ? 4.5 : 1.5).push(Spell.away(center, mob).scale(0.4).add(0, step == 0 ? 0.9 : 0.35, 0)));
						}
					});
				}
			});
		}));
		add(Ability.of("axe_throw", "Axe Throw", "bolt", RED, 25, 120, "Placeholder. A spinning axe that leaves enemies bleeding.", hero -> {
			hero.play(Move.SLASH_RIGHT);
			hero.sound(SoundEvents.TRIDENT_THROW.value(), 1, 0.8F);
			Bolt.from(hero.player).speed(1.3).size(0.6).range(18).pierce(4).color(0xD9DEE8).trail(ParticleTypes.SWEEP_ATTACK)
					.onHit((mob, far) -> Combat.hit(hero, (Mob) mob, Hit.melee(1.4).with(Status.BLEED, 80, 2))).fire(hero.look());
		}));
		add(Ability.of("war_cry", "War Cry", "buff", GOLD, 0, 360, "Placeholder. You and nearby allies get a shield and hit harder for 6 seconds.", hero -> {
			hero.play(Move.RAGE);
			hero.sound(SoundEvents.RAID_HORN.value(), 3, 1.4F);
			Spell.ripple(hero.world(), hero.player.position(), 6, GOLD);
			for (ServerPlayer ally : Spell.allies(hero.world(), hero.player.position(), 8)) {
				hero.ward(ally, 30, 120);
				Hero.of(ally).buff("war_cry", StatBlock.of(Stat.ATTACK_POWER, 20, Stat.ARCANA, 20, Stat.DEADEYE, 20), 120);
			}
		}));
		add(Ability.ultimate("endless_rage", "Endless Rage", "rage", 0xFFB0A0, "Placeholder. 10 seconds of huge damage and lifesteal.", hero -> {
			hero.play(Move.RAGE);
			hero.sound(SoundEvents.RAVAGER_ROAR, 1, 0.8F);
			hero.buff("endless_rage", StatBlock.of(Stat.ATTACK_POWER, 100, Stat.ATTACK_SPEED, 50, Stat.LIFESTEAL, 12, Stat.BRUTE, 40), 200);
		}));

		// ---- Mage, all placeholders ----

		add(Ability.of("frost_field", "Frost Field", "zone", FROST, 35, 180, "Placeholder. Freezing ground where you aim. Enemies slow down, then freeze solid.", hero -> {
			hero.play(Move.CAST);
			Vec3 at = Spell.aimedGround(hero, 20);
			hero.soundAt(at, SoundEvents.GLASS_BREAK, 1, 0.6F);
			Spell.zone(hero, at, 4, 100, 12, FROST, pulse -> {
				for (Mob mob : Spell.around(hero.world(), at, 4)) {
					Combat.hit(hero, mob, Hit.magic(School.WATER, 0.35).with(Status.CHILL, 60));
				}
			});
		}));
		add(Ability.of("arcane_shield", "Arcane Shield", "shield", ARCANE, 30, 240, "Placeholder. A shield for 8 seconds. Mending makes it bigger.", hero -> {
			hero.play(Move.CAST);
			hero.sound(SoundEvents.BEACON_ACTIVATE, 0.7F, 1.8F);
			hero.shield(45, 160);
		}));
		add(Ability.ultimate("starfall", "Starfall", "meteor", FIRE, "Placeholder. Stars crash down where you aim and set everything on fire.", hero -> {
			hero.play(Move.CAST);
			Vec3 center = Spell.aimedGround(hero, 26);
			for (int i = 0; i < 9; i++) {
				double a = i * 2.4, r = Math.sqrt(i / 9.0) * 6;
				Vec3 at = center.add(Math.cos(a) * r, 0, Math.sin(a) * r);
				hero.after(i * 4, () -> {
					Net.mark(hero.world(), Area.circle(at.x, at.z, 2.8), at.y, 14, Net.OWN, true);
					hero.after(14, () -> {
						for (double h = 0; h < 8; h += 0.5) {
							hero.world().sendParticles(ParticleTypes.FLAME, at.x + h * 0.3, at.y + h, at.z, 2, 0.1, 0.1, 0.1, 0);
						}
						hero.world().sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.5, at.z, 2, 0.6, 0.2, 0.6, 0);
						hero.soundAt(at, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1.5F, 0.7F);
						for (Mob mob : Spell.around(hero.world(), at, 2.8)) {
							Combat.hit(hero, mob, Hit.magic(School.FIRE, 2.2).push(new Vec3(0, 0.35, 0)).with(Status.BURN, 80, 2));
						}
					});
				});
			}
		}));
		add(Ability.of("chain_spark", "Chain Spark", "beam", 0xFFF27A, 30, 120, "Placeholder. Lightning that jumps between five enemies.", hero -> {
			hero.play(Move.CAST);
			hero.sound(SoundEvents.TRIDENT_THUNDER.value(), 0.5F, 1.9F);
			Bolt.from(hero.player).speed(3).range(24).color(0xFFF27A).onHit((mob, far) -> Spell.chain(hero.world(), (Mob) mob, hero.jumps(4), 7, 0xFFF27A,
					next -> Combat.hit(hero, next, Hit.magic(School.STORM, 1.3)))).fire(hero.look());
		}));
		add(Ability.of("blink", "Blink", "dash", ARCANE, 25, 120, "Placeholder. Vanish and appear a few blocks ahead.", hero -> {
			ServerPlayer player = hero.player;
			Vec3 from = player.position(), ahead = hero.ahead();
			double free = 0;
			while (free < 7 && player.level().noCollision(player, player.getBoundingBox().move(ahead.scale(free + 0.5)))) {
				free += 0.5;
			}
			Vec3 to = from.add(ahead.scale(free));
			player.level().sendParticles(ParticleTypes.REVERSE_PORTAL, from.x, from.y + 1, from.z, 30, 0.3, 0.6, 0.3, 0.05);
			player.teleportTo(to.x, to.y, to.z);
			player.level().sendParticles(ParticleTypes.REVERSE_PORTAL, to.x, to.y + 1, to.z, 30, 0.3, 0.6, 0.3, 0.05);
			hero.sound(SoundEvents.ENDERMAN_TELEPORT, 0.8F, 1.3F);
			hero.safeFor(6);
		}));
		add(Ability.ultimate("blood_beam", "Crimson Ray", "beam", 0xD0213A, "Placeholder. Blood magic: a beam that burns your health to melt theirs.", hero -> {
			hero.play(Move.CAST_LONG);
			hero.busyFor(50);
			hero.repeat(50, tick -> {
				if (tick % 4 == 0) {
					hero.spendHealth(0.01F);
					hero.sound(SoundEvents.WARDEN_HEARTBEAT, 0.8F, 1.5F);
				}
				if (tick % 2 == 0) {
					Spell.beam(hero, 22, 1, 0xD0213A, mob -> Combat.hit(hero, mob, Hit.magic(School.BLOOD, 0.45)));
				}
			});
		}));

		// ---- Marksman, all placeholders ----

		add(Ability.of("multishot", "Multishot", "arrows", GREEN, 25, 120, "Placeholder. Five arrows in a fan.", hero -> {
			hero.play(Move.SHOOT);
			hero.sound(SoundEvents.ARROW_SHOOT, 1, 1.1F);
			for (Vec3 way : Spell.fan(hero.look(), 5, 28)) {
				Bolt.from(hero.player).speed(2.2).range(40).color(0xE8F7D0)
						.onHit((mob, far) -> Combat.hit(hero, (Mob) mob, Hit.projectile(0.9, far).push(hero.look().scale(0.25)))).fire(way);
			}
		}));
		add(Ability.of("mark_target", "Mark Target", "target", 0xFF5AC8, 20, 200, "Placeholder. An arrow that makes its target take a quarter more damage from everyone.", hero -> {
			hero.play(Move.SHOOT);
			hero.sound(SoundEvents.SPYGLASS_USE, 1, 1.2F);
			Bolt.from(hero.player).speed(3).range(60).color(0xFF5AC8)
					.onHit((mob, far) -> Combat.hit(hero, (Mob) mob, Hit.projectile(0.5, far).with(Status.EXPOSED, 160))).fire(hero.look());
		}));
		add(Ability.ultimate("arrow_storm", "Arrow Storm", "zone", GREEN, "Placeholder. Arrows rain where you aim for 5 seconds.", hero -> {
			hero.play(Move.SHOOT);
			Vec3 at = Spell.aimedGround(hero, 40);
			double far = at.distanceTo(hero.player.position());
			Spell.zone(hero, at, 5.5, 100, 8, GREEN, Net.HEAL, pulse -> {
				hero.soundAt(at, SoundEvents.ARROW_HIT, 1, 0.8F + pulse % 3 * 0.2F);
				hero.world().sendParticles(ParticleTypes.CRIT, at.x, at.y + 3, at.z, 40, 2.5, 1.5, 2.5, 0.05);
				for (Mob mob : Spell.around(hero.world(), at, 5.5)) {
					Combat.hit(hero, mob, Hit.projectile(0.7, far));
				}
			});
		}));
		add(Ability.of("backstep", "Backstep", "dash", GREEN, 10, 100, "Placeholder. Leap back, leaving arrows behind.", hero -> {
			hero.push(hero.ahead().scale(-1.1).add(0, 0.42, 0));
			hero.safeFor(8);
			hero.noFallFor(40);
			hero.sound(SoundEvents.ARROW_SHOOT, 1, 1.4F);
			for (Vec3 way : Spell.fan(hero.ahead().add(0, -0.15, 0), 3, 30)) {
				Bolt.from(hero.player).speed(2).range(16).color(0xE8F7D0).onHit((mob, far) -> Combat.hit(hero, (Mob) mob, Hit.projectile(0.8, far))).fire(way);
			}
		}));
		add(Ability.ultimate("dead_calm", "Dead Calm", "target", GOLD, "Placeholder. 8 seconds of sure crits and perfect aim.", hero -> {
			hero.sound(SoundEvents.BEACON_POWER_SELECT, 1, 1.5F);
			Spell.ripple(hero.world(), hero.player.position(), 3, GOLD);
			hero.buff("dead_calm", StatBlock.of(Stat.CRIT_CHANCE, 75, Stat.CRIT_DAMAGE, 50, Stat.DEADEYE, 100, Stat.ATTACK_SPEED, 40), 160);
		}));

		add(Ability.of("deadmans_reel", "Deadman's Reel", "charge", GOLD, 35, 280, "A harpoon that drags everyone it hits to you, straight into a handcannon.", Abilities::reel));

		// ---- Picking someone first ----

		add(Ability.aimed("empower", "Empower", "buff", 0x5AB4FF, 40, 300, Aim.Side.ALLY, 30, "Placeholder. Pick a teammate: 30% more damage and faster cooldowns for 8 seconds, and a heal.", (hero, target) -> {
			ServerPlayer ally = (ServerPlayer) target;
			hero.play(Move.CAST);
			Spell.zap(hero.world(), hero.hand(), ally.getBoundingBox().getCenter(), 0x5AB4FF);
			Spell.ripple(hero.world(), ally.position(), 2, 0x5AB4FF);
			hero.soundAt(ally.position(), SoundEvents.BEACON_POWER_SELECT, 1, 1.5F);
			hero.mend(ally, 30);
			Hero.of(ally).buff("empower", StatBlock.of(Stat.DAMAGE, 30, Stat.COOLDOWN, 20), 160);
		}));
		add(Ability.aimed("doom", "Doom", "skull", 0xFF4A4A, 25, 260, Aim.Side.ENEMY, 34, "Placeholder. Pick an enemy: it's cursed and exposed for 8 seconds, wherever it goes.", (hero, target) -> {
			hero.play(Move.CAST);
			Spell.zap(hero.world(), hero.hand(), target.getBoundingBox().getCenter(), School.DARK.color);
			hero.soundAt(target.position(), SoundEvents.WITHER_SHOOT, 0.7F, 0.7F);
			Combat.hit(hero, (Mob) target, Hit.magic(School.DARK, 0.8).with(Status.CURSED, 160));
			Status.put(target, Status.EXPOSED, 160, 1, 0, hero);
		}));

		// ---- Orbs, on the Extra button while one floats around you ----

		add(Ability.of("mending_burst", "Mending Burst", "heart", GREEN, 40, 300, "All three fly out to heal and shield your allies.", hero -> hero.orbs.burst()));
		add(Ability.of("ward_dome", "Ward Dome", "shield", 0x7FD4FF, 30, 320, "4 seconds where nothing shot at you gets through.", hero -> hero.orbs.ward()));
		add(Ability.of("sting_swarm", "Sting Swarm", "bolt", 0xFF5AC8, 30, 200, "Each one jumps between three enemies.", hero -> hero.orbs.swarm()));
		add(Ability.of("ring_storm", "Ring Storm", "zone", 0xFFB43C, 45, 240, "They whirl up in front of you, then shoot out one after another.", hero -> hero.orbs.storm()));
		// Right click for weapons with their own way of casting.
	}

	/** Out to 30 blocks, through everyone, back with everyone, and then the handcannon. */
	private static void reel(Hero hero) {
		final int out = 10, most = 26;
		ServerPlayer player = hero.player;
		ServerLevel level = player.level();
		Vec3 start = hero.hand(), end = Spell.straight(hero, REEL_RANGE), way = hero.look();
		java.util.List<Mob> caught = new java.util.ArrayList<>();
		Prop head = new Prop(level, ModItems.JAVELIN, Net.Prop.POINT).size(1.3);
		int key = -player.getId() * 4 - 2;
		boolean[] done = {false};
		Vec3[] tip = {start};
		hero.play(Move.THROW);
		hero.busyFor(out + most);
		hero.sound(SoundEvents.CROSSBOW_SHOOT, 1, 0.6F);
		hero.repeat(out + most, tick -> {
			if (done[0]) {
				return;
			}
			if (tick < out) {
				Vec3 next = start.lerp(end, (tick + 1) / (double) out), from = tip[0];
				for (Mob mob : level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(from, next).inflate(1.5), Spell::isTarget)) {
					if (!caught.contains(mob) && mob.getBoundingBox().inflate(0.6).clip(from, next).isPresent()) {
						caught.add(mob);
						Combat.hit(hero, mob, Hit.projectile(0.8, mob.distanceTo(player)));
						Status.put(mob, Status.STUN, out + most + 10, 1, 0, hero);
						hero.soundAt(mob.position(), SoundEvents.TRIDENT_HIT, 1, 0.8F);
					}
				}
				tip[0] = next;
				if (tick == out - 1) {
					hero.play(Move.PULL);
					hero.soundAt(next, SoundEvents.CHAIN_PLACE, 1, 0.7F);
				}
			} else {
				double part = Math.min(1, (tick - out + 1) / 12.0);
				tip[0] = end.lerp(hero.hand().add(way.scale(1.5)), part * part);
				boolean here = part >= 1;
				for (Mob mob : caught) {
					if (!mob.isAlive() || Brain.isSteady(mob)) {
						continue;
					}
					Vec3 to = player.position().subtract(mob.position());
					double left = Math.hypot(to.x, to.z) - 2.6;
					if (left > 0) {
						Vec3 step = new Vec3(to.x, to.y, to.z).normalize().scale(Math.min(left, 0.6 + (tick - out) * 0.35));
						if (level.noCollision(mob, mob.getBoundingBox().move(step))) {
							mob.setPos(mob.position().add(step));
						} else if (level.noCollision(mob, mob.getBoundingBox().move(step.x, 0.6, step.z))) {
							mob.setPos(mob.position().add(step.x, 0.6, step.z));
						}
						mob.needsSync = true;
						here &= left < 1.2;
					}
				}
				if (tick % 2 == 0) {
					hero.sound(SoundEvents.CHAIN_STEP, 0.8F, 1.2F + (tick - out) * 0.05F);
				}
				if (tick == out + 6) {
					hero.play(Move.OFF_HAND_GUN); // drawn before they arrive
				}
				if (here || tick == out + most - 1) {
					done[0] = true;
					head.remove();
					reelBlast(hero, caught);
					return;
				}
			}
			head.move(tip[0], way);
			Net.line(level, key, hero.hand(), tip[0], 0.05, 0xFF8C8F9A, 2);
		});
	}

	private static void reelBlast(Hero hero, java.util.List<Mob> caught) {
		Vec3 muzzle = hero.player.getEyePosition().add(hero.ahead().scale(1.4)).add(0, -0.4, 0), ahead = hero.ahead();
		hero.world().sendParticles(ParticleTypes.EXPLOSION_EMITTER, muzzle.x + ahead.x, muzzle.y, muzzle.z + ahead.z, 1, 0, 0, 0, 0);
		hero.world().sendParticles(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z, 20, 0.4, 0.3, 0.4, 0.08);
		hero.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.3F, 0.9F);
		java.util.Set<Mob> hit = new java.util.LinkedHashSet<>(caught);
		hit.addAll(Spell.around(hero.world(), hero.player.position().add(ahead.scale(2)), 2.5)); // anyone else standing there too
		for (Mob mob : hit) {
			Status.end(mob, Status.STUN);
			if (mob.isAlive() && mob.distanceTo(hero.player) < 7) {
				Combat.hit(hero, mob, Hit.projectile(4, 0).push(Spell.away(hero.player.position(), mob).scale(1.1).add(0, 0.4, 0)));
			}
		}
		hero.push(ahead.scale(-0.85).add(0, 0.32, 0)); // the kick, which never hurts
		hero.noFallFor(60);
	}

	static final double REEL_RANGE = 30;

	static {
		Magic.register();
		Assassin.abilities();
		Vanguard.abilities();
	}

	private Abilities() {
	}

	static Ability add(Ability ability) {
		ALL.put(ability.id(), ability);
		return ability;
	}

	public static Ability get(String id) {
		return ALL.get(id);
	}

	public static List<Ability> all() {
		return List.copyOf(ALL.values());
	}

	/** Right click with this weapon, or null. Only the main hand decides. */
	public static Ability secondary(Gear.Weapon weapon) {
		if (weapon == Gear.FISTS) {
			return null; // bare hands beside an orb
		}
		if (Casts.secondary(weapon) != null) {
			return ALL.get(Casts.secondary(weapon));
		}
		return switch (weapon.type()) {
			case SHORTSWORD -> ALL.get(FLURRY);
			case DAGGER -> ALL.get(RUSH);
			case CHAIN -> ALL.get(CYCLONE);
			case LONGSWORD -> ALL.get(STANCE);
			case AXE -> ALL.get(HAUL);
			case HAMMER -> ALL.get(SHATTER);
			case SPEAR -> ALL.get(LANCE);
			case HOOKS -> ALL.get(HOOKS);
			case LONGBOW -> ALL.get(FOCUS);
			case SHORTBOW -> ALL.get(VOLLEY);
			case CROSSBOW -> ALL.get(PIERCING);
			case REPEATER -> ALL.get(OVERLOAD);
			case HANDBOWS -> ALL.get(FAN);
			case BALLISTA -> ALL.get(ANCHOR);
			case RIFLE -> ALL.get(SCOPE);
			case PISTOL -> ALL.get(SIGHTS);
			case KNIFE, TOMAHAWK, JAVELIN -> ALL.get(RENDING);
			case CHAKRAM -> ALL.get(RECALL);
			case BELLOWS -> ALL.get(BACKDRAFT);
			case MORTAR -> ALL.get(CLUSTER);
			default -> null;
		};
	}

	static void groundBurst(ServerLevel level, Vec3 center, double radius, int count) {
		BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE_TILES.defaultBlockState());
		for (int i = 0; i < count; i++) {
			double a = Math.PI * 2 * i / count;
			level.sendParticles(dust, center.x + Math.cos(a) * radius, center.y + 0.2, center.z + Math.sin(a) * radius, 3, 0.15, 0.3, 0.15, 0.2);
		}
	}
}
