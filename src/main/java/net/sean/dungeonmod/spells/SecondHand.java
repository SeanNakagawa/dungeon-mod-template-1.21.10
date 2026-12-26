package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class SecondHand {
	static final double CZ = 5.8;
	static final double T0 = 0.5;
	static final double T1 = 2.35;
	static final Arr RAD = Arr.of(1.9, 2.5, 3.1, 4.0);

	private SecondHand() {
	}

	static double ang(double t371, Obj o372) {
		double u373 = Kit.seg(t371, T0, T1);
		if (J.same(((String) (o372.get("go"))), "tick")) {
			double n374 = 12.0;
			double x375 = u373 * n374;
			double i376 = Math.floor(x375);
			u373 = (i376 + J.back(Kit.c01((x375 - i376) * 3.4), 2.5)) / n374;
			if (x375 >= n374) {
				u373 = 1.0;
			}
		}
		return (-Kit.PI) / 2.0 + (u373 * Kit.TAU);
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "second-hand", "school", "time", "slot", "Right click", "dur", (Object) (3.5), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "dial", "label", "Dial", "list", Arr.all(Arr.all("clock", "Clock"), Arr.all("sun", "Sundial"), Arr.all("moons", "Moon phases"))), J.obj("id", "go", "label", "Hand", "list", Arr.all(Arr.all("sweep", "Sweeps"), Arr.all("tick", "Ticks"), Arr.all("both", "Two hands, two ways")))), "hits", (Fn) a590 -> {
			double k377 = J.dbl(a590, 0);
			Arr F378 = ((Arr) (J.arg(a590, 1)));
			Obj o379 = ((Obj) (J.arg(a590, 2)));
			return F378.map((Fn) a589 -> {
				Arr f37a = ((Arr) (J.arg(a589, 0)));
				Arr q585 = (Arr) (Kit.polar(f37a, Kit.AIM));
				double a37b = q585.n(0);
				double d37c = q585.n(1);
				Arr h37d = new Arr();
				if (d37c > RAD.n(k377) * J.SZ + 0.5) {
					return h37d;
				}
				Arr q586 = J.join(Arr.of((Object) (1.0)), ((J.same(((String) (o379.get("go"))), "both") || k377 > 1.0) ? Arr.of(-1.0) : new Arr()));
				for (int i587 = 0; i587 < q586.size(); i587++) {
					double s37e = q586.n(i587);
					double u37f = (s37e * (a37b + (Kit.PI / 2.0))) / Kit.TAU;
					u37f = (u37f % 1.0 + 1.0) % 1.0;
					h37d.push((Object) (T0 + (u37f * (T1 - T0))));
				}
				if (k377 > 2.0) {
					h37d.push((Object) (T1 + 0.03));
				}
				return h37d.sort((Fn) a588 -> {
					double x37g = J.dbl(a588, 0);
					double y37h = J.dbl(a588, 1);
					return (Object) (x37g - y37h);
				});
			});
		}, "cast", (Fn) a601 -> {
			Cuboids g37i = ((Cuboids) (J.arg(a601, 0)));
			double t37j = J.dbl(a601, 1);
			Obj env37k = ((Obj) (J.arg(a601, 2)));
			double k37l = J.dbl(a601, 3);
			Obj o37m = ((Obj) (J.arg(a601, 4)));
			Arr F37n = ((Arr) (J.arg(a601, 5)));
			Fn[] pose37o = {null};
			Arr R37p = Kit.pal("time");
			Arr V37q = Kit.pal("peacock");
			double r37r = RAD.n(k37l) * J.SZ;
			double S37s = Math.sqrt(J.SZ);
			double X37t = Kit.AIM.n(0.0);
			double Z37u = Kit.AIM.n(1.0);
			double op37v = J.back(Kit.seg(t37j, 0.12, T0));
			double cl37w = J.in2(Kit.seg(t37j, T1 + 0.15, T1 + 0.65));
			double c37x = 1.0 - cl37w;
			double A37y = ang(t37j, o37m);
			double dt37z = t37j - T1;
			boolean two380 = (J.same(((String) (o37m.get("go"))), "both") || k37l > 1.0);
			pose37o[0] = (Fn) a591 -> {
				double up381 = J.back(Kit.seg(t37j, 0.0, 0.25));
				double sw382 = ((t37j > T0 && t37j < T1) ? A37y + (Kit.PI / 2.0) : 0.0);
				double rc383 = J.io(Kit.seg(t37j, T1, T1 + 0.5));
				return null;
			};
			if (k37l > 1.0) {
			}
			if (c37x <= 0.0) {
				J.call(pose37o[0]);
				return null;
			}
			g37i.push().t(X37t, 0.04, Z37u).ry(cl37w * (-2.0));
			double q384 = (r37r * op37v) * (1.0 - (cl37w * 0.3));
			{
				double i385 = 0.0;
				for (; i385 < 64.0 + (k37l * 22.0); i385++) {
					double a386 = i385 * 2.4;
					double d387 = (q384 * 0.97) * Math.sqrt(i385 / (64.0 + (k37l * 22.0)));
					Kit.cell(g37i, Math.cos(a386) * d387, -0.02, Math.sin(a386) * d387, 0.42, 0.02, 0.42, Kit.hue(R37p, 0.82), 0.34 * c37x, 0.6);
				}
			}
			Kit.hoop(g37i, q384, 0.13, R37p, 0.12, c37x, (Obj) null);
			Kit.hoop(g37i, q384 * 0.86, 0.07, R37p, 0.35, c37x, (Obj) null);
			if (k37l > 0.0) {
				Kit.hoop(g37i, q384 * 1.07, 0.06, R37p, 0.5, c37x, J.obj("gap", (Object) (2.0)));
			}
			{
				double i388 = 0.0;
				for (; i388 < 12.0; i388++) {
					double a389 = (i388 / 12.0) * Kit.TAU - (Kit.PI / 2.0);
					boolean past38a = ((t37j > T0 && (A37y - a389 + (Kit.TAU * 2.0)) % Kit.TAU < A37y + (Kit.PI / 2.0)) && t37j < T1 + 0.4);
					double lit38b = (past38a ? Math.max(0.0, 1.0 - (((A37y - a389 + (Kit.TAU * 2.0)) % Kit.TAU) * 0.9)) : 0.0);
					double u38c = (past38a ? 0.04 : 0.5);
					g37i.push().ry(-a389).t(q384 * 0.74, 0.0, 0.0);
					if (J.same(((String) (o37m.get("dial"))), "moons")) {
						double ph38d = Math.cos((i388 / 12.0) * Kit.TAU);
						{
							double x38e = -2.0;
							for (; x38e <= 2.0; x38e++) {
								{
									double z38f = -2.0;
									for (; z38f <= 2.0; z38f++) {
										if (J.hypot(x38e, z38f) < 2.4) {
											Kit.cell(g37i, (x38e * 0.085) * S37s, 0.02 + (lit38b * 0.1), (z38f * 0.085) * S37s, 0.085 * S37s, 0.05, 0.085 * S37s, (z38f / 2.4 > ph38d * Math.sqrt(1.0 - Math.pow(x38e / 2.5, 2.0)) ? Kit.hue(R37p, u38c * 0.6) : Kit.hue(R37p, 0.8)), c37x, 1.0);
										}
									}
								}
							}
						}
					} else if (J.same(((String) (o37m.get("dial"))), "sun")) {
						{
							double j38g = 0.0;
							for (; j38g < 3.0; j38g++) {
								Kit.cell(g37i, (j38g * 0.16) * S37s, 0.02 + (lit38b * 0.1), 0.0, 0.14 * S37s, 0.05, (0.24 - (j38g * 0.07)) * S37s, Kit.hue(R37p, u38c), c37x, 1.0);
							}
						}
					} else {
						boolean m38h = i388 % 3.0 == 0.0;
						Kit.cell(g37i, 0.0, 0.02 + (lit38b * 0.12), 0.0, (m38h ? 0.42 : 0.26) * S37s, 0.06, (m38h ? 0.13 : 0.09) * S37s, Kit.hue(R37p, u38c), c37x, 1.0);
						if (m38h) {
							Arr q592 = Arr.of(-1.0, 1.0);
							for (int i593 = 0; i593 < q592.size(); i593++) {
								double s38i = q592.n(i593);
								Kit.cell(g37i, 0.0, 0.02 + (lit38b * 0.12), (s38i * 0.16) * S37s, 0.34 * S37s, 0.05, 0.06, Kit.hue(R37p, u38c + 0.15), c37x, 1.0);
							}
						}
					}
					g37i.d--;
				}
			}
			if (k37l > 1.0) {
				Kit.gear(g37i, q384 * 0.4, 12.0, 0.1 * S37s, V37q, 0.3, Kit.xc(0.85 * c37x), A37y * 2.0, 5.0);
				g37i.push().t(q384 * 0.42, -0.005, q384 * 0.2);
				Kit.gear(g37i, q384 * 0.22, 8.0, 0.08 * S37s, V37q, 0.45, Kit.xc(0.75 * c37x), (-A37y) * 3.4, 4.0);
				g37i.d--;
				g37i.push().t((-q384) * 0.36, -0.005, (-q384) * 0.32);
				Kit.gear(g37i, q384 * 0.18, 7.0, 0.08 * S37s, V37q, 0.4, Kit.xc(0.75 * c37x), (-A37y) * 4.0, 4.0);
				g37i.d--;
			}
			if (k37l == 3.0) {
				Kit.runes(g37i, q384 * 0.95, 0.055 * S37s, 28.0, R37p, 0.3, Kit.xc(c37x), J.obj("run", (Object) ((A37y + (Kit.PI / 2.0)) / Kit.TAU), "spin", (Object) ((-Kit.PI) / 2.0)));
			}
			Fn hand38v = (Fn) a594 -> {
				double a38j = J.dbl(a594, 0);
				double L38k = J.dbl(a594, 1);
				double w38l = J.dbl(a594, 2);
				double u38m = J.dbl(a594, 3);
				double dir38n = J.dbl(a594, 4);
				double h38o = J.dbl(a594, 5);
				{
					double j38p = 0.0;
					for (; j38p < 9.0; j38p++) {
						double v38q = j38p / 9.0;
						g37i.push().ry(-a38j).t(L38k * (v38q + 0.055), h38o, 0.0);
						Kit.cell(g37i, 0.0, 0.0, 0.0, (L38k / 9.0) * 1.05, 0.1, w38l * (1.0 - (v38q * 0.72)), Kit.hue(R37p, u38m), c37x, 1.0);
						g37i.d--;
					}
				}
				g37i.push().ry(-a38j).t(L38k * 0.72, h38o, 0.0);
				Kit.hoop(g37i, 0.19 * S37s, 0.07, R37p, u38m, c37x, J.obj("step", (Object) (0.1)));
				g37i.d--;
				double T38r = Math.floor((5.0 + (k37l * 2.0)) * J.TRAIL + .5);
				if ((t37j > T0 && t37j < T1 + 0.1)) {
					{
						double j38s = 1.0;
						for (; j38s <= T38r; j38s++) {
							double b38t = a38j - ((dir38n * j38s) * 0.075);
							{
								double q238u = 0.0;
								for (; q238u < 5.0; q238u++) {
									g37i.push().ry(-b38t).t(L38k * (0.3 + (q238u * 0.16)), h38o - 0.02, 0.0);
									Kit.cell(g37i, 0.0, 0.0, 0.0, L38k * 0.16, 0.04, (0.075 * L38k) * (0.3 + (q238u * 0.16)), Kit.hue(R37p, 0.15 + ((j38s / T38r) * 0.6)), ((1.0 - (j38s / T38r)) * 0.7) * c37x, Double.NaN);
									g37i.d--;
								}
							}
						}
					}
				}
				return null;
			};
			J.call(hand38v, (Object) A37y, (Object) (q384 * 0.84), (Object) (0.24 * S37s), (Object) (0.02), (Object) (1.0), (Object) (0.16));
			if (two380) {
				J.call(hand38v, (Object) ((-Kit.PI) / 2.0 - (A37y + (Kit.PI / 2.0))), (Object) (q384 * 0.56), (Object) (0.32 * S37s), (Object) (0.3), (Object) (-1.0), (Object) (0.24));
			}
			Kit.cell(g37i, 0.0, 0.2, 0.0, 0.34 * S37s, 0.16, 0.34 * S37s, Kit.hue(R37p, 0.1), c37x, 1.0);
			Kit.cell(g37i, 0.0, 0.3, 0.0, 0.16 * S37s, 0.1, 0.16 * S37s, ((Arr) (V37q.at(0.0))), c37x, 1.0);
			if (J.same(((String) (o37m.get("dial"))), "sun")) {
				{
					double j38w = 0.0;
					for (; j38w < 6.0; j38w++) {
						Kit.cell(g37i, 0.0, 0.3 + ((j38w * 0.2) * S37s), 0.0, 0.13 * S37s, 0.2 * S37s, (0.7 - (j38w * 0.11)) * S37s, Kit.hue(R37p, 0.15 + (j38w * 0.05)), 0.8 * c37x, 1.0);
					}
				}
			}
			g37i.d--;
			if ((t37j > T0 && t37j < T1)) {
				Arr p38x = Arr.of(X37t + ((Math.cos(A37y) * q384) * 0.84), 0.3, Z37u + ((Math.sin(A37y) * q384) * 0.84));
				Kit.shed(g37i, (Fn) a595 -> {
				double s38y = J.dbl(a595, 0);
				double a38z = ang(s38y, o37m);
				return Arr.of(X37t + ((Math.cos(a38z) * q384) * 0.84), 0.25, Z37u + ((Math.sin(a38z) * q384) * 0.84));
			}, t37j, T0, T1, 16.0 + (k37l * 10.0), R37p, 8.0, J.obj("v", (Object) (0.8), "s", (Object) (0.12), "life", (Object) (0.6), "fall", (Object) (1.0)));
			}
			((Arr) (J.call(J.get(J.spell("second-hand"), "hits"), (Object) k37l, F37n, o37m))).forEach((Fn) a598 -> {
				Arr h390 = ((Arr) (J.arg(a598, 0)));
				double i391 = J.dbl(a598, 1);
				h390.forEach((Fn) a597 -> {
					double x392 = J.dbl(a597, 0);
					double j393 = J.dbl(a597, 1);
					double d394 = t37j - x392;
					Arr f395 = ((Arr) (F37n.at(i391)));
					Kit.burst(g37i, f395.n(0.0), 1.2, f395.n(1.0) + 0.2, d394, 0.28, 5.0 + (k37l * 2.0), 0.55, 0.13, R37p, i391 * 7.0 + j393, Double.NaN);
					if (((k37l > 0.0 && d394 > 0.0) && d394 < 0.5)) {
						g37i.push().t(f395.n(0.0), 2.35 + (d394 * 0.5), f395.n(1.0)).rx(Kit.PI / 2.0);
						Kit.hoop(g37i, 0.24 * S37s, 0.06, R37p, 0.1 + d394, 1.0 - (d394 * 2.0), J.obj("step", (Object) (0.1), "q", (Object) (1.0 - (d394 * 1.6))));
						g37i.d--;
					}
					return null;
				});
				return null;
			});
			if (((k37l == 3.0 && dt37z > 0.0) && dt37z < 0.7)) {
				Arr q599 = Arr.of(0.0, 0.12);
				for (int i600 = 0; i600 < q599.size(); i600++) {
					double s396 = q599.n(i600);
					if (dt37z > s396) {
						g37i.push().t(X37t, 0.1, Z37u);
						Kit.hoop(g37i, r37r + ((J.out((dt37z - s396) / 0.7) * 1.4) * S37s), 0.14, R37p, dt37z, 1.0 - (dt37z / 0.7), (Obj) null);
						g37i.d--;
					}
				}
			}
			J.call(pose37o[0]);
			return null;
		}));
	}
}
