package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Assassin.Gust;
import net.sean.dungeonmod.Assassin.Trip;

/** The Assassin's deeper abilities and ultimates. What they share, like finding a way and the wind, is in Assassin. */
final class Assaults {
	static final String UPDRAFT = "updraft", REWIND = "rewind", VAULT = "velocity_vault", SONIC_BREAK = "sonic_break", PERFORATION = "perforation", CROSSCUT = "crosscut",
			AFTERSHOCK = "aftershock", WINDBREAK = "windbreak", CHAIN_REACTION = "chain_reaction", THOUSANDFOLD = "thousandfold_assault", NEGATIVE_ZONE = "negative_zone", INCISION = "terminal_incision";
	private static final int PALE = 0xDCE8F8, WHITE = 0xF4F8FF, SHUT = 0x8A8F9C;

	/** Where Rewind goes back to, and every step since. */
	private static final class Marker {
		final Vec3 at;
		final float health;
		final int until;
		final List<Vec3> way = new ArrayList<>();

		Marker(Vec3 at, float health, int until) {
			this.at = at;
			this.health = health;
			this.until = until;
			way.add(at);
		}
	}

	private record Later(int tick, Runnable action) {
	}

	/** A lane that keeps cutting for a while. */
	private record Zone(Area area, double y, Vec3 from, int until) {
	}

	private final Hero hero;
	private final Assassin body;
	private final List<Later> later = new ArrayList<>();
	private int now, slipUntil;
	private Marker marker;
	/** Velocity Vault: percent stored, or less than 0 while it isn't on. */
	private float stored = -1;
	private int storedUntil;
	private Vec3 home = Vec3.ZERO; // where Chain Reaction started, since everyone can be reached from there
	private boolean jumping;
	private Vec3 was = Vec3.ZERO;
	/** Terminal Incision: dashes made, or less than 0. */
	private int cuts = -1, waitingSince;
	private boolean wide;
	private final List<Zone> zones = new ArrayList<>();
	private Set<Mob> cutUp = new HashSet<>();
	private double zoneStrength;

	Assaults(Hero hero, Assassin body) {
		this.hero = hero;
		this.body = body;
	}

	private static Config.Assassin config() {
		return Config.get().assassin;
	}

	private void later(int ticks, Runnable action) {
		later.add(new Later(now + ticks, action));
	}

	static void abilities() {
		Abilities.add(Ability.of(UPDRAFT, "Updraft", "updraft", PALE, 0, 120, "Straight up, above the fight. Full Velocity: for half a second nothing can hurt you, and you flick aside from whatever would have.", hero -> hero.assassin.more.updraft()));
		Abilities.explain(UPDRAFT, null, "About 6 blocks up, and you steer on the way down", "No damage", "In the air, shots can still hit you");
		Abilities.add(Ability.of(REWIND, "Rewind", "rewind", PALE, 0, 0, "Leave a copy of yourself behind. Press again to race back to it, with exactly the health you had. It takes you back by itself after 6 seconds.", hero -> hero.assassin.more.rewind()));
		Abilities.explain(REWIND, null, "Exactly the same health, more or less than you have", "Only health comes back. Burns and curses stay", "It doesn't save you from a killing blow", "14 seconds of rest, once you're back");
		Abilities.add(Ability.of(VAULT, "Velocity Vault", "velocity_vault", PALE, 0, 0, "Move to store speed for up to 5 seconds, then jump to let it all go. Full Velocity: a burst where you jump, and a bigger one where you land.", hero -> hero.assassin.more.vault()));
		Abilities.explain(VAULT, null, "5 to 16 blocks, by how much you stored", "The burst grows with it too", "Press again to call it off", "12 seconds of rest. Half of it if you never jump");
		Abilities.add(Ability.of(SONIC_BREAK, "Sonic Break", "sonic_break", WHITE, 0, 130, "One hard burst straight through everyone in a line. Full Velocity: further and harder.", hero -> hero.assassin.more.sonicBreak()));
		Abilities.explain(SONIC_BREAK, null, "9 blocks, 13 at full Velocity", "Hits everyone in a 3 block wide line and throws them aside", "At a wall the shock still goes off in front of you");
		Abilities.add(Ability.of(CROSSCUT, "Crosscut", "crosscut", WHITE, 0, 200, "Zigzag up a lane, cutting everyone on every pass. Full Velocity: six passes instead of four.", hero -> hero.assassin.more.crosscut()));
		Abilities.explain(CROSSCUT, null, "Up to 15 blocks, 5 wide", "Each pass knocks them sideways, so they stay in the lane", "Narrower where there's less room");
		Abilities.add(Ability.of(WINDBREAK, "Windbreak", "windbreak", PALE, 0, 240, "Out and back again. Whoever is ahead is pushed away, and whoever is beside your path gets pulled into it. Full Velocity: stronger wind.", hero -> hero.assassin.more.windbreak()));
		Abilities.explain(WINDBREAK, null, "10 blocks out, then back to where you started", "Pulls from up to 5 blocks to each side", "Low damage, once each", "Big enemies only take the damage");
		Abilities.add(Ability.of(AFTERSHOCK, "Aftershock", "aftershock", PALE, 0, 180, "Rush past them and leave a line of pressed air. A moment later it snaps shut on everyone you passed. Full Velocity: longer and harder.", hero -> hero.assassin.more.aftershock()));
		Abilities.explain(AFTERSHOCK, null, "8 blocks, 12 at full Velocity", "Collapses after 0.8 seconds", "Hits everyone you passed unless they got 3 blocks away, and whoever else stands in it");
		Abilities.add(Ability.aimed(PERFORATION, "Perforation", "perforation", WHITE, 0, 240, Aim.Side.ENEMY, 14, "One enemy, from every side, in under a second. Full Velocity: nine hits instead of six.", (hero, target) -> hero.assassin.more.perforation((Mob) target)));
		Abilities.explain(PERFORATION, null, "Pick an enemy up to 14 blocks away", "Nothing can hurt you until it ends", "If it dies early you get half of the rest back");
		Abilities.add(Ability.ultimate(CHAIN_REACTION, "Chain Reaction", "chain_reaction", WHITE, "Seven strikes of three cuts, shared out between everyone close. The fewer there are, the more each one gets. Full Velocity: eight strikes of four.", hero -> hero.assassin.more.chainReaction()));
		Abilities.explain(CHAIN_REACTION, null, "Everyone within 12 blocks that you can reach", "Everyone gets one strike before anyone gets two", "Nothing can hurt you until it ends", "With nobody around it costs nothing");
		Abilities.add(Ability.ultimate(NEGATIVE_ZONE, "Negative Zone", "negative_zone", WHITE, "Shake until the air can't hold you, then leave a hole in it. Everyone is dragged to where you stood, and then it bursts. Full Velocity: a bigger bang.", hero -> hero.assassin.more.negativeZone()));
		Abilities.explain(NEGATIVE_ZONE, null, "1.2 seconds of charging, and you can be hit", "20 blocks the way you're looking", "Pulls from 9 blocks away, blasts 7 blocks wide");
		Abilities.add(new Ability(THOUSANDFOLD, "Thousandfold Assault", "One enemy, and more of you than anyone can count. Then only one of you, and one last strike on everyone in the circle. Full Velocity: more of you, and a harder end.",
				"thousandfold_assault", WHITE, 0, 0, true, hero -> {
				}, Aim.Side.ENEMY, 14, (hero, target) -> hero.assassin.more.thousandfold((Mob) target)));
		Abilities.explain(THOUSANDFOLD, null, "Pick an enemy up to 14 blocks away", "3 seconds, and nothing can hurt you", "Enemies within 5 blocks of it are caught in the storm", "The last strike is about 40% of it");
		Abilities.add(Ability.ultimate(INCISION, "Terminal Incision", "terminal_incision", WHITE, "Up to three cuts through the room, each one your choice. Turn to aim, left click to go. The lane behind you keeps cutting. Full Velocity: longer and wider.", hero -> hero.assassin.more.incision()));
		Abilities.explain(INCISION, null, "14 blocks long, 4 wide, and it cuts for 2 seconds", "Right click before the first one calls it off, for a quarter of the charge", "It ends if you wait 4 seconds", "You can be hit while you wait");
	}

