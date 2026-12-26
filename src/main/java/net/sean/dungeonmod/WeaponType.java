package net.sean.dungeonmod;

import java.util.List;
import java.util.Locale;

/**
 * What kind of weapon something is: how it's held, who it's for, and how fast and far it hits.
 * What left click does with each one is in Arsenal. To add a type, add a line here and a case there.
 */
public enum WeaponType {
	// The first number is a plain one's Attack. swing is ticks between hits, reach is blocks, arc is how wide it hits in degrees.
	LONGSWORD("Longsword", Hold.TWO_HANDED, Formulas.Kind.MELEE, 62, 13, 4.6, 170),
	SHORTSWORD("Shortsword", Hold.DUAL, Formulas.Kind.MELEE, 30, 7, 3.3, 130),
	DAGGER("Dagger", Hold.DUAL, Formulas.Kind.MELEE, 17, 4, 2.7, 90),
	AXE("Axe", Hold.DUAL, Formulas.Kind.MELEE, 35, 8, 3.4, 156),
	HAMMER("Hammer", Hold.TWO_HANDED, Formulas.Kind.MELEE, 95, 21, 4, 175),
	SPEAR("Spear", Hold.TWO_HANDED, Formulas.Kind.MELEE, 58, 10, 5.2, 0),
	HOOKS("Hook Swords", Hold.PAIR, Formulas.Kind.MELEE, 27, 6, 3, 100),
	CHAIN("Flail", Hold.TWO_HANDED, Formulas.Kind.MELEE, 48, 14, 10, 0),

	// Magic. reach is how far it flies.
	STAFF("Staff", Hold.TWO_HANDED, Formulas.Kind.MAGIC, 58, 17, 32, 0),
	WAND("Wand", Hold.ONE_HANDED, Formulas.Kind.MAGIC, 26, 6, 28, 0),
	TOME("Tome", Hold.TWO_HANDED, Formulas.Kind.MAGIC, 120, 30, 20, 0),
	ORB("Orb", Hold.OFF_HAND, Formulas.Kind.MAGIC, 20, 0, 14, 0),

	// Marksman. swing is the reload, except for the longbow, where it's a full draw.
	LONGBOW("Longbow", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 85, 20, 90, 0),
	SHORTBOW("Shortbow", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 26, 7, 42, 0),
	CROSSBOW("Crossbow", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 95, 24, 60, 0),
	REPEATER("Repeating Crossbow", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 34, 8, 38, 0),
	HANDBOWS("Hand Crossbows", Hold.PAIR, Formulas.Kind.PROJECTILE, 23, 6, 30, 0),
	BALLISTA("Heavy Ballista", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 260, 50, 80, 0),
	PISTOL("Flintlock Pistol", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 44, 9, 34, 0),
	RIFLE("Flintlock Rifle", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 92, 16, 100, 0),
	HANDCANNON("Handcannon", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 70, 16, 30, 0),
	KNIFE("Throwing Knife", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 26, 6, 26, 0),
	TOMAHAWK("Tomahawk", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 40, 9, 22, 0),
	JAVELIN("Throwing Spear", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 62, 13, 34, 0),
	CHAKRAM("Chakram", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 52, 9, 50, 0),
	BELLOWS("Cinder Bellows", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 15, 4, 7, 0),
	MORTAR("Rivet Mortar", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 125, 28, 40, 0),

	/** Magic you hold down instead of throwing: it streams for as long as you keep the button pressed. */
	CATALYST("Catalyst", Hold.ONE_HANDED, Formulas.Kind.MAGIC, 15, 4, 15, 0);

	public enum Hold {
		TWO_HANDED("Two-handed. Only an orb counts in your off hand."),
		ONE_HANDED("One-handed. Goes with an orb."),
		DUAL("One-handed. Hold two to strike faster, or pair it with an orb."),
		PAIR("Always a pair, one for each hand. Whatever is in your off hand waits until you put them away."),
		OFF_HAND("Goes in your off hand, beside any weapon.");

		public final String description;

		Hold(String description) {
			this.description = description;
		}
	}

	public final String label;
	public final Hold hold;
	public final Formulas.Kind kind;
	/** What a plain one from the first floor hits for. */
	public final float attack;
	public final int swing;
	public final double reach, arc;

	WeaponType(String label, Hold hold, Formulas.Kind kind, float attack, int swing, double reach, double arc) {
		this.label = label;
		this.hold = hold;
		this.kind = kind;
		this.attack = attack;
		this.swing = swing;
		this.reach = reach;
		this.arc = arc;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	/** Items from before there were types only know their kind. */
	public static WeaponType byId(String id, Formulas.Kind old) {
		for (WeaponType type : values()) {
			if (type.id().equals(id)) {
				return type;
			}
		}
		return old == Formulas.Kind.MAGIC ? STAFF : old == Formulas.Kind.PROJECTILE ? SHORTBOW : AXE;
	}

	/** The classes it's made for. */
	public List<HeroClass> classes() {
		return switch (kind) {
			case MELEE -> List.of(HeroClass.BERSERKER);
			case MAGIC -> List.of(HeroClass.MAGE);
			case PROJECTILE -> List.of(HeroClass.MARKSMAN);
		};
	}

	/** Hold left click to charge it, let go to fire. swing is a full charge. */
	public boolean charges() {
		return this == LONGBOW || this == CROSSBOW || this == BALLISTA;
	}

	public boolean isGun() {
		return this == PISTOL || this == RIFLE || this == HANDCANNON;
	}

	public boolean isThrown() {
		return this == KNIFE || this == TOMAHAWK || this == JAVELIN || this == CHAKRAM;
	}
}
