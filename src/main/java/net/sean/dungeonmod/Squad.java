package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;

/** Enemies from the same room. They share who attacks when, and who stands where, so a fight stays readable. */
public final class Squad {
	final List<Foe> foes = new ArrayList<>();
	final int floor;
	/** Slowly turns, so a circle of small ones doesn't stand still. */
	double turn;
	private int lastAttack = -99;

	Squad(int floor) {
		this.floor = floor;
	}

	/** How many can be mid-attack at once. */
	int turns(int players) {
		return 1 + players + (floor - 1) / 2;
	}

	/** Whether this one may start an attack now. Healing doesn't have to wait. */
	boolean mayAttack(Foe foe, int now) {
		if (foe.type.role == Archetype.Role.HELP) {
			return true;
		}
		int busy = 0;
		for (Foe other : foes) {
			if (other != foe && other.mob.isAlive() && other.type.role != Archetype.Role.HELP && other.brain.isAttacking()) {
				busy++;
			}
		}
		if (busy >= turns(foe.brain.players().size()) || now - lastAttack < Math.max(2, 7 - floor / 2)) {
			return false;
		}
		lastAttack = now;
		return true;
	}

	int count(Archetype.Role role) {
		return (int) foes.stream().filter(foe -> foe.type.role == role && foe.mob.isAlive()).count();
	}

	/** This one's place among those with the same job: 0, 1, 2, or for flankers 0, 1, -1, 2, -2. */
	int slot(Foe foe, Archetype.Role role) {
		int at = 0;
		for (Foe other : foes) {
			if (other == foe) {
				break;
			}
			if (other.type.role == role && other.mob.isAlive()) {
				at++;
			}
		}
		return role == Archetype.Role.FLANK ? (at + 1) / 2 * (at % 2 == 1 ? 1 : -1) : at;
	}

	int nearby(Foe foe, Archetype.Role role, double range) {
		return (int) foes.stream().filter(other -> other != foe && other.type.role == role && other.mob.isAlive() && other.mob.distanceTo(foe.mob) < range).count();
	}

	int crowd(Foe foe, Vec3 spot, double range) {
		return (int) foes.stream().filter(other -> other != foe && other.mob.isAlive() && other.mob.position().distanceTo(spot) < range).count();
	}

	/** The middle of the friends who fight up front, or null if there are none left. */
	Vec3 middle(Foe foe) {
		Vec3 sum = Vec3.ZERO;
		int many = 0;
		for (Foe other : foes) {
			if (other != foe && other.mob.isAlive() && (other.type.role == Archetype.Role.FRONT || other.type.role == Archetype.Role.FLANK)) {
				sum = sum.add(other.mob.position());
				many++;
			}
		}
		return many == 0 ? null : sum.scale(1.0 / many);
	}
}