	// ---- For the screen ----

	/** The ability that's in the middle of something, or null. */
	String active() {
		return cuts >= 0 ? INCISION : stored >= 0 ? VAULT : marker != null ? REWIND : null;
	}

	/** Percent of its time that's left. */
	int activeLeft() {
		return cuts >= 0 ? Math.max(0, Math.min(100, 100 - (now - waitingSince) * 100 / config().incisionWait)) : stored >= 0 ? (storedUntil - now) * 100 / config().vaultTicks : marker != null ? (marker.until - now) * 100 / config().rewindTicks : 0;
	}

	/** Percent of speed stored for the jump plus 1, or 0. */
	int shownStored() {
		return stored < 0 ? 0 : 1 + Math.round(stored);
	}

	// ---- Every tick ----

	void tick() {
		now++;
		for (Later next : List.copyOf(later)) {
			if (next.tick <= now && later.remove(next)) {
				next.action.run();
			}
		}
		ServerPlayer player = hero.player;
		if (Downed.is(player) || !player.isAlive()) { // a line that's already in the air still snaps shut
			marker = null;
			stored = -1;
		}
		if (marker != null) {
			marker.way.add(player.position());
			int left = marker.until - now;
			if (left % 20 == 0 && left > 0) {
				body.gust(Gust.STAND, 1, 24, PALE, marker.at, marker.at.add(0, 0, 1));
			}
			if (left < 40 && left > 0 && left % 4 == 0) {
				Net.line(hero.world(), 0, player.position().add(0, 0.9, 0), marker.at.add(0, 0.9, 0), 0.025, PALE, 4);
			}
			if (left <= 0 && !body.isBusy() && !Status.isHelpless(player)) {
				goBack();
			}
		}
		if (stored >= 0) {
			store();
		}
		if (cuts >= 0) {
			aimCut();
		}
		zones.removeIf(zone -> now > zone.until);
		if (!zones.isEmpty() && now % 4 == 0) {
			pulse();
		}
		was = player.position();
	}

	/** A new run. */
	void reset() {
		later.clear();
		zones.clear();
		marker = null;
		stored = -1;
		slipUntil = 0;
		endCuts();
	}

	/** Buttons that belong to something that's already going. Returns whether that was it. */
	boolean press(Slot slot) {
		if (cuts >= 0) {
			if (slot == Slot.PRIMARY) {
				cut();
			} else if (slot == Slot.SECONDARY && (cuts == 0 || config().cancelBetweenCuts)) {
				boolean first = cuts == 0;
				endCuts();
				if (first) {
					hero.refundUltimate(100 - config().cancelPrice);
				}
				hero.sound(SoundEvents.DISPENSER_FAIL, 0.6F, 1.1F);
				hero.hush(slot, 8);
			}
			return true;
		}
		if (slot != Slot.ABILITY_1 && slot != Slot.ABILITY_2) {
			return false;
		}
		String id = hero.equipped(slot) == null ? "" : hero.equipped(slot).id();
		if (marker != null && id.equals(REWIND)) {
			if (!body.isBusy()) {
				hero.hush(slot, 8);
				goBack();
			}
			return true;
		}
		if (stored >= 0 && id.equals(VAULT)) {
			hero.hush(slot, 8);
			fizzle();
			return true;
		}
		return false;
	}

	/** Why it can't go off, or null. */
	String problem(Ability ability) {
		return switch (ability.id()) {
			case SONIC_BREAK, CROSSCUT, WINDBREAK, AFTERSHOCK -> body.sweep(hero.player.position(), hero.ahead(), 2).distanceTo(hero.player.position()) < 1 ? "" : null;
			case UPDRAFT -> rise(1.5) < 1 ? "" : null;
			case CHAIN_REACTION -> targets().isEmpty() ? "Nobody close enough" : null;
			default -> null;
		};
	}

	// ---- Shared by the lanes ----

	private static float yaw(Vec3 way) {
		return (float) Math.toDegrees(Math.atan2(-way.x, way.z));
	}

	/** Everyone in a lane, with nothing solid in between. */
	private List<Mob> lane(Vec3 from, Vec3 way, double wide, double length) {
		return Spell.inside(hero.world(), Area.lane(from.x, from.z, yaw(way), wide, length), from.y).stream()
				.filter(mob -> !Brain.isUntouchable(mob) && !Grip.isHeld(mob) && body.sees(from, mob)).toList();
	}

	private static double along(Vec3 from, Vec3 way, Vec3 at) {
		return at.subtract(from).dot(way);
	}

	/** Which side of the line they're on, and how far: more than 0 is to the left of the way. */
	private static double beside(Vec3 from, Vec3 way, Vec3 at) {
		return at.subtract(from).dot(left(way));
	}

	private static Vec3 left(Vec3 way) {
		return new Vec3(way.z, 0, -way.x);
	}

	private static Vec3 push(Mob mob, Vec3 speed) {
		return Assassin.isHeavy(mob) ? null : speed;
	}

