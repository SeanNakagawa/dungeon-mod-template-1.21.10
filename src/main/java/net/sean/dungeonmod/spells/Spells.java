package net.sean.dungeonmod.spells;

/** The way in from the rest of the mod. */
public final class Spells {
	private Spells() {
	}

	/** Adds everything one spell shows at that moment. t is seconds since it began, rarity 0 to 3. */
	static void draw(String id, Cuboids g, double t, double rarity, Obj choices, Arr targets, double eyeX, double eyeY, double eyeZ) {
		Obj env = J.obj("amb", Arr.of(1, 1, 1), "sky", Arr.of(1, 1, 1), "lights", new Arr());
		Kit.perform(J.spell(id), g, t, env, rarity, choices, targets, J.obj("eye", Arr.of(eyeX, eyeY, eyeZ), "look", Arr.of(0, 1, 0)));
	}
}
