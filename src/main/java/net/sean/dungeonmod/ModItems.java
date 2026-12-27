package net.sean.dungeonmod;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

public final class ModItems {
	// Protection comes from our own Defense stat, so the game's armor points stay at 0.
	private static final ArmorMaterial BERSERKER = new ArmorMaterial(20,
			Map.of(ArmorType.HELMET, 0, ArmorType.CHESTPLATE, 0, ArmorType.LEGGINGS, 0, ArmorType.BOOTS, 0),
			10, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0,
			TagKey.create(Registries.ITEM, DungeonMod.id("repairs_berserker_armor")),
			ResourceKey.create(EquipmentAssets.ROOT_ID, DungeonMod.id("berserker")));

	/** Training dummies, one for every look. */
	public static final List<Item> DUMMIES = java.util.stream.IntStream.range(0, Dummy.LOOKS.length).mapToObj(i -> item(Dummy.LOOKS[i], properties -> new Dummy.Kit(properties, i), new Item.Properties())).toList();

	// Riches. Walking over one adds its worth to your coins, see Riches.
	public static final Item COIN = item("coin", Item::new, new Item.Properties());
	public static final Item COIN_STACK = item("coin_stack", Item::new, new Item.Properties());
	public static final Item GEM = item("gem", Item::new, new Item.Properties());
	public static final Item GOLD_BAR = item("gold_bar", Item::new, new Item.Properties());
	public static final Item CROWN = item("crown", Item::new, new Item.Properties());
	// Shown on the floor for run rewards. Nobody carries these.
	public static final Item HEALTH_SHARD = item("health_shard", Item::new, new Item.Properties());
	public static final Item ARMOR_SHARD = item("armor_shard", Item::new, new Item.Properties());
	public static final Item MANA_SHARD = item("mana_shard", Item::new, new Item.Properties());
	public static final Item REWARD_ORB = item("reward_orb", Item::new, new Item.Properties());
	public static final Item CHISEL = item("chisel", ChiselItem::new, new Item.Properties());

	// ---- Weapons. One plain item of every type, as a starting point for real ones. ----

	public static final Item BERSERKER_AXE = weapon("berserker_axe", WeaponType.AXE, 35, StatBlock.NONE);
	public static final Item LONGSWORD = weapon("iron_longsword", WeaponType.LONGSWORD, 62, StatBlock.of(Stat.BRUTE, 8));
	public static final Item SHORTSWORD = weapon("duelist_shortsword", WeaponType.SHORTSWORD, 30, StatBlock.of(Stat.CRIT_CHANCE, 3));
	public static final Item DAGGER = weapon("shadow_dagger", WeaponType.DAGGER, 17, StatBlock.of(Stat.CRIT_CHANCE, 5, Stat.MULTI_HIT, 5));
	public static final Item HAMMER = weapon("stone_hammer", WeaponType.HAMMER, 95, StatBlock.of(Stat.DEFENSE, 6));
	public static final Item SPEAR = weapon("guard_spear", WeaponType.SPEAR, 58, StatBlock.of(Stat.CRIT_DAMAGE, 10));
	public static final Item CHAIN_WHIP = weapon("chain_whip", WeaponType.CHAIN, 48, StatBlock.of(Stat.ATTACK_POWER, 6));

	public static final Item TRAINING_STAFF = weapon("training_staff", WeaponType.STAFF, 58, StatBlock.of(Stat.MANA, 20));
	public static final Item WAND = weapon("apprentice_wand", WeaponType.WAND, 26, StatBlock.of(Stat.MANA_REGEN, 0.5));
	public static final Item TOME = weapon("grave_tome", WeaponType.TOME, 120, StatBlock.of(Stat.ARCANA, 8));
	public static final Item MENDING_ORB = orb("mending_orb", OrbKind.MENDING, 20, StatBlock.of(Stat.MENDING, 15));
	public static final Item WARDING_ORB = orb("warding_orb", OrbKind.WARDING, 20, StatBlock.of(Stat.DEFENSE, 10));
	public static final Item STINGING_ORB = orb("stinging_orb", OrbKind.STINGING, 20, StatBlock.of(Stat.ARCANA, 8));
	public static final Item RING_ORB = orb("ring_orb", OrbKind.RINGS, 34, StatBlock.of(Stat.ARCANA, 12));

