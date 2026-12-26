package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Rip {
	static final double CZ = 5.0;
	static final Arr SHOT = Arr.of(0.28, 0.9, 1.52);
	static final Arr WHO = Arr.of(4.0, 0.0, 1.0);
	static final double SPD = 17.0;
	static final Arr LN = Arr.of(1.5, 1.8, 2.2, 2.8);
	static final Arr A = Kit.tipOf(CZ);

	private Rip() {
	}

	static Arr aim(double n3mk, Arr F3ml) {
		Arr f3mm = ((Arr) (F3ml.at(WHO.n(n3mk) % F3ml.size())));
		return Arr.of(f3mm.n(0.0), 1.35, f3mm.n(1.0) + 0.5);
	}

	static double hit(double n3mn, Arr F3mo) {
		Arr p3mp = aim(n3mn, F3mo);
		return SHOT.n(n3mn) + (J.hypot(p3mp.n(0.0) - A.n(0.0), p3mp.n(1.0) - A.n(1.0), p3mp.n(2.0) - A.n(2.0)) / SPD);
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "rip", "school", "void", "slot", "Left click", "dur", (Object) (3.0), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "shot", "label", "Projectile", "list", Arr.all(Arr.all("orb", "Dark ball"), Arr.all("slit", "Flying crack"), Arr.all("shard", "Splinters"))), J.obj("id", "cut", "label", "Tear", "list", Arr.all(Arr.all("slash", "Slanted"), Arr.all("claw", "Claw marks"), Arr.all("mouth", "Opens like a mouth"))), J.obj("id", "shut", "label", "It closes", "list", Arr.all(Arr.all("snap", "With a snap"), Arr.all("drip", "Dripping"), Arr.all("shard", "Into splinters")))), "hits", (Fn) a685 -> {
			double k3mq = J.dbl(a685, 0);
			Arr F3mr = ((Arr) (J.arg(a685, 1)));
			return F3mr.map((Fn) a684 -> {
				Arr f3ms = ((Arr) (J.arg(a684, 0)));
				double i3mt = J.dbl(a684, 1);
				return SHOT.flatMap((Fn) a683 -> {
					double s3mu = J.dbl(a683, 0);
					double n3mv = J.dbl(a683, 1);
					return (WHO.n(n3mv) % F3mr.size() == i3mt ? Arr.of(hit(n3mv, F3mr), hit(n3mv, F3mr) + 0.38) : new Arr());
				});
			});
		}, "cast", (Fn) a696 -> {
			Cuboids g3mw = ((Cuboids) (J.arg(a696, 0)));
			double t3mx = J.dbl(a696, 1);
			Obj env3my = ((Obj) (J.arg(a696, 2)));
			double k3mz = J.dbl(a696, 3);
			Obj o3n0 = ((Obj) (J.arg(a696, 4)));
			Arr F3n1 = ((Arr) (J.arg(a696, 5)));
			Arr R3n2 = Kit.pal("void");
			double S3n3 = Math.sqrt(J.SZ);
			double L3n4 = LN.n(k3mz) * S3n3;
			J.shots(SHOT, (Fn) a694 -> {
				double s3n5 = J.dbl(a694, 0);
				double n3n6 = J.dbl(a694, 1);
				double h3n7 = hit(n3n6, F3n1);
				double q3n8 = t3mx - h3n7;
				double life3n9 = 0.38 + (k3mz * 0.05);
				Arr tg3na = aim(n3n6, F3n1);
				double fly3nb = h3n7 - s3n5;
				if ((t3mx > s3n5 - 0.2 && q3n8 < 0.0)) {
					double u3nc = Kit.c01((t3mx - s3n5) / fly3nb);
					Fn P3ne = (Fn) a686 -> {
					double v3nd = J.dbl(a686, 0);
					return Arr.of(Kit.lerp(A.n(0.0), tg3na.n(0.0), v3nd), Kit.lerp(A.n(1.0), tg3na.n(1.0), v3nd) + (Math.sin(v3nd * Kit.PI) * 0.12), Kit.lerp(A.n(2.0), tg3na.n(2.0), v3nd));
				};
					Arr p3nf = ((Arr) (J.call(P3ne, (Object) u3nc)));
					double gr3ng = J.back(Kit.seg(t3mx, s3n5 - 0.2, s3n5 - 0.03));
					double r3nh = ((0.2 + (k3mz * 0.035)) * S3n3) * gr3ng;
					g3mw.push();
					Kit.facing(g3mw, p3nf, tg3na);
					if (J.same(((String) (o3n0.get("shot"))), "slit")) {
						g3mw.rz(t3mx * 9.0 + n3n6);
						Kit.tear(g3mw, r3nh * 5.0, r3nh * 1.3, 1.0, R3n2, t3mx, 1.0, n3n6 * 7.0, 9.0);
						g3mw.rz(Kit.PI / 2.0);
						if (k3mz > 0.0) {
							Kit.tear(g3mw, r3nh * 3.2, r3nh * 0.9, 1.0, R3n2, t3mx, 1.0, n3n6 * 7.0 + 3.0, 7.0);
						}
					} else if (J.same(((String) (o3n0.get("shot"))), "shard")) {
						{
							double i3ni = 0.0;
							for (; i3ni < 5.0 + (k3mz * 2.0); i3ni++) {
								double a3nj = i3ni * 2.4 + (t3mx * 11.0);
								double d3nk = r3nh * (0.5 + (0.9 * J.rnd(i3ni)));
								g3mw.push().t(Math.cos(a3nj) * d3nk, Math.sin(a3nj) * d3nk, ((J.rnd(i3ni + 3.0) - 0.6) * r3nh) * 4.0).rz(a3nj);
								Kit.cell(g3mw, 0.0, 0.0, 0.0, 0.12 * S3n3, 0.07, 0.42 * S3n3, (J.t(i3ni % 3.0) ? Kit.INK : Kit.hue(R3n2, 0.15)), 1.0, 1.0);
								Kit.cell(g3mw, 0.0, 0.05, 0.0, 0.05, 0.04, 0.46 * S3n3, Kit.hue(R3n2, 0.1 + (J.rnd(i3ni) * 0.3)), 1.0, 1.0);
								g3mw.d--;
							}
						}
					} else {
						Kit.orb(g3mw, r3nh, 2.0, (Fn) a687 -> {
					double x3nl = J.dbl(a687, 0);
					double y3nm = J.dbl(a687, 1);
					double z3nn = J.dbl(a687, 2);
					double a3no = J.dbl(a687, 3);
					double b3np = J.dbl(a687, 4);
					double c3nq = J.dbl(a687, 5);
					return J.obj("k", (J.rnd(a3no * 3.0 + (b3np * 5.0) + (c3nq * 7.0) + Math.floor(t3mx * 14.0)) > 0.86 ? ((Arr) (R3n2.at(1.0))) : Kit.INK), "c", (Object) (1.0), "g", (Object) (1.0));
				});
						Kit.orb(g3mw, r3nh * 1.4, 3.0, (Fn) a688 -> {
					double x3nr = J.dbl(a688, 0);
					double y3ns = J.dbl(a688, 1);
					double z3nt = J.dbl(a688, 2);
					double a3nu = J.dbl(a688, 3);
					double b3nv = J.dbl(a688, 4);
					double c3nw = J.dbl(a688, 5);
					return (J.rnd(a3nu * 5.0 + (b3nv * 3.0) + (c3nw * 11.0) + Math.floor(t3mx * 14.0)) > 0.74 ? J.obj("k", Kit.hue(R3n2, 0.15 + (J.rnd(a3nu + b3nv) * 0.3)), "c", (Object) (0.7), "g", (Object) (1.0)) : ((Obj) (null)));
				});
						if (k3mz > 0.0) {
							g3mw.push().rx(Kit.PI / 2.0).rx(0.4);
							Kit.hoop(g3mw, r3nh * 1.9, 0.06, R3n2, 0.15, 1.0, J.obj("spin", (Object) (t3mx * 12.0), "gap", (Object) (3.0), "step", (Object) (0.14)));
							g3mw.d--;
						}
					}
					g3mw.d -= (int) (2.0);
					if (t3mx > s3n5) {
						{
							double i3nx = 1.0;
							for (; i3nx < 1.0 + Math.floor((5.0 + (k3mz * 3.0)) * J.TRAIL + .5); i3nx++) {
								double v3ny = u3nc - (i3nx * 0.045);
								if (v3ny < 0.0) {
									break;
								}
								Arr w3nz = ((Arr) (J.call(P3ne, (Object) v3ny)));
								double a3o0 = i3nx * 2.1 + (t3mx * 9.0);
								double d3o1 = 0.05 + (i3nx * 0.018);
								Kit.mote(g3mw, w3nz.n(0.0) + (Math.cos(a3o0) * d3o1), w3nz.n(1.0) + (Math.sin(a3o0) * d3o1), w3nz.n(2.0), (0.17 - (i3nx * 0.009)) * S3n3, (J.t(i3nx % 3.0) ? Kit.INK : Kit.hue(R3n2, 0.1 + (i3nx * 0.08))), 1.0 - (i3nx * 0.06), (Mat) null);
							}
						}
						if (k3mz > 1.0) {
							{
								double i3o2 = 0.0;
								for (; i3o2 < 8.0; i3o2++) {
									double v3o3 = (t3mx * 4.0 + (i3o2 / 8.0)) % 1.0;
									double a3o4 = i3o2 * 2.4;
									double d3o5 = (1.0 - v3o3) * 0.8;
									Kit.mote(g3mw, p3nf.n(0.0) + (Math.cos(a3o4) * d3o5), p3nf.n(1.0) + (Math.sin(a3o4) * d3o5), p3nf.n(2.0) + ((1.0 - v3o3) * 0.5), 0.08, Kit.hue(R3n2, 0.6 - (v3o3 * 0.5)), Double.NaN, (Mat) null);
								}
							}
						}
					}
				}
				if ((q3n8 > 0.0 && q3n8 < life3n9 + 0.5)) {
					double op3o6 = J.back(Kit.seg(q3n8, 0.0, 0.09), 2.4) * (1.0 - J.in_(Kit.seg(q3n8, life3n9 - 0.08, life3n9)));
					double sg3o7 = (J.t(n3n6 % 2.0) ? 1.0 : -1.0);
					Arr cuts3o9 = (J.same(((String) (o3n0.get("cut"))), "claw") ? Arr.of(-1.0, 0.0, 1.0).map((Fn) a689 -> {
					double j3o8 = J.dbl(a689, 0);
					return Arr.of((j3o8 * 0.42) * S3n3, sg3o7 * 0.5, 1.0 - (Math.abs(j3o8) * 0.2));
				}) : (J.same(((String) (o3n0.get("cut"))), "mouth") ? Arr.all(Arr.of(0.0, Kit.PI / 2.0 + (sg3o7 * 0.1), 1.0)) : J.join(Arr.of(Arr.of(0.0, sg3o7 * 0.8, 1.0)), (k3mz > 0.0 ? Arr.all(Arr.of(0.0, (-sg3o7) * 0.55, 0.62)) : new Arr()))));
					if ((k3mz == 3.0 && !J.same(((String) (o3n0.get("cut"))), "mouth"))) {
						cuts3o9.push(Arr.of((sg3o7 * 0.5) * S3n3, sg3o7 * 1.3, 0.5), Arr.of(((-sg3o7) * 0.5) * S3n3, sg3o7 * 0.25, 0.5));
					}
					if (q3n8 < life3n9) {
						cuts3o9.forEach((Fn) a693 -> {
					Arr q690 = (Arr) (J.arg(a693, 0));
					double x3oa = q690.n(0);
					double a3ob = q690.n(1);
					double l3oc = q690.n(2);
					double j3od = J.dbl(a693, 1);
					double d3oe = q3n8 - (j3od * 0.03);
					if (d3oe < 0.0) {
						return null;
					}
					g3mw.push().t(tg3na.n(0.0) + x3oa, tg3na.n(1.0), tg3na.n(2.0) + (j3od * 0.05)).ry(0.25).rz(a3ob);
					Kit.tear(g3mw, L3n4 * l3oc, (J.same(((String) (o3n0.get("cut"))), "mouth") ? 0.75 : 0.34 + (k3mz * 0.04)) * S3n3, op3o6, R3n2, t3mx, 1.0, n3n6 * 7.0 + j3od, 11.0 + (k3mz * 2.0));
					if ((k3mz == 3.0 && op3o6 > 0.5)) {
						{
							double i3of = 0.0;
							for (; i3of < 7.0; i3of++) {
								double v3og = J.rnd(i3of + n3n6) * 1.4 - 0.7;
								Kit.mote(g3mw, (J.rnd(i3of + 5.0) - 0.5) * 0.2, ((v3og * L3n4) * l3oc) / 2.0, 0.06, 0.07, (J.t(i3of % 2.0) ? Arr.of(1.0, 0.4, 0.6) : ((Arr) (R3n2.at(1.0)))), Double.NaN, (Mat) null);
							}
						}
					}
					if (J.same(((String) (o3n0.get("cut"))), "mouth")) {
						{
							double i3oh = 0.0;
							for (; i3oh < 9.0; i3oh++) {
								double v3oi = ((i3oh + 0.5) / 9.0) * 2.0 - 1.0;
								double w3oj = (((1.0 - (v3oi * v3oi)) * 0.75) * S3n3) * op3o6;
								Arr q691 = Arr.of(-1.0, 1.0);
								for (int i692 = 0; i692 < q691.size(); i692++) {
									double e3ok = q691.n(i692);
									Kit.cell(g3mw, (e3ok * w3oj) * 0.32, (((v3oi * L3n4) * l3oc) / 2.0) * 0.92, 0.05, w3oj * 0.3, 0.1, 0.06, Kit.hue(R3n2, 0.05), 1.0, 1.0);
								}
							}
						}
					}
					g3mw.d--;
					return null;
				});
						if (q3n8 < 0.1) {
						}
					}
					Kit.burst(g3mw, tg3na.n(0.0), tg3na.n(1.0), tg3na.n(2.0), q3n8, 0.22, 5.0 + (k3mz * 2.0), 0.8, 0.12, R3n2, n3n6 * 13.0, Double.NaN);
					if (k3mz > 0.0) {
						{
							double i3ol = 0.0;
							for (; i3ol < 4.0 + (k3mz * 2.0); i3ol++) {
								double a3om = i3ol * 2.4;
								double v3on = Kit.c01(q3n8 / (life3n9 + 0.4));
								Kit.mote(g3mw, tg3na.n(0.0) + (Math.cos(a3om) * (0.25 + (v3on * 0.3))), tg3na.n(1.0) + (((J.rnd(i3ol + n3n6) - 0.5) * L3n4) * 0.8) - ((v3on * v3on) * 0.8), tg3na.n(2.0) + 0.1, 0.1 * (1.0 - v3on), Kit.hue(R3n2, 0.15 + (v3on * 0.6)), Double.NaN, (Mat) null);
							}
						}
					}
					if ((k3mz > 1.0 && q3n8 < life3n9)) {
						{
							double i3oo = 0.0;
							for (; i3oo < Kit.nn(10.0 + (k3mz * 4.0)); i3oo++) {
								double v3op = (q3n8 * 3.0 + J.rnd(i3oo)) % 1.0;
								double a3oq = i3oo * 2.4;
								double d3or = (1.0 - v3op) * (1.1 + (k3mz * 0.15));
								Kit.mote(g3mw, tg3na.n(0.0) + (Math.cos(a3oq) * d3or), tg3na.n(1.0) + (Math.sin(a3oq) * d3or), tg3na.n(2.0) + ((J.rnd(i3oo) - 0.3) * 0.5), 0.09, Kit.hue(R3n2, 0.7 - (v3op * 0.6)), Double.NaN, (Mat) null);
							}
						}
					}
					double e3os = q3n8 - life3n9;
					if (e3os > 0.0) {
						if (J.same(((String) (o3n0.get("shut"))), "snap")) {
							Kit.burst(g3mw, tg3na.n(0.0), tg3na.n(1.0), tg3na.n(2.0), e3os, 0.25, 5.0 + (k3mz * 2.0), 0.6, 0.12, R3n2, n3n6 * 9.0, Double.NaN);
							if (e3os < 0.08) {
								Kit.cell(g3mw, tg3na.n(0.0), tg3na.n(1.0), tg3na.n(2.0), L3n4 * 0.8, 0.06, 0.06, ((Arr) (R3n2.at(0.0))), 1.0, 1.0);
							}
						}
						if (J.same(((String) (o3n0.get("shut"))), "drip")) {
							{
								double i3ot = 0.0;
								for (; i3ot < 6.0 + (k3mz * 2.0); i3ot++) {
									double y3ou = tg3na.n(1.0) + ((J.rnd(i3ot + n3n6) - 0.3) * 0.9) - ((e3os * e3os) * 9.0) - (e3os * J.rnd(i3ot));
									if (y3ou > 0.06) {
										Kit.cell(g3mw, tg3na.n(0.0) + (((J.rnd(i3ot + 4.0) - 0.5) * L3n4) * 0.6), y3ou, tg3na.n(2.0), 0.08, 0.24, 0.08, (J.t(i3ot % 3.0) ? Kit.INK : ((Arr) (R3n2.at(1.0)))), 1.0, 1.0);
									}
								}
							}
						}
						if (J.same(((String) (o3n0.get("shut"))), "shard")) {
							{
								double i3ov = 0.0;
								for (; i3ov < 7.0 + (k3mz * 3.0); i3ov++) {
									double a3ow = J.rnd(i3ov + n3n6) * Kit.TAU;
									Kit.flake(g3mw, tg3na.n(0.0) + ((Math.cos(a3ow) * e3os) * (2.0 + (J.rnd(i3ov) * 2.0))), Math.max(0.06, tg3na.n(1.0) + ((Math.sin(a3ow) * e3os) * 2.4) - ((e3os * e3os) * 7.0)), tg3na.n(2.0) + ((J.rnd(i3ov + 3.0) * e3os) * 2.0), a3ow + (e3os * 9.0), i3ov + (e3os * 8.0), 0.24 * (1.0 - e3os), (J.t(i3ov % 3.0) ? Kit.INK : Kit.hue(R3n2, 0.2)), 1.0, 1.0, Double.NaN);
								}
							}
						}
					}
				}
				return null;
			});
			double[] th3ox = {0.0};
			double[] sd3oy = {1.0};
			J.shots(SHOT, (Fn) a695 -> {
				double s3oz = J.dbl(a695, 0);
				double n3p0 = J.dbl(a695, 1);
				double q3p1 = t3mx - s3oz;
				if ((q3p1 > -0.2 && q3p1 < 0.3)) {
					th3ox[0] = (q3p1 < 0.0 ? (-0.7) * Kit.seg(q3p1, -0.2, -0.04) : 1.0 - Kit.seg(q3p1, 0.08, 0.3));
					sd3oy[0] = (J.t(n3p0 % 2.0) ? -1.0 : 1.0);
				}
				return null;
			});
			return null;
		}));
	}
}
