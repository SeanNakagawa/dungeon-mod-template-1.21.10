package net.sean.dungeonmod;

/**
 * A hidden room on the outside of a cell. side is 0 for west, 1 for east and 2 for north. Only the plan: Secrets builds it
 * and knows how it opens.
 */
public record Secret(int id, Layout.Room room, Layout.Cell cell, int side, Way way, What what) {
	/** How you get in. */
	public enum Way {
		/** The wall is cracked, and a few hits bring it down. */
		CRACKS,
		/** A small stone button somewhere else on that wall. */
		BUTTON,
		/** Three candles in the room, and all of them have to burn. */
		CANDLES,
		/** An odd skull that turns when you touch it. */
		SKULL
	}

	/** What's inside. */
	public enum What {
		VAULT("Forgotten Vault", 3), VEIN("Aether Vein", 3), SHRINE("Hidden Shrine", 2), CHAMPION("Sealed Champion", 1.5), HERMIT("The Hermit", 1.5),
		RELIC("Relic Chamber", 0.6), ARCHIVE("Buried Archive", 2);

		public final String label;
		final double weight;

		What(String label, double weight) {
			this.label = label;
			this.weight = weight;
		}
	}
}
