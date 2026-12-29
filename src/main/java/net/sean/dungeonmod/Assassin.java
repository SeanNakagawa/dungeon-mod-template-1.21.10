package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Berserker's speedster: Velocity, and moving along a path that's worked out before the first step. The server decides
 * where they go and who gets hit, their own game does the moving (Ride), and everyone's game draws the wind (client/Gusts).
 */
public final class Assassin {
	public static final String FLASHSTEP = "flashstep", RICOCHET = "ricochet", DEAD_STOP = "dead_stop", EYEWALL = "eyewall";
	private static final Set<String> OURS = Set.of(FLASHSTEP, RICOCHET, DEAD_STOP, EYEWALL, Assaults.UPDRAFT, Assaults.REWIND, Assaults.VAULT, Assaults.SONIC_BREAK, Assaults.PERFORATION, Assaults.CROSSCUT,
			Assaults.AFTERSHOCK, Assaults.WINDBREAK, Assaults.CHAIN_REACTION, Assaults.THOUSANDFOLD, Assaults.NEGATIVE_ZONE, Assaults.INCISION);
	/** The skill that turns the bar on, and the choice that opens the branch. */
	public static final String VELOCITY = "velocity", PATH = "assassin";

	private static final int PALE = 0xDCE8F8, WHITE = 0xF4F8FF;
	private static final AttachmentType<Integer> SHOWN = AttachmentRegistry.create(DungeonMod.id("velocity"),
			builder -> builder.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all()));

	/** Where they'll be after each tick, and what happens on the way. */
	final class Trip {
		private final List<Vec3> path = new ArrayList<>();
		private final Map<Integer, List<Runnable>> events = new HashMap<>();
		private Vec3 from = hero.player.position();
		private Vec3 last = from;
		private int at;
		private boolean fixed; // the bar doesn't move while this runs
		private int action = Arms.FREE;
		private Runnable cut = () -> {
		};

		/** Straight there. */
		Trip go(Vec3 to, int ticks) {
			Vec3 start = last;
			for (int i = 1; i <= ticks; i++) {
				path.add(start.lerp(to, i / (double) ticks));
			}
			last = to;
			return this;
		}

		Trip to(Vec3 point) {
			path.add(point);
			last = point;
			return this;
		}

		Trip stay(int ticks) {
			for (int i = 0; i < ticks; i++) {
				path.add(last);
			}
			return this;
		}

		/** Starts here instead of where the server last saw them, for one that follows another. */
		Trip from(Vec3 at) {
			from = last = at;
			return this;
		}

		/** The bar stands still, and this is what they show meanwhile. */
		Trip fixed(int action) {
			fixed = true;
			this.action = action;
			return this;
		}

		/** What happens instead of the rest if they're stopped. */
		Trip cut(Runnable what) {
			cut = what;
			return this;
		}

		Vec3 end() {
			return last;
		}

		/** After this many ticks. */
		Trip at(int tick, Runnable what) {
			events.computeIfAbsent(tick, key -> new ArrayList<>()).add(what);
			return this;
		}

		/** Once they're this far. */
		Trip then(Runnable what) {
			events.computeIfAbsent(path.size(), tick -> new ArrayList<>()).add(what);
			return this;
		}

		int ticks() {
			return path.size();
		}
	}

	private final Hero hero;
	final Assaults more;
	private int now;
	private float velocity;
	private boolean full, learned;
	private int movedAt = -99, struckAt = -99, boostedAt = -999, crackedAt = -99;
	private Vec3 was = Vec3.ZERO;
	private float steps = 4;
	private List<Vec3> bend; // the way Flashstep would go, worked out when the button is pressed
	private Trip trip;

	Assassin(Hero hero) {
		this.hero = hero;
		more = new Assaults(hero, this);
	}

	private static Config.Assassin config() {
		return Config.get().assassin;
	}

	public static void register() {
		// Loads the class, which registers the attachment.
	}

	/** Works on both sides, in steps of 5. */
	public static int shown(Player player) {
		return player.getAttachedOrElse(SHOWN, 0);
	}

	static void abilities() {
		Assaults.abilities();
		Abilities.add(Ability.of(FLASHSTEP, "Flashstep", "flashstep", PALE, 0, 0, "Dash the way you're moving, around whoever is in between. Holds up to 4 charges. Full Velocity: everyone you pass is nudged aside.", hero -> hero.assassin.flashstep()));
		Abilities.explain(FLASHSTEP, null, "7 blocks in a tenth of a second", "No damage", "One charge every 3 seconds, up to 4", "Goes through enemies only when there's no gap", "You can still be hit on the way");
		Abilities.add(Ability.aimed(RICOCHET, "Ricochet", "ricochet", PALE, 0, 160, Aim.Side.ENEMY, 12, "Bounce off one enemy to the next, then back to where you started. Full Velocity: one more enemy.", (hero, target) -> hero.assassin.ricochet(target)));
		Abilities.explain(RICOCHET, null, "Pick an enemy up to 12 blocks away, the next one is within 7 of it", "One hit on each", "Alone, it takes both hits", "If the way back is shut you stay with the last one");
		Abilities.add(Ability.aimed(DEAD_STOP, "Dead Stop", "dead_stop", PALE, 0, 140, Aim.Side.ENEMY, 12, "Race at an enemy and stop right in front of it. The air doesn't, and throws it back. Full Velocity: everyone in front is thrown as far.", (hero, target) -> hero.assassin.deadStop(target)));
		Abilities.explain(DEAD_STOP, null, "Pick an enemy up to 12 blocks away", "Throws it about 7 blocks, and whoever is behind it half as far", "Big enemies take the damage but don't move");
		Abilities.add(Ability.ultimate(EYEWALL, "Eyewall", "eyewall", WHITE, "Run around everyone so fast that you're the storm. The wind cuts and holds whoever is inside for 3 seconds. Full Velocity: a bigger circle that hits harder.", hero -> hero.assassin.eyewall()));
		Abilities.explain(EYEWALL, null, "5 blocks around where you stand, 7 at full Velocity", "Four hits a second, with a light pull to the middle", "Nothing can hurt you while you run", "You stop on the side you're looking at");
	}

	// ---- Velocity ----

	private boolean isOn() {
		Progress.Track track = hero.progress.track();
		return hero.heroClass() == HeroClass.BERSERKER && track.nodes.getOrDefault(VELOCITY, 0) > 0 && !track.off.contains(VELOCITY);
	}

	public float velocity() {
		return velocity;
	}

	/** Learned, and switched on. */
	public boolean isLearned() {
		return learned;
	}

	/** Whether abilities go off in their stronger version. */
	public boolean isFull() {
		return full;
	}

	/** What it adds to Move Speed, on top of the cap. */
	double speed() {
		return learned ? velocity / 100 * config().speed / 100 : 0;
	}

	/** For testing: whether something is moving them, percent stored for Velocity Vault, and how Chain Reaction shares its strikes. */
	public boolean isMoving() {
		return trip != null;
	}

	public int stored() {
		return more.shownStored() - 1;
	}

	public static List<Integer> shares(List<Mob> mobs, int strikes) {
		return List.copyOf(Assaults.share(mobs, strikes).values());
	}

	/** For testing. */
	public void set(float percent) {
		velocity = percent;
		measure();
	}

	/** Their weapon hit something, which keeps them going. */
	void landed() {
		struckAt = now;
	}

	void hurt() {
		if (!frozen()) {
			velocity = Math.max(0, velocity - config().lostWhenHit);
		}
	}

	/** A movement ability went off. */
	void boost() {
		if (learned && now - boostedAt >= config().boostRest) {
			boostedAt = now;
			velocity = Math.min(100, velocity + config().boost);
		}
	}

	private boolean frozen() {
		return trip != null && trip.fixed;
	}

	private void measure() {
		boolean before = full;
		full = learned && (velocity >= config().full || full && velocity >= config().leavesFull);
		if (full && !before && now > 1) {
			hero.sound(Sounds.FULL_SPEED, 0.6F, 1);
			gust(Gust.RING, 1, 8, PALE, body(hero.player.position()), body(hero.player.position()).add(0, 1, 0));
		}
	}

	private void run() {
		learned = isOn();
		Vec3 here = hero.player.position();
		double moved = Math.hypot(here.x - was.x, here.z - was.z);
		was = here;
		if (!learned) {
			velocity = 0;
		} else if (!frozen()) {
			if (moved > 0.11) {
				movedAt = now;
			}
			if (now - movedAt <= 2) {
				velocity = Math.min(100, velocity + config().gain / 20);
			} else if (Status.isHelpless(hero.player)) {
				velocity -= 300F / config().drainTicks;
			} else if (now - movedAt > config().grace && now - struckAt > config().grace) {
				velocity -= 100F / config().drainTicks;
			}
			velocity = Math.max(0, velocity);
		}
		measure();
		int shown = Math.round(velocity / 5) * 5;
		if (shown != shown(hero.player)) {
			if (shown == 0) {
				hero.player.removeAttached(SHOWN);
			} else {
				hero.player.setAttached(SHOWN, shown);
			}
		}
		if (now % 12 == 0 && velocity > 25 && now - movedAt <= 2) {
			hero.sound(Sounds.WIND, 0.04F + 0.2F * velocity / 100, 0.8F + 0.4F * velocity / 100);
		}
	}

	// ---- Every tick ----

	void tick() {
		now++;
		run();
		if (steps < 4) {
			steps = Math.min(4, steps + 1F / Formulas.cooldown(config().stepTicks, hero.stats()));
		}
		if (trip != null) {
			if (Status.isHelpless(hero.player) || Downed.is(hero.player) || !hero.player.isAlive()) {
				halt();
			} else {
				step();
			}
		}
		more.tick();
	}

	boolean isBusy() {
		return trip != null;
	}

	/** Where they are on their way right now. */
	Vec3 end() {
		return trip == null ? hero.player.position() : trip.at == 0 || trip.path.isEmpty() ? trip.from : trip.path.get(Math.min(trip.at, trip.path.size()) - 1);
	}

	/** Done early, right where they are. */
	void stopHere() {
		if (trip != null) {
			Vec3 here = end();
			trip.last = here;
			finish(trip);
			Net.tell(hero.player, "ride", "stop");
			hero.unbusy();
		}
	}

	private void step() {
		Trip now = trip;
		now.at++;
		fire(now);
		if (trip == now && now.at >= now.path.size()) {
			finish(now);
		}
	}

	private void fire(Trip now) {
		List<Runnable> due = now.events.remove(now.at);
		if (due != null) {
			due.forEach(Runnable::run);
		}
	}

	private void finish(Trip done) {
		trip = null;
		hero.arms.act(Arms.FREE);
		ServerPlayer player = hero.player;
		if (player.position().distanceTo(done.last) > 0.4) {
			Net.tell(player, "ride", "stop"); // stop first, or they'd drift on from there
			player.setDeltaMovement(Vec3.ZERO);
			player.teleportTo(done.last.x, done.last.y, done.last.z);
		}
		look(null, 0);
	}

	/** Stunned, down, or gone: it ends right here. */
	private void halt() {
		if (trip != null) {
			Trip old = trip;
			trip = null;
			old.cut.run();
			hero.arms.act(Arms.FREE);
			Net.tell(hero.player, "ride", "stop");
			look(null, 0);
			hero.unbusy();
		}
	}

	void start(Trip next) {
		trip = next;
		hero.busyFor(next.path.size());
		hero.noFallFor(next.path.size() + 20);
		if (next.action != Arms.FREE) {
			hero.arms.act(next.action);
		}
		StringBuilder way = new StringBuilder("path");
		for (Vec3 point : next.path) {
			way.append(String.format(java.util.Locale.ROOT, " %.3f %.3f %.3f", point.x, point.y, point.z));
		}
		Net.tell(hero.player, "ride", way.toString());
		fire(next);
	}

	void reset() {
		halt();
		more.reset();
		velocity = 0;
		full = false;
		steps = 4;
		boostedAt = -999;
	}

	// ---- What the buttons need to know ----

	static boolean isOurs(Ability ability) {
		return ability != null && OURS.contains(ability.id());
	}

	void refill() {
		steps = 4;
	}

	/** How long that rest is in all. */
	int rest(Ability ability) {
		return Math.max(1, Formulas.cooldown(config().stepTicks, hero.stats()));
	}

	int charges() {
		return (int) steps;
	}

	/** Ticks until it can be used, for abilities that don't simply rest, or -1. */
	int left(Ability ability) {
		if (ability.id().equals(FLASHSTEP)) {
			return steps >= 1 ? 0 : (int) Math.ceil((1 - steps) * Formulas.cooldown(config().stepTicks, hero.stats()));
		}
		return -1;
	}

	/** Why it can't go off right now even though it's ready, so that it costs nothing. null when it can. */
	String problem(Ability ability, LivingEntity target) {
		if (!isOurs(ability)) {
			return null;
		}
		if (trip != null) {
			return "";
		}
		if (target instanceof Mob mob && (Brain.isUntouchable(mob) || Grip.isHeld(mob))) {
			return "Nothing can touch it right now";
		}
		return switch (ability.id()) {
			case FLASHSTEP -> (bend = bend()) == null ? "" : null;
			case RICOCHET, DEAD_STOP, Assaults.PERFORATION, Assaults.THOUSANDFOLD -> beside(hero.player.position(), target, 0.8) == null ? "You can't reach it" : null;
			default -> more.problem(ability);
		};
	}

	// ---- Finding a way ----

	private AABB box(Vec3 at) {
		return hero.player.getBoundingBox().move(at.subtract(hero.player.position())).deflate(0.02);
	}

	boolean fits(Vec3 at) {
		return hero.world().noCollision(hero.player, box(at));
	}

	static Vec3 body(Vec3 feet) {
		return feet.add(0, 0.95, 0);
	}

	/** As far that way as there's room, a little at a time, up small steps. */
	Vec3 sweep(Vec3 from, Vec3 way, double far) {
		Vec3 at = from;
		int parts = Math.max(1, (int) Math.ceil(far / 0.2));
		for (int i = 0; i < parts; i++) {
			Vec3 next = at.add(way.scale(far / parts));
			if (!fits(next)) {
				next = next.add(0, 0.6, 0);
				if (!fits(next)) {
					break;
				}
			}
			at = next;
		}
		return at;
	}

	/** Whether the whole body fits all the way. */
	boolean clear(Vec3 from, Vec3 to) {
		int parts = Math.max(1, (int) Math.ceil(from.distanceTo(to) / 0.25));
		for (int i = 1; i <= parts; i++) {
			if (!fits(from.lerp(to, i / (double) parts))) {
				return false;
			}
		}
		return true;
	}

	/** This spot, or the closest free one within 2 blocks, or null. */
	Vec3 free(Vec3 at) {
		if (fits(at)) {
			return at;
		}
		for (double far = 0.5; far <= 2; far += 0.5) {
			for (int i = 0; i < 12; i++) {
				Vec3 spot = at.add(Math.sin(i * Math.PI / 6) * far, 0, Math.cos(i * Math.PI / 6) * far);
				if (fits(spot)) {
					return spot;
				}
			}
		}
		return null;
	}

	/** Where to stand next to someone, on the side they'd come from or else another one. gap is the room between the two. null when there's no way. */
	Vec3 beside(Vec3 from, LivingEntity mob, double gap) {
		Vec3 to = from.subtract(mob.position()).multiply(1, 0, 1);
		to = to.lengthSqr() < 0.01 ? hero.ahead().scale(-1) : to.normalize();
		double far = mob.getBbWidth() / 2 + 0.3 + gap;
		for (int turn : new int[] {0, 30, -30, 60, -60, 100, -100, 150, -150}) {
			Vec3 spot = mob.position().add(to.yRot((float) Math.toRadians(turn)).scale(far));
			for (double up : new double[] {0, 0.6, 1.1}) {
				if (clear(from.add(0, up, 0), spot.add(0, up, 0))) {
					return spot.add(0, up, 0);
				}
			}
		}
		return null;
	}

	boolean sees(Vec3 from, Mob mob) {
		return hero.world().clip(new ClipContext(body(from), mob.getBoundingBox().getCenter(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, hero.player)).getType() == HitResult.Type.MISS;
	}

	List<Mob> near(Vec3 center, double radius) {
		return Spell.around(hero.world(), center, radius).stream().filter(mob -> !Brain.isUntouchable(mob) && !Grip.isHeld(mob)).toList();
	}

	/** Big enemies stay where they are. */
	static boolean isHeavy(Mob mob) {
		return Brain.isSteady(mob) || Dungeon.isMini(mob);
	}

	static void shove(Mob mob, Vec3 speed) {
		double weight = 1 - mob.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
		if (!isHeavy(mob) && weight > 0) {
			mob.setDeltaMovement(speed.scale(weight));
			mob.needsSync = true;
		}
	}

	static int legTicks(Vec3 from, Vec3 to) {
		return Math.max(2, (int) Math.round(from.distanceTo(to) / 4.5));
	}

	// ---- Showing it ----

	/** What a Net.Gust shows. The rest of what it means is in client/Gusts. */
	public static final class Gust {
		/** TRAIL is afterimages and wind along the points. CONE is broken air, from the first point toward the second. RING spreads out around the first, flat against the second. SLASH is one cut. CIRCLE is wind around the first point. BLUR shakes them in place.
		 * PULL is air rushing in to the first point. STORM is far too many of them around it. RISE is a column of air. TURNS is the corners of a zigzag. SIDES is wind coming in to a line, LINE a line
		 * of pressed air and SNAP the same one shutting. BURST is a ball of broken air. CUTS is a lane that keeps cutting. */
		public static final int TRAIL = 0, CONE = 1, RING = 2, SLASH = 3, CIRCLE = 4, BLUR = 5, STAND = 6, PULL = 7, STORM = 8, CUTS = 9, STRAIN = 10, RISE = 11, TURNS = 12, SIDES = 13, LINE = 14, SNAP = 15, BURST = 16;

		private Gust() {
		}
	}

	void gust(int kind, float power, int ticks, int color, Vec3... points) {
		Net.gust(hero.player, new Net.Gust(hero.player.getId(), kind, hero.player.getRandom().nextInt(1 << 20), ticks, power, color, List.of(points)));
	}

	/** One leg of a dash: afterimages, wind, broken air and the sound of it. */
	void trail(List<Vec3> points, int ticks, boolean strong) {
		gust(Gust.TRAIL, strong ? 2 : 1, ticks, PALE, points.toArray(Vec3[]::new));
		Vec3 from = points.getFirst(), way = points.get(1).subtract(from);
		if (way.lengthSqr() > 0.01) {
			gust(Gust.CONE, strong ? 1.6F : 1, 7, WHITE, body(from), body(from).add(way.normalize()));
		}
		crack(from, strong, 1);
	}

	/** The first dash gets the whole crack. Ones right after it only snap. */
	void crack(Vec3 at, boolean strong, float pitch) {
		boolean soon = now - crackedAt < 8;
		crackedAt = now;
		float change = pitch * (0.95F + hero.player.getRandom().nextFloat() * 0.1F);
		if (soon) {
			hero.soundAt(at, Sounds.SNAP, 0.5F, change);
		} else {
			hero.soundAt(at, strong ? Sounds.CRACK_FULL : Sounds.CRACK, strong ? 0.9F : 0.7F, change);
		}
		hero.soundAt(at, Sounds.WHOOSH, 0.5F, change);
	}

	/** Their camera stays on this spot instead of following every dash. null gives it back. */
	void look(Vec3 at, double far) {
		Net.tell(hero.player, "calm", at == null ? "" : at.x + " " + at.y + " " + at.z + " " + far);
	}

	void slash(Mob mob, float size) {
		Vec3 at = mob.getBoundingBox().getCenter();
		gust(Gust.SLASH, size, 5, WHITE, at, at.subtract(hero.player.position()));
		hero.soundAt(at, Sounds.SLASH, 0.5F, 0.9F + hero.player.getRandom().nextFloat() * 0.3F);
	}

	/** One of many quick hits. Only the first on each enemy sets off what hits normally set off. */
	static Hit many(double strength, Set<Mob> done, Mob mob) {
		Hit hit = Hit.melee(strength).push(null);
		return done.add(mob) ? hit : hit.light();
	}

	// ---- Flashstep ----

	/** A line that bends around whoever is in the way, or null when there's no room to go anywhere. */
	private List<Vec3> bend() {
		Vec3 from = hero.player.position(), way = hero.heading(), side = new Vec3(-way.z, 0, way.x);
		List<Mob> mobs = near(from.add(way.scale(4)), 8);
		for (double far : new double[] {config().stepDistance, config().stepDistance + 1, config().stepDistance - 1, config().stepDistance - 2}) {
			Vec3 to = sweep(from, way, far);
			if (blocked(to, mobs) || to.distanceTo(from) < 1) {
				continue;
			}
			for (double bulge : new double[] {0, 1.1, 1.7, 2.4, 3.1}) {
				for (int which : new int[] {1, -1}) {
					List<Vec3> line = curve(from, to, side.scale(bulge * which));
					if (line.stream().skip(1).allMatch(point -> fits(point) && !blocked(point, mobs))) {
						return line;
					}
				}
			}
		}
		Vec3 to = sweep(from, way, config().stepDistance); // no gap: straight through
		return to.distanceTo(from) < 1 ? null : curve(from, to, Vec3.ZERO);
	}

	private static List<Vec3> curve(Vec3 from, Vec3 to, Vec3 out) {
		List<Vec3> line = new ArrayList<>();
		for (int i = 0; i <= 10; i++) {
			line.add(from.lerp(to, i / 10.0).add(out.scale(Math.sin(Math.PI * i / 10))));
		}
		return line;
	}

	private static boolean blocked(Vec3 at, List<Mob> mobs) {
		return mobs.stream().anyMatch(mob -> Math.abs(mob.getY() - at.y) < 2 && Math.hypot(mob.getX() - at.x, mob.getZ() - at.z) < mob.getBbWidth() / 2 + 0.45);
	}

	private void flashstep() {
		List<Vec3> line = bend;
		steps -= 1;
		boolean strong = full;
		hero.play(Move.DASH);
		trail(line, 2, strong);
		boost();
		Trip next = new Trip().to(line.get(5)).to(line.get(10));
		if (strong) {
			next.then(() -> {
				Vec3 way = line.get(10).subtract(line.get(0)).normalize();
				Set<Mob> pushed = new HashSet<>();
				for (Vec3 point : line) {
					for (Mob mob : near(point, point == line.get(10) ? 2.2 : 1.5)) {
						if (pushed.add(mob)) {
							shove(mob, Spell.away(point, mob).add(way.scale(0.4)).normalize().scale(0.45).add(0, 0.18, 0));
						}
					}
				}
			});
		}
		start(next);
	}

	// ---- Ricochet ----

	private void ricochet(LivingEntity first) {
		boolean strong = full;
		int most = strong ? 3 : 2;
		Vec3 home = hero.player.position(), at = home;
		List<Mob> hit = new ArrayList<>();
		Trip next = new Trip();
		Mob mob = (Mob) first;
		hero.play(Move.DASH);
		boost();
		gust(Gust.STAND, 1, 20, PALE, home, home.add(hero.ahead()));
		for (int i = 0; i < most && mob != null; i++) {
			Vec3 stop = beside(at, mob, 0.8);
			if (stop == null) {
				break;
			}
			at = bounce(next, at, stop, mob, strong, i);
			hit.add(mob);
			Vec3 here = at;
			Mob last = mob;
			mob = near(last.position(), 7).stream().filter(other -> !hit.contains(other) && beside(here, other, 0.8) != null)
					.min(Comparator.comparingDouble(other -> other.distanceToSqr(last))).orElse(null);
		}
		if (hit.size() == 1) { // nobody else around, so once more from the other side
			Mob only = hit.getFirst();
			Vec3 past = only.position().add(only.position().subtract(at).multiply(1, 0, 1).normalize().scale(only.getBbWidth() / 2 + 1.1));
			bounce(next, at, clear(at, past) ? past : at, only, strong, 1);
			at = next.last;
		}
		Vec3 back = clear(at, home) ? home : clear(at.add(0, 0.6, 0), home.add(0, 0.6, 0)) ? home : null;
		if (back != null) {
			Vec3 from = at;
			int ticks = legTicks(from, back);
			next.then(() -> trail(List.of(from, from.lerp(back, 0.5), back), ticks, strong)).go(back, ticks);
		}
		start(next);
	}

	private Vec3 bounce(Trip next, Vec3 from, Vec3 stop, Mob mob, boolean strong, int nth) {
		int ticks = legTicks(from, stop);
		next.then(() -> {
			hero.play(Move.DASH);
			trail(List.of(from, from.lerp(stop, 0.5), stop), ticks, strong);
			crackedAt = -99; // every bounce cracks
		}).go(stop, ticks).then(() -> {
			if (mob.isAlive() && mob.position().distanceTo(stop) < 5) {
				hero.play(nth % 2 == 0 ? Move.CUT_RIGHT : Move.CUT_LEFT);
				slash(mob, 1.3F);
				Combat.hit(hero, mob, Hit.melee(config().ricochet).push(mob.position().subtract(stop).normalize().scale(0.2).add(0, 0.1, 0)));
			}
		}).stay(1);
		return stop;
	}

	// ---- Dead Stop ----

	private void deadStop(LivingEntity target) {
		boolean strong = full;
		Mob mob = (Mob) target;
		Vec3 from = hero.player.position(), stop = beside(from, mob, 0.8);
		int ticks = legTicks(from, stop);
		hero.play(Move.DASH);
		boost();
		trail(List.of(from, from.lerp(stop, 0.5), stop), ticks, strong);
		start(new Trip().go(stop, ticks).then(() -> hero.play(null)).stay(2).then(() -> {
			Vec3 way = mob.position().subtract(stop).multiply(1, 0, 1).normalize();
			float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
			double far = strong ? 6 : 4.5;
			gust(Gust.CONE, strong ? 3.2F : 2.2F, 9, WHITE, body(stop).add(way.scale(0.6)), body(stop).add(way.scale(1.6)));
			gust(Gust.CONE, strong ? 4.4F : 3, 12, WHITE, body(stop).add(way.scale(1.6)), body(stop).add(way.scale(2.6)));
			gust(Gust.STRAIN, far > 5 ? 2 : 1, 8, PALE, stop, stop.add(way.scale(far)));
			hero.soundAt(stop, Sounds.BOOM, 0.9F, strong ? 0.95F : 1.1F);
			Vec3 thrown = way.scale(config().thrown).add(0, 0.36, 0);
			if (mob.isAlive() && mob.position().distanceTo(stop) < 5) {
				Combat.hit(hero, mob, Hit.melee(config().deadStop).push(isHeavy(mob) ? null : thrown));
			}
			for (Mob other : Spell.inside(hero.world(), Area.cone(stop.x, stop.z, yaw, strong ? 150 : 90, far), stop.y)) {
				if (other != mob && !Brain.isUntouchable(other) && !Grip.isHeld(other)) {
					shove(other, strong ? thrown : thrown.multiply(0.5, 0.8, 0.5));
				}
			}
		}));
	}

	// ---- Eyewall ----

	private void eyewall() {
		boolean strong = full;
		double radius = strong ? 7 : 5, strength = strong ? config().eyewallFull : config().eyewall;
		Vec3 center = hero.player.position();
		// How far out there's room, all the way around. Walls and pillars dent the circle.
		int sides = 72;
		double[] room = new double[sides];
		for (int i = 0; i < sides; i++) {
			double a = Math.PI * 2 * i / sides;
			room[i] = sweep(center, new Vec3(-Math.sin(a), 0, Math.cos(a)), radius).distanceTo(center);
		}
		double turn = 2.7 / radius, angle = Math.toRadians(hero.player.getYRot());
		int ticks = config().eyewallTicks;
		Trip next = new Trip();
		next.fixed = true;
		next.action = Arms.STORMING;
		next.to(on(center, room, angle).lerp(center, 0.5)).to(on(center, room, angle));
		for (int i = 1; i <= ticks; i++) {
			next.to(on(center, room, angle + turn * i));
		}
		double last = angle + turn * ticks;
		boost();
		hero.safeFor(ticks + 12);
		hero.play(Move.DASH);
		crack(center, true, 0.9F);
		hero.soundAt(center, Sounds.ROAR, 1, strong ? 0.9F : 1);
		look(center.add(0, 1.6, 0), radius + 4.5);
		gust(Gust.CIRCLE, (float) radius, ticks + 2, PALE, center, center.add(turn, 0, 0));
		Set<Mob> done = new HashSet<>();
		for (int i = 0; i < ticks; i += 5) {
			next.events.computeIfAbsent(i + 3, tick -> new ArrayList<>()).add(() -> {
				for (Mob mob : near(center, radius + 0.4)) {
					if (sees(center, mob)) {
						Vec3 in = center.subtract(mob.position()).multiply(1, 0, 1);
						Hit hit = many(strength, done, mob).ultimate();
						slash(mob, 1);
						Combat.hit(hero, mob, isHeavy(mob) || in.length() < 1 ? hit : hit.push(in.normalize().scale(0.16)));
					}
				}
			});
		}
		for (int i = 6; i < ticks; i += 6) {
			next.events.computeIfAbsent(i, tick -> new ArrayList<>()).add(() -> hero.play(Move.DASH));
		}
		next.then(() -> { // on around to the side they're looking at
			double yaw = Math.toRadians(hero.player.getYRot()), more = Math.floorMod((long) Math.toDegrees(yaw - last), 360) * Math.PI / 180;
			int steps = Math.max(1, (int) Math.ceil(more / turn));
			Trip end = new Trip();
			end.last = next.last;
			end.fixed = true;
			end.action = Arms.STORMING;
			for (int i = 1; i <= steps; i++) {
				end.to(on(center, room, last + more * i / steps));
			}
			end.then(() -> {
				Vec3 stop = end.last;
				gust(Gust.RING, (float) radius, 10, WHITE, center.add(0, 0.3, 0), center.add(0, 1.3, 0));
				hero.soundAt(stop, Sounds.WHOOSH, 0.8F, 0.7F);
			});
			start(end);
		});
		start(next);
	}

	private static Vec3 on(Vec3 center, double[] room, double angle) {
		double part = angle / (Math.PI * 2) * room.length;
		int one = Math.floorMod((int) Math.floor(part), room.length);
		double t = part - Math.floor(part), far = Math.max(0.2, Math.min(room[one], room[(one + 1) % room.length]) * (1 - t) + room[(one + 1) % room.length] * t);
		return center.add(-Math.sin(angle) * far, 0, Math.cos(angle) * far);
	}
}
