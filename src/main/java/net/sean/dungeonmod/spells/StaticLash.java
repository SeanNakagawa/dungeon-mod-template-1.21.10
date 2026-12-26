package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class StaticLash {
	static final double CZ = 5.0;
	static final Arr S0 = Arr.of(0.28, 0.86, 1.44);
	static final Arr J_ = Arr.of(1.0, 2.0, 3.0, 5.0);
	static final double hop = 0.045;
	static final double LIVE = 0.2;

	private StaticLash() {
	}

	static Arr order(Arr Fy3, double ny4) {
		return Fy3.map((Fn) a140 -> {
			Arr _y5 = ((Arr) (J.arg(a140, 0)));
			double iy6 = J.dbl(a140, 1);
			return ((Arr) (Fy3.at((iy6 * 2.0 + ny4) % Fy3.size())));
		});
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "static-lash", "slot", "Left click", "dur", (Object) (2.5), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "route", "label", "Route", "list", Arr.all(Arr.all("jump", "Jumps along"), Arr.all("fan", "Splits from the staff"), Arr.all("sky", "Falls from above"))), J.obj("id", "bolt", "label", "Bolt", "list", Arr.all(Arr.all("plain", "Jagged"), Arr.all("fork", "Branching"), Arr.all("coil", "Coiled")))), "hits", (Fn) a143 -> {
			double ky7 = J.dbl(a143, 0);
			Arr Fy8 = ((Arr) (J.arg(a143, 1)));
			Obj oy9 = ((Obj) (J.arg(a143, 2)));
			return Fy8.map((Fn) a142 -> {
				Arr fya = ((Arr) (J.arg(a142, 0)));
				return S0.flatMap((Fn) a141 -> {
					double syb = J.dbl(a141, 0);
					double nyc = J.dbl(a141, 1);
					double iyd = order(Fy8, nyc).indexOf(fya);
					return (iyd < J_.n(ky7) ? Arr.of(syb + (J.same(((String) (oy9.get("route"))), "jump") ? iyd * hop : iyd * 0.02) + 0.02) : new Arr());
				});
			});
		}, "cast", (Fn) a149 -> {
			Cuboids gye = ((Cuboids) (J.arg(a149, 0)));
			double tyf = J.dbl(a149, 1);
			Obj envyg = ((Obj) (J.arg(a149, 2)));
			double kyh = J.dbl(a149, 3);
			Obj oyi = ((Obj) (J.arg(a149, 4)));
			Arr Fyj = ((Arr) (J.arg(a149, 5)));
			Arr Ryk = Kit.pal("storm");
			Arr tipyl = Arr.of(0.45, 2.35, CZ - 1.35);
			double wym = Kit.pick(kyh, Arr.of(0.07, 0.08, 0.09, 0.11)) * Math.sqrt(J.SZ);
			boolean coilyn = J.same(((String) (oyi.get("bolt"))), "coil");
			double fkyo = (coilyn ? 0.0 : (J.same(((String) (oyi.get("bolt"))), "fork") ? 0.85 : (kyh > 1.0 ? 0.22 : 0.0)));
			J.shots(S0, (Fn) a145 -> {
				double syp = J.dbl(a145, 0);
				double nyq = J.dbl(a145, 1);
				Arr Lyr = order(Fyj, nyq).slice(0.0, J_.n(kyh));
				Lyr.forEach((Fn) a144 -> {
					Arr fys = ((Arr) (J.arg(a144, 0)));
					double iyt = J.dbl(a144, 1);
					double styu = syp + (J.same(((String) (oyi.get("route"))), "jump") ? iyt * hop : iyt * 0.02);
					double dtyv = tyf - styu;
					if (dtyv < 0.0) {
						return null;
					}
					Arr toyw = Arr.of(fys.n(0.0), 1.25, fys.n(1.0));
					Arr pfyx = ((Arr) (Lyr.at(iyt - 1.0)));
					Arr fromyy = (J.same(((String) (oyi.get("route"))), "sky") ? Arr.of(fys.n(0.0) + Kit.rr(nyq * 5.0 + iyt, -0.8, 0.8), 7.5, fys.n(1.0) - 0.6) : ((J.same(((String) (oyi.get("route"))), "jump") && J.t(iyt)) ? Arr.of(pfyx.n(0.0), 1.25, pfyx.n(1.0)) : tipyl));
					double seedyz = nyq * 50.0 + (iyt * 17.0) + (Math.floor(dtyv * 26.0) * 7.3);
					if (dtyv < LIVE) {
						double cz0 = (dtyv < 0.1 ? 1.0 : 0.55);
						Kit.bolt(gye, fromyy, toyw, seedyz, (coilyn ? 0.05 : 0.26 + (kyh * 0.03)), wym, Ryk, cz0, fkyo);
						if (J.same(((String) (oyi.get("bolt"))), "fork")) {
							Kit.bolt(gye, fromyy, toyw, seedyz + 77.0, 0.5, wym * 0.6, Ryk, cz0 * 0.7, 0.6);
						}
						if ((kyh == 3.0 && !(coilyn))) {
							Kit.bolt(gye, fromyy, toyw, seedyz + 200.0, 0.42, wym * 0.7, Ryk, cz0 * 0.7, 0.0);
						}
						if (coilyn) {
							double Dz1 = J.hypot(toyw.n(0.0) - fromyy.n(0.0), toyw.n(1.0) - fromyy.n(1.0), toyw.n(2.0) - fromyy.n(2.0));
							Kit.facing(gye, fromyy, toyw);
							double rz2 = (0.26 + (kyh * 0.05)) * Math.sqrt(J.SZ);
							{
								double qz3 = 0.0;
								for (; qz3 < Dz1 * 11.0; qz3++) {
									{
										double bz4 = 0.0;
										for (; bz4 < (1.0 + ((kyh > 1.0) ? 1.0 : 0.0)); bz4++) {
											double az5 = qz3 * 0.42 + (dtyv * 40.0) + (bz4 * Kit.PI);
											double ez6 = rz2 * Math.min(Math.min(1.0, qz3 / 6.0), (Dz1 * 11.0 - qz3) / 6.0);
											Kit.mote(gye, Math.cos(az5) * ez6, Math.sin(az5) * ez6, qz3 / 11.0, 0.13, Kit.hue(Ryk, (J.t(bz4) ? 0.55 : 0.25)), cz0, (Mat) null);
										}
									}
								}
							}
							gye.d--;
						}
						if (dtyv < 0.1) {
						}
					}
					Kit.burst(gye, toyw.n(0.0), toyw.n(1.0), toyw.n(2.0) + 0.2, dtyv, 0.26, 5.0 + (kyh * 3.0), 0.55 + (kyh * 0.15), 0.12, Ryk, nyq * 9.0 + iyt, Double.NaN);
					if (((kyh > 0.0 && dtyv > 0.1) && dtyv < 0.35 + (kyh * 0.12))) {
						{
							double qz7 = 0.0;
							for (; qz7 < 2.0 + kyh; qz7++) {
								double az8 = J.rnd(seedyz + (qz7 * 3.0)) * Kit.TAU;
								double yz9 = Kit.rr(seedyz + qz7, 0.4, 1.9);
								Arr pza = Arr.of(fys.n(0.0) + (Math.cos(az8) * 0.42), yz9, fys.n(1.0) + (Math.sin(az8) * 0.42));
								Kit.glowRod(gye, pza, Arr.of(pza.n(0.0) + ((J.rnd(seedyz + (qz7 * 5.0)) - 0.5) * 0.5), yz9 + ((J.rnd(seedyz + (qz7 * 7.0)) - 0.5) * 0.5), pza.n(2.0) + ((J.rnd(seedyz + (qz7 * 9.0)) - 0.5) * 0.5)), 0.06, Ryk, 0.2 + (qz7 * 0.1), Double.NaN);
							}
						}
					}
					if ((kyh > 1.0 && dtyv < 0.4)) {
						{
							double qzb = 0.0;
							for (; qzb < 4.0; qzb++) {
								double azc = qzb * 1.57 + nyq + iyt;
								Arr pzd = Arr.of(fys.n(0.0), 0.06, fys.n(1.0));
								{
									double jze = 0.0;
									for (; jze < 4.0; jze++) {
										if (dtyv < jze * 0.03) {
											break;
										}
										Arr ezf = Arr.of(pzd.n(0.0) + ((Math.cos(azc + ((J.rnd(qzb * 7.0 + jze + iyt) - 0.5) * 1.6)) * 0.34) * J.SZ), 0.06, pzd.n(2.0) + ((Math.sin(azc + ((J.rnd(qzb * 7.0 + jze + iyt) - 0.5) * 1.6)) * 0.34) * J.SZ));
										Kit.glowRod(gye, pzd, ezf, 0.07, Ryk, 0.1 + (jze * 0.15) + dtyv, 1.0 - Kit.seg(dtyv, 0.2, 0.4));
										pzd = ezf;
									}
								}
							}
						}
					}
					return null;
				});
				double qzg = tyf - syp;
				if ((qzg > -0.2 && qzg < 0.05)) {
					{
						double izh = 0.0;
						for (; izh < Kit.nn(5.0 + (kyh * 3.0)); izh++) {
							double uzi = 1.0 - Kit.c01((qzg + 0.2) / 0.2);
							double azj = izh * 2.4;
							Kit.mote(gye, tipyl.n(0.0) + ((Math.cos(azj) * uzi) * 0.7), tipyl.n(1.0) + ((Math.sin(azj * 1.7) * uzi) * 0.7), tipyl.n(2.0) + ((Math.sin(azj) * uzi) * 0.7), 0.11, Kit.hue(Ryk, uzi * 0.6), Double.NaN, (Mat) null);
						}
					}
				}
				if ((qzg > 0.0 && qzg < 0.2)) {
					Kit.burst(gye, tipyl.n(0.0), tipyl.n(1.0), tipyl.n(2.0), qzg, 0.2, 5.0, 0.4, 0.11, Ryk, nyq, Double.NaN);
				}
				return null;
			});
			if (((kyh == 3.0 && tyf > 1.72) && tyf < 2.15)) {
				double f2zk = Math.floor(tyf * 24.0);
				double czl = (tyf < 1.95 ? 1.0 : 0.5);
				Fyj.forEach((Fn) a146 -> {
				Arr fzm = ((Arr) (J.arg(a146, 0)));
				double izn = J.dbl(a146, 1);
				Arr nzo = ((Arr) (Fyj.at((izn + 1.0) % Fyj.size())));
				Kit.bolt(gye, Arr.of(fzm.n(0.0), 2.3, fzm.n(1.0)), Arr.of(nzo.n(0.0), 2.3, nzo.n(1.0)), f2zk * 9.0 + (izn * 31.0), 0.25, 0.1, Ryk, czl, 0.2);
				if (izn % 2.0 == 0.0) {
					Kit.bolt(gye, Arr.of(fzm.n(0.0), 2.3, fzm.n(1.0)), Arr.of(fzm.n(0.0) * 0.3 + Kit.AIM.n(0.0), 4.0 * Math.sqrt(J.SZ), Kit.AIM.n(1.0)), f2zk * 5.0 + (izn * 13.0), 0.3, 0.08, Ryk, czl * 0.8, 0.0);
				}
				return null;
			});
			}
			double thzp = 0.0;
			Arr q147 = S0;
			for (int i148 = 0; i148 < q147.size(); i148++) {
				double szq = q147.n(i148);
				double qzr = tyf - szq;
				if ((qzr > -0.2 && qzr < 0.3)) {
					thzp = (qzr < 0.0 ? (-0.7) * Kit.seg(qzr, -0.2, -0.02) : 1.0 - Kit.seg(qzr, 0.06, 0.3));
				}
			}
			return null;
		}));
	}
}
