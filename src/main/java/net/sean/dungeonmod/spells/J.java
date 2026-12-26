package net.sean.dungeonmod.spells;


/** The small rules of the language the looks were first written in, so they come out the same here. */
final class J {
	static final Obj EMPTY = new Obj();
	static final Arr WHITE = Arr.of(1.0, 1.0, 1.0), FOES = Arr.all(Arr.of(0, -1.6), Arr.of(-1.9, -2.6), Arr.of(2, -2.9), Arr.of(-.7, -4), Arr.of(1.3, -.3));
	static final Fn NOTHING = a -> null, E_out = a -> out(dbl(a, 0)), E_in = a -> in_(dbl(a, 0)), E_in2 = a -> in2(dbl(a, 0)), E_io = a -> io(dbl(a, 0)), E_back = a -> back(dbl(a, 0)), E_expo = a -> expo(dbl(a, 0));
	/** Sliders from the look test. 1 is as designed. AMOUNT and TRAIL thin a spell out. */
	static double SIZE = 1, AMOUNT = 1, CHUNK = 1, TRAIL = 1, VEIL = 1, EXTRA = 1, SPEED = 1, SZ = 1;
	static final String COLOR = null;
	/** Which of a basic attack's shots to draw, or -1 for all of them. */
	static int only = -1;
	/** The way something bounces around for real, instead of between the look test's walls. */
	static Obj flight;

	static final Arr HURT = Arr.of(1.2, .6, .55);
	private static java.util.Map<String, Obj> all;

	private J() {
	}

	/** Every spell by id. */
	static synchronized java.util.Map<String, Obj> spells() {
		if (all == null) {
			All.add();
			all = new java.util.LinkedHashMap<>();
			Kit.ABIL.forEach(a -> all.put((String) ((Obj) a[0]).get("id"), (Obj) a[0]));
		}
		return all;
	}

	static Obj spell(String id) {
		return spells().get(id);
	}

	static Object call(Object f, Object... a) {
		return ((Fn) f).call(a);
	}

	static Object arg(Object[] a, int i) {
		return i < a.length ? a[i] : null;
	}

	static double dbl(Object[] a, int i) {
		return i < a.length ? num(a[i]) : Double.NaN;
	}

	static double num(Object x) {
		return x instanceof Double d ? d : x instanceof Boolean b ? b ? 1 : 0 : Double.NaN;
	}

	static boolean bool(Object x) {
		return t(x);
	}

	/** Whether it counts as yes: not nothing, zero or an empty text. */
	static boolean t(Object x) {
		return x != null && (x instanceof Boolean b ? b : x instanceof Double d ? t(d.doubleValue()) : !(x instanceof String s) || !s.isEmpty());
	}

	static boolean t(double x) {
		return x != 0 && !Double.isNaN(x);
	}

	static boolean eq(Object a, Object b) {
		return a == b || a != null && a.equals(b);
	}

	static boolean same(String a, String b) {
		return a == b || a != null && a.equals(b);
	}

	static String str(double x) {
		return x == Math.rint(x) ? Long.toString((long) x) : Double.toString(x);
	}

	static String str(Object x) {
		if (x instanceof Arr arr) {
			StringBuilder all = new StringBuilder();
			for (int i = 0; i < arr.count; i++) {
				all.append(i == 0 ? "" : ",").append(str(arr.at(i)));
			}
			return all.toString();
		}
		return x instanceof Double d ? str(d.doubleValue()) : String.valueOf(x);
	}

	static String charAt(String s, double i) {
		return i >= 0 && i < s.length() ? s.substring((int) i, (int) i + 1).intern() : null;
	}

	static String slice(String s, double from) {
		return s.substring((int) from);
	}

	static String slice(String s, double from, double to) {
		return s.substring((int) from, (int) to);
	}

	static double length(Object x) {
		return x instanceof Arr arr ? arr.count : x instanceof String s ? s.length() : Double.NaN;
	}

	static Object get(Object from, String key) {
		return from instanceof Obj obj ? obj.get(key) : from instanceof Arr arr && key.equals("length") ? (Object) arr.size() : null;
	}

	static Object idx(Object from, Object key) {
		return from instanceof Arr arr ? arr.at(num(key)) : from instanceof String s ? charAt(s, num(key)) : from instanceof Obj obj ? obj.get(key instanceof Double d ? str(d) : (String) key) : null;
	}

