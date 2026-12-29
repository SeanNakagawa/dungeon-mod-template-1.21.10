package net.sean.dungeonmod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Things that grow out of the floor, the walls and the ceiling. Only for show: whatever they do to you is up to the attack. client/Growths draws them. */
public enum Grow {
	/** A bush of thorns, size blocks tall. */
	BRIAR,
	/** A thick root that shoots from one place to another, size blocks thick, and goes back at the end. */
	SPIKE,
	/** A root that comes out of the floor, leans back and strikes at 0.6 of its time. size is how tall. */
	WHIP,
	/** A vine between two places that stays, and sways. With the same key as another one it takes its place. */
	ROPE,
	/** A flower. It opens at to.x seconds. */
	FLOWER,
	/** Green light that runs from one place to another. */
	STREAM,
	/** Roots that close over someone, size blocks wide. */
	CAGE,
	/** A ring of grass that runs outward to size blocks and withers behind itself. */
	GRASS,
	/** Iron bars from one place to another, size blocks tall. */
	BARS,
	/** A long arm of bones that reaches from one place to another. */
	ARM,
	/** One straight flash of green. */
	LANCE,
	/** The same in fire. */
	FLAME,
	/** Somebody's life, in small golden lights that run from one place to another. size is how bright it is, and 1 is normal. */
	LIFE,
	/** One pulse of it, all the way through. */
	PULSE;

	public static final int KEYED = 1 << 20;

	public void at(ServerLevel level, Vec3 at, double size, double seconds) {
		from(level, 0, at, Vec3.ZERO, size, seconds);
	}

	public void to(ServerLevel level, Vec3 from, Vec3 to, double size, double seconds) {
		from(level, 0, from, to, size, seconds);
	}

	/** key is 0 for one of its own. */
	public void from(ServerLevel level, int key, Vec3 from, Vec3 to, double size, double seconds) {
		Net.near(level, new Net.Growth(ordinal(), key, from.x, from.y, from.z, to.x, to.y, to.z, (float) size, (int) Math.round(seconds * 20), level.getRandom().nextInt(1000)), from.x, from.z, 110);
	}
}
