package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class RedHarvest {
	static final double CZ = 7.6;
	static final Arr SW = Arr.of(1.65, 2.5, 3.35);
	static final double DUR = 0.42;
	static final double TF = 4.5;
	static final Arr RAD = Arr.of(2.6, 3.4, 4.4, 6.0);
	static final double TB = 5.35;
	static final double TL = 7.2;
	static final Arr TAKE = Arr.of(0.34, 0.44, 0.56, 0.72);
	static final double FROM = 0.2;
	static final Arr FAR = Arr.all(Arr.of(-8.4, -3.0), Arr.of(8.4, -4.2), Arr.of(-6.8, -8.8), Arr.of(6.4, -9.2), Arr.of(0.0, -10.6));
	static final Arr SHOTS = Arr.of(5.95, 6.35, 6.75);
	static final double SHELL = 1.55;
	static final Arr plane = Arr.all(Arr.of(0.22, 0.1), Arr.of(-0.3, -0.12), Arr.of(0.05, 0.34));

	private RedHarvest() {
	}

	static boolean won(Obj o416) {
		return J.same(((String) (o416.get("now"))), "hits");
	}

	static void reaper(Cuboids g417, double r418, Arr R419, double c41a, double t41b, double k41c, double a041d) {
		double N41e = 26.0 + (k41c * 6.0);
		{
			double i41f = 0.0;
			for (; i41f < N41e; i41f++) {
				double u41g = i41f / (N41e - 1.0);
				double a41h = a041d - (u41g * 2.1);
				double w41i = ((Math.sin((Math.min(1.0, u41g * 1.25 + 0.06) * Kit.PI) * 0.62) * 0.4) * r418) * (1.0 - (0.35 * u41g)) + 0.05;
				double rows41j = Math.max(2.0, Math.floor(w41i / 0.16 + .5));
				{
					double j41k = 0.0;
					for (; j41k < rows41j; j41k++) {
						double q41l = j41k / rows41j;
						double d41m = r418 - (j41k * 0.16) + (Math.sin(u41g * Kit.PI) * 0.1);
						g417.push().ry(-a41h).t(d41m, Math.sin(u41g * 3.0) * 0.12, 0.0);
						Kit.cell(g417, 0.0, 0.0, 0.0, 0.17, 0.09 + (q41l * 0.05), ((2.1 * r418) / N41e) * 1.15, (j41k == 0.0 ? ((Arr) (R419.at(0.0))) : (j41k == 1.0 ? ((Arr) (R419.at(1.0))) : Kit.hue(R419, 0.42 + (q41l * 0.4) + (J.rnd(i41f * 3.0 + j41k) > 0.8 ? 0.12 : 0.0)))), c41a, (j41k < 2.0 ? 1.0 : 0.8));
						g417.d--;
					}
				}
			}
		}
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "red-harvest", "school", "blood", "ult", (Object) true, "slot", "Q, ultimate", "dur", (Object) (8.2), "cz", (Object) CZ, "len", (Fn) a774 -> {
			Object o41n = J.arg(a774, 0);
			return (Object) ((won(((Obj) (o41n))) ? 8.2 : 6.0));
		}, "opts", Arr.all(J.obj("id", "blade", "label", "What rises", "list", Arr.all(Arr.all("scythe", "A great blade"), Arr.all("swords", "Seven swords"), Arr.all("jaws", "Jaws"))), J.obj("id", "wing", "label", "Wings", "list", Arr.all(Arr.all("feather", "Feathers"), Arr.all("blade", "Blades"), Arr.all("veil", "Dripping veil"))), J.obj("id", "now", "label", "This time it", "list", Arr.all(Arr.all("hits", "Hits enemies"), Arr.all("misses", "Hits nobody")))), "hits", (Fn) a780 -> {
			double k41o = J.dbl(a780, 0);
			Arr F41p = ((Arr) (J.arg(a780, 1)));
			Obj o41q = ((Obj) (J.arg(a780, 2)));
			return F41p.map((Fn) a779 -> {
				Arr f41r = ((Arr) (J.arg(a779, 0)));
				double i41s = J.dbl(a779, 1);
				if (!(won(o41q))) {
					return new Arr();
				}
				if (J.same(((String) (o41q.get("blade"))), "swords")) {
					return Arr.of(0.0, 1.0, 2.0, 3.0, 4.0, 5.0, 6.0).filter((Fn) a775 -> {
					double j41t = J.dbl(a775, 0);
					return (Object) (j41t % F41p.size() == i41s);
				}).map((Fn) a776 -> {
					double j41u = J.dbl(a776, 0);
					return (Object) (1.75 + (j41u * 0.27) + 0.2);
				}).concat(Arr.of(4.05));
				}
				if (J.same(((String) (o41q.get("blade"))), "jaws")) {
					return Arr.of(SW.n(0.0) + 0.3, SW.n(1.0) + 0.3, SW.n(2.0) + 0.3);
				}
				return SW.map((Fn) a778 -> {
					double s41v = J.dbl(a778, 0);
					double n41w = J.dbl(a778, 1);
					Arr q777 = (Arr) (Kit.polar(f41r, Kit.AIM));
					double a41x = q777.n(0);
					double dir41y = (J.t(n41w % 2.0) ? -1.0 : 1.0);
					double u41z = (((dir41y * (a41x + (Kit.PI / 2.0))) / Kit.TAU) % 1.0 + 1.0) % 1.0;
					return (Object) (s41v + 0.08 + ((u41z * DUR) * 0.75));
				});
			});
		}, "cast", (Fn) a815 -> {
			Cuboids g420 = ((Cuboids) (J.arg(a815, 0)));
			double t421 = J.dbl(a815, 1);
			Obj env422 = ((Obj) (J.arg(a815, 2)));
			double k423 = J.dbl(a815, 3);
			Obj o424 = ((Obj) (J.arg(a815, 4)));
			Arr F0425 = ((Arr) (J.arg(a815, 5)));
			Obj cam426 = ((Obj) (J.arg(a815, 6)));
			boolean yes427 = won(o424);
			Arr F428 = (yes427 ? F0425 : J.FOES);
			Arr R429 = Kit.pal("blood");
			double S42a = Math.sqrt(J.SZ);
			double X42b = Kit.AIM.n(0.0);
			double Z42c = Kit.AIM.n(1.0);
			double r42d = RAD.n(k423) * S42a;
			double dt42e = t421 - TF;
			double pr42f = (J.out(Kit.seg(t421, 0.4, 1.5)) * r42d) * 0.92;
			double drain42g = J.io(Kit.seg(t421, TF - 0.1, TF + 0.7));
			double H42h = 1.35;
			double sw42i = 0.0;
			Arr q781 = SW;
			for (int i782 = 0; i782 < q781.size(); i782++) {
				double s42j = q781.n(i782);
				if ((t421 > s42j && t421 < s42j + 0.5)) {
					sw42i = 1.0 - ((t421 - s42j) / 0.5);
				}
			}
			Kit.pool(g420, X42b, Z42c, pr42f * (1.0 - drain42g), R429, t421, 1.0, 1.0);
			if (t421 < 0.55) {
				Arr A42k = Kit.tipOf(CZ);
				{
					double i42l = 0.0;
					for (; i42l < 7.0; i42l++) {
						double u42m = (t421 - 0.12 - (i42l * 0.035)) / 0.3;
						if ((u42m > 0.0 && u42m < 1.0)) {
							Kit.mote(g420, Kit.lerp(-0.4, X42b, u42m), Kit.lerp(1.6, 0.05, u42m * u42m) + (Math.sin(u42m * Kit.PI) * 0.8), Kit.lerp(CZ - 0.8, Z42c, u42m), 0.24 - (i42l * 0.02), Kit.hue(R429, i42l * 0.1), Double.NaN, (Mat) null);
						}
					}
				}
			}
			if ((t421 > 0.8 && drain42g < 1.0)) {
				{
					double i42n = 0.0;
					for (; i42n < Kit.nn(14.0 + (k423 * 12.0)); i42n++) {
						double a42o = i42n * 2.4;
						double d42p = (pr42f * Math.sqrt(J.rnd(i42n))) * (1.0 - drain42g);
						double v42q = (t421 * (0.8 + (J.rnd(i42n) * 0.6)) + J.rnd(i42n + 3.0)) % 1.0;
						double y42r = Math.sin(v42q * Kit.PI) * (0.4 + (J.rnd(i42n + 5.0) * (0.7 + (k423 * 0.25))));
						Kit.mote(g420, X42b + (Math.cos(a42o) * d42p), y42r, Z42c + (Math.sin(a42o) * d42p), 0.16 * (1.0 - (v42q * 0.5)), Kit.hue(R429, 0.15 + (v42q * 0.5)), Double.NaN, (Mat) null);
						if (((k423 > 1.0 && i42n % 5.0 == 0.0) && y42r > 0.3)) {
							Kit.glowRod(g420, Arr.of(X42b + (Math.cos(a42o) * d42p), 0.03, Z42c + (Math.sin(a42o) * d42p)), Arr.of(X42b + (Math.cos(a42o) * d42p), y42r, Z42c + (Math.sin(a42o) * d42p)), 0.06, R429, 0.5, Kit.xc(0.8));
						}
					}
				}
			}
			if (J.same(((String) (o424.get("blade"))), "scythe")) {
				double on42s = J.back(Kit.seg(t421, 0.95, 1.5), 1.3);
				double off42t = J.in_(Kit.seg(t421, SW.n(2.0) + 0.55, SW.n(2.0) + 0.95));
				double n42u = (t421 < SW.n(1.0) - 0.25 ? 0.0 : (t421 < SW.n(2.0) - 0.25 ? 1.0 : 2.0));
				double dir42v = (J.t(n42u % 2.0) ? -1.0 : 1.0);
				double q42w = t421 - SW.n(n42u);
				double u42x = (q42w < 0.0 ? (-0.13) * J.io(Kit.seg(q42w, -0.35, -0.03)) : J.io(Kit.c01(q42w / DUR)));
				Arr q783 = (Arr) (((Arr) (plane.at(n42u))));
				double rx42y = q783.n(0);
				double rz42z = q783.n(1);
				double h430 = Kit.lerp(-1.2, H42h + (n42u == 2.0 ? 0.5 : 0.0) + (q42w < 0.0 ? 0.5 * Kit.seg(q42w, -0.4, 0.0) : 0.0), on42s);
				Fn draw433 = (Fn) a784 -> {
				double v431 = J.dbl(a784, 0);
				double c432 = J.dbl(a784, 1);
				g420.push().t(X42b, h430, Z42c).rx(rx42y).rz(rz42z);
				if (dir42v < 0.0) {
					g420.sc(-1.0, 1.0, 1.0);
				}
				reaper(g420, r42d * 0.96, R429, c432, t421, k423, (-Kit.PI) / 2.0 + ((v431 * Kit.TAU) * 1.04));
				g420.d--;
				return null;
			};
				if ((on42s > 0.0 && off42t < 1.0)) {
					if ((q42w > 0.0 && q42w < DUR + 0.25)) {
						{
							double j434 = 1.0;
							for (; j434 <= Math.floor((3.0 + k423) * J.TRAIL + .5); j434++) {
								double v435 = J.io(Kit.c01((q42w - (j434 * 0.035)) / DUR));
								if (v435 < u42x) {
									g420.push().t(X42b, h430, Z42c).rx(rx42y).rz(rz42z);
									if (dir42v < 0.0) {
										g420.sc(-1.0, 1.0, 1.0);
									}
									{
										double i436 = 0.0;
										for (; i436 < 14.0; i436++) {
											double a437 = (-Kit.PI) / 2.0 + ((v435 * Kit.TAU) * 1.04) - (i436 * 0.11);
											Arr q785 = Arr.of(0.95, 0.82, 0.7);
											for (int i786 = 0; i786 < q785.size(); i786++) {
												double m438 = q785.n(i786);
												g420.push().ry(-a437).t(r42d * m438, 0.0, 0.0);
												Kit.cell(g420, 0.0, 0.0, 0.0, 0.14, 0.05, r42d * 0.12, Kit.hue(R429, 0.15 + (j434 * 0.12)), 0.8 - (j434 * 0.11), Double.NaN);
												g420.d--;
											}
										}
									}
									g420.d--;
								}
							}
						}
					}
					J.call(draw433, (Object) u42x, (Object) (1.0 - off42t));
					if (((k423 == 3.0 && n42u == 2.0) && q42w > 0.1)) {
						J.call(draw433, (Object) (J.io(Kit.c01((q42w - 0.1) / DUR)) - 0.5), (Object) (Kit.xc(0.55) * (1.0 - off42t)));
					}
				}
				if ((on42s > 0.5 && off42t < 0.5)) {
					double a439 = dir42v * ((-Kit.PI) / 2.0 + ((u42x * Kit.TAU) * 1.04) - 2.1) + (dir42v < 0.0 ? Kit.PI : 0.0);
					Arr tip43a = Arr.of(X42b + ((Math.cos(a439) * r42d) * 0.8), h430, Z42c + ((Math.sin(a439) * r42d) * 0.8));
					Arr A43b = Arr.of(X42b, 0.05, Z42c);
					{
						double j43c = 1.0;
						for (; j43c <= 9.0; j43c++) {
							double v43d = j43c / 9.0;
							Arr e43e = Arr.of(Kit.lerp(X42b, tip43a.n(0.0), Math.pow(v43d, 1.4)), Kit.lerp(0.05, tip43a.n(1.0), Math.sin((v43d * Kit.PI) / 2.0)) + (Math.sin(v43d * Kit.PI) * 0.6), Kit.lerp(Z42c, tip43a.n(2.0), Math.pow(v43d, 1.4)));
							Kit.glowRod(g420, A43b, e43e, 0.16 * S42a, R429, 0.45 + ((j43c % 2.0) * 0.15), 1.0 - off42t);
							A43b = e43e;
						}
					}
				}
				SW.forEach((Fn) a787 -> {
				double s43f = J.dbl(a787, 0);
				double m43g = J.dbl(a787, 1);
				double e43h = t421 - s43f;
				if ((e43h < 0.05 || e43h > 1.3)) {
					return null;
				}
				double N43i = Kit.nn(16.0 + (k423 * 14.0));
				{
					double i43j = 0.0;
					for (; i43j < N43i; i43j++) {
						double a043k = i43j / N43i;
						double s043l = 0.06 + ((a043k * DUR) * 0.8);
						double v43m = e43h - s043l;
						if (v43m < 0.0) {
							continue;
						}
						double a43n = (J.t(m43g % 2.0) ? -1.0 : 1.0) * (a043k * Kit.TAU) - (Kit.PI / 2.0);
						double hang43o = (k423 > 1.0 ? Math.max(0.0, v43m - 0.35) : v43m);
						double d43p = r42d * (0.9 + (J.out(Kit.c01(v43m * 3.0)) * (0.12 + (J.rnd(i43j) * 0.3))));
						double y43q = H42h + (Math.sin(a043k * 9.0 + m43g) * 0.4) + ((J.rnd(i43j + 3.0) * 0.7) * Kit.c01(v43m * 4.0)) - ((hang43o * hang43o) * 7.0);
						if (y43q > 0.06) {
							Kit.mote(g420, X42b + (Math.cos(a43n) * d43p), y43q, Z42c + (Math.sin(a43n) * d43p), 0.18 * Kit.rr(i43j, 0.6, 1.2), Kit.hue(R429, 0.1 + (J.rnd(i43j + 7.0) * 0.4)), Double.NaN, (Mat) null);
						}
					}
				}
				return null;
			});
			}
			if (J.same(((String) (o424.get("blade"))), "swords")) {
				{
					double j43r = 0.0;
					for (; j43r < 7.0; j43r++) {
						double lead43s = j43r % F428.size();
						Arr f43t = ((Arr) (F428.at(lead43s)));
						double s043u = 1.0 + (j43r * 0.07);
						double up43v = J.back(Kit.seg(t421, s043u, s043u + 0.45));
						double h43w = 1.75 + (j43r * 0.27);
						double u43x = J.in2(Kit.seg(t421, h43w, h43w + 0.2));
						double out43y = J.in_(Kit.seg(t421, 4.0, 4.3));
						double a43z = (j43r / 7.0) * Kit.TAU + ((t421 * 0.7) * (1.0 - u43x));
						double L440 = (1.7 + (k423 * 0.42)) * S42a;
						Arr P0441 = Arr.of(X42b + ((Math.cos(a43z) * r42d) * 0.55), (3.1 + (k423 * 0.35) + (Math.sin(t421 * 2.0 + j43r) * 0.12)) * up43v, Z42c + ((Math.sin(a43z) * r42d) * 0.55));
						double ox442 = (j43r > 4.0 ? 0.5 : 0.0);
						Arr p443 = Arr.of(Kit.lerp(P0441.n(0.0), f43t.n(0.0) + ox442, u43x), Kit.lerp(P0441.n(1.0), L440 * 0.42, u43x), Kit.lerp(P0441.n(2.0), f43t.n(1.0) + 0.1, u43x));
						if ((up43v <= 0.0 || out43y >= 1.0)) {
							continue;
						}
						g420.push().t(p443.n(0.0), p443.n(1.0), p443.n(2.0)).ry((t421 * 1.5) * (1.0 - u43x) + j43r).rx((1.0 - u43x) * 0.2 + 0.12);
						double w444 = 0.2 + (k423 * 0.035);
						{
							double i445 = 0.0;
							for (; i445 < 9.0; i445++) {
								double v446 = i445 / 9.0;
								double tp447 = (v446 > 0.75 ? 1.0 - ((v446 - 0.75) * 3.0) : 1.0);
								Kit.cell(g420, 0.0, L440 * (0.3 - (v446 * 0.72)), 0.0, (w444 * tp447) * S42a, L440 * 0.085, 0.09, Kit.hue(R429, 0.38 + ((i445 % 2.0) * 0.12)), 1.0 - out43y, Double.NaN);
								Kit.cell(g420, ((w444 * 0.42) * tp447) * S42a, L440 * (0.3 - (v446 * 0.72)), 0.0, 0.07, L440 * 0.085, 0.1, ((Arr) (R429.at((J.t(i445 % 3.0) ? 1.0 : 0.0)))), 1.0 - out43y, 1.0);
							}
						}
						Kit.cell(g420, 0.0, L440 * 0.37, 0.0, (w444 * 3.0) * S42a, 0.12, 0.14, ((Arr) (R429.at(1.0))), 1.0 - out43y, 1.0);
						Kit.cell(g420, 0.0, L440 * 0.47, 0.0, 0.12, L440 * 0.16, 0.12, Kit.hue(R429, 0.65), 1.0 - out43y, Double.NaN);
						Kit.cell(g420, 0.0, L440 * 0.57, 0.0, 0.22, 0.2, 0.2, ((Arr) (R429.at(1.0))), 1.0 - out43y, 1.0);
						if (k423 > 1.0) {
							{
								double i448 = 0.0;
								for (; i448 < 3.0; i448++) {
									double v449 = (t421 * 1.6 + (i448 / 3.0) + (j43r * 0.2)) % 1.0;
									Kit.mote(g420, 0.0, L440 * (-0.4 - (v449 * 0.5)), 0.0, 0.11 * (1.0 - v449), ((Arr) (R429.at(1.0))), Kit.xc(1.0), (Mat) null);
								}
							}
						}
						g420.d--;
						if ((u43x > 0.0 && u43x < 1.0)) {
							{
								double i44a = 1.0;
								for (; i44a < 5.0; i44a++) {
									Kit.mote(g420, p443.n(0.0), p443.n(1.0) + (i44a * 0.4), p443.n(2.0), 0.2 - (i44a * 0.03), Kit.hue(R429, i44a * 0.15), Double.NaN, (Mat) null);
								}
							}
						}
						if (yes427) {
							Kit.burst(g420, f43t.n(0.0) + ox442, 0.3, f43t.n(1.0), t421 - h43w - 0.2, 0.42, 9.0 + (k423 * 4.0), 1.2, 0.18, R429, j43r * 9.0, 0.7);
						}
						double e44b = t421 - h43w - 0.2;
						if ((e44b > 0.0 && e44b < 0.45)) {
							Kit.ring(g420, f43t.n(0.0) + ox442, f43t.n(1.0), (J.out(e44b / 0.45) * 1.3) * S42a, 14.0, 0.1, R429, e44b, 1.0 - (e44b / 0.45), Double.NaN, Double.NaN, Double.NaN);
						}
					}
				}
			}
			if (((yes427 && J.same(((String) (o424.get("blade"))), "swords")) && t421 > 4.05)) {
				F428.forEach((Fn) a788 -> {
				Arr f44c = ((Arr) (J.arg(a788, 0)));
				double i44d = J.dbl(a788, 1);
				Kit.burst(g420, f44c.n(0.0), 1.0, f44c.n(1.0), t421 - 4.05, 0.5, 12.0 + (k423 * 5.0), 1.5, 0.2, R429, i44d * 21.0, 0.7);
				return null;
			});
			}
			if (J.same(((String) (o424.get("blade"))), "jaws")) {
				double on44e = J.back(Kit.seg(t421, 0.95, 1.5), 1.2);
				double off44f = J.in_(Kit.seg(t421, SW.n(2.0) + 0.55, SW.n(2.0) + 0.95));
				double open44g = 0.55 + (0.12 * Math.sin(t421 * 3.0));
				Arr q789 = SW;
				for (int i790 = 0; i790 < q789.size(); i790++) {
					double s44h = q789.n(i790);
					double q44i = t421 - s44h;
					if ((q44i > -0.4 && q44i < 0.55)) {
						open44g = (q44i < 0.16 ? Kit.lerp(open44g, 1.0, J.io(Kit.seg(q44i, -0.4, -0.05))) : open44g);
					}
					if ((q44i > 0.12 && q44i < 0.55)) {
						open44g = (q44i < 0.3 ? Kit.lerp(1.0, 0.0, J.in_(Kit.seg(q44i, 0.12, 0.3))) : Kit.lerp(0.0, 0.55, J.io(Kit.seg(q44i, 0.36, 0.55))));
					}
				}
				double rj44j = r42d * 0.72;
				double T44k = 11.0 + (k423 * 2.0);
				if ((on44e > 0.0 && off44f < 1.0)) {
					Arr q791 = Arr.of(-1.0, 1.0);
					for (int i792 = 0; i792 < q791.size(); i792++) {
						double s44l = q791.n(i792);
						g420.push().t(X42b, 0.12 - (1.6 * (1.0 - on44e)), Z42c).rx((-s44l) * (Kit.PI / 2.0 - (open44g * 1.25)));
						{
							double i44m = 0.0;
							for (; i44m <= T44k; i44m++) {
								double a44n = (i44m / T44k) * Kit.PI;
								Arr p44o = Arr.of(Math.cos(a44n) * rj44j, 0.0, (s44l * Math.sin(a44n)) * rj44j);
								Arr e44p = Arr.of(Math.cos(((i44m + 1.0) / T44k) * Kit.PI) * rj44j, 0.0, (s44l * Math.sin(((i44m + 1.0) / T44k) * Kit.PI)) * rj44j);
								if (i44m < T44k) {
									Kit.glowRod(g420, p44o, e44p, 0.36 * S42a, R429, 0.55, 1.0 - off44f);
									Kit.glowRod(g420, Arr.of(p44o.n(0.0) * 1.07, -0.12, p44o.n(2.0) * 1.07), Arr.of(e44p.n(0.0) * 1.07, -0.12, e44p.n(2.0) * 1.07), 0.26 * S42a, R429, 0.75, 1.0 - off44f);
									Kit.glowRod(g420, Arr.of(p44o.n(0.0) * 0.93, 0.1, p44o.n(2.0) * 0.93), Arr.of(e44p.n(0.0) * 0.93, 0.1, e44p.n(2.0) * 0.93), 0.1, R429, 0.15, 1.0 - off44f);
								}
								if ((i44m > 0.0 && i44m < T44k)) {
									double L44q = ((0.62 + (k423 * 0.16)) * S42a) * (J.t(i44m % 2.0) ? 1.0 : 1.4);
									{
										double j44r = 0.0;
										for (; j44r < 4.0; j44r++) {
											Kit.cell(g420, p44o.n(0.0) * (0.95 - (j44r * 0.035)), 0.2 + ((j44r * L44q) * 0.26), p44o.n(2.0) * (0.95 - (j44r * 0.035)), (0.27 * (1.0 - (j44r * 0.2))) * S42a, L44q * 0.28, (0.27 * (1.0 - (j44r * 0.2))) * S42a, (j44r > 2.0 ? ((Arr) (R429.at(0.0))) : Kit.hue(R429, 0.3 - (j44r * 0.08))), 1.0 - off44f, 1.0);
										}
									}
								}
							}
						}
						if (k423 > 1.0) {
							{
								double i44s = 0.0;
								for (; i44s < 9.0; i44s++) {
									double a44t = ((i44s + 0.5) / 9.0) * Kit.PI;
									Kit.glowRod(g420, Arr.of((Math.cos(a44t) * rj44j) * 1.05, -0.1, ((s44l * Math.sin(a44t)) * rj44j) * 1.05), Arr.of((Math.cos(a44t) * rj44j) * (1.3 + (0.1 * Math.sin(t421 * 6.0 + i44s))), -0.45, ((s44l * Math.sin(a44t)) * rj44j) * 1.3), 0.12, R429, 0.4, Kit.xc(1.0 - off44f));
								}
							}
						}
						g420.d--;
					}
				}
				SW.forEach((Fn) a793 -> {
				double s44u = J.dbl(a793, 0);
				double n44v = J.dbl(a793, 1);
				double e44w = t421 - s44u - 0.3;
				Kit.burst(g420, X42b, 1.6, Z42c, e44w, 0.5, 16.0 + (k423 * 8.0), 2.0 + (k423 * 0.4), 0.24, R429, n44v * 31.0, 0.4);
				if ((e44w > 0.0 && e44w < 0.6)) {
					g420.push().t(X42b, 0.08, Z42c);
					Kit.hoop(g420, (J.out(e44w / 0.6) * r42d) * 1.25, 0.17, R429, e44w, 1.0 - (e44w / 0.6), (Obj) null);
					g420.d--;
				}
				return null;
			});
			}
			if ((yes427 && J.same(((String) (o424.get("blade"))), "scythe"))) {
				SW.forEach((Fn) a796 -> {
				double s44x = J.dbl(a796, 0);
				double n44y = J.dbl(a796, 1);
				F428.forEach((Fn) a795 -> {
					Arr f44z = ((Arr) (J.arg(a795, 0)));
					double i450 = J.dbl(a795, 1);
					double h451 = ((Arr) (((Arr) (J.call(J.get(J.spell("red-harvest"), "hits"), (Object) k423, F428, o424))).at(i450))).n(n44y);
					double e452 = t421 - h451;
					Kit.burst(g420, f44z.n(0.0), 1.2, f44z.n(1.0), e452, 0.4, 9.0 + (k423 * 4.0), 1.1, 0.19, R429, i450 * 9.0 + (n44y * 40.0), 0.5);
					return null;
				});
				return null;
			});
			}
			Arr HIT458 = (yes427 ? ((Arr) (J.call(J.get(J.spell("red-harvest"), "hits"), (Object) k423, F428, o424))).flatMap((Fn) a798 -> {
				Arr h453 = ((Arr) (J.arg(a798, 0)));
				double i454 = J.dbl(a798, 1);
				return h453.map((Fn) a797 -> {
					double x455 = J.dbl(a797, 0);
					return Arr.of(x455, i454);
				});
			}).sort((Fn) a799 -> {
				Arr x456 = ((Arr) (J.arg(a799, 0)));
				Arr y457 = ((Arr) (J.arg(a799, 1)));
				return (Object) (x456.n(0.0) - y457.n(0.0));
			}) : new Arr());
			double part459 = (J.t(HIT458.size()) ? TAKE.n(k423) / HIT458.size() : 0.0);
			double stored45c = J.num(HIT458.reduce((Fn) a801 -> {
				double v45a = J.dbl(a801, 0);
				Arr q800 = (Arr) (J.arg(a801, 1));
				double x45b = q800.n(0);
				return (Object) (v45a + (part459 * J.out(Kit.seg(t421, x45b + 0.25, x45b + 0.5))));
			}, (Object) (0.0))) * (t421 < TB ? 1.0 : 0.0);
			double full45d = (J.t(HIT458.size()) ? TAKE.n(k423) * J.out(Kit.seg(t421, TB, TB + 0.3)) : 0.0);
			HIT458.forEach((Fn) a803 -> {
				Arr q802 = (Arr) (J.arg(a803, 0));
				double x45e = q802.n(0);
				double j45f = q802.n(1);
				double i45g = J.dbl(a803, 1);
				double u45h = (t421 - x45e) / 0.5;
				if ((u45h <= 0.0 || u45h >= 1.0)) {
					return null;
				}
				Arr f45i = ((Arr) (F428.at(j45f)));
				double e45j = J.io(u45h);
				{
					double q45k = 0.0;
					for (; q45k < 2.0 + k423; q45k++) {
						double v45l = Kit.c01(e45j - (q45k * 0.06));
						double a45m = i45g * 2.4 + q45k;
						Kit.mote(g420, Kit.lerp(f45i.n(0.0), 0.0, v45l) + ((Math.sin(v45l * Kit.PI) * Math.cos(a45m)) * 1.2), Kit.lerp(1.3, 1.3, v45l) + (Math.sin(v45l * Kit.PI) * (1.4 + (Math.sin(a45m) * 0.4))), Kit.lerp(f45i.n(1.0), CZ - 0.3, v45l), 0.2 - (q45k * 0.02), Kit.hue(R429, q45k * 0.14), Double.NaN, (Mat) null);
					}
				}
				return null;
			});
			if (stored45c > 0.0) {
				double m45n = Math.floor((stored45c / TAKE.n(k423)) * (12.0 + (k423 * 7.0)) + .5);
				double tight45o = J.in2(Kit.seg(t421, TB - 0.3, TB));
				{
					double i45p = 0.0;
					for (; i45p < m45n; i45p++) {
						double a45q = i45p * 2.4 + (t421 * (2.2 + ((i45p % 3.0) * 0.5)));
						double d45r = ((0.8 + ((i45p % 4.0) * 0.13)) * S42a) * (1.0 - (tight45o * 0.8));
						double y45s = 1.25 + ((Math.sin(i45p * 1.7 + (t421 * 1.6)) * 0.55) * (1.0 - tight45o));
						Kit.mote(g420, Math.cos(a45q) * d45r, y45s, CZ + (Math.sin(a45q) * d45r), 0.13 + ((i45p % 3.0) * 0.03), Kit.hue(R429, 0.1 + ((i45p % 5.0) * 0.14)), Double.NaN, (Mat) null);
					}
				}
				if (t421 > TB - 0.5) {
				}
			}
			if ((dt42e > -0.1 && dt42e < 1.2)) {
				double N45t = Kit.nn(26.0 + (k423 * 28.0));
				{
					double i45u = 0.0;
					for (; i45u < N45t; i45u++) {
						double u45v = (dt42e - (J.rnd(i45u) * 0.3)) / 0.52;
						double a45w = i45u * 2.4;
						double d45x = (r42d * 0.85) * Math.sqrt(J.rnd(i45u + 3.0));
						if ((u45v < 0.0 || u45v > 1.0)) {
							continue;
						}
						if (yes427) {
							double e45y = J.io(u45v);
							double sp45z = ((1.0 - u45v) * 1.2) * Math.sin(i45u);
							Kit.mote(g420, Kit.lerp(X42b + (Math.cos(a45w) * d45x), 0.0, e45y) + (sp45z * Math.sin(u45v * Kit.PI)), Kit.lerp(0.08, 1.4, e45y) + (Math.sin(u45v * Kit.PI) * 1.4), Kit.lerp(Z42c + (Math.sin(a45w) * d45x), CZ, e45y) + ((Math.cos(i45u) * Math.sin(u45v * Kit.PI)) * 0.8), 0.19 * (1.0 - (u45v * 0.4)), Kit.hue(R429, 0.1 + (J.rnd(i45u + 5.0) * 0.45)), Double.NaN, (Mat) null);
						} else {
							Kit.mote(g420, X42b + (Math.cos(a45w) * d45x), 0.1 + (0.25 * Math.sin(u45v * Kit.PI)), Z42c + (Math.sin(a45w) * d45x), 0.15 * (1.0 - u45v), Kit.hue(R429, 0.5 + (u45v * 0.4)), 1.0 - (u45v * 0.5), (Mat) null);
						}
					}
				}
			}
			double wd460 = t421 - TB;
			double wOn461 = (yes427 ? J.back(Kit.seg(wd460, 0.0, 0.4), 1.5) * (1.0 - J.in_(Kit.seg(t421, TL, TL + 0.55))) : 0.0);
			double up462 = (yes427 ? J.io(Kit.seg(wd460, 0.05, 0.6)) * (1.0 - J.io(Kit.seg(t421, TL, TL + 0.55))) : 0.0);
			double rise463 = up462 * (1.0 + (k423 * 0.22)) + ((Math.sin(t421 * 2.2) * 0.07) * up462);
			if ((yes427 && wOn461 > 0.02)) {
				double fl464 = (Math.sin(t421 * 4.6) * 0.26) * Kit.seg(wd460, 0.3, 0.7);
				double FN465 = 6.0 + (k423 * 2.0);
				double ln466 = ((1.75 + (k423 * 0.6)) * S42a) * wOn461;
				g420.push().t(0.0, 1.55 + rise463, CZ + 0.3);
				Arr q804 = Arr.of(-1.0, 1.0);
				for (int i805 = 0; i805 < q804.size(); i805++) {
					double s467 = q804.n(i805);
					g420.push().ry(s467 * (0.3 + (fl464 * 0.8)));
					{
						double i468 = 0.0;
						for (; i468 < FN465; i468++) {
							double u469 = i468 / (FN465 - 1.0);
							double a46a = 1.3 - (u469 * 2.0);
							double L46b = ln466 * (1.0 - (Math.abs(u469 - 0.3) * 0.55));
							Fn at46e = (Fn) a806 -> {
				double v46c = J.dbl(a806, 0);
				double b46d = a46a - ((v46c * v46c) * 0.55);
				return Arr.of(s467 * (0.12 + ((Math.cos(b46d) * L46b) * v46c)), (Math.sin(b46d) * L46b) * v46c, v46c * 0.25);
			};
							Arr tip46f = ((Arr) (J.call(at46e, (Object) (1.0))));
							if (J.same(((String) (o424.get("wing"))), "blade")) {
								Arr A46g = ((Arr) (J.call(at46e, (Object) (0.0))));
								{
									double j46h = 1.0;
									for (; j46h <= 5.0; j46h++) {
										double v46i = j46h / 5.0;
										Arr e46j = ((Arr) (J.call(at46e, (Object) v46i)));
										Kit.glowRod(g420, A46g, e46j, (j46h < 5.0 ? 0.13 + (v46i * 0.13) : 0.1) * S42a, R429, (j46h > 4.0 ? 0.02 : 0.5 - (v46i * 0.1)), Double.NaN);
										Kit.glowRod(g420, Arr.of(A46g.n(0.0), A46g.n(1.0) + 0.07, A46g.n(2.0) + 0.04), Arr.of(e46j.n(0.0), e46j.n(1.0) + 0.07, e46j.n(2.0) + 0.04), 0.06, R429, 0.05, Double.NaN);
										A46g = e46j;
									}
								}
							} else if (J.same(((String) (o424.get("wing"))), "veil")) {
								Arr A46k = ((Arr) (J.call(at46e, (Object) (0.0))));
								{
									double j46l = 1.0;
									for (; j46l <= 7.0; j46l++) {
										double v46m = j46l / 7.0;
										Arr e46n = ((Arr) (J.call(at46e, (Object) v46m)));
										Kit.glowRod(g420, A46k, e46n, 0.1 * S42a, R429, 0.1 + (v46m * 0.2), Double.NaN);
										if ((i468 % 2.0 == 0.0 || j46l > 4.0)) {
											double D46o = (((0.35 + (v46m * 0.9)) * (1.0 + (0.3 * Math.sin(t421 * 5.0 + i468 + j46l)))) * S42a) * wOn461;
											Kit.cell(g420, e46n.n(0.0), e46n.n(1.0) - (D46o / 2.0), e46n.n(2.0), 0.16 * S42a, D46o, 0.05, Kit.hue(R429, 0.35 + (v46m * 0.3)), 0.6, Double.NaN);
										}
										A46k = e46n;
									}
								}
								double dr46p = (t421 * 1.4 + (i468 * 0.31)) % 1.0;
								Kit.cell(g420, tip46f.n(0.0), tip46f.n(1.0) - 0.4 - (dr46p * 1.8), tip46f.n(2.0), 0.08, 0.24 * (1.0 - dr46p), 0.08, ((Arr) (R429.at(1.0))), 1.0 - dr46p, 1.0);
							} else {
								Arr A46q = ((Arr) (J.call(at46e, (Object) (0.0))));
								{
									double j46r = 1.0;
									for (; j46r <= 7.0; j46r++) {
										double v46s = j46r / 7.0;
										Arr e46t = ((Arr) (J.call(at46e, (Object) v46s)));
										Kit.glowRod(g420, A46q, e46t, (0.24 - (v46s * 0.13)) * S42a, R429, (j46r > 6.0 ? 0.02 : 0.2 + (u469 * 0.25) + (v46s * 0.3)), Double.NaN);
										if (((k423 > 0.0 && j46r > 1.0) && j46r < 7.0)) {
											Arr q807 = Arr.of(-1.0, 1.0);
											for (int i808 = 0; i808 < q807.size(); i808++) {
												double q46u = q807.n(i808);
												Kit.glowRod(g420, e46t, Arr.of(e46t.n(0.0) + ((s467 * 0.14) * S42a), e46t.n(1.0) + ((q46u * 0.16 - 0.06) * S42a), e46t.n(2.0) + 0.06), 0.07, R429, 0.35 + (v46s * 0.3), Double.NaN);
											}
										}
										A46q = e46t;
									}
								}
								double dr46v = (t421 * 1.5 + (i468 * 0.31)) % 1.0;
								Kit.mote(g420, tip46f.n(0.0), tip46f.n(1.0) - (dr46v * 1.2), tip46f.n(2.0), 0.12 * (1.0 - dr46v), ((Arr) (R429.at(1.0))), Double.NaN, (Mat) null);
							}
						}
					}
					g420.d--;
				}
				g420.d--;
				double sh46w = Kit.seg(wd460, 0.15, 0.5) * (1.0 - Kit.seg(t421, TL - 0.05, TL + 0.3));
				double rs46x = SHELL * S42a;
				if (sh46w > 0.05) {
					g420.push().t(0.0, 1.05 + rise463, CZ);
					{
						double q46y = 0.0;
						for (; q46y < (2.0 + ((k423 > 1.0) ? 1.0 : 0.0)); q46y++) {
							g420.push().ry(q46y * 1.1 + (t421 * 0.5)).rx(0.5 + (q46y * 0.95));
							Kit.hoop(g420, rs46x * (1.0 + (q46y * 0.03)), 0.06, R429, 0.1 + (q46y * 0.15), sh46w * 0.85, J.obj("gap", (Object) (4.0), "spin", (Object) (t421 * (J.t(q46y % 2.0) ? -1.6 : 1.3)), "step", (Object) (0.24)));
							g420.d--;
						}
					}
					{
						double i46z = 0.0;
						for (; i46z < 16.0 + (k423 * 8.0); i46z++) {
							double y470 = 1.0 - ((2.0 * (i46z + 0.5)) / (16.0 + (k423 * 8.0)));
							double w471 = Math.sqrt(1.0 - (y470 * y470));
							double a472 = i46z * 2.399 + (t421 * 0.4);
							if ((i46z + Math.floor(t421 * 5.0)) % 4.0 == 0.0) {
								g420.push().t((Math.cos(a472) * w471) * rs46x, y470 * rs46x, (Math.sin(a472) * w471) * rs46x).ry(Kit.PI / 2.0 - a472);
								Kit.cell(g420, 0.0, 0.0, 0.0, 0.3, 0.3, 0.05, Kit.hue(R429, 0.2), sh46w * 0.5, 1.0);
								g420.d--;
							}
						}
					}
					g420.d--;
				}
				SHOTS.forEach((Fn) a809 -> {
				double s473 = J.dbl(a809, 0);
				double i474 = J.dbl(a809, 1);
				Arr f475 = ((Arr) (F428.at(Arr.of(4.0, 1.0, 2.0).n(i474))));
				Arr c476 = Arr.of(0.0, 1.05 + (1.0 + (k423 * 0.22)), CZ);
				double D477 = J.hypot(f475.n(0.0), 1.3 - c476.n(1.0), f475.n(1.0) - CZ);
				Arr dir478 = Arr.of((f475.n(0.0) - c476.n(0.0)) / D477, (1.3 - c476.n(1.0)) / D477, (f475.n(1.0) - CZ) / D477);
				Arr stop479 = Arr.of(c476.n(0.0) + (dir478.n(0.0) * rs46x), c476.n(1.0) + (dir478.n(1.0) * rs46x), c476.n(2.0) + (dir478.n(2.0) * rs46x));
				double q47a = t421 - s473;
				double u47b = 1.0 + (q47a / 0.42);
				if ((u47b > 0.0 && u47b < 1.0)) {
					Arr p47c = Arr.of(Kit.lerp(f475.n(0.0), stop479.n(0.0), u47b), Kit.lerp(1.3, stop479.n(1.0), u47b) + (Math.sin(u47b * Kit.PI) * 0.5), Kit.lerp(f475.n(1.0), stop479.n(2.0), u47b));
					Kit.facing(g420, p47c, stop479);
					g420.b(Mat.of("oak"), 0.0, 0.0, 0.0, 0.09, 0.09, 0.75, Look.NONE).b(Mat.of("iron"), 0.0, 0.0, 0.44, 0.17, 0.17, 0.2, Look.NONE).b(Mat.of("straw"), 0.0, 0.0, -0.36, 0.22, 0.22, 0.16, Look.NONE);
					g420.d--;
				}
				if ((q47a > 0.0 && q47a < 0.5)) {
					Kit.facing(g420, stop479, c476);
					g420.rx(Kit.PI / 2.0);
					Kit.hoop(g420, (0.12 + (J.out(q47a * 2.0) * 0.75)) * S42a, 0.1, R429, q47a, 1.0 - (q47a * 2.0), J.obj("step", (Object) (0.16)));
					Kit.hoop(g420, (0.05 + (J.out(q47a * 2.0) * 0.4)) * S42a, 0.08, R429, 0.02, 1.0 - (q47a * 2.0), J.obj("step", (Object) (0.14)));
					g420.d--;
					Kit.burst(g420, stop479.n(0.0), stop479.n(1.0), stop479.n(2.0), q47a, 0.3, 7.0 + (k423 * 2.0), 0.7, 0.13, R429, i474 * 19.0, 0.3);
					{
						double j47d = 0.0;
						for (; j47d < 4.0; j47d++) {
							Kit.chunk(g420, (J.t(j47d) ? Mat.of("oak") : Mat.of("iron")), 0.09, 0.09, 0.2, stop479.n(0.0), stop479.n(1.0), stop479.n(2.0), dir478.n(0.0) * 2.0 + Kit.rr(i474 * 5.0 + j47d, -1.5, 1.5), Kit.rr(j47d + i474, 0.5, 2.5), dir478.n(2.0) * 2.0 + Kit.rr(i474 + (j47d * 3.0), -1.0, 1.0), q47a, i474 * 11.0 + j47d, 0.4, (Obj) null);
						}
					}
				}
				return null;
			});
			}
			if (((yes427 && wd460 > 0.0) && wd460 < 1.7)) {
				Kit.burst(g420, 0.0, 1.4 + rise463, CZ, wd460, 0.5, 20.0 + (k423 * 10.0), 2.0 + (k423 * 0.4), 0.22, R429, 71.0, 0.6);
				if (wd460 < 0.7) {
					Arr q810 = Arr.of(0.0, 0.12, 0.24).slice(0.0, 1.0 + ((k423 > 0.0) ? 1.0 : 0.0) + ((k423 > 2.0) ? 1.0 : 0.0));
					for (int i811 = 0; i811 < q810.size(); i811++) {
						double w47e = q810.n(i811);
						if (wd460 > w47e) {
							g420.push().t(0.0, 0.07 + w47e, CZ);
							Kit.hoop(g420, (J.out((wd460 - w47e) / 0.7) * (2.6 + (k423 * 0.7))) * S42a, 0.15, R429, wd460 - w47e, 1.0 - ((wd460 - w47e) / 0.7), (Obj) null);
							g420.d--;
						}
					}
				}
				g420.push().t(0.0, rise463, 0.0);
				Kit.mend(g420, 0.0, CZ, wd460, 14.0 + (k423 * 6.0), R429, 5.0, 1.25, Double.NaN);
				Kit.mend(g420, 0.0, CZ, wd460 - 0.25, 8.0 + (k423 * 4.0), R429, 45.0, 1.0, Double.NaN);
				g420.d--;
				if (wd460 < 0.3) {
				}
			}
			double was47f = (J.t(HIT458.size()) ? TAKE.n(k423) * J.out(Kit.seg(t421 - 0.45, TB, TB + 0.3)) : 0.0);
			if (t421 > 0.5) {
			}
			double of47g = J.back(Kit.seg(t421, 0.05, 0.3));
			double cd47h = Kit.sm(t421, 0.9, 1.4, 4.0, 4.3);
			double a47i = 0.0;
			Arr q812 = SW.entries();
			for (int i813 = 0; i813 < q812.size(); i813++) {
				Arr q814 = (Arr) (q812.at(i813));
				double n47j = q814.n(0);
				double s47k = q814.n(1);
				double q47l = t421 - s47k;
				if ((q47l > -0.3 && q47l < 0.6)) {
					a47i = (J.t(n47j % 2.0) ? -1.0 : 1.0) * (q47l < 0.0 ? (-0.8) * Kit.seg(q47l, -0.3, 0.0) : Kit.lerp(-0.8, 0.9, J.out(Kit.c01(q47l / 0.3))) * (1.0 - Kit.seg(q47l, 0.35, 0.6)));
				}
			}
			double hug47m = (yes427 ? Kit.sm(t421, TF + 0.2, TB - 0.1, TB, TB + 0.12) : 0.0);
			double op47n = (yes427 ? J.back(Kit.seg(wd460, 0.0, 0.25)) * (1.0 - J.io(Kit.seg(t421, TL, TL + 0.5))) : 0.0);
			double sad47o = (yes427 ? 0.0 : Kit.sm(t421, TF + 0.3, TF + 0.7, 5.6, 5.95));
			return null;
		}));
	}
}
