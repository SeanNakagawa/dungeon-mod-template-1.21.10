package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Siphon {
	static final double CZ = 5.4;
	static final double T0 = 0.4;
	static final double T1 = 2.35;
	static final Arr NS = Arr.of(1.0, 2.0, 3.0, 5.0);
	static final Arr SIP = Arr.of(0.95, 1.25, 1.55, 1.85, 2.15, 2.4);
	static final Arr PULL = Arr.of(0.2, 0.28, 0.38, 0.55);
	static final double FROM = 0.25;

	private Siphon() {
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "siphon", "school", "blood", "slot", "Right click", "dur", (Object) (3.5), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "keep", "label", "You keep", "list", Arr.all(Arr.all("ring", "Rings of drops"), Arr.all("spears", "Spears, thrown back"), Arr.all("wings", "Wings"))), J.obj("id", "line", "label", "Ribbons", "list", Arr.all(Arr.all("twist", "Twisted"), Arr.all("beads", "Strings of beads"), Arr.all("barb", "With hooks")))), "hits", (Fn) a741 -> {
			double k3vv = J.dbl(a741, 0);
			Arr F3vw = ((Arr) (J.arg(a741, 1)));
			Obj o3vx = ((Obj) (J.arg(a741, 2)));
			return F3vw.map((Fn) a740 -> {
				Arr f3vy = ((Arr) (J.arg(a740, 0)));
				double i3vz = J.dbl(a740, 1);
				return (i3vz < NS.n(k3vv) ? J.join(Arr.of((Object) (T0 + (i3vz * 0.06))), Arr.of((Object) (0.95 + (i3vz * 0.06))), Arr.of((Object) (1.45 + (i3vz * 0.06))), Arr.of((Object) (1.95 + (i3vz * 0.06))), (J.same(((String) (o3vx.get("keep"))), "spears") ? Arr.of(T1 + 0.52 + (i3vz * 0.07)) : new Arr())) : ((J.same(((String) (o3vx.get("keep"))), "spears") && k3vv > 1.0) ? Arr.of(T1 + 0.52 + (i3vz * 0.07)) : new Arr()));
			});
		}, "cast", (Fn) a750 -> {
			Cuboids g3w0 = ((Cuboids) (J.arg(a750, 0)));
			double t3w1 = J.dbl(a750, 1);
			Obj env3w2 = ((Obj) (J.arg(a750, 2)));
			double k3w3 = J.dbl(a750, 3);
			Obj o3w4 = ((Obj) (J.arg(a750, 4)));
			Arr F3w5 = ((Arr) (J.arg(a750, 5)));
			Obj cam3w6 = ((Obj) (J.arg(a750, 6)));
			Arr R3w7 = Kit.pal("blood");
			double S3w8 = Math.sqrt(J.SZ);
			Arr hand3w9 = Arr.of(-0.45, 1.75, CZ - 0.75);
			double got3wa = Kit.seg(t3w1, 0.9, T1);
			double n3wb = NS.n(k3w3);
			double end3wc = J.in_(Kit.seg(t3w1, T1, T1 + 0.25));
			{
				double i3wd = 0.0;
				for (; i3wd < n3wb; i3wd++) {
					double i3wd_ = i3wd;
					Arr f3we = ((Arr) (F3w5.at(i3wd_)));
					double s03wf = T0 - 0.28 + (i3wd_ * 0.06);
					double out3wg = J.out(Kit.seg(t3w1, s03wf, s03wf + 0.28));
					if ((out3wg <= 0.0 || end3wc >= 1.0)) {
						continue;
					}
					double sd3wh = i3wd_ - ((n3wb - 1.0) / 2.0);
					Fn P3wk = (Fn) a742 -> {
				double u3wi = J.dbl(a742, 0);
				double w3wj = Math.sin(u3wi * Kit.PI);
				return Arr.of(Kit.lerp(f3we.n(0.0), hand3w9.n(0.0), u3wi) + (((w3wj * sd3wh) * 0.75) * S3w8) + ((Math.sin(u3wi * 7.0 - (t3w1 * 5.0) + i3wd_) * 0.12) * w3wj), Kit.lerp(1.25, hand3w9.n(1.0), u3wi) + (w3wj * (0.5 + (0.3 * Math.sin(i3wd_ * 2.0)))) + ((Math.cos(u3wi * 6.0 - (t3w1 * 4.0) + i3wd_) * 0.1) * w3wj), Kit.lerp(f3we.n(1.0) + 0.25, hand3w9.n(2.0), u3wi));
			};
					double a03wl = 1.0 - out3wg;
					double b03wm = 1.0 - end3wc;
					Fn span3wo = (Fn) a743 -> {
				Object u3wn = J.arg(a743, 0);
				return (Object) (Kit.lerp(a03wl, 1.0, J.num(u3wn)) * 1.0);
			};
					double beat3wp = 0.5 + (0.5 * Math.sin(t3w1 * 9.0));
					double th3wq = (0.075 + (k3w3 * 0.012)) * (1.0 + (k3w3 > 1.0 ? beat3wp * 0.35 : 0.0));
					Arr q744 = (J.same(((String) (o3w4.get("line"))), "twist") ? Arr.of(0.0, Kit.PI) : Arr.of(0.0));
					for (int i745 = 0; i745 < q744.size(); i745++) {
						double q3wr = q744.n(i745);
						Object A3ws = null;
						double M3wt = 24.0;
						{
							double j3wu = 0.0;
							for (; j3wu <= M3wt; j3wu++) {
								double u3wv = Kit.lerp(Math.max(a03wl, end3wc), 1.0, j3wu / M3wt);
								Arr p3ww = ((Arr) (J.call(P3wk, (Object) u3wv)));
								double a3wx = u3wv * 13.0 - (t3w1 * 7.0) + q3wr;
								double w3wy = (J.same(((String) (o3w4.get("line"))), "twist") ? 0.11 : 0.0) * S3w8;
								J.set(p3ww, (Object) (0.0), (Object) (J.num(J.idx(p3ww, (Object) (0.0))) + (Math.cos(a3wx) * w3wy)));
								J.set(p3ww, (Object) (1.0), (Object) (J.num(J.idx(p3ww, (Object) (1.0))) + (Math.sin(a3wx) * w3wy)));
								if (J.t(A3ws)) {
									if (J.same(((String) (o3w4.get("line"))), "beads")) {
										if (J.t(j3wu % 2.0)) {
											Kit.mote(g3w0, p3ww.n(0.0), p3ww.n(1.0), p3ww.n(2.0), (0.15 * S3w8) * (1.0 + (0.3 * Math.sin(u3wv * 20.0 + (t3w1 * 12.0)))), Kit.hue(R3w7, 0.25 + ((j3wu % 4.0) * 0.1)), Double.NaN, (Mat) null);
										}
									} else {
										Kit.glowRod(g3w0, ((Arr) (A3ws)), p3ww, th3wq, R3w7, 0.3 + (J.t(q3wr) ? 0.2 : 0.0) + ((j3wu % 3.0) * 0.06), Double.NaN);
									}
									if ((J.same(((String) (o3w4.get("line"))), "barb") && j3wu % 4.0 == 0.0)) {
										Kit.mote(g3w0, p3ww.n(0.0), p3ww.n(1.0) + 0.1, p3ww.n(2.0), 0.1, ((Arr) (R3w7.at(0.0))), Double.NaN, (Mat) null);
										Kit.mote(g3w0, p3ww.n(0.0), p3ww.n(1.0) - 0.12, p3ww.n(2.0), 0.12, Kit.hue(R3w7, 0.5), Double.NaN, (Mat) null);
									}
								}
								A3ws = p3ww;
							}
						}
					}
					if (t3w1 > T0 + (i3wd_ * 0.06)) {
						double m3wz = Kit.nn(3.0 + (k3w3 * 2.0));
						{
							double j3x0 = 0.0;
							for (; j3x0 < m3wz; j3x0++) {
								double u3x1 = (t3w1 * 1.1 + (j3x0 / m3wz) + (i3wd_ * 0.2)) % 1.0;
								if (u3x1 < end3wc) {
									continue;
								}
								Arr p3x2 = ((Arr) (J.call(P3wk, (Object) u3x1)));
								Kit.mote(g3w0, p3x2.n(0.0), p3x2.n(1.0), p3x2.n(2.0), ((0.17 + (k3w3 * 0.02)) * S3w8) * (0.7 + (0.5 * Math.sin(u3x1 * Kit.PI))), ((Arr) (R3w7.at((J.t(j3x0 % 3.0) ? 1.0 : 0.0)))), Double.NaN, (Mat) null);
							}
						}
						double hk3x3 = 1.0 - end3wc;
						g3w0.push().t(f3we.n(0.0), 1.25, f3we.n(1.0) + 0.3).rx(Kit.PI / 2.0);
						Kit.hoop(g3w0, ((0.3 + (0.05 * beat3wp)) * S3w8) * hk3x3, 0.07, R3w7, 0.2, 1.0, J.obj("spin", (Object) (t3w1 * 4.0), "step", (Object) (0.14), "gap", (Object) (3.0)));
						g3w0.d--;
						if ((k3w3 > 0.0 && (t3w1 * 2.0 + (i3wd_ * 0.3)) % 1.0 < 0.5)) {
							Kit.burst(g3w0, f3we.n(0.0), 1.2, f3we.n(1.0) + 0.25, ((t3w1 * 2.0 + (i3wd_ * 0.3)) % 1.0) * 0.5, 0.25, 3.0, 0.4, 0.1, R3w7, i3wd_ * 7.0, Double.NaN);
						}
					}
				}
			}
			if ((t3w1 > T0 && t3w1 < T1)) {
				Kit.mote(g3w0, hand3w9.n(0.0), hand3w9.n(1.0), hand3w9.n(2.0), ((0.18 + (got3wa * 0.22)) * S3w8) * (1.0 + (0.15 * Math.sin(t3w1 * 18.0))), ((Arr) (R3w7.at(0.0))), Double.NaN, (Mat) null);
				Kit.mote(g3w0, hand3w9.n(0.0), hand3w9.n(1.0), hand3w9.n(2.0), (0.3 + (got3wa * 0.3)) * S3w8, ((Arr) (R3w7.at(1.0))), 0.5, (Mat) null);
			}
			double each3x4 = PULL.n(k3w3) / SIP.size();
			Arr gain3x6 = SIP.map((Fn) a746 -> {
				double s3x5 = J.dbl(a746, 0);
				return Arr.of(s3x5, each3x4);
			});
			double now3x7 = Kit.healthOf(t3w1, FROM, gain3x6);
			double was3x8 = Kit.healthOf(t3w1 - 0.25, FROM, gain3x6);
			SIP.forEach((Fn) a747 -> {
				double s3x9 = J.dbl(a747, 0);
				double j3xa = J.dbl(a747, 1);
				Kit.mend(g3w0, 0.0, CZ, t3w1 - s3x9, 3.0 + k3w3, R3w7, j3xa * 30.0, 0.8 + (k3w3 * 0.06), Double.NaN);
				double q3xb = t3w1 - s3x9;
				if ((q3xb > 0.0 && q3xb < 0.3)) {
					Kit.mote(g3w0, hand3w9.n(0.0), hand3w9.n(1.0), hand3w9.n(2.0), 0.3 * (1.0 - (q3xb * 3.0)), ((Arr) (R3w7.at(0.0))), Double.NaN, (Mat) null);
					g3w0.push().t(0.0, 1.2 + (q3xb * 2.0), CZ);
					Kit.hoop(g3w0, (0.7 - (q3xb * 0.5)) * S3w8, 0.06, R3w7, 0.1 + q3xb, 1.0 - (q3xb * 3.0), J.obj("step", (Object) (0.16)));
					g3w0.d--;
				}
				return null;
			});
			double kp3xc = J.io(Kit.seg(t3w1, 1.0, T1));
			double off3xd = Kit.seg(t3w1, 3.05, 3.4);
			if ((kp3xc > 0.0 && off3xd < 1.0)) {
				if (J.same(((String) (o3w4.get("keep"))), "ring")) {
					{
						double q3xe = 0.0;
						for (; q3xe < (1.0 + ((k3w3 > 1.0) ? 1.0 : 0.0) + ((k3w3 > 2.0) ? 1.0 : 0.0)); q3xe++) {
							double m3xf = Kit.nn(8.0 + (k3w3 * 4.0));
							double r3xg = (0.85 + (q3xe * 0.22)) * S3w8;
							{
								double i3xh = 0.0;
								for (; i3xh < m3xf; i3xh++) {
									if (i3xh / m3xf > kp3xc) {
										break;
									}
									double a3xi = (i3xh / m3xf) * Kit.TAU + (t3w1 * (J.t(q3xe % 2.0) ? -3.4 : 2.6));
									double tl3xj = (q3xe == 1.0 ? 0.5 : (q3xe == 2.0 ? -0.5 : 0.0));
									Kit.mote(g3w0, Math.cos(a3xi) * r3xg, 1.15 + (Math.sin(a3xi) * tl3xj) + (Math.sin(t3w1 * 4.0 + i3xh) * 0.05) + off3xd, CZ + (Math.sin(a3xi) * r3xg), (0.16 * (1.0 - off3xd)) * (J.t(i3xh % 3.0) ? 1.0 : 1.35), Kit.hue(R3w7, 0.15 + ((i3xh % 4.0) * 0.14)), Double.NaN, (Mat) null);
								}
							}
						}
					}
				}
				if (J.same(((String) (o3w4.get("keep"))), "spears")) {
					double m3xk = Math.max(n3wb, (k3w3 > 1.0 ? F3w5.size() : n3wb));
					{
						double i3xl = 0.0;
						for (; i3xl < m3xk; i3xl++) {
							double a3xm = (i3xl - ((m3xk - 1.0) / 2.0)) * 0.5;
							double h3xn = T1 + 0.3 + (i3xl * 0.07);
							double u3xo = (t3w1 - h3xn) / 0.22;
							Arr A3xp = Arr.of((Math.sin(a3xm) * 1.4) * S3w8, 2.3 + (Math.cos(a3xm) * 0.55), CZ + 0.1);
							Arr f3xq = ((Arr) (F3w5.at(i3xl % F3w5.size())));
							double v3xr = J.in2(Kit.c01(u3xo));
							double gr3xs = J.back(Kit.seg(t3w1, 1.1 + (i3xl * 0.12), 1.5 + (i3xl * 0.12)));
							if ((u3xo < 1.0 && gr3xs > 0.0)) {
								Arr p3xt = Arr.of(Kit.lerp(A3xp.n(0.0), f3xq.n(0.0), v3xr), Kit.lerp(A3xp.n(1.0), 1.25, v3xr), Kit.lerp(A3xp.n(2.0), f3xq.n(1.0) + 0.2, v3xr));
								double L3xu = ((0.95 + (k3w3 * 0.1)) * S3w8) * gr3xs;
								Kit.facing(g3w0, p3xt, Arr.of(f3xq.n(0.0), 1.25, f3xq.n(1.0) + 0.1));
								Kit.cell(g3w0, 0.0, 0.0, 0.0, 0.1, 0.1, L3xu, Kit.hue(R3w7, 0.4), Double.NaN, Double.NaN);
								Kit.cell(g3w0, 0.0, 0.0, L3xu * 0.5, 0.2, 0.08, L3xu * 0.3, ((Arr) (R3w7.at(1.0))), 1.0, 1.0);
								Kit.cell(g3w0, 0.0, 0.0, L3xu * 0.7, 0.08, 0.08, L3xu * 0.2, ((Arr) (R3w7.at(0.0))), 1.0, 1.0);
								if (u3xo > 0.0) {
									{
										double j3xv = 1.0;
										for (; j3xv < 5.0; j3xv++) {
											Kit.mote(g3w0, 0.0, 0.0, (-L3xu) * 0.4 - (j3xv * 0.22), 0.16 - (j3xv * 0.025), Kit.hue(R3w7, j3xv * 0.18), Double.NaN, (Mat) null);
										}
									}
								}
								g3w0.d--;
							}
							Kit.burst(g3w0, f3xq.n(0.0), 1.25, f3xq.n(1.0) + 0.2, t3w1 - h3xn - 0.22, 0.35, 8.0 + (k3w3 * 2.0), 0.85, 0.16, R3w7, i3xl * 9.0, Double.NaN);
						}
					}
				}
				if (J.same(((String) (o3w4.get("keep"))), "wings")) {
					double flap3xw = Math.sin(t3w1 * 6.0) * 0.25;
					double w3xx = kp3xc * (1.0 - off3xd);
					g3w0.push().t(0.0, 1.5, CZ + 0.28);
					Arr q748 = Arr.of(-1.0, 1.0);
					for (int i749 = 0; i749 < q748.size(); i749++) {
						double s3xy = q748.n(i749);
						g3w0.push().ry(s3xy * (0.35 + flap3xw));
						{
							double i3xz = 0.0;
							for (; i3xz < 5.0 + k3w3; i3xz++) {
								double u3y0 = i3xz / (4.0 + k3w3);
								double a3y1 = 1.25 - (u3y0 * 1.7);
								double L3y2 = ((1.5 + (k3w3 * 0.2) - (Math.abs(u3y0 - 0.35) * 0.9)) * S3w8) * w3xx;
								Arr A3y3 = Arr.of(s3xy * 0.12, 0.0, 0.0);
								{
									double j3y4 = 1.0;
									for (; j3y4 <= 5.0; j3y4++) {
										double v3y5 = j3y4 / 5.0;
										double b3y6 = a3y1 - (v3y5 * 0.45);
										Arr e3y7 = Arr.of(s3xy * (0.12 + ((Math.cos(b3y6) * L3y2) * v3y5)), (Math.sin(b3y6) * L3y2) * v3y5, v3y5 * 0.12);
										Kit.glowRod(g3w0, A3y3, e3y7, 0.15 * (1.0 - (v3y5 * 0.5)), R3w7, 0.15 + (u3y0 * 0.3) + (v3y5 * 0.3), Double.NaN);
										A3y3 = e3y7;
									}
								}
								if ((t3w1 * 2.0 + (i3xz * 0.37)) % 1.0 < 0.6) {
									Kit.mote(g3w0, A3y3.n(0.0), A3y3.n(1.0) - (((t3w1 * 2.0 + (i3xz * 0.37)) % 1.0) * 0.8), A3y3.n(2.0), 0.1, ((Arr) (R3w7.at(1.0))), Double.NaN, (Mat) null);
								}
							}
						}
						g3w0.d--;
					}
					g3w0.d--;
				}
			}
			double rch3y8 = J.back(Kit.seg(t3w1, 0.05, 0.25));
			double pull3y9 = J.io(Kit.seg(t3w1, 0.6, 1.9));
			double thw3ya = (J.same(((String) (o3w4.get("keep"))), "spears") ? Kit.sm(t3w1, T1 + 0.25, T1 + 0.35, T1 + 0.6, T1 + 0.9) : 0.0);
			double rc3yb = J.io(Kit.seg(t3w1, 2.9, 3.3));
			return null;
		}));
	}
}
