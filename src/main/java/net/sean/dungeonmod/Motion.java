package net.sean.dungeonmod;

/**
 * Whole poses for the weapons that are modeled in 3D: the body, both hands and the weapon itself, recorded from the weapon workshop.
 * They're in assets/dungeon-mod/poses, and client/Motions plays them. ticks is how long one takes at normal speed.
 */
public enum Motion {
	HAMMER_DRAG(20), HAMMER_LEFT(21), HAMMER_HELD(20), HAMMER_RIGHT(21), HAMMER_RETURN(11), HAMMER_SMASH(22),
	SPEAR_POINT(20), SPEAR_JAB(10), SPEAR_LANCE(20), SPEAR_DRIVE(12), SPEAR_CRASH(14), SPEAR_REVERSAL(29), SPEAR_VAULT(44),
	HOOK_STANCE(80), HOOK_WEAVE(47), HOOK_GUARD(34), HOOK_ORBIT(45), HOOK_ORBIT_ON(16), HOOK_ORBIT_END(21),
	HOOK_THROW(8), HOOK_PULL(9), HOOK_FLY(24), HOOK_SLAM(47), HOOK_MISS(18);

	public final int ticks;

	Motion(int ticks) {
		this.ticks = ticks;
	}

	/** Goes on until something else comes along. */
	public boolean lasts() {
		return this == SPEAR_LANCE || this == HOOK_PULL || this == HOOK_THROW;
	}
}
