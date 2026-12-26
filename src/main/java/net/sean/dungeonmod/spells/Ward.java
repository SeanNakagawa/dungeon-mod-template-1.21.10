package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Ward {
	static final double CZ = 4.6;
	static final double WZ = 2.9;
	static final Arr RR = Arr.of(1.25, 1.6, 2.0, 2.5);
	static final Arr IN = Arr.all(Arr.of(1.55, -0.4, 0.3), Arr.of(2.3, 0.5, -0.25), Arr.of(3.05, -0.1, 0.55));
	static final Arr OUT = Arr.all(Arr.of(1.95, 0.2, 0.1), Arr.of(2.75, -0.3, -0.1));
	static final double END = 4.1;

	private Ward() {
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "ward", "icon", "ward", "slot", "Alt", "dur", (Object) (5.3), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "school", "label", "School", "list", Arr.all(Arr.all("arcane", "Arcane"), Arr.all("fire", "Fire"), Arr.all("water", "Water"), Arr.all("nature", "Nature"), Arr.all("storm", "Storm"), Arr.all("dark", "Dark"), Arr.all("gravity", "Gravity"), Arr.all("time", "Time"), Arr.all("cosmic", "Cosmic"), Arr.all("void", "Void"), Arr.all("blood", "Blood"))), J.obj("id", "film", "label", "Film", "list", Arr.all(Arr.all("swirl", "Swirl"), Arr.all("ripple", "Ripples"), Arr.all("scales", "Scales")))), "hits", (Fn) a108 -> {
			double ksg = J.dbl(a108, 0);
			Arr Fsh = ((Arr) (J.arg(a108, 1)));
			return Fsh.map((Fn) a107 -> {
				Arr fsi = ((Arr) (J.arg(a107, 0)));
				double isj = J.dbl(a107, 1);
				return OUT.filter((Fn) a105 -> {
					Arr ssk = ((Arr) (J.arg(a105, 0)));
					double nsl = J.dbl(a105, 1);
					return (Object) (nsl == isj);
				}).map((Fn) a106 -> {
					Arr ssm = ((Arr) (J.arg(a106, 0)));
					return (Object) (ssm.n(0.0) + 0.36);
				});
			});
		}, "cast", (Fn) a125 -> {
			Cuboids gsn = ((Cuboids) (J.arg(a125, 0)));
			double tso = J.dbl(a125, 1);
			Obj envsp = ((Obj) (J.arg(a125, 2)));
			double ksq = J.dbl(a125, 3);
			Obj osr = ((Obj) (J.arg(a125, 4)));
			Arr Fss = ((Arr) (J.arg(a125, 5)));
			Obj camst = ((Obj) (J.arg(a125, 6)));
			String optsu = ((String) (osr.get("school")));
			Arr Rsv = Kit.pal(optsu);
			double radsw = RR.n(ksq) * J.SZ;
			double cysx = radsw + 0.2;
			double opsy = J.back(Kit.seg(tso, 0.2, 0.6), 1.4);
			double brsz = tso - END;
			Arr qt0 = gsn.at(0.0, 0.0, WZ);
			Arr q2t1 = gsn.at(0.0, 0.0, WZ + 1.0);
			boolean behindt2 = (((Arr) (camst.get("eye"))).n(0.0) - qt0.n(0.0)) * (q2t1.n(0.0) - qt0.n(0.0)) + ((((Arr) (camst.get("eye"))).n(2.0) - qt0.n(2.0)) * (q2t1.n(2.0) - qt0.n(2.0))) > 0.0;
			double stpt3 = Math.floor(tso * 8.0) / 8.0;
			if ((opsy > 0.1 && brsz < 0.0)) {
			}
			Fn bittb = (Fn) a110 -> {
				double xt4 = J.dbl(a110, 0);
				double yt5 = J.dbl(a110, 1);
				double st6 = J.dbl(a110, 2);
				double ut7 = J.dbl(a110, 3);
				double it8 = J.dbl(a110, 4);
				double r109 = J.dbl(a110, 5);
				double ct9 = Double.isNaN(r109) ? 1.0 : r109;
				double fta = Math.floor(tso * 12.0);
				if (J.same(optsu, "nature")) {
					gsn.push().t(xt4, yt5, WZ).rz(it8 * 1.3 + (tso * 2.0)).box(Mat.of("mote"), Kit.snap(st6 * 1.5, Double.NaN), 0.07, Kit.snap(st6, Double.NaN), J.look(Kit.hue(Rsv, ut7), ct9, 0.75)).pop();
				} else if (J.same(optsu, "storm")) {
					gsn.push().t(xt4 + ((J.rnd(fta + it8) - 0.5) * 0.1), yt5 + ((J.rnd(fta + it8 + 9.0) - 0.5) * 0.1), WZ).rz(J.rnd(fta + (it8 * 3.0)) * 3.0).box(Mat.of("mote"), Kit.snap(st6 * 2.0, Double.NaN), 0.08, 0.08, J.look(Kit.hue(Rsv, ut7), ct9, 1.0)).pop();
				} else {
					Kit.mote(gsn, xt4, yt5, WZ, st6, Kit.hue(Rsv, ut7), ct9, (Mat) null);
				}
				return null;
			};
			if ((tso > 0.15 && brsz < 0.02)) {
				double ntc = Math.ceil(radsw * 4.0);
				{
					double itd = -ntc;
					for (; itd < ntc; itd++) {
						{
							double jte = -ntc;
							for (; jte < ntc; jte++) {
								double xtf = (itd + 0.5) / 4.0;
								double ytg = (jte + 0.5) / 4.0;
								double rth = J.hypot(xtf, ytg);
								if (rth > radsw * opsy - 0.12) {
									continue;
								}
								double ati = Math.atan2(ytg, xtf);
								double wtj = (J.same(((String) (osr.get("film"))), "ripple") ? Math.sin(rth * 7.0 - (stpt3 * 5.0)) : (J.same(((String) (osr.get("film"))), "scales") ? (J.t((Math.floor((xtf + ((Math.floor(ytg * 1.6 + 40.0) % 2.0) * 0.5)) * 1.0 + 40.0) + Math.floor(ytg * 1.6 + 40.0)) % 2.0) ? Math.sin(stpt3 * 2.0 + (ytg * 2.0)) * 0.3 + 0.3 : -0.5) : Math.sin(ati * (ksq > 1.0 ? 6.0 : 4.0) + (rth * 3.2) - ((stpt3 * 2.4) * (J.same(optsu, "dark") ? -1.0 : 1.0)))));
								double ctk = (wtj > 0.25 ? (behindt2 ? 0.3 : 0.62) : (behindt2 ? 0.04 : 0.24));
								double utl = (wtj > 0.25 ? 0.3 : 0.6);
								double gltm = 0.8;
								Arr q111 = IN;
								for (int i112 = 0; i112 < q111.size(); i112++) {
									Arr htn = ((Arr) (q111.at(i112)));
									double dto = tso - htn.n(0.0);
									if ((dto > 0.0 && dto < 0.45)) {
										double rr0tp = J.hypot(xtf - htn.n(1.0), ytg - htn.n(2.0));
										if (Math.abs(rr0tp - (dto * 4.2)) < 0.28) {
											ctk = (behindt2 ? 0.5 : 0.8);
											utl = 0.05;
											gltm = 1.0;
										}
									}
								}
								boolean gaptq = false;
								Arr q113 = OUT;
								for (int i114 = 0; i114 < q113.size(); i114++) {
									Arr str = ((Arr) (q113.at(i114)));
									double dts = tso - str.n(0.0) - 0.07;
									if (((dts > -0.05 && dts < 0.3) && J.hypot(xtf - str.n(1.0), ytg - str.n(2.0)) < 0.55 * Math.sin(Kit.PI * Kit.c01((dts + 0.05) / 0.35)))) {
										gaptq = true;
									}
								}
								if (gaptq) {
									continue;
								}
								gsn.b(Mat.of("mote"), xtf, cysx + ytg, WZ, 0.25, 0.25, 0.05, J.look(Kit.hue(Rsv, utl), ctk, gltm));
							}
						}
					}
				}
				double mtt = Arr.of(18.0, 24.0, 30.0, 36.0).n(ksq);
				double dirtu = (J.same(optsu, "dark") ? -1.0 : 1.0);
				{
					double itv = 0.0;
					for (; itv < mtt; itv++) {
						double atw = (itv / mtt) * Kit.TAU + ((tso * 1.3) * dirtu);
						double wobtx = (J.same(optsu, "fire") ? 0.1 * Math.abs(Math.sin(tso * 9.0 + (itv * 1.7))) : (J.same(optsu, "water") ? 0.06 * Math.sin(tso * 5.0 + itv) : (J.same(optsu, "dark") ? (-0.05) * Math.sin(tso * 4.0 + (itv * 2.0)) : 0.0)));
						double rty = (radsw + wobtx) * opsy;
						J.call(bittb, (Object) (Math.cos(atw) * rty), (Object) (cysx + (Math.sin(atw) * rty)), (Object) (0.2 + (itv % 3.0 == 0.0 ? 0.06 : 0.0)), (Object) ((itv % 4.0) * 0.13), (Object) itv);
						if ((J.same(optsu, "fire") && J.t(itv % 2.0))) {
							J.call(bittb, (Object) (Math.cos(atw) * rty), (Object) (cysx + (Math.sin(atw) * rty) + 0.2 + wobtx), (Object) (0.12), (Object) (0.5), (Object) itv, (Object) (0.7));
						}
						if ((J.same(optsu, "dark") && itv % 5.0 == 0.0)) {
							J.call(bittb, (Object) (Math.cos(atw) * rty), (Object) (cysx + (Math.sin(atw) * rty) - ((tso * 0.9 + (itv * 0.2)) % 0.6)), (Object) (0.1), (Object) (0.6), (Object) itv, (Object) (0.7));
						}
					}
				}
				if (ksq > 1.0) {
					{
						double itz = 0.0;
						for (; itz < 16.0; itz++) {
							double au0 = (itz / 16.0) * Kit.TAU - ((tso * 1.8) * dirtu);
							double ru1 = (radsw * 0.6) * opsy;
							J.call(bittb, (Object) (Math.cos(au0) * ru1), (Object) (cysx + (Math.sin(au0) * ru1)), (Object) (0.14), (Object) (0.15 + ((itz % 3.0) * 0.2)), (Object) itz, (Object) (0.85));
						}
					}
				}
				if (ksq == 3.0) {
					{
						double pu2 = 0.0;
						for (; pu2 < 8.0; pu2++) {
							double au3 = (pu2 / 8.0) * Kit.TAU + ((tso * 0.5) * dirtu);
							double o2u4 = J.back(Kit.seg(tso, 0.5 + (pu2 * 0.03), 0.85 + (pu2 * 0.03)));
							{
								double ju5 = 0.0;
								for (; ju5 < 5.0; ju5++) {
									double ru6 = radsw + 0.22 + ((ju5 * 0.19) * o2u4);
									double wu7 = Math.sin(((ju5 + 1.0) / 6.0) * Kit.PI) * 0.26;
									Arr q115 = Arr.of(-1.0, 1.0);
									for (int i116 = 0; i116 < q115.size(); i116++) {
										double su8 = q115.n(i116);
										if (o2u4 > 0.0) {
											J.call(bittb, (Object) (Math.cos(au3) * ru6 - ((Math.sin(au3) * wu7) * su8)), (Object) (cysx + (Math.sin(au3) * ru6) + ((Math.cos(au3) * wu7) * su8)), (Object) (0.15), (Object) (0.1 + (ju5 * 0.16)), (Object) (pu2 * 7.0 + ju5), (Object) (0.85));
										}
									}
								}
							}
						}
					}
				}
			}
			{
				double iu9 = 0.0;
				for (; iu9 < 10.0 + (ksq * 4.0); iu9++) {
					double uua = Kit.seg(tso, iu9 * 0.012, 0.3 + (iu9 * 0.012));
					if ((uua > 0.0 && uua < 1.0)) {
						double aub = iu9 * 2.4 + (uua * 4.0);
						Kit.mote(gsn, (Math.cos(aub) * uua) * radsw, Kit.lerp(1.5, cysx, uua) + ((Math.sin(aub) * uua) * radsw), Kit.lerp(CZ - 1.0, WZ, uua), 0.17, Kit.hue(Rsv, uua * 0.6), Double.NaN, (Mat) null);
					}
				}
			}
			if (brsz > 0.0) {
				{
					double iuc = 0.0;
					for (; iuc < 26.0 + (ksq * 16.0); iuc++) {
						double aud = iuc * 2.4;
						double rue = radsw * Math.sqrt(J.rnd(iuc));
						double suf = Kit.rr(iuc, 0.12, 0.24);
						Kit.chunk(gsn, Mat.of("mote"), suf, suf * 0.6, suf, Math.cos(aud) * rue, cysx + (Math.sin(aud) * rue), WZ, Math.cos(aud) * Kit.rr(iuc, 0.3, 1.8), Kit.rr(iuc + 1.0, -0.5, 1.8), Kit.rr(iuc + 2.0, -1.4, 0.5), brsz, 60.0 + iuc, 0.3 + (J.rnd(iuc) * 0.2), J.obj("k", Kit.hue(Rsv, J.rnd(iuc + 5.0) * 0.8), "g", (Object) (0.85)));
					}
				}
			}
			IN.forEach((Fn) a119 -> {
				Arr q117 = (Arr) (J.arg(a119, 0));
				double hug = q117.n(0);
				double xuh = q117.n(1);
				double yui = q117.n(2);
				double iuj = J.dbl(a119, 1);
				Arr fuk = ((Arr) (Fss.at(iuj % Fss.size())));
				double uul = Kit.seg(tso, hug - 0.3, hug);
				double dtum = tso - hug;
				Fn boltup = (Fn) a118 -> {
					double cun = J.dbl(a118, 0);
					double zuo = J.dbl(a118, 1);
					return gsn.b(Mat.of("timZ"), 0.0, 0.0, zuo, 0.1, 0.1, 0.8, J.look(null, cun, 0.0)).b(Mat.of("iron"), 0.0, 0.0, zuo + 0.44, 0.18, 0.18, 0.16, J.look(null, cun, 0.0)).b(Mat.of("featherRed"), 0.0, 0.0, zuo - 0.34, 0.26, 0.06, 0.22, J.look(null, cun, 0.0));
				};
				if ((uul > 0.0 && dtum < 0.0)) {
					gsn.push().t(Kit.lerp(fuk.n(0.0), xuh, uul), Kit.lerp(1.4, cysx + yui, uul), Kit.lerp(fuk.n(1.0) + 0.5, WZ - 0.45, uul));
					J.call(boltup, (Object) (1.0), (Object) (0.0));
					gsn.d--;
				}
				if (dtum >= 0.0) {
					{
						double juq = 0.0;
						for (; juq < 3.0; juq++) {
							Kit.chunk(gsn, (J.t(juq) ? Mat.of("timZ") : Mat.of("iron")), 0.1, 0.09, 0.28, xuh, cysx + yui, WZ - 0.3, Kit.rr(iuj * 3.0 + juq, -1.4, 1.4), Kit.rr(iuj + juq, 0.5, 2.4), -Kit.rr(iuj + juq + 4.0, 0.8, 2.4), dtum, 30.0 + (iuj * 3.0) + juq, 0.5, (Obj) null);
						}
					}
					Kit.burst(gsn, xuh, cysx + yui, WZ - 0.1, dtum, 0.22, 6.0, 0.5, 0.13, Rsv, iuj * 9.0, Double.NaN);
				}
				return null;
			});
			OUT.forEach((Fn) a122 -> {
				Arr q120 = (Arr) (J.arg(a122, 0));
				double s0ur = q120.n(0);
				double xus = q120.n(1);
				double yut = q120.n(2);
				double iuu = J.dbl(a122, 1);
				Arr fuv = ((Arr) (Fss.at(iuu)));
				Fn atv0 = (Fn) a121 -> {
					double wuw = J.dbl(a121, 0);
					double uux = (wuw - s0ur) / 0.36;
					double zuy = Kit.lerp(CZ - 1.0, fuv.n(1.0) + 0.2, uux);
					double vuz = Kit.c01((zuy - WZ) / (CZ - 1.0 - WZ));
					return (zuy > WZ ? Arr.of(Kit.lerp(xus, 0.4, vuz), Kit.lerp(cysx + yut, 1.55, vuz), zuy) : Arr.of(Kit.lerp(xus, fuv.n(0.0), (WZ - zuy) / (WZ - fuv.n(1.0))), Kit.lerp(cysx + yut, 1.2, (WZ - zuy) / (WZ - fuv.n(1.0))), zuy));
				};
				if ((tso > s0ur && tso < s0ur + 0.5)) {
					boolean pastv1 = ((Arr) (J.call(atv0, (Object) (Math.min(tso, s0ur + 0.36))))).n(2.0) < WZ;
					Kit.comet(gsn, atv0, tso, (pastv1 ? 11.0 + (ksq * 2.0) : 6.0), 0.013, (pastv1 ? 0.3 : 0.2), (pastv1 ? Rsv : Kit.pal("wind")), J.obj("from", (Object) s0ur, "to", (Object) (s0ur + 0.36), "fray", (Object) ((pastv1 ? 0.16 : 0.05))));
				}
				Kit.burst(gsn, fuv.n(0.0), 1.2, fuv.n(1.0) + 0.2, tso - s0ur - 0.36, 0.35, 9.0 + (ksq * 2.0), 0.8, 0.17, Rsv, iuu * 21.0, Double.NaN);
				return null;
			});
			double upv2 = J.back(Kit.seg(tso, 0.02, 0.25));
			double rcv3 = J.io(Kit.seg(tso, 0.6, 1.0));
			double thv4 = 0.0;
			Arr q123 = OUT;
			for (int i124 = 0; i124 < q123.size(); i124++) {
				Arr sv5 = ((Arr) (q123.at(i124)));
				double dv6 = tso - sv5.n(0.0);
				if ((dv6 > -0.16 && dv6 < 0.3)) {
					thv4 = (dv6 < 0.0 ? (-0.5) * Kit.seg(dv6, -0.16, 0.0) : 1.0 - Kit.seg(dv6, 0.06, 0.3));
				}
			}
			return null;
		}));
	}
}