	public static final Item TRAINING_BOW = weapon("training_bow", WeaponType.SHORTBOW, 26, StatBlock.of(Stat.CRIT_CHANCE, 5));
	public static final Item SEEKER_BOW = weapon("seeker_bow", WeaponType.SHORTBOW, 21, StatBlock.of(Stat.DEADEYE, 6), Trait.HOMING);
	public static final Item LONGBOW = weapon("hunter_longbow", WeaponType.LONGBOW, 85, StatBlock.of(Stat.LONGSHOT, 12, Stat.PIERCE, 100));
	public static final Item CROSSBOW = weapon("heavy_crossbow", WeaponType.CROSSBOW, 95, StatBlock.of(Stat.PIERCE, 50));
	public static final Item REPEATER = weapon("repeating_crossbow", WeaponType.REPEATER, 34, StatBlock.of(Stat.MULTISHOT, 10));
	public static final Item PISTOL = weapon("flintlock_pistol", WeaponType.PISTOL, 44, StatBlock.of(Stat.MOVE_SPEED, 3));
	public static final Item RIFLE = weapon("flintlock_rifle", WeaponType.RIFLE, 92, StatBlock.of(Stat.DEADEYE, 15));
	public static final Item HANDCANNON = weapon("handcannon", WeaponType.HANDCANNON, 70, StatBlock.NONE);
	public static final Item KNIFE = weapon("throwing_knife", WeaponType.KNIFE, 26, StatBlock.of(Stat.CRIT_CHANCE, 5));
	public static final Item TOMAHAWK = weapon("tomahawk", WeaponType.TOMAHAWK, 40, StatBlock.of(Stat.CRIT_DAMAGE, 10));
	public static final Item JAVELIN = weapon("throwing_spear", WeaponType.JAVELIN, 62, StatBlock.of(Stat.PIERCE, 100));
	public static final Item CHAKRAM = weapon("chakram", WeaponType.CHAKRAM, 52, StatBlock.of(Stat.CRIT_DAMAGE, 12));
	public static final Item HANDBOWS = weapon("hand_crossbows", WeaponType.HANDBOWS, 23, StatBlock.of(Stat.ATTACK_SPEED, 5));
	public static final Item BALLISTA = weapon("heavy_ballista", WeaponType.BALLISTA, 260, StatBlock.of(Stat.PIERCE, 100));
	public static final Item BELLOWS = item("cinder_bellows", Item::new, unique("epic", StatBlock.of(Stat.ATTACK_POWER, 10, Stat.DEFENSE, 8), "Mind the wind.")
			.component(Gear.WEAPON, new Gear.Weapon(WeaponType.BELLOWS, 17, School.ARCANE)));
	public static final Item MORTAR = item("rivet_mortar", Item::new, unique("epic", StatBlock.of(Stat.CRIT_DAMAGE, 20, Stat.MAX_HEALTH, 12), "Some assembly required. Briefly.")
			.component(Gear.WEAPON, new Gear.Weapon(WeaponType.MORTAR, 140, School.ARCANE)));
	/** Only ever seen in the air. */
	public static final Item HEAVY_BOLT = item("heavy_bolt", Item::new, new Item.Properties()), BALLISTA_BOLT = item("ballista_bolt", Item::new, new Item.Properties()), GRENADE = item("rivet_grenade", Item::new, new Item.Properties());

	// ---- Magic, one for each school. How each one casts is in Casts. The five strange ones only come from bosses and secrets. ----

