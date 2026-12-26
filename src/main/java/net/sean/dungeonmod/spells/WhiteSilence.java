package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class WhiteSilence {
	static final double CZ = 7.4;
	static final double TS = 2.1;
	static final double TB = 4.05;
	static final Arr RAD = Arr.of(2.8, 3.9, 5.2, 7.2);
	static final Obj ARM = J.obj("fern", (Fn) a303 -> {
		double r1tq = J.dbl(a303, 0);
		Arr o1tr = new Arr();
		{
			double j1ts = 0.0;
			for (; j1ts < r1tq / 0.3; j1ts++) {
				o1tr.push(Arr.of(j1ts * 0.3, 0.0, 0.3, 0.12));
				if (j1ts > 1.0) {
					Arr q301 = Arr.of(-1.0, 1.0);
					for (int i302 = 0; i302 < q301.size(); i302++) {
						double s1tt = q301.n(i302);
						double L1tu = (((1.0 - ((j1ts * 0.3) / r1tq)) * r1tq) * 0.34) * (J.t(j1ts % 2.0) ? 1.0 : 0.55);
						{
							double q1tv = 0.0;
							for (; q1tv < L1tu / 0.24; q1tv++) {
								o1tr.push(Arr.of(j1ts * 0.3 + (q1tv * 0.15), (s1tt * (q1tv + 1.0)) * 0.22, 0.2, 0.1));
							}
						}
					}
				}
			}
		}
		return o1tr;
	}, "plate", (Fn) a308 -> {
		double r1tw = J.dbl(a308, 0);
		Arr o1tx = new Arr();
		{
			double j1ty = 0.0;
			for (; j1ty < r1tw / 0.3; j1ty++) {
				o1tx.push(Arr.of(j1ty * 0.3, 0.0, 0.3, 0.12));
			}
		}
		Arr q304 = Arr.of(0.28, 0.55, 0.82);
		for (int i305 = 0; i305 < q304.size(); i305++) {
			double e1tz = q304.n(i305);
			Arr q306 = Arr.of(-1.0, 1.0);
			for (int i307 = 0; i307 < q306.size(); i307++) {
				double s1u0 = q306.n(i307);
				{
					double q1u1 = 0.0;
					for (; q1u1 < ((r1tw * e1tz) * 0.5) / 0.22; q1u1++) {
						double y1u2 = q1u1 * 0.22;
						o1tx.push(Arr.of(r1tw * e1tz - (y1u2 * 0.577), s1u0 * (y1u2 + 0.1), 0.1, 0.24));
						if ((e1tz == 0.82 && J.t(q1u1 % 2.0))) {
							o1tx.push(Arr.of(r1tw * e1tz - (y1u2 * 0.577) - 0.3, s1u0 * (y1u2 + 0.1), 0.24, 0.1));
						}
					}
				}
			}
		}
		return o1tx;
	}, "star", (Fn) a313 -> {
		double r1u3 = J.dbl(a313, 0);
		Arr o1u4 = new Arr();
		{
			double j1u5 = 0.0;
			for (; j1u5 < r1u3 / 0.28; j1u5++) {
				double u1u6 = (j1u5 * 0.28) / r1u3;
				double w1u7 = (Math.sin(u1u6 * Kit.PI) * r1u3) * 0.13;
				Arr q309 = Arr.of(-1.0, 1.0);
				for (int i310 = 0; i310 < q309.size(); i310++) {
					double s1u8 = q309.n(i310);
					o1u4.push(Arr.of(j1u5 * 0.28, s1u8 * w1u7, 0.28, 0.1));
				}
				if (j1u5 % 3.0 == 0.0) {
					o1u4.push(Arr.of(j1u5 * 0.28, 0.0, 0.1, w1u7 * 2.0 + 0.1));
				}
			}
		}
		Arr q311 = Arr.of(-1.0, 1.0);
		for (int i312 = 0; i312 < q311.size(); i312++) {
			double s1u9 = q311.n(i312);
			{
				double q1ua = 0.0;
				for (; q1ua < 6.0; q1ua++) {
					o1u4.push(Arr.of(r1u3 * 0.72 + (q1ua * 0.2), s1u9 * (0.3 + (q1ua * 0.2)), 0.2, 0.1));
				}
			}
		}
		return o1u4;
	});
	static final Obj memo = new Obj();

	private WhiteSilence() {
	}

	static Arr arm(String f1ub, double r1uc) {
		String key1ud = (f1ub + J.str(Math.floor(r1uc * 10.0 + .5)));
		return (((((Arr) (J.idx(memo, key1ud)))) != null) ? ((Arr) (J.idx(memo, key1ud))) : ((Arr) (J.set(memo, key1ud, ((Arr) (J.call(J.idx(ARM, f1ub), (Object) r1uc)))))));
	}

	static Arr ice(Arr f1ue, double i1uf) {
		return J.from(J.obj("length", (Object) (16.0)), (Fn) a314 -> {
			Object _1ug = J.arg(a314, 0);
			double j1uh = J.dbl(a314, 1);
			double y1ui = (j1uh / 16.0) * 2.0;
			double a1uj = j1uh * 2.4 + i1uf;
			double s1uk = Kit.rr(j1uh + (i1uf * 20.0), 0.34, 0.66);
			return Arr.of(Math.cos(a1uj) * 0.34, y1ui * 0.98 + 0.12, Math.sin(a1uj) * 0.34, s1uk, s1uk * 1.15, s1uk, J.rnd(j1uh) * 1.5);
		});
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "white-silence", "school", "water", "ult", (Object) true, "slot", "Q, ultimate", "dur", (Object) (6.8), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "flake", "label", "Snowflake", "list", Arr.all(Arr.all("fern", "Fern"), Arr.all("plate", "Plate"), Arr.all("star", "Star"))), J.obj("id", "sky", "label", "Sky (Legendary has both)", "list", Arr.all(Arr.all("aurora", "Aurora"), Arr.all("halo", "Ice halo"))), J.obj("id", "end", "label", "Finish", "list", Arr.all(Arr.all("shatter", "Shatter"), Arr.all("bells", "Three notes"), Arr.all("melt", "Melt upward")))), "cast", (Fn) a338 -> {
			Cuboids g1ul = ((Cuboids) (J.arg(a338, 0)));
			double t1um = J.dbl(a338, 1);
			Obj env1un = ((Obj) (J.arg(a338, 2)));
			double k1uo = J.dbl(a338, 3);
			Obj o1up = ((Obj) (J.arg(a338, 4)));
			Arr F1uq = ((Arr) (J.arg(a338, 5)));
			Fn[] hoop01ur = {null};
			Arr R1us = Kit.pal("frost");
			Arr A1ut = Kit.pal("aurora");
			double S1uu = Math.sqrt(J.SZ);
			double r1uv = Math.min(10.0, RAD.n(k1uo) * J.SZ);
			double dt1uw = t1um - TB;
			boolean own1ux = !(J.t(J.COLOR));
			double still1uy = Math.min(t1um, TS) + (Math.max(0.0, dt1uw) * 0.7);
			double sky1uz = Kit.sm(t1um, 0.5, 1.6, 4.7, 6.0);
			double X1v0 = Kit.AIM.n(0.0);
			double Z1v1 = Kit.AIM.n(1.0);
			hoop01ur[0] = (Fn) a315 -> {
				double q1v2 = J.dbl(a315, 0);
				double c1v3 = J.dbl(a315, 1);
				g1ul.push().t(X1v0, 0.05, Z1v1);
				Kit.hoop(g1ul, q1v2, 0.1, R1us, 0.15, c1v3, J.obj("q", (Object) (Kit.seg(t1um, 1.2, TS))));
				g1ul.d--;
				return null;
			};
			if (((J.same(((String) (o1up.get("sky"))), "aurora") || k1uo == 3.0) && k1uo > 0.0)) {
				double L1v4 = Arr.of(0.0, 1.0, 3.0, 4.0).n(k1uo);
				double M1v5 = Math.min(1.0, J.EXTRA);
				{
					double b1v6 = 0.0;
					for (; b1v6 < L1v4; b1v6++) {
						double w1v7 = 12.0 + (k1uo * 2.0);
						double n1v8 = 56.0 + (k1uo * 8.0);
						double z01v9 = Z1v1 - 7.0 - (b1v6 * 1.7);
						double y01va = 4.3 + (b1v6 * 0.95);
						{
							double i1vb = 0.0;
							for (; i1vb < n1v8; i1vb++) {
								double u1vc = i1vb / n1v8;
								double on1vd = Kit.c01(sky1uz * 1.8 - (Math.abs(u1vc - 0.5) * 1.6) - (b1v6 * 0.1));
								if (on1vd <= 0.0) {
									continue;
								}
								double x1ve = ((u1vc - 0.5) * w1v7) * 2.0;
								double wv1vf = Math.sin(x1ve * 0.45 + (still1uy * 0.9) + (b1v6 * 2.0)) + (0.5 * Math.sin(x1ve * 1.1 - (still1uy * 0.7) + b1v6));
								double z1vg = z01v9 + (wv1vf * 1.1);
								double y1vh = y01va + (Math.sin(x1ve * 0.3 + b1v6) * 0.7);
								double h1vi = ((1.6 + (k1uo * 0.45)) * (0.6 + (0.4 * Math.pow(Math.sin(x1ve * 1.7 + (still1uy * 2.2) + (b1v6 * 3.0)), 2.0)))) * on1vd;
								double m1vj = 6.0;
								{
									double j1vk = 0.0;
									for (; j1vk < m1vj; j1vk++) {
										double v1vl = j1vk / m1vj;
										g1ul.b(Mat.of("mote"), x1ve, y1vh + ((v1vl + (0.5 / m1vj)) * h1vi), z1vg, ((w1v7 * 2.0) / n1v8) * 0.92, h1vi / m1vj, 0.08, J.look((j1vk == 0.0 ? ((Arr) (A1ut.at(0.0))) : Kit.hue(A1ut, 0.12 + (v1vl * 0.85) + (0.1 * Math.sin(x1ve + still1uy)))), Kit.snap(((j1vk == 0.0 ? 0.9 : 0.62 * (1.0 - v1vl) + 0.1) * on1vd) * M1v5, 8.0), 1.0));
									}
								}
							}
						}
					}
				}
			}
			if ((J.same(((String) (o1up.get("sky"))), "halo") || k1uo == 3.0)) {
				double c1vm = sky1uz * (k1uo > 0.0 ? 1.0 : 0.6);
				double h1vn = (2.2 + (k1uo * 0.65)) * S1uu;
				g1ul.push().t(0.0, 2.0 + h1vn, Z1v1 - 6.0).rx(Kit.PI / 2.0);
				Kit.hoop(g1ul, h1vn, 0.2, A1ut, 0.05, c1vm, J.obj("q", (Object) (J.io(Kit.seg(t1um, 0.5, 1.8))), "h", (Object) (0.1), "step", (Object) (0.22)));
				Kit.hoop(g1ul, h1vn * 1.12, 0.14, A1ut, 0.3, c1vm * 0.8, J.obj("q", (Object) (J.io(Kit.seg(t1um, 0.7, 2.0))), "h", (Object) (0.08), "step", (Object) (0.22)));
				if (k1uo > 1.0) {
					Kit.hoop(g1ul, h1vn * 1.7, 0.12, A1ut, 0.55, Kit.xc(c1vm * 0.55), J.obj("q", (Object) (J.io(Kit.seg(t1um, 0.9, 2.2))), "h", (Object) (0.08), "step", (Object) (0.3), "gap", (Object) (5.0)));
					Kit.hoop(g1ul, h1vn * 0.5, 0.1, R1us, 0.1, Kit.xc(c1vm), J.obj("h", (Object) (0.08), "spin", (Object) (still1uy * 0.3), "gap", (Object) (3.0)));
				}
				g1ul.d--;
				Arr q316 = Arr.of(-1.0, 1.0);
				for (int i317 = 0; i317 < q316.size(); i317++) {
					double s1vo = q316.n(i317);
					double q1vp = Kit.seg(t1um, 1.2, 1.8) * c1vm;
					Arr q318 = Arr.all(Arr.of(0.9, 0.22), Arr.of(0.22, 1.5), Arr.of(0.45, 0.45));
					for (int i319 = 0; i319 < q318.size(); i319++) {
						Arr q320 = (Arr) (q318.at(i319));
						double a1vq = q320.n(0);
						double b1vr = q320.n(1);
						g1ul.b(Mat.of("mote"), s1vo * h1vn, 2.0 + h1vn, Z1v1 - 5.9, a1vq * (1.0 + (k1uo * 0.15)), b1vr * (1.0 + (k1uo * 0.15)), 0.1, J.look(((Arr) (R1us.at(0.0))), Kit.snap(q1vp, 8.0), 1.0));
					}
					{
						double j1vs = 0.0;
						for (; j1vs < 7.0; j1vs++) {
							Kit.cell(g1ul, s1vo * (h1vn + 0.5 + (j1vs * 0.3)), 2.0 + h1vn, Z1v1 - 5.9, 0.26, 0.12, 0.08, Kit.hue(A1ut, 0.1 + (j1vs * 0.13)), q1vp * (1.0 - (j1vs / 8.0)), 1.0);
						}
					}
				}
				if (k1uo > 0.0) {
					{
						double j1vt = 0.0;
						for (; j1vt < 14.0; j1vt++) {
							Kit.cell(g1ul, 0.0, 2.0 + h1vn - (((j1vt - 7.0) * h1vn) * 0.16), Z1v1 - 5.95, 0.2 * (1.0 - (Math.abs(j1vt - 7.0) / 9.0)), h1vn * 0.15, 0.08, ((Arr) (R1us.at(0.0))), (c1vm * 0.7) * (1.0 - (Math.abs(j1vt - 7.0) / 8.0)), 1.0);
						}
					}
				}
			}
			Arr list1vu = arm(((String) (o1up.get("flake"))), r1uv);
			double gr1vv = J.out(Kit.seg(t1um, 0.7, TS)) * r1uv;
			Fn flat1w6 = (Fn) a324 -> {
				double y1vw = J.dbl(a324, 0);
				double spin1vx = J.dbl(a324, 1);
				double c1vy = J.dbl(a324, 2);
				double sc1vz = J.dbl(a324, 3);
				double from1w0 = J.dbl(a324, 4);
				{
					double a1w1 = 0.0;
					for (; a1w1 < 6.0; a1w1++) {
						g1ul.push().t(X1v0, y1vw, Z1v1).ry((a1w1 * Kit.PI) / 3.0 + spin1vx).sc(sc1vz);
						Arr q321 = list1vu;
						for (int i322 = 0; i322 < q321.size(); i322++) {
							Arr q323 = (Arr) (q321.at(i322));
							double d1w2 = q323.n(0);
							double s1w3 = q323.n(1);
							double l1w4 = q323.n(2);
							double w1w5 = q323.n(3);
							if (((d1w2 > gr1vv || d1w2 < from1w0) || J.rnd(d1w2 * 3.0 + (s1w3 * 7.0) + a1w1) > c1vy * 1.3)) {
								continue;
							}
							g1ul.b(Mat.of("mote"), s1w3, 0.0, -d1w2 - (l1w4 / 2.0), w1w5, 0.05, l1w4, J.look(Kit.hue(R1us, 0.02 + ((d1w2 / r1uv) * 0.5) + (gr1vv - d1w2 < 0.5 ? -0.3 : 0.0)), Kit.snap(c1vy, 8.0), 1.0));
						}
						g1ul.d--;
					}
				}
				return null;
			};
			J.call(flat1w6, (Object) (0.05), (Object) (0.0), (Object) (1.0 - Kit.seg(dt1uw, 0.0, 0.7)), (Object) (1.0), (Object) ((dt1uw > 0.0 ? J.out(dt1uw / 0.8) * r1uv : 0.0)));
			if ((k1uo > 0.0 && dt1uw < 0.7)) {
				J.call(hoop01ur[0], (Object) (r1uv * 1.05), (Object) (1.0 - Kit.seg(dt1uw, 0.0, 0.5)));
			}
			if ((k1uo == 3.0 && t1um > 2.4)) {
				{
					double i1w7 = 0.0;
					for (; i1w7 < 3.0; i1w7++) {
						double u1w8 = Kit.seg(t1um, 2.4 + (i1w7 * 0.3), 3.7 + (i1w7 * 0.1));
						double c1w9 = Kit.xc((0.75 * Math.min(1.0, u1w8 * 3.0)) * (1.0 - Kit.seg(dt1uw, 0.05 + (i1w7 * 0.1), 0.45 + (i1w7 * 0.1))));
						if (c1w9 > 0.05) {
							J.call(flat1w6, (Object) (0.1 + (J.io(u1w8) * (1.6 + (i1w7 * 1.7)))), (Object) ((((J.t(i1w7 % 2.0) ? -1.0 : 1.0) * J.io(u1w8)) * 0.5) * (1.0 + (Math.max(0.0, dt1uw) * 2.0))), (Object) c1w9, (Object) ((0.72 - (i1w7 * 0.17)) * (1.0 + (Math.max(0.0, dt1uw) * 0.8))), (Object) (0.0));
						}
					}
				}
			}
			F1uq.forEach((Fn) a327 -> {
				Arr f1wa = ((Arr) (J.arg(a327, 0)));
				double i1wb = J.dbl(a327, 1);
				double T1wc = TB + (J.same(((String) (o1up.get("end"))), "bells") ? 0.3 : 0.03) + (J.hypot(f1wa.n(0.0), f1wa.n(1.0) - Z1v1) * 0.04);
				double q1wd = Kit.seg(t1um, 1.3 + (i1wb * 0.06), 1.95 + (i1wb * 0.06));
				double b1we = t1um - T1wc;
				ice(f1wa, i1wb).forEach((Fn) a326 -> {
					Arr q325 = (Arr) (J.arg(a326, 0));
					double x1wf = q325.n(0);
					double y1wg = q325.n(1);
					double z1wh = q325.n(2);
					double a1wi = q325.n(3);
					double h1wj = q325.n(4);
					double d1wk = q325.n(5);
					double yw1wl = q325.n(6);
					double j1wm = J.dbl(a326, 1);
					if (j1wm / 16.0 > q1wd) {
						return null;
					}
					if (b1we > 0.0) {
						if (J.same(((String) (o1up.get("end"))), "melt")) {
							double u1wn = b1we / 1.3;
							if (u1wn < 1.0) {
								Kit.mote(g1ul, f1wa.n(0.0) + (x1wf * (1.0 + u1wn)), y1wg + ((u1wn * u1wn) * 4.0), f1wa.n(1.0) + (z1wh * (1.0 + u1wn)), (a1wi * 0.4) * (1.0 - u1wn), Kit.hue(R1us, u1wn * 0.5), 1.0 - (u1wn * 0.6), (Mat) null);
							}
						} else {
							Kit.chunk(g1ul, (own1ux ? Mat.of("ice") : Mat.of("mote")), a1wi * 0.55, h1wj * 0.5, d1wk * 0.55, f1wa.n(0.0) + x1wf, y1wg, f1wa.n(1.0) + z1wh, x1wf * 7.0 + Kit.rr(j1wm, -1.5, 1.5), Kit.rr(j1wm + 1.0, 1.5, 4.5), z1wh * 7.0 + Kit.rr(j1wm + 2.0, -1.5, 1.5), b1we, i1wb * 20.0 + j1wm, 0.7, J.obj("g", (Object) (0.4), "k", (own1ux ? null : Kit.hue(R1us, 0.3))));
						}
						return null;
					}
					double s1wo = J.back(Kit.c01((q1wd - (j1wm / 16.0)) * 9.0));
					g1ul.push().t(f1wa.n(0.0) + x1wf, y1wg, f1wa.n(1.0) + z1wh).ry(yw1wl).rz((J.rnd(j1wm) - 0.5) * 0.5).box((own1ux ? Mat.of("ice") : Mat.of("mote")), a1wi * s1wo, h1wj * s1wo, d1wk * s1wo, J.look(((Arr) ((own1ux ? null : Kit.hue(R1us, 0.3)))), 0.55, 0.35));
					g1ul.d--;
					if ((j1wm % 3.0 == 0.0 && k1uo > 0.0)) {
						g1ul.push().t(f1wa.n(0.0) + (x1wf * 1.6), y1wg + 0.2, f1wa.n(1.0) + (z1wh * 1.6)).ry(yw1wl).rz(x1wf * 2.0).box(Mat.of("mote"), 0.1, 0.5 * s1wo, 0.1, J.look(((Arr) (R1us.at(0.0))), 0.9, 1.0));
						g1ul.d--;
					}
					return null;
				});
				return null;
			});
			double m1wp = Kit.nn(30.0 + (k1uo * 34.0));
			{
				double i1wq = 0.0;
				for (; i1wq < m1wp; i1wq++) {
					double a1wr = J.rnd(i1wq) * Kit.TAU;
					double d1ws = Math.sqrt(J.rnd(i1wq + 5.0)) * (r1uv + 1.5);
					double y01wt = J.rnd(i1wq + 8.0) * 6.0;
					double y1wu = ((y01wt - (still1uy * 1.1)) % 6.0 + 6.0) % 6.0 + 0.1;
					double tw1wv = ((t1um > TS && dt1uw < 0.0) ? 0.5 + (0.5 * Math.sin(t1um * 5.0 + (i1wq * 3.0))) : 0.0);
					double push1ww = (dt1uw > 0.0 ? J.out(Kit.c01(dt1uw / 1.2)) * 1.4 : 0.0);
					Kit.mote(g1ul, X1v0 + (Math.cos(a1wr) * (d1ws + push1ww)) + (Math.sin(still1uy * 2.0 + i1wq) * 0.2), y1wu, Z1v1 + (Math.sin(a1wr) * (d1ws + push1ww)), 0.11 + (tw1wv * 0.05), (tw1wv > 0.85 ? Arr.of(1.0, 1.0, 1.0) : Kit.hue(R1us, J.rnd(i1wq) * 0.35)), Kit.sm(t1um, 0.3, 1.0, 5.8, 6.6), (Mat) null);
				}
			}
			if (((t1um > TS && dt1uw < 0.0) && k1uo > 0.0)) {
				{
					double i1wx = 0.0;
					for (; i1wx < Kit.xn(k1uo * 6.0); i1wx++) {
						double a1wy = i1wx * 2.4;
						double d1wz = r1uv * Math.sqrt(J.rnd(i1wx + 3.0));
						double q1x0 = 0.5 + (0.5 * Math.sin(t1um * 4.0 + (i1wx * 5.0)));
						double y1x1 = 0.4 + (J.rnd(i1wx) * 3.0);
						Arr q328 = Arr.all(Arr.of(1.0, 0.1), Arr.of(0.1, 1.0));
						for (int i329 = 0; i329 < q328.size(); i329++) {
							Arr q330 = (Arr) (q328.at(i329));
							double w1x2 = q330.n(0);
							double h1x3 = q330.n(1);
							g1ul.b(Mat.of("mote"), X1v0 + (Math.cos(a1wy) * d1wz), y1x1, Z1v1 + (Math.sin(a1wy) * d1wz), 0.06 + ((w1x2 * 0.5) * Math.pow(q1x0, 4.0)), 0.06 + ((h1x3 * 0.5) * Math.pow(q1x0, 4.0)), 0.05, J.look(Arr.of(1.0, 1.0, 1.0), q1x0, 1.0));
						}
					}
				}
			}
			Arr notes1x4 = (J.same(((String) (o1up.get("end"))), "bells") ? Arr.of(0.0, 0.3, 0.6) : Arr.of(0.0));
			notes1x4.forEach((Fn) a337 -> {
				double q01x5 = J.dbl(a337, 0);
				double i1x6 = J.dbl(a337, 1);
				double u1x7 = (dt1uw - q01x5) / 0.75;
				if ((u1x7 < 0.0 || u1x7 > 1.0)) {
					return null;
				}
				Arr q331 = Arr.all(Arr.of(0.1, 1.0), Arr.of(1.6, 0.92), Arr.of(3.1, 0.75)).slice(0.0, 1.0 + ((k1uo > 0.0) ? 1.0 : 0.0) + ((k1uo > 1.0) ? 1.0 : 0.0));
				for (int i332 = 0; i332 < q331.size(); i332++) {
					Arr q333 = (Arr) (q331.at(i332));
					double y1x8 = q333.n(0);
					double w1x9 = q333.n(1);
					g1ul.push().t(X1v0, y1x8, Z1v1);
					Kit.hoop(g1ul, (J.out(u1x7) * (r1uv + 1.2)) * w1x9, 0.16, R1us, u1x7 * 0.8, 1.0 - u1x7, J.obj("h", (Object) (0.08), "step", (Object) (0.32)));
					g1ul.d--;
				}
				if (u1x7 < 0.2) {
					Arr q334 = Arr.all(Arr.of(2.6 + k1uo, 0.14), Arr.of(0.14, 2.6 + k1uo));
					for (int i335 = 0; i335 < q334.size(); i335++) {
						Arr q336 = (Arr) (q334.at(i335));
						double a1xa = q336.n(0);
						double h1xb = q336.n(1);
						g1ul.b(Mat.of("mote"), X1v0, 1.7, Z1v1, a1xa * S1uu, h1xb * S1uu, 0.12, J.look(Arr.of(1.0, 1.0, 1.0), 1.0, 1.0));
					}
				}
				return null;
			});
			if ((dt1uw > 0.0 && dt1uw < 0.25)) {
			}
			if ((dt1uw > 0.0 && !J.same(((String) (o1up.get("end"))), "melt"))) {
				{
					double i1xc = 0.0;
					for (; i1xc < Kit.nn(24.0 + (k1uo * 26.0)); i1xc++) {
						double a1xd = J.rnd(i1xc) * Kit.TAU;
						double v1xe = Kit.rr(i1xc + 1.0, 1.0, 3.5 + k1uo);
						double y1xf = Kit.rr(i1xc + 2.0, 0.3, 2.0 + k1uo);
						Kit.chunk(g1ul, (J.t(i1xc % 3.0) ? Mat.of("mote") : Mat.of("ice")), 0.16, 0.05, 0.22, X1v0 + (((Math.cos(a1xd) * r1uv) * J.rnd(i1xc + 3.0)) * 0.8), y1xf, Z1v1 + (((Math.sin(a1xd) * r1uv) * J.rnd(i1xc + 3.0)) * 0.8), Math.cos(a1xd) * v1xe, Kit.rr(i1xc + 4.0, 0.0, 3.0), Math.sin(a1xd) * v1xe, dt1uw, 300.0 + i1xc, 0.9, J.obj("g", (Object) (0.8), "k", (J.t(i1xc % 3.0) ? Kit.hue(R1us, J.rnd(i1xc) * 0.4) : ((Arr) (null)))));
					}
				}
			}
			if ((t1um > 0.1 && t1um < 0.8)) {
				{
					double i1xg = 0.0;
					for (; i1xg < 10.0; i1xg++) {
						double u1xh = Kit.seg(t1um, 0.1 + (i1xg * 0.03), 0.5 + (i1xg * 0.03));
						if ((u1xh > 0.0 && u1xh < 1.0)) {
							Kit.puff(g1ul, 0.1 + ((Math.sin(i1xg) * 0.3) * u1xh), 1.75 + (u1xh * 0.3), CZ - 0.5 - (u1xh * 1.8), 0.25 + (u1xh * 0.3), u1xh * 0.5, 0.6, ((Arr) (R1us.at(1.0))));
						}
					}
				}
			}
			double up1xi = J.back(Kit.seg(t1um, 0.3, 0.8));
			double hold1xj = J.io(Kit.seg(t1um, 1.3, TS));
			double tap1xk = J.in2(Kit.seg(t1um, TB - 0.12, TB));
			double rc1xl = J.io(Kit.seg(t1um, 5.1, 5.6));
			return null;
		}));
	}
}
