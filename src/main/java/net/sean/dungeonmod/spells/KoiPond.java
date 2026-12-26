package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class KoiPond {
	static final double CZ = 5.8;
	static final Arr N = Arr.of(1.0, 2.0, 4.0, 6.0);
	static final Arr RAD = Arr.of(2.4, 3.0, 3.6, 4.4);
	static final double TB = 3.35;
	static final double DL = 0.85;
	static final Arr MATES = Arr.all(Arr.all((Object) (-1.55), (Object) (-0.35), (Object) (-0.3), "bers"), Arr.all((Object) (3.15), (Object) (-1.2), (Object) (0.8), "mark"));
	static final Arr SIP = Arr.of(1.1, 1.75, 2.4, 3.05, 3.7);

	private KoiPond() {
	}

	static double LP(double i1q1) {
		return 1.35 + (i1q1 * 0.27);
	}

	static Arr swim(double i1q2, double n1q3, double t1q4, double k1q5, Arr F1q6, Obj o1q7) {
		double r01q8 = (RAD.n(k1q5) * J.SZ) * (0.45 + (0.4 * J.rnd(i1q2 * 3.0 + 1.0)));
		double a1q9 = (i1q2 / n1q3) * Kit.TAU + ((t1q4 * (1.25 + (J.rnd(i1q2) * 0.4))) * ((J.t(i1q2 % 2.0) && J.same(((String) (o1q7.get("leap"))), "cross")) ? -1.0 : 1.0));
		double v1qa = Kit.seg(t1q4, LP(i1q2), LP(i1q2) + DL);
		Arr f1qb = ((Arr) (F1q6.at(i1q2 % F1q6.size())));
		double h1qc = (1.8 + (k1q5 * 0.2)) * Math.sqrt(J.SZ);
		double x1qd = Kit.AIM.n(0.0) + (Math.cos(a1q9) * r01q8);
		double z1qe = Kit.AIM.n(1.0) + (Math.sin(a1q9) * r01q8);
		if (J.same(((String) (o1q7.get("leap"))), "spiral")) {
			double q1qf = Kit.sm(t1q4, 1.4, 2.3, 2.5, 3.0);
			double w1qg = a1q9 * 1.9;
			return Arr.of(Kit.lerp(x1qd, Math.cos(w1qg) * 1.1, q1qf), 0.1 + (q1qf * (1.2 + (i1q2 * 0.42))), Kit.lerp(z1qe, Kit.AIM.n(1.0) + (Math.sin(w1qg) * 1.1), q1qf));
		}
		double s1qh = Math.sin(v1qa * Kit.PI);
		return Arr.of(Kit.lerp(x1qd, f1qb.n(0.0), s1qh * 0.9), 0.1 + (((4.0 * h1qc) * v1qa) * (1.0 - v1qa)), Kit.lerp(z1qe, f1qb.n(1.0), s1qh * 0.9));
	}

	static void fish(Cuboids g1qi, Fn at1qj, double len1qk, String kind1ql, Arr R1qm, Arr G1qn, double t1qo, double seed1qp, double p8) {
		double c1qq = Double.isNaN(p8) ? 1.0 : p8;
		double n1qr = 8.0;
		double st1qs = len1qk / n1qr;
		Kit.spine(g1qi, at1qj, n1qr, st1qs, (Fn) a281 -> {
			double i1qt = J.dbl(a281, 0);
			double u1qu = J.dbl(a281, 1);
			double w1qv = (J.same(kind1ql, "eel") ? 0.13 * len1qk : (Arr.of(0.13, 0.19, 0.22, 0.22, 0.19, 0.14, 0.09, 0.06).n(i1qt)) * len1qk);
			double sway1qw = ((Math.sin(t1qo * 9.0 - (i1qt * 0.8) + seed1qp) * 0.035) * len1qk) * (i1qt / 3.0);
			double h1qx = w1qv * (J.same(kind1ql, "ray") ? 0.5 : 1.05);
			boolean patch1qy = J.rnd(i1qt * 3.1 + seed1qp) > 0.5;
			g1qi.t(sway1qw, 0.0, 0.0);
			Kit.cell(g1qi, 0.0, 0.0, 0.0, w1qv, h1qx, st1qs * 1.2, (patch1qy ? Kit.hue(G1qn, 0.35) : Kit.hue(R1qm, 0.02)), c1qq, 0.95);
			Kit.cell(g1qi, 0.0, (-h1qx) * 0.4, 0.0, w1qv * 0.7, h1qx * 0.3, st1qs * 1.1, ((Arr) (R1qm.at(0.0))), c1qq, Double.NaN);
			if (((!J.same(kind1ql, "ray") && i1qt > 1.0) && i1qt < 6.0)) {
				Kit.cell(g1qi, 0.0, h1qx * 0.72, 0.0, w1qv * 0.16, h1qx * 0.55, st1qs, Kit.hue(R1qm, 0.3), c1qq * 0.7, Double.NaN);
			}
			if (i1qt == 0.0) {
				Arr q275 = Arr.of(-1.0, 1.0);
				for (int i276 = 0; i276 < q275.size(); i276++) {
					double s1qz = q275.n(i276);
					Kit.cell(g1qi, (s1qz * w1qv) * 0.52, h1qx * 0.15, st1qs * 0.2, 0.035 * len1qk, 0.05 * len1qk, 0.05 * len1qk, Arr.of(0.1, 0.1, 0.14), c1qq, 1.0);
					if (J.same(kind1ql, "koi")) {
						Kit.cell(g1qi, (s1qz * w1qv) * 0.4, (-h1qx) * 0.4, st1qs * 0.7, 0.025 * len1qk, 0.025 * len1qk, 0.16 * len1qk, Kit.hue(G1qn, 0.1), c1qq, Double.NaN);
					}
				}
			}
			if ((i1qt == 2.0 && !J.same(kind1ql, "eel"))) {
				Arr q277 = Arr.of(-1.0, 1.0);
				for (int i278 = 0; i278 < q277.size(); i278++) {
					double s1r0 = q277.n(i278);
					g1qi.push().t((s1r0 * w1qv) * 0.5, (-h1qx) * 0.2, 0.0).ry(s1r0 * 0.5).rz((s1r0 * Math.sin(t1qo * 8.0 + seed1qp)) * 0.35);
					if (J.same(kind1ql, "ray")) {
						{
							double j1r1 = 0.0;
							for (; j1r1 < 4.0; j1r1++) {
								Kit.cell(g1qi, (s1r0 * (0.09 + (j1r1 * 0.1))) * len1qk, ((Math.sin(t1qo * 5.0 - (j1r1 * 0.8) + seed1qp) * 0.04) * len1qk) * j1r1, ((-0.02) * len1qk) * j1r1, 0.11 * len1qk, 0.05 * len1qk, (0.42 - (j1r1 * 0.09)) * len1qk, Kit.hue((j1r1 == 3.0 ? R1qm : G1qn), (j1r1 == 3.0 ? 0.05 : 0.3 + (j1r1 * 0.1))), c1qq, Double.NaN);
							}
						}
					} else {
						Kit.cell(g1qi, (s1r0 * 0.1) * len1qk, 0.0, 0.0, 0.2 * len1qk, 0.03 * len1qk, 0.13 * len1qk, Kit.hue(R1qm, 0.2), c1qq * 0.8, Double.NaN);
					}
					g1qi.d--;
				}
			}
			if (i1qt == n1qr - 1.0) {
				Arr q279 = Arr.of(-1.0, 1.0);
				for (int i280 = 0; i280 < q279.size(); i280++) {
					double s1r2 = q279.n(i280);
					g1qi.push().rx(s1r2 * 0.5).ry(Math.sin(t1qo * 9.0 - 6.0 + seed1qp) * 0.5);
					Kit.cell(g1qi, 0.0, (s1r2 * 0.05) * len1qk, (-0.12) * len1qk, 0.03 * len1qk, 0.12 * len1qk, 0.26 * len1qk, Kit.hue(R1qm, 0.15), c1qq * 0.85, Double.NaN);
					Kit.cell(g1qi, 0.0, (s1r2 * 0.08) * len1qk, (-0.22) * len1qk, 0.03 * len1qk, 0.1 * len1qk, 0.16 * len1qk, Kit.hue(R1qm, 0.35), c1qq * 0.6, Double.NaN);
					g1qi.d--;
				}
			}
			return null;
		});
	}

	static Arr mates(double k1r3) {
		return MATES.slice(0.0, (k1r3 > 1.0 ? 2.0 : 1.0));
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "koi-pond", "school", "water", "slot", "Z", "dur", (Object) (5.2), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "fish", "label", "Fish", "list", Arr.all(Arr.all("koi", "Koi"), Arr.all("ray", "Rays"), Arr.all("eel", "Eels"))), J.obj("id", "leap", "label", "They leap", "list", Arr.all(Arr.all("arc", "One by one"), Arr.all("cross", "Crossing"), Arr.all("spiral", "In a spiral")))), "hits", (Fn) a283 -> {
			double k1r4 = J.dbl(a283, 0);
			Arr F1r5 = ((Arr) (J.arg(a283, 1)));
			Obj o1r6 = ((Obj) (J.arg(a283, 2)));
			return F1r5.map((Fn) a282 -> {
				Arr f1r7 = ((Arr) (J.arg(a282, 0)));
				double i1r8 = J.dbl(a282, 1);
				Arr h1r9 = new Arr();
				{
					double j1ra = 0.0;
					for (; j1ra < N.n(k1r4); j1ra++) {
						if ((j1ra % F1r5.size() == i1r8 || J.same(((String) (o1r6.get("leap"))), "spiral"))) {
							h1r9.push((Object) ((J.same(((String) (o1r6.get("leap"))), "spiral") ? 1.9 + (i1r8 * 0.1) : LP(j1ra) + (DL * 0.5))));
						}
					}
				}
				if (k1r4 > 2.0) {
					h1r9.push((Object) (TB + 0.03));
				}
				return h1r9.slice(0.0, (J.same(((String) (o1r6.get("leap"))), "spiral") ? 1.0 : 9.0)).concat(((k1r4 > 2.0 && J.same(((String) (o1r6.get("leap"))), "spiral")) ? Arr.of(TB + 0.03) : new Arr()));
			});
		}, "cast", (Fn) a300 -> {
			Cuboids g1rb = ((Cuboids) (J.arg(a300, 0)));
			double t1rc = J.dbl(a300, 1);
			Obj env1rd = ((Obj) (J.arg(a300, 2)));
			double k1re = J.dbl(a300, 3);
			Obj o1rf = ((Obj) (J.arg(a300, 4)));
			Arr F1rg = ((Arr) (J.arg(a300, 5)));
			Obj cam1rh = ((Obj) (J.arg(a300, 6)));
			Fn[] S11ri = {null};
			S11ri[0] = (Fn) a284 -> {
				return (Object) (Math.sqrt(J.SZ));
			};
			Arr R1rj = Kit.pal("water");
			Arr G1rk = Kit.pal((J.same(((String) (o1rf.get("fish"))), "koi") ? "fire" : (J.same(((String) (o1rf.get("fish"))), "ray") ? "peacock" : "storm")));
			boolean own1rl = !(J.t(J.COLOR));
			Arr W1rm = (own1rl ? Mat.many("water") : Mat.many("waterG"));
			Arr D1rn = (own1rl ? Mat.many("deep") : Mat.many("deepG"));
			double an1ro = Math.floor(t1rc * 6.0) % 6.0;
			double r1rp = RAD.n(k1re) * J.SZ;
			double op1rq = J.out(Kit.seg(t1rc, 0.4, 1.0)) * r1rp;
			double dr1rr = Kit.seg(t1rc, 3.9, 4.8);
			double n1rs = Math.ceil(r1rp * 2.0) + 1.0;
			double X1rt = Kit.AIM.n(0.0);
			double Z1ru = Kit.AIM.n(1.0);
			Arr rip1rv = Arr.all(Arr.of(X1rt, Z1ru, 0.4));
			if (k1re > 1.0) {
			}
			if (!J.same(((String) (o1rf.get("leap"))), "spiral")) {
				{
					double i1rw = 0.0;
					for (; i1rw < N.n(k1re); i1rw++) {
						Arr q285 = Arr.of(LP(i1rw), LP(i1rw) + DL);
						for (int i286 = 0; i286 < q285.size(); i286++) {
							double q1rx = q285.n(i286);
							if ((t1rc > q1rx && t1rc < q1rx + 0.9)) {
								Arr p1ry = swim(i1rw, N.n(k1re), q1rx, k1re, F1rg, o1rf);
								rip1rv.push(Arr.of(p1ry.n(0.0), p1ry.n(2.0), q1rx));
							}
						}
					}
				}
			}
			if (k1re > 2.0) {
				rip1rv.push(Arr.of((-3.0) * J.SZ, Z1ru, 2.75), Arr.of(X1rt + (2.8 * J.SZ), Z1ru, TB + 0.12));
			}
			if ((op1rq > 0.0 && dr1rr < 1.0)) {
				{
					double x1rz = -n1rs;
					for (; x1rz < n1rs; x1rz++) {
						{
							double z1s0 = -n1rs;
							for (; z1s0 < n1rs; z1s0++) {
								double cx1s1 = (x1rz + 0.5) / 2.0;
								double cz1s2 = (z1s0 + 0.5) / 2.0;
								double d1s3 = J.hypot(cx1s1, cz1s2);
								double id1s4 = x1rz * 31.0 + (z1s0 * 17.0);
								double edge1s5 = r1rp * (0.92 + (0.08 * Math.sin(Math.atan2(cz1s2, cx1s1) * 5.0 + 1.0)));
								if ((d1s3 > Math.min(op1rq, edge1s5) || J.rnd(id1s4) < dr1rr * 1.2 - ((1.0 - (d1s3 / r1rp)) * 0.2))) {
									continue;
								}
								double h1s6 = 0.05;
								boolean foam1s7 = d1s3 > Math.min(op1rq, edge1s5) - 0.45;
								Arr q287 = rip1rv;
								for (int i288 = 0; i288 < q287.size(); i288++) {
									Arr q289 = (Arr) (q287.at(i288));
									double a1s8 = q289.n(0);
									double b1s9 = q289.n(1);
									double q1sa = q289.n(2);
									double e1sb = J.hypot(X1rt + cx1s1 - a1s8, Z1ru + cz1s2 - b1s9);
									double w1sc = (t1rc - q1sa) * 3.4;
									if ((Math.abs(e1sb - w1sc) < 0.3 && w1sc < 3.4)) {
										h1s6 = 0.16;
										foam1s7 = w1sc < 1.6;
									}
								}
								g1rb.b((foam1s7 ? Mat.of("foam") : (h1s6 > 0.1 ? ((Mat) (W1rm.at(an1ro))) : ((Mat) (D1rn.at((an1ro + ((double) ((int) (id1s4) & (int) (1.0)))) % 6.0))))), X1rt + cx1s1, h1s6 / 2.0, Z1ru + cz1s2, 0.5, h1s6, 0.5, J.look((own1rl ? (foam1s7 ? ((Arr) (null)) : Arr.of(1.2, 1.25, 1.2)) : ((Arr) ((foam1s7 ? R1rj.at(0.0) : R1rj.at(2.0))))), Kit.snap((foam1s7 ? 0.7 : 0.5) * (1.0 - dr1rr), 8.0), 0.3, 0.0, x1rz * 8.0, z1s0 * 8.0));
							}
						}
					}
				}
			}
			if (t1rc < 0.5) {
				double u1sd = Kit.seg(t1rc, 0.12, 0.42);
				if (u1sd > 0.0) {
					Kit.mote(g1rb, Kit.lerp(0.45, X1rt, u1sd), 2.3 + (Math.sin(u1sd * Kit.PI) * 1.2) - (u1sd * 2.1), Kit.lerp(CZ - 1.4, Z1ru, u1sd), 0.3, Kit.hue(R1rj, 0.1), Double.NaN, (Mat) null);
				}
			}
			Kit.burst(g1rb, X1rt, 0.2, Z1ru, t1rc - 0.42, 0.4, 10.0 + (k1re * 4.0), 1.2, 0.18, R1rj, 3.0, 0.8);
			mates(k1re).forEach((Fn) a293 -> {
				Arr m1se = ((Arr) (J.arg(a293, 0)));
				double j1sf = J.dbl(a293, 1);
				Kit.healed(g1rb, cam1rh, m1se, t1rc, 0.4 + (j1sf * 0.12), SIP.map((Fn) a290 -> {
					double s1sg = J.dbl(a290, 0);
					return Arr.of(s1sg + (j1sf * 0.12), 0.06 + (k1re * 0.012));
				}), R1rj, 3.0 + ((k1re > 1.0) ? 1.0 : 0.0), j1sf * 60.0);
				Arr q291 = SIP;
				for (int i292 = 0; i292 < q291.size(); i292++) {
					double s1sh = q291.n(i292);
					double q1si = t1rc - s1sh - (j1sf * 0.12);
					if ((q1si > 0.0 && q1si < 0.9)) {
						g1rb.push().t(m1se.n(0.0), 0.13, m1se.n(1.0));
						Kit.hoop(g1rb, 0.35 + (J.out(q1si / 0.9) * 0.75), 0.07, R1rj, 0.05 + (q1si * 0.3), 1.0 - (q1si / 0.9), J.obj("step", (Object) (0.2)));
						g1rb.d--;
					}
				}
				return null;
			});
			if (!J.same(((String) (o1rf.get("leap"))), "spiral")) {
				{
					double i1sj = 0.0;
					for (; i1sj < N.n(k1re); i1sj++) {
						Arr f1sk = ((Arr) (F1rg.at(i1sj % F1rg.size())));
						double q1sl = Kit.seg(t1rc, LP(i1sj) - 0.55, LP(i1sj) - 0.1);
						double c1sm = q1sl * (1.0 - Kit.seg(t1rc, LP(i1sj) + (DL * 0.4), LP(i1sj) + (DL * 0.6)));
						if (c1sm > 0.05) {
							g1rb.push().t(f1sk.n(0.0), 0.14, f1sk.n(1.0));
							Kit.hoop(g1rb, (1.15 - (q1sl * 0.45)) * J.num(J.call(S11ri[0])), 0.08, G1rk, 0.15, c1sm, J.obj("gap", (Object) (4.0), "spin", (Object) (t1rc * 3.0)));
							g1rb.d--;
						}
					}
				}
			}
			double len1sn = 1.6 + (k1re * 0.22);
			{
				double i1so = 0.0;
				for (; i1so < N.n(k1re); i1so++) {
					double i1so_ = i1so;
					double s01sp = 0.85 + (i1so_ * 0.06);
					double q1sq = Kit.seg(t1rc, s01sp, s01sp + 0.3) * (1.0 - Kit.seg(t1rc, 3.7, 4.1));
					if (q1sq <= 0.0) {
						continue;
					}
					double w1sr = 4.4;
					fish(g1rb, (Fn) a294 -> {
				double s1ss = J.dbl(a294, 0);
				return swim(i1so_, N.n(k1re), t1rc - (s1ss / w1sr), k1re, F1rg, o1rf);
			}, (len1sn * J.back(q1sq)) * J.num(J.call(S11ri[0])), ((String) (o1rf.get("fish"))), R1rj, G1rk, t1rc, i1so_ * 3.0, 1.0);
					if (!J.same(((String) (o1rf.get("leap"))), "spiral")) {
						Arr q295 = Arr.all(Arr.of(LP(i1so_), 0.0), Arr.of(LP(i1so_) + DL, 1.0));
						for (int i296 = 0; i296 < q295.size(); i296++) {
							Arr q297 = (Arr) (q295.at(i296));
							double e1st = q297.n(0);
							double m1su = q297.n(1);
							Arr p1sv = swim(i1so_, N.n(k1re), e1st, k1re, F1rg, o1rf);
							double dt1sw = t1rc - e1st;
							Kit.burst(g1rb, p1sv.n(0.0), 0.15, p1sv.n(2.0), dt1sw, 0.45, 8.0 + (k1re * 2.0), 0.9, 0.16, R1rj, i1so_ * 9.0 + m1su, 0.9);
						}
					}
					double v1sx = t1rc - LP(i1so_);
					if (((v1sx > 0.0 && v1sx < DL + 0.4) && !J.same(((String) (o1rf.get("leap"))), "spiral"))) {
						{
							double j1sy = 0.0;
							for (; j1sy < 8.0; j1sy++) {
								double e1sz = LP(i1so_) + ((j1sy / 8.0) * DL);
								double dt1t0 = t1rc - e1sz;
								if ((dt1t0 > 0.0 && dt1t0 < 0.45)) {
									Arr p1t1 = swim(i1so_, N.n(k1re), e1sz, k1re, F1rg, o1rf);
									Kit.mote(g1rb, p1t1.n(0.0) + Kit.rr(j1sy, -0.2, 0.2), p1t1.n(1.0) - ((dt1t0 * dt1t0) * 6.0), p1t1.n(2.0) + Kit.rr(j1sy + 3.0, -0.2, 0.2), 0.12, Kit.hue(R1rj, 0.1 + dt1t0), 0.9, (Mat) null);
								}
							}
						}
					}
				}
			}
			if (k1re > 1.0) {
				double m1t2 = Kit.xn((k1re > 2.0 ? 11.0 : 7.0));
				{
					double i1t3 = 0.0;
					for (; i1t3 < m1t2; i1t3++) {
						double a1t4 = i1t3 * 2.4 + 0.6;
						double d1t5 = r1rp * (0.55 + (0.36 * J.rnd(i1t3 + 2.0)));
						double q1t6 = J.back(Kit.seg(t1rc, 0.9 + (i1t3 * 0.05), 1.2 + (i1t3 * 0.05))) * (1.0 - Kit.seg(t1rc, 3.8, 4.3));
						if (q1t6 <= 0.0) {
							continue;
						}
						double x1t7 = X1rt + (Math.cos(a1t4 + (t1rc * 0.06)) * d1t5);
						double z1t8 = Z1ru + (Math.sin(a1t4 + (t1rc * 0.06)) * d1t5);
						Arr L1t9 = Kit.pal("nature");
						Arr P1ta = Kit.pal("rose");
						double s1tb = (0.36 + (J.rnd(i1t3) * 0.22)) * q1t6;
						g1rb.push().t(x1t7, 0.1 + (Math.sin(t1rc * 2.0 + i1t3) * 0.02), z1t8).ry(i1t3);
						Kit.cell(g1rb, 0.0, 0.0, 0.0, s1tb * 1.5, 0.05, s1tb, Kit.hue(L1t9, 0.5), 0.95, 0.7);
						Kit.cell(g1rb, 0.0, 0.0, s1tb * 0.35, s1tb, 0.05, s1tb * 0.8, Kit.hue(L1t9, 0.4), 0.95, 0.7);
						if (i1t3 % 2.0 == 0.0) {
							{
								double j1tc = 0.0;
								for (; j1tc < 7.0; j1tc++) {
									g1rb.push().t(0.0, 0.06, 0.0).ry((j1tc / 7.0) * Kit.TAU).rx(-0.7);
									Kit.cell(g1rb, 0.0, 0.15 * q1t6, 0.0, 0.12, 0.28 * q1t6, 0.05, Kit.hue(P1ta, 0.1 + ((j1tc % 2.0) * 0.25)), 1.0, Double.NaN);
									g1rb.d--;
								}
							}
						}
						g1rb.d--;
						if (i1t3 % 2.0 == 0.0) {
							Kit.mote(g1rb, x1t7, 0.22, z1t8, 0.11, ((Arr) (Kit.pal("gold").at(1.0))), Double.NaN, (Mat) null);
						}
					}
				}
			}
			if (k1re == 3.0) {
				double u1td = (t1rc - 2.75) / (TB - 2.75 + 0.12);
				Fn P1tf = (Fn) a298 -> {
				double v1te = J.dbl(a298, 0);
				return Arr.of(Kit.lerp(-3.4, 3.2, v1te) * J.SZ, -0.7 + ((Math.sin(Kit.c01(v1te) * Kit.PI) * 5.2) * Math.sqrt(J.SZ)), Z1ru + (Math.sin(v1te * 3.0) * 0.5));
			};
				if ((u1td > 0.0 && u1td < 1.25)) {
					fish(g1rb, (Fn) a299 -> {
				double s1tg = J.dbl(a299, 0);
				double v1th = u1td - (s1tg / 9.0);
				return (v1th < 0.0 ? Arr.of((-3.4) * J.SZ - (0.1 * s1tg), -0.7 - (s1tg * 0.4), Z1ru) : (v1th > 1.0 ? Arr.of(3.2 * J.SZ, -0.7 - ((v1th - 1.0) * 9.0), Z1ru) : ((Arr) (J.call(P1tf, (Object) v1th)))));
			}, 4.6 * Math.sqrt(J.SZ), ((String) (o1rf.get("fish"))), R1rj, G1rk, t1rc * 0.55, 40.0, 1.0 - Kit.seg(u1td, 1.05, 1.25));
				}
				{
					double i1ti = 0.0;
					for (; i1ti < 40.0; i1ti++) {
						double e1tj = i1ti / 40.0;
						double dt1tk = t1rc - Kit.lerp(2.75, TB + 0.1, e1tj);
						if ((dt1tk < 0.0 || dt1tk > 0.7)) {
							continue;
						}
						Arr p1tl = ((Arr) (J.call(P1tf, (Object) e1tj)));
						Kit.mote(g1rb, p1tl.n(0.0) + Kit.rr(i1ti, -0.7, 0.7), p1tl.n(1.0) + Kit.rr(i1ti + 1.0, -0.8, 0.4) - ((dt1tk * dt1tk) * 7.0), p1tl.n(2.0) + Kit.rr(i1ti + 2.0, -0.7, 0.7), 0.2 * (1.0 - dt1tk), Kit.hue(R1rj, J.rnd(i1ti) * 0.5), Double.NaN, (Mat) null);
					}
				}
				Kit.burst(g1rb, 3.0 * J.SZ, 0.3, Z1ru, t1rc - TB - 0.06, 0.6, 40.0, 2.8, 0.3, R1rj, 80.0, 1.6);
				Kit.burst(g1rb, (-3.2) * J.SZ, 0.3, Z1ru, t1rc - 2.8, 0.5, 24.0, 2.0, 0.24, R1rj, 81.0, 1.2);
			}
			if ((t1rc > 0.7 && t1rc < 4.2)) {
			}
			double up1tm = J.back(Kit.seg(t1rc, 0.0, 0.2));
			double dn1tn = J.in2(Kit.seg(t1rc, 0.2, 0.4));
			double wv1to = ((t1rc > 1.2 && t1rc < 3.6) ? Math.sin(t1rc * 3.2) * 0.25 : 0.0);
			double rc1tp = J.io(Kit.seg(t1rc, 3.7, 4.2));
			return null;
		}));
	}
}
