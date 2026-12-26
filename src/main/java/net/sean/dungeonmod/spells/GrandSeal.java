package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class GrandSeal {
	static final double CZ = 7.6;
	static final double TF = 4.35;
	static final Arr RAD = Arr.of(2.6, 3.5, 4.6, 6.4);

	private GrandSeal() {
	}

	static void disc(Cuboids g2q2, double i2q3, double r2q4, Arr R2q5, Arr G2q6, double c2q7, double q2q8, double a2q9, double t2qa, double S2qb) {
		Kit.hoop(g2q2, r2q4, 0.13, R2q5, 0.1, c2q7, J.obj("q", (Object) q2q8, "spin", (Object) a2q9));
		if (i2q3 % 5.0 == 0.0) {
			Kit.runes(g2q2, r2q4 * 0.87, 0.075 * S2qb, Math.max(8.0, Math.floor(r2q4 * 4.6 + .5)), G2q6, 0.2, c2q7, J.obj("q", (Object) q2q8, "spin", (Object) (a2q9 * 0.6), "run", (Object) (t2qa * 0.7)));
			Kit.hoop(g2q2, r2q4 * 0.74, 0.08, R2q5, 0.35, c2q7, J.obj("q", (Object) q2q8, "spin", (Object) (-a2q9)));
			Kit.poly(g2q2, r2q4 * 0.72, 7.0, 3.0, 0.08, R2q5, 0.2, c2q7, J.obj("q", (Object) q2q8, "spin", (Object) (-a2q9)));
		}
		if (i2q3 % 5.0 == 1.0) {
			Kit.poly(g2q2, r2q4 * 0.96, 8.0, 3.0, 0.08, R2q5, 0.15, c2q7, J.obj("q", (Object) q2q8, "spin", (Object) a2q9));
			Kit.hoop(g2q2, r2q4 * 0.42, 0.09, G2q6, 0.2, c2q7, J.obj("q", (Object) q2q8, "spin", (Object) (-a2q9)));
			{
				double j2qc = 0.0;
				for (; j2qc < 8.0; j2qc++) {
					if (j2qc / 8.0 < q2q8) {
						Kit.mote(g2q2, Math.cos((j2qc / 8.0) * Kit.TAU + a2q9) * r2q4, 0.05, Math.sin((j2qc / 8.0) * Kit.TAU + a2q9) * r2q4, 0.24 * S2qb, ((Arr) (G2q6.at(1.0))), c2q7, (Mat) null);
					}
				}
			}
		}
		if (i2q3 % 5.0 == 2.0) {
			Kit.gear(g2q2, r2q4 * 0.84, Math.max(8.0, Math.floor(r2q4 * 6.0 + .5)), 0.1, G2q6, 0.25, c2q7 * q2q8, -a2q9, 6.0);
			Kit.poly(g2q2, r2q4 * 0.5, 3.0, 1.0, 0.07, R2q5, 0.1, c2q7, J.obj("q", (Object) q2q8, "spin", (Object) a2q9));
			Kit.poly(g2q2, r2q4 * 0.5, 3.0, 1.0, 0.07, R2q5, 0.1, c2q7, J.obj("q", (Object) q2q8, "spin", (Object) (a2q9 + Kit.PI)));
		}
		if (i2q3 % 5.0 == 3.0) {
			{
				double j2qd = 0.0;
				for (; j2qd < 6.0; j2qd++) {
					Arr p2qe = Kit.spot(r2q4 * 0.56, (j2qd / 6.0) * Kit.TAU + a2q9, Double.NaN);
					g2q2.push().t(p2qe.n(0.0), 0.0, p2qe.n(2.0));
					Kit.hoop(g2q2, r2q4 * 0.4, 0.08, (J.t(j2qd % 2.0) ? G2q6 : R2q5), 0.25, c2q7, J.obj("q", (Object) q2q8, "spin", (Object) ((-a2q9) * 2.0), "step", (Object) (0.24)));
					g2q2.d--;
				}
			}
		}
		if (i2q3 % 5.0 == 4.0) {
			Kit.poly(g2q2, r2q4 * 0.98, 4.0, 1.0, 0.09, R2q5, 0.2, c2q7, J.obj("q", (Object) q2q8, "spin", (Object) a2q9));
			Kit.poly(g2q2, r2q4 * 0.98, 4.0, 1.0, 0.09, R2q5, 0.2, c2q7, J.obj("q", (Object) q2q8, "spin", (Object) (a2q9 + (Kit.PI / 4.0))));
			Kit.runes(g2q2, r2q4 * 0.5, 0.075 * S2qb, 8.0, G2q6, 0.15, c2q7, J.obj("q", (Object) q2q8, "spin", (Object) (-a2q9), "run", (Object) (-t2qa)));
		}
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "grand-seal", "school", "arcane", "ult", (Object) true, "slot", "Q, ultimate", "dur", (Object) (7.0), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "seal", "label", "Seal", "list", Arr.all(Arr.all("tower", "Tower"), Arr.all("sphere", "Sphere"), Arr.all("flower", "Flower"))), J.obj("id", "end", "label", "Finish", "list", Arr.all(Arr.all("beam", "Beam"), Arr.all("letters", "Falling letters"), Arr.all("lock", "Lock shut")))), "cast", (Fn) a508 -> {
			Cuboids g2qf = ((Cuboids) (J.arg(a508, 0)));
			double t2qg = J.dbl(a508, 1);
			Obj env2qh = ((Obj) (J.arg(a508, 2)));
			double k2qi = J.dbl(a508, 3);
			Obj o2qj = ((Obj) (J.arg(a508, 4)));
			Arr F2qk = ((Arr) (J.arg(a508, 5)));
			Arr R2ql = Kit.pal("arcane");
			Arr G2qm = Kit.pal("gold");
			double r2qn = RAD.n(k2qi) * J.SZ;
			double S2qo = Math.sqrt(J.SZ);
			double dt2qp = t2qg - TF;
			double X2qq = Kit.AIM.n(0.0);
			double Z2qr = Kit.AIM.n(1.0);
			double line2qs = J.io(Kit.seg(t2qg, 3.7, TF - 0.1));
			double c2qt = 1.0 - Kit.seg(dt2qp, 0.5, 1.3);
			double M2qu = Arr.of(1.0, 2.0, 4.0, 6.0).n(k2qi);
			double wind2qv = t2qg * 0.45 + (J.in2(Kit.seg(t2qg, 2.8, TF)) * 4.0);
			if ((t2qg > 0.5 && c2qt > 0.0)) {
			}
			if ((t2qg > 1.5 && c2qt > 0.0)) {
			}
			if (c2qt > 0.05) {
				g2qf.push().t(X2qq, 0.05, Z2qr);
				disc(g2qf, 0.0, r2qn * 0.8, R2ql, G2qm, c2qt, J.io(Kit.seg(t2qg, 0.35, 1.3)), wind2qv * 0.6, t2qg, S2qo);
				if (k2qi > 0.0) {
					Kit.poly(g2qf, r2qn * 0.36, 5.0, 2.0, 0.08, G2qm, 0.2, c2qt, J.obj("q", (Object) (Kit.seg(t2qg, 0.9, 1.5)), "spin", (Object) wind2qv));
				}
				if (k2qi == 3.0) {
					Kit.hoop(g2qf, r2qn * 1.12, 0.12, R2ql, 0.3, Kit.xc(c2qt), J.obj("q", (Object) (J.io(Kit.seg(t2qg, 0.9, 2.1))), "spin", (Object) ((-wind2qv) * 0.3)));
					Kit.runes(g2qf, r2qn * 1.24, 0.13 * S2qo, 30.0, R2ql, 0.1, Kit.xc(c2qt), J.obj("q", (Object) (J.io(Kit.seg(t2qg, 1.1, 2.4))), "spin", (Object) ((-wind2qv) * 0.3), "run", (Object) (t2qg * 0.5)));
					Kit.hoop(g2qf, r2qn * 1.36, 0.12, R2ql, 0.3, Kit.xc(c2qt), J.obj("q", (Object) (J.io(Kit.seg(t2qg, 1.3, 2.5))), "spin", (Object) ((-wind2qv) * 0.3)));
				}
				g2qf.d--;
				double shut2qw = (J.same(((String) (o2qj.get("end"))), "lock") ? J.in_(Kit.seg(t2qg, TF - 0.3, TF)) : 0.0);
				double fly2qx = (dt2qp > 0.0 ? J.out(Kit.seg(dt2qp, 0.0, 0.8)) : 0.0);
				if (J.same(((String) (o2qj.get("seal"))), "tower")) {
					{
						double i2qy = 0.0;
						for (; i2qy < M2qu; i2qy++) {
							double s02qz = 1.15 + (i2qy * 0.24);
							double q2r0 = J.io(Kit.seg(t2qg, s02qz, s02qz + 0.75));
							if (q2r0 <= 0.0) {
								continue;
							}
							double y2r1 = ((2.9 + (i2qy * (1.35 - (k2qi * 0.08)))) * S2qo) * (1.0 - (shut2qw * 0.85)) + (Math.sin(t2qg * 1.3 + i2qy) * 0.08) + ((fly2qx * i2qy) * 0.4);
							double tilt2r2 = (Math.sin(i2qy * 2.1 + (t2qg * 0.8)) * 0.3) * (1.0 - line2qs);
							double rad2r3 = (r2qn * (Arr.of(0.62, 0.86, 0.5, 0.74, 0.4, 0.95).n(i2qy))) * (1.0 + (fly2qx * 0.35));
							g2qf.push().t(X2qq, y2r1, Z2qr).rx(tilt2r2).rz((tilt2r2 * 0.7) * (J.t(i2qy % 2.0) ? 1.0 : -1.0));
							disc(g2qf, i2qy + 1.0, rad2r3, (J.t(i2qy % 2.0) ? R2ql : R2ql), G2qm, c2qt, q2r0, (wind2qv * (J.t(i2qy % 2.0) ? -1.0 : 1.0)) * (0.6 + (i2qy * 0.12)), t2qg, S2qo);
							g2qf.d--;
						}
					}
				}
				if (J.same(((String) (o2qj.get("seal"))), "sphere")) {
					double H2r4 = ((3.0 + (k2qi * 0.5)) * S2qo) * (1.0 - (shut2qw * 0.6));
					double rad2r5 = ((r2qn * 0.62) * (1.0 - (shut2qw * 0.5))) * (1.0 + (fly2qx * 0.4));
					double q02r6 = J.io(Kit.seg(t2qg, 1.2, 2.0));
					g2qf.push().t(X2qq, H2r4, Z2qr);
					{
						double i2r7 = 0.0;
						for (; i2r7 < M2qu + 1.0; i2r7++) {
							double q2r8 = J.io(Kit.seg(t2qg, 1.2 + (i2r7 * 0.2), 2.0 + (i2r7 * 0.2)));
							double a2r9 = ((wind2qv * (1.0 - (line2qs * 0.0))) * (J.t(i2r7 % 2.0) ? -1.0 : 1.0)) * (0.7 + (i2r7 * 0.13));
							g2qf.push().ry(a2r9).rx(((i2r7 + 1.0) * 0.62) * (1.0 - line2qs) + (((line2qs * Kit.PI) / 2.0) * (i2r7 % 2.0)));
							Kit.hoop(g2qf, rad2r5 * (1.0 - (i2r7 * 0.07)), 0.13, (i2r7 % 3.0 == 1.0 ? G2qm : R2ql), 0.1 + ((i2r7 % 3.0) * 0.1), c2qt, J.obj("q", (Object) q2r8, "step", (Object) (0.24)));
							if (i2r7 % 2.0 == 0.0) {
								Kit.runes(g2qf, rad2r5 * (0.9 - (i2r7 * 0.07)), 0.075 * S2qo, 14.0 + (k2qi * 2.0), (J.t(i2r7 % 4.0) ? R2ql : G2qm), 0.15, c2qt, J.obj("q", (Object) q2r8, "up", (Object) true, "run", (Object) (t2qg * 0.8)));
							}
							if (i2r7 % 3.0 == 1.0) {
								Kit.poly(g2qf, rad2r5 * (1.0 - (i2r7 * 0.07)), 6.0, 2.0, 0.07, R2ql, 0.3, c2qt, J.obj("q", (Object) q2r8));
							}
							g2qf.d--;
						}
					}
					Kit.orb(g2qf, (((0.32 + (k2qi * 0.07)) * S2qo) * q02r6) * (1.0 + (0.1 * Math.sin(t2qg * 9.0))), 3.0, (Fn) a505 -> {
				double x2ra = J.dbl(a505, 0);
				double y2rb = J.dbl(a505, 1);
				double z2rc = J.dbl(a505, 2);
				return J.obj("k", Kit.hue(R2ql, 0.05 + (0.3 * Math.abs(Math.sin(y2rb * 4.0 + (t2qg * 3.0))))), "c", (Object) c2qt, "g", (Object) (1.0));
			});
					{
						double i2rd = 0.0;
						for (; i2rd < 6.0; i2rd++) {
							double a2re = (i2rd / 6.0) * Kit.TAU + (t2qg * 2.0);
							Kit.mote(g2qf, (Math.cos(a2re) * rad2r5) * 0.5, Math.sin(a2re * 2.0) * 0.3, (Math.sin(a2re) * rad2r5) * 0.5, 0.17, ((Arr) (G2qm.at(1.0))), c2qt * q02r6, (Mat) null);
						}
					}
					g2qf.d--;
				}
				if (J.same(((String) (o2qj.get("seal"))), "flower")) {
					double H2rf = ((3.0 + (k2qi * 0.55)) * S2qo) * (1.0 - (shut2qw * 0.8));
					double n2rg = Arr.of(4.0, 6.0, 8.0, 10.0).n(k2qi);
					g2qf.push().t(X2qq, H2rf, Z2qr).rx((-0.12) * (1.0 - line2qs));
					disc(g2qf, 1.0, r2qn * 0.4, R2ql, G2qm, c2qt, J.io(Kit.seg(t2qg, 1.2, 1.9)), wind2qv, t2qg, S2qo);
					{
						double i2rh = 0.0;
						for (; i2rh < n2rg; i2rh++) {
							double q2ri = J.back(Kit.seg(t2qg, 1.7 + (i2rh * 0.08), 2.3 + (i2rh * 0.08)));
							double a2rj = (i2rh / n2rg) * Kit.TAU + (wind2qv * 0.35);
							if (q2ri <= 0.0) {
								continue;
							}
							g2qf.push().ry(-a2rj).t((r2qn * 0.66) * (1.0 + (fly2qx * 0.5)), 0.0, 0.0).rz((0.5 - (line2qs * 0.5)) * (1.0 - shut2qw) + (shut2qw * (-1.2)));
							disc(g2qf, (J.t(i2rh % 2.0) ? 4.0 : 3.0), (r2qn * 0.26) * q2ri, (J.t(i2rh % 2.0) ? G2qm : R2ql), (J.t(i2rh % 2.0) ? R2ql : G2qm), c2qt, Kit.c01(q2ri), (-wind2qv) * 1.5, t2qg, S2qo * 0.8);
							g2qf.d--;
						}
					}
					if (k2qi > 1.0) {
						Kit.hoop(g2qf, r2qn * 0.97, 0.1, R2ql, 0.3, Kit.xc(c2qt), J.obj("q", (Object) (Kit.seg(t2qg, 2.4, 3.1)), "spin", (Object) ((-wind2qv) * 0.5), "gap", (Object) (4.0)));
						Kit.runes(g2qf, r2qn * 1.06, 0.085 * S2qo, 20.0, G2qm, 0.2, Kit.xc(c2qt), J.obj("q", (Object) (Kit.seg(t2qg, 2.5, 3.2)), "spin", (Object) ((-wind2qv) * 0.5), "run", (Object) t2qg));
					}
					g2qf.d--;
				}
			}
			double L2rk = Kit.nn(4.0 + (k2qi * 7.0));
			if ((t2qg > 1.2 && dt2qp < 0.3)) {
				{
					double i2rl = 0.0;
					for (; i2rl < L2rk; i2rl++) {
						double v2rm = (t2qg * 0.42 + J.rnd(i2rl)) % 1.0;
						double a2rn = i2rl * 2.4 + (v2rm * 2.0);
						double d2ro = (r2qn * (0.75 - (v2rm * 0.45))) * (0.6 + (J.rnd(i2rl + 3.0) * 0.5));
						double y2rp = (v2rm * (3.0 + (k2qi * 1.4))) * S2qo;
						g2qf.push().t(X2qq + (Math.cos(a2rn) * d2ro), y2rp + 0.3, Z2qr + (Math.sin(a2rn) * d2ro)).ry(-a2rn + (Kit.PI / 2.0) + t2qg);
						Kit.rune(g2qf, i2rl, 0.06 * S2qo, (J.t(i2rl % 3.0) ? R2ql : G2qm), 0.1 + (v2rm * 0.5), Math.sin(v2rm * Kit.PI) * Kit.seg(t2qg, 1.2, 1.8), Double.NaN);
						g2qf.d--;
					}
				}
			}
			if ((line2qs > 0.0 && dt2qp < 0.0)) {
				double q2rq = line2qs;
				{
					double i2rr = 0.0;
					for (; i2rr < 4.0 + (k2qi * 2.0); i2rr++) {
						double a2rs = (i2rr / (4.0 + (k2qi * 2.0))) * Kit.TAU + (t2qg * 3.0);
						Arr p2rt = Kit.spot((r2qn * 0.8) * (1.0 - (q2rq * 0.6)), a2rs, Double.NaN);
						Kit.glowRod(g2qf, Arr.of(X2qq + p2rt.n(0.0), 0.1, Z2qr + p2rt.n(2.0)), Arr.of(X2qq, (5.0 + (k2qi * 1.2)) * S2qo, Z2qr), 0.07, (J.t(i2rr % 2.0) ? G2qm : R2ql), 0.3 - (q2rq * 0.2), q2rq * 0.8);
					}
				}
				Kit.mote(g2qf, X2qq, (5.0 + (k2qi * 1.2)) * S2qo, Z2qr, (0.5 * q2rq) * S2qo, ((Arr) (R2ql.at(0.0))), Double.NaN, (Mat) null);
			}
			if (dt2qp > 0.0) {
				double u2ru = dt2qp / 1.1;
				double H2rv = (6.0 + (k2qi * 2.0)) * S2qo;
				if (J.same(((String) (o2qj.get("end"))), "beam")) {
					double q2rw = Kit.sm(dt2qp, 0.0, 0.07, 0.55, 1.1);
					Kit.lightshaft(g2qf, X2qq, Z2qr, 0.0, H2rv, ((0.55 + (k2qi * 0.3)) * S2qo) * (0.7 + (0.3 * q2rw)), t2qg, R2ql, q2rw);
					if ((k2qi > 0.0 && q2rw > 0.05)) {
						{
							double i2rx = 0.0;
							for (; i2rx < 10.0 + (k2qi * 7.0); i2rx++) {
								double v2ry = (i2rx / (10.0 + (k2qi * 7.0)) + (t2qg * 0.9)) % 1.0;
								double a2rz = v2ry * 14.0 + i2rx;
								double d2s0 = (1.0 + (k2qi * 0.4)) * S2qo;
								g2qf.push().t(X2qq + (Math.cos(a2rz) * d2s0), v2ry * H2rv, Z2qr + (Math.sin(a2rz) * d2s0)).ry(-a2rz + (Kit.PI / 2.0));
								Kit.rune(g2qf, i2rx, 0.085 * S2qo, (J.t(i2rx % 2.0) ? G2qm : R2ql), 0.05 + (v2ry * 0.4), q2rw, Double.NaN);
								g2qf.d--;
							}
						}
					}
				}
				if (J.same(((String) (o2qj.get("end"))), "letters")) {
					{
						double i2s1 = 0.0;
						for (; i2s1 < Kit.nn(10.0 + (k2qi * 9.0)); i2s1++) {
							Arr f2s2 = ((Arr) (F2qk.at(i2s1 % F2qk.size())));
							double h2s3 = (i2s1 < 5.0 ? i2s1 * 0.09 : 0.1 + (J.rnd(i2s1) * 0.9));
							double v2s4 = (dt2qp - h2s3 + 0.3) / 0.3;
							double x2s5 = f2s2.n(0.0) + (i2s1 < 5.0 ? 0.0 : Kit.rr(i2s1, -1.6, 1.6));
							double z2s6 = f2s2.n(1.0) + (i2s1 < 5.0 ? 0.0 : Kit.rr(i2s1 + 4.0, -1.6, 1.6));
							double sz2s7 = (0.13 + (i2s1 < 5.0 ? 0.07 : 0.0) + (k2qi * 0.015)) * S2qo;
							if (v2s4 < 0.0) {
								continue;
							}
							if (v2s4 < 1.0) {
								g2qf.push().t(Kit.lerp(X2qq, x2s5, v2s4), Kit.lerp(H2rv * 0.7, 0.5, J.in2(v2s4)), Kit.lerp(Z2qr, z2s6, v2s4)).ry(0.4).rz(v2s4 * 2.0);
								Kit.rune(g2qf, i2s1, sz2s7, (J.t(i2s1 % 2.0) ? G2qm : R2ql), 0.02, 1.0, 0.14);
								g2qf.d--;
								{
									double j2s8 = 1.0;
									for (; j2s8 < 5.0; j2s8++) {
										Kit.mote(g2qf, Kit.lerp(X2qq, x2s5, v2s4 - (j2s8 * 0.05)), Kit.lerp(H2rv * 0.7, 0.5, J.in2(Math.max(0.0, v2s4 - (j2s8 * 0.05)))), Kit.lerp(Z2qr, z2s6, v2s4 - (j2s8 * 0.05)), 0.2 - (j2s8 * 0.03), Kit.hue(R2ql, j2s8 * 0.18), Double.NaN, (Mat) null);
									}
								}
							} else {
								double q2s9 = (v2s4 - 1.0) * 0.3;
								Kit.burst(g2qf, x2s5, 0.3, z2s6, q2s9, 0.4, 6.0 + (k2qi * 2.0), 0.9, 0.16, R2ql, i2s1 * 5.0, 0.5);
								if (q2s9 < 0.9) {
									g2qf.push().t(x2s5, 0.06, z2s6).rx(Kit.PI / 2.0).rz(i2s1);
									Kit.rune(g2qf, i2s1, sz2s7 * 1.3, (J.t(i2s1 % 2.0) ? G2qm : R2ql), q2s9, 1.0 - (q2s9 / 0.9), Double.NaN);
									g2qf.d--;
								}
							}
						}
					}
				}
				if ((J.same(((String) (o2qj.get("end"))), "lock") && dt2qp < 0.8)) {
					{
						double i2sa = 0.0;
						for (; i2sa < 8.0; i2sa++) {
							double a2sb = (i2sa / 8.0) * Kit.TAU;
							Kit.glowRod(g2qf, Arr.of(X2qq + (((Math.cos(a2sb) * r2qn) * 0.5) * (1.0 + (dt2qp * 2.0))), 0.3 + (dt2qp * 3.0), Z2qr + (((Math.sin(a2sb) * r2qn) * 0.5) * (1.0 + (dt2qp * 2.0)))), Arr.of(X2qq + (((Math.cos(a2sb) * r2qn) * 0.9) * (1.0 + (dt2qp * 2.0))), 0.3 + (dt2qp * 4.0), Z2qr + (((Math.sin(a2sb) * r2qn) * 0.9) * (1.0 + (dt2qp * 2.0)))), 0.14, (J.t(i2sa % 2.0) ? G2qm : R2ql), dt2qp, 1.0 - (dt2qp / 0.8));
						}
					}
					Kit.lightshaft(g2qf, X2qq, Z2qr, 0.0, H2rv * 0.7, 0.4 * S2qo, t2qg, G2qm, Kit.sm(dt2qp, 0.0, 0.05, 0.3, 0.8));
				}
				if (dt2qp < 0.9) {
					Arr q506 = Arr.of(0.0, 0.14, 0.28).slice(0.0, 1.0 + ((k2qi > 0.0) ? 1.0 : 0.0) + ((k2qi > 2.0) ? 1.0 : 0.0));
					for (int i507 = 0; i507 < q506.size(); i507++) {
						double q2sc = q506.n(i507);
						if (dt2qp > q2sc) {
							g2qf.push().t(X2qq, 0.08, Z2qr);
							Kit.hoop(g2qf, (J.out((dt2qp - q2sc) / 0.9) * r2qn) * 1.5, 0.2, (J.t(q2sc) ? G2qm : R2ql), dt2qp, 1.0 - (dt2qp / 0.9), J.obj("step", (Object) (0.34)));
							g2qf.d--;
						}
					}
				}
				Kit.burst(g2qf, X2qq, 0.8, Z2qr, dt2qp, 0.7, 24.0 + (k2qi * 14.0), 2.0 + (k2qi * 0.8), 0.27, R2ql, 90.0, 1.0);
				if (dt2qp < 0.3) {
				}
				{
					double i2sd = 0.0;
					for (; i2sd < Kit.nn(16.0 + (k2qi * 16.0)); i2sd++) {
						double v2se = Kit.c01((dt2qp - (J.rnd(i2sd) * 0.4)) / 1.8);
						double a2sf = i2sd * 2.4;
						double d2sg = (r2qn * Math.sqrt(J.rnd(i2sd + 5.0))) * (1.0 + (v2se * 0.3));
						if ((v2se > 0.0 && v2se < 1.0)) {
							Kit.mote(g2qf, X2qq + (Math.cos(a2sf) * d2sg), ((J.rnd(i2sd + 2.0) * H2rv) * 0.6) * (1.0 - v2se) + 0.1, Z2qr + (Math.sin(a2sf) * d2sg), 0.14 * (1.0 - v2se), Kit.hue((J.t(i2sd % 4.0) ? R2ql : G2qm), v2se * 0.7), Double.NaN, (Mat) null);
						}
					}
				}
			}
			if (t2qg < 0.5) {
				double u2sh = Kit.seg(t2qg, 0.1, 0.4);
				if (u2sh > 0.0) {
					{
						double i2si = 0.0;
						for (; i2si < 5.0; i2si++) {
							Kit.mote(g2qf, Kit.lerp(0.45, X2qq, u2sh), Kit.lerp(2.35, 0.1, u2sh * u2sh) + Math.sin(u2sh * Kit.PI), Kit.lerp(CZ - 1.35, Z2qr, Math.max(0.0, u2sh - (i2si * 0.05))), 0.24 - (i2si * 0.04), Kit.hue(R2ql, i2si * 0.15), Double.NaN, (Mat) null);
						}
					}
				}
			}
			double up2sj = J.back(Kit.seg(t2qg, 0.05, 0.4));
			double cond2sk = Kit.sm(t2qg, 0.9, 1.4, 3.5, 3.8);
			double rai2sl = J.io(Kit.seg(t2qg, 3.6, 4.0));
			double dn2sm = J.in2(Kit.seg(t2qg, TF - 0.13, TF));
			double rc2sn = J.io(Kit.seg(t2qg, 5.4, 5.9));
			return null;
		}));
	}
}
