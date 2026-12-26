package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Nightstep {
	static final double CZ = 4.6;
	static final Arr TO = Arr.of(1.1, -5.9);
	static final double T0 = 0.5;
	static final double T1 = 1.45;
	static final double TD = 2.9;
	static final Fn WAY = Kit.spline(Arr.all(Arr.of(0.0, 0.0, CZ), Arr.of(-1.6, 0.0, 2.0), Arr.of(-1.0, 0.0, -0.4), Arr.of(0.9, 0.0, -1.6), Arr.of(-0.4, 0.0, -2.9), Arr.of(0.6, 0.0, -4.4), Arr.of(TO.n(0.0), 0.0, TO.n(1.0))));
	static final Obj ART = J.obj("cat", Arr.all(Arr.all("..........##.#..", "#........######.", "##......##o##o#.", ".##.....#######.", "..############..", "...##########...", "...##.....###...", "..##.......###..", ".##..........##."), Arr.all("..........##.#..", "........#######.", "###.....##o##o#.", "..##....#######.", "...###########..", "....#########...", "....###..##.....", ".....##.##......", "......###.......")), "crow", Arr.all(Arr.all("##............##", ".####......####.", "..#####..#####..", "...##########...", ".....######.....", "......####......", "......####......", ".....######.....", "......o##o......"), Arr.all("................", "..##........##..", ".####......####.", ".######..######.", "...##########...", ".....######.....", "......####......", ".....######.....", "......o##o......")), "fish", Arr.all(Arr.all("#.......####....", "##....########..", ".##.#########o#.", "..############..", ".##.#########o#.", "##....########..", "#.......####...."), Arr.all("..#.....####....", ".##...########..", ".##.#########o#.", "..############..", "..#.#########o#.", ".##...########..", ".#......####....")));

	private Nightstep() {
	}

	static Object spotAt(Object i2c3, Object n2c4) {
		double a2c5 = (-Kit.PI) / 2.0 + ((J.num(i2c3) - ((J.num(n2c4) - 1.0) / 2.0)) * 0.62);
		return Arr.of(Math.cos(a2c5) * (1.45 + ((J.num(i2c3) % 2.0) * 0.35)), CZ + (Math.sin(a2c5) * (1.45 + ((J.num(i2c3) % 2.0) * 0.35))));
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "nightstep", "school", "dark", "slot", "Alt", "dur", (Object) (4.5), "cz", (Object) CZ, "mark", (Object) (0.7), "opts", Arr.all(J.obj("id", "shadow", "label", "Shadow", "list", Arr.all(Arr.all("cat", "Cat"), Arr.all("crow", "Crow"), Arr.all("fish", "Fish"))), J.obj("id", "rise", "label", "Come out", "list", Arr.all(Arr.all("climb", "Climb out"), Arr.all("pounce", "Leap out"), Arr.all("swirl", "Swirl")))), "scratch", (Fn) a428 -> {
			double k2c6 = J.dbl(a428, 0);
			Arr F2c7 = ((Arr) (J.arg(a428, 1)));
			Arr u2ca = Kit.passes((Fn) a426 -> {
				double v2c8 = J.dbl(a426, 0);
				Arr p2c9 = ((Arr) (J.call(WAY, (Object) v2c8)));
				return Arr.of(p2c9.n(0.0), p2c9.n(2.0));
			}, F2c7, 1.1, Double.NaN);
			return F2c7.map((Fn) a427 -> {
				Arr f2cb = ((Arr) (J.arg(a427, 0)));
				double i2cc = J.dbl(a427, 1);
				return (Object) (((k2c6 > 0.0 && u2ca.n(i2cc) >= 0.0) ? Kit.lerp(T0, T1, u2ca.n(i2cc)) : -1.0));
			});
		}, "cast", (Fn) a436 -> {
			Cuboids g2cd = ((Cuboids) (J.arg(a436, 0)));
			double t2ce = J.dbl(a436, 1);
			Obj env2cf = ((Obj) (J.arg(a436, 2)));
			double k2cg = J.dbl(a436, 3);
			Obj o2ch = ((Obj) (J.arg(a436, 4)));
			Arr F2ci = ((Arr) (J.arg(a436, 5)));
			Arr R2cj = Kit.pal("dark");
			double S2ck = Math.sqrt(J.SZ);
			double cs2cl = (0.18 + (k2cg * 0.016)) * S2ck;
			double sink2cm = J.in2(Kit.seg(t2ce, 0.12, T0));
			double rise2cn = (J.same(((String) (o2ch.get("rise"))), "pounce") ? J.out(Kit.seg(t2ce, T1, T1 + 0.22)) : J.io(Kit.seg(t2ce, T1, T1 + 0.4)));
			if (k2cg > 0.0) {
			}
			Fn pool2cy = (Fn) a429 -> {
				double x2co = J.dbl(a429, 0);
				double z2cp = J.dbl(a429, 1);
				double q2cq = J.dbl(a429, 2);
				double seed2cr = J.dbl(a429, 3);
				if (q2cq <= 0.03) {
					return null;
				}
				{
					double i2cs = 0.0;
					for (; i2cs < 40.0 + (k2cg * 8.0); i2cs++) {
						double a2ct = i2cs * 2.4 + (t2ce * 0.8);
						double d2cu = (((1.0 + (k2cg * 0.12)) * S2ck) * q2cq) * Math.sqrt(i2cs / (40.0 + (k2cg * 8.0)));
						Kit.cell(g2cd, x2co + (Math.cos(a2ct) * d2cu), 0.03 + ((i2cs % 3.0) * 0.008), z2cp + (Math.sin(a2ct) * d2cu), 0.26, 0.03, 0.26, (d2cu > (0.8 * q2cq) * S2ck ? Kit.hue(R2cj, 0.55) : Kit.INK), 1.0, 1.0);
					}
				}
				g2cd.push().t(x2co, 0.05, z2cp);
				Kit.hoop(g2cd, (1.05 * S2ck) * q2cq, 0.07, R2cj, 0.15, 0.9, J.obj("spin", (Object) (t2ce * 3.0), "gap", (Object) (4.0)));
				g2cd.d--;
				{
					double i2cv = 0.0;
					for (; i2cv < 6.0 + (k2cg * 3.0); i2cv++) {
						double v2cw = (t2ce * 1.6 + J.rnd(i2cv + seed2cr)) % 1.0;
						double a2cx = J.rnd(i2cv * 3.0 + seed2cr) * Kit.TAU;
						Kit.mote(g2cd, x2co + (((Math.cos(a2cx) * 0.85) * q2cq) * S2ck), v2cw * 1.3, z2cp + (((Math.sin(a2cx) * 0.85) * q2cq) * S2ck), 0.14 * (1.0 - v2cw), Kit.hue(R2cj, 0.25 + (v2cw * 0.6)), q2cq, (Mat) null);
					}
				}
				return null;
			};
			J.call(pool2cy, (Object) (0.0), (Object) CZ, (Object) (Kit.sm(t2ce, 0.05, 0.3, 0.6, 1.1)), (Object) (1.0));
			J.call(pool2cy, (Object) (TO.n(0.0)), (Object) (TO.n(1.0)), (Object) (Kit.sm(t2ce, T1 - 0.3, T1, T1 + 0.5, T1 + 1.0)), (Object) (9.0));
			double run2cz = (t2ce - T0 + 0.1) / (T1 - T0 + 0.1);
			if ((run2cz > 0.0 && run2cz < 1.0)) {
				{
					double b2d0 = 0.0;
					for (; b2d0 < ((k2cg == 3.0 ? 3.0 : 1.0)); b2d0++) {
						double dx2d1 = (b2d0 == 1.0 ? 2.2 : (b2d0 == 2.0 ? -2.2 : 0.0));
						Fn P2d4 = (Fn) a430 -> {
				double v2d2 = J.dbl(a430, 0);
				Arr p2d3 = ((Arr) (J.call(WAY, (Object) v2d2)));
				return Arr.of(p2d3.n(0.0) + (dx2d1 * Math.sin(v2d2 * Kit.PI)), p2d3.n(2.0));
			};
						Arr p2d5 = ((Arr) (J.call(P2d4, (Object) (J.io(run2cz)))));
						Arr q2d6 = ((Arr) (J.call(P2d4, (Object) (J.io(run2cz) + 0.02))));
						Arr art2d7 = ((Arr) (((Arr) (J.idx(ART, ((String) (o2ch.get("shadow")))))).at(Math.floor(t2ce * 11.0) % 2.0)));
						double yaw2d8 = Math.atan2(q2d6.n(0.0) - p2d5.n(0.0), q2d6.n(1.0) - p2d5.n(1.0));
						double w2d9 = (double) ((String) (art2d7.at(0.0))).length();
						double h2da = art2d7.size();
						{
							double e2db = 0.0;
							for (; e2db < (1.0 + (((k2cg > 0.0) ? 1.0 : 0.0) * Math.floor(2.0 * J.TRAIL + .5))); e2db++) {
								double e2db_ = e2db;
								Arr r2dc = (J.t(e2db_) ? ((Arr) (J.call(P2d4, (Object) (J.io(Math.max(0.0, run2cz - (e2db_ * 0.07))))))) : p2d5);
								double y2dd = (J.t(e2db_) ? Math.atan2(p2d5.n(0.0) - r2dc.n(0.0), p2d5.n(1.0) - r2dc.n(1.0)) : yaw2d8);
								g2cd.push().t(r2dc.n(0.0), 0.045 - (e2db_ * 0.008), r2dc.n(1.0)).ry(y2dd - (Kit.PI / 2.0) + (J.same(((String) (o2ch.get("shadow"))), "crow") ? Kit.PI / 2.0 : 0.0));
								art2d7.forEach((Fn) a431 -> {
				String row2de = ((String) (J.arg(a431, 0)));
				double j2df = J.dbl(a431, 1);
				{
					double i2dg = 0.0;
					for (; i2dg < w2d9; i2dg++) {
						if (!J.same(J.charAt(row2de, i2dg), ".")) {
							boolean eye2dh = J.same(J.charAt(row2de, i2dg), "o");
							double X2di = (J.same(((String) (o2ch.get("shadow"))), "crow") ? (i2dg - (w2d9 / 2.0)) * cs2cl : (i2dg - (w2d9 / 2.0)) * cs2cl);
							double Y2dj = (j2df - (h2da / 2.0)) * cs2cl;
							if ((!(eye2dh) || !(J.t(e2db_)))) {
								Kit.cell(g2cd, X2di, (eye2dh ? 0.02 : 0.0), (J.same(((String) (o2ch.get("shadow"))), "crow") ? (-Y2dj) * (-1.0) : Y2dj), cs2cl, 0.03, cs2cl, (eye2dh ? Kit.hue(R2cj, 0.02) : (J.t(e2db_) ? Kit.hue(R2cj, 0.7) : Kit.INK)), (J.t(e2db_) ? 0.5 - (e2db_ * 0.12) : 1.0), 1.0);
							} else {
								Kit.cell(g2cd, X2di, 0.0, Y2dj, cs2cl, 0.03, cs2cl, Kit.hue(R2cj, 0.7), 0.4, 1.0);
							}
						}
					}
				}
				return null;
			});
								g2cd.d--;
							}
						}
						{
							double i2dk = 0.0;
							for (; i2dk < 6.0 + (k2cg * 3.0); i2dk++) {
								double v2dl = (t2ce * 3.0 + J.rnd(i2dk)) % 1.0;
								Arr r2dm = ((Arr) (J.call(P2d4, (Object) (J.io(Math.max(0.0, run2cz - (v2dl * 0.16)))))));
								Kit.mote(g2cd, r2dm.n(0.0) + Kit.rr(i2dk, -0.5, 0.5), v2dl * 0.7, r2dm.n(1.0) + Kit.rr(i2dk + 5.0, -0.5, 0.5), 0.13 * (1.0 - v2dl), Kit.hue(R2cj, 0.3 + (v2dl * 0.5)), Double.NaN, (Mat) null);
							}
						}
					}
				}
			}
			if (k2cg > 0.0) {
				((Arr) (J.call(J.get(J.spell("nightstep"), "scratch"), (Object) k2cg, F2ci))).forEach((Fn) a432 -> {
				double h2dn = J.dbl(a432, 0);
				double i2do = J.dbl(a432, 1);
				double q2dp = (h2dn < 0.0 ? -1.0 : t2ce - h2dn);
				if ((q2dp > 0.0 && q2dp < 0.3)) {
					{
						double j2dq = -1.0;
						for (; j2dq < 2.0; j2dq++) {
							Kit.glowRod(g2cd, Arr.of(((Arr) (F2ci.at(i2do))).n(0.0) - 0.35 + (j2dq * 0.22), 1.7 - q2dp, ((Arr) (F2ci.at(i2do))).n(1.0) + 0.4), Arr.of(((Arr) (F2ci.at(i2do))).n(0.0) + 0.1 + (j2dq * 0.22), 0.9 - q2dp, ((Arr) (F2ci.at(i2do))).n(1.0) + 0.45), 0.08, R2cj, 0.05 + (q2dp * 2.0), 1.0 - (q2dp * 3.0));
						}
					}
				}
				return null;
			});
			}
			if ((t2ce > 0.3 && t2ce < (TD + (k2cg > 1.0 ? 0.0 : 0.5)))) {
				double c2dr = ((0.8 + (0.08 * Math.sin(t2ce * 9.0))) * (1.0 - Kit.seg(t2ce, TD - 0.05, TD + 0.45))) * ((k2cg > 1.0 && t2ce > TD - 0.35) ? 1.0 + (0.2 * Math.sin(t2ce * 60.0)) : 1.0);
				Kit.shade(g2cd, R2cj, 0.55, c2dr * Kit.seg(t2ce, 0.35, 0.55), (Fn) a433 -> {
				return null;
			}, 0.05);
				Arr q434 = Arr.of(-1.0, 1.0);
				for (int i435 = 0; i435 < q434.size(); i435++) {
					double s2ds = q434.n(i435);
					Kit.cell(g2cd, s2ds * 0.12, 1.62, CZ - 0.27, 0.08, 0.08, 0.06, ((Arr) (R2cj.at(0.0))), 1.0, 1.0);
				}
			}
			double bd2dt = t2ce - TD;
			if ((t2ce > 0.5 && bd2dt < 0.3)) {
				double c2du = Kit.seg(t2ce, 0.5, 0.8) * (1.0 - Kit.seg(bd2dt, 0.0, 0.3));
				g2cd.push().t(0.0, 0.05, CZ);
				Kit.hoop(g2cd, 1.05 * S2ck, 0.07, R2cj, 0.2, c2du, J.obj("gap", (Object) (3.0), "spin", (Object) ((-t2ce) * 1.6)));
				g2cd.d--;
			}
			if (((k2cg < 2.0 && bd2dt > -0.05) && bd2dt < 1.0)) {
				{
					double i2dv = 0.0;
					for (; i2dv < 16.0 + (k2cg * 6.0); i2dv++) {
						double u2dw = Kit.c01((bd2dt + 0.05 - (J.rnd(i2dv) * 0.25)) / 0.75);
						double a2dx = i2dv * 2.4;
						if ((u2dw > 0.0 && u2dw < 1.0)) {
							Kit.mote(g2cd, Math.cos(a2dx) * (0.25 + (u2dw * 0.5)), J.rnd(i2dv + 3.0) * 1.7 + (u2dw * 0.8), CZ + (Math.sin(a2dx) * (0.25 + (u2dw * 0.5))), 0.2 * (1.0 - u2dw), Kit.hue(R2cj, 0.4 + (u2dw * 0.5)), 1.0 - (u2dw * 0.5), (Mat) null);
						}
					}
				}
			}
			if ((k2cg > 1.0 && bd2dt > 0.0)) {
				Kit.burst(g2cd, 0.0, 1.1, CZ, bd2dt, 0.5, 18.0 + (k2cg * 6.0), 1.8 + (k2cg * 0.3), 0.22, R2cj, 50.0, 0.4);
				if (bd2dt < 0.6) {
					g2cd.push().t(0.0, 0.06, CZ);
					Kit.hoop(g2cd, (J.out(bd2dt / 0.6) * (2.6 + (k2cg * 0.6))) * S2ck, 0.14, R2cj, bd2dt, 1.0 - (bd2dt / 0.6), (Obj) null);
					g2cd.d--;
				}
				if (k2cg == 3.0) {
					{
						double i2dy = 0.0;
						for (; i2dy < Kit.nn(16.0); i2dy++) {
							double a2dz = J.rnd(i2dy) * Kit.TAU;
							double u2e0 = Kit.c01(bd2dt / 1.1);
							if (u2e0 < 1.0) {
								Kit.critter(g2cd, "moth", Arr.of((Math.cos(a2dz) * J.out(u2e0)) * 3.0, 0.8 + (J.rnd(i2dy + 3.0) * 1.4) + (u2e0 * 1.6), CZ + ((Math.sin(a2dz) * J.out(u2e0)) * 3.0)), -a2dz - (Kit.PI / 2.0), 1.2, t2ce, i2dy, 1.0 - (u2e0 * u2e0));
							}
						}
					}
				}
			}
			if (t2ce < T0 + 0.02) {
				g2cd.push().t(0.0, 0.0, CZ).sc(1.0 - (sink2cm * 0.25), 1.0, 1.0 - (sink2cm * 0.25)).t(0.0, 0.0, -CZ);
				g2cd.d--;
			}
			if (t2ce > T1) {
				double up2e1 = (J.same(((String) (o2ch.get("rise"))), "pounce") ? Math.sin(Kit.seg(t2ce, T1, T1 + 0.55) * Kit.PI) * 1.7 : 0.0);
				double tw2e2 = (J.same(((String) (o2ch.get("rise"))), "swirl") ? (1.0 - J.out(Kit.seg(t2ce, T1, T1 + 0.6))) * 9.0 : 0.0);
				double st2e3 = J.back(Kit.seg(t2ce, T1 + 0.3, T1 + 0.6));
				g2cd.push().t(TO.n(0.0), 0.0, TO.n(1.0)).ry(Kit.PI + tw2e2);
				g2cd.d--;
				if ((J.same(((String) (o2ch.get("rise"))), "swirl") && t2ce < T1 + 0.9)) {
					double c2e4 = 1.0 - Kit.seg(t2ce, T1 + 0.5, T1 + 0.9);
					{
						double i2e5 = 0.0;
						for (; i2e5 < 26.0 + (k2cg * 8.0); i2e5++) {
							double u2e6 = i2e5 / (26.0 + (k2cg * 8.0));
							double a2e7 = u2e6 * 14.0 + (t2ce * 11.0);
							Kit.mote(g2cd, TO.n(0.0) + (Math.cos(a2e7) * (1.1 - (u2e6 * 0.4))), u2e6 * 2.4, TO.n(1.0) + (Math.sin(a2e7) * (1.1 - (u2e6 * 0.4))), 0.17, Kit.hue(R2cj, 0.2 + ((i2e5 % 4.0) * 0.18)), c2e4, (Mat) null);
						}
					}
				}
				Kit.burst(g2cd, TO.n(0.0), 0.3, TO.n(1.0), t2ce - T1 - 0.05, 0.4, 10.0 + (k2cg * 4.0), 1.1, 0.17, R2cj, 70.0, 0.6);
			}
			return null;
		}));
	}
}
