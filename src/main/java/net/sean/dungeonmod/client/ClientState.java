package net.sean.dungeonmod.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.sean.dungeonmod.Boon;
import net.sean.dungeonmod.BossFight;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Encounter;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Progress;
import net.sean.dungeonmod.Run;
import net.sean.dungeonmod.Sacrifice;
import net.sean.dungeonmod.Stat;
import net.sean.dungeonmod.Tally;

/** What the server last told us, plus the player's own display choices. */
public final class ClientState {
	public static final int PINS = 5;
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("dungeon-mod-stats.txt");

	static List<Integer> status = List.of();
	static List<Integer> chart = List.of(); // the map, as Net.Chart describes
	static Net.Sheet sheet = new Net.Sheet();
	static Progress progress = new Progress();
	static List<Boon> offer = List.of();
	/** Everyone in the dungeon world, for the TAB board and the party on the left. */
	static List<Tally> board = List.of();
	static Encounter.Shown room = new Encounter.Shown();
	static BossFight.Bar boss = new BossFight.Bar();
	/** What this run gave so far. */
	static List<Boon> boons = List.of();
	static List<Sacrifice> sacrifices = List.of();
	/** What's helping you right now, with when it ends. */
	static Map<String, Long> buffs = Map.of();
	/** The last results, to look at again while you're still there. */
	static Run.Results results;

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
		board = List.of();
		room = new Encounter.Shown();
		boss = new BossFight.Bar();
		boons = List.of();
		sacrifices = List.of();
		buffs = Map.of();
		results = null;
	}

	/** Ids of upgrades and, after a bar, of sacrifices. */
	static void readRun(String text) {
		String[] parts = text.split("\\|", -1);
		boons = java.util.Arrays.stream(parts[0].split(",")).map(Boon::byId).filter(java.util.Objects::nonNull).toList();
		sacrifices = parts.length < 2 ? List.of() : java.util.Arrays.stream(parts[1].split(",")).map(Sacrifice::byId).filter(java.util.Objects::nonNull).toList();
	}

	static void readBuffs(String text) {
		Map<String, Long> next = new java.util.LinkedHashMap<>();
		for (String one : text.split(",")) {
			String[] parts = one.split(":");
			if (parts.length == 2) {
				next.put(parts[0], net.minecraft.util.Util.getMillis() + Integer.parseInt(parts[1]) * 50L);
			}
		}
		buffs = next;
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
