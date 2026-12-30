package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * Gives a mob attacks and phases. Between attacks it walks and hits like it always did.
 *
 * Brain.give(mob).phase(1, Attacks.slam(24, 4, 30)).phase(0.5, Attacks.slam(18, 5, 35), Attacks.shockwave(...)).steady()
 */
public final class Brain {
	/** from is the part of its health where it starts, so 0.5 is at half. */
	private record Phase(double from, List<Attack> attacks) {
	}

	private record Later(int tick, Runnable action) {
	}

	private static final Map<Mob, Brain> ALL = new HashMap<>();
	private static final int PHASE_BREAK = 40;

	public final Mob mob;
	/** Where the current attack will land. */
	public Area aim;
	public float yaw;
	/** For whatever an attack wants to remember until it's over. */
	int counter;
	/** The friend it's helping, for healers. */
	Foe friend;
	private java.util.function.BooleanSupplier myTurn = () -> true;

	private final List<Phase> phases = new ArrayList<>();
	private final Map<Attack, Integer> ready = new HashMap<>();
	private final List<Later> later = new ArrayList<>();
	private Consumer<Integer> onPhase = phase -> {
	};
	private float power = 1;
	private int pause = 30, now, phase = -1;
	private int untouchable;
	private boolean sealed, halted;
	private boolean steady;
	private Attack attack, last;
	private int tick, resting;
	private ServerPlayer provoker; // whoever its next attack has to go for
	private int provokedUntil;
	private boolean provoked; // and this is that attack

	private Brain(Mob mob) {
		this.mob = mob;
	}

	public static Brain give(Mob mob) {
		Brain brain = new Brain(mob);
		ALL.put(mob, brain);
		return brain;
	}

	/** Damage is multiplied by this, usually for the floor. */
	public Brain power(float times) {
		power = times;
		return this;
	}

	/** Add phases from full health down. The first one is at 1. */
	public Brain phase(double from, Attack... attacks) {
		phases.add(new Phase(from, List.of(attacks)));
		return this;
	}

	/** Starts the list of phases over with this one. */
	Brain only(double from, Attack... attacks) {
		phases.clear();
		phase = Math.min(phase, 0);
		if (attack != null) {
			attack = null;
			resting = pause;
		}
		return phase(from, attacks);
	}

	/** Nothing can hurt it until this is called with false. It keeps attacking. */
	Brain seal(boolean on) {
		sealed = on;
		return this;
	}

	/** Whatever was still going to happen doesn't. */
	Brain forget() {
		later.clear();
		attack = null;
		resting = pause;
		return this;
	}

	/** Rests this long before it does anything else. */
	Brain breathe(int ticks) {
		resting = Math.max(resting, ticks);
		return this;
	}

	/** Stops attacking until this is called with false. */
	Brain halt(boolean on) {
		halted = on;
		attack = null;
		resting = pause;
		return this;
	}

	/** Can't be frozen or stunned. */
	public Brain steady() {
		steady = true;
		return this;
	}

	/** Asked right before every attack, for taking turns with others. */
	Brain waitFor(java.util.function.BooleanSupplier turn) {
		myTurn = turn;
		return this;
	}

	public boolean isAttacking() {
		return attack != null;
	}

	/** Ticks between attacks. */
	public Brain pause(int ticks) {
		pause = ticks;
		return this;
	}

	/** Runs when a new phase starts, with 1 for the second one, 2 for the third. */
	public Brain onPhase(Consumer<Integer> action) {
		onPhase = action;
		return this;
	}

	public static Brain of(Mob mob) {
		return ALL.get(mob);
	}

	public static boolean isSteady(Mob mob) {
		return mob instanceof Dummy || ALL.containsKey(mob) && ALL.get(mob).steady;
	}

	/** Between phases nothing hurts it, or for as long as it's sealed. */
	public static boolean isUntouchable(Mob mob) {
		return ALL.containsKey(mob) && (ALL.get(mob).untouchable > 0 || ALL.get(mob).sealed);
	}

	public static void clearAll() {
		ALL.clear();
	}

	public static void tickAll() {
		for (Brain brain : List.copyOf(ALL.values())) {
			if (!brain.mob.isAlive() || brain.mob.isRemoved()) {
				ALL.remove(brain.mob);
			} else if (!Cutscenes.isPlaying()) {
				brain.tick();
			}
		}
	}

	public int phase() {
		return Math.max(0, phase);
	}

	/** What it's doing, for tests and debugging. */
	public String doing() {
		return attack == null ? "" : attack.name;
	}