	public static final Item EMBERWAKE = magic("emberwake_staff", WeaponType.STAFF, 30, School.FIRE, "ember", StatBlock.of(Stat.FIRE_ARCANA, 8));
	public static final Item TIDECALLER = magic("tidecaller", WeaponType.STAFF, 44, School.WATER, "tide", StatBlock.of(Stat.WATER_ARCANA, 8));
	public static final Item THORNROOT = magic("thornroot_staff", WeaponType.STAFF, 46, School.NATURE, "thorns", StatBlock.of(Stat.NATURE_ARCANA, 6, Stat.MENDING, 8));
	public static final Item SOUL_LANTERN = magic("soul_lantern", WeaponType.CATALYST, 15, School.DARK, "siphon", StatBlock.of(Stat.DARK_ARCANA, 8));
	public static final Item RUNEWEAVER = magic("runeweaver", WeaponType.WAND, 34, School.ARCANE, "runes", StatBlock.of(Stat.RUNE_ARCANA, 8));
	public static final Item STORMCALLER = magic("stormcaller", WeaponType.WAND, 27, School.STORM, "bolt", StatBlock.of(Stat.STORM_ARCANA, 8));
	// Left and right click are both spells from the spells package. Their looks get richer with the weapon's rarity.
	public static final Item KINDLEWICK = magic("kindlewick_wand", WeaponType.WAND, 27, School.FIRE, "cinder-flick", StatBlock.of(Stat.FIRE_ARCANA, 5, Stat.WATER_ARCANA, 5));
	public static final Item SPROUTSPINDLE = magic("sproutspindle_staff", WeaponType.STAFF, 52, School.NATURE, "whirlseed", StatBlock.of(Stat.NATURE_ARCANA, 8));
	public static final Item DUSKHOOK = magic("duskhook_staff", WeaponType.STAFF, 56, School.DARK, "dusk-crescent", StatBlock.of(Stat.DARK_ARCANA, 8));
	public static final Item SCRIVENER = magic("scriveners_wand", WeaponType.WAND, 27, School.ARCANE, "glyphdart", StatBlock.of(Stat.RUNE_ARCANA, 8));
	public static final Item TANGLESPARK = magic("tanglespark_wand", WeaponType.WAND, 25, School.STORM, "static-lash", StatBlock.of(Stat.STORM_ARCANA, 8));
	public static final Item MOONWEIGHT = magic("moonweight_tome", WeaponType.TOME, 125, School.GRAVITY, "pocket-moon", StatBlock.of(Stat.MANA, 25));
	public static final Item SKIPSTONE = magic("skipstone_staff", WeaponType.STAFF, 56, School.COSMIC, "comet-skip", StatBlock.of(Stat.MANA_REGEN, 1));
	public static final Item NULLNEEDLE = magic("nullneedle_wand", WeaponType.WAND, 27, School.VOID, "rip", StatBlock.of(Stat.THRIFT, 5));
	public static final Item SINGULARITY = strange("singularity", WeaponType.TOME, 120, School.GRAVITY, "well", StatBlock.of(Stat.MANA, 40), "It was heavier yesterday.");
	public static final Item HOURGLASS = strange("borrowed_hourglass", WeaponType.WAND, 30, School.TIME, "echo", StatBlock.of(Stat.COOLDOWN, 6), "Whoever lent it wants it back.");
	public static final Item STARFALL_CODEX = strange("starfall_codex", WeaponType.TOME, 135, School.COSMIC, "stars", StatBlock.of(Stat.MANA_REGEN, 1.5), "The pages are warm at night.");
	public static final Item RIFTBLADE = strange("riftblade", WeaponType.WAND, 32, School.VOID, "rift", StatBlock.of(Stat.THRIFT, 8), "It has only ever had one edge.");
	public static final Item CRIMSON_CHALICE = strange("crimson_chalice", WeaponType.CATALYST, 26, School.BLOOD, "lances", StatBlock.of(Stat.BLOOD_ARCANA, 15, Stat.MAX_HEALTH, 15), "Never quite empty.");

	// ---- Uniques. Who drops them is in Drops, and what they do in Perks. ----

