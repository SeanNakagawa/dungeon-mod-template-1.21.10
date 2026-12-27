package net.sean.dungeonmod;

/**
 * Whole poses for the weapons that are modeled in 3D: the body, both hands and the weapon itself, recorded from the weapon workshop.
 * They're in assets/dungeon-mod/poses, and client/Motions plays them. ticks is how long one takes at normal speed.
 */
public enum Motion {
	HAMMER_DRAG(20), HAMMER_LEFT(21), HAMMER_HELD(20), HAMMER_RIGHT(21), HAMMER_RETURN(11), HAMMER_SMASH(22),
	SPEAR_POINT(20), SPEAR_JAB(10), SPEAR_LANCE(20), SPEAR_DRIVE(12), SPEAR_CRASH(14), SPEAR_REVERSAL(29), SPEAR_VAULT(44),
	HOOK_STANCE(80), HOOK_WEAVE(47), HOOK_GUARD(34), HOOK_ORBIT(45), HOOK_ORBIT_ON(16), HOOK_ORBIT_END(21),
	HOOK_THROW(8), HOOK_PULL(9), HOOK_FLY(24), HOOK_SLAM(47), HOOK_MISS(18),
	/** From here on they're worked out in client/Aimed instead of recorded. */
	LONGBOW_DRAW(20), LONGBOW_LOOSE(7), SHORTBOW_SHOT(7), SHORTBOW_VOLLEY(11), CROSSBOW_CRANK(24), CROSSBOW_FIRE(10), CROSSBOW_LOAD(12),
	REPEATER_FIRE(8), REPEATER_VENT(26), HANDBOWS_RIGHT(7), HANDBOWS_LEFT(7), HANDBOWS_FAN(14), BALLISTA_CRANK(50), BALLISTA_FIRE(18),
	RIFLE_FIRE(16), PISTOL_FIRE(9), KNIFE_THROW(8), KNIFE_LEFT(8), KNIFE_REND(14), HANDBOWS_PULL(30), FLAIL_LASH_RIGHT(10), FLAIL_LASH_LEFT(10), FLAIL_SPIN(20), FLAIL_SWEEP_RIGHT(15), FLAIL_SWEEP_LEFT(15), DISC_THROW(9), DISC_CATCH(6), BELLOWS_SPRAY(20), BELLOWS_BLAST(14), MORTAR_FIRE(18);

	public final int ticks;

	Motion(int ticks) {
		this.ticks = ticks;
	}

	/** Goes on until something else comes along. */
	public boolean lasts() {
		return this == SPEAR_LANCE || this == HOOK_PULL || this == HOOK_THROW
				|| this == LONGBOW_DRAW || this == CROSSBOW_CRANK || this == BALLISTA_CRANK || this == BELLOWS_SPRAY || this == HANDBOWS_PULL || this == FLAIL_SPIN;
	}
}
