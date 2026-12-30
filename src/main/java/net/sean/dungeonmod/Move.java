package net.sean.dungeonmod;

/** Something a player's body does, shown to everyone nearby. The poses are in client/CombatAnimation. */
public enum Move {
	SLASH_RIGHT(9), SLASH_LEFT(9), SLAM(14), CHARGE(10), CYCLONE(38), RAGE(16), LEAP(60), LAND(14), CAST(9), CAST_LONG(52), SHOOT(9),
	BACKHAND(9), CLEAVE_RIGHT(14), CLEAVE_LEFT(14), OVERHEAD(20), THRUST(10), STAB_RIGHT(5), STAB_LEFT(5), WHIP(14),
	DRAW(400), READ(32), GUN(6), GUN_HEAVY(16), RELOAD(18), THROW(8), PULL(14), OFF_HAND_GUN(14),
	/** One-handed: a thrust, quick cuts, and both blades crossing. */
	LUNGE(8), CUT_RIGHT(5), CUT_LEFT(5), CROSS(13), DASH(6),
	/** The flail: thrown out, spun overhead, and swept around. */
	LASH_RIGHT(10), LASH_LEFT(10), SPIN(400), SWEEP_RIGHT(15), SWEEP_LEFT(15),
	/** Behind a longsword. */
	GUARD(400), COUNTER_RIGHT(13), COUNTER_LEFT(13),
	/** An axe over someone's shoulder, and the pull. */
	HAUL(18), HAUL_BOTH(18),
	/** The Vanguard: the leap, fists into the ground after it, a stomp, arms up, the run and the blow at its end, one knee down and everything let go. */
	VAULTING(60), POUND(10), STOMP(15), BRACE(400), BULLDOZE(400), RAM(13), KNEEL(400), BURST(18),
	/** Landfall: up off both feet, and both fists together. Skybreaker: hanging there, coming down, and one fist and one knee in the floor. */
	SOAR(60), SMASH(13), HANG(400), DIVE(40), CRASH(24),
	/** A hit turned away, the weapon held across and a boot from behind it, both hands out, plates closing, something put up in front, a fist on the chest and the weapon struck on the floor. */
	FLICK(7), CROSSED(400), KICK(10), WARD(400), HARDEN(9), RAISE(11), SHOUT(16), PLANT(14);

	public final int ticks;

	Move(int ticks) {
		this.ticks = ticks;
	}
}
