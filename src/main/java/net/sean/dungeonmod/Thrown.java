package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/** Thrown weapons after they land. They stay in whatever they hit until they're pulled out or their time is up, and you never run out of them. */
public final class Thrown {
	private static final List<Thrown> ALL = new ArrayList<>();
	private static final int MOST_BACK_TICKS = 60;

	private final Hero hero;
	private final Gear.Weapon weapon;
	private final Prop prop;
	private final Mob in; // who it's stuck in, or null for a wall
	private final Vec3 offset, way;
	private final boolean rend;
	private Vec3 at;
	private int stuck, back;
	private boolean flying, pulled;
	private final float facing; // which way they were turned, so it turns with them
	private double strength;

	private Thrown(Hero hero, Gear.Weapon weapon, Item item, Vec3 at, Vec3 way, Mob in, int stuck, boolean rend) {
		this.hero = hero;
		this.weapon = weapon;
		this.in = in;
		this.at = at;
		this.way = way;
		this.stuck = stuck;
		this.rend = rend;
		offset = in == null ? Vec3.ZERO : at.subtract(in.position());
		facing = in == null ? 0 : in.yBodyRot;
		strength = Config.get().marksman.rendStrength;
		prop = new Prop(hero.world(), item, Net.Prop.POINT).size(size(weapon.type()));
		prop.move(at, way);
		ALL.add(this);
		// The oldest ones make room, so a long fight never fills up with them.
		Config.Marksman c = Config.get().marksman;
		if (!rend) {
			List<Thrown> own = ALL.stream().filter(one -> one.hero == hero && !one.rend && !one.flying).toList(), here = in == null ? List.of() : own.stream().filter(one -> one.in == in).toList();
			if (own.size() > c.mostStuck) {
				own.getFirst().stuck = 0;
			}
			if (here.size() > c.mostInOne) {
				here.getFirst().stuck = 0;
			}
		}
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

	/** One throw. It stays wherever it ends up. */
	static void launch(Hero hero, Gear.Weapon weapon, Item item, Vec3 direction, int pierce) {
		WeaponType type = weapon.type();
		int rend = hero.shots.rending(); // which Rend it belongs to, or 0
		Mob[] last = new Mob[1];
		Vec3[] entry = new Vec3[1];
		Bolt bolt = Bolt.from(hero.player);
		bolt.speed(type == WeaponType.TOMAHAWK ? 1.7 : 2.3).size(0.3).range(type.reach).gravity(0.01).pierce(pierce).color(0xE9EDF5).look(item, spin(type), size(type)).quiet()
				.onHit((mob, far) -> {
					last[0] = (Mob) mob;
					Vec3 from = bolt.position();
					entry[0] = mob.getBoundingBox().inflate(0.05).clip(from.subtract(direction), from.add(direction.scale(6))).orElse(mob.getBoundingBox().getCenter().subtract(direction.scale(mob.getBbWidth() * 0.5)));
					Combat.hit(hero, (Mob) mob, Hit.projectile(1, far).using(weapon).push(direction.scale(0.2)));
				})
				.onEnd(at -> {
					Config.Marksman c = Config.get().marksman;
					boolean live = last[0] != null && last[0].isAlive() && last[0].getBoundingBox().inflate(0.6).contains(at);
					Thrown thrown = new Thrown(hero, weapon, item, live ? entry[0] : at, direction, live ? last[0] : null, rend > 0 ? c.rendTicks + 100 : live ? c.enemyTicks : c.wallTicks, rend > 0);
					if (rend > 0 && hero.shots.rending() != rend) {
						thrown.pulled = true; // it was still in the air when the others were pulled
					}
				}).fire(direction);
	}

	/** Rend is over: every weapon that went out during it tears loose at the same moment and comes home. The others stay where they are. */
	static void pull(Hero hero) {
		for (Thrown thrown : List.copyOf(ALL)) {
			if (thrown.hero == hero && !thrown.flying && thrown.rend) {
				thrown.pulled = true;
			}
		}
	}

	/** How many are waiting for the pull. */
	public static int waiting(Hero hero) {
		return (int) ALL.stream().filter(thrown -> thrown.hero == hero && thrown.rend && !thrown.flying).count();
	}

	public static int stuck(Hero hero) {
		return (int) ALL.stream().filter(thrown -> thrown.hero == hero && !thrown.flying).count();
	}

	/** How many this player has in that one. */
	public static int stuckIn(Hero hero, Mob mob) {
		return (int) ALL.stream().filter(thrown -> thrown.hero == hero && thrown.in == mob && !thrown.flying).count();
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
				at = in.position().add(offset.yRot((float) Math.toRadians(facing - in.yBodyRot)));
			}
			boolean due = --stuck <= 0;
			if (rend && in != null && !in.isAlive()) {
				pulled = true; // nothing left to hold it
			}
			if (!pulled && !(due && rend)) {
				if (due || in != null && !in.isAlive()) {
					return false; // its time is up, or whoever it was in is gone
				}
				if (in != null || stuck % 3 == 0) {
					prop.move(at, in == null ? way : way.yRot((float) Math.toRadians(facing - in.yBodyRot)));
				}
				return true;
			}
			flying = true;
			leave();
		}
		Vec3 home = hero.hand(), to = home.subtract(at);
		double speed = Math.min(3.2, 0.5 + back * 0.34);
		if (to.length() <= speed || ++back > MOST_BACK_TICKS) {
			hero.soundAt(home, SoundEvents.ITEM_PICKUP, 0.35F, 1.5F);
			return false;
		}
		Vec3 next = at.add(to.normalize().scale(speed));
		for (int i = 0; i < 3; i++) {
			Vec3 spot = at.lerp(next, i / 3.0);
			hero.world().sendParticles(new DustParticleOptions(0xD0213A, 0.7F), spot.x, spot.y, spot.z, 1, 0.02, 0.02, 0.02, 0);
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
		hero.world().sendParticles(new DustParticleOptions(0xB3122A, 1), at.x, at.y, at.z, 5, 0.15, 0.15, 0.15, 0);
		Hit hit = Hit.projectile(strength, hero.player.distanceTo(in));
		hit.using(weapon).push(Spell.away(in.position(), hero.player).scale(0.15).add(0, 0.06, 0));
		Combat.hit(hero, in, hit);
	}
}