	public static final Item UNBURIED_GREATSWORD = item("unburied_greatsword", Item::new, unique("epic", StatBlock.of(Stat.BRUTE, 12, Stat.BLOODLUST, 20), "They buried him holding it.", "unburied_wrath")
			.component(Gear.WEAPON, new Gear.Weapon(WeaponType.LONGSWORD, 88, School.ARCANE)));
	public static final Item WIDOWS_CHAIN = item("widows_chain", Item::new, unique("epic", StatBlock.of(Stat.ATTACK_POWER, 14, Stat.MULTI_HIT, 8), "She doesn't need it anymore.", "widows_grip")
			.component(Gear.WEAPON, new Gear.Weapon(WeaponType.CHAIN, 68, School.ARCANE)));
	public static final Item RAZOR_WHIP = item("razor_whip", Item::new, unique("mythic", StatBlock.of(Stat.BRUTE, 15, Stat.MULTI_HIT, 12, Stat.CRIT_CHANCE, 8), "It's quieter than you'd think.", "razor")
			.component(Gear.WEAPON, new Gear.Weapon(WeaponType.CHAIN, 80, School.ARCANE)));
	public static final Item HOOK_SWORDS = item("hook_swords", Item::new, unique("legendary", StatBlock.of(Stat.BRUTE, 12, Stat.CRIT_CHANCE, 8, Stat.MOVE_SPEED, 5), "They were never meant to be used one at a time.")
			.component(Gear.WEAPON, new Gear.Weapon(WeaponType.HOOKS, 31, School.ARCANE)));
	public static final Item GATEBREAKER = item("gatebreaker", Item::new, unique("rare", StatBlock.of(Stat.ATTACK_POWER, 10, Stat.DEFENSE, 8), "There used to be a gate.", "gatebreaker")
			.component(Gear.WEAPON, new Gear.Weapon(WeaponType.HAMMER, 115, School.ARCANE)));
	public static final Item WARDENS_OATH = item("wardens_oath", Item::new, unique("rare", StatBlock.of(Stat.MAX_HEALTH, 22, Stat.DEFENSE, 10), "Nobody passes.", "wardens_oath").component(Gear.EQUIP, EquipSlot.NECKLACE.kind));
	public static final Item HEARTWOOD_LOCKET = item("heartwood_locket", Item::new, unique("epic", StatBlock.of(Stat.MAX_HEALTH, 20, Stat.HEALING, 12, Stat.NATURE_ARCANA, 10), "Something in it is still growing.", "heartwood").component(Gear.EQUIP, EquipSlot.NECKLACE.kind));
	public static final Item TWIN_BAND = item("twin_band", Item::new, unique("epic", StatBlock.of(Stat.CRIT_CHANCE, 5, Stat.MAX_HEALTH, 12), "There's another one somewhere.", "twin_bond").component(Gear.EQUIP, EquipSlot.RING_1.kind));
	public static final Item MAGISTERS_EYE = item("magisters_eye", Item::new, unique("legendary", StatBlock.of(Stat.MANA, 60, Stat.ABILITY_DAMAGE, 12), "It still reads ahead.", "magisters_eye").component(Gear.EQUIP, EquipSlot.HEADWEAR.kind));
	public static final Item BROKEN_CREST = item("broken_crest", Item::new, unique("rare", StatBlock.of(Stat.DEFENSE, 14, Stat.CRIT_DAMAGE, 12), "Half of a promise.", "broken_crest").component(Gear.EQUIP, EquipSlot.BRACELET.kind));

	// ---- Equipment, for the slots beside your armor ----

