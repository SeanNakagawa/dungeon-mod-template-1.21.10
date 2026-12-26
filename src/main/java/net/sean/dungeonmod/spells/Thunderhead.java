package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Thunderhead {
	static final double CZ = 6.2;
	static final Arr N = Arr.of(9.0, 16.0, 26.0, 42.0);
	static final Arr RAD = Arr.of(1.1, 1.7, 2.3, 3.1);
	static final double T1 = 1.5;
	static final double T2 = 3.15;

	private Thunderhead() {
	}

	static Arr mid(double t171, Obj o172) {
		double q173 = (J.same(((String) (o172.get("moves"))), "roam") ? Kit.sm(t171, 1.1, 1.5, 3.0, 3.3) : 0.0);
		double a174 = (t171 - 1.1) * 2.6;
		return Arr.of((Math.sin(a174) * 1.7) * q173, Kit.AIM.n(1.0) + ((Math.cos(a174) * 1.3) * q173) - (0.2 * q173));
	}

	static Arr strikes(double k175, Arr F176) {
		double n177 = Arr.of(1.0, 2.0, 4.0, 5.0).n(k175);
		Arr out178 = new Arr();
		{
			double i179 = 0.0;
			for (; i179 < n177; i179++) {
				out178.push(Arr.of(Kit.lerp(T1 + 0.15, 2.75, (n177 > 1.0 ? i179 / (n177 - 1.0) : 1.0)), i179 % F176.size()));
			}
		}
		return out178;
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "thunderhead", "slot", "Z", "dur", (Object) (4.3), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "weather", "label", "Weather", "list", Arr.all(Arr.all("thunder", "Thunder"), Arr.all("hail", "Hail"), Arr.all("snow", "Blizzard"))), J.obj("id", "moves", "label", "Cloud", "list", Arr.all(Arr.all("stay", "Stays put"), Arr.all("roam", "Wanders")))), "hits", (Fn) a182 -> {
			double k17a = J.dbl(a182, 0);
			Arr F17b = ((Arr) (J.arg(a182, 1)));
			Obj o17c = ((Obj) (J.arg(a182, 2)));
			Arr s17d = strikes(k17a, F17b);
			return F17b.map((Fn) a181 -> {
				Arr f17e = ((Arr) (J.arg(a181, 0)));
				double i17f = J.dbl(a181, 1);
				Arr h17i = s17d.filter((Fn) a179 -> {
					Arr x17g = ((Arr) (J.arg(a179, 0)));
					return (Object) (x17g.n(1.0) == i17f);
				}).map((Fn) a180 -> {
					Arr x17h = ((Arr) (J.arg(a180, 0)));
					return (Object) (x17h.n(0.0) + 0.02);
				});
				if ((k17a == 3.0 || (k17a > 0.0 && i17f < 1.0 + k17a))) {
					h17i.push((Object) (T2 + 0.02 + (i17f * 0.02)));
				} else if ((!(J.t(h17i.size())) && i17f == 0.0)) {
					h17i.push((Object) T2);
				}
				return h17i;
			});
		}, "cast", (Fn) a192 -> {
			Cuboids g17j = ((Cuboids) (J.arg(a192, 0)));
			double t17k = J.dbl(a192, 1);
			Obj env17l = ((Obj) (J.arg(a192, 2)));
			double k17m = J.dbl(a192, 3);
			Obj o17n = ((Obj) (J.arg(a192, 4)));
			Arr F17o = ((Arr) (J.arg(a192, 5)));
			String w17p = ((String) (o17n.get("weather")));
			Arr R17q = Kit.pal((J.same(w17p, "thunder") ? "storm" : "frost"));
			Arr B17r = Kit.pal((J.same(w17p, "thunder") ? "water" : "frost"));
			double r17s = RAD.n(k17m) * J.SZ;
			double H17t = 3.9 + (k17m * 0.25);
			Arr c17u = mid(t17k, o17n);
			Arr S17v = strikes(k17m, F17o);
			double cut17w = Kit.seg(t17k, 3.35, 4.0);
			double fl17x = Math.floor(t17k * 22.0);
			if (k17m > 1.0) {
			}
			double flash17y = 0.0;
			Arr q183 = S17v;
			for (int i184 = 0; i184 < q183.size(); i184++) {
				Arr q185 = (Arr) (q183.at(i184));
				double s17z = q185.n(0);
				if ((t17k > s17z && t17k < s17z + 0.12)) {
					flash17y = 1.0;
				}
			}
			if ((t17k > T2 && t17k < T2 + 0.16)) {
				flash17y = 1.0;
			}
			if (((k17m > 0.0 && t17k > 1.0) && J.rnd(fl17x) > 0.86)) {
				flash17y = Math.max(flash17y, 0.5);
			}
			double n180 = Kit.nn(N.n(k17m));
			{
				double i181 = 0.0;
				for (; i181 < n180; i181++) {
					double a182 = i181 * 2.4 + (k17m == 3.0 ? t17k * 1.1 : Math.sin(t17k * 0.8 + i181) * 0.1);
					double d183 = Math.sqrt((i181 + 0.5) / n180);
					boolean low184 = i181 % 3.0 == 0.0;
					double x185 = c17u.n(0.0) + ((Math.cos(a182) * r17s) * d183);
					double z186 = c17u.n(1.0) + (((Math.sin(a182) * r17s) * d183) * 0.85);
					double y187 = H17t + (low184 ? -0.12 : ((1.0 - (d183 * d183)) * (0.65 + (k17m * 0.22))) * Kit.rr(i181, 0.5, 1.1)) + (Math.sin(t17k * 1.6 + i181) * 0.05);
					double s0188 = 0.15 + (J.rnd(i181) * 0.45);
					double u189 = J.io(Kit.seg(t17k, s0188, s0188 + 0.65));
					if (u189 <= 0.0) {
						continue;
					}
					double away18a = J.in2(Kit.seg(cut17w, J.rnd(i181) * 0.4, 0.6 + (J.rnd(i181) * 0.4)));
					if (away18a >= 1.0) {
						continue;
					}
					double s18b = (((Kit.rr(i181 + 3.0, 0.75, 1.25) * (0.55 + (k17m * 0.08))) * Math.sqrt(J.SZ)) * Kit.lerp(0.3, 1.0, u189)) * (1.0 - (away18a * 0.7));
					Object lit18c = (J.t(flash17y) ? (Object) (J.rnd(i181 + fl17x) < 0.55) : (Object) flash17y);
					Arr k018d = (J.t(lit18c) ? Kit.hue(R17q, 0.15) : (J.t(J.COLOR) ? Kit.hue(R17q, (low184 ? 0.75 : 0.45)) : (low184 ? Arr.of(0.42, 0.47, 0.58) : (J.same(w17p, "thunder") ? Arr.of(0.68, 0.73, 0.83) : Arr.of(0.86, 0.92, 1.0)))));
					g17j.push().t(Kit.lerp(0.4, x185, u189) + ((away18a * Math.cos(a182)) * 1.4), Kit.lerp(2.3, y187, u189) + (Math.sin(u189 * Kit.PI) * 0.8) + (away18a * 0.5), Kit.lerp(CZ - 1.4, z186, u189) + ((away18a * Math.sin(a182)) * 1.4)).ry(J.rnd(i181) * 3.0).box(Mat.of("puff"), Kit.snap(s18b * 1.25, 8.0), Kit.snap(s18b * 0.72, 8.0), Kit.snap(s18b, 8.0), J.look(k018d, Kit.snap((low184 ? 0.72 : 0.55) * (1.0 - away18a), 8.0), (J.t(lit18c) ? 1.0 : 0.45))).t(s18b * 0.4, s18b * 0.22, s18b * 0.2).box(Mat.of("puff"), Kit.snap(s18b * 0.7, 8.0), Kit.snap(s18b * 0.55, 8.0), Kit.snap(s18b * 0.7, 8.0), J.look(k018d, Kit.snap(0.55 * (1.0 - away18a), 8.0), (J.t(lit18c) ? 1.0 : 0.5)));
					g17j.d--;
				}
			}
			double wet18e = Kit.sm(t17k, T1 - 0.25, T1 + 0.2, 3.1, 3.4);
			if (wet18e > 0.0) {
				{
					double i18f = 0.0;
					for (; i18f < Kit.nn(16.0 + (k17m * 18.0)); i18f++) {
						double sp18g = (J.same(w17p, "snow") ? 0.55 : (J.same(w17p, "hail") ? 1.5 : 2.2));
						double v18h = (t17k * sp18g + J.rnd(i18f)) % 1.0;
						double a18i = J.rnd(i18f + 7.0 + (Math.floor(t17k * sp18g + J.rnd(i18f)) * 3.0)) * Kit.TAU;
						double d18j = (r17s * 0.9) * Math.sqrt(J.rnd(i18f + 11.0));
						double x18k = c17u.n(0.0) + (Math.cos(a18i) * d18j);
						double z18l = c17u.n(1.0) + ((Math.sin(a18i) * d18j) * 0.85);
						double y18m = H17t * (1.0 - v18h);
						if (J.rnd(i18f + 2.0) > wet18e) {
							continue;
						}
						if (J.same(w17p, "thunder")) {
							g17j.b(Mat.of("mote"), x18k, y18m, z18l, 0.05, 0.42, 0.05, J.look(Kit.hue(B17r, 0.3 + (J.rnd(i18f) * 0.3)), 0.75, 0.7));
							if ((k17m > 1.0 && v18h > 0.92)) {
								Kit.ring(g17j, x18k, z18l, 0.15 + ((v18h - 0.92) * 2.0), 6.0, 0.05, B17r, 0.1, 0.8, Double.NaN, Double.NaN, Double.NaN);
							}
						} else if (J.same(w17p, "hail")) {
							double s18n = Kit.rr(i18f, 0.1, 0.2 + (k17m * 0.03));
							if (v18h < 0.8) {
								g17j.push().t(x18k, H17t * (1.0 - (v18h / 0.8)), z18l).ry(t17k * 8.0 + i18f).rx(t17k * 6.0).box(Mat.of("ice"), s18n, s18n, s18n, J.look(Kit.hue(R17q, J.rnd(i18f) * 0.3), 1.0, 0.4)).pop();
							} else {
								double q18o = (v18h - 0.8) / 0.2;
								g17j.b(Mat.of("ice"), x18k + ((J.rnd(i18f) - 0.5) * q18o), 0.1 + (Math.sin(q18o * Kit.PI) * 0.45), z18l + ((J.rnd(i18f + 1.0) - 0.5) * q18o), s18n * 0.8, s18n * 0.8, s18n * 0.8, J.look(null, 1.0 - (q18o * 0.6), 0.4));
							}
						} else {
							double sw18p = t17k * 3.0 + (y18m * 1.3);
							Kit.mote(g17j, x18k + (Math.cos(sw18p) * 0.7), y18m, z18l + (Math.sin(sw18p) * 0.7), 0.12, Kit.hue(R17q, J.rnd(i18f) * 0.4), 0.95, (Mat) null);
						}
					}
				}
			}
			if ((J.same(w17p, "snow") && t17k > T1)) {
				double q18q = Kit.sm(t17k, T1, 2.6, 3.5, 4.2);
				{
					double i18r = 0.0;
					for (; i18r < Kit.nn(40.0 + (k17m * 40.0)); i18r++) {
						double a18s = i18r * 2.4;
						double d18t = r17s * Math.sqrt(J.rnd(i18r));
						if (J.rnd(i18r + 4.0) < q18q) {
							g17j.b(Mat.of("mote"), Kit.snap(Kit.AIM.n(0.0) + (Math.cos(a18s) * d18t), 8.0), 0.03, Kit.snap(Kit.AIM.n(1.0) + (Math.sin(a18s) * d18t), 8.0), 0.24, 0.05, 0.24, J.look(Kit.hue(R17q, J.rnd(i18r) * 0.35), 0.85, 0.7));
						}
					}
				}
			}
			Fn hitAt199 = (Fn) a186 -> {
				double T18u = J.dbl(a186, 0);
				Arr f18v = ((Arr) (J.arg(a186, 1)));
				double w018w = J.dbl(a186, 2);
				double n018x = J.dbl(a186, 3);
				boolean big18y = J.bool(J.arg(a186, 4));
				double dt18z = t17k - T18u;
				if ((dt18z < 0.0 || dt18z > 0.9)) {
					return null;
				}
				double x190 = f18v.n(0.0);
				double z191 = f18v.n(1.0);
				Arr top192 = Arr.of(Kit.lerp(c17u.n(0.0), x190, 0.55), H17t - 0.1, Kit.lerp(c17u.n(1.0), z191, 0.55));
				if (J.same(w17p, "thunder")) {
					if (dt18z < 0.2) {
						Kit.bolt(g17j, top192, Arr.of(x190, 0.1, z191), n018x + (Math.floor(dt18z * 26.0) * 9.0), (big18y ? 0.3 : 0.24), w018w, R17q, (dt18z < 0.11 ? 1.0 : 0.55), (k17m > 0.0 ? 0.3 : 0.0));
					}
					if (dt18z < 0.15) {
					}
				} else if (J.same(w17p, "hail")) {
					double s193 = w018w * 5.0;
					if (dt18z < 0.16) {
						g17j.b(Mat.of("ice"), x190, Kit.lerp(H17t, s193 / 2.0, dt18z / 0.16), z191, s193, s193, s193, J.look(null, 1.0, 0.5));
					} else {
						{
							double i194 = 0.0;
							for (; i194 < 9.0; i194++) {
								Kit.chunk(g17j, Mat.of("ice"), s193 * 0.4, s193 * 0.36, s193 * 0.4, x190, s193 * 0.4, z191, Kit.rr(i194 + n018x, -3.0, 3.0), Kit.rr(i194, 1.5, 4.0), Kit.rr(i194 + 5.0, -3.0, 3.0), dt18z - 0.16, n018x + i194, 0.5, J.obj("g", (Object) (0.4)));
							}
						}
					}
				} else if (dt18z < 0.5) {
					{
						double i195 = 0.0;
						for (; i195 < 14.0; i195++) {
							double v196 = Kit.c01(dt18z / 0.5);
							double a197 = (i195 / 14.0) * Kit.TAU + (v196 * 5.0);
							Kit.mote(g17j, x190 + (Math.cos(a197) * (0.9 - (v196 * 0.4))), (v196 * 2.2) * J.rnd(i195) + 0.1, z191 + (Math.sin(a197) * (0.9 - (v196 * 0.4))), 0.17, Kit.hue(R17q, J.rnd(i195) * 0.4), 1.0 - (v196 * 0.5), (Mat) null);
						}
					}
				}
				Kit.burst(g17j, x190, 0.2, z191, dt18z - (J.same(w17p, "hail") ? 0.16 : 0.0), 0.35, (big18y ? 14.0 + (k17m * 8.0) : 7.0 + (k17m * 2.0)), (big18y ? 1.0 + (k17m * 0.35) : 0.7), 0.15, R17q, n018x, 0.4);
				if ((dt18z < 0.6 && !J.same(w17p, "snow"))) {
					{
						double i198 = 0.0;
						for (; i198 < 5.0; i198++) {
							g17j.b(Mat.of("mote"), x190 + Kit.rr(i198 + n018x, -0.4, 0.4), 0.035, z191 + Kit.rr(i198 + n018x + 3.0, -0.4, 0.4), 0.16, 0.03, 0.16, J.look(Kit.hue(R17q, 0.2 + dt18z), 1.0 - (dt18z / 0.6), 0.95));
						}
					}
				}
				return null;
			};
			S17v.forEach((Fn) a188 -> {
				Arr q187 = (Arr) (J.arg(a188, 0));
				double s19a = q187.n(0);
				double i19b = q187.n(1);
				double n19c = J.dbl(a188, 1);
				return J.call(hitAt199, (Object) s19a, ((Arr) (F17o.at(i19b))), (Object) (0.08 + (k17m * 0.01)), (Object) (n19c * 40.0 + 5.0), (Object) false);
			});
			J.call(hitAt199, (Object) T2, (k17m == 3.0 ? Arr.of(0.0, Kit.AIM.n(1.0)) : ((Arr) (F17o.at(0.0)))), (Object) (Kit.pick(k17m, Arr.of(0.1, 0.13, 0.17, 0.28))), (Object) (300.0), (Object) true);
			if (k17m == 3.0) {
				F17o.forEach((Fn) a189 -> {
				Arr f19d = ((Arr) (J.arg(a189, 0)));
				double i19e = J.dbl(a189, 1);
				return J.call(hitAt199, (Object) (T2 + 0.05 + (i19e * 0.03)), f19d, (Object) (0.09), (Object) (340.0 + (i19e * 20.0)), (Object) false);
			});
				double dt19f = t17k - T2;
				if ((dt19f > 0.0 && dt19f < 0.6)) {
					Arr q190 = Arr.of(0.0, 0.12);
					for (int i191 = 0; i191 < q190.size(); i191++) {
						double q19g = q190.n(i191);
						if (dt19f > q19g) {
							Kit.ring(g17j, 0.0, Kit.AIM.n(1.0), (J.out((dt19f - q19g) / 0.6) * 3.8) * J.SZ, 32.0, 0.15, R17q, dt19f, Kit.snap(1.0 - (dt19f / 0.6), 8.0), 0.05, 0.0, (J.t(q19g) ? 4.0 : 0.0));
						}
					}
				}
			}
			double up19h = J.back(Kit.seg(t17k, 0.0, 0.3));
			double dn19i = J.in2(Kit.seg(t17k, T2 - 0.12, T2));
			double rc19j = J.io(Kit.seg(t17k, 3.6, 4.0));
			return null;
		}));
	}
}
