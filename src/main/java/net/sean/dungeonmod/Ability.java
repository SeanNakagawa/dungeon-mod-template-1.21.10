package net.sean.dungeonmod;

import java.util.function.Consumer;

/**
 * Something a player can cast. The server runs cast; the client only reads the rest.
 * Mana and cooldown are taken care of before cast is called. Ultimates use charge instead.
 */
public record Ability(String id, String name, String description, String icon, int color, int mana, int cooldown, boolean ultimate, Consumer<Hero> cast) {
	public static Ability of(String id, String name, String icon, int color, int mana, int cooldownTicks, String description, Consumer<Hero> cast) {
		return new Ability(id, name, description, icon, color, mana, cooldownTicks, false, cast);
	}

	public static Ability ultimate(String id, String name, String icon, int color, String description, Consumer<Hero> cast) {
		return new Ability(id, name, description, icon, color, 0, 0, true, cast);
	}
}
