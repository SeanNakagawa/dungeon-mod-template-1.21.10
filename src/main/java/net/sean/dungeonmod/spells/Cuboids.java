package net.sean.dungeonmod.spells;

import java.util.Arrays;

/** The cuboids of one moment of a spell, and where the next one goes. Turns are right handed and in radians. */
public final class Cuboids {
	public static final int STRIDE = 24;
	/** For each one: its place and turn as three rows of four, size, cover, color, flash, texture offset and glow. */
	public float[] f = new float[STRIDE * 512];
	public Mat[] mats = new Mat[512];
	public int n;
	int d;
	double fade = 1, veil = 1, flash;
	Arr tint;
	private final double[] st = new double[12 * 64];

	public Cuboids() {
		reset();
	}

	public Cuboids reset() {
		n = d = 0;
		fade = 1;
		flash = 0;
		tint = null;
		Arrays.fill(st, 0, 12, 0);
		st[0] = st[5] = st[10] = 1;
		return this;
	}

	Cuboids push() {
		System.arraycopy(st, d * 12, st, d * 12 + 12, 12);
		d++;
		return this;
	}

	Cuboids pop() {
		d--;
		return this;
	}

	Cuboids world() {
		push();
		Arrays.fill(st, d * 12, d * 12 + 12, 0);
		st[d * 12] = st[d * 12 + 5] = st[d * 12 + 10] = 1;
		return this;
	}

	Cuboids t(double x, double y, double z) {
		for (int r = d * 12, e = r + 12; r < e; r += 4) {
			st[r + 3] += st[r] * x + st[r + 1] * y + st[r + 2] * z;
		}
		return this;
	}

	private Cuboids turn(double q, int i, int j) {
		if (q == 0 || Double.isNaN(q)) {
			return this;
		}
		double c = Math.cos(q), s = Math.sin(q);
		for (int r = d * 12, e = r + 12; r < e; r += 4) {
			double a = st[r + i], b = st[r + j];
			st[r + i] = a * c + b * s;
			st[r + j] = b * c - a * s;
		}
		return this;
	}

	Cuboids rx(double q) {
		return turn(q, 1, 2);
	}

	Cuboids ry(double q) {
		return turn(q, 2, 0);
	}

	Cuboids rz(double q) {
		return turn(q, 0, 1);
	}

	Cuboids sc(double s) {
		return sc(s, s, s);
	}

	Cuboids sc(double x, double y) {
		return sc(x, y, x);
	}

	Cuboids sc(double x, double y, double z) {
		for (int r = d * 12, e = r + 12; r < e; r += 4) {
			st[r] *= x;
			st[r + 1] *= y;
			st[r + 2] *= z;
		}
		return this;
	}

	Arr at(double x, double y, double z) {
		int a = d * 12;
		double[] p = new double[3];
		for (int i = 0; i < 3; i++) {
			p[i] = st[a + i * 4] * x + st[a + i * 4 + 1] * y + st[a + i * 4 + 2] * z + st[a + i * 4 + 3];
		}
		return Arr.of(p);
	}

	Cuboids box(Mat m, double x, double y, double z, Look o) {
		double cover = Double.isNaN(o.cover()) ? 1 : o.cover();
		if (m.soft() && veil != 1) {
			cover = Math.min(1, cover * veil);
		}
		if (fade != 1) {
			cover *= fade;
		}
		if (n >= 9000 || cover <= 0.02 || !(x > 0) || !(y > 0) || !(z > 0)) {
			return this;
		}
		if (n == mats.length) {
			mats = Arrays.copyOf(mats, n * 2);
			f = Arrays.copyOf(f, n * 2 * STRIDE);
		}
		int a = d * 12, k = n * STRIDE;
		mats[n++] = m;
		for (int i = 0; i < 12; i++) {
			f[k + i] = (float) st[a + i];
		}
		f[k + 12] = (float) x;
		f[k + 13] = (float) y;
		f[k + 14] = (float) z;
		f[k + 15] = (float) cover;
		double[] color = o.color() != null ? o.color() : tint != null ? tint.n : null;
		for (int i = 0; i < 3; i++) {
			f[k + 16 + i] = color == null ? 1 : (float) color[i];
		}
		f[k + 19] = (float) (o.flash() != 0 && !Double.isNaN(o.flash()) ? o.flash() : flash);
		f[k + 20] = Double.isNaN(o.u()) ? 0 : (float) o.u();
		f[k + 21] = Double.isNaN(o.v()) ? 0 : (float) o.v();
		f[k + 22] = Double.isNaN(o.glow()) ? 0 : (float) o.glow();
		return this;
	}

	Cuboids b(Mat m, double x, double y, double z, double sx, double sy, double sz, Look o) {
		push().t(x, y, z).box(m, sx, sy, sz, o);
		d--;
		return this;
	}
}