	public static final Item CIRCLET = equipment("oracle_circlet", EquipSlot.HEADWEAR, StatBlock.of(Stat.MANA, 25, Stat.COOLDOWN, 4));
	public static final Item NECKLACE = equipment("bramble_necklace", EquipSlot.NECKLACE, StatBlock.of(Stat.MAX_HEALTH, 15), Trait.THORNS);
	public static final Item GAUNTLETS = equipment("titan_gauntlets", EquipSlot.GAUNTLETS, StatBlock.of(Stat.ATTACK_POWER, 8, Stat.DEFENSE, 6), Trait.FINAL_STAND);
	public static final Item BRACELET = equipment("hunter_bracelet", EquipSlot.BRACELET, StatBlock.of(Stat.ATTACK_SPEED, 6, Stat.MULTISHOT, 5));
	public static final Item COPPER_RING = equipment("copper_ring", EquipSlot.RING_1, StatBlock.of(Stat.CRIT_CHANCE, 3));
	public static final Item BLOOD_RING = equipment("blood_ring", EquipSlot.RING_1, StatBlock.of(Stat.BLOOD_ARCANA, 10, Stat.LIFESTEAL, 1), Trait.BLOOD_PACT);
	public static final Item BELT = equipment("strider_belt", EquipSlot.BELT, StatBlock.of(Stat.MOVE_SPEED, 5), Trait.SECOND_BREATH);
	public static final Item LANTERN = equipment("wayfarer_lantern", EquipSlot.LANTERN, StatBlock.of(Stat.LUCK, 15), Trait.LODESTONE);

	// ---- Armor ----

