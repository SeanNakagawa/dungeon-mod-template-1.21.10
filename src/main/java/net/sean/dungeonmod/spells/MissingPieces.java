package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class MissingPieces {
	static final double CZ = 5.6;
	static final double T0 = 0.45;
	static final double TS = 2.05;
	static final Arr N = Arr.of(4.0, 7.0, 11.0, 18.0);
	static final Arr RD = Arr.of(1.6, 2.1, 2.7, 3.6);

	private MissingPieces() {
	}

	static Arr spots(double k3p2, Arr F3p3) {
		Arr o3p6 = F3p3.map((Fn) a697 -> {
			Arr f3p4 = ((Arr) (J.arg(a697, 0)));
			double i3p5 = J.dbl(a697, 1);
			return Arr.of(f3p4.n(0.0) + Kit.rr(i3p5, -0.2, 0.2), Kit.rr(i3p5 + 3.0, 0.7, 1.5), f3p4.n(1.0) + Kit.rr(i3p5 + 6.0, -0.2, 0.2), 1.0);
		});
		{
			double i3p7 = o3p6.size();
			for (; i3p7 < N.n(k3p2); i3p7++) {
				double a3p8 = i3p7 * 2.4;
				double d3p9 = RD.n(k3p2) * Math.sqrt(J.rnd(i3p7 * 3.0 + 1.0)) + 0.5;
				o3p6.push(Arr.of(Kit.AIM.n(0.0) + (Math.cos(a3p8) * d3p9), Kit.rr(i3p7 + 9.0, 0.3, 2.6), Kit.AIM.n(1.0) + (Math.sin(a3p8) * d3p9), 0.0));
			}
		}
		return o3p6.slice(0.0, Math.max(N.n(k3p2), F3p3.size()));
	}

	static double big(double i3pa) {
		return Arr.of(0.75, 0.95, 0.62, 1.1, 0.85).n(i3pa % 5.0);
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "missing-pieces", "school", "void", "slot", "Z", "dur", (Object) (3.7), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "shape", "label", "Gaps", "list", Arr.all(Arr.all("cube", "Cubes"), Arr.all("slice", "Slices"), Arr.all("stairs", "Stacks"))), J.obj("id", "back", "label", "Snap back", "list", Arr.all(Arr.all("slam", "All at once"), Arr.all("turns", "One by one"), Arr.all("swap", "Enemies swapped round")))), "cast", (Fn) a720 -> {
			Cuboids g3pb = ((Cuboids) (J.arg(a720, 0)));
			double t3pc = J.dbl(a720, 1);
			Obj env3pd = ((Obj) (J.arg(a720, 2)));
			double k3pe = J.dbl(a720, 3);
			Obj o3pf = ((Obj) (J.arg(a720, 4)));
			Arr F3pg = ((Arr) (J.arg(a720, 5)));
			Arr R3ph = Kit.pal("void");
			double S3pi = Math.sqrt(J.SZ);
			Arr P3pj = spots(k3pe, F3pg);
			double M3pk = P3pj.size();
			double dt3pl = t3pc - TS;
			if ((t3pc > T0 && dt3pl < 0.0)) {
			}
			P3pj.forEach((Fn) a715 -> {
				Arr q698 = (Arr) (J.arg(a715, 0));
				double x3pm = q698.n(0);
				double y3pn = q698.n(1);
				double z3po = q698.n(2);
				double on3pp = q698.n(3);
				double i3pq = J.dbl(a715, 1);
				double s03pr = T0 + ((i3pq * 0.06) * (12.0 / (M3pk + 4.0)));
				double e03ps = (J.same(((String) (o3pf.get("back"))), "turns") ? TS - 0.5 + ((i3pq % 5.0) * 0.16) : TS - (J.t(on3pp) ? 0.0 : 0.02 * (i3pq % 4.0)));
				double q3pt = t3pc - s03pr;
				double e3pu = t3pc - e03ps;
				double s3pv = (big(i3pq) * (0.92 + (k3pe * 0.07))) * S3pi;
				if ((q3pt > -0.2 && q3pt < 0.0)) {
					double u3pw = 1.0 + (q3pt / 0.2);
					double a3px = (s3pv * (1.6 - (u3pw * 0.6))) / 2.0;
					Arr q699 = Arr.of(-1.0, 1.0);
					for (int i700 = 0; i700 < q699.size(); i700++) {
						double p3py = q699.n(i700);
						Arr q701 = Arr.of(-1.0, 1.0);
						for (int i702 = 0; i702 < q701.size(); i702++) {
							double w3pz = q701.n(i702);
							Arr q703 = Arr.of(-1.0, 1.0);
							for (int i704 = 0; i704 < q703.size(); i704++) {
								double v3q0 = q703.n(i704);
								Kit.mote(g3pb, x3pm + (p3py * a3px), Math.max(0.05, y3pn + (v3q0 * a3px)), z3po + (w3pz * a3px), 0.1, ((Arr) (R3ph.at(1.0))), Double.NaN, (Mat) null);
							}
						}
					}
				}
				if ((q3pt >= 0.0 && e3pu < 0.0)) {
					double gl3q1 = (q3pt < 0.12 ? J.back(q3pt / 0.12) : 1.0 + (0.05 * Math.sin(t3pc * 5.0 + i3pq)));
					double jit3q2 = (J.rnd(Math.floor(t3pc * 9.0) + (i3pq * 5.0)) > 0.9 ? 0.12 : 0.0);
					double pre3q3 = Kit.seg(t3pc, e03ps - 0.15, e03ps);
					g3pb.push().t(x3pm + jit3q2, Math.max(s3pv * 0.5, y3pn), z3po).ry((k3pe > 1.0 ? 0.0 : 0.0));
					Fn one3q9 = (Fn) a705 -> {
					double dx3q4 = J.dbl(a705, 0);
					double dy3q5 = J.dbl(a705, 1);
					double dz3q6 = J.dbl(a705, 2);
					double v3q7 = J.dbl(a705, 3);
					g3pb.push().t(dx3q4, dy3q5, dz3q6);
					Kit.hole(g3pb, (v3q7 * gl3q1) * (1.0 + (pre3q3 * 0.15)), R3ph, 1.0, 0.05 + (k3pe * 0.006));
					if (k3pe > 1.0) {
						{
							double j3q8 = 0.0;
							for (; j3q8 < 4.0; j3q8++) {
								Kit.mote(g3pb, ((J.rnd(i3pq + j3q8) - 0.5) * v3q7) * 0.9, ((J.rnd(i3pq + j3q8 + 3.0) - 0.5) * v3q7) * 0.9, v3q7 * 0.52, 0.055, (J.t(j3q8 % 2.0) ? Arr.of(1.0, 0.4, 0.6) : ((Arr) (R3ph.at(1.0)))), Kit.xc(1.0), (Mat) null);
							}
						}
					}
					g3pb.d--;
					return null;
				};
					if (J.same(((String) (o3pf.get("shape"))), "cube")) {
						J.call(one3q9, (Object) (0.0), (Object) (0.0), (Object) (0.0), (Object) s3pv);
					}
					if (J.same(((String) (o3pf.get("shape"))), "slice")) {
						{
							double j3qa = -1.0;
							for (; j3qa <= 1.0; j3qa++) {
								g3pb.push().t((j3qa * 0.1) * s3pv, (j3qa * 0.36) * s3pv, 0.0);
								Kit.cell(g3pb, 0.0, 0.0, 0.0, s3pv * 1.35, s3pv * 0.16, s3pv * 1.1, Kit.INK, 1.0, 1.0);
								Arr q706 = Arr.of(-1.0, 1.0);
								for (int i707 = 0; i707 < q706.size(); i707++) {
									double w3qb = q706.n(i707);
									Kit.cell(g3pb, 0.0, (w3qb * 0.08) * s3pv, s3pv * 0.55, s3pv * 1.35, 0.05, 0.05, ((Arr) (R3ph.at(1.0))), 1.0, 1.0);
									Kit.cell(g3pb, (w3qb * s3pv) * 0.675, 0.0, s3pv * 0.55, 0.05, s3pv * 0.16, 0.05, Kit.hue(R3ph, 0.1), 1.0, 1.0);
								}
								g3pb.d--;
							}
						}
					}
					if (J.same(((String) (o3pf.get("shape"))), "stairs")) {
						{
							double j3qc = 0.0;
							for (; j3qc < 3.0; j3qc++) {
								J.call(one3q9, (Object) (((j3qc - 1.0) * s3pv) * 0.42), (Object) (((j3qc - 1.0) * s3pv) * 0.42), (Object) (0.0), (Object) (s3pv * 0.46));
							}
						}
					}
					g3pb.d--;
					{
						double j3qd = 0.0;
						for (; j3qd < 3.0 + k3pe; j3qd++) {
							double v3qe = (t3pc * 1.3 + J.rnd(i3pq * 5.0 + j3qd)) % 1.0;
							double a3qf = J.rnd(i3pq + (j3qd * 3.0)) * Kit.TAU;
							double d3qg = ((1.0 - v3qe) * s3pv) * 1.3;
							Kit.mote(g3pb, x3pm + (Math.cos(a3qf) * d3qg), y3pn + ((J.rnd(j3qd + i3pq) - 0.5) * d3qg), z3po + (Math.sin(a3qf) * d3qg), 0.08, Kit.hue(R3ph, 0.75 - (v3qe * 0.6)), Double.NaN, (Mat) null);
						}
					}
				}
				if ((((k3pe == 3.0 && i3pq % 2.0 == 0.0) && q3pt > 0.1) && e3pu < 0.1)) {
					double u3qh = J.io(Kit.seg(t3pc, s03pr + 0.1, s03pr + 0.7));
					double d3qi = J.in2(Kit.seg(t3pc, e03ps - 0.16, e03ps));
					double w3qj = s3pv * 0.55;
					double h3qk = (3.3 + (J.rnd(i3pq) * 1.1)) * S3pi;
					g3pb.push().t(x3pm + (((Math.sin(i3pq) * 0.6) * u3qh) * (1.0 - d3qi)), Kit.lerp(Kit.lerp(y3pn, h3qk, u3qh), y3pn, d3qi), z3po).ry(t3pc * 0.6 + i3pq).rx(Math.sin(t3pc + i3pq) * 0.4);
					g3pb.box(Mat.of("stone"), w3qj, w3qj, w3qj, J.look(Arr.of(0.8, 1.1, 1.05), Kit.xc(1.0), 0.0));
					Arr q708 = Arr.of(-1.0, 1.0);
					for (int i709 = 0; i709 < q708.size(); i709++) {
						double p3ql = q708.n(i709);
						Arr q710 = Arr.of(-1.0, 1.0);
						for (int i711 = 0; i711 < q710.size(); i711++) {
							double r3qm = q710.n(i711);
							Kit.cell(g3pb, (p3ql * w3qj) / 2.0, 0.0, (r3qm * w3qj) / 2.0, 0.05, w3qj, 0.05, ((Arr) (R3ph.at(1.0))), Kit.xc(1.0), 1.0);
						}
					}
					g3pb.d--;
				}
				if (e3pu > 0.0) {
					Kit.burst(g3pb, x3pm, y3pn, z3po, e3pu, 0.32, 5.0 + (k3pe * 2.0), s3pv * 0.9, 0.14, R3ph, i3pq * 7.0, Double.NaN);
					if (e3pu < 0.09) {
						g3pb.push().t(x3pm, y3pn, z3po);
						Arr q712 = Arr.all(Arr.of(1.0, 0.0, 0.0), Arr.of(0.0, 1.0, 0.0), Arr.of(0.0, 0.0, 1.0));
						for (int i713 = 0; i713 < q712.size(); i713++) {
							Arr q714 = (Arr) (q712.at(i713));
							double a3qn = q714.n(0);
							double b3qo = q714.n(1);
							double d3qp = q714.n(2);
							Kit.cell(g3pb, 0.0, 0.0, 0.0, (J.t(a3qn) ? s3pv * 2.4 : 0.07), (J.t(b3qo) ? s3pv * 2.4 : 0.07), (J.t(d3qp) ? s3pv * 2.4 : 0.07), ((Arr) (R3ph.at(0.0))), 1.0, 1.0);
						}
						g3pb.d--;
					}
				}
				return null;
			});
			if (k3pe > 1.0) {
				double m3qq = 3.0 + ((k3pe > 2.0) ? 1.0 : 0.0);
				{
					double x3qr = -m3qq;
					for (; x3qr < m3qq; x3qr++) {
						{
							double z3qs = -m3qq;
							for (; z3qs < m3qq; z3qs++) {
								double id3qt = x3qr * 13.0 + (z3qs * 29.0);
								double d3qu = J.hypot(x3qr + 0.5, z3qs + 0.5);
								if ((d3qu > RD.n(k3pe) || J.rnd(id3qt + 2.0) > ((k3pe > 2.0 ? 0.42 : 0.28)))) {
									continue;
								}
								double s03qv = T0 + 0.15 + (d3qu * 0.12);
								double e03qw = TS - 0.1 + (J.rnd(id3qt) * 0.1);
								if (t3pc < s03qv) {
									continue;
								}
								double wx3qx = Kit.AIM.n(0.0) + x3qr;
								double wz3qy = Kit.AIM.n(1.0) + z3qs;
								if (t3pc < e03qw) {
									Kit.cell(g3pb, wx3qx + 0.5, 0.012, wz3qy + 0.5, 0.98, 0.02, 0.98, Kit.INK, 1.0, 1.0);
									Arr q716 = Arr.of(-1.0, 1.0);
									for (int i717 = 0; i717 < q716.size(); i717++) {
										double s3qz = q716.n(i717);
										Kit.cell(g3pb, wx3qx + 0.5, 0.03, wz3qy + 0.5 + (s3qz * 0.47), 1.0, 0.03, 0.05, ((Arr) (R3ph.at(1.0))), Kit.xc(0.9), 1.0);
										Kit.cell(g3pb, wx3qx + 0.5 + (s3qz * 0.47), 0.03, wz3qy + 0.5, 0.05, 0.03, 1.0, Kit.hue(R3ph, 0.3), Kit.xc(0.9), 1.0);
									}
								} else {
									double u3r0 = Kit.seg(t3pc, e03qw, e03qw + 0.25);
									if (u3r0 < 1.0) {
										Kit.popTile(g3pb, wx3qx, wz3qy, 0.001 + ((1.0 - J.back(u3r0, 3.0)) * 0.35), Double.NaN, Double.NaN);
									}
								}
							}
						}
					}
				}
			}
			if ((dt3pl > 0.0 && dt3pl < 0.5)) {
				Arr q718 = Arr.of(0.0, 0.1).slice(0.0, 1.0 + ((k3pe > 1.0) ? 1.0 : 0.0));
				for (int i719 = 0; i719 < q718.size(); i719++) {
					double w3r1 = q718.n(i719);
					if (dt3pl > w3r1) {
						Kit.ring(g3pb, Kit.AIM.n(0.0), Kit.AIM.n(1.0), (J.out((dt3pl - w3r1) / 0.5) * (RD.n(k3pe) + 1.0)) * S3pi, 28.0 + (k3pe * 6.0), 0.13, R3ph, dt3pl, 1.0 - (dt3pl / 0.5), Double.NaN, Double.NaN, Double.NaN);
					}
				}
			}
			if ((dt3pl > 0.0 && dt3pl < 0.15)) {
			}
			double pt3r2 = J.back(Kit.seg(t3pc, 0.05, 0.3));
			double grab3r3 = J.in2(Kit.seg(t3pc, T0 - 0.1, T0 + 0.05));
			double pull3r4 = Kit.sm(t3pc, T0, T0 + 0.4, TS - 0.1, TS);
			double sl3r5 = J.in2(Kit.seg(t3pc, TS - 0.1, TS));
			double rc3r6 = J.io(Kit.seg(t3pc, 2.8, 3.2));
			return null;
		}));
	}
}
