package net.sean.dungeonmod.spells;

/** Written by a converter from the spell pack's look test, so it draws exactly the same. Change the look there, or by hand here. */
final class SwarmSong {
	static final double CZ = 5.6;
	static final Arr N = Arr.of(5.0, 9.0, 16.0, 30.0);
	static final double GO = 0.85;
	static final double AR = 1.45;
	static final double OFF = 3.3;

	private SwarmSong() {
	}

	static Arr C(double t12n) {
		return Arr.of(Math.sin(t12n * 1.3) * 0.4, 1.4 + (Math.sin(t12n * 2.1) * 0.2), Kit.AIM.n(1.0) + (Math.cos(t12n * 1.1) * 0.3));
	}

	static Arr where(double i12o, double n12p, double t12q, double k12r, Obj o12s, Arr F12t) {
		double a012u = (i12o / n12p) * Kit.TAU;
		double sp12v = J.rnd(i12o * 3.0 + 1.0);
		Arr home12w = Arr.of((Math.cos(a012u + (t12q * 5.0)) * (0.4 + (sp12v * 0.5))) * Kit.seg(t12q, 0.1 + (sp12v * 0.3), 0.6 + (sp12v * 0.3)), 1.7 + (Math.sin(t12q * 4.0 + i12o) * 0.45), CZ - 0.6 + (Math.sin(a012u + (t12q * 5.0)) * (0.4 + (sp12v * 0.5))));
		double T12x = t12q - (sp12v * 0.15);
		Arr c12y = C(t12q);
		double S12z = J.SZ;
		Arr w130 = Arr.of(Math.sin(t12q * 9.0 + (i12o * 2.7)) * 0.13, Math.sin(t12q * 11.0 + (i12o * 1.9)) * 0.13, Math.cos(t12q * 10.0 + (i12o * 3.1)) * 0.13);
		Object q131 = null;
		if (J.same(((String) (o12s.get("form"))), "ring")) {
			double r132 = (1.5 + (k12r * 0.4) + ((i12o % 2.0) * 0.3)) * S12z;
			double a133 = a012u + (t12q * 2.6);
			q131 = Arr.of(c12y.n(0.0) + (Math.cos(a133) * r132), 0.9 + ((i12o % 3.0) * 0.5) + (Math.sin(a133 * 2.0) * 0.3), Kit.AIM.n(1.0) - 0.3 + (Math.sin(a133) * r132));
		} else if (J.same(((String) (o12s.get("form"))), "arrow")) {
			double loop134 = (t12q - GO) * 1.15;
			double j135 = Math.ceil(i12o / 2.0);
			double sd136 = (J.t(i12o % 2.0) ? 1.0 : -1.0);
			double u137 = loop134 - (j135 * 0.035);
			double a138 = u137 * 2.6;
			double r139 = (2.1 + (k12r * 0.2)) * S12z;
			double px13a = Math.sin(a138) * r139;
			double pz13b = Kit.AIM.n(1.0) - 0.4 + ((Math.sin(a138 * 2.0) * r139) * 0.75);
			q131 = Arr.of(px13a + ((sd136 * j135) * 0.1), 1.3 + (Math.sin(u137 * 5.0) * 0.5) + (j135 * 0.02), pz13b + ((sd136 * j135) * 0.06));
		} else {
			Arr f13c = ((Arr) (F12t.at(i12o % F12t.size())));
			double a13d = a012u * 3.0 + ((t12q * (3.6 + (sp12v * 2.0))) * (J.t(i12o % 2.0) ? 1.0 : -1.0));
			double r13e = (0.55 + (sp12v * 0.5)) * S12z;
			q131 = Arr.of(f13c.n(0.0) + (Math.cos(a13d) * r13e), 1.2 + (Math.sin(t12q * 3.0 + (i12o * 1.7)) * 0.55), f13c.n(1.0) + (Math.sin(a13d) * r13e));
		}
		double st13f = (t12q * 0.9 + sp12v) % 1.0;
		Arr f13g = ((Arr) (F12t.at((i12o + Math.max(0.0, Math.floor(t12q * 0.9 + sp12v))) % F12t.size())));
		double d13h = (((t12q > AR && t12q < OFF) && st13f > 0.8) ? Math.sin(((st13f - 0.8) / 0.2) * Kit.PI) : 0.0);
		q131 = Arr.of(Kit.lerp(J.num(J.idx(q131, (Object) (0.0))), f13g.n(0.0), d13h), Kit.lerp(J.num(J.idx(q131, (Object) (1.0))), 1.2, d13h), Kit.lerp(J.num(J.idx(q131, (Object) (2.0))), f13g.n(1.0) + 0.2, d13h));
		double e13i = J.io(Kit.seg(T12x, GO, AR));
		double up13j = J.in2(Kit.seg(T12x, OFF, OFF + 0.9));
		double arc13k = Math.sin(e13i * Kit.PI) * 0.8;
		return Arr.of(Kit.lerp(home12w.n(0.0), J.num(J.idx(q131, (Object) (0.0))), e13i) + w130.n(0.0) + ((Math.cos(a012u) * up13j) * 2.0), Kit.lerp(home12w.n(1.0), J.num(J.idx(q131, (Object) (1.0))), e13i) + w130.n(1.0) + arc13k + (up13j * 4.0), Kit.lerp(home12w.n(2.0), J.num(J.idx(q131, (Object) (2.0))), e13i) + w130.n(2.0) + ((Math.sin(a012u) * up13j) * 2.0));
	}

