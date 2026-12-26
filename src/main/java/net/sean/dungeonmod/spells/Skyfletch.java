package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Skyfletch {
	static final double CZ = 6.0;
	static final Arr CLUSTER = Arr.all(Arr.of(0.0, 0.0), Arr.of(0.95, 0.55), Arr.of(-0.9, 0.5), Arr.of(0.5, -1.0), Arr.of(-0.65, -0.95), Arr.of(1.7, -0.5), Arr.of(-1.75, -0.3), Arr.of(0.1, 1.5), Arr.of(-1.2, 1.4), Arr.of(1.35, 1.45));
	static final Arr N = Arr.of(1.0, 3.0, 6.0, 10.0);
	static final Arr RAD = Arr.of(0.7, 1.4, 2.0, 2.6);
	static final double BIG = 2.0;

	private Skyfletch() {
	}

	static double land(double iqi) {
		return 1.12 + (iqi * 0.075);
	}

	static Arr spots(Obj oqj, double kqk) {
		return (J.same(((String) (oqj.get("rain"))), "ring") ? J.from(J.obj("length", (Object) (10.0)), (Fn) a91 -> {
			Object _ql = J.arg(a91, 0);
			double iqm = J.dbl(a91, 1);
			double nqn = N.n(kqk);
			double aqo = (iqm / nqn) * Kit.TAU;
			return (nqn == 1.0 ? Arr.of(0.0, 0.0) : Arr.of((Math.sin(aqo) * RAD.n(kqk)) * 0.8, ((-Math.cos(aqo)) * RAD.n(kqk)) * 0.8));
		}) : (J.same(((String) (oqj.get("rain"))), "line") ? J.from(J.obj("length", (Object) (10.0)), (Fn) a92 -> {
			Object _qp = J.arg(a92, 0);
			double iqq = J.dbl(a92, 1);
			return Arr.of((J.rnd(iqq) - 0.5) * 0.5, 2.0 - (iqq * (4.4 / Math.max(3.0, N.n(kqk)))));
		}) : CLUSTER)).map((Fn) a93 -> {
			Arr pqr = ((Arr) (J.arg(a93, 0)));
			return Arr.of(pqr.n(0.0) * J.SZ, pqr.n(1.0) * J.SZ);
		});
	}

	static void arrow(Cuboids gqs, double Lqt, double cqu) {
		gqs.b(Mat.of("ashY"), 0.0, Lqt * 0.5, 0.0, 0.11, Lqt, 0.11, J.look(null, cqu, 0.0)).b(Mat.of("iron"), 0.0, 0.1, 0.0, 0.24, 0.24, 0.1, J.look(null, cqu, 0.0)).b(Mat.of("iron"), 0.0, 0.1, 0.0, 0.1, 0.24, 0.24, J.look(null, cqu, 0.0)).b(Mat.of("feather"), 0.0, Lqt * 0.85, 0.0, 0.36, 0.42, 0.05, J.look(null, cqu, 0.0)).b(Mat.of("feather"), 0.0, Lqt * 0.85, 0.0, 0.05, 0.42, 0.36, J.look(null, cqu, 0.0));
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "skyfletch", "icon", "skyfletch", "slot", "Right click", "dur", (Object) (3.4), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "rain", "label", "Arrows land in", "list", Arr.all(Arr.all("cluster", "Cluster"), Arr.all("ring", "Ring"), Arr.all("line", "Line")))), "hits", (Fn) a95 -> {
			double kqv = J.dbl(a95, 0);
			Arr Fqw = ((Arr) (J.arg(a95, 1)));
			Obj oqx = ((Obj) (J.arg(a95, 2)));
			return Fqw.map((Fn) a94 -> {
				Arr fqy = ((Arr) (J.arg(a94, 0)));
				Arr hqz = new Arr();
				Arr SPOTr0 = spots(oqx, kqv);
				{
					double ir1 = 0.0;
					for (; ir1 < N.n(kqv); ir1++) {
						if (J.hypot(fqy.n(0.0) - (((Arr) (SPOTr0.at(ir1))).n(0.0)), fqy.n(1.0) - Kit.AIM.n(1.0) - (((Arr) (SPOTr0.at(ir1))).n(1.0)) + 0.3) < 0.95) {
							hqz.push((Object) (land(ir1)));
						}
					}
				}
				if ((kqv == 3.0 && J.hypot(fqy.n(0.0), fqy.n(1.0) - Kit.AIM.n(1.0)) < 2.6)) {
					hqz.push((Object) BIG);
				}
				return hqz;
			});
		}, "cast", (Fn) a104 -> {
			Cuboids gr2 = ((Cuboids) (J.arg(a104, 0)));
			double tr3 = J.dbl(a104, 1);
			Obj envr4 = ((Obj) (J.arg(a104, 2)));
			double kr5 = J.dbl(a104, 3);
			Obj or6 = ((Obj) (J.arg(a104, 4)));
			Arr Fr7 = ((Arr) (J.arg(a104, 5)));
			double Xr8 = Kit.AIM.n(0.0);
			double Zr9 = Kit.AIM.n(1.0);
			Arr Rra = Kit.pal("wind");
			Arr SPOTrb = spots(or6, kr5);
			double radrc = RAD.n(kr5) * J.SZ;
			if ((tr3 > 0.4 && tr3 < 0.95)) {
				Kit.comet(gr2, (Fn) a96 -> {
				double qrd = J.dbl(a96, 0);
				return Arr.of(Math.sin(qrd * 30.0) * 0.12, 2.3 + ((qrd - 0.4) * 34.0), CZ - 0.5 - ((qrd - 0.4) * 7.0));
			}, tr3, 10.0 + (kr5 * 3.0), 0.012, 0.2, Rra, J.obj("from", (Object) (0.4), "fray", (Object) (0.1)));
			}
			Kit.burst(gr2, 0.0, 2.3, CZ - 0.5, tr3 - 0.4, 0.25, 5.0 + (kr5 * 2.0), 0.5, 0.13, Rra, 9.0, Double.NaN);
			if ((tr3 > 0.6 && tr3 < 1.5 + (kr5 * 0.25))) {
				double ere = J.back(Kit.seg(tr3, 0.6, 0.85));
				double crf = 0.85 * (1.0 - Kit.seg(tr3, 1.2 + (kr5 * 0.25), 1.5 + (kr5 * 0.25)));
				double rrg = radrc * ere;
				Kit.ring(gr2, Xr8, Zr9, rrg, 12.0 + (kr5 * 6.0), 0.1, Rra, 0.1, crf, 0.04, tr3 * 1.6, 3.0);
				{
					double irh = 0.0;
					for (; irh < 4.0; irh++) {
						double ari = (irh * Kit.PI) / 2.0 + (tr3 * 1.6);
						gr2.push().t(Xr8 + ((Math.cos(ari) * rrg) * 0.62), 0.04, Zr9 + ((Math.sin(ari) * rrg) * 0.62)).ry(-ari).box(Mat.of("mote"), 0.3, 0.05, 0.1, J.look(((Arr) (Rra.at(0.0))), crf, 0.9));
						gr2.d--;
					}
				}
			}
			{
				double irj = 0.0;
				for (; irj < N.n(kr5); irj++) {
					double Lrk = land(irj);
					double xrl = Xr8 + (((Arr) (SPOTrb.at(irj))).n(0.0));
					double zrm = Zr9 + (((Arr) (SPOTrb.at(irj))).n(1.0));
					double lenrn = 1.5 + (J.rnd(irj) * 0.3);
					double uro = Kit.seg(tr3, Lrk - 0.14, Lrk);
					if (uro <= 0.0) {
						continue;
					}
					double crp = 1.0 - Kit.seg(tr3, 2.35 + (irj * 0.04), 2.75 + (irj * 0.04));
					gr2.push().t(xrl, -0.25 + ((1.0 - uro) * 11.0), zrm).rx(0.16 + (J.rnd(irj) * 0.1)).rz((J.rnd(irj + 5.0) - 0.5) * 0.25 + (((Math.sin((tr3 - Lrk) * 60.0) * 0.08) * Math.exp((-Math.max(0.0, tr3 - Lrk)) * 9.0)) * ((tr3 > Lrk) ? 1.0 : 0.0)));
					arrow(gr2, lenrn, crp);
					if (tr3 < Lrk + 0.02) {
						{
							double jrq = 0.0;
							for (; jrq < 4.0; jrq++) {
								gr2.b(Mat.of("mote"), (J.rnd(jrq + irj) - 0.5) * 0.3, lenrn + 0.6 + (jrq * 0.8), (J.rnd(jrq + irj + 3.0) - 0.5) * 0.3, 0.08, 0.7, 0.08, J.look(((Arr) (Rra.at(1.0 + ((double) ((int) (jrq) >> (int) (1.0)))))), 0.8 - (jrq * 0.15), 0.9));
							}
						}
					}
					gr2.d--;
					double dtrr = tr3 - Lrk;
					Kit.burst(gr2, xrl, 0.15, zrm, dtrr, 0.35, 5.0 + kr5, 0.55, 0.13, Rra, irj * 13.0, 0.15);
					if (((kr5 > 0.0 && dtrr > 0.0) && dtrr < 0.35)) {
						Kit.ring(gr2, xrl, zrm, 0.2 + (J.out(dtrr / 0.35) * 0.8), 10.0, 0.09, Rra, dtrr, 0.8 * (1.0 - (dtrr / 0.35)), Double.NaN, Double.NaN, Double.NaN);
					}
					if (dtrr > 0.0) {
						{
							double jrs = 0.0;
							for (; jrs < 3.0; jrs++) {
								Kit.chunk(gr2, Mat.of("dirt"), 0.12, 0.1, 0.12, xrl, 0.1, zrm, Kit.rr(irj * 3.0 + jrs, -1.5, 1.5), Kit.rr(irj + jrs, 1.5, 3.0), Kit.rr(irj * 5.0 + jrs, -1.5, 1.5), dtrr, 90.0 + (irj * 3.0) + jrs, 0.6, (Obj) null);
							}
						}
					}
				}
			}
			if (((kr5 > 1.0 && tr3 > 1.3) && tr3 < 2.3)) {
				{
					double qrt = 0.0;
					for (; qrt < 2.0; qrt++) {
						double bru = qrt * Kit.PI;
						Kit.comet(gr2, (Fn) a97 -> {
				double wrv = J.dbl(a97, 0);
				double urw = Kit.c01((wrv - 1.3) / 0.8);
				double arx = bru + ((urw * Kit.TAU) * 1.2);
				return Arr.of(Xr8 + ((Math.cos(arx) * radrc) * (0.9 + (urw * 0.2))), 0.25 + (urw * 1.5), Zr9 + ((Math.sin(arx) * radrc) * (0.9 + (urw * 0.2))));
			}, tr3, 16.0, 0.018, 0.2, Rra, J.obj("from", (Object) (1.3), "to", (Object) (2.1), "fray", (Object) (0.08)));
					}
				}
			}
			if (kr5 == 3.0) {
				double ury = Kit.seg(tr3, BIG - 0.16, BIG);
				double dtrz = tr3 - BIG;
				if ((ury > 0.0 && dtrz < 0.85)) {
					double cs0 = 0.8 * (1.0 - Kit.seg(dtrz, 0.4, 0.85));
					double rises1 = Math.max(0.0, dtrz - 0.4) * 1.2;
					gr2.push().t(Xr8, -0.4 + ((1.0 - ury) * 16.0) + rises1, Zr9).sc(J.SZ);
					Fn oos3 = (Fn) a98 -> {
				double qs2 = J.dbl(a98, 0);
				return J.obj("k", ((Arr) (Rra.at(qs2))), "c", (Object) (Kit.snap(cs0, 8.0)), "g", (Object) (0.9));
			};
					double n0s4 = 11.0;
					{
						double is5 = 0.0;
						for (; is5 < n0s4; is5++) {
							gr2.b(Mat.of("mote"), 0.0, 1.2 + (is5 * 0.55), 0.0, 0.34, 0.47, 0.34, J.look(J.merge(((Obj) (J.call(oos3, (Object) ((is5 % 2.0) * 2.0)))), J.obj("c", (Object) (Kit.snap(Math.min(1.0, cs0 * 1.3), 8.0))))));
						}
					}
					Arr q99 = Arr.all(Arr.of(0.15, 0.4), Arr.of(0.45, 0.85), Arr.of(0.75, 1.3));
					for (int i100 = 0; i100 < q99.size(); i100++) {
						Arr q101 = (Arr) (q99.at(i100));
						double ys6 = q101.n(0);
						double ws7 = q101.n(1);
						gr2.b(Mat.of("mote"), 0.0, ys6, 0.0, ws7, 0.28, 0.3, J.look(((Obj) (J.call(oos3, (Object) (0.0)))))).b(Mat.of("mote"), 0.0, ys6, 0.0, 0.3, 0.28, ws7, J.look(((Obj) (J.call(oos3, (Object) (0.0))))));
					}
					{
						double qs8 = 0.0;
						for (; qs8 < 4.0; qs8++) {
							gr2.push().ry((qs8 * Kit.PI) / 2.0);
							{
								double is9 = 0.0;
								for (; is9 < 7.0; is9++) {
									gr2.push().t(0.15, 4.3 + (is9 * 0.38), 0.0).rz(0.55).b(Mat.of("mote"), 0.45 + (is9 * 0.03), 0.0, 0.0, 0.9 + (is9 * 0.06), 0.34, 0.1, J.look(((Obj) (J.call(oos3, (Object) (1.0 + (is9 % 3.0 == 2.0 ? 2.0 : 0.0))))))).pop();
								}
							}
							gr2.d--;
						}
					}
					gr2.d--;
				}
				if (dtrz > 0.0) {
					Kit.burst(gr2, Xr8, 0.4, Zr9, dtrz, 0.55, 26.0, 2.4, 0.22, Rra, 77.0, 0.5);
					if (dtrz < 0.6) {
						Arr q102 = Arr.of(0.0, 0.12);
						for (int i103 = 0; i103 < q102.size(); i103++) {
							double qsa = q102.n(i103);
							double vsb = J.out(Kit.c01((dtrz - qsa) / 0.48));
							if (dtrz > qsa) {
								Kit.ring(gr2, Xr8, Zr9, 0.4 + (vsb * 3.0), 26.0, 0.13, Rra, vsb * 0.7, Kit.snap(0.8 * (1.0 - vsb), 8.0), 0.06 + (qsa * 3.0), 0.0, 5.0);
							}
						}
					}
				}
				if ((tr3 > BIG - 0.1 && dtrz < 0.4)) {
				}
			}
			double drsc = J.out(Kit.seg(tr3, 0.0, 0.35));
			double relsd = Kit.seg(tr3, 0.4, 0.45);
			double rcse = J.io(Kit.seg(tr3, 0.8, 1.2));
			double pullsf = drsc * (1.0 - relsd);
			return null;
		}));
	}
}
