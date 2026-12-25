package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/** Thrown weapons after they land: stuck for a moment, then flying back to the hand that threw them. You never run out. */
public final class Thrown {
	private static final List<Thrown> ALL = new ArrayList<>();
	private static final int STUCK_TICKS = 7, MOST_BACK_TICKS = 60;

	private final Hero hero;
	private final Gear.Weapon weapon;
	private final Prop prop;
	private final Mob in; // who it's stuck in, or null for a wall
	private final Vec3 offset, way;
	private final boolean rend;
	private Vec3 at;
	private int stuck, back;
	private boolean flying;

	private Thrown(Hero hero, Gear.Weapon weapon, Item item, Vec3 at, Vec3 way, Mob in, int stuck, boolean rend) {
		this.hero = hero;
		this.weapon = weapon;
		this.in = in;
		this.at = at;
		this.way = way;
		this.stuck = stuck;
		this.rend = rend;
		offset = in == null ? Vec3.ZERO : at.subtract(in.position());
		prop = new Prop(hero.world(), item, Net.Prop.POINT).size(size(weapon.type()));
		prop.move(at, way);
		ALL.add(this);
	}

	static double size(WeaponType type) {
		return type == WeaponType.KNIFE ? 0.75 : type == WeaponType.JAVELIN ? 1.4 : 1;
	}

	static int spin(WeaponType type) {
		return switch (type) {
			case TOMAHAWK, AXE, HAMMER -> Net.Prop.TUMBLE;
			case CHAKRAM -> Net.Prop.FLAT;
			default -> Net.Prop.POINT;
		};
	}

	/** One throw that comes back by itself. */
	static void launch(Hero hero, Gear.Weapon weapon, Item item, Vec3 direction, int pierce) {
		WeaponType type = weapon.type();
		Mob[] last = new Mob[1];
		Bolt.from(hero.player).speed(type == WeaponType.CHAKRAM ? 1.5 : type == WeaponType.TOMAHAWK ? 1.7 : 2.3).size(type == WeaponType.CHAKRAM ? 0.6 : 0.3)
				.range(type.reach).gravity(type == WeaponType.CHAKRAM ? 0 : 0.01).pierce(pierce).color(0xE9EDF5).look(item, spin(type), size(type)).quiet()
				.onHit((mob, far) -> {
					last[0] = (Mob) mob;
					Combat.hit(hero, (Mob) mob, Hit.projectile(1, far).using(weapon).push(direction.scale(0.25)));
				})
				.onEnd(at -> {
					Mob in = last[0] != null && last[0].isAlive() && last[0].getBoundingBox().inflate(0.6).contains(at) ? last[0] : null;
					new Thrown(hero, weapon, item, at, direction, in, STUCK_TICKS, false);
				}).fire(direction);
	}

	/** One throw during Rend. It stays in until the pull. */
	static void rend(Hero hero, Gear.Weapon weapon, Item item, Vec3 direction, int ticks) {
		Mob[] last = new Mob[1];
		Bolt.from(hero.player).speed(2.6).size(0.3).range(36).color(0xFF6A5A).look(item, spin(weapon.type()), size(weapon.type())).quiet()
				.onHit((mob, far) -> {
					last[0] = (Mob) mob;
					Combat.hit(hero, (Mob) mob, Hit.projectile(Abilities.REND_STRENGTH, far));
				})
				.onEnd(at -> {
					Mob in = last[0];
					// A little off center, so a lot of them don't sit in the same spot.
					Vec3 spot = in == null ? at : in.getBoundingBox().getCenter().subtract(direction.scale(in.getBbWidth() * 0.6))
							.add((Math.random() - 0.5) * 0.5, (Math.random() - 0.5) * in.getBbHeight() * 0.6, (Math.random() - 0.5) * 0.5);
					new Thrown(hero, weapon, item, spot, direction, in, Math.max(1, ticks), true);
				}).fire(direction);
	}

	/** Pulls every one of this player's Rend weapons out at the same moment. */
	static void pull(Hero hero) {
		for (Thrown thrown : List.copyOf(ALL)) {
			if (thrown.hero == hero && thrown.rend && !thrown.flying) {
				thrown.stuck = 0;
			}
		}
	}

	public static int stuck(Hero hero) {
		return (int) ALL.stream().filter(thrown -> thrown.hero == hero && thrown.rend && !thrown.flying).count();
	}

	public static int count() {
		return ALL.size();
	}

	public static void clearAll() {
		ALL.clear();
	}

	public static void tickAll() {
		for (Thrown thrown : List.copyOf(ALL)) {
			if (thrown.hero.player.isRemoved() || !thrown.step()) {
				thrown.prop.remove();
				ALL.remove(thrown);
			}
		}
	}

	private boolean step() {
		if (!flying) {
			if (in != null && in.isAlive()) {
				at = in.position().add(offset);
			}
			if (stuck-- > 0) {
				prop.move(at, way);
				return true;
			}
			flying = true;
			leave();
		}
		Vec3 home = hero.hand(), to = home.subtract(at);
		double speed = Math.min(3.2, 0.5 + back * 0.28);
		if (to.length() <= speed || ++back > MOST_BACK_TICKS) {
			hero.soundAt(home, SoundEvents.ITEM_PICKUP, 0.35F, 1.5F);
			return false;
		}
		Vec3 next = at.add(to.normalize().scale(speed));
		for (int i = 0; i < 3; i++) {
			Vec3 spot = at.lerp(next, i / 3.0);
			hero.world().sendParticles(new DustParticleOptions(rend ? 0xD0213A : 0xBFE6FF, 0.7F), spot.x, spot.y, spot.z, 1, 0.02, 0.02, 0.02, 0);
		}
		at = next;
		prop.move(at, to.scale(-1)); // tip first is where it was stuck, so it comes back handle first
		return true;
	}

	/** The moment it comes loose. */
	private void leave() {
		hero.soundAt(at, SoundEvents.TRIDENT_RETURN, 0.5F, 1.4F);
		if (in == null || !in.isAlive()) {
			return;
		}
		hero.world().sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 4, 0.1, 0.1, 0.1, 0.2);
		if (rend) {
			hero.world().sendParticles(new DustParticleOptions(0xB3122A, 1), at.x, at.y, at.z, 5, 0.15, 0.15, 0.15, 0);
			Vec3 pull = Spell.away(in.position(), hero.player).scale(in.distanceTo(hero.player) > 4 ? 0.45 : 0);
			Combat.hit(hero, in, Hit.projectile(Abilities.REND_STRENGTH, hero.player.distanceTo(in)).push(pull.add(0, 0.12, 0)));
		} else if (weapon.type() == WeaponType.CHAKRAM) { // its edge cuts both ways
			Combat.hit(hero, in, Hit.projectile(0.5, 0).using(weapon));
		}
	}
}
