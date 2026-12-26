package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Enemies someone is holding on to, on a spear or on the hooks. They can't act and nobody can hurt them until they're let go. */
public final class Grip {
	/** How they hang there, which only the drawing cares about. */
	public static final int NONE = 0, LANCE = 1, REVERSAL = 2, VAULT = 3, SLAM = 4;

	private static final Map<Mob, Hero> HELD = new HashMap<>();

	private Grip() {
	}

	public static boolean isHeld(LivingEntity target) {
		return target instanceof Mob mob && HELD.containsKey(mob);
	}

	static void take(Mob mob, Hero hero) {
		HELD.put(mob, hero);
		mob.setNoAi(true);
		mob.setDeltaMovement(Vec3.ZERO);
		mob.fallDistance = 0;
	}

	/** Back to normal, as close to that spot as it fits. */
	static void free(Mob mob, Vec3 at) {
		Hero hero = HELD.remove(mob);
		if (hero == null) {
			return;
		}
		if (!mob.isRemoved()) {
			Vec3 home = hero.player.position();
			for (int i = 0; i <= 10; i++) {
				Vec3 spot = at.lerp(home, i / 10.0).add(0, 0.05, 0);
				AABB box = mob.getBoundingBox().move(spot.subtract(mob.position()));
				if (i == 10 || mob.level().noCollision(mob, box)) {
					mob.snapTo(spot);
					break;
				}
			}
			mob.setNoAi(Status.isHelpless(mob));
			mob.setDeltaMovement(Vec3.ZERO);
			mob.needsSync = true;
		}
	}

	static void hold(Mob mob, Vec3 at) {
		mob.setPos(at.x, at.y, at.z);
		mob.setDeltaMovement(Vec3.ZERO);
		mob.fallDistance = 0;
	}

	/** Lets go of everyone this player holds, right where they are. */
	static void freeAll(Hero hero) {
		boolean any = false;
		for (Mob mob : of(hero)) {
			free(mob, mob.position());
			any = true;
		}
		if (any) {
			Net.grip(hero.player, NONE, List.of());
		}
	}

	private static List<Mob> of(Hero hero) {
		List<Mob> all = new ArrayList<>();
		HELD.forEach((mob, holder) -> {
			if (holder == hero) {
				all.add(mob);
			}
		});
		return all;
	}

	public static void clearAll() {
		HELD.clear();
	}
}
