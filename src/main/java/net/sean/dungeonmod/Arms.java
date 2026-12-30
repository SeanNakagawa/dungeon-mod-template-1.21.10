package net.sean.dungeonmod;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The melee weapons that have a right click of their own, and what each of them keeps track of: a shortsword's Momentum, a dagger's
 * way back, a flail's chain and a longsword's Guard Integrity. The main hand decides which one it is. Everything here happens on
 * the server, one of these for each player. Every number is in Config, under weapons.
 */
public final class Arms {
	private static final int SHADOW = 0x3A1F63, STEEL = 0xFFB9BECC, BLOOD = 0xFFD8323A, LET_GO = 3; // ticks without the button before it counts as let go

	/** Everyone's game knows who's blocking, since it changes how they stand. */
	private static final AttachmentType<Boolean> BLOCKING = AttachmentRegistry.create(DungeonMod.id("blocking"),
			builder -> builder.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));

	/** What someone's whole body is busy with. Everyone's game knows, since it changes the camera and whether they can jump. */
	public static final int FREE = 0, CHARGING = 1, FINISHING = 2, TURNING = 3, THROWING = 4, FLYING = 5, STORMING = 6, BRACING = 7, BULLDOZING = 8, KNEELING = 9, HOVERING = 10, COUNTERING = 11, WARDING = 12;
	private static final AttachmentType<Integer> ACTION = AttachmentRegistry.create(DungeonMod.id("action"),
			builder -> builder.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all()));

	private final Hero hero;
	private int now, held = -99;
	private double spare; // parts of a tick left over, so small speed bonuses add up

	private int momentum, momentumUntil, landed;
	private Vec3 back;
	private int backFrom, backUntil;
	private Flail flail;
	private int woundAt = -1;
	private float guard = 100;
	private int guardRests, counterUntil = -1, side = 1;
	private boolean blocking;
	final Hammer hammer;
	final Spear spear;
	final Hooks hooks;
	final Axe axe;

	Arms(Hero hero) {
		this.hero = hero;
		hammer = new Hammer(hero, this);
		spear = new Spear(hero);
		hooks = new Hooks(hero, this);
		axe = new Axe(hero);
	}

	public static void register() {
		// Loads the class, which registers the attachment.
	}

	private static Config.Weapons config() {
		return Config.get().weapons;
	}

	/** Works on both sides. */
	public static boolean isBlocking(Player player) {
		return player.getAttachedOrElse(BLOCKING, false);
	}

	public static int action(Player player) {
		return player.getAttachedOrElse(ACTION, FREE);
	}

	void act(int what) {
		if (what == FREE) {
			hero.player.removeAttached(ACTION);
		} else {
			hero.player.setAttached(ACTION, what);
		}
	}

	/** Weapons where right click is something you hold down. */
	public static boolean isHeld(WeaponType type) {
		return type == WeaponType.CHAIN || type == WeaponType.LONGSWORD || type == WeaponType.SPEAR || type == WeaponType.HOOKS || type == WeaponType.HANDBOWS;
	}

	// ---- Every tick ----

	void tick() {
		now++;
		if (momentum > 0 && now >= momentumUntil) {
			momentum--;
			momentumUntil = now + config().momentumFade;
		}
		if (back != null && now >= backUntil) {
			endRush();
		}
		boolean helpless = Status.isHelpless(hero.player) || Downed.is(hero.player);
		hammer.tick();
		spear.tick(helpless);
		hooks.tick(helpless);
		axe.tick(helpless);
		if (woundAt >= 0) {
			if (helpless) {
				woundAt = -1;
				Net.play(hero.player, null);
				hero.form(null, 0);
			} else {
				wind();
			}
		}
		if (flail != null) {
			flail.tick();
		}
		if (blocking) {
			hold(helpless);
		} else if (now >= guardRests) {
			guard = Math.min(100, guard + config().guardRefill / 20);
		}
	}

	/** Puts everything away: another weapon came out, they went down, or a run starts or ends. Guard Integrity stays as it is. */
	void reset() {
		momentum = landed = 0;
		if (back != null) {
			endRush();
		}
		hero.endBuff("phantom_rush");
		woundAt = -1;
		held = -99;
		hammer.reset();
		spear.reset();
		hooks.reset();
		axe.reset();
		if (flail != null) {
			flail.remove();
			flail = null;
			hero.restPrimary(0);
		}
		if (blocking) {
			lower();
		}
	}

	/** Right click with whatever's in the main hand. For the ones you hold, this comes every tick. */
	void secondary() {
		if (!Gear.isWeapon(hero.player.getMainHandItem())) {
			return;
		}
		switch (Gear.held(hero.player).type()) {
			case SHORTSWORD -> {
				if (hero.isReady(Abilities.FLURRY)) {
					flurry();
				}
			}
			case DAGGER -> {
				if (back != null) {
					if (now >= backFrom) {
						dash(back, config().returnTicks, true);
					}
				} else if (hero.isReady(Abilities.RUSH)) {
					rush();
				}
			}
			case CHAIN -> {
				held = now;
				if (woundAt < 0 && flail == null && hero.isReady(Abilities.CYCLONE)) {
					woundAt = now;
					hero.play(Move.SPIN);
					hero.form(Motion.FLAIL_SPIN, 20);
					hero.sound(SoundEvents.CHAIN_PLACE, 1, 0.7F);
				}
			}
			case LONGSWORD -> {
				held = now;
				if (!blocking && guard >= config().guardStart && hero.isReady(Abilities.STANCE)) {
					raise();
				}
			}
			case AXE -> axe.press();
			case HAMMER -> hammer.shatter();
			case SPEAR -> spear.press();
			case HOOKS -> hooks.press();
			default -> {
			}
		}
	}

	/** Right click came up. how is empty when they meant it, and not when a menu opened or something like that. */
	void release(String how) {
		held = -99;
		spear.letGo();
		hooks.letGo(how.isEmpty());
		hero.shots.letGo();
	}

	/** Left click while the right one is doing something. Returns whether it was for us. */
	boolean primary() {
		WeaponType type = Gear.held(hero.player).type();
		if (type == WeaponType.HAMMER) {
			hammer.press();
		} else if (type == WeaponType.SPEAR) {
			return spear.primary();
		} else if (type == WeaponType.HOOKS) {
			return hooks.primary();
		}
		if (blocking) {
			counter();
			return true;
		}
		return woundAt >= 0;
	}

	// ---- For the screen ----

	/** Momentum out of 10, whatever the most is. */
	int shownMomentum() {
		return Math.round(momentum * 10F / Math.max(1, config().momentumMost));
	}

	/** Percent left to go back, or 0. */
	int shownReturn() {
		return back == null || now < backFrom ? 0 : Math.max(1, (backUntil - now) * 100 / Math.max(1, backUntil - backFrom));
	}

	/** How far a held attack is charged, 0 to 100. */
	int shownCharge() {
		return woundAt < 0 ? 0 : Math.max(1, Math.round(charge() * 100));
	}

	public float guard() {
		return guard;
	}

	public int momentum() {
		return momentum;
	}

	public boolean canReturn() {
		return back != null;
	}

	public boolean isOut() {
		return flail != null;
	}

	/** The hammer's Momentum, 0 to 4. */
	public int hammerStage() {
		return hammer.stage();
	}

	/** Whether it's still in front of them after the first swing. */
	public boolean isHammerUp() {
		return hammer.isLeft();
	}

	/** Whether an axe is dragging someone in, or dragging its owner along. */
	public boolean isHauling() {
		return axe.isPulling();
	}

	/** Percent of the time left to go straight to the axe's slam. */
	public int slamLeft() {
		return axe.shownSlam();
	}

	public boolean isCharging() {
		return spear.isCharging();
	}

	public int caught() {
		return spear.caught();
	}

	public float hookMeter() {
		return hooks.meter();
	}

	public void setHookMeter(float amount) {
		hooks.setMeter(amount);
	}

	/** What the Hook Swords are doing: "", "listen", "guard", "linked", "sling" or "slam". */
	public String hooksDoing() {
		return hooks.isLinked() ? "linked" : hooks.isFlying() ? "sling" : hooks.isThrowing() ? "slam" : hooks.isGuarding() ? "guard" : hooks.isListening() ? "listen" : "";
	}

	/** For testing. */
	public void setGuard(float amount) {
		guard = amount;
	}

	// ---- Shared ----

	/** Whole ticks to wait. What's left over counts toward the next one, or 2% faster would never be faster at all. */
	int beat(double ticks) {
		spare += ticks;
		int whole = Math.max(1, (int) Math.floor(spare));
		spare = Math.max(-1, Math.min(1, spare - whole));
		return whole;
	}

	double swing(Gear.Weapon weapon) {
		return weapon.type().swing / (1 + hero.stats().get(Stat.ATTACK_SPEED) / 100.0);
	}

	/** Hits everyone in front. Returns how many. */
	private int cut(Gear.Weapon weapon, double strength, double reach, double arc, Vec3 push, double lift) {
		ServerPlayer player = hero.player;
		double far = hero.reach(reach);
		Vec3 spot = player.position().add(hero.ahead().scale(far * 0.48));
		hero.world().sendParticles(ParticleTypes.SWEEP_ATTACK, spot.x, spot.y + 1.1, spot.z, 1, 0, 0, 0, 0);
		Area area = Area.cone(player.getX(), player.getZ(), player.getYRot(), Math.min(359, arc + hero.stats().get(Stat.BRUTE) / 3), far);
		int hits = 0;
		for (Mob mob : Spell.around(hero.world(), player.position(), far)) {
			if (area.contains(mob.getX(), mob.getZ(), mob.getBbWidth() / 2) || mob.distanceTo(player) < 1.3) {
				Hit hit = Hit.melee(strength).using(weapon).push(push.add(0, lift, 0));
				if (weapon.type() == WeaponType.DAGGER && isBehind(mob)) {
					hit.crit(config().backCrit);
				}
				if (Combat.hit(hero, mob, hit)) {
					hits++;
				}
			}
		}
		Crates.sweep(player, far);
		return hits;
	}

	/** Whether we're standing at its back. */
	private boolean isBehind(Mob mob) {
		double yaw = Math.toRadians(mob.yBodyRot);
		Vec3 facing = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw)), to = hero.player.position().subtract(mob.position());
		return new Vec3(to.x, 0, to.z).normalize().dot(facing) < -0.3;
	}

	// ---- Shortsword: Duelist's Rhythm, Momentum and Blade Flurry ----

	private double haste() {
		return 1 + momentum * config().momentumSpeed / 100;
	}

	private void gain() {
		int most = config().momentumMost;
		momentumUntil = now + config().momentumTicks;
		if (momentum < most && ++momentum == most) {
			hero.sound(SoundEvents.NOTE_BLOCK_PLING.value(), 0.35F, 1.7F);
			hero.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.7F, 1.6F);
		}
	}

	/** Main, off, thrust, off, then both at once. With one sword, the same hand swings back instead. */
	int rhythm(Gear.Weapon weapon, int step) {
		Gear.Weapon second = Gear.second(hero.player);
		int beat = step % 5;
		boolean last = beat == 4, off = beat == 1 || beat == 3;
		hero.play(last ? second != null ? Move.CROSS : Move.SLASH_RIGHT : beat == 2 ? Move.LUNGE : !off ? Move.SLASH_RIGHT : second != null ? Move.SLASH_LEFT : Move.BACKHAND);
		hero.after(last && second != null ? 4 : 2, () -> {
			int hits = last ? cross(weapon, second, config().finisher) : cut(off && second != null ? second : weapon, 1, WeaponType.SHORTSWORD.reach, beat == 2 ? 70 : 130, hero.ahead().scale(0.1), 0.03);
			if (!last) {
				hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.25F + beat * 0.06F);
			}
			if (hits > 0) { // a miss costs nothing, it only fades when nobody has been hit for a while
				gain();
			}
			shine();
		});
		return beat(swing(weapon) * (second != null ? 0.68 : 1) / haste() * (last ? 1.9 : 1));
	}

	/** Both blades through the middle. Each does its own damage, for half the strength each. */
	private int cross(Gear.Weapon weapon, Gear.Weapon second, double strength) {
		Vec3 push = hero.ahead().scale(0.45);
		int hits = cut(weapon, second == null ? strength : strength / 2, WeaponType.SHORTSWORD.reach + 0.4, 130, push, 0.1);
		if (second != null) {
			cut(second, strength / 2, WeaponType.SHORTSWORD.reach + 0.4, 130, push, 0.1);
		}
		hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.8F);
		if (hits > 0) {
			hero.sound(SoundEvents.PLAYER_ATTACK_CRIT, 0.8F, 0.8F);
		}
		Vec3 middle = hero.player.position().add(hero.ahead().scale(1.9)).add(0, 1.1, 0), across = new Vec3(-hero.ahead().z, 0, hero.ahead().x);
		for (int i = -6; i <= 6; i++) { // an X in the air
			for (int way : new int[] {-1, 1}) {
				Vec3 at = middle.add(across.scale(i * 0.16)).add(0, i * way * 0.13, 0);
				hero.world().sendParticles(new DustParticleOptions(isFull() ? 0xFF3B30 : 0xE9EDF5, 0.9F), at.x, at.y, at.z, 1, 0, 0, 0, 0);
			}
		}
		return hits;
	}

	private boolean isFull() {
		return momentum >= config().momentumMost;
	}

	/** A red edge on every swing at full Momentum. */
	private void shine() {
		if (isFull()) {
			Vec3 at = hero.player.position().add(hero.ahead().scale(1.6)).add(0, 1.1, 0);
			hero.world().sendParticles(new DustParticleOptions(0xFF3B30, 1), at.x, at.y, at.z, 9, 0.6, 0.15, 0.6, 0);
		}
	}

	private void flurry() {
		Gear.Weapon weapon = Gear.held(hero.player), second = Gear.second(hero.player);
		int strikes = second != null ? config().flurryStrikes : Math.max(2, config().flurryStrikes / 2);
		double each = 2.4 / haste();
		int end = (int) Math.round(strikes * each);
		hero.cool(Abilities.FLURRY, config().flurryCooldown);
		hero.busyFor(end + 8);
		landed = 0;
		for (int i = 0; i < strikes; i++) {
			int strike = i;
			boolean last = i == strikes - 1, off = second != null && i % 2 == 1;
			hero.after(1 + (int) Math.round(i * each) + (last ? 1 : 0), () -> {
				if (Gear.held(hero.player).type() != WeaponType.SHORTSWORD || Status.isHelpless(hero.player) || Downed.is(hero.player)) {
					return;
				}
				int hits;
				if (last) {
					hero.play(second != null ? Move.CROSS : Move.SLASH_RIGHT);
					hero.after(3, () -> flurried(cross(weapon, second, config().finisher)));
					return;
				}
				hero.play(off ? Move.CUT_LEFT : strike % 4 == 2 ? Move.LUNGE : second == null && strike % 2 == 1 ? Move.BACKHAND : Move.CUT_RIGHT);
				hits = cut(off ? second : weapon, config().flurryStrength, WeaponType.SHORTSWORD.reach, 120, hero.ahead().scale(0.06), 0.02);
				hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F, 1.4F + strike * 0.05F);
				flurried(hits);
				shine();
			});
		}
		hero.casted(Abilities.get(Abilities.FLURRY));
	}

	/** Every second strike that lands is another stack, and none of them use any up. */
	private void flurried(int hits) {
		if (hits > 0) {
			momentumUntil = now + config().momentumTicks;
			if (++landed % 2 == 0) {
				gain();
			}
		}
	}

	// ---- Dagger: Flurry Strikes and Phantom Rush ----

	/** One attack is four strikes, stabs and slashes in turn. A different weapon in the other hand slows all of them. */
	int stabs(Gear.Weapon weapon, int step) {
		Gear.Weapon second = Gear.second(hero.player);
		double each = swing(weapon) * (second != null ? 0.68 : 1) / (second != null && second.type() != WeaponType.DAGGER ? 1 - config().oddPair / 100 : 1);
		for (int i = 0; i < 4; i++) {
			boolean off = second != null && i % 2 == 1, stab = (i + step) % 4 == 0 || (i + step) % 4 == 3;
			Gear.Weapon used = off ? second : weapon;
			hero.after(1 + (int) Math.round(i * each), () -> {
				if (Gear.held(hero.player).type() != WeaponType.DAGGER || Status.isHelpless(hero.player) || Downed.is(hero.player)) {
					return;
				}
				hero.play(stab ? off ? Move.STAB_LEFT : Move.STAB_RIGHT : off ? Move.CUT_LEFT : Move.CUT_RIGHT);
				hero.sound(SoundEvents.PLAYER_ATTACK_WEAK, 0.7F, stab ? 1.7F : 1.5F);
				cut(used, 1, used.type().reach, stab ? 70 : 100, hero.ahead().scale(0.05), 0.02);
			});
		}
		return beat(each * 4.3);
	}

	/** The way back is gone, taken or not. Only now does Phantom Rush start to rest. */
	private void endRush() {
		back = null;
		hero.cool(Abilities.RUSH, config().rushCooldown);
	}

	private void rush() {
		ServerPlayer player = hero.player;
		Input keys = player.getLastClientInput();
		Vec3 ahead = hero.ahead(), left = new Vec3(ahead.z, 0, -ahead.x);
		Vec3 way = ahead.scale((keys.forward() ? 1 : 0) - (keys.backward() ? 1 : 0)).add(left.scale((keys.left() ? 1 : 0) - (keys.right() ? 1 : 0)));
		way = way.lengthSqr() < 0.01 ? ahead : way.normalize();
		// As far as there's room, a little at a time.
		Vec3 from = player.position(), to = from;
		AABB body = player.getBoundingBox().deflate(0.02);
		for (double far = 0.2; far <= config().rushDistance; far += 0.2) {
			if (!player.level().noCollision(player, body.move(way.scale(far)))) {
				break;
			}
			to = from.add(way.scale(far));
		}
		int ticks = Math.max(1, (int) Math.round(config().rushTicks * from.distanceTo(to) / config().rushDistance));
		dash(to, ticks, false);
		back = from;
		backFrom = now + Math.max(ticks + 1, 5); // the first press may still be on its way
		backUntil = backFrom + config().returnWindow;
		hero.buff("phantom_rush", StatBlock.of(Stat.ATTACK_SPEED, config().rushSpeed), backUntil - now);
		hero.casted(Abilities.get(Abilities.RUSH));
	}

	/** Through the air in a straight line. The player's own game does the moving, and at the end the server has the last word. */
	private void dash(Vec3 to, int ticks, boolean home) {
		ServerPlayer player = hero.player;
		Gear.Weapon weapon = Gear.held(player);
		Vec3 from = player.position(), each = to.subtract(from).scale(1.0 / ticks);
		if (home) {
			endRush();
			hero.endBuff("phantom_rush");
		}
		hero.safeFor(home ? config().returnSafe : config().rushSafe);
		hero.busyFor(ticks);
		hero.noFallFor(20);
		hero.play(Move.DASH);
		hero.sound(SoundEvents.ENDERMAN_TELEPORT, 0.45F, home ? 1.9F : 1.6F);
		hero.sound(SoundEvents.PHANTOM_SWOOP, 0.6F, home ? 1.8F : 1.4F);
		Net.tell(player, "dash", each.x + " " + each.y + " " + each.z + " " + ticks);
		Set<Mob> done = new HashSet<>();
		hero.repeat(ticks + 1, tick -> {
			Vec3 at = from.lerp(to, Math.min(1, (tick + 0.5) / ticks));
			shadow(at);
			if (!home && tick < ticks) {
				for (Mob mob : Spell.around(hero.world(), at, 1.5)) {
					if (done.add(mob)) {
						Combat.hit(hero, mob, Hit.melee(config().rushStrength).using(weapon).push(Vec3.ZERO).with(Status.BLEED, config().bleedTicks, 2));
					}
				}
			}
			if (tick == ticks && (home || player.position().distanceTo(to) > 0.4)) {
				Net.tell(player, "dash", "0 0 0 0"); // stop first, or they'd drift on from there
				player.setDeltaMovement(Vec3.ZERO);
				player.teleportTo(to.x, to.y, to.z);
			}
		});
	}

	/** What's left of them in the air for a moment. */
	private void shadow(Vec3 at) {
		DustParticleOptions dust = new DustParticleOptions(SHADOW, 1.7F);
		hero.world().sendParticles(dust, at.x, at.y + 0.9, at.z, 26, 0.16, 0.5, 0.16, 0);
		hero.world().sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.8, at.z, 4, 0.12, 0.4, 0.12, 0.005);
	}

	// ---- Flail: Chain Strike and Chain Cyclone ----

	/** Out at whoever you're pointing at. The next one waits until it's back. */
	int launch(Gear.Weapon weapon, int step) {
		if (flail != null) {
			return 1;
		}
		side = step % 2 == 0 ? 1 : -1;
		hero.play(side > 0 ? Move.LASH_RIGHT : Move.LASH_LEFT);
		hero.form(side > 0 ? Motion.FLAIL_LASH_RIGHT : Motion.FLAIL_LASH_LEFT, 10);
		boolean razor = Gear.has(hero.player.getMainHandItem(), Trait.RAZOR);
		flail = new Flail(weapon, razor ? State.CIRCLE : State.OUT, 0);
		return 200;
	}

	private float charge() {
		return woundAt < 0 ? 0 : Math.min(1, (now - woundAt) / (float) config().chargeTicks);
	}

	/** Round and round overhead for as long as they hold on. */
	private void wind() {
		int age = now - woundAt;
		if (now - held > LET_GO) {
			sweep();
			return;
		}
		float charge = charge();
		double turn = age * 0.45 + age * age * 0.012 * Math.min(1, 30F / Math.max(1, age)), far = 0.9 + charge * 0.8;
		Vec3 at = hero.player.position().add(Math.cos(turn) * far, 2.45, Math.sin(turn) * far);
		if (flail == null) {
			flail = new Flail(Gear.held(hero.player), State.WOUND, 0);
		}
		flail.show(at, true);
		hero.quietBuff("wound", StatBlock.of(Stat.MOVE_SPEED, -config().chargeSlow), 3);
		if (age % Math.max(4, 9 - Math.round(charge * 5)) == 0) {
			hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.35F, 0.6F + charge * 0.6F);
			hero.sound(SoundEvents.CHAIN_STEP, 0.7F, 0.8F + charge * 0.5F);
		}
		if (age == config().chargeTicks) {
			hero.sound(SoundEvents.NOTE_BLOCK_PLING.value(), 0.5F, 1.5F);
			Spell.ripple(hero.world(), hero.player.position().add(0, 2.2, 0), 1.7, 0xFFF1B8);
		}
		if (age % 300 == 299) {
			hero.play(Move.SPIN);
		}
	}

	private void sweep() {
		float charge = charge();
		woundAt = -1;
		side = -side;
		hero.cool(Abilities.CYCLONE, config().cycloneCooldown);
		hero.play(side > 0 ? Move.SWEEP_RIGHT : Move.SWEEP_LEFT);
		hero.form(side > 0 ? Motion.FLAIL_SWEEP_RIGHT : Motion.FLAIL_SWEEP_LEFT, 15);
		hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.55F);
		hero.sound(SoundEvents.CHAIN_BREAK, 1.2F, 0.7F);
		hero.sound(SoundEvents.MACE_SMASH_AIR, 0.6F + charge * 0.5F, 0.8F);
		Vec3 from = flail == null ? hero.hand() : flail.at;
		if (flail != null) {
			flail.remove();
		}
		flail = new Flail(Gear.held(hero.player), State.SWEEP, charge);
		flail.at = from;
		hero.restPrimary(200);
		hero.casted(Abilities.get(Abilities.CYCLONE));
	}

	private enum State { WOUND, OUT, CIRCLE, SWEEP, BACK }

	/** The head on its chain. client/Chains draws the chain itself, from the hand to wherever this says the head is. */
	private final class Flail {
		private final Gear.Weapon weapon;
		private final boolean razor;
		private final Prop prop;
		private final Set<Mob> hit = new HashSet<>();
		private final float charge;
		private final float yaw = hero.player.getYRot();
		private final double quick = 1 + hero.stats().get(Stat.ATTACK_SPEED) / 100.0;
		private State state;
		private int age, home;
		private Vec3 at = hero.hand(), way = hero.look(), start = at;
		private double gone;
		private int through = 1;

		Flail(Gear.Weapon weapon, State state, float charge) {
			this.weapon = weapon;
			this.state = state;
			this.charge = charge;
			razor = Gear.has(hero.player.getMainHandItem(), Trait.RAZOR);
			prop = new Prop(hero.world(), razor ? ModItems.RAZOR_WHIP : Items.HEAVY_CORE, razor ? Net.Prop.FLAT : Net.Prop.TUMBLE).size(razor ? 0.8 : 0.95);
		}

		void remove() {
			prop.remove();
			Net.chain(hero.player, at, 0, false, true);
		}

		void show(Vec3 to, boolean high) {
			at = to;
			prop.move(at, way);
			Net.chain(hero.player, at, razor ? BLOOD : STEEL, high, false);
		}

		void tick() {
			if (state == State.WOUND) {
				if (woundAt < 0) {
					remove();
					flail = null;
				}
				return;
			}
			age++;
			switch (state) {
				case OUT -> out();
				case CIRCLE -> circle();
				case SWEEP -> swing();
				default -> reel();
			}
		}

		private void strike(Mob mob, double strength, Vec3 push) {
			hit.add(mob);
			if (Combat.hit(hero, mob, Hit.melee(strength).using(weapon).push(push))) {
				hero.soundAt(mob.position(), SoundEvents.CHAIN_HIT, 1.2F, 0.8F);
				hero.soundAt(mob.position(), SoundEvents.MACE_SMASH_GROUND, 0.7F, 1.4F);
				hero.world().sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY(0.6), mob.getZ(), 10, 0.25, 0.25, 0.25, 0.35);
			}
		}

		/** Straight out until it meets someone, a wall or the end of the chain. */
		private void out() {
			if (age <= 2) { // the arm comes forward first
				show(hero.hand().add(0, 0.5, 0), false);
				return;
			}
			if (age == 3) {
				start = at = hero.player.getEyePosition().add(0, -0.25, 0);
				way = hero.look();
				through = 1 + Formulas.extra(hero.stats().get(Stat.PIERCE), hero.player.getRandom().nextFloat());
				hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 0.7F);
				hero.sound(SoundEvents.CHAIN_PLACE, 1.2F, 1.2F);
			}
			double most = hero.reach(config().flailRange), step = Math.min(config().flailSpeed * quick, most - gone);
			Vec3 from = start.add(way.scale(gone)), next = from.add(way.scale(step));
			var wall = hero.world().clip(new ClipContext(from, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, hero.player));
			boolean stop = wall.getType() != HitResult.Type.MISS;
			next = stop ? wall.getLocation().subtract(way.scale(0.2)) : next;
			Vec3 end = next;
			List<Mob> met = hero.world().getEntitiesOfClass(Mob.class, new AABB(from, end).inflate(1.2), Spell::isTarget).stream()
					.filter(mob -> !hit.contains(mob) && (mob.getBoundingBox().inflate(0.45).contains(from) || mob.getBoundingBox().inflate(0.45).clip(from, end).isPresent()))
					.sorted(java.util.Comparator.comparingDouble(mob -> mob.distanceToSqr(from))).toList();
			for (Mob mob : met) {
				strike(mob, 1, new Vec3(way.x, 0, way.z).normalize().scale(config().flailPush).add(0, 0.18, 0));
				if (hit.size() >= through) {
					stop = true;
					next = mob.getBoundingBox().getCenter();
					break;
				}
			}
			Crates.around(hero.player, next, 0.8);
			gone += step;
			// A little swing to it, from the side it was thrown from.
			double bend = Math.sin(Math.min(1, gone / most) * Math.PI) * 0.5 * side;
			show(stop ? next : next.add(-way.z * bend, 0, way.x * bend), false);
			if (stop || gone >= most - 0.01) {
				if (wall.getType() != HitResult.Type.MISS && hit.isEmpty()) {
					hero.soundAt(at, SoundEvents.STONE_HIT, 1, 0.7F);
				}
				turn();
			}
		}

		/** The Razor Whip: once around a wide circle in front, through everyone in it. */
		private void circle() {
			double wide = hero.reach(config().razorWidth) / 2;
			int ticks = Math.max(4, (int) Math.round(7 / quick));
			if (age <= 2) {
				show(hero.hand().add(0, 0.5, 0), false);
				if (age == 2) {
					start = hero.player.position().add(hero.ahead().scale(wide)).add(0, 0.9, 0);
					hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.1F);
					hero.sound(SoundEvents.CHAIN_BREAK, 0.9F, 1.5F);
				}
				return;
			}
			double part = (age - 2.0) / ticks, turn = Math.toRadians(yaw + 180 + side * part * 360);
			for (Mob mob : Spell.around(hero.world(), start, wide)) {
				double mine = Math.toDegrees(Math.atan2(-(mob.getX() - start.x), mob.getZ() - start.z)) - (yaw + 180);
				double passed = ((mine * side) % 360 + 360) % 360;
				if (!hit.contains(mob) && (passed <= part * 360 || part >= 1)) {
					strike(mob, 1, hero.ahead().scale(0.15).add(0, 0.05, 0));
				}
			}
			Vec3 to = start.add(-Math.sin(turn) * wide, 0, Math.cos(turn) * wide);
			hero.world().sendParticles(new DustParticleOptions(0xFF3B30, 1.1F), to.x, to.y, to.z, 6, 0.2, 0.05, 0.2, 0);
			show(to, false);
			if (part >= 1) {
				Crates.around(hero.player, start, wide);
				turn();
			}
		}

		/** Chain Cyclone: one wide arc in front, wider and further the longer it was wound up. */
		private void swing() {
			int ticks = 8;
			Config.Weapons config = config();
			double part = Math.min(1, age / (double) ticks), eased = part * part * (3 - 2 * part);
			double reach = hero.reach(config.cycloneLeast + (config.cycloneMost - config.cycloneLeast) * charge), arc = config.arcLeast + (config.arcMost - config.arcLeast) * charge;
			double angle = yaw - side * arc / 2 + side * arc * eased, rad = Math.toRadians(angle), far = reach * Math.min(1, 0.4 + part * 1.4);
			Vec3 middle = hero.player.position().add(0, 1.15, 0), out = new Vec3(-Math.sin(rad), 0, Math.cos(rad)), along = new Vec3(-Math.cos(rad), 0, -Math.sin(rad)).scale(side);
			for (Mob mob : Spell.around(hero.world(), hero.player.position(), reach)) {
				double mine = Math.toDegrees(Math.atan2(-(mob.getX() - middle.x), mob.getZ() - middle.z)) - (yaw - side * arc / 2);
				double passed = ((mine * side) % 360 + 360) % 360;
				if (!hit.contains(mob) && passed <= arc * eased + 8 && passed <= arc + 4) {
					strike(mob, config.cycloneWeak + (config.cycloneStrong - config.cycloneWeak) * charge,
							along.add(Spell.away(hero.player.position(), mob).scale(0.7)).normalize().scale(config.flailPush * (1 + charge * 0.7)).add(0, 0.25, 0));
				}
			}
			var wall = hero.world().clip(new ClipContext(middle, middle.add(out.scale(far)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, hero.player));
			Vec3 to = wall.getLocation();
			for (double d = 0.3; d <= 1; d += 0.14) {
				Vec3 spot = middle.lerp(to, d);
				hero.world().sendParticles(new DustParticleOptions(razor ? 0xFF3B30 : 0xE9EDF5, 1.2F), spot.x, spot.y, spot.z, 1, 0.08, 0.05, 0.08, 0);
			}
			show(to, false);
			if (part >= 1) {
				Crates.around(hero.player, hero.player.position().add(hero.ahead().scale(reach / 2)), reach / 2);
				turn();
			}
		}

		private void turn() {
			state = State.BACK;
			start = at;
			age = 0;
			home = Math.max(2, (int) Math.round((2 + (config().reelTicks - 2) * Math.min(1, start.distanceTo(hero.hand()) / config().flailRange)) / quick));
			hero.sound(SoundEvents.CHAIN_FALL, 0.9F, 1.4F);
		}

		private void reel() {
			double part = age / (double) home;
			if (part >= 1) {
				hero.sound(SoundEvents.CHAIN_PLACE, 0.6F, 1.6F);
				remove();
				flail = null;
				hero.restPrimary(beat(1.6 / quick));
				return;
			}
			show(start.lerp(hero.hand(), part * part).add(0, -Math.sin(part * Math.PI) * 0.25, 0), false);
		}
	}

	// ---- Longsword: Defensive Stance, Guard Integrity and Guard Counter ----

	/** Something else needs both arms. */
	void drop() {
		if (blocking) {
			lower();
		}
		if (hooks.isGuarding()) {
			hooks.reset();
		}
	}

	private void raise() {
		blocking = true;
		hero.player.setAttached(BLOCKING, true);
		hero.play(Move.GUARD);
		hero.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 0.8F, 0.8F);
	}

	private void lower() {
		blocking = false;
		counterUntil = -1;
		guardRests = now + config().guardWait;
		hero.player.removeAttached(BLOCKING);
		Net.play(hero.player, null);
	}

	/** Every tick with the sword up. A counter that has started always finishes, whatever happens to the button or the bar. */
	private void hold(boolean helpless) {
		hero.quietBuff("guard", StatBlock.of(Stat.MOVE_SPEED, -config().guardSlow), 3);
		if (helpless) {
			lower();
			return;
		}
		if (now < counterUntil) {
			return;
		}
		if (guard <= 0) {
			lower();
			hero.sound(SoundEvents.SHIELD_BREAK.value(), 1, 0.7F);
			hero.world().sendParticles(ParticleTypes.CRIT, hero.player.getX(), hero.player.getY() + 1.1, hero.player.getZ(), 20, 0.3, 0.3, 0.3, 0.4);
			hero.player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Guard broken"));
		} else if (now - held > LET_GO) {
			lower();
		} else if (counterUntil >= 0) { // back behind the blade
			counterUntil = -1;
			hero.play(Move.GUARD);
		} else if ((now + hero.player.getId()) % 300 == 0) {
			hero.play(Move.GUARD);
		}
	}

	/** Takes what it can off a hit from the front. amount is in game health, after Defense. Returns what gets through. */
	float soak(DamageSource source, float amount) {
		amount = hooks.soak(source, amount);
		if (!blocking || amount <= 0) {
			return amount;
		}
		Vec3 from = source.getEntity() != null ? source.getEntity().position() : source.getSourcePosition();
		if (from == null) {
			return amount;
		}
		Vec3 to = new Vec3(from.x - hero.player.getX(), 0, from.z - hero.player.getZ());
		if (to.lengthSqr() > 0.01 && Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, to.normalize().dot(hero.ahead()))))) > config().guardWidth / 2) {
			return amount;
		}
		float soaked = amount * config().guardBlocks / 100;
		guard = Math.max(0, guard - soaked / hero.player.getMaxHealth() * 100 * config().guardDrain);
		guardRests = now + config().guardWait;
		hero.sound(SoundEvents.SHIELD_BLOCK.value(), 0.9F, 0.9F);
		Vec3 spark = hero.player.position().add(hero.ahead().scale(0.7)).add(0, 1.1, 0);
		hero.world().sendParticles(ParticleTypes.ELECTRIC_SPARK, spark.x, spark.y, spark.z, 8, 0.15, 0.2, 0.15, 0.2);
		return amount - soaked;
	}

	private void counter() {
		if (now < counterUntil) {
			return; // one at a time, and nobody pays twice
		}
		if (guard < config().counterCost) {
			if (counterUntil < 0 && now % 6 == 0) {
				hero.sound(SoundEvents.DISPENSER_FAIL, 0.4F, 1.4F);
			}
			return;
		}
		guard -= config().counterCost;
		counterUntil = now + Move.COUNTER_RIGHT.ticks;
		side = -side;
		int way = side;
		Gear.Weapon weapon = Gear.held(hero.player);
		hero.play(way > 0 ? Move.COUNTER_RIGHT : Move.COUNTER_LEFT);
		hero.after(5, () -> {
			Vec3 ahead = hero.ahead(), across = new Vec3(ahead.z, 0, -ahead.x).scale(way); // the way the blade is going
			hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.6F);
			int hits = cut(weapon, config().counterStrength, config().counterReach, 180, ahead.add(across.scale(0.55)).normalize().scale(config().counterPush), 0.2);
			if (hits > 0) {
				hero.sound(SoundEvents.ANVIL_LAND, 0.35F, 1.5F);
				hero.sound(SoundEvents.MACE_SMASH_GROUND, 0.8F, 0.9F);
			}
		});
	}
}
