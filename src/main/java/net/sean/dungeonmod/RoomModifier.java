package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

/**
 * Something that's different about one room. Players see its name, picture and description as they come in, and it stays
 * on screen while they fight there. What each one does is here and in Encounter, and all the numbers are in Config.
 */
public enum RoomModifier {
	BLOOD_MOON("Blood Moon", "drop", 0xE8402C, 2, "Enemies are tougher and hit harder, but drop better loot."),
	ARCANE_INSTABILITY("Arcane Instability", "rune", 0x9B7BFF, 1, "Abilities cost a third less, and spells do unexpected things."),
	REINFORCEMENTS("Reinforcements", "sword", 0xFFB43C, 1, "More enemies keep arriving."),
	CURSED_GROUND("Cursed Ground", "skull", 0x8E5AC8, 2, "Standing still for too long curses you."),
	FRENZY("Frenzy", "rage", 0xFF4A3A, 3, "Enemies get faster the more they're hurt."),
	EMPOWERED("Empowered Enemies", "star", 0xFFD35C, 3, "They start out stronger, and one of them is an elite."),
	FRAGILE_REALITY("Fragile Reality", "zone", 0x7FD4FF, 4, "Parts of the floor give way."),
	MANA_DROUGHT("Mana Drought", "water", 0x4FA0FF, 2, "Mana barely comes back by itself, but every kill gives some."),
	PREDATORS("Predator's Domain", "eye", 0xC8FF5A, 4, "Enemies are faster and go for whoever is alone."),
	TREASURE_CURSE("Treasure Curse", "clover", 0xFFD23F, 1, "Enemies are more dangerous, and carry twice the riches.");

	/** These would be unfair together. */
	private static final List<Set<RoomModifier>> CLASHES = List.of(Set.of(BLOOD_MOON, EMPOWERED), Set.of(FRENZY, PREDATORS), Set.of(CURSED_GROUND, FRAGILE_REALITY),
			Set.of(BLOOD_MOON, TREASURE_CURSE), Set.of(REINFORCEMENTS, EMPOWERED), Set.of(ARCANE_INSTABILITY, MANA_DROUGHT), Set.of(BLOOD_MOON, REINFORCEMENTS));

	public final String label, icon, description;
	public final int color, firstFloor;

	RoomModifier(String label, String icon, int color, int firstFloor, String description) {
		this.label = label;
		this.icon = icon;
		this.color = color;
		this.firstFloor = firstFloor;
		this.description = description;
	}

	public boolean goesWith(List<RoomModifier> others) {
		return !others.contains(this) && CLASHES.stream().noneMatch(pair -> pair.contains(this) && others.stream().anyMatch(pair::contains));
	}

	/** What a room on this floor gets, usually nothing. */
	public static List<RoomModifier> pick(int floor, Random random) {
		Config.RoomModifiers config = Config.get().roomModifiers;
		List<RoomModifier> picked = new ArrayList<>();
		float chance = config.chance + floor * config.perFloor;
		int most = floor >= config.twoFromFloor ? 2 : 1;
		while (picked.size() < most && random.nextFloat() < (picked.isEmpty() ? chance : chance / 2)) {
			List<RoomModifier> open = java.util.Arrays.stream(values()).filter(one -> one.firstFloor <= floor && one.goesWith(picked)).toList();
			picked.add(open.get(random.nextInt(open.size())));
		}
		return picked;
	}

	// ---- What they do to players ----

	private static boolean on(ServerPlayer player, RoomModifier modifier) {
		Encounter encounter = Dungeon.encounterOf(player);
		return encounter != null && encounter.isFighting() && encounter.modifiers.contains(modifier);
	}

	static StatBlock stats(ServerPlayer player) {
		return on(player, ARCANE_INSTABILITY) ? StatBlock.of(Stat.THRIFT, Config.get().roomModifiers.instabilityMana) : StatBlock.NONE;
	}

	/** How much of their mana regeneration is left. */
	static float regen(ServerPlayer player) {
		return on(player, MANA_DROUGHT) ? Config.get().roomModifiers.droughtRegen : 1;
	}

	static void slain(Hero hero, Mob mob) {
		if (on(hero.player, MANA_DROUGHT)) {
			hero.gainMana(Config.get().roomModifiers.droughtManaPerKill);
		}
	}

	/** A spell hit something. In an unstable room that sometimes does more. */
	static void spell(Hero hero, Mob mob, Hit hit) {
		if (!on(hero.player, ARCANE_INSTABILITY) || hero.player.getRandom().nextFloat() >= Config.get().roomModifiers.instabilityChance) {
			return;
		}
		School school = School.MAIN.get(hero.player.getRandom().nextInt(School.MAIN.size()));
		switch (school) {
			case FIRE -> Perks.burst(hero, mob.position(), 3, 0.7, School.FIRE, Status.BURN, 60);
			case WATER -> Status.put(mob, Status.CHILL, 80, 3, 0, hero);
			case NATURE -> Status.put(mob, Status.ROOT, 40, 1, 0, hero);
			case DARK -> Status.put(mob, Status.CURSED, 100, 1, 0, hero);
			case STORM -> Spell.around(hero.world(), mob.position(), 7).stream().filter(other -> other != mob).limit(2).forEach(other -> {
				Spell.zap(hero.world(), mob.getBoundingBox().getCenter(), other.getBoundingBox().getCenter(), school.color);
				Combat.hit(hero, other, Hit.magic(School.STORM, 0.6).proc());
			});
			default -> hero.gainMana(12);
		}
	}
}
