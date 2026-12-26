package net.sean.dungeonmod;

import java.util.List;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Hook Swords. Hits with left click fill a meter, and it pays for the rest. Holding right click listens for a second button, which
 * fires at once: left click links the swords, ability 1 throws them as a grapple and ability 2 is the shoulder throw. Letting go of
 * right click without one is the guard. One hold is one move.
 */
final class Hooks {
	/** Weaver: where each cut starts and lands, in ticks, how wide it is in degrees with 0 straight ahead, and how far it goes. */
	private static final double[] BEATS = {0, 5, 9, 12, 16, 19, 23, 41}, LANDS = {4, 7, 11, 14, 18, 21, 29};
	private static final double[][] CUTS = {{-22, 42, 3}, {-42, 22, 3}, {-48, 20, 3}, {-20, 48, 3}, {-58, 58, 2.7}, {-58, 58, 2.7}, {-58, 58, 3.4}};
	/** Passing Guard: from tick, to tick, and what's covered. The first one is the parry. */
	private static final int[][] COVER = {{1, 6, -55, 55}, {6, 13, -125, 30}, {13, 22, -30, 125}};
	/** Orbit: when each turn comes around, and then again every 16 ticks for as long as they keep going. */
	private static final int[] TURNS = {17, 27, 34, 40, 45}, MORE = {5, 11, 16};
	private static final int LINK = 45, ROUND = 16, SILENT = 5;

	private final Hero hero;
	private final Arms arms;
	private int now, turn, pressed = -99, began = -99, held = -99;
	private float meter;
	private int hitAt = -999;
	private boolean listening, spent, eaten, weaving, clinging;
	private int weaveEnds;
	private int guardFrom = -1, orbitFrom = -1, orbitTurn, slingFrom = -1, slamFrom = -1;
	private Vec3 point = Vec3.ZERO, toward = Vec3.ZERO;
	private Mob victim;

	Hooks(Hero hero, Arms arms) {
		this.hero = hero;
		this.arms = arms;
	}

	private static Config.Weapons config() {
		return Config.get().weapons;
	}

	float meter() {
		return meter;
	}

	void setMeter(float amount) {
		meter = amount;
		hitAt = now;
	}

	boolean isListening() {
		return listening && !spent;
	}

	boolean isGuarding() {
		return guardFrom >= 0;
	}

	boolean isLinked() {
		return orbitFrom >= 0;
	}

	boolean isFlying() {
		return slingFrom >= 0;
	}

	boolean isThrowing() {
		return slamFrom >= 0;
	}

	private boolean isBusy() {
		return orbitFrom >= 0 || slingFrom >= 0 || slamFrom >= 0;
	}

	// ---- Buttons ----

	/** Right click, every tick it's down. */
	void press() {
		held = now;
		if (!listening) {
			listening = true;
			spent = isBusy();
			if (!spent && now - began <= 2) { // left click a moment earlier counts as both together
				fire(Slot.PRIMARY);
			}
		}
	}

	/** Right click came up. On its own that's the guard, unless a menu or another weapon is what ended it. */
	void letGo(boolean meant) {
		boolean guard = listening && !spent && meant;
		listening = spent = false;
		if (guard && !isBusy()) {
			guard();
		}
	}

	/** Left click, every tick it's down. Returns whether the normal attack has to wait. */
	boolean primary() {
		boolean fresh = now - pressed > 3;
		pressed = now;
		if (fresh) {
			began = now;
			eaten = false;
		}
		if (listening) {
			if (fresh && !spent) {
				fire(Slot.PRIMARY);
			}
			eaten = true;
			return true;
		}
		return eaten || isBusy();
	}

	void primaryUp() {
		pressed = -99;
		eaten = false;
	}

	/** Abilities 1 and 2 belong to the swords while right click is down. */
	boolean takes(Slot slot) {
		if (!listening) {
			return isBusy();
		}
		if (!spent) {
			fire(slot);
		}
		return true;
	}

	private void fire(Slot slot) {
		boolean went = switch (slot) {
			case PRIMARY -> orbit();
			case ABILITY_1 -> sling();
			case ABILITY_2 -> slam();
			default -> false;
		};
		if (went) {
			spent = true;
			weaving = false;
			guardFrom = -1;
		}
	}

