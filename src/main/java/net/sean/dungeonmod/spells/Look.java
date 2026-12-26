package net.sean.dungeonmod.spells;

/** How one cuboid looks. cover: how many of its pixels are there. glow: 1 is full light. color multiplies the texture, and null is the tint of the moment. */
record Look(double cover, double glow, double[] color, double flash, double u, double v) {
	static final Look NONE = new Look(1, 0, null, 0, 0, 0);
}
