package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Kit {
	static final double PI = Math.PI;
	static final double TAU = PI * 2.0;
	static final double DT = Math.PI / 180.0;
	static final Arr FLOOR = Arr.all("flagA", "flagA", "flagA", "flagC", "flagA", "flagB", "flagA", "flagD");
	static final Obj _p_ = J.obj("x", (Object) (0.0), "y", (Object) (0.0), "z", (Object) (0.0), "a", (Object) (0.0), "rest", (Object) (0.0));
	static final Arr DUST = Arr.of(0.72, 0.66, 0.58);
	static final Arr SOOT = Arr.of(0.3, 0.27, 0.28);
	static final Arr POWDER = Arr.of(0.95, 0.95, 0.95);
	static final Arr ABIL = new Arr();
	static final Arr AIM = Arr.of(0.0, -2.0);
	static final Obj RAMP = J.obj("fire", Arr.all(Arr.of(1.0, 0.95, 0.66), Arr.of(1.0, 0.78, 0.28), Arr.of(0.98, 0.5, 0.14), Arr.of(0.8, 0.24, 0.1), Arr.of(0.42, 0.14, 0.12)), "bluefire", Arr.all(Arr.of(0.95, 1.0, 1.0), Arr.of(0.56, 0.9, 1.0), Arr.of(0.25, 0.62, 1.0), Arr.of(0.16, 0.32, 0.84), Arr.of(0.14, 0.14, 0.44)), "water", Arr.all(Arr.of(0.92, 1.0, 1.0), Arr.of(0.55, 0.88, 0.95), Arr.of(0.28, 0.66, 0.84), Arr.of(0.14, 0.42, 0.66), Arr.of(0.08, 0.24, 0.46)), "frost", Arr.all(Arr.of(1.0, 1.0, 1.0), Arr.of(0.84, 0.95, 1.0), Arr.of(0.64, 0.84, 0.97), Arr.of(0.46, 0.68, 0.88), Arr.of(0.32, 0.5, 0.74)), "nature", Arr.all(Arr.of(1.0, 0.96, 0.7), Arr.of(0.74, 0.88, 0.32), Arr.of(0.42, 0.7, 0.26), Arr.of(0.22, 0.5, 0.22), Arr.of(0.14, 0.3, 0.18)), "storm", Arr.all(Arr.of(1.0, 1.0, 0.9), Arr.of(1.0, 0.9, 0.45), Arr.of(0.5, 0.85, 0.8), Arr.of(0.26, 0.58, 0.62), Arr.of(0.2, 0.32, 0.46)), "dark", Arr.all(Arr.of(0.96, 0.9, 1.0), Arr.of(0.78, 0.5, 0.88), Arr.of(0.5, 0.25, 0.66), Arr.of(0.3, 0.15, 0.44), Arr.of(0.16, 0.1, 0.24)), "steel", Arr.all(Arr.of(1.0, 0.95, 0.9), Arr.of(1.0, 0.66, 0.54), Arr.of(0.88, 0.28, 0.22), Arr.of(0.56, 0.12, 0.13), Arr.of(0.3, 0.08, 0.1)), "wind", Arr.all(Arr.of(1.0, 1.0, 1.0), Arr.of(0.92, 0.98, 1.0), Arr.of(0.74, 0.88, 0.95), Arr.of(0.54, 0.7, 0.82), Arr.of(0.4, 0.52, 0.66)), "gold", Arr.all(Arr.of(1.0, 1.0, 0.82), Arr.of(1.0, 0.9, 0.45), Arr.of(0.94, 0.7, 0.22), Arr.of(0.7, 0.45, 0.14), Arr.of(0.4, 0.25, 0.12)), "rose", Arr.all(Arr.of(1.0, 0.97, 0.95), Arr.of(1.0, 0.8, 0.84), Arr.of(0.96, 0.54, 0.66), Arr.of(0.76, 0.28, 0.46), Arr.of(0.42, 0.14, 0.3)), "poison", Arr.all(Arr.of(0.98, 1.0, 0.72), Arr.of(0.82, 0.96, 0.28), Arr.of(0.55, 0.82, 0.16), Arr.of(0.3, 0.56, 0.2), Arr.of(0.2, 0.28, 0.24)), "ash", Arr.all(Arr.of(1.0, 0.98, 0.94), Arr.of(0.84, 0.82, 0.8), Arr.of(0.62, 0.6, 0.6), Arr.of(0.42, 0.4, 0.42), Arr.of(0.26, 0.25, 0.28)), "peacock", Arr.all(Arr.of(1.0, 0.94, 0.6), Arr.of(0.3, 0.92, 0.74), Arr.of(0.1, 0.62, 0.72), Arr.of(0.12, 0.34, 0.64), Arr.of(0.12, 0.16, 0.38)), "bramble", Arr.all(Arr.of(0.98, 0.72, 0.6), Arr.of(0.8, 0.4, 0.32), Arr.of(0.55, 0.26, 0.2), Arr.of(0.36, 0.18, 0.14), Arr.of(0.2, 0.11, 0.1)), "arcane", Arr.all(Arr.of(0.95, 0.98, 1.0), Arr.of(0.66, 0.82, 1.0), Arr.of(0.36, 0.5, 1.0), Arr.of(0.26, 0.26, 0.82), Arr.of(0.16, 0.13, 0.46)), "gravity", Arr.all(Arr.of(1.0, 0.95, 0.78), Arr.of(1.0, 0.7, 0.36), Arr.of(0.74, 0.4, 0.46), Arr.of(0.4, 0.25, 0.5), Arr.of(0.16, 0.12, 0.27)), "time", Arr.all(Arr.of(1.0, 0.99, 0.9), Arr.of(0.97, 0.87, 0.6), Arr.of(0.82, 0.65, 0.36), Arr.of(0.55, 0.41, 0.24), Arr.of(0.29, 0.21, 0.16)), "cosmic", Arr.all(Arr.of(1.0, 1.0, 0.93), Arr.of(1.0, 0.74, 0.87), Arr.of(0.8, 0.38, 0.88), Arr.of(0.36, 0.26, 0.76), Arr.of(0.13, 0.11, 0.37)), "void", Arr.all(Arr.of(0.92, 1.0, 0.96), Arr.of(0.42, 1.0, 0.77), Arr.of(0.1, 0.56, 0.5), Arr.of(0.07, 0.2, 0.24), Arr.of(0.03, 0.05, 0.09)), "blood", Arr.all(Arr.of(1.0, 0.84, 0.78), Arr.of(1.0, 0.34, 0.3), Arr.of(0.8, 0.07, 0.14), Arr.of(0.48, 0.03, 0.1), Arr.of(0.21, 0.02, 0.07)), "aurora", Arr.all(Arr.of(0.94, 1.0, 0.95), Arr.of(0.5, 1.0, 0.72), Arr.of(0.2, 0.78, 0.72), Arr.of(0.42, 0.36, 0.86), Arr.of(0.22, 0.15, 0.5)), "autumn", Arr.all(Arr.of(1.0, 0.92, 0.56), Arr.of(1.0, 0.68, 0.2), Arr.of(0.9, 0.38, 0.13), Arr.of(0.62, 0.2, 0.13), Arr.of(0.33, 0.13, 0.12)));
	static final Arr INK = Arr.of(0.02, 0.02, 0.045);
	static final Arr RUNE = Arr.all("#..##.#.###.#..", ".#..#..#.#.##.#", ".#.#.##.#.#.#.#", ".#.#.#....#.#.#", "#.#.#....#.#.#.", ".#....###....#.", "#..#.###.#..#..", ".#.#.#.#..#.###", "#.....#.#...#.#", ".#..#.###.#..#.", "..#.#.#....#.#.", "###....#..#.#.#");
	static final Obj SHELL = new Obj();
	static final Obj SCHOOL = J.obj("fire", J.obj("name", "Fire", "group", "main", "ramp", "fire"), "water", J.obj("name", "Water", "long", "Water and ice", "group", "main", "ramp", "water"), "nature", J.obj("name", "Nature", "group", "main", "ramp", "nature"), "dark", J.obj("name", "Dark", "group", "main", "ramp", "dark"), "arcane", J.obj("name", "Arcane", "group", "main", "ramp", "arcane"), "storm", J.obj("name", "Storm", "group", "main", "ramp", "storm"), "gravity", J.obj("name", "Gravity", "group", "special", "ramp", "gravity"), "time", J.obj("name", "Time", "group", "special", "ramp", "time"), "cosmic", J.obj("name", "Cosmic", "group", "special", "ramp", "cosmic"), "void", J.obj("name", "Void", "group", "special", "ramp", "void"), "blood", J.obj("name", "Blood", "group", "special", "ramp", "blood"));
	static final Arr NIGHT = Arr.of(0.05, 0.04, 0.16);
	static final Arr HEART = ((Arr) (J.call((Fn) a49 -> {
		Arr okh = new Arr();
		double nki = 6.0;
		Fn innkn = (Fn) a46 -> {
			double xkj = J.dbl(a46, 0);
			double ykk = J.dbl(a46, 1);
			double zkl = J.dbl(a46, 2);
			double akm = xkj * xkj + ((2.2 * zkl) * zkl) + (ykk * ykk) - 1.0;
			return (Object) ((akm * akm) * akm - ((((xkj * xkj) * ykk) * ykk) * ykk) - (((((0.1 * zkl) * zkl) * ykk) * ykk) * ykk) <= 0.0);
		};
		double sko = 1.28 / nki;
		{
			double xkp = -nki;
			for (; xkp <= nki; xkp++) {
				double xkp_ = xkp;
				{
					double ykq = -nki;
					for (; ykq <= nki; ykq++) {
						double ykq_ = ykq;
						{
							double zkr = -nki;
							for (; zkr <= nki; zkr++) {
								double zkr_ = zkr;
								if (!(J.bool(J.call(innkn, (Object) (xkp_ * sko), (Object) (ykq_ * sko), (Object) (zkr_ * sko))))) {
									continue;
								}
								if (Arr.all(Arr.of(1.0, 0.0, 0.0), Arr.of(-1.0, 0.0, 0.0), Arr.of(0.0, 1.0, 0.0), Arr.of(0.0, -1.0, 0.0), Arr.of(0.0, 0.0, 1.0), Arr.of(0.0, 0.0, -1.0)).some((Fn) a48 -> {
			Arr q47 = (Arr) (J.arg(a48, 0));
			double aks = q47.n(0);
			double bkt = q47.n(1);
			double cku = q47.n(2);
			return (Object) (!(J.bool(J.call(innkn, (Object) ((xkp_ + aks) * sko), (Object) ((ykq_ + bkt) * sko), (Object) ((zkr_ + cku) * sko)))));
		})) {
									okh.push(Arr.of(xkp_, ykq_, zkr_));
								}
							}
						}
					}
				}
			}
		}
		return okh;
	})));

	private Kit() {
	}

	static double c01(double x0) {
		return (x0 < 0.0 ? 0.0 : (x0 > 1.0 ? 1.0 : x0));
	}

	static double seg(double t1, double a2, double b3) {
		return c01((t1 - a2) / (b3 - a2));
	}

	static double lerp(double a4, double b5, double u6) {
		return a4 + ((b5 - a4) * u6);
	}

	static double rr(double n9, double a7, double b8) {
		return a7 + ((b8 - a7) * J.rnd(n9));
	}

	static double snap(double va, double p1) {
		double kb = Double.isNaN(p1) ? 16.0 : p1;
		return Math.floor(va * kb + .5) / kb;
	}

	static Mat floorMat(double xc, double zd) {
		double re = J.hypot(xc + 0.5, zd + 0.5);
		return ((re > 17.2 && re < 18.8) ? Mat.of("ringBrick") : Mat.of(((String) (FLOOR.at(Math.floor(J.rnd(xc * 31.0 + (zd * 17.3)) * 8.0))))));
	}

	static Arr floorTint(double xf, double zg) {
		double kh = 0.9 + (0.1 * J.rnd(xf * 7.1 + (zg * 3.7)));
		return Arr.of(kh, kh, kh);
	}

	static Obj toss(double xi, double yj, double zk, double vxl, double vym, double vzn, double to, double p7, double p8) {
		double rp = Double.isNaN(p7) ? 0.15 : p7;
		double Gq = Double.isNaN(p8) ? 25.0 : p8;
		double Tr = (vym + Math.sqrt(Math.max(0.0, vym * vym + ((2.0 * Gq) * (yj - rp))))) / Gq;
		if (to < Tr) {
			J.set(_p_, "x", (Object) (xi + (vxl * to)));
			J.set(_p_, "y", (Object) (yj + (vym * to) - (((Gq * to) * to) / 2.0)));
			J.set(_p_, "z", (Object) (zk + (vzn * to)));
			J.set(_p_, "a", (Object) to);
			J.set(_p_, "rest", (Object) (0.0));
			return _p_;
		}
		double vis = Math.max(0.0, Gq * Tr - vym) * 0.32;
		double T2t = (2.0 * vis) / Gq;
		double uu = Math.min(to - Tr, T2t);
		double fv = Tr + (uu * 0.4);
		J.set(_p_, "x", (Object) (xi + (vxl * fv)));
		J.set(_p_, "z", (Object) (zk + (vzn * fv)));
		J.set(_p_, "y", (Object) (rp + (vis * uu) - (((Gq * uu) * uu) / 2.0)));
		J.set(_p_, "a", (Object) (Tr + (uu * 0.6)));
		J.set(_p_, "rest", (Object) (Math.max(0.0, to - Tr - T2t)));
		return _p_;
	}

	static void chunk(Cuboids gw, Mat mx, double sxy, double syz, double sz10, double x11, double y12, double z13, double vx14, double vy15, double vz16, double dt17, double seed18, double p13, Obj o1a) {
		double life19 = Double.isNaN(p13) ? 1.6 : p13;
		if (dt17 < 0.0) {
			return;
		}
		double c1b = 1.0 - seg(dt17, life19, life19 + 0.55);
		if (c1b <= 0.0) {
			return;
		}
		double lo1c = Math.min(Math.min(sxy, syz), sz10) / 2.0;
		Obj p1d = toss(x11, y12, z13, vx14, vy15, vz16, dt17, lo1c + 0.02, Double.NaN);
		double ax1e = p1d.n("a") * rr(seed18, -9.0, 9.0);
		double az1f = p1d.n("a") * rr(seed18 + 1.0, -9.0, 9.0);
		double ay1g = p1d.n("a") * rr(seed18 + 2.0, -6.0, 6.0) + (J.rnd(seed18 + 3.0) * 6.0);
		double k1h = seg(p1d.n("rest"), 0.0, 0.1);
		if ((k1h > 0.0 || (p1d.n("a") > 0.0 && p1d.n("y") < lo1c + 0.1))) {
			ax1e = lerp(ax1e, Math.floor(ax1e / PI + .5) * PI, k1h);
			az1f = lerp(az1f, Math.floor(az1f / PI + .5) * PI, k1h);
		}
		gw.push().t(p1d.n("x"), p1d.n("y") - (((1.0 - c1b) * lo1c) * 1.5), p1d.n("z")).ry(ay1g).rx(ax1e).rz(az1f).box(mx, sxy, syz, sz10, J.look((c1b < 1.0 ? J.merge(o1a, J.obj("c", (Object) c1b)) : o1a)));
		gw.d--;
	}

	static void puff(Cuboids g1i, double x1j, double y1k, double z1l, double s1m, double dt1n, double life1o, Arr p7) {
		Arr k1p = p7 == null ? DUST : p7;
		if ((dt1n < 0.0 || dt1n > life1o)) {
			return;
		}
		double u1q = dt1n / life1o;
		double q1r = snap((s1m * (0.45 + (0.55 * J.out(seg(u1q, 0.0, 0.35))))) * (1.0 - (0.35 * seg(u1q, 0.6, 1.0))), 8.0);
		double sd1s = J.rnd(s1m * 91.7 + (life1o * 13.3)) * TAU;
		Obj o1t = J.obj("c", (Object) (snap(0.9 * (1.0 - seg(u1q, 0.18, 1.0)), 8.0)), "k", k1p, "g", (Object) (0.3));
		g1i.push().t(x1j, y1k, z1l).ry(sd1s).box(Mat.of("puff"), q1r, q1r * 0.86, q1r, J.look(o1t)).t(q1r * 0.42, q1r * 0.3, q1r * 0.22).ry(0.7).box(Mat.of("puff"), q1r * 0.66, q1r * 0.6, q1r * 0.66, J.look(o1t));
		g1i.d--;
	}

	static void shadow(Cuboids g1u, double x1v, double z1w, double r1x, double a1y, double p5) {
		double y1z = Double.isNaN(p5) ? 0.015 : p5;
		double s20 = 0.5;
		{
			double i21 = -Math.ceil(r1x / s20);
			for (; i21 < r1x / s20; i21++) {
				{
					double j22 = -Math.ceil(r1x / s20);
					for (; j22 < r1x / s20; j22++) {
						double d23 = J.hypot((i21 + 0.5) * s20, (j22 + 0.5) * s20) / r1x;
						double c24 = snap((a1y * (1.0 - (d23 * d23))) * 0.8, 4.0);
						if ((d23 < 1.0 && c24 > 0.0)) {
							g1u.b(Mat.of("black"), snap(x1v, 2.0) + ((i21 + 0.5) * s20), y1z, snap(z1w, 2.0) + ((j22 + 0.5) * s20), s20, 0.01, s20, J.look(null, c24, 0.0));
						}
					}
				}
			}
		}
	}

	static void stain(Cuboids g25, Mat m26, double x27, double z28, double r29, double a2a, double seed2b, Obj p7, double p8) {
		Obj o2c = p7 == null ? J.EMPTY : p7;
		double y2d = Double.isNaN(p8) ? 0.02 : p8;
		double s2e = 0.5;
		double n2f = Math.ceil(r29 / s2e);
		{
			double i2g = -n2f;
			for (; i2g < n2f; i2g++) {
				{
					double j2h = -n2f;
					for (; j2h < n2f; j2h++) {
						double d2i = (J.hypot(i2g + 0.5, j2h + 0.5) * s2e) / r29 + (J.rnd(seed2b + (i2g * 9.1) + (j2h * 5.3)) * 0.35);
						if (d2i < 1.0) {
							g25.b(m26, x27 + ((i2g + 0.5) * s2e), y2d, z28 + ((j2h + 0.5) * s2e), s2e, 0.01, s2e, J.look(J.merge(o2c, J.obj("c", (Object) (a2a * Math.min(1.0, (1.0 - d2i) * 2.2))))));
						}
					}
				}
			}
		}
	}

	static Arr cracks(double seed2j, double x02k, double z02l, double arms2m, double len2n, double p5, double p6, double p7) {
		double w02o = Double.isNaN(p5) ? 3.0 : p5;
		double a02p = Double.isNaN(p6) ? 0.0 : p6;
		double spread2q = Double.isNaN(p7) ? TAU : p7;
		Arr out2r = new Arr();
		double[] q2s = {seed2j * 13.7};
		Fn[] walk2t = {null};
		walk2t[0] = (Fn) a0 -> {
			double x2u = J.dbl(a0, 0);
			double z2v = J.dbl(a0, 1);
			double a2w = J.dbl(a0, 2);
			double d2x = J.dbl(a0, 3);
			double L2y = J.dbl(a0, 4);
			double w2z = J.dbl(a0, 5);
			double c30 = Math.cos(a2w);
			double s31 = Math.sin(a2w);
			while (d2x < L2y) {
				double st32 = (4.0 + Math.floor(J.rnd(q2s[0]++) * 6.0)) / 16.0;
				boolean h33 = J.rnd(q2s[0]++) * (Math.abs(c30) + Math.abs(s31)) < Math.abs(c30);
				double nx34 = (h33 ? x2u + (Math.signum(c30) * st32) : x2u);
				double nz35 = (h33 ? z2v : z2v + (Math.signum(s31) * st32));
				double W36 = Math.max(1.0, Math.floor(w2z * (1.0 - (d2x / L2y)) + 0.4 + .5)) / 16.0;
				out2r.push(J.obj("x", (Object) ((x2u + nx34) / 2.0), "z", (Object) ((z2v + nz35) / 2.0), "sx", (Object) ((h33 ? st32 + W36 : W36)), "sz", (Object) ((h33 ? W36 : st32 + W36)), "d", (Object) d2x));
				x2u = nx34;
				z2v = nz35;
				d2x += st32 * 0.8;
				if ((J.rnd(q2s[0]++) < 0.1 && w2z > 1.5)) {
					J.call(walk2t[0], (Object) x2u, (Object) z2v, (Object) (a2w + (J.rnd(q2s[0]++) < 0.5 ? 0.7 : -0.7)), (Object) d2x, (Object) (d2x + ((L2y - d2x) * 0.5)), (Object) (w2z - 1.0));
				}
			}
			return null;
		};
		{
			double i37 = 0.0;
			for (; i37 < arms2m; i37++) {
				J.call(walk2t[0], (Object) x02k, (Object) z02l, (Object) (a02p + (((i37 + ((J.rnd(q2s[0]++) - 0.5) * 0.7)) / arms2m) * spread2q)), (Object) (0.0), (Object) (len2n * rr(q2s[0]++, 0.7, 1.1)), (Object) w02o);
			}
		}
		return out2r;
	}

	static void drawCracks(Cuboids g38, Object set39, Object reach3a, Object o3b, Object p4, Object p5) {
		Object m3c = p4 == null ? Mat.of("black") : p4;
		Object y3d = p5 == null ? (Object) (0.035) : p5;
		Arr q1 = ((Arr) (set39));
		for (int i2 = 0; i2 < q1.size(); i2++) {
			Object s3e = q1.at(i2);
			if (J.num(J.get(s3e, "d")) < J.num(reach3a)) {
				g38.b(((Mat) (m3c)), J.num(J.get(s3e, "x")), J.num(y3d), J.num(J.get(s3e, "z")), J.num(J.get(s3e, "sx")), 0.012, J.num(J.get(s3e, "sz")), J.look(o3b));
			}
		}
	}

	static void popTile(Cuboids g3f, double x3g, double z3h, double h3i, double p4, double p5) {
		double tx3j = Double.isNaN(p4) ? 0.0 : p4;
		double tz3k = Double.isNaN(p5) ? 0.0 : p5;
		if (((h3i < 0.02 && !(J.t(tx3j))) && !(J.t(tz3k)))) {
			return;
		}
		g3f.b(Mat.of("dirt"), x3g + 0.5, 0.012, z3h + 0.5, 0.98, 0.01, 0.98, J.look(Arr.of(0.42, 0.4, 0.42), 1.0, 0.0));
		g3f.push().t(x3g + 0.5, h3i - 0.24 + (0.5 * Math.sin(Math.min(0.9, Math.abs(tx3j) + Math.abs(tz3k)))), z3h + 0.5).rx(tx3j).rz(tz3k).box(floorMat(x3g, z3h), 1.0, 0.5, 1.0, J.look(floorTint(x3g, z3h), 1.0, 0.0));
		g3f.d--;
	}

	static void link(Cuboids g3l, Object m3m, Object L3n, Object W3o, Object T3p, Object o3q) {
		g3l.b(((Mat) (m3m)), J.num(W3o) / 2.0, 0.0, 0.0, J.num(T3p), J.num(L3n), J.num(T3p), J.look(o3q)).b(((Mat) (m3m)), (-J.num(W3o)) / 2.0, 0.0, 0.0, J.num(T3p), J.num(L3n), J.num(T3p), J.look(o3q)).b(((Mat) (m3m)), 0.0, J.num(L3n) / 2.0 - (J.num(T3p) / 2.0), 0.0, J.num(W3o), J.num(T3p), J.num(T3p), J.look(o3q)).b(((Mat) (m3m)), 0.0, (-J.num(L3n)) / 2.0 + (J.num(T3p) / 2.0), 0.0, J.num(W3o), J.num(T3p), J.num(T3p), J.look(o3q));
	}

	static void chain(Cuboids g3r, Object A3s, Object B3t, Object sag3u, Object p4, Object o3w, Object p6) {
		Object size3v = p4 == null ? (Object) (0.6) : p4;
		Object m3x = p6 == null ? Mat.of("iron") : p6;
		double D3y = J.hypot(J.num(J.idx(B3t, (Object) (0.0))) - J.num(J.idx(A3s, (Object) (0.0))), J.num(J.idx(B3t, (Object) (1.0))) - J.num(J.idx(A3s, (Object) (1.0))), J.num(J.idx(B3t, (Object) (2.0))) - J.num(J.idx(A3s, (Object) (2.0))));
		double n3z = Math.max(2.0, Math.floor((D3y + (J.num(sag3u) * 0.8)) / (J.num(size3v) * 0.74) + .5));
		Object p40 = A3s;
		{
			double i41 = 1.0;
			for (; i41 <= n3z; i41++) {
				double u42 = i41 / n3z;
				Arr q43 = Arr.of(lerp(J.num(J.idx(A3s, (Object) (0.0))), J.num(J.idx(B3t, (Object) (0.0))), u42), lerp(J.num(J.idx(A3s, (Object) (1.0))), J.num(J.idx(B3t, (Object) (1.0))), u42) - (((J.num(sag3u) * 4.0) * u42) * (1.0 - u42)), lerp(J.num(J.idx(A3s, (Object) (2.0))), J.num(J.idx(B3t, (Object) (2.0))), u42));
				double dx44 = J.num(q43.at(0.0)) - J.num(J.idx(p40, (Object) (0.0)));
				double dy45 = J.num(q43.at(1.0)) - J.num(J.idx(p40, (Object) (1.0)));
				double dz46 = J.num(q43.at(2.0)) - J.num(J.idx(p40, (Object) (2.0)));
				double h47 = J.hypot(dx44, dz46);
				g3r.push().t((J.num(J.idx(p40, (Object) (0.0))) + J.num(q43.at(0.0))) / 2.0, (J.num(J.idx(p40, (Object) (1.0))) + J.num(q43.at(1.0))) / 2.0, (J.num(J.idx(p40, (Object) (2.0))) + J.num(q43.at(2.0))) / 2.0).ry(Math.atan2(dx44, dz46)).rx(Math.atan2(h47, dy45)).ry(((i41 % 2.0) * PI) / 2.0);
				link(g3r, m3x, size3v, (Object) (J.num(size3v) * 0.55), (Object) (J.num(size3v) * 0.17), o3w);
				g3r.d--;
				p40 = q43;
			}
		}
	}

	static void flame(Cuboids g48, Object x49, Object y4a, Object z4b, Object s4c, Object t4d, Object seed4e, Object p7) {
		Object c4f = p7 == null ? (Object) (1.0) : p7;
		Object f4g = Mat.many("flame").at(Math.floor(J.num(t4d) * 10.0 + (J.num(seed4e) * 4.0)) % 4.0);
		double n4h = Math.max(1.0, Math.floor(J.num(s4c) + .5));
		g48.push().t(J.num(x49), J.num(y4a) + (J.num(s4c) / 2.0), J.num(z4b)).ry(PI / 4.0);
		{
			double i4i = 0.0;
			for (; i4i < 2.0; i4i++) {
				g48.box(((Mat) (f4g)), n4h, 1.0, 0.01, J.look(null, J.num(c4f), 1.0));
				g48.ry(PI / 2.0);
			}
		}
		g48.d--;
	}

	static void feather(Cuboids g4j, Object x4k, Object y4l, Object z4m, Object s4n, Object ry4o, Object rx4p, Object rz4q, Object p8, Object p9) {
		Object c4r = p8 == null ? (Object) (1.0) : p8;
		Object m4s = p9 == null ? Mat.of("feather") : p9;
		g4j.push().t(J.num(x4k), J.num(y4l), J.num(z4m)).ry(J.num(ry4o)).rx(J.num(rx4p)).rz(J.num(rz4q)).box(((Mat) (m4s)), J.num(s4n), 0.05, J.num(s4n) * 0.3, J.look(null, J.num(c4r), 0.0)).b(((Mat) (m4s)), J.num(s4n) * 0.08, 0.0, 0.0, J.num(s4n) * 0.66, 0.05, J.num(s4n) * 0.5, J.look(null, J.num(c4r), 0.0)).b(Mat.of("sack"), (-J.num(s4n)) * 0.6, 0.0, 0.0, J.num(s4n) * 0.3, 0.06, 0.06, J.look(null, J.num(c4r), 0.0));
		g4j.d--;
	}

	static Arr pal(String n4t) {
		return (J.t(J.idx(RAMP, J.COLOR)) ? ((Arr) (J.idx(RAMP, J.COLOR))) : ((Arr) (J.idx(RAMP, n4t))));
	}

	static double nn(double n4u) {
		return Math.max(1.0, Math.floor(n4u * J.AMOUNT + .5));
	}

	static double sm(double t4v, double a4w, double b4x, double c4y, double d4z) {
		return seg(t4v, a4w, b4x) * (1.0 - seg(t4v, c4y, d4z));
	}

	static double pick(double k50, Arr a51) {
		return a51.n(Math.min(k50, a51.size() - 1.0));
	}

	static Arr hue(Arr R52, double u53) {
		return ((Arr) (R52.at(Math.max(0.0, Math.min(4.0, Math.floor(u53 * 5.0))))));
	}

	static void mote(Cuboids g54, double x55, double y56, double z57, double s58, Arr k59, double p6, Mat p7) {
		double c5a = Double.isNaN(p6) ? 1.0 : p6;
		Mat m5b = p7 == null ? Mat.of("mote") : p7;
		double q5c = snap(s58 * J.CHUNK, Double.NaN);
		if (q5c > 0.0) {
			g54.b(m5b, x55, y56, z57, q5c, q5c, q5c, J.look(k59, c5a, 0.92));
		}
	}

	static Cuboids slab(Cuboids g5d, double x5e, double y5f, double z5g, double a5h, double h5i, double d5j, Arr R5k, double u5l, double p9, double p10) {
		double c5m = Double.isNaN(p9) ? 1.0 : p9;
		double gl5n = Double.isNaN(p10) ? 0.9 : p10;
		return g5d.b(Mat.of("mote"), x5e, y5f, z5g, a5h, h5i, d5j, J.look(hue(R5k, u5l), snap(c5m, 8.0), gl5n));
	}

	static void comet(Cuboids g5o, Fn path5p, double t5q, double n5r, double step5s, double s5t, Arr R5u, Obj p7) {
		Obj o5v = p7 == null ? J.EMPTY : p7;
		n5r = Math.max(2.0, Math.floor(n5r * J.TRAIL + .5));
		{
			double i5w = n5r - 1.0;
			for (; i5w >= 0.0; i5w--) {
				double tt5x = t5q - (i5w * step5s);
				if ((tt5x < ((J.t(o5v.n("from")) ? o5v.n("from") : 0.0)) || tt5x > ((Double.isNaN(o5v.n("to")) ? 99.0 : o5v.n("to"))))) {
					continue;
				}
				double f5y = J.rnd(i5w * 3.3 + 1.7);
				double A5z = J.AMOUNT;
				if (((i5w > 1.0 && A5z < 1.0) && f5y > A5z)) {
					continue;
				}
				double u60 = i5w / n5r;
				Arr p61 = ((Arr) (J.call(path5p, (Object) tt5x)));
				double copies62 = (A5z - 1.0 > f5y ? 2.0 : 1.0);
				{
					double q63 = 0.0;
					for (; q63 < copies62; q63++) {
						double j64 = u60 * (Double.isNaN(o5v.n("fray")) ? 0.22 : o5v.n("fray")) + ((q63 * s5t) * 0.8);
						double n165 = i5w * 7.3 + (Math.floor(t5q * 14.0) * 3.1) + (q63 * 41.0);
						mote(g5o, p61.n(0.0) + (((J.rnd(n165) - 0.5) * j64) * 2.0), p61.n(1.0) + ((J.rnd(n165 + 1.0) - 0.5) * j64) + (u60 * (J.t(o5v.n("rise")) ? o5v.n("rise") : 0.0)), p61.n(2.0) + (((J.rnd(n165 + 2.0) - 0.5) * j64) * 2.0), ((s5t * (1.0 - (u60 * 0.78))) * rr(n165, 0.82, 1.12)) * (J.t(q63) ? 0.6 : 1.0), hue(R5u, Math.pow(u60, 0.72)), (u60 < 0.25 ? 1.0 : snap(1.1 - u60, 8.0)), (Mat) null);
					}
				}
				if ((J.t(o5v.n("lick")) && i5w > 0.0)) {
					double v66 = (t5q * 3.4 + J.rnd(i5w * 5.7)) % 1.0;
					mote(g5o, p61.n(0.0) + ((J.rnd(i5w * 3.1) - 0.5) * s5t), p61.n(1.0) + (s5t * 0.3) + ((v66 * o5v.n("lick")) * (1.0 - (u60 * 0.5))), p61.n(2.0) + ((J.rnd(i5w * 4.3) - 0.5) * s5t), ((s5t * 0.62) * (1.0 - v66)) * (1.0 - (u60 * 0.5)), hue(R5u, 0.22 + (v66 * 0.7)), (v66 > 0.55 ? 0.6 : 1.0), (Mat) null);
				}
			}
		}
	}

	static void burst(Cuboids g67, double x68, double y69, double z6a, double dt6b, double life6c, double n6d, double r6e, double s6f, Arr R6g, double p10, double p11) {
		double seed6h = Double.isNaN(p10) ? 0.0 : p10;
		double lift6i = Double.isNaN(p11) ? 0.4 : p11;
		if ((dt6b < 0.0 || dt6b > life6c)) {
			return;
		}
		double u6j = dt6b / life6c;
		double e6k = J.out(u6j);
		n6d = nn(n6d);
		r6e *= J.SZ;
		if (dt6b < 0.07) {
			Arr q3 = Arr.all(Arr.of(1.0, 0.12), Arr.of(0.12, 1.0));
			for (int i4 = 0; i4 < q3.size(); i4++) {
				Arr q5 = (Arr) (q3.at(i4));
				double a6l = q5.n(0);
				double b6m = q5.n(1);
				g67.b(Mat.of("mote"), x68, y69, z6a, snap((a6l * r6e) * 1.1, Double.NaN), snap((b6m * r6e) * 1.1, Double.NaN), 0.1, J.look(((Arr) (R6g.at(0.0))), 1.0, 1.0)).b(Mat.of("mote"), x68, y69, z6a, 0.1, snap((b6m * r6e) * 1.1, Double.NaN), snap((a6l * r6e) * 1.1, Double.NaN), J.look(((Arr) (R6g.at(0.0))), 1.0, 1.0));
			}
		}
		{
			double i6n = 0.0;
			for (; i6n < n6d; i6n++) {
				double a6o = J.rnd(seed6h + i6n) * TAU;
				double h6p = J.rnd(seed6h + i6n + 50.0) * 2.0 - 0.7;
				double d6q = (r6e * e6k) * rr(seed6h + i6n + 90.0, 0.5, 1.1);
				mote(g67, x68 + (Math.cos(a6o) * d6q), Math.max(0.06, y69 + ((h6p * d6q) * 0.7) + (lift6i * Math.sin(u6j * PI)) - ((u6j * u6j) * 0.5)), z6a + (Math.sin(a6o) * d6q), (s6f * (1.0 - (u6j * 0.8))) * rr(seed6h + i6n, 0.6, 1.1), hue(R6g, u6j * 0.8 + (J.rnd(seed6h + i6n + 7.0) * 0.2)), (u6j < 0.5 ? 1.0 : snap(1.6 - (u6j * 1.2), 8.0)), (Mat) null);
			}
		}
	}

	static void ring(Cuboids g6r, double x6s, double z6t, double r6u, double n6v, double w6w, Arr R6x, double u6y, double c6z, double p9, double p10, double p11) {
		double y70 = Double.isNaN(p9) ? 0.04 : p9;
		double spin71 = Double.isNaN(p10) ? 0.0 : p10;
		double gap72 = Double.isNaN(p11) ? 0.0 : p11;
		if (r6u <= 0.0) {
			return;
		}
		w6w = snap(Math.max(0.06, w6w * J.CHUNK), Double.NaN);
		{
			double i73 = 0.0;
			for (; i73 < n6v; i73++) {
				if ((J.t(gap72) && i73 % gap72 == 0.0)) {
					continue;
				}
				double a74 = (i73 / n6v) * TAU + spin71;
				g6r.push().t(x6s + (Math.cos(a74) * r6u), y70, z6t + (Math.sin(a74) * r6u)).ry(-a74).box(Mat.of("mote"), w6w, 0.05, snap(Math.max(0.1, ((TAU * r6u) / n6v) * 0.9), Double.NaN), J.look(hue(R6x, u6y + ((i73 % 3.0) * 0.1)), c6z, 0.9));
				g6r.d--;
			}
		}
	}

	static void smallFlame(Cuboids g75, double x76, double y77, double z78, double h79, double t7a, double seed7b, double p7, Arr p8) {
		double c7c = Double.isNaN(p7) ? 1.0 : p7;
		Arr R7d = p8 == null ? pal("fire") : p8;
		boolean small7e = h79 < 0.5;
		double n7f = (small7e ? 3.0 : Math.floor(h79 * 5.0 + .5));
		double z07g = (small7e ? 0.1 + (h79 * 0.4) : 0.3);
		double f7h = Math.floor(t7a * 11.0 + (seed7b * 5.0));
		{
			double i7i = 0.0;
			for (; i7i < n7f; i7i++) {
				double u7j = i7i / n7f;
				mote(g75, x76 + (((J.rnd(f7h + (i7i * 3.7) + seed7b) - 0.5) * 0.22) * (0.4 + u7j)), y77 + (u7j * h79), z78 + (((J.rnd(f7h + (i7i * 5.1) + seed7b) - 0.5) * 0.22) * (0.4 + u7j)), z07g * (1.0 - (u7j * 0.75)), hue(R7d, 0.1 + (u7j * 0.75)), c7c * (u7j > 0.6 ? 0.6 : 1.0), (Mat) null);
			}
		}
	}

	static void rod(Cuboids g7k, Arr A7l, Arr B7m, double w7n, Obj o7o, Mat p5) {
		Mat m7p = p5 == null ? Mat.of("mote") : p5;
		double dx7q = B7m.n(0.0) - A7l.n(0.0);
		double dy7r = B7m.n(1.0) - A7l.n(1.0);
		double dz7s = B7m.n(2.0) - A7l.n(2.0);
		double h7t = J.hypot(dx7q, dz7s);
		double L7u = J.hypot(h7t, dy7r);
		if (L7u < 0.01) {
			return;
		}
		g7k.push().t((A7l.n(0.0) + B7m.n(0.0)) / 2.0, (A7l.n(1.0) + B7m.n(1.0)) / 2.0, (A7l.n(2.0) + B7m.n(2.0)) / 2.0).ry(Math.atan2(dx7q, dz7s)).rx(Math.atan2(h7t, dy7r)).box(m7p, w7n, L7u, w7n, J.look(o7o));
		g7k.d--;
	}

	static void glowRod(Cuboids g7v, Arr A7w, Arr B7x, double w7y, Arr R7z, double u80, double p6) {
		double c81 = Double.isNaN(p6) ? 1.0 : p6;
		rod(g7v, A7w, B7x, snap(Math.max(0.06, w7y * J.CHUNK), Double.NaN), J.obj("k", hue(R7z, u80), "c", (Object) (snap(c81, 8.0)), "g", (Object) (0.95)), (Mat) null);
	}

	static void facing(Cuboids g82, Arr A83, Arr B84) {
		double dx85 = B84.n(0.0) - A83.n(0.0);
		double dy86 = B84.n(1.0) - A83.n(1.0);
		double dz87 = B84.n(2.0) - A83.n(2.0);
		g82.push().t(A83.n(0.0), A83.n(1.0), A83.n(2.0)).ry(Math.atan2(dx85, dz87)).rx(-(Math.atan2(dy86, J.hypot(dx85, dz87))));
	}

	static Fn spline(Arr P88) {
		return (Fn) a7 -> {
			double u89 = J.dbl(a7, 0);
			double n8a = P88.size() - 1.0;
			double x8b = c01(u89) * n8a;
			double i8c = Math.min(n8a - 1.0, Math.floor(x8b));
			double f8d = x8b - i8c;
			Arr a8e = ((Arr) (P88.at(Math.max(0.0, i8c - 1.0))));
			Arr b8f = ((Arr) (P88.at(i8c)));
			Arr c8g = ((Arr) (P88.at(i8c + 1.0)));
			Arr d8h = ((Arr) (P88.at(Math.min(n8a, i8c + 2.0))));
			return b8f.map((Fn) a6 -> {
				double _8i = J.dbl(a6, 0);
				double j8j = J.dbl(a6, 1);
				return (Object) (0.5 * (2.0 * b8f.n(j8j) + ((c8g.n(j8j) - a8e.n(j8j)) * f8d) + (((2.0 * a8e.n(j8j) - (5.0 * b8f.n(j8j)) + (4.0 * c8g.n(j8j)) - d8h.n(j8j)) * f8d) * f8d) + ((((3.0 * b8f.n(j8j) - a8e.n(j8j) - (3.0 * c8g.n(j8j)) + d8h.n(j8j)) * f8d) * f8d) * f8d)));
			});
		};
	}

	static Arr passes(Fn path8k, Arr F8l, double r8m, double p3) {
		double M8n = Double.isNaN(p3) ? 60.0 : p3;
		return F8l.map((Fn) a8 -> {
			Arr f8o = ((Arr) (J.arg(a8, 0)));
			double best8p = r8m;
			double at8q = -1.0;
			{
				double i8r = 0.0;
				for (; i8r <= M8n; i8r++) {
					Arr p8s = ((Arr) (J.call(path8k, (Object) (i8r / M8n))));
					double d8t = J.hypot(p8s.n(0.0) - f8o.n(0.0), p8s.n(1.0) - f8o.n(1.0));
					if (d8t < best8p) {
						best8p = d8t;
						at8q = i8r / M8n;
					}
				}
			}
			return (Object) at8q;
		});
	}

	static void shed(Cuboids g8u, Fn path8v, double t8w, double t08x, double t18y, double n8z, Arr R90, double seed91, Obj p8) {
		Obj o92 = p8 == null ? J.EMPTY : p8;
		n8z = nn(n8z);
		double life93 = (J.t(o92.n("life")) ? o92.n("life") : 0.5);
		double v94 = (Double.isNaN(o92.n("v")) ? 1.0 : o92.n("v"));
		{
			double i95 = 0.0;
			for (; i95 < n8z; i95++) {
				double s096 = lerp(t08x, t18y, (i95 + (J.rnd(seed91 + i95) * 0.9)) / n8z);
				double q97 = t8w - s096;
				if ((q97 < 0.0 || q97 > life93)) {
					continue;
				}
				Arr p98 = ((Arr) (J.call(path8v, (Object) s096)));
				double u99 = q97 / life93;
				mote(g8u, p98.n(0.0) + (rr(seed91 + i95 + 1.0, -v94, v94) * q97), Math.max(0.05, p98.n(1.0) + ((rr(seed91 + i95 + 2.0, -0.1, 1.2) * v94) * q97) - (((Double.isNaN(o92.n("fall")) ? 3.0 : o92.n("fall")) * q97) * q97)), p98.n(2.0) + (rr(seed91 + i95 + 3.0, -v94, v94) * q97), (J.t(o92.n("s")) ? o92.n("s") : 0.13) * (1.0 - (u99 * 0.8)), hue(R90, (J.t(o92.n("h")) ? o92.n("h") : 0.1) + (u99 * 0.8)), (u99 > 0.6 ? 0.6 : 1.0), (Mat) null);
			}
		}
	}

	static void slash(Cuboids g9a, Object s9b, Object h9c, Object R9d) {
		if ((J.num(h9c) < 0.0 || J.num(h9c) > (3.4 * J.num((J.t(J.get(s9b, "hold")) ? J.get(s9b, "hold") : (Object) (1.0)))))) {
			return;
		}
		double arc9e = J.num(J.get(s9b, "a1")) - J.num(J.get(s9b, "a0"));
		double n9f = Math.max(7.0, Math.floor((Math.abs(arc9e) * J.num(J.get(s9b, "r"))) * 2.6 + .5));
		double L9g = ((Math.abs(arc9e) * J.num(J.get(s9b, "r"))) / n9f) * 1.14;
		double w9h = J.num(J.get(s9b, "w")) * Math.min(1.5, J.CHUNK);
		g9a.push().t(J.num(J.get(s9b, "x")), J.num(J.get(s9b, "y")), J.num(J.get(s9b, "z"))).ry(J.num((J.t(J.get(s9b, "yaw")) ? J.get(s9b, "yaw") : (Object) (0.0)))).rx(J.num((J.t(J.get(s9b, "pitch")) ? J.get(s9b, "pitch") : (Object) (0.0)))).rz(J.num((J.t(J.get(s9b, "roll")) ? J.get(s9b, "roll") : (Object) (0.0))));
		{
			double i9i = 0.0;
			for (; i9i < n9f; i9i++) {
				double u9j = (i9i + 0.5) / n9f;
				double age9k = (J.num(h9c) - u9j) / J.num((J.t(J.get(s9b, "hold")) ? J.get(s9b, "hold") : (Object) (1.0)));
				if (age9k < 0.0) {
					continue;
				}
				double taper9l = Math.sin(PI * (0.04 + (0.92 * u9j)));
				double c9m = (1.12 - (age9k * 0.42)) * J.num((J.t(J.get(s9b, "c")) ? J.get(s9b, "c") : (Object) (1.0)));
				if (c9m < 0.08) {
					continue;
				}
				g9a.push().ry(-(lerp(J.num(J.get(s9b, "a0")), J.num(J.get(s9b, "a1")), u9j))).t(0.0, 0.0, -(J.num(J.get(s9b, "r"))) - (age9k * 0.1)).box(Mat.of("mote"), L9g, 0.07, snap(Math.max(0.07, (w9h * 0.3) * taper9l), Double.NaN), J.look(hue(((Arr) (R9d)), age9k * 0.22), snap(Math.min(1.0, c9m * 1.2), 8.0), 1.0));
				if (!(J.t(J.get(s9b, "thin")))) {
					double w19n = snap(Math.max(0.07, (w9h * 0.5) * taper9l), Double.NaN);
					g9a.b(Mat.of("mote"), 0.0, 0.0, (w9h * 0.4) * taper9l, L9g, 0.06, w19n, J.look(hue(((Arr) (R9d)), 0.28 + (age9k * 0.22)), snap(c9m * 0.62, 8.0), 0.9)).b(Mat.of("mote"), 0.0, 0.0, (w9h * 0.9) * taper9l, L9g, 0.05, w19n, J.look(hue(((Arr) (R9d)), 0.55 + (age9k * 0.2)), snap(c9m * 0.3, 8.0), 0.8));
				}
				g9a.d--;
			}
		}
		double m9o = (J.t(J.get(s9b, "sparks")) ? nn(J.num(J.get(s9b, "sparks"))) : 0.0);
		{
			double i9p = 0.0;
			for (; i9p < m9o; i9p++) {
				double u9q = J.rnd(i9p * 3.7 + J.num(J.get(s9b, "r")));
				double age9r = J.num(h9c) - u9q;
				if ((age9r < 0.0 || age9r > 2.4)) {
					continue;
				}
				double a9s = lerp(J.num(J.get(s9b, "a0")), J.num(J.get(s9b, "a1")), u9q) + ((age9r * 0.12) * Math.signum(arc9e));
				double r9t = J.num(J.get(s9b, "r")) + (age9r * rr(i9p, 0.1, 0.5));
				mote(g9a, Math.sin(a9s) * r9t, rr(i9p + 5.0, -0.1, 0.14) * age9r, (-Math.cos(a9s)) * r9t, 0.13 * (1.0 - (age9r * 0.38)), hue(((Arr) (R9d)), 0.1 + (age9r * 0.3)), Double.NaN, (Mat) null);
			}
		}
		g9a.d--;
	}

	static void bolt(Cuboids g9u, Arr A9v, Arr B9w, double seed9x, double amp9y, double w9z, Arr Ra0, double p7, double p8) {
		double ca1 = Double.isNaN(p7) ? 1.0 : p7;
		double forka2 = Double.isNaN(p8) ? 0.0 : p8;
		double Da3 = J.hypot(B9w.n(0.0) - A9v.n(0.0), B9w.n(1.0) - A9v.n(1.0), B9w.n(2.0) - A9v.n(2.0));
		double na4 = Math.max(3.0, Math.floor(Da3 * 1.9 + .5));
		Arr pa5 = A9v;
		{
			double ia6 = 1.0;
			for (; ia6 <= na4; ia6++) {
				double ua7 = ia6 / na4;
				double ea8 = (ia6 == na4 ? 0.0 : amp9y);
				Arr qa9 = Arr.of(lerp(A9v.n(0.0), B9w.n(0.0), ua7) + (((J.rnd(seed9x + (ia6 * 3.1)) - 0.5) * ea8) * 2.0), lerp(A9v.n(1.0), B9w.n(1.0), ua7) + (((J.rnd(seed9x + (ia6 * 5.3)) - 0.5) * ea8) * 2.0), lerp(A9v.n(2.0), B9w.n(2.0), ua7) + (((J.rnd(seed9x + (ia6 * 7.7)) - 0.5) * ea8) * 2.0));
				glowRod(g9u, pa5, qa9, w9z * 2.3, Ra0, 0.45, ca1 * 0.32);
				glowRod(g9u, pa5, qa9, w9z, Ra0, 0.0, ca1);
				if (((J.t(forka2) && J.rnd(seed9x + (ia6 * 2.3)) < forka2) && ia6 < na4)) {
					Arr aaa = qa9;
					{
						double jab = 0.0;
						for (; jab < 3.0; jab++) {
							Arr bac = Arr.of(aaa.n(0.0) + ((J.rnd(seed9x + ia6 + (jab * 9.0)) - 0.5) * 0.9), aaa.n(1.0) - (J.rnd(seed9x + (ia6 * 2.0) + jab) * 0.45), aaa.n(2.0) + ((J.rnd(seed9x + (ia6 * 4.0) + jab) - 0.5) * 0.9));
							glowRod(g9u, aaa, bac, w9z * (0.7 - (jab * 0.18)), Ra0, 0.25 + (jab * 0.15), ca1 * 0.85);
							aaa = bac;
						}
					}
				}
				pa5 = qa9;
			}
		}
	}

	static void sprite(Cuboids gad, Object rowsae, Object saf, Object dag, Object fnah, Object p5) {
		Object qai = p5 == null ? (Object) (1.0) : p5;
		double Haj = J.length(rowsae);
		J.call(J.get(rowsae, "forEach"), (Fn) a9 -> {
			Object rowak = J.arg(a9, 0);
			Object jal = J.arg(a9, 1);
			{
				double iam = 0.0;
				for (; iam < J.length(rowak); iam++) {
					Object chan = J.idx(rowak, (Object) iam);
					if ((J.eq(chan, ".") || J.rnd(iam * 5.3 + (J.num(jal) * 9.7)) > J.num(qai))) {
						continue;
					}
					Object oao = J.call(fnah, chan, (Object) iam, jal);
					if (J.t(oao)) {
						gad.b(Mat.of("mote"), (iam - ((J.length(rowak) - 1.0) / 2.0)) * J.num(saf), (Haj - J.num(jal) - 0.5) * J.num(saf), 0.0, J.num(saf), J.num(saf), J.num(dag), J.look(oao));
					}
				}
			}
			return null;
		});
	}

	static void critter(Cuboids gap, String kindaq, Arr par, double yawas, double sat, double tau, double seedav, double p7) {
		double caw = Double.isNaN(p7) ? 1.0 : p7;
		double fax = Math.sin(tau * 46.0 + (seedav * 9.0));
		Arr Ray = pal((J.same(kindaq, "moth") ? "dark" : (J.same(kindaq, "butterfly") ? "rose" : "gold")));
		gap.push().t(par.n(0.0), par.n(1.0), par.n(2.0)).ry(yawas).sc(sat * Math.min(1.6, J.CHUNK));
		if (J.same(kindaq, "bee")) {
			Fn ob0 = (Fn) a10 -> {
			double uaz = J.dbl(a10, 0);
			return J.obj("k", hue(Ray, uaz), "c", (Object) caw, "g", (Object) (0.7));
		};
			Obj db1 = J.obj("k", Arr.of(0.16, 0.11, 0.1), "c", (Object) caw, "g", (Object) (0.3));
			gap.b(Mat.of("mote"), 0.0, 0.0, 0.0, 0.2, 0.18, 0.1, J.look(((Obj) (J.call(ob0, (Object) (0.25)))))).b(Mat.of("mote"), 0.0, 0.0, 0.09, 0.21, 0.19, 0.08, J.look(db1)).b(Mat.of("mote"), 0.0, 0.0, 0.17, 0.18, 0.16, 0.09, J.look(((Obj) (J.call(ob0, (Object) (0.25)))))).b(Mat.of("mote"), 0.0, 0.0, 0.24, 0.1, 0.09, 0.06, J.look(db1)).b(Mat.of("mote"), 0.0, 0.01, -0.09, 0.15, 0.14, 0.1, J.look(db1));
			Arr q11 = Arr.of(-1.0, 1.0);
			for (int i12 = 0; i12 < q11.size(); i12++) {
				double qb2 = q11.n(i12);
				gap.push().t(qb2 * 0.08, 0.1, 0.02).rz(qb2 * (0.5 + (fax * 0.5))).box(Mat.of("mote"), 0.02, 0.02, 0.02, J.look(db1)).b(Mat.of("mote"), qb2 * 0.12, 0.0, 0.03, 0.24, 0.03, 0.15, J.look(Arr.of(0.95, 0.98, 1.0), caw * 0.6, 0.8)).pop();
			}
		} else if (J.same(kindaq, "firefly")) {
			double bb3 = 0.5 + (0.5 * Math.sin(tau * 7.0 + (seedav * 5.0)));
			gap.b(Mat.of("mote"), 0.0, 0.0, -0.06, 0.1, 0.09, 0.14, J.look(Arr.of(0.2, 0.15, 0.14), caw, 0.3)).b(Mat.of("mote"), 0.0, 0.0, 0.08, 0.15, 0.14, 0.14, J.look(hue(Ray, 0.3 - (bb3 * 0.3)), caw, 1.0)).b(Mat.of("mote"), 0.0, 0.0, 0.08, 0.38, 0.36, 0.36, J.look(hue(Ray, 0.3), (caw * 0.2) * (0.5 + bb3), 1.0));
		} else {
			double wb4 = Math.sin(tau * (J.same(kindaq, "moth") ? 17.0 : 13.0) + (seedav * 7.0)) * 0.95;
			gap.b(Mat.of("mote"), 0.0, 0.0, 0.0, 0.06, 0.07, 0.3, J.look(hue(Ray, 0.85), caw, 0.6));
			Arr q13 = Arr.of(-1.0, 1.0);
			for (int i14 = 0; i14 < q13.size(); i14++) {
				double qb5 = q13.n(i14);
				gap.push().rz(qb5 * wb4).b(Mat.of("mote"), qb5 * 0.17, 0.0, -0.07, 0.28, 0.03, 0.2, J.look(hue(Ray, 0.3), caw, 0.8)).b(Mat.of("mote"), qb5 * 0.13, 0.0, 0.11, 0.2, 0.03, 0.15, J.look(hue(Ray, 0.5), caw, 0.8)).b(Mat.of("mote"), qb5 * 0.22, 0.02, -0.08, 0.08, 0.03, 0.08, J.look(hue(Ray, 0.05), caw, 1.0)).pop();
			}
		}
		gap.d--;
	}

	static Object boom(Object tb6, Object ab7) {
		return (Object) (((J.num(tb6) > J.num(ab7) && J.num(tb6) < J.num(ab7) + 0.06) ? 1.0 : 0.0));
	}

	static double xn(double nb8) {
		return Math.floor((nb8 * J.AMOUNT) * J.EXTRA + .5);
	}

	static double xc(double cb9) {
		return cb9 * Math.min(1.0, J.EXTRA);
	}

	static Cuboids cell(Cuboids gba, double xbb, double ybc, double zbd, double abe, double hbf, double dbg, Arr kbh, double p8, double p9) {
		double cbi = Double.isNaN(p8) ? 1.0 : p8;
		double glbj = Double.isNaN(p9) ? 0.95 : p9;
		return gba.b(Mat.of("mote"), xbb, ybc, zbd, abe, hbf, dbg, J.look(kbh, snap(cbi, 8.0), glbj));
	}

	static void hoop(Cuboids gbk, double rbl, double wbm, Arr Rbn, double ubo, double p5, Obj p6) {
		double cbp = Double.isNaN(p5) ? 1.0 : p5;
		Obj obq = p6 == null ? J.EMPTY : p6;
		if ((rbl <= 0.03 || cbp <= 0.05)) {
			return;
		}
		double nbr = (J.t(obq.get("n")) ? J.num(obq.get("n")) : Math.max(8.0, Math.min(130.0, Math.floor((rbl * TAU) / (J.t(obq.n("step")) ? obq.n("step") : 0.26) + .5))));
		double qbs = (Double.isNaN(obq.n("q")) ? 1.0 : obq.n("q"));
		double Lbt = snap(Math.max(0.07, ((TAU * rbl) / nbr) * (J.t(obq.get("fill")) ? J.num(obq.get("fill")) : 0.97)), Double.NaN);
		double wwbu = snap(Math.max(0.06, wbm * J.CHUNK), Double.NaN);
		{
			double ibv = 0.0;
			for (; (ibv < nbr && ibv / nbr < qbs); ibv++) {
				if ((J.t(obq.n("gap")) && ibv % obq.n("gap") == 0.0)) {
					continue;
				}
				double abw = (ibv / nbr) * TAU + (J.t(obq.n("spin")) ? obq.n("spin") : 0.0);
				gbk.push().ry(-abw).t(rbl, (((((Fn) (obq.get("y")))) != null) ? J.num(J.call(J.get(obq, "y"), (Object) abw, (Object) ibv)) : 0.0), 0.0).box(Mat.of("mote"), wwbu, (J.t(obq.n("h")) ? obq.n("h") : 0.05), Lbt, J.look(hue(Rbn, ubo + (Double.isNaN(obq.n("vary")) ? (ibv % 3.0) * 0.08 : obq.n("vary") * J.rnd(ibv))), snap(cbp, 8.0), 0.95));
				gbk.d--;
			}
		}
	}

	static void rune(Cuboids gbx, double idby, double sbz, Arr Rc0, double uc1, double p5, double p6) {
		double cc2 = Double.isNaN(p5) ? 1.0 : p5;
		double dc3 = Double.isNaN(p6) ? 0.06 : p6;
		String mc4 = ((String) (RUNE.at((idby % 12.0 + 12.0) % 12.0)));
		{
			double ic5 = 0.0;
			for (; ic5 < 15.0; ic5++) {
				if (J.same(J.charAt(mc4, ic5), "#")) {
					gbx.b(Mat.of("mote"), (ic5 % 3.0 - 1.0) * sbz, (2.0 - Math.floor(ic5 / 3.0)) * sbz, 0.0, sbz * 0.97, sbz * 0.97, dc3, J.look(hue(Rc0, uc1), snap(cc2, 8.0), 1.0));
				}
			}
		}
	}

	static void runes(Cuboids gc6, double rc7, double sc8, double nc9, Arr Rca, double ucb, double p6, Obj p7) {
		double ccc = Double.isNaN(p6) ? 1.0 : p6;
		Obj ocd = p7 == null ? J.EMPTY : p7;
		{
			double ice = 0.0;
			for (; ice < nc9; ice++) {
				if ((!Double.isNaN(ocd.n("q")) && ice / nc9 >= ocd.n("q"))) {
					break;
				}
				double acf = (ice / nc9) * TAU + (J.t(ocd.n("spin")) ? ocd.n("spin") : 0.0);
				double litcg = (Double.isNaN(ocd.n("run")) ? 0.0 : Math.max(0.0, 1.0 - ((((ocd.n("run") - (ice / nc9)) % 1.0 + 1.0) % 1.0) * 4.0)));
				gc6.push().ry(-acf).t(rc7, 0.0, 0.0).ry(PI / 2.0);
				if (!(J.t(ocd.get("up")))) {
					gc6.rx(PI / 2.0);
				}
				rune(gc6, ice * 5.0 + (J.t(ocd.get("seed")) ? J.num(ocd.get("seed")) : 0.0), sc8 * (1.0 + (litcg * 0.15)), Rca, Math.max(0.0, ucb - (litcg * 0.4)), ccc, Double.NaN);
				gc6.d--;
			}
		}
	}

	static Arr spot(double rci, double ach, double p2) {
		double ycj = Double.isNaN(p2) ? 0.0 : p2;
		return Arr.of(Math.cos(ach) * rci, ycj, Math.sin(ach) * rci);
	}

	static void poly(Cuboids gck, double rcl, double ncm, double skipcn, double wco, Arr Rcp, double ucq, double p7, Obj p8) {
		double ccr = Double.isNaN(p7) ? 1.0 : p7;
		Obj ocs = p8 == null ? J.EMPTY : p8;
		double qct = (Double.isNaN(ocs.n("q")) ? 1.0 : ocs.n("q"));
		{
			double icu = 0.0;
			for (; icu < ncm; icu++) {
				double vcv = c01(qct * ncm - icu);
				if (vcv <= 0.0) {
					break;
				}
				Arr Acw = spot(rcl, (icu / ncm) * TAU + (J.t(ocs.n("spin")) ? ocs.n("spin") : 0.0), Double.NaN);
				Arr Bcx = spot(rcl, ((icu + skipcn) / ncm) * TAU + (J.t(ocs.n("spin")) ? ocs.n("spin") : 0.0), Double.NaN);
				glowRod(gck, Acw, Arr.of(lerp(Acw.n(0.0), Bcx.n(0.0), vcv), 0.0, lerp(Acw.n(2.0), Bcx.n(2.0), vcv)), wco, Rcp, ucq, ccr);
			}
		}
	}

	static void gear(Cuboids gcy, double rcz, double nd0, double wd1, Arr Rd2, double ud3, double p6, double p7, double p8) {
		double cd4 = Double.isNaN(p6) ? 1.0 : p6;
		double spind5 = Double.isNaN(p7) ? 0.0 : p7;
		double armsd6 = Double.isNaN(p8) ? 5.0 : p8;
		hoop(gcy, rcz, wd1, Rd2, ud3, cd4, J.obj("spin", (Object) spind5, "step", (Object) (0.2)));
		hoop(gcy, rcz * 0.34, wd1 * 0.8, Rd2, ud3 + 0.1, cd4, J.obj("spin", (Object) spind5, "step", (Object) (0.18)));
		{
			double id7 = 0.0;
			for (; id7 < nd0; id7++) {
				gcy.push().ry(-((id7 / nd0) * TAU + spind5)).t(rcz + (wd1 * 0.95), 0.0, 0.0).box(Mat.of("mote"), wd1 * 1.2, 0.07, snap(((TAU * rcz) / nd0) * 0.5, Double.NaN), J.look(hue(Rd2, ud3), snap(cd4, 8.0), 0.95));
				gcy.d--;
			}
		}
		{
			double id8 = 0.0;
			for (; id8 < armsd6; id8++) {
				double ad9 = (id8 / armsd6) * TAU + spind5;
				glowRod(gcy, spot(rcz * 0.36, ad9, Double.NaN), spot(rcz * 0.97, ad9, Double.NaN), wd1 * 0.6, Rd2, ud3 + 0.2, cd4);
			}
		}
	}

	static Arr shellOf(double nda) {
		return (((((Arr) (J.idx(SHELL, (Object) nda)))) != null) ? ((Arr) (J.idx(SHELL, (Object) nda))) : ((Arr) (J.set(SHELL, (Object) nda, ((Arr) (J.call((Fn) a15 -> {
			Arr odb = new Arr();
			{
				double xdc = -nda;
				for (; xdc <= nda; xdc++) {
					{
						double ydd = -nda;
						for (; ydd <= nda; ydd++) {
							{
								double zde = -nda;
								for (; zde <= nda; zde++) {
									double ddf = J.hypot(xdc, ydd, zde);
									if ((ddf < nda + 0.35 && ddf >= nda - 0.72)) {
										odb.push(Arr.of(xdc, ydd, zde));
									}
								}
							}
						}
					}
				}
			}
			return odb;
		})))))));
	}

	static void orb(Cuboids gdg, double rdh, double ndi, Fn drawdj) {
		double sdk = rdh / (ndi + 0.3);
		Arr q16 = shellOf(ndi);
		for (int i17 = 0; i17 < q16.size(); i17++) {
			Arr q18 = (Arr) (q16.at(i17));
			double xdl = q18.n(0);
			double ydm = q18.n(1);
			double zdn = q18.n(2);
			Obj odo = ((Obj) (J.call(drawdj, (Object) (xdl / ndi), (Object) (ydm / ndi), (Object) (zdn / ndi), (Object) xdl, (Object) ydm, (Object) zdn)));
			if (((odo) != null)) {
				gdg.b(Mat.of("mote"), xdl * sdk, ydm * sdk, zdn * sdk, sdk, sdk, sdk, J.look(odo));
			}
		}
	}

	static void lightshaft(Cuboids gdp, double xdq, double zdr, double y0ds, double y1dt, double rdu, double tdv, Arr Rdw, double p8) {
		double cdx = Double.isNaN(p8) ? 1.0 : p8;
		double Hdy = y1dt - y0ds;
		double qdz = 0.75;
		if (((Hdy <= 0.05 || rdu <= 0.02) || cdx <= 0.05)) {
			return;
		}
		gdp.push().t(xdq, y0ds, zdr).b(Mat.of("mote"), 0.0, Hdy / 2.0, 0.0, snap(rdu * 0.55, Double.NaN), Hdy, snap(rdu * 0.55, Double.NaN), J.look(((Arr) (Rdw.at(0.0))), snap(cdx, 8.0), 1.0));
		{
			double ie0 = 0.0;
			for (; ie0 < Math.ceil(Hdy / qdz); ie0++) {
				double ye1 = Math.min(Hdy - 0.1, (ie0 + 0.5) * qdz);
				double we2 = 1.0 + (0.2 * Math.sin(ie0 * 1.9 - (tdv * 16.0)));
				gdp.push().t(0.0, ye1, 0.0).ry(tdv * 5.0 + (ie0 * 0.35)).box(Mat.of("mote"), (rdu * 1.15) * we2, qdz * 0.98, (rdu * 1.15) * we2, J.look(hue(Rdw, 0.25), snap(cdx * 0.55, 8.0), 1.0)).ry(0.8).box(Mat.of("mote"), (rdu * 1.85) * we2, qdz * 0.6, (rdu * 1.85) * we2, J.look(hue(Rdw, 0.5), snap(cdx * 0.28, 8.0), 0.95));
				gdp.d--;
			}
		}
		gdp.d--;
	}

	static void gather(Cuboids ge3, Arr Ce4, double te5, double t0e6, double t1e7, double ne8, double rade9, Arr Rea, double p8, Obj p9) {
		double seedeb = Double.isNaN(p8) ? 0.0 : p8;
		Obj oec = p9 == null ? J.EMPTY : p9;
		double Led = (J.t(oec.n("life")) ? oec.n("life") : 0.55);
		{
			double iee = 0.0;
			for (; iee < ne8; iee++) {
				double s0ef = lerp(t0e6, t1e7 - Led, J.rnd(seedeb + iee));
				double ueg = (te5 - s0ef) / Led;
				if ((ueg < 0.0 || ueg > 1.0)) {
					continue;
				}
				double eeh = 1.0 - J.in2(ueg);
				double aei = J.rnd(seedeb + iee + 3.0) * TAU + ((1.0 - eeh) * (Double.isNaN(oec.n("turn")) ? 2.0 : oec.n("turn")));
				double rej = (rade9 * eeh) * rr(seedeb + iee + 9.0, 0.55, 1.1);
				mote(ge3, Ce4.n(0.0) + (Math.cos(aei) * rej), Math.max(0.05, Ce4.n(1.0) + ((((J.rnd(seedeb + iee + 6.0) - (J.t(oec.get("low")) ? J.num(oec.get("low")) : 0.5)) * rade9) * eeh) * (J.t(oec.n("h")) ? oec.n("h") : 1.0))), Ce4.n(2.0) + (Math.sin(aei) * rej), (J.t(oec.n("s")) ? oec.n("s") : 0.14) * (0.5 + (0.5 * Math.sin((Math.min(1.0, ueg * 3.0) * PI) / 2.0))), hue(Rea, 0.85 - (ueg * 0.8)), Double.NaN, (Mat) null);
			}
		}
	}

	static void strip(Cuboids gek, Fn Pel, double nem, Fn wen, Fn lookeo, double p5) {
		double thep = Double.isNaN(p5) ? 0.05 : p5;
		Arr peq = ((Arr) (J.call(Pel, (Object) (0.0))));
		{
			double ier = 1.0;
			for (; ier <= nem; ier++) {
				double ues = ier / nem;
				Arr qet = ((Arr) (J.call(Pel, (Object) ues)));
				double Leu = J.hypot(qet.n(0.0) - peq.n(0.0), qet.n(1.0) - peq.n(1.0), qet.n(2.0) - peq.n(2.0));
				Obj oev = ((Obj) (J.call(lookeo, (Object) ues, (Object) ier)));
				double aew = J.num(J.call(wen, (Object) ues));
				if (((((oev) != null) && Leu > 0.001) && aew > 0.02)) {
					facing(gek, peq, qet);
					gek.t(0.0, 0.0, Leu / 2.0).box(Mat.of("mote"), aew, thep, Leu * 1.08, J.look(oev));
					gek.d--;
				}
				peq = qet;
			}
		}
	}

	static void spine(Cuboids gex, Fn atey, double nez, double stepf0, Fn drawf1) {
		{
			double if2 = nez - 1.0;
			for (; if2 >= 0.0; if2--) {
				Arr pf3 = ((Arr) (J.call(atey, (Object) (if2 * stepf0))));
				Arr qf4 = ((Arr) (J.call(atey, (Object) (if2 * stepf0 - 0.12))));
				if ((!(((pf3) != null)) || !(((qf4) != null)))) {
					continue;
				}
				facing(gex, pf3, qf4);
				J.call(drawf1, (Object) if2, (Object) (if2 / (nez - 1.0)));
				gex.d--;
			}
		}
	}

	static void flake(Cuboids gf5, double xf6, double yf7, double zf8, double af9, double bfa, double sfb, Arr kfc, double p8, double p9, double p10) {
		double cfd = Double.isNaN(p8) ? 1.0 : p8;
		double glfe = Double.isNaN(p9) ? 0.85 : p9;
		double Lff = Double.isNaN(p10) ? sfb * 0.7 : p10;
		gf5.push().t(xf6, yf7, zf8).ry(af9).rz(bfa).rx(bfa * 0.7).box(Mat.of("mote"), sfb, 0.045, Lff, J.look(kfc, snap(cfd, 8.0), glfe));
		gf5.d--;
	}

	static void shade(Cuboids gfg, Arr Rfh, double ufi, double cfj, Fn fnfk, double p5) {
		double flashfl = Double.isNaN(p5) ? 0.35 : p5;
		Object kfm = gfg.tint;
		double wfn = gfg.flash;
		double ffo = gfg.fade;
		gfg.tint = hue(Rfh, ufi).map((Fn) a19 -> {
			double vfp = J.dbl(a19, 0);
			return (Object) (vfp * 1.9);
		});
		gfg.flash = (flashfl);
		gfg.fade *= (cfj);
		J.call(fnfk);
		gfg.tint = ((Arr) (kfm));
		gfg.flash = (wfn);
		gfg.fade = (ffo);
	}

	static Arr polar(Arr ffq, Arr Cfr) {
		return Arr.of(Math.atan2(ffq.n(1.0) - Cfr.n(1.0), ffq.n(0.0) - Cfr.n(0.0)), Math.max(0.5, J.hypot(ffq.n(0.0) - Cfr.n(0.0), ffq.n(1.0) - Cfr.n(1.0))));
	}

	static void away(Object ffs, Object Cft) {
		Math.atan2(J.num(J.idx(ffs, (Object) (0.0))) - J.num(J.idx(Cft, (Object) (0.0))), -(J.num(J.idx(ffs, (Object) (1.0))) - J.num(J.idx(Cft, (Object) (1.0)))));
	}

	static void crest(Cuboids gfu, String schoolfv, double rfw, double tfx, double qfy, double cfz, double kg0) {
		Arr Rg1 = pal(((String) (((Obj) (J.idx(SCHOOL, schoolfv))).get("ramp"))));
		Arr Gg2 = pal("gold");
		boolean bigg3 = kg0 > 2.0;
		double Wg4 = 0.08;
		Fn Sg8 = (Fn) a20 -> {
			double ng5 = J.dbl(a20, 0);
			Fn fng6 = ((Fn) (J.arg(a20, 1)));
			{
				double ig7 = 0.0;
				for (; ig7 < ng5; ig7++) {
					if (ig7 / ng5 < qfy) {
						J.call(fng6, (Object) ((ig7 / ng5) * TAU + (tfx * 0.4)), (Object) ig7);
					}
				}
			}
			return null;
		};
		if ((cfz <= 0.05 || qfy <= 0.0)) {
			return;
		}
		if (J.same(schoolfv, "fire")) {
			hoop(gfu, rfw, Wg4, Rg1, 0.35, cfz, J.obj("q", (Object) qfy, "spin", (Object) (-tfx)));
			poly(gfu, rfw * 0.8, 8.0, 3.0, 0.07, Rg1, 0.2, cfz, J.obj("q", (Object) qfy, "spin", (Object) (tfx * 0.5)));
			J.call(Sg8, (Object) ((bigg3 ? 16.0 : 10.0)), (Fn) a21 -> {
			double ag9 = J.dbl(a21, 0);
			double iga = J.dbl(a21, 1);
			smallFlame(gfu, (Math.cos(ag9) * rfw) * 1.08, 0.0, (Math.sin(ag9) * rfw) * 1.08, (bigg3 ? 0.5 : 0.34) * (0.7 + (0.3 * Math.sin(tfx * 8.0 + (iga * 2.0)))), tfx, iga, cfz, Rg1);
			return null;
		});
		}
		if (J.same(schoolfv, "water")) {
			hoop(gfu, rfw * 0.5, Wg4, Rg1, 0.2, cfz, J.obj("q", (Object) qfy, "spin", (Object) tfx));
			J.call(Sg8, (Object) ((bigg3 ? 10.0 : 8.0)), (Fn) a22 -> {
			double agb = J.dbl(a22, 0);
			gfu.push().t((Math.cos(agb) * rfw) * 0.78, 0.0, (Math.sin(agb) * rfw) * 0.78);
			hoop(gfu, rfw * 0.3, 0.07, Rg1, 0.3, cfz, J.obj("step", (Object) (0.2), "spin", (Object) ((-tfx) * 2.0), "gap", (Object) (4.0)));
			gfu.d--;
			return null;
		});
			if (bigg3) {
				hoop(gfu, rfw * 1.15, 0.07, Rg1, 0.05, cfz, J.obj("q", (Object) qfy, "spin", (Object) (-tfx), "gap", (Object) (3.0)));
			}
		}
		if (J.same(schoolfv, "nature")) {
			hoop(gfu, rfw, Wg4, Rg1, 0.5, cfz, J.obj("q", (Object) qfy, "y", (Fn) a23 -> {
			double agc = J.dbl(a23, 0);
			return (Object) (0.05 * Math.sin(agc * 6.0));
		}));
			J.call(Sg8, (Object) ((bigg3 ? 18.0 : 12.0)), (Fn) a24 -> {
			double agd = J.dbl(a24, 0);
			double ige = J.dbl(a24, 1);
			gfu.push().ry(-agd).t(rfw + (J.t(ige % 2.0) ? 0.16 : -0.16), 0.06, 0.0).ry((J.t(ige % 2.0) ? 0.6 : -0.6)).box(Mat.of("mote"), 0.3, 0.05, 0.15, J.look(hue(Rg1, 0.25 + ((ige % 3.0) * 0.12)), snap(cfz, 8.0), 0.9));
			gfu.d--;
			return null;
		});
			poly(gfu, rfw * 0.7, 5.0, 2.0, 0.06, Rg1, 0.3, cfz, J.obj("q", (Object) qfy, "spin", (Object) ((-tfx) * 0.3)));
		}
		if (J.same(schoolfv, "dark")) {
			hoop(gfu, rfw, Wg4, Rg1, 0.5, cfz, J.obj("q", (Object) qfy, "spin", (Object) tfx, "gap", (Object) (5.0)));
			J.call(Sg8, (Object) ((bigg3 ? 9.0 : 7.0)), (Fn) a25 -> {
			double agf = J.dbl(a25, 0);
			gfu.push().ry(-agf).t(rfw * 0.86, 0.0, 0.0);
			{
				double jgg = -2.0;
				for (; jgg <= 2.0; jgg++) {
					cell(gfu, (-Math.abs(jgg)) * 0.1 + 0.12, 0.0, jgg * 0.14, 0.16 - (Math.abs(jgg) * 0.03), 0.05, 0.15, hue(Rg1, 0.1 + (Math.abs(jgg) * 0.15)), cfz, Double.NaN);
				}
			}
			gfu.d--;
			return null;
		});
			hoop(gfu, rfw * 0.4, 0.07, Rg1, 0.2, cfz, J.obj("q", (Object) qfy, "spin", (Object) ((-tfx) * 2.0)));
		}
		if (J.same(schoolfv, "arcane")) {
			hoop(gfu, rfw, Wg4, Rg1, 0.3, cfz, J.obj("q", (Object) qfy, "spin", (Object) tfx));
			hoop(gfu, rfw * 0.72, 0.07, Rg1, 0.5, cfz, J.obj("q", (Object) qfy, "spin", (Object) (-tfx)));
			poly(gfu, rfw * 0.7, 7.0, 3.0, 0.06, Rg1, 0.15, cfz, J.obj("q", (Object) qfy, "spin", (Object) ((-tfx) * 0.5)));
			runes(gfu, rfw * 0.86, 0.05, (bigg3 ? 16.0 : 12.0), Gg2, 0.2, cfz, J.obj("q", (Object) qfy, "spin", (Object) (tfx * 0.4), "run", (Object) (tfx * 0.8)));
		}
		if (J.same(schoolfv, "storm")) {
			J.call(Sg8, (Object) ((bigg3 ? 26.0 : 18.0)), (Fn) a26 -> {
			double agh = J.dbl(a26, 0);
			double igi = J.dbl(a26, 1);
			double fgj = Math.floor(tfx * 14.0);
			double bgk = agh + (TAU / (bigg3 ? 26.0 : 18.0));
			glowRod(gfu, spot(rfw + ((J.rnd(igi + fgj) - 0.5) * 0.3), agh, Double.NaN), spot(rfw + ((J.rnd((igi + 1.0) % (bigg3 ? 26.0 : 18.0) + fgj) - 0.5) * 0.3), bgk, Double.NaN), 0.08, Rg1, 0.05 + (J.rnd(igi + fgj) * 0.3), cfz);
			return null;
		});
			poly(gfu, rfw * 0.7, 3.0, 1.0, 0.07, Rg1, 0.4, cfz, J.obj("q", (Object) qfy, "spin", (Object) tfx));
			poly(gfu, rfw * 0.7, 3.0, 1.0, 0.07, Rg1, 0.4, cfz, J.obj("q", (Object) qfy, "spin", (Object) (tfx + PI)));
		}
		if (J.same(schoolfv, "gravity")) {
			{
				double igl = 0.0;
				for (; igl < ((bigg3 ? 5.0 : 4.0)); igl++) {
					gfu.push().t((Math.cos(tfx * 1.5) * igl) * 0.1, 0.01 * igl, (Math.sin(tfx * 1.5) * igl) * 0.1);
					hoop(gfu, rfw * (1.0 - (igl * 0.19)), Wg4, Rg1, 0.1 + (igl * 0.17), cfz, J.obj("q", (Object) qfy));
					gfu.d--;
				}
			}
			J.call(Sg8, (Object) ((bigg3 ? 14.0 : 8.0)), (Fn) a27 -> {
			double agm = J.dbl(a27, 0);
			double ign = J.dbl(a27, 1);
			mote(gfu, Math.cos(agm) * rfw, 0.1 + (((tfx * 0.7 + J.rnd(ign)) % 1.0) * 0.9), Math.sin(agm) * rfw, 0.13, hue(Rg1, 0.3 + (J.rnd(ign) * 0.4)), cfz, (Mat) null);
			return null;
		});
		}
		if (J.same(schoolfv, "time")) {
			hoop(gfu, rfw, Wg4, Rg1, 0.3, cfz, J.obj("q", (Object) qfy));
			J.call(Sg8, (Object) (12.0), (Fn) a28 -> {
			double ago = J.dbl(a28, 0);
			double igp = J.dbl(a28, 1);
			gfu.push().ry(-((igp / 12.0) * TAU)).t(rfw * 0.85, 0.0, 0.0).box(Mat.of("mote"), (J.t(igp % 3.0) ? 0.16 : 0.32), 0.05, 0.08, J.look(hue(Rg1, 0.1), snap(cfz, 8.0), 1.0));
			gfu.d--;
			return null;
		});
			glowRod(gfu, Arr.of(0.0, 0.03, 0.0), spot(rfw * 0.78, tfx * 5.0, 0.03), 0.08, Rg1, 0.0, cfz);
			glowRod(gfu, Arr.of(0.0, 0.03, 0.0), spot(rfw * 0.5, tfx * 0.8, 0.03), 0.11, Rg1, 0.3, cfz);
			if (bigg3) {
				gear(gfu, rfw * 0.34, 9.0, 0.08, pal("peacock"), 0.25, cfz, -tfx, Double.NaN);
			}
		}
		if (J.same(schoolfv, "cosmic")) {
			J.call(Sg8, (Object) ((bigg3 ? 9.0 : 7.0)), (Fn) a29 -> {
			double agq = J.dbl(a29, 0);
			double igr = J.dbl(a29, 1);
			Arr pgs = spot(rfw * (0.7 + (0.4 * J.rnd(igr))), igr * 2.4, Double.NaN);
			Arr ngt = spot(rfw * (0.7 + (0.4 * J.rnd(igr + 1.0))), (igr + 1.0) * 2.4, Double.NaN);
			mote(gfu, pgs.n(0.0), 0.06, pgs.n(2.0), 0.17 + (0.05 * Math.sin(tfx * 6.0 + igr)), ((Arr) (Rg1.at(0.0))), cfz, (Mat) null);
			glowRod(gfu, pgs, ngt, 0.06, Rg1, 0.3, cfz * 0.8);
			return null;
		});
			gfu.push().rz(0.12);
			hoop(gfu, rfw, 0.06, Rg1, 0.5, cfz, J.obj("q", (Object) qfy, "spin", (Object) tfx, "gap", (Object) (4.0)));
			mote(gfu, Math.cos(tfx * 2.4) * rfw, 0.05, Math.sin(tfx * 2.4) * rfw, 0.24, ((Arr) (Rg1.at(1.0))), cfz, (Mat) null);
			gfu.d--;
		}
		if (J.same(schoolfv, "void")) {
			{
				double igu = 0.0;
				for (; igu < 3.0; igu++) {
					hoop(gfu, rfw * (1.0 - (igu * 0.27)), 0.09, Rg1, 0.15 + (igu * 0.2), cfz, J.obj("q", (Object) (qfy * 0.82), "spin", (Object) (((J.t(igu % 2.0) ? -1.0 : 1.0) * tfx) * (1.0 + (igu * 0.5))), "vary", (Object) (0.1)));
				}
			}
			{
				double igv = 0.0;
				for (; igv < ((bigg3 ? 40.0 : 24.0)); igv++) {
					double agw = igv * 2.4;
					double dgx = (rfw * 0.38) * Math.sqrt(igv / 40.0);
					cell(gfu, Math.cos(agw) * dgx, -0.01, Math.sin(agw) * dgx, 0.2, 0.04, 0.2, INK, cfz, 1.0);
				}
			}
		}
		if (J.same(schoolfv, "blood")) {
			hoop(gfu, rfw, Wg4, Rg1, 0.35, cfz, J.obj("q", (Object) qfy));
			J.call(Sg8, (Object) ((bigg3 ? 14.0 : 9.0)), (Fn) a30 -> {
			double agy = J.dbl(a30, 0);
			double igz = J.dbl(a30, 1);
			double lh0 = 0.2 + (0.25 * (0.5 + (0.5 * Math.sin(tfx * 7.0 + igz))));
			gfu.push().ry(-agy).t(rfw + (lh0 / 2.0), 0.0, 0.0).box(Mat.of("mote"), lh0, 0.05, 0.08, J.look(hue(Rg1, 0.3), snap(cfz, 8.0), 0.95));
			gfu.d--;
			mote(gfu, Math.cos(agy) * rfw, 0.1 + (((tfx * 0.6 + J.rnd(igz)) % 1.0) * 1.0), Math.sin(agy) * rfw, 0.12, hue(Rg1, 0.2 + (J.rnd(igz) * 0.3)), cfz, (Mat) null);
			return null;
		});
			poly(gfu, rfw * 0.8, 3.0, 1.0, 0.06, Rg1, 0.2, cfz, J.obj("q", (Object) qfy, "spin", (Object) ((-tfx) * 0.6)));
		}
	}

	static void perform(Obj ah1, Cuboids gh2, double th3, Obj envh4, double kh5, Obj oh6, Arr Fh7, Obj camh8) {
		J.call(J.get(ah1, "cast"), gh2, (Object) th3, envh4, (Object) kh5, oh6, Fh7, camh8);
		if (((!(J.t(((String) (ah1.get("school"))))) || kh5 < 2.0) || J.EXTRA <= 0.0)) {
			return;
		}
		if (((((Fn) (ah1.get("lux")))) != null)) {
			J.call(J.get(ah1, "lux"), gh2, (Object) th3, envh4, (Object) kh5, oh6, Fh7, camh8);
		}
		double qh9 = (J.same(((String) (ah1.get("slot"))), "Left click") ? (kh5 > 2.0 ? 0.85 : 0.0) : (J.t(ah1.get("ult")) ? 1.5 + ((kh5 - 2.0) * 0.7) : 1.0 + ((kh5 - 2.0) * 0.4)));
		double Tha = (J.t(ah1.n("mark")) ? ah1.n("mark") : Math.min(2.0, ah1.n("dur") * 0.42));
		if ((!(J.t(qh9)) || ah1.n("mark") == 0.0)) {
			return;
		}
		double chb = xc(sm(th3, 0.0, 0.06, Tha, Tha + 0.4));
		if (chb > 0.05) {
			Arr s0hc = (((((Fn) (ah1.get("start")))) != null) ? ((Arr) (J.call(J.get(ah1, "start"), oh6, (Object) kh5))) : Arr.of(0.0, ah1.n("cz")));
			gh2.push().t(s0hc.n(0.0), 0.05, s0hc.n(1.0));
			crest(gh2, ((String) (ah1.get("school"))), qh9 * lerp(1.0, J.SZ, 0.5), th3, J.out(seg(th3, 0.0, 0.45)), chb, kh5);
			gh2.d--;
		}
	}

	static void plus(Cuboids ghd, double xhe, double yhf, double zhg, double shh, Arr khi, double p6) {
		double chj = Double.isNaN(p6) ? 1.0 : p6;
		double whk = shh * 0.34;
		cell(ghd, xhe, yhf, zhg, whk, shh, whk, khi, chj, 1.0);
		cell(ghd, xhe, yhf, zhg, shh, whk, whk, khi, chj, 1.0);
		cell(ghd, xhe, yhf, zhg, whk, whk, shh, khi, chj, 1.0);
	}

	static void mend(Cuboids ghl, double xhm, double zhn, double dtho, double nhp, Arr Rhq, double p6, double p7, double p8) {
		double seedhr = Double.isNaN(p6) ? 0.0 : p6;
		double shs = Double.isNaN(p7) ? 1.0 : p7;
		double y0ht = Double.isNaN(p8) ? 0.3 : p8;
		if ((dtho < 0.0 || dtho > 1.6)) {
			return;
		}
		{
			double ihu = 0.0;
			for (; ihu < nhp; ihu++) {
				double uhv = (dtho - (J.rnd(seedhr + ihu) * 0.4)) / (0.8 + (J.rnd(seedhr + ihu + 9.0) * 0.35));
				if ((uhv <= 0.0 || uhv >= 1.0)) {
					continue;
				}
				double ahw = (ihu / nhp) * TAU + J.rnd(seedhr + ihu + 4.0) + (uhv * 0.8);
				double rhx = 0.5 + (0.12 * Math.sin(uhv * 5.0 + ihu));
				plus(ghl, xhm + (Math.cos(ahw) * rhx), y0ht + (J.out(uhv) * 1.9), zhn + (Math.sin(ahw) * rhx), ((0.27 * shs) * Math.min(1.0, uhv * 6.0)) * (1.0 - (seg(uhv, 0.6, 1.0) * 0.6)), hue(Rhq, J.rnd(seedhr + ihu + 2.0) * 0.35), (uhv > 0.8 ? 0.6 : 1.0));
			}
		}
	}

	static Object glowOf(Object thy, Object timeshz, Object p2) {
		Object ki0 = p2 == null ? (Object) (4.0) : p2;
		Object hi1 = (Object) (0.0);
		Arr q31 = ((Arr) (timeshz));
		for (int i32 = 0; i32 < q31.size(); i32++) {
			Object xi2 = q31.at(i32);
			if (J.num(thy) >= J.num(xi2)) {
				hi1 = (Object) (Math.max(J.num(hi1), Math.exp((-(J.num(thy) - J.num(xi2))) * J.num(ki0))));
			}
		}
		return hi1;
	}

	static double healthOf(double ti3, double fromi4, Arr listi5) {
		return c01(J.num(listi5.reduce((Fn) a34 -> {
			double vi6 = J.dbl(a34, 0);
			Arr q33 = (Arr) (J.arg(a34, 1));
			double xi7 = q33.n(0);
			double ai8 = q33.n(1);
			return (Object) (vi6 + (ai8 * J.out(seg(ti3, xi7, xi7 + 0.35))));
		}, (Object) fromi4)));
	}

	static void healed(Cuboids gi9, Obj camia, Arr mib, double tic, double fromid, Arr listie, Arr Rif, double nig, double p8) {
		double seedih = Double.isNaN(p8) ? 0.0 : p8;
		Arr q35 = (Arr) (mib);
		double xii = q35.n(0);
		double zij = q35.n(1);
		double yawik = q35.n(2);
		String outfitil = ((String) (q35.at(3)));
		double nowim = healthOf(tic, fromid, listie);
		double wasin = healthOf(tic - 0.3, fromid, listie);
		double topip = J.max((Object) (0.01), listie.map((Fn) a36 -> {
			Arr qio = ((Arr) (J.arg(a36, 0)));
			return (Object) (qio.n(1.0));
		}));
		listie.forEach((Fn) a38 -> {
			Arr q37 = (Arr) (J.arg(a38, 0));
			double aiq = q37.n(0);
			double bir = q37.n(1);
			double jis = J.dbl(a38, 1);
			mend(gi9, xii, zij, tic - aiq, Math.max(2.0, Math.floor((nig * bir) / topip + .5)), Rif, seedih + (jis * 20.0), 0.7 + ((0.4 * bir) / topip), Double.NaN);
			return null;
		});
	}

	static Arr tipOf(double zit) {
		return Arr.of(0.45, 2.35, zit - 1.35);
	}

	static void planet(Cuboids giu, double riv, double idiw, double tix, double p4, double p5) {
		double ciy = Double.isNaN(p4) ? 1.0 : p4;
		double niz = Double.isNaN(p5) ? 3.0 : p5;
		Arr Lj0 = Arr.all("cosmic", "water", "gold", "nature", "gravity", "fire");
		Arr Rj1 = pal(((String) (Lj0.at(idiw % 6.0))));
		giu.push().ry(tix * (0.8 + (idiw * 0.13)));
		orb(giu, riv, niz, (Fn) a39 -> {
			double xj2 = J.dbl(a39, 0);
			double yj3 = J.dbl(a39, 1);
			double zj4 = J.dbl(a39, 2);
			double aj5 = J.dbl(a39, 3);
			double bj6 = J.dbl(a39, 4);
			double dj7 = J.dbl(a39, 5);
			double vj8 = (idiw % 3.0 == 0.0 ? 0.3 + (0.3 * Math.sin(bj6 * 1.9 + idiw)) : (idiw % 3.0 == 1.0 ? (J.rnd(aj5 * 3.1 + (bj6 * 5.7) + (dj7 * 7.3) + idiw) > 0.55 ? 0.55 : 0.18) : (J.rnd(aj5 * 2.1 + (bj6 * 8.7) + (dj7 * 3.3)) > 0.8 ? 0.65 : 0.32)));
			return J.obj("k", hue(Rj1, Math.max(0.0, vj8 - (yj3 * 0.12))), "c", (Object) (snap(ciy, 8.0)), "g", (Object) (0.95));
		});
		giu.d--;
		if (idiw % 3.0 == 0.0) {
			giu.push().rx(0.45).rz(0.25);
			hoop(giu, riv * 1.75, riv * 0.3, Rj1, 0.1, ciy, J.obj("step", (Object) (0.2), "spin", (Object) tix));
			hoop(giu, riv * 2.15, riv * 0.12, Rj1, 0.4, ciy, J.obj("step", (Object) (0.2), "spin", (Object) tix, "gap", (Object) (5.0)));
			giu.d--;
		}
		if (idiw % 3.0 == 1.0) {
			Arr pj9 = spot(riv * 1.9, tix * 3.0 + idiw, riv * 0.3);
			mote(giu, pj9.n(0.0), pj9.n(1.0), pj9.n(2.0), riv * 0.5, hue(pal("time"), 0.1), ciy, (Mat) null);
		}
	}

	static void glint(Cuboids gja, double xjb, double yjc, double zjd, double sje, Arr kjf, double p6, double p7) {
		double cjg = Double.isNaN(p6) ? 1.0 : p6;
		double rotjh = Double.isNaN(p7) ? 0.0 : p7;
		gja.push().t(xjb, yjc, zjd).rz(rotjh);
		cell(gja, 0.0, 0.0, 0.0, sje * 0.42, sje * 0.42, sje * 0.42, Arr.of(1.0, 1.0, 1.0), cjg, 1.0);
		cell(gja, 0.0, 0.0, 0.0, sje * 1.5, sje * 0.14, sje * 0.14, kjf, cjg, 1.0);
		cell(gja, 0.0, 0.0, 0.0, sje * 0.14, sje * 1.5, sje * 0.14, kjf, cjg, 1.0);
		cell(gja, 0.0, 0.0, 0.0, sje * 0.7, sje * 0.22, sje * 0.22, kjf, cjg, 1.0);
		cell(gja, 0.0, 0.0, 0.0, sje * 0.22, sje * 0.7, sje * 0.22, kjf, cjg, 1.0);
		gja.d--;
	}

	static void starDome(Cuboids gji, double njj, double tjk, double cjl, Arr Rjm, double p5) {
		double seedjn = Double.isNaN(p5) ? 0.0 : p5;
		{
			double ijo = 0.0;
			for (; ijo < njj; ijo++) {
				double ajp = J.rnd(seedjn + ijo) * TAU + (tjk * 0.03);
				double ejq = 0.12 + (J.rnd(seedjn + ijo + 40.0) * 1.2);
				double rjr = 25.0;
				double twjs = 0.6 + (0.4 * Math.sin(tjk * (2.0 + (J.rnd(ijo) * 4.0)) + (ijo * 3.0)));
				mote(gji, AIM.n(0.0) + ((Math.cos(ajp) * Math.cos(ejq)) * rjr), 1.0 + ((Math.sin(ejq) * rjr) * 0.8), AIM.n(1.0) + ((Math.sin(ajp) * Math.cos(ejq)) * rjr), (ijo % 9.0 == 0.0 ? 0.42 : 0.22) * twjs, hue(Rjm, J.rnd(ijo + 9.0) * 0.5), cjl, (Mat) null);
			}
		}
	}

	static void hole(Cuboids gjt, double sju, Arr Rjv, double p3, double p4) {
		double cjw = Double.isNaN(p3) ? 1.0 : p3;
		double wjx = Double.isNaN(p4) ? 0.06 : p4;
		cell(gjt, 0.0, 0.0, 0.0, sju * 0.97, sju * 0.97, sju * 0.97, INK, cjw, 1.0);
		double hjy = sju / 2.0;
		Arr q40 = Arr.of(-1.0, 1.0);
		for (int i41 = 0; i41 < q40.size(); i41++) {
			double ajz = q40.n(i41);
			Arr q42 = Arr.of(-1.0, 1.0);
			for (int i43 = 0; i43 < q42.size(); i43++) {
				double bk0 = q42.n(i43);
				cell(gjt, 0.0, ajz * hjy, bk0 * hjy, sju, wjx, wjx, hue(Rjv, (ajz > 0.0 ? 0.1 : 0.35)), cjw, 1.0);
				cell(gjt, ajz * hjy, 0.0, bk0 * hjy, wjx, sju, wjx, hue(Rjv, 0.25), cjw, 1.0);
				cell(gjt, ajz * hjy, bk0 * hjy, 0.0, wjx, wjx, sju, hue(Rjv, (bk0 > 0.0 ? 0.1 : 0.35)), cjw, 1.0);
			}
		}
	}

	static void tear(Cuboids gk1, double Lk2, double Wk3, double openk4, Arr Rk5, double tk6, double ck7, double p7, double p8) {
		double seedk8 = Double.isNaN(p7) ? 0.0 : p7;
		double nk9 = Double.isNaN(p8) ? 13.0 : p8;
		{
			double ika = 0.0;
			for (; ika < nk9; ika++) {
				double vkb = ((ika + 0.5) / nk9) * 2.0 - 1.0;
				double wkc = ((Math.max(0.0, 1.0 - (vkb * vkb)) * Wk3) * openk4) * (1.0 + (0.22 * Math.sin(ika * 2.7 + seedk8 + Math.floor(tk6 * 12.0))));
				double ykd = (vkb * Lk2) / 2.0;
				double jke = (J.rnd(ika + seedk8) - 0.5) * 0.12;
				double hkf = (Lk2 / nk9) * 1.04;
				if (wkc > 0.03) {
					cell(gk1, jke, ykd, 0.0, wkc, hkf, 0.06, INK, ck7, 1.0);
				}
				Arr q44 = Arr.of(-1.0, 1.0);
				for (int i45 = 0; i45 < q44.size(); i45++) {
					double skg = q44.n(i45);
					cell(gk1, jke + (skg * (wkc / 2.0 + 0.035)), ykd, 0.015, 0.07, hkf, 0.09, hue(Rk5, Math.abs(vkb) * 0.55 + ((1.0 - openk4) * 0.1)), ck7, 1.0);
				}
			}
		}
	}

	static void heart(Cuboids gkv, double rkw, Arr Rkx, double tky, double beatkz, double p5) {
		double cl0 = Double.isNaN(p5) ? 1.0 : p5;
		double sl1 = rkw / 5.2;
		Arr q50 = HEART;
		for (int i51 = 0; i51 < q50.size(); i51++) {
			Arr q52 = (Arr) (q50.at(i51));
			double xl2 = q52.n(0);
			double yl3 = q52.n(1);
			double zl4 = q52.n(2);
			double vl5 = Math.sin(xl2 * 1.3 + (yl3 * 0.9) + (zl4 * 2.1));
			boolean veinl6 = Math.abs(Math.sin(xl2 * 0.9 - (yl3 * 1.4) + 1.0) + Math.sin(zl4 * 1.7 + (yl3 * 0.6))) < 0.28;
			gkv.b(Mat.of("mote"), xl2 * sl1, yl3 * sl1, zl4 * sl1, sl1 * 1.02, sl1 * 1.02, sl1 * 1.02, J.look((veinl6 ? hue(Rkx, 0.1 + ((1.0 - beatkz) * 0.2)) : hue(Rkx, 0.5 - (beatkz * 0.22) - (yl3 * 0.025) + (vl5 > 0.6 ? 0.12 : 0.0))), snap(cl0, 8.0), (veinl6 ? 1.0 : 0.75 + (beatkz * 0.25))));
		}
		Arr q53 = Arr.all(Arr.of(-0.18, 0.0, 0.5, 0.2), Arr.of(0.16, 0.05, 0.42, 0.17), Arr.of(0.02, -0.14, 0.34, 0.14));
		for (int i54 = 0; i54 < q53.size(); i54++) {
			Arr q55 = (Arr) (q53.at(i54));
			double xl7 = q55.n(0);
			double zl8 = q55.n(1);
			double hl9 = q55.n(2);
			double wla = q55.n(3);
			{
				double jlb = 0.0;
				for (; jlb < 3.0; jlb++) {
					cell(gkv, (xl7 + ((xl7 * jlb) * 0.5)) * rkw, rkw * (0.72 + ((jlb * hl9) * 0.36)), zl8 * rkw, wla * rkw, (hl9 * rkw) * 0.38, wla * rkw, hue(Rkx, 0.35 + (jlb * 0.12)), cl0, Double.NaN);
				}
			}
		}
	}

	static void pool(Cuboids glc, double xld, double zle, double rlf, Arr Rlg, double tlh, double cli, double p7) {
		double seedlj = Double.isNaN(p7) ? 0.0 : p7;
		if ((rlf < 0.1 || cli <= 0.05)) {
			return;
		}
		double mlk = Math.floor(26.0 * rlf + .5);
		{
			double ill = 0.0;
			for (; ill < mlk; ill++) {
				double alm = ill * 2.4;
				double dln = rlf * Math.sqrt(ill / mlk);
				double wlo = 0.1 * Math.sin(alm * 5.0 + seedlj + (tlh * 1.5));
				cell(glc, xld + (Math.cos(alm) * (dln + (wlo * dln))), 0.022 + ((ill % 2.0) * 0.004), zle + (Math.sin(alm) * (dln + (wlo * dln))), 0.44, 0.02, 0.44, hue(Rlg, 0.66 + (0.13 * Math.sin(alm * 3.0 + (dln * 2.6) - (tlh * 1.4))) - (0.3 * Math.pow(Math.max(0.0, Math.sin(dln * 3.4 - (tlh * 6.0))), 8.0))), cli, 0.8);
			}
		}
		glc.push().t(xld, 0.04, zle);
		hoop(glc, rlf, 0.08, Rlg, 0.35, cli, J.obj("y", (Fn) a56 -> {
			double alp = J.dbl(a56, 0);
			return (Object) (0.0);
		}, "vary", (Object) (0.2)));
		glc.d--;
	}
}
