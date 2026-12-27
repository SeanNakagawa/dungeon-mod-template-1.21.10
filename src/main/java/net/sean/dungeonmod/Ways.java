package net.sean.dungeonmod;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.world.phys.Vec3;

/**
 * Where a move carries whoever does it, tick by tick, from data/dungeon-mod/ways.json. The feet in those moves are planted on the
 * floor, so the body has to go exactly this way or they'd slide.
 */
final class Ways {
	private static final Map<String, Map<String, float[]>> ALL = load();

	private Ways() {
	}

	private static Map<String, Map<String, float[]>> load() {
		try (Reader reader = new InputStreamReader(Ways.class.getResourceAsStream("/data/dungeon-mod/ways.json"), StandardCharsets.UTF_8)) {
			return new Gson().fromJson(reader, new TypeToken<Map<String, Map<String, float[]>>>() {
			}.getType());
		} catch (IOException problem) {
			throw new UncheckedIOException(problem);
		}
	}

	/** How far this move goes from this tick of it to the next, for a body that looks along yaw. */
	static Vec3 step(String look, String move, int tick, float yaw, double size) {
		float[] way = ALL.getOrDefault(look, Map.of()).get(move);
		if (way == null || tick < 0 || tick * 2 + 3 >= way.length) {
			return Vec3.ZERO;
		}
		double aside = (way[tick * 2 + 2] - way[tick * 2]) * size, ahead = -(way[tick * 2 + 3] - way[tick * 2 + 1]) * size, rad = Math.toRadians(yaw);
		return new Vec3(-Math.sin(rad) * ahead - Math.cos(rad) * aside, 0, Math.cos(rad) * ahead - Math.sin(rad) * aside);
	}
}
