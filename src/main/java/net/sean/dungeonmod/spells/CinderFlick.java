package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class CinderFlick {
	static final double CZ = 5.5;
	static final Arr SHOT = Arr.of(0.3, 0.85, 1.4);
	static final double FLY = 0.3;

	private CinderFlick() {
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "cinder-flick", "icon", "cinder", "slot", "Left click", "dur", (Object) (2.6), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "flight", "label", "Flight", "list", Arr.all(Arr.all("toss", "Toss"), Arr.all("curve", "Curveball"), Arr.all("skip", "Skip off the floor")))), "hits", (Fn) a60 -> {
			double klq = J.dbl(a60, 0);
			Arr Flr = ((Arr) (J.arg(a60, 1)));
			return Flr.map((Fn) a59 -> {
				Arr fls = ((Arr) (J.arg(a59, 0)));
				double ilt = J.dbl(a59, 1);
				return SHOT.filter((Fn) a57 -> {
					double slu = J.dbl(a57, 0);
					double nlv = J.dbl(a57, 1);
					return (Object) ((klq == 3.0 ? ilt < 3.0 : nlv % Flr.size() == ilt));
				}).map((Fn) a58 -> {
					double slw = J.dbl(a58, 0);
					return (Object) (slw + FLY);
				});
			});
		}, "cast", (Fn) a68 -> {
			Cuboids glx = ((Cuboids) (J.arg(a68, 0)));
			double tly = J.dbl(a68, 1);
			Obj envlz = ((Obj) (J.arg(a68, 2)));
			double km0 = J.dbl(a68, 3);
			Obj om1 = ((Obj) (J.arg(a68, 4)));
			Arr Fm2 = ((Arr) (J.arg(a68, 5)));
			Arr Rm3 = Kit.pal("fire");
			double sm4 = Kit.pick(km0, Arr.of(0.24, 0.28, 0.32, 0.4)) * J.SZ;
			double tailm5 = Kit.pick(km0, Arr.of(6.0, 9.0, 11.0, 16.0));
			J.shots(SHOT, (Fn) a65 -> {
				double s0m6 = J.dbl(a65, 0);
				double nm7 = J.dbl(a65, 1);
				{
					double bm8 = 0.0;
					for (; bm8 < ((km0 == 3.0 ? 3.0 : 1.0)); bm8++) {
						Arr fm9 = ((Arr) (Fm2.at((km0 == 3.0 ? bm8 : nm7) % Fm2.size())));
						Arr Ama = Arr.of(0.42, 1.55, CZ - 0.9);
						Arr Bmb = Arr.of(fm9.n(0.0), 1.2, fm9.n(1.0) + 0.25);
						double phmc = (bm8 * Kit.TAU) / 3.0;
						Fn atmi = (Fn) a61 -> {
					double qmd = J.dbl(a61, 0);
					double ume = Kit.c01((qmd - s0m6) / FLY);
					double wmf = (km0 == 3.0 ? Math.sin(ume * Kit.PI) * 0.55 : 0.0);
					double sidemg = (J.same(((String) (om1.get("flight"))), "curve") ? (Math.sin(ume * Kit.PI) * 1.8) * (J.t(nm7 % 2.0) ? -1.0 : 1.0) : 0.0);
					double ymh = (J.same(((String) (om1.get("flight"))), "skip") ? (ume < 0.42 ? Kit.lerp(Ama.n(1.0), 0.12, ume / 0.42) : 0.12 + (Math.sin(Kit.c01((ume - 0.42) / 0.58) * 2.1) * 1.27)) : Kit.lerp(Ama.n(1.0), Bmb.n(1.0), ume) + (Math.sin(ume * Kit.PI) * 0.35));
					return Arr.of(Kit.lerp(Ama.n(0.0), Bmb.n(0.0), ume) + (Math.cos(ume * 9.0 + phmc) * wmf) + sidemg, ymh + ((Math.sin(ume * 9.0 + phmc) * wmf) * (J.same(((String) (om1.get("flight"))), "skip") ? 0.3 : 0.7)), Kit.lerp(Ama.n(2.0), Bmb.n(2.0), ume));
				};
						if (J.same(((String) (om1.get("flight"))), "skip")) {
							Arr pmj = ((Arr) (J.call(atmi, (Object) (s0m6 + (FLY * 0.42)))));
							Kit.burst(glx, pmj.n(0.0), 0.1, pmj.n(2.0), tly - s0m6 - (FLY * 0.42), 0.25, 5.0 + (km0 * 2.0), 0.5, 0.13, Rm3, nm7 * 7.0 + bm8, Double.NaN);
						}
						double dtmk = tly - s0m6;
						if ((dtmk > 0.0 && dtmk < FLY + ((tailm5 * 0.013) * J.TRAIL))) {
							Kit.comet(glx, atmi, tly, tailm5, 0.013, sm4, Rm3, J.obj("from", (Object) s0m6, "to", (Object) (s0m6 + FLY), "rise", (Object) (0.15), "fray", (Object) (0.14), "lick", (Object) (0.25 + (km0 * 0.06))));
							if ((km0 == 2.0 && dtmk < FLY)) {
								Arr q62 = Arr.of(0.0, Kit.PI);
								for (int i63 = 0; i63 < q62.size(); i63++) {
									double qml = q62.n(i63);
									Kit.comet(glx, (Fn) a64 -> {
					double wmm = J.dbl(a64, 0);
					Arr pmn = ((Arr) (J.call(atmi, (Object) wmm)));
					double amo = wmm * 26.0 + qml;
					return Arr.of(pmn.n(0.0) + (Math.cos(amo) * 0.34), pmn.n(1.0) + (Math.sin(amo) * 0.34), pmn.n(2.0));
				}, tly, 6.0, 0.012, 0.13, Rm3, J.obj("from", (Object) s0m6, "fray", (Object) (0.05)));
								}
							}
						}
						Kit.burst(glx, Bmb.n(0.0), Bmb.n(1.0), Bmb.n(2.0) + 0.1, dtmk - FLY, 0.32 + (km0 * 0.06), Kit.pick(km0, Arr.of(6.0, 9.0, 13.0, 20.0)), Kit.pick(km0, Arr.of(0.5, 0.7, 0.95, 1.6)), Kit.pick(km0, Arr.of(0.14, 0.16, 0.19, 0.27)), Rm3, nm7 * 31.0 + (bm8 * 11.0), Double.NaN);
						if (((km0 > 0.0 && dtmk > FLY) && tly < 2.4)) {
							Kit.mote(glx, Bmb.n(0.0) + ((nm7 - 1.0) * 0.14), Bmb.n(1.0) - 0.1 + (nm7 * 0.09), Bmb.n(2.0), 0.16 + (0.03 * Math.sin(tly * 14.0 + nm7)), Kit.hue(Rm3, 0.15 + (0.15 * (Math.floor(tly * 8.0 + nm7) % 2.0))), 1.0 - Kit.seg(tly, 2.1, 2.4), (Mat) null);
						}
					}
				}
				return null;
			});
			double thmp = 0.0;
			Arr q66 = SHOT;
			for (int i67 = 0; i67 < q66.size(); i67++) {
				double s0mq = q66.n(i67);
				double qmr = tly - s0mq;
				if ((qmr > -0.16 && qmr < 0.3)) {
					thmp = (qmr < 0.0 ? (-0.6) * Kit.seg(qmr, -0.16, 0.0) : 1.0 - Kit.seg(qmr, 0.06, 0.3));
				}
			}
			return null;
		}));
	}
}