	// ---- Updraft ----

	private double rise(double most) {
		Vec3 from = hero.player.position();
		double up = 0;
		while (up + 0.2 <= most && body.fits(from.add(0, up + 0.2, 0))) {
			up += 0.2;
		}
		return up;
	}

	private void updraft() {
		boolean strong = body.isFull();
		Vec3 from = hero.player.position();
		double high = rise(config().updraftHeight);
		Vec3 top = from.add(0, high, 0);
		Trip up = body.new Trip();
		for (int i = 1; i <= 6; i++) {
			double t = 1 - Math.pow(1 - i / 6.0, 2);
			up.to(from.add(0, high * t, 0));
		}
		hero.play(Move.DASH);
		body.gust(Gust.RING, 2.6F, 9, PALE, from.add(0, 0.1, 0), from.add(0, 1.1, 0));
		body.gust(Gust.RISE, strong ? 2 : 1, 7, PALE, from, top);
		body.crack(from, strong, 1.05F);
		hero.sound(Sounds.WHOOSH, 0.7F, 1.35F);
		Abilities.groundBurst(hero.world(), from, 1.2, 18);
		body.boost();
		hero.noFallFor(80);
		if (strong) {
			hero.safeFor(config().updraftSafe);
			slipUntil = now + config().updraftSafe;
		}
		body.start(up);
	}

	/** Something would have hit them in Updraft's safe moment. They're aside and back before it lands. Only the picture moves. */
	void slip(DamageSource source) {
		if (now >= slipUntil || source.getEntity() == null) {
			return;
		}
		slipUntil = 0; // once is enough to see
		Vec3 at = hero.player.position(), side = left(hero.ahead()).scale(hero.player.getRandom().nextBoolean() ? 1.6 : -1.6);
		body.gust(Gust.TRAIL, 2, 2, WHITE, at, at.add(side.scale(0.5)), at.add(side));
		body.gust(Gust.TRAIL, 1, 3, PALE, at.add(side), at.add(side.scale(0.5)), at);
		hero.sound(Sounds.SNAP, 0.8F, 1.2F);
	}

	// ---- Rewind ----

	private void rewind() {
		ServerPlayer player = hero.player;
		marker = new Marker(player.position(), player.getHealth(), now + config().rewindTicks);
		body.gust(Gust.STAND, 1, 24, PALE, marker.at, marker.at.add(hero.ahead()));
		body.gust(Gust.RING, 1.2F, 8, PALE, marker.at.add(0, 0.1, 0), marker.at.add(0, 1.1, 0));
		hero.sound(Sounds.INHALE, 0.6F, 1.3F);
	}

	private void goBack() {
		Marker to = marker;
		marker = null;
		ServerPlayer player = hero.player;
		hero.cool(REWIND, config().rewindCooldown);
		Vec3 from = player.position(), spot = body.free(to.at);
		List<Vec3> way = spot == null ? null : body.clear(from, spot) ? List.of(from, from.lerp(spot, 0.5), spot) : retrace(to, from, spot);
		Runnable healed = () -> {
			player.setHealth(Math.max(1, Math.min(to.health, player.getMaxHealth())));
			hero.sound(Sounds.FULL_SPEED, 0.7F, 0.8F);
			body.gust(Gust.RING, 2, 8, WHITE, player.position().add(0, 0.1, 0), player.position().add(0, 1.1, 0));
		};
		if (way == null) { // shut in, or somewhere else altogether: the health at least
			healed.run();
			return;
		}
		double length = 0;
		for (int i = 1; i < way.size(); i++) {
			length += way.get(i).distanceTo(way.get(i - 1));
		}
		int ticks = Math.max(4, (int) Math.ceil(length / 5));
		hero.play(Move.DASH);
		body.trail(way, ticks, true);
		body.boost();
		Trip back = body.new Trip();
		for (int i = 1; i <= ticks; i++) {
			back.to(at(way, i / (double) ticks));
		}
		body.start(back.then(healed).cut(healed)); // stunned on the way: the health still counts
	}

	/** Back along their own footsteps, since those were free. null when there's a jump in them, like a door to another place. */
	private List<Vec3> retrace(Marker to, Vec3 from, Vec3 spot) {
		List<Vec3> way = new ArrayList<>();
		way.add(from);
		for (int i = to.way.size() - 1; i > 0; i--) {
			if (to.way.get(i).distanceTo(to.way.get(i - 1)) > 10) {
				return null;
			}
			if (to.way.get(i).distanceTo(way.getLast()) > 0.8) {
				way.add(to.way.get(i));
			}
		}
		// Shortcuts wherever there's a straight line.
		List<Vec3> tight = new ArrayList<>(List.of(way.getFirst()));
		way.add(spot);
		for (int i = 0; i < way.size() - 1; ) {
			int next = i + 1;
			for (int k = way.size() - 1; k > i + 1; k--) {
				if (body.clear(way.get(i), way.get(k))) {
					next = k;
					break;
				}
			}
			Vec3 up = new Vec3(0, 0.6, 0);
			if (!body.clear(way.get(i), way.get(next)) && !body.clear(way.get(i).add(up), way.get(next).add(up))) {
				return null; // a door has shut since
			}
			tight.add(way.get(next));
			i = next;
		}
		return tight;
	}

	/** Part of the way along, by length. */
	private static Vec3 at(List<Vec3> way, double part) {
		double length = 0;
		for (int i = 1; i < way.size(); i++) {
			length += way.get(i).distanceTo(way.get(i - 1));
		}
		double left = length * part;
		for (int i = 1; i < way.size(); i++) {
			double here = way.get(i).distanceTo(way.get(i - 1));
			if (left <= here) {
				return way.get(i - 1).lerp(way.get(i), here < 1e-6 ? 1 : left / here);
			}
			left -= here;
		}
		return way.getLast();
	}

	// ---- Velocity Vault ----

	private void vault() {
		stored = body.isFull() ? 30 : body.velocity() * 0.25F;
		storedUntil = now + config().vaultTicks;
		jumping = false;
		hero.sound(Sounds.HUM, 0.6F, 0.8F);
	}

	private void fizzle() {
		stored = -1;
		hero.cool(VAULT, config().vaultCooldown / 2);
		hero.sound(Sounds.WHOOSH, 0.5F, 0.6F);
	}

