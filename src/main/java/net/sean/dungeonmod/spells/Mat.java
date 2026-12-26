package net.sean.dungeonmod.spells;

import java.util.HashMap;
import java.util.Map;

/** A texture for a cuboid. soft ones thin out with veil. */
public record Mat(String name, boolean soft) {
	private static final Map<String, Mat> ALL = new HashMap<>();
	private static final Map<String, Arr> MANY = new HashMap<>();
	static final Mat MOTE = of("mote");

	static synchronized Mat of(String name) {
		return ALL.computeIfAbsent(name, key -> new Mat(key, key.matches("mote|puff|ice|snow|foam|(water|deep)G?\\d")));
	}

	/** The steps of something that moves. */
	static synchronized Arr many(String name) {
		return MANY.computeIfAbsent(name, key -> {
			Object[] all = new Object[key.equals("flame") ? 4 : 6];
			for (int i = 0; i < all.length; i++) {
				all[i] = of(key + i);
			}
			return Arr.all(all);
		});
	}
}
