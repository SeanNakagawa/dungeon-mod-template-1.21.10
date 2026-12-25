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
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

public final class ModItems {
	/** Damage of a plain weapon from the first floor. Moves multiply it. */
	private static final float AXE_DAMAGE = 35, STAFF_DAMAGE = 24, BOW_DAMAGE = 26;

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

	public static final Item BERSERKER_AXE = item("berserker_axe", Item::new,
			new Item.Properties().stacksTo(1).component(Gear.WEAPON, new Gear.Weapon(Formulas.Kind.MELEE, AXE_DAMAGE, Formulas.School.ARCANE, List.of("berserker"))));
	// Plain stand-ins for testing the other kinds of weapon.
	public static final Item TRAINING_STAFF = item("training_staff", Item::new, new Item.Properties().stacksTo(1)
			.component(Gear.WEAPON, new Gear.Weapon(Formulas.Kind.MAGIC, STAFF_DAMAGE, Formulas.School.ARCANE, List.of("mage")))
			.component(Gear.STATS, StatBlock.of(Stat.MANA, 20)));
	public static final Item TRAINING_BOW = item("training_bow", Item::new, new Item.Properties().stacksTo(1)
			.component(Gear.WEAPON, new Gear.Weapon(Formulas.Kind.PROJECTILE, BOW_DAMAGE, Formulas.School.ARCANE, List.of("marksman")))
			.component(Gear.STATS, StatBlock.of(Stat.CRIT_CHANCE, 5)));
	// The helmet has its own 3D model with horns. The rest is drawn like any other armor.
	public static final Item BERSERKER_HELMET = item("berserker_helmet", Item::new, new Item.Properties().stacksTo(1)
			.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER).build())
			.component(Gear.STATS, StatBlock.of(Stat.DEFENSE, 12, Stat.CRIT_CHANCE, 3)));
	public static final Item BERSERKER_CHESTPLATE = item("berserker_chestplate", Item::new,
			new Item.Properties().humanoidArmor(BERSERKER, ArmorType.CHESTPLATE).component(Gear.STATS, StatBlock.of(Stat.DEFENSE, 22, Stat.MAX_HEALTH, 10)));
	public static final Item BERSERKER_LEGGINGS = item("berserker_leggings", Item::new,
			new Item.Properties().humanoidArmor(BERSERKER, ArmorType.LEGGINGS).component(Gear.STATS, StatBlock.of(Stat.DEFENSE, 16, Stat.ATTACK_POWER, 5)));
	public static final Item BERSERKER_BOOTS = item("berserker_boots", Item::new,
			new Item.Properties().humanoidArmor(BERSERKER, ArmorType.BOOTS).component(Gear.STATS, StatBlock.of(Stat.DEFENSE, 10, Stat.MOVE_SPEED, 4)));

	public enum Rarity {
		COMMON("Common", 0xE8E2EE, 30, 1), UNCOMMON("Uncommon", 0x7BE07A, 30, 1.15), RARE("Rare", 0x5AA9FF, 23, 1.35),
		EPIC("Epic", 0xC77BFF, 12, 1.6), LEGENDARY("Legendary", 0xFFB02E, 5, 2);

		public final String label;
		public final int color, weight;
		public final double power;

		Rarity(String label, int color, int weight, double power) {
			this.label = label;
			this.color = color;
			this.weight = weight;
			this.power = power;
		}

		/** luck multiplies the odds of rare and better. */
		static Rarity roll(RandomSource random, float luck) {
			float total = 0;
			for (Rarity rarity : values()) {
				total += rarity.odds(luck);
			}
			float left = random.nextFloat() * total;
			for (Rarity rarity : values()) {
				left -= rarity.odds(luck);
				if (left < 0) {
					return rarity;
				}
			}
			return COMMON;
		}

		private float odds(float luck) {
			return ordinal() >= RARE.ordinal() ? weight * luck : weight;
		}
	}

	private static final String[] NAMES = {"Howling", "Gravebound", "Oathless", "Red", "Cracked", "Hollow"};

	private ModItems() {
	}

	/** A boss drop: a weapon for this class, with better damage and more stats the rarer it is. */
	public static ItemStack rollLoot(RandomSource random, int floor, float luck, HeroClass hero) {
		Rarity rarity = Rarity.roll(random, luck);
		Item item = switch (hero) {
			case BERSERKER -> BERSERKER_AXE;
			case MAGE -> TRAINING_STAFF;
			case MARKSMAN -> TRAINING_BOW;
		};
		ItemStack stack = new ItemStack(item);
		Gear.Weapon plain = stack.get(Gear.WEAPON);
		stack.set(Gear.WEAPON, plain.withDamage(Math.round(plain.damage() * rarity.power * (1 + (floor - 1) * 0.2) * (0.95 + random.nextDouble() * 0.2))));
		List<Stat> pool = switch (hero) {
			case BERSERKER -> List.of(Stat.ATTACK_POWER, Stat.BLOODLUST, Stat.BRUTE, Stat.CRIT_CHANCE, Stat.CRIT_DAMAGE, Stat.MAX_HEALTH, Stat.LUCK);
			case MAGE -> List.of(Stat.ARCANA, Stat.MANA, Stat.MANA_REGEN, Stat.COOLDOWN, Stat.MENDING, Stat.MAX_HEALTH, Stat.LUCK);
			case MARKSMAN -> List.of(Stat.DEADEYE, Stat.LONGSHOT, Stat.CRIT_CHANCE, Stat.CRIT_DAMAGE, Stat.ATTACK_SPEED, Stat.MOVE_SPEED, Stat.LUCK);
		};
		StatBlock stats = stack.getOrDefault(Gear.STATS, StatBlock.NONE);
		for (int i = 0; i < rarity.ordinal(); i++) {
			Stat stat = pool.get(random.nextInt(pool.size()));
			stats = stats.plus(StatBlock.of(stat, Math.round(typical(stat) * rarity.power * (0.7 + random.nextDouble() * 0.6) * 2) / 2.0));
		}
		stack.set(Gear.STATS, stats);
		String name = NAMES[random.nextInt(NAMES.length)] + " " + stack.getHoverName().getString().replace("Berserker ", "").replace("Training ", "");
		stack.set(DataComponents.CUSTOM_NAME, Component.literal(name).withStyle(style -> style.withColor(rarity.color).withItalic(false)));
		stack.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(rarity.label).withStyle(style -> style.withColor(rarity.color).withItalic(false)))));
		return stack;
	}

	/** A fair amount of each stat for one roll on a common item. */
	private static double typical(Stat stat) {
		return switch (stat) {
			case MAX_HEALTH, MANA -> 12;
			case BLOODLUST, LONGSHOT -> 12;
			case MANA_REGEN -> 0.7;
			case CRIT_CHANCE, COOLDOWN, MOVE_SPEED -> 3;
			case BRUTE, ATTACK_SPEED -> 5;
			default -> 8;
		};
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
					for (Item item : List.of(BERSERKER_AXE, BERSERKER_HELMET, BERSERKER_CHESTPLATE, BERSERKER_LEGGINGS,
							BERSERKER_BOOTS, TRAINING_STAFF, TRAINING_BOW, COIN, COIN_STACK, GEM, GOLD_BAR, CROWN, CHISEL)) {
						output.accept(item);
					}
				})
				.build());
	}
}
