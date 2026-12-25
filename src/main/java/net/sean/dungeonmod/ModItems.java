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
	public static final Item HAMMER = weapon("stone_hammer", WeaponType.HAMMER, 82, StatBlock.of(Stat.DEFENSE, 6));
	public static final Item SPEAR = weapon("guard_spear", WeaponType.SPEAR, 44, StatBlock.of(Stat.CRIT_DAMAGE, 10));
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
	public static final Item CROSSBOW = weapon("heavy_crossbow", WeaponType.CROSSBOW, 70, StatBlock.of(Stat.PIERCE, 50));
	public static final Item REPEATER = weapon("repeating_crossbow", WeaponType.REPEATER, 13, StatBlock.of(Stat.MULTISHOT, 10));
	public static final Item PISTOL = weapon("flintlock_pistol", WeaponType.PISTOL, 15, StatBlock.of(Stat.MOVE_SPEED, 3));
	public static final Item RIFLE = weapon("flintlock_rifle", WeaponType.RIFLE, 30, StatBlock.of(Stat.DEADEYE, 15));
	public static final Item HANDCANNON = weapon("handcannon", WeaponType.HANDCANNON, 70, StatBlock.NONE);
	public static final Item KNIFE = weapon("throwing_knife", WeaponType.KNIFE, 18, StatBlock.of(Stat.CRIT_CHANCE, 5));
	public static final Item TOMAHAWK = weapon("tomahawk", WeaponType.TOMAHAWK, 40, StatBlock.of(Stat.CRIT_DAMAGE, 10));
	public static final Item JAVELIN = weapon("throwing_spear", WeaponType.JAVELIN, 62, StatBlock.of(Stat.PIERCE, 100));
	public static final Item CHAKRAM = weapon("chakram", WeaponType.CHAKRAM, 34, StatBlock.of(Stat.PIERCE, 300));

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
			.component(Gear.RARITY, "common").component(Gear.STATS, StatBlock.of(Stat.DEFENSE, 12, Stat.CRIT_CHANCE, 3)));
	public static final Item BERSERKER_CHESTPLATE = item("berserker_chestplate", Item::new,
			new Item.Properties().humanoidArmor(BERSERKER, ArmorType.CHESTPLATE).component(Gear.RARITY, "common").component(Gear.STATS, StatBlock.of(Stat.DEFENSE, 22, Stat.MAX_HEALTH, 10)));
	public static final Item BERSERKER_LEGGINGS = item("berserker_leggings", Item::new,
			new Item.Properties().humanoidArmor(BERSERKER, ArmorType.LEGGINGS).component(Gear.RARITY, "common").component(Gear.STATS, StatBlock.of(Stat.DEFENSE, 16, Stat.ATTACK_POWER, 5)));
	public static final Item BERSERKER_BOOTS = item("berserker_boots", Item::new,
			new Item.Properties().humanoidArmor(BERSERKER, ArmorType.BOOTS).component(Gear.RARITY, "common").component(Gear.STATS, StatBlock.of(Stat.DEFENSE, 10, Stat.MOVE_SPEED, 4)));

	private ModItems() {
	}

	/** Every type of weapon, then equipment, then armor. Loot and the creative menu read this. */
	public static final List<Item> WEAPONS = List.of(BERSERKER_AXE, LONGSWORD, SHORTSWORD, DAGGER, HAMMER, SPEAR, CHAIN_WHIP,
			TRAINING_STAFF, WAND, TOME, MENDING_ORB, WARDING_ORB, STINGING_ORB, RING_ORB,
			TRAINING_BOW, SEEKER_BOW, LONGBOW, CROSSBOW, REPEATER, PISTOL, RIFLE, HANDCANNON, KNIFE, TOMAHAWK, JAVELIN, CHAKRAM);
	public static final List<Item> EQUIPMENT = List.of(CIRCLET, NECKLACE, GAUNTLETS, BRACELET, COPPER_RING, BLOOD_RING, BELT, LANTERN);
	public static final List<Item> ARMOR = List.of(BERSERKER_HELMET, BERSERKER_CHESTPLATE, BERSERKER_LEGGINGS, BERSERKER_BOOTS);

	private static Item weapon(String name, WeaponType type, float attack, StatBlock stats, Trait... traits) {
		return item(name, Item::new, gear(stats, traits).component(Gear.WEAPON, new Gear.Weapon(type, attack, Formulas.School.ARCANE)));
	}

	private static Item orb(String name, OrbKind kind, float power, StatBlock stats) {
		return item(name, Item::new, gear(stats).component(Gear.WEAPON, new Gear.Weapon(WeaponType.ORB, power, Formulas.School.ARCANE)).component(Gear.ORB, kind.id()));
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
					List.of(COIN, COIN_STACK, GEM, GOLD_BAR, CROWN, CHISEL).forEach(output::accept);
				})
				.build());
	}
}