	static Object set(Object in, Object key, Object value) {
		if (in instanceof Arr arr) {
			arr.set((int) num(key), value);
		} else {
			Obj obj = (Obj) in;
			if (obj.count > 200) { // only things that are remembered to save time grow like that
				obj.count = 0;
			}
			obj.put(key instanceof Double d ? str(d) : (String) key, value);
		}
		return value;
	}

	static Obj obj(Object... pairs) {
		Obj obj = new Obj();
		if (pairs.length > 16) {
			obj.keys = new String[pairs.length / 2];
			obj.values = new Object[pairs.length / 2];
		}
		for (int i = 0; i < pairs.length; i += 2) {
			obj.keys[obj.count] = pairs[i] instanceof Double d ? str(d) : (String) pairs[i];
			obj.values[obj.count++] = pairs[i + 1];
		}
		return obj;
	}

	static Obj merge(Obj... all) {
		Obj out = new Obj();
		for (Obj one : all) {
			for (int i = 0; one != null && i < one.count; i++) {
				out.put(one.keys[i], one.values[i]);
			}
		}
		return out;
	}

	static Arr join(Arr... all) {
		Arr out = new Arr();
		for (Arr one : all) {
			for (int i = 0; i < one.count; i++) {
				out.push(one.at(i));
			}
		}
		return out;
	}

	static Arr from(Object what, Fn f) {
		int count = (int) (what instanceof Arr arr ? arr.count : num(get(what, "length")));
		Object[] out = new Object[count];
		for (int i = 0; i < count; i++) {
			out[i] = f.call(what instanceof Arr arr ? arr.at(i) : null, (double) i);
		}
		return Arr.all(out);
	}

	static Arr fill(double count) {
		return Arr.all(new Object[(int) count]);
	}

	static Arr entries(Object of) {
		Obj obj = (Obj) of;
		Object[] out = new Object[obj.count];
		for (int i = 0; i < out.length; i++) {
			out[i] = Arr.all(obj.keys[i], obj.values[i]);
		}
		return Arr.all(out);
	}

	/** Goes through a basic attack's shots, or picks out the one that's being fired. */
	static void shots(Arr all, Fn f) {
		if (only >= 0) {
			f.call(all.at(only), (double) only);
		} else {
			all.forEach(f);
		}
	}

	static double max(Object... a) {
		double most = Double.NEGATIVE_INFINITY;
		for (Object one : a) {
			if (one instanceof Arr arr) {
				for (int i = 0; i < arr.count; i++) {
					most = Math.max(most, arr.n(i));
				}
			} else {
				most = Math.max(most, num(one));
			}
		}
		return most;
	}

	static double min(Object... a) {
		double least = Double.POSITIVE_INFINITY;
		for (Object one : a) {
			if (one instanceof Arr arr) {
				for (int i = 0; i < arr.count; i++) {
					least = Math.min(least, arr.n(i));
				}
			} else {
				least = Math.min(least, num(one));
			}
		}
		return least;
	}

	static double hypot(double x, double y) {
		return Math.sqrt(x * x + y * y);
	}

	static double hypot(double x, double y, double z) {
		return Math.sqrt(x * x + y * y + z * z);
	}

	static Look look(Arr color, double cover, double glow) {
		return new Look(cover, glow, color == null ? null : color.n, 0, 0, 0);
	}

	static Look look(Arr color, double cover, double glow, double flash, double u, double v) {
		return new Look(cover, glow, color == null ? null : color.n, flash, u, v);
	}

	static Look look(Object of) {
		if (!(of instanceof Obj o)) {
			return Look.NONE;
		}
		return new Look(o.n("c"), o.n("g"), o.get("k") instanceof Arr color ? color.n : null, o.n("w"), o.n("u"), o.n("v"));
	}

	/** The same number for the same seed on every computer. */
	static double rnd(double n) {
		double x = StrictMath.sin(n * 127.1 + 311.7) * 43758.5453;
		return x - Math.floor(x);
	}

	static double out(double x) {
		double y = 1 - x;
		return 1 - y * y * y;
	}

	static double in_(double x) {
		return x * x * x;
	}

	static double in2(double x) {
		return x * x;
	}

	static double io(double x) {
		return x * x * (3 - 2 * x);
	}

	static double back(double x) {
		return back(x, 1.9);
	}

	static double back(double x, double s) {
		double y = x - 1;
		return 1 + (s + 1) * y * y * y + s * y * y;
	}

	static double expo(double x) {
		return x >= 1 ? 1 : 1 - Math.pow(2, -10 * x);
	}
}
