package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class Glyphdart {
	static final double CZ = 5.0;
	static final Arr SHOT = Arr.of(0.42, 1.02, 1.62);
	static final double FLY = 0.26;
	static final Arr NB = Arr.of(1.0, 2.0, 3.0, 5.0);

	private Glyphdart() {
	}

	static Arr who(double n2jf, double j2jg, Arr F2jh) {
		return ((Arr) (F2jh.at((n2jf + j2jg) % F2jh.size())));
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "glyphdart", "school", "arcane", "slot", "Left click", "dur", (Object) (3.0), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "write", "label", "Written", "list", Arr.all(Arr.all("fan", "Side by side"), Arr.all("stack", "In a column"), Arr.all("orbit", "Round the staff"))), J.obj("id", "stamp", "label", "On hit", "list", Arr.all(Arr.all("pop", "Pop"), Arr.all("brand", "Stay, then burst"), Arr.all("spin", "Spin into the floor")))), "hits", (Fn) a472 -> {
			double k2ji = J.dbl(a472, 0);
			Arr F2jj = ((Arr) (J.arg(a472, 1)));
			Obj o2jk = ((Obj) (J.arg(a472, 2)));
			return F2jj.map((Fn) a471 -> {
				Arr f2jl = ((Arr) (J.arg(a471, 0)));
				return J.join(SHOT.flatMap((Fn) a468 -> {
					double s2jm = J.dbl(a468, 0);
					double n2jn = J.dbl(a468, 1);
					return J.from(J.obj("length", (Object) (NB.n(k2ji))), (Fn) a466 -> {
						Object _2jo = J.arg(a466, 0);
						double j2jp = J.dbl(a466, 1);
						return (Object) ((J.eq(who(n2jn, j2jp, F2jj), f2jl) ? s2jm + FLY + (j2jp * 0.03) : -1.0));
					}).filter((Fn) a467 -> {
						double x2jq = J.dbl(a467, 0);
						return (Object) (x2jq > 0.0);
					});
				}), ((J.same(((String) (o2jk.get("stamp"))), "brand") && SHOT.some((Fn) a470 -> {
					double s2jr = J.dbl(a470, 0);
					double n2js = J.dbl(a470, 1);
					return (Object) (J.from(J.obj("length", (Object) (NB.n(k2ji))), (Fn) a469 -> {
						Object _2jt = J.arg(a469, 0);
						double j2ju = J.dbl(a469, 1);
						return who(n2js, j2ju, F2jj);
					}).includes(f2jl));
				})) ? Arr.of(2.35) : new Arr()));
			});
		}, "cast", (Fn) a479 -> {
			Cuboids g2jv = ((Cuboids) (J.arg(a479, 0)));
			double t2jw = J.dbl(a479, 1);
			Obj env2jx = ((Obj) (J.arg(a479, 2)));
			double k2jy = J.dbl(a479, 3);
			Obj o2jz = ((Obj) (J.arg(a479, 4)));
			Arr F2k0 = ((Arr) (J.arg(a479, 5)));
			Arr R2k1 = Kit.pal("arcane");
			Arr G2k2 = Kit.pal("gold");
			double S2k3 = Math.sqrt(J.SZ);
			double n02k4 = NB.n(k2jy);
			double cs2k5 = (0.085 + (k2jy * 0.006)) * S2k3;
			J.shots(SHOT, (Fn) a475 -> {
				double s2k6 = J.dbl(a475, 0);
				double n2k7 = J.dbl(a475, 1);
				{
					double j2k8 = 0.0;
					for (; j2k8 < n02k4; j2k8++) {
						Arr f2k9 = who(n2k7, j2k8, F2k0);
						double s02ka = s2k6 + (j2k8 * 0.03);
						double id2kb = n2k7 * 7.0 + (j2k8 * 3.0);
						double m2kc = j2k8 - ((n02k4 - 1.0) / 2.0);
						double a2kd = (j2k8 / n02k4) * Kit.TAU + (t2jw * 3.0);
						Arr home2ke = (J.same(((String) (o2jz.get("write"))), "stack") ? Arr.of(0.75, 1.9 + ((m2kc * 0.5) * S2k3), CZ - 1.6) : (J.same(((String) (o2jz.get("write"))), "orbit") ? Arr.of(0.45 + ((Math.cos(a2kd) * 0.75) * S2k3), 2.35 + ((Math.sin(a2kd) * 0.5) * S2k3), CZ - 1.5 + (Math.sin(a2kd) * 0.3)) : Arr.of(0.45 + ((m2kc * 0.42) * S2k3), 2.5 + (Math.cos(m2kc) * 0.15), CZ - 1.7)));
						double wr2kf = Kit.seg(t2jw, s02ka - 0.27, s02ka - 0.05);
						double u2kg = (t2jw - s02ka) / FLY;
						if (wr2kf <= 0.0) {
							continue;
						}
						if (u2kg < 1.0) {
							double q2kh = J.in2(Kit.c01(u2kg));
							Arr p2ki = Arr.of(Kit.lerp(home2ke.n(0.0), f2k9.n(0.0), q2kh), Kit.lerp(home2ke.n(1.0), 1.3, q2kh), Kit.lerp(home2ke.n(2.0), f2k9.n(1.0) + 0.35, q2kh));
							String cells2kj = ((String) (Kit.RUNE.at(id2kb % 12.0)));
							g2jv.push().t(p2ki.n(0.0), p2ki.n(1.0), p2ki.n(2.0)).ry(0.35 * (1.0 - q2kh) + (Math.atan2(home2ke.n(0.0) - f2k9.n(0.0), home2ke.n(2.0) - f2k9.n(1.0)) * q2kh)).rz(q2kh * 1.2);
							{
								double i2kk = 0.0;
								for (; i2kk < 15.0; i2kk++) {
									if ((J.same(J.charAt(cells2kj, i2kk), "#") && i2kk / 15.0 < wr2kf)) {
										Kit.cell(g2jv, (i2kk % 3.0 - 1.0) * cs2k5, (2.0 - Math.floor(i2kk / 3.0)) * cs2k5, 0.0, cs2k5, cs2k5, 0.07, (i2kk / 15.0 > wr2kf - 0.15 ? ((Arr) (R2k1.at(0.0))) : Kit.hue((j2k8 % 3.0 == 1.0 ? G2k2 : R2k1), 0.15 + ((i2kk % 4.0) * 0.06))), 1.0, 1.0);
									}
								}
							}
							g2jv.d--;
							if (u2kg > 0.0) {
								{
									double q22kl = 1.0;
									for (; q22kl <= Math.floor((2.0 + k2jy) * J.TRAIL + .5); q22kl++) {
										double v2km = J.in2(Kit.c01(u2kg - (q22kl * 0.07)));
										Arr q473 = Arr.of(-1.0, 1.0);
										for (int i474 = 0; i474 < q473.size(); i474++) {
											double s22kn = q473.n(i474);
											Kit.mote(g2jv, Kit.lerp(home2ke.n(0.0), f2k9.n(0.0), v2km) + (s22kn * cs2k5), Kit.lerp(home2ke.n(1.0), 1.3, v2km) + (s22kn * cs2k5), Kit.lerp(home2ke.n(2.0), f2k9.n(1.0) + 0.35, v2km), 0.11 * (1.0 - (q22kl / (4.0 + k2jy))), Kit.hue(R2k1, 0.2 + (q22kl * 0.1)), 0.8, (Mat) null);
										}
									}
								}
							}
						}
						double dt2ko = t2jw - s02ka - FLY;
						double end2kp = (J.same(((String) (o2jz.get("stamp"))), "brand") ? 2.35 - s02ka - FLY : 0.45);
						if (dt2ko < 0.0) {
							continue;
						}
						Kit.burst(g2jv, f2k9.n(0.0), 1.3, f2k9.n(1.0) + 0.3, dt2ko, 0.25, 4.0 + (k2jy * 2.0), 0.5, 0.12, R2k1, id2kb, Double.NaN);
						if (dt2ko < end2kp + 0.3) {
							double q2kq = J.back(Kit.seg(dt2ko, 0.0, 0.12), 3.0);
							double out2kr = Kit.seg(dt2ko, end2kp, end2kp + 0.3);
							double sc2ks = (((J.same(((String) (o2jz.get("stamp"))), "brand") ? 1.1 : 1.6) * q2kq) * (1.0 + (out2kr * 0.8))) * S2k3;
							g2jv.push().t(f2k9.n(0.0), (J.same(((String) (o2jz.get("stamp"))), "spin") ? Kit.lerp(1.3, 0.06, J.in2(Kit.seg(dt2ko, 0.05, 0.3))) : 1.3), f2k9.n(1.0) + 0.42 + ((j2k8 % n02k4) * 0.02));
							if (J.same(((String) (o2jz.get("stamp"))), "spin")) {
								g2jv.rx(((-Kit.PI) / 2.0) * Kit.seg(dt2ko, 0.05, 0.3)).rz(dt2ko * 6.0);
							}
							g2jv.sc(sc2ks);
							Kit.rune(g2jv, id2kb, cs2k5 * 1.15, (j2k8 % 3.0 == 1.0 ? G2k2 : R2k1), 0.02 + (out2kr * 0.5), 1.0 - out2kr, Double.NaN);
							g2jv.d--;
						}
						if ((k2jy > 1.0 && dt2ko < 0.45)) {
							g2jv.push().t(f2k9.n(0.0), 1.3, f2k9.n(1.0) + 0.4).rx(Kit.PI / 2.0);
							Kit.hoop(g2jv, (0.3 + (J.out(dt2ko / 0.45) * 0.55)) * S2k3, 0.07, R2k1, dt2ko * 1.5, Kit.xc(1.0 - (dt2ko / 0.45)), J.obj("gap", (Object) (3.0), "spin", (Object) (dt2ko * 5.0), "step", (Object) (0.16)));
							g2jv.d--;
						}
					}
				}
				if (k2jy == 3.0) {
					double dt2kt = t2jw - s2k6 - FLY - 0.12;
					if ((dt2kt > 0.0 && dt2kt < 0.3)) {
						{
							double j2ku = 0.0;
							for (; j2ku < n02k4; j2ku++) {
								Arr a2kv = who(n2k7, j2ku, F2k0);
								Arr b2kw = who(n2k7, j2ku + 1.0, F2k0);
								Kit.glowRod(g2jv, Arr.of(a2kv.n(0.0), 1.35, a2kv.n(1.0) + 0.3), Arr.of(b2kw.n(0.0), 1.35, b2kw.n(1.0) + 0.3), 0.07, (J.t(j2ku % 2.0) ? G2k2 : R2k1), 0.1 + dt2kt, Kit.xc(1.0 - (dt2kt / 0.3)));
							}
						}
					}
				}
				return null;
			});
			if (J.same(((String) (o2jz.get("stamp"))), "brand")) {
				double dt2kx = t2jw - 2.35;
				F2k0.forEach((Fn) a476 -> {
				Arr f2ky = ((Arr) (J.arg(a476, 0)));
				double i2kz = J.dbl(a476, 1);
				Kit.burst(g2jv, f2ky.n(0.0), 1.3, f2ky.n(1.0) + 0.3, dt2kx, 0.4, 8.0 + (k2jy * 3.0), 0.9, 0.16, R2k1, i2kz * 13.0, Double.NaN);
				return null;
			});
			}
			double th2l0 = 0.0;
			double wr2l1 = 0.0;
			Arr q477 = SHOT;
			for (int i478 = 0; i478 < q477.size(); i478++) {
				double s2l2 = q477.n(i478);
				double q2l3 = t2jw - s2l2;
				if ((q2l3 > -0.27 && q2l3 < 0.0)) {
					wr2l1 = 1.0;
				}
				if ((q2l3 > -0.05 && q2l3 < 0.3)) {
					th2l0 = 1.0 - Kit.seg(q2l3, 0.08, 0.3);
				}
			}
			return null;
		}));
	}
}
