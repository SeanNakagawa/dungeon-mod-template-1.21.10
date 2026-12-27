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
	LONGBOW("Longbow", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 85, 10, 90, 0),
	SHORTBOW("Shortbow", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 26, 7, 42, 0),
	CROSSBOW("Crossbow", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 95, 13, 60, 0),
	REPEATER("Repeating Crossbow", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 34, 8, 38, 0),
	HANDBOWS("Hand Crossbows", Hold.PAIR, Formulas.Kind.PROJECTILE, 23, 6, 30, 0),
	BALLISTA("Heavy Ballista", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 260, 24, 80, 0),
	PISTOL("Flintlock Pistol", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 44, 9, 34, 0),
	RIFLE("Flintlock Rifle", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 92, 16, 100, 0),
	HANDCANNON("Handcannon", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 70, 16, 30, 0),
	KNIFE("Throwing Knife", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 26, 6, 26, 0),
	TOMAHAWK("Tomahawk", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 40, 9, 22, 0),
	JAVELIN("Throwing Spear", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 62, 13, 34, 0),
	CHAKRAM("Chakram", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 52, 9, 50, 0),
	BELLOWS("Cinder Bellows", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 15, 4, 14, 0),
	MORTAR("Rivet Mortar", Hold.TWO_HANDED, Formulas.Kind.PROJECTILE, 125, 28, 40, 0),

	/** Magic you hold down instead of throwing: it streams for as long as you keep the button pressed. */
	CATALYST("Catalyst", Hold.ONE_HANDED, Formulas.Kind.MAGIC, 15, 4, 15, 0);

	public enum Hold {
		TWO_HANDED("Two-Handed Weapon"),
		ONE_HANDED("One-Handed Weapon"),
		DUAL("One-Handed Weapon"),
		PAIR("Dual Weapon"),
		OFF_HAND("Off-Hand");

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

	/** What left click does with it, for the tooltip. Weapons with their own spell say it in Casts instead. */
	public String primary() {
		return switch (this) {
			case LONGSWORD -> "Wide, heavy cuts from side to side.";
			case SHORTSWORD -> "A five-hit combo. Hits build Momentum, up to 10 stacks, and each one makes you faster. It starts to fade after 3 seconds without a hit.";
			case DAGGER -> "Four quick strikes at a time. They crit more from behind. Two daggers are faster.";
			case AXE -> "Right, left, then a slam into the ground.";
			case HAMMER -> "Slow, wide swings. Each one that hits builds Momentum, up to 4 stages, for faster and harder swings.";
			case SPEAR -> "One precise thrust. It also hits whoever stands right behind your target.";
			case HOOKS -> "A weaving combo that never lets up. Every enemy you hit fills the Hook meter, which pays for your right click.";
			case CHAIN -> "Throws the head out on its chain and pulls it back. It knocks away whoever it meets.";
			case STAFF -> "A slow, strong bolt of magic.";
			case WAND -> "Quick, light bolts.";
			case TOME -> "Read for a moment, then something big comes down where you look.";
			case ORB -> "Floats around you and joins in by itself when you attack, with any weapon or bare hands.";
			case LONGBOW -> "Hold to draw, let go to shoot. Only a full draw does full damage, and it goes through one enemy.";
			case SHORTBOW -> "Quick arrows for as long as you hold the button.";
			case CROSSBOW -> "Hold to crank it, let go to fire. The bolt goes through enemies and part of their armor.";
			case REPEATER -> "Hold to keep firing bolts.";
			case HANDBOWS -> "Fires left and right in turn, very fast.";
			case BALLISTA -> "Hold to crank it, let go to fire one enormous bolt through everyone in line. It kicks.";
			case PISTOL -> "Quick shots that hit the moment you fire. Best up close.";
			case RIFLE -> "One hard shot that hits the moment you fire, however far away.";
			case HANDCANNON -> "A short, wide blast of shot.";
			case KNIFE -> "Throws knives with both hands, one after another. They stay in whatever they hit for 5 seconds.";
			case TOMAHAWK, JAVELIN -> "Throws it, and there's always another one. They stay in whatever they hit for 5 seconds.";
			case CHAKRAM -> "Throws it. It bounces off walls and enemies like light off a mirror. You only have one, so get it back.";
			case BELLOWS -> "Hold to breathe fire in a cone. Everyone in it burns.";
			case MORTAR -> "Lobs a bomb that bounces and goes off a moment later, or right away when it touches someone. Never crits.";
			case CATALYST -> "Hold to keep a stream of magic going.";
		};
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
