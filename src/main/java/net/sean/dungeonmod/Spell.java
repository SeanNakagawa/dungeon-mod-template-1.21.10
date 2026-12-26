package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The pieces spells are made of. Together with Bolt, Status and Hero.shield these cover most ideas. */
public final class Spell {
	private Spell() {
	}

	/** Mobs we're allowed to hurt. */
	public static boolean isTarget(Entity entity) {
		return entity instanceof Mob mob && mob.isAlive() && !(mob instanceof AbstractVillager);
	}

	/** Mobs inside a shape on the ground, up to 4 blocks above it. */
	public static List<Mob> inside(ServerLevel level, Area area, double y) {
		double reach = Math.max(area.a(), area.b()) + 2;
		return level.getEntitiesOfClass(Mob.class, new AABB(area.x() - reach, y - 2, area.z() - reach, area.x() + reach, y + 4, area.z() + reach),
				mob -> isTarget(mob) && area.contains(mob.getX(), mob.getZ(), mob.getBbWidth() / 2));
	}

	public static List<Mob> around(ServerLevel level, Vec3 center, double radius) {
		return inside(level, Area.circle(center.x, center.z, radius), center.y);
	}

	/** Party members near a spot, the caster included. */
	public static List<ServerPlayer> allies(ServerLevel level, Vec3 center, double radius) {
		return level.players().stream().filter(p -> p.isAlive() && !p.isSpectator() && p.position().distanceTo(center) <= radius).toList();
	}

	/** The end of a straight line where they're looking, stopping at walls. */
	public static Vec3 straight(Hero hero, double range) {
		Vec3 eye = hero.player.getEyePosition(), end = eye.add(hero.look().scale(range));
		return hero.world().clip(new net.minecraft.world.level.ClipContext(eye, end, net.minecraft.world.level.ClipContext.Block.COLLIDER,
				net.minecraft.world.level.ClipContext.Fluid.NONE, hero.player)).getLocation();
	}

