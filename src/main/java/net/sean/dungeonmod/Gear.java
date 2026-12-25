package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** What our items carry: weapons have a type and Attack, and anything can have a rarity, stats, a reforge and special effects. */
public final class Gear {
	/** damage is what the player sees as Attack. */
	public record Weapon(WeaponType type, float damage, Formulas.School school) {
		private static final Codec<Weapon> CODEC = RecordCodecBuilder.create(builder -> builder.group(
				Codec.STRING.optionalFieldOf("type", "").forGetter(weapon -> weapon.type.id()),
				Codec.STRING.optionalFieldOf("kind", "MELEE").forGetter(weapon -> weapon.kind().name()),
				Codec.FLOAT.fieldOf("damage").forGetter(Weapon::damage),
				Codec.STRING.xmap(Formulas.School::valueOf, Enum::name).optionalFieldOf("school", Formulas.School.ARCANE).forGetter(Weapon::school)
		).apply(builder, (type, kind, damage, school) -> new Weapon(WeaponType.byId(type, Formulas.Kind.valueOf(kind)), damage, school)));
		private static final StreamCodec<RegistryFriendlyByteBuf, Weapon> STREAM = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, weapon -> weapon.type.name(),
				ByteBufCodecs.FLOAT, Weapon::damage,
				ByteBufCodecs.STRING_UTF8, weapon -> weapon.school.name(),
				(type, damage, school) -> new Weapon(WeaponType.valueOf(type), damage, Formulas.School.valueOf(school)));

		public Formulas.Kind kind() {
			return type.kind;
		}

		/** Everyone can use everything, but it's only at full strength for the class it's made for. */
		public boolean fits(HeroClass hero) {
			return this == FISTS || type.classes().contains(hero);
		}

		/**
		 * How good it is no matter its type, for abilities: they hit just as hard with a quick dagger as with a slow hammer.
		 * A plain axe is 35, and plain magic and ranged weapons are around 25.
		 */
		public float power() {
			return damage / type.attack * switch (type.kind) {
				case MELEE -> 35;
				case MAGIC -> 24;
				case PROJECTILE -> 26;
			};
		}

