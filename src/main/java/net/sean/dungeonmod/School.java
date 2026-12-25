package net.sean.dungeonmod;

import java.util.List;
import java.util.Locale;

/**
 * Every type of magic. Anyone can use any of them. Each hit says which one it is, and only that one's own stat adds to it,
 * on top of Arcana, which helps with all magic. To add one: a line here, and a stat for it if gear should be able to raise it.
 */
public enum School {
	FIRE("Fire", 0xFF7A2A, "flame", Stat.FIRE_ARCANA, true),
	WATER("Water", 0x6FCBFF, "frost", Stat.WATER_ARCANA, true),
	NATURE("Nature", 0x7BE07A, "leaf", Stat.NATURE_ARCANA, true),
	DARK("Dark", 0x8E5AC8, "skull", Stat.DARK_ARCANA, true),
	ARCANE("Arcane", 0x9B7BFF, "rune", Stat.RUNE_ARCANA, true),
	STORM("Storm", 0xFFF27A, "zap", Stat.STORM_ARCANA, true),
	// The strange ones. They come from bosses, and nothing made for the six above helps them.
	GRAVITY("Gravity", 0x6A6CFF, "zone", null, false),
	TIME("Time", 0xE8C87A, "clock", null, false),
	COSMIC("Cosmic", 0xFFB0F0, "star", null, false),
	VOID("Void", 0x5A2A8A, "eye", null, false),
	BLOOD("Blood", 0xD0213A, "drop", Stat.BLOOD_ARCANA, false);

	public final String label, icon;
	public final int color;
	/** What raises only this one, or null. */
	public final Stat stat;
	/** One of the six main schools. The rest are special disciplines. */
	public final boolean main;

	School(String label, int color, String icon, Stat stat, boolean main) {
		this.label = label;
		this.color = color;
		this.icon = icon;
		this.stat = stat;
		this.main = main;
	}

	public static final List<School> MAIN = java.util.Arrays.stream(values()).filter(school -> school.main).toList();

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}
}
