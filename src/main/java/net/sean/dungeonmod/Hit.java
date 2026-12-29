package net.sean.dungeonmod;

import net.minecraft.world.phys.Vec3;

/** One hit on one enemy: what kind it is, how strong, and what it does besides damage. */
public final class Hit {
	final Formulas.Kind kind;
	final School school;
	final float strength;
	Vec3 push;
	double distance;
	Status status;
	int statusTicks, stacks = 1;
	/** The weapon that did it, at its full Attack. Without one it's an ability, and uses the power of whatever you hold. */
	Gear.Weapon weapon;
	float mana = 3;
	/** Extra Crit Chance for just this one. */
	float crit;
	/** Percent of the target's Defense it ignores. */
	float armor;
	boolean echo; // the second half of a Multi-Hit

	/** One of a quick series: does its damage, but doesn't set off what hits normally set off. */
	boolean light;
	/** Part of an ultimate, which doesn't charge the next one. */
	boolean free;

	/** Set off by a perk, a set or an item. Can't set off any more of them. */
	boolean proc;

	private Hit(Formulas.Kind kind, School school, float strength) {
		this.kind = kind;
		this.school = school;
		this.strength = strength;
	}

	/** strength is compared to a normal swing: 2 hits twice as hard. */
	public static Hit melee(double strength) {
		return new Hit(Formulas.Kind.MELEE, School.ARCANE, (float) strength);
	}

	public static Hit magic(School school, double strength) {
		return new Hit(Formulas.Kind.MAGIC, school, (float) strength);
	}

	/** distance is how far it flew, for Longshot. */
	public static Hit projectile(double strength, double distance) {
		Hit hit = new Hit(Formulas.Kind.PROJECTILE, School.ARCANE, (float) strength);
		hit.distance = distance;
		return hit;
	}

	/** Copies everything, for hitting again. */
	Hit again() {
		Hit copy = new Hit(kind, school, strength);
		copy.distance = distance;
		copy.weapon = weapon;
		copy.mana = 0;
		copy.crit = crit;
		copy.armor = armor;
		copy.echo = true;
		copy.proc = proc;
		copy.light = light;
		copy.free = free;
		return copy;
	}

	/** Marks it as the work of a perk. */
	public Hit proc() {
		proc = true;
		mana = 0;
		return this;
	}

	Hit light() {
		light = true;
		mana = 0;
		return this;
	}

	Hit ultimate() {
		free = true;
		return this;
	}

	/** From an ability or an ultimate, not a main attack. */
	boolean isAbility() {
		return weapon == null && !proc;
	}

	/** Hits with this weapon's own Attack. */
	public Hit using(Gear.Weapon weapon) {
		this.weapon = weapon;
		mana = Math.min(3, weapon.type().swing * 0.35F); // fast weapons don't fill you up faster
		return this;
	}

	public Hit armor(float percent) {
		armor = percent;
		return this;
	}

	Hit crit(float chance) {
		crit = chance;
		return this;
	}

	public Hit push(Vec3 speed) {
		push = speed;
		return this;
	}

	public Hit with(Status status, int ticks) {
		return with(status, ticks, 1);
	}

	public Hit with(Status status, int ticks, int stacks) {
		this.status = status;
		this.statusTicks = ticks;
		this.stacks = stacks;
		return this;
	}
}
