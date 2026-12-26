package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class StraySpark {
	static final double CZ = 5.6;
	static final double T0 = 0.4;
	static final double LIFE = 5.0;
	static final double TE = T0 + LIFE;
	static final double SPD = 4.0;
	static final Arr R0 = Arr.of(0.28, 0.36, 0.46, 0.6);
	static final Arr AIMS = Arr.of(0.64, 0.26, -0.6);
	static final double H = 1.5;
	static final Arr WALL = Arr.all(Arr.of(-3.4, -6.4, -3.4, 2.4), Arr.of(3.4, -4.4, 3.4, 1.6), Arr.of(-3.4, -6.4, 1.4, -6.4), Arr.of(1.4, -6.4, 3.4, -4.4));
	static final Arr FLY = AIMS.map((Fn) a511 -> {
		double a2so = J.dbl(a511, 0);
		double x2sp = 0.45;
		double z2sq = 4.1;
		double dx2sr = Math.sin(a2so);
		double dz2ss = -Math.cos(a2so);
		Arr P2st = Arr.all(Arr.of(x2sp, z2sq));
		Arr B2su = new Arr();
		double ds2sv = 0.02;
		{
			double i2sw = 0.0;
			for (; i2sw < (LIFE * SPD) / ds2sv; i2sw++) {
				x2sp += dx2sr * ds2sv;
				z2sq += dz2ss * ds2sv;
				Arr q509 = WALL;
				for (int i510 = 0; i510 < q509.size(); i510++) {
					Arr w2sx = ((Arr) (q509.at(i510)));
					double ex2sy = w2sx.n(2.0) - w2sx.n(0.0);
					double ez2sz = w2sx.n(3.0) - w2sx.n(1.0);
					double l2t0 = ex2sy * ex2sy + (ez2sz * ez2sz);
					double u2t1 = Kit.c01(((x2sp - w2sx.n(0.0)) * ex2sy + ((z2sq - w2sx.n(1.0)) * ez2sz)) / l2t0);
					double nx2t2 = x2sp - w2sx.n(0.0) - (ex2sy * u2t1);
					double nz2t3 = z2sq - w2sx.n(1.0) - (ez2sz * u2t1);
					double d2t4 = J.hypot(nx2t2, nz2t3);
					double v2t5 = dx2sr * nx2t2 + (dz2ss * nz2t3);
					if ((d2t4 < 0.62 && v2t5 < 0.0)) {
						dx2sr -= (((2.0 * v2t5) * nx2t2) / d2t4) / d2t4;
						dz2ss -= (((2.0 * v2t5) * nz2t3) / d2t4) / d2t4;
						B2su.push(J.obj("t", (Object) (T0 + ((i2sw * ds2sv) / SPD)), "x", (Object) (x2sp - ((nx2t2 / d2t4) * 0.5)), "z", (Object) (z2sq - ((nz2t3 / d2t4) * 0.5)), "n", (Object) (Math.atan2(nx2t2, nz2t3))));
					}
				}
				P2st.push(Arr.of(x2sp, z2sq));
			}
		}
		return J.obj("P", P2st, "B", B2su);
	});
	static final Obj memo = new Obj();

	private StraySpark() {
	}

	static Arr at(double t2t6, Obj o2t7, double b2t8) {
		Arr P2t9 = ((Arr) (((Obj) (J.flight != null ? J.flight : FLY.at(b2t8))).get("P")));
		double s2ta = Kit.c01((t2t6 - T0) / LIFE) * (P2t9.size() - 1.0);
		double i2tb = Math.min(P2t9.size() - 2.0, Math.floor(s2ta));
		Arr p2tc = Arr.of(Kit.lerp(((Arr) (P2t9.at(i2tb))).n(0.0), ((Arr) (P2t9.at(i2tb + 1.0))).n(0.0), s2ta - i2tb), 0.0, Kit.lerp(((Arr) (P2t9.at(i2tb))).n(1.0), ((Arr) (P2t9.at(i2tb + 1.0))).n(1.0), s2ta - i2tb));
		J.set(p2tc, (Object) (1.0), (Object) ((J.same(((String) (o2t7.get("move"))), "bounce") ? 0.45 + (Math.abs(Math.sin((t2t6 - T0) * 3.6)) * 1.5) : (J.same(((String) (o2t7.get("move"))), "roll") ? 0.5 : 1.3 + (Math.sin(t2t6 * 2.6) * 0.16)))));
		return p2tc;
	}

	static Arr balls(Obj o2td) {
		return (J.same(((String) (o2td.get("ball"))), "three") ? Arr.of(0.0, 1.0, 2.0) : Arr.of(0.0));
	}

	static Arr touch(Arr F2te, Obj o2tf, double k2tg) {
		return F2te.map((Fn) a515 -> {
			Arr f2th = ((Arr) (J.arg(a515, 0)));
			Arr h2ti = new Arr();
			Arr q512 = balls(o2tf);
			for (int i513 = 0; i513 < q512.size(); i513++) {
				double b2tj = q512.n(i513);
				boolean on2tk = false;
				{
					double i2tl = 0.0;
					for (; i2tl <= 250.0; i2tl++) {
						double t2tm = T0 + ((i2tl / 250.0) * LIFE);
						Arr p2tn = at(t2tm, o2tf, b2tj);
						double d2to = J.hypot(p2tn.n(0.0) - f2th.n(0.0), p2tn.n(2.0) - f2th.n(1.0));
						double r2tp = 0.72 + (k2tg * 0.05);
						if ((d2to < r2tp && !(on2tk))) {
							on2tk = true;
							h2ti.push((Object) t2tm);
						}
						if (d2to > r2tp + 0.3) {
							on2tk = false;
						}
					}
				}
			}
			return h2ti.sort((Fn) a514 -> {
				double a2tq = J.dbl(a514, 0);
				double b2tr = J.dbl(a514, 1);
				return (Object) (a2tq - b2tr);
			});
		});
	}

	static Arr hitsOf(double k2ts, Arr F2tt, Obj o2tu) {
		String q2tw = (((((String) (o2tu.get("move"))) + ((String) (o2tu.get("ball")))) + J.str(k2ts)) + J.str((Object) F2tt.map((Fn) a516 -> {
			Arr f2tv = ((Arr) (J.arg(a516, 0)));
			return J.str(f2tv.n(0.0));
		})));
		return (((((Arr) (J.idx(memo, q2tw)))) != null) ? ((Arr) (J.idx(memo, q2tw))) : ((Arr) (J.set(memo, q2tw, touch(F2tt, o2tu, k2ts)))));
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "stray-spark", "school", "storm", "slot", "Right click", "dur", (Object) (6.1), "cz", (Object) CZ, "mark", (Object) (0.9), "opts", Arr.all(J.obj("id", "ball", "label", "Spark", "list", Arr.all(Arr.all("one", "One"), Arr.all("three", "Three small ones"), Arr.all("jelly", "Trailing threads"))), J.obj("id", "move", "label", "Moves", "list", Arr.all(Arr.all("float", "Floats"), Arr.all("bounce", "Bounces off the floor too"), Arr.all("roll", "Rolls")))), "hits", (Fn) a517 -> {
			double k2tx = J.dbl(a517, 0);
			Arr F2ty = ((Arr) (J.arg(a517, 1)));
			Obj o2tz = ((Obj) (J.arg(a517, 2)));
			return hitsOf(k2tx, F2ty, o2tz);
		}, "cast", (Fn) a534 -> {
			Cuboids g2u0 = ((Cuboids) (J.arg(a534, 0)));
			double t2u1 = J.dbl(a534, 1);
			Obj env2u2 = ((Obj) (J.arg(a534, 2)));
			double k2u3 = J.dbl(a534, 3);
			Obj o2u4 = ((Obj) (J.arg(a534, 4)));
			Arr F2u5 = ((Arr) (J.arg(a534, 5)));
			Arr R2u6 = Kit.pal("storm");
			double S2u7 = Math.sqrt(J.SZ);
			boolean three2u8 = J.same(((String) (o2u4.get("ball"))), "three");
			double r2u9 = (R0.n(k2u3) * S2u7) * (three2u8 ? 0.68 : 1.0);
			double fl2ua = Math.floor(t2u1 * 18.0);
			double dt2ub = t2u1 - TE;
			Arr q518 = WALL;
			for (int i519 = 0; i519 < q518.size(); i519++) {
				Arr w2uc = ((Arr) (q518.at(i519)));
				double L2ud = J.hypot(w2uc.n(2.0) - w2uc.n(0.0), w2uc.n(3.0) - w2uc.n(1.0));
				double n2ue = Math.floor(L2ud + .5);
				g2u0.push().t(w2uc.n(0.0), 0.0, w2uc.n(1.0)).ry(Math.atan2(-(w2uc.n(3.0) - w2uc.n(1.0)), w2uc.n(2.0) - w2uc.n(0.0)));
				{
					double i2uf = 0.0;
					for (; i2uf < n2ue; i2uf++) {
						double a2ug = L2ud / n2ue;
						g2u0.b(Mat.of("wall"), (i2uf + 0.5) * a2ug, H / 2.0 - 0.1, 0.0, a2ug, H - 0.2, 0.5, Look.NONE);
						g2u0.b(Mat.of("stone"), (i2uf + 0.5) * a2ug, H - 0.1, 0.0, a2ug, 0.2, 0.62, Look.NONE);
					}
				}
				g2u0.d--;
			}
			Arr q520 = balls(o2u4);
			for (int i521 = 0; i521 < q520.size(); i521++) {
				double b2uh = q520.n(i521);
				double grow2ui = J.back(Kit.seg(t2u1, 0.08, T0));
				Arr p2uj = (t2u1 < T0 ? Arr.of(0.45, 2.35, CZ - 1.45) : at(t2u1, o2u4, b2uh));
				double q2uk = r2u9 * grow2ui;
				Fn P2um = (Fn) a522 -> {
				double s2ul = J.dbl(a522, 0);
				return at(s2ul, o2u4, b2uh);
			};
				double lead2un = Kit.seg(t2u1, T0, T0 + 0.25);
				if (t2u1 >= T0) {
					J.set(p2uj, (Object) (1.0), (Object) (Kit.lerp(2.35, p2uj.n(1.0), J.io(lead2un))));
				}
				if ((dt2ub < 0.0 && t2u1 > 0.08)) {
					double sq2uo = 1.0;
					double nz2up = 0.0;
					Arr q523 = ((Arr) (((Obj) (J.flight != null ? J.flight : FLY.at(b2uh))).get("B")));
					for (int i524 = 0; i524 < q523.size(); i524++) {
						Obj c2uq = ((Obj) (q523.at(i524)));
						double d2ur = Math.abs(t2u1 - c2uq.n("t"));
						if (d2ur < 0.09) {
							sq2uo = 1.0 - (0.35 * (1.0 - (d2ur / 0.09)));
							nz2up = c2uq.n("n");
						}
					}
					g2u0.push().t(p2uj.n(0.0), p2uj.n(1.0), p2uj.n(2.0)).ry(nz2up).sc(1.0 / Math.sqrt(sq2uo), 1.0 / Math.sqrt(sq2uo), sq2uo).ry(-nz2up + (t2u1 * 2.0));
					Kit.orb(g2u0, q2uk * 0.8, 2.0 + (((k2u3 > 1.0 && !(three2u8))) ? 1.0 : 0.0), (Fn) a525 -> {
				double x2us = J.dbl(a525, 0);
				double y2ut = J.dbl(a525, 1);
				double z2uu = J.dbl(a525, 2);
				double a2uv = J.dbl(a525, 3);
				double c2uw = J.dbl(a525, 4);
				double d2ux = J.dbl(a525, 5);
				return J.obj("k", Kit.hue(R2u6, J.rnd(a2uv * 3.0 + (c2uw * 7.0) + (d2ux * 5.0) + fl2ua) * 0.45), "c", (Object) (1.0), "g", (Object) (1.0));
			});
					Kit.orb(g2u0, q2uk * 1.35, 3.0 + (((k2u3 > 1.0 && !(three2u8))) ? 1.0 : 0.0), (Fn) a526 -> {
				double x2uy = J.dbl(a526, 0);
				double y2uz = J.dbl(a526, 1);
				double z2v0 = J.dbl(a526, 2);
				double a2v1 = J.dbl(a526, 3);
				double c2v2 = J.dbl(a526, 4);
				double d2v3 = J.dbl(a526, 5);
				return (J.rnd(a2v1 * 5.0 + (c2v2 * 3.0) + (d2v3 * 11.0) + fl2ua) > 0.72 ? J.obj("k", Kit.hue(R2u6, 0.3), "c", (Object) (0.5), "g", (Object) (1.0)) : ((Obj) (null)));
			});
					if (k2u3 > 0.0) {
						{
							double i2v4 = 0.0;
							for (; i2v4 < (2.0 + k2u3 - (three2u8 ? 1.0 : 0.0)); i2v4++) {
								Object A2v5 = null;
								double ax2v6 = J.rnd(i2v4 + (fl2ua * 0.37)) * Kit.TAU;
								double ay2v7 = J.rnd(i2v4 * 3.0 + (fl2ua * 0.37)) * Kit.TAU;
								{
									double j2v8 = 0.0;
									for (; j2v8 <= 6.0; j2v8++) {
										double a2v9 = ((j2v8 / 6.0) * Kit.PI) * 1.4;
										double w2va = q2uk * (1.6 + (0.25 * J.rnd(i2v4 * 9.0 + j2v8 + fl2ua)));
										Arr e2vb = Arr.of((Math.cos(a2v9) * w2va) * Math.cos(ax2v6), (Math.sin(a2v9) * w2va) * Math.cos(ay2v7), (Math.cos(a2v9) * w2va) * Math.sin(ax2v6) + ((Math.sin(a2v9) * w2va) * Math.sin(ay2v7)));
										if (J.t(A2v5)) {
											Kit.glowRod(g2u0, ((Arr) (A2v5)), e2vb, 0.06, R2u6, 0.1 + ((j2v8 % 2.0) * 0.15), Double.NaN);
										}
										A2v5 = e2vb;
									}
								}
							}
						}
					}
					if (k2u3 == 3.0) {
						{
							double i2vc = 0.0;
							for (; i2vc < 2.0; i2vc++) {
								g2u0.push().ry((t2u1 * 2.0) * (J.t(i2vc) ? -1.0 : 1.0)).rx(0.6 + (i2vc * 0.9));
								Kit.hoop(g2u0, q2uk * (2.1 + (i2vc * 0.35)), 0.07, R2u6, 0.2, Kit.xc(0.9), J.obj("gap", (Object) (3.0), "spin", (Object) (t2u1 * 5.0), "step", (Object) (0.17)));
								g2u0.d--;
							}
						}
					}
					g2u0.d--;
					if (t2u1 > T0) {
						if (J.same(((String) (o2u4.get("ball"))), "jelly")) {
							{
								double i2vd = 0.0;
								for (; i2vd < 5.0 + k2u3; i2vd++) {
									double a2ve = (i2vd / (5.0 + k2u3)) * Kit.TAU;
									Arr A2vf = Arr.of(p2uj.n(0.0) + ((Math.cos(a2ve) * q2uk) * 0.7), p2uj.n(1.0) - (q2uk * 0.7), p2uj.n(2.0) + ((Math.sin(a2ve) * q2uk) * 0.7));
									{
										double j2vg = 1.0;
										for (; j2vg < 7.0; j2vg++) {
											Arr w2vh = ((Arr) (J.call(P2um, (Object) (Math.max(T0, t2u1 - (j2vg * 0.11))))));
											Arr e2vi = Arr.of(w2vh.n(0.0) + ((Math.cos(a2ve) * q2uk) * (0.7 - (j2vg * 0.05))) + (Math.sin(t2u1 * 5.0 + j2vg + i2vd) * 0.08), p2uj.n(1.0) - (q2uk * 0.7) - (j2vg * 0.15), w2vh.n(2.0) + ((Math.sin(a2ve) * q2uk) * (0.7 - (j2vg * 0.05))));
											if (e2vi.n(1.0) < 0.05) {
												break;
											}
											Kit.glowRod(g2u0, A2vf, e2vi, 0.07 - (j2vg * 0.005), R2u6, 0.15 + (j2vg * 0.12), 1.0 - (j2vg * 0.11));
											A2vf = e2vi;
										}
									}
								}
							}
						}
						Kit.comet(g2u0, (Fn) a527 -> {
				double s2vj = J.dbl(a527, 0);
				Arr w2vk = ((Arr) (J.call(P2um, (Object) s2vj)));
				return Arr.of(w2vk.n(0.0), Kit.lerp(2.35, w2vk.n(1.0), J.io(Kit.seg(s2vj, T0, T0 + 0.25))), w2vk.n(2.0));
			}, t2u1 - 0.06, 7.0 + (k2u3 * 2.0), 0.05, q2uk * 1.1, R2u6, J.obj("from", (Object) T0, "fray", (Object) (0.35)));
						if ((k2u3 > 1.0 && fl2ua % 3.0 == 0.0)) {
							Kit.bolt(g2u0, p2uj, Arr.of(p2uj.n(0.0) + Kit.rr(fl2ua, -0.8, 0.8), 0.05, p2uj.n(2.0) + Kit.rr(fl2ua + 3.0, -0.8, 0.8)), fl2ua * 3.0, 0.14, 0.05, R2u6, 0.7, Double.NaN);
						}
						if ((!(three2u8) || b2uh == 0.0)) {
						} else {
						}
					}
				}
				if (t2u1 > T0) {
					Kit.shed(g2u0, P2um, t2u1, T0 + 0.1, TE, 40.0 + (k2u3 * 26.0), R2u6, b2uh * 90.0, J.obj("v", (Object) (1.2), "s", (Object) (0.1), "life", (Object) (0.45)));
				}
				if (k2u3 > 1.0) {
					{
						double i2vl = 0.0;
						for (; i2vl < 90.0; i2vl++) {
							double s2vm = Kit.lerp(T0 + 0.3, TE, i2vl / 90.0);
							double a2vn = t2u1 - s2vm;
							if ((a2vn < 0.0 || a2vn > 1.5)) {
								continue;
							}
							Arr w2vo = ((Arr) (J.call(P2um, (Object) s2vm)));
							Kit.cell(g2u0, w2vo.n(0.0) + Kit.rr(i2vl, -0.07, 0.07), 0.03, w2vo.n(2.0) + Kit.rr(i2vl + 1.0, -0.07, 0.07), 0.17, 0.03, 0.17, Kit.hue(R2u6, 0.15 + (a2vn * 0.55)), 1.0 - (a2vn / 1.5), Double.NaN);
						}
					}
				}
				((Arr) (((Obj) (J.flight != null ? J.flight : FLY.at(b2uh))).get("B"))).forEach((Fn) a530 -> {
				Obj c2vp = ((Obj) (J.arg(a530, 0)));
				double i2vq = J.dbl(a530, 1);
				double a2vr = t2u1 - c2vp.n("t");
				double y2vs = Math.min(H - 0.2, ((Arr) (J.call(P2um, (Object) (c2vp.n("t"))))).n(1.0));
				if ((a2vr < 0.0 || a2vr > 1.3)) {
					return null;
				}
				g2u0.push().t(c2vp.n("x"), y2vs, c2vp.n("z")).ry(c2vp.n("n"));
				if (a2vr < 0.4) {
					g2u0.push().rx(Kit.PI / 2.0);
					Kit.hoop(g2u0, (0.15 + (J.out(a2vr / 0.4) * (0.6 + (k2u3 * 0.13)))) * S2u7, 0.08, R2u6, 0.1 + (a2vr * 1.5), 1.0 - (a2vr / 0.4), J.obj("step", (Object) (0.16)));
					g2u0.d--;
				}
				if (a2vr < 0.24) {
					{
						double j2vt = 0.0;
						for (; j2vt < 4.0 + (k2u3 * 2.0); j2vt++) {
							double w2vu = (j2vt / (4.0 + (k2u3 * 2.0))) * Kit.TAU + i2vq;
							double L2vv = (0.6 + (k2u3 * 0.16)) * S2u7;
							Kit.bolt(g2u0, Arr.of(0.0, 0.0, 0.04), Arr.of(Math.cos(w2vu) * L2vv, Math.max(-y2vs + 0.05, Math.min(H - y2vs, Math.sin(w2vu) * L2vv)), 0.05), i2vq * 40.0 + (j2vt * 7.0) + (Math.floor(a2vr * 24.0) * 5.0), 0.1, 0.06, R2u6, (a2vr < 0.12 ? 1.0 : 0.5), Double.NaN);
						}
					}
				}
				if (k2u3 > 1.0) {
					{
						double j2vw = 0.0;
						for (; j2vw < 14.0; j2vw++) {
							double w2vx = j2vw * 2.4;
							double d2vy = (Math.sqrt(j2vw / 14.0) * 0.5) * S2u7;
							Kit.cell(g2u0, Math.cos(w2vx) * d2vy, Math.max(-y2vs + 0.1, Math.min(H - y2vs - 0.1, Math.sin(w2vx) * d2vy)), 0.03, 0.13, 0.13, 0.03, Kit.hue(R2u6, 0.1 + (Kit.seg(a2vr, 0.0, 1.3) * 0.8)), 1.0 - Kit.seg(a2vr, 0.7, 1.3), Double.NaN);
						}
					}
				}
				if ((k2u3 == 3.0 && a2vr < 0.5)) {
					Arr q528 = Arr.of(-1.0, 1.0);
					for (int i529 = 0; i529 < q528.size(); i529++) {
						double e2vz = q528.n(i529);
						Kit.bolt(g2u0, Arr.of((e2vz * a2vr) * 3.2, 0.0, 0.06), Arr.of(e2vz * (a2vr * 3.2 + 1.1), 0.1, 0.06), i2vq * 60.0 + (Math.floor(a2vr * 24.0) * 9.0) + e2vz, 0.16, 0.07, R2u6, Kit.xc(1.0 - (a2vr * 2.0)), 0.3);
					}
				}
				g2u0.d--;
				Kit.burst(g2u0, c2vp.n("x") + (Math.sin(c2vp.n("n")) * 0.15), y2vs, c2vp.n("z") + (Math.cos(c2vp.n("n")) * 0.15), a2vr, 0.4, 8.0 + (k2u3 * 4.0), 1.0 + (k2u3 * 0.15), 0.15, R2u6, i2vq * 23.0 + (b2uh * 7.0), 0.5);
				if (a2vr < 0.2) {
				}
				return null;
			});
				if (dt2ub > 0.0) {
					Arr e2w0 = ((Arr) (J.call(P2um, (Object) TE)));
					Kit.burst(g2u0, e2w0.n(0.0), e2w0.n(1.0), e2w0.n(2.0), dt2ub, 0.45, 10.0 + (k2u3 * 5.0), 0.9 + (k2u3 * 0.2), 0.16, R2u6, 60.0 + (b2uh * 9.0), 0.3);
					if (dt2ub < 0.4) {
						g2u0.push().t(e2w0.n(0.0), e2w0.n(1.0), e2w0.n(2.0)).rx(1.2);
						Kit.hoop(g2u0, (0.2 + (J.out(dt2ub / 0.4) * (0.6 + (k2u3 * 0.15)))) * S2u7, 0.07, R2u6, dt2ub * 1.5, 1.0 - (dt2ub / 0.4), J.obj("gap", (Object) (3.0), "step", (Object) (0.16)));
						g2u0.d--;
					}
				}
			}
			if (t2u1 < T0) {
				Kit.gather(g2u0, Kit.tipOf(CZ), t2u1, -0.2, T0, Kit.nn(8.0 + (k2u3 * 5.0)), 0.9, R2u6, 4.0, J.obj("life", (Object) (0.3)));
			}
			hitsOf(k2u3, F2u5, o2u4).forEach((Fn) a533 -> {
				Arr h2w1 = ((Arr) (J.arg(a533, 0)));
				double i2w2 = J.dbl(a533, 1);
				Arr q531 = h2w1;
				for (int i532 = 0; i532 < q531.size(); i532++) {
					double s2w3 = q531.n(i532);
					double q2w4 = t2u1 - s2w3;
					Arr f2w5 = ((Arr) (F2u5.at(i2w2)));
					if ((q2w4 < 0.0 || q2w4 > 0.45)) {
						continue;
					}
					Kit.burst(g2u0, f2w5.n(0.0), 1.2, f2w5.n(1.0), q2w4, 0.3, 5.0 + (k2u3 * 2.0), 0.7, 0.13, R2u6, i2w2 * 9.0, Double.NaN);
					{
						double j2w6 = 0.0;
						for (; j2w6 < 2.0 + k2u3; j2w6++) {
							double a2w7 = J.rnd(j2w6 * 3.0 + fl2ua + i2w2) * Kit.TAU;
							double y2w8 = 0.5 + (J.rnd(j2w6 + fl2ua) * 1.2);
							Kit.bolt(g2u0, Arr.of(f2w5.n(0.0) + (Math.cos(a2w7) * 0.42), y2w8, f2w5.n(1.0) + (Math.sin(a2w7) * 0.42)), Arr.of(f2w5.n(0.0) + (Math.cos(a2w7 + 1.3) * 0.45), y2w8 + 0.3, f2w5.n(1.0) + (Math.sin(a2w7 + 1.3) * 0.45)), fl2ua * 5.0 + j2w6, 0.1, 0.05, R2u6, 1.0 - (q2w4 * 2.0), Double.NaN);
						}
					}
				}
				return null;
			});
			double up2w9 = J.back(Kit.seg(t2u1, 0.0, 0.3));
			double go2wa = Kit.sm(t2u1, T0 - 0.1, T0 + 0.05, T0 + 0.4, T0 + 0.9);
			return null;
		}));
	}
}
