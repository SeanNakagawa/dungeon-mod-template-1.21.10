package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Worldpull {
	static final double CZ = 7.6;
	static final double T0 = 0.9;
	static final double TC = 4.1;
	static final double TB = 4.55;
	static final Arr CR = Arr.of(0.4, 0.55, 0.72, 1.0);
	static final Arr DR = Arr.of(1.7, 2.4, 3.3, 4.7);
	static final Arr HY = Arr.of(2.1, 2.5, 3.0, 3.7);
	static final Obj memo = new Obj();

	private Worldpull() {
	}

	static Arr cracksFor(double k370) {
		return (((((Arr) (J.idx(memo, (Object) k370)))) != null) ? ((Arr) (J.idx(memo, (Object) k370))) : ((Arr) (J.set(memo, (Object) k370, Kit.cracks(77.0 + k370, 0.0, 0.0, 7.0 + (k370 * 2.0), 2.6 + (k370 * 1.1), Double.NaN, Double.NaN, Double.NaN)))));
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "worldpull", "school", "gravity", "ult", (Object) true, "slot", "Q, ultimate", "dur", (Object) (7.0), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "core", "label", "Core", "list", Arr.all(Arr.all("disc", "Burning ring"), Arr.all("twin", "Two cores"), Arr.all("cage", "Spinning cage"))), J.obj("id", "end", "label", "Finish", "list", Arr.all(Arr.all("burst", "Bursts out"), Arr.all("press", "Presses flat"), Arr.all("fling", "Flings them up")))), "cast", (Fn) a584 -> {
			Cuboids g345 = ((Cuboids) (J.arg(a584, 0)));
			double t346 = J.dbl(a584, 1);
			Obj env347 = ((Obj) (J.arg(a584, 2)));
			double k348 = J.dbl(a584, 3);
			Obj o349 = ((Obj) (J.arg(a584, 4)));
			Arr F34a = ((Arr) (J.arg(a584, 5)));
			Arr R34b = Kit.pal("gravity");
			double S34c = Math.sqrt(J.SZ);
			double X34d = Kit.AIM.n(0.0);
			double Z34e = Kit.AIM.n(1.0);
			double H34f = HY.n(k348) * S34c;
			double cr34g = CR.n(k348) * S34c;
			double dr34h = DR.n(k348) * S34c;
			double ig34i = J.back(Kit.seg(t346, T0, T0 + 0.5));
			double hungry34j = J.in2(Kit.seg(t346, 1.6, TC));
			double col34k = J.in_(Kit.seg(t346, TC - 0.35, TC));
			boolean quiet34l = (t346 > TC && t346 < TB);
			double dt34m = t346 - TB;
			double wild34n = 1.0 + (hungry34j * 2.2);
			boolean alive34o = (t346 > T0 && t346 < TC);
			if ((t346 > 0.4 && t346 < TC)) {
			}
			if (t346 < T0 + 0.2) {
				Kit.gather(g345, Arr.of(X34d, H34f, Z34e), t346, 0.0, T0 + 0.2, Kit.nn(30.0 + (k348 * 20.0)), 3.0 + k348, R34b, 9.0, J.obj("turn", (Object) (5.0), "h", (Object) (0.8)));
			}
			if (quiet34l) {
				Kit.mote(g345, X34d, H34f, Z34e, 0.16 + (0.06 * Math.sin(t346 * 90.0)), ((Arr) (R34b.at(0.0))), Double.NaN, (Mat) null);
			}
			Arr cores34p = (J.same(((String) (o349.get("core"))), "twin") ? Arr.all(Arr.of(1.0, 0.74), Arr.of(-1.0, 0.74)) : Arr.all(Arr.of(0.0, 1.0)));
			if (alive34o) {
				g345.push().t(X34d, H34f, Z34e);
				double tilt34q = 0.34 + (Math.sin(t346 * 0.7) * 0.07);
				g345.rz(tilt34q * 0.7).rx(0.42 + (Math.sin(t346 * 0.5) * 0.05));
				Arr q568 = cores34p;
				for (int i569 = 0; i569 < q568.size(); i569++) {
					Arr q570 = (Arr) (q568.at(i569));
					double sd34r = q570.n(0);
					double sz34s = q570.n(1);
					double a34t = (t346 * 3.4) * Math.pow(wild34n, 0.5);
					double d34u = ((sd34r * dr34h) * 0.26) * (1.0 - col34k);
					double c34v = (((cr34g * sz34s) * ig34i) * (1.0 + (Math.sin(t346 * 23.0) * 0.02))) * (1.0 - (col34k * 0.92));
					g345.push().t(Math.cos(a34t) * d34u, 0.0, Math.sin(a34t) * d34u);
					Kit.orb(g345, c34v, 5.0 + ((k348 > 1.0) ? 1.0 : 0.0), (Fn) a571 -> {
				double x34w = J.dbl(a571, 0);
				double y34x = J.dbl(a571, 1);
				double z34y = J.dbl(a571, 2);
				return J.obj("k", Kit.INK, "g", (Object) (1.0));
			});
					{
						double i34z = 0.0;
						for (; i34z < (1.0 + ((k348 > 0.0) ? 1.0 : 0.0) + ((k348 > 2.0) ? 1.0 : 0.0)); i34z++) {
							g345.push().ry((-t346) * 0.4 + (i34z * 1.05)).rx(Kit.PI / 2.0);
							Kit.hoop(g345, c34v * (1.18 + (i34z * 0.16)), 0.08 + (k348 * 0.01), R34b, i34z * 0.2, (J.t(i34z) ? 0.7 : 1.0), J.obj("step", (Object) (0.16), "h", (Object) (0.07)));
							g345.d--;
						}
					}
					g345.d--;
				}
				double rows350 = 5.0 + (k348 * 2.0);
				{
					double j351 = 0.0;
					for (; j351 < rows350; j351++) {
						double u352 = j351 / (rows350 - 1.0);
						double r353 = (Kit.lerp(cr34g * (cores34p.size() > 1.0 ? 2.3 : 1.55), dr34h, u352) * ig34i) * (1.0 - col34k);
						double m354 = Math.max(10.0, Math.floor(r353 * 8.0 + .5));
						double w355 = (t346 * (6.5 - (u352 * 4.3))) * Math.pow(wild34n, 0.6);
						{
							double i356 = 0.0;
							for (; i356 < m354; i356++) {
								double a357 = (i356 / m354) * Kit.TAU + w355;
								double clump358 = 0.5 + (0.5 * Math.sin(a357 * 2.0 - (w355 * 2.0) + (u352 * 7.0) + j351));
								double n359 = J.rnd(i356 * 3.0 + (j351 * 17.0));
								if (n359 > 0.55 + (clump358 * 0.5)) {
									continue;
								}
								double h35a = Math.sin(a357 * 3.0 + j351) * 0.05 + (((n359 - 0.5) * 0.12) * (1.0 + u352));
								g345.push().ry(-a357).t(r353, h35a, 0.0).box(Mat.of("mote"), Kit.snap(0.16 + (n359 * 0.12), Double.NaN), 0.07 + (n359 * 0.06), Kit.snap(0.2 + (clump358 * 0.28), Double.NaN), J.look(Kit.hue(R34b, u352 * 0.78 + ((n359 - 0.5) * 0.22)), Kit.snap(1.1 - (u352 * 0.55), 8.0), 1.0));
								g345.d--;
							}
						}
					}
				}
				if (J.same(((String) (o349.get("core"))), "cage")) {
					{
						double i35b = 0.0;
						for (; i35b < 3.0 + k348; i35b++) {
							g345.push().ry((t346 * (1.0 + (i35b * 0.3))) * (J.t(i35b % 2.0) ? 1.0 : -1.0)).rx(i35b * 0.6 + (t346 * 0.9));
							Kit.hoop(g345, ((dr34h * (0.62 + (i35b * 0.07))) * ig34i) * (1.0 - col34k), 0.12, R34b, 0.1 + (i35b * 0.13), 1.0, J.obj("step", (Object) (0.24)));
							{
								double j35c = 0.0;
								for (; j35c < 4.0; j35c++) {
									Arr p35d = Kit.spot(((dr34h * (0.62 + (i35b * 0.07))) * ig34i) * (1.0 - col34k), (j35c / 4.0) * Kit.TAU, Double.NaN);
									Kit.cell(g345, p35d.n(0.0), 0.0, p35d.n(2.0), 0.28 * S34c, 0.28 * S34c, 0.28 * S34c, Kit.hue(R34b, 0.02), 1.0, 1.0);
								}
							}
							g345.d--;
						}
					}
				}
				if (k348 > 1.0) {
					Arr q572 = Arr.of(-1.0, 1.0);
					for (int i573 = 0; i573 < q572.size(); i573++) {
						double s35e = q572.n(i573);
						{
							double j35f = 0.0;
							for (; j35f < 11.0; j35f++) {
								double v35g = j35f / 11.0;
								double y35h = s35e * (cr34g * 1.2 + ((((v35g * (k348 == 3.0 ? 5.4 : 3.0)) * S34c) * ig34i) * (1.0 - col34k)));
								double w35i = ((0.34 * (1.0 - v35g) + 0.06) * S34c) * (1.0 + (0.25 * Math.sin(j35f * 2.0 - (t346 * 26.0))));
								g345.push().t(0.0, y35h, 0.0).ry(t346 * 6.0 + j35f).box(Mat.of("mote"), w35i, (k348 == 3.0 ? 0.52 : 0.3) * S34c, w35i, J.look(Kit.hue(R34b, v35g * 0.6), Kit.snap(Kit.xc(1.0 - (v35g * 0.8)), 8.0), 1.0)).ry(0.8).box(Mat.of("mote"), w35i * 2.2, 0.3 * S34c, w35i * 2.2, J.look(Kit.hue(R34b, 0.35 + (v35g * 0.5)), Kit.snap(Kit.xc(0.4 * (1.0 - v35g)), 8.0), 1.0));
								g345.d--;
							}
						}
					}
				}
				g345.d--;
			}
			if ((t346 > 1.1 && t346 < TC)) {
				double N35j = Kit.nn(14.0 + (k348 * 16.0));
				{
					double i35k = 0.0;
					for (; i35k < N35j; i35k++) {
						double v35l = ((t346 * (0.36 + (J.rnd(i35k) * 0.2))) * Math.pow(wild34n, 0.5) + J.rnd(i35k + 2.0)) % 1.0;
						double a35m = i35k * 2.4 + ((v35l * v35l) * 9.0) + (t346 * 0.4);
						double r35n = Kit.lerp(dr34h * 1.7 + 1.0, cr34g, Math.pow(v35l, 1.4));
						double y35o = Kit.lerp(0.1 + (J.rnd(i35k + 5.0) * 1.2), H34f, J.io(v35l));
						double s35p = (Kit.rr(i35k, 0.14, 0.36) * (1.0 - (v35l * 0.6))) * S34c;
						double c35q = Math.min(1.0, v35l * 6.0);
						g345.push().t(X34d + (Math.cos(a35m) * r35n), y35o, Z34e + (Math.sin(a35m) * r35n)).ry(t346 * 4.0 + i35k).rx(t346 * 3.0 + i35k);
						if ((i35k % 3.0 == 0.0 && k348 > 0.0)) {
							g345.box(Mat.of("stone"), s35p * 1.3, s35p, s35p * 1.2, J.look((v35l > 0.6 ? Arr.of(1.6, 1.1, 0.8) : ((Arr) (null))), c35q, 0.0));
						} else {
							g345.box(Mat.of("mote"), s35p * 0.6, s35p * 0.5, s35p * (1.0 + (v35l * 1.6)), J.look(Kit.hue(R34b, 0.7 - (v35l * 0.65)), Kit.snap(c35q, 8.0), 1.0));
						}
						g345.d--;
					}
				}
			}
			if ((k348 > 1.0 && t346 > 1.8)) {
				double M35r = (k348 == 3.0 ? 4.0 : 3.0);
				double back35s = (dt34m > 0.0 ? J.back(Kit.seg(dt34m, 0.9, 1.4)) : 0.0);
				{
					double x35t = -M35r;
					for (; x35t < M35r; x35t++) {
						{
							double z35u = -M35r;
							for (; z35u < M35r; z35u++) {
								double d35v = J.hypot(x35t + 0.5, z35u + 0.5);
								double id35w = x35t * 13.0 + (z35u * 29.0);
								double s035x = 1.9 + (d35v * 0.33) + (J.rnd(id35w) * 0.4);
								double u35y = (t346 - s035x) / 1.2;
								if (((d35v > M35r - 0.2 || u35y < 0.0) || (k348 == 2.0 && J.rnd(id35w + 3.0) < 0.35))) {
									continue;
								}
								double wx35z = X34d + x35t;
								double wz360 = Z34e + z35u;
								if (back35s < 1.0) {
									g345.b(Mat.of("black"), wx35z + 0.5, 0.012 + (0.004 * back35s), wz360 + 0.5, 0.98, 0.014, 0.98, Look.NONE);
								}
								if (back35s > 0.0) {
									Kit.popTile(g345, wx35z, wz360, (1.0 - back35s) * 0.9 + 0.001, 0.0, 0.0);
									continue;
								}
								if ((u35y < 1.0 && t346 < TC)) {
									double e361 = J.in2(u35y);
									double a362 = Math.atan2(z35u + 0.5, x35t + 0.5) + (e361 * 5.0);
									double r363 = d35v * (1.0 - e361);
									double s364 = 1.0 - (e361 * 0.75);
									g345.push().t(X34d + (Math.cos(a362) * r363), -0.24 + Kit.lerp(0.0, H34f + 0.24, J.io(u35y)), Z34e + (Math.sin(a362) * r363)).ry((-e361) * 5.0).rx(e361 * 7.0).rz(e361 * 4.0).box(Kit.floorMat(wx35z, wz360), 0.96 * s364, 0.5 * s364, 0.96 * s364, J.look((e361 > 0.6 ? Arr.of(1.5, 1.0, 0.8) : Kit.floorTint(wx35z, wz360)), 1.0, 0.0));
									g345.d--;
								}
							}
						}
					}
				}
			}
			if ((t346 > 1.0 && t346 < TC)) {
				{
					double i365 = 0.0;
					for (; i365 < 2.0 + k348; i365++) {
						double v366 = 1.0 - (((t346 * 0.8) * Math.pow(wild34n, 0.4) + (i365 / (2.0 + k348))) % 1.0);
						g345.push().t(X34d, 0.06, Z34e);
						Kit.hoop(g345, (dr34h * 1.35) * v366 + 0.2, 0.1, R34b, 0.2 + (v366 * 0.6), Math.min(1.0, (1.0 - v366) * 3.0) * 0.9, J.obj("gap", (Object) (5.0), "spin", (Object) ((-t346) * 2.0)));
						g345.d--;
					}
				}
			}
			if (dt34m > 0.0) {
				Fn[] orb0367 = {null};
				orb0367[0] = (Fn) a575 -> {
				double q368 = J.dbl(a575, 0);
				double v369 = J.dbl(a575, 1);
				g345.push().t(X34d, H34f, Z34e).ry(t346);
				Kit.orb(g345, q368, 6.0 + k348, (Fn) a574 -> {
					double x36a = J.dbl(a574, 0);
					double y36b = J.dbl(a574, 1);
					double z36c = J.dbl(a574, 2);
					double a36d = J.dbl(a574, 3);
					double b36e = J.dbl(a574, 4);
					double c36f = J.dbl(a574, 5);
					return (J.rnd(a36d * 3.0 + (b36e * 5.0) + (c36f * 7.0)) < v369 * 0.8 + 0.35 ? ((Obj) (null)) : J.obj("k", Kit.hue(R34b, 0.1 + (v369 * 0.7)), "c", (Object) (Kit.snap(0.7 * (1.0 - v369), 8.0)), "g", (Object) (1.0)));
				});
				g345.d--;
				return null;
			};
				double u36g = Kit.c01(dt34m / 0.9);
				boolean pr36h = J.same(((String) (o349.get("end"))), "press");
				double by36i = (pr36h ? 0.3 : H34f);
				if (dt34m < 0.12) {
					Arr q576 = Arr.all(Arr.of(4.0 + (k348 * 1.6), 0.2), Arr.of(0.2, 3.0 + k348));
					for (int i577 = 0; i577 < q576.size(); i577++) {
						Arr q578 = (Arr) (q576.at(i577));
						double a36j = q578.n(0);
						double b36k = q578.n(1);
						g345.b(Mat.of("mote"), X34d, by36i, Z34e, a36j * S34c, b36k * S34c, 0.2, J.look(((Arr) (R34b.at(0.0))), 1.0, 1.0));
					}
				}
				Kit.burst(g345, X34d, by36i, Z34e, dt34m, 0.75, 30.0 + (k348 * 16.0), 2.6 + (k348 * 1.1), 0.3, R34b, 60.0, 0.5);
				if (u36g < 1.0) {
					Arr q579 = Arr.all(Arr.of(0.0, (pr36h ? 0.08 : H34f), (pr36h ? 0.0 : 0.34)), Arr.of(0.1, 0.08, 0.0), Arr.of(0.22, (pr36h ? 0.08 : H34f * 0.5), (pr36h ? 0.0 : -0.2))).slice(0.0, 2.0 + ((k348 > 1.0) ? 1.0 : 0.0));
					for (int i580 = 0; i580 < q579.size(); i580++) {
						Arr q581 = (Arr) (q579.at(i580));
						double q36l = q581.n(0);
						double y36m = q581.n(1);
						double tl36n = q581.n(2);
						double v36o = Kit.c01((dt34m - q36l) / 0.9);
						if (v36o > 0.0) {
							g345.push().t(X34d, y36m, Z34e).rz(tl36n);
							Kit.hoop(g345, (J.out(v36o) * (3.2 + (k348 * 1.7))) * J.SZ, 0.22, R34b, v36o * 0.8, 1.0 - v36o, J.obj("h", (Object) (0.12), "step", (Object) (0.34)));
							g345.d--;
						}
					}
					if (!(pr36h)) {
						J.call(orb0367[0], (Object) ((J.out(u36g) * (1.8 + (k348 * 0.8))) * S34c), (Object) u36g);
					}
				}
				if (J.same(((String) (o349.get("end"))), "fling")) {
					double c36p = Kit.sm(dt34m, 0.0, 0.06, 0.3, 0.8);
					Kit.lightshaft(g345, X34d, Z34e, 0.0, ((6.0 + (k348 * 2.0)) * S34c) * J.out(Kit.seg(dt34m, 0.0, 0.2)), (0.5 + (k348 * 0.22)) * S34c, t346, R34b, c36p);
				}
				{
					double i36q = 0.0;
					for (; i36q < Kit.nn(14.0 + (k348 * 14.0)); i36q++) {
						double a36r = J.rnd(i36q) * Kit.TAU;
						double v36s = Kit.rr(i36q + 1.0, 2.0, 5.0 + (k348 * 1.4));
						double s36t = Kit.rr(i36q + 2.0, 0.14, 0.36);
						Kit.chunk(g345, (J.t(i36q % 3.0) ? Mat.of("stone") : Mat.of("mote")), s36t, s36t * 0.8, s36t, X34d + (Math.cos(a36r) * 0.5), by36i, Z34e + (Math.sin(a36r) * 0.5), Math.cos(a36r) * v36s, Kit.rr(i36q + 3.0, 0.0, 5.0), Math.sin(a36r) * v36s, dt34m, 400.0 + i36q, 1.1, (J.t(i36q % 3.0) ? J.EMPTY : J.obj("k", Kit.hue(R34b, J.rnd(i36q) * 0.5), "g", (Object) (1.0))));
					}
				}
				if ((pr36h && k348 > 0.0)) {
					Arr q582 = cracksFor(k348);
					for (int i583 = 0; i583 < q582.size(); i583++) {
						Obj s36u = ((Obj) (q582.at(i583)));
						if (s36u.n("d") < dt34m * 22.0) {
							g345.b(Mat.of("mote"), X34d + s36u.n("x"), 0.035, Z34e + s36u.n("z"), s36u.n("sx"), 0.014, s36u.n("sz"), J.look(Kit.hue(R34b, 0.15 + (s36u.n("d") * 0.08)), Kit.snap(1.0 - Kit.seg(dt34m, 0.7, 1.7), 8.0), 1.0));
						}
					}
				}
			}
			double pr036v = J.io(Kit.seg(t346, 0.1, T0));
			double hold36w = Kit.sm(t346, T0, 1.6, TC - 0.3, TC);
			double sq36x = J.in2(Kit.seg(t346, TC - 0.3, TC));
			double op36y = J.back(Kit.seg(t346, TB - 0.05, TB + 0.15));
			double rc36z = J.io(Kit.seg(t346, 5.3, 5.9));
			return null;
		}));
	}
}
