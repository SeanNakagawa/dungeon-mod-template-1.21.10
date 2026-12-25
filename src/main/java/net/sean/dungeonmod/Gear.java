package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** What our items carry: weapons have a kind and damage, and anything can have stats. */
public final class Gear {
	/** classes are the ids of the classes it's made for. Everyone else can still use it, at Formulas.WRONG_WEAPON. */
	public record Weapon(Formulas.Kind kind, float damage, Formulas.School school, List<String> classes) {
		private static final Codec<Weapon> CODEC = RecordCodecBuilder.create(builder -> builder.group(
				Codec.STRING.xmap(Formulas.Kind::valueOf, Enum::name).fieldOf("kind").forGetter(Weapon::kind),
				Codec.FLOAT.fieldOf("damage").forGetter(Weapon::damage),
				Codec.STRING.xmap(Formulas.School::valueOf, Enum::name).optionalFieldOf("school", Formulas.School.ARCANE).forGetter(Weapon::school),
				Codec.STRING.listOf().optionalFieldOf("classes", List.of()).forGetter(Weapon::classes)
		).apply(builder, Weapon::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, Weapon> STREAM = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, weapon -> weapon.kind.name(),
				ByteBufCodecs.FLOAT, Weapon::damage,
				ByteBufCodecs.STRING_UTF8, weapon -> weapon.school.name(),
				ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), Weapon::classes,
				(kind, damage, school, classes) -> new Weapon(Formulas.Kind.valueOf(kind), damage, Formulas.School.valueOf(school), classes));

		public boolean fits(HeroClass hero) {
			return classes.isEmpty() || classes.contains(hero.id());
		}

		public Weapon withDamage(float amount) {
			return new Weapon(kind, amount, school, classes);
		}
	}

	private static final Codec<Stat> STAT = Codec.STRING.xmap(Stat::byId, Stat::id);

	public static final DataComponentType<Weapon> WEAPON = register("weapon",
			DataComponentType.<Weapon>builder().persistent(Weapon.CODEC).networkSynchronized(Weapon.STREAM).build());
	public static final DataComponentType<StatBlock> STATS = register("stats", DataComponentType.<StatBlock>builder()
			.persistent(Codec.unboundedMap(STAT, Codec.FLOAT).xmap(StatBlock::of, StatBlock::values))
			.networkSynchronized(ByteBufCodecs.<RegistryFriendlyByteBuf, String, Float, Map<String, Float>>map(java.util.HashMap::new,
					ByteBufCodecs.STRING_UTF8, ByteBufCodecs.FLOAT).map(Gear::fromNames, Gear::toNames)).build());

	private static final Weapon FISTS = new Weapon(Formulas.Kind.MELEE, 5, Formulas.School.ARCANE, List.of());

	private Gear() {
	}

	public static void register() {
		// Loads the class, which registers the components.
	}

	private static <T> DataComponentType<T> register(String name, DataComponentType<T> type) {
		return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, DungeonMod.id(name), type);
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

	public static boolean isWeapon(ItemStack stack) {
		return stack.has(WEAPON);
	}

	/** Holding a weapon turns on your class: its keys, its bars and its attacks. */
	public static boolean isFighting(Player player) {
		return isWeapon(player.getMainHandItem());
	}

	public static Weapon held(Player player) {
		return player.getMainHandItem().getOrDefault(WEAPON, FISTS);
	}

	/** Stats from what you're wearing and holding. A second weapon in your off hand is only for looks. */
	public static StatBlock worn(Player player) {
		StatBlock total = StatBlock.NONE;
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			ItemStack stack = player.getItemBySlot(slot);
			if (slot != EquipmentSlot.OFFHAND || !isWeapon(stack)) {
				total = total.plus(stack.getOrDefault(STATS, StatBlock.NONE));
			}
		}
		return total;
	}

	/** The lines our items add to their tooltip. */
	public static List<Component> describe(ItemStack stack) {
		List<Component> lines = new ArrayList<>();
		Weapon weapon = stack.get(WEAPON);
		if (weapon != null) {
			String kind = switch (weapon.kind) {
				case MELEE -> "Melee";
				case PROJECTILE -> "Projectile";
				case MAGIC -> "Magic";
			};
			lines.add(Component.literal(kind + " Damage: ").withStyle(ChatFormatting.GRAY)
					.append(Component.literal(Integer.toString(Math.round(weapon.damage))).withStyle(ChatFormatting.WHITE)));
		}
		stack.getOrDefault(STATS, StatBlock.NONE).values().forEach((stat, amount) -> lines.add(Component.literal(stat.label + ": ").withStyle(ChatFormatting.GRAY)
				.append(Component.literal(stat.showChange(amount)).withStyle(amount >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED))));
		if (weapon != null && !weapon.classes.isEmpty()) {
			String names = String.join(", ", weapon.classes.stream().map(id -> HeroClass.byId(id).label).toList());
			lines.add(Component.literal("Best for: " + names).withStyle(ChatFormatting.DARK_GRAY));
		}
		return lines;
	}
}
