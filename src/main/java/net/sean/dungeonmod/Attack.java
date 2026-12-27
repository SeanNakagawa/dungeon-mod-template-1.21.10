package net.sean.dungeonmod;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * One attack a mob or boss can do. It always goes: warn (shows where not to stand), strike, then a rest.
 * Attacks has ready-made ones. Give any mob some with Brain.give.
 */
public final class Attack {
	final String name;
	final int warn, active, rest;
	double near = 0, far = 40, weight = 1;
	int cooldown;
	int most = 1; // times in a row
	Consumer<Brain> onWarn = brain -> {
	};
	Consumer<Brain> onStrike = brain -> {
	};
	BiConsumer<Brain, Integer> onActive = (brain, tick) -> {
	};
	BiConsumer<Brain, Integer> onWarning = (brain, tick) -> {
	};
	Predicate<Brain> when = brain -> true;
	/** What a Beast's model does with it, and the second in that move to start from. */
	String clip = "";
	double from;
	boolean follow; // keeps turning toward its target while warning

	/** warn, active and rest are ticks. */
	public Attack(String name, int warn, int active, int rest) {
		this.name = name;
		this.warn = warn;
		this.active = active;
		this.rest = rest;
	}

	public Attack clip(String clip, double from) {
		this.clip = clip;
		this.from = from;
		return this;
	}

	/** Only used when the target is this close and this far. */
	public Attack range(double near, double far) {
		this.near = near;
		this.far = far;
		return this;
	}

	/** Twice the weight comes up twice as often. */
	public Attack weight(double weight) {
		this.weight = weight;
		return this;
	}

	/** Ticks before it can come up again. */
	public Attack every(int ticks) {
		cooldown = ticks;
		return this;
	}

	public Attack follow() {
		follow = true;
		return this;
	}

	/** Draw the warning here, and remember where you aimed with brain.aim. */
	public Attack onWarn(Consumer<Brain> action) {
		onWarn = action;
		return this;
	}

	/** Every tick of the warning. */
	public Attack onWarning(BiConsumer<Brain, Integer> action) {
		onWarning = action;
		return this;
	}

	/** Only comes up while this is true. */
	public Attack when(Predicate<Brain> condition) {
		when = condition;
		return this;
	}

	/** The moment it lands. */
	public Attack onStrike(Consumer<Brain> action) {
		onStrike = action;
		return this;
	}

	/** Every tick while it's active. */
	public Attack onActive(BiConsumer<Brain, Integer> action) {
		onActive = action;
		return this;
	}
}