	private void store() {
		ServerPlayer player = hero.player;
		if (Status.isHelpless(player) || now >= storedUntil) {
			fizzle();
			return;
		}
		if (!body.isBusy()) {
			stored = (float) Math.min(100, stored + Math.min(1, Math.hypot(player.getX() - was.x, player.getZ() - was.z)) * config().vaultPerBlock);
		}
		if (now % 5 == 0) {
			Vec3 feet = player.position();
			body.gust(Gust.RING, 0.7F + stored / 130, 7, PALE, feet.add(0, 0.2 + stored / 250, 0), feet.add(0, 1.2, 0));
			List<Vec3> arc = arc(stored / 100);
			Vec3 land = arc.getLast();
			Net.mark(hero.world(), Area.circle(land.x, land.z, body.isFull() ? landing(stored / 100) : 1), land.y, 6, Net.OWN, false);
		}
		if (now % 24 == 0) {
			hero.sound(Sounds.HUM, 0.5F, 0.8F + stored / 170);
		}
		if (jumping && player.onGround() && !body.isBusy()) {
			launch();
		}
	}

	/** Space. In the air it waits for the ground. */
	void jump() {
		jumping = stored >= 0;
	}

	private double landing(double part) {
		return 3 + 1.5 * part;
	}

	/** Where the jump goes, tick by tick, sliding down whatever it bumps into. */
	private List<Vec3> arc(double part) {
		Vec3 at = hero.player.position(), way = hero.ahead();
		double far = config().vaultNear + (config().vaultFar - config().vaultNear) * part, high = 1.8 + 2.4 * part;
		int ticks = 9 + (int) Math.round(8 * part);
		double gravity = 8 * high / (ticks * ticks), up = gravity * ticks / 2;
		List<Vec3> arc = new ArrayList<>();
		for (int i = 0; i < ticks + 60; i++) {
			boolean down = false;
			for (int k = 0; k < 4; k++) {
				Vec3 on = at.add(way.scale(far / ticks / 4));
				if (i < ticks && body.fits(on)) {
					at = on;
				}
				Vec3 rise = at.add(0, up / 4, 0);
				if (body.fits(rise)) {
					at = rise;
				} else if (up <= 0) {
					down = true;
					break;
				} else {
					up = 0;
				}
			}
			up = Math.max(-1.6, up - gravity);
			arc.add(at);
			if (down) {
				break;
			}
		}
		return arc;
	}

	private void launch() {
		boolean strong = body.isFull();
		double part = stored / 100;
		stored = -1;
		hero.cool(VAULT, config().vaultCooldown);
		Vec3 from = hero.player.position();
		List<Vec3> arc = arc(part), shown = new ArrayList<>(List.of(from));
		shown.addAll(arc);
		hero.play(Move.DASH);
		body.trail(shown, arc.size(), true);
		body.gust(Gust.RING, strong ? 3.2F : 1.6F, 9, WHITE, from.add(0, 0.15, 0), from.add(0, 1.15, 0));
		Abilities.groundBurst(hero.world(), from, 1.4, 20);
		body.boost();
		hero.noFallFor(arc.size() + 30);
		if (strong) {
			burst(from, 3, config().vaultJump);
		}
		Trip jump = body.new Trip();
		arc.forEach(jump::to);
		body.start(jump.then(() -> {
			Vec3 land = arc.getLast();
			double radius = landing(part);
			hero.play(Move.LAND);
			body.gust(Gust.RING, (float) radius, 9, WHITE, land.add(0, 0.15, 0), land.add(0, 1.15, 0));
			Abilities.groundBurst(hero.world(), land, strong ? radius * 0.7 : 1, strong ? 40 : 14);
			hero.sound(strong ? Sounds.BOOM : Sounds.WHOOSH, strong ? 1 : 0.6F, 1);
			if (strong) {
				Net.crack(hero.world(), land, radius * 0.8, 50);
				burst(land, radius, config().vaultLand + config().vaultLandMore * part);
			}
		}));
	}

	private void burst(Vec3 at, double radius, double strength) {
		for (Mob mob : body.near(at, radius)) {
			if (body.sees(at, mob)) {
				Combat.hit(hero, mob, Hit.melee(strength).push(push(mob, Spell.away(at, mob).scale(0.6).add(0, 0.35, 0))));
			}
		}
	}

	// ---- Sonic Break ----

	private void sonicBreak() {
		boolean strong = body.isFull();
		Vec3 from = hero.player.position(), way = hero.ahead(), to = body.sweep(from, way, strong ? config().sonicFar : config().sonicNear);
		double length = Math.hypot(to.x - from.x, to.z - from.z);
		int ticks = 3;
		hero.play(Move.DASH);
		body.trail(List.of(from, from.lerp(to, 0.33), from.lerp(to, 0.66), to), ticks, true);
		for (int i = 0; i < (strong ? 3 : 2); i++) {
			Vec3 at = Assassin.body(from.lerp(to, 0.15 + i * 0.3));
			later(1 + i, () -> body.gust(Gust.CONE, strong ? 2.6F : 1.9F, 8, WHITE, at, at.add(way)));
		}
		hero.sound(Sounds.CRACK_FULL, 0.9F, strong ? 0.85F : 1.1F);
		body.boost();
		Trip next = body.new Trip().go(to, ticks);
		for (Mob mob : lane(from, way, 3, length + 1.8)) {
			int when = Math.max(1, Math.min(ticks, (int) Math.ceil(along(from, way, mob.position()) / Math.max(1, length) * ticks)));
			double side = beside(from, way, mob.position()) >= 0 ? 1 : -1;
			next.at(when, () -> {
				body.slash(mob, 1.4F);
				Combat.hit(hero, mob, Hit.melee(strong ? config().sonicFull : config().sonic).push(push(mob, left(way).scale(side * 0.62).add(way.scale(0.3)).add(0, 0.3, 0))));
			});
		}
		body.start(next);
	}

	// ---- Crosscut ----