	/** A dull click, and they can try something else. */
	private boolean refuse(String why) {
		hero.sound(SoundEvents.DISPENSER_FAIL, 0.7F, 1.2F);
		if (!why.isEmpty()) {
			hero.player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(why));
		}
		return false;
	}

	private boolean canPay(float cost) {
		return hero.isReady(Abilities.HOOKS) && meter >= cost;
	}

	private void pay(float cost) {
		meter -= cost;
		hero.casted(Abilities.get(Abilities.HOOKS));
	}

	// ---- Every tick ----

	void tick(boolean helpless) {
		now++;
		if (now - hitAt > config().hookWait && meter > 0) {
			meter = Math.max(0, meter - config().hookDecay / 20);
		}
		if (Gear.held(hero.player).type() != WeaponType.HOOKS) {
			return;
		}
		if (helpless) {
			if (listening || weaving || guardFrom >= 0 || isBusy()) {
				reset();
			}
			return;
		}
		if (listening && now - held > SILENT) {
			letGo(false);
		}
		if (weaving && now > weaveEnds + 1) {
			weaving = false;
			hero.form(null, 0);
		}
		if (guardFrom >= 0) {
			if (now - guardFrom >= COVER[2][1]) {
				guardFrom = -1;
			} else {
				hero.quietBuff("hooks", StatBlock.of(Stat.MOVE_SPEED, -15), 3);
			}
		}
		if (orbitFrom >= 0) {
			turning();
		}
		if (slingFrom >= 0) {
			flying();
		}
		if (slamFrom >= 0) {
			throwing();
		}
	}

	void reset() {
		boolean busy = weaving || guardFrom >= 0 || isBusy();
		turn++;
		listening = spent = weaving = clinging = false;
		guardFrom = orbitFrom = slingFrom = slamFrom = -1;
		if (victim != null) {
			victim = null;
			Grip.freeAll(hero);
		}
		if (busy) {
			arms.act(Arms.FREE);
			hero.form(null, 0);
			Net.sash(hero.player, Vec3.ZERO, 0);
			Net.tell(hero.player, "ride", "stop");
		}
	}

	/** A new run starts with nothing in it. */
	void empty() {
		meter = 0;
	}

	// ---- Weaver ----

	private Gear.Weapon weapon() {
		return Gear.held(hero.player);
	}

	int weave(Gear.Weapon weapon, int step) {
		int beat = step % 7, id = turn;
		double pace = 1 / (1 + hero.stats().get(Stat.ATTACK_SPEED) / 100.0);
		if (!weaving || beat == 0) {
			hero.form(Motion.HOOK_WEAVE, (float) (Motion.HOOK_WEAVE.ticks * pace), (float) (BEATS[beat] * pace));
		}
		weaving = true;
		guardFrom = -1;
		int ticks = arms.beat((BEATS[beat + 1] - BEATS[beat]) * pace);
		weaveEnds = now + ticks + (beat == 6 ? 6 : 0);
		hero.after(Math.max(1, (int) Math.round((LANDS[beat] - BEATS[beat]) * pace)), () -> {
			if (id == turn && weapon().type() == WeaponType.HOOKS) {
				cut(weapon, beat);
			}
		});
		return ticks;
	}

	private void cut(Gear.Weapon weapon, int beat) {
		ServerPlayer player = hero.player;
		double[] cut = CUTS[beat];
		boolean cross = beat == 6;
		int hits = strike(weapon, cross ? config().hookCross : 1, cut[0], cut[1], cut[2], hero.ahead().scale(cross ? 0.4 : 0.06).add(0, cross ? 0.1 : 0.02, 0), cross ? config().hookBleed : 0);
		hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, cross ? 1 : 0.6F, cross ? 0.85F : 1.35F + beat * 0.05F);
		if (cross) {
			Vec3 middle = player.position().add(hero.ahead().scale(1.9)).add(0, 1.15, 0), across = new Vec3(-hero.ahead().z, 0, hero.ahead().x);
			for (int i = -7; i <= 7; i++) {
				for (int way : new int[] {-1, 1}) {
					Vec3 at = middle.add(across.scale(i * 0.15)).add(0, i * way * 0.12, 0);
					hero.world().sendParticles(new DustParticleOptions(0xFF4A40, 1), at.x, at.y, at.z, 1, 0, 0, 0, 0);
				}
			}
			if (hits > 0) {
				hero.sound(SoundEvents.PLAYER_ATTACK_CRIT, 0.9F, 0.8F);
			}
		}
		if (hits > 0) {
			meter = Math.min(100, meter + hits * config().hookGain);
			hitAt = now;
		}
	}

	/** Hits everyone between two angles, plus to the right. Returns how many. */
	private int strike(Gear.Weapon weapon, double strength, double from, double to, double reach, Vec3 push, int bleed) {
		ServerPlayer player = hero.player;
		double far = hero.reach(reach);
		Area area = Area.cone(player.getX(), player.getZ(), (float) (player.getYRot() + (from + to) / 2), Math.min(359, to - from), far);
		int hits = 0;
		for (Mob mob : Spell.around(hero.world(), player.position(), far)) {
			if (area.contains(mob.getX(), mob.getZ(), mob.getBbWidth() / 2) || mob.distanceTo(player) < 1.2) {
				Hit hit = Hit.melee(strength).using(weapon).push(push);
				if (bleed > 0) {
					hit.with(Status.BLEED, bleed, 2);
				}
				if (Combat.hit(hero, mob, hit)) {
					hits++;
				}
			}
		}
		Crates.sweep(player, far);
		return hits;
	}

	// ---- Passing Guard ----

	private void guard() {
		if (!canPay(config().hookGuardCost)) {
			refuse("");
			return;
		}
		pay(config().hookGuardCost);
		turn++;
		weaving = false;
		guardFrom = now;
		hero.form(Motion.HOOK_GUARD, Motion.HOOK_GUARD.ticks);
		hero.restPrimary(8);
		hero.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 0.8F, 1.5F);
		hero.after(7, () -> hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F, 1.6F));
		hero.after(14, () -> hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F, 1.7F));
	}

	/** 2 for a parry, 1 for a normal deflection, 0 if it isn't covered. */
	private int covers(Vec3 from) {
		if (guardFrom < 0) {
			return 0;
		}
		Vec3 to = new Vec3(from.x - hero.player.getX(), 0, from.z - hero.player.getZ()), ahead = hero.ahead();
		double angle = to.lengthSqr() < 0.01 ? 0 : Math.toDegrees(Math.atan2(to.dot(new Vec3(-ahead.z, 0, ahead.x)), to.dot(ahead)));
		int time = now - guardFrom;
		for (int i = 0; i < COVER.length; i++) {
			if (time >= COVER[i][0] && time < COVER[i][1] && angle >= COVER[i][2] && angle <= COVER[i][3]) {
				return i == 0 ? 2 : 1;
			}
		}
		return 0;
	}

	private void spark(Vec3 from, boolean parry) {
		Vec3 at = hero.player.position().add(0, 1.15, 0).add(new Vec3(from.x - hero.player.getX(), 0, from.z - hero.player.getZ()).normalize().scale(0.9));
		hero.world().sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, parry ? 16 : 8, 0.15, 0.2, 0.15, 0.3);
		hero.sound(SoundEvents.SHIELD_BLOCK.value(), 0.8F, parry ? 1.7F : 1.4F);
		if (parry) {
			hero.sound(SoundEvents.NOTE_BLOCK_PLING.value(), 0.5F, 1.8F);
		}
	}

	/** Takes a hit from the covered side. A boss still gets half of it through. */
	float soak(DamageSource source, float amount) {
		Vec3 from = source.getEntity() != null ? source.getEntity().position() : source.getSourcePosition();
		int how = from == null || amount <= 0 ? 0 : covers(from);
		if (how == 0) {
			return amount;
		}
		spark(from, how == 2);
		return source.getEntity() instanceof Mob mob && Brain.isSteady(mob) && !Dungeon.isMini(mob) ? amount / 2 : 0;
	}

	/** A shot is about to land. A parry sends it back at whoever fired it, twice as hard. */
	boolean deflects(Bolt bolt, LivingEntity owner, Vec3 from) {
		int how = covers(from);
		if (how == 0) {
			return false;
		}
		spark(from, how == 2);
		if (how == 1) {
			bolt.swallow();
			return true;
		}
		Gear.Weapon weapon = weapon();
		bolt.turn(hero.player, owner.getBoundingBox().getCenter().subtract(hero.player.getEyePosition()), (mob, far) -> Combat.hit(hero, (Mob) mob, Hit.melee(config().hookParry).using(weapon).push(hero.ahead().scale(0.3))));
		return true;
	}

	// ---- Orbit ----

	private boolean orbit() {
		if (!canPay(config().hookLinkCost)) {
			return refuse("");
		}
		pay(config().hookLinkCost);
		turn++;
		orbitFrom = now;
		orbitTurn = 0;
		arms.act(Arms.TURNING);
		hero.form(Motion.HOOK_ORBIT, Motion.HOOK_ORBIT.ticks);
		hero.sound(SoundEvents.CHAIN_PLACE, 1, 1.4F);
		return true;
	}

	private int turnsAt(int i) {
		return i < TURNS.length ? TURNS[i] : LINK + (i - TURNS.length) / 3 * ROUND + MORE[(i - TURNS.length) % 3];
	}

	/** Holding left click keeps it going. Every turn hits harder than the one before. */
	private void turning() {
		hero.busyFor(2);
		hero.quietBuff("hooks", StatBlock.of(Stat.MOVE_SPEED, -config().hookLinkSlow), 3);
		int time = now - orbitFrom;
		if (time % 5 == 0) {
			hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.35F, 0.7F + Math.min(0.6F, orbitTurn * 0.08F));
		}
		if (time < turnsAt(orbitTurn)) {
			return;
		}
		double strength = config().hookLinkStrength * Math.min(config().hookLinkMost, 1 + orbitTurn * 0.2);
		int hits = 0;
		ServerPlayer player = hero.player;
		double far = hero.reach(config().hookLinkReach);
		Area area = Area.cone(player.getX(), player.getZ(), player.getYRot(), orbitTurn == 0 ? 210 : 359, far);
		Gear.Weapon weapon = weapon();
		for (Mob mob : Spell.around(hero.world(), player.position(), far)) {
			if (orbitTurn > 0 || area.contains(mob.getX(), mob.getZ(), mob.getBbWidth() / 2)) {
				Vec3 away = Spell.away(player.position(), mob);
				if (Combat.hit(hero, mob, Hit.melee(strength).using(weapon).push(new Vec3(away.z, 0, -away.x).scale(0.25).add(away.scale(0.12)).add(0, 0.06, 0)))) {
					hits++;
				}
			}
		}
		Crates.sweep(player, far);
		hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 0.8F + Math.min(0.7F, orbitTurn * 0.1F));
		if (hits > 0) {
			hero.sound(SoundEvents.CHAIN_HIT, 0.8F, 1.1F);
		}
		orbitTurn++;
		if (orbitTurn > 1 && now - pressed > 4 || time >= config().hookLinkTicks) {
			orbitFrom = -1;
			eaten = true;
			hero.form(Motion.HOOK_ORBIT_END, Motion.HOOK_ORBIT_END.ticks);
			hero.busyFor(10);
			arms.act(Arms.FREE);
			hero.after(9, () -> hero.sound(SoundEvents.CHAIN_FALL, 0.9F, 1.4F));
		}
	}

	// ---- Slingshot ----

	private boolean sling() {
		if (!canPay(config().hookSlingCost)) {
			return refuse("");
		}
		Vec3 eye = hero.player.getEyePosition(), end = eye.add(hero.look().scale(config().hookSlingRange));
		HitResult wall = hero.world().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, hero.player));
		if (wall.getType() == HitResult.Type.MISS) {
			return refuse("Nothing to hook there");
		}
		pay(config().hookSlingCost);
		turn++;
		point = wall.getLocation();
		slingFrom = now;
		clinging = false;
		hero.form(Motion.HOOK_THROW, Motion.HOOK_THROW.ticks);
		Net.sash(hero.player, point, 1);
		hero.sound(SoundEvents.TRIDENT_THROW.value(), 0.9F, 1.4F);
		hero.sound(SoundEvents.CHAIN_PLACE, 0.8F, 1.3F);
		return true;
	}

	private void flying() {
		int time = now - slingFrom;
		hero.busyFor(2);
		hero.noFallFor(60);
		if (time == 6) {
			clinging = true;
			arms.act(Arms.FLYING);
			hero.form(Motion.HOOK_PULL, Motion.HOOK_PULL.ticks);
			hero.soundAt(point, SoundEvents.TRIDENT_HIT, 1, 1.2F);
			hero.sound(SoundEvents.PHANTOM_SWOOP, 0.8F, 1.3F);
			hero.world().sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 16, 0.15, 0.15, 0.15, 0.4);
			Net.tell(hero.player, "ride", "sling " + point.x + " " + point.y + " " + point.z);
		} else if (time > 70) {
			unhook("end");
		}
	}

	/** Their own game does the flying, and says how it ended: let go early, launched, or held on all the way. */
	void unhook(String how) {
		if (slingFrom < 0 || !clinging) {
			return;
		}
		slingFrom = -1;
		clinging = false;
		arms.act(Arms.FREE);
		Net.sash(hero.player, point, 0);
		hero.noFallFor(80);
		if (how.equals("launch")) {
			hero.form(Motion.HOOK_FLY, Motion.HOOK_FLY.ticks);
			hero.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.8F, 1.4F);
		} else {
			hero.form(null, 0);
			hero.sound(SoundEvents.CHAIN_FALL, 0.8F, 1.4F);
		}
	}

	// ---- Shoulder Throw ----

	private boolean slam() {
		if (!canPay(config().hookSlamCost)) {
			return refuse("");
		}
		Mob best = null;
		double least = 99;
		for (Mob mob : Spell.around(hero.world(), hero.player.position(), config().hookSlamRange)) {
			if (Brain.isSteady(mob) && !Dungeon.isMini(mob) || Grip.isHeld(mob) || Brain.isUntouchable(mob) || Math.abs(mob.getY() - hero.player.getY()) > 2 || !hero.player.hasLineOfSight(mob)) {
				continue;
			}
			double score = mob.distanceTo(hero.player) + 3 * (1 - Spell.away(hero.player.position(), mob).dot(hero.ahead()));
			if (score < least) {
				least = score;
				best = mob;
			}
		}
		turn++;
		if (best == null) { // a short swing at nothing, for free
			hero.form(Motion.HOOK_MISS, Motion.HOOK_MISS.ticks);
			hero.busyFor(14);
			hero.sound(SoundEvents.PLAYER_ATTACK_WEAK, 0.8F, 0.9F);
			return true;
		}
		pay(config().hookSlamCost);
		victim = best;
		slamFrom = now;
		toward = Spell.away(hero.player.position(), best);
		double step = Math.max(0, best.distanceTo(hero.player) - 1.6 - best.getBbWidth() / 4);
		arms.act(Arms.THROWING);
		hero.form(Motion.HOOK_SLAM, Motion.HOOK_SLAM.ticks);
		hero.busyFor(Motion.HOOK_SLAM.ticks);
		hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 0.8F);
		Net.tell(hero.player, "ride", "slam " + Math.toDegrees(Math.atan2(-toward.x, toward.z)) + " " + toward.x * step + " " + toward.z * step);
		return true;
	}

	/** Nothing protects them while it lasts. Only the one on the hooks can't do anything about it. */
	private void throwing() {
		int time = now - slamFrom;
		Vec3 at = hero.player.position();
		hero.busyFor(2);
		if (time == 8) {
			if (!victim.isAlive() || victim.isRemoved() || victim.distanceTo(hero.player) > 3.6 + victim.getBbWidth() / 2) {
				meter = Math.min(100, meter + config().hookSlamCost); // it got away
				victim = null;
				reset();
				return;
			}
			Combat.hit(hero, victim, Hit.melee(config().hookSlamStrength * 0.08).using(weapon()).push(Vec3.ZERO));
			if (!victim.isAlive()) {
				victim = null;
				reset();
				return;
			}
			Grip.take(victim, hero);
			Net.grip(hero.player, Grip.SLAM, List.of(victim.getId()));
			hero.sound(SoundEvents.TRIDENT_HIT, 1, 0.9F);
			hero.sound(SoundEvents.CHAIN_HIT, 1, 1);
		} else if (time > 8 && time < 27) {
			if (!victim.isAlive() || victim.isRemoved()) {
				victim = null;
				Net.grip(hero.player, Grip.NONE, List.of());
				reset();
				return;
			}
			double over = (time - 8) / 19.0; // from in front of them, up over the shoulder, to behind
			Grip.hold(victim, at.add(toward.scale(1.4 - 2.6 * over)).add(0, Math.sin(over * Math.PI) * 1.4, 0));
			if (time == 17) {
				hero.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1, 0.6F);
			}
		} else if (time == 27) {
			Mob mob = victim;
			victim = null;
			Vec3 spot = at.subtract(toward.scale(1.5));
			Grip.free(mob, spot);
			Net.grip(hero.player, Grip.NONE, List.of());
			hero.soundAt(spot, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.2F, 0.8F);
			hero.soundAt(spot, SoundEvents.GENERIC_EXPLODE.value(), 0.5F, 1.2F);
			hero.world().sendParticles(ParticleTypes.CLOUD, spot.x, spot.y + 0.2, spot.z, 12, 0.4, 0.05, 0.4, 0.12);
			Net.crack(hero.world(), spot, 2.4, 26);
			Abilities.groundBurst(hero.world(), spot, 1.3, 16);
			Combat.hit(hero, mob, Hit.melee(config().hookSlamStrength * 0.92).using(weapon()).push(new Vec3(0, 0.08, 0)));
			if (mob.isAlive()) {
				if (Brain.isSteady(mob)) {
					Net.fell(mob, toward.scale(-1), 20); // down, but not out
				} else {
					Hammer.knockDown(hero, mob, toward.scale(-1), config().hookSlamStun);
				}
			}
		} else if (time >= Motion.HOOK_SLAM.ticks) {
			slamFrom = -1;
			arms.act(Arms.FREE);
		}
	}
}
