package net.sean.dungeonmod;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** Some amount of some stats: what an item gives, what a skill gives, or everything a player has. Never changes. */
public final class StatBlock {
	public static final StatBlock NONE = new StatBlock(new EnumMap<>(Stat.class));

	private final EnumMap<Stat, Float> values;

	private StatBlock(EnumMap<Stat, Float> values) {
		this.values = values;
	}

	/** StatBlock.of(Stat.ARCANA, 10, Stat.MANA, 25) */
	public static StatBlock of(Object... pairs) {
		EnumMap<Stat, Float> values = new EnumMap<>(Stat.class);
		for (int i = 0; i < pairs.length; i += 2) {
			values.merge((Stat) pairs[i], ((Number) pairs[i + 1]).floatValue(), Float::sum);
		}
		return new StatBlock(values);
	}

	public static StatBlock of(Map<Stat, Float> values) {
		EnumMap<Stat, Float> copy = new EnumMap<>(Stat.class);
		copy.putAll(values);
		return new StatBlock(copy);
	}

	public float get(Stat stat) {
		return values.getOrDefault(stat, 0F);
	}

	public boolean isEmpty() {
		return values.isEmpty();
	}

	public Map<Stat, Float> values() {
		return Collections.unmodifiableMap(values);
	}

	public StatBlock plus(StatBlock other) {
		if (other.isEmpty()) {
			return this;
		}
		EnumMap<Stat, Float> sum = new EnumMap<>(Stat.class);
		sum.putAll(values);
		other.values.forEach((stat, amount) -> sum.merge(stat, amount, Float::sum));
		return new StatBlock(sum);
	}

	public StatBlock times(float factor) {
		EnumMap<Stat, Float> scaled = new EnumMap<>(Stat.class);
		values.forEach((stat, amount) -> scaled.put(stat, amount * factor));
		return new StatBlock(scaled);
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof StatBlock block && block.values.equals(values);
	}

	@Override
	public int hashCode() {
		return values.hashCode();
	}

	@Override
	public String toString() {
		return values.toString();
	}
}