	private void crosscut() {
		boolean strong = body.isFull();
		Vec3 from = hero.player.position(), way = hero.ahead(), left = left(way), to = body.sweep(from, way, config().crosscut);
		double length = Math.hypot(to.x - from.x, to.z - from.z);
		int passes = strong ? 6 : 4, ticks = 12;
		// The turns, as far out as there's room. They only show, and hit: the player goes straight up the middle.
		List<Vec3> turns = new ArrayList<>(List.of(from));
		for (int i = 0; i < passes - 1; i++) {
			Vec3 middle = from.lerp(to, (i + 0.75) / (passes - 0.25));
			turns.add(body.sweep(middle, left.scale(i % 2 == 0 ? 1 : -1), 2.4));
		}
		turns.add(to);
		List<Vec3> ribbon = new ArrayList<>();
		for (int i = 0; i < turns.size() - 1; i++) {
			for (int k = 0; k < 4; k++) {
				ribbon.add(turns.get(i).lerp(turns.get(i + 1), k / 4.0));
			}
		}
		ribbon.add(to);
		hero.play(Move.DASH);
		body.trail(ribbon, ticks, strong);
		body.gust(Gust.TURNS, strong ? 2 : 1, ticks, WHITE, turns.toArray(Vec3[]::new));
		body.boost();
		Trip next = body.new Trip().go(to, ticks);
		Set<Mob> done = new HashSet<>();
		for (int i = 0; i < passes; i++) {
			double begin = length * i / passes - 1.2, end = length * (i + 1) / passes + 1.2;
			double side = i % 2 == 0 ? 1 : -1;
			int nth = i;
			next.at(Math.max(1, (int) Math.round((i + 0.5) * ticks / passes)), () -> {
				hero.play(nth % 2 == 0 ? Move.CUT_LEFT : Move.CUT_RIGHT);
				hero.sound(Sounds.SNAP, 0.5F, 0.9F + nth * 0.1F);
				for (Mob mob : lane(from, way, 5, length + 1)) {
					double at = along(from, way, mob.position());
					if (at >= begin && at <= end) {
						body.slash(mob, 1.1F);
						Combat.hit(hero, mob, Assassin.many(strong ? config().crosscutFull : config().crosscutPass, done, mob).push(push(mob, left.scale(side * 0.28).add(0, 0.12, 0))));
					}
				}
			});
		}
		body.start(next);
	}

	// ---- Windbreak ----

	private void windbreak() {
		boolean strong = body.isFull();
		Vec3 from = hero.player.position(), way = hero.ahead(), left = left(way), to = body.sweep(from, way, config().windbreak);
		double length = Math.hypot(to.x - from.x, to.z - from.z);
		hero.play(Move.DASH);
		hero.sound(Sounds.INHALE, 0.7F, 1.4F);
		body.gust(Gust.BLUR, 0.7F, 6, PALE, from);
		body.boost();
		Trip next = body.new Trip().stay(6).then(() -> {
			body.trail(List.of(from, from.lerp(to, 0.5), to), 3, strong);
			for (int i = 1; i <= 3; i++) {
				Vec3 at = Assassin.body(from.lerp(to, i / 3.0));
				later(i - 1, () -> body.gust(Gust.CONE, strong ? 3 : 2.2F, 8, WHITE, at, at.add(way)));
			}
			body.gust(Gust.SIDES, strong ? 1.4F : 1, 9, PALE, from, to);
			for (Mob mob : lane(from, way, 10, length + 3)) {
				double off = beside(from, way, mob.position()), at = along(from, way, mob.position());
				Vec3 speed = Math.abs(off) < 1.5 ? way.scale(strong ? 1.25 : 1).add(0, 0.3, 0)
						: left.scale(-off * 0.3).add(way.scale(at > length ? -0.2 : 0)).add(0, 0.14, 0);
				Combat.hit(hero, mob, Hit.melee(strong ? config().windbreakFull : config().windbreakHit).push(push(mob, speed)));
			}
		}).go(to, 3).then(() -> {
			hero.play(Move.DASH);
			hero.soundAt(to, Sounds.INHALE, 0.8F, 0.8F);
			body.trail(List.of(to, to.lerp(from, 0.5), from), 3, strong);
		}).go(from, 3);
		body.start(next);
	}

	// ---- Aftershock ----

	private void aftershock() {
		boolean strong = body.isFull();
		Vec3 from = hero.player.position(), way = hero.ahead(), to = body.sweep(from, way, strong ? config().aftershockFar : config().aftershockNear);
		double length = Math.hypot(to.x - from.x, to.z - from.z);
		hero.play(Move.DASH);
		body.trail(List.of(from, from.lerp(to, 0.5), to), 3, strong);
		body.boost();
		List<Mob> marked = lane(from, way, 3.6, length);
		marked.forEach(mob -> body.gust(Gust.RING, 0.8F, 14, WHITE, mob.getBoundingBox().getCenter(), mob.getBoundingBox().getCenter().add(0, 1, 0)));
		int wait = config().aftershockTicks;
		body.gust(Gust.LINE, strong ? 1.5F : 1, wait, WHITE, from.add(0, 1, 0), to.add(0, 1, 0));
		later(Math.max(1, wait - 11), () -> hero.soundAt(from.lerp(to, 0.5), Sounds.INHALE, 0.7F, 1.5F));
		later(wait, () -> {
			Vec3 middle = from.lerp(to, 0.5);
			hero.soundAt(middle, Sounds.CLAP, 1, strong ? 0.85F : 1);
			body.gust(Gust.SNAP, strong ? 1.6F : 1.1F, 8, WHITE, from.add(0, 1, 0), to.add(0, 1, 0));
			Set<Mob> caught = new HashSet<>(lane(from, way, 3, length));
			marked.stream().filter(mob -> mob.isAlive() && Math.abs(beside(from, way, mob.position())) < 4.8 && along(from, way, mob.position()) > -3 && along(from, way, mob.position()) < length + 3).forEach(caught::add);
			for (Mob mob : caught) {
				Vec3 in = left(way).scale(-Math.signum(beside(from, way, mob.position())) * 0.25);
				body.slash(mob, 1.5F);
				Combat.hit(hero, mob, Hit.melee(strong ? config().aftershockFull : config().aftershock).push(push(mob, in.add(0, 0.25, 0))));
			}
		});
		body.start(body.new Trip().go(to, 3));
	}

	// ---- Perforation, and everything else that goes around someone ----

	/** A free spot around them on this side, or the closest side that has one. */
	private Vec3 around(Mob mob, double angle, double gap) {
		double far = mob.getBbWidth() / 2 + gap;
		for (int i = 0; i < 12; i++) {
			double a = angle + (i % 2 == 0 ? 1 : -1) * (i + 1) / 2 * Math.PI / 6;
			Vec3 spot = mob.position().add(-Math.sin(a) * far, 0, Math.cos(a) * far);
			for (double up : new double[] {0, 0.6, 1.1}) {
				if (body.fits(spot.add(0, up, 0)) && body.sees(spot.add(0, up, 0), mob)) {
					return spot.add(0, up, 0);
				}
			}
		}
		return null;
	}

	private void hop(Trip next, Vec3 to, int ticks, boolean strong) {
		Vec3 from = next.end();
		next.then(() -> body.gust(Gust.TRAIL, strong ? 2 : 1, ticks, PALE, from, from.lerp(to, 0.5), to)).go(to, ticks);
	}

