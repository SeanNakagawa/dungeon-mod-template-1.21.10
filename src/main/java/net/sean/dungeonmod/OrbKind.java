package net.sean.dungeonmod;

import java.util.Locale;

/** The orbs that float around you while one is in your off hand. What each does is in Orbs. */
public enum OrbKind {
	MENDING("Every few seconds one flies to whoever needs it most and heals them.", "mending_burst", 80, 0x7BE07A),
	WARDING("They knock shots out of the air before they reach you.", "ward_dome", 30, 0x7FD4FF),
	STINGING("They dart out at enemies near you and come back.", "sting_swarm", 24, 0xFF5AC8),
	RINGS("They stay close until you call on them.", "ring_storm", 0, 0xFFB43C);

	public static final int COUNT = 3;

	public final String description, extra;
	/** Ticks between each orb's own little action. */
	public final int every, color;

	OrbKind(String description, String extra, int every, int color) {
		this.description = description;
		this.extra = extra;
		this.every = every;
		this.color = color;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static OrbKind byId(String id) {
		for (OrbKind kind : values()) {
			if (kind.id().equals(id)) {
				return kind;
			}
		}
		return null;
	}
}
