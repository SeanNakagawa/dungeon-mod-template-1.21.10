package net.sean.dungeonmod;

/**
 * A shape on the ground: where a warning is drawn and where the hit lands, so the two always match.
 * Angles are Minecraft yaw in degrees, and sizes are blocks.
 */
public record Area(Shape shape, double x, double z, float yaw, float a, float b) {
	/** CIRCLE: a is the radius. RING: a is the safe inside, b the outer radius. LANE: a wide, b long. CONE: a degrees wide, b long. */
	public enum Shape { CIRCLE, RING, LANE, CONE }

	public static Area circle(double x, double z, double radius) {
		return new Area(Shape.CIRCLE, x, z, 0, (float) radius, 0);
	}

	public static Area ring(double x, double z, double safe, double outer) {
		return new Area(Shape.RING, x, z, 0, (float) safe, (float) outer);
	}

	/** Starts at x, z and runs the way yaw faces. */
	public static Area lane(double x, double z, float yaw, double wide, double length) {
		return new Area(Shape.LANE, x, z, yaw, (float) wide, (float) length);
	}

	public static Area cone(double x, double z, float yaw, double degrees, double length) {
		return new Area(Shape.CONE, x, z, yaw, (float) degrees, (float) length);
	}

	/** padding widens it, for how wide whoever's standing there is. */
	public boolean contains(double px, double pz, double padding) {
		double dx = px - x, dz = pz - z, far = Math.hypot(dx, dz);
		switch (shape) {
			case CIRCLE -> {
				return far <= a + padding;
			}
			case RING -> {
				return far <= b + padding && far >= a - padding;
			}
			default -> {
			}
		}
		double rad = Math.toRadians(yaw), fx = -Math.sin(rad), fz = Math.cos(rad);
		double along = dx * fx + dz * fz, across = dx * fz - dz * fx;
		if (shape == Shape.LANE) {
			return along >= -padding && along <= b + padding && Math.abs(across) <= a / 2 + padding;
		}
		if (far <= padding) {
			return true;
		}
		// Distance past the cone's edge, so padding works the same at any range.
		double off = Math.toDegrees(Math.atan2(Math.abs(across), along)) - a / 2;
		return far <= b + padding && (off <= 0 || off < 90 && far * Math.sin(Math.toRadians(off)) <= padding);
	}
}
