package net.sean.dungeonmod;

/** Something a player's body does, shown to everyone nearby. The poses are in client/CombatAnimation. */
public enum Move {
	SLASH_RIGHT(9), SLASH_LEFT(9), SLAM(14), CHARGE(10), CYCLONE(38), RAGE(16), LEAP(60), LAND(14), CAST(9), CAST_LONG(52), SHOOT(9),
	BACKHAND(9), CLEAVE_RIGHT(14), CLEAVE_LEFT(14), OVERHEAD(20), THRUST(10), STAB_RIGHT(5), STAB_LEFT(5), WHIP(14),
	DRAW(400), READ(32), GUN(6), GUN_HEAVY(16), RELOAD(18), THROW(8), PULL(14), OFF_HAND_GUN(14);

	public final int ticks;

	Move(int ticks) {
		this.ticks = ticks;
	}
}
