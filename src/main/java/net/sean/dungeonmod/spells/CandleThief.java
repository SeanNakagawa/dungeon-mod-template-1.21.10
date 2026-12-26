package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class CandleThief {
	static final double CZ = 5.6;
	static final Arr N = Arr.of(1.0, 2.0, 3.0, 5.0);
	static final double TL = 0.3;
	static final double TP = 0.95;
	static final double TH = 1.55;
	static final double TS = 2.15;

	private CandleThief() {
	}

	static double bite(double i2h9) {
		return TS + 0.08 + (i2h9 * 0.07);
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "candle-thief", "school", "dark", "slot", "Right click", "dur", (Object) (3.5), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "light", "label", "Stolen light", "list", Arr.all(Arr.all("flame", "Candle flames"), Arr.all("wisp", "Little ghosts"), Arr.all("star", "Sparks"))), J.obj("id", "then", "label", "Then", "list", Arr.all(Arr.all("bite", "The dark bites"), Arr.all("burn", "They burn violet"), Arr.all("back", "Thrown back as cold fire")))), "cast", (Fn) a465 -> {
			Cuboids g2ha = ((Cuboids) (J.arg(a465, 0)));
			double t2hb = J.dbl(a465, 1);
			Obj env2hc = ((Obj) (J.arg(a465, 2)));
			double k2hd = J.dbl(a465, 3);
			Obj o2he = ((Obj) (J.arg(a465, 4)));
			Arr F2hf = ((Arr) (J.arg(a465, 5)));
			Arr R2hg = Kit.pal("dark");
			Arr Y2hh = Kit.pal((J.same(((String) (o2he.get("light"))), "star") ? "storm" : "gold"));
			double S2hi = Math.sqrt(J.SZ);
			double n2hj = N.n(k2hd);
			Arr hold2hk = Arr.of(-0.5, 2.0, CZ - 0.85);
			double out2hl = Kit.seg(t2hb, TS - 0.03, TS + 0.05);
			Fn lit2hw = (Fn) a461 -> {
				double x2hm = J.dbl(a461, 0);
				double y2hn = J.dbl(a461, 1);
				double z2ho = J.dbl(a461, 2);
				double s2hp = J.dbl(a461, 3);
				double turn2hq = J.dbl(a461, 4);
				double i2hr = J.dbl(a461, 5);
				double c2hs = J.dbl(a461, 6);
				Arr P2ht = (turn2hq > 0.5 ? R2hg : Y2hh);
				if (J.same(((String) (o2he.get("light"))), "flame")) {
					Kit.smallFlame(g2ha, x2hm, y2hn, z2ho, s2hp * 1.5, t2hb, i2hr, c2hs, ((turn2hq > 0.3 && turn2hq < 0.7) ? Kit.pal("rose") : P2ht));
					Kit.mote(g2ha, x2hm, y2hn + (s2hp * 0.15), z2ho, s2hp * 0.45, Arr.of(1.0, 1.0, 1.0), c2hs, (Mat) null);
				} else if (J.same(((String) (o2he.get("light"))), "star")) {
					Kit.glint(g2ha, x2hm, y2hn + (s2hp * 0.5), z2ho, s2hp * (1.3 + (0.2 * Math.sin(t2hb * 19.0 + i2hr))), ((Arr) (P2ht.at(1.0))), c2hs, t2hb * 3.0 + i2hr);
				} else {
					g2ha.push().t(x2hm, y2hn + (s2hp * 0.5), z2ho).ry(Math.sin(t2hb * 2.0 + i2hr) * 0.5);
					Kit.cell(g2ha, 0.0, 0.1 * s2hp, 0.0, s2hp * 0.8, s2hp * 0.7, s2hp * 0.7, Kit.hue(P2ht, 0.12), c2hs, 1.0);
					Kit.cell(g2ha, 0.0, 0.5 * s2hp, 0.0, s2hp * 0.5, s2hp * 0.22, s2hp * 0.45, Kit.hue(P2ht, 0.05), c2hs, 1.0);
					{
						double j2hu = 0.0;
						for (; j2hu < 3.0; j2hu++) {
							Kit.cell(g2ha, ((j2hu - 1.0) * s2hp) * 0.27, (-0.35) * s2hp - ((0.08 * Math.sin(t2hb * 9.0 + (j2hu * 2.0))) * s2hp), 0.0, s2hp * 0.2, s2hp * 0.34, s2hp * 0.5, Kit.hue(P2ht, 0.3), c2hs * 0.85, 1.0);
						}
					}
					Arr q459 = Arr.of(-1.0, 1.0);
					for (int i460 = 0; i460 < q459.size(); i460++) {
						double e2hv = q459.n(i460);
						Kit.cell(g2ha, (e2hv * s2hp) * 0.18, 0.14 * s2hp, s2hp * 0.36, s2hp * 0.13, s2hp * 0.2, 0.04, Arr.of(0.12, 0.08, 0.16), c2hs, Double.NaN);
					}
					g2ha.d--;
				}
				return null;
			};
			{
				double i2hx = 0.0;
				for (; i2hx < n2hj; i2hx++) {
					Arr f2hy = ((Arr) (F2hf.at(i2hx)));
					double s02hz = TL + (i2hx * 0.05);
					double gr2i0 = J.back(Kit.seg(t2hb, s02hz, s02hz + 0.25));
					if (gr2i0 <= 0.0) {
						continue;
					}
					double u2i1 = J.io(Kit.seg(t2hb, TP + (i2hx * 0.06), TH + (i2hx * 0.04)));
					double a2i2 = (i2hx / n2hj) * Kit.TAU + (t2hb * 3.0);
					double crown2i3 = (k2hd == 3.0 ? J.io(Kit.seg(t2hb, 1.6, 1.95)) : 0.0);
					double r2i4 = (n2hj > 1.0 ? 0.3 + (k2hd * 0.05) : 0.0) * S2hi;
					Arr home2i5 = Arr.of(Kit.lerp(hold2hk.n(0.0) + (Math.cos(a2i2) * r2i4), Math.cos(a2i2) * 0.55, crown2i3), Kit.lerp(hold2hk.n(1.0) + (Math.sin(a2i2 * 2.0) * 0.1), 2.35, crown2i3), Kit.lerp(hold2hk.n(2.0) + (Math.sin(a2i2) * r2i4), CZ + (Math.sin(a2i2) * 0.55), crown2i3));
					Arr from2i6 = Arr.of(f2hy.n(0.0), 2.25 + (Math.sin(t2hb * 3.0 + i2hx) * 0.06), f2hy.n(1.0));
					double sd2i7 = (J.t(i2hx % 2.0) ? 1.0 : -1.0);
					Fn P2ia = (Fn) a462 -> {
				double v2i8 = J.dbl(a462, 0);
				double w2i9 = Math.sin(v2i8 * Kit.PI);
				return Arr.of(Kit.lerp(from2i6.n(0.0), home2i5.n(0.0), v2i8) + ((sd2i7 * w2i9) * 0.8), Kit.lerp(from2i6.n(1.0), home2i5.n(1.0), v2i8) + (w2i9 * 0.8), Kit.lerp(from2i6.n(2.0), home2i5.n(2.0), v2i8));
			};
					Arr p2ib = ((Arr) (J.call(P2ia, (Object) u2i1)));
					double sz2ic = ((0.24 + (k2hd * 0.025)) * S2hi) * gr2i0;
					if (!(J.t(out2hl))) {
						J.call(lit2hw, (Object) (p2ib.n(0.0)), (Object) (p2ib.n(1.0)), (Object) (p2ib.n(2.0)), (Object) sz2ic, (Object) u2i1, (Object) i2hx, (Object) (1.0));
						if ((u2i1 > 0.0 && k2hd > 0.0)) {
							{
								double j2id = 1.0;
								for (; j2id < 14.0; j2id++) {
									double v2ie = u2i1 - (j2id * 0.045);
									if (v2ie < 0.0) {
										break;
									}
									Arr q2if = ((Arr) (J.call(P2ia, (Object) v2ie)));
									Kit.mote(g2ha, q2if.n(0.0), q2if.n(1.0) + 0.1 + (Math.sin(t2hb * 5.0 + j2id) * 0.05), q2if.n(2.0), 0.12 * (1.0 - (j2id / 16.0)), Kit.hue(R2hg, 0.25 + (j2id * 0.05)), 0.85, (Mat) null);
								}
							}
						}
						if (u2i1 == 0.0) {
							{
								double j2ig = 0.0;
								for (; j2ig < 3.0; j2ig++) {
									double v2ih = (t2hb * 1.3 + (j2ig / 3.0) + (i2hx * 0.3)) % 1.0;
									Kit.mote(g2ha, p2ib.n(0.0) + (Math.sin(v2ih * 7.0 + i2hx) * 0.08), p2ib.n(1.0) + 0.4 + (v2ih * 0.5), p2ib.n(2.0), 0.08 * (1.0 - v2ih), Kit.hue(Y2hh, v2ih * 0.7), Double.NaN, (Mat) null);
								}
							}
						}
					} else if (!J.same(((String) (o2he.get("then"))), "back")) {
						double q2ii = t2hb - TS;
						if (q2ii < 0.9) {
							{
								double j2ij = 0.0;
								for (; j2ij < 5.0; j2ij++) {
									double v2ik = Kit.c01(q2ii / 0.9 - (j2ij * 0.08));
									if ((v2ik > 0.0 && v2ik < 1.0)) {
										Kit.mote(g2ha, home2i5.n(0.0) + (Math.sin(v2ik * 9.0 + j2ij + i2hx) * 0.13), home2i5.n(1.0) + (v2ik * 1.2), home2i5.n(2.0), 0.14 * (1.0 - v2ik), Kit.hue(Kit.pal("ash"), 0.15 + (v2ik * 0.6)), 1.0 - v2ik, (Mat) null);
									}
								}
							}
						}
					}
					double h2il = t2hb - bite(i2hx);
					double x2im = f2hy.n(0.0);
					double z2in = f2hy.n(1.0);
					if ((t2hb > TP + 0.3 && h2il < 0.5)) {
						double q2io = J.io(Kit.seg(t2hb, TP + 0.3, TH + 0.2)) * (1.0 - Kit.seg(h2il, 0.2, 0.5));
						{
							double j2ip = 0.0;
							for (; j2ip < 14.0 + (k2hd * 3.0); j2ip++) {
								double b2iq = j2ip * 2.4 + (t2hb * 0.7);
								double d2ir = ((0.95 * S2hi) * q2io) * Math.sqrt(j2ip / (14.0 + (k2hd * 3.0)));
								Kit.cell(g2ha, x2im + (Math.cos(b2iq) * d2ir), 0.03 + ((j2ip % 2.0) * 0.008), z2in + (Math.sin(b2iq) * d2ir), 0.3, 0.03, 0.3, Kit.hue(R2hg, 0.82), 0.9, Double.NaN);
							}
						}
						if (k2hd > 1.0) {
							g2ha.push().t(x2im, 0.05, z2in);
							Kit.hoop(g2ha, (1.05 * S2hi) * q2io, 0.07, R2hg, 0.35, Kit.xc(1.0), J.obj("gap", (Object) (4.0), "spin", (Object) ((-t2hb) * 2.0)));
							g2ha.d--;
						}
					}
					if (((J.same(((String) (o2he.get("then"))), "bite") && h2il > -0.4) && h2il < 0.45)) {
						double op2is = (h2il < 0.0 ? J.back(Kit.seg(h2il, -0.4, -0.12)) : 1.0);
						double cl2it = J.in_(Kit.seg(h2il, -0.1, 0.0));
						double c2iu = 1.0 - Kit.seg(h2il, 0.15, 0.45);
						Arr q463 = Arr.of(-1.0, 1.0);
						for (int i464 = 0; i464 < q463.size(); i464++) {
							double s2iv = q463.n(i464);
							{
								double j2iw = 0.0;
								for (; j2iw < 6.0 + k2hd; j2iw++) {
									double b2ix = ((j2iw + 0.5) / (6.0 + k2hd)) * Kit.PI;
									double rr02iy = 0.85 * S2hi;
									double px2iz = Math.cos(b2ix) * rr02iy;
									double pz2j0 = ((s2iv * Math.sin(b2ix)) * rr02iy) * (1.0 - (cl2it * 0.75));
									double L2j1 = ((0.75 + (k2hd * 0.1)) * S2hi) * op2is;
									g2ha.push().t(x2im + (px2iz * (1.0 - (cl2it * 0.35))), 0.05, z2in + pz2j0).rx(((-s2iv) * cl2it) * 0.3);
									{
										double m2j2 = 0.0;
										for (; m2j2 < 4.0; m2j2++) {
											Kit.cell(g2ha, 0.0, ((L2j1 * (m2j2 + 0.5)) / 4.0) * (1.0 + (cl2it * 0.5)), 0.0, (0.24 * (1.0 - (m2j2 * 0.2))) * S2hi, (L2j1 / 4.0) * (1.0 + (cl2it * 0.5)), (0.24 * (1.0 - (m2j2 * 0.2))) * S2hi, (m2j2 == 3.0 ? ((Arr) (R2hg.at(0.0))) : Kit.hue(R2hg, 0.85 - (m2j2 * 0.22))), c2iu, (m2j2 > 1.0 ? 1.0 : 0.7));
										}
									}
									g2ha.d--;
								}
							}
						}
					}
					if (((J.same(((String) (o2he.get("then"))), "burn") && h2il > -0.05) && h2il < 0.9)) {
						{
							double j2j3 = 0.0;
							for (; j2j3 < 5.0 + k2hd; j2j3++) {
								double b2j4 = (j2j3 / (5.0 + k2hd)) * Kit.TAU + t2hb;
								Kit.smallFlame(g2ha, x2im + (Math.cos(b2j4) * 0.5), 0.1 + ((j2j3 % 3.0) * 0.35), z2in + (Math.sin(b2j4) * 0.5), ((0.55 + (k2hd * 0.08)) * S2hi) * (1.0 - Kit.seg(h2il, 0.5, 0.9)), t2hb, j2j3 + i2hx, 1.0, R2hg);
							}
						}
					}
					if (J.same(((String) (o2he.get("then"))), "back")) {
						double v2j5 = (t2hb - TS) / (0.08 + (i2hx * 0.07));
						if ((v2j5 > 0.0 && v2j5 < 1.0)) {
							double e2j6 = J.in2(v2j5);
							Arr q2j7 = Arr.of(Kit.lerp(home2i5.n(0.0), x2im, e2j6), Kit.lerp(home2i5.n(1.0), 1.3, e2j6), Kit.lerp(home2i5.n(2.0), z2in + 0.2, e2j6));
							J.call(lit2hw, (Object) (q2j7.n(0.0)), (Object) (q2j7.n(1.0) - 0.1), (Object) (q2j7.n(2.0)), (Object) (sz2ic * 1.2), (Object) (1.0), (Object) i2hx, (Object) (1.0));
							{
								double j2j8 = 1.0;
								for (; j2j8 < 5.0; j2j8++) {
									Kit.mote(g2ha, Kit.lerp(q2j7.n(0.0), home2i5.n(0.0), j2j8 * 0.07), Kit.lerp(q2j7.n(1.0), home2i5.n(1.0), j2j8 * 0.07), Kit.lerp(q2j7.n(2.0), home2i5.n(2.0), j2j8 * 0.07), 0.2 - (j2j8 * 0.03), Kit.hue(R2hg, j2j8 * 0.18), Double.NaN, (Mat) null);
								}
							}
						}
					}
					Kit.burst(g2ha, x2im, 1.2, z2in + 0.2, h2il, 0.4, 8.0 + (k2hd * 3.0), 0.95, 0.17, R2hg, i2hx * 11.0, 0.5);
				}
			}
			if ((t2hb > TS && t2hb < TS + 0.5)) {
				double u2j9 = (t2hb - TS) / 0.5;
				{
					double i2ja = 0.0;
					for (; i2ja < (1.0 + ((k2hd > 1.0) ? 1.0 : 0.0)); i2ja++) {
						g2ha.push().t(0.0, 1.9, CZ - 0.9 - (u2j9 * (2.5 + i2ja))).rx(Kit.PI / 2.0);
						Kit.hoop(g2ha, (0.25 + (u2j9 * (1.0 + (i2ja * 0.5)))) * S2hi, 0.08, R2hg, 0.15 + (u2j9 * 0.5), 1.0 - u2j9, J.obj("spin", (Object) (t2hb * 3.0), "gap", (Object) (4.0)));
						g2ha.d--;
					}
				}
			}
			double dr2jb = J.io(Kit.seg(t2hb, 0.15, 0.45));
			double pl2jc = J.io(Kit.seg(t2hb, TP, TH));
			double bl2jd = Kit.sm(t2hb, TS - 0.12, TS, TS + 0.25, TS + 0.6);
			double rc2je = J.io(Kit.seg(t2hb, 2.8, 3.2));
			return null;
		}));
	}
}
