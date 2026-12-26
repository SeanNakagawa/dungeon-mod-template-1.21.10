package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class BrokenSky {
	static final double CZ = 7.6;
	static final double TB = 1.05;
	static final double TF = 4.5;
	static final Arr RAD = Arr.of(2.2, 3.0, 4.0, 5.8);
	static final Arr SEC = Arr.of(8.0, 10.0, 13.0, 16.0);
	static final Arr RNG = Arr.of(2.0, 3.0, 3.0, 4.0);
	static final Arr HY = Arr.of(4.6, 5.0, 5.5, 6.3);
	static final double TILT = -0.78;

	private BrokenSky() {
	}

	static Arr knot(double i3r7, double j3r8, double k3r9) {
		double n3ra = SEC.n(k3r9);
		double m3rb = RNG.n(k3r9);
		double ii3rc = (i3r7 % n3ra + n3ra) % n3ra;
		double r3rd = (j3r8 == 0.0 ? 0.0 : (Math.pow(j3r8 / m3rb, 0.85) * RAD.n(k3r9)) * (1.0 + ((J.rnd(ii3rc * 7.0 + (j3r8 * 31.0) + 5.0) - 0.5) * 0.34)));
		double a3re = ((ii3rc + ((J.rnd(ii3rc * 3.0 + (j3r8 * 17.0)) - 0.5) * 0.55) + ((j3r8 % 2.0) * 0.3)) / n3ra) * Kit.TAU;
		return Arr.of(Math.cos(a3re) * r3rd, Math.sin(a3re) * r3rd);
	}

	static double gone(double i3rh, double j3rf, double k3rg) {
		return TB + 0.5 + (((1.0 - 0.0) * (j3rf / RNG.n(k3rg))) * 1.1) + (J.rnd(i3rh * 5.0 + (j3rf * 11.0)) * 0.75);
	}

	static double boomLid(double t3vu) {
		return Math.max(0.0, 1.0 - (Math.abs(t3vu - 3.75) * 11.0)) * 0.95 + ((J.in_(Kit.seg(t3vu, TF - 0.12, TF)) * 0.35) * (1.0 - Kit.seg(t3vu, TF + 0.1, TF + 0.3)));
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "broken-sky", "school", "void", "ult", (Object) true, "slot", "Q, ultimate", "dur", (Object) (7.4), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "behind", "label", "Behind it", "list", Arr.all(Arr.all("eye", "An eye"), Arr.all("stars", "Wrong stars"), Arr.all("mirror", "You, upside down"))), J.obj("id", "end", "label", "Finish", "list", Arr.all(Arr.all("swallow", "It swallows them"), Arr.all("shards", "All the glass falls"), Arr.all("blink", "Everything blinks out")))), "cast", (Fn) a739 -> {
			Cuboids g3ri = ((Cuboids) (J.arg(a739, 0)));
			double t3rj = J.dbl(a739, 1);
			Obj env3rk = ((Obj) (J.arg(a739, 2)));
			double k3rl = J.dbl(a739, 3);
			Obj o3rm = ((Obj) (J.arg(a739, 4)));
			Arr F3rn = ((Arr) (J.arg(a739, 5)));
			Obj cam3ro = ((Obj) (J.arg(a739, 6)));
			Arr R3rp = Kit.pal("void");
			double S3rq = Math.sqrt(J.SZ);
			double X3rr = Kit.AIM.n(0.0);
			double Z3rs = Kit.AIM.n(1.0);
			double n3rt = SEC.n(k3rl);
			double m3ru = RNG.n(k3rl);
			double H3rv = HY.n(k3rl) * S3rq;
			double dt3rw = t3rj - TF;
			double mend3rx = J.io(Kit.seg(t3rj, TF + 1.15, TF + 1.75));
			double c3ry = 1.0 - mend3rx;
			double shutF3rz = (J.same(((String) (o3rm.get("end"))), "blink") ? Kit.sm(dt3rw, 0.0, 0.06, 0.4, 0.55) : 0.0);
			if (shutF3rz > 0.0) {
			}
			if ((t3rj > TB && c3ry > 0.0)) {
			}
			Arr A3s0 = Kit.tipOf(CZ);
			Arr top3s1 = Arr.of(X3rr, H3rv, Z3rs - 0.6);
			if ((t3rj > 0.55 && t3rj < TB)) {
				double u3s2 = J.in2(Kit.seg(t3rj, 0.55, TB));
				Kit.comet(g3ri, (Fn) a721 -> {
				double v3s3 = J.dbl(a721, 0);
				return Arr.of(Kit.lerp(A3s0.n(0.0), top3s1.n(0.0), Kit.c01(v3s3)), Kit.lerp(A3s0.n(1.0), top3s1.n(1.0), Kit.c01(v3s3)), Kit.lerp(A3s0.n(2.0), top3s1.n(2.0), Kit.c01(v3s3)));
			}, u3s2, 8.0, 0.05, 0.3, R3rp, J.obj("from", (Object) (0.0), "fray", (Object) (0.06)));
			}
			g3ri.push().t(top3s1.n(0.0), top3s1.n(1.0), top3s1.n(2.0)).rx(TILT).sc(S3rq);
			double cr3s4 = Kit.seg(t3rj, TB, TB + 0.55);
			Fn reach3s6 = (Fn) a722 -> {
				double j3s5 = J.dbl(a722, 0);
				return (Object) (Kit.c01(cr3s4 * (m3ru + 0.6) - j3s5));
			};
			double grid3s7 = (k3rl > 1.0 ? 0.5 : 0.44);
			double open3s8 = J.out(Kit.seg(t3rj, TB, TB + 0.15));
			if ((cr3s4 > 0.0 && c3ry > 0.05)) {
				Fn web3sg = (Fn) a723 -> {
				double i3s9 = J.dbl(a723, 0);
				double j3sa = J.dbl(a723, 1);
				double u3sb = J.num(J.call(reach3s6, (Object) (j3sa - 1.0)));
				if (u3sb <= 0.0) {
					return null;
				}
				Arr a3sc = knot(i3s9, j3sa - 1.0, k3rl);
				Arr b3sd = knot(i3s9, j3sa, k3rl);
				Kit.glowRod(g3ri, Arr.of(a3sc.n(0.0), 0.0, a3sc.n(1.0)), Arr.of(Kit.lerp(a3sc.n(0.0), b3sd.n(0.0), u3sb), 0.0, Kit.lerp(a3sc.n(1.0), b3sd.n(1.0), u3sb)), ((t3rj > gone(i3s9, j3sa, k3rl) && !J.same(((String) (o3rm.get("behind"))), "eye")) ? 0.05 : 0.085) + (k3rl * 0.012) - (j3sa * 0.008), R3rp, 0.02 + (j3sa * 0.06) + ((t3rj > gone(i3s9, j3sa, k3rl) && !J.same(((String) (o3rm.get("behind"))), "eye")) ? 0.4 : 0.0), c3ry);
				if (u3sb >= 0.99) {
					Arr d3se = knot(i3s9 + 1.0, j3sa, k3rl);
					double q3sf = Kit.c01(J.num(J.call(reach3s6, (Object) (j3sa - 1.0))) * 2.0 - 1.0 + (J.num(J.call(reach3s6, (Object) j3sa)) * 0.5) + (j3sa == m3ru ? Kit.seg(t3rj, TB + 0.4, TB + 0.7) : 0.0));
					if (q3sf > 0.0) {
						Kit.glowRod(g3ri, Arr.of(b3sd.n(0.0), 0.0, b3sd.n(1.0)), Arr.of(Kit.lerp(b3sd.n(0.0), d3se.n(0.0), q3sf), 0.0, Kit.lerp(b3sd.n(1.0), d3se.n(1.0), q3sf)), 0.065, R3rp, 0.1 + (j3sa * 0.08), c3ry);
					}
				}
				return null;
			};
				{
					double i3sh = 0.0;
					for (; i3sh < n3rt; i3sh++) {
						{
							double j3si = 1.0;
							for (; j3si <= m3ru; j3si++) {
								J.call(web3sg, (Object) i3sh, (Object) j3si);
							}
						}
					}
				}
				if (k3rl > 1.0) {
					{
						double i3sj = 0.0;
						for (; i3sj < n3rt; i3sj += 2.0) {
							Arr a3sk = knot(i3sj, m3ru, k3rl);
							double l3sl = 1.18 + (J.rnd(i3sj) * 0.3);
							Kit.glowRod(g3ri, Arr.of(a3sk.n(0.0), 0.0, a3sk.n(1.0)), Arr.of(a3sk.n(0.0) * Kit.lerp(1.0, l3sl, cr3s4), 0.0, a3sk.n(1.0) * Kit.lerp(1.0, l3sl, cr3s4) + 0.1), 0.06, R3rp, 0.4, c3ry);
						}
					}
				}
				double G3sm = Math.ceil((RAD.n(k3rl) * 1.2) / grid3s7);
				double eyeOn3sn = Kit.seg(t3rj, 2.7, 3.2) * (1.0 - Kit.seg(t3rj, TF + 0.9, TF + 1.1));
				{
					double a3so = -G3sm;
					for (; a3so <= G3sm; a3so++) {
						{
							double b3sp = -G3sm;
							for (; b3sp <= G3sm; b3sp++) {
								double x3sq = a3so * grid3s7;
								double z3sr = b3sp * grid3s7;
								double r3ss = J.hypot(x3sq, z3sr);
								if (r3ss > RAD.n(k3rl) * 1.12) {
									continue;
								}
								double an3st = ((Math.atan2(z3sr, x3sq) / Kit.TAU + 1.0) % 1.0) * n3rt;
								double j3su = 1.0;
								while ((j3su < m3ru && r3ss > Math.pow(j3su / m3ru, 0.85) * RAD.n(k3rl))) {
									j3su++;
								}
								if (r3ss > RAD.n(k3rl) * (0.94 + (0.1 * J.rnd(Math.floor(an3st) * 7.0)))) {
									continue;
								}
								double i3sv = Math.floor(an3st);
								double at3sw = gone(i3sv, j3su, k3rl);
								double q3sx = t3rj - at3sw;
								boolean back3sy = (mend3rx > 0.0 && J.rnd(a3so * 3.0 + (b3sp * 7.0)) < mend3rx);
								if (back3sy) {
									continue;
								}
								if (q3sx < 0.0) {
									if ((t3rj > TB + 0.3 && (a3so + b3sp) % 3.0 == 0.0)) {
										Kit.cell(g3ri, x3sq, 0.0, z3sr, grid3s7 * 0.9, 0.04, grid3s7 * 0.9, Kit.hue(R3rp, 0.1), 0.14, 1.0);
									}
									continue;
								}
								if (((J.same(((String) (o3rm.get("behind"))), "mirror") && r3ss < RAD.n(k3rl) * 0.3) && false)) {
									continue;
								}
								double st3sz = J.rnd(a3so * 5.3 + (b3sp * 9.1));
								boolean edge3t0 = q3sx < 0.15;
								Kit.cell(g3ri, x3sq, 0.12, z3sr, grid3s7 * 1.02, 0.08, grid3s7 * 1.02, (edge3t0 ? ((Arr) (R3rp.at(1.0))) : ((st3sz > 0.86 && !J.same(((String) (o3rm.get("behind"))), "eye")) ? Kit.hue(R3rp, 0.75) : Kit.INK)), 1.0, 1.0);
								if (st3sz > ((k3rl > 1.0 ? 0.8 : 0.88))) {
									double tw3t1 = 0.6 + (0.4 * Math.sin(t3rj * 6.0 + (a3so * 3.0) + b3sp));
									Kit.cell(g3ri, x3sq + ((st3sz - 0.9) * 2.0), -0.02, z3sr, 0.1 * tw3t1 + 0.04, 0.05, 0.1 * tw3t1 + 0.04, (st3sz > 0.95 ? Arr.of(1.0, 0.4, 0.62) : (st3sz > 0.9 ? Arr.of(1.0, 0.85, 0.4) : ((Arr) (R3rp.at(0.0))))), 1.0, 1.0);
								}
							}
						}
					}
				}
				if ((J.same(((String) (o3rm.get("behind"))), "stars") && eyeOn3sn > 0.0)) {
					{
						double i3t2 = 0.0;
						for (; i3t2 < 3.0 + k3rl; i3t2++) {
							Kit.hoop(g3ri, (RAD.n(k3rl) * (0.2 + (i3t2 * 0.15))) * eyeOn3sn, 0.07, (J.t(i3t2 % 2.0) ? Kit.pal("rose") : R3rp), 0.1 + (i3t2 * 0.1), c3ry, J.obj("gap", (Object) (3.0), "spin", (Object) (t3rj * (J.t(i3t2 % 2.0) ? 1.5 : -1.1))));
						}
					}
					{
						double i3t3 = 0.0;
						for (; i3t3 < 5.0 + (k3rl * 2.0); i3t3++) {
							Arr p3t4 = Kit.spot((RAD.n(k3rl) * (0.25 + (0.6 * J.rnd(i3t3)))) * eyeOn3sn, i3t3 * 2.4 - (t3rj * 0.5), -0.1);
							g3ri.push().t(p3t4.n(0.0), p3t4.n(1.0), p3t4.n(2.0)).rx(Kit.PI / 2.0);
							Kit.glint(g3ri, 0.0, 0.0, 0.0, 0.5 + (0.15 * Math.sin(t3rj * 7.0 + i3t3)), (J.t(i3t3 % 2.0) ? Arr.of(1.0, 0.4, 0.62) : ((Arr) (R3rp.at(1.0)))), c3ry, t3rj * (J.t(i3t3 % 2.0) ? 3.0 : -2.0));
							g3ri.d--;
						}
					}
				}
				if ((J.same(((String) (o3rm.get("behind"))), "eye") && eyeOn3sn > 0.0)) {
					double wd3t5 = RAD.n(k3rl) * 0.74;
					double lid3t6 = J.back(eyeOn3sn, 1.4) * (1.0 - boomLid(t3rj));
					double lx3t7 = (Math.sin(t3rj * 2.3) * wd3t5) * 0.2;
					double lz3t8 = (Math.sin(t3rj * 1.7 + 1.0) * wd3t5) * 0.08;
					double q3t9 = (k3rl > 1.0 ? 0.2 : 0.24);
					double M3ta = Math.ceil(wd3t5 / q3t9);
					{
						double a3tb = -M3ta;
						for (; a3tb <= M3ta; a3tb++) {
							{
								double b3tc = -M3ta;
								for (; b3tc <= M3ta; b3tc++) {
									double x3td = a3tb * q3t9;
									double z3te = b3tc * q3t9;
									double u3tf = x3td / wd3t5;
									if (Math.abs(u3tf) >= 1.0) {
										continue;
									}
									double h3tg = (((1.0 - (u3tf * u3tf)) * wd3t5) * 0.56) * lid3t6;
									if (Math.abs(z3te) > h3tg) {
										continue;
									}
									boolean rim3th = Math.abs(z3te) > h3tg - (q3t9 * 1.2);
									double d3ti = J.hypot(x3td - lx3t7, z3te - lz3t8);
									double ir3tj = wd3t5 * 0.4;
									boolean slit3tk = (Math.abs(x3td - lx3t7) < (wd3t5 * 0.075) * (1.0 - (Math.pow((z3te - lz3t8) / ir3tj, 2.0) * 0.8)) && Math.abs(z3te - lz3t8) < ir3tj * 0.92);
									Object col3tl = null;
									double gl3tm = 1.0;
									if (rim3th) {
										col3tl = ((Arr) (R3rp.at(1.0)));
									} else if (slit3tk) {
										col3tl = Arr.of(0.0, 0.01, 0.02);
									} else if (d3ti < ir3tj) {
										double ring23tn = d3ti / ir3tj;
										double ry23to = Math.sin(Math.atan2(z3te - lz3t8, x3td - lx3t7) * 14.0);
										col3tl = (ring23tn > 0.88 ? Kit.hue(R3rp, 0.5) : (ring23tn < 0.35 ? Arr.of(1.0, 0.9, 0.5) : (ry23to > 0.2 ? Kit.hue(R3rp, 0.15) : Kit.hue(R3rp, 0.35))));
									} else {
										col3tl = (J.rnd(a3tb * 3.0 + b3tc) > 0.86 ? Kit.hue(R3rp, 0.5) : Arr.of(0.72, 0.86, 0.8));
									}
									Kit.cell(g3ri, x3td, -0.06 - (d3ti < ir3tj ? 0.05 : 0.0), z3te, q3t9 * 1.02, 0.08, q3t9 * 1.02, ((Arr) (col3tl)), c3ry, gl3tm);
								}
							}
						}
					}
					g3ri.push().t(lx3t7 - (wd3t5 * 0.14), -0.18, lz3t8 + (wd3t5 * 0.13));
					Kit.cell(g3ri, 0.0, 0.0, 0.0, q3t9 * 1.4, 0.06, q3t9 * 1.4, Arr.of(1.0, 1.0, 1.0), c3ry, 1.0);
					g3ri.d--;
					if (k3rl > 1.0) {
						{
							double i3tp = 0.0;
							for (; i3tp < 14.0; i3tp++) {
								double u3tq = ((i3tp + 0.5) / 14.0) * 2.0 - 1.0;
								double h3tr = (((1.0 - (u3tq * u3tq)) * wd3t5) * 0.56) * lid3t6;
								Arr q724 = Arr.of(-1.0, 1.0);
								for (int i725 = 0; i725 < q724.size(); i725++) {
									double s3ts = q724.n(i725);
									Kit.glowRod(g3ri, Arr.of(u3tq * wd3t5, -0.05, s3ts * h3tr), Arr.of((u3tq * wd3t5) * 1.16, -0.1, s3ts * (h3tr + (wd3t5 * 0.16) + (0.05 * Math.sin(t3rj * 5.0 + i3tp)))), 0.06, R3rp, 0.2, Kit.xc(c3ry));
								}
							}
						}
					}
				}
				if ((J.same(((String) (o3rm.get("behind"))), "mirror") && eyeOn3sn > 0.0)) {
					g3ri.push().t(0.0, -0.3, 0.0).rx(-TILT).sc(1.0, -1.0, 1.0);
					double up3tt = (-(1.0 - J.back(eyeOn3sn))) * 1.5;
					Kit.shade(g3ri, R3rp, 0.15, c3ry * 0.95, (Fn) a726 -> {
				g3ri.push().t(-0.3, up3tt - (RAD.n(k3rl) * 0.28), 0.6).sc(1.1 + (k3rl * 0.42));
				g3ri.d--;
				return null;
			}, 0.4);
					g3ri.d--;
					{
						double i3tu = 0.0;
						for (; i3tu < 3.0; i3tu++) {
							Kit.hoop(g3ri, (0.6 + (i3tu * 0.5) + ((t3rj * 0.8) % 0.5)) * (1.0 + (k3rl * 0.2)), 0.06, R3rp, 0.3 + (i3tu * 0.2), c3ry * (0.8 - (i3tu * 0.2)), J.obj("gap", (Object) (4.0), "spin", (Object) t3rj));
						}
					}
				}
			}
			if ((t3rj > TB && t3rj < TB + 0.12)) {
				{
					double i3tv = 0.0;
					for (; i3tv < 4.0; i3tv++) {
						g3ri.push().ry((i3tv * Kit.PI) / 4.0);
						Kit.cell(g3ri, 0.0, -0.1, 0.0, J.num(RAD.at(k3rl)) * 1.6, 0.08, 0.1, ((Arr) (R3rp.at(0.0))), 1.0, 1.0);
						g3ri.d--;
					}
				}
			}
			Arr world3tw = new Arr();
			{
				double i3tx = 0.0;
				for (; i3tx < n3rt; i3tx++) {
					{
						double j3ty = 1.0;
						for (; j3ty <= m3ru; j3ty++) {
							double at3tz = gone(i3tx, j3ty, k3rl);
							double q3u0 = t3rj - at3tz;
							if ((q3u0 < 0.0 || q3u0 > 1.6)) {
								continue;
							}
							Arr a3u1 = knot(i3tx, j3ty - 1.0, k3rl);
							Arr b3u2 = knot(i3tx, j3ty, k3rl);
							Arr d3u3 = knot(i3tx + 1.0, j3ty, k3rl);
							world3tw.push(Arr.all(g3ri.at((a3u1.n(0.0) + b3u2.n(0.0) + d3u3.n(0.0)) / 3.0, 0.0, (a3u1.n(1.0) + b3u2.n(1.0) + d3u3.n(1.0)) / 3.0), (Object) q3u0, (Object) (i3tx * 7.0 + j3ty), (Object) (0.3 + (0.18 * j3ty))));
						}
					}
				}
			}
			g3ri.d--;
			boolean F13u4 = (J.same(((String) (o3rm.get("end"))), "shards") && dt3rw > -0.4);
			Arr q727 = world3tw;
			for (int i728 = 0; i728 < q727.size(); i728++) {
				Arr q729 = (Arr) (q727.at(i728));
				Arr p3u5 = ((Arr) (q729.at(0)));
				double q3u6 = q729.n(1);
				double id3u7 = q729.n(2);
				double s03u8 = q729.n(3);
				double y3u9 = p3u5.n(1.0) - ((7.0 * q3u6) * q3u6);
				double s3ua = Math.min(1.0, s03u8 * 0.95) * S3rq;
				double land3ub = Math.sqrt(p3u5.n(1.0) / 7.0);
				if (y3u9 > 0.1) {
					g3ri.push().t(p3u5.n(0.0), y3u9, p3u5.n(2.0)).ry(id3u7 + (q3u6 * 1.5)).rx((-TILT) * (1.0 - q3u6) + ((q3u6 * 3.0) * (J.rnd(id3u7) - 0.5))).rz((q3u6 * 4.0) * (J.rnd(id3u7 + 2.0) - 0.5));
					Kit.cell(g3ri, 0.0, 0.0, 0.0, s3ua * 1.2, 0.05, s3ua * 0.75, Kit.hue(R3rp, 0.05), 0.5, 1.0);
					Kit.cell(g3ri, s3ua * 0.3, 0.0, s3ua * 0.3, s3ua * 0.6, 0.05, s3ua * 0.7, Kit.hue(R3rp, 0.1), 0.4, 1.0);
					Arr q730 = Arr.of(-1.0, 1.0);
					for (int i731 = 0; i731 < q730.size(); i731++) {
						double e3uc = q730.n(i731);
						Kit.cell(g3ri, 0.0, 0.0, (e3uc * s3ua) * 0.38, s3ua * 1.2, 0.07, 0.06, ((Arr) (R3rp.at(1.0))), 1.0, 1.0);
					}
					g3ri.d--;
				} else if (q3u6 - land3ub < 0.4) {
					Kit.burst(g3ri, p3u5.n(0.0), 0.15, p3u5.n(2.0), q3u6 - land3ub, 0.3, 4.0 + k3rl, 0.7, 0.12, R3rp, id3u7, 0.4);
					{
						double e3ud = 0.0;
						for (; e3ud < 3.0; e3ud++) {
							double v3ue = q3u6 - land3ub;
							double a3uf = J.rnd(id3u7 + e3ud) * Kit.TAU;
							Kit.flake(g3ri, p3u5.n(0.0) + ((Math.cos(a3uf) * v3ue) * 2.0), 0.1 + Math.max(0.0, v3ue * 2.0 - ((v3ue * v3ue) * 7.0)), p3u5.n(2.0) + ((Math.sin(a3uf) * v3ue) * 2.0), a3uf, v3ue * 8.0, 0.22 * (1.0 - (v3ue * 2.0)), ((Arr) (R3rp.at(1.0))), 0.8, 1.0, Double.NaN);
						}
					}
				}
			}
			F3rn.forEach((Fn) a732 -> {
				Arr f3ug = ((Arr) (J.arg(a732, 0)));
				double i3uh = J.dbl(a732, 1);
				double h3ui = 1.95 + (i3uh * 0.3);
				double u3uj = (t3rj - h3ui + 0.3) / 0.3;
				if ((u3uj > 0.0 && u3uj < 1.0)) {
					double e3uk = J.in2(u3uj);
					g3ri.push().t(Kit.lerp(f3ug.n(0.0) * 0.7, f3ug.n(0.0), e3uk), Kit.lerp(H3rv, 1.3, e3uk), Kit.lerp(Z3rs - 0.6, f3ug.n(1.0), e3uk)).rz(0.3 + (u3uj * 3.0)).rx(u3uj * 5.0);
					Kit.cell(g3ri, 0.0, 0.0, 0.0, 0.3 * S3rq, 0.05, 1.0 * S3rq, Kit.hue(R3rp, 0.05), 0.8, 1.0);
					Kit.cell(g3ri, 0.15 * S3rq, 0.0, 0.0, 0.06, 0.07, 1.0 * S3rq, ((Arr) (R3rp.at(1.0))), 1.0, 1.0);
					g3ri.d--;
					{
						double j3ul = 1.0;
						for (; j3ul < 5.0; j3ul++) {
							Kit.mote(g3ri, f3ug.n(0.0), Kit.lerp(H3rv, 1.3, J.in2(Math.max(0.0, u3uj - (j3ul * 0.06)))), Kit.lerp(Z3rs - 0.6, f3ug.n(1.0), e3uk), 0.14 - (j3ul * 0.02), Kit.hue(R3rp, j3ul * 0.18), Double.NaN, (Mat) null);
						}
					}
				}
				Kit.burst(g3ri, f3ug.n(0.0), 1.2, f3ug.n(1.0) + 0.2, t3rj - h3ui, 0.35, 7.0 + (k3rl * 3.0), 0.9, 0.16, R3rp, i3uh * 13.0, Double.NaN);
				return null;
			});
			if ((t3rj > 1.9 && dt3rw < 0.5)) {
				{
					double i3um = 0.0;
					for (; i3um < Kit.nn(10.0 + (k3rl * 16.0)); i3um++) {
						double v3un = ((t3rj * (0.3 + (J.rnd(i3um) * 0.2))) * (1.0 + (J.in2(Kit.seg(t3rj, 3.4, TF)) * 0.8)) + J.rnd(i3um + 2.0)) % 1.0;
						double a3uo = i3um * 2.4 + (v3un * 3.0);
						double d3up = Kit.lerp((RAD.n(k3rl) * 0.95) * Math.sqrt(J.rnd(i3um + 4.0)) + 0.5, 0.4, v3un) * S3rq;
						double y3uq = Kit.lerp(0.08, H3rv - 0.3, J.in_(v3un));
						double s3ur = (Kit.rr(i3um, 0.1, 0.26) * S3rq) * (1.0 - (v3un * 0.6));
						double q3us = Math.min(1.0, v3un * 7.0) * Kit.seg(t3rj, 1.9, 2.5);
						g3ri.push().t(X3rr + (Math.cos(a3uo) * d3up), y3uq, Kit.lerp(Z3rs, top3s1.n(2.0), v3un) + (Math.sin(a3uo) * d3up)).ry(t3rj * 2.0 + i3um).rx(t3rj * 1.6 + i3um);
						if ((k3rl > 1.0 && i3um % 4.0 == 0.0)) {
							g3ri.box(Mat.of("stone"), s3ur * 1.6, s3ur * 1.1, s3ur * 1.5, J.look(Arr.of(0.7, 1.0, 0.95), Kit.snap(q3us, 8.0), 0.0));
						} else {
							g3ri.box(Mat.of("mote"), s3ur * 0.6, s3ur * (0.6 + v3un), s3ur * 0.6, J.look((J.t(i3um % 3.0) ? Kit.hue(R3rp, 0.15 + (v3un * 0.5)) : Kit.INK), Kit.snap(q3us, 8.0), 1.0));
						}
						g3ri.d--;
					}
				}
			}
			if (((k3rl > 1.0 && t3rj > 2.2) && c3ry > 0.05)) {
				double q3ut = (J.io(Kit.seg(t3rj, 2.2, 3.0)) * c3ry) * (dt3rw > 0.0 ? 1.0 - Kit.seg(dt3rw, 0.6, 1.1) : 1.0);
				double wd3uu = (RAD.n(k3rl) * 0.4) * S3rq;
				{
					double i3uv = 0.0;
					for (; i3uv < 9.0 + (k3rl * 2.0); i3uv++) {
						double a3uw = (i3uv / (9.0 + (k3rl * 2.0))) * Kit.TAU + (t3rj * 0.25);
						Kit.glowRod(g3ri, Arr.of(X3rr + ((Math.cos(a3uw) * wd3uu) * 0.8), H3rv - 0.5, top3s1.n(2.0) + ((Math.sin(a3uw) * wd3uu) * 0.5)), Arr.of(X3rr + ((Math.cos(a3uw) * wd3uu) * 1.7), 0.05, Z3rs + ((Math.sin(a3uw) * wd3uu) * 1.5)), 0.07 + (0.03 * (i3uv % 3.0)), R3rp, 0.25 + ((i3uv % 3.0) * 0.15), Kit.xc(0.28 * q3ut));
					}
				}
				g3ri.push().t(X3rr, 0.05, Z3rs);
				Kit.hoop(g3ri, wd3uu * 1.75, 0.1, R3rp, 0.3, Kit.xc(0.8 * q3ut), J.obj("gap", (Object) (4.0), "spin", (Object) (t3rj * 0.5)));
				g3ri.d--;
			}
			if ((t3rj > TB && t3rj < TB + 0.15)) {
			}
			if (dt3rw > 0.0) {
				if (J.same(((String) (o3rm.get("end"))), "swallow")) {
					F3rn.forEach((Fn) a733 -> {
				Arr f3ux = ((Arr) (J.arg(a733, 0)));
				double i3uy = J.dbl(a733, 1);
				double u3uz = dt3rw - (i3uy * 0.04);
				if ((u3uz > 0.0 && u3uz < 0.42)) {
					{
						double j3v0 = 0.0;
						for (; j3v0 < 6.0; j3v0++) {
							double v3v1 = J.in2(Kit.c01(u3uz / 0.42 - (j3v0 * 0.08)));
							Kit.mote(g3ri, Kit.lerp(f3ux.n(0.0), 0.0, v3v1), Kit.lerp(0.8, H3rv, v3v1), Kit.lerp(f3ux.n(1.0), Z3rs - 1.0, v3v1), 0.2 - (j3v0 * 0.025), Kit.hue(R3rp, j3v0 * 0.15), Double.NaN, (Mat) null);
						}
					}
				}
				Kit.burst(g3ri, f3ux.n(0.0), 0.3, f3ux.n(1.0), dt3rw - (i3uy * 0.04) - 1.25, 0.5, 10.0 + (k3rl * 4.0), 1.4, 0.2, R3rp, i3uy * 11.0, 0.6);
				return null;
			});
					double b3v2 = dt3rw - 1.25;
					if ((b3v2 > 0.0 && b3v2 < 0.7)) {
						Arr q734 = Arr.of(0.0, 0.12).slice(0.0, 1.0 + ((k3rl > 1.0) ? 1.0 : 0.0));
						for (int i735 = 0; i735 < q734.size(); i735++) {
							double w3v3 = q734.n(i735);
							if (b3v2 > w3v3) {
								g3ri.push().t(X3rr, 0.07, Z3rs);
								Kit.hoop(g3ri, (J.out((b3v2 - w3v3) / 0.7) * (3.0 + (k3rl * 1.3))) * S3rq, 0.18, R3rp, b3v2, 1.0 - (b3v2 / 0.7), J.obj("step", (Object) (0.32)));
								g3ri.d--;
							}
						}
					}
					if (dt3rw < 0.45) {
						{
							double i3v4 = 0.0;
							for (; i3v4 < 4.0; i3v4++) {
								double v3v5 = 1.0 - Kit.c01(dt3rw / 0.45 - (i3v4 * 0.15));
								g3ri.push().t(X3rr, H3rv - 1.0 - (i3v4 * 0.8), top3s1.n(2.0)).rx(TILT * 0.5);
								Kit.hoop(g3ri, ((RAD.n(k3rl) * 0.6) * v3v5) * S3rq, 0.12, R3rp, 0.1 + (i3v4 * 0.15), v3v5, J.obj("spin", (Object) (t3rj * 8.0)));
								g3ri.d--;
							}
						}
					}
				}
				if (J.same(((String) (o3rm.get("end"))), "shards")) {
					{
						double i3v6 = 0.0;
						for (; i3v6 < Kit.nn(16.0 + (k3rl * 18.0)); i3v6++) {
							double h3v7 = 0.05 + (J.rnd(i3v6) * 0.55);
							double u3v8 = (dt3rw - h3v7 + 0.22) / 0.22;
							double a3v9 = i3v6 * 2.4;
							double d3va = ((RAD.n(k3rl) * S3rq) * Math.sqrt(J.rnd(i3v6 + 2.0))) * 0.95;
							double x3vb = (i3v6 < F3rn.size() ? ((Arr) (F3rn.at(i3v6))).n(0.0) : X3rr + (Math.cos(a3v9) * d3va));
							double z3vc = (i3v6 < F3rn.size() ? ((Arr) (F3rn.at(i3v6))).n(1.0) : Z3rs + (Math.sin(a3v9) * d3va));
							double s3vd = Kit.rr(i3v6, 0.6, 1.2) * S3rq;
							if ((u3v8 > 0.0 && u3v8 < 1.0)) {
								g3ri.push().t(x3vb, Kit.lerp(H3rv, 0.4, J.in2(u3v8)), z3vc).ry(i3v6).rx(0.2);
								Kit.cell(g3ri, 0.0, 0.0, 0.0, 0.2, s3vd * 1.3, 0.06, Kit.hue(R3rp, 0.05), 0.75, 1.0);
								Kit.cell(g3ri, 0.1, 0.0, 0.0, 0.06, s3vd * 1.3, 0.08, ((Arr) (R3rp.at(1.0))), 1.0, 1.0);
								g3ri.d--;
							} else if ((u3v8 >= 1.0 && dt3rw < h3v7 + 1.0)) {
								double e3ve = dt3rw - h3v7;
								double q3vf = 1.0 - Kit.seg(e3ve, 0.6, 1.0);
								g3ri.push().t(x3vb, s3vd * 0.4, z3vc).ry(i3v6).rx(0.2 + (J.rnd(i3v6) * 0.3)).rz((J.rnd(i3v6 + 5.0) - 0.5) * 0.7);
								Kit.cell(g3ri, 0.0, 0.0, 0.0, 0.2, s3vd * 1.1, 0.07, Kit.hue(R3rp, 0.1), 0.7 * q3vf, 1.0);
								Kit.cell(g3ri, 0.1, 0.0, 0.0, 0.06, s3vd * 1.1, 0.09, ((Arr) (R3rp.at(1.0))), q3vf, 1.0);
								g3ri.d--;
								Kit.burst(g3ri, x3vb, 0.15, z3vc, e3ve, 0.28, 4.0 + k3rl, 0.8, 0.13, R3rp, i3v6 * 5.0, 0.4);
							}
						}
					}
					if (dt3rw < 0.8) {
						g3ri.push().t(X3rr, 0.07, Z3rs);
						Kit.hoop(g3ri, (J.out(dt3rw / 0.8) * (3.0 + (k3rl * 1.4))) * S3rq, 0.18, R3rp, dt3rw, 1.0 - (dt3rw / 0.8), J.obj("step", (Object) (0.32)));
						g3ri.d--;
					}
				}
				if (J.same(((String) (o3rm.get("end"))), "blink")) {
					double b3vg = dt3rw - 0.55;
					if (dt3rw < 0.55) {
						F3rn.forEach((Fn) a736 -> {
				Arr f3vh = ((Arr) (J.arg(a736, 0)));
				double i3vi = J.dbl(a736, 1);
				double q3vj = 1.9 * S3rq;
				g3ri.push().t(f3vh.n(0.0), 1.15, f3vh.n(1.0)).sc(0.62, 1.0, 0.62);
				Kit.hole(g3ri, q3vj, R3rp, 1.0, 0.07);
				g3ri.d--;
				return null;
			});
					}
					Kit.burst(g3ri, X3rr, 1.2, Z3rs, b3vg, 0.6, 34.0 + (k3rl * 16.0), 2.4 + k3rl, 0.27, R3rp, 70.0, 0.8);
					if ((b3vg > 0.0 && b3vg < 0.8)) {
						Arr q737 = Arr.of(0.0, 0.12, 0.24).slice(0.0, 1.0 + ((k3rl > 0.0) ? 1.0 : 0.0) + ((k3rl > 2.0) ? 1.0 : 0.0));
						for (int i738 = 0; i738 < q737.size(); i738++) {
							double w3vk = q737.n(i738);
							if (b3vg > w3vk) {
								g3ri.push().t(X3rr, 0.07, Z3rs);
								Kit.hoop(g3ri, (J.out((b3vg - w3vk) / 0.8) * (3.2 + (k3rl * 1.5))) * S3rq, 0.2, R3rp, b3vg, 1.0 - (b3vg / 0.8), J.obj("step", (Object) (0.32)));
								g3ri.d--;
							}
						}
					}
					if ((b3vg > 0.0 && b3vg < 0.2)) {
					}
				}
				if ((mend3rx > 0.0 && mend3rx < 1.0)) {
					{
						double i3vl = 0.0;
						for (; i3vl < Kit.nn(16.0 + (k3rl * 14.0)); i3vl++) {
							double a3vm = i3vl * 2.4;
							double d3vn = (RAD.n(k3rl) * Math.sqrt(J.rnd(i3vl))) * S3rq;
							double u3vo = Kit.c01(mend3rx * 1.4 - (J.rnd(i3vl + 3.0) * 0.4));
							if ((u3vo > 0.0 && u3vo < 1.0)) {
								Kit.flake(g3ri, X3rr + (Math.cos(a3vm) * d3vn), Kit.lerp(0.2, H3rv, J.io(u3vo)), Z3rs + (Math.sin(a3vm) * d3vn), a3vm + (u3vo * 5.0), u3vo * 6.0, 0.3 * (1.0 - (u3vo * 0.5)), Kit.hue(R3rp, J.rnd(i3vl) * 0.3), 0.85, 1.0, Double.NaN);
							}
						}
					}
				}
			}
			double cock3vp = J.io(Kit.seg(t3rj, 0.1, 0.5));
			double hit3vq = J.in2(Kit.seg(t3rj, 0.55, 0.7));
			double hold3vr = Kit.sm(t3rj, 1.2, 1.8, TF - 0.3, TF);
			double pl3vs = J.in2(Kit.seg(t3rj, TF - 0.15, TF));
			double rc3vt = J.io(Kit.seg(t3rj, 5.7, 6.2));
			return null;
		}));
	}
}