	private void perforation(Mob mob) {
		boolean strong = body.isFull();
		int hits = strong ? 9 : 6;
		Vec3 home = hero.player.position(), first = body.beside(home, mob, 0.8);
		double angle = Math.toRadians(yaw(home.subtract(mob.position())));
		Trip next = body.new Trip().fixed(Arms.STORMING);
		hero.play(Move.DASH);
		body.trail(List.of(home, home.lerp(first, 0.5), first), 2, strong);
		body.boost();
		body.look(mob.getBoundingBox().getCenter().add(0, 0.6, 0), 6);
		next.go(first, Math.max(2, Assassin.legTicks(home, first)));
		Set<Mob> done = new HashSet<>();
		for (int i = 0; i < hits; i++) {
			boolean last = i == hits - 1;
			Vec3 spot = around(mob, angle + (i + 1) * Math.toRadians(140), 1.5);
			if (spot != null) {
				hop(next, spot, 2, strong);
			} else {
				next.stay(2);
			}
			int nth = i;
			next.then(() -> {
				if (!mob.isAlive() || Brain.isUntouchable(mob)) {
					hero.cool(PERFORATION, hero.cooldownLeft(Abilities.get(PERFORATION)) / 2);
					body.stopHere();
					return;
				}
				hero.play(last ? Move.CROSS : nth % 2 == 0 ? Move.CUT_RIGHT : Move.CUT_LEFT);
				body.slash(mob, last ? 2 : 1.3F);
				if (last) {
					hero.sound(Sounds.STRIKE, 0.6F, 1.2F);
				}
				Combat.hit(hero, mob, Assassin.many(last ? config().perforationLast : config().perforation, done, mob));
			});
		}
		Vec3 front = body.beside(home, mob, 1);
		if (front != null) {
			hop(next, front, 2, strong);
		}
		hero.safeFor(next.ticks() + 4);
		body.start(next);
	}

	// ---- Chain Reaction ----

	private List<Mob> targets() {
		Vec3 here = hero.player.position();
		return body.near(here, 12).stream().filter(mob -> body.beside(here, mob, 0.8) != null).sorted(Comparator.comparingDouble(mob -> mob.distanceToSqr(here))).toList();
	}

	private void chainReaction() {
		boolean strong = body.isFull();
		int strikes = strong ? 8 : 7;
		List<Mob> all = targets().stream().limit(strikes).toList();
		Map<Mob, Integer> left = share(all, strikes);
		body.boost();
		home = hero.player.position();
		hero.play(Move.DASH);
		body.crack(home, true, 1);
		Vec3 middle = Vec3.ZERO;
		for (Mob mob : all) {
			middle = middle.add(mob.getBoundingBox().getCenter().scale(1.0 / all.size()));
		}
		body.look(middle.add(0, 0.8, 0), 8);
		strike(left, strikes, strikes, strong ? 4 : 3, strong, null, new HashSet<>());
	}

	/** Everyone gets one before anyone gets two. What's left goes to those with the most health. */
	static Map<Mob, Integer> share(List<Mob> mobs, int strikes) {
		Map<Mob, Integer> left = new LinkedHashMap<>();
		if (mobs.isEmpty()) {
			return left;
		}
		mobs.forEach(mob -> left.put(mob, strikes / mobs.size()));
		mobs.stream().sorted(Comparator.comparingDouble(mob -> -mob.getHealth())).limit(strikes % mobs.size()).forEach(mob -> left.merge(mob, 1, Integer::sum));
		return left;
	}

	/** One strike of a few cuts, each from another side, and then the next one. */
	private void strike(Map<Mob, Integer> left, int togo, int all, int cuts, boolean strong, Mob before, Set<Mob> done) {
		// Whoever's gone leaves theirs to the ones with the fewest.
		int spare = 0;
		for (Mob mob : List.copyOf(left.keySet())) {
			if (!mob.isAlive() || Brain.isUntouchable(mob)) {
				spare += left.remove(mob);
			}
		}
		for (; spare > 0 && !left.isEmpty(); spare--) {
			left.merge(left.entrySet().stream().min(Map.Entry.comparingByValue()).orElseThrow().getKey(), 1, Integer::sum);
		}
		Vec3 here = body.end();
		Mob mob = left.keySet().stream().filter(one -> left.get(one) > 0).min(Comparator.<Mob>comparingInt(one -> done.contains(one) ? 1 : 0).thenComparingInt(one -> one == before ? 1 : 0)
				.thenComparingDouble(one -> one.distanceToSqr(here))).orElse(null);
		if (mob == null || togo <= 0) {
			if (togo > 0) {
				hero.refundUltimate(100F * togo / all);
			}
			if (body.isBusy()) {
				body.stopHere();
			}
			return;
		}
		left.merge(mob, -1, Integer::sum);
		Trip next = body.new Trip().fixed(Arms.STORMING).from(here);
		Vec3 first = body.beside(here, mob, 0.9);
		if (first == null && (first = body.beside(home, mob, 0.9)) != null) { // something solid in between: around it
			hop(next, home, 2, strong);
		}
		if (first == null) { // it went where they can't follow
			int theirs = left.remove(mob) + 1;
			left.keySet().stream().findFirst().ifPresent(other -> left.merge(other, theirs, Integer::sum));
			strike(left, togo, all, cuts, strong, before, done);
			return;
		}
		double angle = Math.toRadians(yaw(first.subtract(mob.position())));
		for (int i = 0; i < cuts; i++) {
			Vec3 spot = i == 0 ? first : around(mob, angle + i * Math.toRadians(130), 1.4);
			if (spot != null) {
				hop(next, spot, 2, strong);
			} else {
				next.stay(2);
			}
			int nth = i;
			next.then(() -> {
				if (mob.isAlive()) {
					if (nth == 0) {
						hero.soundAt(mob.position(), Sounds.SNAP, 0.6F, 0.8F + 0.09F * (all - togo));
					}
					hero.play(nth % 2 == 0 ? Move.CUT_RIGHT : Move.CUT_LEFT);
					body.slash(mob, 1.3F);
					Combat.hit(hero, mob, Assassin.many(config().chainReaction, done, mob).ultimate());
				}
			});
		}
		next.then(() -> strike(left, togo - 1, all, cuts, strong, mob, done));
		hero.safeFor(next.ticks() + 8);
		body.start(next);
	}

	// ---- Negative Zone ----

