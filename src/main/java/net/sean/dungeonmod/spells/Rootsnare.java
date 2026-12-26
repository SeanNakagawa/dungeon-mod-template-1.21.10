package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Rootsnare {
	static final double CZ = 5.6;
	static final Arr N = Arr.of(1.0, 3.0, 5.0, 5.0);
	static final Arr ST = Arr.of(2.0, 2.0, 3.0, 4.0);
	static final double TB = 2.15;

	private Rootsnare() {
	}

	static double arrive(double izs) {
		return 0.55 + (izs * 0.07);
	}

	static void flower(Cuboids gzt, double xzu, double yzv, double zzw, double szx, double openzy, Arr Rzz, double c100, double p8) {
		double spin101 = Double.isNaN(p8) ? 0.0 : p8;
		gzt.push().t(xzu, yzv, zzw).ry(spin101).sc(szx);
		{
			double i102 = 0.0;
			for (; i102 < 6.0; i102++) {
				gzt.push().ry((i102 / 6.0) * Kit.TAU).rx(-openzy);
				Kit.slab(gzt, 0.0, 0.2, 0.0, 0.24, 0.34, 0.07, Rzz, 0.38, c100, Double.NaN);
				Kit.slab(gzt, 0.0, 0.42, 0.0, 0.15, 0.14, 0.07, Rzz, 0.12, c100, Double.NaN);
				gzt.d--;
			}
		}
		Kit.slab(gzt, 0.0, 0.1, 0.0, 0.18, 0.18, 0.18, Kit.pal("gold"), 0.1, c100, 1.0);
		gzt.d--;
	}

	static void shroom(Cuboids g103, double x104, double z105, double h106, Arr R107, double q108, double t109, double i10a) {
		double e10b = J.back(q108, 2.4);
		if (e10b <= 0.0) {
			return;
		}
		double s10c = h106 * J.SZ;
		double dip10d = Math.sin(t109 * 4.0 + i10a) * 0.03;
		g103.push().t(x104, 0.0, z105).rz((J.rnd(i10a) - 0.5) * 0.4).sc(e10b);
		Kit.slab(g103, 0.0, s10c * 0.32, 0.0, s10c * 0.2, s10c * 0.64, s10c * 0.2, Kit.pal("ash"), 0.1, 0.9, 0.5);
		Kit.slab(g103, 0.0, s10c * 0.72 + dip10d, 0.0, s10c * 0.8, s10c * 0.2, s10c * 0.8, R107, 0.5, 0.85, Double.NaN);
		Kit.slab(g103, 0.0, s10c * 0.88 + dip10d, 0.0, s10c * 0.54, s10c * 0.18, s10c * 0.54, R107, 0.3, 0.85, Double.NaN);
		Arr q150 = Arr.all(Arr.of(0.2, 0.1), Arr.of(-0.18, -0.14), Arr.of(0.02, 0.22));
		for (int i151 = 0; i151 < q150.size(); i151++) {
			Arr q152 = (Arr) (q150.at(i151));
			double a10e = q152.n(0);
			double b10f = q152.n(1);
			Kit.slab(g103, a10e * s10c, s10c * 0.98 + dip10d, b10f * s10c, s10c * 0.14, 0.05, s10c * 0.14, R107, 0.0, 1.0, 1.0);
		}
		g103.d--;
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "rootsnare", "slot", "Right click", "dur", (Object) (3.7), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "plant", "label", "Plant", "list", Arr.all(Arr.all("vine", "Vines"), Arr.all("bramble", "Brambles"), Arr.all("shroom", "Mushrooms"))), J.obj("id", "bloom", "label", "Ends in", "list", Arr.all(Arr.all("petals", "Petals"), Arr.all("spores", "Spores"), Arr.all("fireflies", "Fireflies")))), "hits", (Fn) a154 -> {
			double k10g = J.dbl(a154, 0);
			Arr F10h = ((Arr) (J.arg(a154, 1)));
			return F10h.map((Fn) a153 -> {
				Arr f10i = ((Arr) (J.arg(a153, 0)));
				double i10j = J.dbl(a153, 1);
				return (i10j < N.n(k10g) ? Arr.of(arrive(i10j) + 0.06, TB) : new Arr());
			});
		}, "cast", (Fn) a162 -> {
			Cuboids g10k = ((Cuboids) (J.arg(a162, 0)));
			double t10l = J.dbl(a162, 1);
			Obj env10m = ((Obj) (J.arg(a162, 2)));
			double k10n = J.dbl(a162, 3);
			Obj o10o = ((Obj) (J.arg(a162, 4)));
			Arr F10p = ((Arr) (J.arg(a162, 5)));
			boolean br10q = J.same(((String) (o10o.get("plant"))), "bramble");
			Arr R10r = Kit.pal((br10q ? "bramble" : "nature"));
			Arr G10s = Kit.pal("nature");
			Arr P10t = Kit.pal((br10q ? "steel" : "rose"));
			double fade10u = Kit.seg(t10l, 2.7, 3.4);
			double sq10v = J.io(Kit.seg(t10l, 1.85, TB)) * (1.0 - Kit.seg(t10l, TB, TB + 0.1));
			double S10w = Math.sqrt(J.SZ);
			if (k10n == 3.0) {
				double r010x = 3.6 * J.SZ;
				{
					double i10y = 0.0;
					for (; i10y < Kit.nn(150.0); i10y++) {
						double a10z = J.rnd(i10y) * Kit.TAU;
						double r110 = r010x * Math.sqrt(J.rnd(i10y + 9.0));
						double q111 = J.back(Kit.seg(t10l, 0.6 + (r110 * 0.14), 0.8 + (r110 * 0.14))) * (1.0 - Kit.seg(t10l, 2.8 + (J.rnd(i10y) * 0.3), 3.3 + (J.rnd(i10y) * 0.3)));
						if (q111 > 0.0) {
							double h112 = Kit.rr(i10y, 0.14, 0.42) * q111;
							g10k.b(Mat.of("mote"), Kit.AIM.n(0.0) + (Math.cos(a10z) * r110), h112 / 2.0, Kit.AIM.n(1.0) + (Math.sin(a10z) * r110), 0.07, Kit.snap(h112, Double.NaN), 0.07, J.look(Kit.hue(G10s, 0.3 + (J.rnd(i10y + 3.0) * 0.5)), 1.0, 0.7));
						}
					}
				}
			}
			F10p.slice(0.0, N.n(k10n)).forEach((Fn) a158 -> {
				Arr f113 = ((Arr) (J.arg(a158, 0)));
				double i114 = J.dbl(a158, 1);
				double A115 = arrive(i114);
				double run116 = Kit.seg(t10l, 0.16 + (i114 * 0.02), A115);
				double side117 = (J.t(i114 % 2.0) ? 1.0 : -1.0);
				double L118 = J.hypot(f113.n(0.0), CZ - 0.7 - f113.n(1.0));
				double m119 = Math.floor(L118 / 0.24 + .5);
				Fn at11b = (Fn) a155 -> {
					double u11a = J.dbl(a155, 0);
					return Arr.of(Kit.lerp(0.0, f113.n(0.0), u11a) + ((Math.sin(u11a * 9.0 + i114) * 0.28) * Math.sin(u11a * Kit.PI)), Kit.lerp(CZ - 0.7, f113.n(1.0), u11a));
				};
				{
					double j11c = 0.0;
					for (; j11c < m119; j11c++) {
						double u11d = j11c / m119;
						if (u11d > run116) {
							break;
						}
						Arr p11e = ((Arr) (J.call(at11b, (Object) u11d)));
						Arr n11f = ((Arr) (J.call(at11b, (Object) (u11d + (1.0 / m119)))));
						double young11g = Kit.c01((run116 - u11d) * 8.0);
						double c11h = 1.0 - Kit.seg(fade10u, u11d * 0.6, u11d * 0.6 + 0.4);
						if (c11h <= 0.0) {
							continue;
						}
						Kit.glowRod(g10k, Arr.of(p11e.n(0.0), 0.05 + (0.06 * Math.pow(Math.sin(j11c), 2.0)), p11e.n(1.0)), Arr.of(n11f.n(0.0), 0.05 + (0.06 * Math.pow(Math.sin(j11c + 1.0), 2.0)), n11f.n(1.0)), (0.09 + (k10n * 0.015)) * S10w, R10r, 0.75 - ((1.0 - young11g) * 0.6), c11h);
						if ((j11c % 3.0 == 0.0 && k10n > 0.0)) {
							double s11i = (J.t(j11c % 2.0) ? 1.0 : -1.0);
							g10k.push().t(p11e.n(0.0) + (s11i * 0.12), 0.12 * young11g, p11e.n(1.0)).ry(j11c).rz(s11i * 0.5).box(Mat.of("mote"), 0.2 * young11g, 0.05, 0.12, J.look(Kit.hue(G10s, 0.4 + ((j11c % 2.0) * 0.15)), c11h, 0.7));
							g10k.d--;
						}
					}
				}
				double cl11j = Kit.seg(t10l, A115, A115 + 0.55);
				double after11k = t10l - TB;
				if (cl11j <= 0.0) {
					return null;
				}
				if (J.same(((String) (o10o.get("plant"))), "shroom")) {
					double M11l = 4.0 + (k10n * 2.0);
					{
						double j11m = 0.0;
						for (; j11m < M11l; j11m++) {
							double a11n = (j11m / M11l) * Kit.TAU + i114;
							double r11o = Kit.lerp(0.95, 0.55, sq10v) * S10w;
							if (after11k < 0.1) {
								shroom(g10k, f113.n(0.0) + (Math.cos(a11n) * r11o), f113.n(1.0) + (Math.sin(a11n) * r11o), Kit.rr(i114 * 9.0 + j11m, 0.5, 0.95 + (k10n * 0.2)) * (1.0 + (sq10v * 0.25)), P10t, Kit.seg(t10l, A115 + (j11m * 0.05), A115 + 0.3 + (j11m * 0.05)), t10l, i114 * 9.0 + j11m);
							}
						}
					}
				} else {
					{
						double s11p = 0.0;
						for (; s11p < ST.n(k10n); s11p++) {
							double a011q = (s11p / ST.n(k10n)) * Kit.TAU + i114;
							double dir11r = (J.t(s11p % 2.0) ? -1.0 : 1.0);
							double n11s = 17.0;
							double top11t = (1.55 + (k10n * 0.18)) * S10w;
							Fn r11v = (Fn) a156 -> {
					double v11u = J.dbl(a156, 0);
					return (Object) ((Kit.lerp(0.78, 0.4, v11u * 0.7) * (1.0 - (sq10v * 0.32))) * (after11k > 0.0 ? 1.0 + (J.out(Kit.seg(after11k, 0.0, 0.3)) * 0.8) : 1.0));
				};
							Fn pt11y = (Fn) a157 -> {
					double v11w = J.dbl(a157, 0);
					double a11x = a011q + (((dir11r * v11w) * Kit.TAU) * 1.15);
					return Arr.of(f113.n(0.0) + (Math.cos(a11x) * J.num(J.call(r11v, (Object) v11w))), v11w * top11t, f113.n(1.0) + (Math.sin(a11x) * J.num(J.call(r11v, (Object) v11w))));
				};
							double c11z = 1.0 - Kit.seg(after11k, 0.05, 0.4);
							if (c11z <= 0.0) {
								continue;
							}
							{
								double j120 = 0.0;
								for (; j120 < n11s; j120++) {
									double v121 = j120 / n11s;
									if (v121 > cl11j) {
										break;
									}
									Arr p122 = ((Arr) (J.call(pt11y, (Object) v121)));
									Arr q123 = ((Arr) (J.call(pt11y, (Object) (Math.min(cl11j, v121 + (1.0 / n11s))))));
									Kit.glowRod(g10k, p122, q123, ((0.17 + (k10n * 0.02)) * (1.0 - (v121 * 0.6))) * S10w, R10r, 0.68 - (v121 * 0.4) - ((cl11j < 1.0 && cl11j - v121 < 0.15) ? 0.3 : 0.0), c11z);
									if ((br10q && J.t(j120 % 2.0))) {
										double a124 = a011q + (((dir11r * v121) * Kit.TAU) * 1.15);
										Kit.glowRod(g10k, p122, Arr.of(p122.n(0.0) + (Math.cos(a124) * 0.22), p122.n(1.0) + 0.1, p122.n(2.0) + (Math.sin(a124) * 0.22)), 0.06, R10r, 0.1, c11z);
									} else if (((!(br10q) && k10n > 0.0) && j120 % 3.0 == s11p % 3.0)) {
										double e125 = J.back(Kit.seg(cl11j, v121, v121 + 0.15));
										g10k.push().t(p122.n(0.0), p122.n(1.0), p122.n(2.0)).ry(j120 * 1.7).rz(0.6).box(Mat.of("mote"), 0.26 * e125, 0.05, 0.16 * e125, J.look(Kit.hue(G10s, 0.35 + ((j120 % 2.0) * 0.2)), c11z, 0.7));
										g10k.d--;
									}
								}
							}
							if (k10n > 1.0) {
								Arr p126 = ((Arr) (J.call(pt11y, (Object) (1.0))));
								double op127 = J.back(Kit.seg(t10l, A115 + 0.5, A115 + 0.8));
								flower(g10k, p126.n(0.0), p126.n(1.0), p126.n(2.0), ((0.7 + (k10n * 0.12)) * op127) * c11z, Kit.lerp(0.5, 1.15, op127), P10t, c11z, s11p + (t10l * 0.3));
							}
						}
					}
				}
				if (after11k > 0.0) {
					Kit.burst(g10k, f113.n(0.0), 1.1, f113.n(1.0), after11k, 0.4, 7.0 + (k10n * 4.0), 0.8 + (k10n * 0.2), 0.16, (J.same(((String) (o10o.get("bloom"))), "petals") ? P10t : G10s), i114 * 17.0, Double.NaN);
					double n128 = Kit.nn(5.0 + (k10n * 5.0));
					double q129 = after11k;
					double c12a = 1.0 - Kit.seg(q129, 0.9, 1.45);
					if (c12a <= 0.0) {
						return null;
					}
					{
						double j12b = 0.0;
						for (; j12b < n128; j12b++) {
							double a12c = J.rnd(j12b + (i114 * 40.0)) * Kit.TAU;
							double r12d = (0.3 + (J.out(Kit.c01(q129 / 0.6)) * Kit.rr(j12b, 0.5, 1.5 + (k10n * 0.2)))) * S10w;
							double y012e = Kit.rr(j12b + 7.0, 0.9, 2.1);
							if (J.same(((String) (o10o.get("bloom"))), "petals")) {
								double y12f = Math.max(0.05, y012e + (0.7 * Math.sin((Kit.c01(q129 / 0.5) * Kit.PI) / 2.0)) - ((q129 * q129) * 1.1));
								g10k.push().t(f113.n(0.0) + (Math.cos(a12c + q129) * r12d), y12f, f113.n(1.0) + (Math.sin(a12c + q129) * r12d)).ry(a12c + (q129 * 3.0)).rz((y12f > 0.06 ? Math.sin(q129 * 7.0 + j12b) * 0.8 : 0.0)).box(Mat.of("mote"), 0.19, 0.04, 0.13, J.look(Kit.hue(P10t, 0.15 + (J.rnd(j12b) * 0.5)), c12a, 0.85));
								g10k.d--;
							} else if (J.same(((String) (o10o.get("bloom"))), "spores")) {
								if (J.t(j12b % 2.0)) {
									Kit.puff(g10k, f113.n(0.0) + (Math.cos(a12c) * r12d), y012e * 0.6 + (q129 * 0.5), f113.n(1.0) + (Math.sin(a12c) * r12d), 0.3 + (J.rnd(j12b) * 0.2), q129 - (J.rnd(j12b) * 0.2), 0.9, ((Arr) (G10s.at(1.0 + (j12b % 3.0)))));
								} else {
									Kit.mote(g10k, f113.n(0.0) + (Math.cos(a12c) * r12d), y012e + (q129 * 0.6), f113.n(1.0) + (Math.sin(a12c) * r12d), 0.1, ((Arr) (G10s.at(0.0))), c12a, (Mat) null);
								}
							} else if (j12b < n128 * 0.6) {
								Kit.critter(g10k, "firefly", Arr.of(f113.n(0.0) + (Math.cos(a12c + (q129 * 1.5)) * r12d), y012e + (q129 * 1.1) + (Math.sin(q129 * 5.0 + j12b) * 0.15), f113.n(1.0) + (Math.sin(a12c + (q129 * 1.5)) * r12d)), -a12c - q129, 0.8, t10l, j12b, c12a);
							}
						}
					}
				}
				return null;
			});
			if (k10n == 3.0) {
				double op12g = J.back(Kit.seg(t10l, TB, TB + 0.35)) * (1.0 - Kit.seg(t10l, 2.95, 3.35));
				if (op12g > 0.0) {
					Arr q159 = Arr.all(Arr.of(-2.6, -1.0, 1.5), Arr.of(2.7, -1.6, 1.7), Arr.of(0.4, -5.1, 1.6), Arr.of(-2.4, -4.0, 1.2), Arr.of(2.4, -4.3, 1.3));
					for (int i160 = 0; i160 < q159.size(); i160++) {
						Arr q161 = (Arr) (q159.at(i160));
						double x12h = q161.n(0);
						double z12i = q161.n(1);
						double s12j = q161.n(2);
						g10k.b(Mat.of("mote"), x12h, 0.3 * op12g, z12i, 0.12, 0.6 * op12g, 0.12, J.look(Kit.hue(G10s, 0.6), 1.0, 0.7));
						flower(g10k, x12h, 0.6 * op12g, z12i, (s12j * op12g) * S10w, Kit.lerp(0.2, 1.1, op12g), P10t, 0.95, t10l * 0.4);
					}
				}
			}
			double pl12k = J.io(Kit.seg(t10l, 0.0, 0.16));
			double li12l = J.back(Kit.seg(t10l, 1.8, TB));
			double rc12m = J.io(Kit.seg(t10l, 2.6, 3.0));
			return null;
		}));
	}
}
