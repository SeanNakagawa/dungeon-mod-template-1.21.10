package net.sean.dungeonmod;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * The Vanguard's other defenses, and what they do for the team: Calibrated Severance, Defiant Counter, Razor Ward, Unbreakable,
 * Guardian's Wall, Challenge, Rally and Intercept. The two poses run through Vanguard like its own. client/Barriers draws what's in the air.
 */
public final class Bulwark {
	public static final String SEVERANCE = "calibrated_severance", COUNTER = "defiant_counter", RAZOR = "razor_ward", UNBREAKABLE = "unbreakable",
			WALL = "guardians_wall", CHALLENGE = "challenge", RALLY = "rally", INTERCEPT = "intercept";

	/** How many of Unbreakable's plates are left on them. */
	private static final AttachmentType<Integer> PLATES = AttachmentRegistry.create(DungeonMod.id("plates"),
			builder -> builder.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all()));
	/** Whose Intercept is around them, as that player's number plus 1. */
	private static final AttachmentType<Integer> COVERED = AttachmentRegistry.create(DungeonMod.id("covered"),
			builder -> builder.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all()));

	/** Someone's Intercept, kept by whoever it protects. In game health. */
	private static final class Cover {
		private final Hero from;
		private float left;
		private final int until;

		private Cover(Hero from, float left, int until) {
			this.from = from;
			this.left = left;
			this.until = until;
		}
	}

	private record Blow(LivingEntity by, float damage, float health, int at) {
	}

	private final Hero hero;
	private final Vanguard vanguard;

	// Calibrated Severance: open is the last tick it catches something, again the last one for pressing once more.
	private boolean chain, missed;
	private int open, again, many, caughtAt = -99, slipped = -99;
	private LivingEntity caught;
	private Blow blow; // the last hit they took, for a press that comes a moment late
	private int flicked = -99, sheltered = -99;

	private int kicked = -99; // Defiant Counter
	private int plates, counted, sturdyUntil, sturdyFrom; // Unbreakable
	private Walls.Force wall;
	private int rallied, ralliedUntil;
	private ServerPlayer covering; // who has their Intercept
	private int coverUntil;
	private Cover cover; // the one that's on them

	Bulwark(Hero hero, Vanguard vanguard) {
		this.hero = hero;
		this.vanguard = vanguard;
	}

	private static Config.Vanguard config() {
		return Config.get().vanguard;
	}

	public static void register() {
		// Loads the class, which registers the attachments.
	}

	/** Works on both sides. */
	public static int plates(Player player) {
		return player.getAttachedOrElse(PLATES, 0);
	}

	/** Works on both sides. The number of whoever covers them, or -1. */
	public static int covers(Player player) {
		return player.getAttachedOrElse(COVERED, 0) - 1;
	}

	static void abilities() {
		Config.Vanguard c = config();
		Abilities.add(Ability.of(SEVERANCE, "Calibrated Severance", "calibrated_severance", Vanguard.ORANGE, 0, c.severCooldown, "Press right before a hit lands. You take nothing, and whoever threw it takes twice as much. Then press again for the next one.", hero -> hero.vanguard.guards.sever()));
		Abilities.explain(SEVERANCE, null, "You have a third of a second, from any side", "It works up to 5 times in a row", "Shots fly back, and the last attacker is pushed away", "A boss loses 3% of its health at most", "If nothing comes, you can't attack for 0.6 seconds");
		Abilities.add(Ability.of(COUNTER, "Defiant Counter", "defiant_counter", Vanguard.ORANGE, 0, c.counterCooldown, "Walk at them behind your weapon. Whoever hits it is kicked away. Press again to stop.", hero -> hero.vanguard.guards.counter()));
		Abilities.explain(COUNTER, null, "Up to 4 seconds, at half speed", "Stops 60% of hits from the front", "The kick is a normal hit and throws them 4 blocks", "Shots are only blocked");
		Abilities.add(Ability.of(RAZOR, "Razor Ward", "razor_ward", Vanguard.ORANGE, 0, c.razorCooldown, "Hold your ground and send blades of pushed air at whoever stands in front of you. Press again to stop.", hero -> hero.vanguard.guards.razor()));
		Abilities.explain(RAZOR, null, "Up to 4 seconds, and you barely move", "Stops 45% of hits from the front", "Twice a second, up to 3 enemies within 5 blocks", "A quarter of a normal hit each, and a small push");
		Abilities.add(Ability.of(UNBREAKABLE, "Unbreakable", "unbreakable", Vanguard.ORANGE, 0, c.sturdyCooldown, "Plates of energy close around you, one for each enemy nearby. You can fight, run and use everything else with them.", hero -> hero.vanguard.guards.brace()));
		Abilities.explain(UNBREAKABLE, null, "12% less damage, and 3% more for each enemy, up to 30%", "Adds to Defiance", "Much harder to push, and with 6 enemies nothing pushes you", "5 to 8 seconds, longer with more enemies");
		Abilities.add(Ability.of(WALL, "Guardian's Wall", "guardians_wall", Vanguard.ORANGE, 0, c.wallCooldown, "Put up a wall of force in front of you. It takes shots and swings from the other side. Your team walks and shoots right through.", hero -> hero.vanguard.guards.wall()));
		Abilities.explain(WALL, null, "5 blocks wide and 3 high, for 8 seconds", "It has as much health as you", "Enemies can walk through it, but it slows them");
		Abilities.add(Ability.of(CHALLENGE, "Challenge", "challenge", Vanguard.ORANGE, 0, c.challengeCooldown, "Everyone within 8 blocks has to come and fight you, also the ones who'd rather shoot. No allies near: only draws enemies in.", hero -> hero.vanguard.guards.challenge()));
		Abilities.explain(CHALLENGE, null, "4 seconds, a miniboss 2.5", "A boss aims its next attack at you");
		Abilities.add(Ability.of(RALLY, "Rally", "rally", Vanguard.ORANGE, 0, c.rallyCooldown, "Strike the floor and steel everyone around you. They take less damage, and you hit harder for each of them.", hero -> hero.vanguard.guards.rally()));
		Abilities.explain(RALLY, null, "Teammates within 10 blocks take 20% less damage for 5 seconds", "You get 5% melee damage for each, up to 25%", "Needs at least one teammate");
		Abilities.add(Ability.aimed(INTERCEPT, "Intercept", "intercept", Vanguard.ORANGE, 0, c.interceptCooldown, Aim.Side.ALLY, c.interceptRange, "Pick a teammate and put your shield around them. If enemies break it, it bursts and charges your next weapon hit.", (hero, target) -> hero.vanguard.guards.intercept((ServerPlayer) target)));
		Abilities.explain(INTERCEPT, null, "20 blocks far, for 5 seconds", "The shield is a quarter of your health, on top of any other", "The burst hits 4 blocks around them and throws enemies back", "A broken one stores 60% for your next weapon hit");
	}

	/** Why it can't go off even though it's ready. null when it can. */
	String problem(Ability ability, LivingEntity target) {
		return switch (ability.id()) {
			case UNBREAKABLE -> isSturdy() ? "" : null;
			case WALL -> wall != null ? "" : null;
			case RALLY -> friends(config().rallyRange).isEmpty() ? "No teammate close enough" : null;
			case INTERCEPT -> covering != null ? "" : target instanceof ServerPlayer ally && Hero.of(ally).vanguard.guards.cover != null ? "They already have one" : null;
			default -> null;
		};
	}

	/** Teammates that close, without themself. */
	private List<ServerPlayer> friends(double range) {
		return Spell.allies(hero.world(), hero.player.position(), range).stream().filter(ally -> ally != hero.player && !Downed.is(ally)).toList();
	}

	/** What's still going besides the poses, for the bar under its icon. */
	String active() {
		return chain ? SEVERANCE : isSturdy() ? UNBREAKABLE : covering != null ? INTERCEPT : wall != null ? WALL : null;
	}

	int activeLeft() {
		return Math.max(0, Math.min(100, chain ? (Math.max(open, again) - vanguard.now) * 100 / config().severAgain
				: isSturdy() ? (sturdyUntil - vanguard.now) * 100 / Math.max(1, sturdyUntil - sturdyFrom)
				: covering != null ? (coverUntil - vanguard.now) * 100 / config().interceptTicks
				: wall != null ? wall.left() * 100 / config().wallTicks : 0));
	}

	// ---- Every tick ----

	void tick() {
		int now = vanguard.now;
		if (chain) {
			if (Status.isHelpless(hero.player) || Downed.is(hero.player)) {
				endChain();
			} else if (now <= open) {
				hero.busyFor(1);
			} else if (missed) { // the last press caught nothing
				endChain();
				miss();
			} else if (now > again) {
				endChain();
			}
		}
		if (plates > 0) {
			int left = sturdyUntil - now;
			if (left <= 0) {
				endSturdy();
			} else {
				vanguard.sync(PLATES, Math.min(plates, Math.max(1, (left + 7) / 8))); // one after the other at the end
			}
		}
		if (covering != null) {
			Bulwark theirs = Hero.of(covering).vanguard.guards;
			if (covering.isRemoved() || theirs.cover == null || theirs.cover.from != hero) {
				covering = null;
				hero.cool(INTERCEPT, config().interceptCooldown);
			}
		}
		if (cover != null && (now >= cover.until || Downed.is(hero.player) || cover.from.player.isRemoved())) {
			dropCover();
			hero.sound(SoundEvents.AMETHYST_BLOCK_BREAK, 0.6F, 0.8F);
		}
	}

	void reset() {
		Walls.clear(hero);
		chain = false;
		open = again = many = 0;
		plates = 0;
		rallied = 0;
		blow = null;
		dropCover();
		covering = null;
		vanguard.sync(PLATES, 0);
	}

	// ---- Calibrated Severance ----

	/** Between two hits of a chain. The button works again right away. */
	boolean isWaiting() {
		return chain && !missed;
	}

	void sever() {
		int now = vanguard.now;
		if (!chain) {
			chain = true;
			many = 0;
			caught = null;
			again = 0;
		}
		hero.refund(Abilities.get(SEVERANCE)); // it rests when the chain is over
		hero.arms.drop();
		open = now + config().severTicks;
		missed = true;
		hero.play(Move.FLICK);
		flicked = now;
		hero.busyFor(1);
		hero.sound(Sounds.WHOOSH, 0.35F, 1.7F);
		if (blow != null && now - blow.at <= config().severLate && blow.by != null && hero.player.isAlive() && hero.player.getHealth() < blow.health) {
			hero.player.setHealth(Math.min(hero.player.getMaxHealth(), blow.health)); // it really came first, but on their screen it didn't
			caught(blow.by, blow.damage);
		}
		blow = null;
	}

	/** Something is about to hit them for this much, in shown health and before Defense. True when it's turned away. */
	boolean severs(LivingEntity by, float damage) {
		if (vanguard.now == slipped && chain) { // everything in the same instant is one
			back(by, damage);
			return true;
		}
		if (!chain || vanguard.now > open || hero.isSafe()) {
			blow = new Blow(by, damage, hero.player.getHealth(), vanguard.now);
			return false;
		}
		caught(by, damage);
		return true;
	}

	/** The same for a shot, which flies back. */
	boolean severs(Bolt bolt, LivingEntity by, Vec3 from) {
		if (!chain || vanguard.now > open && vanguard.now != slipped || hero.isSafe() || !(by instanceof Mob mob)) {
			return false;
		}
		float damage = worth(mob);
		bolt.turn(hero.player, mob.getBoundingBox().getCenter().subtract(from), (hit, far) -> back(hit, damage));
		if (vanguard.now != slipped) {
			caught(null, damage);
			caught = mob;
		}
		return true;
	}

	/** About what one of its shots does, since a shot itself doesn't know. */
	static float worth(Mob mob) {
		Foe foe = Foe.of(mob);
		return config().shotWorth * (foe == null ? 1 : Formulas.mobDamage(foe.level));
	}

	private void caught(LivingEntity by, float damage) {
		int now = vanguard.now;
		slipped = now;
		boolean stream = by != null && by == caught && now - caughtAt < config().severAuto; // fire and beams would fill the chain by themselves
		if (by != null) {
			back(by, damage);
		}
		if (stream) {
			return;
		}
		caught = by;
		caughtAt = now;
		many++;
		missed = false;
		open = Math.max(open, now + config().severAuto);
		again = now + config().severAgain;
		Vec3 chest = hero.player.position().add(0, 1.2, 0), out = by == null ? hero.ahead() : Spell.away(chest, by), at = chest.add(out.scale(0.8));
		Net.gust(hero.player, new Net.Gust(hero.player.getId(), Vanguard.Show.SEVER, hero.player.getRandom().nextInt(1 << 20), 7, 1, many, List.of(at, at.add(out))));
		vanguard.show(Vanguard.Show.SPARKS, 1.2F, 0, at, chest);
		hero.sound(Sounds.RING, 0.9F, (float) Math.pow(2, (many - 1) * 2 / 12.0));
		if (now - flicked > 3) {
			hero.play(Move.FLICK);
			flicked = now;
		}
		vanguard.shake(0.5F);
		if (many >= config().severMost) {
			hero.after(1, this::endChain);
		}
	}

	/** They take their own hit. */
	private void back(LivingEntity by, float damage) {
		if (!(by instanceof Mob mob) || !mob.isAlive()) {
			return;
		}
		float much = damage * config().severBack;
		if (Assassin.isHeavy(mob) && !Dungeon.isMini(mob) && !(mob instanceof Dummy)) {
			much = Math.min(much, mob.getMaxHealth() * Formulas.SHOWN * config().severBoss / 100);
		}
		Combat.pulse(mob, much, 0xFFD98A, Combat.SHIELD_ICON, hero);
		vanguard.sparks(mob, hero.player.position());
	}

	private void miss() {
		hero.busyFor(config().severMiss);
		hero.sound(Sounds.WHOOSH, 0.3F, 0.7F);
	}

	private void endChain() {
		if (!chain) {
			return;
		}
		chain = false;
		hero.cool(SEVERANCE, config().severCooldown - 20 * many);
		if (many > 0 && caught instanceof Mob mob && mob.isAlive() && mob.distanceTo(hero.player) < 6) {
			Vec3 out = Vanguard.thrown(mob, Spell.away(hero.player.position(), mob), config().severPush);
			if (out != null) {
				Assassin.shove(mob, out);
				hero.sound(Sounds.THUD, 0.6F, 1.3F);
			}
		}
		open = again = 0;
	}

	/** Whether something was just turned away or stopped, so whatever else comes with that hit doesn't reach them either. */
	boolean slips() {
		return vanguard.now == slipped || vanguard.now == sheltered;
	}

	void shelter() {
		sheltered = vanguard.now;
	}

	/** For testing. */
	public int chain() {
		return chain ? many : -1;
	}

	// ---- Defiant Counter ----

	private void counter() {
		vanguard.begin(Vanguard.Doing.COUNTERING, COUNTER, Arms.COUNTERING, Move.CROSSED);
		hero.sound(Sounds.BRACE, 0.6F, 0.8F);
	}

	void countering(int time) {
		hero.quietBuff("counter", StatBlock.of(Stat.MOVE_SPEED, -config().counterSlow), 3);
		if (time % 9 == 0 && hero.player.getDeltaMovement().horizontalDistance() > 0.02) {
			hero.sound(SoundEvents.RAVAGER_STEP, 0.35F, 0.9F);
		}
		if (time >= config().counterTicks) {
			vanguard.stop();
		}
	}

	/** Whoever is close enough gets a boot for it. */
	void kick(Mob mob) {
		int now = vanguard.now;
		if (Bolt.landing || now - kicked < config().counterEvery || mob.distanceTo(hero.player) - mob.getBbWidth() / 2 > config().counterReach) {
			return;
		}
		kicked = now;
		hero.play(Move.KICK);
		hero.after(2, () -> {
			if (!mob.isAlive() || Downed.is(hero.player)) {
				return;
			}
			Vec3 at = hero.player.position(), out = Spell.away(at, mob);
			Combat.hit(hero, mob, Hit.melee(config().counter).push(Vanguard.thrown(mob, out, config().counterPush)));
			vanguard.sparks(mob, at);
			vanguard.show(Vanguard.Show.FAN, 1, 50, at, at.add(out.scale(2.5)));
			hero.sound(Sounds.THUD, 0.9F, 1.15F);
			vanguard.shake(0.9F);
		});
		hero.after(Move.KICK.ticks - 1, () -> {
			if (vanguard.doing().equals("COUNTERING")) {
				hero.play(Move.CROSSED);
			}
		});
	}

	// ---- Razor Ward ----

	private void razor() {
		vanguard.begin(Vanguard.Doing.WARDING, RAZOR, Arms.WARDING, Move.WARD);
		hero.sound(Sounds.HUM, 0.5F, 0.8F);
	}

	void warding(int time) {
		hero.quietBuff("razor", StatBlock.of(Stat.MOVE_SPEED, -config().razorSlow), 3);
		if (time >= config().razorTicks) {
			vanguard.stop();
			return;
		}
		if (time < 5 || time % config().razorEvery != 0) {
			return;
		}
		Vec3 at = hero.player.position(), chest = at.add(0, 1.1, 0);
		double far = hero.reach(config().razorReach);
		List<Mob> all = Spell.inside(hero.world(), Area.cone(at.x, at.z, hero.player.getYRot(), config().razorWidth, far), at.y).stream()
				.filter(mob -> !Brain.isUntouchable(mob) && !Grip.isHeld(mob) && hero.assassin.sees(at, mob))
				.sorted(java.util.Comparator.comparingDouble(mob -> mob.distanceToSqr(at))).limit(config().razorMost).toList();
		for (Mob mob : all) {
			Vec3 to = mob.getBoundingBox().getCenter();
			cut(chest, chest.add(to.subtract(chest).normalize().scale(far)));
			hero.after(2, () -> {
				if (mob.isAlive()) {
					Combat.hit(hero, mob, Hit.melee(config().razor).push(Vanguard.thrown(mob, Spell.away(at, mob), config().razorPush)).light());
				}
			});
		}
		if (all.isEmpty()) {
			cut(chest, chest.add(hero.ahead().scale(far)));
		}
		hero.sound(Sounds.SLASH, 0.5F, 0.6F + hero.player.getRandom().nextFloat() * 0.15F);
	}

	private void cut(Vec3 from, Vec3 to) {
		Net.gust(hero.player, new Net.Gust(hero.player.getId(), Vanguard.Show.CUT, hero.player.getRandom().nextInt(1 << 20), 6, 1, 0, List.of(from, to)));
	}

	// ---- Unbreakable ----

	private boolean isSturdy() {
		return plates > 0;
	}

	private void brace() {
		hero.refund(Abilities.get(UNBREAKABLE));
		plates = Math.max(1, Math.min(config().most, vanguard.count()));
		counted = Math.min(config().most, vanguard.count());
		sturdyFrom = vanguard.now;
		sturdyUntil = sturdyFrom + Math.min(config().sturdyMost, config().sturdyTicks + config().sturdyEach * counted);
		vanguard.sync(PLATES, plates);
		hero.play(Move.HARDEN);
		hero.sound(Sounds.BRACE, 1, 0.65F);
		hero.sound(Sounds.CHARGE, 0.6F, 1.1F);
		vanguard.show(Vanguard.Show.PULL, 0.4F, 0, hero.player.position());
		hero.refresh();
	}

	private void endSturdy() {
		plates = 0;
		vanguard.sync(PLATES, 0);
		hero.cool(UNBREAKABLE, config().sturdyCooldown);
		hero.sound(SoundEvents.AMETHYST_BLOCK_BREAK, 0.6F, 0.7F);
		hero.refresh();
	}

	/** Percent less damage taken from it. */
	public float guard() {
		return isSturdy() ? config().sturdyGuard + config().sturdyGuardEach * counted : 0;
	}

	/** How much of a push it takes, from 0 to 1. */
	double steady() {
		return isSturdy() ? Math.min(1, (config().sturdyPush + config().sturdyPushEach * counted) / 100) : 0;
	}

	// ---- Guardian's Wall ----

	private void wall() {
		hero.refund(Abilities.get(WALL));
		Vec3 ahead = hero.ahead();
		wall = Walls.force(hero, hero.player.position().add(ahead.scale(config().wallAhead)), ahead);
		hero.play(Move.RAISE);
		hero.sound(Sounds.CHARGE, 0.8F, 1.2F);
		hero.sound(Sounds.THUD, 0.7F, 0.9F);
		vanguard.show(Vanguard.Show.FAN, 1, 100, hero.player.position(), hero.player.position().add(ahead.scale(2.4)));
	}

	void wallGone() {
		if (wall != null) {
			wall = null;
			hero.cool(WALL, config().wallCooldown);
		}
	}

	// ---- Challenge ----

	private void challenge() {
		Vec3 at = hero.player.position();
		double far = config().challengeRange;
		hero.play(Move.SHOUT);
		hero.sound(SoundEvents.RAVAGER_ROAR, 1, 0.65F);
		hero.sound(Sounds.THUD, 0.8F, 0.8F);
		vanguard.show(Vanguard.Show.BLAST, 3, 0, at);
		Net.mark(hero.world(), Area.circle(at.x, at.z, far), at.y, 14, Net.OWN, false);
		vanguard.shake(0.8F);
		for (Mob mob : hero.assassin.near(at, far)) {
			if (!hero.assassin.sees(at, mob)) {
				continue;
			}
			boolean mini = Dungeon.isMini(mob), boss = Brain.isSteady(mob) && !mini;
			int ticks = mini ? config().challengeMini : config().challengeTicks;
			if (boss) {
				if (Brain.of(mob) == null) {
					continue; // a dummy
				}
				Brain.of(mob).provoke(hero.player, ticks);
			} else if (!Foe.provoke(mob, hero.player, ticks)) {
				continue;
			}
			Net.near(hero.world(), new Net.Gust(mob.getId(), Vanguard.Show.MARKED, 0, ticks, mob.getBbHeight(), 0, List.of(mob.position())), at.x, at.z, 64);
		}
		if (friends(24).isEmpty()) {
			hero.player.sendOverlayMessage(Component.literal("No allies near: only draws enemies in"));
		}
	}

	// ---- Rally ----

	private void rally() {
		Vec3 at = hero.player.position();
		List<ServerPlayer> all = friends(config().rallyRange);
		hero.play(Move.PLANT);
		hero.after(4, () -> {
			Vec3 spot = hero.player.position();
			hero.sound(Sounds.THUD, 1, 1);
			hero.sound(Sounds.RING, 0.6F, 0.5F);
			vanguard.show(Vanguard.Show.BLAST, 2.5F, 0, spot);
			Net.near(hero.world(), new Net.Gust(hero.player.getId(), Vanguard.Show.WAVE, 0, 12, (float) config().rallyRange, 0, List.of(spot)), spot.x, spot.z, 64);
		});
		for (ServerPlayer ally : all) {
			Hero.of(ally).buff(RALLY, StatBlock.of(Stat.TOUGHNESS, config().rallyGuard), config().rallyTicks);
			hero.after(5 + (int) (ally.distanceTo(hero.player) / 1.5), () -> {
				Net.near(hero.world(), new Net.Gust(ally.getId(), Vanguard.Show.SHINE, 0, 12, 1, 0, List.of(ally.position())), ally.getX(), ally.getZ(), 64);
				Hero.of(ally).sound(Sounds.RING, 0.5F, 0.8F);
			});
		}
		rallied = all.size();
		ralliedUntil = vanguard.now + config().rallyTicks;
		hero.buff("rallied", StatBlock.NONE, config().rallyTicks);
	}

	/** Percent of extra melee damage from the last Rally. */
	float rallied() {
		return vanguard.now < ralliedUntil ? Math.min(config().rallyMost, rallied * config().rallyEach) : 0;
	}

	// ---- Intercept ----

	private void intercept(ServerPlayer ally) {
		hero.refund(Abilities.get(INTERCEPT));
		Hero theirs = Hero.of(ally);
		covering = ally;
		coverUntil = vanguard.now + config().interceptTicks;
		theirs.vanguard.guards.take(new Cover(hero, hero.player.getMaxHealth() * config().interceptPart, theirs.vanguard.now + config().interceptTicks));
		hero.play(Move.RAISE);
		hero.sound(Sounds.RELEASE, 0.5F, 1.4F);
		theirs.sound(Sounds.BRACE, 0.8F, 1.2F);
	}

	private void take(Cover next) {
		cover = next;
		vanguard.sync(COVERED, next.from.player.getId() + 1);
	}

	private void dropCover() {
		cover = null;
		vanguard.sync(COVERED, 0);
	}

	/** In game health, for the bar. */
	float covered() {
		return cover == null ? 0 : cover.left;
	}

	/** What's left of a hit after someone's Intercept. In game health. */
	float cover(DamageSource source, float amount) {
		if (cover == null || amount <= 0) {
			return amount;
		}
		Cover now = cover;
		float taken = Math.min(now.left, amount);
		now.left -= taken;
		Net.near(hero.world(), new Net.Gust(hero.player.getId(), Vanguard.Show.FLASH, 0, 5, 1, 0, List.of(hero.player.position())), hero.player.getX(), hero.player.getZ(), 64);
		if (now.left <= 0.001F) {
			dropCover();
			hero.sound(SoundEvents.SHIELD_BREAK.value(), 0.8F, 0.9F);
			if (source.getEntity() instanceof Mob) {
				Vec3 at = hero.player.position();
				now.from.after(1, () -> now.from.vanguard.guards.burst(at));
			}
		}
		return amount - taken;
	}

	/** Enemies broke it: it goes off around whoever had it. */
	private void burst(Vec3 at) {
		if (hero.player.isRemoved()) {
			return;
		}
		double radius = config().interceptRadius;
		vanguard.gain(config().interceptCharge);
		Net.near(hero.world(), new Net.Gust(hero.player.getId(), Vanguard.Show.BLAST, hero.player.getRandom().nextInt(1 << 20), 10, (float) radius, vanguard.isLoaded() ? 2 : 1, List.of(at)), at.x, at.z, 64);
		Net.mark(hero.world(), Area.circle(at.x, at.z, radius), at.y, 8, Net.OWN, false);
		hero.soundAt(at, Sounds.RELEASE, 0.9F, 1.1F);
		hero.soundAt(at, Sounds.THUD, 0.8F, 1.1F);
		Set<Mob> done = new HashSet<>();
		for (Mob mob : hero.assassin.near(at, radius)) {
			if (hero.assassin.sees(at, mob) && done.add(mob)) {
				Combat.hit(hero, mob, Hit.melee(config().intercept).push(Vanguard.thrown(mob, Spell.away(at, mob), config().interceptPush)));
				vanguard.sparks(mob, at);
			}
		}
	}
}
