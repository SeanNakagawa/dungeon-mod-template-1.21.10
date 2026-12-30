package net.sean.dungeonmod;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Our own sounds. The files are in assets/dungeon-mod/sounds, made by tools/make_sounds.py, and sounds.json says which ones belong to each. */
public final class Sounds {
	/** A dash breaking the air: the normal one, the one at full Velocity, and a small one for dashes in quick succession. */
	public static final SoundEvent CRACK = add("crack"), CRACK_FULL = add("crack_full"), SNAP = add("snap");
	public static final SoundEvent WHOOSH = add("whoosh"), WIND = add("wind"), ROAR = add("roar"), FULL_SPEED = add("full_speed");
	public static final SoundEvent BOOM = add("boom"), SLASH = add("slash"), HUM = add("hum"), INHALE = add("inhale"), CLAP = add("clap"), STRIKE = add("strike"), STORM = add("storm");
	/** The Vanguard's: fists and feet on the ground, stone breaking, energy building up and let go, a hit on raised arms, and one that's turned away. */
	public static final SoundEvent THUD = add("thud"), STONE = add("stone"), CHARGE = add("charge"), RELEASE = add("release"), BRACE = add("brace"), RING = add("ring");

	private Sounds() {
	}

	private static SoundEvent add(String name) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, DungeonMod.id(name), SoundEvent.createVariableRangeEvent(DungeonMod.id(name)));
	}

	public static void register() {
		// Loads the class, which registers them.
	}
}
