package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class DuskCrescent {
	static final double CZ = 5.0;
	static final Arr SHOT = Arr.of(0.3, 0.95, 1.6);
	static final double FLY = 0.95;
	static final Arr NB = Arr.of(1.0, 1.0, 2.0, 3.0);

	private DuskCrescent() {
	}

	static Fn path(double n2a4, double j2a5, Obj o2a6, double k2a7) {
		double sd2a8 = (J.t((n2a4 + j2a5) % 2.0) ? -1.0 : 1.0);
		double w2a9 = (1.9 + (j2a5 * 0.55)) * Kit.lerp(1.0, J.SZ, 0.5);
		double far2aa = 8.6 + (j2a5 * 0.5);
		return (Fn) a409 -> {
			double u2ab = J.dbl(a409, 0);
			double a2ac = u2ab * Kit.PI;
			if (J.same(((String) (o2a6.get("way"))), "cross")) {
				return Arr.of((sd2a8 * Math.sin(u2ab * Kit.TAU)) * w2a9, 1.25 + (Math.sin(a2ac) * 0.15), CZ - 1.2 - (Math.sin(a2ac) * far2aa));
			}
			if (J.same(((String) (o2a6.get("way"))), "spin")) {
				double q2ad = J.io(Kit.c01(u2ab * 2.6)) * (1.0 - J.io(Kit.seg(u2ab, 0.8, 1.0)));
				double b2ae = (u2ab * Kit.TAU) * 1.6 + n2a4;
				return Arr.of(Kit.lerp(0.45, (Math.cos(b2ae) * w2a9) * 1.1, q2ad), 1.25, Kit.lerp(CZ - 1.2, Kit.AIM.n(1.0) + (Math.sin(b2ae) * w2a9), q2ad));
			}
			return Arr.of((((sd2a8 * Math.pow(Math.sin(a2ac), 0.8)) * w2a9) * Math.cos(a2ac * 0.5)) * 1.5 - ((((sd2a8 * Math.sin(a2ac)) * (1.0 - Math.cos(a2ac))) * 0.35) * w2a9), 1.25 + (Math.sin(a2ac) * 0.15), CZ - 1.2 - (Math.sin(a2ac) * far2aa));
		};
	}

	static void blade(Cuboids g2af, String kind2ag, double s2ah, Arr R2ai, double c2aj, boolean hot2ak) {
		if (J.same(kind2ag, "crescent")) {
			{
				double i2al = 0.0;
				for (; i2al < 11.0; i2al++) {
					double v2am = (i2al / 10.0) * 2.0 - 1.0;
					double a2an = v2am * 1.95;
					double w2ao = (1.0 - (v2am * v2am)) * 0.34 + 0.07;
					g2af.push().ry(a2an).t(0.0, 0.0, (-0.72) * s2ah);
					Kit.cell(g2af, 0.0, 0.0, (w2ao * s2ah) * 0.5, 0.25 * s2ah, 0.07, w2ao * s2ah, Kit.hue(R2ai, 0.55), c2aj * 0.85, Double.NaN);
					Kit.cell(g2af, 0.0, 0.0, (-0.04) * s2ah, 0.25 * s2ah, 0.09, 0.09 * s2ah, Kit.hue(R2ai, (hot2ak ? 0.02 : 0.25)), c2aj, 1.0);
					g2af.d--;
				}
			}
		} else if (J.same(kind2ag, "feather")) {
			Arr q410 = Arr.of(0.0, Kit.PI);
			for (int i411 = 0; i411 < q410.size(); i411++) {
				double q2ap = q410.n(i411);
				g2af.push().ry(q2ap);
				{
					double i2aq = 0.0;
					for (; i2aq < 6.0; i2aq++) {
						double u2ar = i2aq / 6.0;
						double w2as = (Math.sin((u2ar * 0.8 + 0.15) * Kit.PI) * 0.3) * s2ah;
						Kit.cell(g2af, (Math.sin(u2ar * 2.0) * 0.14) * s2ah, 0.0, (-(0.1 + (u2ar * 0.95))) * s2ah, w2as, 0.06, 0.2 * s2ah, Kit.hue(R2ai, 0.5 + ((i2aq % 2.0) * 0.15)), c2aj * 0.85, Double.NaN);
						Kit.cell(g2af, (Math.sin(u2ar * 2.0) * 0.14) * s2ah, 0.03, (-(0.1 + (u2ar * 0.95))) * s2ah, 0.06 * s2ah, 0.06, 0.2 * s2ah, Kit.hue(R2ai, 0.08), c2aj, 1.0);
					}
				}
				g2af.d--;
			}
		} else {
			{
				double i2at = 0.0;
				for (; i2at < 14.0; i2at++) {
					double a2au = (i2at / 14.0) * Kit.TAU;
					g2af.push().ry(a2au).t(0.0, 0.0, (-0.6) * s2ah);
					Kit.cell(g2af, 0.0, 0.0, 0.0, 0.28 * s2ah, 0.07, 0.16 * s2ah, Kit.hue(R2ai, 0.45), c2aj * 0.85, Double.NaN);
					Kit.cell(g2af, 0.0, 0.0, (-0.12) * s2ah, 0.28 * s2ah, 0.08, 0.08, Kit.hue(R2ai, 0.05), c2aj, 1.0);
					if (i2at % 2.0 == 0.0) {
						g2af.ry(0.6);
						Kit.cell(g2af, 0.0, 0.0, (-0.28) * s2ah, 0.1 * s2ah, 0.06, 0.28 * s2ah, Kit.hue(R2ai, 0.3), c2aj, Double.NaN);
					}
					g2af.d--;
				}
			}
		}
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "dusk-crescent", "school", "dark", "slot", "Left click", "dur", (Object) (3.1), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "blade", "label", "Blade", "list", Arr.all(Arr.all("crescent", "Crescent"), Arr.all("feather", "Feathers"), Arr.all("ring", "Ring"))), J.obj("id", "way", "label", "Flight", "list", Arr.all(Arr.all("return", "Out and back"), Arr.all("cross", "Figure eight"), Arr.all("spin", "Circles them")))), "hits", (Fn) a418 -> {
			double k2av = J.dbl(a418, 0);
			Arr F2aw = ((Arr) (J.arg(a418, 1)));
			Obj o2ax = ((Obj) (J.arg(a418, 2)));
			Arr H2ay = F2aw.map((Fn) a412 -> {
				return new Arr();
			});
			J.shots(SHOT, (Fn) a415 -> {
				double s2az = J.dbl(a415, 0);
				double n2b0 = J.dbl(a415, 1);
				{
					double j2b1 = 0.0;
					for (; j2b1 < NB.n(k2av); j2b1++) {
						double j2b1_ = j2b1;
						Fn p2b2 = path(n2b0, j2b1_, o2ax, k2av);
						Kit.passes((Fn) a413 -> {
					double u2b3 = J.dbl(a413, 0);
					Arr q2b4 = ((Arr) (J.call(p2b2, (Object) u2b3)));
					return Arr.of(q2b4.n(0.0), q2b4.n(2.0));
				}, F2aw, 1.05, Double.NaN).forEach((Fn) a414 -> {
					double u2b5 = J.dbl(a414, 0);
					double i2b6 = J.dbl(a414, 1);
					if (u2b5 >= 0.0) {
						((Arr) (H2ay.at(i2b6))).push((Object) (s2az + (j2b1_ * 0.06) + (u2b5 * FLY)));
					}
					return null;
				});
					}
				}
				return null;
			});
			return H2ay.map((Fn) a417 -> {
				Arr x2b7 = ((Arr) (J.arg(a417, 0)));
				return x2b7.sort((Fn) a416 -> {
					double a2b8 = J.dbl(a416, 0);
					double b2b9 = J.dbl(a416, 1);
					return (Object) (a2b8 - b2b9);
				});
			});
		}, "cast", (Fn) a425 -> {
			Cuboids g2ba = ((Cuboids) (J.arg(a425, 0)));
			double t2bb = J.dbl(a425, 1);
			Obj env2bc = ((Obj) (J.arg(a425, 2)));
			double k2bd = J.dbl(a425, 3);
			Obj o2be = ((Obj) (J.arg(a425, 4)));
			Arr F2bf = ((Arr) (J.arg(a425, 5)));
			Arr R2bg = Kit.pal("dark");
			double s2bh = (1.15 + (k2bd * 0.16)) * Math.sqrt(J.SZ);
			J.shots(SHOT, (Fn) a419 -> {
				double s02bi = J.dbl(a419, 0);
				double n2bj = J.dbl(a419, 1);
				{
					double j2bk = 0.0;
					for (; j2bk < NB.n(k2bd); j2bk++) {
						Fn P2bl = path(n2bj, j2bk, o2be, k2bd);
						double u2bm = (t2bb - s02bi - (j2bk * 0.06)) / FLY;
						if ((u2bm < 0.0 || u2bm > 1.25)) {
							continue;
						}
						double m2bn = Math.floor((k2bd > 0.0 ? 2.0 + k2bd : 1.0) * J.TRAIL + .5);
						if (u2bm < 1.0) {
							{
								double q2bo = m2bn;
								for (; q2bo >= 0.0; q2bo--) {
									double v2bp = u2bm - (q2bo * 0.045);
									if (v2bp < 0.0) {
										continue;
									}
									Arr p2bq = ((Arr) (J.call(P2bl, (Object) v2bp)));
									double a2br = (-(t2bb - ((q2bo * 0.045) * FLY))) * 21.0;
									g2ba.push().t(p2bq.n(0.0), p2bq.n(1.0), p2bq.n(2.0)).rz(0.14 * (J.t((n2bj + j2bk) % 2.0) ? 1.0 : -1.0)).ry(a2br);
									blade(g2ba, ((String) (o2be.get("blade"))), s2bh * (1.0 - (q2bo * 0.06)), R2bg, (J.t(q2bo) ? 0.55 - (q2bo * 0.1) : 1.0), !(J.t(q2bo)));
									g2ba.d--;
								}
							}
						}
						Kit.shed(g2ba, P2bl, u2bm, 0.0, 1.0, 8.0 + (k2bd * 5.0), R2bg, n2bj * 20.0 + (j2bk * 7.0), J.obj("v", (Object) (2.4), "s", (Object) (0.13), "life", (Object) (0.35), "fall", (Object) (2.0), "h", (Object) (0.3)));
						if (k2bd == 3.0) {
							{
								double q2bs = 0.0;
								for (; q2bs < 3.0; q2bs++) {
									double v2bt = 0.3 + (q2bs * 0.2);
									double w2bu = ((u2bm - v2bt) * FLY) / 0.7;
									if ((w2bu > 0.0 && w2bu < 1.0)) {
										Arr p2bv = ((Arr) (J.call(P2bl, (Object) v2bt)));
										Kit.critter(g2ba, "moth", Arr.of(p2bv.n(0.0) + (Math.sin(w2bu * 5.0 + q2bs) * 0.5), p2bv.n(1.0) + (w2bu * 1.5), p2bv.n(2.0) + (Math.cos(w2bu * 4.0 + q2bs) * 0.5)), q2bs + (w2bu * 3.0), 0.8, t2bb, q2bs, 1.0 - w2bu);
									}
								}
							}
						}
					}
				}
				return null;
			});
			((Arr) (J.call(J.get(J.spell("dusk-crescent"), "hits"), (Object) k2bd, F2bf, o2be))).forEach((Fn) a422 -> {
				Arr h2bw = ((Arr) (J.arg(a422, 0)));
				double i2bx = J.dbl(a422, 1);
				h2bw.forEach((Fn) a421 -> {
					double x2by = J.dbl(a421, 0);
					double j2bz = J.dbl(a421, 1);
					Kit.burst(g2ba, ((Arr) (F2bf.at(i2bx))).n(0.0), 1.2, ((Arr) (F2bf.at(i2bx))).n(1.0) + 0.2, t2bb - x2by, 0.25, 5.0 + (k2bd * 2.0), 0.55, 0.13, R2bg, i2bx * 9.0 + j2bz, Double.NaN);
					return null;
				});
				return null;
			});
			double th2c0 = 0.0;
			Arr q423 = SHOT;
			for (int i424 = 0; i424 < q423.size(); i424++) {
				double s02c1 = q423.n(i424);
				double q2c2 = t2bb - s02c1;
				if ((q2c2 > -0.22 && q2c2 < 0.35)) {
					th2c0 = (q2c2 < 0.0 ? (-0.8) * Kit.seg(q2c2, -0.22, -0.03) : 1.0 - Kit.seg(q2c2, 0.06, 0.35));
				}
				if ((q2c2 > 0.8 && q2c2 < 1.05)) {
					th2c0 += 0.4;
				}
			}
			return null;
		}));
	}
}
