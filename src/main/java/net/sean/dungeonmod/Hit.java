package net.sean.dungeonmod;

import net.minecraft.world.phys.Vec3;

/** One hit on one enemy: what kind it is, how strong, and what it does besides damage. */
public final class Hit {
	final Formulas.Kind kind;
	final Formulas.School school;
	final float strength;
	Vec3 push;
	double distance;
	Status status;
	int statusTicks, stacks = 1;

	private Hit(Formulas.Kind kind, Formulas.School school, float strength) {
		this.kind = kind;
		this.school = school;
		this.strength = strength;
	}

	/** strength is compared to a normal swing: 2 hits twice as hard. */
	public static Hit melee(double strength) {
		return new Hit(Formulas.Kind.MELEE, Formulas.School.ARCANE, (float) strength);
	}

	public static Hit magic(Formulas.School school, double strength) {
		return new Hit(Formulas.Kind.MAGIC, school, (float) strength);
	}

	/** distance is how far it flew, for Longshot. */
	public static Hit projectile(double strength, double distance) {
		Hit hit = new Hit(Formulas.Kind.PROJECTILE, Formulas.School.ARCANE, (float) strength);
		hit.distance = distance;
		return hit;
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
