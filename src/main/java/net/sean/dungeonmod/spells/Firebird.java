package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Firebird {
	static final double CZ = 7.4;
	static final double TH = 1.05;
	static final double TF = 3.85;
	static final Arr SC = Arr.of(0.5, 0.68, 0.9, 1.2);
	static final Obj LOOK = J.obj("phoenix", J.obj("tail", (Object) (1.0), "curl", (Object) (0.1), "neck", (Object) (1.0), "wing", (Object) (1.0), "crest", (Object) (3.0)), "crane", J.obj("tail", (Object) (0.4), "curl", (Object) (0.0), "neck", (Object) (1.9), "wing", (Object) (1.2), "crest", (Object) (1.0)), "rooster", J.obj("tail", (Object) (1.2), "curl", (Object) (1.0), "neck", (Object) (0.8), "wing", (Object) (0.8), "crest", (Object) (5.0)));

	private Firebird() {
	}

	static void bird(Cuboids g1hf, double k1hg, double s1hh, double t1hi, double flap1hj, double lag1hk, double open1hl, Arr R1hm, String look1hn, double c1ho) {
		Obj L1hp = ((Obj) (J.idx(LOOK, look1hn)));
		Arr P1hq = Kit.pal("bluefire");
		Arr G1hr = Kit.pal("gold");
		Fn B1i0 = (Fn) a238 -> {
			double x1hs = J.dbl(a238, 0);
			double y1ht = J.dbl(a238, 1);
			double z1hu = J.dbl(a238, 2);
			double a1hv = J.dbl(a238, 3);
			double h1hw = J.dbl(a238, 4);
			double d1hx = J.dbl(a238, 5);
			double u1hy = J.dbl(a238, 6);
			double r237 = J.dbl(a238, 7);
			double q1hz = Double.isNaN(r237) ? 1.0 : r237;
			return g1hf.b(Mat.of("mote"), x1hs * s1hh, y1ht * s1hh, z1hu * s1hh, a1hv * s1hh, h1hw * s1hh, d1hx * s1hh, J.look(Kit.hue(R1hm, u1hy + (Math.sin(t1hi * 5.0 + (x1hs * 3.0) + (z1hu * 4.0)) * 0.05)), Kit.snap(c1ho * q1hz, 8.0), 1.0));
		};
		J.call(B1i0, (Object) (0.0), (Object) (0.0), (Object) (0.0), (Object) (0.9), (Object) (0.8), (Object) (1.2), (Object) (0.12));
		J.call(B1i0, (Object) (0.0), (Object) (-0.18), (Object) (0.25), (Object) (0.7), (Object) (0.6), (Object) (0.9), (Object) (0.02));
		J.call(B1i0, (Object) (0.0), (Object) (0.02), (Object) (-0.85), (Object) (0.66), (Object) (0.55), (Object) (0.8), (Object) (0.3));
		J.call(B1i0, (Object) (0.0), (Object) (0.05), (Object) (-1.35), (Object) (0.42), (Object) (0.36), (Object) (0.5), (Object) (0.45));
		{
			double i1i1 = 0.0;
			for (; i1i1 < 7.0; i1i1++) {
				J.call(B1i0, (Object) ((i1i1 % 3.0 - 1.0) * 0.24), (Object) (0.42), (Object) (0.4 - (i1i1 * 0.22)), (Object) (0.2), (Object) (0.12), (Object) (0.24), (Object) (0.3 + ((i1i1 % 2.0) * 0.2)));
			}
		}
		double hx1i2 = 0.0;
		double hy1i3 = 0.55 + (L1hp.n("neck") * 0.6);
		double hz1i4 = 0.75 + (L1hp.n("neck") * 0.35);
		{
			double i1i5 = 0.0;
			for (; i1i5 <= 4.0; i1i5++) {
				double u1i6 = i1i5 / 4.0;
				J.call(B1i0, (Object) (0.0), (Object) (Kit.lerp(0.2, hy1i3, u1i6)), (Object) (Kit.lerp(0.5, hz1i4, Math.sin((u1i6 * Kit.PI) / 2.0))), (Object) (0.46 - (u1i6 * 0.12)), (Object) (0.34), (Object) (0.4 - (u1i6 * 0.06)), (Object) (0.15 + ((i1i5 % 2.0) * 0.15)));
			}
		}
		J.call(B1i0, (Object) hx1i2, (Object) (hy1i3 + 0.16), (Object) (hz1i4 + 0.08), (Object) (0.4), (Object) (0.38), (Object) (0.44), (Object) (0.08));
		g1hf.b(Mat.of("mote"), 0.0, (hy1i3 + 0.1) * s1hh, (hz1i4 + 0.45) * s1hh, 0.15 * s1hh, 0.14 * s1hh, 0.4 * s1hh, J.look(Kit.hue(G1hr, 0.4), c1ho, 1.0));
		Arr q239 = Arr.of(-1.0, 1.0);
		for (int i240 = 0; i240 < q239.size(); i240++) {
			double q1i7 = q239.n(i240);
			g1hf.b(Mat.of("mote"), (q1i7 * 0.2) * s1hh, (hy1i3 + 0.22) * s1hh, (hz1i4 + 0.16) * s1hh, 0.06 * s1hh, 0.1 * s1hh, 0.1 * s1hh, J.look(Arr.of(0.98, 1.0, 1.0), c1ho, 1.0));
		}
		{
			double i1i8 = 0.0;
			for (; i1i8 < L1hp.n("crest"); i1i8++) {
				Arr p1i9 = Arr.of(0.0, hy1i3 + 0.34, hz1i4 - (i1i8 * 0.08));
				{
					double j1ia = 0.0;
					for (; j1ia < 4.0; j1ia++) {
						Arr n1ib = Arr.of((Math.sin(t1hi * 5.0 + i1i8) * 0.05) * j1ia, p1i9.n(1.0) + 0.22 - (j1ia * 0.05), p1i9.n(2.0) - 0.12 - (j1ia * 0.06) - (i1i8 * 0.05));
						Kit.glowRod(g1hf, p1i9.map((Fn) a241 -> {
			double v1ic = J.dbl(a241, 0);
			return (Object) (v1ic * s1hh);
		}), n1ib.map((Fn) a242 -> {
			double v1id = J.dbl(a242, 0);
			return (Object) (v1id * s1hh);
		}), 0.09 * s1hh, R1hm, 0.1 + (j1ia * 0.2), c1ho);
						p1i9 = n1ib;
					}
				}
				Kit.mote(g1hf, p1i9.n(0.0) * s1hh, p1i9.n(1.0) * s1hh, p1i9.n(2.0) * s1hh, 0.15 * s1hh, ((Arr) (P1hq.at(1.0))), c1ho, (Mat) null);
			}
		}
		Arr q243 = Arr.of(-1.0, 1.0);
		for (int i244 = 0; i244 < q243.size(); i244++) {
			double q1ie = q243.n(i244);
			double a1if = flap1hj * open1hl + Kit.lerp(1.1, 0.12, open1hl);
			double b1ig = a1if * 0.45 - 0.2 + ((lag1hk * 0.62) * open1hl);
			double l1ih = L1hp.n("wing") * Kit.lerp(0.45, 1.0, open1hl);
			Arr sh1ii = Arr.of(q1ie * 0.38, 0.22, 0.3);
			Arr el1ij = Arr.of(sh1ii.n(0.0) + (((q1ie * Math.cos(a1if)) * 1.35) * l1ih), sh1ii.n(1.0) + ((Math.sin(a1if) * 1.35) * l1ih), 0.55);
			Arr wr1ik = Arr.of(el1ij.n(0.0) + (((q1ie * Math.cos(b1ig)) * 1.7) * l1ih), el1ij.n(1.0) + ((Math.sin(b1ig) * 1.7) * l1ih), 0.35);
			Fn arm1iq = (Fn) a247 -> {
			double v1il = J.dbl(a247, 0);
			return (v1il < 0.45 ? sh1ii.map((Fn) a245 -> {
				double w1im = J.dbl(a245, 0);
				double i1in = J.dbl(a245, 1);
				return (Object) (Kit.lerp(w1im, el1ij.n(i1in), v1il / 0.45));
			}) : el1ij.map((Fn) a246 -> {
				double w1io = J.dbl(a246, 0);
				double i1ip = J.dbl(a246, 1);
				return (Object) (Kit.lerp(w1io, wr1ik.n(i1ip), (v1il - 0.45) / 0.55));
			}));
		};
			double m1ir = 13.0;
			Kit.glowRod(g1hf, sh1ii.map((Fn) a248 -> {
			double v1is = J.dbl(a248, 0);
			return (Object) (v1is * s1hh);
		}), el1ij.map((Fn) a249 -> {
			double v1it = J.dbl(a249, 0);
			return (Object) (v1it * s1hh);
		}), 0.26 * s1hh, R1hm, 0.05, c1ho);
			Kit.glowRod(g1hf, el1ij.map((Fn) a250 -> {
			double v1iu = J.dbl(a250, 0);
			return (Object) (v1iu * s1hh);
		}), wr1ik.map((Fn) a251 -> {
			double v1iv = J.dbl(a251, 0);
			return (Object) (v1iv * s1hh);
		}), 0.2 * s1hh, R1hm, 0.05, c1ho);
			{
				double i1iw = 0.0;
				for (; i1iw < m1ir; i1iw++) {
					double v1ix = i1iw / (m1ir - 1.0);
					Arr p1iy = ((Arr) (J.call(arm1iq, (Object) v1ix)));
					double out1iz = (Math.pow(v1ix, 1.8) * 1.25) * open1hl;
					double ln1j0 = (Kit.lerp(1.25, 2.7, Math.pow(v1ix, 0.8)) * L1hp.n("wing")) * (0.5 + (0.5 * open1hl));
					double dy1j1 = -0.1 - (0.25 * Math.max(0.0, flap1hj)) + (((v1ix > 0.45 ? Math.sin(b1ig) : Math.sin(a1if)) * Math.sin(out1iz)) * 0.8);
					double dx1j2 = q1ie * Math.sin(out1iz);
					double dz1j3 = -Math.cos(out1iz);
					double cells1j4 = 6.0;
					{
						double j1j5 = 0.0;
						for (; j1j5 < cells1j4; j1j5++) {
							double w1j6 = (j1j5 + 0.5) / cells1j4;
							double w21j7 = Kit.lerp(0.3, 0.15, w1j6) * (1.0 + (0.2 * Math.sin(i1iw)));
							double x1j8 = p1iy.n(0.0) + ((dx1j2 * ln1j0) * w1j6);
							double y1j9 = p1iy.n(1.0) + ((dy1j1 * ln1j0) * w1j6) - ((w1j6 * w1j6) * 0.25);
							double z1ja = p1iy.n(2.0) + ((dz1j3 * ln1j0) * w1j6);
							g1hf.push().t(x1j8 * s1hh, y1j9 * s1hh, z1ja * s1hh).ry(Math.atan2(dx1j2, dz1j3)).box(Mat.of("mote"), w21j7 * s1hh, 0.07 * s1hh, ((ln1j0 / cells1j4) * 1.05) * s1hh, J.look(Kit.hue(R1hm, 0.12 + (w1j6 * 0.7) + (Math.sin(t1hi * 6.0 - (j1j5 * 0.9) + (i1iw * 0.7)) * 0.07)), Kit.snap(c1ho * (1.15 - (w1j6 * 0.75)), 8.0), 1.0));
							g1hf.d--;
						}
					}
					if (((i1iw > 2.0 && i1iw % 2.0 == 0.0) && k1hg > 1.0)) {
						Kit.mote(g1hf, (p1iy.n(0.0) + (dx1j2 * ln1j0)) * s1hh, (p1iy.n(1.0) + (dy1j1 * ln1j0) - 0.25) * s1hh, (p1iy.n(2.0) + (dz1j3 * ln1j0)) * s1hh, 0.17 * s1hh, ((Arr) (P1hq.at(1.0))), c1ho, (Mat) null);
					}
					if (J.t(i1iw % 2.0)) {
						g1hf.push().t((p1iy.n(0.0) + (dx1j2 * 0.4)) * s1hh, (p1iy.n(1.0) + 0.08) * s1hh, (p1iy.n(2.0) + (dz1j3 * 0.4)) * s1hh).ry(Math.atan2(dx1j2, dz1j3)).box(Mat.of("mote"), 0.3 * s1hh, 0.08 * s1hh, 0.75 * s1hh, J.look(Kit.hue(R1hm, 0.02 + ((i1iw % 4.0) * 0.06)), c1ho, 1.0));
						g1hf.d--;
					}
				}
			}
		}
		double T1jb = 3.0 + k1hg + (J.same(look1hn, "rooster") ? 2.0 : 0.0);
		{
			double i1jc = 0.0;
			for (; i1jc < T1jb; i1jc++) {
				double v1jd = (T1jb > 1.0 ? (i1jc / (T1jb - 1.0)) * 2.0 - 1.0 : 0.0);
				double ln1je = ((3.4 + (k1hg * 0.5)) * L1hp.n("tail")) * (1.0 - (Math.abs(v1jd) * 0.25));
				double m1jf = 11.0;
				Arr p1jg = Arr.of(v1jd * 0.2, 0.05, -1.5);
				{
					double j1jh = 1.0;
					for (; j1jh <= m1jf; j1jh++) {
						double u1ji = j1jh / m1jf;
						Arr n1jj = Arr.of(v1jd * (0.2 + (u1ji * 1.5)) + ((Math.sin(t1hi * 5.0 - (u1ji * 5.0) + i1jc) * 0.16) * u1ji), 0.05 + ((L1hp.n("curl") * Math.sin(u1ji * 2.4)) * 1.9) - (((u1ji * u1ji) * 0.7) * (1.0 - L1hp.n("curl"))) + ((Math.sin(t1hi * 4.0 - (u1ji * 4.0) + (i1jc * 2.0)) * 0.12) * u1ji), -1.5 - (ln1je * (J.t(L1hp.n("curl")) ? Math.sin(u1ji * 1.9) * 0.75 : u1ji)));
						Kit.facing(g1hf, p1jg.map((Fn) a252 -> {
			double w1jk = J.dbl(a252, 0);
			return (Object) (w1jk * s1hh);
		}), n1jj.map((Fn) a253 -> {
			double w1jl = J.dbl(a253, 0);
			return (Object) (w1jl * s1hh);
		}));
						double D1jm = J.hypot(n1jj.n(0.0) - p1jg.n(0.0), n1jj.n(1.0) - p1jg.n(1.0), n1jj.n(2.0) - p1jg.n(2.0)) * s1hh;
						double wd1jn = (0.13 + (0.2 * Math.sin(u1ji * Kit.PI))) * s1hh;
						g1hf.t(0.0, 0.0, D1jm / 2.0).box(Mat.of("mote"), wd1jn, 0.07 * s1hh, D1jm * 1.1, J.look(Kit.hue(R1hm, 0.1 + (u1ji * 0.5)), Kit.snap(c1ho * 0.9, 8.0), 1.0));
						if (J.t(j1jh % 2.0)) {
							g1hf.b(Mat.of("mote"), wd1jn, 0.0, 0.0, wd1jn * 0.9, 0.05 * s1hh, D1jm * 0.6, J.look(Kit.hue(R1hm, 0.45 + (u1ji * 0.3)), c1ho * 0.6, 1.0)).b(Mat.of("mote"), -wd1jn, 0.0, 0.0, wd1jn * 0.9, 0.05 * s1hh, D1jm * 0.6, J.look(Kit.hue(R1hm, 0.45 + (u1ji * 0.3)), c1ho * 0.6, 1.0));
						}
						g1hf.d--;
						p1jg = n1jj;
					}
				}
				if (k1hg > 0.0) {
					g1hf.push().t(p1jg.n(0.0) * s1hh, p1jg.n(1.0) * s1hh, p1jg.n(2.0) * s1hh);
					Arr q254 = Arr.all(Arr.of(0.0, 0.0, 0.5, 0.3), Arr.of(0.0, 0.02, 0.3, -1.0), Arr.of(0.0, 0.04, 0.13, -2.0));
					for (int i255 = 0; i255 < q254.size(); i255++) {
						Arr q256 = (Arr) (q254.at(i255));
						double x1jo = q256.n(0);
						double z1jp = q256.n(1);
						double w1jq = q256.n(2);
						double u1jr = q256.n(3);
						g1hf.b(Mat.of("mote"), x1jo, z1jp, 0.0, w1jq * s1hh, 0.06 * s1hh, w1jq * s1hh, J.look((u1jr == -1.0 ? ((Arr) (P1hq.at(2.0))) : (u1jr == -2.0 ? ((Arr) (P1hq.at(0.0))) : Kit.hue(G1hr, u1jr))), c1ho, 1.0));
					}
					g1hf.d--;
				}
			}
		}
	}

	static double smooth(double x1js) {
		return ((x1js * x1js) * x1js) * (x1js * (x1js * 6.0 - 15.0) + 10.0);
	}

	static Arr where(double t1jt, double k1ju, Obj o1jv) {
		double S1jw = Math.sqrt(J.SZ);
		boolean ring1jx = J.same(((String) (o1jv.get("end"))), "ring");
		double R01jy = (2.5 + (k1ju * 0.4)) * S1jw;
		double top1jz = (3.4 + (k1ju * 0.55)) * S1jw;
		double rise1k0 = smooth(Kit.seg(t1jt, TH, TH + 1.15));
		double late1k1 = Math.max(0.0, t1jt - 2.5);
		double a1k2 = 0.3 + ((t1jt - TH) * 2.3) + (ring1jx ? (late1k1 * late1k1) * 1.7 : 0.0);
		double q1k3 = smooth(Kit.seg(t1jt, TH + 0.15, 2.15));
		double cl1k4 = (ring1jx ? smooth(Kit.seg(t1jt, 2.6, TF + 0.25)) : 0.0);
		double r1k5 = (R01jy * q1k3) * (1.0 - (cl1k4 * 0.86));
		Arr p1k6 = Arr.of(Math.cos(a1k2) * r1k5, Kit.lerp(0.9, top1jz, rise1k0) + ((Math.sin((t1jt - TH) * 2.1) * 0.18) * q1k3), Kit.AIM.n(1.0) + (Math.sin(a1k2) * r1k5));
		if (J.same(((String) (o1jv.get("end"))), "dive")) {
			double u1k7 = smooth(Kit.seg(t1jt, 2.6, 3.35));
			double d1k8 = J.in2(Kit.seg(t1jt, 3.3, TF));
			p1k6 = p1k6.map((Fn) a257 -> {
			double v1k9 = J.dbl(a257, 0);
			double i1ka = J.dbl(a257, 1);
			return (Object) (Kit.lerp(v1k9, Arr.of(0.0, top1jz + 2.6, Kit.AIM.n(1.0) + 0.3).n(i1ka), u1k7));
		});
			J.set(p1k6, (Object) (1.0), (Object) (Kit.lerp(p1k6.n(1.0), 0.8, d1k8)));
		} else if (ring1jx) {
			J.set(p1k6, (Object) (1.0), (Object) (Kit.lerp(p1k6.n(1.0), 1.5 + (k1ju * 0.12), smooth(Kit.seg(t1jt, 2.3, 3.3)))));
		} else {
			double u1kb = smooth(Kit.seg(t1jt, 2.4, 3.3));
			p1k6 = p1k6.map((Fn) a258 -> {
			double v1kc = J.dbl(a258, 0);
			double i1kd = J.dbl(a258, 1);
			return (Object) (Kit.lerp(v1kc, Arr.of(0.0, top1jz + 0.4, Kit.AIM.n(1.0) - 1.2).n(i1kd), u1kb));
		});
		}
		return p1k6;
	}

	static void soft(Cuboids g1ke, double x1kf, double y1kg, double z1kh, double h1ki, double t1kj, double seed1kk, double c1kl, Arr R1km) {
		double n1kn = Math.max(3.0, Math.floor(3.0 + (h1ki * 4.0) + .5));
		{
			double i1ko = 0.0;
			for (; i1ko < n1kn; i1ko++) {
				double v1kp = (t1kj * 1.5 + (i1ko / n1kn) + J.rnd(seed1kk)) % 1.0;
				double w1kq = (1.0 - v1kp) * (0.2 + (h1ki * 0.16));
				g1ke.b(Mat.of("mote"), x1kf + ((Math.sin(v1kp * 5.0 + seed1kk + i1ko) * 0.1) * (1.0 + (h1ki * 0.4))), y1kg + ((v1kp * h1ki) * 1.15), z1kh + ((Math.cos(v1kp * 4.0 + (seed1kk * 2.0) + i1ko) * 0.1) * (1.0 + (h1ki * 0.4))), w1kq, w1kq * 1.25, w1kq, J.look(Kit.hue(R1km, 0.04 + (v1kp * 0.8)), Kit.snap(c1kl * Math.min(1.0, (1.0 - v1kp) * 2.4), 8.0), 1.0));
			}
		}
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "firebird", "school", "fire", "ult", (Object) true, "slot", "Q, ultimate", "dur", (Object) (6.8), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "shape", "label", "Bird", "list", Arr.all(Arr.all("phoenix", "Long-tailed"), Arr.all("crane", "Crane"), Arr.all("rooster", "Rooster"))), J.obj("id", "end", "label", "Finish", "list", Arr.all(Arr.all("ring", "Closing ring"), Arr.all("dive", "Dive"), Arr.all("feathers", "Rain of feathers")))), "hits", (Fn) a260 -> {
			double k1kr = J.dbl(a260, 0);
			Arr F1ks = ((Arr) (J.arg(a260, 1)));
			Obj o1kt = ((Obj) (J.arg(a260, 2)));
			return F1ks.map((Fn) a259 -> {
				Arr f1ku = ((Arr) (J.arg(a259, 0)));
				double i1kv = J.dbl(a259, 1);
				return (J.same(((String) (o1kt.get("end"))), "feathers") ? Arr.of(TF + (i1kv * 0.07), TF + 0.3 + (i1kv * 0.06)) : (J.same(((String) (o1kt.get("end"))), "ring") ? Arr.of(TF - 0.42 + (i1kv * 0.05), TF + 0.02) : Arr.of(TF + (i1kv * 0.015))));
			});
		}, "cast", (Fn) a271 -> {
			Cuboids g1kw = ((Cuboids) (J.arg(a271, 0)));
			double t1kx = J.dbl(a271, 1);
			Obj env1ky = ((Obj) (J.arg(a271, 2)));
			double k1kz = J.dbl(a271, 3);
			Obj o1l0 = ((Obj) (J.arg(a271, 4)));
			Arr F1l1 = ((Arr) (J.arg(a271, 5)));
			Arr R1l2 = Kit.pal("fire");
			double S1l3 = Math.sqrt(J.SZ);
			double s1l4 = SC.n(k1kz) * Math.pow(J.SZ, 0.8);
			double dt1l5 = t1kx - TF;
			double ng1l6 = Kit.sm(t1kx, 0.1, 0.9, 4.6, 5.8);
			double an1l7 = (k1kz > 1.0 ? 1.0 : 0.6);
			double eg1l8 = Kit.seg(t1kx, 0.1, TH);
			double egR1l9 = (0.55 + (k1kz * 0.14)) * S1l3;
			if (t1kx < TH) {
				Kit.gather(g1kw, Arr.of(0.0, 1.0, Kit.AIM.n(1.0)), t1kx, 0.0, TH, Kit.nn(30.0 + (k1kz * 18.0)), 3.0 + (k1kz * 0.7), R1l2, 20.0, J.obj("turn", (Object) (4.0), "s", (Object) (0.17), "h", (Object) (0.7)));
				if (eg1l8 > 0.25) {
					g1kw.push().t(0.0, 1.0 + (k1kz * 0.1), Kit.AIM.n(1.0)).ry(t1kx * 2.0).sc(1.0, 1.3, 1.0);
					Kit.orb(g1kw, (egR1l9 * J.back(Kit.seg(eg1l8, 0.25, 0.6))) * (1.0 + (eg1l8 > 0.8 ? 0.04 * Math.sin(t1kx * 60.0) : 0.0)), 4.0 + ((k1kz > 1.0) ? 1.0 : 0.0), (Fn) a261 -> {
				double x1la = J.dbl(a261, 0);
				double y1lb = J.dbl(a261, 1);
				double z1lc = J.dbl(a261, 2);
				double i1ld = J.dbl(a261, 3);
				double j1le = J.dbl(a261, 4);
				double l1lf = J.dbl(a261, 5);
				boolean cr1lg = (eg1l8 > 0.7 && J.rnd(i1ld * 3.0 + (j1le * 7.0) + (l1lf * 5.0)) < (eg1l8 - 0.7) * 1.6);
				return J.obj("k", (cr1lg ? ((Arr) (R1l2.at(0.0))) : Kit.hue(R1l2, 0.3 + (0.4 * J.rnd(i1ld + (j1le * 3.0) + (l1lf * 9.0) + Math.floor(t1kx * 7.0))))), "c", (Object) ((cr1lg ? 1.0 : 0.85)), "g", (Object) (1.0));
			});
					g1kw.d--;
				}
				{
					double i1lh = 0.0;
					for (; i1lh < 14.0; i1lh++) {
						double a1li = (i1lh / 14.0) * Kit.TAU;
						double h1lj = ((0.5 + (0.3 * Math.sin(t1kx * 7.0 + i1lh))) * eg1l8) * (1.0 + (k1kz * 0.2));
						soft(g1kw, (Math.cos(a1li) * egR1l9) * 1.7, 0.0, Kit.AIM.n(1.0) + ((Math.sin(a1li) * egR1l9) * 1.7), h1lj, t1kx, i1lh, 1.0, R1l2);
					}
				}
			}
			double hd1lk = t1kx - TH;
			if ((hd1lk > 0.0 && hd1lk < 0.6)) {
				Kit.burst(g1kw, 0.0, 1.2, Kit.AIM.n(1.0), hd1lk, 0.5, 16.0 + (k1kz * 8.0), 1.6 + (k1kz * 0.5), 0.26, R1l2, 33.0, 0.6);
				{
					double i1ll = 0.0;
					for (; i1ll < 12.0 + (k1kz * 6.0); i1ll++) {
						double a1lm = J.rnd(i1ll) * Kit.TAU;
						double q1ln = hd1lk / 0.6;
						Kit.flake(g1kw, Math.cos(a1lm) * (0.6 + (q1ln * 2.4)), 1.2 + Kit.rr(i1ll, -0.5, 0.7) + (q1ln * 1.2) - ((q1ln * q1ln) * 2.0), Kit.AIM.n(1.0) + (Math.sin(a1lm) * (0.6 + (q1ln * 2.4))), i1ll + (t1kx * 6.0), t1kx * 9.0, 0.32, Kit.hue(R1l2, 0.1 + (q1ln * 0.7)), 1.0 - q1ln, 1.0, Double.NaN);
					}
				}
			}
			double fades1lo = (J.same(((String) (o1l0.get("end"))), "feathers") ? Kit.seg(t1kx, TF + 0.5, TF + 1.2) : (J.same(((String) (o1l0.get("end"))), "ring") ? Kit.seg(t1kx, TF - 0.02, TF + 0.22) : Kit.seg(dt1l5, 0.0, 0.08)));
			Fn P1lq = (Fn) a262 -> {
				double u1lp = J.dbl(a262, 0);
				return where(u1lp, k1kz, o1l0);
			};
			if ((hd1lk > 0.0 && fades1lo < 1.0)) {
				Arr p1lr = ((Arr) (J.call(P1lq, (Object) t1kx)));
				double dv1ls = (J.same(((String) (o1l0.get("end"))), "dive") ? smooth(Kit.seg(t1kx, 3.15, 3.5)) : 0.0);
				double hv1lt = (J.same(((String) (o1l0.get("end"))), "feathers") ? smooth(Kit.seg(t1kx, 2.4, 3.3)) : 0.0);
				double op1lu = smooth(Kit.seg(t1kx, TH, TH + 0.8)) * (1.0 + (0.1 * Math.sin(Kit.seg(t1kx, TH + 0.4, TH + 1.1) * Kit.PI)));
				double ph1lv = (t1kx - TH) * 6.4 - 0.6;
				double amp1lw = (((0.5 + (0.09 * k1kz)) * (1.0 - dv1ls)) * (1.0 + (hv1lt * 0.4))) * Kit.seg(t1kx, TH, TH + 0.6);
				double fl1lx = Math.sin(ph1lv) * amp1lw + (dv1ls * 0.95);
				double lag1ly = Math.sin(ph1lv - 1.05) * amp1lw + (dv1ls * 0.8);
				Fn dir1m7 = (Fn) a263 -> {
				double u1lz = J.dbl(a263, 0);
				Arr a1m0 = ((Arr) (J.call(P1lq, (Object) (u1lz - 0.05))));
				Arr b1m1 = ((Arr) (J.call(P1lq, (Object) (u1lz + 0.05))));
				Arr d1m2 = Arr.of(b1m1.n(0.0) - a1m0.n(0.0), b1m1.n(1.0) - a1m0.n(1.0), b1m1.n(2.0) - a1m0.n(2.0));
				double w1m3 = smooth(Kit.seg(u1lz, TH + 0.1, TH + 0.9)) * (1.0 - hv1lt);
				if ((J.same(((String) (o1l0.get("end"))), "dive") && u1lz > 2.7)) {
					double s1m4 = 2.7 + (0.25 * (1.0 - Math.exp((2.7 - u1lz) / 0.25)));
					Arr e1m5 = ((Arr) (J.call(P1lq, (Object) (s1m4 - 0.05))));
					Arr f1m6 = ((Arr) (J.call(P1lq, (Object) (s1m4 + 0.05))));
					J.set(d1m2, (Object) (0.0), (Object) (f1m6.n(0.0) - e1m5.n(0.0)));
					J.set(d1m2, (Object) (2.0), (Object) (f1m6.n(2.0) - e1m5.n(2.0)));
				}
				return Arr.of(d1m2.n(0.0) * w1m3, (d1m2.n(1.0) * Kit.lerp(0.4, 1.0, dv1ls)) * w1m3, d1m2.n(2.0) * w1m3 + (0.12 * (1.0 - w1m3)));
			};
				Arr to1m8 = ((Arr) (J.call(dir1m7, (Object) t1kx)));
				Arr d11m9 = ((Arr) (J.call(dir1m7, (Object) (t1kx - 0.07))));
				Arr d21ma = ((Arr) (J.call(dir1m7, (Object) (t1kx + 0.07))));
				double turn1mb = Math.atan2(d11m9.n(0.0) * d21ma.n(2.0) - (d11m9.n(2.0) * d21ma.n(0.0)), d11m9.n(0.0) * d21ma.n(0.0) + (d11m9.n(2.0) * d21ma.n(2.0))) / 0.14;
				double bank1mc = (Math.max(-0.5, Math.min(0.5, turn1mb * 0.13)) * (1.0 - dv1ls)) * smooth(Kit.seg(t1kx, TH + 0.4, 2.1));
				{
					double i1md = 0.0;
					for (; i1md < Math.floor((8.0 + (k1kz * 8.0)) * J.TRAIL + .5); i1md++) {
						double life1me = 0.55;
						double s01mf = Math.floor((t1kx + (J.rnd(i1md) * life1me)) / life1me) * life1me - (J.rnd(i1md) * life1me);
						double u1mg = (t1kx - s01mf) / life1me;
						if (s01mf < TH + 0.2) {
							continue;
						}
						Arr w1mh = ((Arr) (J.call(P1lq, (Object) s01mf)));
						Kit.mote(g1kw, w1mh.n(0.0) + (Kit.rr(i1md, -1.1, 1.1) * s1l4), w1mh.n(1.0) + (Kit.rr(i1md + 5.0, -0.4, 0.3) * s1l4) - (u1mg * 0.35), w1mh.n(2.0) + (Kit.rr(i1md + 9.0, -1.1, 1.1) * s1l4), (0.24 * s1l4) * (1.0 - u1mg), Kit.hue(R1l2, 0.2 + (u1mg * 0.7)), 1.0 - (u1mg * 0.5), (Mat) null);
					}
				}
				Kit.facing(g1kw, p1lr, Arr.of(p1lr.n(0.0) + to1m8.n(0.0), p1lr.n(1.0) + (to1m8.n(1.0) * Kit.lerp(0.35, 1.0, dv1ls)), p1lr.n(2.0) + to1m8.n(2.0)));
				g1kw.t(0.0, ((-fl1lx) * 0.16) * s1l4, 0.0).rz(bank1mc);
				bird(g1kw, k1kz, s1l4, t1kx, fl1lx, lag1ly, op1lu, R1l2, ((String) (o1l0.get("shape"))), 1.0 - fades1lo);
				g1kw.d--;
				Kit.shed(g1kw, P1lq, t1kx, TH + 0.3, TF, 24.0 + (k1kz * 26.0), R1l2, 200.0, J.obj("v", (Object) (1.4), "s", (Object) (0.16), "life", (Object) (0.9), "fall", (Object) (1.2)));
				if (k1kz > 1.0) {
					{
						double i1mi = 0.0;
						for (; i1mi < Kit.xn(8.0 + (k1kz * 5.0)); i1mi++) {
							double s01mj = 1.5 + (J.rnd(i1mi) * 2.0);
							double u1mk = (t1kx - s01mj) / 1.7;
							if ((u1mk < 0.0 || u1mk > 1.0)) {
								continue;
							}
							Arr w1ml = ((Arr) (J.call(P1lq, (Object) s01mj)));
							Kit.flake(g1kw, w1ml.n(0.0) + (Math.sin(u1mk * 7.0 + i1mi) * 0.5), Kit.lerp(w1ml.n(1.0), 0.1, u1mk), w1ml.n(2.0) + (Math.cos(u1mk * 6.0 + i1mi) * 0.5), i1mi + (u1mk * 4.0), Math.sin(u1mk * 8.0 + i1mi) * 0.8, 0.42 * s1l4, Kit.hue(R1l2, 0.1 + (u1mk * 0.6)), 1.0 - Kit.seg(u1mk, 0.8, 1.0), 1.0, Double.NaN);
						}
					}
				}
			}
			if (k1kz == 3.0) {
				double q1mm = Kit.seg(t1kx, 1.5, 2.3);
				double c1mn = Kit.xc(1.0 - Kit.seg(t1kx, 4.3, 5.0));
				double y1mo = 7.4 * S1l3;
				if ((q1mm > 0.0 && c1mn > 0.05)) {
					g1kw.push().t(0.0, y1mo, Kit.AIM.n(1.0)).rz(0.08);
					Kit.hoop(g1kw, 3.6 * S1l3, 0.14, R1l2, 0.2, c1mn, J.obj("q", (Object) q1mm, "spin", (Object) (t1kx * 0.8), "h", (Object) (0.1)));
					Kit.hoop(g1kw, 2.9 * S1l3, 0.1, R1l2, 0.45, c1mn, J.obj("q", (Object) q1mm, "spin", (Object) (-t1kx), "gap", (Object) (4.0)));
					Kit.poly(g1kw, 2.8 * S1l3, 9.0, 4.0, 0.08, R1l2, 0.3, c1mn, J.obj("q", (Object) q1mm, "spin", (Object) ((-t1kx) * 0.6)));
					{
						double i1mp = 0.0;
						for (; i1mp < 18.0; i1mp++) {
							if (i1mp / 18.0 < q1mm) {
								double a1mq = (i1mp / 18.0) * Kit.TAU + (t1kx * 0.8);
								soft(g1kw, (Math.cos(a1mq) * 3.7) * S1l3, 0.0, (Math.sin(a1mq) * 3.7) * S1l3, 0.75 + (0.2 * Math.sin(t1kx * 3.0 + (i1mp * 2.0))), t1kx, i1mp, c1mn, R1l2);
							}
						}
					}
					g1kw.d--;
				}
			}
			if (J.same(((String) (o1l0.get("end"))), "ring")) {
				double st1mr = 1.55;
				double q1ms = smooth(Kit.seg(t1kx, st1mr, 2.75));
				double cl1mt = smooth(Kit.seg(t1kx, 2.6, TF + 0.25));
				double r1mu = ((3.5 + (k1kz * 0.45)) * S1l3) * (1.0 - (cl1mt * 0.86));
				double c1mv = 1.0 - Kit.seg(t1kx, TF + 0.02, TF + 0.5);
				double late1mw = Math.max(0.0, t1kx - 2.5);
				double a01mx = 0.3 + ((st1mr - TH) * 2.3);
				double sp1my = (late1mw * late1mw) * 1.1;
				double m1mz = 34.0 + (k1kz * 10.0);
				if ((q1ms > 0.0 && c1mv > 0.0)) {
					{
						double i1n0 = 0.0;
						for (; i1n0 < m1mz; i1n0++) {
							double u1n1 = i1n0 / m1mz;
							double on1n2 = Kit.c01((q1ms - u1n1) * 12.0);
							if (on1n2 <= 0.0) {
								continue;
							}
							double a1n3 = a01mx + (u1n1 * Kit.TAU) + sp1my;
							soft(g1kw, Math.cos(a1n3) * r1mu, 0.0, Kit.AIM.n(1.0) + (Math.sin(a1n3) * r1mu), (((0.65 + (k1kz * 0.16) + (0.18 * Math.sin(t1kx * 3.0 + (i1n0 * 1.7))) + (cl1mt * (0.9 + (k1kz * 0.25)))) * on1n2) * c1mv) * S1l3, t1kx, i1n0, 1.0, R1l2);
						}
					}
					g1kw.push().t(0.0, 0.05, Kit.AIM.n(1.0));
					Kit.hoop(g1kw, r1mu, 0.16, R1l2, 0.05, c1mv, J.obj("q", (Object) q1ms, "spin", (Object) (a01mx + sp1my)));
					if (k1kz > 0.0) {
						Kit.hoop(g1kw, r1mu * 1.12, 0.09, R1l2, 0.4, c1mv * 0.8, J.obj("q", (Object) q1ms, "spin", (Object) (a01mx + sp1my), "gap", (Object) (4.0)));
					}
					g1kw.d--;
					if (cl1mt > 0.05) {
						{
							double i1n4 = 0.0;
							for (; i1n4 < Kit.nn(18.0 + (k1kz * 14.0)); i1n4++) {
								double v1n5 = (t1kx * 1.3 + J.rnd(i1n4)) % 1.0;
								double a1n6 = i1n4 * 2.4 + sp1my + v1n5;
								double d1n7 = r1mu * (1.35 - (v1n5 * 0.45));
								Kit.mote(g1kw, Math.cos(a1n6) * d1n7, 0.15 + ((J.rnd(i1n4 + 3.0) * (1.0 + (k1kz * 0.4))) * v1n5), Kit.AIM.n(1.0) + (Math.sin(a1n6) * d1n7), 0.16 * Math.sin(v1n5 * Kit.PI), Kit.hue(R1l2, 0.7 - (v1n5 * 0.6)), c1mv, (Mat) null);
							}
						}
					}
				}
			} else if (k1kz > 1.0) {
				double q1n8 = Kit.seg(t1kx, TF, TF + 0.8);
				double r1n9 = (3.4 + (k1kz * 0.4)) * S1l3;
				double c1na = 1.0 - Kit.seg(t1kx, TF + 1.0, TF + 1.7);
				double m1nb = 26.0 + (k1kz * 8.0);
				if (c1na > 0.0) {
					{
						double i1nc = 0.0;
						for (; i1nc < m1nb; i1nc++) {
							if (i1nc / m1nb < q1n8) {
								double a1nd = (i1nc / m1nb) * Kit.TAU + (t1kx * 0.4);
								soft(g1kw, Math.cos(a1nd) * r1n9, 0.0, Kit.AIM.n(1.0) + (Math.sin(a1nd) * r1n9), ((0.7 + (k1kz * 0.15) + (0.2 * Math.sin(t1kx * 3.0 + (i1nc * 3.0)))) * c1na) * S1l3, t1kx, i1nc, 1.0, R1l2);
							}
						}
					}
				}
			}
			if (J.same(((String) (o1l0.get("end"))), "feathers")) {
				{
					double i1ne = 0.0;
					for (; i1ne < Kit.nn(16.0 + (k1kz * 12.0)); i1ne++) {
						double u1nf = (t1kx - TF + 0.55 - (J.rnd(i1ne) * 0.5)) / 0.5;
						Arr f1ng = ((Arr) (F1l1.at(i1ne % F1l1.size())));
						double x1nh = f1ng.n(0.0) + (i1ne < 5.0 ? 0.0 : Kit.rr(i1ne, -1.2, 1.2));
						double z1ni = f1ng.n(1.0) + (i1ne < 5.0 ? 0.0 : Kit.rr(i1ne + 5.0, -1.2, 1.2));
						if ((u1nf < 0.0 || u1nf > 4.0)) {
							continue;
						}
						double y1nj = Kit.lerp(5.0 * S1l3, 0.35, Kit.c01(u1nf));
						double c1nk = 1.0 - Kit.seg(u1nf, 2.2, 4.0);
						g1kw.push().t(Kit.lerp(0.0, x1nh, J.out(Kit.c01(u1nf))), y1nj, Kit.lerp(Kit.AIM.n(1.0) - 1.0, z1ni, J.out(Kit.c01(u1nf)))).rx(Kit.PI / 2.0 - 0.2).rz(i1ne);
						Arr q264 = Arr.all(Arr.of(0.0, 0.16, 0.9, 0.2), Arr.of(0.13, 0.14, 0.55, 0.5), Arr.of(-0.13, 0.14, 0.55, 0.5), Arr.of(0.0, 0.06, 1.2, 0.0));
						for (int i265 = 0; i265 < q264.size(); i265++) {
							Arr q266 = (Arr) (q264.at(i265));
							double a1nl = q266.n(0);
							double b1nm = q266.n(1);
							double d1nn = q266.n(2);
							double h1no = q266.n(3);
							Kit.cell(g1kw, a1nl, 0.0, 0.0, b1nm, 0.05, d1nn, Kit.hue(R1l2, h1no + (u1nf > 1.0 ? u1nf * 0.15 : 0.0)), c1nk, 1.0);
						}
						g1kw.d--;
						if (u1nf > 1.0) {
							Kit.burst(g1kw, x1nh, 0.3, z1ni, (u1nf - 1.0) * 0.5, 0.35, 6.0, 0.7, 0.15, R1l2, i1ne * 7.0, 0.4);
						}
					}
				}
			}
			if (dt1l5 > 0.0) {
				if (!J.same(((String) (o1l0.get("end"))), "feathers")) {
					Kit.burst(g1kw, 0.0, 0.9, Kit.AIM.n(1.0), dt1l5, 0.7, 24.0 + (k1kz * 16.0), 2.0 + (k1kz * 0.9), 0.3, R1l2, 60.0, 1.0);
					double pl1np = Kit.sm(dt1l5, 0.0, 0.1, 0.5, 0.95);
					if (pl1np > 0.05) {
						Kit.lightshaft(g1kw, 0.0, Kit.AIM.n(1.0), 0.0, ((3.0 + (k1kz * 1.6)) * S1l3) * J.out(Kit.seg(dt1l5, 0.0, 0.2)), (0.5 + (k1kz * 0.22)) * S1l3, t1kx, R1l2, pl1np);
						{
							double i1nq = 0.0;
							for (; i1nq < 8.0 + (k1kz * 4.0); i1nq++) {
								double a1nr = (i1nq / (8.0 + (k1kz * 4.0))) * Kit.TAU + (dt1l5 * 2.0);
								double h1ns = (1.2 + (k1kz * 0.5)) * S1l3;
								{
									double j1nt = 0.0;
									for (; j1nt < 6.0; j1nt++) {
										double u1nu = j1nt / 6.0;
										double r1nv = (0.6 + ((u1nu * (1.4 + (k1kz * 0.35))) * J.out(Kit.seg(dt1l5, 0.0, 0.3)))) * S1l3;
										Kit.mote(g1kw, Math.cos(a1nr) * r1nv, Math.sin((u1nu * Kit.PI) * 0.75) * h1ns, Kit.AIM.n(1.0) + (Math.sin(a1nr) * r1nv), 0.34 * (1.0 - (u1nu * 0.5)), Kit.hue(R1l2, u1nu * 0.8), pl1np, (Mat) null);
									}
								}
							}
						}
					}
				}
				if (dt1l5 < 0.8) {
					Arr q267 = Arr.of(0.0, 0.13, 0.26).slice(0.0, 1.0 + ((k1kz > 0.0) ? 1.0 : 0.0) + ((k1kz > 2.0) ? 1.0 : 0.0));
					for (int i268 = 0; i268 < q267.size(); i268++) {
						double q1nw = q267.n(i268);
						if (dt1l5 > q1nw) {
							Kit.ring(g1kw, 0.0, Kit.AIM.n(1.0), (J.out((dt1l5 - q1nw) / 0.8) * (2.8 + (k1kz * 1.3))) * J.SZ, 28.0 + (k1kz * 8.0), 0.2, R1l2, dt1l5, 1.0 - (dt1l5 / 0.8), 0.06, 0.0, (J.t(q1nw) ? 4.0 : 0.0));
						}
					}
				}
				Kit.stain(g1kw, Mat.of("black"), 0.0, Kit.AIM.n(1.0), (1.4 + (k1kz * 0.5)) * S1l3, 0.7 * Kit.sm(dt1l5, 0.0, 0.1, 2.0, 2.8), 9.0, (Obj) null, Double.NaN);
				{
					double i1nx = 0.0;
					for (; i1nx < Kit.nn(18.0 + (k1kz * 14.0)); i1nx++) {
						double v1ny = (dt1l5 * 0.35 + J.rnd(i1nx)) % 1.0;
						double a1nz = J.rnd(i1nx + 3.0) * Kit.TAU;
						double r1o0 = ((1.0 + (k1kz * 0.7)) * J.rnd(i1nx + 8.0)) * 2.0;
						Kit.mote(g1kw, Math.cos(a1nz) * r1o0, 0.1 + (v1ny * 3.4), Kit.AIM.n(1.0) + (Math.sin(a1nz) * r1o0), 0.12 * (1.0 - v1ny), Kit.hue(R1l2, 0.2 + (v1ny * 0.8)), 1.0 - Kit.seg(dt1l5, 1.8, 2.7), (Mat) null);
					}
				}
				if ((k1kz == 3.0 && dt1l5 > 0.95)) {
					double a1o1 = Kit.xc(1.0);
					double q1o2 = J.back(Kit.seg(dt1l5, 1.0, 1.25));
					double hp1o3 = Math.abs(Math.sin((Kit.seg(dt1l5, 1.25, 1.85) * Kit.PI) * 2.0)) * 0.35;
					double go1o4 = J.io(Kit.seg(dt1l5, 2.0, 2.75));
					Arr p1o5 = Arr.of(Kit.lerp(0.0, 0.45, go1o4), 0.32 + hp1o3 + (Math.sin(go1o4 * Kit.PI) * 1.6) + (go1o4 * 2.0), Kit.lerp(Kit.AIM.n(1.0), CZ - 1.4, go1o4));
					if ((a1o1 > 0.3 && dt1l5 < 2.75)) {
						Kit.smallFlame(g1kw, 0.0, 0.0, Kit.AIM.n(1.0), 0.3 * (1.0 - go1o4), t1kx, 3.0, 1.0, R1l2);
						g1kw.push().t(p1o5.n(0.0), p1o5.n(1.0), p1o5.n(2.0)).ry((go1o4 > 0.0 ? 0.0 : Math.sin(dt1l5 * 5.0) * 0.5)).sc(0.62 * q1o2);
						g1kw.b(Mat.of("mote"), 0.0, 0.0, 0.0, 0.62, 0.56, 0.6, J.look(Kit.hue(R1l2, 0.15), 1.0, 1.0)).b(Mat.of("mote"), 0.0, 0.44, 0.12, 0.44, 0.4, 0.4, J.look(Kit.hue(R1l2, 0.02), 1.0, 1.0)).b(Mat.of("mote"), 0.0, 0.42, 0.38, 0.14, 0.1, 0.16, J.look(Kit.hue(R1l2, 0.5), 1.0, 1.0));
						Arr q269 = Arr.of(-1.0, 1.0);
						for (int i270 = 0; i270 < q269.size(); i270++) {
							double w1o6 = q269.n(i270);
							g1kw.b(Mat.of("mote"), w1o6 * 0.16, 0.5, 0.33, 0.08, 0.1, 0.05, J.look(Arr.of(0.2, 0.07, 0.06), 1.0, 1.0)).push().t(w1o6 * 0.32, 0.06, 0.0).rz(w1o6 * (0.3 + ((Math.sin(t1kx * 34.0) * 0.6) * ((hp1o3 > 0.05 || go1o4 > 0.0) ? 1.0 : 0.1)))).b(Mat.of("mote"), w1o6 * 0.12, 0.0, -0.04, 0.3, 0.08, 0.36, J.look(Kit.hue(R1l2, 0.35), 1.0, 1.0)).pop();
						}
						g1kw.b(Mat.of("mote"), 0.0, 0.72, 0.05, 0.08, 0.18, 0.08, J.look(Kit.hue(R1l2, 0.4), 1.0, 1.0));
						g1kw.d--;
					}
				}
			}
			double up1o7 = J.back(Kit.seg(t1kx, 0.02, 0.45));
			double th1o8 = J.back(Kit.seg(t1kx, TH - 0.1, TH + 0.3));
			double dn1o9 = J.in2(Kit.seg(t1kx, TF - 0.15, TF));
			double rc1oa = J.io(Kit.seg(t1kx, 4.9, 5.4));
			return null;
		}));
	}
}
