package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Heartbeat {
	static final double CZ = 5.6;
	static final Obj BT = J.obj("slow", Arr.of(0.95, 1.7, 2.45), "fast", Arr.of(0.95, 1.35, 1.75, 2.1, 2.45));
	static final Arr RAD = Arr.of(2.4, 3.1, 3.9, 5.2);
	static final Arr SZH = Arr.of(0.5, 0.66, 0.84, 1.12);
	static final Obj VE = new Obj();

	private Heartbeat() {
	}

	static Arr veins(double k3yc) {
		return (((((Arr) (J.idx(VE, (Object) k3yc)))) != null) ? ((Arr) (J.idx(VE, (Object) k3yc))) : ((Arr) (J.set(VE, (Object) k3yc, ((Arr) (J.call((Fn) a752 -> {
			Arr out3yd = new Arr();
			double arms3ye = 6.0 + (k3yc * 2.0);
			{
				double i3yf = 0.0;
				for (; i3yf < arms3ye; i3yf++) {
					double a03yg = ((i3yf + (J.rnd(i3yf * 3.0) * 0.6)) / arms3ye) * Kit.TAU;
					Fn[] go3yh = {null};
					go3yh[0] = (Fn) a751 -> {
				double x3yi = J.dbl(a751, 0);
				double z3yj = J.dbl(a751, 1);
				double a3yk = J.dbl(a751, 2);
				double d3yl = J.dbl(a751, 3);
				double w3ym = J.dbl(a751, 4);
				double len3yn = J.dbl(a751, 5);
				double seed3yo = J.dbl(a751, 6);
				double st3yp = 0.36;
				{
					double j3yq = 0.0;
					for (; d3yl < len3yn; j3yq++) {
						a3yk += (J.rnd(seed3yo + j3yq) - 0.5) * 1.0;
						double nx3yr = x3yi + (Math.cos(a3yk) * st3yp);
						double nz3ys = z3yj + (Math.sin(a3yk) * st3yp);
						out3yd.push(Arr.of(x3yi, z3yj, nx3yr, nz3ys, d3yl, w3ym));
						x3yi = nx3yr;
						z3yj = nz3ys;
						d3yl += st3yp;
						w3ym = Math.max(0.07, w3ym * 0.93);
						if ((((k3yc > 0.0 && j3yq > 1.0) && J.rnd(seed3yo + j3yq + 40.0) > ((k3yc > 1.0 ? 0.66 : 0.8))) && w3ym > 0.1)) {
							J.call(go3yh[0], (Object) x3yi, (Object) z3yj, (Object) (a3yk + (J.rnd(seed3yo + j3yq + 60.0) > 0.5 ? 0.9 : -0.9)), (Object) d3yl, (Object) (w3ym * 0.7), (Object) (Math.min(len3yn, d3yl + 1.4)), (Object) (seed3yo + (j3yq * 13.0) + 100.0));
						}
					}
				}
				return null;
			};
					J.call(go3yh[0], (Object) (Math.cos(a03yg) * 0.3), (Object) (Math.sin(a03yg) * 0.3), (Object) a03yg, (Object) (0.3), (Object) (0.15 + (k3yc * 0.02)), (Object) (RAD.n(k3yc)), (Object) (i3yf * 77.0));
				}
			}
			return out3yd;
		})))))));
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "heartbeat", "school", "blood", "slot", "Z", "dur", (Object) (3.9), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "pace", "label", "Beats", "list", Arr.all(Arr.all("slow", "Three heavy ones"), Arr.all("fast", "Five quick ones"))), J.obj("id", "place", "label", "Heart", "list", Arr.all(Arr.all("mid", "Above the enemies"), Arr.all("you", "Above you"), Arr.all("split", "One in each enemy")))), "hits", (Fn) a755 -> {
			double k3yt = J.dbl(a755, 0);
			Arr F3yu = ((Arr) (J.arg(a755, 1)));
			Obj o3yv = ((Obj) (J.arg(a755, 2)));
			return F3yu.map((Fn) a754 -> {
				Arr f3yw = ((Arr) (J.arg(a754, 0)));
				return ((Arr) (J.idx(BT, ((String) (o3yv.get("pace")))))).map((Fn) a753 -> {
					double b3yx = J.dbl(a753, 0);
					return (Object) (b3yx + Math.min(0.3, J.hypot(f3yw.n(0.0) - (J.same(((String) (o3yv.get("place"))), "you") ? 0.0 : Kit.AIM.n(0.0)), f3yw.n(1.0) - (J.same(((String) (o3yv.get("place"))), "you") ? CZ - 1.0 : Kit.AIM.n(1.0))) * 0.045));
				});
			});
		}, "cast", (Fn) a773 -> {
			Cuboids g3yy = ((Cuboids) (J.arg(a773, 0)));
			double t3yz = J.dbl(a773, 1);
			Obj env3z0 = ((Obj) (J.arg(a773, 2)));
			double k3z1 = J.dbl(a773, 3);
			Obj o3z2 = ((Obj) (J.arg(a773, 4)));
			Arr F3z3 = ((Arr) (J.arg(a773, 5)));
			Arr R3z4 = Kit.pal("blood");
			double S3z5 = Math.sqrt(J.SZ);
			Arr Bs3z6 = ((Arr) (J.idx(BT, ((String) (o3z2.get("pace"))))));
			boolean you3z7 = J.same(((String) (o3z2.get("place"))), "you");
			double X3z8 = (you3z7 ? 0.0 : Kit.AIM.n(0.0));
			double Z3z9 = (you3z7 ? CZ - 1.0 : Kit.AIM.n(1.0));
			double H3za = (you3z7 ? 3.6 : 2.9) + (k3z1 * 0.2);
			double die3zb = J.in_(Kit.seg(t3yz, 2.8, 3.5));
			double gr3zc = J.back(Kit.seg(t3yz, 0.15, 0.7)) * (1.0 - die3zb);
			double[] beat3zd = {0.0};
			Arr q756 = Bs3z6;
			for (int i757 = 0; i757 < q756.size(); i757++) {
				double b3ze = q756.n(i757);
				double q3zf = t3yz - b3ze;
				if ((q3zf > -0.14 && q3zf < 0.45)) {
					beat3zd[0] = Math.max(beat3zd[0], (q3zf < 0.0 ? (-0.35) * Math.sin(Kit.seg(q3zf, -0.14, 0.0) * Kit.PI) : Math.exp((-q3zf) * 7.0)));
				}
			}
			double B3zg = Math.max(0.0, beat3zd[0]);
			Arr V3zh = veins(k3z1);
			double reach3zi = (J.out(Kit.seg(t3yz, 0.35, 1.0)) * RAD.n(k3z1)) * 1.05;
			double dry3zj = Kit.seg(t3yz, 2.7, 3.6);
			Arr q758 = V3zh;
			for (int i759 = 0; i759 < q758.size(); i759++) {
				Arr q760 = (Arr) (q758.at(i759));
				double x3zk = q760.n(0);
				double z3zl = q760.n(1);
				double a3zm = q760.n(2);
				double b3zn = q760.n(3);
				double d3zo = q760.n(4);
				double w3zp = q760.n(5);
				if ((d3zo > reach3zi || (dry3zj > 0.0 && d3zo > RAD.n(k3z1) * (1.0 - dry3zj)))) {
					continue;
				}
				double lit3zq = 0.0;
				Arr q761 = Bs3z6;
				for (int i762 = 0; i762 < q761.size(); i762++) {
					double q3zr = q761.n(i762);
					double e3zs = (t3yz - q3zr) * 9.0 - d3zo;
					if ((e3zs > 0.0 && e3zs < 1.5)) {
						lit3zq = Math.max(lit3zq, 1.0 - (e3zs / 1.5));
					}
				}
				double m3zt = (you3z7 ? 1.35 : 1.0);
				Kit.glowRod(g3yy, Arr.of(X3z8 + (x3zk * J.SZ), 0.045 + (lit3zq * 0.05), Z3z9 + ((z3zl * J.SZ) * m3zt)), Arr.of(X3z8 + (a3zm * J.SZ), 0.045 + (lit3zq * 0.05), Z3z9 + ((b3zn * J.SZ) * m3zt)), (w3zp * (1.0 + (lit3zq * 0.9))) * S3z5, R3z4, (lit3zq > 0.5 ? 0.0 : (lit3zq > 0.0 ? 0.25 : 0.5 + ((d3zo % 1.0) * 0.2))), Double.NaN);
			}
			Kit.pool(g3yy, X3z8, Z3z9, (((0.5 + (k3z1 * 0.14)) * S3z5) * Kit.seg(t3yz, 0.3, 0.7)) * (1.0 - die3zb), R3z4, t3yz, 1.0, 3.0);
			Fn one407 = (Fn) a765 -> {
				double x3zu = J.dbl(a765, 0);
				double y3zv = J.dbl(a765, 1);
				double z3zw = J.dbl(a765, 2);
				double r3zx = J.dbl(a765, 3);
				double id3zy = J.dbl(a765, 4);
				if (r3zx <= 0.05) {
					return null;
				}
				g3yy.push().t(x3zu, y3zv + (Math.sin(t3yz * 2.0 + id3zy) * 0.05), z3zw).ry(0.45 + (Math.sin(t3yz * 0.9 + id3zy) * 0.3)).sc(1.0 + ((beat3zd[0]) * 0.2), 1.0 + ((beat3zd[0]) * 0.16), 1.0 + ((beat3zd[0]) * 0.22));
				Kit.heart(g3yy, r3zx, R3z4, t3yz, B3zg, 1.0 - (die3zb * 0.5));
				if ((k3z1 == 3.0 && !(J.t(id3zy)))) {
					{
						double i3zz = 0.0;
						for (; i3zz < 4.0; i3zz++) {
							double y1400 = 0.7 - (i3zz * 0.42);
							double w401 = r3zx * (1.45 - (Math.abs(i3zz - 1.2) * 0.16));
							Arr q763 = Arr.of(-1.0, 1.0);
							for (int i764 = 0; i764 < q763.size(); i764++) {
								double s402 = q763.n(i764);
								Object A403 = null;
								{
									double j404 = 0.0;
									for (; j404 <= 7.0; j404++) {
										double a405 = (-Kit.PI) / 2.0 + (s402 * (0.25 + ((j404 / 7.0) * 2.4)));
										Arr e406 = Arr.of((Math.cos(a405) * w401) * 1.0, y1400 * r3zx - ((j404 * 0.035) * r3zx), (Math.sin(a405) * w401) * (-0.9));
										if (J.t(A403)) {
											Kit.glowRod(g3yy, ((Arr) (A403)), e406, 0.07, R3z4, 0.1 + (j404 * 0.05), Kit.xc(0.75));
										}
										A403 = e406;
									}
								}
							}
						}
					}
				}
				g3yy.d--;
				return null;
			};
			boolean split408 = J.same(((String) (o3z2.get("place"))), "split");
			if (split408) {
				F3z3.forEach((Fn) a766 -> {
				Arr f409 = ((Arr) (J.arg(a766, 0)));
				double i40a = J.dbl(a766, 1);
				return J.call(one407, (Object) (f409.n(0.0)), (Object) (2.75), (Object) (f409.n(1.0)), (Object) (((SZH.n(k3z1) * 0.52) * S3z5) * gr3zc), (Object) (i40a + 1.0));
			});
			} else {
				J.call(one407, (Object) X3z8, (Object) H3za, (Object) Z3z9, (Object) ((SZH.n(k3z1) * S3z5) * gr3zc), (Object) (0.0));
				{
					double i40b = 0.0;
					for (; i40b < 4.0 + k3z1; i40b++) {
						double a40c = (i40b / (4.0 + k3z1)) * Kit.TAU + 0.4;
						Arr A40d = Arr.of(X3z8, H3za - ((SZH.n(k3z1) * 0.8) * S3z5), Z3z9);
						if (gr3zc > 0.1) {
							{
								double j40e = 1.0;
								for (; j40e <= 7.0; j40e++) {
									double u40f = j40e / 7.0;
									if (u40f > Kit.seg(t3yz, 0.3, 0.7)) {
										break;
									}
									double r40g = (0.12 + ((u40f * u40f) * (0.6 + (k3z1 * 0.12)))) * S3z5;
									Arr e40h = Arr.of(X3z8 + (Math.cos(a40c + (u40f * 1.4)) * r40g), Kit.lerp(H3za - ((SZH.n(k3z1) * 0.8) * S3z5), 0.06, u40f), Z3z9 + (Math.sin(a40c + (u40f * 1.4)) * r40g));
									double lit40i = 0.0;
									Arr q767 = Bs3z6;
									for (int i768 = 0; i768 < q767.size(); i768++) {
										double q40j = q767.n(i768);
										double v40k = (t3yz - q40j) * 6.0 - u40f;
										if ((v40k > 0.0 && v40k < 0.5)) {
											lit40i = 1.0;
										}
									}
									Kit.glowRod(g3yy, A40d, e40h, 0.1 * (1.0 + (lit40i * 0.5)), R3z4, (J.t(lit40i) ? 0.1 : 0.45), 1.0 - die3zb);
									A40d = e40h;
								}
							}
						}
					}
				}
			}
			if (gr3zc > 0.2) {
			}
			Bs3z6.forEach((Fn) a771 -> {
				double b40l = J.dbl(a771, 0);
				double n40m = J.dbl(a771, 1);
				double q40n = t3yz - b40l;
				if ((q40n < 0.0 || q40n > 0.7)) {
					return null;
				}
				double u40o = q40n / 0.7;
				g3yy.push().t(X3z8, 0.06, Z3z9);
				Arr q769 = Arr.of(0.0, 0.16).slice(0.0, 1.0 + ((k3z1 > 1.0) ? 1.0 : 0.0));
				for (int i770 = 0; i770 < q769.size(); i770++) {
					double w40p = q769.n(i770);
					if (u40o > w40p) {
						Kit.hoop(g3yy, ((J.out(u40o - w40p) * RAD.n(k3z1)) * S3z5) * 1.05, 0.13, R3z4, 0.1 + (u40o * 0.7), 1.0 - u40o, J.obj("step", (Object) (0.3)));
					}
				}
				g3yy.d--;
				if ((!(split408) && k3z1 > 0.0)) {
					g3yy.push().t(X3z8, H3za, Z3z9).rx(0.25);
					Kit.hoop(g3yy, (SZH.n(k3z1) * S3z5) * (1.2 + (J.out(u40o) * 1.3)), 0.08, R3z4, 0.15 + (u40o * 0.6), 0.9 * (1.0 - u40o), (Obj) null);
					g3yy.d--;
				}
				if (!(split408)) {
					Kit.burst(g3yy, X3z8, H3za, Z3z9, q40n, 0.4, 5.0 + (k3z1 * 3.0), SZH.n(k3z1) * 2.2, 0.14, R3z4, n40m * 13.0, -0.2);
				}
				if ((k3z1 > 1.0 && q40n < 0.4)) {
					double wv40q = q40n * 12.0;
					{
						double x40r = -6.0;
						for (; x40r < 6.0; x40r++) {
							{
								double z40s = -6.0;
								for (; z40s < 6.0; z40s++) {
									double d40t = J.hypot(x40r + 0.5, z40s + 0.5);
									double h40u = Math.max(0.0, 0.2 - (Math.abs(d40t - wv40q) * 0.22)) * (1.0 - (q40n * 2.0));
									if (((h40u > 0.04 && d40t < RAD.n(k3z1) + 0.5) && !(you3z7))) {
										Kit.popTile(g3yy, X3z8 + x40r, Z3z9 + z40s, h40u, Double.NaN, Double.NaN);
									}
								}
							}
						}
					}
				}
				return null;
			});
			if ((k3z1 == 3.0 && !(split408))) {
				F3z3.forEach((Fn) a772 -> {
				Arr f40v = ((Arr) (J.arg(a772, 0)));
				double i40w = J.dbl(a772, 1);
				double u40x = (Kit.seg(t3yz, 1.0 + (i40w * 0.08), 1.6 + (i40w * 0.08)) * (1.0 - die3zb)) * Math.min(1.0, J.EXTRA);
				{
					double j40y = 0.0;
					for (; j40y < 14.0 * u40x; j40y++) {
						double a40z = j40y * 0.75 + i40w;
						double y410 = j40y * 0.13;
						Kit.cell(g3yy, f40v.n(0.0) + (Math.cos(a40z) * 0.42), y410 + 0.1, f40v.n(1.0) + (Math.sin(a40z) * 0.42), 0.13, 0.16, 0.13, Kit.hue(R3z4, (B3zg > 0.5 ? 0.1 : 0.45)), Double.NaN, Double.NaN);
					}
				}
				return null;
			});
			}
			{
				double i411 = 0.0;
				for (; i411 < Kit.nn(6.0 + (k3z1 * 6.0)); i411++) {
					double v412 = (t3yz * 0.9 + J.rnd(i411)) % 1.0;
					if ((t3yz < 0.7 || die3zb > 0.5)) {
						break;
					}
					double a413 = i411 * 2.4;
					Kit.mote(g3yy, X3z8 + ((Math.cos(a413) * SZH.n(k3z1)) * 0.6), Kit.lerp(H3za - SZH.n(k3z1), 0.05, v412 * v412), Z3z9 + ((Math.sin(a413) * SZH.n(k3z1)) * 0.4), 0.1, Kit.hue(R3z4, 0.2 + (v412 * 0.4)), Double.NaN, (Mat) null);
				}
			}
			double up414 = J.back(Kit.seg(t3yz, 0.05, 0.35));
			double rc415 = J.io(Kit.seg(t3yz, 2.8, 3.3));
			return null;
		}));
	}
}
