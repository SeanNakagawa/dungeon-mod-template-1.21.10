package net.sean.dungeonmod;

/** What one player did in one run. Sent to everyone's games for the TAB board and the results. */
public final class Tally {
	public String id = "", name = "", hero = "";
	public int kills, elites, minis, bosses, downs, deaths, revives;
	/** In shown health. Only what really landed or really healed counts, so hitting a corpse or healing the healthy is worth nothing. */
	public float damage, healed, healedSelf;
	// Only for the board, filled in right before it's sent.
	public int health, mostHealth, mana, mostMana, ultimate, level, entity;
	public boolean down, out;
	/** While they're down: seconds left, and percent of the way back up. */
	public int left, revive;

	void add(Tally other) {
		kills += other.kills;
		elites += other.elites;
		minis += other.minis;
		bosses += other.bosses;
		downs += other.downs;
		deaths += other.deaths;
		revives += other.revives;
		damage += other.damage;
		healed += other.healed;
		healedSelf += other.healedSelf;
	}
}
