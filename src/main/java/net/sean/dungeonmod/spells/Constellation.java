package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Constellation {
	static final double CZ = 5.8;
	static final double TS = 2.6;
	static final Arr SC = Arr.of(1.1, 1.4, 1.75, 2.3);
	static final Obj FIG = J.obj("swan", J.obj("p", Arr.all(Arr.of(-0.15, -1.05), Arr.of(0.0, -0.25), Arr.of(0.1, 0.45), Arr.of(-0.05, 0.95), Arr.of(0.35, 1.2), Arr.of(-0.75, 0.15), Arr.of(-1.5, 0.6), Arr.of(0.75, 0.1), Arr.of(1.5, 0.5)), "l", Arr.all(Arr.of(0.0, 1.0), Arr.of(1.0, 2.0), Arr.of(2.0, 3.0), Arr.of(3.0, 4.0), Arr.of(1.0, 5.0), Arr.of(5.0, 6.0), Arr.of(1.0, 7.0), Arr.of(7.0, 8.0), Arr.of(0.0, 5.0), Arr.of(0.0, 7.0)), "w", Arr.of(5.0, 6.0, 7.0, 8.0)), "crown", J.obj("p", Arr.all(Arr.of(-1.0, -0.6), Arr.of(-1.25, 0.55), Arr.of(-0.55, -0.02), Arr.of(0.0, 0.95), Arr.of(0.55, -0.02), Arr.of(1.25, 0.55), Arr.of(1.0, -0.6)), "l", Arr.all(Arr.of(0.0, 1.0), Arr.of(1.0, 2.0), Arr.of(2.0, 3.0), Arr.of(3.0, 4.0), Arr.of(4.0, 5.0), Arr.of(5.0, 6.0), Arr.of(6.0, 0.0), Arr.of(2.0, 4.0)), "w", new Arr()), "fish", J.obj("p", Arr.all(Arr.of(-1.45, 0.6), Arr.of(-1.4, -0.6), Arr.of(-0.8, 0.0), Arr.of(0.0, 0.6), Arr.of(0.8, 0.35), Arr.of(1.35, 0.0), Arr.of(0.8, -0.4), Arr.of(0.0, -0.6), Arr.of(0.75, 0.02)), "l", Arr.all(Arr.of(0.0, 2.0), Arr.of(1.0, 2.0), Arr.of(0.0, 1.0), Arr.of(2.0, 3.0), Arr.of(3.0, 4.0), Arr.of(4.0, 5.0), Arr.of(5.0, 6.0), Arr.of(6.0, 7.0), Arr.of(7.0, 2.0)), "w", Arr.of(0.0, 1.0)));

	private Constellation() {
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "constellation", "school", "cosmic", "slot", "G", "dur", (Object) (4.2), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "sign", "label", "Picture", "list", Arr.all(Arr.all("swan", "Swan"), Arr.all("crown", "Crown"), Arr.all("fish", "Fish"))), J.obj("id", "end", "label", "Then", "list", Arr.all(Arr.all("net", "Falls as a net"), Arr.all("shots", "Every star shoots"), Arr.all("dive", "Dives through them")))), "hits", (Fn) a662 -> {
			double k3ha = J.dbl(a662, 0);
			Arr F3hb = ((Arr) (J.arg(a662, 1)));
			Obj o3hc = ((Obj) (J.arg(a662, 2)));
			return F3hb.map((Fn) a661 -> {
				Arr f3hd = ((Arr) (J.arg(a661, 0)));
				double i3he = J.dbl(a661, 1);
				double r3hf = J.hypot(f3hd.n(0.0) - Kit.AIM.n(0.0), f3hd.n(1.0) - Kit.AIM.n(1.0));
				if (J.same(((String) (o3hc.get("end"))), "shots")) {
					return J.from(J.obj("length", (Object) (1.0 + ((k3ha > 1.0) ? 1.0 : 0.0) + ((k3ha > 2.0) ? 1.0 : 0.0))), (Fn) a660 -> {
					Object _3hg = J.arg(a660, 0);
					double j3hh = J.dbl(a660, 1);
					return (Object) (TS - 0.1 + ((i3he + (j3hh * F3hb.size())) * 0.06));
				});
				}
				return (r3hf < (SC.n(k3ha) * 1.6) * J.SZ + 0.3 ? J.join(Arr.of((Object) (TS + (J.same(((String) (o3hc.get("end"))), "dive") ? 0.02 * i3he : 0.01))), ((k3ha > 1.0 && J.same(((String) (o3hc.get("end"))), "net")) ? Arr.of(TS + 0.55) : new Arr())) : new Arr());
			});
		}, "cast", (Fn) a673 -> {
			Cuboids g3hi = ((Cuboids) (J.arg(a673, 0)));
			double t3hj = J.dbl(a673, 1);
			Obj env3hk = ((Obj) (J.arg(a673, 2)));
			double k3hl = J.dbl(a673, 3);
			Obj o3hm = ((Obj) (J.arg(a673, 4)));
			Arr F3hn = ((Arr) (J.arg(a673, 5)));
			Arr R3ho = Kit.pal("cosmic");
			double S3hp = SC.n(k3hl) * Math.sqrt(J.SZ);
			Obj fig3hq = ((Obj) (J.idx(FIG, ((String) (o3hm.get("sign"))))));
			double N3hr = ((Arr) (fig3hq.get("p"))).size();
			double X3hs = Kit.AIM.n(0.0);
			double Z3ht = Kit.AIM.n(1.0);
			double H3hu = 3.3 + (k3hl * 0.32);
			double live3hv = (k3hl > 1.0 ? Kit.seg(t3hj, 1.6, 2.0) * J.EXTRA : 0.0);
			double dt3hw = t3hj - TS;
			double fall3hx = J.in2(Kit.seg(t3hj, 2.22, TS));
			boolean net3hy = J.same(((String) (o3hm.get("end"))), "net");
			double c3hz = (dt3hw > 0.0 ? 1.0 - Kit.seg(dt3hw, 0.7, 1.2) : 1.0);
			Fn pos3i9 = (Fn) a664 -> {
				double i3i0 = J.dbl(a664, 0);
				Arr q663 = (Arr) (((Arr) (((Arr) (fig3hq.get("p"))).at(i3i0))));
				double x3i1 = q663.n(0);
				double y3i2 = q663.n(1);
				double a3i3 = x3i1 * S3hp;
				double b3i4 = y3i2 * S3hp;
				double z3i5 = -0.6 + (J.rnd(i3i0) * 0.3);
				if ((live3hv > 0.0 && ((Arr) (fig3hq.get("w"))).includes((Object) i3i0))) {
					if (J.same(((String) (o3hm.get("sign"))), "swan")) {
						b3i4 += ((((Math.sin(t3hj * 5.5) * 0.3) * Math.abs(x3i1)) * S3hp) * live3hv) * 0.5;
					} else {
						z3i5 += (Math.sin(t3hj * 7.0) * 0.55) * live3hv;
					}
				}
				if (live3hv > 0.0) {
					a3i3 += (Math.sin(t3hj * 1.6) * 0.12) * live3hv;
					b3i4 += (Math.sin(t3hj * 2.2) * 0.12) * live3hv;
				}
				Arr sky3i6 = Arr.of(X3hs + a3i3, H3hu + b3i4, Z3ht + z3i5);
				if (net3hy) {
					double w3i7 = 1.18;
					return Arr.of(Kit.lerp(sky3i6.n(0.0), X3hs + ((x3i1 * S3hp) * w3i7), fall3hx), Kit.lerp(sky3i6.n(1.0), 0.14, fall3hx), Kit.lerp(sky3i6.n(2.0), Z3ht - ((y3i2 * S3hp) * w3i7), fall3hx));
				}
				if (J.same(((String) (o3hm.get("end"))), "dive")) {
					double u3i8 = J.in2(Kit.seg(t3hj, 2.22, TS + 0.25));
					return Arr.of(sky3i6.n(0.0), Kit.lerp(sky3i6.n(1.0), 0.9 + (b3i4 * 0.55), Math.min(1.0, u3i8 * 1.5)), Kit.lerp(sky3i6.n(2.0) - 0.5, Z3ht + 5.0, u3i8) - (y3i2 * 0.4));
				}
				return sky3i6;
			};
			double show3ia = (J.same(((String) (o3hm.get("end"))), "net") ? c3hz : (J.same(((String) (o3hm.get("end"))), "dive") ? 1.0 - Kit.seg(dt3hw, 0.1, 0.4) : 1.0 - Kit.seg(t3hj, TS + 0.1, TS + 0.6)));
			if (t3hj < 0.7) {
				{
					double i3ib = 0.0;
					for (; i3ib < N3hr; i3ib++) {
						double s03ic = 0.1 + (i3ib * 0.05);
						double u3id = (t3hj - s03ic) / 0.32;
						if ((u3id > 0.0 && u3id < 1.0)) {
							Arr A3ie = Kit.tipOf(CZ);
							Arr B3if = ((Arr) (J.call(pos3i9, (Object) i3ib)));
							Kit.comet(g3hi, (Fn) a665 -> {
				double v3ig = J.dbl(a665, 0);
				double q3ih = Kit.c01(v3ig);
				return Arr.of(Kit.lerp(A3ie.n(0.0), B3if.n(0.0), q3ih), Kit.lerp(A3ie.n(1.0), B3if.n(1.0), q3ih) + (Math.sin(q3ih * Kit.PI) * 0.8), Kit.lerp(A3ie.n(2.0), B3if.n(2.0), q3ih));
			}, u3id, 5.0, 0.06, 0.16, R3ho, J.obj("from", (Object) (0.0), "fray", (Object) (0.05)));
						}
					}
				}
			}
			if (show3ia > 0.05) {
				((Arr) (fig3hq.get("l"))).forEach((Fn) a667 -> {
				Arr q666 = (Arr) (J.arg(a667, 0));
				double a3ii = q666.n(0);
				double b3ij = q666.n(1);
				double i3ik = J.dbl(a667, 1);
				double s03il = 0.55 + (i3ik * (0.95 / (((Arr) (fig3hq.get("l"))).size())));
				double q3im = J.io(Kit.seg(t3hj, s03il, s03il + 0.2));
				if (q3im <= 0.0) {
					return null;
				}
				Arr A3in = ((Arr) (J.call(pos3i9, (Object) a3ii)));
				Arr B3io = ((Arr) (J.call(pos3i9, (Object) b3ij)));
				Arr E13ip = Arr.of(Kit.lerp(A3in.n(0.0), B3io.n(0.0), q3im), Kit.lerp(A3in.n(1.0), B3io.n(1.0), q3im), Kit.lerp(A3in.n(2.0), B3io.n(2.0), q3im));
				double full3iq = Kit.seg(t3hj, 1.55, 1.7);
				double pulse3ir = 0.5 + (0.5 * Math.sin(t3hj * 6.0 - i3ik));
				Kit.glowRod(g3hi, A3in, E13ip, 0.055 + (k3hl * 0.008) + (full3iq * 0.02), R3ho, (J.t(full3iq) ? 0.1 + (pulse3ir * 0.25) : 0.45), show3ia);
				if (k3hl > 1.0) {
					Kit.glowRod(g3hi, A3in, E13ip, 0.16, R3ho, 0.6, Kit.xc(0.35 * show3ia));
				}
				if (q3im < 1.0) {
					Kit.mote(g3hi, E13ip.n(0.0), E13ip.n(1.0), E13ip.n(2.0), 0.2, ((Arr) (R3ho.at(0.0))), Double.NaN, (Mat) null);
				}
				if ((t3hj > 1.7 && k3hl > 0.0)) {
					double v3is = (t3hj * 1.4 + (i3ik * 0.3)) % 1.0;
					Kit.mote(g3hi, Kit.lerp(A3in.n(0.0), B3io.n(0.0), v3is), Kit.lerp(A3in.n(1.0), B3io.n(1.0), v3is), Kit.lerp(A3in.n(2.0), B3io.n(2.0), v3is), 0.13, ((Arr) (R3ho.at(0.0))), show3ia, (Mat) null);
				}
				return null;
			});
				{
					double i3it = 0.0;
					for (; i3it < N3hr; i3it++) {
						double s03iu = 0.1 + (i3it * 0.05) + 0.3;
						double q3iv = J.back(Kit.seg(t3hj, s03iu, s03iu + 0.2));
						Arr p3iw = ((Arr) (J.call(pos3i9, (Object) i3it)));
						if (q3iv <= 0.0) {
							continue;
						}
						double big3ix = (i3it % 3.0 == 0.0 ? 1.25 : 1.0);
						Kit.glint(g3hi, p3iw.n(0.0), p3iw.n(1.0), p3iw.n(2.0), (((0.32 + (k3hl * 0.055)) * big3ix) * q3iv) * (1.0 + (0.18 * Math.sin(t3hj * 7.0 + (i3it * 2.0)))), (J.t(i3it % 2.0) ? ((Arr) (R3ho.at(1.0))) : Kit.hue(R3ho, 0.5)), show3ia, (k3hl > 1.0 ? Math.sin(t3hj * 2.0 + i3it) * 0.4 : 0.0));
						if (((k3hl == 3.0 && t3hj > 2.25) && dt3hw < 0.1)) {
							{
								double j3iy = 1.0;
								for (; j3iy < 6.0; j3iy++) {
									Kit.mote(g3hi, p3iw.n(0.0), p3iw.n(1.0) + (net3hy ? (j3iy * 0.3) * fall3hx : 0.0), p3iw.n(2.0) - (net3hy ? 0.0 : (j3iy * 0.3) * fall3hx), 0.2 - (j3iy * 0.028), Kit.hue(R3ho, j3iy * 0.16), Double.NaN, (Mat) null);
								}
							}
						}
					}
				}
				if (k3hl > 0.0) {
					{
						double i3iz = 0.0;
						for (; i3iz < (Kit.nn((k3hl > 1.0 ? 40.0 + ((k3hl - 2.0) * 60.0) : 14.0))); i3iz++) {
							Arr L3j0 = ((Arr) (((Arr) (fig3hq.get("l"))).at(i3iz % (((Arr) (fig3hq.get("l"))).size()))));
							Arr M3j1 = ((Arr) (((Arr) (fig3hq.get("l"))).at((i3iz * 3.0 + 1.0) % (((Arr) (fig3hq.get("l"))).size()))));
							double s03j2 = 1.2 + (J.rnd(i3iz) * 0.6);
							if (t3hj < s03j2) {
								continue;
							}
							double u3j3 = J.rnd(i3iz + 2.0);
							double v3j4 = J.rnd(i3iz + 5.0) * 0.75;
							Arr A3j5 = ((Arr) (J.call(pos3i9, (Object) (L3j0.n(0.0)))));
							Arr B3j6 = ((Arr) (J.call(pos3i9, (Object) (L3j0.n(1.0)))));
							Arr C3j7 = ((Arr) (J.call(pos3i9, (Object) (M3j1.n(0.0)))));
							Arr p3j9 = Arr.of(0.0, 1.0, 2.0).map((Fn) a668 -> {
				double j3j8 = J.dbl(a668, 0);
				return (Object) (Kit.lerp(Kit.lerp(A3j5.n(j3j8), B3j6.n(j3j8), u3j3), C3j7.n(j3j8), v3j4));
			});
							Kit.mote(g3hi, p3j9.n(0.0), p3j9.n(1.0), p3j9.n(2.0), 0.1 + (0.06 * Math.sin(t3hj * 5.0 + i3iz)), Kit.hue(R3ho, 0.15 + (J.rnd(i3iz + 8.0) * 0.6)), 0.85 * show3ia, (Mat) null);
						}
					}
				}
			}
			if ((k3hl > 1.0 && show3ia > 0.05)) {
				{
					double i3ja = 0.0;
					for (; i3ja < (Kit.xn((k3hl > 2.0 ? 150.0 : 60.0))); i3ja++) {
						double a3jb = i3ja * 2.4;
						double d3jc = (S3hp * 1.9) * Math.sqrt(i3ja / (k3hl > 2.0 ? 150.0 : 60.0));
						double q3jd = Kit.seg(t3hj, 0.3 + (d3jc * 0.15), 0.7 + (d3jc * 0.15));
						if ((net3hy && fall3hx > 0.4)) {
							break;
						}
						boolean st3je = J.rnd(i3ja) > 0.55;
						if ((!(st3je) && J.t(i3ja % 3.0))) {
							continue;
						}
						Kit.cell(g3hi, X3hs + ((Math.cos(a3jb) * d3jc) * 1.15), H3hu + (0.1 * S3hp) + ((Math.sin(a3jb) * d3jc) * 0.8), Z3ht - 1.5, (st3je ? 0.12 : 0.42), (st3je ? 0.12 : 0.42), 0.05, (st3je ? Kit.hue(R3ho, J.rnd(i3ja + 3.0) * 0.5) : Kit.hue(R3ho, 0.7)), Kit.xc(((st3je ? 1.0 : 0.2) * q3jd) * show3ia), 0.95);
					}
				}
			}
			if (J.same(((String) (o3hm.get("end"))), "shots")) {
				F3hn.forEach((Fn) a670 -> {
				Arr f3jf = ((Arr) (J.arg(a670, 0)));
				double i3jg = J.dbl(a670, 1);
				{
					double j3jh = 0.0;
					for (; j3jh < (1.0 + ((k3hl > 1.0) ? 1.0 : 0.0) + ((k3hl > 2.0) ? 1.0 : 0.0)); j3jh++) {
						double h3ji = TS - 0.1 + ((i3jg + (j3jh * F3hn.size())) * 0.06);
						Arr A3jj = ((Arr) (J.call(pos3i9, (Object) ((i3jg * 2.0 + (j3jh * 3.0)) % N3hr))));
						double u3jk = (t3hj - h3ji + 0.2) / 0.2;
						if ((u3jk > 0.0 && u3jk < 1.0)) {
							Kit.comet(g3hi, (Fn) a669 -> {
					double v3jl = J.dbl(a669, 0);
					return Arr.of(Kit.lerp(A3jj.n(0.0), f3jf.n(0.0), Kit.c01(v3jl)), Kit.lerp(A3jj.n(1.0), 1.2, Kit.c01(v3jl)), Kit.lerp(A3jj.n(2.0), f3jf.n(1.0) + 0.2, Kit.c01(v3jl)));
				}, u3jk, 8.0 + (k3hl * 2.0), 0.06, 0.24, R3ho, J.obj("from", (Object) (0.0), "fray", (Object) (0.06)));
						}
						Kit.burst(g3hi, f3jf.n(0.0), 1.2, f3jf.n(1.0) + 0.2, t3hj - h3ji, 0.36, 7.0 + (k3hl * 2.0), 0.85, 0.16, R3ho, i3jg * 7.0 + j3jh, Double.NaN);
					}
				}
				return null;
			});
			} else if (dt3hw > 0.0) {
				Kit.burst(g3hi, X3hs, 0.3, Z3ht, dt3hw, 0.45, 14.0 + (k3hl * 8.0), 1.6 + (k3hl * 0.5), 0.19, R3ho, 30.0, 0.4);
				if (dt3hw < 0.55) {
					Arr q671 = Arr.of(0.0, 0.1).slice(0.0, 1.0 + ((k3hl > 1.0) ? 1.0 : 0.0));
					for (int i672 = 0; i672 < q671.size(); i672++) {
						double w3jm = q671.n(i672);
						if (dt3hw > w3jm) {
							Kit.ring(g3hi, X3hs, Z3ht, (J.out((dt3hw - w3jm) / 0.55) * S3hp) * 1.7, 28.0 + (k3hl * 5.0), 0.12, R3ho, dt3hw, 1.0 - (dt3hw / 0.55), Double.NaN, Double.NaN, Double.NaN);
						}
					}
				}
				if (dt3hw < 0.2) {
				}
				if (((net3hy && k3hl > 1.0) && dt3hw > 0.5)) {
					{
						double i3jn = 0.0;
						for (; i3jn < N3hr; i3jn++) {
							Arr p3jo = ((Arr) (J.call(pos3i9, (Object) i3jn)));
							Kit.burst(g3hi, p3jo.n(0.0), 0.3, p3jo.n(2.0), dt3hw - 0.55, 0.4, 6.0, 0.7, 0.15, R3ho, i3jn * 5.0, Double.NaN);
						}
					}
				}
			}
			if ((t3hj > 0.4 && show3ia > 0.1)) {
			}
			double pt3jp = Kit.sm(t3hj, 0.05, 0.2, 1.5, 1.7);
			double a3jq = t3hj * 7.0;
			double up3jr = J.io(Kit.seg(t3hj, 1.7, 2.1));
			double dn3js = J.in2(Kit.seg(t3hj, 2.25, TS));
			double rc3jt = J.io(Kit.seg(t3hj, 3.3, 3.8));
			return null;
		}));
	}
}
