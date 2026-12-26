package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Magic weapons with their own way of casting. A staff, wand, tome or catalyst without one of these does what its type does in
 * Arsenal. With one, left click is its own. The weapon says which by id, so any item can use any of them.
 *
 * To make a new magic weapon: a line in ALL with what left click does, and an item in ModItems.
 * Everything here is a placeholder that shows what its school feels like, one weapon for each.
 */
public final class Casts {
	/** step counts up while they keep attacking. Returns the ticks until the next one. */
	public interface Primary {
		int cast(Hero hero, Gear.Weapon weapon, int step);
	}

	/** secondary is the ability right click has with it, or null. */
	public record Cast(String id, String description, Primary primary, String secondary) {
	}

	private static final Map<String, Cast> ALL = new LinkedHashMap<>();
	private static final Map<Hero, List<Vec3>> RUNES = new WeakHashMap<>();

	private static void add(String id, String description, Primary primary) {
		add(id, description, primary, null);
	}

	static void add(String id, String description, Primary primary, String secondary) {
		ALL.put(id, new Cast(id, description, primary, secondary));
	}

	/** What right click does with this weapon, if it has something of its own. */
	static String secondary(Gear.Weapon weapon) {
		Cast cast = get(weapon.cast());
		return cast == null ? null : cast.secondary();
	}

	/** Null for an empty id. */
	public static Cast get(String id) {
		return ALL.get(id);
	}

	private Casts() {
	}

	static {
		// ---- Fire: lobs that leave the ground burning ----
		add("ember", "Lobs embers that burst and leave the ground burning.", (hero, weapon, step) -> {
			hero.play(Move.CAST);
			hero.sound(SoundEvents.BLAZE_SHOOT, 0.6F, 1.2F);
			Bolt.from(hero.player).speed(1.15).size(0.5).range(34).gravity(0.035).color(School.FIRE.color).trail(ParticleTypes.FLAME).onEnd(at -> {
				hero.soundAt(at, SoundEvents.FIRECHARGE_USE, 0.9F, 0.8F);
				hero.world().sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.2, at.z, 8, 0.4, 0.1, 0.4, 0);
				for (Mob mob : Spell.around(hero.world(), at, 2.6)) {
					Combat.hit(hero, mob, Hit.magic(School.FIRE, 1).using(weapon).push(Spell.away(at, mob).scale(0.2).add(0, 0.12, 0)).with(Status.BURN, 60));
				}
				Spell.zone(hero, floor(hero, at), 1.8, 50, 10, School.FIRE.color, pulse -> {
					for (Mob mob : Spell.around(hero.world(), at, 1.8)) {
						Combat.hit(hero, mob, Hit.magic(School.FIRE, 0.1).using(weapon).with(Status.BURN, 40));
					}
				});
			}).fire(hero.look().add(0, 0.12, 0));
			return Arsenal.swing(hero, weapon);
		});

		// ---- Water: waves that push and soak, and every third one freezes ----
		add("tide", "Sends waves along the floor that push and soak. Every third one is ice.", (hero, weapon, step) -> {
			boolean ice = step % 3 == 2;
			hero.play(Move.CAST);
			hero.sound(ice ? SoundEvents.GLASS_BREAK : SoundEvents.GENERIC_SPLASH, 0.6F, ice ? 0.8F : 1.4F);
			Vec3 from = hero.player.position(), ahead = hero.ahead(), side = new Vec3(-ahead.z, 0, ahead.x);
			Set<Mob> done = new HashSet<>();
			hero.repeat(11, tick -> {
				Vec3 at = from.add(ahead.scale(1.2 + tick * 1.25));
				for (double across = -1.8; across <= 1.8; across += 0.45) {
					Vec3 spot = at.add(side.scale(across));
					hero.world().sendParticles(ice ? ParticleTypes.SNOWFLAKE : ParticleTypes.SPLASH, spot.x, spot.y + 0.3, spot.z, ice ? 2 : 4, 0.1, 0.3, 0.1, 0.02);
				}
				hero.world().sendParticles(new DustParticleOptions(School.WATER.color, 1.6F), at.x, at.y + 0.5, at.z, 6, Math.abs(side.x) * 1.2, 0.25, Math.abs(side.z) * 1.2, 0);
				for (Mob mob : Spell.around(hero.world(), at, 2)) {
					if (done.add(mob)) {
						Hit hit = Hit.magic(School.WATER, 1).using(weapon).push(ahead.scale(0.45).add(0, 0.1, 0));
						Combat.hit(hero, mob, ice ? hit.with(Status.CHILL, 80, 2) : hit.with(Status.SOAKED, 120));
					}
				}
			});
			return Arsenal.swing(hero, weapon);
		});

