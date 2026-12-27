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
	/** damage is what the player sees as Attack. cast is the id of its own way of casting in Casts, or empty for what its type does. */
	public record Weapon(WeaponType type, float damage, School school, String cast) {
		public Weapon(WeaponType type, float damage, School school) {
			this(type, damage, school, "");
		}

		private static final Codec<Weapon> CODEC = RecordCodecBuilder.create(builder -> builder.group(
				Codec.STRING.optionalFieldOf("type", "").forGetter(weapon -> weapon.type.id()),
				Codec.STRING.optionalFieldOf("kind", "MELEE").forGetter(weapon -> weapon.kind().name()),
				Codec.FLOAT.fieldOf("damage").forGetter(Weapon::damage),
				Codec.STRING.xmap(School::valueOf, Enum::name).optionalFieldOf("school", School.ARCANE).forGetter(Weapon::school),
				Codec.STRING.optionalFieldOf("cast", "").forGetter(Weapon::cast)
		).apply(builder, (type, kind, damage, school, cast) -> new Weapon(WeaponType.byId(type, Formulas.Kind.valueOf(kind)), damage, school, cast)));
		private static final StreamCodec<RegistryFriendlyByteBuf, Weapon> STREAM = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, weapon -> weapon.type.name(),
				ByteBufCodecs.FLOAT, Weapon::damage,
				ByteBufCodecs.STRING_UTF8, weapon -> weapon.school.name(),
				ByteBufCodecs.STRING_UTF8, Weapon::cast,
				(type, damage, school, cast) -> new Weapon(WeaponType.valueOf(type), damage, School.valueOf(school), cast));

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
			return new Weapon(type, amount, school, cast);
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

	/** Which GearSet it's in, which Evolution path it took, and the line a unique item says about itself. */
	public static final DataComponentType<String> SET = text("set"), PATH = text("path"), UNIQUE = text("unique");
	/** What a weapon has done so far, for Evolution. */
	public static final DataComponentType<Map<String, Integer>> GROWTH = register("growth", DataComponentType.<Map<String, Integer>>builder()
			.persistent(Codec.unboundedMap(Codec.STRING, Codec.INT)).networkSynchronized(ByteBufCodecs.<RegistryFriendlyByteBuf, String, Integer, Map<String, Integer>>map(
					java.util.HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT)).build());
	/** How deep it came from, in what order it was found, and whether its owner locked it. */
	public static final DataComponentType<Integer> ITEM_LEVEL = number("item_level"), FOUND = number("found"), LOCKED = number("locked");

	static final Weapon FISTS = new Weapon(WeaponType.SHORTSWORD, 5, School.ARCANE);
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

	private static DataComponentType<Integer> number(String name) {
		return register(name, DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT.<RegistryFriendlyByteBuf>cast()).build());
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

	/** An item's own stats plus its reforge and what it evolved into. */
	public static StatBlock stats(ItemStack stack) {
		StatBlock stats = stack.getOrDefault(STATS, StatBlock.NONE);
		Evolution.Path path = Evolution.taken(stack);
		if (path != null) {
			stats = stats.plus(path.stats());
		}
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
		return isWeapon(player.getMainHandItem()) || isBareWithOrb(player);
	}

	/** Nothing in the main hand, and an orb in the other. That's enough to fight with. */
	public static boolean isBareWithOrb(Player player) {
		return player.getMainHandItem().isEmpty() && player.getOffhandItem().has(ORB);
	}

	public static Weapon held(Player player) {
		return isWeapon(player.getMainHandItem()) ? player.getMainHandItem().get(WEAPON) : FISTS;
	}

	/** The second weapon of a pair, or null. */
	public static Weapon second(Player player) {
		Weapon off = player.getOffhandItem().get(WEAPON);
		return off != null && isWeapon(player.getMainHandItem()) && off.type.hold == WeaponType.Hold.DUAL && held(player).type.hold == WeaponType.Hold.DUAL ? off : null;
	}

	/** The orb floating around this player, or null. Any weapon will do, and so do empty hands: they float by themselves. */
	public static OrbKind orb(Player player) {
		return (isWeapon(player.getMainHandItem()) || player.getMainHandItem().isEmpty()) && held(player).type.hold != WeaponType.Hold.PAIR ? OrbKind.byId(player.getOffhandItem().getOrDefault(ORB, "")) : null;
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
				if (stack.has(ORB) && held(player).type.hold != WeaponType.Hold.PAIR) {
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

	/** Ids of everything special on this item. */
	public static List<String> perks(ItemStack stack) {
		List<String> perks = new ArrayList<>(stack.getOrDefault(TRAITS, List.<String>of()));
		Evolution.Path path = Evolution.taken(stack);
		if (path != null && path.perk() != null) {
			perks.add(path.perk());
		}
		return perks;
	}

	public static boolean isUnique(ItemStack stack) {
		return stack.has(UNIQUE);
	}

	public static boolean isLocked(ItemStack stack) {
		return stack.getOrDefault(LOCKED, 0) > 0;
	}

	public static int itemLevel(ItemStack stack) {
		return stack.getOrDefault(ITEM_LEVEL, 1);
	}

	/** A rough single number for how good something is, only for sorting and pointing out upgrades. */
	public static float score(ItemStack stack, HeroClass hero) {
		float score = 0;
		for (Map.Entry<Stat, Float> entry : stats(stack).values().entrySet()) {
			Stat stat = entry.getKey();
			boolean mine = stat.role == Stat.Role.ANY || hero.roles.contains(stat.role);
			boolean useful = switch (stat.group) {
				case MELEE -> hero == HeroClass.BERSERKER;
				case RANGED -> hero == HeroClass.MARKSMAN;
				default -> true;
			};
			score += (float) (entry.getValue() / Loot.typical(stat)) * (mine ? 1 : 0.5F) * (useful ? 1 : 0.2F);
		}
		Weapon weapon = stack.get(WEAPON);
		if (weapon != null) {
			score += weapon.damage / weapon.type.attack * 10 * (weapon.fits(hero) ? 1 : Formulas.WRONG_WEAPON);
		}
		return score + perks(stack).size() * 1.5F;
	}

	public static boolean has(ItemStack stack, Trait trait) {
		return stack.getOrDefault(TRAITS, List.<String>of()).contains(trait.id());
	}

	// ---- Tooltips ----

	/** The item's name in its color, with its reforge in front. */
	public static Component name(ItemStack stack) {
		Reforge reforge = reforge(stack);
		Evolution.Path path = Evolution.taken(stack);
		String name = path != null ? path.name() : stack.getHoverName().getString();
		return Component.literal(reforge == null ? name : reforge.name() + " " + name).withStyle(style -> style.withColor(rarity(stack).color).withItalic(false));
	}

	private static final net.minecraft.network.chat.FontDescription ICONS = new net.minecraft.network.chat.FontDescription.Resource(DungeonMod.id("icons"));

	/** The class this is best for: a sword, an arrow or a spark of magic. Null when it's for everyone. */
	public static HeroClass bestFor(ItemStack stack) {
		Weapon weapon = stack.get(WEAPON);
		if (weapon != null) {
			return weapon.type.classes().getFirst();
		}
		return switch (stack.getOrDefault(SET, "")) {
			case "bloodsworn", "gravekeeper" -> HeroClass.BERSERKER;
			case "infernal", "verdant", "astral" -> HeroClass.MAGE;
			default -> null;
		};
	}

	/** That class's picture as a letter, so it can stand in any line of text. */
	public static Component icon(HeroClass hero) {
		return Component.literal(switch (hero) {
			case BERSERKER -> "\uE001";
			case MARKSMAN -> "\uE002";
			case MAGE -> "\uE003";
		}).withStyle(style -> style.withFont(ICONS).withColor(0xFFFFFF).withItalic(false).withBold(false));
	}

	/** The name with the icon of the class it's best for in front of it. */
	public static Component title(ItemStack stack) {
		HeroClass hero = bestFor(stack);
		return hero == null ? name(stack) : Component.empty().append(icon(hero)).append(Component.literal(" ")).append(name(stack));
	}

	/** Under the name. against is what you're wearing in the same place, or empty: every number then shows the difference. */
	public static List<Component> describe(ItemStack stack, ItemStack against) {
		List<Component> lines = new ArrayList<>();
		Weapon weapon = stack.get(WEAPON);
		if (weapon != null) {
			lines.add(Component.literal(weapon.type == WeaponType.ORB ? "Power: " : "Attack: ").withStyle(ChatFormatting.GRAY)
					.append(Component.literal(Integer.toString(Math.round(weapon.damage))).withStyle(ChatFormatting.WHITE)));
			if (weapon.type.swing > 0) {
				String rate = weapon.type.charges() ? "Full charge: " : weapon.type == WeaponType.TOME ? "Cast time: " : "Speed: ";
				String value = weapon.type.charges() || weapon.type == WeaponType.TOME ? new java.math.BigDecimal(weapon.type.swing * 5).movePointLeft(2).stripTrailingZeros().toPlainString() + "s"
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
		if (Evolution.taken(stack) != null) {
			String gives = String.join(", ", Evolution.taken(stack).stats().values().entrySet().stream().map(e -> e.getKey().showChange(e.getValue()) + " " + e.getKey().brief).toList());
			lines.add(Component.literal("Evolved: ").withStyle(ChatFormatting.LIGHT_PURPLE).append(Component.literal(gives).withStyle(ChatFormatting.DARK_PURPLE)));
		}
		for (String id : perks(stack)) {
			Trait trait = Trait.byId(id);
			Perk perk = Perks.get(id);
			if (perk != null) {
				lines.add(Component.literal(perk.label).withStyle(ChatFormatting.GOLD));
				wrap(lines, perk.description);
			} else if (trait != null) {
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
		Casts.Cast cast = weapon == null ? null : Casts.get(weapon.cast);
		if (cast != null) {
			lines.add(Component.literal(weapon.school.label + " magic").withStyle(style -> style.withColor(weapon.school.color)));
		}
		if (weapon != null) { // how it works, for someone who has never held one
			lines.add(Component.literal(weapon.type == WeaponType.ORB ? "Floating" : "Left Click").withStyle(ChatFormatting.YELLOW));
			wrap(lines, cast != null ? cast.description() : weapon.type.primary());
			Ability right = weapon.type == WeaponType.ORB ? null : Abilities.secondary(weapon);
			if (right != null) {
				lines.add(Component.literal("Right Click: ").withStyle(ChatFormatting.YELLOW).append(Component.literal(right.name()).withStyle(ChatFormatting.GOLD)));
				wrap(lines, right.description());
			}
		}
		Evolution evolution = Evolution.of(stack);
		if (evolution != null && Evolution.taken(stack) == null) {
			lines.add(Component.literal(evolution.isReady(stack) ? "Ready to evolve at the blacksmith" : "Evolves after").withStyle(ChatFormatting.LIGHT_PURPLE));
			Evolution.COUNTS.forEach((count, label) -> {
				if (evolution.needs().containsKey(count)) {
					int done = Evolution.done(stack, count), need = evolution.need(count);
					lines.add(Component.literal(" " + label + ": ").withStyle(ChatFormatting.GRAY)
							.append(Component.literal(String.format(java.util.Locale.ROOT, "%,d / %,d", done, need)).withStyle(done >= need ? ChatFormatting.GREEN : ChatFormatting.WHITE)));
				}
			});
		}
		if (isUnique(stack)) {
			wrap(lines, stack.get(UNIQUE), ChatFormatting.DARK_PURPLE);
		}
		if (weapon != null) {
			lines.add(Component.literal(weapon.type.hold.description).withStyle(ChatFormatting.DARK_GRAY));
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
			if (line.length() + word.length() > 40) {
				lines.add(Component.literal(line.toString().trim()).withStyle(color));
				line.setLength(0);
			}
			line.append(word).append(' ');
		}
		lines.add(Component.literal(line.toString().trim()).withStyle(color));
	}

	/** The set it belongs to, with how many pieces this player has on and which bonuses that turns on. */
	public static List<Component> describeSet(ItemStack stack, Player player) {
		GearSet set = GearSet.of(stack);
		if (set == null) {
			return List.of();
		}
		List<Component> lines = new ArrayList<>();
		int worn = player == null ? 0 : set.worn(player);
		lines.add(Component.literal(set.name() + " (" + worn + " of " + set.size() + ")").withStyle(style -> style.withColor(set.color())));
		for (GearSet.Tier tier : set.tiers()) {
			boolean on = worn >= tier.pieces();
			wrap(lines, tier.pieces() + ": " + tier.text(), on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
		}
		return lines;
	}

	/** Legendary Wand. Goes at the very bottom. */
	public static Component bottom(ItemStack stack) {
		Rarity rarity = rarity(stack);
		return Component.literal((isUnique(stack) ? stack.has(WEAPON) ? "Unique Weapon" : "Unique " + typeName(stack) : rarity.label + " " + typeName(stack)).trim() + (stack.has(ITEM_LEVEL) ? "  Lv " + itemLevel(stack) : "") + (isLocked(stack) ? "  Locked" : "")).withStyle(style -> style.withColor(rarity.color).withBold(true).withItalic(false));
	}
}
