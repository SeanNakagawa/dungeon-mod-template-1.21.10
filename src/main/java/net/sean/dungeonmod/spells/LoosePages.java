package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class LoosePages {
	static final double CZ = 7.2;
	static final double T0 = 0.36;
	static final double Z0 = CZ - 1.5;
	static final double SPD = 15.0;
	static final Arr DIST = Arr.of(15.0, 16.5, 18.0, 20.0);
	static final Arr NP = Arr.of(4.0, 7.0, 11.0, 17.0);
	static final Arr NR = Arr.of(1.0, 1.0, 3.0, 5.0);
	static final double HANG = 1.0;
	static final double Y = 1.5;
	static final Arr LINE = Arr.all(Arr.of(0.3, 2.8), Arr.of(-0.4, -0.3), Arr.of(0.45, -3.4), Arr.of(-0.3, -6.6), Arr.of(0.35, -9.8));

	private LoosePages() {
	}

	static double end(double k2l4) {
		return CZ - DIST.n(k2l4);
	}

	static double TE(double k2l5) {
		return T0 + ((Z0 - end(k2l5)) / SPD);
	}

	static double at(double t2l6, double k2l7) {
		return Math.max(end(k2l7), Z0 - (SPD * Math.max(0.0, t2l6 - T0)));
	}

	static double hit(Arr f2l8, double k2l9) {
		return (f2l8.n(1.0) < end(k2l9) - 0.3 ? -1.0 : T0 + ((Z0 - f2l8.n(1.0)) / SPD));
	}

	static double slam(double i2la, double k2lb, Arr F2lc, Obj o2ld) {
		double h2le = hit(((Arr) (F2lc.at(i2la))), k2lb);
		return (h2le < 0.0 ? -1.0 : (J.same(((String) (o2ld.get("slam"))), "each") ? h2le + HANG : J.max(F2lc.map((Fn) a480 -> {
			Arr f2lf = ((Arr) (J.arg(a480, 0)));
			return (Object) (hit(f2lf, k2lb));
		})) + (HANG * 0.85)));
	}

	static void page(Cuboids g2lg, double s2lh, Arr R2li, Arr G2lj, double c2lk, double seed2ll, double bend2lm) {
		Arr q481 = Arr.of(-1.0, 1.0);
		for (int i482 = 0; i482 < q481.size(); i482++) {
			double q2ln = q481.n(i482);
			g2lg.push().ry(q2ln * bend2lm);
			Kit.cell(g2lg, (q2ln * 0.1) * s2lh, 0.0, 0.0, 0.2 * s2lh, 0.52 * s2lh, 0.035, Kit.hue(R2li, 0.04), c2lk * 0.92, Double.NaN);
			{
				double j2lo = 0.0;
				for (; j2lo < 4.0; j2lo++) {
					Kit.cell(g2lg, (q2ln * 0.1) * s2lh, (0.17 - (j2lo * 0.11)) * s2lh, 0.03, (0.08 + (J.rnd(seed2ll + j2lo) * 0.09)) * s2lh, 0.035 * s2lh, 0.02, Kit.hue(R2li, 0.65), c2lk, 1.0);
				}
			}
			g2lg.d--;
		}
		Kit.cell(g2lg, 0.0, 0.2 * s2lh, 0.04, 0.07 * s2lh, 0.07 * s2lh, 0.03, ((Arr) (G2lj.at(2.0))), c2lk, 1.0);
	}

	static void crane(Cuboids g2lp, double s2lq, Arr R2lr, double c2ls, double t2lt, double i2lu) {
		double f2lv = Math.sin(t2lt * 15.0 + i2lu) * 0.7;
		Kit.cell(g2lp, 0.0, 0.0, 0.0, 0.1 * s2lq, 0.12 * s2lq, 0.36 * s2lq, Kit.hue(R2lr, 0.1), c2ls, Double.NaN);
		g2lp.push().t(0.0, 0.06 * s2lq, 0.16 * s2lq).rx(0.6);
		Kit.cell(g2lp, 0.0, 0.13 * s2lq, 0.0, 0.06 * s2lq, 0.28 * s2lq, 0.06 * s2lq, ((Arr) (R2lr.at(0.0))), c2ls, Double.NaN);
		g2lp.d--;
		Kit.cell(g2lp, 0.0, 0.25 * s2lq, 0.36 * s2lq, 0.06 * s2lq, 0.06 * s2lq, 0.16 * s2lq, Kit.hue(R2lr, 0.45), c2ls, Double.NaN);
		g2lp.push().t(0.0, 0.04 * s2lq, (-0.18) * s2lq).rx(-0.9);
		Kit.cell(g2lp, 0.0, 0.12 * s2lq, 0.0, 0.05 * s2lq, 0.26 * s2lq, 0.06 * s2lq, Kit.hue(R2lr, 0.25), c2ls, Double.NaN);
		g2lp.d--;
		Arr q483 = Arr.of(-1.0, 1.0);
		for (int i484 = 0; i484 < q483.size(); i484++) {
			double q2lw = q483.n(i484);
			g2lp.push().rz(q2lw * f2lv);
			Kit.cell(g2lp, (q2lw * 0.17) * s2lq, 0.0, 0.0, 0.28 * s2lq, 0.035, 0.26 * s2lq, Kit.hue(R2lr, 0.02), c2ls, Double.NaN);
			Kit.cell(g2lp, (q2lw * 0.38) * s2lq, 0.01, -0.02, 0.2 * s2lq, 0.035, 0.15 * s2lq, Kit.hue(R2lr, 0.3), c2ls, Double.NaN);
			g2lp.d--;
		}
	}

	static void sign(Cuboids g2lx, double i2ly, double k2lz, Obj o2m0, double S2m1, double t2m2, double op2m3, double dn2m4, double u2m5, double c2m6, Arr G2m7, Arr R2m8) {
		double cs2m9 = ((0.135 + (k2lz * 0.012)) * S2m1) * op2m3;
		g2lx.push().rx(((-Kit.PI) / 2.0) * (J.same(((String) (o2m0.get("sign"))), "seal") ? 0.0 : dn2m4));
		if (J.same(((String) (o2m0.get("sign"))), "seal")) {
			double r2ma = ((0.75 + (k2lz * 0.14)) * S2m1) * op2m3;
			Kit.hoop(g2lx, r2ma, 0.1, R2m8, 0.05 + u2m5, c2m6, J.obj("spin", (Object) ((t2m2 * 1.6) * (1.0 - dn2m4)), "step", (Object) (0.18)));
			Kit.poly(g2lx, r2ma * 0.93, 5.0 + ((k2lz > 1.0) ? 1.0 : 0.0), 2.0, 0.06, R2m8, 0.25 + u2m5, c2m6, J.obj("spin", (Object) ((-t2m2) * (1.0 - dn2m4))));
			Kit.rune(g2lx.push().rx((-Kit.PI) / 2.0), i2ly * 5.0 + 1.0, cs2m9 * 0.8, G2m7, 0.1 + u2m5, c2m6, Double.NaN);
			g2lx.d--;
			if (k2lz > 0.0) {
				Kit.runes(g2lx, r2ma * 1.24, 0.05 * S2m1, 9.0 + (k2lz * 3.0), (k2lz > 1.0 ? G2m7 : R2m8), 0.15 + u2m5, c2m6, J.obj("spin", (Object) ((t2m2 * 0.7) * (1.0 - dn2m4))));
			}
		} else if (J.same(((String) (o2m0.get("sign"))), "page")) {
			double s2mb = ((2.1 + (k2lz * 0.3)) * S2m1) * op2m3;
			page(g2lx, s2mb, R2m8, G2m7, c2m6, i2ly * 7.0, 0.3 * (1.0 - dn2m4));
			if (k2lz > 1.0) {
				Arr q485 = Arr.of(-1.0, 1.0);
				for (int i486 = 0; i486 < q485.size(); i486++) {
					double q2mc = q485.n(i486);
					g2lx.push().t((q2mc * s2mb) * 0.36, 0.0, -0.06).ry((q2mc * 0.5) * (1.0 - dn2m4));
					page(g2lx, s2mb * 0.6, R2m8, G2m7, c2m6 * 0.85, i2ly * 9.0 + q2mc, 0.2);
					g2lx.d--;
				}
			}
		} else {
			{
				double j2md = 0.0;
				for (; j2md < NR.n(k2lz); j2md++) {
					double m2me = j2md - ((NR.n(k2lz) - 1.0) / 2.0);
					g2lx.push().t((m2me * cs2m9) * 4.1, (((-Math.abs(m2me)) * cs2m9) * 1.1) * (1.0 - dn2m4) + ((Math.sin(t2m2 * 6.0 + j2md) * 0.05) * (1.0 - dn2m4)), 0.0).rz((-m2me) * 0.13);
					Kit.rune(g2lx, i2ly * 5.0 + (j2md * 3.0) + 1.0, cs2m9, (J.t(j2md % 2.0) ? G2m7 : R2m8), 0.02 + u2m5, c2m6, 0.08);
					g2lx.t(0.0, 0.0, -0.1);
					Kit.rune(g2lx, i2ly * 5.0 + (j2md * 3.0) + 1.0, cs2m9 * 1.12, R2m8, 0.5 + u2m5, c2m6 * 0.45, 0.05);
					g2lx.d--;
				}
			}
		}
		g2lx.d--;
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "loose-pages", "school", "arcane", "slot", "Right click", "dur", (Object) (3.5), "cz", (Object) CZ, "mark", (Object) (0.7), "opts", Arr.all(J.obj("id", "fold", "label", "Projectile", "list", Arr.all(Arr.all("crane", "Paper bird"), Arr.all("dart", "Paper dart"), Arr.all("whirl", "Whirl of pages"))), J.obj("id", "sign", "label", "Over the enemy", "list", Arr.all(Arr.all("letters", "Letters"), Arr.all("seal", "Round seal"), Arr.all("page", "Open page"))), J.obj("id", "slam", "label", "They slam down", "list", Arr.all(Arr.all("each", "One after another"), Arr.all("all", "All together")))), "cast", (Fn) a496 -> {
			Cuboids g2mf = ((Cuboids) (J.arg(a496, 0)));
			double t2mg = J.dbl(a496, 1);
			Obj env2mh = ((Obj) (J.arg(a496, 2)));
			double k2mi = J.dbl(a496, 3);
			Obj o2mj = ((Obj) (J.arg(a496, 4)));
			Arr F2mk = ((Arr) (J.arg(a496, 5)));
			Obj cam2ml = ((Obj) (J.arg(a496, 6)));
			Arr R2mm = Kit.pal("arcane");
			Arr G2mn = Kit.pal("gold");
			double S2mo = Math.sqrt(J.SZ);
			double n2mp = Math.min(50.0, Kit.nn(NP.n(k2mi)));
			double te2mq = TE(k2mi);
			double z2mr = at(t2mg, k2mi);
			double y2ms = Y + (Math.sin(t2mg * 8.0) * 0.06);
			Arr A2mt = Kit.tipOf(CZ);
			double sz2mu = (1.55 + (k2mi * 0.3)) * S2mo;
			double L2mv = 1.3 + (k2mi * 0.55);
			if (t2mg < T0) {
				{
					double i2mw = 0.0;
					for (; i2mw < n2mp; i2mw++) {
						double s02mx = (i2mw / n2mp) * 0.12;
						double u2my = J.in2(Kit.seg(t2mg, s02mx + 0.06, T0));
						double a2mz = i2mw * 2.4 + (t2mg * 5.0);
						double r2n0 = ((1.25 - (u2my * 1.1)) * S2mo) * J.out(Kit.seg(t2mg, s02mx, s02mx + 0.1));
						if (t2mg < s02mx) {
							continue;
						}
						g2mf.push().t(A2mt.n(0.0) + (Math.cos(a2mz) * r2n0), A2mt.n(1.0) + ((Math.sin(a2mz) * r2n0) * 0.7), A2mt.n(2.0) + ((Math.sin(a2mz) * r2n0) * 0.5)).ry(a2mz).rz(t2mg * 6.0 + i2mw);
						page(g2mf, ((0.9 + (k2mi * 0.05)) * S2mo) * (1.0 - (u2my * 0.4)), R2mm, G2mn, 1.0, i2mw, 0.5);
						g2mf.d--;
					}
				}
			}
			if ((t2mg >= T0 && t2mg < te2mq)) {
				double g02n1 = Kit.seg(t2mg, T0, T0 + 0.08);
				g2mf.push().t(Kit.lerp(A2mt.n(0.0), 0.0, Kit.seg(t2mg, T0, T0 + 0.2)), Kit.lerp(A2mt.n(1.0), y2ms, Kit.seg(t2mg, T0, T0 + 0.2)), z2mr).ry(Kit.PI);
				if (J.same(((String) (o2mj.get("fold"))), "crane")) {
					crane(g2mf, (sz2mu * 1.45) * Kit.lerp(0.5, 1.0, g02n1), R2mm, 1.0, t2mg * 1.3, 0.0);
				} else if (J.same(((String) (o2mj.get("fold"))), "dart")) {
					Arr q487 = Arr.of(-1.0, 1.0);
					for (int i488 = 0; i488 < q487.size(); i488++) {
						double s2n2 = q487.n(i488);
						g2mf.push().rz(t2mg * 9.0 + (s2n2 * 0.3));
						Kit.cell(g2mf, (s2n2 * 0.15) * sz2mu, 0.0, -0.06, 0.3 * sz2mu, 0.04, 0.7 * sz2mu, Kit.hue(R2mm, 0.04 + (((s2n2 > 0.0) ? 1.0 : 0.0) * 0.18)), 1.0, Double.NaN);
						Kit.cell(g2mf, (s2n2 * 0.24) * sz2mu, 0.0, (-0.32) * sz2mu, 0.14 * sz2mu, 0.04, 0.26 * sz2mu, Kit.hue(R2mm, 0.4), 1.0, Double.NaN);
						Kit.cell(g2mf, 0.0, (-0.08) * sz2mu, 0.0, 0.05, 0.16 * sz2mu, 0.85 * sz2mu, Kit.hue(R2mm, 0.45), 1.0, Double.NaN);
						g2mf.d--;
					}
				}
				{
					double i2n3 = (J.same(((String) (o2mj.get("fold"))), "whirl") ? 0.0 : 1.0);
					for (; i2n3 < n2mp; i2n3++) {
						double v2n4 = i2n3 / n2mp;
						double a2n5 = i2n3 * 2.4 + (t2mg * 15.0);
						double r2n6 = (J.same(((String) (o2mj.get("fold"))), "whirl") ? 0.1 + (v2n4 * 0.75) : 0.3 + (v2n4 * 0.55)) * S2mo;
						g2mf.push().t(Math.cos(a2n5) * r2n6, Math.sin(a2n5) * r2n6, (J.same(((String) (o2mj.get("fold"))), "whirl") ? 0.5 : -0.45) * S2mo - ((v2n4 * L2mv) * S2mo)).rz(a2n5).ry(1.1).rx(Math.sin(t2mg * 17.0 + i2n3) * 0.4);
						page(g2mf, ((J.same(((String) (o2mj.get("fold"))), "whirl") ? 1.05 : 0.85) * S2mo) * (1.0 - (v2n4 * 0.3)), R2mm, G2mn, 1.0 - (v2n4 * 0.35), i2n3, 0.35 + (Math.sin(t2mg * 20.0 + i2n3) * 0.25));
						g2mf.d--;
					}
				}
				if (k2mi > 0.0) {
					{
						double s2n7 = 0.0;
						for (; s2n7 < (1.0 + ((k2mi > 1.0) ? 1.0 : 0.0) + ((k2mi > 2.0) ? 1.0 : 0.0)); s2n7++) {
							double s2n7_ = s2n7;
							Kit.strip(g2mf, (Fn) a489 -> {
				double v2n8 = J.dbl(a489, 0);
				double a2n9 = t2mg * 13.0 - (v2n8 * 6.0) + ((s2n7_ / (1.0 + ((k2mi > 1.0) ? 1.0 : 0.0) + ((k2mi > 2.0) ? 1.0 : 0.0))) * Kit.TAU);
				double r2na = (0.45 + (v2n8 * 0.25)) * S2mo;
				return Arr.of(Math.cos(a2n9) * r2na, Math.sin(a2n9) * r2na, 0.2 - (((v2n8 * L2mv) * 1.8) * J.TRAIL));
			}, 16.0, (Fn) a490 -> {
				double v2nb = J.dbl(a490, 0);
				return (Object) ((0.13 * (1.0 - v2nb)) * S2mo);
			}, (Fn) a491 -> {
				double v2nc = J.dbl(a491, 0);
				return J.obj("k", Kit.hue((J.t(s2n7_) ? G2mn : R2mm), 0.05 + (v2nc * 0.7)), "c", (Object) (Kit.snap((1.0 - v2nc) * 0.95, 8.0)), "g", (Object) (1.0));
			}, Double.NaN);
						}
					}
				}
				g2mf.d--;
			}
			Kit.shed(g2mf, (Fn) a492 -> {
				double s2nd = J.dbl(a492, 0);
				return Arr.of(0.0, Y, at(s2nd, k2mi));
			}, t2mg, T0 + 0.05, te2mq, 12.0 + (k2mi * 12.0), R2mm, 20.0, J.obj("v", (Object) (1.2), "s", (Object) (0.11), "life", (Object) (0.5)));
			if (k2mi > 1.0) {
				{
					double i2ne = 0.0;
					for (; i2ne < Kit.xn(5.0 + ((k2mi - 2.0) * 7.0)); i2ne++) {
						double m2nf = Kit.xn(5.0 + ((k2mi - 2.0) * 7.0));
						double s02ng = Kit.lerp(T0 + 0.08, te2mq, (i2ne + 0.5) / m2nf);
						double u2nh = (t2mg - s02ng) / 0.8;
						if ((u2nh < 0.0 || u2nh > 1.0)) {
							continue;
						}
						g2mf.push().t(Kit.rr(i2ne, -0.5, 0.5) * (1.0 + u2nh), Y + 0.5 + Kit.rr(i2ne + 3.0, -0.3, 0.5) + (u2nh * 0.3) - ((u2nh * u2nh) * 1.2), at(s02ng, k2mi) + Kit.rr(i2ne + 5.0, 0.0, 0.8)).ry(i2ne + (t2mg * 2.0)).rz(Math.sin(t2mg * 4.0 + i2ne) * 0.4);
						Kit.rune(g2mf, i2ne * 3.0, 0.06 * S2mo, (J.t(i2ne % 3.0) ? R2mm : G2mn), 0.1 + (u2nh * 0.5), Kit.xc(1.0 - u2nh), Double.NaN);
						g2mf.d--;
					}
				}
			}
			double fall2ni = t2mg - te2mq;
			if ((fall2ni > 0.0 && fall2ni < 1.3)) {
				{
					double i2nj = 0.0;
					for (; i2nj < Math.min(9.0, n2mp); i2nj++) {
						double u2nk = fall2ni / 1.3;
						double a2nl = i2nj * 2.4;
						double r2nm = J.out(u2nk) * (0.5 + (J.rnd(i2nj) * 1.0));
						g2mf.push().t(Math.cos(a2nl) * r2nm + (Math.sin(fall2ni * 5.0 + i2nj) * 0.15), Math.max(0.06, Y + (0.4 * Math.sin(u2nk * 2.5)) - ((u2nk * u2nk) * 1.9)), end(k2mi) - (J.out(u2nk) * 0.9) + (Math.sin(a2nl) * r2nm)).ry(a2nl + (fall2ni * 2.0)).rx(1.1 * Math.sin(fall2ni * 4.0 + i2nj)).rz(fall2ni * 2.0 + i2nj);
						page(g2mf, (0.85 * S2mo) * (1.0 - (Kit.seg(u2nk, 0.7, 1.0) * 0.6)), R2mm, G2mn, 1.0 - Kit.seg(u2nk, 0.5, 1.0), i2nj, 0.3);
						g2mf.d--;
					}
				}
			}
			F2mk.forEach((Fn) a495 -> {
				Arr f2nn = ((Arr) (J.arg(a495, 0)));
				double i2no = J.dbl(a495, 1);
				double h2np = hit(f2nn, k2mi);
				if ((h2np < 0.0 || t2mg < h2np)) {
					return null;
				}
				double s2nq = slam(i2no, k2mi, F2mk, o2mj);
				double q2nr = t2mg - h2np;
				double b2ns = t2mg - s2nq;
				double dn2nt = J.in2(Kit.seg(t2mg, s2nq - 0.16, s2nq));
				double top2nu = 3.05 + (0.2 * S2mo);
				Arr P2nv = g2mf.at(f2nn.n(0.0), 2.0, f2nn.n(1.0));
				double yaw2nw = Math.atan2(((Arr) (cam2ml.get("eye"))).n(0.0) - P2nv.n(0.0), ((Arr) (cam2ml.get("eye"))).n(2.0) - P2nv.n(2.0));
				Kit.burst(g2mf, f2nn.n(0.0), 1.4, f2nn.n(1.0) + 0.2, q2nr, 0.28, 5.0 + (k2mi * 2.0), 0.7, 0.13, R2mm, i2no * 9.0, Double.NaN);
				if (q2nr < 0.5) {
					{
						double j2nx = 0.0;
						for (; j2nx < 2.0 + k2mi; j2nx++) {
							Kit.flake(g2mf, f2nn.n(0.0) + Kit.rr(i2no + j2nx, -0.3, 0.3) + (Kit.rr(i2no * 3.0 + j2nx, -1.2, 1.2) * q2nr), 1.4 + (q2nr * Kit.rr(i2no + (j2nx * 5.0), 0.5, 2.2)) - ((q2nr * q2nr) * 5.0), f2nn.n(1.0) - (q2nr * Kit.rr(i2no * 7.0 + j2nx, 0.5, 2.0)), i2no + (t2mg * 9.0), t2mg * 8.0 + j2nx, 0.2, Kit.hue(R2mm, 0.1 + q2nr), 1.0 - (q2nr * 2.0), Double.NaN, Double.NaN);
						}
					}
				}
				if (b2ns < 0.0) {
					double yy2ny = Kit.lerp(top2nu + (Math.sin(t2mg * 4.0 + i2no) * 0.05) + (J.io(Kit.seg(t2mg, s2nq - 0.42, s2nq - 0.16)) * 0.5), 0.1, dn2nt);
					double op2nz = J.back(Kit.seg(q2nr, 0.02 + (i2no * 0.01), 0.26), 2.0);
					double warn2o0 = Kit.seg(t2mg, s2nq - 0.4, s2nq);
					g2mf.push().t(f2nn.n(0.0), yy2ny, f2nn.n(1.0)).ry(yaw2nw);
					sign(g2mf, i2no, k2mi, o2mj, S2mo, t2mg, op2nz, dn2nt, 0.0, 1.0, G2mn, R2mm);
					g2mf.d--;
					{
						double j2o1 = 0.0;
						for (; j2o1 < 4.0 + (k2mi * 3.0); j2o1++) {
							double v2o2 = (t2mg * 1.8 + (j2o1 / (4.0 + (k2mi * 3.0)))) % 1.0;
							double a2o3 = j2o1 * 2.4 + (t2mg * 3.0);
							Kit.mote(g2mf, f2nn.n(0.0) + ((Math.cos(a2o3) * 0.45) * (1.0 - (v2o2 * 0.5))), 0.4 + (v2o2 * (yy2ny - 0.7)), f2nn.n(1.0) + ((Math.sin(a2o3) * 0.45) * (1.0 - (v2o2 * 0.5))), 0.1 * Math.sin(v2o2 * Kit.PI), Kit.hue(R2mm, 0.1 + ((1.0 - v2o2) * 0.5)), 1.0 - dn2nt, (Mat) null);
						}
					}
					if (k2mi > 0.0) {
						g2mf.push().t(f2nn.n(0.0), 0.05, f2nn.n(1.0));
						Kit.hoop(g2mf, ((0.95 + (k2mi * 0.12)) * S2mo) * (1.0 + ((1.0 - op2nz) * 0.5)), 0.08, R2mm, 0.45 - (warn2o0 * 0.4), 0.5 + (warn2o0 * 0.5), J.obj("spin", (Object) (t2mg * 2.0), "gap", (Object) (4.0)));
						g2mf.d--;
						if ((dn2nt > 0.0 && k2mi > 1.0)) {
							Arr q493 = Arr.of(-1.0, 1.0);
							for (int i494 = 0; i494 < q493.size(); i494++) {
								double e2o4 = q493.n(i494);
								Kit.glowRod(g2mf, Arr.of(f2nn.n(0.0) + (e2o4 * 0.5), yy2ny, f2nn.n(1.0)), Arr.of(f2nn.n(0.0) + (e2o4 * 0.5), yy2ny + (1.6 * dn2nt), f2nn.n(1.0)), 0.07, R2mm, 0.3, 0.7);
							}
						}
					}
					if (i2no % 2.0 == 0.0) {
					}
					return null;
				}
				if (b2ns < 0.95) {
					double c2o5 = 1.0 - Kit.seg(b2ns, 0.3, 0.95);
					g2mf.push().t(f2nn.n(0.0), 0.07, f2nn.n(1.0)).ry(yaw2nw).sc(1.0 + (J.out(Kit.seg(b2ns, 0.0, 0.1)) * 0.25));
					sign(g2mf, i2no, k2mi, o2mj, S2mo, t2mg, 1.0, 1.0, b2ns * 0.6, c2o5, G2mn, R2mm);
					g2mf.d--;
				}
				Kit.burst(g2mf, f2nn.n(0.0), 0.35, f2nn.n(1.0), b2ns, 0.4, 9.0 + (k2mi * 5.0), 1.2 + (k2mi * 0.2), 0.17, R2mm, i2no * 17.0 + 5.0, 0.7);
				if (b2ns < 0.5) {
					g2mf.push().t(f2nn.n(0.0), 0.05, f2nn.n(1.0));
					Kit.hoop(g2mf, (0.4 + (J.out(b2ns / 0.5) * (1.1 + (k2mi * 0.22)))) * S2mo, 0.13, R2mm, b2ns, 1.0 - (b2ns * 2.0), (Obj) null);
					if (k2mi > 1.0) {
						Kit.hoop(g2mf, (0.3 + (J.out(b2ns / 0.5) * (1.6 + (k2mi * 0.2)))) * S2mo, 0.08, G2mn, 0.1 + b2ns, 1.0 - (b2ns * 2.0), J.obj("gap", (Object) (3.0)));
					}
					g2mf.d--;
				}
				{
					double j2o6 = 0.0;
					for (; j2o6 < 5.0 + (k2mi * 2.0); j2o6++) {
						double a2o7 = (j2o6 / (5.0 + (k2mi * 2.0))) * Kit.TAU + i2no;
						Kit.puff(g2mf, f2nn.n(0.0) + ((Math.cos(a2o7) * (0.4 + (b2ns * 1.6))) * S2mo), 0.12, f2nn.n(1.0) + ((Math.sin(a2o7) * (0.4 + (b2ns * 1.6))) * S2mo), 0.24 + (k2mi * 0.03), b2ns - (J.rnd(j2o6) * 0.04), 0.45, Arr.of(0.42, 0.44, 0.58));
					}
				}
				if (b2ns < 0.16) {
				}
				if ((k2mi == 3.0 && b2ns < 1.1)) {
					double c2o8 = Kit.xc(1.0 - Kit.seg(b2ns, 0.5, 1.1));
					g2mf.push().t(f2nn.n(0.0), 0.04, f2nn.n(1.0));
					Kit.hoop(g2mf, 1.55 * S2mo, 0.08, R2mm, 0.15 + (b2ns * 0.4), c2o8, J.obj("q", (Object) (Kit.seg(b2ns, 0.0, 0.12))));
					Kit.poly(g2mf, 1.5 * S2mo, 7.0, 3.0, 0.06, G2mn, 0.25 + (b2ns * 0.4), c2o8 * 0.9, J.obj("q", (Object) (Kit.seg(b2ns, 0.0, 0.2)), "spin", (Object) i2no));
					Kit.runes(g2mf, 1.85 * S2mo, 0.06 * S2mo, 14.0, R2mm, 0.1 + (b2ns * 0.5), c2o8, J.obj("spin", (Object) (b2ns * 0.4 + i2no)));
					g2mf.d--;
				}
				return null;
			});
			double up2o9 = J.back(Kit.seg(t2mg, 0.0, 0.2));
			double th2oa = J.in2(Kit.seg(t2mg, T0 - 0.1, T0)) * (1.0 - J.io(Kit.seg(t2mg, 0.7, 1.2)));
			return null;
		}));
	}
}