	/** The names of everything it can do right now, for tests. */
	public List<String> names() {
		return phases.isEmpty() ? List.of() : phases.get(Math.max(0, phase)).attacks.stream().map(attack -> attack.name).distinct().toList();
	}

	/** Does this one next, whatever its range, for tests. */
	public void force(String name) {
		phases.stream().flatMap(phase -> phase.attacks.stream()).filter(attack -> attack.name.equals(name)).findFirst().ifPresent(this::start);
	}

	/** Nothing it chooses by itself, for tests. */
	public void quiet() {
		waitFor(() -> false);
	}

	private void tick() {
		now++;
		for (Later next : List.copyOf(later)) {
			if (next.tick <= now && later.remove(next)) {
				next.action.run();
			}
		}
		if (Status.isHelpless(mob)) { // frozen halfway through
			if (attack != null) {
				drop();
			}
			attack = null;
			resting = Math.max(resting, 8);
			return;
		}
		if (untouchable > 0) {
			untouchable--;
			hold();
			return;
		}
		if (halted) {
			hold();
			return;
		}
		int current = 0;
		for (int i = 0; i < phases.size(); i++) {
			if (mob.getHealth() / mob.getMaxHealth() <= phases.get(i).from) {
				current = i;
			}
		}
		if (current > phase) {
			boolean first = phase < 0;
			phase = current;
			if (!first) {
				changePhase();
				return;
			}
			resting = pause;
		}
		if (attack == null) {
			if (resting-- <= 0) {
				begin();
			}
			return;
		}
		tick++;
		if (tick < attack.warn) {
			hold();
			if (attack.follow) {
				face();
			}
			attack.onWarning.accept(this, tick);
		} else if (tick == attack.warn) {
			attack.onStrike.accept(this);
		}
		if (attack != null && tick >= attack.warn && tick < attack.warn + attack.active) {
			attack.onActive.accept(this, tick - attack.warn);
		}
		if (attack != null && tick >= attack.warn + attack.active) {
			last = attack;
			ready.put(attack, now + attack.cooldown);
			resting = attack.rest + pause * (80 + mob.getRandom().nextInt(41)) / 100;
			attack = null;
		}
	}

	private void begin() {
		ServerPlayer target = target();
		if (target == null || phases.isEmpty()) {
			return;
		}
		double far = target.distanceTo(mob);
		List<Attack> options = new ArrayList<>(phases.get(phase).attacks.stream()
				.filter(option -> far >= option.near && far <= option.far && ready.getOrDefault(option, 0) <= now && option.when.test(this)).toList());
		if (options.size() > 1) {
			options.remove(last); // not the same thing twice in a row
		}
		if (options.isEmpty() || !myTurn.getAsBoolean()) {
			return;
		}
		double left = mob.getRandom().nextDouble() * options.stream().mapToDouble(option -> option.weight).sum();
		for (Attack option : options) {
			left -= option.weight;
			if (left <= 0) {
				start(option);
				return;
			}
		}
		start(options.getLast());
	}

	public void start(Attack next) {
		attack = next;
		tick = 0;
		if (provoked || now >= provokedUntil) { // it had its one attack
			provoker = null;
		}
		provoked = provoker != null;
		face();
		if (mob instanceof Beast beast && !next.clip.isEmpty()) {
			beast.play(next.clip, next.from);
		}
		next.onWarn.accept(this);
	}

	/** Its attack is over before it was. */
	private void drop() {
		if (mob instanceof Beast beast) {
			beast.rest();
			sealed = false;
		}
		attack = null;
	}

	private void changePhase() {
		drop();
		later.clear();
		untouchable = PHASE_BREAK;
		resting = 10;
		sound(SoundEvents.RAVAGER_ROAR, 2, 0.6F);
		Spell.ripple(level(), mob.position(), 5, 0xC77BFF);
		for (ServerPlayer player : players()) {
			if (player.distanceTo(mob) < 7) {
				Hero.of(player).shoved(Spell.away(mob.position(), player).scale(1.1).add(0, 0.45, 0));
			}
		}
		onPhase.accept(phase);
	}

	private void hold() {
		mob.getNavigation().stop();
		mob.setDeltaMovement(0, mob.getDeltaMovement().y, 0);
	}

	// ---- Helpers for attacks ----

	public ServerLevel level() {
		return (ServerLevel) mob.level();
	}

	public double y() {
		return mob.getY();
	}

