package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Whirlseed {
	static final double CZ = 5.0;
	static final Arr SHOT = Arr.of(0.28, 0.84, 1.4);
	static final double FLY = 0.46;
	static final Arr C = Arr.of(1.0, 1.0, 2.0, 3.0);
	static final Obj SPROUT = J.obj("daisy", (Fn) a350 -> {
		Cuboids g213 = ((Cuboids) (J.arg(a350, 0)));
		double h214 = J.dbl(a350, 1);
		double q215 = J.dbl(a350, 2);
		double t216 = J.dbl(a350, 3);
		double i217 = J.dbl(a350, 4);
		double k218 = J.dbl(a350, 5);
		Arr P219 = Kit.pal("rose");
		Arr G21a = Kit.pal("nature");
		stalk(g213, h214, q215, G21a);
		double o21b = J.back(Kit.seg(q215, 0.55, 1.0));
		g213.push().t(0.0, h214 * q215, 0.0).rz(Math.sin(t216 * 3.0 + i217) * 0.12);
		{
			double a21c = 0.0;
			for (; a21c < 7.0; a21c++) {
				g213.push().ry((a21c / 7.0) * Kit.TAU).t(0.17 * o21b, 0.02, 0.0).rz(0.35).box(Mat.of("mote"), 0.24 * o21b, 0.05, 0.13, J.look(Kit.hue(P219, 0.02 + ((a21c % 2.0) * 0.2)), 1.0, 0.95));
				g213.d--;
			}
		}
		Kit.cell(g213, 0.0, 0.05, 0.0, 0.16 * o21b, 0.1, 0.16 * o21b, ((Arr) (Kit.pal("gold").at(1.0))), Double.NaN, Double.NaN);
		g213.d--;
		return null;
	}, "fern", (Fn) a353 -> {
		Cuboids g21d = ((Cuboids) (J.arg(a353, 0)));
		double h21e = J.dbl(a353, 1);
		double q21f = J.dbl(a353, 2);
		double t21g = J.dbl(a353, 3);
		double i21h = J.dbl(a353, 4);
		Arr G21i = Kit.pal("nature");
		{
			double a21j = 0.0;
			for (; a21j < 5.0; a21j++) {
				g21d.push().ry((a21j / 5.0) * Kit.TAU + i21h);
				double y21k = 0.0;
				double z21l = 0.0;
				{
					double j21m = 0.0;
					for (; j21m < 6.0; j21m++) {
						double u21n = j21m / 6.0;
						if (u21n > q21f) {
							break;
						}
						double an21o = 0.25 + (u21n * 1.5) + (Math.sin(t21g * 2.5 + a21j) * 0.05);
						double L21p = h21e * 0.3;
						g21d.push().t(0.0, y21k, z21l).rx(an21o);
						Kit.cell(g21d, 0.0, L21p / 2.0, 0.0, 0.05, L21p, 0.05, Kit.hue(G21i, 0.5), 1.0, 0.8);
						Arr q351 = Arr.of(-1.0, 1.0);
						for (int i352 = 0; i352 < q351.size(); i352++) {
							double s21q = q351.n(i352);
							Kit.cell(g21d, (s21q * 0.11) * (1.0 - (u21n * 0.6)), L21p * 0.6, 0.0, 0.2 * (1.0 - (u21n * 0.6)), 0.05, 0.09, Kit.hue(G21i, 0.25 + (u21n * 0.2)), 1.0, 0.85);
						}
						g21d.d--;
						y21k += Math.cos(an21o) * L21p;
						z21l += Math.sin(an21o) * L21p;
					}
				}
				g21d.d--;
			}
		}
		return null;
	}, "puffball", (Fn) a354 -> {
		Cuboids g21r = ((Cuboids) (J.arg(a354, 0)));
		double h21s = J.dbl(a354, 1);
		double q21t = J.dbl(a354, 2);
		double t21u = J.dbl(a354, 3);
		double i21v = J.dbl(a354, 4);
		Arr G21w = Kit.pal("nature");
		Arr S21x = Kit.pal("gold");
		stalk(g21r, h21s * 0.8, q21t, G21w);
		g21r.push().t(0.0, (h21s * 0.8) * q21t + 0.12, 0.0).ry(t21u);
		{
			double a21y = 0.0;
			for (; a21y < 14.0; a21y++) {
				double y21z = 1.0 - ((2.0 * (a21y + 0.5)) / 14.0);
				double r220 = Math.sqrt(1.0 - (y21z * y21z));
				double e221 = 0.24 * J.back(Kit.seg(q21t, 0.5, 1.0));
				Kit.mote(g21r, (Math.cos(a21y * 2.4) * r220) * e221, y21z * e221, (Math.sin(a21y * 2.4) * r220) * e221, 0.1, Kit.hue(S21x, 0.05 + ((a21y % 3.0) * 0.12)), Double.NaN, (Mat) null);
			}
		}
		g21r.d--;
		return null;
	});

	private Whirlseed() {
	}

	static Arr to(double n210, double j211, Arr F212) {
		return ((Arr) (F212.at((n210 * 2.0 + j211) % F212.size())));
	}

	static void stalk(Cuboids g222, double h223, double q224, Arr G225) {
		{
			double j226 = 0.0;
			for (; j226 < 4.0; j226++) {
				double u227 = j226 / 4.0;
				if (u227 > q224) {
					break;
				}
				Kit.cell(g222, Math.sin(j226 * 2.0) * 0.03, (u227 + 0.125) * h223, 0.0, 0.07, h223 / 4.0 + 0.02, 0.07, Kit.hue(G225, 0.45), 1.0, 0.8);
				if ((j226 == 1.0 || j226 == 2.0)) {
					g222.push().t(0.0, u227 * h223, 0.0).ry(j226 * 2.2).rz(0.5);
					Kit.cell(g222, 0.14, 0.0, 0.0, 0.22 * q224, 0.05, 0.12, Kit.hue(G225, 0.3), 1.0, 0.85);
					g222.d--;
				}
			}
		}
	}

	static void winged(Cuboids g228, Arr p229, double a22a, double s22b, Arr R22c, double p5) {
		double c22d = Double.isNaN(p5) ? 1.0 : p5;
		g228.push().t(p229.n(0.0), p229.n(1.0), p229.n(2.0)).rz(0.18).ry(a22a).sc(s22b);
		Kit.cell(g228, 0.0, 0.0, 0.0, 0.17, 0.13, 0.17, Kit.hue(R22c, 0.75), c22d, 0.6);
		Kit.cell(g228, 0.2, 0.02, 0.0, 0.28, 0.05, 0.15, Kit.hue(R22c, 0.3), c22d, Double.NaN);
		Kit.cell(g228, 0.46, 0.03, 0.03, 0.28, 0.05, 0.24, Kit.hue(R22c, 0.12), c22d, Double.NaN);
		Kit.cell(g228, 0.7, 0.04, 0.04, 0.24, 0.05, 0.2, Kit.hue(R22c, 0.02), c22d, Double.NaN);
		g228.d--;
		Arr q355 = Arr.all(Arr.of(-0.7, 0.35), Arr.of(-1.4, 0.2));
		for (int i356 = 0; i356 < q355.size(); i356++) {
			Arr q357 = (Arr) (q355.at(i356));
			double d22e = q357.n(0);
			double q22f = q357.n(1);
			g228.push().t(p229.n(0.0), p229.n(1.0), p229.n(2.0)).rz(0.18).ry(a22a + d22e).sc(s22b);
			Kit.cell(g228, 0.46, 0.02, 0.0, 0.62, 0.04, 0.2, Kit.hue(R22c, 0.25), c22d * q22f, Double.NaN);
			g228.d--;
		}
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "whirlseed", "school", "nature", "slot", "Left click", "dur", (Object) (3.7), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "fly", "label", "Flight", "list", Arr.all(Arr.all("skim", "Skims flat"), Arr.all("drop", "Drops from above"), Arr.all("curl", "Curls in"))), J.obj("id", "plant", "label", "Plant", "list", Arr.all(Arr.all("daisy", "Daisy"), Arr.all("fern", "Fern"), Arr.all("puffball", "Puffball")))), "hits", (Fn) a362 -> {
			double k22g = J.dbl(a362, 0);
			Arr F22h = ((Arr) (J.arg(a362, 1)));
			return F22h.map((Fn) a361 -> {
				Arr f22i = ((Arr) (J.arg(a361, 0)));
				return SHOT.flatMap((Fn) a360 -> {
					double s22j = J.dbl(a360, 0);
					double n22k = J.dbl(a360, 1);
					return J.from(J.obj("length", (Object) (C.n(k22g))), (Fn) a358 -> {
						Object _22l = J.arg(a358, 0);
						double j22m = J.dbl(a358, 1);
						return (Object) ((J.eq(to(n22k, j22m, F22h), f22i) ? s22j + FLY + (j22m * 0.05) : -1.0));
					}).filter((Fn) a359 -> {
						double x22n = J.dbl(a359, 0);
						return (Object) (x22n >= 0.0);
					});
				});
			});
		}, "cast", (Fn) a367 -> {
			Cuboids g22o = ((Cuboids) (J.arg(a367, 0)));
			double t22p = J.dbl(a367, 1);
			Obj env22q = ((Obj) (J.arg(a367, 2)));
			double k22r = J.dbl(a367, 3);
			Obj o22s = ((Obj) (J.arg(a367, 4)));
			Arr F22t = ((Arr) (J.arg(a367, 5)));
			Arr R22u = Kit.pal("nature");
			double S22v = Math.sqrt(J.SZ);
			Arr A22w = Kit.tipOf(CZ);
			J.shots(SHOT, (Fn) a364 -> {
				double s22x = J.dbl(a364, 0);
				double n22y = J.dbl(a364, 1);
				{
					double j22z = 0.0;
					for (; j22z < C.n(k22r); j22z++) {
						Arr f230 = to(n22y, j22z, F22t);
						double s0231 = s22x + (j22z * 0.05);
						double u232 = (t22p - s0231) / FLY;
						double side233 = (J.t((n22y + j22z) % 2.0) ? 1.0 : -1.0);
						Fn P238 = (Fn) a363 -> {
					double v234 = J.dbl(a363, 0);
					double x235 = Kit.lerp(A22w.n(0.0), f230.n(0.0), v234);
					double z236 = Kit.lerp(A22w.n(2.0), f230.n(1.0) + 0.3, v234);
					double w237 = Math.sin(v234 * Kit.PI);
					return (J.same(((String) (o22s.get("fly"))), "drop") ? Arr.of(x235, Kit.lerp(A22w.n(1.0), 1.9, v234) + (w237 * 2.4), z236) : (J.same(((String) (o22s.get("fly"))), "curl") ? Arr.of(x235 + ((side233 * w237) * 2.0), Kit.lerp(A22w.n(1.0), 1.2, v234) + (w237 * 0.3), z236 - (w237 * 0.8)) : Arr.of(x235, Kit.lerp(A22w.n(1.0), 1.1, v234) - (w237 * 0.3), z236)));
				};
						if ((u232 > 0.0 && u232 < 1.0)) {
							Arr p239 = ((Arr) (J.call(P238, (Object) u232)));
							winged(g22o, p239, t22p * 30.0, (0.85 + (k22r * 0.08)) * S22v, R22u, Double.NaN);
							double m23a = Math.floor((2.0 + (k22r * 3.0)) * J.TRAIL + .5);
							{
								double q23b = 1.0;
								for (; q23b <= m23a; q23b++) {
									double v23c = u232 - (q23b * 0.028);
									if (v23c < 0.0) {
										break;
									}
									Arr w23d = ((Arr) (J.call(P238, (Object) v23c)));
									double a23e = t22p * 30.0 - (q23b * 0.9);
									Kit.mote(g22o, w23d.n(0.0) + ((Math.cos(a23e) * 0.3) * S22v), w23d.n(1.0), w23d.n(2.0) + ((Math.sin(a23e) * 0.3) * S22v), 0.1 * (1.0 - (q23b / (m23a + 1.0))), Kit.hue(R22u, 0.1 + ((q23b / m23a) * 0.6)), 0.9, (Mat) null);
								}
							}
						}
						double dt23f = t22p - s0231 - FLY;
						if (dt23f < 0.0) {
							continue;
						}
						double q23g = J.back(Kit.seg(dt23f, 0.0, 0.22), 1.4);
						double life23h = 0.75 + (k22r * 0.12);
						double gone23i = Kit.seg(dt23f, life23h, life23h + 0.3);
						double h23j = (0.55 + (k22r * 0.13)) * S22v;
						Kit.burst(g22o, f230.n(0.0), 1.2, f230.n(1.0) + 0.25, dt23f, 0.28, 5.0 + (k22r * 2.0), 0.5, 0.12, R22u, n22y * 11.0 + j22z, Double.NaN);
						if ((q23g > 0.0 && gone23i < 1.0)) {
							g22o.push().t(f230.n(0.0) + ((j22z - 0.5) * 0.12), 1.86, f230.n(1.0)).sc(1.0, 1.0 - gone23i, 1.0).rz((gone23i * 0.8) * side233);
							J.call(J.idx(SPROUT, ((String) (o22s.get("plant")))), g22o, (Object) h23j, (Object) (Kit.c01(q23g)), (Object) t22p, (Object) (n22y + j22z), (Object) k22r);
							g22o.d--;
						}
						if (((gone23i > 0.0 && gone23i < 1.0) || (dt23f > life23h && dt23f < life23h + 0.8))) {
							{
								double q223k = 0.0;
								for (; q223k < ((k22r == 3.0 ? Kit.nn(9.0) : 3.0)); q223k++) {
									double v23l = (dt23f - life23h) / 0.8;
									double a23m = q223k * 2.4 + n22y;
									if ((v23l > 0.0 && v23l < 1.0)) {
										Kit.flake(g22o, f230.n(0.0) + ((Math.cos(a23m) * v23l) * 1.1), 1.9 + (h23j * 0.6) + (v23l * 0.5) - ((v23l * v23l) * 1.6), f230.n(1.0) + ((Math.sin(a23m) * v23l) * 1.1), a23m + (t22p * 6.0), t22p * 5.0 + q223k, 0.14, Kit.hue((k22r == 3.0 ? R22u : Kit.pal("rose")), 0.1 + (J.rnd(q223k) * 0.5)), 1.0 - (v23l * 0.6), Double.NaN, Double.NaN);
									}
								}
							}
						}
					}
				}
				return null;
			});
			double th23n = 0.0;
			Arr q365 = SHOT;
			for (int i366 = 0; i366 < q365.size(); i366++) {
				double s23o = q365.n(i366);
				double q23p = t22p - s23o;
				if ((q23p > -0.2 && q23p < 0.3)) {
					th23n = (q23p < 0.0 ? (-0.6) * Kit.seg(q23p, -0.2, -0.03) : 1.0 - Kit.seg(q23p, 0.05, 0.3));
				}
			}
			return null;
		}));
	}
}
