package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Heartwood {
	static final double CZ = 7.6;
	static final double T0 = 0.85;
	static final double TF = 5.9;
	static final Arr HT = Arr.of(2.7, 3.7, 4.9, 6.5);
	static final Arr BR = Arr.of(5.0, 6.0, 8.0, 11.0);
	static final Arr RAD = Arr.of(2.4, 3.2, 4.2, 5.6);
	static final Arr HEAL = Arr.of(3.1, 4.45, 5.8);
	static final Arr VOL = Arr.of(2.95, 4.3, 5.65);
	static final Arr VN = Arr.of(1.0, 1.0, 2.0, 3.0);
	static final double SPD = 19.0;
	static final Arr RH = Arr.of(4.7, 5.1, 5.6, 6.3);
	static final Arr FT = Arr.all(Arr.of(1.9, 0.7), Arr.of(-2.4, -0.3), Arr.of(2.9, -3.0), Arr.of(-2.0, -4.7), Arr.of(0.8, -5.1));
	static final Arr MN = Arr.of(1.0, 2.0, 2.0, 3.0);
	static final Arr MATES = Arr.all(Arr.all((Object) (-0.9), (Object) (2.1), (Object) (0.0), "bers"), Arr.all((Object) (4.2), (Object) (-0.9), (Object) (1.2), "mark"), Arr.all((Object) (-4.5), (Object) (-2.6), (Object) (-1.4), "mage"));
	static final Obj SEASON = J.obj("blossom", Arr.all("rose", "nature"), "leaf", Arr.all("nature", "gold"), "autumn", Arr.all("autumn", "gold"));
	static final Obj memo = new Obj();

	private Heartwood() {
	}

	static Arr shots(double k23q, double v23r, Arr F23s) {
		Arr out23t = new Arr();
		F23s.forEach((Fn) a368 -> {
			Arr f23u = ((Arr) (J.arg(a368, 0)));
			double i23v = J.dbl(a368, 1);
			{
				double j23w = 0.0;
				for (; j23w < ((J.t(v23r) ? 1.0 : 2.0 + ((k23q > 1.0) ? 1.0 : 0.0))); j23w++) {
					out23t.push(Arr.all(Arr.of(f23u.n(0.0), 0.75 + (j23w * 0.4) + ((i23v % 2.0) * 0.15), f23u.n(1.0)), (Object) (i23v * 0.035 + (j23w * 0.07)), (Object) (i23v + 1.0)));
				}
			}
			return null;
		});
		if (!(J.t(v23r))) {
			{
				double i23x = 0.0;
				for (; i23x < 4.0 + (k23q * 4.0); i23x++) {
					double a23y = i23x * 2.4 + 1.1;
					double d23z = 3.0 + (J.rnd(i23x) * (1.4 + (k23q * 0.7)));
					out23t.push(Arr.all(Arr.of(Kit.AIM.n(0.0) + (Math.cos(a23y) * d23z), 0.08, Kit.AIM.n(1.0) + (Math.sin(a23y) * d23z)), (Object) (J.rnd(i23x + 5.0) * 0.2), (Object) (0.0)));
				}
			}
		}
		return out23t;
	}

	static void stick(Cuboids g240, Arr p241, Arr d242, double L243, double s244, Arr B245, Arr G246, double c247, double seed248) {
		Kit.facing(g240, p241, Arr.of(p241.n(0.0) + d242.n(0.0), p241.n(1.0) + d242.n(1.0), p241.n(2.0) + d242.n(2.0)));
		double w249 = 0.15 * s244;
		double H24a = L243 * 0.2;
		Kit.cell(g240, 0.0, 0.0, (-H24a) * 0.4, w249 * 0.4, w249 * 0.4, H24a * 0.8, Kit.hue(B245, 0.02), c247, 0.9);
		Kit.cell(g240, 0.0, 0.0, (-H24a) * 1.1, w249 * 0.75, w249 * 0.75, H24a * 0.7, Kit.hue(B245, 0.16), c247, 0.85);
		Kit.cell(g240, 0.0, 0.0, (-H24a) * 2.2, w249, w249, H24a * 1.6, Kit.hue(B245, 0.5), c247, 0.7);
		Kit.cell(g240, 0.0, 0.0, (-H24a) * 3.9, w249 * 0.9, w249 * 0.9, H24a * 1.9, Kit.hue(B245, 0.62), c247, 0.7);
		if (J.t(seed248 % 2.0)) {
			g240.push().t(w249 * 0.5, w249 * 0.5, (-H24a) * 3.2).rz(0.6).ry(0.5);
			Kit.cell(g240, 0.1 * s244, 0.0, 0.0, 0.2 * s244, 0.04, 0.11 * s244, Kit.hue(G246, 0.25), c247, 0.9);
			g240.d--;
		}
		g240.d--;
	}

	static Obj tree(double k24b, double S24c) {
		return (((((Obj) (J.idx(memo, ((J.str(k24b) + "_") + J.str(S24c)))))) != null) ? ((Obj) (J.idx(memo, ((J.str(k24b) + "_") + J.str(S24c))))) : ((Obj) (J.set(memo, ((J.str(k24b) + "_") + J.str(S24c)), ((Obj) (J.call((Fn) a371 -> {
			double H24d = HT.n(k24b) * S24c;
			Arr tips24e = new Arr();
			Arr arms24f = new Arr();
			{
				double i24g = 0.0;
				for (; i24g < BR.n(k24b); i24g++) {
					double a24h = i24g * 2.4 + 0.5;
					double u24i = i24g / BR.n(k24b);
					double y024j = H24d * (0.62 + (0.36 * u24i));
					double L24k = ((2.0 + (k24b * 0.6)) * S24c) * (1.15 - (u24i * 0.5));
					Arr p024l = Arr.of(Math.cos(a24h) * 0.25, y024j, Math.sin(a24h) * 0.25);
					Arr p124m = Arr.of((Math.cos(a24h) * L24k) * 0.5, y024j + (L24k * 0.34), (Math.sin(a24h) * L24k) * 0.5);
					Arr p224n = Arr.of(Math.cos(a24h + 0.2) * L24k, y024j + (L24k * 0.5), Math.sin(a24h + 0.2) * L24k);
					arms24f.push(Arr.all(p024l, p124m, (Object) (0.2 + (k24b * 0.02))), Arr.all(p124m, p224n, (Object) (0.14)));
					tips24e.push(Arr.all(p224n, (Object) (1.0)));
					Arr q369 = Arr.of(-1.0, 1.0);
					for (int i370 = 0; i370 < q369.size(); i370++) {
						double s24o = q369.n(i370);
						double b24p = a24h + (s24o * 0.8);
						Arr e24q = Arr.of(p124m.n(0.0) + ((Math.cos(b24p) * L24k) * 0.45), p124m.n(1.0) + (L24k * 0.3) + (s24o * 0.1), p124m.n(2.0) + ((Math.sin(b24p) * L24k) * 0.45));
						arms24f.push(Arr.all(p124m, e24q, (Object) (0.11)));
						tips24e.push(Arr.all(e24q, (Object) (0.85)));
					}
				}
			}
			tips24e.push(Arr.all(Arr.of(0.0, H24d + (0.8 * S24c), 0.0), (Object) (1.2)));
			return J.obj("H", (Object) H24d, "tips", tips24e, "arms", arms24f);
		})))))));
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "heartwood", "school", "nature", "ult", (Object) true, "slot", "Q, ultimate", "dur", (Object) (8.2), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "season", "label", "Season", "list", Arr.all(Arr.all("blossom", "Spring"), Arr.all("leaf", "Summer"), Arr.all("autumn", "Autumn"))), J.obj("id", "sticks", "label", "Sticks", "list", Arr.all(Arr.all("fly", "Shoot out of the trunk"), Arr.all("rise", "Shoot up from the floor"))), J.obj("id", "end", "label", "Finish", "list", Arr.all(Arr.all("whirl", "Leaves whirl out"), Arr.all("rain", "Golden rain")))), "hits", (Fn) a378 -> {
			double k24r = J.dbl(a378, 0);
			Arr F24s = ((Arr) (J.arg(a378, 1)));
			Obj o24t = ((Obj) (J.arg(a378, 2)));
			return F24s.map((Fn) a377 -> {
				Arr f24u = ((Arr) (J.arg(a377, 0)));
				double i24v = J.dbl(a377, 1);
				return J.from(J.obj("length", (Object) (VN.n(k24r))), (Fn) a375 -> {
					Object _24w = J.arg(a375, 0);
					double v24x = J.dbl(a375, 1);
					return (J.same(((String) (o24t.get("sticks"))), "rise") ? Arr.of(VOL.n(v24x) + (i24v * 0.05) + 0.03) : shots(k24r, v24x, F24s).filter((Fn) a372 -> {
						Arr q24y = ((Arr) (J.arg(a372, 0)));
						return (Object) (q24y.n(2.0) == i24v + 1.0);
					}).map((Fn) a374 -> {
						Arr q373 = (Arr) (J.arg(a374, 0));
						Arr to24z = ((Arr) (q373.at(0)));
						double wait250 = q373.n(1);
						return (Object) (VOL.n(v24x) + wait250 + (Math.max(0.0, J.hypot(to24z.n(0.0) - Kit.AIM.n(0.0), to24z.n(2.0) - Kit.AIM.n(1.0)) - 0.75) / SPD));
					}));
				}).flat().sort((Fn) a376 -> {
					double x251 = J.dbl(a376, 0);
					double y252 = J.dbl(a376, 1);
					return (Object) (x251 - y252);
				});
			});
		}, "cast", (Fn) a408 -> {
			Cuboids g253 = ((Cuboids) (J.arg(a408, 0)));
			double t254 = J.dbl(a408, 1);
			Obj env255 = ((Obj) (J.arg(a408, 2)));
			double k256 = J.dbl(a408, 3);
			Obj o257 = ((Obj) (J.arg(a408, 4)));
			Arr F258 = ((Arr) (J.arg(a408, 5)));
			Obj cam259 = ((Obj) (J.arg(a408, 6)));
			double S25a = Math.sqrt(J.SZ);
			Arr G25b = Kit.pal("nature");
			Arr Y25c = Kit.pal("gold");
			Arr q379 = (Arr) (((Arr) (J.idx(SEASON, ((String) (o257.get("season")))))).map((Fn) z -> Kit.pal(((String) (J.arg(z, 0))))));
			Arr L125d = ((Arr) (q379.at(0)));
			Arr L225e = ((Arr) (q379.at(1)));
			Arr B25f = Kit.pal("time");
			Obj T25g = tree(k256, S25a);
			double X25h = Kit.AIM.n(0.0);
			double Z25i = Kit.AIM.n(1.0);
			double dt25j = t254 - TF;
			double beat25m = J.max(HEAL.map((Fn) a380 -> {
				double h25k = J.dbl(a380, 0);
				double j25l = J.dbl(a380, 1);
				return (Object) ((t254 > h25k - 0.12 ? Math.exp((-Math.abs(t254 - h25k)) * 4.0) * (J.t(j25l) ? 0.5 : 1.0) : 0.0));
			}));
			double gone25n = Kit.seg(t254, 6.7, 7.9);
			double c025o = 1.0 - gone25n;
			double gr25p = Kit.seg(t254, 1.1, 2.7);
			double r25q = RAD.n(k256) * J.SZ;
			if (k256 > 0.0) {
			}
			if ((t254 > T0 && gone25n < 1.0)) {
			}
			if (t254 < T0) {
				double u25r = J.in2(Kit.seg(t254, 0.3, T0));
				Arr p25s = Arr.of(Kit.lerp(0.45, X25h, u25r), Kit.lerp(2.6, 0.15, u25r) + (Math.sin(u25r * Kit.PI) * 2.2), Kit.lerp(CZ - 1.35, Z25i, u25r));
				Arr q381 = Arr.all(Arr.of(0.34, 0.3), Arr.of(0.2, 0.02));
				for (int i382 = 0; i382 < q381.size(); i382++) {
					Arr q383 = (Arr) (q381.at(i382));
					double s25t = q383.n(0);
					double h25u = q383.n(1);
					g253.push().t(p25s.n(0.0), p25s.n(1.0), p25s.n(2.0)).ry(t254 * 7.0).rx(t254 * 5.0).box(Mat.of("mote"), (s25t * J.back(Kit.seg(t254, 0.0, 0.25))) * (h25u < 0.1 ? 1.3 : 1.0), s25t, s25t, J.look(Kit.hue(Y25c, h25u), 1.0, 1.0)).pop();
				}
				Kit.shed(g253, (Fn) a384 -> {
				double q25v = J.dbl(a384, 0);
				double v25w = J.in2(Kit.seg(q25v, 0.3, T0));
				return Arr.of(Kit.lerp(0.45, X25h, v25w), Kit.lerp(2.6, 0.15, v25w) + (Math.sin(v25w * Kit.PI) * 2.2), Kit.lerp(CZ - 1.35, Z25i, v25w));
			}, t254, 0.3, T0, 12.0 + (k256 * 5.0), Y25c, 3.0, J.obj("v", (Object) (0.6), "fall", (Object) (1.0)));
			}
			double pd25x = t254 - T0;
			if (pd25x > 0.0) {
				Kit.burst(g253, X25h, 0.2, Z25i, pd25x, 0.45, 14.0 + (k256 * 5.0), 1.3, 0.18, G25b, 5.0, 0.8);
				{
					double i25y = 0.0;
					for (; i25y < (1.0 + ((k256 > 1.0) ? 1.0 : 0.0)); i25y++) {
						if ((pd25x > i25y * 0.15 && pd25x < 0.9)) {
							g253.push().t(X25h, 0.05, Z25i);
							Kit.hoop(g253, (J.out((pd25x - (i25y * 0.15)) / 0.9) * r25q) * 1.2, 0.12, G25b, 0.1 + (pd25x * 0.6), 1.0 - (pd25x / 0.9), (Obj) null);
							g253.d--;
						}
					}
				}
			}
			if (k256 > 0.0) {
				{
					double i25z = 0.0;
					for (; i25z < (Kit.nn((k256 == 3.0 ? 230.0 : 60.0 + (k256 * 30.0)))); i25z++) {
						double a260 = i25z * 2.4;
						double d261 = (r25q * 1.05) * Math.sqrt(J.rnd(i25z + 2.0));
						double s0262 = T0 + 0.15 + (d261 * 0.16);
						double q263 = J.back(Kit.seg(t254, s0262, s0262 + 0.3)) * (1.0 - Kit.seg(t254, 6.6 + (J.rnd(i25z) * 0.4), 7.2 + (J.rnd(i25z) * 0.5)));
						if (q263 <= 0.0) {
							continue;
						}
						double x264 = X25h + (Math.cos(a260) * d261);
						double z265 = Z25i + (Math.sin(a260) * d261);
						double h266 = Kit.rr(i25z, 0.14, 0.4) * q263;
						g253.b(Mat.of("mote"), x264, h266 / 2.0, z265, 0.07, h266, 0.07, J.look(Kit.hue(G25b, 0.3 + (J.rnd(i25z + 3.0) * 0.45)), 1.0, 0.7));
						if ((k256 > 1.0 && i25z % 6.0 == 0.0)) {
							Kit.cell(g253, x264, h266 + 0.05, z265, 0.2, 0.08, 0.08, Kit.hue(L125d, 0.15), 1.0, Double.NaN);
							Kit.cell(g253, x264, h266 + 0.05, z265, 0.08, 0.08, 0.2, Kit.hue(L125d, 0.15), 1.0, Double.NaN);
							Kit.cell(g253, x264, h266 + 0.08, z265, 0.08, 0.08, 0.08, ((Arr) (Y25c.at(0.0))), 1.0, 1.0);
						}
					}
				}
			}
			double NR267 = 5.0 + (k256 * 2.0);
			{
				double i268 = 0.0;
				for (; i268 < NR267; i268++) {
					double a269 = i268 * 2.4 + 0.4;
					double R126a = r25q * Kit.rr(i268, 0.5, 0.8);
					double m26b = Math.max(5.0, Math.floor(R126a / 0.24 + .5));
					double q26c = Kit.seg(t254, T0 + 0.1, 1.7 + (J.rnd(i268) * 0.3));
					Object p26d = null;
					{
						double j26e = 0.0;
						for (; j26e <= m26b; j26e++) {
							double u26f = j26e / m26b;
							if (u26f > q26c) {
								break;
							}
							double w26g = (Math.sin(u26f * 8.0 + (i268 * 2.0)) * 0.22) * u26f;
							Arr e26h = Arr.of(X25h + ((Math.cos(a269 + w26g) * R126a) * u26f), 0.08 + ((0.16 * Math.abs(Math.sin(u26f * 7.0 + i268))) * (1.0 - (u26f * 0.6))), Z25i + ((Math.sin(a269 + w26g) * R126a) * u26f));
							double glow26i = ((u26f * 2.0 - (t254 * 1.6) + (i268 * 0.3)) % 1.0 + 1.0) % 1.0;
							if (J.t(p26d)) {
								Kit.glowRod(g253, ((Arr) (p26d)), e26h, ((0.3 - (u26f * 0.18)) * (1.0 + (k256 * 0.1))) * S25a, B25f, 0.45 + ((j26e % 2.0) * 0.15), c025o);
								if (glow26i < 0.3) {
									Kit.glowRod(g253, Arr.of(J.num(J.idx(p26d, (Object) (0.0))), J.num(J.idx(p26d, (Object) (1.0))) + 0.1, J.num(J.idx(p26d, (Object) (2.0)))), Arr.of(e26h.n(0.0), e26h.n(1.0) + 0.1, e26h.n(2.0)), 0.08, G25b, 0.02 + glow26i, c025o);
								}
								if ((k256 > 0.0 && j26e % 4.0 == 2.0)) {
									g253.push().t(e26h.n(0.0), e26h.n(1.0) + 0.1, e26h.n(2.0)).ry(-a269 + (J.t(j26e % 8.0) ? 1.0 : -1.0)).rz(0.4);
									Kit.cell(g253, 0.16, 0.0, 0.0, 0.28, 0.05, 0.16, Kit.hue(G25b, 0.3), c025o, Double.NaN);
									g253.d--;
								}
							}
							p26d = e26h;
						}
					}
				}
			}
			{
				double v26j = 0.0;
				for (; v26j < VN.n(k256); v26j++) {
					double v26j_ = v26j;
					double v026k = VOL.n(v26j_);
					double big26l = (J.t(v26j_) ? 0.72 : 1.0);
					if (J.same(((String) (o257.get("sticks"))), "rise")) {
						F258.forEach((Fn) a385 -> {
				Arr f26m = ((Arr) (J.arg(a385, 0)));
				double i26n = J.dbl(a385, 1);
				double q26o = t254 - v026k - (i26n * 0.05);
				double q026p = Kit.seg(q26o, -0.55, -0.05);
				double out26q = J.back(Kit.seg(q26o, 0.0, 0.12), 2.2) * (1.0 - J.in_(Kit.seg(q26o, 0.85, 1.1)));
				if ((q26o > -0.55 && q26o < 1.1)) {
					double n26r = 10.0;
					{
						double j26s = 0.0;
						for (; j26s < n26r; j26s++) {
							if (j26s / n26r < q026p) {
								Kit.glowRod(g253, Arr.of(Kit.lerp(X25h, f26m.n(0.0), j26s / n26r) + (Math.sin(j26s * 2.0 + i26n) * 0.1), 0.05, Kit.lerp(Z25i, f26m.n(1.0), j26s / n26r)), Arr.of(Kit.lerp(X25h, f26m.n(0.0), (j26s + 1.0) / n26r) + (Math.sin(j26s * 2.0 + 2.0 + i26n) * 0.1), 0.05, Kit.lerp(Z25i, f26m.n(1.0), (j26s + 1.0) / n26r)), 0.1, (J.t(j26s % 2.0) ? B25f : G25b), 0.4, 1.0 - Kit.seg(q26o, 0.3, 0.8));
							}
						}
					}
				}
				if (out26q > 0.03) {
					{
						double j26t = 0.0;
						for (; j26t < (3.0 + ((k256 > 1.0) ? 1.0 : 0.0) + ((k256 > 2.0) ? 1.0 : 0.0)); j26t++) {
							double a26u = (j26t / (3.0 + ((k256 > 1.0) ? 1.0 : 0.0) + ((k256 > 2.0) ? 1.0 : 0.0))) * Kit.TAU + i26n;
							double L26v = ((1.7 + (k256 * 0.12) + ((j26t % 2.0) * 0.3)) * S25a) * big26l;
							Arr base26w = Arr.of(f26m.n(0.0) + (Math.cos(a26u) * 0.95), -0.1, f26m.n(1.0) + (Math.sin(a26u) * 0.95));
							Arr tip26x = Arr.of(f26m.n(0.0) + (Math.cos(a26u) * 0.22), 0.2 + ((L26v * 0.75) * out26q), f26m.n(1.0) + (Math.sin(a26u) * 0.22));
							stick(g253, tip26x, Arr.of(tip26x.n(0.0) - base26w.n(0.0), tip26x.n(1.0) - base26w.n(1.0), tip26x.n(2.0) - base26w.n(2.0)), L26v * Math.min(1.0, out26q), S25a * big26l, B25f, G25b, 1.0, i26n * 5.0 + j26t);
						}
					}
				}
				Kit.burst(g253, f26m.n(0.0), 0.2, f26m.n(1.0), q26o, 0.35, 7.0 + (k256 * 2.0), 0.9, 0.15, G25b, i26n * 13.0 + v26j_, 0.8);
				return null;
			});
					} else {
						shots(k256, v26j_, F258).forEach((Fn) a388 -> {
				Arr q386 = (Arr) (J.arg(a388, 0));
				Arr to26y = ((Arr) (q386.at(0)));
				double wait26z = q386.n(1);
				double foe270 = q386.n(2);
				double n271 = J.dbl(a388, 1);
				double a272 = Math.atan2(to26y.n(2.0) - Z25i, to26y.n(0.0) - X25h);
				double d0273 = 0.75 * S25a;
				Arr A274 = Arr.of(X25h + (Math.cos(a272) * d0273), 1.15 + ((n271 % 4.0) * 0.32), Z25i + (Math.sin(a272) * d0273));
				double D275 = J.hypot(to26y.n(0.0) - A274.n(0.0), to26y.n(1.0) - A274.n(1.0), to26y.n(2.0) - A274.n(2.0));
				Arr dir276 = Arr.of((to26y.n(0.0) - A274.n(0.0)) / D275, (to26y.n(1.0) - A274.n(1.0)) / D275, (to26y.n(2.0) - A274.n(2.0)) / D275);
				double q277 = t254 - v026k - wait26z;
				double fly278 = D275 / SPD;
				double L279 = ((0.95 + (k256 * 0.08)) * S25a) * big26l;
				if (q277 < -0.45) {
					return null;
				}
				if (q277 < 0.0) {
					double e27a = J.back(Kit.seg(q277, -0.45, -0.12), 1.6) - (0.12 * Math.sin(Kit.seg(q277, -0.12, 0.0) * Kit.PI));
					stick(g253, Arr.of(A274.n(0.0) + (((dir276.n(0.0) * L279) * e27a) * 0.8), A274.n(1.0) + (((dir276.n(1.0) * L279) * e27a) * 0.8), A274.n(2.0) + (((dir276.n(2.0) * L279) * e27a) * 0.8)), dir276, L279 * Math.max(0.1, e27a), S25a * big26l, B25f, G25b, 1.0, n271);
					return null;
				}
				if (q277 < fly278) {
					double u27b = q277 / fly278;
					Arr p27e = A274.map((Fn) a387 -> {
					double w27c = J.dbl(a387, 0);
					double i27d = J.dbl(a387, 1);
					return (Object) (Kit.lerp(w27c, to26y.n(i27d), u27b));
				});
					stick(g253, p27e, dir276, L279, S25a * big26l, B25f, G25b, 1.0, n271);
					{
						double j27f = 1.0;
						for (; j27f < 1.0 + Math.floor((2.0 + k256) * J.TRAIL + .5); j27f++) {
							Kit.mote(g253, p27e.n(0.0) - (dir276.n(0.0) * (L279 + (j27f * 0.28))), p27e.n(1.0) - (dir276.n(1.0) * (L279 + (j27f * 0.28))), p27e.n(2.0) - (dir276.n(2.0) * (L279 + (j27f * 0.28))), 0.12 - (j27f * 0.012), Kit.hue(G25b, j27f * 0.16), 0.85, (Mat) null);
						}
					}
					return null;
				}
				double e27g = q277 - fly278;
				double stay27h = (J.t(foe270) ? 0.5 : 1.0);
				if (e27g < stay27h) {
					stick(g253, Arr.of(to26y.n(0.0) + (dir276.n(0.0) * 0.25), to26y.n(1.0) + (dir276.n(1.0) * 0.25) + (J.t(foe270) ? Math.sin(Math.min(1.0, e27g / 0.3) * Kit.PI) * 0.3 : 0.0), to26y.n(2.0) + (dir276.n(2.0) * 0.25)), Arr.of(dir276.n(0.0), dir276.n(1.0) + ((Math.sin(e27g * 40.0) * 0.06) * Math.exp((-e27g) * 9.0)), dir276.n(2.0)), L279, S25a * big26l, B25f, G25b, 1.0 - Kit.seg(e27g, stay27h - 0.2, stay27h), n271);
				} else {
					{
						double j27i = 0.0;
						for (; j27i < 3.0; j27i++) {
							Kit.chunk(g253, Mat.of("mote"), 0.16, 0.07, 0.07, to26y.n(0.0) - ((dir276.n(0.0) * j27i) * 0.25), to26y.n(1.0), to26y.n(2.0) - ((dir276.n(2.0) * j27i) * 0.25), Kit.rr(n271 + j27i, -1.0, 1.0), Kit.rr(n271 + j27i + 3.0, 0.5, 2.0), Kit.rr(n271 + j27i + 6.0, -1.0, 1.0), e27g - stay27h, n271 * 4.0 + j27i, 0.3, J.obj("k", Kit.hue(B25f, 0.4), "g", (Object) (0.6)));
						}
					}
				}
				if (J.t(foe270)) {
					Kit.burst(g253, to26y.n(0.0), to26y.n(1.0), to26y.n(2.0), e27g, 0.3, 5.0 + (k256 * 2.0), 0.6, 0.13, G25b, n271 * 7.0 + v26j_, 0.4);
				} else if (e27g < 0.4) {
					Kit.burst(g253, to26y.n(0.0), 0.1, to26y.n(2.0), e27g, 0.3, 4.0, 0.4, 0.1, B25f, n271 * 3.0 + v26j_, 0.5);
				}
				return null;
			});
					}
				}
			}
			HEAL.forEach((Fn) a391 -> {
				double h27j = J.dbl(a391, 0);
				double j27k = J.dbl(a391, 1);
				double q27l = t254 - h27j;
				double p27m = (J.t(j27k) ? 0.45 : 1.0);
				if ((q27l < 0.0 || q27l > 1.2)) {
					return null;
				}
				double u27n = q27l / 1.2;
				Arr q389 = (J.t(j27k) ? Arr.of(0.0) : Arr.of(0.0, 0.16));
				for (int i390 = 0; i390 < q389.size(); i390++) {
					double w27o = q389.n(i390);
					if (u27n > w27o) {
						g253.push().t(X25h, 0.07, Z25i);
						Kit.hoop(g253, ((J.out(u27n - w27o) * RH.n(k256)) * S25a) * (J.t(j27k) ? 1.0 : 1.06), 0.16 * p27m + 0.04, G25b, (u27n - w27o) * 0.5, (1.0 - u27n) * (J.t(j27k) ? 0.7 : 1.0), J.obj("gap", (Object) ((J.t(w27o) ? 3.0 : 0.0))));
						g253.d--;
					}
				}
				double n27p = Kit.nn((J.t(j27k) ? 7.0 : 18.0) + (k256 * (J.t(j27k) ? 3.0 : 8.0)));
				{
					double i27q = 0.0;
					for (; i27q < n27p; i27q++) {
						double a27r = i27q * 2.4 + j27k;
						double d27s = (0.8 + (((J.out(u27n) * RH.n(k256)) * 0.9) * Math.sqrt(J.rnd(i27q + (j27k * 9.0))))) * S25a;
						Kit.plus(g253, X25h + (Math.cos(a27r) * d27s), 0.3 + (J.rnd(i27q + 4.0) * 1.2) + (u27n * 1.1), Z25i + (Math.sin(a27r) * d27s), (0.16 + (0.1 * p27m)) * (1.0 - (u27n * 0.6)), (J.t(i27q % 3.0) ? Kit.hue(G25b, J.rnd(i27q) * 0.3) : ((Arr) (Y25c.at(0.0)))), 1.0 - Kit.seg(u27n, 0.6, 1.0));
					}
				}
				if (q27l < 0.4) {
				}
				return null;
			});
			if ((t254 > 2.6 && gone25n < 1.0)) {
				g253.push().t(X25h, 0.04, Z25i);
				Kit.hoop(g253, RH.n(k256) * S25a, 0.08, G25b, 0.2, 0.75 * c025o, J.obj("q", (Object) (Kit.seg(t254, 2.6, 3.1)), "gap", (Object) (3.0), "spin", (Object) (t254 * 0.15)));
				g253.d--;
			}
			MATES.slice(0.0, MN.n(k256)).forEach((Fn) a394 -> {
				Arr m27t = ((Arr) (J.arg(a394, 0)));
				double j27u = J.dbl(a394, 1);
				Kit.healed(g253, cam259, m27t, t254, 0.22 + (j27u * 0.07), HEAL.map((Fn) a393 -> {
					double h27v = J.dbl(a393, 0);
					double q27w = J.dbl(a393, 1);
					return Arr.of(h27v + 0.12, (J.t(q27w) ? 0.1 : 0.4 + (k256 * 0.03)));
				}), G25b, 9.0 + (k256 * 2.0), j27u * 70.0);
				return null;
			});
			double N27x = 5.0 + k256;
			double H27y = T25g.n("H") * gr25p;
			if (gr25p > 0.0) {
				{
					double i27z = 0.0;
					for (; i27z < N27x; i27z++) {
						double m280 = Math.floor(10.0 + (k256 * 4.0) + .5);
						Object p281 = null;
						{
							double j282 = 0.0;
							for (; j282 <= m280; j282++) {
								double u283 = j282 / m280;
								if (u283 > gr25p) {
									break;
								}
								double a284 = (i27z / N27x) * Kit.TAU + ((u283 * (2.6 + (k256 * 0.5))) * (J.t(i27z % 3.0) ? 1.0 : -0.6));
								double rad285 = ((Kit.lerp(0.85, 0.24, J.out(u283)) + (0.1 * Math.sin(u283 * 9.0 + i27z))) * (0.7 + (k256 * 0.15))) * S25a;
								Arr e286 = Arr.of(X25h + (Math.cos(a284) * rad285), u283 * T25g.n("H"), Z25i + (Math.sin(a284) * rad285));
								double glow287 = ((u283 * 1.6 - (t254 * 1.1) + (i27z * 0.37)) % 1.0 + 1.0) % 1.0;
								if (J.t(p281)) {
									Kit.glowRod(g253, ((Arr) (p281)), e286, (0.32 - (u283 * 0.14)) * S25a, B25f, 0.3 + ((i27z % 3.0) * 0.14), c025o * 0.95);
									if (glow287 < 0.25) {
										Kit.glowRod(g253, Arr.of(J.num(J.idx(p281, (Object) (0.0))) * 1.0, J.num(J.idx(p281, (Object) (1.0))), J.num(J.idx(p281, (Object) (2.0))) + 0.1), Arr.of(e286.n(0.0), e286.n(1.0), e286.n(2.0) + 0.1), 0.1, (J.t(i27z % 2.0) ? G25b : L125d), glow287, c025o);
									}
								}
								p281 = e286;
							}
						}
					}
				}
			}
			double bq288 = Kit.seg(t254, 1.9, 2.9);
			((Arr) (T25g.get("arms"))).forEach((Fn) a396 -> {
				Arr q395 = (Arr) (J.arg(a396, 0));
				Arr a289 = ((Arr) (q395.at(0)));
				Arr b28a = ((Arr) (q395.at(1)));
				double w28b = q395.n(2);
				double i28c = J.dbl(a396, 1);
				double q28d = Kit.c01(bq288 * 2.4 - (i28c % 4.0 < 1.0 ? 0.0 : (i28c % 4.0 < 2.0 ? 0.6 : 1.0)) - ((a289.n(1.0) / T25g.n("H")) * 0.3));
				if (q28d > 0.0) {
					Kit.glowRod(g253, Arr.of(X25h + a289.n(0.0), a289.n(1.0), Z25i + a289.n(2.0)), Arr.of(X25h + Kit.lerp(a289.n(0.0), b28a.n(0.0), q28d), Kit.lerp(a289.n(1.0), b28a.n(1.0), q28d), Z25i + Kit.lerp(a289.n(2.0), b28a.n(2.0), q28d)), w28b * S25a, B25f, 0.35 + ((i28c % 3.0) * 0.12), c025o);
				}
				return null;
			});
			double leaves28e = Math.floor((9.0 + (k256 * 4.0)) * J.AMOUNT + .5);
			double out28f = (J.same(((String) (o257.get("end"))), "rain") ? 0.25 : 1.0);
			((Arr) (T25g.get("tips"))).forEach((Fn) a398 -> {
				Arr q397 = (Arr) (J.arg(a398, 0));
				Arr p28g = ((Arr) (q397.at(0)));
				double sz28h = q397.n(1);
				double i28i = J.dbl(a398, 1);
				double q28j = J.back(Kit.seg(t254, 2.3 + (J.rnd(i28i) * 0.5), 2.9 + (J.rnd(i28i) * 0.5)));
				double R28k = ((0.8 + (k256 * 0.24)) * sz28h) * S25a;
				if (q28j <= 0.0) {
					return null;
				}
				{
					double j28l = 0.0;
					for (; j28l < leaves28e; j28l++) {
						double y28m = 1.0 - ((2.0 * (j28l + 0.5)) / leaves28e);
						double rr028n = Math.sqrt(1.0 - (y28m * y28m));
						double a28o = j28l * 2.4 + i28i;
						double id28p = i28i * 31.0 + j28l;
						double swy28q = Math.sin(t254 * 1.6 + id28p) * 0.06;
						Arr P28r = Arr.of(X25h + p28g.n(0.0) + (((Math.cos(a28o) * rr028n) * R28k) * q28j) + swy28q, p28g.n(1.0) + (((y28m * R28k) * 0.72) * q28j), Z25i + p28g.n(2.0) + (((Math.sin(a28o) * rr028n) * R28k) * q28j));
						double go28s = (J.rnd(id28p) < out28f ? Kit.seg(dt25j, J.rnd(id28p + 5.0) * 0.35, 1.5 + (J.rnd(id28p + 5.0) * 0.5)) : 0.0);
						Arr col28t = (J.rnd(id28p + 2.0) < 0.22 ? Kit.hue(L225e, 0.2 + (J.rnd(id28p) * 0.3)) : Kit.hue(L125d, 0.1 + (J.rnd(id28p + 9.0) * 0.55) + (y28m < 0.0 ? 0.15 : 0.0) - (beat25m * 0.4)));
						if (go28s >= 1.0) {
							continue;
						}
						double s28u = Kit.rr(id28p, 0.28, 0.5) * S25a;
						if (go28s > 0.0) {
							double e28v = J.out(go28s);
							double b28w = Math.atan2(P28r.n(2.0) - Z25i, P28r.n(0.0) - X25h) + (e28v * 3.6);
							double d28x = J.hypot(P28r.n(0.0) - X25h, P28r.n(2.0) - Z25i) + (e28v * (J.same(((String) (o257.get("end"))), "whirl") ? r25q * 1.1 : 1.2));
							Kit.flake(g253, X25h + (Math.cos(b28w) * d28x), Kit.lerp(P28r.n(1.0), 0.3 + (J.rnd(id28p) * 1.6), J.io(go28s)), Z25i + (Math.sin(b28w) * d28x), b28w + (t254 * 5.0), t254 * 6.0 + id28p, s28u * 0.9, col28t, 1.0 - Kit.seg(go28s, 0.7, 1.0), Double.NaN, Double.NaN);
						} else {
							Kit.flake(g253, P28r.n(0.0), P28r.n(1.0), P28r.n(2.0), a28o + i28i, 0.3 * Math.sin(id28p) + (swy28q * 2.0), s28u * Math.min(1.0, q28j), col28t, 0.92 * c025o, 0.85, Double.NaN);
						}
					}
				}
				return null;
			});
			if ((k256 > 1.0 && t254 > 2.8)) {
				{
					double i28y = 0.0;
					for (; i28y < (Kit.xn((k256 > 2.0 ? 11.0 : 6.0))); i28y++) {
						Arr q399 = (Arr) (((Arr) (((Arr) (T25g.get("tips"))).at((i28y * 3.0 + 1.0) % (((Arr) (T25g.get("tips"))).size())))));
						Arr p28z = ((Arr) (q399.at(0)));
						double q290 = J.back(Kit.seg(t254, 2.8 + (i28y * 0.05), 3.1 + (i28y * 0.05))) * (dt25j > 0.4 ? 1.0 - Kit.seg(dt25j, 0.4, 0.9) : 1.0);
						double L291 = (0.7 + (J.rnd(i28y) * 0.7)) * q290;
						double sw292 = Math.sin(t254 * 1.8 + (i28y * 2.0)) * 0.1;
						if (q290 <= 0.0) {
							continue;
						}
						double x293 = X25h + (p28z.n(0.0) * 0.9) + sw292;
						double z294 = Z25i + (p28z.n(2.0) * 0.9);
						double y295 = p28z.n(1.0) - 0.3 - L291;
						Kit.cell(g253, x293 - (sw292 * 0.5), y295 + (L291 / 2.0), z294, 0.05, L291, 0.05, Kit.hue(Y25c, 0.5), c025o, Double.NaN);
						Arr q400 = Arr.all(Arr.of(0.3, 0.3, 0.9), Arr.of(0.17, 0.0, 1.0), Arr.of(0.5, 0.25, 0.3));
						for (int i401 = 0; i401 < q400.size(); i401++) {
							Arr q402 = (Arr) (q400.at(i401));
							double a296 = q402.n(0);
							double u297 = q402.n(1);
							double c298 = q402.n(2);
							Kit.cell(g253, x293, y295, z294, a296 * q290, (a296 * 1.2) * q290, a296 * q290, Kit.hue(Y25c, u297), c298 * c025o, 1.0);
						}
					}
				}
			}
			if (k256 == 3.0) {
				{
					double i299 = 0.0;
					for (; i299 < Kit.xn(7.0); i299++) {
						double s029a = 2.9 + (i299 * 0.1);
						double q29b = Kit.seg(t254, s029a, s029a + 0.4);
						double fly29c = Kit.seg(t254, TF + 0.3 + (i299 * 0.05), 7.5);
						if ((q29b <= 0.0 || fly29c >= 1.0)) {
							continue;
						}
						double a29d = t254 * (0.7 + (J.rnd(i299) * 0.5)) + (i299 * 1.3);
						double d29e = (2.6 + (J.rnd(i299) * 1.6)) * S25a + (fly29c * 4.0);
						double y29f = T25g.n("H") * (0.8 + (J.rnd(i299 + 2.0) * 0.45)) + (Math.sin(t254 * 2.0 + i299) * 0.3) + (fly29c * 3.0);
						double f29g = Math.sin(t254 * 16.0 + (i299 * 3.0)) * 0.7;
						g253.push().t(X25h + (Math.cos(a29d) * d29e), y29f, Z25i + (Math.sin(a29d) * d29e)).ry(-a29d - Kit.PI).sc(1.25 * q29b);
						Kit.cell(g253, 0.0, 0.0, 0.0, 0.13, 0.13, 0.34, Kit.hue(Y25c, 0.1), 1.0 - fly29c, 1.0);
						Kit.cell(g253, 0.0, 0.05, -0.2, 0.11, 0.11, 0.12, Kit.hue(Y25c, 0.02), 1.0 - fly29c, 1.0);
						Kit.cell(g253, 0.0, 0.0, 0.24, 0.16, 0.04, 0.2, Kit.hue(Y25c, 0.4), 1.0 - fly29c, 1.0);
						Arr q403 = Arr.of(-1.0, 1.0);
						for (int i404 = 0; i404 < q403.size(); i404++) {
							double s29h = q403.n(i404);
							g253.push().rz(s29h * f29g);
							Kit.cell(g253, s29h * 0.2, 0.0, 0.0, 0.3, 0.04, 0.2, Kit.hue(Y25c, 0.25), 1.0 - fly29c, 1.0);
							Kit.cell(g253, s29h * 0.4, 0.0, 0.04, 0.16, 0.04, 0.13, Kit.hue(Y25c, 0.5), 1.0 - fly29c, 1.0);
							g253.d--;
						}
						g253.d--;
					}
				}
				{
					double i29i = 0.0;
					for (; i29i < 4.0; i29i++) {
						double a29j = (i29i / 4.0) * Kit.TAU + 2.2;
						double c29k = Kit.xc(0.14 * Kit.sm(t254, 2.8, 3.4, 5.6, 6.6) + (beat25m * 0.1));
						if (c29k > 0.05) {
							Arr p29l = Arr.of(X25h + ((Math.cos(a29j) * r25q) * 0.75), 0.0, Z25i + ((Math.sin(a29j) * r25q) * 0.75));
							Kit.rod(g253, Arr.of(p29l.n(0.0) * 0.7, T25g.n("H") + 1.4, Z25i + ((p29l.n(2.0) - Z25i) * 0.5)), p29l, 0.5, J.obj("k", ((Arr) (Y25c.at(1.0))), "c", (Object) (Kit.snap(c29k, 8.0)), "g", (Object) (1.0)), (Mat) null);
						}
					}
				}
			}
			if ((J.same(((String) (o257.get("end"))), "rain") && t254 > TF - 0.8)) {
				{
					double i29m = 0.0;
					for (; i29m < Kit.nn(26.0 + (k256 * 24.0)); i29m++) {
						double v29n = (t254 - TF + 0.8 - (J.rnd(i29m) * 1.4)) / 0.7;
						double a29o = i29m * 2.4;
						double d29p = r25q * Math.sqrt(J.rnd(i29m + 4.0));
						if ((v29n < 0.0 || v29n > 1.5)) {
							continue;
						}
						double x29q = X25h + (Math.cos(a29o) * d29p);
						double z29r = Z25i + (Math.sin(a29o) * d29p);
						double y29s = Kit.lerp(T25g.n("H") * 1.1, 0.05, Math.min(1.0, v29n * v29n));
						if (v29n < 1.0) {
							Kit.cell(g253, x29q, y29s, z29r, 0.1, 0.34, 0.1, Kit.hue(Y25c, 0.15), 1.0, 1.0);
							Kit.cell(g253, x29q, y29s + 0.3, z29r, 0.06, 0.3, 0.06, Kit.hue(Y25c, 0.5), 0.7, 1.0);
						} else {
							Kit.ring(g253, x29q, z29r, (v29n - 1.0) * 1.4, 8.0, 0.06, Y25c, 0.1, 1.0 - ((v29n - 1.0) * 2.0), Double.NaN, Double.NaN, Double.NaN);
						}
					}
				}
			}
			if (dt25j > 0.0) {
				double u29t = dt25j / 0.8;
				if (u29t < 1.0) {
					Arr q405 = Arr.all(Arr.of(0.06, 1.0), Arr.of(1.2, 0.8)).slice(0.0, (k256 > 0.0 ? 2.0 : 1.0));
					for (int i406 = 0; i406 < q405.size(); i406++) {
						Arr q407 = (Arr) (q405.at(i406));
						double y29u = q407.n(0);
						double w29v = q407.n(1);
						g253.push().t(X25h, y29u, Z25i);
						Kit.hoop(g253, ((J.out(u29t) * r25q) * 1.25) * w29v, 0.16, (J.same(((String) (o257.get("end"))), "rain") ? Y25c : L125d), u29t * 0.7, (1.0 - u29t) * 0.8, (Obj) null);
						g253.d--;
					}
				}
			}
			if (gone25n > 0.0) {
				{
					double i29w = 0.0;
					for (; i29w < Kit.nn(24.0 + (k256 * 14.0)); i29w++) {
						double v29x = Kit.c01(gone25n * 1.5 - (J.rnd(i29w) * 0.5));
						double y29y = J.rnd(i29w + 4.0) * T25g.n("H");
						if ((v29x > 0.0 && v29x < 1.0)) {
							Kit.mote(g253, X25h + ((Math.sin(i29w * 3.0) * 0.5) * (1.0 + v29x)), y29y + (v29x * 1.8), Z25i + ((Math.cos(i29w * 3.0) * 0.5) * (1.0 + v29x)), 0.15 * (1.0 - v29x), Kit.hue(G25b, v29x * 0.8), Double.NaN, (Mat) null);
						}
					}
				}
			}
			double up29z = J.back(Kit.seg(t254, 0.0, 0.25));
			double th2a0 = J.in2(Kit.seg(t254, 0.25, 0.4));
			double rise2a1 = J.io(Kit.seg(t254, 1.1, 2.7));
			double dn2a2 = J.in2(Kit.seg(t254, VOL.n(0.0) - 0.12, VOL.n(0.0))) * (1.0 - Kit.seg(t254, 3.5, 4.0));
			double rc2a3 = J.io(Kit.seg(t254, 6.7, 7.2));
			return null;
		}));
	}
}
