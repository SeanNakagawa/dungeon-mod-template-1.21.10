package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class TwelveStrikes {
	static final double CZ = 7.6;
	static final double TS = 2.2;
	static final double TF = 4.6;
	static final Arr SC = Arr.of(0.42, 0.56, 0.74, 1.0);

	private TwelveStrikes() {
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "twelve-strikes", "school", "time", "ult", (Object) true, "slot", "Q, ultimate", "dur", (Object) (7.2), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "clock", "label", "Clock", "list", Arr.all(Arr.all("wall", "Upright"), Arr.all("floor", "Under them"), Arr.all("globe", "Star globe"))), J.obj("id", "end", "label", "At twelve", "list", Arr.all(Arr.all("strike", "All blows land"), Arr.all("rewind", "Time runs back"), Arr.all("glass", "The glass breaks")))), "cast", (Fn) a646 -> {
			Cuboids g3cd = ((Cuboids) (J.arg(a646, 0)));
			double t3ce = J.dbl(a646, 1);
			Obj env3cf = ((Obj) (J.arg(a646, 2)));
			double k3cg = J.dbl(a646, 3);
			Obj o3ch = ((Obj) (J.arg(a646, 4)));
			Arr F3ci = ((Arr) (J.arg(a646, 5)));
			Fn[] i23cj = {null};
			i23cj[0] = (Fn) a629 -> {
				double a3ck = J.dbl(a629, 0);
				return ((a3ck > 2.0 && a3ck < 3.0) ? Kit.pal("time") : Kit.pal("peacock"));
			};
			Arr R3cl = Kit.pal("time");
			Arr V3cm = Kit.pal("peacock");
			double S3cn = Math.sqrt(J.SZ);
			double s3co = SC.n(k3cg) * Math.pow(J.SZ, 0.8);
			double X3cp = Kit.AIM.n(0.0);
			double Z3cq = Kit.AIM.n(1.0);
			double dt3cr = t3ce - TF;
			boolean stop3cs = (t3ce > TS && t3ce < TF);
			double race3ct = J.in2(Kit.seg(t3ce, TS + 0.5, TF));
			double gt3cu = (t3ce < TS ? t3ce : TS + (race3ct * 5.0));
			double op3cv = J.back(Kit.seg(t3ce, 0.35, 1.3), 1.2);
			double br3cw = (J.same(((String) (o3ch.get("end"))), "glass") ? 1.0 : 0.6);
			double gone3cx = Kit.seg(dt3cr, 0.1, 0.9);
			double c3cy = 1.0 - gone3cx;
			double minute3cz = Kit.lerp(-1.9, 0.0, J.io(Kit.seg(t3ce, 0.8, TS)) * 0.2 + (race3ct * 0.8)) * Kit.TAU;
			double hour3d0 = minute3cz / 12.0;
			double r3d1 = 4.2 * s3co;
			boolean wall3d2 = J.same(((String) (o3ch.get("clock"))), "wall");
			double cy3d3 = (wall3d2 ? Math.max(r3d1 + 0.5, 3.2) + (k3cg > 1.0 ? 0.4 : 0.0) : (J.same(((String) (o3ch.get("clock"))), "floor") ? 0.06 : 3.6 * S3cn));
			double cz3d4 = (wall3d2 ? Z3cq - 3.4 - (k3cg * 0.3) : Z3cq);
			if ((t3ce > 0.6 && c3cy > 0.0)) {
			}
			if (t3ce < 0.9) {
				Kit.gather(g3cd, Arr.of(X3cp, cy3d3, cz3d4), t3ce, -0.1, 0.9, Kit.nn(24.0 + (k3cg * 14.0)), 3.5, R3cl, 3.0, J.obj("turn", (Object) (3.0)));
			}
			Fn face3e0 = (Fn) a635 -> {
				double c3d5 = J.dbl(a635, 0);
				double q3d6 = (r3d1 * op3cv) * (1.0 + (gone3cx * 0.5));
				Fn P3d9 = (Fn) a630 -> {
					double a3d7 = J.dbl(a630, 0);
					double d3d8 = J.dbl(a630, 1);
					return Kit.spot(d3d8, a3d7, Double.NaN);
				};
				{
					double i3da = 0.0;
					for (; i3da < 90.0 + (k3cg * 40.0); i3da++) {
						double a3db = i3da * 2.4;
						double d3dc = (q3d6 * 0.95) * Math.sqrt(i3da / (90.0 + (k3cg * 40.0)));
						Kit.cell(g3cd, Math.cos(a3db) * d3dc, -0.06, Math.sin(a3db) * d3dc, 0.5 * s3co + 0.12, 0.03, 0.5 * s3co + 0.12, Kit.hue(R3cl, 0.88), 0.3 * c3d5, 0.7);
					}
				}
				Kit.hoop(g3cd, q3d6, 0.2 * S3cn, R3cl, 0.1, c3d5, J.obj("q", (Object) (Kit.seg(t3ce, 0.4, 1.1)), "h", (Object) (0.12)));
				Kit.hoop(g3cd, q3d6 * 0.88, 0.09, R3cl, 0.3, c3d5, J.obj("q", (Object) (Kit.seg(t3ce, 0.5, 1.2))));
				if (k3cg > 0.0) {
					Kit.hoop(g3cd, q3d6 * 1.1, 0.1, R3cl, 0.45, c3d5, J.obj("q", (Object) (Kit.seg(t3ce, 0.7, 1.4)), "gap", (Object) (4.0), "spin", (Object) (gt3cu * 0.3)));
					{
						double i3dd = 0.0;
						for (; i3dd < 60.0; i3dd++) {
							if ((J.t(i3dd % 5.0) && i3dd / 60.0 < Kit.seg(t3ce, 0.8, 1.5))) {
								g3cd.push().ry(((-i3dd) / 60.0) * Kit.TAU).t(q3d6 * 0.93, 0.0, 0.0);
								Kit.cell(g3cd, 0.0, 0.0, 0.0, 0.12 * S3cn, 0.05, 0.05, ((Arr) (R3cl.at(1.0))), c3d5, Double.NaN);
								g3cd.d--;
							}
						}
					}
				}
				{
					double i3de = 0.0;
					for (; i3de < 12.0; i3de++) {
						double a3df = (i3de / 12.0) * Kit.TAU + (Kit.PI / 2.0);
						double on3dg = J.back(Kit.seg(t3ce, 0.6 + (i3de * 0.05), 0.85 + (i3de * 0.05)));
						boolean hot3dh = (race3ct > i3de / 12.0 || dt3cr > 0.0);
						g3cd.push().ry(-a3df).t(q3d6 * 0.74, 0.0, 0.0).ry(Kit.PI / 2.0).rx(Kit.PI / 2.0);
						if (on3dg > 0.0) {
							double w3di = Arr.of(1.0, 2.0, 3.0, 2.0, 1.0, 2.0, 3.0, 4.0, 2.0, 1.0, 2.0, 3.0).n(i3de);
							{
								double j3dj = 0.0;
								for (; j3dj < w3di; j3dj++) {
									Kit.cell(g3cd, (((j3dj - ((w3di - 1.0) / 2.0)) * 0.17) * s3co) * 1.6, 0.0, (hot3dh ? 0.08 : 0.0), (0.085 * s3co) * 1.6, (0.6 * s3co) * on3dg, 0.09, Kit.hue(R3cl, (hot3dh ? 0.02 : 0.38)), c3d5, 1.0);
								}
							}
							Kit.cell(g3cd, 0.0, 0.36 * s3co, 0.0, ((w3di * 0.17 + 0.1) * s3co) * 1.6, 0.07 * s3co, 0.09, Kit.hue(R3cl, (hot3dh ? 0.1 : 0.5)), c3d5, Double.NaN);
							Kit.cell(g3cd, 0.0, (-0.36) * s3co, 0.0, ((w3di * 0.17 + 0.1) * s3co) * 1.6, 0.07 * s3co, 0.09, Kit.hue(R3cl, (hot3dh ? 0.1 : 0.5)), c3d5, Double.NaN);
						}
						g3cd.d--;
					}
				}
				if (k3cg > 1.0) {
					double x3dk = Kit.xc(0.9) * c3d5;
					g3cd.push().t(0.0, -0.03, 0.0);
					Kit.gear(g3cd, q3d6 * 0.43, 16.0, 0.14 * S3cn, V3cm, 0.25, x3dk, gt3cu * 1.2, 6.0);
					Arr q631 = Arr.all(Arr.of(0.6, 0.5, 0.2, 10.0), Arr.of(2.5, 0.52, 0.17, 9.0), Arr.of(4.4, 0.5, 0.22, 11.0));
					for (int i632 = 0; i632 < q631.size(); i632++) {
						Arr q633 = (Arr) (q631.at(i632));
						double a3dl = q633.n(0);
						double d3dm = q633.n(1);
						double w3dn = q633.n(2);
						double n3do = q633.n(3);
						Arr p3dp = ((Arr) (J.call(P3d9, (Object) a3dl, (Object) (q3d6 * d3dm))));
						g3cd.push().t(p3dp.n(0.0), -0.02, p3dp.n(2.0));
						Kit.gear(g3cd, q3d6 * w3dn, n3do, 0.1 * S3cn, ((Arr) (J.call(i23cj[0], (Object) a3dl))), 0.35, x3dk, (((-gt3cu) * 1.2) * 0.43) / w3dn, 4.0);
						g3cd.d--;
					}
					g3cd.d--;
				}
				if (k3cg == 3.0) {
					Kit.runes(g3cd, q3d6 * 1.19, 0.1 * S3cn, 30.0, R3cl, 0.25, Kit.xc(c3d5), J.obj("q", (Object) (Kit.seg(t3ce, 1.0, 1.9)), "spin", (Object) ((-gt3cu) * 0.2), "run", (Object) (t3ce * 0.4)));
					Kit.hoop(g3cd, q3d6 * 1.28, 0.12, V3cm, 0.3, Kit.xc(c3d5), J.obj("q", (Object) (Kit.seg(t3ce, 1.1, 2.0)), "spin", (Object) (gt3cu * 0.2)));
				}
				Fn hand3dz = (Fn) a634 -> {
					double a3dq = J.dbl(a634, 0);
					double L3dr = J.dbl(a634, 1);
					double w3ds = J.dbl(a634, 2);
					double u3dt = J.dbl(a634, 3);
					double y3du = J.dbl(a634, 4);
					{
						double j3dv = 0.0;
						for (; j3dv < 10.0; j3dv++) {
							double v3dw = j3dv / 10.0;
							g3cd.push().ry(-(a3dq + (Kit.PI / 2.0))).t(L3dr * (v3dw + 0.05), y3du, 0.0);
							Kit.cell(g3cd, 0.0, 0.0, 0.0, (L3dr / 10.0) * 1.06, 0.12, w3ds * ((v3dw > 0.55 && v3dw < 0.75) ? 1.7 : 1.0 - (v3dw * 0.55)), Kit.hue(R3cl, u3dt), c3d5, 1.0);
							g3cd.d--;
						}
					}
					g3cd.push().ry(-(a3dq + (Kit.PI / 2.0))).t((-L3dr) * 0.14, y3du, 0.0);
					Kit.cell(g3cd, 0.0, 0.0, 0.0, L3dr * 0.24, 0.12, w3ds * 1.3, Kit.hue(R3cl, u3dt + 0.15), c3d5, 1.0);
					g3cd.d--;
					if ((race3ct > 0.0 && race3ct < 1.0)) {
						{
							double j3dx = 1.0;
							for (; j3dx < 1.0 + Math.floor(7.0 * J.TRAIL + .5); j3dx++) {
								double b3dy = a3dq - (((j3dx * 0.06) * (1.0 + (race3ct * 2.0))) * (L3dr > r3d1 * 0.6 ? 1.0 : 0.3));
								g3cd.push().ry(-(b3dy + (Kit.PI / 2.0))).t(L3dr * 0.55, y3du - 0.03, 0.0);
								Kit.cell(g3cd, 0.0, 0.0, 0.0, L3dr * 0.85, 0.04, w3ds * 0.7, Kit.hue(R3cl, 0.2 + (j3dx * 0.09)), c3d5 * (0.6 - (j3dx * 0.07)), Double.NaN);
								g3cd.d--;
							}
						}
					}
					return null;
				};
				J.call(hand3dz, (Object) hour3d0, (Object) (q3d6 * 0.5), (Object) (0.34 * s3co), (Object) (0.28), (Object) (0.16));
				J.call(hand3dz, (Object) minute3cz, (Object) (q3d6 * 0.8), (Object) (0.24 * s3co), (Object) (0.03), (Object) (0.26));
				Kit.hoop(g3cd, 0.28 * s3co, 0.12, R3cl, 0.0, c3d5, J.obj("step", (Object) (0.12), "h", (Object) (0.3)));
				Kit.cell(g3cd, 0.0, 0.3, 0.0, 0.3 * s3co, 0.2, 0.3 * s3co, ((Arr) (V3cm.at(1.0))), c3d5, 1.0);
				return null;
			};
			if ((op3cv > 0.0 && c3cy > 0.05)) {
				if (J.same(((String) (o3ch.get("clock"))), "globe")) {
					g3cd.push().t(X3cp, cy3d3, Z3cq);
					double q3e1 = ((r3d1 * 0.72) * op3cv) * (1.0 + (gone3cx * 0.4));
					{
						double i3e2 = 0.0;
						for (; i3e2 < 3.0 + k3cg; i3e2++) {
							double i3e2_ = i3e2;
							g3cd.push().ry((gt3cu * (0.5 + (i3e2_ * 0.16))) * (J.t(i3e2_ % 2.0) ? 1.0 : -1.0) + i3e2_).rx(0.4 + (i3e2_ * 0.5));
							Kit.hoop(g3cd, q3e1 * (1.0 - (i3e2_ * 0.08)), 0.15 * S3cn, (J.t(i3e2_ % 2.0) ? V3cm : R3cl), 0.1 + (i3e2_ * 0.08), c3cy, J.obj("q", (Object) (Kit.seg(t3ce, 0.4 + (i3e2_ * 0.12), 1.2 + (i3e2_ * 0.12))), "h", (Object) (0.1)));
							{
								double j3e3 = 0.0;
								for (; j3e3 < 12.0; j3e3++) {
									g3cd.push().ry(((-j3e3) / 12.0) * Kit.TAU).t(q3e1 * (0.93 - (i3e2_ * 0.08)), 0.0, 0.0);
									Kit.cell(g3cd, 0.0, 0.0, 0.0, (J.t(j3e3 % 3.0) ? 0.12 : 0.28), 0.06, 0.07, ((Arr) (R3cl.at(1.0))), c3cy, 1.0);
									g3cd.d--;
								}
							}
							if (i3e2_ % 2.0 == 0.0) {
								Arr p3e4 = Kit.spot(q3e1 * (1.0 - (i3e2_ * 0.08)), gt3cu + i3e2_, Double.NaN);
								g3cd.push().t(p3e4.n(0.0), 0.0, p3e4.n(2.0));
								Kit.orb(g3cd, 0.22 * S3cn, 2.0, (Fn) a636 -> {
				double x3e5 = J.dbl(a636, 0);
				double y3e6 = J.dbl(a636, 1);
				return J.obj("k", Kit.hue((J.t(i3e2_) ? V3cm : R3cl), 0.1 + ((1.0 - y3e6) * 0.15)), "c", (Object) c3cy, "g", (Object) (1.0));
			});
								g3cd.d--;
							}
							g3cd.d--;
						}
					}
					g3cd.rx(Kit.PI / 2.0 - 0.25);
					g3cd.sc(0.55);
					J.call(face3e0, (Object) c3cy);
					g3cd.d--;
				} else {
					g3cd.push().t(X3cp, cy3d3, cz3d4);
					if (wall3d2) {
						g3cd.rx(Kit.PI / 2.0 - 0.06).ry(Kit.PI);
					} else {
						g3cd.ry(Kit.PI);
					}
					J.call(face3e0, (Object) c3cy);
					g3cd.d--;
				}
			}
			if (((k3cg == 3.0 && wall3d2) && c3cy > 0.05)) {
				double a3e7 = Math.sin(gt3cu * 3.0) * 0.5;
				double x3e8 = Kit.xc(c3cy);
				g3cd.push().t(X3cp, cy3d3 - (r3d1 * 1.02), cz3d4 + 0.25).rz(a3e7);
				{
					double j3e9 = 0.0;
					for (; j3e9 < 6.0; j3e9++) {
						Kit.cell(g3cd, 0.0, ((-j3e9) * 0.32) * S3cn - 0.16, 0.0, 0.1, 0.32 * S3cn, 0.1, Kit.hue(R3cl, 0.3), x3e8, Double.NaN);
					}
				}
				g3cd.t(0.0, (-2.1) * S3cn, 0.0).rx(Kit.PI / 2.0);
				Kit.hoop(g3cd, 0.5 * S3cn, 0.16, R3cl, 0.08, x3e8, J.obj("step", (Object) (0.14), "h", (Object) (0.1)));
				Kit.hoop(g3cd, 0.26 * S3cn, 0.14, V3cm, 0.2, x3e8, J.obj("step", (Object) (0.12), "h", (Object) (0.1)));
				g3cd.d--;
				Arr q637 = Arr.of(-1.0, 1.0);
				for (int i638 = 0; i638 < q637.size(); i638++) {
					double q3ea = q637.n(i638);
					double u3eb = J.back(Kit.seg(t3ce, 1.5, 2.0));
					g3cd.push().t(X3cp + ((q3ea * r3d1) * 1.5), cy3d3 + (r3d1 * 0.55), cz3d4).sc(u3eb);
					Kit.orb(g3cd, 0.62 * S3cn, 4.0, (Fn) a639 -> {
				double x23ec = J.dbl(a639, 0);
				double y3ed = J.dbl(a639, 1);
				double z3ee = J.dbl(a639, 2);
				double a23ef = J.dbl(a639, 3);
				double b3eg = J.dbl(a639, 4);
				double d3eh = J.dbl(a639, 5);
				return J.obj("k", Kit.hue(R3cl, (q3ea * x23ec > 0.1 ? 0.75 : (J.rnd(a23ef * 3.0 + (b3eg * 5.0) + d3eh) > 0.8 ? 0.35 : 0.05))), "c", (Object) x3e8, "g", (Object) (1.0));
			});
					g3cd.d--;
				}
			}
			double still3ei = (t3ce < TS ? t3ce : TS);
			{
				double i3ej = 0.0;
				for (; i3ej < Kit.nn(22.0 + (k3cg * 22.0)); i3ej++) {
					double a3ek = J.rnd(i3ej) * Kit.TAU;
					double d3el = (1.0 + (J.rnd(i3ej + 2.0) * (3.0 + k3cg))) * S3cn;
					double y03em = J.rnd(i3ej + 5.0) * 4.0;
					double y3en = ((y03em - (still3ei * 1.5)) % 4.0 + 4.0) % 4.0 + 0.1 - (dt3cr > 0.0 ? 0.0 : 0.0);
					double fallNow3eo = (dt3cr > 0.0 ? Math.max(0.05, y3en - ((dt3cr * dt3cr) * 6.0)) : y3en);
					boolean tw3ep = (stop3cs && Math.sin(t3ce * 6.0 + (i3ej * 2.0)) > 0.75);
					Kit.mote(g3cd, X3cp + (Math.cos(a3ek) * d3el), fallNow3eo, Z3cq + (Math.sin(a3ek) * d3el), (tw3ep ? 0.19 : 0.12), (tw3ep ? ((Arr) (R3cl.at(0.0))) : Kit.hue(R3cl, 0.15 + (J.rnd(i3ej + 9.0) * 0.5))), Kit.sm(t3ce, 0.8, 1.4, 5.2, 6.0), (Mat) null);
				}
			}
			if ((t3ce > TS && t3ce < TS + 0.5)) {
				double u3eq = (t3ce - TS) / 0.5;
				g3cd.push().t(X3cp, 0.08, Z3cq);
				Kit.hoop(g3cd, (J.out(u3eq) * (5.0 + (k3cg * 1.4))) * S3cn, 0.16, R3cl, u3eq, 1.0 - u3eq, J.obj("step", (Object) (0.32)));
				g3cd.d--;
			}
			double blows3er = Arr.of(2.0, 3.0, 4.0, 7.0).n(k3cg);
			F3ci.forEach((Fn) a642 -> {
				Arr f3es = ((Arr) (J.arg(a642, 0)));
				double i3et = J.dbl(a642, 1);
				{
					double j3eu = 0.0;
					for (; j3eu < blows3er; j3eu++) {
						double s03ev = TS + 0.55 + (((j3eu * F3ci.size() + i3et) / (blows3er * F3ci.size())) * 1.7);
						double q3ew = J.back(Kit.seg(t3ce, s03ev, s03ev + 0.15));
						if ((q3ew <= 0.0 || dt3cr > 0.25)) {
							continue;
						}
						double a3ex = j3eu * 2.4 + i3et;
						double y3ey = 0.7 + (J.rnd(j3eu * 3.0 + i3et) * 1.3);
						double dv3ez = (dt3cr > 0.0 ? J.in2(Kit.c01(dt3cr / 0.1)) : 0.0);
						double d3f0 = Kit.lerp(0.95 + (J.rnd(j3eu + i3et) * 0.35), 0.0, dv3ez);
						boolean hit3f1 = dt3cr > 0.1;
						g3cd.push().t(f3es.n(0.0) + (Math.cos(a3ex) * d3f0), y3ey, f3es.n(1.0) + (Math.sin(a3ex) * d3f0)).ry(-a3ex).rz(j3eu * 1.3);
						{
							double m3f2 = 0.0;
							for (; m3f2 < 5.0; m3f2++) {
								double v3f3 = (m3f2 / 4.0) * 2.0 - 1.0;
								Kit.cell(g3cd, (-Math.abs(v3f3)) * 0.12, ((v3f3 * 0.3) * S3cn) * q3ew, 0.0, (0.1 * S3cn) * (1.4 - Math.abs(v3f3)), 0.15 * S3cn, 0.07, Kit.hue(R3cl, (hit3f1 ? 0.3 : Math.abs(v3f3) * 0.3)), (hit3f1 ? 0.5 : 0.95), 1.0);
							}
						}
						g3cd.d--;
					}
				}
				if ((stop3cs && k3cg > 0.0)) {
					double y3f4 = 2.6 + (Math.sin(t3ce * 2.0 + i3et) * 0.05);
					g3cd.push().t(f3es.n(0.0), y3f4 + 0.3, f3es.n(1.0));
					Arr q640 = Arr.of(-1.0, 1.0);
					for (int i641 = 0; i641 < q640.size(); i641++) {
						double s23f5 = q640.n(i641);
						Kit.cell(g3cd, 0.0, s23f5 * 0.2, 0.0, 0.24, 0.05, 0.24, Kit.hue(R3cl, 0.45), Double.NaN, Double.NaN);
						Kit.cell(g3cd, 0.0, s23f5 * 0.11, 0.0, 0.15, 0.12, 0.15, Kit.hue(R3cl, (s23f5 < 0.0 ? 0.1 : 0.75)), (s23f5 < 0.0 ? 0.5 + (race3ct * 0.5) : 0.5), 1.0);
					}
					Kit.cell(g3cd, 0.0, 0.0, 0.0, 0.06, 0.1, 0.06, ((Arr) (R3cl.at(0.0))), Double.NaN, Double.NaN);
					g3cd.d--;
				}
				return null;
			});
			if (dt3cr > 0.0) {
				F3ci.forEach((Fn) a643 -> {
				Arr f3f6 = ((Arr) (J.arg(a643, 0)));
				double i3f7 = J.dbl(a643, 1);
				Kit.burst(g3cd, f3f6.n(0.0), 1.2, f3f6.n(1.0), dt3cr - 0.08, 0.5, 10.0 + (k3cg * 6.0), 1.3 + (k3cg * 0.25), 0.22, R3cl, i3f7 * 17.0, 0.6);
				if ((dt3cr > 0.06 && dt3cr < 0.22)) {
					{
						double j3f8 = 0.0;
						for (; j3f8 < 2.0 + k3cg; j3f8++) {
							double a3f9 = j3f8 * 1.3 + i3f7;
							Kit.glowRod(g3cd, Arr.of(f3f6.n(0.0) - (Math.cos(a3f9) * 1.1), 1.2 - (Math.sin(a3f9) * 0.9), f3f6.n(1.0) + 0.3), Arr.of(f3f6.n(0.0) + (Math.cos(a3f9) * 1.1), 1.2 + (Math.sin(a3f9) * 0.9), f3f6.n(1.0) + 0.3), 0.1, R3cl, 0.0, 1.0 - ((dt3cr - 0.06) * 5.0));
						}
					}
				}
				return null;
			});
				if (dt3cr < 0.95) {
					Arr q644 = Arr.of(0.0, 0.13, 0.26).slice(0.0, 1.0 + ((k3cg > 0.0) ? 1.0 : 0.0) + ((k3cg > 2.0) ? 1.0 : 0.0));
					for (int i645 = 0; i645 < q644.size(); i645++) {
						double q3fa = q644.n(i645);
						if (dt3cr > q3fa) {
							g3cd.push().t(X3cp, 0.08, Z3cq);
							Kit.hoop(g3cd, (J.out((dt3cr - q3fa) / 0.95) * (3.0 + (k3cg * 1.5))) * J.SZ, 0.2, R3cl, dt3cr * 0.9, 1.0 - (dt3cr / 0.95), J.obj("step", (Object) (0.32)));
							g3cd.d--;
						}
					}
				}
				if (dt3cr < 0.3) {
				}
				double N3fb = Kit.nn(Math.floor((24.0 + (k3cg * 34.0)) * br3cw + .5));
				{
					double i3fc = 0.0;
					for (; i3fc < N3fb; i3fc++) {
						double a3fd = J.rnd(i3fc) * Kit.TAU;
						double d3fe = r3d1 * Math.sqrt(J.rnd(i3fc + 3.0));
						Arr p3ff = (wall3d2 ? Arr.of(X3cp + (Math.cos(a3fd) * d3fe), cy3d3 + (Math.sin(a3fd) * d3fe), cz3d4) : (J.same(((String) (o3ch.get("clock"))), "floor") ? Arr.of(X3cp + (Math.cos(a3fd) * d3fe), 0.2, Z3cq + (Math.sin(a3fd) * d3fe)) : Arr.of(X3cp + ((Math.cos(a3fd) * d3fe) * 0.7), cy3d3 + ((Math.sin(a3fd) * d3fe) * 0.7), Z3cq)));
						if (J.same(((String) (o3ch.get("end"))), "rewind")) {
							double u3fg = Kit.c01(dt3cr / 1.2);
							double b3fh = a3fd - (u3fg * 5.0);
							if (u3fg < 1.0) {
								Kit.mote(g3cd, X3cp + ((Math.cos(b3fh) * d3fe) * (1.0 - (u3fg * 0.6))), Kit.lerp(p3ff.n(1.0), 0.4 + (J.rnd(i3fc) * 3.0), u3fg), Z3cq + ((Math.sin(b3fh) * d3fe) * (1.0 - (u3fg * 0.6))), 0.2 * (1.0 - u3fg), Kit.hue(R3cl, J.rnd(i3fc) * 0.6), Double.NaN, (Mat) null);
							}
						} else {
							Kit.chunk(g3cd, Mat.of("mote"), Kit.rr(i3fc, 0.14, 0.5) * S3cn, 0.05, Kit.rr(i3fc + 1.0, 0.14, 0.4) * S3cn, p3ff.n(0.0), Math.max(0.2, p3ff.n(1.0)), p3ff.n(2.0), Kit.rr(i3fc + 2.0, -2.0, 2.0), Kit.rr(i3fc + 3.0, -1.0, 3.5), (wall3d2 ? Kit.rr(i3fc + 4.0, 0.5, 5.0) : Kit.rr(i3fc + 4.0, -3.0, 3.0)), dt3cr, 600.0 + i3fc, 1.0, J.obj("k", Kit.hue((J.t(i3fc % 4.0) ? R3cl : V3cm), J.rnd(i3fc + 6.0) * 0.5), "g", (Object) (1.0), "c", (Object) (0.85)));
						}
					}
				}
			}
			double wind3fi = Kit.sm(t3ce, 0.1, 0.4, 1.4, 1.9);
			double snapF3fj = J.back(Kit.seg(t3ce, TS - 0.1, TS + 0.12));
			double hold3fk = snapF3fj * (1.0 - Kit.seg(t3ce, TF - 0.15, TF));
			double dn3fl = J.in2(Kit.seg(t3ce, TF - 0.13, TF));
			double rc3fm = J.io(Kit.seg(t3ce, 5.5, 6.0));
			return null;
		}));
	}
}
