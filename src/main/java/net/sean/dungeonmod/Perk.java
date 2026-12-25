package net.sean.dungeonmod;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

/**
 * An effect with a condition, like "more damage to burning enemies" or "killing something makes you faster". Permanent
 * upgrades, sets, uniques, evolved weapons and run upgrades all use these, and they're listed in Perks.
 *
 * The same perk from two places still counts once. Damage bonuses are added together, never multiplied, and stop at the cap in
 * Config. Anything a perk does by itself can't set off other perks, so nothing can loop.
 */
public final class Perk {
	/** A hit that landed. */
	public record Struck(Hero hero, Mob mob, Hit hit, float damage, boolean crit) {
	}

	/** An enemy this player finished off. Its statuses are still on it. */
	public record Slain(Hero hero, Mob mob, Hit hit) {
		public boolean byAbility() {
			return hit != null && hit.isAbility();
		}
	}

	/** A heal or shield for someone, maybe themself. amount is in shown health. */
	public record Helped(Hero hero, ServerPlayer target, float amount) {
	}

	public interface More {
		double percent(Hero hero, Mob mob, Hit hit);
	}

	public final String id, label, description;
	public final String icon;
	/** Ticks before it can go off again. 0 for ones that are always on. */
	int rest;
	More more;
	Function<Hero, StatBlock> live;
	Consumer<Struck> onHit;
	Consumer<Slain> onKill;
	/** The ability is null for a magic weapon's main attack. */
	BiConsumer<Hero, Ability> onCast;
	BiConsumer<Hero, Float> onHurt;
	Consumer<Helped> onHelp;
	final Map<Status, Float> lasting = new EnumMap<>(Status.class);
	/** Without the right moment it doesn't go off, and doesn't have to rest either. */
	Predicate<Struck> hitWhen = struck -> true;
	Predicate<Slain> killWhen = slain -> true;
	BiPredicate<Hero, Ability> castWhen = (hero, ability) -> true;
	Predicate<Hero> hurtWhen = hero -> true;
	Predicate<Helped> helpWhen = helped -> true;
	/** Extra jumps for lightning. */
	int jumps;

	Perk(String id, String label, String icon, String description) {
		this.id = id;
		this.label = label;
		this.icon = icon;
		this.description = description;
	}

	/** Percent more damage for a hit, or 0. */
	Perk more(More more) {
		this.more = more;
		return this;
	}

	/** Stats that come and go. Looked at a few times a second. */
	Perk live(Function<Hero, StatBlock> stats) {
		live = stats;
		return this;
	}

	Perk hit(int rest, Predicate<Struck> when, Consumer<Struck> action) {
		hitWhen = when;
		return hit(rest, action);
	}

	Perk hit(int rest, Consumer<Struck> action) {
		this.rest = rest;
		onHit = action;
		return this;
	}

	Perk kill(int rest, Predicate<Slain> when, Consumer<Slain> action) {
		killWhen = when;
		return kill(rest, action);
	}

	Perk kill(int rest, Consumer<Slain> action) {
		this.rest = rest;
		onKill = action;
		return this;
	}

	Perk cast(int rest, BiPredicate<Hero, Ability> when, BiConsumer<Hero, Ability> action) {
		castWhen = when;
		return cast(rest, action);
	}

	Perk cast(int rest, BiConsumer<Hero, Ability> action) {
		this.rest = rest;
		onCast = action;
		return this;
	}

	/** After losing health, with how much in shown health. when sees the health they have left. */
	Perk hurt(int rest, Predicate<Hero> when, BiConsumer<Hero, Float> action) {
		hurtWhen = when;
		this.rest = rest;
		onHurt = action;
		return this;
	}

	Perk help(int rest, Predicate<Helped> when, Consumer<Helped> action) {
		helpWhen = when;
		return help(rest, action);
	}

	Perk help(int rest, Consumer<Helped> action) {
		this.rest = rest;
		onHelp = action;
		return this;
	}

	/** This status stays longer when they cause it: 0.5 is half again as long. */
	Perk lasts(Status status, double longer) {
		lasting.put(status, (float) longer);
		return this;
	}

	Perk jumps(int more) {
		jumps = more;
		return this;
	}
}
