package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Salamander {
	static final double CZ = 5.6;
	static final double T0 = 0.55;
	static final double T1 = 2.7;
	static final double FL = 2.95;
	static final Obj LENS = J.obj("weave", (Object) (17.0), "ring", (Object) (27.0), "dash", (Object) (17.0));
	static final Obj WAY = J.obj("weave", Arr.all(Arr.of(0.4, 4.4), Arr.of(1.9, 2.2), Arr.of(1.6, 0.2), Arr.of(-0.6, -1.0), Arr.of(-2.6, -1.6), Arr.of(-1.6, -3.4), Arr.of(0.6, -3.0), Arr.of(2.6, -2.0), Arr.of(2.4, -4.2), Arr.of(-0.4, -4.9), Arr.of(-2.4, -4.4)), "ring", J.join(Arr.of(Arr.of(0.4, 4.4)), Arr.of(Arr.of(1.7, 2.1)), Arr.of(50.0, 5.0, -40.0, -85.0, -130.0, -175.0, -220.0, -265.0, -305.0).map((Fn) a215 -> {
		double d1ex = J.dbl(a215, 0);
		return Arr.of(0.1 + (2.9 * Math.cos((d1ex * Kit.PI) / 180.0)), -2.2 + (2.75 * Math.sin((d1ex * Kit.PI) / 180.0)));
	}), Arr.of(Arr.of(1.3, -1.2)), Arr.of(Arr.of(-0.3, -1.9))), "dash", Arr.all(Arr.of(0.4, 4.4), Arr.of(0.9, 2.0), Arr.of(1.4, -0.4), Arr.of(2.0, -2.9), Arr.of(0.6, -4.2), Arr.of(-0.7, -4.0), Arr.of(-1.6, -3.2), Arr.of(-1.9, -2.4), Arr.of(-1.0, -1.6), Arr.of(0.0, -1.6), Arr.of(0.3, -3.0)));

	private Salamander() {
	}

	static Fn route(Obj o1ey, double i1ez) {
		Fn f1f2 = Kit.spline(((Arr) (J.idx(WAY, ((String) (o1ey.get("way")))))).map((Fn) a217 -> {
			Arr q216 = (Arr) (J.arg(a217, 0));
			double x1f0 = q216.n(0);
			double z1f1 = q216.n(1);
			return Arr.of((i1ez == 1.0 ? -x1f0 : (i1ez == 2.0 ? x1f0 * 0.55 : x1f0)), 0.0, (i1ez == 1.0 ? z1f1 - 0.3 : (i1ez == 2.0 ? z1f1 * 0.9 - 0.4 : z1f1)));
		}));
		return f1f2;
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "salamander", "school", "fire", "slot", "G", "dur", (Object) (4.6), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "beast", "label", "Beast", "list", Arr.all(Arr.all("hare", "Hare"), Arr.all("fox", "Fox"), Arr.all("lizard", "Salamander"))), J.obj("id", "way", "label", "Runs", "list", Arr.all(Arr.all("ring", "Round them"), Arr.all("weave", "Between them"), Arr.all("dash", "Straight at them")))), "hits", (Fn) a225 -> {
			double k1f3 = J.dbl(a225, 0);
			Arr F1f4 = ((Arr) (J.arg(a225, 1)));
			Obj o1f5 = ((Obj) (J.arg(a225, 2)));
			Arr P1fb = J.from(J.obj("length", (Object) (Arr.of(1.0, 1.0, 2.0, 3.0).n(k1f3))), (Fn) a219 -> {
				Object _1f6 = J.arg(a219, 0);
				double i1f7 = J.dbl(a219, 1);
				Fn w1f8 = route(o1f5, i1f7);
				return (Fn) a218 -> {
					double u1f9 = J.dbl(a218, 0);
					Arr p1fa = ((Arr) (J.call(w1f8, (Object) u1f9)));
					return Arr.of(p1fa.n(0.0), p1fa.n(2.0));
				};
			});
			return F1f4.map((Fn) a224 -> {
				Arr f1fc = ((Arr) (J.arg(a224, 0)));
				Arr h1fh = P1fb.map((Fn) a220 -> {
					Fn p1fd = ((Fn) (J.arg(a220, 0)));
					double i1fe = J.dbl(a220, 1);
					return (Object) (Kit.passes(p1fd, Arr.all(f1fc), 1.15, Double.NaN).n(0.0));
				}).filter((Fn) a221 -> {
					double u1ff = J.dbl(a221, 0);
					return (Object) (u1ff >= 0.0);
				}).map((Fn) a222 -> {
					double u1fg = J.dbl(a222, 0);
					return (Object) (Kit.lerp(T0, T1, u1fg));
				});
				if (k1f3 > 2.0) {
					h1fh.push((Object) (FL + 0.04));
				}
				return h1fh.sort((Fn) a223 -> {
					double a1fi = J.dbl(a223, 0);
					double b1fj = J.dbl(a223, 1);
					return (Object) (a1fi - b1fj);
				});
			});
		}, "cast", (Fn) a236 -> {
			Cuboids g1fk = ((Cuboids) (J.arg(a236, 0)));
			double t1fl = J.dbl(a236, 1);
			Obj env1fm = ((Obj) (J.arg(a236, 2)));
			double k1fn = J.dbl(a236, 3);
			Obj o1fo = ((Obj) (J.arg(a236, 4)));
			Arr F1fp = ((Arr) (J.arg(a236, 5)));
			Arr R1fq = Kit.pal("fire");
			double n1fr = Arr.of(1.0, 1.0, 2.0, 3.0).n(k1fn);
			double S1fs = (1.45 + (k1fn * 0.2)) * Math.sqrt(J.SZ);
			double LEN1ft = J.num(J.idx(LENS, ((String) (o1fo.get("way")))));
			String kind1fu = ((String) (o1fo.get("beast")));
			{
				double b1fv = 0.0;
				for (; b1fv < n1fr; b1fv++) {
					double b1fv_ = b1fv;
					Fn P1fw = route(o1fo, b1fv_);
					double u1fx = (t1fl - T0) / (T1 - T0) - (b1fv_ * 0.02);
					double end1fy = t1fl - T1;
					Fn hopY1g1 = (Fn) a226 -> {
				double v1fz = J.dbl(a226, 0);
				double w1g0 = (v1fz * LEN1ft) / S1fs;
				return (Object) ((J.same(kind1fu, "lizard") ? 0.16 : (J.same(kind1fu, "fox") ? 0.5 + (Math.abs(Math.sin(w1g0 * 1.3)) * 0.22) : 0.3 + (Math.abs(Math.sin(w1g0 * 0.95)) * 0.75))));
			};
					Fn at1g4 = (Fn) a227 -> {
				double v1g2 = J.dbl(a227, 0);
				Arr p1g3 = ((Arr) (J.call(P1fw, (Object) v1g2)));
				return Arr.of(p1g3.n(0.0), J.num(J.call(hopY1g1, (Object) v1g2)) * S1fs, p1g3.n(2.0));
			};
					double prints1g5 = Math.floor(LEN1ft * 1.9 + .5);
					{
						double i1g6 = 1.0;
						for (; i1g6 < prints1g5; i1g6++) {
							double v1g7 = i1g6 / prints1g5;
							double dt1g8 = (u1fx - v1g7) * (T1 - T0);
							if (dt1g8 < 0.0) {
								continue;
							}
							Arr p1g9 = ((Arr) (J.call(P1fw, (Object) v1g7)));
							Arr q1ga = ((Arr) (J.call(P1fw, (Object) (v1g7 + 0.01))));
							double dx1gb = q1ga.n(0.0) - p1g9.n(0.0);
							double dz1gc = q1ga.n(2.0) - p1g9.n(2.0);
							double L1gd = (J.t(J.hypot(dx1gb, dz1gc)) ? J.hypot(dx1gb, dz1gc) : 1.0);
							double sd1ge = (J.t(i1g6 % 2.0) ? 0.16 : -0.16);
							double x1gf = p1g9.n(0.0) - ((dz1gc / L1gd) * sd1ge);
							double z1gg = p1g9.n(2.0) + ((dx1gb / L1gd) * sd1ge);
							double life1gh = 0.55 + (k1fn * 0.4);
							double fl1gi = (k1fn == 3.0 ? Kit.sm(t1fl, FL, FL + 0.08, FL + 0.35, FL + 0.8) : 0.0);
							double h1gj = (0.3 + (k1fn * 0.05)) * (1.0 - Kit.seg(dt1g8, life1gh * 0.4, life1gh)) + ((fl1gi * (0.38 + (J.rnd(i1g6 + b1fv_) * 0.4))) * S1fs);
							Kit.cell(g1fk, x1gf, 0.03, z1gg, 0.22, 0.04, 0.3, Kit.hue(R1fq, 0.35 + (Kit.seg(dt1g8, 0.0, life1gh) * 0.6)), 1.0 - Kit.seg(t1fl, FL + 0.6, FL + 1.3) - (k1fn < 3.0 ? Kit.seg(dt1g8, life1gh, life1gh + 0.7) : 0.0), Double.NaN);
							if (h1gj > 0.06) {
								Kit.smallFlame(g1fk, x1gf, 0.03, z1gg, h1gj, t1fl, i1g6 + (b1fv_ * 40.0), 1.0, R1fq);
							}
							if (fl1gi > 0.1) {
								Kit.mote(g1fk, x1gf, 0.3 + (((t1fl * 2.0 + J.rnd(i1g6)) % 1.0) * 1.5), z1gg, 0.12, Kit.hue(R1fq, J.rnd(i1g6)), fl1gi, (Mat) null);
							}
						}
					}
					if ((u1fx > 0.0 && u1fx < 1.0)) {
						double c1gk = 1.0;
						Fn sway1gm = (Fn) a228 -> {
				double s1gl = J.dbl(a228, 0);
				return (Object) (Math.sin(u1fx * 60.0 - (s1gl * 5.0)) * 0.09);
			};
						g1fk.push();
						double sg1gn = (J.same(kind1fu, "lizard") ? 13.0 : 8.0);
						double st1go = (J.same(kind1fu, "lizard") ? 0.17 : 0.16) * S1fs;
						Kit.spine(g1fk, (Fn) a229 -> {
				double s1gp = J.dbl(a229, 0);
				double v1gq = u1fx - (s1gp / LEN1ft);
				if (v1gq < -0.02) {
					return null;
				}
				Arr p1gr = ((Arr) (J.call(at1g4, (Object) v1gq)));
				Arr q1gs = ((Arr) (J.call(at1g4, (Object) (v1gq - 0.01))));
				double dx1gt = p1gr.n(0.0) - q1gs.n(0.0);
				double dz1gu = p1gr.n(2.0) - q1gs.n(2.0);
				double L1gv = (J.t(J.hypot(dx1gt, dz1gu)) ? J.hypot(dx1gt, dz1gu) : 1.0);
				double w1gw = (J.same(kind1fu, "lizard") ? J.num(J.call(sway1gm, (Object) s1gp)) * S1fs : 0.0);
				return Arr.of(p1gr.n(0.0) - ((dz1gu / L1gv) * w1gw), p1gr.n(1.0) + (J.same(kind1fu, "hare") ? 0.0 : 0.0), p1gr.n(2.0) + ((dx1gt / L1gv) * w1gw));
			}, sg1gn, st1go, (Fn) a234 -> {
				double i1gx = J.dbl(a234, 0);
				double v1gy = J.dbl(a234, 1);
				double fat1gz = (J.same(kind1fu, "lizard") ? Arr.of(0.3, 0.34, 0.28, 0.3, 0.34, 0.36, 0.34, 0.28, 0.2, 0.15, 0.12, 0.09, 0.06).n(i1gx) : (J.same(kind1fu, "fox") ? Arr.of(0.3, 0.24, 0.3, 0.32, 0.3, 0.24, 0.27, 0.2).n(i1gx) : Arr.of(0.28, 0.24, 0.34, 0.38, 0.4, 0.34, 0.16, 0.1).n(i1gx)));
				double w1h0 = fat1gz * S1fs;
				g1fk.b(Mat.of("mote"), 0.0, 0.0, 0.0, w1h0, w1h0 * 0.72, st1go * 1.25, J.look(Kit.hue(R1fq, 0.1 + (v1gy * 0.55) + (J.rnd(i1gx + Math.floor(t1fl * 12.0)) * 0.12)), c1gk, 1.0)).b(Mat.of("mote"), 0.0, w1h0 * 0.42, 0.0, w1h0 * 0.4, w1h0 * 0.22, st1go, J.look(Kit.hue(R1fq, 0.0), c1gk, 1.0));
				if (i1gx == 0.0) {
					g1fk.b(Mat.of("mote"), 0.0, (-0.02) * S1fs, 0.2 * S1fs, w1h0 * 0.6, w1h0 * 0.45, 0.2 * S1fs, J.look(Kit.hue(R1fq, 0.25), 1.0, 1.0));
					Arr q230 = Arr.of(-1.0, 1.0);
					for (int i231 = 0; i231 < q230.size(); i231++) {
						double s1h1 = q230.n(i231);
						g1fk.b(Mat.of("mote"), (s1h1 * w1h0) * 0.42, w1h0 * 0.2, 0.06 * S1fs, 0.07 * S1fs, 0.07 * S1fs, 0.07 * S1fs, J.look(Arr.of(0.25, 0.08, 0.06), 1.0, 1.0));
						if (J.same(kind1fu, "fox")) {
							g1fk.b(Mat.of("mote"), (s1h1 * w1h0) * 0.34, w1h0 * 0.62, (-0.04) * S1fs, 0.11 * S1fs, 0.2 * S1fs, 0.07 * S1fs, J.look(Kit.hue(R1fq, 0.4), 1.0, 1.0));
						}
						if (J.same(kind1fu, "hare")) {
							g1fk.push().t((s1h1 * w1h0) * 0.25, w1h0 * 0.4, (-0.05) * S1fs).rx(0.7).b(Mat.of("mote"), 0.0, 0.24 * S1fs, 0.0, 0.09 * S1fs, 0.5 * S1fs, 0.07 * S1fs, J.look(Kit.hue(R1fq, 0.35), 1.0, 1.0)).pop();
						}
					}
				}
				Obj legs1h2 = (J.same(kind1fu, "lizard") ? J.obj("3", (Object) (1.0), "7", (Object) (-1.0)) : J.obj("2", (Object) (1.0), "5", (Object) (-1.0)));
				if (J.t(J.num(J.idx(legs1h2, (Object) i1gx)))) {
					Arr q232 = Arr.of(-1.0, 1.0);
					for (int i233 = 0; i233 < q232.size(); i233++) {
						double s1h3 = q232.n(i233);
						double ph1h4 = (Math.sin(u1fx * (J.same(kind1fu, "lizard") ? 90.0 : 60.0)) * s1h3) * J.num(J.idx(legs1h2, (Object) i1gx));
						g1fk.push().t((s1h3 * w1h0) * 0.45, 0.0, 0.0);
						if (J.same(kind1fu, "lizard")) {
							g1fk.ry(ph1h4 * 0.6).b(Mat.of("mote"), (s1h3 * 0.17) * S1fs, (-0.05) * S1fs, 0.0, 0.32 * S1fs, 0.09 * S1fs, 0.1 * S1fs, J.look(Kit.hue(R1fq, 0.5), 1.0, 1.0)).b(Mat.of("mote"), (s1h3 * 0.33) * S1fs, (-0.1) * S1fs, 0.06 * S1fs, 0.09 * S1fs, 0.1 * S1fs, 0.16 * S1fs, J.look(Kit.hue(R1fq, 0.3), 1.0, 1.0));
						} else {
							g1fk.rx(ph1h4 * 0.8).b(Mat.of("mote"), 0.0, (-0.24) * S1fs, 0.0, 0.1 * S1fs, 0.42 * S1fs, 0.11 * S1fs, J.look(Kit.hue(R1fq, 0.55), 1.0, 1.0));
						}
						g1fk.d--;
					}
				}
				if ((J.same(kind1fu, "fox") && i1gx > 5.0)) {
					g1fk.b(Mat.of("mote"), 0.0, 0.08 * S1fs, (-0.1) * S1fs, w1h0 * 1.15, w1h0 * 1.1, st1go * 1.6, J.look(Kit.hue(R1fq, (i1gx == 7.0 ? 0.0 : 0.3)), 0.8, 1.0));
				}
				if (i1gx % 2.0 == 0.0) {
					Kit.mote(g1fk, 0.0, w1h0 * 0.6 + (((t1fl * 5.0 + (i1gx * 0.3)) % 1.0) * 0.3), 0.0, 0.11 * S1fs, Kit.hue(R1fq, 0.4 + (((t1fl * 5.0 + (i1gx * 0.3)) % 1.0) * 0.5)), Double.NaN, (Mat) null);
				}
				return null;
			});
						g1fk.d--;
						Kit.shed(g1fk, (Fn) a235 -> {
				double s1h5 = J.dbl(a235, 0);
				return ((Arr) (J.call(at1g4, (Object) ((s1h5 - T0) / (T1 - T0) - (b1fv_ * 0.02) - 0.03))));
			}, t1fl, T0, T1, 10.0 + (k1fn * 10.0), R1fq, b1fv_ * 30.0, J.obj("v", (Object) (0.8), "s", (Object) (0.13), "life", (Object) (0.5), "fall", (Object) (1.5)));
						Arr p1h6 = ((Arr) (J.call(at1g4, (Object) u1fx)));
						if (b1fv_ < 2.0) {
						}
					}
					if (end1fy > 0.0) {
						Arr p1h7 = ((Arr) (J.call(P1fw, (Object) (1.0))));
						Kit.burst(g1fk, p1h7.n(0.0), 0.5, p1h7.n(2.0), end1fy, 0.45, 10.0 + (k1fn * 5.0), 1.0 + (k1fn * 0.25), 0.2, R1fq, b1fv_ * 40.0, 0.7);
					}
				}
			}
			if (k1fn == 3.0) {
				double q1h8 = t1fl - FL;
				if ((q1h8 > 0.0 && q1h8 < 0.3)) {
				}
			}
			if (t1fl < T0 + 0.1) {
				Kit.gather(g1fk, Kit.tipOf(CZ), t1fl, -0.2, T0, Kit.nn(8.0 + (k1fn * 5.0)), 1.0, R1fq, 5.0, (Obj) null);
				double u1h9 = Kit.seg(t1fl, T0 - 0.25, T0);
				if (u1h9 > 0.0) {
					Arr p1ha = Arr.of(Kit.lerp(0.45, 0.4, u1h9), Kit.lerp(2.35, 0.3, u1h9 * u1h9) + (Math.sin(u1h9 * Kit.PI) * 0.5), Kit.lerp(CZ - 1.35, 4.4, u1h9));
					{
						double i1hb = 0.0;
						for (; i1hb < 5.0; i1hb++) {
							Kit.mote(g1fk, p1ha.n(0.0) + (Math.cos(t1fl * 20.0 + i1hb) * 0.16), p1ha.n(1.0) + (Math.sin(t1fl * 20.0 + i1hb) * 0.16), p1ha.n(2.0), 0.22, Kit.hue(R1fq, i1hb * 0.15), Double.NaN, (Mat) null);
						}
					}
				}
			}
			double up1hc = J.back(Kit.seg(t1fl, 0.05, 0.3));
			double dn1hd = J.in2(Kit.seg(t1fl, T0 - 0.2, T0));
			double rc1he = J.io(Kit.seg(t1fl, 3.1, 3.6));
			return null;
		}));
	}
}
