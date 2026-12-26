package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class PocketGalaxy {
	static final double CZ = 7.6;
	static final double TF = 4.4;
	static final Arr RAD = Arr.of(2.1, 2.9, 3.9, 5.6);
	static final Arr HY = Arr.of(2.6, 2.9, 3.2, 3.7);
	static final Arr NP = Arr.of(1.0, 2.0, 4.0, 6.0);
	static final Obj ARM = J.obj("two", (Object) (2.0), "four", (Object) (4.0), "ring", (Object) (0.0));

	private PocketGalaxy() {
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "pocket-galaxy", "school", "cosmic", "ult", (Object) true, "slot", "Q, ultimate", "dur", (Object) (7.2), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "arms", "label", "Galaxy", "list", Arr.all(Arr.all("two", "Two arms"), Arr.all("four", "Four arms"), Arr.all("ring", "Rings of stars"))), J.obj("id", "end", "label", "Finish", "list", Arr.all(Arr.all("fall", "The stars fall"), Arr.all("nova", "Closes, then flares"), Arr.all("bang", "Flies apart")))), "cast", (Fn) a682 -> {
			Cuboids g3ju = ((Cuboids) (J.arg(a682, 0)));
			double t3jv = J.dbl(a682, 1);
			Obj env3jw = ((Obj) (J.arg(a682, 2)));
			double k3jx = J.dbl(a682, 3);
			Obj o3jy = ((Obj) (J.arg(a682, 4)));
			Arr F3jz = ((Arr) (J.arg(a682, 5)));
			Arr R3k0 = Kit.pal("cosmic");
			Arr W3k1 = Kit.pal("water");
			Arr Y3k2 = Kit.pal("gold");
			double S3k3 = Math.sqrt(J.SZ);
			double X3k4 = Kit.AIM.n(0.0);
			double Z3k5 = Kit.AIM.n(1.0);
			double H3k6 = HY.n(k3jx) * S3k3;
			double rad3k7 = RAD.n(k3jx) * S3k3;
			double dt3k8 = t3jv - TF;
			double open3k9 = J.out(Kit.seg(t3jv, 0.75, 2.0));
			double shut3ka = (J.same(((String) (o3jy.get("end"))), "nova") ? J.in2(Kit.seg(t3jv, TF - 0.4, TF)) : 0.0);
			double fly3kb = ((J.same(((String) (o3jy.get("end"))), "bang") && dt3k8 > 0.0) ? J.out(Kit.seg(dt3k8, 0.0, 1.1)) : 0.0);
			double c3kc = (J.same(((String) (o3jy.get("end"))), "nova") ? (dt3k8 > 0.0 ? 0.0 : 1.0) : 1.0 - Kit.seg(dt3k8, (J.same(((String) (o3jy.get("end"))), "fall") ? 0.5 : 0.2), (J.same(((String) (o3jy.get("end"))), "fall") ? 1.5 : 1.1)));
			double spin3kd = t3jv * 0.85 + (J.in2(Kit.seg(t3jv, 3.2, TF)) * 1.6);
			double sz3ke = (open3k9 * (1.0 - (shut3ka * 0.96))) * (1.0 + (fly3kb * 1.7));
			double night3kf = Kit.sm(t3jv, 0.5, 1.7, 5.0, 6.4);
			if ((t3jv > 0.7 && c3kc > 0.0)) {
			}
			if (k3jx > 1.0) {
				Kit.starDome(g3ju, Kit.xn((k3jx > 2.0 ? 190.0 : 90.0)), t3jv, Kit.xc(night3kf), R3k0, 7.0);
			}
			double u03kg = Kit.seg(t3jv, 0.3, 0.8);
			if ((t3jv > 0.1 && t3jv < 0.95)) {
				Arr A3kh = Kit.tipOf(CZ);
				Arr p3ki = Arr.of(Kit.lerp(A3kh.n(0.0), X3k4, J.io(u03kg)), Kit.lerp(A3kh.n(1.0), H3k6, J.io(u03kg)) + (Math.sin(u03kg * Kit.PI) * 1.2), Kit.lerp(A3kh.n(2.0), Z3k5, J.io(u03kg)));
				Kit.glint(g3ju, p3ki.n(0.0), p3ki.n(1.0), p3ki.n(2.0), ((0.5 + (0.15 * Math.sin(t3jv * 40.0))) * S3k3) * Kit.seg(t3jv, 0.1, 0.25), ((Arr) (R3k0.at(1.0))), 1.0, t3jv * 4.0);
				{
					double i3kj = 0.0;
					for (; i3kj < 9.0; i3kj++) {
						Kit.mote(g3ju, p3ki.n(0.0) + Kit.rr(i3kj + Math.floor(t3jv * 20.0), -0.4, 0.4), p3ki.n(1.0) + Kit.rr(i3kj * 3.0 + Math.floor(t3jv * 20.0), -0.4, 0.4), p3ki.n(2.0), 0.1, Kit.hue(R3k0, i3kj / 9.0), Double.NaN, (Mat) null);
					}
				}
			}
			if ((sz3ke > 0.02 && c3kc > 0.05)) {
				g3ju.push().t(X3k4, H3k6, Z3k5).rx(0.2 + (0.05 * Math.sin(t3jv * 0.6))).rz(-0.16);
				double A3kk = J.num(J.idx(ARM, ((String) (o3jy.get("arms")))));
				double N3kl = Kit.nn(Arr.of(190.0, 330.0, 560.0, 960.0).n(k3jx));
				boolean belt3km = (J.same(((String) (o3jy.get("end"))), "fall") && dt3k8 > 0.0);
				{
					double i3kn = 0.0;
					for (; i3kn < N3kl; i3kn++) {
						double v3ko = Math.pow(J.rnd(i3kn * 1.7 + 0.3), 0.8);
						double w3kp = J.rnd(i3kn * 2.3 + 5.0) - 0.5;
						double w23kq = J.rnd(i3kn * 3.1 + 9.0) - 0.5;
						if ((belt3km && J.rnd(i3kn * 4.1) < Kit.seg(dt3k8, 0.0, 1.0) * 1.1)) {
							continue;
						}
						Object a3kr = null;
						double r3ks = v3ko * rad3k7;
						if (J.t(A3kk)) {
							a3kr = (Object) (((i3kn % A3kk) / A3kk) * Kit.TAU + (v3ko * 4.4) + ((((w3kp * w3kp) * Math.signum(w3kp)) * 3.2) * (1.15 - (v3ko * 0.5))));
						} else {
							r3ks = ((Math.floor(v3ko * 5.0) + 0.5 + (w3kp * 0.5)) / 5.0) * rad3k7;
							a3kr = (Object) (i3kn * 2.4);
						}
						a3kr = (Object) (-J.num(a3kr) - (spin3kd * (J.t(A3kk) ? 1.0 : 1.5 - v3ko)));
						double y3kt = (w23kq * (0.16 + (0.5 * Math.pow(1.0 - v3ko, 3.0)))) * S3k3;
						double s3ku = (0.075 + (Math.pow(J.rnd(i3kn * 5.1), 3.0) * 0.16)) * (k3jx > 1.0 ? 1.0 : 1.1);
						double tw3kv = (i3kn % 5.0 == 0.0 ? 0.7 + (0.3 * Math.sin(t3jv * 9.0 + i3kn)) : 1.0);
						Kit.mote(g3ju, (Math.cos(J.num(a3kr)) * r3ks) * sz3ke, y3kt * (1.0 + (fly3kb * 3.0)) + ((fly3kb * w23kq) * 5.0), (Math.sin(J.num(a3kr)) * r3ks) * sz3ke, (s3ku * tw3kv) * (1.0 + shut3ka), (i3kn % 23.0 == 0.0 ? ((Arr) (W3k1.at(1.0))) : (i3kn % 17.0 == 0.0 ? ((Arr) (Y3k2.at(1.0))) : Kit.hue(R3k0, v3ko * 0.72 + (w3kp * 0.2)))), c3kc * (v3ko > 0.85 ? 0.7 : 1.0), (Mat) null);
					}
				}
				if (k3jx > 0.0) {
					double M3kw = Kit.nn(Arr.of(0.0, 26.0, 60.0, 120.0).n(k3jx));
					{
						double i3kx = 0.0;
						for (; i3kx < M3kw; i3kx++) {
							double v3ky = 0.15 + (0.85 * J.rnd(i3kx + 3.0));
							double a3kz = -(((i3kx % (J.t(A3kk) ? A3kk : 3.0)) / (J.t(A3kk) ? A3kk : 3.0)) * Kit.TAU + (v3ky * 4.4) + ((J.rnd(i3kx) - 0.5) * 0.5)) - spin3kd;
							double s3l0 = (Kit.rr(i3kx, 0.3, 0.62) * S3k3) * (1.1 - (v3ky * 0.3));
							g3ju.push().t(((Math.cos(a3kz) * v3ky) * rad3k7) * sz3ke, (J.rnd(i3kx + 8.0) - 0.5) * 0.12, ((Math.sin(a3kz) * v3ky) * rad3k7) * sz3ke).ry(-a3kz + i3kx).box(Mat.of("mote"), Kit.snap(s3l0 * 1.5, Double.NaN), Kit.snap(s3l0 * 0.28, Double.NaN), Kit.snap(s3l0, Double.NaN), J.look(Kit.hue((i3kx % 5.0 == 0.0 ? W3k1 : R3k0), 0.4 + (v3ky * 0.45)), Kit.snap((k3jx > 1.0 ? 0.32 : 0.24) * c3kc, 8.0), 1.0));
							g3ju.d--;
						}
					}
				}
				Kit.orb(g3ju, ((((0.3 + (k3jx * 0.1)) * S3k3) * open3k9) * (1.0 - (shut3ka * 0.3))) * (1.0 + (0.06 * Math.sin(t3jv * 11.0))), 3.0 + ((k3jx > 1.0) ? 1.0 : 0.0), (Fn) a674 -> {
				double x3l1 = J.dbl(a674, 0);
				double y3l2 = J.dbl(a674, 1);
				double z3l3 = J.dbl(a674, 2);
				double a3l4 = J.dbl(a674, 3);
				double b3l5 = J.dbl(a674, 4);
				double d3l6 = J.dbl(a674, 5);
				return J.obj("k", Kit.hue((J.rnd(a3l4 + (b3l5 * 3.0) + (d3l6 * 5.0) + Math.floor(t3jv * 6.0)) > 0.8 ? Y3k2 : R3k0), Math.abs(y3l2) * 0.22), "c", (Object) (Kit.snap(c3kc, 8.0)), "g", (Object) (1.0));
			});
				if (k3jx > 0.0) {
					{
						double i3l7 = 0.0;
						for (; i3l7 < 4.0; i3l7++) {
							g3ju.push().ry((i3l7 * Kit.PI) / 4.0 + (t3jv * 0.3));
							Kit.cell(g3ju, 0.0, 0.0, 0.0, ((1.7 + (k3jx * 0.6)) * S3k3) * open3k9, 0.07, 0.07, ((Arr) (R3k0.at(1.0))), 0.7 * c3kc, Double.NaN);
							g3ju.d--;
						}
					}
				}
				if (k3jx > 1.0) {
					Arr q675 = Arr.of(-1.0, 1.0);
					for (int i676 = 0; i676 < q675.size(); i676++) {
						double s3l8 = q675.n(i676);
						{
							double j3l9 = 0.0;
							for (; j3l9 < 7.0; j3l9++) {
								Kit.cell(g3ju, 0.0, ((s3l8 * (0.5 + (j3l9 * 0.42))) * S3k3) * open3k9, 0.0, (0.26 - (j3l9 * 0.03)) * S3k3, 0.42 * S3k3, (0.26 - (j3l9 * 0.03)) * S3k3, Kit.hue(R3k0, 0.1 + (j3l9 * 0.1)), Kit.xc(c3kc * (0.75 - (j3l9 * 0.09))), Double.NaN);
							}
						}
					}
				}
				if (k3jx > 1.0) {
					{
						double i3la = 0.0;
						for (; i3la < (Kit.xn((k3jx > 2.0 ? 46.0 : 26.0))); i3la++) {
							double a3lb = i3la * 2.4 + (t3jv * 1.1);
							double r3lc = (rad3k7 * (0.78 + (J.rnd(i3la) * 0.09))) * sz3ke;
							double s3ld = Kit.rr(i3la + 2.0, 0.1, 0.26) * S3k3;
							g3ju.push().t(Math.cos(a3lb) * r3lc, (J.rnd(i3la + 5.0) - 0.5) * 0.3, Math.sin(a3lb) * r3lc).ry(t3jv + i3la).rx(t3jv * 1.3 + i3la);
							g3ju.box(Mat.of("mote"), s3ld, s3ld * 0.8, s3ld * 0.9, J.look((J.t(i3la % 4.0) ? Arr.of(0.36, 0.3, 0.42) : Kit.hue(R3k0, 0.3)), Kit.snap(c3kc, 8.0), 0.6));
							g3ju.d--;
						}
					}
				}
				{
					double j3le = 0.0;
					for (; j3le < NP.n(k3jx); j3le++) {
						double q3lf = J.back(Kit.seg(t3jv, 1.7 + (j3le * 0.13), 2.2 + (j3le * 0.13)));
						double r3lg = (rad3k7 * (Arr.of(0.55, 0.86, 0.4, 1.02, 0.7, 1.16).n(j3le))) * sz3ke;
						double a3lh = j3le * 2.2 + (t3jv * (2.3 - (j3le * 0.23)));
						double pr3li = (((Arr.of(0.3, 0.24, 0.2, 0.34, 0.22, 0.4).n(j3le)) * (1.0 + (k3jx * 0.16))) * S3k3) * q3lf;
						if (q3lf <= 0.0) {
							continue;
						}
						g3ju.push().rx(Arr.of(0.1, -0.15, 0.22, 0.05, -0.1, 0.12).n(j3le)).rz(Arr.of(0.12, 0.1, -0.2, -0.08, 0.2, -0.06).n(j3le));
						Kit.hoop(g3ju, r3lg, 0.05, R3k0, 0.55, 0.55 * c3kc, J.obj("gap", (Object) (3.0), "spin", (Object) (t3jv * 0.2), "step", (Object) (0.34)));
						g3ju.t(Math.cos(a3lh) * r3lg, 0.0, Math.sin(a3lh) * r3lg);
						Kit.planet(g3ju, pr3li, j3le, t3jv, c3kc, ((j3le % 3.0 == 0.0 && k3jx > 1.0) ? 4.0 : 3.0));
						g3ju.d--;
						{
							double m3lj = 1.0;
							for (; m3lj < 1.0 + Math.floor(5.0 * J.TRAIL + .5); m3lj++) {
								double b3lk = a3lh - (m3lj * 0.1);
								Kit.mote(g3ju, Math.cos(b3lk) * r3lg, 0.0, Math.sin(b3lk) * r3lg, pr3li * (0.7 - (m3lj * 0.1)), Kit.hue(R3k0, 0.2 + (m3lj * 0.12)), 0.8 * c3kc, (Mat) null);
							}
						}
					}
				}
				g3ju.d--;
			}
			if ((t3jv > 1.4 && dt3k8 < 0.0)) {
				{
					double i3ll = 0.0;
					for (; i3ll < Kit.nn(10.0 + (k3jx * 12.0)); i3ll++) {
						double a3lm = i3ll * 2.4 + (t3jv * 0.5);
						double d3ln = (rad3k7 * Math.sqrt(J.rnd(i3ll))) * 0.9;
						double v3lo = (t3jv * 0.35 + J.rnd(i3ll + 3.0)) % 1.0;
						Kit.mote(g3ju, X3k4 + (Math.cos(a3lm) * d3ln), v3lo * H3k6, Z3k5 + (Math.sin(a3lm) * d3ln), 0.1 * Math.sin(v3lo * Kit.PI) + 0.04, Kit.hue(R3k0, 0.1 + (J.rnd(i3ll + 5.0) * 0.5)), Double.NaN, (Mat) null);
					}
				}
			}
			if (dt3k8 > 0.0) {
				if (J.same(((String) (o3jy.get("end"))), "fall")) {
					{
						double i3lp = 0.0;
						for (; i3lp < Kit.nn(12.0 + (k3jx * 11.0)); i3lp++) {
							boolean lead3lq = i3lp < F3jz.size();
							Arr f3lr = ((Arr) (F3jz.at(i3lp % F3jz.size())));
							double h3ls = (lead3lq ? 0.08 + (i3lp * 0.07) : 0.1 + (J.rnd(i3lp) * 1.1));
							double a3lt = J.rnd(i3lp + 2.0) * Kit.TAU;
							double d3lu = (lead3lq ? 0.0 : Math.sqrt(J.rnd(i3lp + 4.0)) * (2.0 + (k3jx * 0.9)));
							double x3lv = (lead3lq ? f3lr.n(0.0) : X3k4 + (Math.cos(a3lt) * d3lu));
							double z3lw = (lead3lq ? f3lr.n(1.0) : Z3k5 + (Math.sin(a3lt) * d3lu));
							double u3lx = (dt3k8 - h3ls + 0.32) / 0.32;
							double s3ly = (lead3lq ? 0.38 : 0.24) + (k3jx * 0.02);
							if ((u3lx > 0.0 && u3lx < 1.0)) {
								Kit.comet(g3ju, (Fn) a677 -> {
				double v3lz = J.dbl(a677, 0);
				double q3m0 = J.in2(Kit.c01(v3lz));
				return Arr.of(Kit.lerp(x3lv + 2.2, x3lv, q3m0), Kit.lerp(H3k6 + 2.0, 0.3, q3m0), Kit.lerp(z3lw - 1.4, z3lw, q3m0));
			}, u3lx, 10.0 + (k3jx * 2.0), 0.055, s3ly, (i3lp % 4.0 == 1.0 ? W3k1 : R3k0), J.obj("from", (Object) (0.0), "fray", (Object) (0.08)));
							}
							Kit.burst(g3ju, x3lv, 0.3, z3lw, dt3k8 - h3ls, 0.42, (lead3lq ? 12.0 + (k3jx * 3.0) : 6.0 + k3jx), (lead3lq ? 1.3 : 0.8), 0.18, R3k0, i3lp * 7.0, 0.6);
							if ((dt3k8 > h3ls && dt3k8 < h3ls + 0.4)) {
								Kit.ring(g3ju, x3lv, z3lw, (J.out((dt3k8 - h3ls) / 0.4) * (lead3lq ? 1.3 : 0.8)) * S3k3, 14.0, 0.1, R3k0, dt3k8 - h3ls, 1.0 - ((dt3k8 - h3ls) / 0.4), Double.NaN, Double.NaN, Double.NaN);
							}
						}
					}
				}
				if (!J.same(((String) (o3jy.get("end"))), "fall")) {
					if (dt3k8 < 0.14) {
						Arr q678 = Arr.all(Arr.of(6.0 + (k3jx * 2.4), 0.2), Arr.of(0.2, 4.0 + (k3jx * 1.6)));
						for (int i679 = 0; i679 < q678.size(); i679++) {
							Arr q680 = (Arr) (q678.at(i679));
							double a3m1 = q680.n(0);
							double b3m2 = q680.n(1);
							g3ju.b(Mat.of("mote"), X3k4, H3k6, Z3k5, a3m1 * S3k3, b3m2 * S3k3, 0.2, J.look(((Arr) (R3k0.at(0.0))), 1.0, 1.0));
						}
					}
					if (dt3k8 < 1.0) {
						{
							double i3m3 = 0.0;
							for (; i3m3 < (2.0 + ((k3jx > 1.0) ? 1.0 : 0.0)); i3m3++) {
								double v3m4 = Kit.c01((dt3k8 - (i3m3 * 0.1)) / 0.9);
								if (v3m4 > 0.0) {
									g3ju.push().t(X3k4, H3k6 * (i3m3 == 1.0 ? 0.03 : 1.0) + 0.05, Z3k5).rx(Arr.of(0.3, 0.0, -0.5).n(i3m3)).rz(Arr.of(-0.2, 0.0, 0.6).n(i3m3));
									Kit.hoop(g3ju, (J.out(v3m4) * (3.0 + (k3jx * 1.7))) * S3k3, 0.22, (i3m3 == 2.0 ? W3k1 : R3k0), v3m4 * 0.7, 1.0 - v3m4, J.obj("h", (Object) (0.1), "step", (Object) (0.34)));
									g3ju.d--;
								}
							}
						}
					}
					Kit.burst(g3ju, X3k4, H3k6, Z3k5, dt3k8, 0.8, 40.0 + (k3jx * 20.0), 3.0 + (k3jx * 1.2), 0.3, R3k0, 80.0, 0.2);
					if ((J.same(((String) (o3jy.get("end"))), "nova") && dt3k8 < 1.0)) {
						g3ju.push().t(X3k4, H3k6, Z3k5).ry(t3jv);
						Kit.orb(g3ju, (J.out(dt3k8) * (1.6 + (k3jx * 0.8))) * S3k3, 6.0 + k3jx, (Fn) a681 -> {
				double x3m5 = J.dbl(a681, 0);
				double y3m6 = J.dbl(a681, 1);
				double z3m7 = J.dbl(a681, 2);
				double a3m8 = J.dbl(a681, 3);
				double b3m9 = J.dbl(a681, 4);
				double d3ma = J.dbl(a681, 5);
				return (J.rnd(a3m8 * 3.0 + (b3m9 * 5.0) + (d3ma * 7.0)) < dt3k8 + 0.3 ? ((Obj) (null)) : J.obj("k", Kit.hue((J.rnd(a3m8 + b3m9 + d3ma) > 0.7 ? W3k1 : R3k0), 0.1 + (dt3k8 * 0.7)), "c", (Object) (Kit.snap(0.8 * (1.0 - dt3k8), 8.0)), "g", (Object) (1.0)));
			});
						g3ju.d--;
					}
				}
				if (dt3k8 < 0.3) {
				}
				{
					double i3mb = 0.0;
					for (; i3mb < Kit.nn(12.0 + (k3jx * 12.0)); i3mb++) {
						double v3mc = Kit.c01((dt3k8 - (J.rnd(i3mb) * 0.3)) / 2.2);
						double a3md = i3mb * 2.4;
						double d3me = rad3k7 * (0.3 + J.rnd(i3mb + 1.0));
						if ((v3mc > 0.0 && v3mc < 1.0)) {
							Kit.mote(g3ju, X3k4 + (Math.cos(a3md) * d3me), 0.1 + ((H3k6 * J.rnd(i3mb + 3.0)) * (1.0 - v3mc)), Z3k5 + (Math.sin(a3md) * d3me), 0.13 * (1.0 - v3mc), Kit.hue(R3k0, J.rnd(i3mb + 7.0) * 0.5), Double.NaN, (Mat) null);
						}
					}
				}
			}
			double giv3mf = J.back(Kit.seg(t3jv, 0.05, 0.35));
			double fl3mg = Kit.sm(t3jv, 0.9, 1.8, TF - 0.5, TF - 0.1);
			double rai3mh = J.io(Kit.seg(t3jv, 3.7, 4.15));
			double dn3mi = J.in2(Kit.seg(t3jv, TF - 0.13, TF));
			double rc3mj = J.io(Kit.seg(t3jv, 5.6, 6.1));
			return null;
		}));
	}
}
