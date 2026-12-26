package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Runewheel {
	static final double CZ = 5.8;
	static final double TB = 2.65;
	static final Arr RAD = Arr.of(1.7, 2.3, 3.0, 4.0);
	static final Obj STAR = J.obj("five", Arr.of(5.0, 2.0), "six", Arr.of(6.0, 2.0), "seven", Arr.of(7.0, 3.0), "eight", Arr.of(8.0, 3.0));

	private Runewheel() {
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "runewheel", "school", "arcane", "slot", "Z", "dur", (Object) (4.2), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "star", "label", "Star", "list", Arr.all(Arr.all("seven", "Seven points"), Arr.all("five", "Five"), Arr.all("six", "Six"), Arr.all("eight", "Eight"))), J.obj("id", "end", "label", "Ends in", "list", Arr.all(Arr.all("pillars", "Pillars"), Arr.all("dome", "Dome"), Arr.all("fold", "Folds shut")))), "hits", (Fn) a498 -> {
			double k2ob = J.dbl(a498, 0);
			Arr F2oc = ((Arr) (J.arg(a498, 1)));
			return F2oc.map((Fn) a497 -> {
				Arr f2od = ((Arr) (J.arg(a497, 0)));
				double i2oe = J.dbl(a497, 1);
				return (J.hypot(f2od.n(0.0), f2od.n(1.0) - Kit.AIM.n(1.0)) < RAD.n(k2ob) * J.SZ + 0.5 ? Arr.of(TB + 0.02 + (i2oe * 0.02)) : new Arr());
			});
		}, "cast", (Fn) a504 -> {
			Cuboids g2of = ((Cuboids) (J.arg(a504, 0)));
			double t2og = J.dbl(a504, 1);
			Obj env2oh = ((Obj) (J.arg(a504, 2)));
			double k2oi = J.dbl(a504, 3);
			Obj o2oj = ((Obj) (J.arg(a504, 4)));
			Arr F2ok = ((Arr) (J.arg(a504, 5)));
			Arr R2ol = Kit.pal("arcane");
			Arr G2om = Kit.pal("gold");
			double r2on = RAD.n(k2oi) * J.SZ;
			Arr q499 = (Arr) (((Arr) (J.idx(STAR, ((String) (o2oj.get("star")))))));
			double n2oo = q499.n(0);
			double s2op = q499.n(1);
			double dt2oq = t2og - TB;
			double wind2or = J.in2(Kit.seg(t2og, 1.6, TB));
			double sp2os = t2og * 0.5 + (wind2or * 5.0);
			double c2ot = (dt2oq > 0.0 ? 1.0 - Kit.seg(dt2oq, 0.12, 0.7) : 1.0);
			double X2ou = Kit.AIM.n(0.0);
			double Z2ov = Kit.AIM.n(1.0);
			double S2ow = Math.sqrt(J.SZ);
			Fn Q2oz = (Fn) a500 -> {
				double a2ox = J.dbl(a500, 0);
				double b2oy = J.dbl(a500, 1);
				return (Object) (J.io(Kit.seg(t2og, a2ox, b2oy)));
			};
			double press2p0 = (J.same(((String) (o2oj.get("end"))), "fold") ? J.in_(Kit.seg(t2og, TB - 0.22, TB)) : 0.0);
			if (k2oi > 1.0) {
			}
			double hd2p1 = Kit.seg(t2og, 0.3, 1.5);
			if ((hd2p1 > 0.0 && hd2p1 < 1.0)) {
				double a2p2 = (hd2p1 * Kit.TAU) * 2.2;
				Kit.mote(g2of, X2ou + (Math.cos(a2p2) * r2on), 0.12, Z2ov + (Math.sin(a2p2) * r2on), 0.3, ((Arr) (R2ol.at(0.0))), Double.NaN, (Mat) null);
				{
					double i2p3 = 0.0;
					for (; i2p3 < 6.0; i2p3++) {
						Kit.mote(g2of, X2ou + (Math.cos(a2p2 - (i2p3 * 0.08)) * r2on), 0.15 + (J.rnd(i2p3 + Math.floor(t2og * 20.0)) * 0.5), Z2ov + (Math.sin(a2p2 - (i2p3 * 0.08)) * r2on), 0.11, Kit.hue(R2ol, i2p3 * 0.12), Double.NaN, (Mat) null);
					}
				}
			}
			if (t2og < 0.35) {
				double u2p4 = Kit.seg(t2og, 0.08, 0.32);
				if (u2p4 > 0.0) {
					Kit.mote(g2of, Kit.lerp(0.45, X2ou + r2on, u2p4), Kit.lerp(2.35, 0.1, u2p4 * u2p4), Kit.lerp(CZ - 1.35, Z2ov, u2p4), 0.22, ((Arr) (R2ol.at(0.0))), Double.NaN, (Mat) null);
				}
			}
			if (c2ot > 0.05) {
				g2of.push().t(X2ou, 0.05, Z2ov);
				Kit.hoop(g2of, r2on, 0.13, R2ol, 0.1 + (wind2or * 0.1), c2ot, J.obj("q", (Object) (J.num(J.call(Q2oz, (Object) (0.3), (Object) (0.8)))), "spin", (Object) (sp2os * 0.4)));
				Kit.poly(g2of, r2on * 0.9, n2oo, s2op, 0.09 + (wind2or * 0.03), R2ol, 0.1, c2ot, J.obj("q", (Object) (J.num(J.call(Q2oz, (Object) (0.6), (Object) (1.4)))), "spin", (Object) ((-sp2os) * 0.5)));
				if (k2oi > 0.0) {
					Kit.hoop(g2of, r2on * 0.78, 0.08, R2ol, 0.4, c2ot, J.obj("q", (Object) (J.num(J.call(Q2oz, (Object) (0.7), (Object) (1.1)))), "spin", (Object) (-sp2os)));
					Kit.runes(g2of, r2on * 0.89, 0.062 * S2ow, Math.floor(r2on * 5.4 + .5), G2om, 0.25, c2ot, J.obj("q", (Object) (J.num(J.call(Q2oz, (Object) (0.8), (Object) (1.6)))), "spin", (Object) (sp2os * 0.4), "run", (Object) (t2og * 0.9)));
				}
				if (k2oi > 1.0) {
					Kit.hoop(g2of, r2on * 1.12, 0.07, R2ol, 0.3, Kit.xc(c2ot), J.obj("q", (Object) (J.num(J.call(Q2oz, (Object) (0.9), (Object) (1.4)))), "spin", (Object) ((-sp2os) * 0.5), "gap", (Object) (3.0)));
					{
						double i2p5 = 0.0;
						for (; i2p5 < n2oo; i2p5++) {
							Arr p2p6 = Kit.spot(r2on * 0.9, (i2p5 / n2oo) * Kit.TAU - (sp2os * 0.5), Double.NaN);
							double q2p7 = J.num(J.call(Q2oz, (Object) (1.2 + (i2p5 * 0.04)), (Object) (1.5 + (i2p5 * 0.04))));
							g2of.push().t(p2p6.n(0.0), 0.0, p2p6.n(2.0));
							Kit.hoop(g2of, (0.3 * S2ow) * q2p7, 0.07, G2om, 0.2, Kit.xc(c2ot), J.obj("step", (Object) (0.15)));
							Kit.mote(g2of, 0.0, 0.25 + (Math.sin(t2og * 5.0 + i2p5) * 0.08), 0.0, 0.17 * q2p7, ((Arr) (R2ol.at(0.0))), c2ot, (Mat) null);
							g2of.d--;
						}
					}
				}
				Kit.poly(g2of, r2on * 0.42, (n2oo > 6.0 ? 4.0 : 3.0), 1.0, 0.08, G2om, 0.3, c2ot, J.obj("q", (Object) (J.num(J.call(Q2oz, (Object) (1.0), (Object) (1.5)))), "spin", (Object) sp2os));
				Kit.hoop(g2of, r2on * 0.42, 0.07, R2ol, 0.25, c2ot, J.obj("q", (Object) (J.num(J.call(Q2oz, (Object) (0.9), (Object) (1.3)))), "spin", (Object) sp2os));
				g2of.d--;
			}
			if (((k2oi == 3.0 && t2og > 1.5) && dt2oq < 0.15)) {
				{
					double i2p8 = 0.0;
					for (; i2p8 < 3.0; i2p8++) {
						double u2p9 = J.back(Kit.seg(t2og, 1.5 + (i2p8 * 0.12), 2.0 + (i2p8 * 0.12)));
						double q2pa = J.in2(Kit.seg(t2og, TB - 0.25, TB));
						g2of.push().t(X2ou, 1.5 * u2p9, Z2ov).ry((sp2os * (1.0 + (i2p8 * 0.4))) * (J.t(i2p8 % 2.0) ? -1.0 : 1.0)).rx((u2p9 * (1.0 - q2pa)) * (0.5 + (i2p8 * 0.55)));
						Kit.hoop(g2of, (r2on * (0.8 - (i2p8 * 0.16))) * (1.0 - (q2pa * 0.7)), 0.1, (J.t(i2p8 % 2.0) ? G2om : R2ol), 0.15 + (i2p8 * 0.1), Kit.xc(1.0), J.obj("step", (Object) (0.24)));
						if (i2p8 == 0.0) {
							Kit.runes(g2of, (r2on * 0.68) * (1.0 - (q2pa * 0.7)), 0.06, 14.0, G2om, 0.15, Kit.xc(1.0), J.obj("up", (Object) true, "run", (Object) t2og));
						}
						g2of.d--;
					}
				}
			}
			if ((t2og > 0.9 && dt2oq < 0.0)) {
				{
					double i2pb = 0.0;
					for (; i2pb < Kit.nn(8.0 + (k2oi * 8.0)); i2pb++) {
						double v2pc = (t2og * (0.7 + wind2or) + J.rnd(i2pb)) % 1.0;
						double a2pd = J.rnd(i2pb + 3.0) * Kit.TAU;
						double d2pe = r2on * Math.sqrt(J.rnd(i2pb + 6.0));
						Kit.mote(g2of, X2ou + (Math.cos(a2pd) * d2pe), v2pc * 1.6, Z2ov + (Math.sin(a2pd) * d2pe), 0.1 * (1.0 - v2pc), Kit.hue(R2ol, v2pc * 0.7), Double.NaN, (Mat) null);
					}
				}
			}
			if ((press2p0 > 0.0 && dt2oq < 0.2)) {
				Arr q501 = Arr.of(-1.0, 1.0);
				for (int i502 = 0; i502 < q501.size(); i502++) {
					double q2pf = q501.n(i502);
					g2of.push().t(X2ou, 0.1, Z2ov).rz((q2pf * press2p0) * 1.45);
					{
						double i2pg = 0.0;
						for (; i2pg <= 10.0; i2pg++) {
							double a2ph = (i2pg / 10.0 - 0.5) * Kit.PI;
							Kit.glowRod(g2of, Arr.of(0.0, 0.0, 0.0), Arr.of((q2pf * Math.cos(a2ph)) * r2on, 0.0, Math.sin(a2ph) * r2on), 0.09, R2ol, 0.2 + ((i2pg % 2.0) * 0.2), 0.9);
						}
					}
					g2of.d--;
				}
			}
			if (dt2oq > 0.0) {
				double life2pi = 0.75;
				double u2pj = dt2oq / life2pi;
				Kit.burst(g2of, X2ou, 0.6, Z2ov, dt2oq, 0.5, 16.0 + (k2oi * 8.0), 1.4 + (k2oi * 0.4), 0.2, R2ol, 30.0, 0.7);
				if (u2pj < 1.0) {
					if (J.same(((String) (o2oj.get("end"))), "pillars")) {
						{
							double i2pk = 0.0;
							for (; i2pk < n2oo; i2pk++) {
								Arr p2pl = Kit.spot(r2on * 0.9, (i2pk / n2oo) * Kit.TAU - ((sp2os * 0.5) * 0.999), Double.NaN);
								double q2pm = Kit.sm(dt2oq, i2pk * 0.012, 0.08 + (i2pk * 0.012), 0.3, 0.7);
								Kit.lightshaft(g2of, X2ou + p2pl.n(0.0), Z2ov + p2pl.n(2.0), 0.0, ((1.8 + (k2oi * 0.7)) * S2ow) * J.out(Kit.seg(dt2oq, 0.0, 0.2)), 0.2 + (k2oi * 0.03), t2og, (J.t(i2pk % 2.0) ? G2om : R2ol), q2pm);
							}
						}
						Kit.lightshaft(g2of, X2ou, Z2ov, 0.0, ((2.4 + (k2oi * 1.1)) * S2ow) * J.out(Kit.seg(dt2oq, 0.0, 0.15)), 0.4 + (k2oi * 0.12), t2og, R2ol, Kit.sm(dt2oq, 0.0, 0.06, 0.35, 0.75));
					} else if (J.same(((String) (o2oj.get("end"))), "dome")) {
						g2of.push().t(X2ou, 0.0, Z2ov);
						Kit.orb(g2of, r2on * J.out(Kit.c01(u2pj * 1.6)), 5.0 + k2oi, (Fn) a503 -> {
				double x2pn = J.dbl(a503, 0);
				double y2po = J.dbl(a503, 1);
				double z2pp = J.dbl(a503, 2);
				double a2pq = J.dbl(a503, 3);
				double b2pr = J.dbl(a503, 4);
				double d2ps = J.dbl(a503, 5);
				return ((y2po < -0.05 || J.rnd(a2pq * 3.0 + (b2pr * 7.0) + (d2ps * 13.0)) < u2pj) ? ((Obj) (null)) : J.obj("k", Kit.hue(R2ol, 0.1 + (u2pj * 0.6) + (((double) ((int) (a2pq + b2pr + d2ps) & (int) (1.0))) * 0.15)), "c", (Object) (Kit.snap((J.t((a2pq + b2pr + d2ps) % 3.0) ? 0.3 : 0.75) * (1.0 - u2pj), 8.0)), "g", (Object) (1.0)));
			});
						g2of.d--;
					} else {
						{
							double j2pt = 0.0;
							for (; j2pt < 3.0; j2pt++) {
								double y2pu = u2pj * (2.0 + k2oi) - (j2pt * 0.4);
								if (y2pu > 0.0) {
									g2of.push().t(X2ou, y2pu, Z2ov).rx(Kit.PI / 2.0);
									Kit.hoop(g2of, 0.4 + ((u2pj * r2on) * 0.8), 0.1, R2ol, u2pj, 1.0 - u2pj, J.obj("spin", (Object) (t2og * 4.0)));
									g2of.d--;
								}
							}
						}
						Kit.lightshaft(g2of, X2ou, Z2ov, 0.0, ((3.0 + k2oi) * S2ow) * (1.0 - (u2pj * 0.3)), 0.25, t2og, G2om, 1.0 - u2pj);
					}
					g2of.push().t(X2ou, 0.06, Z2ov);
					Kit.hoop(g2of, r2on + ((J.out(u2pj) * (1.0 + (k2oi * 0.4))) * J.SZ), 0.15, R2ol, u2pj, 1.0 - u2pj, (Obj) null);
					g2of.d--;
					{
						double i2pv = 0.0;
						for (; i2pv < Kit.nn(6.0 + (k2oi * 4.0)); i2pv++) {
							double a2pw = i2pv * 2.4;
							double e2px = J.out(u2pj);
							g2of.push().t(X2ou + (((Math.cos(a2pw) * e2px) * r2on) * 1.2), 0.6 + (e2px * (1.0 + (J.rnd(i2pv) * 1.6))) - (u2pj * u2pj), Z2ov + (((Math.sin(a2pw) * e2px) * r2on) * 1.2)).ry(-a2pw + (Kit.PI / 2.0) + (u2pj * 3.0));
							Kit.rune(g2of, i2pv, 0.07 * S2ow, (J.t(i2pv % 2.0) ? G2om : R2ol), u2pj * 0.7, 1.0 - u2pj, Double.NaN);
							g2of.d--;
						}
					}
				}
				if (dt2oq < 0.2) {
				}
			}
			double pl2py = J.back(Kit.seg(t2og, 0.02, 0.22));
			double tw2pz = Kit.sm(t2og, 0.4, 0.7, 2.2, 2.5);
			double sl2q0 = J.in2(Kit.seg(t2og, TB - 0.14, TB));
			double rc2q1 = J.io(Kit.seg(t2og, 3.4, 3.9));
			return null;
		}));
	}
}
