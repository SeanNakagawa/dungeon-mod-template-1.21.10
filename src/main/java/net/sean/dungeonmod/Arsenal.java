package net.sean.dungeonmod;

import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/** What left click does with each type of weapon. The numbers that make a type itself are in WeaponType. */
public final class Arsenal {
	private static final int STEEL = 0xE9EDF5, WOOD = 0xF4EBD0, LEAD = 0xFFE9B0;

	private Arsenal() {
	}

	/** step counts up through a combo. Returns how many ticks until the next one. */
	static int primary(Hero hero, Gear.Weapon weapon, int step) {
		Casts.Cast own = Casts.get(weapon.cast());
		if (own != null) { // this one has its own way of doing it
			return own.primary().cast(hero, weapon, step);
		}
		return switch (weapon.type()) {
			case AXE -> axe(hero, weapon, step % 3);
			case SHORTSWORD, DAGGER -> blade(hero, weapon, step);
			case LONGSWORD -> longsword(hero, weapon, step % 2 == 0);
			case HAMMER -> hammer(hero, weapon);
			case SPEAR -> spear(hero, weapon, step % 3 == 2);
			case CHAIN -> chain(hero, weapon, step);
			case STAFF -> staff(hero, weapon);
			case WAND -> wand(hero, weapon);
			case TOME -> tome(hero, weapon);
			case CATALYST -> catalyst(hero, weapon);
			case SHORTBOW -> shortbow(hero, weapon);
			case CROSSBOW -> crossbow(hero, weapon);
			case REPEATER -> repeater(hero, weapon);
			case PISTOL -> pistol(hero, weapon);
			case RIFLE -> rifle(hero, weapon);
			case HANDCANNON -> handcannon(hero, weapon);
			case KNIFE, TOMAHAWK, JAVELIN, CHAKRAM -> thrown(hero, weapon);
			case LONGBOW, ORB -> weapon.type().swing; // the longbow goes through loose, and an orb is never in your main hand
		};
	}

	// ---- Melee ----

	static int swing(Hero hero, Gear.Weapon weapon) {
		return Formulas.swing(weapon.type().swing, hero.stats());
	}

	/** Hits everything in front, as far and wide as this type goes. */
	private static void sweep(Hero hero, Gear.Weapon weapon, double strength, double push, double lift) {
		ServerPlayer player = hero.player;
		ServerLevel level = player.level();
		double reach = hero.reach(weapon.type().reach);
		Vec3 ahead = hero.ahead(), spot = player.position().add(ahead.scale(reach * 0.48));
		level.sendParticles(ParticleTypes.SWEEP_ATTACK, spot.x, spot.y + 1.1, spot.z, 1, 0, 0, 0, 0);
		Area area = Area.cone(player.getX(), player.getZ(), player.getYRot(), Math.min(359, weapon.type().arc + hero.stats().get(Stat.BRUTE) / 3), reach);
		for (Mob mob : Spell.around(level, player.position(), reach)) {
			if (area.contains(mob.getX(), mob.getZ(), mob.getBbWidth() / 2) || mob.distanceTo(player) < 1.3) {
				Combat.hit(hero, mob, Hit.melee(strength).using(weapon).push(ahead.scale(push).add(0, lift, 0)));
			}
		}
		Crates.sweep(player, reach);
	}