	static void add() {
		Kit.ABIL.push(J.obj("id", "swarm-song", "slot", "Z", "dur", (Object) (4.5), "cz", (Object) CZ, "opts", Arr.all(J.obj("id", "kind", "label", "Creature", "list", Arr.all(Arr.all("bee", "Bees"), Arr.all("firefly", "Fireflies"), Arr.all("butterfly", "Butterflies"))), J.obj("id", "form", "label", "They fly as", "list", Arr.all(Arr.all("cloud", "A cloud"), Arr.all("ring", "A ring"), Arr.all("arrow", "An arrowhead")))), "hits", (Fn) a164 -> {
			double k13l = J.dbl(a164, 0);
			Arr F13m = ((Arr) (J.arg(a164, 1)));
			return F13m.map((Fn) a163 -> {
				Arr f13n = ((Arr) (J.arg(a163, 0)));
				double i13o = J.dbl(a163, 1);
				return ((k13l == 0.0 && i13o > 2.0) ? new Arr() : Arr.of(1.65 + (i13o * 0.11), 2.35 + (i13o * 0.09), 2.95 + (i13o * 0.07)));
			});
		}, "cast", (Fn) a169 -> {
			Cuboids g13p = ((Cuboids) (J.arg(a169, 0)));
			double t13q = J.dbl(a169, 1);
			Obj env13r = ((Obj) (J.arg(a169, 2)));
			double k13s = J.dbl(a169, 3);
			Obj o13t = ((Obj) (J.arg(a169, 4)));
			Arr F13u = ((Arr) (J.arg(a169, 5)));
			double n13v = Math.min(60.0, Kit.nn(N.n(k13s)));
			Arr R13w = Kit.pal((J.same(((String) (o13t.get("kind"))), "butterfly") ? "rose" : "gold"));
			double s13x = Kit.pick(k13s, Arr.of(1.05, 1.1, 1.1, 1.05)) * Kit.lerp(1.0, J.SZ, 0.4);
			double gone13y = 1.0 - Kit.seg(t13q, OFF + 0.4, OFF + 0.95);
			if (gone13y > 0.0) {
				{
					double i13z = 0.0;
					for (; i13z < n13v; i13z++) {
						double b140 = 0.08 + (J.rnd(i13z * 3.0 + 1.0) * 0.4);
						double q141 = J.back(Kit.seg(t13q, b140, b140 + 0.25));
						if (q141 <= 0.0) {
							continue;
						}
						Arr p142 = where(i13z, n13v, t13q, k13s, o13t, F13u);
						Arr v143 = where(i13z, n13v, t13q + 0.03, k13s, o13t, F13u);
						double yaw144 = Math.atan2(-(v143.n(0.0) - p142.n(0.0)), -(v143.n(2.0) - p142.n(2.0)));
						Kit.critter(g13p, ((String) (o13t.get("kind"))), p142, yaw144, s13x * q141, t13q, i13z, gone13y);
						double tr145 = Math.floor((k13s > 0.0 ? 3.0 + k13s : 1.0) * J.TRAIL + .5);
						{
							double j146 = 1.0;
							for (; j146 <= tr145; j146++) {
								Arr w147 = where(i13z, n13v, t13q - (j146 * 0.06), k13s, o13t, F13u);
								if (t13q - (j146 * 0.06) > b140) {
									Kit.mote(g13p, w147.n(0.0), w147.n(1.0), w147.n(2.0), 0.075 * (1.0 - (j146 / (tr145 + 2.0))), Kit.hue(R13w, 0.15 + ((j146 / tr145) * 0.5)), gone13y * (j146 > 2.0 ? 0.6 : 0.9), (Mat) null);
								}
							}
						}
					}
				}
			}
			if (((k13s == 3.0 && t13q > 0.5) && gone13y > 0.0)) {
				Fn Q14c = (Fn) a165 -> {
				double u148 = J.dbl(a165, 0);
				double e149 = J.io(Kit.seg(u148, GO, AR));
				double a14a = u148 * 1.7;
				double up14b = J.in2(Kit.seg(u148, OFF, OFF + 0.9));
				return Arr.of(Kit.lerp(0.0, Math.cos(a14a) * 1.4, e149), Kit.lerp(2.7, 2.6, e149) + (Math.sin(u148 * 3.0) * 0.25) + (up14b * 3.4), Kit.lerp(CZ - 0.8, Kit.AIM.n(1.0) + (Math.sin(a14a) * 1.2), e149));
			};
				Arr p14d = ((Arr) (J.call(Q14c, (Object) t13q)));
				Arr v14e = ((Arr) (J.call(Q14c, (Object) (t13q + 0.03))));
				Kit.critter(g13p, ((String) (o13t.get("kind"))), p14d, Math.atan2(-(v14e.n(0.0) - p14d.n(0.0)), -(v14e.n(2.0) - p14d.n(2.0))), (3.2 * J.back(Kit.seg(t13q, 0.5, 0.8))) * J.SZ, t13q * 0.55, 77.0, gone13y);
				{
					double i14f = 0.0;
					for (; i14f < 5.0; i14f++) {
						Kit.mote(g13p, p14d.n(0.0) + ((i14f - 2.0) * 0.11), p14d.n(1.0) + (0.42 * J.SZ) + (J.t(i14f % 2.0) ? 0.0 : 0.1), p14d.n(2.0) - 0.3, 0.11, Kit.hue(R13w, 0.05), gone13y, (Mat) null);
					}
				}
			}
			if (k13s > 0.0) {
				{
					double i14g = 0.0;
					for (; i14g < Kit.nn(6.0 + (k13s * 8.0)); i14g++) {
						Arr f14h = ((Arr) (F13u.at(i14g % F13u.size())));
						double s014i = 1.6 + (J.rnd(i14g) * 1.4);
						double q14j = t13q - s014i;
						double x14k = f14h.n(0.0) + Kit.rr(i14g, -0.7, 0.7);
						double z14l = f14h.n(1.0) + Kit.rr(i14g + 3.0, -0.7, 0.7);
						if ((q14j < 0.0 || q14j > 1.6)) {
							continue;
						}
						if (q14j < 0.35) {
							Kit.mote(g13p, x14k, 1.5 - ((q14j * q14j) * 12.0), z14l, 0.13, Kit.hue(R13w, 0.2), Double.NaN, (Mat) null);
						} else {
							g13p.b(Mat.of("mote"), Kit.snap(x14k, 8.0), 0.03, Kit.snap(z14l, 8.0), Kit.snap(0.16 + (k13s * 0.05), 8.0) * (1.0 - (Kit.seg(q14j, 1.2, 1.6) * 0.5)), 0.04, Kit.snap(0.16 + (k13s * 0.05), 8.0), J.look(Kit.hue(R13w, 0.25 + (J.rnd(i14g) * 0.3)), 1.0 - Kit.seg(q14j, 1.1, 1.6), 0.85));
						}
					}
				}
			}
			if (k13s == 3.0) {
				double q14m = Kit.sm(t13q, 1.5, 2.3, 3.2, 4.0);
				double r14n = (2.7 * J.SZ) * Math.sqrt(q14m);
				if (q14m > 0.0) {
					{
						double i14o = 0.0;
						for (; i14o < Kit.nn(130.0); i14o++) {
							double a14p = i14o * 2.4;
							double d14q = (2.7 * J.SZ) * Math.sqrt(J.rnd(i14o));
							if (d14q < r14n) {
								g13p.b(Mat.of("mote"), Kit.snap(Kit.AIM.n(0.0) + (Math.cos(a14p) * d14q), 4.0), 0.025, Kit.snap(Kit.AIM.n(1.0) + (Math.sin(a14p) * d14q), 4.0), 0.24, 0.03, 0.24, J.look(Kit.hue(R13w, 0.2 + (J.rnd(i14o + 3.0) * 0.35) + (Math.sin(t13q * 3.0 + i14o) * 0.06)), 0.75, 0.85));
							}
						}
					}
				}
			}
			Arr HH14r = ((Arr) (J.call(J.get(J.spell("swarm-song"), "hits"), (Object) k13s, F13u, o13t)));
			F13u.forEach((Fn) a168 -> {
				Arr f14s = ((Arr) (J.arg(a168, 0)));
				double i14t = J.dbl(a168, 1);
				((Arr) (HH14r.at(i14t))).forEach((Fn) a167 -> {
					double h14u = J.dbl(a167, 0);
					double j14v = J.dbl(a167, 1);
					Kit.burst(g13p, f14s.n(0.0), 1.2, f14s.n(1.0) + 0.25, t13q - h14u, 0.22, 4.0 + k13s, 0.4 + (k13s * 0.05), 0.1, R13w, i14t * 5.0 + j14v, Double.NaN);
					return null;
				});
				return null;
			});
			{
				double i14w = 0.0;
				for (; i14w < 3.0; i14w++) {
					double v14x = (t13q * 1.3 + (i14w / 3.0)) % 1.0;
					if (t13q < 2.8) {
						Kit.mote(g13p, 0.45 + (Math.sin(v14x * 7.0 + i14w) * 0.15), 2.4 + (v14x * 0.8), CZ - 1.2, 0.11 * (1.0 - v14x), Kit.hue(R13w, v14x * 0.7), Double.NaN, (Mat) null);
					}
				}
			}
			double go14y = Kit.seg(t13q, GO - 0.15, GO + 0.05);
			double rc14z = J.io(Kit.seg(t13q, 2.9, 3.4));
			return null;
		}));
	}
}
