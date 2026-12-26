package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class PocketMoon {
	static final double CZ = 5.0;
	static final Arr SHOT = Arr.of(0.42, 1.12, 1.82);
	static final double FLY = 0.34;
	static final Arr SIZE = Arr.of(0.2, 0.26, 0.32, 0.4);

	private PocketMoon() {
	}

	static void moon(Cuboids g30r, double r30s, String kind30t, Arr R30u, double t30v, double p5) {
		double n30w = Double.isNaN(p5) ? 3.0 : p5;
		Kit.orb(g30r, r30s, n30w, (Fn) a559 -> {
			double x30x = J.dbl(a559, 0);
			double y30y = J.dbl(a559, 1);
			double z30z = J.dbl(a559, 2);
			double a310 = J.dbl(a559, 3);
			double b311 = J.dbl(a559, 4);
			double c312 = J.dbl(a559, 5);
			if (J.same(kind30t, "moon")) {
				double cr313 = J.rnd(a310 * 3.1 + (b311 * 7.7) + (c312 * 5.3));
				return J.obj("k", Kit.hue(R30u, (cr313 > 0.78 ? 0.62 : (cr313 > 0.55 ? 0.4 : 0.12 + ((1.0 - y30y) * 0.12)))), "g", (Object) (0.9));
			}
			if (J.same(kind30t, "stone")) {
				return J.obj("k", (Math.abs(Math.sin(a310 * 2.0 + (b311 * 3.0) + c312)) > 0.85 ? Kit.hue(R30u, 0.08) : Arr.of(0.3, 0.27, 0.33)), "g", (Object) ((Math.abs(Math.sin(a310 * 2.0 + (b311 * 3.0) + c312)) > 0.85 ? 1.0 : 0.35)));
			}
			boolean edge314 = Math.abs(a310) + Math.abs(b311) + Math.abs(c312) > n30w * 1.45;
			return J.obj("k", (edge314 ? Kit.hue(R30u, 0.1) : Kit.INK), "g", (Object) (1.0));
		});
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "pocket-moon", "school", "gravity", "slot", "Left click", "dur", (Object) (3.0), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "moon", "label", "Moon", "list", Arr.all(Arr.all("moon", "Moon"), Arr.all("stone", "Cracked stone"), Arr.all("hole", "Dark bead"))), J.obj("id", "sling", "label", "Path", "list", Arr.all(Arr.all("swing", "Swings wide"), Arr.all("straight", "Straight"), Arr.all("drop", "Falls from above")))), "cast", (Fn) a565 -> {
			Cuboids g315 = ((Cuboids) (J.arg(a565, 0)));
			double t316 = J.dbl(a565, 1);
			Obj env317 = ((Obj) (J.arg(a565, 2)));
			double k318 = J.dbl(a565, 3);
			Obj o319 = ((Obj) (J.arg(a565, 4)));
			Arr F31a = ((Arr) (J.arg(a565, 5)));
			Arr R31b = Kit.pal("gravity");
			double S31c = Math.sqrt(J.SZ);
			double r31d = SIZE.n(k318) * S31c;
			Fn home31f = (Fn) a560 -> {
				double q31e = J.dbl(a560, 0);
				return Arr.of(0.45 + ((Math.cos(q31e * 8.0) * 0.55) * S31c), 2.35 + (Math.sin(q31e * 8.0) * 0.18), CZ - 1.4 + ((Math.sin(q31e * 8.0) * 0.55) * S31c));
			};
			Arr[] where31g = {((Arr) (J.call(home31f, (Object) t316)))};
			double[] flying31h = {0.0};
			J.shots(SHOT, (Fn) a562 -> {
				double s31i = J.dbl(a562, 0);
				double n31j = J.dbl(a562, 1);
				Arr f31k = ((Arr) (F31a.at(n31j % F31a.size())));
				double u31l = (t316 - s31i) / FLY;
				double b31m = (t316 - s31i - FLY) / 0.3;
				double sd31n = (J.t(n31j % 2.0) ? 1.0 : -1.0);
				Arr H31o = ((Arr) (J.call(home31f, (Object) s31i)));
				Arr T31p = Arr.of(f31k.n(0.0), 1.35, f31k.n(1.0) + 0.3);
				Fn P31v = (Fn) a561 -> {
					double v31q = J.dbl(a561, 0);
					double w31r = Math.sin(v31q * Kit.PI);
					double x31s = Kit.lerp(H31o.n(0.0), T31p.n(0.0), v31q);
					double y31t = Kit.lerp(H31o.n(1.0), T31p.n(1.0), v31q);
					double z31u = Kit.lerp(H31o.n(2.0), T31p.n(2.0), v31q);
					return (J.same(((String) (o319.get("sling"))), "swing") ? Arr.of(x31s + ((sd31n * w31r) * 1.9), y31t + (w31r * 0.2), z31u) : (J.same(((String) (o319.get("sling"))), "drop") ? Arr.of(x31s, y31t + (w31r * 2.8), z31u) : Arr.of(x31s, y31t, z31u)));
				};
				if ((u31l > 0.0 && u31l < 1.0)) {
					double e31w = J.in2(u31l) * 0.7 + (u31l * 0.3);
					where31g[0] = ((Arr) (J.call(P31v, (Object) e31w)));
					flying31h[0] = 1.0;
					{
						double j31x = 1.0;
						for (; j31x <= Math.floor((3.0 + (k318 * 2.0)) * J.TRAIL + .5); j31x++) {
							double v31y = e31w - (j31x * 0.05);
							if (v31y > 0.0) {
								Arr p31z = ((Arr) (J.call(P31v, (Object) v31y)));
								Kit.mote(g315, p31z.n(0.0), p31z.n(1.0), p31z.n(2.0), r31d * (1.1 - (j31x * 0.11)), Kit.hue(R31b, 0.25 + (j31x * 0.1)), 0.75 - (j31x * 0.06), (Mat) null);
								if ((k318 == 3.0 && J.t(j31x % 2.0))) {
									Kit.mote(g315, p31z.n(0.0) + Kit.rr(j31x, -0.4, 0.4), p31z.n(1.0) + Kit.rr(j31x + 3.0, -0.4, 0.4), p31z.n(2.0), 0.12, Kit.hue(R31b, 0.5), Double.NaN, (Mat) null);
								}
							}
						}
					}
				}
				if ((b31m > 0.0 && b31m < 1.0)) {
					double e320 = J.io(b31m);
					Arr h321 = ((Arr) (J.call(home31f, (Object) t316)));
					where31g[0] = Arr.of(Kit.lerp(T31p.n(0.0), h321.n(0.0), e320) - ((sd31n * Math.sin(b31m * Kit.PI)) * 1.2), Kit.lerp(T31p.n(1.0), h321.n(1.0), e320) + (Math.sin(b31m * Kit.PI) * 0.9), Kit.lerp(T31p.n(2.0), h321.n(2.0), e320));
				}
				double dt322 = t316 - s31i - FLY;
				if (dt322 > 0.0) {
					Kit.burst(g315, T31p.n(0.0), T31p.n(1.0), T31p.n(2.0), dt322, 0.28, 5.0 + (k318 * 3.0), 0.6, 0.14, R31b, n31j * 9.0, Double.NaN);
					if (dt322 < 0.45) {
						{
							double q323 = 0.0;
							for (; q323 < (1.0 + ((k318 > 0.0) ? 1.0 : 0.0) + ((k318 > 2.0) ? 1.0 : 0.0)); q323++) {
								double v324 = dt322 / 0.45 - (q323 * 0.15);
								if (v324 > 0.0) {
									g315.push().t(f31k.n(0.0), 0.05, f31k.n(1.0));
									Kit.hoop(g315, ((1.5 + (k318 * 0.35)) * S31c) * (1.0 - J.out(v324)) + 0.15, 0.1, R31b, 0.15 + (v324 * 0.5), 1.0 - v324, J.obj("step", (Object) (0.2)));
									g315.d--;
								}
							}
						}
						if (k318 > 1.0) {
							{
								double j325 = 0.0;
								for (; j325 < 6.0 + (k318 * 2.0); j325++) {
									double a326 = j325 * 2.4;
									Kit.chunk(g315, Mat.of("stone"), 0.14, 0.1, 0.14, f31k.n(0.0) + (Math.cos(a326) * 0.5), 0.05, f31k.n(1.0) + (Math.sin(a326) * 0.5), Math.cos(a326) * 0.7, Kit.rr(j325 + n31j, 1.5, 3.0), Math.sin(a326) * 0.7, dt322, n31j * 20.0 + j325, 0.3, (Obj) null);
								}
							}
						}
					}
					if ((k318 > 1.0 && dt322 < 1.4)) {
						Kit.stain(g315, Mat.of("black"), f31k.n(0.0), f31k.n(1.0), 0.75 * S31c, 0.6 * (1.0 - Kit.seg(dt322, 0.9, 1.4)), n31j * 5.0, (Obj) null, Double.NaN);
					}
					if (dt322 < 0.12) {
					}
				}
				return null;
			});
			double gr327 = J.back(Kit.seg(t316, 0.05, 0.3)) * (1.0 - Kit.seg(t316, 2.65, 2.95));
			if (gr327 > 0.05) {
				g315.push().t(where31g[0].n(0.0), where31g[0].n(1.0), where31g[0].n(2.0)).ry(t316 * 3.0);
				moon(g315, r31d * gr327, ((String) (o319.get("moon"))), R31b, t316, (k318 > 1.0 ? 4.0 : 3.0));
				if (k318 > 0.0) {
					g315.rx(0.45).ry((-t316) * 5.0);
					Kit.hoop(g315, (r31d * 1.75) * gr327, 0.07, R31b, 0.25, 0.9, J.obj("step", (Object) (0.16), "gap", (Object) (3.0)));
					if (k318 == 3.0) {
						Kit.hoop(g315, (r31d * 2.2) * gr327, 0.06, R31b, 0.5, Kit.xc(0.7), J.obj("step", (Object) (0.16), "gap", (Object) (2.0)));
					}
				}
				g315.d--;
				if (k318 == 3.0) {
					{
						double j328 = 0.0;
						for (; j328 < 5.0; j328++) {
							double a329 = t316 * 6.0 + (j328 * 1.26);
							Kit.mote(g315, where31g[0].n(0.0) + ((Math.cos(a329) * r31d) * 2.6), where31g[0].n(1.0) + (Math.sin(a329 * 1.3) * r31d), where31g[0].n(2.0) + ((Math.sin(a329) * r31d) * 2.6), 0.1, Arr.of(0.42, 0.38, 0.44), Double.NaN, (Mat) null);
						}
					}
				}
				if (k318 > 0.0) {
				}
			}
			double th32a = 0.0;
			Arr q563 = SHOT;
			for (int i564 = 0; i564 < q563.size(); i564++) {
				double s32b = q563.n(i564);
				double q32c = t316 - s32b;
				if ((q32c > -0.25 && q32c < 0.35)) {
					th32a = (q32c < 0.0 ? (-0.7) * Kit.seg(q32c, -0.25, -0.03) : 1.0 - Kit.seg(q32c, 0.08, 0.35));
				}
			}
			return null;
		}));
	}
}