	private void negativeZone() {
		boolean strong = body.isFull();
		Vec3 from = hero.player.position();
		int charge = config().zoneCharge;
		hero.play(Move.RAGE);
		hero.sound(Sounds.HUM, 1, 1);
		body.gust(Gust.BLUR, 1, charge, PALE, from);
		body.gust(Gust.PULL, 4, charge, PALE, from, from.add(0, 1, 0));
		Trip wait = body.new Trip().fixed(Arms.FREE).stay(charge).cut(() -> hero.refundUltimate(50));
		for (int i = 0; i < charge; i += 3) {
			wait.at(i, () -> preview(from, 1.6, config().zoneDash, 4));
		}
		body.start(wait.then(() -> {
			Vec3 way = hero.ahead(), to = body.sweep(from, way, config().zoneDash);
			hero.play(Move.DASH);
			body.trail(List.of(from, from.lerp(to, 0.33), from.lerp(to, 0.66), to), 5, true);
			for (int i = 0; i < 4; i++) {
				Vec3 at = Assassin.body(from.lerp(to, i / 4.0));
				later(1 + i, () -> body.gust(Gust.CONE, 2.4F, 10, WHITE, at, at.add(way)));
			}
			hero.sound(Sounds.CRACK_FULL, 1, 0.75F);
			body.boost();
			hero.safeFor(8);
			collapse(from, strong);
			body.start(body.new Trip().fixed(Arms.FREE).go(to, 5));
		}));
	}

	private void collapse(Vec3 at, boolean strong) {
		body.gust(Gust.PULL, 9, 14, WHITE, at, at.add(0, 1, 0));
		hero.soundAt(at, Sounds.INHALE, 1, 0.7F);
		for (int i = 0; i < 12; i += 2) {
			later(1 + i, () -> {
				for (Mob mob : body.near(at, 9)) {
					Vec3 in = at.subtract(mob.position()).multiply(1, 0, 1);
					if (body.sees(at, mob)) {
						Assassin.shove(mob, in.length() < 0.6 ? Vec3.ZERO : in.scale(0.24).add(0, 0.02, 0));
					}
				}
			});
		}
		later(16, () -> { // after one still moment
			hero.soundAt(at, Sounds.BOOM, 1.2F, strong ? 0.75F : 0.9F);
			body.gust(Gust.RING, 7.5F, 11, WHITE, at.add(0, 0.2, 0), at.add(0, 1.2, 0));
			body.gust(Gust.RING, 5.5F, 13, PALE, at.add(0, 1.4, 0), at.add(0, 2.4, 0));
			body.gust(Gust.BURST, strong ? 8 : 7, 8, WHITE, at.add(0, 0.8, 0), at.add(0, 1.8, 0));
			Abilities.groundBurst(hero.world(), at, 2.5, 40);
			Net.crack(hero.world(), at, 4, 70);
			for (Mob mob : body.near(at, 7)) {
				if (body.sees(at, mob)) {
					Combat.hit(hero, mob, Hit.melee(strong ? config().zoneFull : config().zone).ultimate().push(push(mob, Spell.away(at, mob).scale(1.1).add(0, 0.5, 0))));
				}
			}
		});
	}

	/** Blue on the ground: where they'd go, or grey when there's no room. */
	private void preview(Vec3 from, double wide, double most, int ticks) {
		Vec3 way = hero.ahead();
		double length = body.sweep(from, way, most).distanceTo(from);
		Net.mark(hero.world(), Area.lane(from.x, from.z, yaw(way), wide, Math.max(1, length)), from.y, ticks, length < 1.5 ? SHUT : Net.OWN, false);
	}

	// ---- Thousandfold Assault ----

	/** What stays the same while one of them runs. */
	private record Storm(WeaponType type, int every, int hits, double strength, boolean strong, Set<Mob> done) {
	}

	private void thousandfold(Mob mob) {
		boolean strong = body.isFull();
		Vec3 from = hero.player.position(), first = body.beside(from, mob, 0.8);
		WeaponType type = Gear.held(hero.player).type();
		int every = type == WeaponType.HAMMER ? 6 : 3, hits = config().thousandTicks / every;
		hero.play(Move.DASH);
		body.trail(List.of(from, from.lerp(first, 0.5), first), 3, true);
		body.boost();
		hero.soundAt(mob.position(), Sounds.STORM, 1, 1);
		Storm storm = new Storm(type, every, hits, config().thousand * 20 / hits, strong, new HashSet<>());
		body.look(mob.getBoundingBox().getCenter().add(0, 0.8, 0), 8);
		Trip next = body.new Trip().fixed(Arms.STORMING).go(first, Math.max(2, Assassin.legTicks(from, first)));
		hero.safeFor(next.ticks() + 10);
		body.start(next.then(() -> storm(storm, mob, mob.position(), 0, 0)));
	}

	/** Twelve ticks of it at a time, so it follows the one in the middle. */
	private void storm(Storm storm, Mob mob, Vec3 before, int nth, int waited) {
		if (!mob.isAlive()) { // over early: whoever is closest gets the end
			Mob closest = body.near(before, 5).stream().min(Comparator.comparingDouble(one -> one.distanceToSqr(before))).orElse(mob);
			finish(closest, closest.isAlive() ? closest.position() : before, storm.type, storm.strong, storm.done, 0);
			return;
		}
		Vec3 here = body.end(), center = mob.position().distanceTo(before) < 6 ? mob.position() : before;
		Trip next = body.new Trip().fixed(Arms.STORMING).from(here);
		if (Brain.isUntouchable(mob) && waited < 40) {
			hero.safeFor(14);
			body.start(next.stay(5).then(() -> storm(storm, mob, center, nth, waited + 5)));
			return;
		}
		int part = Math.min(12 / storm.every, storm.hits - nth);
		body.look(center.add(0, mob.getBbHeight() / 2 + 0.8, 0), 8);
		body.gust(Gust.STORM, storm.strong ? 1.5F : 1, part * storm.every, PALE, center, center.add(5, 0, 0));
		double angle = Math.toRadians(yaw(here.subtract(center)));
		for (int i = 0; i < part; i++) {
			int count = nth + i;
			Vec3 spot = around(mob, angle + (i + 1) * Math.toRadians(137), 1.6 + count % 3 * 0.4);
			if (spot != null) {
				next.go(spot, 2).stay(storm.every - 2);
			} else {
				next.stay(storm.every);
			}
			next.then(() -> {
				hero.play(chops(storm.type) ? Move.OVERHEAD : count % 2 == 0 ? Move.CUT_RIGHT : Move.CUT_LEFT);
				if (mob.isAlive()) {
					Vec3 in = center.subtract(mob.position()).multiply(0.2, 0, 0.2);
					body.slash(mob, 1.4F);
					Combat.hit(hero, mob, Assassin.many(storm.strength, storm.done, mob).ultimate().push(push(mob, in)));
				}
				if (count % 3 == 2) {
					for (Mob other : body.near(center, 5)) {
						if (other != mob && body.sees(center, other)) {
							body.slash(other, 1.1F);
							Combat.hit(hero, other, Assassin.many(storm.strength, storm.done, other).ultimate());
						}
					}
				}
			});
		}
		boolean last = nth + part >= storm.hits;
		if (last) { // then only one of them, behind it, and a moment of nothing
			Vec3 behind = around(mob, angle + Math.PI, 1.6);
			if (behind != null) {
				next.go(behind, 2);
			}
			next.stay(5);
		}
		hero.safeFor(next.ticks() + 10);
		body.start(next.then(() -> {
			if (last) {
				finish(mob, center, storm.type, storm.strong, storm.done, 0);
			} else {
				storm(storm, mob, center, nth + part, waited);
			}
		}));
	}

