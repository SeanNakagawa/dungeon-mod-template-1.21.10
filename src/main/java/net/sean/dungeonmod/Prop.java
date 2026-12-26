package net.sean.dungeonmod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/** An item flying through the air, on the server's side: move it every tick, then remove it. client/Props draws it. */
public final class Prop {
	private static int next = 1;

	private final int id = next++;
	private final ServerLevel level;
	private final Item item;
	private final int spin;
	private int owner = -1, index;
	private float size = 1, yaw, pitch;
	private Vec3 at = Vec3.ZERO;

	/** spin is one of the ones in Net.Prop. */
	public Prop(ServerLevel level, Item item, int spin) {
		this.level = level;
		this.item = item;
		this.spin = spin;
	}

	public Prop size(double size) {
		this.size = (float) size;
		return this;
	}

	/** This is someone's floating orb, so it's not drawn beside them while it's away. */
	Prop orbOf(int entity, int index) {
		owner = entity;
		this.index = index;
		return this;
	}

	/** way is where it's going, for the ones that point. */
	public void move(Vec3 to, Vec3 way) {
		at = to;
		if (way.lengthSqr() > 1.0E-6) {
			yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
			pitch = (float) Math.toDegrees(-Math.atan2(way.y, Math.hypot(way.x, way.z)));
		}
		send(false);
	}

	public void remove() {
		send(true);
	}

	ServerLevel level() {
		return level;
	}

	private void send(boolean gone) {
		Net.near(level, new Net.Prop(id, BuiltInRegistries.ITEM.getId(item), owner, index, at.x, at.y, at.z, yaw, pitch, spin, size, gone), at.x, at.z, 96);
	}
}
