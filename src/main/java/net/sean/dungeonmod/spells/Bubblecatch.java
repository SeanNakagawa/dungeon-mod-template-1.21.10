package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Bubblecatch {
	static final double CZ = 5.6;
	static final Arr N = Arr.of(1.0, 2.0, 3.0, 5.0);
	static final double HGT = 1.25;

	private Bubblecatch() {
	}

	static double AR(double i1ob) {
		return 0.72 + (i1ob * 0.09);
	}

	static double TP(double i1oc) {
		return 2.7 + (i1oc * 0.09);
	}

	static Arr cen(double i1od, double t1oe, double k1of, Arr F1og, Obj o1oh) {
		Arr f1oi = ((Arr) (F1og.at(i1od)));
		double u1oj = J.io(Kit.seg(t1oe, 0.3 + (i1od * 0.05), AR(i1od)));
		double l1ok = J.io(Kit.seg(t1oe, AR(i1od), AR(i1od) + 0.7));
		double m1ol = (J.same(((String) (o1oh.get("go"))), "merge") ? J.io(Kit.seg(t1oe, 1.7, 2.5)) : 0.0);
		double x1om = Kit.lerp(0.45, f1oi.n(0.0), u1oj);
		double z1on = Kit.lerp(CZ - 1.4, f1oi.n(1.0), u1oj);
		double y1oo = Kit.lerp(2.4, 1.05, u1oj) + ((l1ok * HGT) * Math.sqrt(J.SZ)) + ((Math.sin(t1oe * 2.2 + (i1od * 2.0)) * 0.16) * l1ok);
		if ((J.same(((String) (o1oh.get("go"))), "bounce") && l1ok > 0.9)) {
			y1oo = 1.05 + (Math.abs(Math.sin((t1oe - AR(i1od)) * 4.2 + i1od)) * 1.5);
		}
		double a1op = (i1od / N.n(k1of)) * Kit.TAU + t1oe;
		return Arr.of(Kit.lerp(x1om, Math.cos(a1op) * 0.55, m1ol), Kit.lerp(y1oo, 2.3, m1ol), Kit.lerp(z1on, Kit.AIM.n(1.0) + (Math.sin(a1op) * 0.55), m1ol));
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "bubblecatch", "school", "water", "slot", "Right click", "dur", (Object) (4.0), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "skin", "label", "Bubble", "list", Arr.all(Arr.all("clear", "Clear"), Arr.all("fizzy", "Fizzy"), Arr.all("frost", "Frozen"))), J.obj("id", "go", "label", "Then they", "list", Arr.all(Arr.all("float", "Float"), Arr.all("bounce", "Bounce"), Arr.all("merge", "Join into one")))), "cast", (Fn) a274 -> {
			Cuboids g1oq = ((Cuboids) (J.arg(a274, 0)));
			double t1or = J.dbl(a274, 1);
			Obj env1os = ((Obj) (J.arg(a274, 2)));
			double k1ot = J.dbl(a274, 3);
			Obj o1ou = ((Obj) (J.arg(a274, 4)));
			Arr F1ov = ((Arr) (J.arg(a274, 5)));
			boolean fr1ow = J.same(((String) (o1ou.get("skin"))), "frost");
			Arr R1ox = Kit.pal((fr1ow ? "frost" : "water"));
			Arr P1oy = Kit.pal("rose");
			double S1oz = Math.sqrt(J.SZ);
			double one1p0 = (J.same(((String) (o1ou.get("go"))), "merge") ? J.io(Kit.seg(t1or, 2.1, 2.55)) : 0.0);
			Fn bub1pg = (Fn) a273 -> {
				Arr C1p1 = ((Arr) (J.arg(a273, 0)));
				double r1p2 = J.dbl(a273, 1);
				double i1p3 = J.dbl(a273, 2);
				double c1p4 = J.dbl(a273, 3);
				double n1p5 = J.dbl(a273, 4);
				double ic1p6 = (fr1ow ? Kit.seg(t1or, 1.3, 1.9) : 0.0);
				g1oq.push().t(C1p1.n(0.0), C1p1.n(1.0), C1p1.n(2.0));
				double wb1p7 = 1.0 + ((Math.sin(t1or * 7.0 + (i1p3 * 2.0)) * 0.035) * (1.0 - ic1p6));
				g1oq.sc(wb1p7, 2.0 - wb1p7, wb1p7);
				Kit.orb(g1oq, r1p2, n1p5, (Fn) a272 -> {
					double x1p8 = J.dbl(a272, 0);
					double y1p9 = J.dbl(a272, 1);
					double z1pa = J.dbl(a272, 2);
					double a1pb = J.dbl(a272, 3);
					double b1pc = J.dbl(a272, 4);
					double d1pd = J.dbl(a272, 5);
					double hi1pe = x1p8 * 0.62 + (y1p9 * 0.45) + (z1pa * 0.64);
					double sw1pf = Math.sin(y1p9 * 5.0 + (Math.atan2(z1pa, x1p8) * 2.0) + (t1or * 2.4) + i1p3);
					if ((hi1pe > 0.97 || ((hi1pe > 0.9 && hi1pe < 0.925) && y1p9 > x1p8))) {
						return J.obj("k", Arr.of(1.0, 1.0, 1.0), "c", (Object) c1p4, "g", (Object) (1.0));
					}
					if (hi1pe < -0.95) {
						return J.obj("k", Kit.hue(R1ox, 0.1), "c", (Object) (c1p4 * 0.7), "g", (Object) (1.0));
					}
					if ((ic1p6 > J.rnd(a1pb * 3.0 + (b1pc * 7.0) + (d1pd * 11.0)) && (a1pb * 2.0 + (b1pc * 3.0) + d1pd) % 5.0 == 0.0)) {
						return J.obj("k", Arr.of(1.0, 1.0, 1.0), "c", (Object) (0.9 * c1p4), "g", (Object) (1.0));
					}
					if (sw1pf > 0.72) {
						return J.obj("k", ((k1ot > 0.0 && (b1pc + i1p3) % 3.0 == 0.0) ? Kit.hue(P1oy, 0.35) : Kit.hue(R1ox, 0.22)), "c", (Object) (Kit.snap((0.5 + (ic1p6 * 0.2)) * c1p4, 8.0)), "g", (Object) (0.95));
					}
					return J.obj("k", Kit.hue(R1ox, 0.4), "c", (Object) (Kit.snap((0.17 + (ic1p6 * 0.22)) * c1p4, 8.0)), "g", (Object) (0.9));
				});
				g1oq.d--;
				return null;
			};
			{
				double i1ph = 0.0;
				for (; i1ph < N.n(k1ot); i1ph++) {
					double q1pi = t1or - TP(i1ph);
					Arr C1pj = cen(i1ph, t1or, k1ot, F1ov, o1ou);
					if (t1or < 0.3 + (i1ph * 0.05)) {
						continue;
					}
					double r1pk = Kit.lerp(0.25, 1.18 + (k1ot * 0.03), J.back(Kit.seg(t1or, AR(i1ph) - 0.1, AR(i1ph) + 0.22), 1.4)) * Kit.lerp(1.0, S1oz, 0.7);
					if (q1pi < 0.0) {
						if (one1p0 < 0.6) {
							J.call(bub1pg, C1pj, (Object) r1pk, (Object) i1ph, (Object) (1.0 - one1p0), (Object) ((r1pk > 0.7 ? 6.0 : 3.0)));
						}
						if ((J.same(((String) (o1ou.get("skin"))), "fizzy") || k1ot > 1.0)) {
							{
								double j1pl = 0.0;
								for (; j1pl < ((J.same(((String) (o1ou.get("skin"))), "fizzy") ? 10.0 : 4.0)); j1pl++) {
									double v1pm = (t1or * 0.7 + J.rnd(j1pl + (i1ph * 9.0))) % 1.0;
									double a1pn = J.rnd(j1pl + (i1ph * 5.0)) * Kit.TAU;
									double d1po = (J.same(((String) (o1ou.get("skin"))), "fizzy") ? 0.7 * J.rnd(j1pl + 2.0) : 1.35);
									Kit.mote(g1oq, C1pj.n(0.0) + ((Math.cos(a1pn + t1or) * d1po) * r1pk), C1pj.n(1.0) + (((v1pm * 2.0 - 1.0) * r1pk) * 0.85), C1pj.n(2.0) + ((Math.sin(a1pn + t1or) * d1po) * r1pk), 0.12, Kit.hue(R1ox, 0.05), 0.9, (Mat) null);
								}
							}
						}
						if ((k1ot == 3.0 && t1or > AR(i1ph) + 0.3)) {
							{
								double j1pp = 0.0;
								for (; j1pp < 2.0; j1pp++) {
									double a1pq = t1or * 2.6 + i1ph + (j1pp * Kit.PI);
									Arr p1pr = Arr.of(C1pj.n(0.0) + ((Math.cos(a1pq) * r1pk) * 0.68), C1pj.n(1.0) + (Math.sin(t1or * 2.0 + j1pp) * 0.3), C1pj.n(2.0) + ((Math.sin(a1pq) * r1pk) * 0.68));
									Arr G1ps = Kit.pal("gold");
									g1oq.push().t(p1pr.n(0.0), p1pr.n(1.0), p1pr.n(2.0)).ry(-a1pq);
									Kit.cell(g1oq, 0.0, 0.0, 0.0, 0.1, 0.14, 0.3, Kit.hue(G1ps, 0.25), 1.0, 1.0);
									Kit.cell(g1oq, Math.sin(t1or * 18.0) * 0.05, 0.0, -0.22, 0.05, 0.2, 0.14, Kit.hue(G1ps, 0.5), 1.0, 1.0);
									g1oq.d--;
								}
							}
						}
					} else {
						Kit.burst(g1oq, C1pj.n(0.0), C1pj.n(1.0), C1pj.n(2.0), q1pi, 0.4, 10.0 + (k1ot * 4.0), r1pk * 1.3, 0.16, R1ox, i1ph * 13.0, 0.2);
						{
							double j1pt = 0.0;
							for (; j1pt < Kit.nn(12.0 + (k1ot * 5.0)); j1pt++) {
								double a1pu = J.rnd(j1pt + (i1ph * 20.0)) * Kit.TAU;
								double h1pv = J.rnd(j1pt + 3.0) * 2.0 - 1.0;
								Kit.chunk(g1oq, (fr1ow ? Mat.of("ice") : Mat.of("mote")), 0.12, 0.12, 0.12, C1pj.n(0.0) + ((Math.cos(a1pu) * r1pk) * 0.9), C1pj.n(1.0) + ((h1pv * r1pk) * 0.8), C1pj.n(2.0) + ((Math.sin(a1pu) * r1pk) * 0.9), Math.cos(a1pu) * Kit.rr(j1pt, 0.5, 2.0), Kit.rr(j1pt + 1.0, -0.5, 2.0), Math.sin(a1pu) * Kit.rr(j1pt, 0.5, 2.0), q1pi, j1pt + (i1ph * 30.0), 0.4, J.obj("g", (Object) (0.7), "k", Kit.hue(R1ox, J.rnd(j1pt) * 0.5)));
							}
						}
						if (q1pi < 0.5) {
							Kit.ring(g1oq, C1pj.n(0.0), C1pj.n(2.0), 0.4 + (J.out(q1pi / 0.5) * 1.2), 16.0, 0.1, R1ox, q1pi, 1.0 - (q1pi / 0.5), 0.04, Double.NaN, Double.NaN);
						}
					}
				}
			}
			if ((one1p0 > 0.3 && t1or < TP(0.0))) {
				J.call(bub1pg, Arr.of(0.0, 2.3, Kit.AIM.n(1.0)), (Object) (((1.5 + (k1ot * 0.28)) * S1oz) * J.back(one1p0)), (Object) (7.0), (Object) (1.0), (Object) (8.0));
			}
			if (t1or < 0.9) {
				{
					double i1pw = 0.0;
					for (; i1pw < Kit.nn(8.0 + (k1ot * 5.0)); i1pw++) {
						double u1px = Kit.seg(t1or, 0.1 + (i1pw * 0.03), 0.5 + (i1pw * 0.03));
						if ((u1px > 0.0 && u1px < 1.0)) {
							Kit.mote(g1oq, 0.45 + ((Math.sin(i1pw * 2.0) * 0.4) * u1px), 2.4 + ((Math.cos(i1pw * 3.0) * 0.3) * u1px) + (u1px * 0.4), CZ - 1.4 - (u1px * 1.8), 0.16 * (1.0 - (u1px * 0.5)), Kit.hue(R1ox, 0.1 + (u1px * 0.3)), 0.8, (Mat) null);
						}
					}
				}
			}
			double up1py = J.back(Kit.seg(t1or, 0.0, 0.25));
			double bl1pz = Kit.sm(t1or, 0.2, 0.35, 0.9, 1.3);
			double pp1q0 = Kit.sm(t1or, 2.55, 2.7, 2.9, 3.3);
			return null;
		}));
	}
}
