package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class EyeOfTheStorm {
	static final double CZ = 7.6;
	static final double TW = 1.2;
	static final double TF = 4.5;
	static final Arr HT = Arr.of(3.8, 5.0, 6.4, 8.0);
	static final Arr WID = Arr.of(1.1, 1.5, 2.0, 2.7);

	private EyeOfTheStorm() {
	}

	static Arr axis(double y2wb, double t2wc, double H2wd) {
		return Arr.of((Math.sin(y2wb * 0.75 - (t2wc * 3.1)) * 0.3) * (y2wb / H2wd + 0.2), (Math.cos(y2wb * 0.6 - (t2wc * 2.7)) * 0.3) * (y2wb / H2wd + 0.2));
	}

	static double wide(double y2we, double H2wf, double W2wg) {
		return 0.32 + (Math.pow(y2we / H2wf, 1.7) * W2wg);
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "eye-of-the-storm", "school", "storm", "ult", (Object) true, "slot", "Q, ultimate", "dur", (Object) (7.2), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "storm", "label", "Storm", "list", Arr.all(Arr.all("funnel", "One twister"), Arr.all("dragon", "Storm dragon"), Arr.all("three", "Three twisters"))), J.obj("id", "end", "label", "Finish", "list", Arr.all(Arr.all("strike", "One huge strike"), Arr.all("eye", "The eye opens"), Arr.all("burst", "Blown apart")))), "cast", (Fn) a558 -> {
			Cuboids g2wh = ((Cuboids) (J.arg(a558, 0)));
			double t2wi = J.dbl(a558, 1);
			Obj env2wj = ((Obj) (J.arg(a558, 2)));
			double k2wk = J.dbl(a558, 3);
			Obj o2wl = ((Obj) (J.arg(a558, 4)));
			Arr F2wm = ((Arr) (J.arg(a558, 5)));
			Arr R2wn = Kit.pal("storm");
			Arr W2wo = Kit.pal("wind");
			double S2wp = Math.sqrt(J.SZ);
			double H2wq = HT.n(k2wk) * S2wp;
			double WD2wr = WID.n(k2wk) * S2wp;
			double X2ws = Kit.AIM.n(0.0);
			double Z2wt = Kit.AIM.n(1.0);
			double fl2wu = Math.floor(t2wi * 22.0);
			double dt2wv = t2wi - TF;
			boolean own2ww = !(J.t(J.COLOR));
			double gone2wx = Kit.seg(dt2wv, (J.same(((String) (o2wl.get("end"))), "eye") ? 0.9 : 0.05), (J.same(((String) (o2wl.get("end"))), "eye") ? 1.6 : 0.8));
			double up2wy = J.io(Kit.seg(t2wi, 0.7, 1.7));
			double rage2wz = Kit.seg(t2wi, 2.4, TF);
			Arr STR2x0 = new Arr();
			{
				double s2x1 = 2.1;
				double i2x2 = 0.0;
				for (; s2x1 < TF - 0.15; s2x1 += Arr.of(0.8, 0.55, 0.36, 0.23).n(k2wk), i2x2++) {
					STR2x0.push(Arr.of(s2x1, i2x2));
				}
			}
			double[] lit2x3 = {0.0};
			Arr q535 = STR2x0;
			for (int i536 = 0; i536 < q535.size(); i536++) {
				Arr q537 = (Arr) (q535.at(i536));
				double s2x4 = q537.n(0);
				if ((t2wi > s2x4 && t2wi < s2x4 + 0.1)) {
					lit2x3[0] = 1.0;
				}
			}
			if ((dt2wv > 0.0 && dt2wv < 0.2)) {
				lit2x3[0] = 1.0;
			}
			double n2x5 = Kit.nn(Arr.of(26.0, 42.0, 66.0, 104.0).n(k2wk));
			double RL2x6 = WD2wr * 1.5 + 1.0 + (k2wk * 0.55);
			double open2x7 = (J.same(((String) (o2wl.get("end"))), "eye") ? J.out(Kit.seg(dt2wv, 0.0, 0.9)) : 0.0);
			{
				double i2x8 = 0.0;
				for (; i2x8 < n2x5; i2x8++) {
					double u2x9 = Math.sqrt((i2x8 + 0.5) / n2x5);
					double s02xa = 0.25 + (J.rnd(i2x8) * 0.7);
					double q2xb = J.io(Kit.seg(t2wi, s02xa, s02xa + 0.8));
					if ((q2xb <= 0.0 || (gone2wx >= 1.0 && !J.same(((String) (o2wl.get("end"))), "eye")))) {
						continue;
					}
					double a2xc = u2x9 * 5.0 + (((i2x8 % 3.0) * Kit.TAU) / 3.0) + (t2wi * (1.5 - (u2x9 * 0.8))) + Kit.rr(i2x8, -0.2, 0.2);
					double d2xd = Kit.lerp(RL2x6 * 1.9, RL2x6 * u2x9, q2xb) + (dt2wv > 0.0 ? (J.same(((String) (o2wl.get("end"))), "eye") ? open2x7 * (1.6 + u2x9) : J.out(gone2wx) * 4.0) : 0.0);
					double s2xe = (Kit.rr(i2x8 + 3.0, 0.8, 1.35) * (0.62 + (k2wk * 0.1))) * S2wp;
					double c2xf = ((0.55 + (u2x9 < 0.4 ? 0.15 : 0.0)) * q2xb) * (1.0 - gone2wx);
					double y2xg = H2wq + (0.5 * (1.0 - u2x9)) + (Math.sin(a2xc * 2.0 + t2wi) * 0.12) + ((i2x8 % 3.0) * 0.22);
					if (c2xf <= 0.05) {
						continue;
					}
					Object on2xh = (J.t(lit2x3[0]) ? (Object) (J.rnd(i2x8 + fl2wu) < 0.5) : (Object) (lit2x3[0]));
					Arr kk2xi = (J.t(on2xh) ? Kit.hue(R2wn, 0.1) : (own2ww ? (i2x8 % 3.0 == 0.0 ? Arr.of(0.4, 0.47, 0.58) : (i2x8 % 3.0 == 1.0 ? Arr.of(0.58, 0.66, 0.78) : Arr.of(0.76, 0.84, 0.93))) : Kit.hue(R2wn, 0.35 + ((i2x8 % 3.0) * 0.2))));
					g2wh.push().t(X2ws + (Math.cos(a2xc) * d2xd), y2xg, Z2wt + (Math.sin(a2xc) * d2xd)).ry(J.rnd(i2x8) * 3.0 - a2xc).box(Mat.of("puff"), Kit.snap(s2xe * 1.5, 8.0), Kit.snap(s2xe * 0.62, 8.0), Kit.snap(s2xe, 8.0), J.look(kk2xi, Kit.snap(c2xf, 8.0), (J.t(on2xh) ? 1.0 : 0.5))).t(s2xe * 0.3, s2xe * 0.25, 0.0).box(Mat.of("puff"), Kit.snap(s2xe * 0.8, 8.0), Kit.snap(s2xe * 0.5, 8.0), Kit.snap(s2xe * 0.7, 8.0), J.look(kk2xi, Kit.snap(c2xf * 0.8, 8.0), (J.t(on2xh) ? 1.0 : 0.55)));
					g2wh.d--;
				}
			}
			Arr list2xj = (J.same(((String) (o2wl.get("storm"))), "three") ? Arr.all(Arr.of(0.0, 0.0, 1.0), Arr.of(1.0, 0.8, 0.62), Arr.of(2.0, 0.8, 0.62)) : Arr.all(Arr.of(0.0, 0.0, (J.same(((String) (o2wl.get("storm"))), "dragon") ? 0.72 : 1.0))));
			Arr q538 = list2xj;
			for (int i539 = 0; i539 < q538.size(); i539++) {
				Arr q540 = (Arr) (q538.at(i539));
				double id2xk = q540.n(0);
				double off2xl = q540.n(1);
				double sz2xm = q540.n(2);
				double a2xn = t2wi * 1.3 + (id2xk * Kit.PI);
				double ox2xo = (J.t(off2xl) ? (Math.cos(a2xn) * (2.0 + (k2wk * 0.45))) * S2wp : 0.0);
				double oz2xp = (J.t(off2xl) ? (Math.sin(a2xn) * (2.0 + (k2wk * 0.45))) * S2wp : 0.0);
				double lay2xq = Math.floor(H2wq / 0.3 + .5);
				double c02xr = 1.0 - gone2wx;
				if ((c02xr <= 0.0 || up2wy <= 0.0)) {
					continue;
				}
				{
					double j2xs = 0.0;
					for (; j2xs < lay2xq; j2xs++) {
						double v2xt = 1.0 - ((j2xs + 0.5) / lay2xq);
						if (v2xt > up2wy) {
							continue;
						}
						double y2xu = (1.0 - v2xt) * H2wq;
						Arr q541 = (Arr) (axis(y2xu, t2wi + id2xk, H2wq));
						double ax2xv = q541.n(0);
						double az2xw = q541.n(1);
						double r2xx = wide(y2xu, H2wq, WD2wr * sz2xm) * (1.0 + (gone2wx * 1.6) + (open2x7 * 1.2));
						double m2xy = Math.max(6.0, Math.floor(r2xx * 6.5 + .5));
						g2wh.push().t(X2ws + ox2xo + ax2xv, y2xu, Z2wt + oz2xp + az2xw);
						{
							double i2xz = 0.0;
							for (; i2xz < m2xy; i2xz++) {
								double b2y0 = (i2xz / m2xy) * Kit.TAU + (t2wi * (9.0 - (y2xu * 0.5))) + (y2xu * 1.1);
								double band2y1 = Math.sin(b2y0 * 2.0 - (y2xu * 2.2) + (t2wi * 2.0));
								if (band2y1 < -0.25) {
									continue;
								}
								g2wh.push().ry(-b2y0).t(r2xx, 0.0, 0.0).rz(-0.35).box(Mat.of("mote"), 0.1, 0.26, ((Kit.TAU * r2xx) / m2xy) * 0.9, J.look(Kit.hue((own2ww ? W2wo : R2wn), 0.25 + (band2y1 < 0.3 ? 0.4 : 0.0) + (J.rnd(i2xz + (j2xs * 3.0)) * 0.15)), Kit.snap((band2y1 > 0.5 ? 0.8 : 0.42) * c02xr, 8.0), 0.8));
								g2wh.d--;
							}
						}
						if ((k2wk > 0.0 && j2xs % 2.0 == 0.0)) {
							{
								double i2y2 = 0.0;
								for (; i2y2 < Math.max(4.0, m2xy * 0.4); i2y2++) {
									double b2y3 = (i2y2 / (m2xy * 0.4)) * Kit.TAU - (t2wi * 6.0) + y2xu;
									g2wh.push().ry(-b2y3).t(r2xx * 0.62, 0.0, 0.0);
									Kit.cell(g2wh, 0.0, 0.0, 0.0, 0.07, 0.22, 0.4, Kit.hue(R2wn, 0.35 + (J.rnd(i2y2) * 0.3)), 0.5 * c02xr, Double.NaN);
									g2wh.d--;
								}
							}
						}
						g2wh.d--;
					}
				}
				if (((k2wk > 0.0 && t2wi > 1.7) && dt2wv < 0.0)) {
					{
						double b2y4 = 0.0;
						for (; b2y4 < (1.0 + ((k2wk > 1.0) ? 1.0 : 0.0) + ((k2wk > 2.0) ? 1.0 : 0.0)); b2y4++) {
							double ph2y5 = t2wi * 5.0 + (b2y4 * 2.1) + id2xk;
							Object A2y6 = null;
							{
								double j2y7 = 0.0;
								for (; j2y7 <= 16.0; j2y7++) {
									double u2y8 = j2y7 / 16.0;
									double y2y9 = u2y8 * H2wq;
									Arr q542 = (Arr) (axis(y2y9, t2wi + id2xk, H2wq));
									double ax2ya = q542.n(0);
									double az2yb = q542.n(1);
									double r2yc = wide(y2y9, H2wq, WD2wr * sz2xm) + 0.18;
									double w2yd = ph2y5 + (u2y8 * 5.0) + ((J.rnd(j2y7 * 3.0 + fl2wu + (b2y4 * 9.0)) - 0.5) * 0.35);
									Arr e2ye = Arr.of(X2ws + ox2xo + ax2ya + (Math.cos(w2yd) * r2yc), y2y9 + ((J.rnd(j2y7 + fl2wu) - 0.5) * 0.25), Z2wt + oz2xp + az2yb + (Math.sin(w2yd) * r2yc));
									if ((J.t(A2y6) && J.rnd(fl2wu * 0.5 + b2y4) > 0.25)) {
										Kit.glowRod(g2wh, ((Arr) (A2y6)), e2ye, 0.08 + (k2wk * 0.01), R2wn, 0.02 + ((j2y7 % 3.0) * 0.06), Double.NaN);
									}
									A2y6 = e2ye;
								}
							}
						}
					}
				}
			}
			if ((up2wy > 0.85 && gone2wx < 1.0)) {
				{
					double i2yf = 0.0;
					for (; i2yf < Kit.nn(12.0 + (k2wk * 8.0)); i2yf++) {
						double v2yg = (t2wi * 1.3 + J.rnd(i2yf)) % 1.0;
						double a2yh = J.rnd(i2yf + 3.0) * Kit.TAU + (t2wi * 5.0);
						double d2yi = (0.5 + (v2yg * (1.4 + (k2wk * 0.4)))) * S2wp;
						Kit.puff(g2wh, X2ws + (Math.cos(a2yh) * d2yi), 0.2 + (v2yg * 0.7), Z2wt + (Math.sin(a2yh) * d2yi), 0.35 + (k2wk * 0.05), v2yg * 0.7, 0.7, (own2ww ? Kit.DUST : ((Arr) (R2wn.at(3.0)))));
					}
				}
				{
					double i2yj = 0.0;
					for (; i2yj < Kit.nn(6.0 + (k2wk * 9.0)); i2yj++) {
						double a2yk = t2wi * (4.0 + (J.rnd(i2yj) * 2.0)) + (i2yj * 2.4);
						double v2yl = (t2wi * 0.3 + J.rnd(i2yj + 1.0)) % 1.0;
						double y2ym = (v2yl * H2wq) * 0.8;
						double r2yn = wide(y2ym, H2wq, WD2wr) + 0.5 + (J.rnd(i2yj + 5.0) * 0.7);
						double s2yo = Kit.rr(i2yj, 0.13, 0.3) * S2wp;
						g2wh.push().t(X2ws + (Math.cos(a2yk) * r2yn), y2ym + 0.2, Z2wt + (Math.sin(a2yk) * r2yn)).ry(t2wi * 6.0 + i2yj).rx(t2wi * 5.0 + i2yj);
						if ((k2wk > 1.0 && i2yj % 3.0 == 0.0)) {
							g2wh.box(Mat.of("stone"), s2yo, s2yo * 0.8, s2yo, J.look(null, 1.0 - gone2wx, 0.0));
						} else {
							g2wh.box(Mat.of("mote"), s2yo * 0.6, s2yo * 0.5, s2yo * 0.6, J.look(Kit.hue(R2wn, 0.3 + (J.rnd(i2yj) * 0.5)), Kit.snap(1.0 - gone2wx, 8.0), 0.7));
						}
						g2wh.d--;
					}
				}
			}
			if (((k2wk > 1.0 && t2wi > 1.2) && gone2wx < 1.0)) {
				{
					double i2yp = 0.0;
					for (; i2yp < (Kit.xn((k2wk == 3.0 ? 90.0 : 46.0))); i2yp++) {
						double v2yq = (t2wi * 2.3 + J.rnd(i2yp)) % 1.0;
						double a2yr = J.rnd(i2yp + 7.0) * Kit.TAU + (t2wi * 0.5);
						double d2ys = RL2x6 * (0.85 + (J.rnd(i2yp + 9.0) * 0.45));
						g2wh.push().t(X2ws + (Math.cos(a2yr) * d2ys), H2wq * (1.0 - v2yq), Z2wt + (Math.sin(a2yr) * d2ys)).ry(-a2yr).rx(0.25);
						g2wh.box(Mat.of("mote"), 0.05, 0.5, 0.05, J.look(Kit.hue(Kit.pal("water"), 0.25 + (J.rnd(i2yp) * 0.3)), 0.7, 0.8));
						g2wh.d--;
					}
				}
			}
			if (J.same(((String) (o2wl.get("storm"))), "dragon")) {
				double wk2yt = Kit.seg(t2wi, 1.3, 2.3);
				double dive2yu = ((J.same(((String) (o2wl.get("end"))), "strike") || J.eq(o2wl.get("end"), "burst")) ? J.in2(Kit.seg(t2wi, TF - 0.35, TF)) : 0.0);
				double len2yv = (12.0 + (k2wk * 4.4)) * S2wp;
				double gone12yw = (J.io(Kit.seg(t2wi, 1.3, 3.0)) * len2yv) * 1.12 + ((Math.max(0.0, t2wi - 2.9) * 4.0) * S2wp);
				Fn at2z6 = (Fn) a543 -> {
				double s2yx = J.dbl(a543, 0);
				double w2yy = gone12yw - s2yx;
				double ln2yz = Math.max(0.0, w2yy);
				double turn2z0 = ln2yz / ((1.9 + (k2wk * 0.4)) * S2wp);
				double yy2z1 = Math.min(H2wq * 0.86, ln2yz * (0.2 + (k2wk * 0.015)));
				double R12z2 = wide(yy2z1, H2wq, WD2wr * 0.6) + (1.05 * S2wp);
				double hov2z3 = Math.sin(turn2z0 * 1.5) * 0.3;
				Arr p2z4 = Arr.of(X2ws + (Math.cos(turn2z0) * R12z2), 0.3 + yy2z1 + hov2z3, Z2wt + (Math.sin(turn2z0) * R12z2));
				if (dive2yu > 0.0) {
					double q2z5 = Kit.c01(dive2yu * 1.7 - ((s2yx / len2yv) * 0.7));
					return Arr.of(Kit.lerp(p2z4.n(0.0), X2ws, q2z5), Kit.lerp(p2z4.n(1.0), 0.3 + (s2yx * 0.28), q2z5), Kit.lerp(p2z4.n(2.0), Z2wt, q2z5));
				}
				return p2z4;
			};
				double seg02z7 = Math.floor(34.0 + (k2wk * 8.0) + .5);
				double st2z8 = len2yv / seg02z7;
				double sc2z9 = (0.68 + (k2wk * 0.16)) * S2wp;
				double c2za = (wk2yt * (1.0 - gone2wx)) * (dt2wv > 0.0 ? 1.0 - Kit.seg(dt2wv, 0.0, 0.25) : 1.0);
				if (c2za > 0.05) {
					Kit.spine(g2wh, at2z6, seg02z7, st2z8, (Fn) a552 -> {
				double i2zb = J.dbl(a552, 0);
				double u2zc = J.dbl(a552, 1);
				double w2zd = sc2z9 * (i2zb == 0.0 ? 1.05 : Math.sin((Math.min(1.0, 0.3 + (u2zc * 1.1)) * Kit.PI) * 0.62 + 0.5) * (1.0 - (u2zc * 0.72)) + 0.12);
				Object on2ze = (J.t(lit2x3[0]) ? (Object) (J.rnd(i2zb + fl2wu) < 0.4) : (Object) (lit2x3[0]));
				g2wh.b(Mat.of("puff"), 0.0, 0.0, 0.0, w2zd, w2zd * 0.85, st2z8 * 1.25, J.look((J.t(on2ze) ? Kit.hue(R2wn, 0.1) : (own2ww ? (J.t(i2zb % 2.0) ? Arr.of(0.5, 0.62, 0.75) : Arr.of(0.62, 0.75, 0.86)) : Kit.hue(R2wn, 0.5))), c2za, 0.6));
				Kit.cell(g2wh, 0.0, (-w2zd) * 0.42, 0.0, w2zd * 0.62, w2zd * 0.2, st2z8 * 0.8, Kit.hue(R2wn, (J.t(i2zb % 2.0) ? 0.22 : 0.05)), c2za, 1.0);
				Kit.cell(g2wh, 0.0, w2zd * 0.55, -0.05, w2zd * 0.16, w2zd * 0.5, st2z8 * 0.8, Kit.hue(W2wo, 0.1 + ((i2zb % 2.0) * 0.2)), c2za, Double.NaN);
				if ((i2zb > 0.0 && i2zb % 3.0 == 0.0)) {
					Arr q544 = Arr.of(-1.0, 1.0);
					for (int i545 = 0; i545 < q544.size(); i545++) {
						double s2zf = q544.n(i545);
						g2wh.push().t((s2zf * w2zd) * 0.5, w2zd * 0.1, 0.0).rz(s2zf * (0.5 + (Math.sin(t2wi * 9.0 + i2zb) * 0.2)));
						Kit.cell(g2wh, (s2zf * w2zd) * 0.28, 0.0, -0.1, w2zd * 0.55, 0.06, w2zd * 0.3, Kit.hue(W2wo, 0.35), c2za * 0.8, Double.NaN);
						g2wh.d--;
					}
				}
				if ((i2zb == 6.0 || i2zb == 15.0)) {
					Arr q546 = Arr.of(-1.0, 1.0);
					for (int i547 = 0; i547 < q546.size(); i547++) {
						double s2zg = q546.n(i547);
						g2wh.push().t((s2zg * w2zd) * 0.55, (-w2zd) * 0.3, 0.0).rx(0.6 + (Math.sin(t2wi * 6.0 + i2zb) * 0.4)).rz(s2zg * 0.3);
						Kit.cell(g2wh, 0.0, (-w2zd) * 0.4, 0.0, w2zd * 0.26, w2zd * 0.8, w2zd * 0.26, Kit.hue(W2wo, 0.4), c2za, Double.NaN);
						Arr q548 = Arr.of(-1.0, 0.0, 1.0);
						for (int i549 = 0; i549 < q548.size(); i549++) {
							double q2zh = q548.n(i549);
							Kit.cell(g2wh, (q2zh * w2zd) * 0.16, (-w2zd) * 0.85, w2zd * 0.12, 0.07 * S2wp, 0.1 * S2wp, 0.3 * S2wp, Kit.hue(R2wn, 0.05), c2za, 1.0);
						}
						g2wh.d--;
					}
				}
				if (i2zb == 0.0) {
					double m2zi = w2zd;
					Kit.cell(g2wh, 0.0, 0.05 * m2zi, m2zi * 0.62, m2zi * 0.72, m2zi * 0.42, m2zi * 0.75, (own2ww ? Arr.of(0.72, 0.84, 0.93) : Kit.hue(R2wn, 0.3)), c2za, 0.7);
					double jaw2zj = 0.25 + (0.2 * Math.sin(t2wi * 4.0)) + (dive2yu * 0.4);
					g2wh.push().t(0.0, (-0.18) * m2zi, m2zi * 0.3).rx(jaw2zj);
					Kit.cell(g2wh, 0.0, (-0.06) * m2zi, m2zi * 0.32, m2zi * 0.58, m2zi * 0.14, m2zi * 0.68, (own2ww ? Arr.of(0.55, 0.67, 0.8) : Kit.hue(R2wn, 0.5)), c2za, 0.7);
					g2wh.d--;
					Arr q550 = Arr.of(-1.0, 1.0);
					for (int i551 = 0; i551 < q550.size(); i551++) {
						double s2zk = q550.n(i551);
						Kit.cell(g2wh, (s2zk * m2zi) * 0.36, m2zi * 0.24, m2zi * 0.62, m2zi * 0.16, m2zi * 0.16, m2zi * 0.2, Arr.of(1.0, 1.0, 1.0), c2za, 1.0);
						{
							double j2zl = 0.0;
							for (; j2zl < 3.0; j2zl++) {
								Kit.cell(g2wh, (s2zk * (0.12 + (j2zl * 0.1))) * m2zi, (-0.16) * m2zi, m2zi * (0.95 - (j2zl * 0.16)), 0.07 * m2zi, 0.16 * m2zi, 0.07 * m2zi, Arr.of(1.0, 1.0, 1.0), c2za, 1.0);
							}
						}
						Arr A2zm = Arr.of((s2zk * m2zi) * 0.26, m2zi * 0.42, m2zi * 0.05);
						{
							double j2zn = 0.0;
							for (; j2zn < 4.0; j2zn++) {
								Arr e2zo = Arr.of(A2zm.n(0.0) + ((s2zk * m2zi) * (0.12 + (j2zn * 0.05))), A2zm.n(1.0) + (m2zi * 0.26), A2zm.n(2.0) - (m2zi * 0.24));
								Kit.glowRod(g2wh, A2zm, e2zo, (0.13 * m2zi) * (1.0 - (j2zn * 0.18)), R2wn, 0.05 + (j2zn * 0.08), c2za);
								if ((j2zn == 1.0 || j2zn == 2.0)) {
									Kit.glowRod(g2wh, e2zo, Arr.of(e2zo.n(0.0) + ((s2zk * m2zi) * 0.3), e2zo.n(1.0) + (m2zi * 0.12), e2zo.n(2.0) + (m2zi * 0.12)), 0.08 * m2zi, R2wn, 0.15, c2za);
								}
								A2zm = e2zo;
							}
						}
						Arr B2zp = Arr.of((s2zk * m2zi) * 0.3, 0.0, m2zi * 0.9);
						{
							double j2zq = 0.0;
							for (; j2zq < 7.0; j2zq++) {
								Arr e2zr = Arr.of(B2zp.n(0.0) + ((s2zk * m2zi) * (0.2 - (j2zq * 0.012))), B2zp.n(1.0) + ((Math.sin(t2wi * 5.0 - (j2zq * 0.9)) * 0.13) * m2zi), B2zp.n(2.0) - (m2zi * (0.06 + (j2zq * 0.07))));
								Kit.glowRod(g2wh, B2zp, e2zr, 0.07 * m2zi, W2wo, 0.05 + (j2zq * 0.1), c2za);
								B2zp = e2zr;
							}
						}
					}
					{
						double j2zs = 0.0;
						for (; j2zs < 9.0; j2zs++) {
							double b2zt = (j2zs / 8.0 - 0.5) * 2.6;
							g2wh.push().rz(b2zt).t(0.0, m2zi * 0.5, (-m2zi) * 0.1).rx(-0.9);
							Kit.cell(g2wh, 0.0, m2zi * 0.22, 0.0, m2zi * 0.16, m2zi * (0.55 + (0.15 * Math.sin(t2wi * 8.0 + j2zs))), 0.07, Kit.hue((J.t(j2zs % 2.0) ? R2wn : W2wo), 0.15 + ((j2zs % 3.0) * 0.15)), c2za, Double.NaN);
							g2wh.d--;
						}
					}
				}
				return null;
			});
				}
				if ((wk2yt > 0.3 && c2za > 0.0)) {
					Arr p2zu = ((Arr) (J.call(at2z6, (Object) (0.0))));
				}
			}
			Arr q553 = STR2x0;
			for (int i554 = 0; i554 < q553.size(); i554++) {
				Arr q555 = (Arr) (q553.at(i554));
				double s2zv = q555.n(0);
				double i2zw = q555.n(1);
				double q2zx = t2wi - s2zv;
				if ((q2zx < 0.0 || q2zx > 0.5)) {
					continue;
				}
				double a2zy = i2zw * 2.4 + 1.0;
				double d2zz = (2.2 + (J.rnd(i2zw) * (1.0 + (k2wk * 0.9)))) * S2wp;
				double x300 = X2ws + (Math.cos(a2zy) * d2zz);
				double z301 = Z2wt + (Math.sin(a2zy) * d2zz);
				if (q2zx < 0.2) {
					Kit.bolt(g2wh, Arr.of(X2ws + ((Math.cos(a2zy) * d2zz) * 0.6), H2wq, Z2wt + ((Math.sin(a2zy) * d2zz) * 0.6)), Arr.of(x300, 0.05, z301), i2zw * 31.0 + (Math.floor(q2zx * 26.0) * 7.0), 0.32, 0.09 + (k2wk * 0.012), R2wn, (q2zx < 0.1 ? 1.0 : 0.5), (k2wk > 0.0 ? 0.3 : 0.0));
					if (q2zx < 0.1) {
					}
				}
				Kit.burst(g2wh, x300, 0.2, z301, q2zx, 0.4, 6.0 + (k2wk * 2.0), 0.9, 0.15, R2wn, i2zw * 7.0, 0.5);
				{
					double j302 = 0.0;
					for (; j302 < 5.0; j302++) {
						Kit.cell(g2wh, x300 + Kit.rr(i2zw + j302, -0.4, 0.4), 0.035, z301 + Kit.rr(i2zw + j302 + 3.0, -0.4, 0.4), 0.18, 0.03, 0.18, Kit.hue(R2wn, 0.1 + q2zx), 1.0 - (q2zx * 2.0), Double.NaN);
					}
				}
			}
			if (dt2wv > 0.0) {
				double sh303 = 1.0 - Kit.seg(dt2wv, 0.0, 0.9);
				if ((J.same(((String) (o2wl.get("end"))), "strike") || (J.same(((String) (o2wl.get("end"))), "burst") && k2wk == 3.0))) {
					if (dt2wv < 0.42) {
						double q304 = Math.floor(dt2wv * 24.0);
						{
							double i305 = 0.0;
							for (; i305 < 2.0 + k2wk; i305++) {
								Kit.bolt(g2wh, Arr.of(X2ws + Kit.rr(i305, -0.8, 0.8), H2wq + 0.3, Z2wt + Kit.rr(i305 + 3.0, -0.8, 0.8)), Arr.of(X2ws + Kit.rr(i305 + q304, -0.3, 0.3), 0.05, Z2wt), 700.0 + (i305 * 31.0) + (q304 * 7.0), 0.25 + (i305 * 0.12), (J.t(i305) ? 0.12 : 0.26 + (k2wk * 0.07)) * S2wp, R2wn, (dt2wv < 0.2 ? 1.0 : 0.6) * (J.t(i305) ? 0.8 : 1.0), 0.35);
							}
						}
						Kit.lightshaft(g2wh, X2ws, Z2wt, 0.0, H2wq, (0.3 + (k2wk * 0.13)) * S2wp, t2wi, R2wn, Kit.sm(dt2wv, 0.0, 0.04, 0.2, 0.42));
					}
				}
				if (J.same(((String) (o2wl.get("end"))), "burst")) {
					{
						double j306 = 0.0;
						for (; j306 < 4.0 + k2wk; j306++) {
							double u307 = Kit.c01((dt2wv - (j306 * 0.05)) / 0.8);
							if ((u307 > 0.0 && u307 < 1.0)) {
								g2wh.push().t(X2ws, 0.4 + ((j306 * H2wq) * 0.15), Z2wt).rx(Math.sin(j306) * 0.15);
								Kit.hoop(g2wh, (0.8 + (J.out(u307) * (3.0 + (k2wk * 1.3)))) * S2wp, 0.22, (own2ww ? W2wo : R2wn), u307 * 0.7, 0.9 * (1.0 - u307), J.obj("h", (Object) (0.16), "spin", (Object) (t2wi * 4.0), "gap", (Object) (4.0)));
								g2wh.d--;
							}
						}
					}
				}
				if (J.same(((String) (o2wl.get("end"))), "eye")) {
					double c308 = Kit.sm(dt2wv, 0.1, 0.5, 1.3, 2.0);
					Arr Y309 = Kit.pal("gold");
					Kit.lightshaft(g2wh, X2ws, Z2wt, 0.0, H2wq + 3.0, (0.7 + (k2wk * 0.4)) * S2wp, t2wi * 0.3, Y309, c308 * 0.7);
					{
						double i30a = 0.0;
						for (; i30a < Kit.nn(24.0 + (k2wk * 14.0)); i30a++) {
							double v30b = (dt2wv * 0.35 + J.rnd(i30a)) % 1.0;
							double a30c = J.rnd(i30a + 2.0) * Kit.TAU;
							double d30d = (((1.0 + (k2wk * 0.5)) * Math.sqrt(J.rnd(i30a + 5.0))) * S2wp) * 1.5;
							Kit.mote(g2wh, X2ws + (Math.cos(a30c) * d30d), H2wq * (1.0 - v30b), Z2wt + (Math.sin(a30c) * d30d), 0.13, Kit.hue(Y309, J.rnd(i30a) * 0.3), c308, (Mat) null);
						}
					}
					if (c308 > 0.1) {
					}
				}
				if (dt2wv < 0.95) {
					Arr q556 = Arr.of(0.0, 0.13, 0.26).slice(0.0, 1.0 + ((k2wk > 0.0) ? 1.0 : 0.0) + ((k2wk > 2.0) ? 1.0 : 0.0));
					for (int i557 = 0; i557 < q556.size(); i557++) {
						double q30e = q556.n(i557);
						if (dt2wv > q30e) {
							g2wh.push().t(X2ws, 0.07, Z2wt);
							Kit.hoop(g2wh, (J.out((dt2wv - q30e) / 0.95) * (3.0 + (k2wk * 1.5))) * J.SZ, 0.2, R2wn, dt2wv * 0.9, sh303, J.obj("step", (Object) (0.32)));
							g2wh.d--;
						}
					}
				}
				Kit.burst(g2wh, X2ws, 0.6, Z2wt, dt2wv, 0.7, 26.0 + (k2wk * 14.0), 2.2 + (k2wk * 0.9), 0.27, R2wn, 90.0, 0.9);
				if (dt2wv < 0.25) {
				}
				if (dt2wv < 0.8) {
					{
						double i30f = 0.0;
						for (; i30f < 12.0 + (k2wk * 6.0); i30f++) {
							double a30g = i30f * 2.4;
							Arr p30h = Kit.spot(0.4, a30g, 0.05);
							{
								double j30i = 0.0;
								for (; j30i < 5.0; j30i++) {
									if (dt2wv < j30i * 0.03) {
										break;
									}
									Arr e30j = Arr.of(p30h.n(0.0) + ((Math.cos(a30g + ((J.rnd(i30f * 7.0 + j30i) - 0.5) * 1.5)) * 0.6) * S2wp), 0.05, p30h.n(2.0) + ((Math.sin(a30g + ((J.rnd(i30f * 7.0 + j30i) - 0.5) * 1.5)) * 0.6) * S2wp));
									Kit.glowRod(g2wh, Arr.of(X2ws + p30h.n(0.0), 0.05, Z2wt + p30h.n(2.0)), Arr.of(X2ws + e30j.n(0.0), 0.05, Z2wt + e30j.n(2.0)), 0.08, R2wn, 0.1 + dt2wv, 1.0 - (dt2wv / 0.8));
									p30h = e30j;
								}
							}
						}
					}
				}
				{
					double i30k = 0.0;
					for (; i30k < Kit.nn(10.0 + (k2wk * 12.0)); i30k++) {
						double a30l = J.rnd(i30k) * Kit.TAU;
						double v30m = Kit.rr(i30k + 1.0, 1.5, 4.0 + k2wk);
						Kit.chunk(g2wh, (J.t(i30k % 3.0) ? Mat.of("mote") : Mat.of("stone")), 0.2, 0.16, 0.2, X2ws + (Math.cos(a30l) * 1.4), Kit.rr(i30k + 2.0, 0.5, H2wq * 0.5), Z2wt + (Math.sin(a30l) * 1.4), Math.cos(a30l) * v30m, Kit.rr(i30k + 3.0, 0.0, 4.0), Math.sin(a30l) * v30m, dt2wv, 500.0 + i30k, 1.0, (J.t(i30k % 3.0) ? J.obj("k", Kit.hue(R2wn, J.rnd(i30k) * 0.5), "g", (Object) (0.9)) : J.EMPTY));
					}
				}
			}
			double u130n = J.back(Kit.seg(t2wi, 0.05, 0.4));
			double stir30o = Kit.sm(t2wi, 0.5, 0.9, 4.0, TF - 0.1);
			double dn30p = J.in2(Kit.seg(t2wi, TF - 0.13, TF));
			double rc30q = J.io(Kit.seg(t2wi, 5.5, 6.0));
			return null;
		}));
	}
}
