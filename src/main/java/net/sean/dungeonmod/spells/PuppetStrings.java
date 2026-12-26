package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class PuppetStrings {
	static final double CZ = 5.6;
	static final Arr N = Arr.of(1.0, 2.0, 3.0, 5.0);
	static final double TA = 0.75;
	static final double TL = 1.05;
	static final double TF = 2.7;
	static final double UP = 6.6;

	private PuppetStrings() {
	}

	static double lift(double i19l, double k19k) {
		return (1.1 + (k19k * 0.22) + (J.rnd(i19l) * 0.3)) * Math.sqrt(J.SZ);
	}

	static Obj pos(double i19m, double t19n, double k19o, Arr F19p, Obj o19q) {
		Arr f19r = ((Arr) (F19p.at(i19m)));
		double u19s = J.back(Kit.seg(t19n, TL + (i19m * 0.05), TL + 0.35 + (i19m * 0.05)), 1.2);
		double h19t = lift(i19m, k19o) * u19s;
		double jx19u = ((t19n > TL + 0.3 && t19n < TF) ? Math.sin(Math.floor(t19n * 5.0 + i19m) * 2.3) : 0.0);
		double fin19v = t19n - TF;
		Obj r19w = J.obj("x", (Object) (f19r.n(0.0)), "y", (Object) h19t, "z", (Object) (f19r.n(1.0)), "yaw", (Object) (Kit.PI + ((Math.sin(t19n * 4.0 + i19m) * 0.5) * u19s)), "roll", (Object) ((jx19u * 0.35) * u19s), "tilt", (Object) ((Math.cos(Math.floor(t19n * 5.0 + i19m) * 1.7) * 0.25) * u19s));
		if (J.same(((String) (o19q.get("act"))), "spin")) {
			J.set(r19w, "yaw", (Object) (J.num(J.idx(r19w, "yaw")) + ((J.io(Kit.seg(t19n, 1.5, TF)) * Kit.TAU) * 3.0)));
		}
		if (J.same(((String) (o19q.get("act"))), "clash")) {
			double q19x = J.in_(Kit.seg(t19n, TF - 0.18, TF));
			double a19y = (i19m / N.n(k19o)) * Kit.TAU;
			double e19z = J.io(Kit.seg(t19n, 1.6, 2.4)) * 0.5;
			J.set(r19w, "x", (Object) (Kit.lerp(r19w.n("x") + (Math.cos(a19y) * e19z), Kit.AIM.n(0.0) + (Math.cos(a19y) * 0.42), q19x)));
			J.set(r19w, "z", (Object) (Kit.lerp(r19w.n("z") + (Math.sin(a19y) * e19z), Kit.AIM.n(1.0) + (Math.sin(a19y) * 0.42), q19x)));
		}
		if ((fin19v > -0.22 && !J.same(((String) (o19q.get("act"))), "clash"))) {
			J.set(r19w, "y", (Object) (h19t + (0.5 * Math.sin((Kit.seg(fin19v, -0.22, 0.0) * Kit.PI) / 2.0))));
		}
		if (fin19v > 0.0) {
			double d1a0 = Kit.c01(fin19v / 0.13);
			J.set(r19w, "y", (Object) (J.num(J.idx(r19w, "y")) * (1.0 - (d1a0 * d1a0))));
			J.set(r19w, "roll", (Object) (J.num(J.idx(r19w, "roll")) * (1.0 - d1a0)));
			J.set(r19w, "tilt", (Object) (J.num(J.idx(r19w, "tilt")) * (1.0 - d1a0)));
			if (d1a0 >= 1.0) {
				double w1a1 = fin19v - 0.13;
				J.set(r19w, "y", (Object) (Math.max(0.0, 0.5 * Math.sin(Kit.c01(w1a1 / 0.28) * Kit.PI))));
				J.set(r19w, "roll", (Object) ((Math.sin(w1a1 * 14.0) * Math.exp((-w1a1) * 5.0)) * 0.3));
				J.set(r19w, "sy", (Object) ((w1a1 < 0.1 ? 0.78 : 1.0)));
				if (w1a1 < 0.07) {
					J.set(r19w, "w", (Object) (0.85));
				} else if (w1a1 < 0.28) {
					J.set(r19w, "k", J.HURT);
				}
			}
		}
		return r19w;
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "puppet-strings", "slot", "G", "dur", (Object) (4.0), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "act", "label", "The show", "list", Arr.all(Arr.all("slam", "Dance and slam"), Arr.all("spin", "Spin"), Arr.all("clash", "Crash together"))), J.obj("id", "hold", "label", "Threads", "list", Arr.all(Arr.all("taut", "Straight"), Arr.all("wave", "Wavy"), Arr.all("web", "Web")))), "cast", (Fn) a204 -> {
			Cuboids g1a2 = ((Cuboids) (J.arg(a204, 0)));
			double t1a3 = J.dbl(a204, 1);
			Obj env1a4 = ((Obj) (J.arg(a204, 2)));
			double k1a5 = J.dbl(a204, 3);
			Obj o1a6 = ((Obj) (J.arg(a204, 4)));
			Arr F1a7 = ((Arr) (J.arg(a204, 5)));
			Arr R1a8 = Kit.pal("dark");
			double n1a9 = N.n(k1a5);
			double fin1aa = t1a3 - TF;
			double down1ab = J.in2(Kit.seg(t1a3, 0.25, TA));
			double snapd1ac = t1a3 - (TF + 0.02);
			Arr knot1ad = Arr.of(0.0, UP, Kit.AIM.n(1.0));
			if (k1a5 > 0.0) {
			}
			Arr hand1ae = Arr.of(-0.35, 1.75, CZ - 0.75);
			Fn wob1ah = (Fn) a193 -> {
				double u1af = J.dbl(a193, 0);
				double s1ag = J.dbl(a193, 1);
				return (Object) ((J.same(((String) (o1a6.get("hold"))), "wave") ? (Math.sin(u1af * 14.0 - (t1a3 * 9.0) + s1ag) * 0.14) * Math.sin(u1af * Kit.PI) : (Math.sin(u1af * 5.0 - (t1a3 * 5.0) + s1ag) * 0.03) * Math.sin(u1af * Kit.PI)));
			};
			Fn thread1at = (Fn) a195 -> {
				Arr A1ai = ((Arr) (J.arg(a195, 0)));
				Arr B1aj = ((Arr) (J.arg(a195, 1)));
				double w1ak = J.dbl(a195, 2);
				double c1al = J.dbl(a195, 3);
				double s1am = J.dbl(a195, 4);
				double r194 = J.dbl(a195, 5);
				double q1an = Double.isNaN(r194) ? 1.0 : r194;
				double m1ao = Math.max(4.0, Math.floor(J.hypot(B1aj.n(0.0) - A1ai.n(0.0), B1aj.n(1.0) - A1ai.n(1.0), B1aj.n(2.0) - A1ai.n(2.0)) * (J.same(((String) (o1a6.get("hold"))), "wave") ? 2.4 : 1.2) + .5));
				Arr p1ap = A1ai;
				{
					double j1aq = 1.0;
					for (; j1aq <= m1ao; j1aq++) {
						double u1ar = j1aq / m1ao;
						if (u1ar > q1an) {
							break;
						}
						Arr e1as = Arr.of(Kit.lerp(A1ai.n(0.0), B1aj.n(0.0), u1ar) + J.num(J.call(wob1ah, (Object) u1ar, (Object) s1am)), Kit.lerp(A1ai.n(1.0), B1aj.n(1.0), u1ar), Kit.lerp(A1ai.n(2.0), B1aj.n(2.0), u1ar) + J.num(J.call(wob1ah, (Object) u1ar, (Object) (s1am + 2.0))));
						Kit.glowRod(g1a2, p1ap, e1as, w1ak, R1a8, 0.1 + ((((u1ar * 3.0 - (t1a3 * 1.4) + s1am) % 1.0 + 1.0) % 1.0) * 0.45), c1al);
						p1ap = e1as;
					}
				}
				return null;
			};
			double live1au = (snapd1ac < 0.0 ? 1.0 : 0.0);
			Arr lite1av = Arr.all(Arr.of(0.82, 1.28), Arr.of(-0.82, 1.28), Arr.of(0.0, 2.1), Arr.of(0.3, 0.5), Arr.of(-0.3, 0.5)).slice(0.0, 2.0 + k1a5);
			if ((t1a3 > 0.15 && J.t(live1au))) {
				J.call(thread1at, Arr.of(hand1ae.n(0.0), hand1ae.n(1.0), hand1ae.n(2.0)), knot1ad, (Object) (0.06), (Object) (0.8), (Object) (9.0), (Object) (Kit.seg(t1a3, 0.1, 0.35)));
			}
			{
				double i1aw = 0.0;
				for (; i1aw < n1a9; i1aw++) {
					double i1aw_ = i1aw;
					Obj p1ax = pos(i1aw_, t1a3, k1a5, F1a7, o1a6);
					double ca1ay = Math.cos(p1ax.n("yaw"));
					double sa1az = Math.sin(p1ax.n("yaw"));
					Arr top1b0 = Arr.of(Kit.lerp(p1ax.n("x"), 0.0, 0.45), UP - ((i1aw_ % 2.0) * 0.25), Kit.lerp(p1ax.n("z"), Kit.AIM.n(1.0), 0.45));
					lite1av.forEach((Fn) a197 -> {
				Arr q196 = (Arr) (J.arg(a197, 0));
				double x1b1 = q196.n(0);
				double y1b2 = q196.n(1);
				double j1b3 = J.dbl(a197, 1);
				Arr at1b4 = Arr.of(p1ax.n("x") + (x1b1 * ca1ay), p1ax.n("y") + y1b2 - ((p1ax.n("roll") * x1b1) * 0.6), p1ax.n("z") - (x1b1 * sa1az));
				Arr T01b5 = Arr.of(top1b0.n(0.0) + (x1b1 * 0.3), top1b0.n(1.0), top1b0.n(2.0));
				if ((t1a3 > 0.25 && J.t(live1au))) {
					J.call(thread1at, T01b5, Arr.of(Kit.lerp(T01b5.n(0.0), at1b4.n(0.0), down1ab), Kit.lerp(T01b5.n(1.0), at1b4.n(1.0), down1ab), Kit.lerp(T01b5.n(2.0), at1b4.n(2.0), down1ab)), (Object) (0.06 + (k1a5 * 0.008)), (Object) (0.95), (Object) (i1aw_ * 3.0 + j1b3));
					if ((down1ab >= 1.0 && k1a5 > 0.0)) {
						Kit.mote(g1a2, at1b4.n(0.0), at1b4.n(1.0), at1b4.n(2.0), 0.17, Kit.hue(R1a8, 0.05 + (0.2 * (Math.floor(t1a3 * 8.0 + j1b3) % 2.0))), Double.NaN, (Mat) null);
					}
				}
				if ((snapd1ac > 0.0 && snapd1ac < 0.6)) {
					{
						double q1b6 = 0.0;
						for (; q1b6 < 7.0; q1b6++) {
							double v1b7 = q1b6 / 7.0;
							double h1b8 = Kit.lerp(at1b4.n(1.0) + 0.4, T01b5.n(1.0), v1b7);
							Kit.mote(g1a2, Kit.lerp(at1b4.n(0.0), T01b5.n(0.0), v1b7) + (((Math.sin(q1b6 * 2.0 + (snapd1ac * 14.0)) * 0.3) * snapd1ac) * 2.0), h1b8 + (snapd1ac * (1.0 + v1b7)), Kit.lerp(at1b4.n(2.0), T01b5.n(2.0), v1b7) + (((Math.cos(q1b6 * 2.0 + (snapd1ac * 14.0)) * 0.3) * snapd1ac) * 2.0), 0.12 * (1.0 - (snapd1ac / 0.6)), Kit.hue(R1a8, 0.2 + snapd1ac), Double.NaN, (Mat) null);
						}
					}
				}
				return null;
			});
					if ((J.t(live1au) && t1a3 > 0.3)) {
						Kit.glowRod(g1a2, Arr.of(top1b0.n(0.0) - 0.4, top1b0.n(1.0), top1b0.n(2.0)), Arr.of(top1b0.n(0.0) + 0.4, top1b0.n(1.0), top1b0.n(2.0)), 0.1, R1a8, 0.15, Double.NaN);
						J.call(thread1at, top1b0, knot1ad, (Object) (0.06), (Object) (0.8), (Object) i1aw_, (Object) (1.0));
					}
					if (((J.same(((String) (o1a6.get("hold"))), "web") && down1ab >= 1.0) && J.t(live1au))) {
						Obj q1b9 = pos((i1aw_ + 1.0) % n1a9, t1a3, k1a5, F1a7, o1a6);
						if (n1a9 > 1.0) {
							Arr q198 = Arr.of(0.6, 1.3, 2.0);
							for (int i199 = 0; i199 < q198.size(); i199++) {
								double y1ba = q198.n(i199);
								J.call(thread1at, Arr.of(p1ax.n("x"), p1ax.n("y") + y1ba, p1ax.n("z")), Arr.of(q1b9.n("x"), q1b9.n("y") + y1ba, q1b9.n("z")), (Object) (0.055), (Object) (0.7), (Object) (i1aw_ + y1ba));
							}
						}
						{
							double j1bb = 0.0;
							for (; j1bb < 8.0; j1bb++) {
								double a1bc = (j1bb / 8.0) * Kit.TAU;
								double b1bd = ((j1bb + 1.0) / 8.0) * Kit.TAU;
								double y1be = p1ax.n("y") + 1.1;
								Kit.glowRod(g1a2, Arr.of(p1ax.n("x") + (Math.cos(a1bc) * 0.7), y1be + (Math.sin(a1bc) * 0.8), p1ax.n("z") + 0.1), Arr.of(p1ax.n("x") + (Math.cos(b1bd) * 0.7), y1be + (Math.sin(b1bd) * 0.8), p1ax.n("z") + 0.1), 0.06, R1a8, 0.35, 0.7);
							}
						}
					}
					double sh1bf = Kit.sm(t1a3, TA, TL + 0.3, TF + 0.5, TF + 1.0);
					if (sh1bf > 0.0) {
						Kit.stain(g1a2, Mat.of("mote"), p1ax.n("x"), p1ax.n("z"), (0.7 + (k1a5 * 0.12)) * sh1bf, 0.8 * sh1bf, i1aw_ * 7.0, J.obj("k", Kit.hue(R1a8, 0.9), "g", (Object) (0.5)), 0.02);
						if ((k1a5 > 1.0 && J.t(live1au))) {
							{
								double j1bg = 0.0;
								for (; j1bg < 7.0; j1bg++) {
									double v1bh = (t1a3 * 0.8 + (j1bg / 7.0)) % 1.0;
									double a1bi = v1bh * 6.0 + (j1bg * 2.4);
									Kit.mote(g1a2, p1ax.n("x") + (Math.cos(a1bi) * (0.9 - (v1bh * 0.5))), 0.06 + (v1bh * p1ax.n("y")), p1ax.n("z") + (Math.sin(a1bi) * (0.9 - (v1bh * 0.5))), 0.13 * (1.0 - v1bh), Kit.hue(R1a8, 0.3 + (v1bh * 0.6)), Double.NaN, (Mat) null);
								}
							}
						}
					}
					double dt1bj = fin1aa - 0.13;
					if (dt1bj > 0.0) {
						Kit.burst(g1a2, p1ax.n("x"), 0.2, p1ax.n("z"), dt1bj, 0.45, 9.0 + (k1a5 * 5.0), 1.0 + (k1a5 * 0.25), 0.17, R1a8, i1aw_ * 21.0, 0.4);
						if (dt1bj < 0.5) {
							Kit.ring(g1a2, p1ax.n("x"), p1ax.n("z"), (J.out(dt1bj / 0.5) * (1.0 + (k1a5 * 0.3))) * J.SZ, 14.0 + (k1a5 * 3.0), 0.12, R1a8, dt1bj, Kit.snap(1.0 - (dt1bj / 0.5), 8.0), Double.NaN, Double.NaN, Double.NaN);
						}
						{
							double j1bk = 0.0;
							for (; j1bk < 3.0 + k1a5; j1bk++) {
								Kit.chunk(g1a2, Mat.of("stone"), 0.14, 0.11, 0.14, p1ax.n("x"), 0.1, p1ax.n("z"), Kit.rr(j1bk + (i1aw_ * 5.0), -2.4, 2.4), Kit.rr(j1bk, 1.8, 3.8), Kit.rr(j1bk + 3.0, -2.4, 2.4), dt1bj, 40.0 + (i1aw_ * 8.0) + j1bk, 0.6, (Obj) null);
							}
						}
					}
				}
			}
			if ((J.t(live1au) && t1a3 > 0.2)) {
				double s1bl = 0.24 + (0.05 * Math.sin(t1a3 * 12.0));
				Arr q200 = Arr.of(0.0, Kit.PI / 4.0);
				for (int i201 = 0; i201 < q200.size(); i201++) {
					double q1bm = q200.n(i201);
					g1a2.push().t(knot1ad.n(0.0), knot1ad.n(1.0), knot1ad.n(2.0)).ry(t1a3 * 2.0 + q1bm).rz(q1bm).box(Mat.of("mote"), s1bl * 1.5, s1bl, s1bl, J.look(Kit.hue(R1a8, 0.05), 1.0, 1.0)).pop();
				}
				if (k1a5 > 1.0) {
					{
						double i1bn = 0.0;
						for (; i1bn < 12.0 + (k1a5 * 8.0); i1bn++) {
							double a1bo = (i1bn / (12.0 + (k1a5 * 8.0))) * Kit.TAU + (t1a3 * 1.6);
							double r1bp = ((0.9 + (k1a5 * 0.5)) * J.SZ) * J.out(Kit.seg(t1a3, 0.3, 0.9));
							Kit.mote(g1a2, Math.cos(a1bo) * r1bp, UP + (Math.sin(a1bo * 3.0 + (t1a3 * 4.0)) * 0.15), Kit.AIM.n(1.0) + (Math.sin(a1bo) * r1bp), 0.14 + (i1bn % 4.0 == 0.0 ? 0.08 : 0.0), Kit.hue(R1a8, (i1bn % 4.0) * 0.15), Double.NaN, (Mat) null);
							if ((k1a5 == 3.0 && i1bn % 3.0 == 0.0)) {
								Kit.mote(g1a2, Math.cos(a1bo) * r1bp, UP + 0.35, Kit.AIM.n(1.0) + (Math.sin(a1bo) * r1bp), 0.14, Kit.hue(R1a8, 0.1), Double.NaN, (Mat) null);
							}
						}
					}
				}
			}
			double dt1bq = fin1aa - 0.13;
			if (((k1a5 == 3.0 && dt1bq > 0.0) && dt1bq < 0.7)) {
				Arr q202 = Arr.of(0.0, 0.13);
				for (int i203 = 0; i203 < q202.size(); i203++) {
					double q1br = q202.n(i203);
					if (dt1bq > q1br) {
						Kit.ring(g1a2, 0.0, Kit.AIM.n(1.0), (J.out((dt1bq - q1br) / 0.7) * 4.3) * J.SZ, 36.0, 0.16, R1a8, dt1bq, Kit.snap(1.0 - (dt1bq / 0.7), 8.0), 0.05, 0.0, (J.t(q1br) ? 4.0 : 0.0));
					}
				}
			}
			double up1bs = J.back(Kit.seg(t1a3, 0.02, 0.3));
			double li1bt = J.back(Kit.seg(t1a3, TL - 0.1, TL + 0.25));
			double jig1bu = ((t1a3 > 1.4 && t1a3 < TF - 0.2) ? Math.sin(Math.floor(t1a3 * 5.0) * 2.3) * 0.3 : 0.0);
			double yk1bv = J.in2(Kit.seg(t1a3, TF - 0.1, TF + 0.08));
			double rc1bw = J.io(Kit.seg(t1a3, 3.2, 3.6));
			return null;
		}));
	}
}
