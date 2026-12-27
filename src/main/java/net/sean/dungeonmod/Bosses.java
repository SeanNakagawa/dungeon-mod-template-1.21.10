package net.sean.dungeonmod;

import java.util.List;
import java.util.function.Supplier;

/**
 * Which boss waits on which floor. Floors without their own have the Gate Warden. Each one's fight is a BossFight, its unique
 * drops are in Drops and its milestones in Collections, all by the same id. Bodies, names and moves are stand-ins until the
 * real models are here: a fight only cares about its mechanics.
 */
public final class Bosses {
	/** title is said in the intro. */
	public record Boss(String id, String name, String title, int floor, int color, Supplier<BossFight> fight) {
	}

	public static final List<Boss> ALL = List.of(
			new Boss("gate_warden", "The Gate Warden", "Keeper of this floor", 3, 0xB06CFF, BossFights.Warden::new),
			new Boss("hollow_stag", "The Hollow Stag", "Everyone who was buried here", 1, 0x9BC26B, BeastFights.Stag::new),
			new Boss("reliquary", "The Graven Reliquary", "It was only ever a tomb", 5, 0xB8AE90, BeastFights.Reliquary::new),
			new Boss("aurelia", "Aurelia, the Eternal Bloom", "She has been young for a very long time", 9, 0x9A6BEA, BeastFights.Aurelia::new),
			new Boss("unburied", "The Unburied", "They never took the sword out of his hands", 2, 0xC8D0D8, BossFights.Unburied::new),
			new Boss("old_root", "Old Root", "It was here before the stairs", 4, 0x7BE07A, BossFights.OldRoot::new),
			new Boss("widow", "The Chained Widow", "She asked for the chains", 6, 0x9FE8E0, BossFights.Widow::new),
			new Boss("twins", "The Brothers Hollow", "Bury one, and the other digs", 8, 0xFFB43C, BossFights.Twins::new),
			new Boss("magister", "The Pale Magister", "He wanted the quiet", 10, 0x9B7BFF, BossFights.Magister::new));

	private Bosses() {
	}

	public static Boss byId(String id) {
		return ALL.stream().filter(boss -> boss.id.equals(id)).findFirst().orElse(ALL.getFirst());
	}

	public static Boss forFloor(int floor) {
		return ALL.stream().filter(boss -> boss.floor == floor).findFirst().orElse(ALL.getFirst());
	}
}