	// The helmet has its own 3D model with horns. The rest is drawn like any other armor.
	public static final Item BERSERKER_HELMET = item("berserker_helmet", Item::new, new Item.Properties().stacksTo(1)
			.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER).build())
			.component(Gear.RARITY, "common").component(Gear.STATS, StatBlock.of(Stat.DEFENSE, 12, Stat.CRIT_CHANCE, 3)).component(Gear.SET, "bloodsworn"));
	public static final Item BERSERKER_CHESTPLATE = item("berserker_chestplate", Item::new,
			new Item.Properties().humanoidArmor(BERSERKER, ArmorType.CHESTPLATE).component(Gear.RARITY, "common").component(Gear.STATS, StatBlock.of(Stat.DEFENSE, 22, Stat.MAX_HEALTH, 10)).component(Gear.SET, "bloodsworn"));
	public static final Item BERSERKER_LEGGINGS = item("berserker_leggings", Item::new,
			new Item.Properties().humanoidArmor(BERSERKER, ArmorType.LEGGINGS).component(Gear.RARITY, "common").component(Gear.STATS, StatBlock.of(Stat.DEFENSE, 16, Stat.ATTACK_POWER, 5)).component(Gear.SET, "bloodsworn"));
	public static final Item BERSERKER_BOOTS = item("berserker_boots", Item::new,
			new Item.Properties().humanoidArmor(BERSERKER, ArmorType.BOOTS).component(Gear.RARITY, "common").component(Gear.STATS, StatBlock.of(Stat.DEFENSE, 10, Stat.MOVE_SPEED, 4)).component(Gear.SET, "bloodsworn"));

	// ---- Sets. What they do together is in GearSet. The art is the berserker's in other colors for now. ----

	public static final List<Item> SETS = java.util.stream.Stream.of(
			set("gravekeeper", StatBlock.of(Stat.DEFENSE, 12, Stat.MAX_HEALTH, 6), StatBlock.of(Stat.DEFENSE, 20, Stat.MAX_HEALTH, 14), StatBlock.of(Stat.DEFENSE, 16, Stat.HEALING, 5), StatBlock.of(Stat.DEFENSE, 10, Stat.MOVE_SPEED, 3)),
			set("infernal", StatBlock.of(Stat.DEFENSE, 6, Stat.FIRE_ARCANA, 8), StatBlock.of(Stat.DEFENSE, 12, Stat.FIRE_ARCANA, 10), StatBlock.of(Stat.DEFENSE, 9, Stat.MANA, 20), StatBlock.of(Stat.DEFENSE, 5, Stat.FIRE_ARCANA, 5, Stat.MOVE_SPEED, 2)),
			set("verdant", StatBlock.of(Stat.DEFENSE, 6, Stat.NATURE_ARCANA, 6, Stat.MENDING, 6), StatBlock.of(Stat.DEFENSE, 12, Stat.MAX_HEALTH, 12, Stat.MENDING, 8), StatBlock.of(Stat.DEFENSE, 9, Stat.NATURE_ARCANA, 8), StatBlock.of(Stat.DEFENSE, 5, Stat.HEALING, 8)),
			set("astral", StatBlock.of(Stat.DEFENSE, 5, Stat.RUNE_ARCANA, 8, Stat.MANA, 15), StatBlock.of(Stat.DEFENSE, 10, Stat.RUNE_ARCANA, 10), StatBlock.of(Stat.DEFENSE, 8, Stat.THRIFT, 5), StatBlock.of(Stat.DEFENSE, 5, Stat.COOLDOWN, 3)))
			.flatMap(List::stream).toList();

	// ---- Trap blocks, to put in the floor of rooms ----

	public static final net.minecraft.world.level.block.Block SPIKE_TRAP = trap("spike_trap", TrapBlock.Kind.SPIKES), FLAME_VENT = trap("flame_vent", TrapBlock.Kind.FLAMES);

	private ModItems() {
	}

	private static net.minecraft.world.level.block.Block trap(String name, TrapBlock.Kind kind) {
		Identifier id = DungeonMod.id(name);
		net.minecraft.world.level.block.Block block = Registry.register(BuiltInRegistries.BLOCK, id, new TrapBlock(kind, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
				.strength(2).sound(net.minecraft.world.level.block.SoundType.STONE).setId(ResourceKey.create(Registries.BLOCK, id))));
		item(name, properties -> new net.minecraft.world.item.BlockItem(block, properties.useBlockDescriptionPrefix()), new Item.Properties());
		return block;
	}

	/** Helmet, chestplate, leggings and boots of a set, by its GearSet id. */
	private static List<Item> set(String id, StatBlock helmet, StatBlock chest, StatBlock legs, StatBlock boots) {
		ArmorMaterial material = new ArmorMaterial(20, Map.of(ArmorType.HELMET, 0, ArmorType.CHESTPLATE, 0, ArmorType.LEGGINGS, 0, ArmorType.BOOTS, 0), 10, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0,
				TagKey.create(Registries.ITEM, DungeonMod.id("repairs_" + id)), ResourceKey.create(EquipmentAssets.ROOT_ID, DungeonMod.id(id)));
		return List.of(piece(id + "_helmet", id, material, ArmorType.HELMET, helmet), piece(id + "_chestplate", id, material, ArmorType.CHESTPLATE, chest),
				piece(id + "_leggings", id, material, ArmorType.LEGGINGS, legs), piece(id + "_boots", id, material, ArmorType.BOOTS, boots));
	}

	private static Item piece(String name, String set, ArmorMaterial material, ArmorType type, StatBlock stats) {
		return item(name, Item::new, new Item.Properties().humanoidArmor(material, type).component(Gear.RARITY, "common").component(Gear.STATS, stats).component(Gear.SET, set));
	}

	private static Item.Properties unique(String rarity, StatBlock stats, String line, String... perks) {
		return new Item.Properties().stacksTo(1).component(Gear.RARITY, rarity).component(Gear.STATS, stats).component(Gear.UNIQUE, line).component(Gear.TRAITS, List.of(perks));
	}

	private static Item magic(String name, WeaponType type, float attack, School school, String cast, StatBlock stats) {
		return item(name, Item::new, gear(stats).component(Gear.WEAPON, new Gear.Weapon(type, attack, school, cast)));
	}

	private static Item strange(String name, WeaponType type, float attack, School school, String cast, StatBlock stats, String line) {
		return item(name, Item::new, unique("legendary", stats, line).component(Gear.WEAPON, new Gear.Weapon(type, attack, school, cast)));
	}

	/** Every type of weapon, then equipment, then armor. Loot and the creative menu read this. */
	public static final List<Item> WEAPONS = List.of(BERSERKER_AXE, LONGSWORD, SHORTSWORD, DAGGER, HAMMER, SPEAR, CHAIN_WHIP,
			TRAINING_STAFF, WAND, TOME, EMBERWAKE, TIDECALLER, THORNROOT, SOUL_LANTERN, RUNEWEAVER, STORMCALLER, KINDLEWICK, SPROUTSPINDLE, DUSKHOOK, SCRIVENER, TANGLESPARK, MOONWEIGHT, SKIPSTONE, NULLNEEDLE, MENDING_ORB, WARDING_ORB, STINGING_ORB, RING_ORB,
			TRAINING_BOW, SEEKER_BOW, LONGBOW, CROSSBOW, REPEATER, HANDBOWS, BALLISTA, PISTOL, RIFLE, HANDCANNON, KNIFE, TOMAHAWK, JAVELIN, CHAKRAM);
	public static final List<Item> EQUIPMENT = List.of(CIRCLET, NECKLACE, GAUNTLETS, BRACELET, COPPER_RING, BLOOD_RING, BELT, LANTERN);
	public static final List<Item> ARMOR = java.util.stream.Stream.concat(java.util.stream.Stream.of(BERSERKER_HELMET, BERSERKER_CHESTPLATE, BERSERKER_LEGGINGS, BERSERKER_BOOTS), SETS.stream()).toList();
	public static final List<Item> UNIQUES = List.of(UNBURIED_GREATSWORD, WIDOWS_CHAIN, RAZOR_WHIP, HOOK_SWORDS, GATEBREAKER, BELLOWS, MORTAR, SINGULARITY, HOURGLASS, STARFALL_CODEX, RIFTBLADE, CRIMSON_CHALICE,
			WARDENS_OATH, HEARTWOOD_LOCKET, TWIN_BAND, MAGISTERS_EYE, BROKEN_CREST);

	private static Item weapon(String name, WeaponType type, float attack, StatBlock stats, Trait... traits) {
		return item(name, Item::new, gear(stats, traits).component(Gear.WEAPON, new Gear.Weapon(type, attack, School.ARCANE)));
	}

	private static Item orb(String name, OrbKind kind, float power, StatBlock stats) {
		return item(name, Item::new, gear(stats).component(Gear.WEAPON, new Gear.Weapon(WeaponType.ORB, power, School.ARCANE)).component(Gear.ORB, kind.id()));
	}

	private static Item equipment(String name, EquipSlot slot, StatBlock stats, Trait... traits) {
		return item(name, Item::new, gear(stats, traits).component(Gear.EQUIP, slot.kind));
	}

	private static Item.Properties gear(StatBlock stats, Trait... traits) {
		Item.Properties properties = new Item.Properties().stacksTo(1).component(Gear.RARITY, "common").component(Gear.STATS, stats);
		return traits.length == 0 ? properties : properties.component(Gear.TRAITS, java.util.Arrays.stream(traits).map(Trait::id).toList());
	}

	private static Item item(String name, Function<Item.Properties, Item> maker, Item.Properties properties) {
		Identifier id = DungeonMod.id(name);
		return Registry.register(BuiltInRegistries.ITEM, id, maker.apply(properties.setId(ResourceKey.create(Registries.ITEM, id))));
	}

	public static void register() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, DungeonMod.id("dungeon"), FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.dungeon-mod.dungeon"))
				.icon(() -> new ItemStack(BERSERKER_AXE))
				.displayItems((context, output) -> {
					WEAPONS.forEach(output::accept);
					EQUIPMENT.forEach(output::accept);
					ARMOR.forEach(output::accept);
					UNIQUES.forEach(output::accept);
					DUMMIES.forEach(output::accept);
					output.accept(SPIKE_TRAP);
					output.accept(FLAME_VENT);
					List.of(COIN, COIN_STACK, GEM, GOLD_BAR, CROWN, CHISEL).forEach(output::accept);
				})
				.build());
	}
}
