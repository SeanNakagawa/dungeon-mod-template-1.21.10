package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * What his magic does to the library while he works. He doesn't do any of this, and he doesn't know about it: the room minds being
 * taken apart, and the more of it is broken, the more it minds. Nothing in here hurts. It gets in the way, and it always shows first.
 */
final class Unrest {
	/** Pages first, because that's all there is while it's still quiet. */
	private static final List<String> LIGHT = List.of("loose_page", "loose_sheet", "loose_page", "loose_sheet", "loose_book", "loose_open"),
			ALL = List.of("loose_page", "loose_sheet", "loose_book", "loose_tome", "loose_open", "loose_candle", "loose_glass", "loose_book");
	/** For each quarter of the meter: how much is in the air, how often something new gets up, how fast it goes, and how often the room does something. */
	private static final int[] ALOFT = {8, 18, 30, 46}, LIFTS = {14, 7, 4, 2}, STIRS = {0, 130, 95, 65};
	private static final double[] SPEED = {0.045, 0.07, 0.12, 0.22};
	/** x, z and yaw. */
	private static final double[][] CHAIRS = {{-19, -5.4, 200}, {-13, 15.4, 0}, {-19, 11.6, 20}, {-5.5, -9, 150}, {19, -5.4, 160}, {13, 15.4, 0}, {19, 11.6, 340}, {5.5, -9, 210}};
	/** Nobody gets shoved around more often than this. */
	private static final int SPARED = 60, MOST_ON_FLOOR = 26;

	private enum Does { DRIFT, FLY, PULLED, FALL, LIE }

	private final Elias fight;
	private final List<Thing> things = new ArrayList<>();
	private final List<Chair> chairs = new ArrayList<>();
	private final List<Later> later = new ArrayList<>();
	private final Map<UUID, Integer> shoved = new HashMap<>();
	private int now, nextStir = 60, nextSurge, pulls;

	private record Later(int when, Runnable what) {
	}

	Unrest(Elias fight) {
		this.fight = fight;
		for (double[] chair : CHAIRS) {
			chairs.add(new Chair(Library.ROOM.at(chair[0], 0, chair[1]), (float) chair[2]));
		}
	}

	/** Which quarter of the meter this is, from 0 to 3. */
	static int quarter(double part) {
		return Math.max(0, Math.min(3, (int) (part * 4)));
	}

	private void after(int ticks, Runnable what) {
		later.add(new Later(now + ticks, what));
	}

	private double random() {
		return fight.random();
	}

	private ServerPlayer someone() {
		List<ServerPlayer> all = fight.upright();
		return all.isEmpty() ? null : all.get((int) (random() * all.size()));
	}

	// ---- Tick by tick ----

	/** part is how full the meter is. */
	void tick(double part) {
		int quarter = quarter(part);
		if (now % LIFTS[quarter] == 0 && things.stream().filter(thing -> thing.does == Does.DRIFT || thing.does == Does.PULLED).count() < ALOFT[quarter]) {
			lift(quarter);
		}
		if (quarter > 0 && now >= nextStir) {
			nextStir = now + STIRS[quarter] + (int) (random() * 30);
			stir(quarter);
		}
		if (quarter == 3 && now >= nextSurge) {
			nextSurge = now + 240;
			surge();
		}
		for (Thing thing : things) {
			thing.steer(quarter);
		}
		move();
	}

	/** Everything goes where it was going. Also while he turns around, when nothing new happens. */
	void move() {
		now++;
		for (Later one : List.copyOf(later)) {
			if (one.when <= now) {
				later.remove(one);
				one.what.run();
			}
		}
		things.removeIf(Thing::move);
		chairs.forEach(Chair::move);
		long lying = things.stream().filter(thing -> thing.does == Does.LIE).count();
		for (int i = 0; i < things.size() && lying > MOST_ON_FLOOR; i++) {
			if (things.get(i).does == Does.LIE) {
				things.remove(i--).body.discard();
				lying--;
			}
		}
	}

	/** He knows they're here now, so all of it comes down. */
	void drop() {
		later.clear();
		things.forEach(Thing::fall);
		chairs.forEach(Chair::stop);
	}

	/** Down on the floor already, for when nobody saw it fall. */
	void settle() {
		drop();
		for (int i = 0; i < 80 && things.stream().anyMatch(thing -> thing.does == Does.FALL); i++) {
			move();
		}
	}