	/** Right, left, then both into the ground. One axe swings back the way it came. */
	private static int axe(Hero hero, Gear.Weapon weapon, int step) {
		Gear.Weapon second = Gear.second(hero.player);
		boolean slam = step == 2;
		hero.play(step == 0 ? Move.SLASH_RIGHT : slam ? Move.SLAM : second != null ? Move.SLASH_LEFT : Move.BACKHAND);
		Gear.Weapon used = step == 1 && second != null ? second : weapon;
		hero.after(slam ? 7 : 3, () -> {
			if (!slam) {
				hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.1F);
				sweep(hero, used, 1, 0.28, 0.08);
				return;
			}
			slam(hero, used, hero.player.position().add(hero.ahead().scale(1.8)), 2.8, 2, 0.45, null);
		});
		return Formulas.swing(slam ? 13 : second != null ? 7 : 9, hero.stats());
	}

	private static void slam(Hero hero, Gear.Weapon weapon, Vec3 center, double radius, double strength, double lift, Status status) {
		hero.sound(SoundEvents.MACE_SMASH_GROUND, 0.9F, 1.1F);
		Abilities.groundBurst(hero.world(), center, hero.reach(radius * 0.65), 30);
		for (Mob mob : Spell.around(hero.world(), center, hero.reach(radius))) {
			Hit hit = Hit.melee(strength).using(weapon).push(Spell.away(center, mob).scale(0.5).add(0, lift, 0));
			Combat.hit(hero, mob, status == null ? hit : hit.with(status, 16));
		}
		Crates.sweep(hero.player, radius + 1.8);
	}

	/** Shortswords and daggers. A pair takes turns and strikes a third faster. */
	private static int blade(Hero hero, Gear.Weapon weapon, int step) {
		Gear.Weapon second = Gear.second(hero.player);
		boolean left = second != null && step % 2 == 1, dagger = weapon.type() == WeaponType.DAGGER;
		Gear.Weapon used = left ? second : weapon;
		hero.play(dagger ? left ? Move.STAB_LEFT : Move.STAB_RIGHT : left ? Move.SLASH_LEFT : step % 2 == 1 ? Move.BACKHAND : Move.SLASH_RIGHT);
		hero.after(dagger ? 1 : 2, () -> {
			hero.sound(dagger ? SoundEvents.PLAYER_ATTACK_WEAK : SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, dagger ? 1.6F : 1.3F);
			sweep(hero, used, 1, dagger ? 0.05 : 0.16, 0.04);
		});
		return Math.max(2, Math.round(swing(hero, used) * (second != null ? 0.68F : 1)));
	}

	private static int longsword(Hero hero, Gear.Weapon weapon, boolean right) {
		hero.play(right ? Move.CLEAVE_RIGHT : Move.CLEAVE_LEFT);
		hero.after(5, () -> {
			hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.75F);
			sweep(hero, weapon, 1, 0.45, 0.12);
		});
		return swing(hero, weapon);
	}

	/** Slow, all around where it lands, and it stuns for a moment. */
	private static int hammer(Hero hero, Gear.Weapon weapon) {
		hero.play(Move.OVERHEAD);
		hero.after(9, () -> slam(hero, weapon, hero.player.position().add(hero.ahead().scale(2.2)), weapon.type().reach, 1, 0.35, Status.STUN));
		return swing(hero, weapon);
	}

	/** Long and thin, through everyone in a row. Every third one steps in and hits harder. */
	private static int spear(Hero hero, Gear.Weapon weapon, boolean lunge) {
		hero.play(Move.THRUST);
		if (lunge) {
			hero.push(hero.ahead().scale(0.65).add(0, 0.12, 0));
		}
		hero.after(3, () -> {
			hero.sound(SoundEvents.SPEAR_ATTACK.value(), 1, lunge ? 0.8F : 1.1F);
			line(hero, weapon, 1.6, lunge ? 1.5 : 1, 0.35, ParticleTypes.CRIT);
		});
		return swing(hero, weapon);
	}

	/** Swings a chain out in front: a straight crack one time, a wide sweep the next. */
	private static int chain(Hero hero, Gear.Weapon weapon, int step) {
		hero.play(Move.WHIP);
		boolean wide = step % 2 == 1;
		double reach = hero.reach(weapon.type().reach);
		int key = -hero.player.getId() * 4 - 1;
		if (!wide) {
			hero.repeat(7, tick -> {
				double out = reach * Math.sin(Math.PI * (tick + 1) / 8);
				Vec3 hand = hero.hand(), tip = hero.player.getEyePosition().add(hero.look().scale(out)).add(0, -0.3, 0);
				Net.line(hero.world(), key, hand, tip, 0.09, 0xFFB9BECC, 2);
				hero.world().sendParticles(ParticleTypes.CRIT, tip.x, tip.y, tip.z, 2, 0.05, 0.05, 0.05, 0.05);
				if (tick == 3) {
					hero.sound(SoundEvents.CHAIN_HIT, 1.2F, 1.3F);
					hero.sound(SoundEvents.PLAYER_ATTACK_CRIT, 0.6F, 1.6F);
					line(hero, weapon, 1.5, 1.15, -0.25, null);
				}
			});
		} else {
			hero.repeat(8, tick -> {
				double turn = Math.toRadians(70 - tick * 20), far = reach * 0.75;
				Vec3 way = hero.ahead().yRot((float) turn), tip = hero.player.position().add(0, 1, 0).add(way.scale(far));
				Net.line(hero.world(), key, hero.hand(), tip, 0.09, 0xFFB9BECC, 2);
				hero.world().sendParticles(ParticleTypes.CRIT, tip.x, tip.y, tip.z, 2, 0.05, 0.05, 0.05, 0.05);
				if (tick == 4) {
					hero.sound(SoundEvents.CHAIN_PLACE, 1.2F, 0.9F);
					Area area = Area.cone(hero.player.getX(), hero.player.getZ(), hero.player.getYRot(), 140, far);
					for (Mob mob : Spell.inside(hero.world(), area, hero.player.getY())) {
						Combat.hit(hero, mob, Hit.melee(0.85).using(weapon).push(hero.ahead().scale(0.2).add(0, 0.05, 0)));
					}
					Crates.sweep(hero.player, far);
				}
			});
		}
		return swing(hero, weapon);
	}

	/** Everyone in a lane in front. A negative push drags them closer. */
	private static void line(Hero hero, Gear.Weapon weapon, double wide, double strength, double push, net.minecraft.core.particles.ParticleOptions trail) {
		ServerPlayer player = hero.player;
		double reach = hero.reach(weapon.type().reach);
		Area lane = Area.lane(player.getX(), player.getZ(), player.getYRot(), wide, reach);
		for (Mob mob : Spell.inside(player.level(), lane, player.getY())) {
			Combat.hit(hero, mob, Hit.melee(strength).using(weapon).push(hero.ahead().scale(push).add(0, 0.08, 0)));
		}
		if (trail != null) {
			for (double d = 1; d < reach; d += 0.5) {
				Vec3 at = player.position().add(hero.ahead().scale(d));
				player.level().sendParticles(trail, at.x, at.y + 1.2, at.z, 1, 0.05, 0.05, 0.05, 0);
			}
		}
		Crates.sweep(player, reach);
	}

	// ---- Magic ----

	private static int staff(Hero hero, Gear.Weapon weapon) {
		hero.play(Move.CAST);
		hero.sound(SoundEvents.ILLUSIONER_CAST_SPELL, 0.8F, 1.2F);
		int color = weapon.school().color;
		for (Vec3 way : volley(hero, hero.look(), 9)) {
			Bolt.from(hero.player).speed(1.3).size(0.6).range(weapon.type().reach).homing(home(hero, 0.05)).color(color).trail(ParticleTypes.ENCHANT).onEnd(at -> {
				Spell.ripple(hero.world(), at, 2.2, color);
				hero.soundAt(at, SoundEvents.AMETHYST_BLOCK_BREAK, 1, 0.8F);
				for (Mob mob : Spell.around(hero.world(), at, 2.4)) {
					Combat.hit(hero, mob, Hit.magic(weapon.school(), 1).using(weapon).push(Spell.away(at, mob).scale(0.25).add(0, 0.15, 0)));
				}
			}).fire(way);
		}
		return swing(hero, weapon);
	}

	private static int wand(Hero hero, Gear.Weapon weapon) {
		hero.play(Move.STAB_RIGHT);
		hero.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.5F);
		for (Vec3 way : volley(hero, hero.look(), 6)) {
			Bolt.from(hero.player).speed(1.7).size(0.25).range(weapon.type().reach).homing(home(hero, 0.1)).pierce(pierce(hero)).color(weapon.school().color)
					.onHit((mob, far) -> Combat.hit(hero, (Mob) mob, Hit.magic(weapon.school(), 1).using(weapon).push(hero.look().scale(0.12)))).fire(way);
		}
		return swing(hero, weapon);
	}

	/** A steady beam for as long as you hold on. */
	private static int catalyst(Hero hero, Gear.Weapon weapon) {
		if (hero.count("beam", 5)) {
			hero.play(Move.CAST);
			hero.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.7F, 1.4F);
		}
		Spell.beam(hero, weapon.type().reach, 0.5, weapon.school().color, mob -> Combat.hit(hero, mob, Hit.magic(weapon.school(), 1).using(weapon)));
		return swing(hero, weapon);
	}

	/** Reads it out, then a big one lands where you were looking when you started. */
	private static int tome(Hero hero, Gear.Weapon weapon) {
		int cast = swing(hero, weapon), color = weapon.school().color;
		double radius = 4.5;
		Vec3 at = Spell.aimedGround(hero, weapon.type().reach);
		hero.play(Move.READ);
		hero.sound(SoundEvents.BOOK_PAGE_TURN, 1.2F, 0.8F);
		Net.mark(hero.world(), Area.circle(at.x, at.z, radius), at.y, cast, color, true);
		hero.repeat(cast, tick -> {
			if (tick % 3 == 0) {
				hero.world().sendParticles(ParticleTypes.ENCHANT, hero.player.getX(), hero.player.getY() + 1.4, hero.player.getZ(), 6, 0.5, 0.4, 0.5, 0.4);
			}
			if (tick == cast - 1) {
				hero.world().sendParticles(ParticleTypes.SOUL, at.x, at.y + 0.3, at.z, 30, radius / 2, 0.3, radius / 2, 0.08);
				hero.world().sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.6, at.z, 8, radius / 2.5, 0.2, radius / 2.5, 0);
				Spell.ripple(hero.world(), at, radius, color);
				hero.soundAt(at, SoundEvents.WARDEN_SONIC_BOOM, 0.7F, 1.4F);
				for (Mob mob : Spell.around(hero.world(), at, radius)) {
					Combat.hit(hero, mob, Hit.magic(weapon.school(), 1).using(weapon).push(new Vec3(0, 0.5, 0)));
				}
			}
		});
		return cast + 2;
	}

	// ---- Bows ----

	/** The directions of every shot of one attack, with Multishot's extras fanned out beside the first. */
	private static List<Vec3> volley(Hero hero, Vec3 way, double apart) {
		int shots = 1 + Formulas.extra(hero.stats().get(Stat.MULTISHOT), hero.player.getRandom().nextFloat());
		return shots == 1 ? List.of(way) : Spell.fan(way, shots, apart * (shots - 1));
	}

	private static int pierce(Hero hero) {
		return Formulas.extra(hero.stats().get(Stat.PIERCE), hero.player.getRandom().nextFloat());
	}

	/** Seeker weapons chase hard. Everything else only nudges as much as it always does. */
	private static double home(Hero hero, double normal) {
		return Gear.has(hero.player.getMainHandItem(), Trait.HOMING) ? Math.max(0.28, normal) : normal;
	}

	private static void arrows(Hero hero, Gear.Weapon weapon, double strength, double speed, double wobble, int extraPierce, SoundEvent sound, float pitch) {
		hero.sound(sound, 0.8F, pitch);
		double homing = home(hero, 0);
		for (Vec3 way : volley(hero, hero.aim(wobble), 5)) {
			Bolt.from(hero.player).speed(homing > 0 ? speed * 0.6 : speed).size(0.25).range(weapon.type().reach).gravity(homing > 0 ? 0 : 0.012).homing(homing)
					.pierce(pierce(hero) + extraPierce).color(homing > 0 ? 0x9DFFB0 : WOOD)
					.look(net.minecraft.world.item.Items.ARROW, Net.Prop.POINT, 0.8).quiet()
					.onHit((mob, far) -> Combat.hit(hero, (Mob) mob, Hit.projectile(strength, far).using(weapon).push(hero.look().scale(0.18 + strength * 0.12)))).fire(way);
		}
	}

	/** Lets go of a longbow. drawn is 0 to 1. Only a full draw is worth the whole Attack. */
	static int loose(Hero hero, Gear.Weapon weapon, float drawn) {
		hero.play(Move.SHOOT);
		double strength = 0.25 + 0.75 * drawn * drawn;
		arrows(hero, weapon, strength, 1.4 + 1.8 * drawn, drawn >= 1 ? 0.2 : 1, 0, SoundEvents.ARROW_SHOOT, 0.6F + drawn * 0.5F);
		if (drawn >= 1) {
			hero.sound(SoundEvents.PLAYER_ATTACK_CRIT, 0.5F, 0.8F);
		}
		return 5;
	}

	private static int shortbow(Hero hero, Gear.Weapon weapon) {
		hero.play(Move.SHOOT);
		arrows(hero, weapon, 1, 2.4, 1, 0, SoundEvents.ARROW_SHOOT, 1.3F);
		return swing(hero, weapon);
	}

	private static int crossbow(Hero hero, Gear.Weapon weapon) {
		int reload = swing(hero, weapon);
		hero.play(Move.GUN_HEAVY);
		arrows(hero, weapon, 1, 3.4, 0.4, 0, SoundEvents.CROSSBOW_SHOOT, 0.9F);
		hero.after(Math.min(6, reload / 2), () -> {
			hero.play(Move.RELOAD);
			hero.sound(SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 0.8F, 1.2F);
		});
		return reload;
	}

	private static int repeater(Hero hero, Gear.Weapon weapon) {
		hero.play(Move.GUN);
		arrows(hero, weapon, 1, 2.8, 1.5, 0, SoundEvents.CROSSBOW_SHOOT, 1.6F);
		return swing(hero, weapon);
	}

	// ---- Guns ----

	/** The cooldown is what moves the hammer: the item's model looks at it. */
	private static int cock(Hero hero, Gear.Weapon weapon) {
		int wait = swing(hero, weapon);
		hero.player.getCooldowns().addCooldown(hero.player.getMainHandItem(), wait);
		return wait;
	}

	private static void muzzle(Hero hero, int smoke, float volume, float pitch) {
		Vec3 at = hero.hand().add(hero.look().scale(0.9));
		hero.world().sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, smoke, 0.06, 0.06, 0.06, 0.02);
		hero.world().sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 2, 0.03, 0.03, 0.03, 0.02);
		hero.sound(SoundEvents.FIREWORK_ROCKET_BLAST, volume, pitch);
	}

	private static void bullets(Hero hero, Gear.Weapon weapon, double wobble, double push) {
		for (Vec3 way : volley(hero, hero.aim(wobble), 4)) {
			Bolt.from(hero.player).speed(5).size(0.2).range(weapon.type().reach).pierce(pierce(hero)).homing(home(hero, 0)).color(LEAD).quiet()
					.onHit((mob, far) -> Combat.hit(hero, (Mob) mob, Hit.projectile(1, far).using(weapon).push(hero.look().scale(push))))
					.onEnd(at -> hero.world().sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 2, 0.05, 0.05, 0.05, 0.01)).fire(way);
		}
	}

	private static int pistol(Hero hero, Gear.Weapon weapon) {
		hero.play(Move.GUN);
		muzzle(hero, 3, 0.7F, 1.7F);
		bullets(hero, weapon, 1.4, 0.06);
		return cock(hero, weapon);
	}

	private static int rifle(Hero hero, Gear.Weapon weapon) {
		hero.play(Move.GUN);
		muzzle(hero, 6, 1, 1.1F);
		bullets(hero, weapon, 0.25, 0.22);
		return cock(hero, weapon);
	}

	private static int handcannon(Hero hero, Gear.Weapon weapon) {
		hero.play(Move.GUN_HEAVY);
		muzzle(hero, 16, 1.4F, 0.6F);
		hero.push(hero.player.getDeltaMovement().add(hero.ahead().scale(-0.25)));
		for (Vec3 way : volley(hero, hero.aim(0.6), 10)) {
			Bolt.from(hero.player).speed(1.9).size(0.45).range(weapon.type().reach).gravity(0.02).homing(home(hero, 0)).color(0x3A3440).trail(ParticleTypes.SMOKE)
					.onEnd(at -> blast(hero, weapon, at, 3.6, 1)).fire(way);
		}
		return cock(hero, weapon);
	}

	/** An explosion that never touches blocks or friends. */
	static void blast(Hero hero, Gear.Weapon weapon, Vec3 at, double radius, double strength) {
		hero.world().sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.3, at.z, 6, radius / 3, radius / 5, radius / 3, 0);
		hero.world().sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.3, at.z, 14, radius / 3, radius / 5, radius / 3, 0.03);
		hero.soundAt(at, SoundEvents.GENERIC_EXPLODE.value(), 0.9F, 1.2F);
		for (Mob mob : Spell.around(hero.world(), at, radius)) {
			Hit hit = Hit.projectile(strength, hero.player.distanceTo(mob)).push(Spell.away(at, mob).scale(0.55).add(0, 0.35, 0));
			Combat.hit(hero, mob, weapon == null ? hit : hit.using(weapon));
		}
		Crates.around(hero.player, at, radius);
	}

	// ---- Thrown ----

	private static int thrown(Hero hero, Gear.Weapon weapon) {
		Item item = hero.player.getMainHandItem().getItem();
		hero.play(Move.THROW);
		hero.sound(SoundEvents.TRIDENT_THROW.value(), 0.8F, weapon.type() == WeaponType.KNIFE ? 1.7F : weapon.type() == WeaponType.JAVELIN ? 0.9F : 1.3F);
		for (Vec3 way : volley(hero, hero.aim(0.6), 7)) {
			Thrown.launch(hero, weapon, item, way, pierce(hero));
		}
		return swing(hero, weapon);
	}
}
