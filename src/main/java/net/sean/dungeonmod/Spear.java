package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Guard Spear. Left click is one precise thrust. Holding right click charges forward and carries along whoever the tip catches;
 * what happens to them depends on how the charge ends. Whichever way that is, everyone on the spear is let go of.
 */
final class Spear {
	private static final double HEAD = 2.7; // blocks from them to the tip
	private static final int SILENT = 7; // ticks without the button before it counts as let go

	private final Hero hero;
	private int now, turn, from = -1, held, pressed = -99, stuck;
	private boolean finishing;
	private Vec3 last = Vec3.ZERO;
	private final List<Mob> caught = new ArrayList<>();
	private final Map<Mob, Integer> bumped = new HashMap<>();

	Spear(Hero hero) {
		this.hero = hero;
	}

	private static Config.Weapons config() {
		return Config.get().weapons;
	}

	boolean isCharging() {
		return from >= 0;
	}

	int caught() {
		return caught.size();
	}

	/** Percent of the charge that's left. */
	int left() {
		return from < 0 ? 0 : Math.max(1, 100 - (now - from) * 100 / config().lanceTicks);
	}

	// ---- Thrust ----

	int thrust(Gear.Weapon weapon) {
		int ticks = Formulas.swing(weapon.type().swing, hero.stats()), id = ++turn;
		hero.form(Motion.SPEAR_JAB, ticks);
		hero.after(Math.max(1, Math.round(ticks * 0.3F)), () -> hero.sound(SoundEvents.SPEAR_ATTACK.value(), 0.9F, 1.1F));
		hero.after(Math.max(1, Math.round(ticks * 0.4F)), () -> {
			if (id != turn) {
				return;
			}
			stab(weapon);
		});
		return ticks;
	}

