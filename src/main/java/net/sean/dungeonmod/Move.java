package net.sean.dungeonmod;

/** Something a player's body does, shown to everyone nearby. The poses are in client/CombatAnimation. */
public enum Move {
	SLASH_RIGHT(9), SLASH_LEFT(9), SLAM(14), CHARGE(10), CYCLONE(38), RAGE(16), LEAP(60), LAND(14), CAST(9), CAST_LONG(52), SHOOT(9);

	public final int ticks;

	Move(int ticks) {
		this.ticks = ticks;
	}
}
