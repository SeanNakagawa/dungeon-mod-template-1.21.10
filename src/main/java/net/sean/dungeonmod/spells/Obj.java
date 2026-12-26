package net.sean.dungeonmod.spells;

/** A few named values. Names are few and always the same strings, so looking through them is quicker than a map. */
final class Obj {
	String[] keys = new String[8];
	Object[] values = new Object[8];
	int count;

	Object get(String key) {
		for (int i = 0; i < count; i++) {
			if (keys[i] == key) {
				return values[i];
			}
		}
		for (int i = 0; i < count; i++) {
			if (keys[i].equals(key)) {
				return values[i];
			}
		}
		return null;
	}

	double n(String key) {
		return J.num(get(key));
	}

	Obj put(String key, Object value) {
		for (int i = 0; i < count; i++) {
			if (keys[i].equals(key)) {
				values[i] = value;
				return this;
			}
		}
		if (count == keys.length) {
			keys = java.util.Arrays.copyOf(keys, count * 2);
			values = java.util.Arrays.copyOf(values, count * 2);
		}
		keys[count] = key;
		values[count++] = value;
		return this;
	}
}