	/** Where the player is pointing, up to range blocks away: under the enemy they're aiming at, or else on the ground. */
	public static Vec3 aimedGround(Hero hero, double range) {
		ServerPlayer player = hero.player;
		Vec3 eye = player.getEyePosition(), end = eye.add(player.getLookAngle().scale(range));
		Vec3 hit = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
		Vec3 wall = hit;
		Mob aimed = player.level().getEntitiesOfClass(Mob.class, new AABB(eye, wall).inflate(1), mob -> isTarget(mob)
				&& mob.getBoundingBox().inflate(0.4).clip(eye, wall).isPresent()).stream()
				.min(java.util.Comparator.comparingDouble(mob -> mob.distanceToSqr(eye))).orElse(null);
		if (aimed != null) {
			hit = aimed.position().add(0, 0.5, 0);
		} else {
			hit = hit.subtract(player.getLookAngle().scale(0.3));
		}
		Vec3 below = player.level().clip(new ClipContext(hit, hit.add(0, -12, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
		return new Vec3(hit.x, below.y, hit.z);
	}

	/** An instant line. Hits everything along it. */
	public static void beam(Hero hero, double range, double width, int color, Consumer<Mob> onHit) {
		ServerPlayer player = hero.player;
		ServerLevel level = player.level();
		Vec3 from = player.getEyePosition().add(0, -0.3, 0), look = player.getLookAngle();
		Vec3 to = level.clip(new ClipContext(from, from.add(look.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
		DustParticleOptions dust = new DustParticleOptions(color, (float) (1 + width));
		for (double d = 1; d < from.distanceTo(to); d += 0.35) {
			Vec3 at = from.add(look.scale(d));
			level.sendParticles(dust, at.x, at.y, at.z, 1, width / 4, width / 4, width / 4, 0);
		}
		for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(from, to).inflate(width + 1), Spell::isTarget)) {
			AABB box = mob.getBoundingBox().inflate(width / 2);
			if (box.contains(from) || box.clip(from, to).isPresent()) {
				onHit.accept(mob);
			}
		}
	}

	/** A patch of ground that does something every few ticks. pulse gets 0, 1, 2 and so on. */
	public static void zone(Hero hero, Vec3 center, double radius, int ticks, int every, int color, IntConsumer pulse) {
		zone(hero, center, radius, ticks, every, color, Net.OWN, pulse);
	}

	/** mark is the color of the shape on the ground: Net.OWN, or Net.HEAL. */
	public static void zone(Hero hero, Vec3 center, double radius, int ticks, int every, int color, int mark, IntConsumer pulse) {
		Net.mark(hero.player.level(), Area.circle(center.x, center.z, radius), center.y, ticks, mark, false);
		hero.repeat(ticks, tick -> {
			if (tick % every == 0) {
				pulse.accept(tick / every);
			}
			if (tick % 3 == 0) {
				double a = hero.player.getRandom().nextDouble() * Math.PI * 2, r = Math.sqrt(hero.player.getRandom().nextDouble()) * radius;
				hero.player.level().sendParticles(new DustParticleOptions(color, 1.2F), center.x + Math.cos(a) * r, center.y + 0.3, center.z + Math.sin(a) * r, 2, 0.1, 0.3, 0.1, 0);
			}
		});
	}

	/** Jumps from one mob to the next nearest one. */
	public static void chain(ServerLevel level, Mob first, int jumps, double range, int color, Consumer<Mob> onHit) {
		Set<Mob> done = new HashSet<>();
		Mob here = first;
		for (int i = 0; i <= jumps && here != null; i++) {
			done.add(here);
			onHit.accept(here);
			Vec3 from = here.getBoundingBox().getCenter();
			Mob next = around(level, here.position(), range).stream().filter(mob -> !done.contains(mob))
					.min(java.util.Comparator.comparingDouble(mob -> mob.distanceToSqr(from))).orElse(null);
			if (next != null) {
				Vec3 to = next.getBoundingBox().getCenter();
				for (double t = 0; t <= 1; t += 0.08) {
					Vec3 at = from.lerp(to, t);
					level.sendParticles(new DustParticleOptions(color, 1), at.x, at.y, at.z, 1, 0.08, 0.08, 0.08, 0);
				}
			}
			here = next;
		}
	}

	/** A quick expanding ring of color. */
	public static void ripple(ServerLevel level, Vec3 center, double radius, int color) {
		DustParticleOptions dust = new DustParticleOptions(color, 1.4F);
		int count = (int) (radius * 12);
		for (int i = 0; i < count; i++) {
			double a = Math.PI * 2 * i / count;
			level.sendParticles(dust, center.x + Math.cos(a) * radius, center.y + 0.2, center.z + Math.sin(a) * radius, 1, 0.05, 0.05, 0.05, 0);
		}
		level.sendParticles(ParticleTypes.CLOUD, center.x, center.y + 0.2, center.z, (int) (radius * 3), radius / 2, 0.1, radius / 2, 0.02);
	}

	/** Directions fanned out around where you're looking, for spread shots. */
	public static List<Vec3> fan(Vec3 look, int count, double degrees) {
		List<Vec3> out = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			double turn = count == 1 ? 0 : Math.toRadians(degrees * (i / (count - 1.0) - 0.5));
			out.add(look.yRot((float) turn));
		}
		return out;
	}

	/** A crooked bolt of lightning between two points. */
	public static void zap(ServerLevel level, Vec3 from, Vec3 to, int color) {
		Vec3 last = from;
		var random = level.getRandom();
		int steps = Math.max(2, (int) (from.distanceTo(to) / 1.6));
		for (int i = 1; i <= steps; i++) {
			Vec3 next = i == steps ? to : from.lerp(to, i / (double) steps).add(random.nextGaussian() * 0.25, random.nextGaussian() * 0.25, random.nextGaussian() * 0.25);
			Net.line(level, 0, last, next, 0.07, 0xFF000000 | color, 5);
			last = next;
		}
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, to.x, to.y, to.z, 6, 0.2, 0.2, 0.2, 0.2);
	}

	/** Moves a mob toward a spot. Bosses and heavy ones barely budge. */
	public static void drag(Mob mob, Vec3 to, double speed) {
		Vec3 way = to.subtract(mob.position());
		double weight = 1 - mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE);
		if (Brain.isSteady(mob) || weight <= 0 || way.length() < 0.6) {
			return;
		}
		mob.setDeltaMovement(way.normalize().scale(speed * weight).add(0, 0.08, 0));
		mob.needsSync = true;
	}

	public static Vec3 away(Vec3 from, LivingEntity target) {
		Vec3 out = new Vec3(target.getX() - from.x, 0, target.getZ() - from.z);
		return out.lengthSqr() < 0.001 ? new Vec3(0, 0, 1) : out.normalize();
	}
}
