package net.sean.dungeonmod;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import net.minecraft.world.entity.LivingEntity;

/**
 * Something a player can cast. The server runs cast; the client only reads the rest.
 * Mana and cooldown are taken care of before cast is called. Ultimates use charge instead.
 */
public record Ability(String id, String name, String description, String icon, int color, int mana, int cooldown, boolean ultimate, Consumer<Hero> cast,
		Aim.Side aim, double range, BiConsumer<Hero, LivingEntity> on) {
	public static Ability of(String id, String name, String icon, int color, int mana, int cooldownTicks, String description, Consumer<Hero> cast) {
		return new Ability(id, name, description, icon, color, mana, cooldownTicks, false, cast, null, 0, null);
	}

	public static Ability ultimate(String id, String name, String icon, int color, String description, Consumer<Hero> cast) {
		return new Ability(id, name, description, icon, color, 0, 0, true, cast, null, 0, null);
	}

	/** One where you first pick a teammate or an enemy: left click for yes, right click for no. */
	public static Ability aimed(String id, String name, String icon, int color, int mana, int cooldownTicks, Aim.Side side, double range, String description, BiConsumer<Hero, LivingEntity> on) {
		return new Ability(id, name, description, icon, color, mana, cooldownTicks, false, hero -> {
		}, side, range, on);
	}
}
