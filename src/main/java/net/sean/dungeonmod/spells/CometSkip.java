package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class CometSkip {
	static final double CZ = 5.0;
	static final Arr SHOT = Arr.of(0.32, 0.92, 1.52);
	static final double FLY = 0.46;
	static final Arr B = Arr.of(1.0 / 3.0, 2.0 / 3.0);

	private CometSkip() {
	}

	static Arr who(double n3fn, Arr F3fo) {
		return ((Arr) (F3fo.at(n3fn % F3fo.size())));
	}

	static Fn path(Arr f3fp, double sd3fq, Obj o3fr) {
		Arr A3fs = Kit.tipOf(CZ);
		return (Fn) a647 -> {
			double u3ft = J.dbl(a647, 0);
			if (J.same(((String) (o3fr.get("path"))), "rain")) {
				double q3fu = Kit.c01(u3ft);
				return Arr.of(Kit.lerp(f3fp.n(0.0) + (sd3fq * 3.4), f3fp.n(0.0), q3fu), Kit.lerp(7.5, 1.2, q3fu), Kit.lerp(f3fp.n(1.0) - 2.6, f3fp.n(1.0) + 0.2, q3fu));
			}
			double w3fv = (Math.sin(u3ft * Kit.PI) * sd3fq) * (J.same(((String) (o3fr.get("path"))), "curve") ? 2.1 : 0.35);
			if (u3ft < B.n(0.0)) {
				double v3fw = u3ft / B.n(0.0);
				return Arr.of(Kit.lerp(A3fs.n(0.0), f3fp.n(0.0), u3ft) + w3fv, Kit.lerp(A3fs.n(1.0), 0.22, v3fw * v3fw), Kit.lerp(A3fs.n(2.0), f3fp.n(1.0) + 0.2, u3ft));
			}
			if (u3ft < B.n(1.0)) {
				double v3fx = (u3ft - B.n(0.0)) / (B.n(1.0) - B.n(0.0));
				return Arr.of(Kit.lerp(A3fs.n(0.0), f3fp.n(0.0), u3ft) + w3fv, 0.22 + (Math.sin(v3fx * Kit.PI) * 1.05), Kit.lerp(A3fs.n(2.0), f3fp.n(1.0) + 0.2, u3ft));
			}
			double v3fy = Kit.c01((u3ft - B.n(1.0)) / (1.0 - B.n(1.0)));
			return Arr.of(Kit.lerp(A3fs.n(0.0), f3fp.n(0.0), u3ft) + w3fv, 0.22 + (J.out(v3fy) * 1.05), Kit.lerp(A3fs.n(2.0), f3fp.n(1.0) + 0.2, u3ft));
		};
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "comet-skip", "school", "cosmic", "slot", "Left click", "dur", (Object) (3.4), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "what", "label", "Comet", "list", Arr.all(Arr.all("star", "Star"), Arr.all("planet", "Tiny planet"), Arr.all("ice", "Ice and dust"))), J.obj("id", "path", "label", "Path", "list", Arr.all(Arr.all("skip", "Skips"), Arr.all("curve", "Skips in a curve"), Arr.all("rain", "Falls from the sky")))), "hits", (Fn) a650 -> {
			double k3fz = J.dbl(a650, 0);
			Arr F3g0 = ((Arr) (J.arg(a650, 1)));
			return F3g0.map((Fn) a649 -> {
				Arr f3g1 = ((Arr) (J.arg(a649, 0)));
				return SHOT.flatMap((Fn) a648 -> {
					double s3g2 = J.dbl(a648, 0);
					double n3g3 = J.dbl(a648, 1);
					return (J.eq(who(n3g3, F3g0), f3g1) ? (k3fz > 2.0 ? Arr.of(s3g2 + FLY, s3g2 + FLY + 0.3) : Arr.of(s3g2 + FLY)) : ((k3fz > 2.0 && J.eq(who(n3g3 + 1.0, F3g0), f3g1)) ? Arr.of(s3g2 + FLY + 0.05) : new Arr()));
				});
			});
		}, "cast", (Fn) a659 -> {
			Cuboids g3g4 = ((Cuboids) (J.arg(a659, 0)));
			double t3g5 = J.dbl(a659, 1);
			Obj env3g6 = ((Obj) (J.arg(a659, 2)));
			double k3g7 = J.dbl(a659, 3);
			Obj o3g8 = ((Obj) (J.arg(a659, 4)));
			Arr F3g9 = ((Arr) (J.arg(a659, 5)));
			Arr R3ga = Kit.pal("cosmic");
			Arr I3gb = (J.same(((String) (o3g8.get("what"))), "ice") ? Kit.pal("frost") : R3ga);
			double S3gc = Math.sqrt(J.SZ);
			J.shots(SHOT, (Fn) a656 -> {
				double s3gd = J.dbl(a656, 0);
				double n3ge = J.dbl(a656, 1);
				{
					double j3gf = 0.0;
					for (; j3gf < ((k3g7 == 3.0 ? 3.0 : 1.0)); j3gf++) {
						double j3gf_ = j3gf;
						Arr f3gg = who(n3ge + (j3gf_ > 1.0 ? 1.0 : 0.0), F3g9);
						double sd3gh = (J.t((n3ge + j3gf_) % 2.0) ? 1.0 : -1.0);
						Fn P03gi = path(f3gg, sd3gh, o3g8);
						Fn P3gn = (Fn) a651 -> {
					double u3gj = J.dbl(a651, 0);
					Arr p3gk = ((Arr) (J.call(P03gi, (Object) (Kit.c01(u3gj)))));
					if (!(J.t(j3gf_))) {
						return p3gk;
					}
					double a3gl = u3gj * 11.0 + (j3gf_ * Kit.PI);
					double q3gm = Math.sin(Kit.c01(u3gj) * Kit.PI) * 0.42;
					return Arr.of(p3gk.n(0.0) + (Math.cos(a3gl) * q3gm), Math.max(0.12, p3gk.n(1.0) + (Math.sin(a3gl) * q3gm)), p3gk.n(2.0));
				};
						double u3go = (t3g5 - s3gd - (j3gf_ > 1.0 ? 0.05 : 0.0)) / FLY;
						double r3gp = ((0.17 + (k3g7 * 0.025)) * S3gc) * (J.t(j3gf_) ? 0.65 : 1.0);
						if ((u3go > 0.0 && u3go < 1.0)) {
							Arr p3gq = ((Arr) (J.call(P3gn, (Object) u3go)));
							Kit.comet(g3g4, P3gn, u3go, 11.0 + (k3g7 * 3.0), 0.032, r3gp * 1.5, I3gb, J.obj("from", (Object) (0.0), "fray", (Object) (0.28)));
							if (J.same(((String) (o3g8.get("what"))), "planet")) {
								g3g4.push().t(p3gq.n(0.0), p3gq.n(1.0), p3gq.n(2.0));
								Kit.planet(g3g4, r3gp * 1.25, n3ge * 3.0, t3g5 * 4.0, 1.0, 2.0);
								g3g4.d--;
							} else {
								Kit.glint(g3g4, p3gq.n(0.0), p3gq.n(1.0), p3gq.n(2.0), r3gp * 3.0, ((Arr) (R3ga.at(1.0))), 1.0, t3g5 * 6.0);
								if (J.same(((String) (o3g8.get("what"))), "ice")) {
									{
										double q3gr = 0.0;
										for (; q3gr < 4.0; q3gr++) {
											double a3gs = t3g5 * 11.0 + ((q3gr * Kit.PI) / 2.0);
											Kit.flake(g3g4, p3gq.n(0.0) + ((Math.cos(a3gs) * r3gp) * 1.6), p3gq.n(1.0) + ((Math.sin(a3gs) * r3gp) * 1.6), p3gq.n(2.0), a3gs, t3g5 * 5.0, 0.14, ((Arr) (I3gb.at(1.0))), Double.NaN, Double.NaN, Double.NaN);
										}
									}
								}
							}
						}
						if ((!(J.t(j3gf_)) && !J.same(((String) (o3g8.get("path"))), "rain"))) {
							Arr q652 = B;
							for (int i653 = 0; i653 < q652.size(); i653++) {
								double b3gt = q652.n(i653);
								Arr p3gu = ((Arr) (J.call(P03gi, (Object) b3gt)));
								double q3gv = t3g5 - s3gd - (b3gt * FLY);
								if ((q3gv > 0.0 && q3gv < 1.5)) {
									Kit.burst(g3g4, p3gu.n(0.0), 0.15, p3gu.n(2.0), q3gv, 0.26, 4.0 + (k3g7 * 2.0), 0.5, 0.11, R3ga, n3ge * 9.0 + (b3gt * 5.0), 0.3);
									if (q3gv < 0.5) {
										Arr q654 = Arr.of(0.0, 0.1).slice(0.0, 1.0 + ((k3g7 > 0.0) ? 1.0 : 0.0));
										for (int i655 = 0; i655 < q654.size(); i655++) {
											double w3gw = q654.n(i655);
											if (q3gv > w3gw) {
												Kit.ring(g3g4, p3gu.n(0.0), p3gu.n(2.0), (J.out((q3gv - w3gw) / 0.5) * (0.65 + (k3g7 * 0.1))) * S3gc, 14.0, 0.07, R3ga, 0.1 + q3gv, 1.0 - (q3gv * 2.0), Double.NaN, Double.NaN, Double.NaN);
											}
										}
									}
									double c3gx = 1.0 - Kit.seg(q3gv, 1.0, 1.5);
									if (k3g7 > 1.0) {
										double m3gy = 16.0 + (k3g7 * 8.0);
										{
											double i3gz = 0.0;
											for (; i3gz < m3gy; i3gz++) {
												double a3h0 = i3gz * 2.4;
												double d3h1 = (((0.55 + (k3g7 * 0.1)) * S3gc) * Math.sqrt(i3gz / m3gy)) * J.out(Kit.seg(q3gv, 0.0, 0.2));
												Kit.cell(g3g4, p3gu.n(0.0) + (Math.cos(a3h0) * d3h1), 0.03, p3gu.n(2.0) + (Math.sin(a3h0) * d3h1), 0.24, 0.025, 0.24, (i3gz % 7.0 == 0.0 ? ((Arr) (R3ga.at(0.0))) : (J.t(i3gz % 3.0) ? Kit.NIGHT : Kit.hue(R3ga, 0.7))), Kit.xc(c3gx), 0.95);
											}
										}
									}
									if (k3g7 > 0.0) {
										double up3h2 = (k3g7 == 3.0 ? J.in2(Kit.seg(t3g5, s3gd + FLY + 0.08, s3gd + FLY + 0.3)) : 0.0);
										if (up3h2 < 1.0) {
											Kit.glint(g3g4, Kit.lerp(p3gu.n(0.0), f3gg.n(0.0), up3h2), Kit.lerp(0.32 + (Math.sin(t3g5 * 5.0 + b3gt) * 0.06), 1.3, up3h2), Kit.lerp(p3gu.n(2.0), f3gg.n(1.0) + 0.3, up3h2), ((0.3 * S3gc) * J.back(Kit.seg(q3gv, 0.0, 0.15))) * c3gx, ((Arr) (R3ga.at(1.0))), c3gx, t3g5 * 2.0);
										}
									}
								}
							}
						}
						double dt3h3 = t3g5 - s3gd - FLY;
						Kit.burst(g3g4, f3gg.n(0.0), 1.25, f3gg.n(1.0) + 0.25, dt3h3, 0.34, 6.0 + (k3g7 * 3.0), 0.75, 0.15, R3ga, n3ge * 11.0 + j3gf_, Double.NaN);
						if (((!(J.t(j3gf_)) && dt3h3 > 0.0) && dt3h3 < 0.4)) {
							{
								double i3h4 = 0.0;
								for (; i3h4 < 5.0; i3h4++) {
									double a3h5 = (i3h4 / 5.0) * Kit.TAU + (Kit.PI / 2.0) + n3ge;
									double d3h6 = (J.out(dt3h3 / 0.4) * (0.6 + (k3g7 * 0.14))) * S3gc;
									Kit.glint(g3g4, f3gg.n(0.0) + (Math.cos(a3h5) * d3h6), 1.3 + (Math.sin(a3h5) * d3h6), f3gg.n(1.0) + 0.35, 0.22 * (1.0 - (dt3h3 / 0.4)), ((Arr) (R3ga.at(1.0))), 1.0, dt3h3 * 5.0);
								}
							}
						}
					}
				}
				return null;
			});
			double th3h7 = 0.0;
			Arr q657 = SHOT;
			for (int i658 = 0; i658 < q657.size(); i658++) {
				double s3h8 = q657.n(i658);
				double q3h9 = t3g5 - s3h8;
				if ((q3h9 > -0.2 && q3h9 < 0.32)) {
					th3h7 = (q3h9 < 0.0 ? (-0.8) * Kit.seg(q3h9, -0.2, -0.03) : 1.0 - Kit.seg(q3h9, 0.07, 0.32));
				}
			}
			return null;
		}));
	}
}
