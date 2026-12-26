package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Frostbloom {
	static final double CZ = 5.6;
	static final double T0 = 0.7;
	static final double TC = 1.75;
	static final double TS = 2.15;
	static final Arr RINGS = Arr.of(1.0, 1.0, 2.0, 3.0);
	static final Arr M = Arr.of(5.0, 6.0, 7.0, 8.0);
	static final Arr RAD = Arr.of(1.15, 1.6, 2.0, 2.5);

	private Frostbloom() {
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "frostbloom", "slot", "G", "dur", (Object) (3.6), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "petal", "label", "Petals", "list", Arr.all(Arr.all("lotus", "Lotus"), Arr.all("star", "Star"), Arr.all("tulip", "Tulip"))), J.obj("id", "end", "label", "Ends in", "list", Arr.all(Arr.all("shatter", "Shatter"), Arr.all("snow", "Melt into snow"), Arr.all("spin", "Spin away")))), "hits", (Fn) a171 -> {
			double k150 = J.dbl(a171, 0);
			Arr F151 = ((Arr) (J.arg(a171, 1)));
			return F151.map((Fn) a170 -> {
				Arr f152 = ((Arr) (J.arg(a170, 0)));
				return (J.hypot(f152.n(0.0), f152.n(1.0) - Kit.AIM.n(1.0)) < RAD.n(k150) * J.SZ + 0.7 ? Arr.of(T0 + 0.2, TS + 0.01) : new Arr());
			});
		}, "cast", (Fn) a178 -> {
			Cuboids g153 = ((Cuboids) (J.arg(a178, 0)));
			double t154 = J.dbl(a178, 1);
			Obj env155 = ((Obj) (J.arg(a178, 2)));
			double k156 = J.dbl(a178, 3);
			Obj o157 = ((Obj) (J.arg(a178, 4)));
			Arr F158 = ((Arr) (J.arg(a178, 5)));
			Arr R159 = Kit.pal("frost");
			boolean own15a = !(J.t(J.COLOR));
			double X15b = Kit.AIM.n(0.0);
			double Z15c = Kit.AIM.n(1.0);
			double br15d = t154 - TS;
			double S15e = J.SZ;
			double W15f = (J.same(((String) (o157.get("petal"))), "star") ? 0.55 : (J.same(((String) (o157.get("petal"))), "tulip") ? 1.25 : 1.0));
			if (k156 > 1.0) {
			}
			if ((t154 > 0.4 && t154 < 2.6)) {
			}
			if ((br15d > 0.0 && br15d < 0.25)) {
			}
			{
				double i15g = 0.0;
				for (; i15g < Kit.nn(12.0 + (k156 * 6.0)); i15g++) {
					double s015h = 0.1 + (i15g * 0.02);
					double u15i = Kit.seg(t154, s015h, s015h + 0.45);
					if ((u15i > 0.0 && u15i < 1.0)) {
						Kit.mote(g153, Kit.lerp(0.4, X15b, u15i) + ((Math.sin(i15g * 2.0 + (u15i * 6.0)) * 0.5) * Math.sin(u15i * Kit.PI)), Kit.lerp(2.2, 0.15, u15i * u15i), Kit.lerp(CZ - 1.3, Z15c, u15i) + (Math.cos(i15g * 3.0 + (u15i * 6.0)) * 0.4), 0.15 * (1.0 - (u15i * 0.4)), Kit.hue(R159, u15i * 0.6), Double.NaN, (Mat) null);
					}
				}
			}
			double gr15j = J.out(Kit.seg(t154, 0.35, 0.8));
			double fl15k = (RAD.n(k156) + 0.9 + (k156 * 0.35)) * S15e;
			double fc15l = 1.0 - Kit.seg(t154, 2.45, 3.1);
			if (((gr15j > 0.0 && fc15l > 0.0) && (k156 > 0.0 || t154 < TS))) {
				{
					double a15m = 0.0;
					for (; a15m < 6.0; a15m++) {
						g153.push().t(X15b, 0.04, Z15c).ry((a15m * Kit.PI) / 3.0 + (J.same(((String) (o157.get("end"))), "spin") ? J.in2(Kit.seg(t154, TC, 3.4)) * 5.0 : 0.0));
						double m15n = Math.floor(fl15k / 0.3 + .5);
						{
							double j15o = 0.0;
							for (; j15o < m15n; j15o++) {
								double u15p = j15o / m15n;
								if (u15p > gr15j) {
									break;
								}
								Arr h15q = Kit.hue(R159, 0.05 + (u15p * 0.5));
								g153.b(Mat.of("mote"), 0.0, 0.0, (-j15o) * 0.3 - 0.15, 0.1, 0.04, 0.28, J.look(h15q, fc15l, 0.9));
								if (j15o % 3.0 == 2.0) {
									Arr q172 = Arr.of(-1.0, 1.0);
									for (int i173 = 0; i173 < q172.size(); i173++) {
										double s15r = q172.n(i173);
										{
											double q15s = 1.0;
											for (; q15s < 2.0 + Math.floor((1.0 - u15p) * 3.0 + .5); q15s++) {
												g153.b(Mat.of("mote"), (s15r * q15s) * 0.2, 0.0, (-j15o) * 0.3 - 0.15 - (q15s * 0.17), 0.19, 0.04, 0.1, J.look(h15q, fc15l, 0.9));
											}
										}
									}
								}
							}
						}
						g153.d--;
					}
				}
			}
			{
				double ri15t = 0.0;
				for (; ri15t < RINGS.n(k156); ri15t++) {
					double n15u = M.n(k156) + (ri15t * 2.0);
					double r015v = (0.35 + (ri15t * 0.55)) * S15e;
					double H15w = ((RAD.n(k156) * (0.82 + (ri15t * 0.2))) * S15e) * (J.same(((String) (o157.get("petal"))), "tulip") ? 1.15 : 1.0);
					double dir15x = (J.t(ri15t % 2.0) ? -1.0 : 1.0);
					double st15y = T0 + (ri15t * 0.1);
					{
						double i15z = 0.0;
						for (; i15z < n15u; i15z++) {
							double op160 = J.back(Kit.seg(t154, st15y + (i15z * 0.012), st15y + 0.45 + (i15z * 0.012)), 1.6);
							double cl161 = J.in2(Kit.seg(t154, TC + (ri15t * 0.03), TS));
							double a162 = (i15z / n15u) * Kit.TAU + (dir15x * (0.25 * J.out(Kit.seg(t154, st15y, TC)) + (0.5 * cl161))) + (ri15t * 0.3) + ((J.same(((String) (o157.get("end"))), "spin") && br15d > 0.0) ? (br15d * 9.0) * dir15x : 0.0);
							if (op160 <= 0.0) {
								continue;
							}
							double c163 = 0.5;
							if (br15d > 0.0) {
								if (J.same(((String) (o157.get("end"))), "shatter")) {
									continue;
								}
								c163 = 0.5 * (1.0 - Kit.seg(br15d, 0.1, 0.7));
								if (c163 <= 0.03) {
									continue;
								}
							}
							double ln164 = (J.same(((String) (o157.get("petal"))), "tulip") ? 0.55 : 1.12);
							double base165 = Kit.lerp(Kit.lerp(0.0, ln164 - (ri15t * 0.12), op160), -0.05 + (ri15t * 0.16), cl161);
							double bend166 = Kit.lerp((J.same(((String) (o157.get("petal"))), "star") ? 0.05 : 0.28), -0.42, cl161);
							double grow167 = Math.min(1.0, op160) * ((J.same(((String) (o157.get("end"))), "spin") && br15d > 0.0) ? 1.0 + br15d : 1.0);
							Arr L169 = Arr.of(0.4, 0.36, 0.24).map((Fn) a174 -> {
				double v168 = J.dbl(a174, 0);
				return (Object) ((v168 * H15w) * grow167);
			});
							Arr wd16b = Arr.of(0.46, 0.6, 0.34).map((Fn) a175 -> {
				double v16a = J.dbl(a175, 0);
				return (Object) (((v16a * W15f) * H15w) * 0.52);
			});
							g153.push().t(X15b, 0.0, Z15c).ry(a162).t(0.0, 0.05, (-r015v) * (1.0 - (cl161 * 0.15)) - ((J.same(((String) (o157.get("end"))), "spin") && br15d > 0.0) ? br15d * 3.0 : 0.0)).rx(-base165);
							{
								double j16c = 0.0;
								for (; j16c < 3.0; j16c++) {
									if (J.t(j16c)) {
										g153.rx(-bend166);
									}
									double y16d = L169.n(j16c) / 2.0;
									g153.b((own15a ? Mat.of("ice") : Mat.of("mote")), 0.0, y16d, 0.0, Kit.snap(wd16b.n(j16c), Double.NaN), L169.n(j16c), 0.07, J.look((own15a ? Arr.of(1.02, 1.04, 1.06) : Kit.hue(R159, 0.35)), Kit.snap(c163 * (1.05 - (j16c * 0.12)), 8.0), 0.4));
									Arr q176 = Arr.of(-1.0, 1.0);
									for (int i177 = 0; i177 < q176.size(); i177++) {
										double s16e = q176.n(i177);
										g153.b(Mat.of("mote"), (s16e * wd16b.n(j16c)) / 2.0, y16d, 0.0, 0.07, L169.n(j16c), 0.1, J.look(Kit.hue(R159, 0.08 + (ri15t * 0.12)), Math.min(1.0, c163 * 1.9), 0.95));
									}
									if ((j16c < 2.0 || wd16b.n(2.0) > 0.2)) {
										g153.b(Mat.of("mote"), 0.0, y16d, -0.04, 0.06, L169.n(j16c) * 0.9, 0.05, J.look(Kit.hue(R159, 0.2), Math.min(1.0, c163 * 1.5), 0.9));
									}
									g153.t(0.0, L169.n(j16c), 0.0);
								}
							}
							g153.b(Mat.of("mote"), 0.0, 0.02, 0.0, Kit.snap(wd16b.n(2.0) * 0.7, Double.NaN), 0.1, 0.1, J.look(((Arr) (R159.at(0.0))), Math.min(1.0, c163 * 2.0), 1.0));
							g153.d--;
						}
					}
				}
			}
			if ((t154 > T0 && t154 < TS + 0.2)) {
				{
					double i16f = 0.0;
					for (; i16f < Kit.nn(8.0 + (k156 * 6.0)); i16f++) {
						double v16g = (t154 * 0.5 + J.rnd(i16f)) % 1.0;
						double a16h = J.rnd(i16f + 5.0) * Kit.TAU + t154;
						double r16i = Kit.rr(i16f, 0.4, RAD.n(k156) + 0.5) * S15e;
						Kit.mote(g153, X15b + (Math.cos(a16h) * r16i), 2.6 * (1.0 - v16g), Z15c + (Math.sin(a16h) * r16i), 0.1, Kit.hue(R159, J.rnd(i16f) * 0.3), Math.sin(v16g * Kit.PI), (Mat) null);
					}
				}
			}
			if (br15d > 0.0) {
				double n16j = Kit.nn((J.same(((String) (o157.get("end"))), "shatter") ? 30.0 + (k156 * 32.0) : 12.0 + (k156 * 10.0)));
				double H16k = (RAD.n(k156) * 1.5) * S15e;
				Kit.burst(g153, X15b, 1.0, Z15c, br15d, 0.45, 12.0 + (k156 * 8.0), 1.2 + (k156 * 0.5), 0.2, R159, 9.0, 0.5);
				if (J.same(((String) (o157.get("end"))), "shatter")) {
					{
						double i16l = 0.0;
						for (; i16l < n16j; i16l++) {
							double a16m = J.rnd(i16l) * Kit.TAU;
							double r16n = Kit.rr(i16l + 1.0, 0.3, RAD.n(k156) * 0.7) * S15e;
							double s16o = Kit.rr(i16l + 2.0, 0.1, 0.3 + (k156 * 0.03));
							Kit.chunk(g153, (J.t(i16l % 3.0) ? (own15a ? Mat.of("ice") : Mat.of("mote")) : Mat.of("mote")), s16o, s16o * 0.4, s16o * 0.8, X15b + (Math.cos(a16m) * r16n), J.rnd(i16l + 4.0) * H16k, Z15c + (Math.sin(a16m) * r16n), Math.cos(a16m) * Kit.rr(i16l, 1.0, 3.0 + k156), Kit.rr(i16l + 5.0, -0.5, 3.0), Math.sin(a16m) * Kit.rr(i16l, 1.0, 3.0 + k156), br15d, 100.0 + i16l, 0.6, J.obj("g", (Object) (0.5), "k", ((J.t(i16l % 3.0) && own15a) ? ((Arr) (null)) : Kit.hue(R159, J.rnd(i16l) * 0.5))));
						}
					}
				}
				{
					double i16p = 0.0;
					for (; i16p < Kit.nn(16.0 + (k156 * 16.0)); i16p++) {
						double a16q = J.rnd(i16p + 60.0) * Kit.TAU;
						double e16r = J.out(Kit.c01(br15d / 0.7));
						double r16s = (e16r * Kit.rr(i16p, 0.6, RAD.n(k156) + 1.6)) * S15e;
						double y16t = Math.max(0.05, Kit.rr(i16p + 6.0, 0.8, 2.8) + (e16r * 0.8) - (br15d * 1.4));
						Kit.mote(g153, X15b + (Math.cos(a16q + br15d) * r16s), y16t, Z15c + (Math.sin(a16q + br15d) * r16s), 0.13 * (y16t < 0.06 ? 1.0 : 1.0 + (0.3 * Math.sin(br15d * 9.0 + i16p))), Kit.hue(R159, J.rnd(i16p) * 0.3), 1.0 - Kit.seg(br15d, 0.8, 1.35), (Mat) null);
					}
				}
				if ((k156 > 1.0 && br15d < 0.6)) {
					Kit.ring(g153, X15b, Z15c, (J.out(br15d / 0.6) * (RAD.n(k156) + 1.6)) * S15e, 34.0, 0.18, R159, br15d, Kit.snap(1.0 - (br15d / 0.6), 8.0), 0.06, 0.0, 0.0);
				}
				if ((k156 == 3.0 && br15d < 0.75)) {
					{
						double i16u = 0.0;
						for (; i16u < 16.0; i16u++) {
							double a16v = (i16u / 16.0) * Kit.TAU;
							double e16w = J.out(br15d / 0.75);
							g153.push().t(X15b, 0.25 + (Math.sin(e16w * Kit.PI) * 0.9), Z15c).ry(a16v).t(0.0, 0.0, -0.8 - ((e16w * 3.4) * S15e)).rx(-1.2 - (br15d * 6.0)).box(Mat.of("mote"), 0.34, 0.52, 0.06, J.look(Kit.hue(R159, br15d * 0.8), Kit.snap(0.9 - br15d, 8.0), 0.9));
							g153.d--;
						}
					}
				}
			}
			double up16x = J.back(Kit.seg(t154, 0.0, 0.25));
			double sq16y = J.in2(Kit.seg(t154, TC, TS));
			double sn16z = J.in2(Kit.seg(t154, TS - 0.1, TS));
			double rc170 = J.io(Kit.seg(t154, 2.6, 3.0));
			return null;
		}));
	}
}
