package net.sean.dungeonmod.client;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Grip;
import net.sean.dungeonmod.Net;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Enemies on a spear or on the hooks, and ones knocked flat. The server says who and how; where exactly comes from the pose of whoever
 * holds them, so they stay on the weapon however fast it moves.
 */
public final class Carried {
	private static final class Hold {
		int owner, how, index, all;
		double at = 2.3;
	}

	private record Down(float x, float z, int from, int ticks) {
	}

	private static final Map<Integer, Hold> HELD = new HashMap<>();
	private static final Map<Integer, Down> DOWN = new HashMap<>();
	private static int now;

	private Carried() {
	}

	static void add(Net.Held held) {
		Set<Integer> still = new HashSet<>(held.mobs());
		HELD.entrySet().removeIf(entry -> entry.getValue().owner == held.owner() && !still.contains(entry.getKey()));
		for (int i = 0; i < held.mobs().size(); i++) {
			Hold hold = HELD.computeIfAbsent(held.mobs().get(i), id -> new Hold());
			hold.owner = held.owner();
			hold.how = held.how();
			hold.index = i;
			hold.all = held.mobs().size();
		}
	}

	static void add(Net.Fell fell) {
		DOWN.put(fell.mob(), new Down(fell.x(), fell.z(), now, fell.ticks()));
	}

	static void clear() {
		HELD.clear();
		DOWN.clear();
	}

	static int count() {
		return HELD.size();
	}

	/** After everything else has moved. */
	static void tick(Minecraft client) {
		now++;
		DOWN.values().removeIf(down -> now - down.from > down.ticks + 2);
		for (Map.Entry<Integer, Hold> entry : List.copyOf(HELD.entrySet())) {
			Hold hold = entry.getValue();
			Entity mob = client.level.getEntity(entry.getKey());
			if (mob == null || !(client.level.getEntity(hold.owner) instanceof Player owner) || WeaponMotion.of(owner) == null) {
				if (mob == null || client.level.getEntity(hold.owner) == null) {
					HELD.remove(entry.getKey());
				}
				continue;
			}
			WeaponMotion motion = WeaponMotion.of(owner);
			float[][] pose = motion.at(1, false);
			Vec3 to;
			double tall = mob.getBbHeight();
			if (hold.how == Grip.SLAM) {
				float[] chest = pose[Poses.HELD];
				Vector3f feet = Poses.turn(chest).transform(new Vector3f(0, (float) (1.05 * (1 - tall / 1.87)), 0)).add(chest[0], chest[1], chest[2]);
				to = WeaponMotion.world(owner, feet, 1, false);
			} else if (hold.how == Grip.REVERSAL && motion.part(1) > 0.27F) { // ripped off, and landing in a row in front of them
				float across = (hold.index - (hold.all - 1) / 2F) * 0.85F;
				to = mob.position().lerp(WeaponMotion.world(owner, new Vector3f(across, 0.1F, -1.6F), 1, false), 0.5);
			} else { // threaded on the shaft by the middle, newest at the tip
				hold.at += (2.25 - 0.42 * (hold.all - 1 - hold.index) - hold.at) * 0.5;
				float[] spear = pose[Poses.RIGHT_ITEM];
				Vector3f on = Poses.turn(spear).transform(new Vector3f(0, (float) hold.at, 0)).add(spear[0], spear[1], spear[2]);
				Vec3 middle = WeaponMotion.world(owner, on, 1, false);
				to = new Vec3(middle.x, Math.max(owner.getY(), middle.y - tall * 0.55), middle.z);
			}
			mob.getInterpolation().cancel();
			mob.setPos(to);
			mob.setDeltaMovement(Vec3.ZERO);
			float yaw = owner.yBodyRot + 180;
			mob.setYRot(yaw);
			mob.setXRot(0);
			if (mob instanceof LivingEntity living) {
				living.yBodyRot = living.yBodyRotO = yaw;
				living.yHeadRot = living.yHeadRotO = yaw;
			}
		}
	}

	/** How the whole body is turned on top of the way it stands, or null. body is the way it faces, in degrees. */
	public static Quaternionf turned(LivingEntity mob, float body, float partial) {
		Hold hold = HELD.get(mob.getId());
		if (hold != null && Minecraft.getInstance().level.getEntity(hold.owner) instanceof Player owner && WeaponMotion.of(owner) != null) {
			if (hold.how != Grip.SLAM) {
				return new Quaternionf().rotationY((float) Math.toRadians(180 - body)).rotateX(0.14F).rotateY((float) Math.toRadians(body - 180)); // hanging back a little
			}
			float[][] pose = WeaponMotion.of(owner).at(partial, false);
			return new Quaternionf().rotationY((float) Math.toRadians(180 - WeaponMotion.facing(owner, partial, false))).mul(Poses.turn(pose[Poses.HELD])).rotateY((float) Math.toRadians(body - 180));
		}
		Down down = DOWN.get(mob.getId());
		if (down == null) {
			return null;
		}
		float in = Math.min(1, (now - down.from + partial) / 4), out = Math.min(1, Math.max(0, down.from + down.ticks - now - partial) / 5), k = Math.min(in, out);
		return k <= 0 ? null : new Quaternionf().rotationAxis(1.45F * k * k * (3 - 2 * k), new Vector3f(down.z, 0, -down.x).normalize());
	}

	/** Lying down, it has to come up by half its own thickness. */
	public static float raised(LivingEntity mob) {
		return DOWN.containsKey(mob.getId()) && !HELD.containsKey(mob.getId()) ? 0.14F : 0;
	}
}
