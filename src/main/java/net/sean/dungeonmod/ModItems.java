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
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

public final class ModItems {
	/** How strong a plain berserker axe is. Abilities multiply the damage of what you're holding. */
	private static final double AXE_DAMAGE = 7;

	private static final ArmorMaterial BERSERKER = new ArmorMaterial(20,
			Map.of(ArmorType.HELMET, 2, ArmorType.CHESTPLATE, 5, ArmorType.LEGGINGS, 4, ArmorType.BOOTS, 2),
			10, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0,
			TagKey.create(Registries.ITEM, DungeonMod.id("repairs_berserker_armor")),
			ResourceKey.create(EquipmentAssets.ROOT_ID, DungeonMod.id("berserker")));

	// Coins are a number on the player now. These stay for old worlds, and turn into that number in Survival.
	public static final Item COIN = item("coin", Item::new, new Item.Properties());
	public static final Item COIN_STACK = item("coin_stack", Item::new, new Item.Properties());
	public static final Item CHISEL = item("chisel", ChiselItem::new, new Item.Properties());

	public static final Item BERSERKER_AXE = item("berserker_axe", Item::new,
			new Item.Properties().stacksTo(1).attributes(damage(AXE_DAMAGE)));
	// The helmet has its own 3D model with horns. The rest is drawn like any other armor.
	public static final Item BERSERKER_HELMET = item("berserker_helmet", Item::new, new Item.Properties().stacksTo(1)
			.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER).build())
			.attributes(ItemAttributeModifiers.builder().add(Attributes.ARMOR,
					new AttributeModifier(DungeonMod.id("helmet_armor"), 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD).build()));
	public static final Item BERSERKER_CHESTPLATE = item("berserker_chestplate", Item::new,
			new Item.Properties().humanoidArmor(BERSERKER, ArmorType.CHESTPLATE));
	public static final Item BERSERKER_LEGGINGS = item("berserker_leggings", Item::new,
			new Item.Properties().humanoidArmor(BERSERKER, ArmorType.LEGGINGS));
	public static final Item BERSERKER_BOOTS = item("berserker_boots", Item::new,
			new Item.Properties().humanoidArmor(BERSERKER, ArmorType.BOOTS));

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

		static Rarity roll(RandomSource random) {
			int left = random.nextInt(100);
			for (Rarity rarity : values()) {
				left -= rarity.weight;
				if (left < 0) {
					return rarity;
				}
			}
			return COMMON;
		}
	}

	private static final String[] NAMES = {"Howling", "Gravebound", "Oathless", "Red", "Cracked", "Hollow"};

	private ModItems() {
	}

	/** Holding one of these turns on your class: its keys, its bars and its attacks. */
	public static boolean isClassWeapon(ItemStack stack) {
		return stack.is(BERSERKER_AXE);
	}

	public static boolean isFighting(Player player) {
		return isClassWeapon(player.getMainHandItem());
	}

	/** A boss drop: a random axe. Every player gets their own roll, and deeper floors hit harder. */
	public static ItemStack rollLoot(RandomSource random, int floor) {
		Rarity rarity = Rarity.roll(random);
		double damage = Math.round(AXE_DAMAGE * rarity.power * (1 + (floor - 1) * 0.2) * (0.95 + random.nextDouble() * 0.2) * 10) / 10.0;
		ItemStack stack = new ItemStack(BERSERKER_AXE);
		stack.set(DataComponents.CUSTOM_NAME, Component.literal(NAMES[random.nextInt(NAMES.length)] + " Axe")
				.withStyle(style -> style.withColor(rarity.color).withItalic(false)));
		stack.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(rarity.label)
				.withStyle(style -> style.withColor(rarity.color).withItalic(false)))));
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, damage(damage));
		return stack;
	}

	private static ItemAttributeModifiers damage(double amount) {
		// Players hit for 1 with nothing in their hand, so the item adds the rest.
		return ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE,
				new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, amount - 1, AttributeModifier.Operation.ADD_VALUE),
				EquipmentSlotGroup.MAINHAND).build();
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
							BERSERKER_BOOTS, CHISEL)) {
						output.accept(item);
					}
				})
				.build());
	}
}
