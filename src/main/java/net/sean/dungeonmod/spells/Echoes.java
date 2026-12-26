package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Echoes {
	static final double CZ = 5.6;
	static final Arr SHOT = Arr.of(0.5, 1.05);
	static final Arr NE = Arr.of(1.0, 2.0, 3.0, 5.0);
	static final double END = 5.45;
	static final double FLY = 0.3;
	static final double EVERY = 0.82;
	static final double SYNC = 4.92;
	static final double GO = 1.35;
	static final Obj WALK = J.obj("round", Kit.spline(Arr.all(Arr.of(0.0, CZ), Arr.of(-1.6, 4.4), Arr.of(-3.9, 2.6), Arr.of(-2.2, 1.9), Arr.of(1.0, 2.6), Arr.of(3.6, 3.1), Arr.of(3.9, 5.3), Arr.of(2.3, 6.6))), "side", Kit.spline(Arr.all(Arr.of(0.0, CZ), Arr.of(2.4, 4.2), Arr.of(4.4, 1.0), Arr.of(4.8, -2.6), Arr.of(4.4, -5.0), Arr.of(5.3, -2.2), Arr.of(4.9, 1.2))), "away", Kit.spline(Arr.all(Arr.of(0.0, CZ), Arr.of(0.6, 6.6), Arr.of(-1.0, 8.0), Arr.of(-3.4, 8.2), Arr.of(-4.8, 6.6), Arr.of(-3.6, 5.0), Arr.of(-2.4, 4.6))));
	static final Obj near = new Obj();
	static final Obj book = new Obj();

	private Echoes() {
	}

	static double born(double i397) {
		return 0.75 + (i397 * 0.1);
	}

	static Arr place(double i398, double n399, double t39a, Obj o39b) {
		double q39c = J.back(Kit.seg(t39a, born(i398), born(i398) + 0.35));
		if (J.same(((String) (o39b.get("stand"))), "ring")) {
			double a39d = Kit.PI / 2.0 + (((J.t(i398 % 2.0) ? 1.0 : -1.0) * Math.ceil((i398 + 1.0) / 2.0)) * ((Kit.PI * 1.5) / (n399 + 1.0)));
			return Arr.of(Kit.lerp(0.0, Math.cos(a39d) * 5.4, q39c), Kit.lerp(CZ, Kit.AIM.n(1.0) + (Math.sin(a39d) * 5.4), q39c));
		}
		if (J.same(((String) (o39b.get("stand"))), "behind")) {
			return Arr.of(((J.t(i398 % 2.0) ? 1.0 : -1.0) * 0.35) * q39c, CZ + ((i398 * 0.95) * q39c));
		}
		double s39e = (J.t(i398 % 2.0) ? 1.0 : -1.0);
		return Arr.of(((s39e * Math.ceil((i398 + 1.0) / 2.0)) * 1.5) * q39c, CZ + ((Math.ceil((i398 + 1.0) / 2.0) * 0.4) * q39c));
	}

	static Arr you(double t39f, Obj o39g) {
		return ((Arr) (J.call(J.idx(WALK, ((String) (o39g.get("walk")))), (Object) (Kit.seg(t39f, GO, END + 0.1)))));
	}

	static Arr targets(double i39h, double n39i, Obj o39j, Arr F39k) {
		String key39m = (((J.str(i39h) + ((String) (o39j.get("stand")))) + J.str(n39i)) + J.str((Object) F39k.map((Fn) a602 -> {
			Arr f39l = ((Arr) (J.arg(a602, 0)));
			return J.str(f39l.n(0.0));
		})));
		if (J.t(J.idx(near, key39m))) {
			return ((Arr) (J.idx(near, key39m)));
		}
		Arr p39n = place(i39h, n39i, 3.0, o39j);
		return ((Arr) (J.set(near, key39m, F39k.map((Fn) a603 -> {
			Arr f39o = ((Arr) (J.arg(a603, 0)));
			double j39p = J.dbl(a603, 1);
			return Arr.of(J.hypot(f39o.n(0.0) - p39n.n(0.0), f39o.n(1.0) - p39n.n(1.0)), j39p);
		}).sort((Fn) a604 -> {
			Arr a39q = ((Arr) (J.arg(a604, 0)));
			Arr b39r = ((Arr) (J.arg(a604, 1)));
			return (Object) (a39q.n(0.0) - b39r.n(0.0));
		}).slice(0.0, 3.0).map((Fn) a605 -> {
			Arr q39s = ((Arr) (J.arg(a605, 0)));
			return (Object) (q39s.n(1.0));
		}))));
	}

	static Arr shots(double k39t, double n39u, Obj o39v, Arr F39w) {
		String key39y = ((J.str(k39t) + ((String) (o39v.get("stand")))) + J.str((Object) F39w.map((Fn) a606 -> {
			Arr f39x = ((Arr) (J.arg(a606, 0)));
			return J.str(f39x.n(0.0));
		})));
		if (((((Arr) (J.idx(book, key39y)))) != null)) {
			return ((Arr) (J.idx(book, key39y)));
		}
		Arr out3a1 = SHOT.map((Fn) a607 -> {
			double s39z = J.dbl(a607, 0);
			double j3a0 = J.dbl(a607, 1);
			return Arr.of(s39z, -1.0, j3a0);
		});
		double last3a2 = (k39t == 3.0 ? SYNC - 0.45 : END - 0.25);
		{
			double i3a3 = 0.0;
			for (; i3a3 < n39u; i3a3++) {
				Arr L3a4 = targets(i3a3, n39u, o39v, F39w);
				double j3a5 = 0.0;
				{
					double s3a6 = born(i3a3) + 0.5 + (i3a3 * 0.13);
					for (; s3a6 < last3a2; s3a6 += EVERY) {
						out3a1.push(Arr.of(s3a6, i3a3, L3a4.n((j3a5++ + i3a3) % L3a4.size())));
					}
				}
			}
		}
		return ((Arr) (J.set(book, key39y, out3a1)));
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "echoes", "school", "time", "slot", "Z", "dur", (Object) (6.2), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "stand", "label", "Echoes stand", "list", Arr.all(Arr.all("row", "Beside you"), Arr.all("ring", "Round the enemies"), Arr.all("behind", "Behind you"))), J.obj("id", "hit", "label", "They cast", "list", Arr.all(Arr.all("bolt", "Sand bolts"), Arr.all("blade", "Sand blades"), Arr.all("glass", "Hourglasses"))), J.obj("id", "walk", "label", "Meanwhile you", "list", Arr.all(Arr.all("round", "Walk about"), Arr.all("side", "Go round the side"), Arr.all("away", "Back off")))), "hits", (Fn) a612 -> {
			double k3a7 = J.dbl(a612, 0);
			Arr F3a8 = ((Arr) (J.arg(a612, 1)));
			Obj o3a9 = ((Obj) (J.arg(a612, 2)));
			return F3a8.map((Fn) a611 -> {
				Arr f3aa = ((Arr) (J.arg(a611, 0)));
				double i3ab = J.dbl(a611, 1);
				return J.join(shots(k3a7, NE.n(k3a7), o3a9, F3a8).filter((Fn) a608 -> {
					Arr s3ac = ((Arr) (J.arg(a608, 0)));
					return (Object) (s3ac.n(2.0) % F3a8.size() == i3ab);
				}).map((Fn) a609 -> {
					Arr s3ad = ((Arr) (J.arg(a609, 0)));
					return (Object) (s3ad.n(0.0) + FLY);
				}), (k3a7 > 2.0 ? Arr.of(SYNC + 0.22) : new Arr())).sort((Fn) a610 -> {
					double a3ae = J.dbl(a610, 0);
					double b3af = J.dbl(a610, 1);
					return (Object) (a3ae - b3af);
				});
			});
		}, "cast", (Fn) a628 -> {
			Cuboids g3ag = ((Cuboids) (J.arg(a628, 0)));
			double t3ah = J.dbl(a628, 1);
			Obj env3ai = ((Obj) (J.arg(a628, 2)));
			double k3aj = J.dbl(a628, 3);
			Obj o3ak = ((Obj) (J.arg(a628, 4)));
			Arr F3al = ((Arr) (J.arg(a628, 5)));
			Arr R3am = Kit.pal("time");
			double S3an = Math.sqrt(J.SZ);
			double n3ao = NE.n(k3aj);
			Fn throwAt3aq = (Fn) a613 -> {
				double q3ap = J.dbl(a613, 0);
				return (Object) (((q3ap > -0.22 && q3ap < 0.35) ? (q3ap < 0.0 ? (-0.6) * Kit.seg(q3ap, -0.22, -0.03) : 1.0 - Kit.seg(q3ap, 0.06, 0.35)) : 0.0));
			};
			Arr me3ar = you(t3ah, o3ak);
			Arr all3as = shots(k3aj, n3ao, o3ak, F3al);
			Fn missile3b5 = (Fn) a618 -> {
				Arr A3at = ((Arr) (J.arg(a618, 0)));
				Arr f3au = ((Arr) (J.arg(a618, 1)));
				double u3av = J.dbl(a618, 2);
				double id3aw = J.dbl(a618, 3);
				Fn P3ay = (Fn) a614 -> {
					double v3ax = J.dbl(a614, 0);
					return Arr.of(Kit.lerp(A3at.n(0.0), f3au.n(0.0), v3ax), Kit.lerp(A3at.n(1.0), 1.25, v3ax) + (Math.sin(v3ax * Kit.PI) * 0.25), Kit.lerp(A3at.n(2.0), f3au.n(1.0) + 0.25, v3ax));
				};
				Arr p3az = ((Arr) (J.call(P3ay, (Object) u3av)));
				if (J.same(((String) (o3ak.get("hit"))), "blade")) {
					g3ag.push().t(p3az.n(0.0), p3az.n(1.0), p3az.n(2.0)).ry(Math.atan2(f3au.n(0.0) - A3at.n(0.0), f3au.n(1.0) - A3at.n(2.0))).rz(0.5 + id3aw);
					{
						double i3b0 = 0.0;
						for (; i3b0 < 9.0; i3b0++) {
							double v3b1 = (i3b0 / 8.0) * 2.0 - 1.0;
							double w3b2 = (1.0 - (v3b1 * v3b1)) * 0.28 + 0.06;
							g3ag.push().ry(v3b1 * 1.2).t(0.0, 0.0, 0.55 * S3an);
							Kit.cell(g3ag, 0.0, 0.0, 0.0, 0.2 * S3an, 0.06, w3b2 * S3an, Kit.hue(R3am, 0.08 + (Math.abs(v3b1) * 0.4)), 1.0, 1.0);
							g3ag.d--;
						}
					}
					g3ag.d--;
				} else if (J.same(((String) (o3ak.get("hit"))), "glass")) {
					g3ag.push().t(p3az.n(0.0), p3az.n(1.0), p3az.n(2.0)).rx(t3ah * 14.0).ry(id3aw);
					Arr q615 = Arr.of(-1.0, 1.0);
					for (int i616 = 0; i616 < q615.size(); i616++) {
						double s3b3 = q615.n(i616);
						Kit.cell(g3ag, 0.0, (s3b3 * 0.26) * S3an, 0.0, 0.34 * S3an, 0.07, 0.34 * S3an, Kit.hue(R3am, 0.45), 1.0, Double.NaN);
						Kit.cell(g3ag, 0.0, (s3b3 * 0.16) * S3an, 0.0, 0.24 * S3an, 0.14 * S3an, 0.24 * S3an, Kit.hue(R3am, (s3b3 < 0.0 ? 0.15 : 0.7)), (s3b3 < 0.0 ? 1.0 : 0.5), 1.0);
						Kit.cell(g3ag, 0.0, (s3b3 * 0.06) * S3an, 0.0, 0.12 * S3an, 0.1 * S3an, 0.12 * S3an, Kit.hue(R3am, 0.2), 0.9, 1.0);
					}
					g3ag.d--;
				} else {
					Kit.mote(g3ag, p3az.n(0.0), p3az.n(1.0), p3az.n(2.0), (0.26 + (k3aj * 0.02)) * S3an, ((Arr) (R3am.at(0.0))), Double.NaN, (Mat) null);
				}
				Kit.comet(g3ag, (Fn) a617 -> {
					double v3b4 = J.dbl(a617, 0);
					return ((Arr) (J.call(P3ay, (Object) (Kit.c01(v3b4)))));
				}, u3av, 7.0 + (k3aj * 2.0), 0.05, 0.2 * S3an, R3am, J.obj("from", (Object) (0.0), "fray", (Object) (0.1)));
				return null;
			};
			all3as.forEach((Fn) a620 -> {
				Arr q619 = (Arr) (J.arg(a620, 0));
				double s3b6 = q619.n(0);
				double who3b7 = q619.n(1);
				double tg3b8 = q619.n(2);
				double id3b9 = J.dbl(a620, 1);
				double q3ba = t3ah - s3b6;
				if ((q3ba < 0.0 || q3ba > FLY + 0.32)) {
					return null;
				}
				double u3bb = q3ba / FLY;
				Arr f3bc = ((Arr) (F3al.at(tg3b8 % F3al.size())));
				Arr p3bd = (who3b7 < 0.0 ? Arr.of(0.0, CZ) : place(who3b7, n3ao, s3b6, o3ak));
				double yaw3be = Math.atan2(f3bc.n(0.0) - p3bd.n(0.0), f3bc.n(1.0) - p3bd.n(1.0));
				Arr A3bf = Arr.of(p3bd.n(0.0) + (Math.sin(yaw3be) * 1.3), 2.2, p3bd.n(1.0) + (Math.cos(yaw3be) * 1.3));
				if (u3bb < 1.0) {
					J.call(missile3b5, A3bf, f3bc, (Object) u3bb, (Object) id3b9);
				}
				Kit.burst(g3ag, f3bc.n(0.0), 1.25, f3bc.n(1.0) + 0.2, q3ba - FLY, 0.3, 5.0 + k3aj, 0.6, 0.14, R3am, id3b9 * 7.0, Double.NaN);
				return null;
			});
			{
				double i3bg = 0.0;
				for (; i3bg < n3ao; i3bg++) {
					double st3bh = born(i3bg);
					double a3bi = Kit.seg(t3ah, st3bh, st3bh + 0.2);
					double back3bj = J.io(Kit.seg(t3ah, END + (i3bg * 0.03), END + 0.32 + (i3bg * 0.03)));
					if ((a3bi <= 0.0 || back3bj >= 1.0)) {
						continue;
					}
					Arr p03bk = place(i3bg, n3ao, t3ah, o3ak);
					Arr p3bl = Arr.of(Kit.lerp(p03bk.n(0.0), me3ar.n(0.0), back3bj), Kit.lerp(p03bk.n(1.0), me3ar.n(1.0), back3bj));
					Object next3bm = null;
					double[] th3bn = {0.0};
					Arr q621 = all3as;
					for (int i622 = 0; i622 < q621.size(); i622++) {
						Arr s3bo = ((Arr) (q621.at(i622)));
						if (s3bo.n(1.0) == i3bg) {
							th3bn[0] += J.num(J.call(throwAt3aq, (Object) (t3ah - s3bo.n(0.0))));
							if ((!(J.t(next3bm)) && t3ah < s3bo.n(0.0) + 0.25)) {
								next3bm = s3bo;
							}
						}
					}
					if (k3aj == 3.0) {
						th3bn[0] += J.num(J.call(throwAt3aq, (Object) (t3ah - SYNC)));
					}
					Arr f3bp = (J.t(next3bm) ? ((Arr) (F3al.at(J.num(J.idx(next3bm, (Object) (2.0))) % F3al.size()))) : Kit.AIM);
					double yaw3bq = (back3bj > 0.0 ? Math.atan2(-(me3ar.n(0.0) - p3bl.n(0.0)), -(me3ar.n(1.0) - p3bl.n(1.0))) : Math.atan2(-(f3bp.n(0.0) - p3bl.n(0.0)), -(f3bp.n(1.0) - p3bl.n(1.0))));
					double c3br = (0.62 - (i3bg * 0.03) + (0.08 * Math.sin(t3ah * 9.0 + i3bg))) * a3bi;
					Kit.shade(g3ag, R3am, 0.3, c3br, (Fn) a623 -> {
				g3ag.push().t(p3bl.n(0.0), 0.0, p3bl.n(1.0)).ry(yaw3bq);
				g3ag.d--;
				return null;
			}, 0.28);
					double left3bs = 1.0 - Kit.seg(t3ah, st3bh, END);
					if (k3aj > 0.0) {
						g3ag.push().t(p3bl.n(0.0), 0.05, p3bl.n(1.0));
						Kit.hoop(g3ag, 0.62 * S3an, 0.07, R3am, 0.2, (0.9 * a3bi) * (1.0 - back3bj), J.obj("step", (Object) (0.16), "q", (Object) (Math.max(0.02, left3bs))));
						{
							double j3bt = 0.0;
							for (; j3bt < 12.0; j3bt++) {
								double b3bu = (j3bt / 12.0) * Kit.TAU;
								g3ag.push().ry(-b3bu).t(0.48 * S3an, 0.0, 0.0);
								Kit.cell(g3ag, 0.0, 0.0, 0.0, (J.t(j3bt % 3.0) ? 0.07 : 0.14), 0.04, 0.05, ((Arr) (R3am.at(1.0))), a3bi * (1.0 - back3bj), Double.NaN);
								g3ag.d--;
							}
						}
						Kit.glowRod(g3ag, Arr.of(0.0, 0.03, 0.0), Kit.spot(0.42 * S3an, left3bs * Kit.TAU, Double.NaN), 0.06, R3am, 0.0, a3bi * (1.0 - back3bj));
						g3ag.d--;
					}
					{
						double j3bv = 0.0;
						for (; j3bv < 4.0 + (k3aj * 3.0); j3bv++) {
							double v3bw = (t3ah * 1.1 + J.rnd(j3bv + (i3bg * 7.0))) % 1.0;
							Kit.mote(g3ag, p3bl.n(0.0) + Kit.rr(j3bv + i3bg, -0.35, 0.35), 1.9 * (1.0 - v3bw), p3bl.n(1.0) + Kit.rr(j3bv + 3.0 + i3bg, -0.35, 0.35) + (k3aj > 1.0 ? v3bw * 0.5 : 0.0), 0.1, Kit.hue(R3am, 0.1 + (v3bw * 0.7)), a3bi * 0.9, (Mat) null);
						}
					}
				}
			}
			if (k3aj == 3.0) {
				double u3bx = (t3ah - SYNC) / 0.22;
				if ((u3bx > 0.0 && u3bx < 1.0)) {
					{
						double i3by = 0.0;
						for (; i3by < n3ao; i3by++) {
							Arr p3bz = place(i3by, n3ao, t3ah, o3ak);
							J.call(missile3b5, Arr.of(p3bz.n(0.0), 2.2, p3bz.n(1.0) - 0.8), Arr.of(0.0, Kit.AIM.n(1.0)), (Object) u3bx, (Object) i3by);
						}
					}
				}
				double dt3c0 = t3ah - SYNC - 0.22;
				Kit.burst(g3ag, 0.0, 1.2, Kit.AIM.n(1.0), dt3c0, 0.5, 34.0, 2.8, 0.24, R3am, 70.0, 0.6);
				if ((dt3c0 > 0.0 && dt3c0 < 0.7)) {
					Arr q624 = Arr.of(0.08, 1.4);
					for (int i625 = 0; i625 < q624.size(); i625++) {
						double y3c1 = q624.n(i625);
						g3ag.push().t(0.0, y3c1, Kit.AIM.n(1.0));
						Kit.hoop(g3ag, (J.out(dt3c0 / 0.7) * 3.6) * J.SZ, 0.15, R3am, dt3c0, 1.0 - (dt3c0 / 0.7), (Obj) null);
						g3ag.d--;
					}
				}
				if ((dt3c0 > 0.0 && dt3c0 < 0.2)) {
				}
			}
			double th3c2 = 0.0;
			Arr q626 = SHOT;
			for (int i627 = 0; i627 < q626.size(); i627++) {
				double s3c3 = q626.n(i627);
				th3c2 += J.num(J.call(throwAt3aq, (Object) (t3ah - s3c3)));
			}
			Arr a3c4 = you(t3ah - 0.04, o3ak);
			Arr b3c5 = you(t3ah + 0.04, o3ak);
			double v3c6 = J.hypot(b3c5.n(0.0) - a3c4.n(0.0), b3c5.n(1.0) - a3c4.n(1.0)) / 0.08;
			double run3c7 = Math.min(1.0, v3c6 / 2.6);
			double st3c8 = (Math.sin(t3ah * 11.0) * 0.75) * run3c7;
			double face3c9 = Math.atan2(-(Kit.AIM.n(0.0) - me3ar.n(0.0)), -(Kit.AIM.n(1.0) - me3ar.n(1.0)));
			double walk3ca = (v3c6 > 0.1 ? Math.atan2(-(b3c5.n(0.0) - a3c4.n(0.0)), -(b3c5.n(1.0) - a3c4.n(1.0))) : face3c9);
			double turn3cb = ((walk3ca - face3c9 + Kit.PI) % Kit.TAU + Kit.TAU) % Kit.TAU - Kit.PI;
			double catchUp3cc = Kit.sm(t3ah, END + 0.2, END + 0.34, END + 0.4, END + 0.65);
			g3ag.push().t(me3ar.n(0.0), (Math.abs(Math.sin(t3ah * 11.0)) * 0.04) * run3c7, me3ar.n(1.0)).ry((face3c9 + ((turn3cb * 0.7) * run3c7)) * Kit.seg(t3ah, GO - 0.1, GO + 0.2));
			g3ag.d--;
			Kit.burst(g3ag, me3ar.n(0.0), 1.2, me3ar.n(1.0), t3ah - END - 0.32, 0.35, 8.0 + (k3aj * 2.0), 0.9, 0.14, R3am, 90.0, Double.NaN);
			return null;
		}));
	}
}
