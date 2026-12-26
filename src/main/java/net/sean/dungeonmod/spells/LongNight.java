package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class LongNight {
	static final double CZ = 7.4;
	static final double X = Kit.AIM.n(0.0);
	static final double Z = Kit.AIM.n(1.0);
	static final double TC = 3.7;
	static final Arr NM = Arr.of(30.0, 58.0, 96.0, 160.0);
	static final Arr RAD = Arr.of(2.8, 3.4, 4.2, 5.2);
	static final Obj WAVES = J.obj("all", Arr.of(0.0), "waves", Arr.of(0.0, 0.42, 0.84), "rain", Arr.of(0.0, 0.22, 0.44, 0.66, 0.88, 1.1));

	private LongNight() {
	}

	static double dive(double i1bx, Obj o1by) {
		Arr w1bz = ((Arr) (J.idx(WAVES, ((String) (o1by.get("slam"))))));
		return TC + w1bz.n(i1bx % w1bz.size()) + (J.rnd(i1bx + 11.0) * 0.1);
	}

	static Arr aimAt(double i1c0, double k1c1, Arr F1c2) {
		if (i1c0 % 5.0 < 3.0) {
			Arr f1c3 = ((Arr) (F1c2.at(i1c0 % F1c2.size())));
			return Arr.of(f1c3.n(0.0) + Kit.rr(i1c0, -0.35, 0.35), 0.5 + (J.rnd(i1c0 + 2.0) * 1.2), f1c3.n(1.0) + Kit.rr(i1c0 + 1.0, -0.35, 0.35));
		}
		double a1c4 = i1c0 * 2.4;
		double r1c5 = (RAD.n(k1c1) * Math.sqrt(J.SZ)) * Math.sqrt(J.rnd(i1c0 + 3.0));
		return Arr.of(X + (Math.cos(a1c4) * r1c5), 0.1, Z + (Math.sin(a1c4) * r1c5));
	}

	static Arr cloud(double i1c6, double n1c7, double t1c8, double k1c9, Obj o1ca) {
		double S1cb = Math.sqrt(J.SZ);
		double H1cc = (4.1 + (k1c9 * 0.55)) * S1cb;
		double up1cd = J.io(Kit.seg(t1c8, TC - 0.95, TC - 0.4)) * (1.0 + (k1c9 * 0.2));
		double R1ce = RAD.n(k1c9) * S1cb;
		double sp1cf = 1.5 + (J.rnd(i1c6) * 0.9);
		double a01cg = i1c6 * 2.399;
		double bob1ch = Math.sin(t1c8 * 3.1 + (i1c6 * 1.7)) * 0.16;
		if (J.same(((String) (o1ca.get("swarm"))), "wheel")) {
			double lane1ci = i1c6 % 3.0;
			double a1cj = a01cg + (t1c8 * (2.1 - (lane1ci * 0.35)));
			double r1ck = R1ce * (0.62 + (lane1ci * 0.2)) + (Math.sin(t1c8 * 2.0 + i1c6) * 0.15);
			return Arr.of(X + (Math.cos(a1cj) * r1ck), H1cc * 0.82 + (Math.sin(a1cj * 2.0 + t1c8) * 0.35) + bob1ch + up1cd, Z + (Math.sin(a1cj) * r1ck));
		}
		if (J.same(((String) (o1ca.get("swarm"))), "pillar")) {
			double v1cl = (i1c6 / n1c7 + (t1c8 * 0.07)) % 1.0;
			double a1cm = a01cg + (t1c8 * 2.6) + (v1cl * 7.0);
			double r1cn = R1ce * (0.24 + ((0.5 * v1cl) * v1cl)) + (Math.sin(t1c8 * 2.3 + i1c6) * 0.14);
			return Arr.of(X + (Math.cos(a1cm) * r1cn), 1.9 + ((v1cl * H1cc) * 1.25) + bob1ch + up1cd, Z + (Math.sin(a1cm) * r1cn));
		}
		double y1co = 1.0 - ((2.0 * (i1c6 + 0.5)) / n1c7);
		double q1cp = Math.sqrt(1.0 - (y1co * y1co));
		double a1cq = a01cg + (t1c8 * sp1cf);
		double r1cr = (R1ce * (0.42 + (0.42 * Math.cbrt(J.rnd(i1c6 + 7.0))))) * (1.0 + (0.08 * Math.sin(t1c8 * 2.2 + i1c6)));
		return Arr.of(X + ((Math.cos(a1cq) * q1cp) * r1cr), H1cc + ((y1co * r1cr) * 0.55) + bob1ch + up1cd, Z + ((Math.sin(a1cq) * q1cp) * r1cr));
	}

	static Arr place(double i1cs, double n1ct, double t1cu, double k1cv, Obj o1cw, Arr F1cx) {
		double s01cy = 0.45 + (J.rnd(i1cs * 3.0) * 0.95);
		double e1cz = J.io(Kit.seg(t1cu, s01cy, s01cy + 1.0));
		double T1d0 = dive(i1cs, o1cw);
		double u1d1 = J.in2(Kit.seg(t1cu, T1d0 - 0.34, T1d0));
		double a1d2 = i1cs * 2.4;
		double far1d3 = 8.0 + (J.rnd(i1cs + 5.0) * 4.0);
		double w1d4 = (1.0 - e1cz) * 2.2;
		Arr p1d5 = cloud(i1cs, n1ct, Math.min(t1cu, T1d0), k1cv, o1cw);
		if (e1cz < 1.0) {
			p1d5 = Arr.of(Kit.lerp(X + (Math.cos(a1d2 + w1d4) * far1d3), p1d5.n(0.0), e1cz), Kit.lerp(0.3 + (J.rnd(i1cs) * 1.2), p1d5.n(1.0), e1cz) + (Math.sin(e1cz * Kit.PI) * 0.8), Kit.lerp(Z + (Math.sin(a1d2 + w1d4) * far1d3), p1d5.n(2.0), e1cz));
		}
		if (u1d1 > 0.0) {
			Arr g01d6 = aimAt(i1cs, k1cv, F1cx);
			p1d5 = p1d5.map((Fn) a205 -> {
			double v1d7 = J.dbl(a205, 0);
			double j1d8 = J.dbl(a205, 1);
			return (Object) (Kit.lerp(v1d7, g01d6.n(j1d8), u1d1));
		});
		}
		return p1d5;
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "long-night", "ult", (Object) true, "slot", "Q, ultimate", "dur", (Object) (6.4), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "swarm", "label", "They gather in", "list", Arr.all(Arr.all("cloud", "One big cloud"), Arr.all("wheel", "A turning wheel"), Arr.all("pillar", "A tall pillar"))), J.obj("id", "slam", "label", "They slam down", "list", Arr.all(Arr.all("all", "All at once"), Arr.all("waves", "In three waves"), Arr.all("rain", "Bit by bit")))), "cast", (Fn) a214 -> {
			Cuboids g1d9 = ((Cuboids) (J.arg(a214, 0)));
			double t1da = J.dbl(a214, 1);
			Obj env1db = ((Obj) (J.arg(a214, 2)));
			double k1dc = J.dbl(a214, 3);
			Obj o1dd = ((Obj) (J.arg(a214, 4)));
			Arr F1de = ((Arr) (J.arg(a214, 5)));
			Arr R1df = Kit.pal("dark");
			double S1dg = Math.sqrt(J.SZ);
			double r1dh = RAD.n(k1dc) * S1dg;
			double n1di = Math.min(260.0, Kit.nn(NM.n(k1dc)));
			double night1dj = Kit.sm(t1da, 0.1, 0.9, 4.9, 6.0);
			Arr W1dk = ((Arr) (J.idx(WAVES, ((String) (o1dd.get("slam"))))));
			Arr q206 = F1de.slice(0.0, 3.0);
			for (int i207 = 0; i207 < q206.size(); i207++) {
				Arr f1dl = ((Arr) (q206.at(i207)));
			}
			if ((t1da > 1.4 && t1da < TC + 0.1)) {
			}
			double cc1dm = Kit.sm(t1da, 0.4, 1.0, TC + W1dk.n(W1dk.size() - 1.0) + 0.5, TC + W1dk.n(W1dk.size() - 1.0) + 1.1);
			double th1dn = Kit.seg(t1da, TC - 0.5, TC);
			g1d9.push().t(X, 0.05, Z);
			Kit.hoop(g1d9, r1dh, 0.11, R1df, 0.18 - (th1dn * 0.15), cc1dm, J.obj("q", (Object) (Kit.seg(t1da, 0.4, 1.4)), "spin", (Object) (t1da * 0.3)));
			Kit.hoop(g1d9, r1dh * (0.94 - (th1dn * 0.1)), 0.07, R1df, 0.45, cc1dm * 0.85, J.obj("q", (Object) (Kit.seg(t1da, 0.6, 1.6)), "spin", (Object) ((-t1da) * 0.4), "gap", (Object) (3.0)));
			if (k1dc > 0.0) {
				{
					double i1do = 0.0;
					for (; i1do < 10.0 + (k1dc * 2.0); i1do++) {
						double a1dp = (i1do / (10.0 + (k1dc * 2.0))) * Kit.TAU + (t1da * 0.3);
						g1d9.push().ry(-a1dp).t(r1dh * 1.08, 0.0, 0.0);
						Arr q208 = Arr.of(-1.0, 1.0);
						for (int i209 = 0; i209 < q208.size(); i209++) {
							double s1dq = q208.n(i209);
							{
								double j1dr = 0.0;
								for (; j1dr < 2.0; j1dr++) {
									Kit.cell(g1d9, 0.06 + (j1dr * 0.1), 0.0, s1dq * (0.07 + (j1dr * 0.1)), 0.13, 0.04, 0.11, Kit.hue(R1df, 0.1 + (j1dr * 0.3)), cc1dm * Kit.seg(t1da, 0.6 + (i1do * 0.05), 0.8 + (i1do * 0.05)), Double.NaN);
								}
							}
						}
						g1d9.d--;
					}
				}
			}
			g1d9.d--;
			if (cc1dm > 0.05) {
				Kit.shadow(g1d9, X, Z, r1dh * 0.95, (0.5 * cc1dm) * Kit.seg(t1da, 1.2, 2.2), 0.02);
			}
			{
				double i1ds = 0.0;
				for (; i1ds < n1di; i1ds++) {
					double T1dt = dive(i1ds, o1dd);
					double s01du = 0.45 + (J.rnd(i1ds * 3.0) * 0.95);
					double sz1dv = (1.05 + (Math.pow(J.rnd(i1ds + 8.0), 2.0) * (0.9 + (k1dc * 0.22)))) * Math.sqrt(S1dg);
					if (t1da < s01du) {
						continue;
					}
					double c1dw = Kit.seg(t1da, s01du, s01du + 0.25);
					if (t1da < T1dt) {
						Arr p1dx = place(i1ds, n1di, t1da, k1dc, o1dd, F1de);
						Arr q1dy = place(i1ds, n1di, t1da + 0.04, k1dc, o1dd, F1de);
						double fall1dz = Kit.seg(t1da, T1dt - 0.34, T1dt - 0.1);
						double dx1e0 = q1dy.n(0.0) - p1dx.n(0.0);
						double dy1e1 = q1dy.n(1.0) - p1dx.n(1.0);
						double dz1e2 = q1dy.n(2.0) - p1dx.n(2.0);
						double yaw1e3 = Math.atan2(-dx1e0, -dz1e2);
						if (fall1dz > 0.0) {
							g1d9.push().t(p1dx.n(0.0), p1dx.n(1.0), p1dx.n(2.0)).ry(yaw1e3).rx(Math.atan2(dy1e1, J.hypot(dx1e0, dz1e2)) * fall1dz);
							Kit.critter(g1d9, "moth", Arr.of(0.0, 0.0, 0.0), 0.0, sz1dv, t1da, i1ds, c1dw);
							g1d9.d--;
							{
								double j1e4 = 1.0;
								for (; j1e4 < 1.0 + Math.floor(3.0 * J.TRAIL + .5); j1e4++) {
									Arr b1e5 = place(i1ds, n1di, t1da - (j1e4 * 0.02), k1dc, o1dd, F1de);
									Kit.mote(g1d9, b1e5.n(0.0), b1e5.n(1.0), b1e5.n(2.0), (0.13 * sz1dv) * (1.0 - (j1e4 * 0.22)), Kit.hue(R1df, 0.25 + (j1e4 * 0.15)), 0.7, (Mat) null);
								}
							}
						} else {
							Kit.critter(g1d9, "moth", p1dx, yaw1e3, sz1dv, t1da, i1ds, c1dw);
						}
						continue;
					}
					double e1e6 = t1da - T1dt;
					Arr g01e7 = aimAt(i1ds, k1dc, F1de);
					if (i1ds % 3.0 == 0.0) {
						double v1e8 = Kit.seg(e1e6, 0.0, 1.7);
						if (v1e8 < 1.0) {
							double a1e9 = i1ds * 2.4 + (v1e8 * 1.6);
							double d1ea = J.out(v1e8) * (2.2 + (J.rnd(i1ds) * 3.0));
							Kit.critter(g1d9, "moth", Arr.of(g01e7.n(0.0) + (Math.cos(a1e9) * d1ea), g01e7.n(1.0) + (v1e8 * (2.4 + (J.rnd(i1ds + 1.0) * 2.4))), g01e7.n(2.0) + (Math.sin(a1e9) * d1ea)), -a1e9 - (Kit.PI / 2.0), sz1dv * 0.9, t1da, i1ds, 1.0 - Kit.seg(v1e8, 0.55, 1.0));
						}
					} else if (e1e6 < 1.1) {
						{
							double j1eb = 0.0;
							for (; j1eb < 2.0; j1eb++) {
								double a1ec = J.rnd(i1ds * 2.0 + j1eb) * Kit.TAU;
								double u1ed = e1e6 / 1.1;
								double d1ee = J.out(u1ed) * Kit.rr(i1ds + (j1eb * 7.0), 0.3, 1.3);
								Kit.mote(g1d9, g01e7.n(0.0) + (Math.cos(a1ec) * d1ee), Math.max(0.05, g01e7.n(1.0) + (Kit.rr(i1ds + j1eb, -0.1, 0.9) * J.out(u1ed)) - ((u1ed * u1ed) * 0.5)), g01e7.n(2.0) + (Math.sin(a1ec) * d1ee), 0.17 * (1.0 - (u1ed * 0.7)), Kit.hue(R1df, 0.1 + (u1ed * 0.8)), 1.0 - (u1ed * u1ed), (Mat) null);
							}
						}
					}
				}
			}
			W1dk.forEach((Fn) a213 -> {
				double w1ef = J.dbl(a213, 0);
				double j1eg = J.dbl(a213, 1);
				double dt1eh = t1da - TC - w1ef - 0.05;
				double p1ei = 1.0 / Math.sqrt(W1dk.size());
				if ((dt1eh < 0.0 || dt1eh > 1.0)) {
					return null;
				}
				F1de.forEach((Fn) a210 -> {
					Arr f1ej = ((Arr) (J.arg(a210, 0)));
					double i1ek = J.dbl(a210, 1);
					Kit.burst(g1d9, f1ej.n(0.0), 1.1, f1ej.n(1.0), dt1eh - (i1ek * 0.012), 0.4, 7.0 + (k1dc * 4.0), 1.0 + (k1dc * 0.15), 0.18, R1df, i1ek * 13.0 + (j1eg * 40.0), 0.5);
					return null;
				});
				Kit.burst(g1d9, X, 0.6, Z, dt1eh, 0.5, Math.floor((14.0 + (k1dc * 12.0)) * p1ei + .5), 1.8 + (k1dc * 0.6), 0.22, R1df, 60.0 + j1eg, 0.6);
				Arr q211 = Arr.of(0.0, 0.12, 0.24).slice(0.0, (J.t(j1eg) ? 1.0 : 1.0 + ((k1dc > 0.0) ? 1.0 : 0.0) + ((k1dc > 2.0) ? 1.0 : 0.0)));
				for (int i212 = 0; i212 < q211.size(); i212++) {
					double q1el = q211.n(i212);
					if ((dt1eh > q1el && dt1eh < q1el + 0.75)) {
						g1d9.push().t(X, 0.07, Z);
						Kit.hoop(g1d9, (J.out((dt1eh - q1el) / 0.75) * r1dh) * 1.25, 0.17, R1df, dt1eh - q1el, 1.0 - ((dt1eh - q1el) / 0.75), J.obj("gap", (Object) ((J.t(q1el) ? 4.0 : 0.0))));
						g1d9.d--;
					}
				}
				if (dt1eh < 0.25) {
				}
				return null;
			});
			if (k1dc == 3.0) {
				double m1em = Kit.sm(t1da, 0.8, 1.8, 5.0, 5.8);
				double y1en = Kit.lerp(5.4, 9.8, J.out(Kit.seg(t1da, 0.8, 2.0)));
				{
					double i1eo = -6.0;
					for (; i1eo <= 6.0; i1eo++) {
						{
							double j1ep = -6.0;
							for (; j1ep <= 6.0; j1ep++) {
								double d1eq = J.hypot(i1eo, j1ep);
								double d21er = J.hypot(i1eo - 2.6, j1ep - 1.2);
								if ((d1eq < 6.2 && d21er > 5.2)) {
									g1d9.b(Mat.of("mote"), i1eo * 0.27, y1en + (j1ep * 0.27), Z - 7.0, 0.27, 0.27, 0.1, J.look(Kit.hue(R1df, (d21er > 6.0 ? 0.02 : 0.25)), Kit.snap(m1em, 8.0), 1.0));
								}
							}
						}
					}
				}
			}
			double up1es = J.back(Kit.seg(t1da, 0.02, 0.5));
			double sw1et = Kit.sm(t1da, 0.8, 1.4, TC - 0.9, TC - 0.5);
			double hi1eu = J.io(Kit.seg(t1da, TC - 0.9, TC - 0.45));
			double cl1ev = J.in2(Kit.seg(t1da, TC - 0.14, TC));
			double rc1ew = J.io(Kit.seg(t1da, 5.0, 5.5));
			return null;
		}));
	}
}
