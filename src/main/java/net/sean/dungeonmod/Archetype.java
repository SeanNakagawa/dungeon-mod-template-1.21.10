package net.sean.dungeonmod;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * How a kind of enemy fights: what it goes after, where it likes to stand, and its attacks. Any mob can be any archetype.
 * To add one, copy one of these and change it. Nothing else needs to know about it, except a room in Dungeon that uses it.
 */
public final class Archetype {
	/** What it cares about when choosing who to go after. 0 is not at all. */
	public record Eyes(double close, double weak, double alone, double threat, double helper, double seen) {
	}

	/** What it does for the group. FRONT holds you, FLANK goes around, BACK stays behind, and HELP keeps the others going. */
	public enum Role { FRONT, FLANK, BACK, HELP }

	private static final Map<String, Archetype> ALL = new LinkedHashMap<>();

	public final String id, label;
	public final Role role;
	/** Compared to a plain level 1 enemy with 28 health. defense is on top of what its level gives. */
	float health = 1, defense;
	double speed = 0.25, near, far = 2.5, push;
	/** The chance it tries to sidestep a shot it notices. */
	double dodge;
	int pause = 20;
	Eyes eyes = new Eyes(1, 0, 0, 1, 0, 0);
	Footwork feet = Footwork.ADVANCE;
	IntFunction<List<Attack>> attacks = floor -> List.of();

	/** For one kind of monster only, so it has no id. */
	Archetype(String label, Role role) {
		id = "";
		this.label = label;
		this.role = role;
	}

	private Archetype(String id, String label, Role role) {
		this.id = id;
		this.label = label;
		this.role = role;
		ALL.put(id, this);
	}

	public static Archetype byId(String id) {
		return ALL.get(id);
	}

	public static List<Archetype> all() {
		return List.copyOf(ALL.values());
	}

	Archetype body(double health, double defense, double speed, double push) {
		this.health = (float) health;
		this.defense = (float) defense;
		this.speed = speed;
		this.push = push;
		return this;
	}

	/** Stays between near and far blocks from players. */
	Archetype stands(double near, double far, Footwork feet) {
		this.near = near;
		this.far = far;
		this.feet = feet;
		return this;
	}

	Archetype sees(Eyes eyes, double dodge) {
		this.eyes = eyes;
		this.dodge = dodge;
		return this;
	}

	/** pause is ticks between attacks. The list can grow with the floor. Damage is for level 1. */
	Archetype fights(int pause, IntFunction<List<Attack>> attacks) {
		this.pause = pause;
		this.attacks = attacks;
		return this;
	}

	private static List<Attack> list(boolean more, List<Attack> always, Attack... later) {
		List<Attack> all = new java.util.ArrayList<>(always);
		if (more) {
			all.addAll(List.of(later));
		}
		return all;
	}

	/** Walks right at whoever hurts it most, and hits slowly but hard. */
	public static final Archetype BRUISER = new Archetype("bruiser", "Bruiser", Role.FRONT).body(1.6, 25, 0.26, 0.6)
			.stands(0, 2, Footwork.ADVANCE).sees(new Eyes(1, 0.2, 0, 2.2, 0.3, 0), 0)
			.fights(22, floor -> list(floor >= 4, List.of(Attacks.strike(11, 2.6, 18).weight(2), Attacks.slam(24, 2.6, 30).every(90)), Attacks.charge(22, 2, 9, 26).every(140)));

	/** Circles around to your back and goes for whoever's alone or hurt. */
	public static final Archetype ASSASSIN = new Archetype("assassin", "Assassin", Role.FLANK).body(0.65, 0, 0.33, 0)
			.stands(0, 1.8, Footwork.FLANK).sees(new Eyes(0.5, 2, 2, 0.3, 0.8, 0), 0.45)
			.fights(26, floor -> list(floor >= 5, List.of(Attacks.stab(7, 2.2, 14).weight(1.5), Attacks.lunge(14, 7, 24).every(80)), Attacks.volley(12, 3, 30, 1, 10, 0x9BE07A).every(160)));

	/** Keeps its distance and aims before it shoots. */
	public static final Archetype RANGER = new Archetype("ranger", "Ranger", Role.BACK).body(0.75, 0, 0.26, 0)
			.stands(8, 15, Footwork.KEEP_AWAY).sees(new Eyes(0.6, 0.6, 0.3, 0.6, 0.3, 2.5), 0.3)
			.fights(30, floor -> list(floor >= 4, List.of(Attacks.snipe(22, 18, 0xFF5A48).weight(2)), Attacks.volley(18, 3, 26, 1, 13, 0xFFC27A).every(120)));

	/** Hides behind the others and keeps them alive. */
	public static final Archetype SUPPORT = new Archetype("support", "Healer", Role.HELP).body(0.7, 0, 0.25, 0)
			.stands(9, 18, Footwork.HIDE).sees(new Eyes(1, 0, 0, 0.5, 0, 0.5), 0.15)
			.fights(34, floor -> list(floor >= 3, List.of(Attacks.mend(22, 0.18F, floor >= 5).weight(5), Attacks.hex(18, 9, null, 0x7BE07A)), Attacks.shelter(20, 100).every(260).weight(2)));

	/** Drops circles where you stand, and slow bolts that weaken you. */
	public static final Archetype CASTER = new Archetype("caster", "Caster", Role.BACK).body(0.75, 0, 0.23, 0)
			.stands(7.5, 13, Footwork.KEEP_AWAY).sees(new Eyes(0.8, 0.4, 0, 0.8, 1, 1.5), 0.15)
			.fights(32, floor -> list(floor >= 4, List.of(Attacks.burst(24, 2.6, 26, 0xB06CFF).weight(2), Attacks.hex(18, 12, Status.WEAK, 0xB06CFF).every(90)),
					Attacks.barrage(3, 16, 2.2, 22, 0xB06CFF).every(200)));

	/** Weak alone. They come from every side at once. */
	public static final Archetype SWARM = new Archetype("swarm", "Skirmisher", Role.FRONT).body(0.4, 0, 0.32, 0)
			.stands(0, 1.6, Footwork.SURROUND).sees(new Eyes(1.6, 0.4, 0.5, 0.4, 0, 0), 0.1)
			.fights(10, floor -> List.of(Attacks.strike(6, 2, 8)));
}