	/** How high the floor is somewhere else. Only the throne room and the ballroom have more than one height. */
	public double y(double x, double z) {
		if (Ballroom.contains(mob.position())) { // over there it's also about who's up on the gallery
			double high = level().players().stream().filter(player -> Math.hypot(player.getX() - x, player.getZ() - z) < 3).mapToDouble(net.minecraft.world.entity.Entity::getY).max().orElse(0);
			return Ballroom.floor(new net.minecraft.world.phys.Vec3(x, high, z));
		}
		if (Library.of(mob.position()) != null) {
			return Library.of(mob.position()).floor(x, z);
		}
		return inHall() ? Hall.MIDDLE.y + Hall.floor(z - Hall.MIDDLE.z) : y();
	}

	private boolean inHall() {
		return Hall.bounds().contains(mob.position());
	}

	/** Players in this fight. */
	public List<ServerPlayer> players() {
		return level().players().stream().filter(p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && !Downed.is(p) && p.distanceTo(mob) < 60).toList();
	}

	/** Its next attack goes for this player, if it starts one soon and that one is aimed at anyone. */
	void provoke(ServerPlayer player, int ticks) {
		provoker = player;
		provokedUntil = now + ticks;
		provoked = false;
	}

	public ServerPlayer target() {
		if (provoker != null && (attack != null ? provoked : !provoked && now < provokedUntil) && provoker.isAlive() && !provoker.isRemoved() && !provoker.isSpectator() && !Downed.is(provoker)) {
			return provoker;
		}
		return mob.getTarget() instanceof ServerPlayer player && player.isAlive() && !player.isSpectator() && !Downed.is(player) ? player
				: players().stream().min(java.util.Comparator.comparingDouble(mob::distanceTo)).orElse(null);
	}

	/** Turns to its target. */
	public void face() {
		ServerPlayer target = target();
		if (target != null) {
			yaw = (float) Math.toDegrees(Math.atan2(-(target.getX() - mob.getX()), target.getZ() - mob.getZ()));
			mob.setYRot(yaw);
			mob.yBodyRot = mob.yHeadRot = yaw;
		}
	}

	public Vec3 ahead() {
		double rad = Math.toRadians(yaw);
		return new Vec3(-Math.sin(rad), 0, Math.cos(rad));
	}

	/** Shows where this attack lands, for as long as its warning. Returns the area so you can keep it. */
	public Area warn(Area area, int color) {
		mark(area, attack.warn, color);
		return area;
	}

	public void mark(Area area, int ticks, int color) {
		Net.mark(level(), area, y(area.x(), area.z()), ticks, Net.HARM, true); // whatever color the rest of it is, what hurts is red
	}

	public List<ServerPlayer> inside(Area area) {
		return players().stream().filter(p -> area.contains(p.getX(), p.getZ(), 0.1) && p.getY() < Math.max(y(), y(p.getX(), p.getZ())) + 2.5).toList();
	}

	/** Hits everyone in the area and throws them away from its middle. */
	public void hit(Area area, float damage, double push) {
		Vec3 middle = new Vec3(area.x(), y(area.x(), area.z()), area.z());
		List<ServerPlayer> inside = inside(area);
		Walls.swung(mob, area, damage);
		for (ServerPlayer player : inside) {
			hurt(player, damage, Spell.away(new Vec3(area.x(), 0, area.z()), player).scale(push).add(0, 0.35, 0), middle);
		}
	}

	public void hurt(ServerPlayer player, float damage, Vec3 push) {
		hurt(player, damage, push, Bolt.landing ? null : mob.position()); // a shot that gets here wasn't stopped on the way
	}

	/** from is where it started, which decides whether a wall is in between. null when that doesn't matter. */
	private void hurt(ServerPlayer player, float damage, Vec3 push, Vec3 from) {
		if (!Hero.of(player).isSafe()) {
			float dealt = damage * power * Foe.dealing(mob);
			if (from != null && Walls.stops(mob, from, player, dealt)) {
				Hero.of(player).vanguard.guards.shelter();
				return;
			}
			if (!Combat.strike(mob, player, dealt)) {
				return;
			}
			Foe.landed(mob, player, dealt);
			if (push.lengthSqr() > 0.08) { // small hits don't stop you in your tracks
				Hero.of(player).shoved(push);
			}
		}
	}

	public void after(int ticks, Runnable action) {
		later.add(new Later(now + ticks, action));
	}

	public void sound(SoundEvent sound, float volume, float pitch) {
		soundAt(mob.getX(), mob.getZ(), sound, volume, pitch);
	}

	public void soundAt(double x, double z, SoundEvent sound, float volume, float pitch) {
		level().playSound(null, x, y(), z, sound, SoundSource.HOSTILE, volume, pitch);
	}
}
