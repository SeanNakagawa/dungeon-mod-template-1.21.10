package net.sean.dungeonmod;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Rolls items for bosses, mobs and chests. An item keeps what it is, but its numbers are a little different every time:
 * its own stats grow with the rarity and the floor, and better rarities add random extra ones.
 */
public final class Loot {
	private static final float PER_FLOOR = 0.15F;
	private static final String[] NAMES = {"Howling", "Gravebound", "Oathless", "Red", "Cracked", "Hollow", "Ashen", "Drowned", "Patient", "Nameless"};

	private Loot() {
	}

	/** Something for this player. Usually for their class, and never worse than least. */
	public static ItemStack roll(RandomSource random, int floor, float luck, HeroClass hero, Rarity least) {
		float what = random.nextFloat();
		List<Item> pool = what < 0.5F ? weaponsFor(hero, random) : what < 0.75F ? ModItems.EQUIPMENT : ModItems.ARMOR;
		return roll(pool.get(random.nextInt(pool.size())), Rarity.roll(random, luck, least), floor, hero, random);
	}

	public static ItemStack weapon(RandomSource random, int floor, float luck, HeroClass hero, Rarity least) {
		List<Item> pool = weaponsFor(hero, random);
		return roll(pool.get(random.nextInt(pool.size())), Rarity.roll(random, luck, least), floor, hero, random);
	}

	private static List<Item> weaponsFor(HeroClass hero, RandomSource random) {
		if (random.nextInt(5) == 0) {
			return ModItems.WEAPONS; // something for a friend, or for trying out
		}
		return ModItems.WEAPONS.stream().filter(item -> new ItemStack(item).get(Gear.WEAPON).type().classes().contains(hero)).toList();
	}

	/** This exact item at this rarity, with its own roll. */
	public static ItemStack roll(Item item, Rarity least, int floor, HeroClass hero, RandomSource random) {
		ItemStack stack = new ItemStack(item);
		Rarity rarity = stack.has(Gear.ORB) && least.ordinal() < Rarity.EPIC.ordinal() ? Rarity.EPIC : least; // no orb is ordinary
		float grown = (float) rarity.power * (1 + (floor - 1) * PER_FLOOR);
		Gear.Weapon plain = stack.get(Gear.WEAPON);
		if (plain != null) {
			stack.set(Gear.WEAPON, plain.withDamage(Math.round(plain.damage() * grown * vary(random))));
		}
		Map<Stat, Float> stats = new EnumMap<>(Stat.class);
		stack.getOrDefault(Gear.STATS, StatBlock.NONE).values().forEach((stat, amount) ->
				stats.put(stat, amount * (stat == Stat.PIERCE ? 1 : (float) rarity.power * vary(random)))); // a sure pierce stays one
		List<Stat> pool = extras(hero);
		for (int i = 0; i < rarity.ordinal(); i++) {
			Stat stat = pool.get(random.nextInt(pool.size()));
			stats.merge(stat, (float) typical(stat) * (float) rarity.power * vary(random), Float::sum);
		}
		stack.set(Gear.STATS, round(StatBlock.of(stats)));
		stack.set(Gear.RARITY, rarity.id());
		stack.set(Gear.ITEM_LEVEL, itemLevel(floor, rarity));
		if (rarity.ordinal() > 0) {
			String name = NAMES[random.nextInt(NAMES.length)] + " " + stack.getHoverName().getString().replace("Berserker ", "").replace("Training ", "");
			stack.set(DataComponents.CUSTOM_NAME, Component.literal(name).withStyle(style -> style.withColor(rarity.color).withItalic(false)));
		}
		return stack;
	}

	/** How deep it's from, plus a little for its rarity. */
	private static int itemLevel(int floor, Rarity rarity) {
		return Formulas.mobLevel(floor, 0) + rarity.ordinal();
	}

	/** A unique keeps its name and always has the same kinds of stats. Only how strong they are changes. */
	public static ItemStack unique(Item item, int floor, RandomSource random) {
		ItemStack stack = new ItemStack(item);
		Rarity rarity = Gear.rarity(stack);
		float grown = 1 + (floor - 1) * PER_FLOOR;
		Gear.Weapon plain = stack.get(Gear.WEAPON);
		if (plain != null) {
			stack.set(Gear.WEAPON, plain.withDamage(Math.round(plain.damage() * grown * vary(random))));
		}
		Map<Stat, Float> stats = new EnumMap<>(Stat.class);
		stack.getOrDefault(Gear.STATS, StatBlock.NONE).values().forEach((stat, amount) -> stats.put(stat, amount * vary(random)));
		stack.set(Gear.STATS, round(StatBlock.of(stats)));
		stack.set(Gear.ITEM_LEVEL, itemLevel(floor, rarity));
		return stack;
	}

	private static float vary(RandomSource random) {
		return 1 + (random.nextFloat() * 2 - 1) * (float) Rarity.SPREAD;
	}

	/** To the nearest half, so tooltips stay readable. */
	static StatBlock round(StatBlock stats) {
		Map<Stat, Float> rounded = new EnumMap<>(Stat.class);
		stats.values().forEach((stat, amount) -> rounded.put(stat, stat == Stat.MANA_REGEN ? Math.round(amount * 10) / 10F : Math.round(amount * 2) / 2F));
		return StatBlock.of(rounded);
	}

	/** What the random extra stats can be, by who it dropped for. */
	private static List<Stat> extras(HeroClass hero) {
		return switch (hero) {
			case BERSERKER -> List.of(Stat.ATTACK_POWER, Stat.BLOODLUST, Stat.BRUTE, Stat.MULTI_HIT, Stat.CRIT_CHANCE, Stat.CRIT_DAMAGE, Stat.MAX_HEALTH, Stat.DEFENSE, Stat.LUCK);
			case MAGE -> List.of(Stat.ARCANA, Stat.FIRE_ARCANA, Stat.WATER_ARCANA, Stat.NATURE_ARCANA, Stat.DARK_ARCANA, Stat.RUNE_ARCANA, Stat.STORM_ARCANA, Stat.MANA, Stat.MANA_REGEN, Stat.COOLDOWN, Stat.THRIFT, Stat.MENDING, Stat.MAX_HEALTH, Stat.LUCK);
			case MARKSMAN -> List.of(Stat.DEADEYE, Stat.LONGSHOT, Stat.MULTISHOT, Stat.PIERCE, Stat.CRIT_CHANCE, Stat.CRIT_DAMAGE, Stat.ATTACK_SPEED, Stat.MOVE_SPEED, Stat.LUCK);
		};
	}

	/** A fair amount of each stat for one roll on a common item. */
	static double typical(Stat stat) {
		return switch (stat) {
			case MAX_HEALTH, MANA, BLOODLUST, LONGSHOT, MULTISHOT, PIERCE -> 12;
			case MANA_REGEN -> 0.7;
			case THRIFT, HEALING, ABILITY_DAMAGE -> 4;
			case CRIT_CHANCE, COOLDOWN, MOVE_SPEED -> 3;
			case BRUTE, ATTACK_SPEED, MULTI_HIT -> 5;
			default -> 8;
		};
	}
}
