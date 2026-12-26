package net.sean.dungeonmod.spells;

import java.util.Arrays;

/** A list. While it only holds numbers, they're kept as plain doubles. A missing number is NaN. */
final class Arr {
	double[] n;
	Object[] o;
	int count;

	Arr() {
		n = new double[4];
	}

	static Arr of(double... numbers) {
		Arr arr = new Arr();
		arr.n = numbers;
		arr.count = numbers.length;
		return arr;
	}

	static Arr of(Object one) {
		return all(one);
	}

	static Arr all(Object... things) {
		Arr arr = new Arr();
		arr.count = things.length;
		for (Object thing : things) {
			if (!(thing instanceof Double)) {
				arr.o = things;
				arr.n = null;
				return arr;
			}
		}
		arr.n = new double[Math.max(4, things.length)];
		for (int i = 0; i < things.length; i++) {
			arr.n[i] = (Double) things[i];
		}
		return arr;
	}

	double size() {
		return count;
	}

	double n(double at) {
		int i = (int) at;
		if (i < 0 || i >= count || i != at) {
			return Double.NaN;
		}
		return n != null ? n[i] : J.num(o[i]);
	}

	Object at(double at) {
		int i = (int) at;
		if (i < 0 || i >= count || i != at) {
			return null;
		}
		return n != null ? (Object) n[i] : o[i];
	}

	double push(Object... things) {
		for (Object thing : things) {
			set(count, thing);
		}
		return count;
	}

	void set(int i, Object thing) {
		if (n != null && !(thing instanceof Double)) {
			o = new Object[Math.max(4, n.length)];
			for (int j = 0; j < count; j++) {
				o[j] = n[j];
			}
			n = null;
		}
		if (n != null) {
			if (i >= n.length) {
				n = Arrays.copyOf(n, Math.max(4, Math.max(i + 1, n.length * 2)));
			}
			n[i] = (Double) thing;
		} else {
			if (i >= o.length) {
				o = Arrays.copyOf(o, Math.max(4, Math.max(i + 1, o.length * 2)));
			}
			o[i] = thing;
		}
		count = Math.max(count, i + 1);
	}

	Arr map(Fn f) {
		Object[] out = new Object[count];
		for (int i = 0; i < count; i++) {
			out[i] = f.call(at(i), (double) i, this);
		}
		return all(out);
	}

	Arr flatMap(Fn f) {
		return map(f).flat();
	}

	Arr flat() {
		Arr out = new Arr();
		for (int i = 0; i < count; i++) {
			if (at(i) instanceof Arr in) {
				for (int j = 0; j < in.count; j++) {
					out.push(in.at(j));
				}
			} else {
				out.push(at(i));
			}
		}
		return out;
	}

	Arr filter(Fn f) {
		Arr out = new Arr();
		for (int i = 0; i < count; i++) {
			if (J.t(f.call(at(i), (double) i, this))) {
				out.push(at(i));
			}
		}
		return out;
	}

	void forEach(Fn f) {
		for (int i = 0; i < count; i++) {
			f.call(at(i), (double) i, this);
		}
	}

	boolean some(Fn f) {
		for (int i = 0; i < count; i++) {
			if (J.t(f.call(at(i), (double) i, this))) {
				return true;
			}
		}
		return false;
	}

	boolean every(Fn f) {
		for (int i = 0; i < count; i++) {
			if (!J.t(f.call(at(i), (double) i, this))) {
				return false;
			}
		}
		return true;
	}

	Object find(Fn f) {
		for (int i = 0; i < count; i++) {
			if (J.t(f.call(at(i), (double) i, this))) {
				return at(i);
			}
		}
		return null;
	}

	Object reduce(Fn f, Object from) {
		Object now = from;
		for (int i = 0; i < count; i++) {
			now = f.call(now, at(i), (double) i, this);
		}
		return now;
	}

	Arr sort(Fn f) {
		Object[] all = new Object[count];
		for (int i = 0; i < count; i++) {
			all[i] = at(i);
		}
		Arrays.sort(all, (a, b) -> {
			double by = J.num(f.call(a, b));
			return by < 0 ? -1 : by > 0 ? 1 : 0;
		});
		for (int i = 0; i < count; i++) {
			set(i, all[i]);
		}
		return this;
	}

	Arr slice(double... range) {
		int from = range.length < 1 ? 0 : (int) range[0], to = range.length < 2 ? count : (int) range[1];
		from = from < 0 ? Math.max(0, count + from) : Math.min(count, from);
		to = to < 0 ? count + to : Math.min(count, to);
		Arr out = new Arr();
		for (int i = from; i < to; i++) {
			out.push(at(i));
		}
		return out;
	}

	/** Every place with what's there. */
	Arr entries() {
		return map(a -> Arr.all(a[1], a[0]));
	}

	Arr concat(Arr other) {
		return J.join(this, other);
	}

	double indexOf(Object thing) {
		for (int i = 0; i < count; i++) {
			if (J.eq(at(i), thing)) {
				return i;
			}
		}
		return -1;
	}

	boolean includes(Object thing) {
		return indexOf(thing) >= 0;
	}
}
