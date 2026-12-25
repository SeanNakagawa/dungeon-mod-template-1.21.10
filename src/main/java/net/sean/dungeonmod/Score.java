package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns a run into a score out of 100 and a rank. Everything counts against what the dungeon really had in it, so there's
 * nothing to gain from farming. Weights and limits are in Config. Winning is always at least a C, and D and F are only for losing.
 */
public final class Score {
	public enum Rank {
		S(0xFFD35C), A(0x7BE07A), B(0x7FD4FF), C(0xE0D6E8), D(0xFF9A5A), F(0xE8402C);

		public final int color;

		Rank(int color) {
			this.color = color;
		}
	}

	/** Everything the score looks at. */
	public static final class Facts {
		public boolean won;
		public int floor = 1, players = 1;
		public float minutes;
		/** Parts of what there was, like rooms cleared out of rooms. */
		public int rooms, roomsMost, events, eventsMost, secrets, secretsMost, treasures, treasuresMost;
		public int kills, killsMost, elites, elitesMost, minis, minisMost;
		public int downs, deaths, revives;
		public float healed, damage;
	}

	public record Part(String name, float points, float most) {
	}

	public record Result(Rank rank, int score, List<Part> parts) {
	}

	private Score() {
	}

	private static float part(int done, int most) {
		return most <= 0 ? 1 : Math.min(1, done / (float) most);
	}

	private static float clamp(float value) {
		return Math.max(0, Math.min(1, value));
	}

	public static Result of(Facts facts, Config.Scoring config) {
		List<Part> parts = new ArrayList<>();
		// How far they got, and whether they did what was asked along the way.
		float completion = facts.won ? 0.8F + 0.2F * part(facts.events, facts.eventsMost) : 0.5F * part(facts.rooms, facts.roomsMost);
		parts.add(new Part("Completion", completion * config.completion, config.completion));
		float more = (facts.floor - 1) * config.minutesPerFloor, fast = config.fastMinutes + more, slow = config.slowMinutes + more;
		parts.add(new Part("Speed", facts.won ? clamp((slow - facts.minutes) / (slow - fast)) * config.speed : 0, config.speed));
		float explored = 0.45F * part(facts.rooms, facts.roomsMost) + 0.35F * part(facts.secrets, facts.secretsMost) + 0.2F * part(facts.treasures, facts.treasuresMost);
		parts.add(new Part("Exploration", explored * config.exploration, config.exploration));
		float combat = 0.5F * part(facts.kills, facts.killsMost) + 0.2F * part(facts.elites, facts.elitesMost) + 0.3F * part(facts.minis, facts.minisMost);
		parts.add(new Part("Combat", combat * config.combat, config.combat));
		// Getting someone back up makes up for half of it.
		float lost = (facts.downs * config.downCost + facts.deaths * config.deathCost - Math.min(facts.revives, facts.downs) * config.downCost / 2) / Math.max(1, facts.players);
		parts.add(new Part("Survival", clamp(1 - lost * 2) * config.survival * (facts.won ? 1 : 0.4F), config.survival));
		if (facts.players > 1) { // alone there's nobody to help, so it isn't counted at all
			float care = facts.downs == 0 ? 1 : part(facts.revives, facts.downs);
			float helped = clamp(facts.healed / Math.max(100, facts.damage * 0.03F));
			parts.add(new Part("Teamwork", (0.6F * care + 0.4F * Math.max(helped, facts.downs == 0 ? 0.6F : 0)) * config.teamwork, config.teamwork));
		}
		float points = 0, most = 0;
		for (Part part : parts) {
			points += part.points;
			most += part.most;
		}
		int score = Math.round(points / most * 100);
		Rank rank = facts.won ? score >= config.s ? Rank.S : score >= config.a ? Rank.A : score >= config.b ? Rank.B : Rank.C : score >= config.d ? Rank.D : Rank.F;
		return new Result(rank, score, parts);
	}

	/** What a rank pays on a floor. base is one of the numbers in Config. */
	public static int pay(float base, Rank rank, int floor, Config.Scoring config) {
		return Math.round(base * config.rank[rank.ordinal()] * (1 + (floor - 1) * config.moreEachFloor));
	}
}
