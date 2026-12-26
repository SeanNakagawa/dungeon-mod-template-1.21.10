package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class HeavyWake {
	static final double CZ = 2.4;
	static final double T0 = 0.5;
	static final Arr DIST = Arr.of(1.6, 4.2, 6.2, 9.0);
	static final Arr HI = Arr.of(1.3, 1.8, 2.3, 3.7);

	private HeavyWake() {
	}

	static double far(double kor) {
		return DIST.n(kor) * J.SZ;
	}

	static double life(double kos) {
		return 0.22 + (far(kos) * 0.055);
	}

	static void crescent(Cuboids got, double Hou, double cov, Arr Row, Object seedlessox) {
		double noy = 11.0;
		{
			double ioz = 0.0;
			for (; ioz < noy; ioz++) {
				double pp0 = (ioz / (noy - 1.0) - 0.5) * 2.3;
				double wp1 = Math.max(0.1, (Hou * 0.2) * Math.cos(pp0 * 1.25));
				got.push().t(0.0, Hou * 0.5 + ((Math.sin(pp0) * Hou) * 0.54), ((-Math.cos(pp0)) * Hou) * 0.42).rx(pp0).box(Mat.of("mote"), 0.09, Kit.snap(Hou * 0.27, Double.NaN), Kit.snap(wp1, Double.NaN), J.look(Kit.hue(Row, 0.28 + (Math.abs(pp0) * 0.28)), Kit.snap(cov * 0.8, 8.0), 0.9)).b(Mat.of("mote"), 0.0, 0.0, (-wp1) * 0.5, 0.11, Kit.snap(Hou * 0.27, Double.NaN), 0.1, J.look(Kit.hue(Row, Math.abs(pp0) * 0.22), cov, 1.0));
				got.d--;
			}
		}
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "heavy-wake", "icon", "wake", "slot", "Right click", "dur", (Object) (2.9), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "shape", "label", "Shape", "list", Arr.all(Arr.all("crescent", "Crescent"), Arr.all("cross", "Crossed"), Arr.all("twin", "Twin")))), "hits", (Fn) a83 -> {
			double kp2 = J.dbl(a83, 0);
			Arr Fp3 = ((Arr) (J.arg(a83, 1)));
			return Fp3.map((Fn) a82 -> {
				Arr fp4 = ((Arr) (J.arg(a82, 0)));
				double dp5 = J.hypot(fp4.n(0.0), CZ - 1.4 - fp4.n(1.0));
				double wp6 = Math.abs(fp4.n(0.0)) / (CZ - fp4.n(1.0));
				return (((kp2 == 3.0 ? wp6 < 0.75 : Math.abs(fp4.n(0.0)) < 0.95) && dp5 < far(kp2) + 1.6) ? Arr.of(T0 + 0.04 + (((dp5 / far(kp2)) * life(kp2)) * 0.5)) : new Arr());
			});
		}, "cast", (Fn) a90 -> {
			Cuboids gp7 = ((Cuboids) (J.arg(a90, 0)));
			double tp8 = J.dbl(a90, 1);
			Obj envp9 = ((Obj) (J.arg(a90, 2)));
			double kpa = J.dbl(a90, 3);
			Obj opb = ((Obj) (J.arg(a90, 4)));
			Arr Fpc = ((Arr) (J.arg(a90, 5)));
			Fn[] z0pd = {null};
			z0pd[0] = (Fn) a84 -> {
				double qpe = J.dbl(a84, 0);
				double kkpf = J.dbl(a84, 1);
				return (Object) (1.7 + (far(kkpf) * J.out(Kit.c01(qpe / life(kkpf)))));
			};
			Arr Rpg = Kit.pal("steel");
			double dtph = tp8 - T0;
			double swpi = Kit.seg(tp8, 0.38, T0);
			if ((tp8 > 0.4 && dtph < 0.2)) {
				{
					double ipj = 0.0;
					for (; ipj < 12.0; ipj++) {
						double upk = ipj / 11.0;
						double apl = Kit.lerp(2.75, 0.35, upk);
						if (upk > swpi) {
							continue;
						}
						double qpm = Kit.c01((dtph + 0.12) * 4.0 - (upk * 0.3));
						{
							double jpn = 0.0;
							for (; jpn < (2.0 + ((kpa > 1.0) ? 1.0 : 0.0)); jpn++) {
								double rpo = 2.2 + (jpn * 0.24);
								gp7.push().t(0.05, 1.45 - (Math.cos(apl) * rpo), CZ - 0.25 - (Math.sin(apl) * rpo)).rx(apl - (Kit.PI / 2.0)).box(Mat.of("mote"), 0.08, 0.24, 0.52, J.look(Kit.hue(Rpg, 0.15 + (jpn * 0.22) + (qpm * 0.4)), Kit.snap((1.0 - qpm) * (0.95 - (jpn * 0.2)), 8.0), 0.9));
								gp7.d--;
							}
						}
					}
				}
			}
			if (dtph > 0.0) {
				Kit.burst(gp7, 0.0, 0.25, CZ - 2.1, dtph, 0.35, 6.0 + (kpa * 4.0), 0.7 + (kpa * 0.2), 0.16, Rpg, 3.0, Double.NaN);
				{
					double ipp = 0.0;
					for (; ipp < 5.0 + (kpa * 4.0); ipp++) {
						Kit.chunk(gp7, (J.t(ipp % 2.0) ? Mat.of("stone") : Mat.of("flagA")), 0.16, 0.12, 0.16, Kit.rr(ipp, -0.3, 0.3), 0.1, CZ - 2.1 - ((J.rnd(ipp) * far(kpa)) * 0.4), Kit.rr(ipp + 1.0, -2.0, 2.0), Kit.rr(ipp + 2.0, 2.0, 4.2), Kit.rr(ipp + 3.0, -2.0, 1.0), dtph, 70.0 + ipp, 0.7, (Obj) null);
					}
				}
				Arr fanpq = (kpa == 3.0 ? Arr.of(0.0, 0.3, -0.3) : Arr.of(0.0));
				double Lpr = life(kpa);
				fanpq.forEach((Fn) a89 -> {
				double aps = J.dbl(a89, 0);
				double npt = J.dbl(a89, 1);
				double Hpu = (HI.n(kpa) * J.SZ) * (J.t(npt) ? 0.72 : 1.0);
				double Dpv = far(kpa) * (J.t(npt) ? 0.85 : 1.0);
				Fn zpx = (Fn) a85 -> {
					double qpw = J.dbl(a85, 0);
					return (Object) (1.7 + (Dpv * J.out(Kit.c01(qpw / Lpr))));
				};
				gp7.push().t(0.0, 0.0, CZ).ry(aps);
				if ((kpa > 0.0 && dtph < Lpr + 0.12)) {
					{
						double jpy = 3.0;
						for (; jpy >= 0.0; jpy--) {
							double qpz = dtph - (jpy * 0.035);
							if (qpz < 0.0) {
								continue;
							}
							double cvq0 = Kit.snap((Arr.of(0.95, 0.45, 0.28, 0.14).n(jpy)) * (1.0 - Kit.seg(dtph, Lpr * 0.72, Lpr + 0.12)), 8.0);
							double hhq1 = Hpu * (1.0 - (0.25 * Kit.seg(qpz, Lpr * 0.6, Lpr)));
							Arr q86 = (J.same(((String) (opb.get("shape"))), "cross") ? Arr.all(Arr.of(0.0, 0.7), Arr.of(0.0, -0.7)) : (J.same(((String) (opb.get("shape"))), "twin") ? Arr.all(Arr.of(0.55, 0.12), Arr.of(-0.55, -0.12)) : Arr.all(Arr.of(0.0, 0.0))));
							for (int i87 = 0; i87 < q86.size(); i87++) {
								Arr q88 = (Arr) (q86.at(i87));
								double sxq2 = q88.n(0);
								double tiltq3 = q88.n(1);
								gp7.push().t(sxq2, 0.02, -(J.num(J.call(zpx, (Object) qpz))));
								if (J.t(tiltq3)) {
									gp7.t(0.0, hhq1 * 0.4, 0.0).rz(tiltq3).t(0.0, (-hhq1) * 0.4, 0.0);
								}
								crescent(gp7, (J.same(((String) (opb.get("shape"))), "twin") ? hhq1 * 0.8 : hhq1), cvq0, Rpg, null);
								gp7.d--;
							}
						}
					}
				}
				if (kpa > 0.0) {
					double endq4 = J.num(J.call(zpx, (Object) dtph));
					double mq5 = Math.floor((Dpv + 0.3) / 0.28);
					{
						double iq6 = 0.0;
						for (; iq6 < mq5; iq6++) {
							double zzq7 = 1.7 + (iq6 * 0.28);
							if (zzq7 > endq4) {
								break;
							}
							double ageq8 = dtph - (((iq6 / mq5) * Lpr) * 0.6);
							double fq9 = ageq8 / (kpa == 3.0 ? 1.7 : (kpa == 2.0 ? 1.0 : 0.55));
							if (fq9 < 1.0) {
								gp7.b(Mat.of("mote"), (J.rnd(iq6 + (npt * 9.0)) - 0.5) * 0.18, 0.035, -zzq7, 0.1 + (iq6 % 3.0 == 0.0 ? 0.06 : 0.0), 0.03, 0.24, J.look(Kit.hue(Rpg, 0.1 + (fq9 * 0.85)), (fq9 > 0.6 ? 0.55 : 1.0), 0.9 * (1.0 - (fq9 * 0.5))));
							}
						}
					}
				}
				if (kpa > 1.0) {
					{
						double iqa = 0.0;
						for (; iqa < 12.0; iqa++) {
							double s0qb = (iqa / 12.0) * Lpr;
							double qqc = dtph - s0qb;
							if ((qqc > 0.0 && qqc < 0.35)) {
								double sqd = (J.t(iqa % 2.0) ? 1.0 : -1.0);
								Kit.mote(gp7, sqd * (0.12 + (qqc * Kit.rr(iqa, 1.5, 3.4))), 0.25 + ((J.rnd(iqa) * Hpu) * 0.5) + (qqc * 1.6) - ((qqc * qqc) * 9.0), -(J.num(J.call(zpx, (Object) s0qb))), 0.13 * (1.0 - (qqc * 2.0)), Kit.hue(Rpg, qqc * 2.4), Double.NaN, (Mat) null);
							}
						}
					}
				}
				gp7.d--;
				return null;
			});
				if (dtph < 0.3) {
				}
			}
			double upqe = J.back(Kit.seg(tp8, 0.02, 0.32));
			double dnqf = Math.pow(Kit.seg(tp8, 0.38, T0), 2.0);
			double rcqg = J.io(Kit.seg(tp8, 1.1, 1.6));
			double aqh = Kit.lerp(Kit.lerp(0.6, 2.85, upqe), 0.75, dnqf) - (rcqg * 0.25);
			return null;
		}));
	}
}
