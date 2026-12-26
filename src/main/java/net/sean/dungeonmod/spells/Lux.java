package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Lux {
	static final double X = Kit.AIM.n(0.0);
	static final double Z = Kit.AIM.n(1.0);

	private Lux() {
	}

	static void put(String id47p, String school47q, Fn lux47r) {
		Obj a47t = ((Obj) (Kit.ABIL.find((Fn) a816 -> {
			Obj x47s = ((Obj) (J.arg(a816, 0)));
			return (Object) (J.same(((String) (x47s.get("id"))), id47p));
		})));
		J.set(a47t, "school", school47q);
		J.set(a47t, "lux", lux47r);
	}

	static void add() {
		put("cinder-flick", "fire", (Fn) a818 -> {
			Cuboids g47u = ((Cuboids) (J.arg(a818, 0)));
			double t47v = J.dbl(a818, 1);
			Obj env47w = ((Obj) (J.arg(a818, 2)));
			double k47x = J.dbl(a818, 3);
			Obj o47y = ((Obj) (J.arg(a818, 4)));
			Arr F47z = ((Arr) (J.arg(a818, 5)));
			Arr R480 = Kit.pal("fire");
			double S481 = Math.sqrt(J.SZ);
			J.shots(Arr.of(0.3, 0.85, 1.4), (Fn) a817 -> {
				double s482 = J.dbl(a817, 0);
				double n483 = J.dbl(a817, 1);
				{
					double j484 = 0.0;
					for (; j484 < ((k47x > 2.0 ? 3.0 : 1.0)); j484++) {
						Arr f485 = ((Arr) (F47z.at((n483 + j484) % F47z.size())));
						double q486 = t47v - s482 - 0.3;
						if ((q486 < 0.0 || q486 > 0.75)) {
							continue;
						}
						double u487 = q486 / 0.75;
						{
							double i488 = 0.0;
							for (; i488 < 6.0 + k47x; i488++) {
								double a489 = (i488 / (6.0 + k47x)) * Kit.TAU + n483;
								double d48a = (J.out(u487) * (0.5 + (k47x * 0.1))) * S481;
								Kit.smallFlame(g47u, f485.n(0.0) + (Math.cos(a489) * d48a), 0.0, f485.n(1.0) + (Math.sin(a489) * d48a), (0.34 * (1.0 - u487)) * S481, t47v, i488, Kit.xc(1.0), R480);
							}
						}
						if (k47x > 2.0) {
							g47u.push().t(f485.n(0.0), 1.3, f485.n(1.0) + 0.4).rx(Kit.PI / 2.0);
							Kit.poly(g47u, (0.35 + (J.out(u487) * 0.4)) * S481, 5.0, 2.0, 0.06, R480, 0.1 + (u487 * 0.6), Kit.xc(1.0 - u487), J.obj("spin", (Object) (t47v * 5.0)));
							g47u.d--;
						}
					}
				}
				return null;
			});
			{
				double i48b = 0.0;
				for (; i48b < 3.0 + k47x; i48b++) {
					double a48c = (i48b / (3.0 + k47x)) * Kit.TAU + (t47v * 5.0);
					Kit.mote(g47u, 0.45 + (Math.cos(a48c) * 0.3), 2.35 + (Math.sin(a48c * 2.0) * 0.1), 4.15 + (Math.sin(a48c) * 0.3), 0.11, Kit.hue(R480, 0.1 + ((i48b % 3.0) * 0.2)), Kit.xc(Kit.sm(t47v, 0.0, 0.2, 2.0, 2.5)), (Mat) null);
				}
			}
			return null;
		});
		put("flame-dance", "fire", (Fn) a819 -> {
			Cuboids g48d = ((Cuboids) (J.arg(a819, 0)));
			double t48e = J.dbl(a819, 1);
			Obj env48f = ((Obj) (J.arg(a819, 2)));
			double k48g = J.dbl(a819, 3);
			Obj o48h = ((Obj) (J.arg(a819, 4)));
			Arr F48i = ((Arr) (J.arg(a819, 5)));
			Arr R48j = Kit.pal("fire");
			double S48k = Math.sqrt(J.SZ);
			double c48l = Kit.xc(Kit.sm(t48e, 0.1, 0.5, 2.6, 3.2));
			double top48m = (k48g > 2.0 ? 3.0 : 2.0);
			{
				double q48n = 0.0;
				for (; q48n < top48m; q48n++) {
					g48d.push().t(0.0, 0.5 + (q48n * 0.65), 5.6).rx(Math.sin(t48e * 2.0 + q48n) * 0.15);
					Kit.hoop(g48d, (1.35 - (q48n * 0.18)) * S48k, 0.06, R48j, 0.2 + (q48n * 0.15), c48l * 0.9, J.obj("spin", (Object) (t48e * (J.t(q48n % 2.0) ? -4.0 : 3.0)), "gap", (Object) (2.0)));
					g48d.d--;
				}
			}
			double d48o = Kit.xc(Kit.sm(t48e, 1.3, 1.8, 2.9, 3.4));
			if (d48o > 0.05) {
				g48d.push().t(X, 0.05, Z);
				Kit.hoop(g48d, 2.5 * S48k, 0.09, R48j, 0.3, d48o, J.obj("spin", (Object) (-t48e)));
				Kit.poly(g48d, 2.4 * S48k, (k48g > 2.0 ? 9.0 : 6.0), (k48g > 2.0 ? 4.0 : 2.0), 0.07, R48j, 0.25, d48o, J.obj("q", (Object) (Kit.seg(t48e, 1.3, 2.0)), "spin", (Object) (t48e * 0.5)));
				if (k48g > 2.0) {
					Kit.runes(g48d, 2.8 * S48k, 0.08, 18.0, R48j, 0.15, d48o, J.obj("spin", (Object) ((-t48e) * 0.4), "run", (Object) t48e));
				}
				g48d.d--;
			}
			double b48p = t48e - 3.05;
			if (((k48g > 2.0 && b48p > 0.0) && b48p < 1.1)) {
				{
					double i48q = 0.0;
					for (; i48q < Kit.xn(22.0); i48q++) {
						double u48r = Kit.c01(b48p / 1.1 - (J.rnd(i48q) * 0.2));
						double a48s = i48q * 2.4 + (u48r * 2.0);
						if ((u48r > 0.0 && u48r < 1.0)) {
							Kit.flake(g48d, X + ((Math.cos(a48s) * (0.6 + (u48r * 2.6))) * S48k), 0.6 + ((u48r * 3.0) * (0.5 + J.rnd(i48q))), Z + ((Math.sin(a48s) * (0.6 + (u48r * 2.6))) * S48k), a48s, t48e * 5.0 + i48q, 0.34 * (1.0 - u48r), Kit.hue(R48j, 0.1 + (u48r * 0.6)), 1.0, 1.0, Double.NaN);
						}
					}
				}
			}
			return null;
		});
		put("ward", "arcane", (Fn) a825 -> {
			Cuboids g48t = ((Cuboids) (J.arg(a825, 0)));
			double t48u = J.dbl(a825, 1);
			Obj env48v = ((Obj) (J.arg(a825, 2)));
			double k48w = J.dbl(a825, 3);
			Obj o48x = ((Obj) (J.arg(a825, 4)));
			Arr R48y = Kit.pal(((String) (o48x.get("school"))));
			Arr G48z = Kit.pal("gold");
			double r490 = (k48w > 2.0 ? 2.5 : 2.0) * J.SZ;
			double cy491 = r490 + 0.2;
			double c492 = Kit.xc(Kit.sm(t48u, 0.4, 0.9, 3.9, 4.1));
			if (c492 <= 0.05) {
				return null;
			}
			g48t.push().t(0.0, cy491, 2.86).rx(Kit.PI / 2.0);
			Kit.runes(g48t, r490 * 1.13, 0.062 * Math.sqrt(J.SZ), (k48w > 2.0 ? 30.0 : 22.0), G48z, 0.15, c492, J.obj("spin", (Object) (t48u * 0.25), "run", (Object) (t48u * 0.5), "q", (Object) (Kit.seg(t48u, 0.4, 1.1))));
			Kit.poly(g48t, r490 * 0.98, (k48w > 2.0 ? 9.0 : 7.0), (k48w > 2.0 ? 4.0 : 3.0), 0.05, R48y, 0.3, c492 * 0.6, J.obj("spin", (Object) ((-t48u) * 0.2), "q", (Object) (Kit.seg(t48u, 0.5, 1.2))));
			if (k48w > 2.0) {
				Kit.hoop(g48t, r490 * 1.24, 0.07, R48y, 0.2, c492, J.obj("spin", (Object) ((-t48u) * 0.3), "gap", (Object) (5.0)));
				{
					double i493 = 0.0;
					for (; i493 < 6.0; i493++) {
						Arr p494 = Kit.spot(r490 * 1.24, (i493 / 6.0) * Kit.TAU - (t48u * 0.3), Double.NaN);
						g48t.push().t(p494.n(0.0), 0.0, p494.n(2.0));
						Kit.hoop(g48t, 0.24, 0.06, G48z, 0.1, c492, J.obj("step", (Object) (0.13)));
						Kit.mote(g48t, 0.0, 0.0, 0.0, 0.15, ((Arr) (R48y.at(0.0))), c492, (Mat) null);
						g48t.d--;
					}
				}
			}
			g48t.d--;
			Arr q820 = Arr.all(Arr.of(1.55, -0.4, 0.3), Arr.of(2.3, 0.5, -0.25), Arr.of(3.05, -0.1, 0.55));
			for (int i821 = 0; i821 < q820.size(); i821++) {
				Arr q822 = (Arr) (q820.at(i821));
				double h495 = q822.n(0);
				double x496 = q822.n(1);
				double y497 = q822.n(2);
				double q498 = t48u - h495;
				if ((q498 > 0.0 && q498 < 0.6)) {
					Arr q823 = Arr.of(0.0, 0.12);
					for (int i824 = 0; i824 < q823.size(); i824++) {
						double w499 = q823.n(i824);
						if (q498 > w499) {
							g48t.push().t(x496, cy491 + y497, 2.8).rx(Kit.PI / 2.0);
							Kit.hoop(g48t, J.out((q498 - w499) / 0.6) * 1.1, 0.07, R48y, 0.1 + q498, c492 * (1.0 - (q498 / 0.6)), J.obj("step", (Object) (0.16)));
							g48t.d--;
						}
					}
				}
			}
			return null;
		});
		put("high-tide", "water", (Fn) a828 -> {
			Cuboids g49a = ((Cuboids) (J.arg(a828, 0)));
			double t49b = J.dbl(a828, 1);
			Obj env49c = ((Obj) (J.arg(a828, 2)));
			double k49d = J.dbl(a828, 3);
			Obj o49e = ((Obj) (J.arg(a828, 4)));
			boolean fr49f = J.same(((String) (o49e.get("stance"))), "frost");
			Arr R49g = Kit.pal((fr49f ? "frost" : "water"));
			double S49h = Math.sqrt(J.SZ);
			double r49i = (k49d > 2.0 ? 6.4 : 5.0) * S49h;
			double on49j = Kit.sm(t49b, 1.0, 1.6, 4.0, 4.8);
			double c49k = Kit.xc(on49j);
			if (c49k > 0.05) {
				double m49l = Kit.xn((k49d > 2.0 ? 26.0 : 13.0));
				{
					double i49m = 0.0;
					for (; i49m < m49l; i49m++) {
						double a49n = i49m * 2.4 + (t49b * (1.9 + (J.rnd(i49m) * 0.7)));
						double d49o = r49i * (0.35 + (0.6 * J.rnd(i49m + 3.0)));
						double y49p = 0.35 + (Math.max(0.0, Math.sin(t49b * 2.6 + (i49m * 1.7))) * 0.75);
						double w49q = Math.sin(t49b * 16.0 + i49m) * 0.4;
						Arr G49r = (fr49f ? R49g : (i49m % 4.0 == 0.0 ? Kit.pal("fire") : (i49m % 4.0 == 1.0 ? Kit.pal("gold") : R49g)));
						g49a.push().t(X + (Math.cos(a49n) * d49o), y49p, Z + (Math.sin(a49n) * d49o)).ry(-a49n).rx(Math.cos(t49b * 2.6 + (i49m * 1.7)) * 0.4);
						if (fr49f) {
							{
								double j49s = 0.0;
								for (; j49s < 3.0; j49s++) {
									g49a.push().rz((j49s * Kit.PI) / 3.0 + t49b);
									Kit.cell(g49a, 0.0, 0.0, 0.0, 0.42, 0.05, 0.05, ((Arr) (R49g.at(j49s % 2.0))), c49k, 1.0);
									g49a.d--;
								}
							}
						} else {
							Kit.cell(g49a, 0.0, 0.0, 0.0, 0.13, 0.2, 0.42, Kit.hue(G49r, 0.28), c49k, Double.NaN);
							Kit.cell(g49a, 0.0, -0.05, 0.05, 0.14, 0.1, 0.3, Kit.hue(G49r, 0.05), c49k, Double.NaN);
							g49a.push().t(0.0, 0.0, -0.2).ry(w49q);
							Kit.cell(g49a, 0.0, 0.02, -0.13, 0.05, 0.26, 0.22, Kit.hue(G49r, 0.4), c49k, Double.NaN);
							g49a.d--;
						}
						g49a.d--;
					}
				}
				g49a.push().t(X, 0.3, Z);
				{
					double q49t = 0.0;
					for (; q49t < 2.0 + k49d; q49t++) {
						Kit.hoop(g49a, r49i * (0.25 + (q49t * 0.17)), 0.07, R49g, (q49t % 2.0) * 0.2, c49k * 0.8, J.obj("spin", (Object) (t49b * (2.2 - (q49t * 0.3))), "gap", (Object) (5.0), "y", (Fn) a826 -> {
				double a49u = J.dbl(a826, 0);
				return (Object) (0.08 * Math.sin(a49u * 5.0 + (t49b * 4.0)));
			}));
					}
				}
				g49a.d--;
				{
					double i49v = 0.0;
					for (; i49v < Kit.xn(16.0 + ((k49d - 2.0) * 20.0)); i49v++) {
						double v49w = (t49b * 0.7 + J.rnd(i49v)) % 1.0;
						double a49x = i49v * 2.4 + t49b;
						double d49y = (r49i * 0.8) * Math.sqrt(J.rnd(i49v + 5.0));
						double s49z = Kit.rr(i49v, 0.1, 0.24);
						double x4a0 = X + (Math.cos(a49x) * d49y);
						double z4a1 = Z + (Math.sin(a49x) * d49y);
						double y4a2 = 0.3 + (v49w * 2.6);
						Kit.cell(g49a, x4a0, y4a2, z4a1, s49z, s49z, s49z, Kit.hue(R49g, 0.2), (c49k * 0.45) * (1.0 - v49w), 1.0);
						Kit.mote(g49a, x4a0 + (s49z * 0.3), y4a2 + (s49z * 0.3), z4a1, s49z * 0.35, Arr.of(1.0, 1.0, 1.0), c49k * (1.0 - v49w), (Mat) null);
					}
				}
				if (k49d > 2.0) {
					{
						double i4a3 = 0.0;
						for (; i4a3 < 10.0; i4a3++) {
							double a4a4 = (i4a3 / 10.0) * Kit.TAU + (t49b * 0.35);
							double x4a5 = X + (Math.cos(a4a4) * r49i);
							double z4a6 = Z + (Math.sin(a4a4) * r49i);
							double h4a7 = (1.5 + (0.5 * Math.sin(t49b * 4.0 + (i4a3 * 2.0)))) * Kit.seg(t49b, 1.2 + (i4a3 * 0.05), 1.7 + (i4a3 * 0.05));
							{
								double j4a8 = 0.0;
								for (; j4a8 < 7.0; j4a8++) {
									Kit.cell(g49a, x4a5, (h4a7 * (j4a8 + 0.5)) / 7.0, z4a6, 0.26 - (j4a8 * 0.02), h4a7 / 7.0, 0.26 - (j4a8 * 0.02), Kit.hue(R49g, 0.45 - (j4a8 * 0.06)), c49k * 0.85, 0.9);
								}
							}
							{
								double j4a9 = 0.0;
								for (; j4a9 < 5.0; j4a9++) {
									double v4aa = (t49b * 1.8 + (j4a9 / 5.0) + (i4a3 * 0.13)) % 1.0;
									double b4ab = j4a9 * 1.26 + i4a3;
									Kit.mote(g49a, x4a5 + ((Math.cos(b4ab) * v4aa) * 0.7), h4a7 + (0.5 * Math.sin(v4aa * Kit.PI)) - ((v4aa * v4aa) * h4a7), z4a6 + ((Math.sin(b4ab) * v4aa) * 0.7), 0.14 * (1.0 - (v4aa * 0.5)), ((Arr) (R49g.at(j4a9 % 2.0))), c49k, (Mat) null);
								}
							}
						}
					}
				}
			}
			double dt4ac = t49b - 3.35;
			if ((dt4ac > 0.0 && dt4ac < 2.0)) {
				double q4ad = Kit.xc(Kit.sm(dt4ac, 0.2, 0.6, 1.3, 2.0));
				if (((k49d > 2.0 && !(fr49f)) && q4ad > 0.05)) {
					Arr.all("steel", "fire", "gold", "nature", "water", "dark").forEach((Fn) a827 -> {
				String n4ae = ((String) (J.arg(a827, 0)));
				double i4af = J.dbl(a827, 1);
				g49a.push().t(X, 0.1, Z - 2.2).rx(Kit.PI / 2.0);
				Arr P4ag = Kit.pal(n4ae);
				double rad4ah = (6.2 - (i4af * 0.3)) * S49h;
				{
					double j4ai = 0.0;
					for (; j4ai < 56.0; j4ai++) {
						double a4aj = Kit.PI + (((j4ai + 0.5) / 56.0) * Kit.PI);
						g49a.push().ry(-a4aj).t(rad4ah, 0.0, 0.0);
						Kit.cell(g49a, 0.0, 0.0, 0.0, 0.3, 0.1, ((rad4ah * Kit.PI) / 56.0) * 1.05, Kit.hue(P4ag, 0.4), (q4ad * 0.55) * Math.pow(Math.sin(((j4ai + 0.5) / 56.0) * Kit.PI), 0.5), 1.0);
						g49a.d--;
					}
				}
				g49a.d--;
				return null;
			});
				}
				{
					double i4ak = 0.0;
					for (; i4ak < Kit.xn(26.0 + ((k49d - 2.0) * 30.0)); i4ak++) {
						double u4al = (dt4ac - (J.rnd(i4ak) * 0.5)) / 0.9;
						double a4am = i4ak * 2.4;
						double d4an = r49i * Math.sqrt(J.rnd(i4ak + 2.0));
						if ((u4al > 0.0 && u4al < 1.0)) {
							double y4ao = 4.5 * (1.0 - (u4al * u4al));
							if (fr49f) {
								Kit.flake(g49a, X + (Math.cos(a4am) * d4an), y4ao, Z + (Math.sin(a4am) * d4an), a4am + t49b, t49b * 2.0 + i4ak, 0.24, ((Arr) (R49g.at(i4ak % 2.0))), Kit.xc(1.0), 1.0, Double.NaN);
							} else {
								Kit.cell(g49a, X + (Math.cos(a4am) * d4an), y4ao, Z + (Math.sin(a4am) * d4an), 0.06, 0.34, 0.06, Kit.hue(R49g, J.rnd(i4ak) * 0.4), Kit.xc(0.9), Double.NaN);
							}
						}
					}
				}
			}
			return null;
		});
		put("frostbloom", "water", (Fn) a835 -> {
			Cuboids g4ap = ((Cuboids) (J.arg(a835, 0)));
			double t4aq = J.dbl(a835, 1);
			Obj env4ar = ((Obj) (J.arg(a835, 2)));
			double k4as = J.dbl(a835, 3);
			Arr R4at = Kit.pal("frost");
			double S4au = Math.sqrt(J.SZ);
			double r4av = (k4as > 2.0 ? 3.1 : 2.4) * S4au;
			double c4aw = Kit.xc(Kit.sm(t4aq, 0.4, 0.9, 2.15, 2.6));
			g4ap.push().t(X, 0.05, Z);
			Kit.hoop(g4ap, r4av, 0.08, R4at, 0.2, c4aw, J.obj("q", (Object) (Kit.seg(t4aq, 0.4, 1.0)), "gap", (Object) (4.0), "spin", (Object) (t4aq * 0.4)));
			{
				double i4ax = 0.0;
				for (; i4ax < 6.0; i4ax++) {
					double a4ay = (i4ax / 6.0) * Kit.TAU;
					double q4az = Kit.seg(t4aq, 0.4, 1.0);
					Kit.glowRod(g4ap, Kit.spot(r4av * 0.15, a4ay, Double.NaN), Kit.spot(r4av * q4az, a4ay, Double.NaN), 0.07, R4at, 0.1, c4aw);
					Arr q829 = Arr.of(0.45, 0.7, 0.88);
					for (int i830 = 0; i830 < q829.size(); i830++) {
						double d4b0 = q829.n(i830);
						if (q4az > d4b0) {
							Arr q831 = Arr.of(-1.0, 1.0);
							for (int i832 = 0; i832 < q831.size(); i832++) {
								double s4b1 = q831.n(i832);
								Kit.glowRod(g4ap, Kit.spot(r4av * d4b0, a4ay, Double.NaN), Arr.of((Math.cos(a4ay) * r4av) * d4b0 + ((Math.cos(a4ay + (s4b1 * 0.8)) * r4av) * 0.2), 0.0, (Math.sin(a4ay) * r4av) * d4b0 + ((Math.sin(a4ay + (s4b1 * 0.8)) * r4av) * 0.2)), 0.06, R4at, 0.2, c4aw);
							}
						}
					}
				}
			}
			g4ap.d--;
			double n4b2 = (k4as > 2.0 ? 9.0 : 5.0);
			{
				double i4b3 = 0.0;
				for (; i4b3 < n4b2; i4b3++) {
					double a4b4 = (i4b3 / n4b2) * Kit.TAU + (t4aq * 1.1);
					double q4b5 = J.back(Kit.seg(t4aq, 0.8 + (i4b3 * 0.04), 1.2 + (i4b3 * 0.04))) * (1.0 - Kit.seg(t4aq, 2.12, 2.25));
					double y4b6 = 1.5 + (Math.sin(t4aq * 2.4 + (i4b3 * 1.8)) * 0.5);
					if (q4b5 <= 0.0) {
						continue;
					}
					g4ap.push().t(X + ((Math.cos(a4b4) * r4av) * 0.95), y4b6, Z + ((Math.sin(a4b4) * r4av) * 0.95)).ry(-a4b4).rz(t4aq * 1.5 + i4b3).sc((q4b5 * S4au) * 0.85);
					{
						double j4b7 = 0.0;
						for (; j4b7 < 3.0; j4b7++) {
							g4ap.push().rz((j4b7 * Kit.PI) / 3.0);
							Kit.cell(g4ap, 0.0, 0.0, 0.0, 0.07, 0.78, 0.06, ((Arr) (R4at.at(0.0))), Kit.xc(1.0), 1.0);
							Arr q833 = Arr.of(-1.0, 1.0);
							for (int i834 = 0; i834 < q833.size(); i834++) {
								double s4b8 = q833.n(i834);
								Kit.cell(g4ap, 0.0, s4b8 * 0.26, 0.0, 0.28, 0.06, 0.06, ((Arr) (R4at.at(1.0))), Kit.xc(1.0), 1.0);
							}
							g4ap.d--;
						}
					}
					Kit.cell(g4ap, 0.0, 0.0, 0.0, 0.18, 0.18, 0.08, Arr.of(1.0, 1.0, 1.0), Kit.xc(1.0), 1.0);
					g4ap.d--;
				}
			}
			double dt4b9 = t4aq - 2.15;
			if (((k4as > 2.0 && dt4b9 > 0.0) && dt4b9 < 1.3)) {
				{
					double i4ba = 0.0;
					for (; i4ba < Kit.xn(40.0); i4ba++) {
						double a4bb = i4ba * 2.4;
						double u4bc = dt4b9 / 1.3;
						double d4bd = (J.out(u4bc) * (1.0 + (J.rnd(i4ba) * 3.6))) * S4au;
						Kit.flake(g4ap, X + (Math.cos(a4bb) * d4bd), 0.3 + ((J.rnd(i4ba + 3.0) * 2.6) * (1.0 - u4bc)), Z + (Math.sin(a4bb) * d4bd), a4bb + (t4aq * 2.0), t4aq * 3.0 + i4ba, 0.24 * (1.0 - (u4bc * 0.5)), ((Arr) (R4at.at(i4ba % 3.0))), 1.0 - u4bc, 1.0, Double.NaN);
					}
				}
			}
			return null;
		});
		put("rootsnare", "nature", (Fn) a838 -> {
			Cuboids g4be = ((Cuboids) (J.arg(a838, 0)));
			double t4bf = J.dbl(a838, 1);
			Obj env4bg = ((Obj) (J.arg(a838, 2)));
			double k4bh = J.dbl(a838, 3);
			Arr R4bi = Kit.pal("nature");
			Arr P4bj = Kit.pal("rose");
			double S4bk = Math.sqrt(J.SZ);
			double r4bl = (k4bh > 2.0 ? 3.6 : 2.7) * S4bk;
			double c4bm = Kit.xc(Kit.sm(t4bf, 0.7, 1.2, 3.0, 3.5));
			double n4bn = (k4bh > 2.0 ? 16.0 : 10.0);
			g4be.push().t(X, 0.05, Z);
			Kit.hoop(g4be, r4bl, 0.1, R4bi, 0.55, c4bm, J.obj("q", (Object) (Kit.seg(t4bf, 0.7, 1.4)), "y", (Fn) a836 -> {
				double a4bo = J.dbl(a836, 0);
				return (Object) (0.06 * Math.sin(a4bo * 8.0));
			}));
			Kit.hoop(g4be, r4bl * 1.04, 0.06, R4bi, 0.3, c4bm, J.obj("q", (Object) (Kit.seg(t4bf, 0.8, 1.5)), "y", (Fn) a837 -> {
				double a4bp = J.dbl(a837, 0);
				return (Object) (0.1 + (0.06 * Math.cos(a4bp * 8.0)));
			}, "gap", (Object) (2.0)));
			g4be.d--;
			{
				double i4bq = 0.0;
				for (; i4bq < n4bn; i4bq++) {
					double a4br = (i4bq / n4bn) * Kit.TAU;
					double op4bs = J.back(Kit.seg(t4bf, 0.9 + (i4bq * 0.05), 1.25 + (i4bq * 0.05))) * c4bm;
					double x4bt = X + (Math.cos(a4br) * r4bl);
					double z4bu = Z + (Math.sin(a4br) * r4bl);
					if (op4bs <= 0.05) {
						continue;
					}
					Kit.cell(g4be, x4bt, 0.16, z4bu, 0.06, 0.32, 0.06, Kit.hue(R4bi, 0.7), c4bm, Double.NaN);
					g4be.push().t(x4bt, 0.34, z4bu).ry(i4bq).sc(op4bs * 0.8);
					{
						double j4bv = 0.0;
						for (; j4bv < 5.0; j4bv++) {
							g4be.push().ry((j4bv / 5.0) * Kit.TAU).t(0.15, 0.0, 0.0).rz(0.5);
							Kit.cell(g4be, 0.0, 0.0, 0.0, 0.2, 0.05, 0.15, Kit.hue((J.t(i4bq % 3.0) ? P4bj : R4bi), 0.2 + ((i4bq % 3.0) * 0.1)), c4bm, Double.NaN);
							g4be.d--;
						}
					}
					Kit.cell(g4be, 0.0, 0.04, 0.0, 0.13, 0.1, 0.13, ((Arr) (Kit.pal("gold").at(1.0))), c4bm, 1.0);
					g4be.d--;
				}
			}
			if (k4bh > 2.0) {
				{
					double i4bw = 0.0;
					for (; i4bw < Kit.xn(46.0); i4bw++) {
						double v4bx = (t4bf * 0.45 + J.rnd(i4bw)) % 1.0;
						double a4by = v4bx * 7.0 + (i4bw * 2.4);
						double d4bz = r4bl * (0.95 - (v4bx * 0.55));
						if (t4bf < 1.0) {
							break;
						}
						Kit.flake(g4be, X + (Math.cos(a4by) * d4bz), 0.1 + (v4bx * 4.0), Z + (Math.sin(a4by) * d4bz), -a4by, t4bf * 4.0 + i4bw, 0.2, Kit.hue((J.t(i4bw % 4.0) ? R4bi : P4bj), 0.15 + (J.rnd(i4bw) * 0.35)), c4bm * Math.sin(v4bx * Kit.PI), Double.NaN, Double.NaN);
					}
				}
			}
			{
				double i4c0 = 0.0;
				for (; i4c0 < ((k4bh > 2.0 ? 5.0 : 3.0)); i4c0++) {
					double a4c1 = t4bf * 0.9 + (i4c0 * 2.1);
					if (t4bf > 1.2) {
						Kit.critter(g4be, "butterfly", Arr.of(X + ((Math.cos(a4c1) * r4bl) * 0.7), 1.9 + (Math.sin(t4bf * 2.0 + i4c0) * 0.5), Z + ((Math.sin(a4c1) * r4bl) * 0.7)), -a4c1, 1.2, t4bf, i4c0, c4bm);
					}
				}
			}
			return null;
		});
		put("swarm-song", "nature", (Fn) a840 -> {
			Cuboids g4c2 = ((Cuboids) (J.arg(a840, 0)));
			double t4c3 = J.dbl(a840, 1);
			Obj env4c4 = ((Obj) (J.arg(a840, 2)));
			double k4c5 = J.dbl(a840, 3);
			Arr G4c6 = Kit.pal("gold");
			double S4c7 = Math.sqrt(J.SZ);
			double c4c8 = Kit.xc(Kit.sm(t4c3, 1.5, 1.9, 3.2, 3.8));
			Fn hex4cg = (Fn) a839 -> {
				double x4c9 = J.dbl(a839, 0);
				double y4ca = J.dbl(a839, 1);
				double z4cb = J.dbl(a839, 2);
				double ry4cc = J.dbl(a839, 3);
				double s4cd = J.dbl(a839, 4);
				double u4ce = J.dbl(a839, 5);
				double c24cf = J.dbl(a839, 6);
				g4c2.push().t(x4c9, y4ca, z4cb).ry(ry4cc).rx(Kit.PI / 2.0);
				Kit.poly(g4c2, s4cd, 6.0, 1.0, 0.06, G4c6, u4ce, c24cf, (Obj) null);
				Kit.poly(g4c2, s4cd * 0.62, 6.0, 1.0, 0.05, G4c6, u4ce + 0.3, c24cf * 0.8, (Obj) null);
				g4c2.d--;
				return null;
			};
			if (c4c8 > 0.05) {
				double n4ch = (k4c5 > 2.0 ? 14.0 : 8.0);
				{
					double i4ci = 0.0;
					for (; i4ci < n4ch; i4ci++) {
						double a4cj = (i4ci / n4ch) * Kit.TAU + (t4c3 * 0.35);
						double lay4ck = i4ci % 2.0;
						double q4cl = J.back(Kit.seg(t4c3, 1.5 + (i4ci * 0.05), 1.8 + (i4ci * 0.05)));
						J.call(hex4cg, (Object) (X + ((Math.cos(a4cj) * 2.9) * S4c7)), (Object) (1.1 + (lay4ck * 1.05) + (Math.sin(t4c3 * 2.0 + i4ci) * 0.1)), (Object) (Z + ((Math.sin(a4cj) * 2.9) * S4c7)), (Object) (-a4cj + (Kit.PI / 2.0)), (Object) ((0.56 * S4c7) * q4cl), (Object) (0.1 + ((i4ci % 3.0) * 0.12)), (Object) c4c8);
						if ((k4c5 > 2.0 && J.t(lay4ck))) {
							J.call(hex4cg, (Object) (X + ((Math.cos(a4cj + 0.2) * 2.2) * S4c7)), (Object) (3.1), (Object) (Z + ((Math.sin(a4cj + 0.2) * 2.2) * S4c7)), (Object) (-a4cj + (Kit.PI / 2.0)), (Object) ((0.46 * S4c7) * q4cl), (Object) (0.3), (Object) c4c8);
						}
					}
				}
				g4c2.push().t(X, 0.05, Z);
				{
					double i4cm = 0.0;
					for (; i4cm < 7.0; i4cm++) {
						Arr p4cn = (J.t(i4cm) ? Kit.spot(1.42 * S4c7, (i4cm / 6.0) * Kit.TAU, Double.NaN) : Arr.of(0.0, 0.0, 0.0));
						g4c2.push().t(p4cn.n(0.0), 0.0, p4cn.n(2.0));
						Kit.poly(g4c2, 0.8 * S4c7, 6.0, 1.0, 0.07, G4c6, 0.3 + ((i4cm % 2.0) * 0.2), c4c8, J.obj("spin", (Object) (Kit.PI / 6.0)));
						g4c2.d--;
					}
				}
				g4c2.d--;
			}
			double m4co = Kit.xc(Kit.sm(t4c3, 0.1, 0.3, 2.4, 3.0));
			{
				double i4cp = 0.0;
				for (; i4cp < 5.0 + ((k4c5 - 2.0) * 4.0); i4cp++) {
					double v4cq = (t4c3 * 0.6 + (i4cp / (5.0 + ((k4c5 - 2.0) * 4.0)))) % 1.0;
					double a4cr = i4cp * 1.7 + (v4cq * 2.0);
					double x4cs = 0.4 + (Math.cos(a4cr) * (0.4 + v4cq));
					double y4ct = 1.7 + (v4cq * 1.9);
					double z4cu = 4.6 + (Math.sin(a4cr) * (0.4 + v4cq));
					g4c2.push().t(x4cs, y4ct, z4cu).ry(0.7).rz(Math.sin(t4c3 * 5.0 + i4cp) * 0.25);
					Kit.cell(g4c2, 0.0, 0.0, 0.0, 0.18, 0.14, 0.06, Kit.hue(G4c6, 0.1 + (v4cq * 0.4)), m4co * (1.0 - v4cq), 1.0);
					Kit.cell(g4c2, 0.07, 0.2, 0.0, 0.05, 0.36, 0.05, Kit.hue(G4c6, 0.1 + (v4cq * 0.4)), m4co * (1.0 - v4cq), 1.0);
					if (J.t(i4cp % 2.0)) {
						Kit.cell(g4c2, 0.15, 0.34, 0.0, 0.16, 0.08, 0.05, Kit.hue(G4c6, 0.1 + (v4cq * 0.4)), m4co * (1.0 - v4cq), 1.0);
					}
					g4c2.d--;
				}
			}
			return null;
		});
		put("puppet-strings", "dark", (Fn) a842 -> {
			Cuboids g4cv = ((Cuboids) (J.arg(a842, 0)));
			double t4cw = J.dbl(a842, 1);
			Obj env4cx = ((Obj) (J.arg(a842, 2)));
			double k4cy = J.dbl(a842, 3);
			Obj o4cz = ((Obj) (J.arg(a842, 4)));
			Arr F4d0 = ((Arr) (J.arg(a842, 5)));
			Arr R4d1 = Kit.pal("dark");
			double S4d2 = Math.sqrt(J.SZ);
			double c4d3 = Kit.xc(Kit.sm(t4cw, 0.5, 1.1, 2.7, 3.2));
			double H4d4 = 6.6;
			F4d0.slice(0.0, (k4cy > 2.0 ? 5.0 : 3.0)).forEach((Fn) a841 -> {
				Arr f4d5 = ((Arr) (J.arg(a841, 0)));
				double i4d6 = J.dbl(a841, 1);
				g4cv.push().t(f4d5.n(0.0), 0.05, f4d5.n(1.0));
				Kit.hoop(g4cv, 0.85 * S4d2, 0.07, R4d1, 0.3, c4d3, J.obj("spin", (Object) (t4cw * 2.0 + i4d6), "gap", (Object) (5.0)));
				{
					double j4d7 = 0.0;
					for (; j4d7 < 3.0; j4d7++) {
						g4cv.push().ry((j4d7 / 3.0) * Kit.TAU - (t4cw * 1.5)).t(0.6 * S4d2, 0.0, 0.0);
						{
							double m4d8 = -2.0;
							for (; m4d8 <= 2.0; m4d8++) {
								Kit.cell(g4cv, (-Math.abs(m4d8)) * 0.06, 0.01, m4d8 * 0.08, 0.1, 0.05, 0.09, Kit.hue(R4d1, 0.1 + (Math.abs(m4d8) * 0.14)), c4d3, Double.NaN);
							}
						}
						g4cv.d--;
					}
				}
				g4cv.d--;
				return null;
			});
			g4cv.push().t(X, H4d4, Z).ry(t4cw * 0.5);
			double r4d9 = (k4cy > 2.0 ? 3.4 : 2.2) * S4d2;
			double n4da = (k4cy > 2.0 ? 12.0 : 8.0);
			{
				double i4db = 0.0;
				for (; i4db < n4da; i4db++) {
					Kit.glowRod(g4cv, Arr.of(0.0, 0.3, 0.0), Kit.spot(r4d9 * Kit.seg(t4cw, 0.5, 1.1), (i4db / n4da) * Kit.TAU, Double.NaN), 0.05, R4d1, 0.35, c4d3 * 0.9);
				}
			}
			{
				double q4dc = 1.0;
				for (; q4dc < ((k4cy > 2.0 ? 5.0 : 4.0)); q4dc++) {
					Kit.poly(g4cv, (r4d9 * q4dc) / (k4cy > 2.0 ? 4.0 : 3.0), n4da, 1.0, 0.05, R4d1, 0.2 + (q4dc * 0.12), c4d3, J.obj("q", (Object) (Kit.seg(t4cw, 0.6 + (q4dc * 0.1), 1.0 + (q4dc * 0.1)))));
				}
			}
			{
				double i4dd = 0.0;
				for (; i4dd < n4da; i4dd++) {
					Arr p4de = Kit.spot(r4d9, (i4dd / n4da) * Kit.TAU, Double.NaN);
					double h4df = 0.4 + (0.3 * Math.sin(t4cw * 3.0 + i4dd));
					Kit.glowRod(g4cv, p4de, Arr.of(p4de.n(0.0), -h4df, p4de.n(2.0)), 0.05, R4d1, 0.4, c4d3);
					Kit.glint(g4cv, p4de.n(0.0), -h4df - 0.1, p4de.n(2.0), 0.24, ((Arr) (R4d1.at(1.0))), c4d3, t4cw + i4dd);
				}
			}
			g4cv.d--;
			if (k4cy > 2.0) {
				{
					double i4dg = 0.0;
					for (; i4dg < 6.0; i4dg++) {
						double a4dh = (i4dg / 6.0) * Kit.TAU + t4cw;
						Kit.critter(g4cv, "moth", Arr.of(X + ((Math.cos(a4dh) * 3.0) * S4d2), 4.6 + (Math.sin(t4cw * 2.0 + i4dg) * 0.5), Z + ((Math.sin(a4dh) * 3.0) * S4d2)), -a4dh, 1.3, t4cw, i4dg, c4d3);
					}
				}
			}
			return null;
		});
		put("long-night", "dark", (Fn) a845 -> {
			Cuboids g4di = ((Cuboids) (J.arg(a845, 0)));
			double t4dj = J.dbl(a845, 1);
			Obj env4dk = ((Obj) (J.arg(a845, 2)));
			double k4dl = J.dbl(a845, 3);
			Obj o4dm = ((Obj) (J.arg(a845, 4)));
			Arr F4dn = ((Arr) (J.arg(a845, 5)));
			Arr R4do = Kit.pal("dark");
			Arr W4dp = Kit.pal("ash");
			double S4dq = Math.sqrt(J.SZ);
			double c4dr = Kit.xc(Kit.sm(t4dj, 0.5, 1.3, 4.9, 5.8));
			if (c4dr <= 0.05) {
				return null;
			}
			Kit.starDome(g4di, Kit.xn((k4dl > 2.0 ? 150.0 : 80.0)), t4dj, c4dr, R4do, 21.0);
			{
				double i4ds = 0.0;
				for (; i4ds < ((k4dl > 2.0 ? 15.0 : 8.0)); i4ds++) {
					double a4dt = Kit.PI + ((((i4ds + 0.5) / (k4dl > 2.0 ? 15.0 : 8.0)) * Kit.PI) * 1.02);
					double r4du = 15.5 + (J.rnd(i4ds) * 3.0);
					double y4dv = 1.2 + (J.rnd(i4ds + 4.0) * 3.4);
					double bl4dw = (Math.sin(t4dj * 1.7 + (i4ds * 2.3)) > 0.93 ? 0.1 : 1.0);
					double s4dx = Kit.rr(i4ds, 0.22, 0.42);
					double q4dy = J.back(Kit.seg(t4dj, 0.8 + (J.rnd(i4ds) * 0.7), 1.1 + (J.rnd(i4ds) * 0.7)));
					g4di.push().t(Math.cos(a4dt) * r4du, y4dv, Math.sin(a4dt) * r4du).ry(Math.atan2(-Math.cos(a4dt), -Math.sin(a4dt)));
					Arr q843 = Arr.of(-1.0, 1.0);
					for (int i844 = 0; i844 < q843.size(); i844++) {
						double e4dz = q843.n(i844);
						g4di.push().t((e4dz * s4dx) * 0.85, 0.0, 0.0).rz(e4dz * 0.25);
						Kit.cell(g4di, 0.0, 0.0, 0.0, s4dx * q4dy, ((s4dx * 0.62) * bl4dw) * q4dy, 0.08, ((Arr) (R4do.at(1.0))), c4dr, 1.0);
						Kit.cell(g4di, (Math.sin(t4dj) * s4dx) * 0.1, 0.0, 0.05, (s4dx * 0.24) * q4dy, ((s4dx * 0.56) * bl4dw) * q4dy, 0.08, Arr.of(0.1, 0.05, 0.14), c4dr, 1.0);
						g4di.d--;
					}
					g4di.d--;
				}
			}
			double n4e0 = (k4dl > 2.0 ? 9.0 : 5.0);
			double rad4e1 = (k4dl > 2.0 ? 5.6 : 4.0) * S4dq;
			{
				double i4e2 = 0.0;
				for (; i4e2 < n4e0; i4e2++) {
					double a4e3 = (i4e2 / n4e0) * Kit.TAU + (t4dj * 0.3);
					double q4e4 = J.back(Kit.seg(t4dj, 1.0 + (i4e2 * 0.06), 1.4 + (i4e2 * 0.06)));
					double ph4e5 = Math.cos((i4e2 / n4e0) * Kit.TAU);
					double m4e6 = (0.13 * S4dq) * q4e4;
					g4di.push().t(X + (Math.cos(a4e3) * rad4e1), (k4dl > 2.0 ? 6.6 : 5.2) + (Math.sin(t4dj * 1.4 + i4e2) * 0.15), Z + (Math.sin(a4e3) * rad4e1));
					g4di.ry(0.5);
					{
						double x4e7 = -2.0;
						for (; x4e7 <= 2.0; x4e7++) {
							{
								double y4e8 = -2.0;
								for (; y4e8 <= 2.0; y4e8++) {
									if (J.hypot(x4e7, y4e8) < 2.4) {
										Kit.cell(g4di, x4e7 * m4e6, y4e8 * m4e6, 0.0, m4e6 * 1.02, m4e6 * 1.02, 0.08, (x4e7 / 2.4 > ph4e5 * Math.sqrt(1.0 - Math.pow(y4e8 / 2.5, 2.0)) ? ((Arr) (W4dp.at(0.0))) : Kit.hue(R4do, 0.7)), c4dr, 1.0);
									}
								}
							}
						}
					}
					g4di.d--;
				}
			}
			g4di.push().t(X, 0.05, Z);
			Kit.hoop(g4di, rad4e1 * 0.62, 0.1, R4do, 0.3, c4dr, J.obj("q", (Object) (Kit.seg(t4dj, 0.6, 1.5)), "spin", (Object) ((-t4dj) * 0.3)));
			{
				double i4e9 = 0.0;
				for (; i4e9 < ((k4dl > 2.0 ? 12.0 : 8.0)); i4e9++) {
					g4di.push().ry(-((i4e9 / (k4dl > 2.0 ? 12.0 : 8.0)) * Kit.TAU - (t4dj * 0.3))).t(rad4e1 * 0.74, 0.0, 0.0);
					{
						double j4ea = -3.0;
						for (; j4ea <= 3.0; j4ea++) {
							Kit.cell(g4di, 0.16 - (Math.abs(j4ea) * 0.08), 0.01, j4ea * 0.13, 0.17 - (Math.abs(j4ea) * 0.03), 0.05, 0.14, Kit.hue(R4do, 0.1 + (Math.abs(j4ea) * 0.12)), c4dr, Double.NaN);
						}
					}
					g4di.d--;
				}
			}
			if (k4dl > 2.0) {
				Kit.poly(g4di, rad4e1 * 0.6, 9.0, 4.0, 0.06, R4do, 0.35, c4dr * 0.9, J.obj("q", (Object) (Kit.seg(t4dj, 0.9, 2.0)), "spin", (Object) (t4dj * 0.25)));
				Kit.hoop(g4di, rad4e1 * 0.88, 0.08, R4do, 0.5, c4dr, J.obj("q", (Object) (Kit.seg(t4dj, 0.8, 1.8)), "spin", (Object) (t4dj * 0.3), "gap", (Object) (3.0)));
			}
			g4di.d--;
			{
				double i4eb = 0.0;
				for (; i4eb < Kit.xn(22.0 + ((k4dl - 2.0) * 26.0)); i4eb++) {
					double v4ec = (t4dj * 0.28 + J.rnd(i4eb)) % 1.0;
					double a4ed = i4eb * 2.4;
					double d4ee = rad4e1 * Math.sqrt(J.rnd(i4eb + 3.0));
					if (t4dj < 1.4) {
						break;
					}
					Kit.flake(g4di, X + (Math.cos(a4ed) * d4ee) + (Math.sin(t4dj * 1.6 + i4eb) * 0.4), 6.0 * (1.0 - v4ec), Z + (Math.sin(a4ed) * d4ee), a4ed + (t4dj * 0.7), Math.sin(t4dj * 2.0 + i4eb) * 0.9, 0.34, Kit.hue(R4do, 0.3 + (J.rnd(i4eb) * 0.5)), c4dr * Math.sin(v4ec * Kit.PI), 0.9, 0.14);
				}
			}
			return null;
		});
		put("static-lash", "storm", (Fn) a849 -> {
			Cuboids g4ef = ((Cuboids) (J.arg(a849, 0)));
			double t4eg = J.dbl(a849, 1);
			Obj env4eh = ((Obj) (J.arg(a849, 2)));
			double k4ei = J.dbl(a849, 3);
			Obj o4ej = ((Obj) (J.arg(a849, 4)));
			Arr F4ek = ((Arr) (J.arg(a849, 5)));
			Arr R4el = Kit.pal("storm");
			double f04em = Math.floor(t4eg * 24.0);
			double c4en = Kit.xc(1.0);
			J.shots(Arr.of(0.28, 0.86, 1.44), (Fn) a847 -> {
				double s4eo = J.dbl(a847, 0);
				double n4ep = J.dbl(a847, 1);
				double q4eq = t4eg - s4eo;
				if ((q4eq > 0.0 && q4eq < 0.5)) {
					F4ek.slice(0.0, (k4ei > 2.0 ? 5.0 : 3.0)).forEach((Fn) a846 -> {
					Arr f4er = ((Arr) (J.arg(a846, 0)));
					double i4es = J.dbl(a846, 1);
					if (J.t((f04em + i4es) % 2.0)) {
						return null;
					}
					{
						double j4et = 0.0;
						for (; j4et < (2.0 + ((k4ei > 2.0) ? 1.0 : 0.0)); j4et++) {
							double a4eu = J.rnd(i4es * 5.0 + j4et + f04em) * Kit.TAU;
							double r4ev = 0.5 + (J.rnd(j4et + f04em) * 0.8);
							Kit.bolt(g4ef, Arr.of(f4er.n(0.0), 0.06, f4er.n(1.0)), Arr.of(f4er.n(0.0) + (Math.cos(a4eu) * r4ev), 0.06, f4er.n(1.0) + (Math.sin(a4eu) * r4ev)), f04em + (j4et * 9.0) + i4es, 0.12, 0.05, R4el, c4en * (1.0 - (q4eq * 1.8)), Double.NaN);
						}
					}
					return null;
				});
				}
				if ((q4eq > -0.2 && q4eq < 0.1)) {
					g4ef.push().t(0.45, 2.35, 3.65).rx(Kit.PI / 2.0 - 0.4);
					Kit.hoop(g4ef, 0.42 + (Math.max(0.0, q4eq) * 3.0), 0.06, R4el, 0.1, c4en * (1.0 - (Math.max(0.0, q4eq) * 9.0)), J.obj("spin", (Object) (t4eg * 12.0), "gap", (Object) (3.0), "step", (Object) (0.14)));
					g4ef.d--;
				}
				return null;
			});
			if (k4ei > 2.0) {
				double q4ew = Kit.xc(Kit.sm(t4eg, 1.65, 1.8, 2.0, 2.4));
				if (q4ew > 0.05) {
					g4ef.push().t(X, 2.9, Z);
					Kit.hoop(g4ef, 2.3, 0.07, R4el, 0.1, q4ew, J.obj("spin", (Object) (t4eg * 3.0), "y", (Fn) a848 -> {
				double a4ex = J.dbl(a848, 0);
				return (Object) (0.25 * Math.sin(a4ex * 9.0 + (t4eg * 20.0)));
			}));
					Kit.hoop(g4ef, 2.6, 0.06, R4el, 0.4, q4ew, J.obj("spin", (Object) ((-t4eg) * 4.0), "gap", (Object) (3.0)));
					g4ef.d--;
				}
			}
			return null;
		});
		put("thunderhead", "storm", (Fn) a851 -> {
			Cuboids g4ey = ((Cuboids) (J.arg(a851, 0)));
			double t4ez = J.dbl(a851, 1);
			Obj env4f0 = ((Obj) (J.arg(a851, 2)));
			double k4f1 = J.dbl(a851, 3);
			Obj o4f2 = ((Obj) (J.arg(a851, 4)));
			Arr F4f3 = ((Arr) (J.arg(a851, 5)));
			Arr R4f4 = Kit.pal((J.same(((String) (o4f2.get("weather"))), "thunder") ? "storm" : "frost"));
			double S4f5 = Math.sqrt(J.SZ);
			double roam4f6 = (J.same(((String) (o4f2.get("moves"))), "roam") ? Kit.sm(t4ez, 1.1, 1.5, 3.0, 3.3) : 0.0);
			double a04f7 = (t4ez - 1.1) * 2.6;
			double x4f8 = (Math.sin(a04f7) * 1.7) * roam4f6;
			double z4f9 = Z + ((Math.cos(a04f7) * 1.3) * roam4f6) - (0.2 * roam4f6);
			double r4fa = (k4f1 > 2.0 ? 3.1 : 2.3) * S4f5;
			double c4fb = Kit.xc(Kit.sm(t4ez, 1.1, 1.6, 3.2, 3.8));
			double f04fc = Math.floor(t4ez * 16.0);
			if (c4fb <= 0.05) {
				return null;
			}
			g4ey.push().t(x4f8, 0.0, z4f9);
			{
				double q4fd = 0.0;
				for (; q4fd < ((k4f1 > 2.0 ? 5.0 : 3.0)); q4fd++) {
					double y4fe = 0.3 + (q4fd * 0.75);
					g4ey.push().t(0.0, y4fe, 0.0).rx(Math.sin(t4ez * 2.0 + q4fd) * 0.06);
					Kit.hoop(g4ey, r4fa * (0.75 + (0.06 * q4fd) + (0.05 * Math.sin(t4ez * 5.0 + q4fd))), 0.06, Kit.pal("wind"), 0.1 + (q4fd * 0.12), c4fb * 0.7, J.obj("spin", (Object) (t4ez * (4.0 - (q4fd * 0.5))), "gap", (Object) (2.0), "step", (Object) (0.4)));
					g4ey.d--;
				}
			}
			Kit.hoop(g4ey, r4fa * 0.95, 0.08, R4f4, 0.4, c4fb, J.obj("spin", (Object) (-t4ez), "gap", (Object) (4.0), "y", (Fn) a850 -> {
				return (Object) (0.05);
			}));
			if (k4f1 > 2.0) {
				Kit.runes(g4ey, r4fa * 1.1, 0.07, 18.0, R4f4, 0.3, c4fb, J.obj("spin", (Object) (t4ez * 0.5), "run", (Object) t4ez));
			}
			g4ey.d--;
			if ((J.same(((String) (o4f2.get("weather"))), "thunder") && f04fc % 3.0 == 0.0)) {
				{
					double i4ff = 0.0;
					for (; i4ff < ((k4f1 > 2.0 ? 4.0 : 2.0)); i4ff++) {
						double a4fg = J.rnd(f04fc + i4ff) * Kit.TAU;
						double b4fh = a4fg + 1.0 + J.rnd(f04fc * 3.0 + i4ff);
						Kit.bolt(g4ey, Arr.of(x4f8 + ((Math.cos(a4fg) * r4fa) * 0.8), 4.1, z4f9 + ((Math.sin(a4fg) * r4fa) * 0.8)), Arr.of(x4f8 + ((Math.cos(b4fh) * r4fa) * 0.8), 4.1, z4f9 + ((Math.sin(b4fh) * r4fa) * 0.8)), f04fc + (i4ff * 7.0), 0.25, 0.06, R4f4, c4fb, Double.NaN);
					}
				}
			}
			{
				double i4fi = 0.0;
				for (; i4fi < Kit.xn(10.0 + ((k4f1 - 2.0) * 10.0)); i4fi++) {
					double s4fj = (t4ez * 2.2 + J.rnd(i4fi)) % 1.0;
					double a4fk = i4fi * 2.4 + Math.floor(t4ez * 2.2 + J.rnd(i4fi));
					double d4fl = (r4fa * 0.8) * Math.sqrt(J.rnd(i4fi + Math.floor(t4ez * 2.2 + J.rnd(i4fi))));
					Kit.ring(g4ey, x4f8 + (Math.cos(a4fk) * d4fl), z4f9 + (Math.sin(a4fk) * d4fl), s4fj * 0.35, 7.0, 0.06, Kit.pal("water"), 0.1 + (s4fj * 0.3), c4fb * (1.0 - s4fj), Double.NaN, Double.NaN, Double.NaN);
				}
			}
			return null;
		});
	}
}