		// ---- Nature: grows along the floor, poisons, and is kind to friends ----
		add("thorns", "Thorns grow along the floor in front of you. They poison enemies and mend teammates.", (hero, weapon, step) -> {
			hero.play(Move.CAST);
			hero.sound(SoundEvents.AZALEA_LEAVES_BREAK, 1.2F, 0.8F);
			Vec3 from = hero.player.position(), ahead = hero.ahead();
			Set<Object> done = new HashSet<>();
			BlockParticleOption leaves = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.AZALEA_LEAVES.defaultBlockState());
			hero.repeat(13, tick -> {
				Vec3 at = from.add(ahead.scale(1.5 + tick)).add(new Vec3(-ahead.z, 0, ahead.x).scale(Math.sin(tick * 1.1) * 0.5));
				hero.world().sendParticles(leaves, at.x, at.y + 0.3, at.z, 10, 0.25, 0.35, 0.25, 0.02);
				hero.world().sendParticles(new DustParticleOptions(0x4F9A3A, 1.5F), at.x, at.y + 0.5, at.z, 3, 0.1, 0.4, 0.1, 0);
				for (Mob mob : Spell.around(hero.world(), at, 1.4)) {
					if (done.add(mob)) {
						Combat.hit(hero, mob, Hit.magic(School.NATURE, 1).using(weapon).push(new Vec3(0, 0.25, 0)).with(Status.POISON, 80));
					}
				}
				for (ServerPlayer ally : Spell.allies(hero.world(), at, 1.6)) {
					if (ally != hero.player && done.add(ally)) {
						hero.mend(ally, 6);
					}
				}
			});
			return Arsenal.swing(hero, weapon);
		});

		// ---- Dark: a leash that drinks ----
		add("siphon", "Hold it to drain the enemy you look at. Some of it comes back as health.", (hero, weapon, step) -> {
			Mob target = Aim.find(hero.player, Aim.Side.ENEMY, weapon.type().reach + 3) instanceof Mob mob ? mob : null;
			if (hero.count("siphon", 5)) {
				hero.play(Move.CAST);
				hero.sound(SoundEvents.SOUL_ESCAPE.value(), 1, 0.8F);
			}
			if (target == null) {
				Vec3 at = hero.hand();
				hero.world().sendParticles(ParticleTypes.SOUL, at.x, at.y, at.z, 1, 0.1, 0.1, 0.1, 0.02);
				return Arsenal.swing(hero, weapon);
			}
			Vec3 to = target.getBoundingBox().getCenter();
			Net.line(hero.world(), -hero.player.getId() * 4 - 3, hero.hand(), to, 0.09, 0xFF000000 | School.DARK.color, 6);
			Vec3 mid = to.lerp(hero.hand(), hero.player.getRandom().nextDouble());
			hero.world().sendParticles(ParticleTypes.SOUL, mid.x, mid.y, mid.z, 1, 0.05, 0.05, 0.05, 0.01);
			Hit hit = Hit.magic(School.DARK, 1).using(weapon);
			Combat.hit(hero, target, step % 8 == 7 ? hit.with(Status.CURSED, 100) : hit);
			hero.receive(hero.player.getMaxHealth() * 0.004F, hero);
			return Arsenal.swing(hero, weapon);
		});

		// ---- Arcane: draw runes, then set them all off ----
		add("runes", "Every shot leaves a rune where it lands. The third one links them and sets them all off.", (hero, weapon, step) -> {
			hero.play(Move.STAB_RIGHT);
			hero.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.9F + step % 3 * 0.25F);
			List<Vec3> runes = RUNES.computeIfAbsent(hero, key -> new ArrayList<>());
			Bolt.from(hero.player).speed(1.8).size(0.3).range(28).color(School.ARCANE.color).onHit((mob, far) -> Combat.hit(hero, (Mob) mob, Hit.magic(School.ARCANE, 0.5).using(weapon)))
					.onEnd(at -> {
						Vec3 ground = floor(hero, at);
						runes.add(ground);
						Net.mark(hero.world(), Area.ring(ground.x, ground.z, 0.6F, 0.9F), ground.y, 120, Net.OWN, false);
						if (runes.size() < 3) {
							return;
						}
						List<Vec3> all = List.copyOf(runes);
						runes.clear();
						for (int i = 0; i < all.size(); i++) {
							Net.line(hero.world(), 0, all.get(i).add(0, 0.2, 0), all.get((i + 1) % all.size()).add(0, 0.2, 0), 0.08, 0xFF000000 | School.ARCANE.color, 14);
						}
						hero.after(8, () -> {
							Set<Mob> done = new HashSet<>();
							for (Vec3 rune : all) {
								Spell.ripple(hero.world(), rune, 2.6, School.ARCANE.color);
								hero.soundAt(rune, SoundEvents.AMETHYST_BLOCK_BREAK, 1.2F, 0.6F);
								for (Mob mob : Spell.around(hero.world(), rune, 2.8)) {
									Combat.hit(hero, mob, Hit.magic(School.ARCANE, done.add(mob) ? 1.8 : 0.5).using(weapon).push(new Vec3(0, 0.3, 0)));
								}
							}
						});
					}).fire(hero.look());
			return Arsenal.swing(hero, weapon);
		});

		// ---- Storm: instant, and it jumps ----
		add("bolt", "Strikes whoever you look at right away, and jumps on from there.", (hero, weapon, step) -> {
			hero.play(Move.CAST);
			hero.sound(SoundEvents.TRIDENT_THUNDER.value(), 0.35F, 1.7F + hero.player.getRandom().nextFloat() * 0.3F);
			Mob here = Aim.find(hero.player, Aim.Side.ENEMY, 24) instanceof Mob mob ? mob : null;
			Vec3 from = hero.hand();
			if (here == null) {
				Spell.zap(hero.world(), from, Spell.straight(hero, 20), School.STORM.color);
				return Arsenal.swing(hero, weapon);
			}
			Set<Mob> done = new HashSet<>();
			double strength = 1;
			for (int i = 0; i <= hero.jumps(2) && here != null; i++) {
				Vec3 to = here.getBoundingBox().getCenter();
				Spell.zap(hero.world(), from, to, School.STORM.color);
				done.add(here);
				Mob now = here;
				Combat.hit(hero, now, Hit.magic(School.STORM, strength).using(weapon));
				strength *= 0.75;
				from = to;
				here = Spell.around(hero.world(), now.position(), 7).stream().filter(mob -> !done.contains(mob)).min(java.util.Comparator.comparingDouble(now::distanceToSqr)).orElse(null);
			}
			return Arsenal.swing(hero, weapon);
		});

		// ---- Gravity: a slow well that drags everyone in ----
		add("well", "A slow, heavy orb that drags enemies along and crushes them together at the end.", (hero, weapon, step) -> {
			hero.play(Move.CAST_LONG);
			hero.sound(SoundEvents.WARDEN_SONIC_CHARGE, 0.6F, 1.8F);
			ServerLevel level = hero.world();
			Vec3 way = hero.look();
			Vec3[] at = {hero.player.getEyePosition().add(way)};
			boolean[] over = {false};
			hero.repeat(44, tick -> {
				if (over[0]) {
					return;
				}
				Vec3 next = at[0].add(way.scale(0.36));
				boolean wall = level.clip(new net.minecraft.world.level.ClipContext(at[0], next, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, hero.player))
						.getType() != net.minecraft.world.phys.HitResult.Type.MISS;
				if (!wall) {
					at[0] = next;
				}
				Vec3 here = at[0];
				for (int i = 0; i < 5; i++) { // rings falling into it
					double turn = tick * 0.5 + i * 1.257, far = 1.6 - tick % 8 * 0.18;
					level.sendParticles(new DustParticleOptions(School.GRAVITY.color, 1.2F), here.x + Math.cos(turn) * far, here.y + Math.sin(turn * 0.7) * 0.5, here.z + Math.sin(turn) * far, 1, 0, 0, 0, 0);
				}
				level.sendParticles(new DustParticleOptions(0x101028, 2.6F), here.x, here.y, here.z, 3, 0.12, 0.12, 0.12, 0);
				for (Mob mob : Spell.around(level, here, 4.5)) {
					Spell.drag(mob, here, 0.32);
					if (tick % 8 == 7) {
						Combat.hit(hero, mob, Hit.magic(School.GRAVITY, 0.2).using(weapon));
					}
				}
				if (tick == 43 || wall && tick > 6) {
					over[0] = true;
					level.sendParticles(ParticleTypes.EXPLOSION, here.x, here.y, here.z, 3, 0.4, 0.4, 0.4, 0);
					hero.soundAt(here, SoundEvents.WARDEN_SONIC_BOOM, 0.6F, 0.7F);
					for (Mob mob : Spell.around(level, here, 3.4)) {
						Combat.hit(hero, mob, Hit.magic(School.GRAVITY, 1).using(weapon).with(Status.SLOW, 60));
					}
				}
			});
			return Arsenal.swing(hero, weapon) + 6;
		});

		// ---- Time: everything happens twice ----
		add("echo", "Whatever this hits gets hit again a second later.", (hero, weapon, step) -> {
			hero.play(Move.STAB_RIGHT);
			hero.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 1, step % 2 == 0 ? 1.2F : 1);
			Bolt.from(hero.player).speed(1.9).size(0.3).range(28).homing(0.08).color(School.TIME.color).onHit((mob, far) -> {
				Combat.hit(hero, (Mob) mob, Hit.magic(School.TIME, 0.7).using(weapon));
				Status.put(mob, Status.SLOW, 25, 1, 0, hero);
				hero.after(20, () -> {
					if (mob.isAlive()) {
						hero.world().sendParticles(new DustParticleOptions(School.TIME.color, 1.4F), mob.getX(), mob.getY(0.6), mob.getZ(), 10, 0.3, 0.4, 0.3, 0);
						hero.soundAt(mob.position(), SoundEvents.BELL_RESONATE, 0.4F, 2);
						Combat.hit(hero, (Mob) mob, Hit.magic(School.TIME, 0.7).using(weapon).proc());
					}
				});
			}).fire(hero.look());
			return Arsenal.swing(hero, weapon);
		});

		// ---- Cosmic: draws a constellation, star by star ----
		add("stars", "Draws a constellation where you aim. A star falls on every point of it.", (hero, weapon, step) -> {
			int cast = Arsenal.swing(hero, weapon);
			hero.play(Move.READ);
			hero.sound(SoundEvents.BOOK_PAGE_TURN, 1, 1.2F);
			Vec3 at = Spell.aimedGround(hero, 22);
			double turned = hero.player.getRandom().nextDouble() * 6;
			Vec3[] last = {null};
			for (int i = 0; i < 5; i++) {
				Vec3 star = at.add(Math.cos(turned + i * 2.513) * 3.2, 0, Math.sin(turned + i * 2.513) * 3.2);
				hero.after(i * cast / 5, () -> {
					Net.mark(hero.world(), Area.circle(star.x, star.z, 1.7), star.y, 12, Net.OWN, true);
					if (last[0] != null) {
						Net.line(hero.world(), 0, last[0].add(0, 3.4, 0), star.add(0, 3.4, 0), 0.05, 0xFFFFE6FA, 20);
					}
					last[0] = star;
					hero.soundAt(star, SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 1.4F);
					hero.after(12, () -> {
						Net.line(hero.world(), 0, star.add(1, 9, 0), star, 0.16, 0xFFFFB0F0, 5);
						hero.world().sendParticles(ParticleTypes.END_ROD, star.x, star.y + 0.4, star.z, 16, 0.5, 0.3, 0.5, 0.08);
						hero.soundAt(star, SoundEvents.FIREWORK_ROCKET_BLAST, 0.7F, 1.4F);
						for (Mob mob : Spell.around(hero.world(), star, 1.9)) {
							Combat.hit(hero, mob, Hit.magic(School.COSMIC, 0.45).using(weapon).push(new Vec3(0, 0.2, 0)));
						}
					});
				});
			}
			return cast + 2;
		});

		// ---- Void: tears that swallow what's shot at you ----
		add("rift", "Cuts a tear in the air ahead. It hurts whoever is in it and swallows enemy shots.", (hero, weapon, step) -> {
			hero.play(step % 2 == 0 ? Move.SLASH_RIGHT : Move.BACKHAND);
			hero.sound(SoundEvents.PLAYER_TELEPORT, 0.5F, 0.6F);
			Vec3 ahead = hero.look(), at = hero.player.getEyePosition().add(ahead.scale(4)), side = new Vec3(-ahead.z, 0, ahead.x).normalize().scale(2.4);
			double tilt = step % 2 == 0 ? 0.9 : -0.9;
			Vec3 one = at.add(side).add(0, tilt, 0), two = at.subtract(side).add(0, -tilt, 0);
			Net.line(hero.world(), 0, one, two, 0.2, 0xFF12061E, 14);
			Net.line(hero.world(), 0, one, two, 0.28, 0x805A2A8A, 14);
			hero.repeat(14, tick -> {
				hero.world().sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 6, Math.abs(side.x) / 2, 0.4, Math.abs(side.z) / 2, 0.02);
				for (Bolt bolt : List.copyOf(Bolt.flying())) {
					if (bolt.owner() instanceof Mob && bolt.position().distanceTo(at) < 2.8) {
						bolt.swallow();
						hero.gainMana(3);
						hero.soundAt(at, SoundEvents.PLAYER_TELEPORT, 0.6F, 1.8F);
					}
				}
				if (tick == 2 || tick == 9) {
					for (Mob mob : Spell.around(hero.world(), at.add(0, -1.2, 0), 2.7)) {
						Combat.hit(hero, mob, Hit.magic(School.VOID, tick == 2 ? 1 : 0.4).using(weapon));
					}
				}
			});
			return Arsenal.swing(hero, weapon);
		});

		// ---- Blood: paid for in health ----
		add("lances", "Every cast costs a little of your health and throws three seeking lances.", (hero, weapon, step) -> {
			hero.play(Move.CAST);
			hero.spendHealth(0.015F);
			hero.sound(SoundEvents.WARDEN_HEARTBEAT, 0.8F, 1.6F);
			for (Vec3 way : Spell.fan(hero.look(), 3, 40)) {
				Bolt.from(hero.player).speed(1.3).size(0.3).range(26).homing(0.16).color(School.BLOOD.color)
						.onHit((mob, far) -> Combat.hit(hero, (Mob) mob, Hit.magic(School.BLOOD, 0.42).using(weapon).with(Status.BLEED, 60))).fire(way);
			}
			return Arsenal.swing(hero, weapon) * 3;
		});
	}

	/** Straight down from here to the floor. */
	private static Vec3 floor(Hero hero, Vec3 at) {
		Vec3 below = hero.world().clip(new net.minecraft.world.level.ClipContext(at.add(0, 0.2, 0), at.add(0, -8, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
				net.minecraft.world.level.ClipContext.Fluid.NONE, hero.player)).getLocation();
		return new Vec3(at.x, below.y, at.z);
	}
}
