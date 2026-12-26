package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class EmberDandelion {
	static final double CZ = 5.6;
	static final Arr N = Arr.of(9.0, 16.0, 26.0, 40.0);
	static final double RE = 2.1;
	static final Arr MATES = Arr.all(Arr.all((Object) (3.3), (Object) (0.1), (Object) (0.6), "mark"), Arr.all((Object) (-3.4), (Object) (-0.9), (Object) (-0.7), "bers"));

	private EmberDandelion() {
	}

	static Arr mates(double k1xm) {
		return MATES.slice(0.0, (k1xm > 0.0 ? 2.0 : 1.0));
	}

	static Arr golden(double i1xn) {
		double y1xo = 1.0 - (2.0 * ((i1xn * 0.7549 + 0.3) % 1.0));
		double a1xp = (i1xn * 0.5698) * Kit.TAU;
		double r1xq = Math.sqrt(1.0 - (y1xo * y1xo));
		return Arr.of(Math.cos(a1xp) * r1xq, y1xo, Math.sin(a1xp) * r1xq);
	}

	static double leave(double i1xr) {
		return 0.06 + (J.rnd(i1xr * 3.0 + 2.0) * 0.24);
	}

	static double lands(double i1xs) {
		return leave(i1xs) + 0.62 + (J.rnd(i1xs * 5.0 + 1.0) * 0.5);
	}

	static double mateSeed(double j1xt) {
		return J.FOES.size() + j1xt;
	}

	static Arr goal(double i1xu, Arr F1xv, Obj o1xw, double k1xx) {
		if (i1xu < F1xv.size()) {
			return Arr.of(((Arr) (F1xv.at(i1xu))).n(0.0), ((Arr) (F1xv.at(i1xu))).n(1.0) + 0.15);
		}
		Arr m1xy = ((Arr) (mates(k1xx).at(i1xu - F1xv.size())));
		if (((m1xy) != null)) {
			return Arr.of(m1xy.n(0.0) + 0.15, m1xy.n(1.0) - 0.55);
		}
		if (J.same(((String) (o1xw.get("wind"))), "march")) {
			return Arr.of(Math.sin(i1xu * 1.1) * 0.6, Kit.lerp(3.0, -7.4, (i1xu - F1xv.size()) / N.n(k1xx)));
		}
		double a1xz = (J.rnd(i1xu * 7.0 + 3.0) - 0.5) * 1.35;
		double d1y0 = 3.4 + (J.rnd(i1xu * 5.0 + 8.0) * 6.4);
		return Arr.of((Math.sin(a1xz) * d1y0) * Math.sqrt(J.SZ), CZ - (Math.cos(a1xz) * d1y0));
	}

	static void seed(Cuboids g1y1, Arr p1y2, double s1y3, double a1y4, Arr R1y5, double c1y6, double t1y7, double i1y8) {
		Arr G1y9 = Kit.pal("gold");
		g1y1.push().t(p1y2.n(0.0), p1y2.n(1.0), p1y2.n(2.0)).ry(a1y4).rz(Math.sin(t1y7 * 3.0 + i1y8) * 0.35).sc(s1y3);
		Kit.cell(g1y1, 0.0, 0.0, 0.0, 0.13, 0.17, 0.13, ((Arr) (G1y9.at(1.0))), c1y6, 1.0);
		Kit.cell(g1y1, 0.0, 0.2, 0.0, 0.05, 0.3, 0.05, Kit.hue(R1y5, 0.3), c1y6, Double.NaN);
		{
			double j1ya = 0.0;
			for (; j1ya < 3.0; j1ya++) {
				g1y1.push().t(0.0, 0.36, 0.0).ry((j1ya * Kit.PI) / 3.0);
				Kit.cell(g1y1, 0.0, 0.0, 0.0, 0.46, 0.04, 0.05, ((Arr) (R1y5.at(0.0))).map((Fn) a339 -> {
			double v1yb = J.dbl(a339, 0);
			return (Object) ((v1yb + 2.0) / 3.0);
		}), c1y6 * 0.95, 1.0);
				Kit.cell(g1y1, 0.24, 0.04, 0.0, 0.07, 0.07, 0.07, ((Arr) (R1y5.at(1.0))), c1y6, Double.NaN);
				Kit.cell(g1y1, -0.24, 0.04, 0.0, 0.07, 0.07, 0.07, ((Arr) (R1y5.at(1.0))), c1y6, Double.NaN);
				g1y1.d--;
			}
		}
		g1y1.d--;
	}

	static void flower(Cuboids g1yc, double x1yd, double z1ye, double s1yf, double q1yg, Arr R1yh, double t1yi, double i1yj, double c1yk) {
		Arr G1yl = Kit.pal("gold");
		double h1ym = (0.5 + (J.rnd(i1yj) * 0.3)) * s1yf;
		double w1yn = Math.sin(t1yi * 2.4 + i1yj) * 0.04;
		Kit.cell(g1yc, x1yd, h1ym / 2.0, z1ye, 0.07 * s1yf, h1ym, 0.07 * s1yf, Kit.hue(R1yh, 0.5), c1yk, 0.8);
		Arr q340 = Arr.of(-1.0, 1.0);
		for (int i341 = 0; i341 < q340.size(); i341++) {
			double e1yo = q340.n(i341);
			Kit.cell(g1yc, x1yd + ((e1yo * 0.16) * s1yf), 0.05, z1ye, 0.26 * s1yf, 0.05, 0.12 * s1yf, Kit.hue(R1yh, 0.35), c1yk, 0.8);
		}
		if (q1yg < 0.5) {
			Kit.cell(g1yc, x1yd + w1yn, h1ym + 0.04, z1ye, 0.32 * s1yf, 0.12 * s1yf, 0.32 * s1yf, ((Arr) (G1yl.at(2.0))), c1yk, 0.95);
			Kit.cell(g1yc, x1yd + w1yn, h1ym + 0.12, z1ye, 0.2 * s1yf, 0.1 * s1yf, 0.2 * s1yf, ((Arr) (G1yl.at(1.0))), c1yk, 1.0);
		} else {
			{
				double j1yp = 0.0;
				for (; j1yp < 12.0; j1yp++) {
					Arr d1yq = golden(j1yp);
					Kit.mote(g1yc, x1yd + w1yn + ((d1yq.n(0.0) * 0.24) * s1yf), h1ym + 0.12 + ((d1yq.n(1.0) * 0.24) * s1yf), z1ye + ((d1yq.n(2.0) * 0.24) * s1yf), 0.1 * s1yf, ((Arr) (R1yh.at((J.t(j1yp % 3.0) ? 0.0 : 1.0)))), c1yk, (Mat) null);
				}
			}
		}
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "ember-dandelion", "school", "nature", "slot", "Z", "dur", (Object) (4.3), "cz", (Object) CZ, "mark", (Object) (1.0), "opts", Arr.all(J.obj("id", "wind", "label", "Petals fly", "list", Arr.all(Arr.all("drift", "In a fan"), Arr.all("spiral", "In a spiral"), Arr.all("march", "In a line"))), J.obj("id", "land", "label", "Where they land", "list", Arr.all(Arr.all("root", "Take root and heal"), Arr.all("pop", "Just pop"), Arr.all("chain", "Tie together with light")))), "hits", (Fn) a343 -> {
			double k1yr = J.dbl(a343, 0);
			Arr F1ys = ((Arr) (J.arg(a343, 1)));
			return F1ys.map((Fn) a342 -> {
				Arr f1yt = ((Arr) (J.arg(a342, 0)));
				double i1yu = J.dbl(a342, 1);
				return J.join(Arr.of((Object) (lands(i1yu))), (k1yr > 2.0 ? Arr.of(RE + 0.28 + (i1yu * 0.03)) : new Arr()));
			});
		}, "cast", (Fn) a349 -> {
			Cuboids g1yv = ((Cuboids) (J.arg(a349, 0)));
			double t1yw = J.dbl(a349, 1);
			Obj env1yx = ((Obj) (J.arg(a349, 2)));
			double k1yy = J.dbl(a349, 3);
			Obj o1yz = ((Obj) (J.arg(a349, 4)));
			Arr F1z0 = ((Arr) (J.arg(a349, 5)));
			Obj cam1z1 = ((Obj) (J.arg(a349, 6)));
			Arr R1z2 = Kit.pal("nature");
			Arr H1z3 = Arr.of(0.4, 2.35, CZ - 1.5);
			double hr1z4 = (0.36 + (k1yy * 0.06)) * Math.sqrt(J.SZ);
			double n1z5 = Math.min(110.0, Kit.nn(N.n(k1yy)));
			double S1z6 = Math.sqrt(J.SZ);
			double end1z7 = Kit.seg(t1yw, 3.3, 4.0);
			boolean root1z8 = !J.same(((String) (o1yz.get("land"))), "pop");
			Fn at1zl = (Fn) a344 -> {
				double i1z9 = J.dbl(a344, 0);
				double q1za = J.dbl(a344, 1);
				Arr d1zb = golden(i1z9);
				Arr L1zc = goal(i1z9, F1z0, o1yz, k1yy);
				Arr a1zd = Arr.of(H1z3.n(0.0) + (d1zb.n(0.0) * hr1z4), H1z3.n(1.0) + (d1zb.n(1.0) * hr1z4), H1z3.n(2.0) + (d1zb.n(2.0) * hr1z4));
				double e1ze = 1.0 - Math.pow(1.0 - q1za, 1.7);
				double sw1zf = Math.sin(q1za * Kit.PI);
				double x1zg = Kit.lerp(a1zd.n(0.0), L1zc.n(0.0), e1ze);
				double z1zh = Kit.lerp(a1zd.n(2.0), L1zc.n(1.0), e1ze);
				double y1zi = Kit.lerp(a1zd.n(1.0), 0.2, Math.pow(q1za, 2.3)) + (sw1zf * (0.2 + (J.rnd(i1z9) * 0.55)));
				if (J.same(((String) (o1yz.get("wind"))), "spiral")) {
					double w1zj = q1za * 9.0 + (i1z9 * 2.4);
					double r1zk = (sw1zf * 1.15) * S1z6;
					x1zg += Math.cos(w1zj) * r1zk;
					y1zi = Math.max(0.2, y1zi + ((Math.sin(w1zj) * r1zk) * 0.7));
				} else {
					x1zg += (Math.sin(q1za * 6.0 + i1z9) * 0.18) * sw1zf;
					z1zh += (Math.cos(q1za * 5.0 + (i1z9 * 2.0)) * 0.15) * sw1zf;
				}
				return Arr.of(x1zg, y1zi, z1zh);
			};
			if (t1yw < 0.3) {
				double c1zm = 1.0 - Kit.seg(t1yw, 0.16, 0.3);
				Kit.mote(g1yv, H1z3.n(0.0), H1z3.n(1.0), H1z3.n(2.0), 0.24, ((Arr) (R1z2.at(0.0))), c1zm, (Mat) null);
				{
					double i1zn = 0.0;
					for (; i1zn < n1z5; i1zn++) {
						if (t1yw < leave(i1zn)) {
							Arr d1zo = golden(i1zn);
							Kit.glowRod(g1yv, H1z3, Arr.of(H1z3.n(0.0) + (d1zo.n(0.0) * hr1z4), H1z3.n(1.0) + (d1zo.n(1.0) * hr1z4), H1z3.n(2.0) + (d1zo.n(2.0) * hr1z4)), 0.05, R1z2, 0.3, 0.8);
							Kit.mote(g1yv, H1z3.n(0.0) + (d1zo.n(0.0) * hr1z4), H1z3.n(1.0) + (d1zo.n(1.0) * hr1z4), H1z3.n(2.0) + (d1zo.n(2.0) * hr1z4), 0.14, ((Arr) (R1z2.at((J.t(i1zn % 3.0) ? 0.0 : 1.0)))), Double.NaN, (Mat) null);
						}
					}
				}
			}
			if (t1yw < 0.75) {
				{
					double i1zp = 0.0;
					for (; i1zp < 12.0 + (k1yy * 5.0); i1zp++) {
						double u1zq = Kit.seg(t1yw, i1zp * 0.012, 0.28 + (i1zp * 0.018));
						double a1zr = i1zp * 2.4;
						if ((u1zq > 0.0 && u1zq < 1.0)) {
							g1yv.b(Mat.of("mote"), H1z3.n(0.0) + (Math.cos(a1zr) * (0.15 + (u1zq * 0.9))), H1z3.n(1.0) - 0.2 + (Math.sin(a1zr) * (0.15 + (u1zq * 0.5))), H1z3.n(2.0) - (u1zq * (4.0 + (J.rnd(i1zp) * 3.0))), 0.06, 0.06, 0.85, J.look(Kit.hue(Kit.pal("wind"), u1zq * 0.5), 0.7 * (1.0 - u1zq), 0.9));
						}
					}
				}
			}
			{
				double i1zs = 0.0;
				for (; i1zs < n1z5; i1zs++) {
					double l1zt = leave(i1zs);
					double T1zu = lands(i1zs);
					double q1zv = (t1yw - l1zt) / (T1zu - l1zt);
					if (q1zv < 0.0) {
						continue;
					}
					Arr L1zw = goal(i1zs, F1z0, o1yz, k1yy);
					double dt1zx = t1yw - T1zu;
					if (q1zv < 1.0) {
						Arr p1zy = ((Arr) (J.call(at1zl, (Object) i1zs, (Object) q1zv)));
						seed(g1yv, p1zy, 1.0 + (k1yy * 0.05), t1yw * 2.4 + i1zs, R1z2, 1.0, t1yw, i1zs);
						double m1zz = Math.floor((3.0 + k1yy) * J.TRAIL + .5);
						{
							double j200 = 1.0;
							for (; j200 <= m1zz; j200++) {
								double e201 = q1zv - (j200 * 0.035);
								if (e201 > 0.0) {
									Arr w202 = ((Arr) (J.call(at1zl, (Object) i1zs, (Object) e201)));
									Kit.mote(g1yv, w202.n(0.0), w202.n(1.0) + 0.1, w202.n(2.0), 0.08 * (1.0 - (j200 / (m1zz + 2.0))), Kit.hue(R1z2, 0.1 + ((j200 / m1zz) * 0.6)), 0.85, (Mat) null);
								}
							}
						}
						continue;
					}
					Kit.burst(g1yv, L1zw.n(0.0), (i1zs < F1z0.size() ? 0.7 : 0.2), L1zw.n(1.0), dt1zx, 0.35, 5.0 + (k1yy * 2.0), 0.55 + (k1yy * 0.08), 0.13, R1z2, i1zs * 9.0, 0.4);
					if (!(root1z8)) {
						continue;
					}
					double gr203 = J.back(Kit.seg(dt1zx, 0.02, 0.28));
					double c204 = 1.0 - end1z7;
					double white205 = (k1yy == 3.0 ? Kit.seg(t1yw, RE - 0.4, RE - 0.15) : 0.0);
					double x206 = L1zw.n(0.0) + (i1zs < F1z0.size() ? 0.55 : 0.0);
					double z207 = L1zw.n(1.0) + (i1zs < F1z0.size() ? 0.45 : 0.0);
					if (((gr203 > 0.0 && c204 > 0.0) && !(((k1yy == 3.0 && t1yw > RE + 0.1) && J.t(i1zs % 3.0))))) {
						flower(g1yv, x206, z207, ((0.85 + (k1yy * 0.08)) * S1z6) * gr203, ((k1yy == 3.0 && t1yw > RE) ? 0.0 : white205), R1z2, t1yw, i1zs, c204);
					}
					if ((J.same(((String) (o1yz.get("land"))), "chain") && i1zs > 0.0)) {
						double j208 = i1zs - 1.0;
						double b209 = Math.max(T1zu, lands(j208));
						double v20a = Kit.seg(t1yw, b209, b209 + 0.25);
						Arr M20b = goal(j208, F1z0, o1yz, k1yy);
						double cc20c = 1.0 - Kit.seg(t1yw, b209 + 1.0, b209 + 1.5);
						if ((v20a > 0.0 && cc20c > 0.0)) {
							Kit.glowRod(g1yv, Arr.of(L1zw.n(0.0), 0.08, L1zw.n(1.0)), Arr.of(Kit.lerp(L1zw.n(0.0), M20b.n(0.0), v20a), 0.08, Kit.lerp(L1zw.n(1.0), M20b.n(1.0), v20a)), 0.09, R1z2, 0.15, cc20c);
						}
					}
				}
			}
			if (k1yy > 1.0) {
				double q20d = Kit.seg(t1yw, 0.9, 1.6);
				double c20e = 1.0 - end1z7;
				double r20f = 3.5 * S1z6;
				double m20g = Kit.xn((k1yy > 2.0 ? 72.0 : 48.0));
				if (c20e > 0.0) {
					{
						double i20h = 0.0;
						for (; i20h < m20g; i20h++) {
							if (i20h / m20g < q20d) {
								double a20i = (i20h / m20g) * Kit.TAU;
								double h20j = ((0.34 + (0.3 * J.rnd(i20h))) * J.back(Kit.seg(t1yw, 0.9 + ((i20h / m20g) * 0.7), 1.15 + ((i20h / m20g) * 0.7)))) * c20e;
								double w20k = Math.sin(t1yw * 2.6 + (a20i * 3.0)) * 0.12;
								g1yv.push().t(Kit.AIM.n(0.0) + (Math.cos(a20i) * r20f), 0.0, Kit.AIM.n(1.0) + 1.0 + (Math.sin(a20i) * r20f)).rz(w20k).rx(w20k * 0.6);
								Kit.cell(g1yv, 0.0, h20j / 2.0, 0.0, 0.09, h20j, 0.09, Kit.hue(R1z2, 0.3 + (J.rnd(i20h) * 0.3)), 1.0, 0.85);
								if (i20h % 4.0 == 0.0) {
									Kit.cell(g1yv, 0.0, h20j + 0.05, 0.0, 0.13, 0.13, 0.13, ((Arr) (Kit.pal("gold").at(1.0))), 1.0, 1.0);
								}
								g1yv.d--;
							}
						}
					}
				}
			}
			if (k1yy == 3.0) {
				double dt20l = t1yw - RE;
				if (dt20l > 0.0) {
					{
						double i20m = 0.0;
						for (; i20m < Kit.nn(80.0); i20m++) {
							Arr L20n = goal(i20m % n1z5, F1z0, o1yz, k1yy);
							double u20o = Kit.c01((dt20l - (J.rnd(i20m) * 0.12)) / Kit.rr(i20m, 0.9, 1.4));
							if ((u20o <= 0.0 || u20o >= 1.0)) {
								continue;
							}
							double a20p = Math.atan2(L20n.n(1.0) - Kit.AIM.n(1.0), L20n.n(0.0)) + (u20o * 1.6) + (J.rnd(i20m) * 0.6);
							double d20q = J.hypot(L20n.n(0.0), L20n.n(1.0) - Kit.AIM.n(1.0)) * (1.0 + (J.out(u20o) * 0.35)) + (J.out(u20o) * 1.2);
							seed(g1yv, Arr.of(Math.cos(a20p) * d20q, 0.5 + (Math.sin((u20o * Kit.PI) * 0.8) * (1.6 + (J.rnd(i20m + 3.0) * 1.6))), Kit.AIM.n(1.0) + (Math.sin(a20p) * d20q)), 0.9, t1yw * 3.0 + i20m, R1z2, (u20o > 0.8 ? 0.6 : 1.0), t1yw, i20m);
						}
					}
					Arr q345 = Arr.of(0.0, 0.14);
					for (int i346 = 0; i346 < q345.size(); i346++) {
						double w20r = q345.n(i346);
						if ((dt20l > w20r && dt20l < w20r + 0.8)) {
							g1yv.push().t(Kit.AIM.n(0.0), 0.07, Kit.AIM.n(1.0) + 1.0);
							Kit.hoop(g1yv, (J.out((dt20l - w20r) / 0.8) * 5.4) * S1z6, 0.15, R1z2, (dt20l - w20r) * 0.6, 1.0 - ((dt20l - w20r) / 0.8), J.obj("gap", (Object) ((J.t(w20r) ? 4.0 : 0.0))));
							g1yv.d--;
						}
					}
					if (dt20l < 0.3) {
					}
				}
			}
			mates(k1yy).forEach((Fn) a348 -> {
				Arr m20s = ((Arr) (J.arg(a348, 0)));
				double j20t = J.dbl(a348, 1);
				double T20u = lands(mateSeed(j20t));
				Arr L20v = Arr.all(Arr.of(T20u, 0.16 + (k1yy * 0.03)));
				if (root1z8) {
					{
						double q20w = 1.0;
						for (; q20w < 4.0; q20w++) {
							L20v.push(Arr.of(T20u + (q20w * 0.55), 0.05));
						}
					}
				}
				if (k1yy == 3.0) {
					L20v.push(Arr.of(RE + 0.3, 0.22));
				}
				Kit.healed(g1yv, cam1z1, m20s, t1yw, 0.3 + (j20t * 0.08), L20v.sort((Fn) a347 -> {
					Arr a20x = ((Arr) (J.arg(a347, 0)));
					Arr b20y = ((Arr) (J.arg(a347, 1)));
					return (Object) (a20x.n(0.0) - b20y.n(0.0));
				}), R1z2, 6.0 + (k1yy * 2.0), j20t * 50.0);
				return null;
			});
			if (t1yw < 1.4) {
			}
			double bl20z = Kit.sm(t1yw, 0.0, 0.09, 0.5, 0.95);
			return null;
		}));
	}
}
