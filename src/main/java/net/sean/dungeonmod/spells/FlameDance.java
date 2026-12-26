package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class FlameDance {
	static final double CZ = 5.5;
	static final Arr N = Arr.of(2.0, 3.0, 5.0, 7.0);
	static final double FLY = 0.5;
	static final double LOOP = 0.55;

	private FlameDance() {
	}

	static double leave(double ims) {
		return 0.95 + (ims * 0.09);
	}

	static Obj path(double imt, double kmu, Arr Fmv, Obj omw) {
		double nmx = N.n(kmu);
		Arr fmy = ((Arr) (Fmv.at(imt % Fmv.size())));
		double smz = (J.t(imt % 2.0) ? 1.0 : -1.0);
		double Ln0 = (J.same(((String) (omw.get("dance"))), "chase") ? 0.95 + (imt * 0.05) : leave(imt));
		boolean crownn1 = J.same(((String) (omw.get("dance"))), "crown");
		Fn homen5 = (Fn) a69 -> {
			double tn2 = J.dbl(a69, 0);
			double an3 = (imt / nmx) * Kit.TAU + (tn2 * 6.2);
			double rn4 = Kit.lerp(0.25, 1.25 * J.SZ, J.back(Kit.seg(tn2, 0.08, 0.5)));
			return Arr.of(Math.cos(an3) * rn4, 1.15 + (0.45 * Math.sin(tn2 * 7.0 + (imt * 2.1))), CZ + (Math.sin(an3) * rn4));
		};
		double a0n6 = Math.atan2(CZ - fmy.n(1.0), -fmy.n(0.0));
		Fn loopna = (Fn) a70 -> {
			double un7 = J.dbl(a70, 0);
			double an8 = a0n6 + (((smz * un7) * Kit.TAU) * 1.1);
			double rn9 = Kit.lerp(0.95, 0.75, un7) * J.SZ;
			return Arr.of(fmy.n(0.0) + (Math.cos(an8) * rn9), (crownn1 ? 3.2 - (un7 * 1.5) : 0.45 + (un7 * 1.3)), fmy.n(1.0) + (Math.sin(an8) * rn9));
		};
		Arr p0nb = ((Arr) (J.call(homen5, (Object) Ln0)));
		Arr p1nc = ((Arr) (J.call(loopna, (Object) (0.0))));
		return J.obj("hit", (Object) (Ln0 + FLY + LOOP + 0.1), "f", fmy, "at", (Fn) a71 -> {
			double tnd = J.dbl(a71, 0);
			if (tnd < Ln0) {
				return ((Arr) (J.call(homen5, (Object) tnd)));
			}
			double une = (tnd - Ln0) / FLY;
			if (une < 1.0) {
				double enf = J.io(une);
				double wng = Math.sin(une * Kit.TAU) * (J.same(((String) (omw.get("dance"))), "chase") ? 0.9 : (crownn1 ? 0.0 : 0.9 * smz));
				return Arr.of(Kit.lerp(p0nb.n(0.0), p1nc.n(0.0), enf) + wng, Kit.lerp(p0nb.n(1.0), p1nc.n(1.0), enf) + (Math.sin(une * Kit.PI) * (crownn1 ? 1.4 : 0.7)), Kit.lerp(p0nb.n(2.0), p1nc.n(2.0), enf));
			}
			une = (tnd - Ln0 - FLY) / LOOP;
			if (une < 1.0) {
				return ((Arr) (J.call(loopna, (Object) une)));
			}
			Arr qnh = ((Arr) (J.call(loopna, (Object) (1.0))));
			double eni = Kit.c01((tnd - Ln0 - FLY - LOOP) / 0.1);
			return Arr.of(Kit.lerp(qnh.n(0.0), fmy.n(0.0), eni), Kit.lerp(qnh.n(1.0), 1.15, eni), Kit.lerp(qnh.n(2.0), fmy.n(1.0), eni));
		});
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "flame-dance", "icon", "dance", "slot", "Z", "dur", (Object) (4.4), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "dance", "label", "Dance", "list", Arr.all(Arr.all("weave", "Weave"), Arr.all("chase", "Follow the leader"), Arr.all("crown", "Crown, dive from above")))), "hits", (Fn) a76 -> {
			double knj = J.dbl(a76, 0);
			Arr Fnk = ((Arr) (J.arg(a76, 1)));
			Obj onl = ((Obj) (J.arg(a76, 2)));
			Arr hnm = Fnk.map((Fn) a72 -> {
				return new Arr();
			});
			{
				double inn = 0.0;
				for (; inn < N.n(knj); inn++) {
					((Arr) (hnm.at(inn % Fnk.size()))).push((Object) (path(inn, knj, Fnk, onl).n("hit")));
				}
			}
			if (knj == 3.0) {
				hnm.forEach((Fn) a73 -> {
				Arr xno = ((Arr) (J.arg(a73, 0)));
				return (Object) (xno.push((Object) (3.05)));
			});
			}
			return hnm.map((Fn) a75 -> {
				Arr xnp = ((Arr) (J.arg(a75, 0)));
				return xnp.sort((Fn) a74 -> {
					double anq = J.dbl(a74, 0);
					double bnr = J.dbl(a74, 1);
					return (Object) (anq - bnr);
				});
			});
		}, "cast", (Fn) a81 -> {
			Cuboids gns = ((Cuboids) (J.arg(a81, 0)));
			double tnt = J.dbl(a81, 1);
			Obj envnu = ((Obj) (J.arg(a81, 2)));
			double knv = J.dbl(a81, 3);
			Obj onw = ((Obj) (J.arg(a81, 4)));
			Arr Fnx = ((Arr) (J.arg(a81, 5)));
			Arr Rny = Kit.pal("fire");
			double snz = Kit.pick(knv, Arr.of(0.27, 0.29, 0.3, 0.33));
			double tailo0 = Kit.pick(knv, Arr.of(10.0, 13.0, 15.0, 17.0));
			if (knv > 1.0) {
			}
			{
				double io1 = 0.0;
				for (; io1 < N.n(knv); io1++) {
					Obj po2 = path(io1, knv, Fnx, onw);
					if ((tnt > 0.08 + (io1 * 0.03) && tnt < po2.n("hit") + ((tailo0 * 0.016) * J.TRAIL))) {
						Kit.comet(gns, ((Fn) (po2.get("at"))), tnt, tailo0, 0.016, snz, Rny, J.obj("from", (Object) (0.08 + (io1 * 0.03)), "to", (Object) (po2.n("hit")), "rise", (Object) (0.2), "fray", (Object) (0.12), "lick", (Object) (0.45 + (knv * 0.07))));
					}
					if (((io1 < 3.0 && tnt < po2.n("hit")) && tnt > 0.1)) {
						Arr qo3 = ((Arr) (J.call(J.get(po2, "at"), (Object) tnt)));
					}
					Kit.burst(gns, ((Arr) (po2.get("f"))).n(0.0), 1.15, ((Arr) (po2.get("f"))).n(1.0), tnt - po2.n("hit"), 0.4, Kit.pick(knv, Arr.of(8.0, 10.0, 12.0, 12.0)), Kit.pick(knv, Arr.of(0.7, 0.85, 0.95, 1.0)), 0.18, Rny, io1 * 17.0, Double.NaN);
					double lgo4 = tnt - po2.n("hit");
					if ((lgo4 > 0.05 && lgo4 < 0.75)) {
						Kit.smallFlame(gns, ((Arr) (po2.get("f"))).n(0.0), 0.9, ((Arr) (po2.get("f"))).n(1.0) + 0.1, 0.7, tnt, io1, 1.0 - Kit.seg(lgo4, 0.45, 0.75), (Arr) null);
					}
				}
			}
			if (((knv > 1.0 && tnt > 0.1) && tnt < 1.7)) {
				Kit.ring(gns, 0.0, CZ, (1.5 * J.SZ) * J.back(Kit.seg(tnt, 0.1, 0.5)), 20.0, 0.12, Rny, 0.15, 0.85 * (1.0 - Kit.seg(tnt, 1.2, 1.7)), 0.04, tnt * 2.0, 4.0);
			}
			if (((knv == 3.0 && tnt > 2.1) && tnt < 3.6)) {
				double clo5 = J.in2(Kit.seg(tnt, 2.75, 3.05));
				double ro6 = Kit.lerp((3.7 * J.SZ) * J.back(Kit.seg(tnt, 2.1, 2.45)), 0.4, clo5);
				Arr co7 = Kit.AIM;
				if (tnt < 3.07) {
					{
						double io8 = 0.0;
						for (; io8 < 26.0; io8++) {
							double ao9 = (io8 / 26.0) * Kit.TAU + (tnt * 4.5);
							Kit.smallFlame(gns, co7.n(0.0) + (Math.cos(ao9) * ro6), 0.1, co7.n(1.0) - 0.3 + (Math.sin(ao9) * ro6), 1.0 + (0.55 * Math.sin(io8 * 1.9 + (tnt * 8.0))), tnt, io8, 0.85, (Arr) null);
						}
					}
					Arr q77 = Arr.of(0.0, Kit.TAU / 3.0, (Kit.TAU * 2.0) / 3.0);
					for (int i78 = 0; i78 < q77.size(); i78++) {
						double boa = q77.n(i78);
						Kit.comet(gns, (Fn) a79 -> {
				double qob = J.dbl(a79, 0);
				double woc = Kit.c01((qob - 2.2) / 0.85);
				double aod = boa - (qob * 7.0);
				double voe = Kit.lerp(3.1, 0.5, J.in2(woc));
				return Arr.of(co7.n(0.0) + (Math.cos(aod) * voe), 0.5 + (woc * 3.4), co7.n(1.0) - 0.3 + (Math.sin(aod) * voe));
			}, tnt, 22.0, 0.014, 0.44, Rny, J.obj("from", (Object) (2.2), "to", (Object) (3.05), "fray", (Object) (0.12), "lick", (Object) (0.7)));
					}
					Kit.ring(gns, co7.n(0.0), co7.n(1.0) - 0.3, ro6, 30.0, 0.14, Rny, 0.2, 0.7, 0.04, tnt * 4.5, Double.NaN);
				}
				double dtof = tnt - 3.05;
				if (dtof > 0.0) {
					{
						double iog = 0.0;
						for (; iog < 14.0; iog++) {
							double aoh = (iog / 14.0) * Kit.TAU;
							double hioi = (J.t(iog % 2.0) ? 1.0 : 0.62);
							Kit.comet(gns, (Fn) a80 -> {
				double qoj = J.dbl(a80, 0);
				double wok = Kit.c01((qoj - 3.05) / 0.6);
				return Arr.of(co7.n(0.0) + (Math.cos(aoh + (wok * 2.0)) * (0.3 + ((wok * 3.3) * hioi))), 0.3 + ((Math.sin((wok * Kit.PI) * 0.8) * 4.2) * (1.5 - hioi)), co7.n(1.0) - 0.3 + (Math.sin(aoh + (wok * 2.0)) * (0.3 + ((wok * 3.3) * hioi))));
			}, tnt, 12.0, 0.017, 0.36, Rny, J.obj("from", (Object) (3.05), "to", (Object) (3.65), "fray", (Object) (0.1), "lick", (Object) (0.35)));
						}
					}
					Kit.burst(gns, co7.n(0.0), 1.2, co7.n(1.0) - 0.3, dtof, 0.6, 34.0, 3.0, 0.34, Rny, 400.0, 0.8);
					if (dtof < 0.55) {
						Kit.ring(gns, co7.n(0.0), co7.n(1.0) - 0.3, 0.5 + (J.out(dtof / 0.55) * 4.0), 34.0, 0.2, Rny, dtof * 1.4, Kit.snap(1.0 - (dtof / 0.55), 8.0), 0.05, 0.0, 4.0);
					}
				}
			}
			if (tnt > 2.1) {
				{
					double iol = 0.0;
					for (; iol < 4.0 + (knv * 4.0); iol++) {
						Arr fom = ((Arr) (Fnx.at(iol % Fnx.size())));
						double qon = (tnt * 0.7 + J.rnd(iol)) % 1.0;
						Kit.mote(gns, fom.n(0.0) + Kit.rr(iol, -0.8, 0.8), qon * 1.4, fom.n(1.0) + Kit.rr(iol + 9.0, -0.8, 0.8), 0.11 * (1.0 - qon), Kit.hue(Rny, 0.3 + (qon * 0.6)), Kit.seg(tnt, 2.1, 2.4) * (1.0 - Kit.seg(tnt, 3.6, 4.3)), (Mat) null);
					}
				}
			}
			double upoo = J.back(Kit.seg(tnt, 0.02, 0.35));
			double cuop = J.io(Kit.seg(tnt, 0.9, 1.15));
			double rcoq = J.io(Kit.seg(tnt, 1.7, 2.2));
			return null;
		}));
	}
}