		public Weapon withDamage(float amount) {
			return new Weapon(type, amount, school);
		}
	}

	private static final Codec<Stat> STAT = Codec.STRING.xmap(Stat::byId, Stat::id);

	public static final DataComponentType<Weapon> WEAPON = register("weapon",
			DataComponentType.<Weapon>builder().persistent(Weapon.CODEC).networkSynchronized(Weapon.STREAM).build());
	public static final DataComponentType<StatBlock> STATS = register("stats", DataComponentType.<StatBlock>builder()
			.persistent(Codec.unboundedMap(STAT, Codec.FLOAT).xmap(StatBlock::of, StatBlock::values))
			.networkSynchronized(ByteBufCodecs.<RegistryFriendlyByteBuf, String, Float, Map<String, Float>>map(java.util.HashMap::new,
					ByteBufCodecs.STRING_UTF8, ByteBufCodecs.FLOAT).map(Gear::fromNames, Gear::toNames)).build());
	/** Rarity and Reforge by id, an orb's kind, and which equipment slot something goes in. */
	public static final DataComponentType<String> RARITY = text("rarity"), REFORGE = text("reforge"), ORB = text("orb"), EQUIP = text("equip");
	public static final DataComponentType<List<String>> TRAITS = register("traits", DataComponentType.<List<String>>builder()
			.persistent(Codec.STRING.listOf()).networkSynchronized(ByteBufCodecs.STRING_UTF8.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list())).build());

	static final Weapon FISTS = new Weapon(WeaponType.SHORTSWORD, 5, Formulas.School.ARCANE);
	/** How much of an orb anyone but a mage gets. */
	public static final float BORROWED_ORB = 0.35F;

	private Gear() {
	}

	public static void register() {
		// Loads the class, which registers the components.
	}

	private static <T> DataComponentType<T> register(String name, DataComponentType<T> type) {
		return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, DungeonMod.id(name), type);
	}

	private static DataComponentType<String> text(String name) {
		return register(name, DataComponentType.<String>builder().persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8.<RegistryFriendlyByteBuf>cast()).build());
	}

	private static StatBlock fromNames(Map<String, Float> names) {
		Map<Stat, Float> stats = new java.util.EnumMap<>(Stat.class);
		names.forEach((name, amount) -> {
			if (Stat.byId(name) != null) {
				stats.put(Stat.byId(name), amount);
			}
		});
		return StatBlock.of(stats);
	}

	private static Map<String, Float> toNames(StatBlock block) {
		Map<String, Float> names = new java.util.HashMap<>();
		block.values().forEach((stat, amount) -> names.put(stat.id(), amount));
		return names;
	}

	// ---- Asking about items ----

	/** Something you fight with in your main hand. Orbs don't count. */
	public static boolean isWeapon(ItemStack stack) {
		Weapon weapon = stack.get(WEAPON);
		return weapon != null && weapon.type != WeaponType.ORB;
	}

	/** Has one of our rarities, so it can be reforged and salvaged. */
	public static boolean isGear(ItemStack stack) {
		return !stack.isEmpty() && stack.has(RARITY);
	}

	public static Rarity rarity(ItemStack stack) {
		return Rarity.byId(stack.getOrDefault(RARITY, ""));
	}

	public static Reforge reforge(ItemStack stack) {
		return Reforge.byId(stack.getOrDefault(REFORGE, ""));
	}

	/** An item's own stats plus its reforge. */
	public static StatBlock stats(ItemStack stack) {
		StatBlock stats = stack.getOrDefault(STATS, StatBlock.NONE);
		Reforge reforge = reforge(stack);
		return reforge == null ? stats : stats.plus(reforge.statsFor(rarity(stack)));
	}

	/** Longsword, Ring, Helmet and so on, or nothing if it isn't gear. */
	public static String typeName(ItemStack stack) {
		Weapon weapon = stack.get(WEAPON);
		if (weapon != null) {
			return weapon.type.label;
		}
		if (stack.has(EQUIP)) {
			return EquipSlot.label(stack.get(EQUIP));
		}
		EquipmentSlot slot = armorSlot(stack);
		return slot == null ? "" : switch (slot) {
			case HEAD -> "Helmet";
			case CHEST -> "Chestplate";
			case LEGS -> "Leggings";
			case FEET -> "Boots";
			default -> "Armor";
		};
	}

	public static EquipmentSlot armorSlot(ItemStack stack) {
		var equippable = stack.get(DataComponents.EQUIPPABLE);
		return equippable != null && equippable.slot().isArmor() ? equippable.slot() : null;
	}

	/** Holding a weapon turns on your class: its keys, its bars and its attacks. */
	public static boolean isFighting(Player player) {
		return isWeapon(player.getMainHandItem());
	}

	public static Weapon held(Player player) {
		return isWeapon(player.getMainHandItem()) ? player.getMainHandItem().get(WEAPON) : FISTS;
	}

	/** Whether the off hand is free to do something. */
	private static boolean offHandCounts(Player player) {
		return !isWeapon(player.getMainHandItem()) || held(player).type.hold != WeaponType.Hold.TWO_HANDED;
	}

	/** The second weapon of a pair, or null. */
	public static Weapon second(Player player) {
		Weapon off = player.getOffhandItem().get(WEAPON);
		return off != null && isWeapon(player.getMainHandItem()) && off.type.hold == WeaponType.Hold.DUAL && held(player).type.hold == WeaponType.Hold.DUAL ? off : null;
	}

	/** The orb floating around this player, or null. */
	public static OrbKind orb(Player player) {
		return offHandCounts(player) && isWeapon(player.getMainHandItem()) ? OrbKind.byId(player.getOffhandItem().getOrDefault(ORB, "")) : null;
	}

	/** Everything that's on and counts: armor, equipment, and what's in your hands. */
	public static List<ItemStack> active(Player player) {
		List<ItemStack> all = new ArrayList<>();
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			ItemStack stack = player.getItemBySlot(slot);
			if (stack.isEmpty()) {
				continue;
			}
			if (slot == EquipmentSlot.OFFHAND) {
				// A second weapon hits with its own Attack, but only the main one's stats count.
				if (offHandCounts(player) && stack.has(ORB)) {
					all.add(stack);
				}
			} else if (slot.isArmor() ? armorSlot(stack) == slot : !stack.has(ORB) && !stack.has(EQUIP) && armorSlot(stack) == null) {
				all.add(stack);
			}
		}
		for (ItemStack stack : Equipment.of(player).getItems()) {
			if (!stack.isEmpty()) {
				all.add(stack);
			}
		}
		return all;
	}

	public static StatBlock worn(Player player, HeroClass hero) {
		StatBlock total = StatBlock.NONE;
		for (ItemStack stack : active(player)) {
			total = total.plus(stack.has(ORB) && hero != HeroClass.MAGE ? stats(stack).times(BORROWED_ORB) : stats(stack));
		}
		return total;
	}

	public static boolean has(Player player, Trait trait) {
		return active(player).stream().anyMatch(stack -> stack.getOrDefault(TRAITS, List.<String>of()).contains(trait.id()));
	}

	public static boolean has(ItemStack stack, Trait trait) {
		return stack.getOrDefault(TRAITS, List.<String>of()).contains(trait.id());
	}

	// ---- Tooltips ----

	/** The item's name in its color, with its reforge in front. */
	public static Component name(ItemStack stack) {
		Reforge reforge = reforge(stack);
		String name = stack.getHoverName().getString();
		return Component.literal(reforge == null ? name : reforge.name() + " " + name).withStyle(style -> style.withColor(rarity(stack).color).withItalic(false));
	}

	/** Under the name. against is what you're wearing in the same place, or empty: every number then shows the difference. */
	public static List<Component> describe(ItemStack stack, ItemStack against) {
		List<Component> lines = new ArrayList<>();
		Weapon weapon = stack.get(WEAPON);
		if (weapon != null) {
			lines.add(Component.literal(weapon.type == WeaponType.ORB ? "Power: " : "Attack: ").withStyle(ChatFormatting.GRAY)
					.append(Component.literal(Integer.toString(Math.round(weapon.damage))).withStyle(ChatFormatting.WHITE)));
			if (weapon.type.swing > 0) {
				String rate = weapon.type == WeaponType.LONGBOW ? "Full draw: " : weapon.type == WeaponType.TOME ? "Cast time: " : "Speed: ";
				String value = weapon.type == WeaponType.LONGBOW || weapon.type == WeaponType.TOME ? Stat.LUCK.show(weapon.type.swing / 2 / 10F) + "s"
						: Stat.LUCK.show(Math.round(200F / weapon.type.swing) / 10F) + " a second";
				lines.add(Component.literal(rate).withStyle(ChatFormatting.GRAY).append(Component.literal(value).withStyle(ChatFormatting.WHITE)));
			}
		}
		StatBlock own = stack.getOrDefault(STATS, StatBlock.NONE), theirs = against.isEmpty() ? null : stats(against), mine = stats(stack);
		for (Stat stat : Stat.values()) {
			float amount = own.get(stat);
			if (amount != 0) {
				lines.add(stat(stat, amount).append(change(stat, mine, theirs)));
			}
		}
		if (theirs != null) { // stats you'd lose
			theirs.values().forEach((stat, amount) -> {
				if (own.get(stat) == 0 && mine.get(stat) == 0 && amount != 0) {
					lines.add(Component.literal(stat.label + ": ").withStyle(ChatFormatting.DARK_GRAY).append("0").append(change(stat, mine, theirs)));
				}
			});
		}
		Reforge reforge = reforge(stack);
		if (reforge != null) {
			String gives = String.join(", ", reforge.statsFor(rarity(stack)).values().entrySet().stream().map(e -> e.getKey().showChange(e.getValue()) + " " + e.getKey().brief).toList());
			lines.add(Component.literal(reforge.name() + ": ").withStyle(ChatFormatting.AQUA).append(Component.literal(gives).withStyle(ChatFormatting.DARK_AQUA)));
		}
		for (String id : stack.getOrDefault(TRAITS, List.<String>of())) {
			Trait trait = Trait.byId(id);
			if (trait != null) {
				lines.add(Component.literal(trait.label).withStyle(ChatFormatting.GOLD));
				wrap(lines, trait.description);
			}
		}
		OrbKind orb = OrbKind.byId(stack.getOrDefault(ORB, ""));
		if (orb != null) {
			wrap(lines, orb.description);
			Ability extra = Abilities.get(orb.extra);
			if (extra != null) {
				lines.add(Component.literal("Extra: " + extra.name()).withStyle(ChatFormatting.GOLD));
				wrap(lines, extra.description());
			}
		}
		if (weapon != null) {
			wrap(lines, weapon.type.hold.description, ChatFormatting.DARK_GRAY);
			lines.add(Component.literal("Best for: " + String.join(", ", weapon.type.classes().stream().map(hero -> hero.label).toList())).withStyle(ChatFormatting.DARK_GRAY));
		}
		return lines;
	}

	private static net.minecraft.network.chat.MutableComponent stat(Stat stat, float amount) {
		return Component.literal(stat.label + ": ").withStyle(ChatFormatting.GRAY)
				.append(Component.literal(stat.showChange(amount)).withStyle(amount >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED));
	}

	private static Component change(Stat stat, StatBlock mine, StatBlock theirs) {
		float by = theirs == null ? 0 : Math.round((mine.get(stat) - theirs.get(stat)) * 10) / 10F;
		return by == 0 ? Component.empty() : Component.literal(" (" + stat.showChange(by) + ")").withStyle(by > 0 ? ChatFormatting.DARK_GREEN : ChatFormatting.DARK_RED);
	}

	/** Breaks a sentence into tooltip-sized lines. */
	private static void wrap(List<Component> lines, String text) {
		wrap(lines, text, ChatFormatting.GRAY);
	}

	private static void wrap(List<Component> lines, String text, ChatFormatting color) {
		StringBuilder line = new StringBuilder();
		for (String word : text.split(" ")) {
			if (line.length() + word.length() > 34) {
				lines.add(Component.literal(line.toString().trim()).withStyle(color));
				line.setLength(0);
			}
			line.append(word).append(' ');
		}
		lines.add(Component.literal(line.toString().trim()).withStyle(color));
	}

	/** Legendary Wand. Goes at the very bottom. */
	public static Component bottom(ItemStack stack) {
		Rarity rarity = rarity(stack);
		return Component.literal((rarity.label + " " + typeName(stack)).trim()).withStyle(style -> style.withColor(rarity.color).withBold(true).withItalic(false));
	}
}