	private static boolean chops(WeaponType type) {
		return type == WeaponType.HAMMER || type == WeaponType.AXE;
	}

	private void finish(Mob mob, Vec3 center, WeaponType type, boolean strong, Set<Mob> done, int waited) {
		if (mob.isAlive() && Brain.isUntouchable(mob) && waited < 40) { // a boss between phases: wait a little
			hero.safeFor(12);
			body.start(body.new Trip().fixed(Arms.STORMING).from(body.end()).stay(5).then(() -> finish(mob, center, type, strong, done, waited + 5)));
			return;
		}
		hero.play(switch (type) {
			case HAMMER, AXE -> Move.OVERHEAD;
			case SPEAR -> Move.THRUST;
			case LONGSWORD -> Move.CLEAVE_RIGHT;
			case HOOKS -> Move.CROSS;
			case CHAIN -> Move.SWEEP_RIGHT;
			default -> Move.LUNGE;
		});
		hero.soundAt(center, Sounds.STRIKE, 1.2F, strong ? 0.85F : 1);
		Vec3 middle = center.add(0, 1, 0);
		body.gust(Gust.RING, 5.5F, 10, WHITE, center.add(0, 0.2, 0), center.add(0, 1.2, 0));
		body.gust(Gust.SLASH, 5, 9, WHITE, middle, hero.ahead());
		body.gust(Gust.SLASH, 4, 9, WHITE, middle, hero.ahead());
		body.gust(Gust.BURST, 5, 7, WHITE, middle, middle.add(0, 1, 0));
		if (type == WeaponType.HAMMER) {
			Net.crack(hero.world(), center, 4, 60);
		}
		Set<Mob> hit = new HashSet<>(body.near(center, 5));
		if (mob.isAlive() && mob.position().distanceTo(center) < 9) {
			hit.add(mob);
		}
		for (Mob one : hit) {
			Combat.hit(hero, one, Assassin.many(strong ? config().thousandEndFull : config().thousandEnd, done, one).ultimate().push(push(one, Spell.away(center, one).scale(0.5).add(0, 0.3, 0))));
		}
		body.start(body.new Trip().fixed(Arms.STORMING).from(body.end()).stay(8)); // stand there for a moment
	}

	// ---- Terminal Incision ----

	private void incision() {
		cuts = 0;
		wide = body.isFull();
		cutUp = new HashSet<>();
		zoneStrength = wide ? config().incisionFull : config().incision;
		body.boost();
		await(hero.player.position());
	}

	private double incisionWide() {
		return wide ? 5 : 4;
	}

	private double incisionLong() {
		return wide ? config().incisionFar : config().incisionNear;
	}

	private void await(Vec3 at) {
		waitingSince = now;
		hero.play(Move.GUARD);
		hero.sound(Sounds.HUM, 0.9F, 0.8F + cuts * 0.2F);
		body.gust(Gust.BLUR, 1.1F, config().incisionWait, PALE, at);
		body.start(body.new Trip().fixed(Arms.STORMING).from(at).stay(config().incisionWait).cut(this::endCuts).then(this::endCuts));
	}

	private void aimCut() {
		if ((now - waitingSince) % 3 == 0 && body.isBusy()) {
			preview(body.end(), incisionWide(), incisionLong(), 4);
		}
		if (now - waitingSince == 26 || now - waitingSince == 52) {
			hero.sound(Sounds.HUM, 0.6F, 1 + cuts * 0.2F);
		}
	}

	private void cut() {
		if (now - waitingSince < config().incisionCharge) {
			return;
		}
		Vec3 from = body.end(), way = hero.ahead(), to = body.sweep(from, way, incisionLong());
		double length = Math.hypot(to.x - from.x, to.z - from.z);
		if (length < 1.5) {
			return; // the shape is grey: a wall right in front of them
		}
		cuts++;
		waitingSince = now + 3; // no more clicks until they're there
		body.gust(Gust.BLUR, 0, 0, PALE, from);
		hero.play(Move.DASH);
		body.trail(List.of(from, from.lerp(to, 0.33), from.lerp(to, 0.66), to), 3, true);
		hero.sound(Sounds.CRACK_FULL, 1, 0.8F + cuts * 0.08F);
		int ticks = config().incisionTicks;
		Area area = Area.lane(from.x, from.z, yaw(way), incisionWide(), length);
		zones.add(new Zone(area, from.y, from, now + ticks));
		Net.mark(hero.world(), area, from.y, ticks, Net.OWN, false);
		body.gust(Gust.CUTS, (float) incisionWide(), ticks, WHITE, from, to);
		hero.safeFor(5);
		body.start(body.new Trip().fixed(Arms.STORMING).from(from).go(to, 3).cut(this::endCuts).then(() -> {
			if (cuts >= 3) {
				endCuts();
			} else {
				await(to);
			}
		}));
	}

	private void endCuts() {
		if (cuts >= 0) {
			cuts = -1;
			hero.play(null);
			body.gust(Gust.BLUR, 0, 0, PALE, hero.player.position());
			if (body.isBusy()) {
				body.stopHere();
			}
		}
	}

	/** Zones can cross, but nobody takes more than one cut at a time. */
	private void pulse() {
		Set<Mob> inside = new HashSet<>();
		for (Zone zone : zones) {
			for (Mob mob : Spell.inside(hero.world(), zone.area, zone.y)) {
				if (!Brain.isUntouchable(mob) && body.sees(zone.from, mob)) {
					inside.add(mob);
				}
			}
		}
		for (Mob mob : inside) {
			body.slash(mob, 1.1F);
			Combat.hit(hero, mob, Assassin.many(zoneStrength, cutUp, mob).ultimate());
		}
	}
}
