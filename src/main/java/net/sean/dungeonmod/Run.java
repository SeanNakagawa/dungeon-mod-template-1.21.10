package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.google.gson.Gson;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

/** Everything that belongs to one run and is gone after it: who did what, what was sacrificed, what was found, and the clock. */
public final class Run {
	private static final Gson GSON = new Gson();

	/** What the results screen shows. */
	public static final class Results {
		public String rank = "C";
		public int score, seconds, floor, xp, essence, aether;
		public boolean won;
		public List<Score.Part> parts = new ArrayList<>();
		public Score.Facts facts = new Score.Facts();
		public List<Tally> players = new ArrayList<>();
		public Tally party = new Tally();
		public List<String> sacrifices = new ArrayList<>();
	}

	private static Run now;

	public final int floor;
	public final Score.Facts facts = new Score.Facts();
	private final Map<UUID, Tally> tallies = new LinkedHashMap<>();
	final List<Sacrifice> sacrifices = new ArrayList<>();
	/** Ticks since it started, and when it falls apart. */
	int ticks, limit;
	Results results;

	private Run(int floor) {
		this.floor = floor;
		facts.floor = floor;
		limit = Config.get().run.minutes * 60 * 20;
	}

	/** The one going on, or null. */
	public static Run now() {
		return now;
	}

	static void begin(int floor, List<ServerPlayer> players) {
		now = new Run(floor);
		now.facts.players = players.size();
		players.forEach(now::tally);
	}

	static void end() {
		now = null;
	}

	public Tally tally(ServerPlayer player) {
		return tallies.computeIfAbsent(player.getUUID(), id -> {
			Tally tally = new Tally();
			tally.id = id.toString();
			tally.name = player.getName().getString();
			return tally;
		});
	}

	public List<Sacrifice> sacrifices() {
		return sacrifices;
	}

	public static boolean made(String sacrifice) {
		return now != null && now.sacrifices.stream().anyMatch(one -> one.id().equals(sacrifice));
	}

	public int secondsLeft() {
		return Math.max(0, (limit - ticks) / 20);
	}

	// ---- Counting ----

	private static Tally of(ServerPlayer player) {
		return now == null || now.results != null || !Dungeon.isFighting(player) ? null : now.tally(player);
	}

	static void dealt(Hero hero, Mob mob, float damage) {
		Tally tally = of(hero.player);
		if (tally != null && damage > 0) {
			tally.damage += damage;
		}
	}

	static void killed(Hero hero, Mob mob) {
		Tally tally = of(hero.player);
		if (tally == null || !Dungeon.counts(mob)) {
			return;
		}
		tally.kills++;
		Foe foe = Foe.of(mob);
		if (foe != null && !foe.modifiers.isEmpty()) {
			tally.elites++;
		}
		if (Dungeon.isMini(mob)) {
			tally.minis++;
		}
	}

	/** amount is in shown health, and only what was missing. */
	static void healed(Hero from, ServerPlayer target, float amount) {
		Tally tally = of(from.player);
		if (tally != null && amount > 0) {
			if (target == from.player) {
				tally.healedSelf += amount;
			} else {
				tally.healed += amount;
			}
		}
	}

	static void fell(ServerPlayer player) {
		Tally tally = of(player);
		if (tally != null) {
			tally.downs++;
			now.facts.downs++;
		}
	}

	static void died(ServerPlayer player) {
		Tally tally = of(player);
		if (tally != null) {
			tally.deaths++;
			now.facts.deaths++;
		}
	}

	static void revived(ServerPlayer helper) {
		Tally tally = of(helper);
		if (tally != null) {
			tally.revives++;
			now.facts.revives++;
		}
	}

	// ---- The end ----

	/** Whoever read an archive this run. */
	final java.util.Set<UUID> read = new java.util.HashSet<>();

	void accept(Sacrifice card) {
		sacrifices.add(card);
		if (card.id().equals("times_price")) {
			limit = ticks + Math.round((limit - ticks) * Config.get().altars.timeLeft);
		}
	}

	/** Works out the rank and pays everyone. Only once per run. */
	Results finish(boolean won, List<ServerPlayer> players) {
		if (results != null) {
			return results;
		}
		facts.won = won;
		facts.minutes = ticks / 1200F;
		Tally party = new Tally();
		tallies.values().forEach(party::add);
		facts.healed = party.healed;
		facts.damage = party.damage;
		Config.Scoring config = Config.get().scoring;
		Score.Result score = Score.of(facts, config);
		Results out = new Results();
		out.rank = score.rank().name();
		out.score = score.score();
		out.parts = score.parts();
		out.seconds = ticks / 20;
		out.floor = floor;
		out.won = won;
		out.facts = facts;
		out.party = party;
		out.players = new ArrayList<>(tallies.values());
		out.sacrifices = sacrifices.stream().map(Sacrifice::name).toList();
		out.xp = Score.pay(config.xp, score.rank(), floor, config);
		float more = made("the_collector") ? Config.get().altars.essence : 1;
		out.essence = Math.round(Score.pay(config.essence, score.rank(), floor, config) * more);
		out.aether = Math.round(Score.pay(config.aether, score.rank(), floor, config) * more);
		results = out;
		for (ServerPlayer player : players) {
			Hero hero = Hero.of(player);
			hero.progress.essence += out.essence;
			hero.progress.aether += out.aether;
			hero.gainXp(out.xp);
			if (won) {
				Evolution.add(hero, "runs");
			}
			Evolution.settle(hero);
			hero.save();
		}
		return out;
	}

	/** Opens it on this player's screen. */
	static void show(ServerPlayer player, Results results) {
		Net.tell(player, "results", GSON.toJson(results));
	}

	/** The TAB board, for everyone in the dungeon world. Kept short, since it goes out twice a second. */
	static void board(List<ServerPlayer> players) {
		if (players.isEmpty()) {
			return;
		}
		List<Tally> rows = new ArrayList<>();
		for (ServerPlayer player : players) {
			Hero hero = Hero.of(player);
			Tally row = new Tally();
			row.id = player.getUUID().toString();
			row.name = player.getName().getString();
			if (now != null && now.tallies.containsKey(player.getUUID())) {
				row.add(now.tallies.get(player.getUUID()));
			}
			row.hero = hero.heroClass().id();
			row.level = hero.level();
			row.entity = player.getId();
			row.health = Math.round(player.getHealth() * Formulas.SHOWN);
			row.mostHealth = Math.round(player.getMaxHealth() * Formulas.SHOWN);
			row.mana = (int) hero.mana();
			row.mostMana = (int) hero.stats().get(Stat.MANA);
			row.ultimate = (int) hero.ultimate();
			row.damage = Math.round(row.damage);
			row.healed = Math.round(row.healed);
			row.healedSelf = Math.round(row.healedSelf);
			row.down = Downed.is(player);
			row.left = Downed.left(player);
			row.revive = Downed.revive(player);
			row.out = player.isSpectator();
			rows.add(row);
		}
		String text = GSON.toJson(rows);
		for (ServerPlayer player : players) {
			Hero hero = Hero.of(player);
			if (!text.equals(hero.sentBoard)) {
				hero.sentBoard = text;
				Net.tell(player, "board", text);
			}
		}
	}
}
