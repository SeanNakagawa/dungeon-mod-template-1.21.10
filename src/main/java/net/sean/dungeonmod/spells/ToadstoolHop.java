package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class ToadstoolHop {
	static final double CZ = 4.4;
	static final double T0 = 0.1;
	static final double TL = 0.42;
	static final Arr DIST = Arr.of(8.0, 9.0, 10.5, 12.0);
	static final Arr AIR = Arr.of(0.95, 1.0, 1.05, 1.1);
	static final Arr SIZE = Arr.of(1.3, 1.55, 1.9, 2.4);
	static final Obj TOP = J.obj("cap", (Object) (1.32), "bell", (Object) (1.56), "puff", (Object) (1.4));
	static final Obj KEYS = J.obj("w", Arr.of(0.0, -1.0), "wd", Arr.of(0.7071, -0.7071), "d", Arr.of(1.0, 0.0), "sd", Arr.of(0.7071, 0.7071), "s", Arr.of(0.0, 1.0), "a", Arr.of(-1.0, 0.0));

	private ToadstoolHop() {
	}

	static Arr from(Obj o2e8, double k2e9) {
		Arr d2ea = ((Arr) (J.idx(KEYS, ((String) (o2e8.get("keys"))))));
		double D2eb = DIST.n(k2e9);
		return Arr.of(((-d2ea.n(0.0)) * D2eb) / 2.0, -1.4 - ((d2ea.n(1.0) * D2eb) / 2.0));
	}

	static double high(Obj o2ec, double k2ed) {
		return (J.num(J.idx(TOP, ((String) (o2ec.get("cap"))))) * SIZE.n(k2ed)) * Math.sqrt(J.SZ);
	}

	static Arr arc(Obj o2ee, double k2ef, double u2eg) {
		double h2eh = high(o2ee, k2ef);
		double D2ei = DIST.n(k2ef);
		double x2ej = D2ei * u2eg;
		return Arr.of(x2ej, h2eh + x2ej - ((((h2eh + D2ei) / (D2ei * D2ei)) * x2ej) * x2ej));
	}

	static void toadstool(Cuboids g2ek, double x2el, double z2em, double s2en, double sq2eo, String kind2ep, Arr R2eq, double t2er, double seed2es, double p9) {
		double c2et = Double.isNaN(p9) ? 1.0 : p9;
		if (s2en <= 0.03) {
			return;
		}
		g2ek.push().t(x2el, 0.0, z2em).ry(seed2es * 1.7).rz(Math.sin(t2er * 3.0 + seed2es) * 0.04).sc(s2en * (1.0 + ((1.0 - sq2eo) * 0.35)), s2en * sq2eo, s2en * (1.0 + ((1.0 - sq2eo) * 0.35)));
		Arr cream2eu = Arr.of(0.96, 0.9, 0.78);
		double m2ev = (J.same(kind2ep, "puff") ? 0.55 : 0.8);
		Kit.cell(g2ek, 0.0, m2ev * 0.5, 0.0, 0.26, m2ev, 0.26, cream2eu, c2et, 0.7);
		Kit.cell(g2ek, 0.0, 0.06, 0.0, 0.4, 0.12, 0.4, Arr.of(0.8, 0.72, 0.58), c2et, 0.6);
		Kit.cell(g2ek, 0.0, m2ev * 0.62, 0.0, 0.4, 0.06, 0.4, Arr.of(1.0, 0.96, 0.86), c2et, 0.7);
		if (J.same(kind2ep, "bell")) {
			{
				double j2ew = 0.0;
				for (; j2ew < 5.0; j2ew++) {
					double w2ex = Arr.of(1.2, 1.1, 0.92, 0.66, 0.32).n(j2ew);
					Kit.cell(g2ek, 0.0, m2ev + 0.02 + (j2ew * 0.17), 0.0, w2ex, 0.17, w2ex, Kit.hue(R2eq, 0.16 + (j2ew * 0.1)), c2et * 0.85, 1.0);
				}
			}
		} else if (J.same(kind2ep, "puff")) {
			Arr q437 = Arr.all(Arr.of(0.55, 0.8), Arr.of(0.72, 1.08), Arr.of(0.92, 1.14), Arr.of(1.12, 0.98), Arr.of(1.28, 0.6));
			for (int i438 = 0; i438 < q437.size(); i438++) {
				Arr q439 = (Arr) (q437.at(i438));
				double y2ey = q439.n(0);
				double w2ez = q439.n(1);
				Kit.cell(g2ek, 0.0, y2ey, 0.0, w2ez, 0.21, w2ez, Kit.hue(R2eq, 0.1 + (y2ey * 0.28)), c2et, 0.7);
			}
		} else {
			Arr q440 = Arr.all(Arr.of(0.0, 1.36, 0.16), Arr.of(0.15, 1.22, 0.16), Arr.of(0.3, 0.92, 0.15), Arr.of(0.43, 0.52, 0.12));
			for (int i441 = 0; i441 < q440.size(); i441++) {
				Arr q442 = (Arr) (q440.at(i441));
				double y2f0 = q442.n(0);
				double w2f1 = q442.n(1);
				double h2f2 = q442.n(2);
				Kit.cell(g2ek, 0.0, m2ev + y2f0, 0.0, w2f1, h2f2, w2f1, Kit.hue(R2eq, (J.t(y2f0) ? 0.42 : 0.55)), c2et, 0.75);
			}
		}
		if (!J.same(kind2ep, "puff")) {
			{
				double i2f3 = 0.0;
				for (; i2f3 < 7.0; i2f3++) {
					double a2f4 = i2f3 * 2.4;
					double d2f5 = 0.2 + ((i2f3 % 3.0) * 0.19);
					Kit.cell(g2ek, Math.cos(a2f4) * d2f5, m2ev + (J.same(kind2ep, "bell") ? 0.72 - (d2f5 * 0.5) : 0.52 - (d2f5 > 0.5 ? 0.24 : (d2f5 > 0.3 ? 0.1 : 0.0))), Math.sin(a2f4) * d2f5, 0.17, 0.07, 0.17, ((Arr) (R2eq.at(0.0))), c2et, 1.0);
				}
			}
		}
		g2ek.d--;
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "toadstool-hop", "school", "nature", "slot", "Alt", "dur", (Object) (3.3), "cz", (Object) CZ, "mark", (Object) (0.6), "start", (Fn) a443 -> {
			Obj o2f6 = ((Obj) (J.arg(a443, 0)));
			double k2f7 = J.dbl(a443, 1);
			return from(o2f6, k2f7);
		}, "opts", Arr.all(J.obj("id", "keys", "label", "Keys held", "list", Arr.all(Arr.all("w", "Forward"), Arr.all("wd", "Forward + right"), Arr.all("d", "Right"), Arr.all("sd", "Back + right"), Arr.all("s", "Back"), Arr.all("a", "Left"))), J.obj("id", "cap", "label", "Mushroom", "list", Arr.all(Arr.all("cap", "Spotted"), Arr.all("bell", "Glowing bell"), Arr.all("puff", "Puffball"))), J.obj("id", "air", "label", "In the air", "list", Arr.all(Arr.all("tuck", "Straight jump"), Arr.all("flip", "Somersault"), Arr.all("float", "Hang from a leaf")))), "hits", (Fn) a445 -> {
			double k2f8 = J.dbl(a445, 0);
			Arr F2f9 = ((Arr) (J.arg(a445, 1)));
			return F2f9.map((Fn) a444 -> {
				return new Arr();
			});
		}, "cast", (Fn) a458 -> {
			Cuboids g2fa = ((Cuboids) (J.arg(a458, 0)));
			double t2fb = J.dbl(a458, 1);
			Obj env2fc = ((Obj) (J.arg(a458, 2)));
			double k2fd = J.dbl(a458, 3);
			Obj o2fe = ((Obj) (J.arg(a458, 4)));
			Arr F2ff = ((Arr) (J.arg(a458, 5)));
			Arr R2fg = Kit.pal((J.same(((String) (o2fe.get("cap"))), "bell") ? "aurora" : "autumn"));
			Arr Nn2fh = Kit.pal("nature");
			double S2fi = Math.sqrt(J.SZ);
			Arr d2fj = ((Arr) (J.idx(KEYS, ((String) (o2fe.get("keys"))))));
			Arr q446 = (Arr) (from(o2fe, k2fd));
			double x02fk = q446.n(0);
			double z02fl = q446.n(1);
			double TA2fm = AIR.n(k2fd);
			double u2fn = Kit.c01((t2fb - TL) / TA2fm);
			double land2fo = t2fb - TL - TA2fm;
			double H2fp = high(o2fe, k2fd);
			Fn P2ft = (Fn) a448 -> {
				double v2fq = J.dbl(a448, 0);
				Arr q447 = (Arr) (arc(o2fe, k2fd, v2fq));
				double x2fr = q447.n(0);
				double y2fs = q447.n(1);
				return Arr.of(x02fk + (d2fj.n(0.0) * x2fr), Math.max(0.0, y2fs), z02fl + (d2fj.n(1.0) * x2fr));
			};
			Arr E12fu = ((Arr) (J.call(P2ft, (Object) (1.0))));
			double up2fv = J.back(Kit.seg(t2fb, T0, T0 + 0.2), 1.5);
			double q2fw = t2fb - TL;
			double sq2fx = (q2fw < 0.0 ? 1.0 - (0.42 * J.io(Kit.seg(t2fb, TL - 0.11, TL - 0.02))) : 1.0 + ((0.38 * Math.exp((-q2fw) * 7.0)) * Math.cos(q2fw * 24.0)));
			double out2fy = J.in_(Kit.seg(t2fb, 1.95, 2.5));
			double tall2fz = Kit.c01(up2fv) * sq2fx;
			if (t2fb > T0) {
				g2fa.push().t(x02fk, 0.0, z02fl).ry(Math.atan2(d2fj.n(0.0), d2fj.n(1.0))).rx((q2fw > 0.0 ? (0.3 * Math.exp((-q2fw) * 6.0)) * Math.cos(q2fw * 18.0) : 0.0)).t(-x02fk, 0.0, -z02fl);
				toadstool(g2fa, x02fk, z02fl, ((SIZE.n(k2fd) * S2fi) * up2fv) * (1.0 - out2fy), sq2fx, ((String) (o2fe.get("cap"))), R2fg, t2fb, 1.0, 1.0);
				g2fa.d--;
			}
			if ((t2fb > T0 && t2fb < 1.0)) {
				{
					double i2g0 = 0.0;
					for (; i2g0 < 8.0 + (k2fd * 3.0); i2g0++) {
						double a2g1 = (i2g0 / (8.0 + (k2fd * 3.0))) * Kit.TAU;
						double e2g2 = t2fb - T0;
						Kit.puff(g2fa, x02fk + ((Math.cos(a2g1) * (0.6 + e2g2)) * S2fi), 0.1, z02fl + ((Math.sin(a2g1) * (0.6 + e2g2)) * S2fi), 0.3 + (k2fd * 0.04), e2g2 - (J.rnd(i2g0) * 0.06), 0.5, Arr.of(0.45, 0.36, 0.26));
					}
				}
			}
			if (k2fd > 0.0) {
				{
					double i2g3 = 0.0;
					for (; i2g3 < 3.0 + (k2fd * 2.0); i2g3++) {
						double a2g4 = i2g3 * 2.4;
						double r2g5 = (SIZE.n(k2fd) * 0.8 + 0.25 + (J.rnd(i2g3) * 0.5)) * S2fi;
						double e2g6 = J.back(Kit.seg(t2fb, 0.24 + (i2g3 * 0.03), 0.46 + (i2g3 * 0.03)), 2.4) * (1.0 - Kit.seg(t2fb, 1.9 + (i2g3 * 0.03), 2.3 + (i2g3 * 0.03)));
						toadstool(g2fa, x02fk + (Math.cos(a2g4) * r2g5), z02fl + (Math.sin(a2g4) * r2g5), ((0.24 + (J.rnd(i2g3 * 3.0) * 0.16)) * S2fi) * e2g6, 1.0, ((String) (o2fe.get("cap"))), (J.t(i2g3 % 3.0) ? R2fg : Kit.pal("rose")), t2fb, i2g3 + 9.0, Double.NaN);
					}
				}
			}
			if (((k2fd > 1.0 && t2fb > T0) && q2fw < 0.5)) {
				{
					double i2g7 = 0.0;
					for (; i2g7 < 12.0; i2g7++) {
						double a2g8 = (i2g7 / 12.0) * Kit.TAU;
						double y2g9 = (H2fp * tall2fz) * 0.56;
						Kit.glowRod(g2fa, Arr.of(x02fk + ((Math.cos(a2g8) * 0.35) * S2fi), y2g9, z02fl + ((Math.sin(a2g8) * 0.35) * S2fi)), Arr.of(x02fk + (((Math.cos(a2g8) * SIZE.n(k2fd)) * 0.6) * S2fi), y2g9 + 0.04, z02fl + (((Math.sin(a2g8) * SIZE.n(k2fd)) * 0.6) * S2fi)), 0.06, Nn2fh, 0.05 + ((i2g7 % 2.0) * 0.2), Kit.xc(Kit.sm(t2fb, 0.2, 0.35, TL + 0.2, TL + 0.5)));
					}
				}
			}
			if ((t2fb > 0.06 && t2fb < TL + 0.45)) {
				{
					double j2ga = 0.0;
					for (; j2ga < (3.0 + ((k2fd > 1.0) ? 1.0 : 0.0)); j2ga++) {
						double c2gb = Kit.seg(t2fb, 0.06 + (j2ga * 0.05), 0.16 + (j2ga * 0.05)) * (1.0 - Kit.seg(t2fb, TL + 0.05 + (j2ga * 0.06), TL + 0.22 + (j2ga * 0.06)));
						double r2gc = (SIZE.n(k2fd) * 0.75 + 0.7 + (j2ga * 0.75)) * S2fi;
						if (c2gb <= 0.05) {
							continue;
						}
						g2fa.push().t(x02fk + (d2fj.n(0.0) * r2gc), 0.05, z02fl + (d2fj.n(1.0) * r2gc)).ry(Math.atan2(d2fj.n(0.0), d2fj.n(1.0)));
						Arr q449 = Arr.of(-1.0, 1.0);
						for (int i450 = 0; i450 < q449.size(); i450++) {
							double s2gd = q449.n(i450);
							{
								double i2ge = 0.0;
								for (; i2ge < 4.0; i2ge++) {
									Kit.cell(g2fa, s2gd * (0.07 + (i2ge * 0.14)), 0.0, 0.2 - (i2ge * 0.14), 0.16, 0.04, 0.2, Kit.hue(Nn2fh, 0.05 + (j2ga * 0.15)), c2gb, 1.0);
								}
							}
						}
						g2fa.d--;
					}
				}
			}
			if (q2fw > 0.0) {
				Kit.burst(g2fa, x02fk, H2fp * 0.95, z02fl, q2fw, 0.4, 9.0 + (k2fd * 5.0), 1.1 + (k2fd * 0.15), 0.17, Nn2fh, 13.0, 0.5);
				Arr q451 = Arr.of(0.0, 0.1).slice(0.0, 1.0 + ((k2fd > 1.0) ? 1.0 : 0.0));
				for (int i452 = 0; i452 < q451.size(); i452++) {
					double w2gf = q451.n(i452);
					if ((q2fw > w2gf && q2fw < w2gf + 0.45)) {
						g2fa.push().t(x02fk, H2fp * 0.8, z02fl);
						Kit.hoop(g2fa, (SIZE.n(k2fd) * 0.5 + (J.out((q2fw - w2gf) / 0.45) * (1.0 + (k2fd * 0.3)))) * S2fi, 0.09, Nn2fh, 0.1 + (q2fw - w2gf), 1.0 - ((q2fw - w2gf) / 0.45), (Obj) null);
						g2fa.d--;
					}
				}
			}
			double n2gg = Math.floor(((10.0 + (k2fd * 11.0)) * J.TRAIL) * J.AMOUNT + .5);
			{
				double i2gh = 0.0;
				for (; i2gh < n2gg; i2gh++) {
					double v2gi = (i2gh + 0.5) / n2gg;
					double e2gj = t2fb - TL - (v2gi * TA2fm);
					double life2gk = 0.5 + (k2fd * 0.16);
					if ((e2gj < 0.0 || e2gj > life2gk)) {
						continue;
					}
					Arr p2gl = ((Arr) (J.call(P2ft, (Object) v2gi)));
					double w2gm = e2gj / life2gk;
					Kit.mote(g2fa, p2gl.n(0.0) + (Kit.rr(i2gh, -0.3, 0.3) * (1.0 + w2gm)), p2gl.n(1.0) + 0.7 + Kit.rr(i2gh + 3.0, -0.4, 0.4) - (w2gm * 0.4), p2gl.n(2.0) + (Kit.rr(i2gh + 6.0, -0.3, 0.3) * (1.0 + w2gm)), (0.14 + (k2fd * 0.012)) * (1.0 - (w2gm * 0.7)), (J.t(i2gh % 4.0) ? Kit.hue(Nn2fh, 0.05 + (w2gm * 0.7)) : ((Arr) (R2fg.at(1.0)))), 1.0 - (w2gm * 0.5), (Mat) null);
				}
			}
			if (((k2fd == 3.0 && u2fn > 0.0) && land2fo < 0.4)) {
				Arr q453 = Arr.of(0.0, Kit.PI);
				for (int i454 = 0; i454 < q453.size(); i454++) {
					double s2gn = q453.n(i454);
					Kit.strip(g2fa, (Fn) a455 -> {
				double v2go = J.dbl(a455, 0);
				double w2gp = u2fn - (v2go * 0.34);
				Arr p2gq = ((Arr) (J.call(P2ft, (Object) (Math.max(0.0, w2gp)))));
				double a2gr = w2gp * 26.0 + s2gn;
				return Arr.of(p2gq.n(0.0) - ((d2fj.n(1.0) * Math.cos(a2gr)) * 0.5), p2gq.n(1.0) + 1.0 + (Math.sin(a2gr) * 0.5), p2gq.n(2.0) + ((d2fj.n(0.0) * Math.cos(a2gr)) * 0.5));
			}, 22.0, (Fn) a456 -> {
				double v2gs = J.dbl(a456, 0);
				return (Object) (0.16 * (1.0 - v2gs));
			}, (Fn) a457 -> {
				double v2gt = J.dbl(a457, 0);
				return (u2fn - (v2gt * 0.34) > 0.0 ? J.obj("k", Kit.hue((J.t(s2gn) ? Nn2fh : R2fg), 0.05 + (v2gt * 0.5)), "c", (Object) (Kit.snap(Kit.xc((0.9 * (1.0 - v2gt)) * (1.0 - Kit.seg(land2fo, 0.0, 0.4))), 8.0)), "g", (Object) (1.0)) : ((Obj) (null)));
			}, Double.NaN);
				}
			}
			if (land2fo > -0.16) {
				double e2gu = Math.max(0.0, land2fo);
				if (k2fd > 1.0) {
					{
						double i2gv = 0.0;
						for (; i2gv < ((k2fd > 2.0 ? 15.0 : 7.0)); i2gv++) {
							double a2gw = i2gv * 2.4;
							double r2gx = (0.35 + (Math.sqrt(i2gv) * (k2fd > 2.0 ? 0.5 : 0.42))) * S2fi;
							double gr2gy = J.back(Kit.seg(land2fo, -0.14 + (i2gv * 0.012), 0.1 + (i2gv * 0.02)), 2.0) * (1.0 - Kit.seg(land2fo, 1.05 + (i2gv * 0.02), 1.35 + (i2gv * 0.02)));
							double sx2gz = (i2gv < 3.0 ? 1.0 - ((0.5 * Math.exp((-e2gu) * 8.0)) * Math.cos(e2gu * 22.0)) : 1.0);
							toadstool(g2fa, E12fu.n(0.0) + (Math.cos(a2gw) * r2gx), E12fu.n(2.0) + (Math.sin(a2gw) * r2gx), ((0.3 + (J.rnd(i2gv) * 0.3)) * S2fi) * gr2gy, sx2gz, ((String) (o2fe.get("cap"))), (J.t(i2gv % 4.0) ? R2fg : Kit.pal("rose")), t2fb, i2gv + 30.0, Double.NaN);
						}
					}
				}
				if (land2fo > 0.0) {
					{
						double i2h0 = 0.0;
						for (; i2h0 < 7.0 + (k2fd * 4.0); i2h0++) {
							double a2h1 = (i2h0 / (7.0 + (k2fd * 4.0))) * Kit.TAU;
							if (land2fo < 0.7) {
								Kit.mote(g2fa, E12fu.n(0.0) + ((Math.cos(a2h1) * (0.4 + (J.out(land2fo / 0.7) * (0.9 + (k2fd * 0.2))))) * S2fi), 0.12 + (Math.sin((land2fo / 0.7) * Kit.PI) * 0.35), E12fu.n(2.0) + ((Math.sin(a2h1) * (0.4 + (J.out(land2fo / 0.7) * (0.9 + (k2fd * 0.2))))) * S2fi), 0.17 * (1.0 - land2fo), Kit.hue(Nn2fh, 0.1 + (land2fo * 0.6)), Double.NaN, (Mat) null);
							}
						}
					}
					if (land2fo < 0.5) {
						g2fa.push().t(E12fu.n(0.0), 0.05, E12fu.n(2.0));
						Kit.hoop(g2fa, (0.3 + (J.out(land2fo / 0.5) * (1.1 + (k2fd * 0.25)))) * S2fi, 0.09, Nn2fh, 0.15 + land2fo, 1.0 - (land2fo * 2.0), (Obj) null);
						g2fa.d--;
					}
				}
			}
			boolean fly2h2 = (u2fn > 0.0 && u2fn < 1.0);
			Arr p2h3 = (t2fb < T0 ? Arr.of(x02fk, 0.0, z02fl) : (t2fb < TL ? Arr.of(x02fk, Math.max(0.0, H2fp * tall2fz - 0.04), z02fl) : ((Arr) (J.call(P2ft, (Object) u2fn)))));
			double cr2h4 = Kit.seg(t2fb, TL - 0.14, TL - 0.02) * (1.0 - Kit.seg(t2fb, TL, TL + 0.08));
			double dn2h5 = (land2fo > 0.0 ? Math.exp((-land2fo) * 6.0) : 0.0);
			double fl2h6 = ((J.same(((String) (o2fe.get("air"))), "flip") && fly2h2) ? J.io(u2fn) * Kit.TAU : 0.0);
			if (fly2h2) {
			}
			g2fa.push().t(p2h3.n(0.0), p2h3.n(1.0), p2h3.n(2.0));
			if (J.t(fl2h6)) {
				g2fa.t(0.0, 1.0, 0.0).ry(Math.atan2(d2fj.n(0.0), d2fj.n(1.0))).rx(fl2h6).ry(-(Math.atan2(d2fj.n(0.0), d2fj.n(1.0)))).t(0.0, -1.0, 0.0);
			}
			double lift2h7 = (fly2h2 ? Math.sin(u2fn * Kit.PI) : 0.0);
			if ((fly2h2 && J.same(((String) (o2fe.get("air"))), "float"))) {
				g2fa.push().t(-0.35, 2.7, 0.0).ry(Math.sin(t2fb * 4.0) * 0.3).rz(Math.sin(t2fb * 7.0) * 0.15);
				{
					double i2h8 = -3.0;
					for (; i2h8 <= 3.0; i2h8++) {
						Kit.cell(g2fa, 0.0, (-Math.abs(i2h8)) * 0.05, i2h8 * 0.24, 1.5 - (Math.abs(i2h8) * 0.36), 0.07, 0.24, Kit.hue(Nn2fh, 0.3 + (((double) ((int) (i2h8) & (int) (1.0))) * 0.15)), 1.0, 0.8);
					}
				}
				Kit.cell(g2fa, 0.0, -0.4, 0.05, 0.07, 0.7, 0.07, Kit.hue(Nn2fh, 0.6), 1.0, Double.NaN);
				g2fa.d--;
			}
			g2fa.d--;
			return null;
		}));
	}
}
