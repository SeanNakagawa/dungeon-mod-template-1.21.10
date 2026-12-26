package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class FallUp {
	static final double CZ = 5.8;
	static final double T0 = 0.55;
	static final double TS = 2.75;
	static final Arr RAD = Arr.of(1.6, 2.2, 2.9, 3.8);
	static final Arr UP = Arr.of(1.0, 1.5, 2.0, 2.7);

	private FallUp() {
	}

	static boolean inR(Arr f32d, double k32e) {
		return J.hypot(f32d.n(0.0) - Kit.AIM.n(0.0), f32d.n(1.0) - Kit.AIM.n(1.0)) < RAD.n(k32e) * J.SZ + 0.9;
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "fall-up", "school", "gravity", "slot", "G", "dur", (Object) (4.3), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "drop", "label", "Then", "list", Arr.all(Arr.all("slam", "They slam down"), Arr.all("side", "They fall sideways"), Arr.all("yoyo", "Up and down twice"))), J.obj("id", "edge", "label", "Edge", "list", Arr.all(Arr.all("rings", "Rings"), Arr.all("threads", "Rising threads"), Arr.all("lens", "Bent light")))), "cast", (Fn) a567 -> {
			Cuboids g32f = ((Cuboids) (J.arg(a567, 0)));
			double t32g = J.dbl(a567, 1);
			Obj env32h = ((Obj) (J.arg(a567, 2)));
			double k32i = J.dbl(a567, 3);
			Obj o32j = ((Obj) (J.arg(a567, 4)));
			Arr F32k = ((Arr) (J.arg(a567, 5)));
			Arr R32l = Kit.pal("gravity");
			double S32m = Math.sqrt(J.SZ);
			double r32n = RAD.n(k32i) * J.SZ;
			double X32o = Kit.AIM.n(0.0);
			double Z32p = Kit.AIM.n(1.0);
			double fall32q = J.in2(Kit.seg(t32g, TS, TS + 0.12));
			double lift32r = J.io(Kit.seg(t32g, T0, T0 + 1.0)) * (1.0 - fall32q);
			double dt32s = t32g - TS - 0.12;
			double on32t = Kit.sm(t32g, T0 - 0.2, T0 + 0.2, TS, TS + 0.12);
			if (k32i > 1.0) {
			}
			if (on32t > 0.0) {
			}
			{
				double i32u = 0.0;
				for (; i32u < 3.0 + k32i; i32u++) {
					double v32v = (t32g * 0.55 + (i32u / (3.0 + k32i))) % 1.0;
					double y32w = (J.same(((String) (o32j.get("edge"))), "threads") ? 0.05 : (v32v * (1.6 + (k32i * 0.7))) * on32t);
					if ((on32t > 0.0 && !J.same(((String) (o32j.get("edge"))), "lens"))) {
						g32f.push().t(X32o, y32w + 0.04, Z32p);
						Kit.hoop(g32f, r32n * (1.0 - (v32v * 0.25)), 0.09, R32l, 0.1 + (v32v * 0.7), (on32t * (1.0 - v32v)) * (k32i > 0.0 ? 1.0 : 0.8), J.obj("spin", (Object) (t32g * (J.t(i32u % 2.0) ? 1.0 : -1.0))));
						g32f.d--;
					}
				}
			}
			if (on32t > 0.0) {
				g32f.push().t(X32o, 0.04, Z32p);
				Kit.hoop(g32f, r32n, 0.12, R32l, 0.1, on32t, (Obj) null);
				if (k32i > 0.0) {
					Kit.hoop(g32f, r32n * 0.55, 0.08, R32l, 0.4, on32t, J.obj("gap", (Object) (4.0), "spin", (Object) (-t32g)));
				}
				g32f.d--;
			}
			if (J.same(((String) (o32j.get("edge"))), "threads")) {
				{
					double i32x = 0.0;
					for (; i32x < Kit.nn(16.0 + (k32i * 10.0)); i32x++) {
						double a32y = i32x * 2.4;
						double d32z = r32n * (J.t(i32x % 2.0) ? 1.0 : Math.sqrt(J.rnd(i32x)));
						double v330 = (t32g * 0.8 + J.rnd(i32x)) % 1.0;
						double h331 = 0.5 + (J.rnd(i32x + 2.0) * 0.8);
						Kit.cell(g32f, X32o + (Math.cos(a32y) * d32z), v330 * (2.0 + (k32i * 0.7)), Z32p + (Math.sin(a32y) * d32z), 0.06, h331, 0.06, Kit.hue(R32l, 0.1 + (v330 * 0.7)), on32t * (1.0 - v330), Double.NaN);
					}
				}
			}
			if (J.same(((String) (o32j.get("edge"))), "lens")) {
				{
					double j332 = 0.0;
					for (; j332 < 7.0 + (k32i * 2.0); j332++) {
						double y333 = j332 * 0.38;
						double w334 = 1.0 + (0.1 * Math.sin(j332 * 1.1 + (t32g * 5.0)));
						g32f.push().t(X32o, y333, Z32p);
						Kit.hoop(g32f, r32n * w334, 0.06, R32l, 0.15 + (j332 * 0.06), on32t * (0.7 - (j332 * 0.05)), J.obj("gap", (Object) (2.0), "spin", (Object) (j332 * 0.3 + (t32g * 0.6)), "h", (Object) (0.1)));
						g32f.d--;
					}
				}
			}
			if (k32i > 1.0) {
				double M335 = Math.ceil(r32n);
				{
					double x336 = -M335;
					for (; x336 < M335; x336++) {
						{
							double z337 = -M335;
							for (; z337 < M335; z337++) {
								double d338 = J.hypot(x336 + 0.5, z337 + 0.5);
								double id339 = x336 * 13.0 + (z337 * 29.0);
								if ((d338 > r32n - 0.3 || J.rnd(id339) > ((k32i > 2.0 ? 0.5 : 0.36)))) {
									continue;
								}
								double wx33a = X32o + x336;
								double wz33b = Z32p + z337;
								double h33c = (lift32r * (0.35 + (J.rnd(id339 + 4.0) * (0.7 + (k32i * 0.45))))) * S32m;
								Kit.popTile(g32f, wx33a, wz33b, h33c, (Math.sin(t32g * 0.9 + id339) * 0.5) * lift32r, (Math.cos(t32g * 0.8 + (id339 * 2.0)) * 0.5) * lift32r);
								if (h33c > 0.05) {
									g32f.push().t(wx33a + 0.5, 0.05, wz33b + 0.5);
									Kit.cell(g32f, 0.0, 0.0, 0.0, 0.8, 0.04, 0.8, Kit.hue(R32l, 0.85), 0.8 * lift32r, Double.NaN);
									g32f.d--;
								}
							}
						}
					}
				}
			}
			{
				double i33d = 0.0;
				for (; i33d < Kit.nn(12.0 + (k32i * 14.0)); i33d++) {
					double a33e = i33d * 2.4;
					double d33f = r32n * Math.sqrt(J.rnd(i33d + 3.0));
					double top33g = (1.0 + (J.rnd(i33d) * (1.4 + (k32i * 0.7)))) * S32m;
					double y33h = 0.06 + (lift32r * top33g) + ((Math.sin(t32g * 2.0 + i33d) * 0.08) * lift32r);
					double s33i = Kit.rr(i33d, 0.08, 0.2 + (k32i * 0.02));
					g32f.push().t(X32o + (Math.cos(a33e + ((t32g * 0.15) * lift32r)) * d33f), y33h, Z32p + (Math.sin(a33e + ((t32g * 0.15) * lift32r)) * d33f)).ry(t32g + i33d).rx((t32g * 0.8) * lift32r + i33d);
					if ((t32g > T0 - 0.2 && dt32s < 0.7)) {
						if (J.t(i33d % 3.0)) {
							g32f.box(Mat.of("mote"), s33i, s33i, s33i, J.look(Kit.hue(R32l, J.rnd(i33d + 8.0) * 0.7), (dt32s > 0.0 ? Kit.snap(1.0 - (dt32s / 0.7), 8.0) : 1.0), 0.9));
						} else {
							g32f.box(Mat.of("stone"), s33i * 1.3, s33i, s33i * 1.2, J.look(null, (dt32s > 0.3 ? 0.5 : 1.0), 0.0));
						}
					}
					g32f.d--;
				}
			}
			if ((k32i == 3.0 && on32t > 0.0)) {
				{
					double q33j = 0.0;
					for (; q33j < 2.0; q33j++) {
						double m33k = 11.0 + (q33j * 4.0);
						{
							double i33l = 0.0;
							for (; i33l < m33k; i33l++) {
								double a33m = (i33l / m33k) * Kit.TAU + (t32g * (J.t(q33j) ? -0.9 : 1.2));
								double d33n = r32n * (1.12 + (q33j * 0.16));
								double y33o = (1.0 + (q33j * 1.35)) * lift32r + (Math.sin(a33m * 2.0 + (t32g * 2.0)) * 0.2);
								double s33p = Kit.rr(i33l + (q33j * 20.0), 0.22, 0.42) * Math.min(1.0, J.EXTRA);
								g32f.push().t(X32o + (Math.cos(a33m) * d33n), y33o, Z32p + (Math.sin(a33m) * d33n)).ry(a33m + t32g).rx(i33l);
								g32f.box((J.t(i33l % 3.0) ? Mat.of("stone") : Mat.of("mote")), s33p, s33p * 0.8, s33p, J.look((J.t(i33l % 3.0) ? J.EMPTY : J.obj("k", Kit.hue(R32l, 0.15), "g", (Object) (1.0)))));
								g32f.d--;
							}
						}
					}
				}
			}
			if (dt32s > 0.0) {
				double n33q = 1.0 + ((k32i > 0.0) ? 1.0 : 0.0) + ((k32i > 2.0) ? 1.0 : 0.0);
				{
					double q33r = 0.0;
					for (; q33r < n33q; q33r++) {
						double u33s = (dt32s - (q33r * 0.1)) / 0.6;
						if ((u33s > 0.0 && u33s < 1.0)) {
							g32f.push().t(X32o, 0.08, Z32p);
							Kit.hoop(g32f, J.out(u33s) * (r32n + 0.8 + (k32i * 0.7)), 0.18, R32l, u33s * 0.8, 1.0 - u33s, J.obj("h", (Object) (0.1), "step", (Object) (0.32)));
							g32f.d--;
						}
					}
				}
				if ((k32i > 1.0 && dt32s < 0.5)) {
					double w33t = dt32s * 11.0;
					{
						double x33u = -7.0;
						for (; x33u < 7.0; x33u++) {
							{
								double z33v = -7.0;
								for (; z33v < 7.0; z33v++) {
									double d33w = J.hypot(x33u + 0.5, z33v + 0.5);
									double h33x = Math.max(0.0, 0.4 - (Math.abs(d33w - w33t) * 0.4)) * (1.0 - (dt32s * 1.6));
									if ((h33x > 0.05 && d33w < r32n + 2.4)) {
										Kit.popTile(g32f, X32o + x33u, Z32p + z33v, h33x, Double.NaN, Double.NaN);
									}
								}
							}
						}
					}
				}
				if (k32i == 0.0) {
					Kit.burst(g32f, X32o, 0.2, Z32p, dt32s, 0.4, 10.0, 1.6, 0.16, R32l, 5.0, 0.3);
				}
				F32k.forEach((Fn) a566 -> {
				Arr f33y = ((Arr) (J.arg(a566, 0)));
				double i33z = J.dbl(a566, 1);
				if (inR(f33y, k32i)) {
					Kit.burst(g32f, f33y.n(0.0), 0.2, f33y.n(1.0), dt32s, 0.4, 7.0 + (k32i * 3.0), 1.0, 0.17, R32l, i33z * 9.0, 0.5);
				}
				return null;
			});
				{
					double i340 = 0.0;
					for (; i340 < 6.0 + (k32i * 3.0); i340++) {
						double a341 = i340 * 2.4;
						Kit.puff(g32f, X32o + ((Math.cos(a341) * r32n) * (0.7 + (dt32s * 0.8))), 0.2, Z32p + ((Math.sin(a341) * r32n) * (0.7 + (dt32s * 0.8))), 0.45, dt32s, 0.7, (Arr) null);
					}
				}
			}
			double tu342 = J.io(Kit.seg(t32g, 0.15, T0 + 0.3));
			double dn343 = J.in2(Kit.seg(t32g, TS - 0.12, TS + 0.06));
			double rc344 = J.io(Kit.seg(t32g, 3.4, 3.9));
			return null;
		}));
	}
}