	void clear() {
		later.clear();
		things.forEach(thing -> thing.body.discard());
		things.clear();
		chairs.forEach(chair -> chair.body.discard());
		chairs.clear();
	}

	/** Whoever is in the way loses a step. That's all it does. */
	private boolean stagger(ServerPlayer player, Vec3 push) {
		Hero hero = Hero.of(player);
		if (hero.isSafe() || now - shoved.getOrDefault(player.getUUID(), -SPARED) < SPARED) {
			return false;
		}
		shoved.put(player.getUUID(), now);
		hero.shoved(push.multiply(1, 0, 1).add(0, 0.14, 0));
		Status.put(player, Status.SLOW, 16, 1, 0, null);
		fight.sound(player.position(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.9, 0.7);
		return true;
	}

	// ---- What's in the air ----

	private final class Thing {
		final String look;
		final Actor body;
		Vec3 at, speed = Vec3.ZERO, goal;
		Does does;
		int since, turns, lasts;

		Thing(String look, Vec3 at, Does does) {
			this.look = look;
			this.at = at;
			this.does = does;
			goal = at.add(0, 1.4, 0);
			lasts = 220 + (int) (random() * 240);
			turns = 30;
			body = Actor.place(fight.level, look, at, (float) random() * 360, does == Does.FLY ? "tumble" : "float");
		}

		boolean isPaper() {
			return look.equals("loose_page") || look.equals("loose_sheet");
		}

		void does(Does next, String move) {
			does = next;
			since = 0;
			body.play(move);
		}

		/** Where it wants to go next. The fuller the meter, the sooner it changes its mind. */
		void steer(int quarter) {
			if (does == Does.PULLED) {
				Vec3 to = fight.at(0, 3.2, -21).subtract(at), side = new Vec3(-to.z, 0, to.x);
				speed = speed.add(to.normalize().scale(to.length() > 5 ? 0.028 : -0.01)).add(side.normalize().scale(0.012)).scale(0.95);
				return;
			}
			if (does != Does.DRIFT) {
				return;
			}
			if (quarter < 2 && since > lasts) { // it puts itself down again, while it still can
				does(Does.FALL, "float");
				return;
			}
			if (--turns <= 0 || goal.distanceTo(at) < 0.6) {
				turns = quarter == 3 ? 10 + (int) (random() * 25) : 50 + (int) (random() * 60);
				double far = quarter == 3 ? 9 : 5;
				ServerPlayer near = quarter > 1 && random() < 0.35 ? someone() : null; // more and more of it is where they are
				Vec3 to = (near == null || near.position().distanceTo(at) > 20 ? at : near.position()).add((random() - 0.5) * 2 * far, 0, (random() - 0.5) * 2 * far), kept = fight.keep(to);
				if (Library.ROOM.isFree(kept.x, kept.z, 0.5)) {
					goal = new Vec3(kept.x, kept.y + 1.3 + random() * (2 + quarter), kept.z);
				}
				if (quarter == 3) {
					String move = random() < 0.4 && !look.equals("loose_candle") ? "tumble" : "float";
					if (!body.move().equals(move)) {
						body.play(move);
					}
				}
			}
			Vec3 to = goal.subtract(at);
			double most = SPEED[quarter] * (isPaper() ? 1.2 : 1);
			speed = speed.add(to.normalize().scale(most * 0.12)).scale(0.92);
			if (speed.length() > most) {
				speed = speed.normalize().scale(most);
			}
		}

		/** Returns whether it's gone. */
		boolean move() {
			since++;
			if (does == Does.LIE) {
				return false;
			}
			if (does == Does.FALL) {
				speed = new Vec3(speed.x * 0.94, isPaper() ? -0.07 : Math.max(-0.7, speed.y - 0.035), speed.z * 0.94);
			} else if (does == Does.FLY) {
				speed = speed.add(0, -0.004, 0);
			}
			at = at.add(speed);
			double floor = Library.ROOM.floor(at.x, at.z) + 0.02;
			if (at.y <= floor) {
				at = new Vec3(at.x, floor, at.z);
				if (does == Does.FALL || does == Does.FLY) {
					lands();
				}
			} else if (does == Does.FLY && since > 8 && !Library.ROOM.isFree(at.x, at.z, 0.2) || since > 90 && does == Does.FLY) {
				Rite.burst(fight.level, at, 0, 10, 3, 0.7, 0.14, Rite.DUST, false, 0.2, 7, 0.3, 0.3);
				fight.sound(at, SoundEvents.CHISELED_BOOKSHELF_HIT, 1, 0.7);
				speed = speed.scale(-0.15);
				at = at.add(speed.scale(4));
				fall();
			}
			body.setPos(at.x, at.y, at.z);
			if (!isPaper() && (does == Does.FLY || speed.length() > 0.17 && does != Does.FALL)) {
				for (ServerPlayer player : fight.upright()) {
					if (player.getBoundingBox().inflate(0.35).contains(at.add(0, 0.2, 0)) && stagger(player, speed.normalize().scale(does == Does.FLY ? 0.5 : 0.35)) && does == Does.FLY) {
						Rite.burst(fight.level, at, 0, 8, 3, 0.6, 0.12, Rite.DUST, false, 0.2, 7, 0.2, 0.2);
						at = at.subtract(speed.normalize().scale(0.9)); // not in their face
						speed = speed.scale(-0.12);
						fall();
						break;
					}
				}
			}
			if (does != Does.FLY) { // it goes around their heads, so nobody ever has a book for a view
				for (ServerPlayer player : fight.upright()) {
					Vec3 off = at.subtract(player.getEyePosition());
					if (off.length() < 1.5) {
						at = at.add((off.length() < 0.05 ? new Vec3(0, 1, 0) : off.normalize()).scale(Math.min(0.35, 1.5 - off.length())));
						speed = speed.add(off.scale(0.04));
						body.setPos(at.x, at.y, at.z);
					}
				}
			}
			return false;
		}

		void fall() {
			if (does != Does.LIE && does != Does.FALL) {
				does(Does.FALL, isPaper() || look.equals("loose_candle") ? "float" : "tumble");
			}
		}

		private void lands() {
			speed = Vec3.ZERO;
			does(Does.LIE, "drop");
			if (!isPaper()) {
				fight.sound(at, look.equals("loose_glass") ? SoundEvents.COPPER_HIT : SoundEvents.CHISELED_BOOKSHELF_HIT, 0.5, 0.7 + random() * 0.4);
			}
		}
	}

	/** Something gets up: what lies around already, or a piece of what's on the shelves and the tables. */
	private void lift(int quarter) {
		List<Thing> lying = things.stream().filter(thing -> thing.does == Does.LIE && thing.since > 60).toList();
		if (!lying.isEmpty() && random() < 0.5) {
			Thing thing = lying.get((int) (random() * lying.size()));
			thing.goal = thing.at.add(0, 1.6 + random(), 0);
			thing.turns = 40;
			thing.does(Does.DRIFT, "float");
			return;
		}
		ServerPlayer player = someone();
		if (player == null) {
			return;
		}
		// Half of it where somebody is, so there's always something to see.
		List<Elias.Piece> from = fight.furniture().stream().filter(piece -> !piece.id.equals("ladder") && !piece.id.equals("jar")).toList(),
				close = from.stream().filter(piece -> piece.at().distanceTo(player.position()) < 17).toList();
		from = random() < 0.7 && !close.isEmpty() ? close : from;
		Elias.Piece piece = from.get((int) (random() * from.size()));
		String look = piece.id.equals("stand") ? "loose_candle" : piece.id.equals("orrery") ? "loose_glass" : piece.id.equals("shelf") ? LIGHT.get((int) (random() * LIGHT.size())) : (quarter == 0 ? LIGHT : ALL).get((int) (random() * (quarter == 0 ? LIGHT : ALL).size()));
		if (quarter == 0 && (look.equals("loose_candle") || look.equals("loose_glass"))) {
			look = "loose_page";
		}
		Vec3 at = piece.front().add((random() - 0.5) * 1.4, piece.id.equals("shelf") ? 0.6 + random() * 3.4 : 1.6, (random() - 0.5) * 1.4);
		Rite.motes(fight.level, null, at, 1.2, 0.4, 0.8, 5, 0.06, Rite.SKY);
		things.add(new Thing(look, at, Does.DRIFT));
	}

	// ---- What moves on its own ----

	private void stir(int quarter) {
		ServerPlayer player = someone();
		if (player == null) {
			return;
		}
		double roll = random();
		// Never more of the ladders than the meter is worth, so there's one left to be surprised by.
		if (roll < 0.22 && fight.fallenLadders() < quarter + 1 && topple(player) || roll < (quarter == 1 ? 0.7 : 0.5) && slide(player) || shake(player, quarter) || slide(player)) {
			return;
		}
		nextStir = now + 30;
	}

	private boolean topple(ServerPlayer player) {
		Elias.Piece ladder = fight.furniture().stream().filter(piece -> piece.id.equals("ladder") && piece.isWhole()).min(java.util.Comparator.comparingDouble(piece -> piece.at().distanceTo(player.position()))).orElse(null);
		if (ladder == null) {
			return false;
		}
		ladder.rattle();
		glow(ladder.front().add(0, 2, 0), 1.2, 0.8, 4);
		fight.sound(ladder.at(), SoundEvents.LADDER_STEP, 1.6, 0.6);
		after(24, () -> {
			if (!ladder.topples()) {
				return; // somebody was faster
			}
			Vec3 foot = ladder.at(), out = ladder.out();
			after(14, () -> {
				ladder.lies();
				Area under = Area.lane(foot.x, foot.z, Elias.yaw(Vec3.ZERO, out), 2, 10);
				for (ServerPlayer one : fight.upright()) {
					if (under.contains(one.getX(), one.getZ(), 0.3) && one.getY() < foot.y + 1.5) {
						Vec3 side = new Vec3(-out.z, 0, out.x);
						stagger(one, side.scale(one.position().subtract(foot).dot(side) < 0 ? -0.5 : 0.5));
					}
				}
			});
		});
		return true;
	}

	private void glow(Vec3 at, double seconds, double wide, double high) {
		Rite.motes(fight.level, null, at, seconds, wide, high, 16, 0.08, Rite.SKY);
	}

	/** A shelf shakes, and from the second half on it throws what's on it. */
	private boolean shake(ServerPlayer player, int quarter) {
		List<Elias.Piece> close = fight.furniture().stream().filter(piece -> piece.id.equals("shelf") && piece.isStanding()).sorted(java.util.Comparator.comparingDouble(piece -> piece.at().distanceTo(player.position()))).limit(4).toList();
		if (close.isEmpty()) {
			return false;
		}
		Elias.Piece shelf = close.get((int) (random() * close.size()));
		shelf.quake();
		glow(shelf.front(), 1.5, 1.8, 5);
		fight.sound(shelf.at(), SoundEvents.CHISELED_BOOKSHELF_HIT, 1.8, 0.5);
		after(10, () -> fight.sound(shelf.at(), SoundEvents.CHISELED_BOOKSHELF_HIT, 1.8, 0.6));
		fight.bits(shelf.front().add(0, 4, 0), Blocks.BOOKSHELF, 14, 1.2, 0.05);
		int many = quarter == 1 ? 2 : quarter == 2 ? 3 : 5;
		for (int i = 0; i < many; i++) {
			after(24 + i * 4, () -> {
				Vec3 at = shelf.front().add((random() - 0.5) * 2, 1.4 + random() * 2.6, (random() - 0.5) * 2);
				Thing book = new Thing(random() < 0.4 ? "loose_tome" : "loose_book", at, Does.FLY);
				if (quarter == 1) { // these only fall out
					book.speed = shelf.out().scale(0.1 + random() * 0.08);
					book.fall();
				} else {
					Vec3 to = player.isAlive() ? player.position().add(0, 1, 0).subtract(at) : shelf.out();
					if (to.dot(shelf.out()) < 0) { // they can't go through the wall behind it
						to = shelf.out().scale(8);
					}
					Vec3 way = Elias.way(Elias.yaw(Vec3.ZERO, to) + (random() - 0.5) * 34);
					book.speed = way.scale(0.5).add(0, Math.max(-0.12, Math.min(0.1, to.y / Math.max(6, to.horizontalDistance()) * 0.5 + 0.03)), 0);
				}
				things.add(book);
				fight.sound(at, SoundEvents.BOOK_PAGE_TURN, 1.6, 0.6);
			});
		}
		return true;
	}

	/** For a moment all of it goes to him. He doesn't look up from it. */
	private void surge() {
		Vec3 him = fight.at(0, 1, -21);
		int mine = ++pulls;
		Rite.send(fight.level, Rite.STREAM, null, him, 3.4, him.x, him.y, him.z, 15, 5, 70, Rite.SKY);
		fight.sound(him, SoundEvents.BREEZE_IDLE_AIR, 2.4, 0.5);
		after(16, () -> {
			for (Thing thing : things) {
				if (thing.does == Does.DRIFT || thing.does == Does.LIE && thing.since > 30) {
					thing.does(Does.PULLED, thing.look.equals("loose_candle") ? "float" : "tumble");
				}
			}
			chairs.forEach(chair -> chair.slide(fight.at(0, 0, -18), 5));
		});
		after(74, () -> {
			if (mine != pulls) {
				return;
			}
			fight.sound(him, SoundEvents.BREEZE_IDLE_AIR, 2, 0.9);
			for (Thing thing : things) {
				if (thing.does == Does.PULLED) { // and it lets go of all of it at once
					thing.speed = thing.at.subtract(him).multiply(1, 0, 1).normalize().scale(0.2).add(0, 0.05, 0);
					if (random() < 0.5) {
						thing.fall();
					} else {
						thing.goal = thing.at.add(thing.speed.scale(30));
						thing.turns = 30;
						thing.does(Does.DRIFT, "float");
					}
				}
			}
		});
	}

	// ---- Chairs ----

	private final class Chair {
		final Actor body;
		Vec3 at, way = Vec3.ZERO;
		double left;
		int waits;

		Chair(Vec3 at, float yaw) {
			this.at = at;
			body = Actor.place(fight.level, "loose_chair", at, yaw, "idle");
		}

		/** Toward there, as far as nothing is in the way. Returns whether it can. */
		boolean slide(Vec3 to, double most) {
			Vec3 path = to.subtract(at).multiply(1, 0, 1);
			if (left > 0 || path.length() < 1.5) {
				return false;
			}
			Vec3 on = path.normalize();
			double far = 0;
			while (far < most) {
				Vec3 next = at.add(on.scale(far + 0.5));
				if (!Library.ROOM.isFree(next.x, next.z, 0.6) || fight.keep(next).multiply(1, 0, 1).distanceTo(next.multiply(1, 0, 1)) > 0.1 || Library.ROOM.floor(next.x, next.z) != Library.ROOM.middle.y) {
					break;
				}
				far += 0.5;
			}
			if (far < 2) {
				return false;
			}
			way = on;
			left = far;
			waits = 20;
			body.play("rattle");
			glow(at, 1, 0.7, 2);
			for (double d = 1.5; d < far; d += 1.5) { // where it's going
				Rite.motes(fight.level, null, at.add(on.scale(d)), 1.2, 0.3, 0.5, 4, 0.06, Rite.SKY);
			}
			fight.sound(at, SoundEvents.WOOD_HIT, 1.2, 0.6);
			return true;
		}

		void move() {
			if (left <= 0) {
				return;
			}
			if (--waits > 0) {
				return;
			}
			if (waits == 0) {
				body.play("slide");
				fight.sound(at, SoundEvents.GRINDSTONE_USE, 0.5, 0.6);
			}
			double step = Math.min(left, Math.max(0.12, Math.min(0.5, left * 0.16)));
			left -= step;
			at = at.add(way.scale(step));
			body.setPos(at.x, at.y, at.z);
			for (ServerPlayer player : fight.upright()) {
				Vec3 off = player.position().subtract(at);
				if (off.horizontalDistance() < 1 && off.y < 2) { // it runs into them and stays there, not around them
					if (step > 0.2) {
						stagger(player, way.scale(0.55));
					}
					at = at.subtract(way.scale(1.2 - off.horizontalDistance()));
					body.setPos(at.x, at.y, at.z);
					stop();
					return;
				}
			}
			if (left <= 0.01) {
				stop();
			}
		}

		void stop() {
			if (left > 0) {
				left = 0;
				body.play("idle");
			}
		}
	}

	private boolean slide(ServerPlayer player) {
		for (Chair chair : chairs.stream().filter(one -> one.left <= 0 && one.at.distanceTo(player.position()) < 15).sorted(java.util.Comparator.comparingDouble(one -> one.at.distanceTo(player.position()))).toList()) {
			// Past them, not up to them.
			Vec3 to = player.position().add((random() - 0.5) * 2, 0, (random() - 0.5) * 2);
			if (chair.slide(to, Math.min(11, chair.at.distanceTo(to) + 3))) {
				return true;
			}
		}
		return false;
	}
}