	/** Everyone on a line as long as the spear, the first one the hardest. */
	private void stab(Gear.Weapon weapon) {
			ServerPlayer player = hero.player;
			Vec3 eye = player.getEyePosition().add(0, -0.15, 0), end = eye.add(hero.look().scale(hero.reach(weapon.type().reach)));
			HitResult wall = hero.world().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
			Vec3 tip = wall.getLocation();
			List<Mob> line = hero.world().getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(eye, tip).inflate(1.5), mob -> Spell.isTarget(mob)
					&& (mob.getBoundingBox().inflate(0.2).contains(eye) || mob.getBoundingBox().inflate(0.2).clip(eye, tip).isPresent())).stream()
					.sorted(Comparator.comparingDouble(mob -> mob.distanceToSqr(player))).toList();
			for (int i = 0; i < 9; i++) {
				Vec3 at = eye.lerp(tip, 0.35 + i * 0.07);
				hero.world().sendParticles(ParticleTypes.CRIT, at.x, at.y - 0.15, at.z, 1, 0, 0, 0, 0);
			}
			if (!line.isEmpty()) {
				Vec3 push = hero.ahead().scale(0.32).add(0, 0.05, 0);
				Combat.hit(hero, line.getFirst(), Hit.melee(1).using(weapon).push(push));
				hero.sound(SoundEvents.SPEAR_HIT.value(), 0.9F, 1.1F);
				if (line.size() > 1 && line.get(1).distanceTo(line.getFirst()) < 2.2) { // whoever stands right behind them
					Combat.hit(hero, line.get(1), Hit.melee(config().thrustBehind / 100).using(weapon).push(push.scale(0.5)));
				}
			}
			Crates.sweep(player, 2.5);
	}

	// ---- Lance Dash ----

	/** Right click, every tick it's down. */
	void press() {
		held = now;
		if (from < 0 && !finishing && hero.isReady(Abilities.LANCE)) {
			turn++;
			from = now;
			stuck = 0;
			last = hero.player.position();
			bumped.clear();
			hero.form(Motion.SPEAR_LANCE, 20);
			hero.arms.act(Arms.CHARGING);
			hero.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1, 0.8F);
			hero.casted(Abilities.get(Abilities.LANCE));
			Net.tell(hero.player, "ride", "lance " + config().lanceSpeed / 20 + " " + config().lanceTurn / 20);
		}
	}

	void letGo() {
		if (from >= 0) {
			release();
		}
	}

	/** Left click. Holding it since before the charge doesn't count, only a new press does. */
	boolean primary() {
		boolean fresh = now - pressed > 3;
		pressed = now;
		if (from >= 0) {
			if (fresh) {
				finish();
			}
			return true;
		}
		return finishing;
	}

	void tick(boolean helpless) {
		now++;
		if (from < 0) {
			return;
		}
		if (helpless) {
			reset();
			return;
		}
		hero.busyFor(2);
		hero.quietBuff("lance", StatBlock.of(Stat.TOUGHNESS, config().lanceGuard), 3);
		Vec3 at = hero.player.position(), ahead = hero.ahead(), side = new Vec3(-ahead.z, 0, ahead.x);
		int time = now - from;
		if (now - held > SILENT || time >= config().lanceTicks) {
			release();
			return;
		}
		stuck = time > 8 && at.subtract(last).horizontalDistance() < config().lanceSpeed / 20 * 0.3 ? stuck + 1 : 0;
		last = at;
		Vec3 chest = at.add(0, 1.1, 0);
		if (stuck >= 4 || hero.world().clip(new ClipContext(chest, chest.add(ahead.scale(HEAD - 0.2)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, hero.player)).getType() != HitResult.Type.MISS) {
			crash();
			return;
		}
		if (time % 4 == 0) {
			hero.sound(SoundEvents.HORSE_GALLOP, 0.35F, 0.9F);
			hero.world().sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.1, at.z, 2, 0.2, 0.05, 0.2, 0.02);
		}
		caught.removeIf(mob -> !mob.isAlive() || mob.isRemoved() || !Grip.isHeld(mob));
		Gear.Weapon weapon = Gear.held(hero.player);
		for (Mob mob : Spell.around(hero.world(), at, 5)) {
			if (Grip.isHeld(mob)) {
				continue;
			}
			Vec3 to = mob.position().subtract(at);
			double half = mob.getBbWidth() / 2, along = to.dot(ahead), across = to.dot(side);
			if (along < -0.5 || along > HEAD + 1.6 || Math.abs(to.y) > 2.2) {
				continue;
			}
			Vec3 aside = side.scale(across < 0 ? -1 : 1).add(ahead.scale(0.3)).normalize();
			if (Brain.isSteady(mob)) {
				boolean mini = Dungeon.isMini(mob);
				if (!mini && along > 0 && along < HEAD + half && Math.abs(across) < 0.3 + half || mini && along > 0 && along < 0.6 + half && Math.abs(across) < 0.2 + half) {
					crash(); // a boss is a wall
					return;
				}
				if (mini && along < HEAD + half && Math.abs(across) < 0.35 + half && bump(mob, 6)) {
					Combat.hit(hero, mob, Hit.melee(0.3).using(weapon).push(aside.scale(0.7)));
					Vec3 off = aside.scale(0.45);
					mob.push(off.x, 0.05, off.z);
					hero.sound(SoundEvents.SHIELD_BLOCK.value(), 0.8F, 0.7F);
				}
				continue;
			}
			boolean head = Math.abs(across) < config().lanceWidth / 2 + Math.max(0.12, half - 0.18) && along < HEAD + 0.6 + half && (along > HEAD - 1.6 || time < 8 && along > 0.2);
			if (head && caught.size() < config().lanceMost) {
				catchIt(mob);
			} else if ((head || Math.abs(across) < config().lanceWidth / 2 + 0.35 + half && along < HEAD + 0.4 && along > 0) && bump(mob, 8)) {
				Combat.hit(hero, mob, Hit.melee(config().lanceBump).using(weapon).push(aside.scale(head ? 0.75 : 0.55).add(0, 0.12, 0)));
				hero.sound(SoundEvents.PLAYER_ATTACK_WEAK, 0.7F, 0.8F);
			}
		}
		for (int i = 0; i < caught.size(); i++) {
			Grip.hold(caught.get(i), spot(at, ahead, i));
		}
	}

	private boolean bump(Mob mob, int rest) {
		if (bumped.getOrDefault(mob, -99) > now - rest) {
			return false;
		}
		bumped.put(mob, now);
		return true;
	}

	/** The newest one is at the tip, and pushes the others down the shaft. */
	private Vec3 spot(Vec3 at, Vec3 ahead, int i) {
		return at.add(ahead.scale(2.3 - 0.4 * (caught.size() - 1 - i))).add(0, 0.05, 0);
	}

	private void catchIt(Mob mob) {
		Combat.hit(hero, mob, Hit.melee(config().lanceCatch).using(Gear.held(hero.player)).push(Vec3.ZERO)); // before it's held, or nothing could touch it
		if (!mob.isAlive()) {
			return;
		}
		Grip.take(mob, hero);
		caught.add(mob);
		show(Grip.LANCE);
		hero.sound(SoundEvents.SPEAR_HIT.value(), 1, 0.8F + caught.size() * 0.08F);
		hero.sound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.7F, 0.8F + caught.size() * 0.15F);
		hero.world().sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY(0.6), mob.getZ(), 10, 0.2, 0.2, 0.2, 0.3);
	}

	private void show(int how) {
		Net.grip(hero.player, how, caught.stream().map(Mob::getId).toList());
	}

	private void stop() {
		from = -1;
		hero.cool(Abilities.LANCE, config().lanceCooldown);
		hero.restPrimary(4);
	}

	private interface Then {
		void go(Mob mob, int i, int all);
	}

	/** Every way out of the charge comes through here. */
	private void freeAll(java.util.function.IntFunction<Vec3> where, Then then) {
		List<Mob> all = List.copyOf(caught);
		caught.clear();
		for (int i = 0; i < all.size(); i++) {
			Mob mob = all.get(i);
			Grip.free(mob, where.apply(i));
			if (mob.isAlive() && !mob.isRemoved()) {
				then.go(mob, i, all.size());
			}
		}
		Net.grip(hero.player, Grip.NONE, List.of());
	}

	/** Nobody moves until this one's over. */
	private int begin(Motion motion, boolean rooted) {
		int id = ++turn;
		finishing = true;
		hero.form(motion, motion.ticks);
		hero.busyFor(motion.ticks);
		Net.tell(hero.player, "ride", rooted ? "hold " + motion.ticks : "slow");
		hero.after(motion.ticks, () -> {
			if (id == turn) {
				finishing = false;
				hero.arms.act(Arms.FREE);
			}
		});
		return id;
	}

	private Vec3 side() {
		return new Vec3(-hero.ahead().z, 0, hero.ahead().x);
	}

	private void release() {
		stop();
		int id = begin(Motion.SPEAR_DRIVE, false);
		hero.arms.act(Arms.FREE);
		Gear.Weapon weapon = Gear.held(hero.player);
		hero.after(2, () -> hero.sound(SoundEvents.SPEAR_ATTACK.value(), 1, 0.8F));
		hero.after(4, () -> {
			if (id != turn) {
				return;
			}
			Vec3 at = hero.player.position(), ahead = hero.ahead(), side = side();
			if (caught.isEmpty()) { // a plain stab at whoever is right in front
				stab(weapon);
			}
			if (!caught.isEmpty()) {
				hero.sound(SoundEvents.SPEAR_HIT.value(), 1, 0.7F);
				hero.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1, 0.8F);
			}
			List<Vec3> spots = spots(at, ahead);
			freeAll(spots::get, (mob, i, all) -> Combat.hit(hero, mob, Hit.melee(config().releaseStrength).using(weapon)
					.push(ahead.add(side.scale((i - (all - 1) / 2.0) * 0.22)).normalize().scale(config().releasePush * (0.8 + i * 0.12)).add(0, 0.28, 0)).with(Status.BLEED, config().lanceBleed, 2)));
		});
	}

	private List<Vec3> spots(Vec3 at, Vec3 ahead) {
		List<Vec3> spots = new ArrayList<>();
		for (int i = 0; i < caught.size(); i++) {
			spots.add(spot(at, ahead, i));
		}
		return spots;
	}

	private void crash() {
		stop();
		Vec3 at = hero.player.position(), ahead = hero.ahead(), side = side(), tip = at.add(ahead.scale(HEAD)).add(0, 1.2, 0);
		Gear.Weapon weapon = Gear.held(hero.player);
		hero.sound(SoundEvents.ANVIL_LAND, 0.6F, 0.8F);
		hero.sound(SoundEvents.SHIELD_BLOCK.value(), 1, 0.6F);
		hero.world().sendParticles(ParticleTypes.CRIT, tip.x, tip.y, tip.z, 20, 0.3, 0.3, 0.3, 0.4);
		List<Vec3> spots = spots(at, ahead);
		freeAll(spots::get, (mob, i, all) -> Combat.hit(hero, mob, Hit.melee(config().lanceBump).using(weapon)
				.push(side.scale((i - (all - 1) / 2.0) * 0.35).subtract(ahead.scale(0.12)).add(0, 0.2, 0))));
		begin(Motion.SPEAR_CRASH, true);
		hero.arms.act(Arms.FREE);
	}

	/** Left click: with nobody caught it ends in a stab, with a few they're ripped back into a cut, and with four or five it's the vault. */
	private void finish() {
		int many = caught.size();
		if (many == 0) { // nobody on it: the same stab as letting go
			release();
			return;
		}
		stop();
		hero.arms.act(Arms.FINISHING);
		if (many < 4) {
			reversal();
		} else {
			vault(many);
		}
	}

	private void reversal() {
		int id = begin(Motion.SPEAR_REVERSAL, true);
		show(Grip.REVERSAL);
		Vec3 at = hero.player.position(), ahead = hero.ahead(), side = side();
		Gear.Weapon weapon = Gear.held(hero.player);
		hero.after(4, () -> {
			if (id == turn) {
				hero.sound(SoundEvents.MACE_SMASH_GROUND, 0.9F, 0.8F);
				Abilities.groundBurst(hero.world(), at.add(ahead.scale(2.4)), 0.8, 8);
			}
		});
		hero.after(8, () -> hero.sound(SoundEvents.TRIDENT_RETURN, 0.9F, 1.3F));
		hero.after(17, () -> hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.2F));
		int many = caught.size();
		hero.after(19, () -> {
			if (id != turn) {
				return;
			}
			hero.sound(SoundEvents.PLAYER_ATTACK_CRIT, 1, 0.7F);
			hero.sound(SoundEvents.SPEAR_HIT.value(), 1, 0.8F);
			Vec3 sweep = at.add(ahead.scale(1.5));
			hero.world().sendParticles(ParticleTypes.SWEEP_ATTACK, sweep.x, sweep.y + 1.1, sweep.z, 2, 0.3, 0.1, 0.3, 0);
			freeAll(i -> at.add(ahead.scale(1.5)).add(side.scale((i - (many - 1) / 2.0) * 0.8)), (mob, i, all) -> Combat.hit(hero, mob, Hit.melee(config().reversalStrength).using(weapon)
					.push(ahead.add(side.scale(0.3 + (i - (all - 1) / 2.0) * 0.3)).normalize().scale(1.05).add(0, 0.2, 0))));
		});
	}

	private void vault(int many) {
		int id = begin(Motion.SPEAR_VAULT, true);
		show(Grip.VAULT);
		Vec3 at = hero.player.position(), ahead = hero.ahead(), side = side();
		Gear.Weapon weapon = Gear.held(hero.player);
		hero.after(5, () -> {
			hero.sound(SoundEvents.MACE_SMASH_GROUND, 1, 0.7F);
			Abilities.groundBurst(hero.world(), at.add(ahead.scale(2.4)), 1, 10);
		});
		hero.after(12, () -> {
			if (id == turn) {
				hero.safeFor(24); // they're up in the air, even if the game thinks they never left the ground
			}
		});
		hero.after(18, () -> {
			if (id != turn) {
				return;
			}
			hero.sound(SoundEvents.PHANTOM_SWOOP, 1, 1.1F);
			List<Vec3> spots = spots(at, ahead);
			freeAll(spots::get, (mob, i, all) -> {
				double far = mob.position().subtract(at).dot(ahead);
				Vec3 toss = ahead.scale((1.6 + i % 2 * 1.2 - far) * 0.12).add(side.scale((i - (all - 1) / 2.0) * 0.16)).add(0, 0.42 + i * 0.02, 0);
				Status.put(mob, Status.STUN, 20, 1, 0, hero);
				mob.setDeltaMovement(toss);
				mob.needsSync = true;
			});
		});
		hero.after(25, () -> hero.sound(SoundEvents.SPEAR_ATTACK.value(), 1, 1.3F));
		hero.after(35, () -> {
			if (id != turn) {
				return;
			}
			Vec3 spot = at.add(ahead.scale(1.9));
			double radius = config().vaultRadius, strength = many > 4 ? config().vaultFive : config().vaultFour;
			hero.soundAt(spot, SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 0.9F);
			hero.soundAt(spot, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.8F);
			hero.world().sendParticles(ParticleTypes.CLOUD, spot.x, spot.y + 0.2, spot.z, 16, 0.6, 0.05, 0.6, 0.15);
			Net.crack(hero.world(), spot, radius, 22);
			Abilities.groundBurst(hero.world(), spot, radius * 0.6, 20);
			Spell.ripple(hero.world(), spot, radius, 0xE9D3A8);
			for (Mob mob : Spell.around(hero.world(), spot, radius)) {
				double far = Math.min(1, new Vec3(mob.getX() - spot.x, 0, mob.getZ() - spot.z).length() / radius);
				Combat.hit(hero, mob, Hit.melee(strength * (1 - 0.3 * far)).using(weapon).push(Spell.away(spot, mob).scale(0.9 * (1 - 0.55 * far)).add(0, 0.3 * (1 - 0.55 * far), 0)).with(Status.STUN, config().vaultStun));
			}
		});
	}

	void reset() {
		boolean busy = from >= 0 || finishing;
		if (from >= 0) {
			hero.cool(Abilities.LANCE, config().lanceCooldown);
		}
		turn++;
		from = -1;
		finishing = false;
		caught.clear();
		Grip.freeAll(hero);
		if (busy) {
			hero.arms.act(Arms.FREE);
			hero.form(null, 0);
			Net.tell(hero.player, "ride", "stop");
		}
	}
}
