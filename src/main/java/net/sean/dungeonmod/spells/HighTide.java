package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class HighTide {
	static final double CZ = 7.2;
	static final Arr C = Kit.AIM;
	static final Arr RAD = Arr.of(4.2, 5.2, 6.2, 8.6);
	static final Arr ARM = Arr.of(1.0, 2.0, 2.0, 3.0);
	static final Arr SWH = Arr.of(0.4, 0.55, 0.7, 0.85);
	static final Arr WV = Arr.of(0.7, 1.0, 1.35, 2.5);
	static final double TI = 3.3;
	static final double TF = TI + 0.28;
	static final double TS = TF + 0.75;

	private HighTide() {
	}

	static void tideWhale(Cuboids gv7, double anv8, double bendv9, double cva, Arr Rvb) {
		boolean ownvc = !(J.t(J.COLOR));
		Mat Wvd = (ownvc ? ((Mat) (Mat.many("water").at(anv8))) : ((Mat) (Mat.many("waterG").at(anv8))));
		Mat Dve = (ownvc ? ((Mat) (Mat.many("deep").at(anv8))) : ((Mat) (Mat.many("deepG").at(anv8))));
		Obj ovf = J.obj("c", (Object) cva, "g", (Object) (0.45), "k", (ownvc ? Arr.of(1.15, 1.12, 1.08) : ((Arr) (Rvb.at(1.0)))));
		Obj o2vg = J.obj("c", (Object) (Math.min(1.0, cva + 0.12)), "g", (Object) (0.45), "k", (ownvc ? Arr.of(0.9, 1.0, 1.0) : ((Arr) (Rvb.at(0.0)))));
		double Kvh = 1.4;
		Fn bvq = (Fn) a127 -> {
			Mat mvi = ((Mat) (J.arg(a127, 0)));
			double xvj = J.dbl(a127, 1);
			double yvk = J.dbl(a127, 2);
			double zvl = J.dbl(a127, 3);
			double avm = J.dbl(a127, 4);
			double hvn = J.dbl(a127, 5);
			double wvo = J.dbl(a127, 6);
			Object r126 = J.arg(a127, 7);
			Obj qvp = r126 == null ? ovf : ((Obj) (r126));
			return gv7.b(mvi, xvj * Kvh, yvk * Kvh, zvl * Kvh, avm * Kvh, hvn * Kvh, wvo * Kvh, J.look(qvp));
		};
		Fn Tvu = (Fn) a128 -> {
			double xvr = J.dbl(a128, 0);
			double yvs = J.dbl(a128, 1);
			double zvt = J.dbl(a128, 2);
			return gv7.t(xvr * Kvh, yvs * Kvh, zvt * Kvh);
		};
		J.call(bvq, Wvd, (Object) (0.0), (Object) (0.1), (Object) (0.0), (Object) (2.2), (Object) (1.9), (Object) (2.4));
		J.call(bvq, Mat.of("foam"), (Object) (0.0), (Object) (-0.95), (Object) (0.0), (Object) (2.2), (Object) (0.35), (Object) (2.0), o2vg);
		Arr q129 = Arr.of(-1.0, 1.0);
		for (int i130 = 0; i130 < q129.size(); i130++) {
			double svv = q129.n(i130);
			gv7.push();
			J.call(Tvu, (Object) (0.4), (Object) (-0.5), (Object) (svv * 1.2));
			gv7.ry((-svv) * 0.4).rx(svv * 0.4);
			J.call(bvq, Wvd, (Object) (0.0), (Object) (0.0), (Object) (svv * 0.7), (Object) (0.9), (Object) (0.22), (Object) (1.4));
			J.call(bvq, Mat.of("foam"), (Object) (-0.2), (Object) (0.0), (Object) (svv * 1.6), (Object) (0.6), (Object) (0.18), (Object) (0.5), o2vg);
			gv7.d--;
		}
		gv7.push();
		J.call(Tvu, (Object) (1.0), (Object) (0.0), (Object) (0.0));
		gv7.rz(-bendv9);
		J.call(bvq, Wvd, (Object) (1.0), (Object) (0.3), (Object) (0.0), (Object) (2.1), (Object) (1.3), (Object) (2.2));
		J.call(bvq, Wvd, (Object) (2.35), (Object) (0.2), (Object) (0.0), (Object) (0.75), (Object) (1.0), (Object) (1.7));
		J.call(bvq, Mat.of("foam"), (Object) (1.0), (Object) (-0.6), (Object) (0.0), (Object) (2.2), (Object) (0.6), (Object) (2.1), o2vg);
		J.call(bvq, Mat.of("foam"), (Object) (2.35), (Object) (-0.5), (Object) (0.0), (Object) (0.7), (Object) (0.5), (Object) (1.7), o2vg);
		Arr q131 = Arr.of(-1.0, 1.0);
		for (int i132 = 0; i132 < q131.size(); i132++) {
			double svw = q131.n(i132);
			J.call(bvq, Mat.of("white"), (Object) (0.7), (Object) (-0.05), (Object) (svw * 1.13), (Object) (0.2), (Object) (0.2), (Object) (0.06), J.obj("g", (Object) (1.0)));
		}
		gv7.d--;
		gv7.push();
		J.call(Tvu, (Object) (-1.0), (Object) (0.0), (Object) (0.0));
		gv7.rz(bendv9);
		J.call(bvq, Wvd, (Object) (-0.8), (Object) (0.1), (Object) (0.0), (Object) (1.8), (Object) (1.6), (Object) (2.0));
		J.call(bvq, Mat.of("foam"), (Object) (-0.8), (Object) (-0.75), (Object) (0.0), (Object) (1.7), (Object) (0.3), (Object) (1.6), o2vg);
		J.call(bvq, Dve, (Object) (-1.0), (Object) (1.0), (Object) (0.0), (Object) (0.8), (Object) (0.4), (Object) (0.25));
		J.call(Tvu, (Object) (-1.7), (Object) (0.0), (Object) (0.0));
		gv7.rz(bendv9 * 1.5);
		J.call(bvq, Wvd, (Object) (-0.7), (Object) (0.05), (Object) (0.0), (Object) (1.5), (Object) (1.1), (Object) (1.3));
		J.call(Tvu, (Object) (-1.4), (Object) (0.0), (Object) (0.0));
		gv7.rz(bendv9 * 2.0);
		J.call(bvq, Wvd, (Object) (-0.5), (Object) (0.0), (Object) (0.0), (Object) (1.2), (Object) (0.65), (Object) (0.7));
		J.call(Tvu, (Object) (-1.1), (Object) (0.0), (Object) (0.0));
		Arr q133 = Arr.of(-1.0, 1.0);
		for (int i134 = 0; i134 < q133.size(); i134++) {
			double svx = q133.n(i134);
			gv7.push().ry(svx * 0.4);
			J.call(bvq, Wvd, (Object) (-0.3), (Object) (0.0), (Object) (svx * 0.6), (Object) (0.9), (Object) (0.22), (Object) (1.2));
			J.call(bvq, Mat.of("foam"), (Object) (-0.5), (Object) (0.0), (Object) (svx * 1.4), (Object) (0.6), (Object) (0.18), (Object) (0.6), o2vg);
			gv7.d--;
		}
		gv7.d--;
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "high-tide", "icon", "tide", "slot", "Q, ultimate", "ult", (Object) true, "dur", (Object) (5.9), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "stance", "label", "Stance", "list", Arr.all(Arr.all("ocean", "Ocean"), Arr.all("frost", "Frost"))), J.obj("id", "finish", "label", "Legendary finish", "list", Arr.all(Arr.all("whale", "Water whale"), Arr.all("spout", "Waterspout")))), "cast", (Fn) a139 -> {
			Cuboids gvy = ((Cuboids) (J.arg(a139, 0)));
			double tvz = J.dbl(a139, 1);
			Obj envw0 = ((Obj) (J.arg(a139, 2)));
			double kw1 = J.dbl(a139, 3);
			Obj ow2 = ((Obj) (J.arg(a139, 4)));
			boolean frostw3 = J.same(((String) (ow2.get("stance"))), "frost");
			double anw4 = Math.floor(tvz * 7.0) % 6.0;
			boolean ownw5 = !(J.t(J.COLOR));
			Arr Ww6 = (ownw5 ? Mat.many("water") : Mat.many("waterG"));
			Arr DPw7 = (ownw5 ? Mat.many("deep") : Mat.many("deepG"));
			Arr Rw8 = Kit.pal((frostw3 ? "frost" : "water"));
			double radw9 = Math.min(14.0, RAD.n(kw1) * J.SZ);
			double diwa = tvz - TI;
			double endwb = (frostw3 ? TS + 0.1 : 4.2);
			boolean frzwc = (frostw3 && tvz > TF);
			if ((tvz > 0.6 && tvz < 4.4)) {
			}
			double spwd = J.out(Kit.seg(tvz, 0.5, 1.15)) * radw9;
			double drwe = Kit.seg(tvz, endwb, endwb + 1.0);
			double nwf = Math.ceil(radw9);
			double Awg = ARM.n(kw1);
			if ((spwd > 0.0 && drwe < 1.0)) {
				{
					double xwh = (-nwf) * 2.0;
					for (; xwh < nwf * 2.0; xwh++) {
						{
							double zwi = (-nwf) * 2.0;
							for (; zwi < nwf * 2.0; zwi++) {
								double cxwj = (xwh + 0.5) / 2.0;
								double czwk = (zwi + 0.5) / 2.0;
								double rwl = J.hypot(cxwj, czwk);
								double idwm = xwh * 31.0 + (zwi * 17.0);
								if (rwl > spwd - (J.rnd(idwm) * 0.4)) {
									continue;
								}
								double gonewn = Kit.seg(drwe, (1.0 - (rwl / radw9)) * 0.6, (1.0 - (rwl / radw9)) * 0.6 + 0.4);
								if (gonewn >= 1.0) {
									continue;
								}
								double awo = Math.atan2(czwk, cxwj);
								double hwp = 0.06;
								boolean foamwq = rwl > spwd - 0.55;
								double cwr = 0.5;
								double swws = Kit.seg(tvz, 1.0, 1.5) * (1.0 - Kit.seg(tvz, TI - 0.1, TI + 0.1));
								double wwt = Math.cos(Awg * (awo - (rwl * 0.42) + (tvz * 2.6)));
								if (((swws > 0.0 && wwt > 0.45) && rwl > 0.5)) {
									double qwu = (wwt - 0.45) / 0.55;
									hwp += (((SWH.n(kw1) * J.SZ) * qwu) * swws) * (0.4 + ((0.6 * rwl) / radw9));
									if (qwu > 0.72) {
										foamwq = true;
									}
									cwr = 0.75;
								}
								double fdwv = (frzwc ? TF - TI : diwa);
								if ((diwa > 0.0 && fdwv < 0.85)) {
									double wrww = 0.4 + ((J.out(fdwv / 0.85) * radw9) * 0.95);
									double qwx = Math.abs(rwl - wrww);
									if (qwx < 0.75) {
										hwp += (((WV.n(kw1) * J.SZ) * (1.0 - (qwx / 0.75))) * (1.0 - (fdwv / 0.95))) * Kit.rr(Math.floor(awo * 6.0) + 40.0, 0.75, 1.15);
										foamwq = (foamwq || qwx < 0.3);
										cwr = 0.8;
									}
								}
								hwp = Math.max(0.06, Kit.snap(hwp, Double.NaN));
								if (((frostw3 && tvz > TS) && hwp > 0.15)) {
									continue;
								}
								Mat mwy = ((frzwc && hwp > 0.1) ? Mat.of("ice") : (foamwq ? Mat.of("foam") : (hwp > 0.3 ? ((Mat) (Ww6.at((anw4 + ((double) ((int) (idwm) & (int) (1.0)))) % 6.0))) : ((Mat) (DPw7.at((anw4 + ((double) ((int) (idwm) & (int) (1.0)))) % 6.0))))));
								gvy.b(mwy, C.n(0.0) + cxwj, hwp / 2.0, C.n(1.0) + czwk, 0.5, hwp, 0.5, J.look((ownw5 ? ((foamwq || frzwc) ? ((Arr) (null)) : Arr.of(1.25, 1.25, 1.2)) : ((Arr) ((foamwq ? Rw8.at(0.0) : (hwp > 0.3 ? Rw8.at(1.0) : Rw8.at(2.0)))))), Kit.snap(cwr * (1.0 - gonewn), 8.0), 0.2, 0.0, xwh * 8.0, zwi * 8.0));
							}
						}
					}
				}
			}
			{
				double iwz = 0.0;
				for (; iwz < 10.0 + (kw1 * 4.0); iwz++) {
					double ux0 = Kit.seg(tvz, iwz * 0.015, iwz * 0.015 + 0.4);
					if ((ux0 > 0.0 && ux0 < 1.0)) {
						double ax1 = iwz * 2.4 + (ux0 * 4.0);
						double rx2 = 1.8 * (1.0 - J.in2(ux0)) + 0.2;
						Kit.mote(gvy, Math.cos(ax1) * rx2, 0.2 + (ux0 * 2.1), CZ + (Math.sin(ax1) * rx2), 0.16, Kit.hue(Rw8, 0.5 - (ux0 * 0.4)), Double.NaN, (Mat) null);
					}
				}
			}
			boolean spoutx3 = (kw1 == 3.0 && J.same(((String) (ow2.get("finish"))), "spout"));
			double stx4 = (spoutx3 ? 9.0 : Arr.of(2.0, 3.0, 4.0, 0.0).n(kw1));
			double topx5 = (spoutx3 ? 9.0 : Arr.of(1.5, 2.2, 3.6, 0.0).n(kw1)) * J.SZ;
			if ((tvz > 2.2 && tvz < TI + 0.25)) {
				{
					double ix6 = 0.0;
					for (; ix6 < stx4; ix6++) {
						double ix6_ = ix6;
						Kit.comet(gvy, (Fn) a135 -> {
				double qx7 = J.dbl(a135, 0);
				double ux8 = Kit.c01((qx7 - 2.2) / (TI - 2.2));
				double ax9 = (ix6_ / stx4) * Kit.TAU - (qx7 * (spoutx3 ? 10.0 : 7.0));
				double vxa = (spoutx3 ? 0.7 + ((1.9 * ux8) * ux8) + (0.5 * (1.0 - ux8)) : Kit.lerp(1.9, 0.55, ux8));
				double yxb = (spoutx3 ? ((ix6_ * 0.37 + (ux8 * 1.4)) % 1.0) * topx5 : J.io(ux8) * topx5);
				double wxc = (spoutx3 ? 0.6 + (2.4 * Math.pow(yxb / topx5, 2.0)) : vxa);
				return Arr.of(C.n(0.0) + (Math.cos(ax9) * wxc), 0.2 + yxb, C.n(1.0) + (Math.sin(ax9) * wxc));
			}, tvz, 20.0 + (kw1 * 6.0), 0.02, 0.26, Rw8, J.obj("from", (Object) (2.2), "to", (Object) TI, "fray", (Object) (0.1)));
					}
				}
			}
			if ((((kw1 == 3.0 && !(spoutx3)) && tvz > 2.25) && tvz < TI + 0.2)) {
				double uxd = Kit.seg(tvz, 2.25, TI);
				double xxe = Kit.lerp(-6.0, 2.4, uxd);
				double yxf = -2.4 + (Math.sin((uxd * Kit.PI) * 0.94) * 7.4);
				double pitxg = Kit.lerp(1.0, -0.95, J.io(uxd));
				double cxh = 0.75 * (1.0 - Kit.seg(tvz, TI, TI + 0.2));
				gvy.push().t(C.n(0.0) + xxe, yxf, C.n(1.0)).rz(pitxg).rx(-0.35);
				tideWhale(gvy, anw4, Kit.lerp(-0.1, 0.16, uxd), Kit.snap(cxh, 8.0), Rw8);
				gvy.d--;
				{
					double ixi = 0.0;
					for (; ixi < 26.0; ixi++) {
						double exj = 2.35 + (ixi * 0.032);
						double dtxk = tvz - exj;
						if (dtxk < 0.0) {
							break;
						}
						double vxl = Kit.seg(exj, 2.25, TI);
						Kit.chunk(gvy, (J.t(ixi % 3.0) ? ((Mat) (Ww6.at((anw4 + ixi) % 6.0))) : Mat.of("foam")), 0.18, 0.24, 0.18, C.n(0.0) + Kit.lerp(-6.0, 2.4, vxl) + Kit.rr(ixi, -3.0, 2.0), -1.6 + (Math.sin((vxl * Kit.PI) * 0.94) * 7.4) + Kit.rr(ixi + 1.0, -0.8, 0.4), C.n(1.0) + Kit.rr(ixi + 2.0, -1.0, 1.0), 1.5, Kit.rr(ixi, -1.0, 2.0), Kit.rr(ixi + 3.0, -1.0, 1.0), dtxk, 500.0 + ixi, 0.5, J.obj("g", (Object) (0.3)));
					}
				}
				Arr q136 = Arr.all(Arr.of(-5.2, 2.3));
				for (int i137 = 0; i137 < q136.size(); i137++) {
					Arr q138 = (Arr) (q136.at(i137));
					double x0xm = q138.n(0);
					double t1xn = q138.n(1);
					Kit.burst(gvy, C.n(0.0) + x0xm, 0.3, C.n(1.0), tvz - t1xn, 0.5, 22.0, 2.0, 0.26, Rw8, 610.0, 0.9);
				}
			}
			if (diwa > 0.0) {
				Kit.burst(gvy, C.n(0.0), 0.6, C.n(1.0), diwa, 0.5, 14.0 + (kw1 * 8.0), 1.2 + (kw1 * 0.5), 0.24, Rw8, 700.0, 0.8);
				{
					double ixo = 0.0;
					for (; ixo < 14.0 + (kw1 * 10.0); ixo++) {
						double axp = J.rnd(ixo) * Kit.TAU;
						double vxq = Kit.rr(ixo + 1.0, 1.5, 3.0 + kw1);
						double sxr = Kit.rr(ixo + 2.0, 0.14, 0.3);
						double qxs = (frzwc ? TF - TI : diwa);
						Obj pxt = Kit.toss(C.n(0.0), 0.4, C.n(1.0), Math.cos(axp) * vxq, Kit.rr(ixo + 3.0, 3.5, 5.5 + (kw1 * 1.4)), Math.sin(axp) * vxq, qxs, sxr / 2.0, 16.0);
						if ((frostw3 && tvz > TS)) {
							Kit.chunk(gvy, Mat.of("ice"), sxr, sxr, sxr, pxt.n("x"), pxt.n("y"), pxt.n("z"), 0.0, 0.5, 0.0, tvz - TS, 800.0 + ixo, 0.5, J.obj("g", (Object) (0.15)));
						} else if (pxt.n("rest") <= 0.05) {
							gvy.b((frzwc ? Mat.of("ice") : (J.t(ixo % 3.0) ? ((Mat) (Ww6.at((anw4 + ixo) % 6.0))) : Mat.of("foam"))), pxt.n("x"), pxt.n("y"), pxt.n("z"), sxr, sxr, sxr, J.look(null, 1.0, 0.3));
						}
					}
				}
			}
			if ((frostw3 && tvz > TS)) {
				double wrxu = 0.4 + ((J.out((TF - TI) / 0.85) * radw9) * 0.95);
				{
					double ixv = 0.0;
					for (; ixv < 26.0 + (kw1 * 14.0); ixv++) {
						double axw = (ixv / (26.0 + (kw1 * 14.0))) * Kit.TAU;
						double sxx = Kit.rr(ixv, 0.22, 0.5);
						Kit.chunk(gvy, (J.t(ixv % 5.0) ? Mat.of("ice") : Mat.of("snow")), sxx, sxx * 0.8, sxx, C.n(0.0) + (Math.cos(axw) * wrxu), Kit.rr(ixv, 0.2, WV.n(kw1) * 0.7), C.n(1.0) + (Math.sin(axw) * wrxu), Math.cos(axw) * Kit.rr(ixv + 1.0, 0.5, 2.5), Kit.rr(ixv + 2.0, 1.0, 3.6), Math.sin(axw) * Kit.rr(ixv + 1.0, 0.5, 2.5), tvz - TS, 900.0 + ixv, 0.75, J.obj("g", (Object) (0.12)));
					}
				}
			}
			double upxy = J.back(Kit.seg(tvz, 0.02, 0.35));
			double slxz = J.in2(Kit.seg(tvz, 0.42, 0.5));
			double u2y0 = J.back(Kit.seg(tvz, 2.2, 2.7));
			double dny1 = J.in2(Kit.seg(tvz, TI - 0.12, TI));
			double rcy2 = J.io(Kit.seg(tvz, 4.0, 4.5));
			return null;
		}));
	}
}
