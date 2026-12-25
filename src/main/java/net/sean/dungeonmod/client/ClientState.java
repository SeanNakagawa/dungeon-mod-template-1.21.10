package net.sean.dungeonmod.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.sean.dungeonmod.Boon;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Progress;
import net.sean.dungeonmod.Stat;

/** What the server last told us, plus the player's own display choices. */
public final class ClientState {
	public static final int PINS = 5;
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("dungeon-mod-stats.txt");

	static List<Integer> status = List.of();
	static List<Integer> chart = List.of(); // the map, as Net.Chart describes
	static Net.Sheet sheet = new Net.Sheet();
	static Progress progress = new Progress();
	static List<Boon> offer = List.of();

	/** The stats shown where the crafting grid was, in order. */
	static final List<Stat> pins = new ArrayList<>(List.of(Stat.MAX_HEALTH, Stat.DEFENSE, Stat.CRIT_CHANCE, Stat.CRIT_DAMAGE, Stat.LUCK));

	private ClientState() {
	}

	static int get(Net.Field field) {
		return field.ordinal() < status.size() ? status.get(field.ordinal()) : 0;
	}

	static float stat(Stat stat) {
		return sheet.total.getOrDefault(stat.id(), stat.base);
	}

	static void clear() {
		status = List.of();
		chart = List.of();
		offer = List.of();
	}

	static void readSheet(String text) {
		sheet = new Gson().fromJson(text, Net.Sheet.class);
	}

	static void readOffer(String text) {
		offer = text.isEmpty() ? List.of() : java.util.Arrays.stream(text.split(",")).map(Boon::byId).filter(java.util.Objects::nonNull).toList();
	}

	/** Pins or unpins a stat. The oldest one makes room when there are already five. */
	static void togglePin(Stat stat) {
		if (!pins.remove(stat)) {
			if (pins.size() >= PINS) {
				pins.removeFirst();
			}
			pins.add(stat);
		}
		try {
			Files.write(FILE, pins.stream().map(Stat::id).toList());
		} catch (IOException problem) {
			DungeonMod.LOGGER.warn("Couldn't save which stats to show", problem);
		}
	}

	static void loadPins() {
		if (!Files.exists(FILE)) {
			return;
		}
		try {
			List<Stat> saved = Files.readAllLines(FILE).stream().map(Stat::byId).filter(java.util.Objects::nonNull).distinct().limit(PINS).toList();
			pins.clear();
			pins.addAll(saved);
		} catch (IOException problem) {
			DungeonMod.LOGGER.warn("Couldn't read which stats to show", problem);
		}
	}
}
