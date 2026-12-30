package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * One enemy in a dungeon: its level, archetype and modifiers, who it's after, and where it's going. Its attacks run in Brain,
 * the same way a boss's do. The game's own mob AI is switched off for these.
 */
public final class Foe {
	private static final float BASE_HEALTH = 28; // in the game's own health
	private static final int KEEP_TARGET = 60; // ticks before it even thinks about someone else
	private static final double SWITCH = 1.3; // and then they have to be this much more interesting
	private static final float BRACED = 0.25F; // behind a shield or a stone
	private static final double NOTICE = 13; // how far a waiting enemy sees you

	private static final Map<Mob, Foe> ALL = new HashMap<>();
	private static final Map<Integer, Squad> SQUADS = new HashMap<>();

	private record Later(int tick, Runnable action) {
	}

	private static final List<Later> LATER = new ArrayList<>();
	private static int now;
	/** How long all of them together took last tick, in nanoseconds. */
	public static long took;

	public final Mob mob;
	public final Archetype type;
	public final int level;
	public final List<Modifier> modifiers;
	final Squad squad;
	final Brain brain;
	private final int floor, home;
	private final boolean special; // bosses move themselves

	private final Map<UUID, Float> threat = new HashMap<>();
	private ServerPlayer target;
	private boolean awake;
	private int switched = -999, thinkAt, running, rested;
	private Vec3 going, lastSeen;
	private int stuck;
	private final Set<Bolt> noticed = Collections.newSetFromMap(new WeakHashMap<>());
	private int dodgeReady, reflectReady, curseReady;
	private int empowered, guarded;
	private float roomDamage = 1;
	/** From its room: faster when hurt, and after anyone who's alone. */
	boolean roomFrenzy, hunts;
	/** Doesn't take a step for now. */
	boolean still;
	private int braced;
	/** A place it goes for instead of players, unless one gets close. */
	Vec3 siege;

	private Foe(Mob mob, Archetype type, int level, List<Modifier> modifiers, int floor, int home, boolean special) {
		this.mob = mob;
		this.type = type;
		this.level = level;
		this.modifiers = List.copyOf(modifiers);
		this.floor = floor;
		this.home = home;
		this.special = special;
		squad = SQUADS.computeIfAbsent(home, id -> new Squad(floor));
		squad.foes.add(this);
		brain = Brain.of(mob) == null ? Brain.give(mob) : Brain.of(mob);
		thinkAt = now + mob.getRandom().nextInt(10); // spread out, so they don't all think on the same tick
		ALL.put(mob, this);
	}

	/**
	 * Turns a mob into an enemy. floor decides how clever it is, and level how strong. home groups it with others: rooms use
	 * their number. players makes it tougher for bigger parties.
	 */
	public static Foe give(Mob mob, Archetype type, int level, int floor, int home, List<Modifier> modifiers, float health) {
		strip(mob);
		Foe foe = new Foe(mob, type, level, modifiers, floor, home, false);
		boolean elite = !modifiers.isEmpty();
		float full = BASE_HEALTH * type.health * Formulas.mobHealth(level) * health * (elite ? 1.7F : 1);
		set(mob, Attributes.MAX_HEALTH, full);
		mob.setHealth(mob.getMaxHealth());
		set(mob, Attributes.MOVEMENT_SPEED, type.speed * (foe.is(Modifier.AGILE) ? 1.25 : 1));
		set(mob, Attributes.KNOCKBACK_RESISTANCE, Math.min(0.9, type.push + (foe.is(Modifier.ARMORED) ? 0.4 : 0)));
		set(mob, Attributes.FOLLOW_RANGE, 40);
		if (elite) {
			set(mob, Attributes.SCALE, 1.15);
		}
		foe.brain.power(Formulas.mobDamage(level)).pause(type.pause).phase(1, type.attacks.apply(floor).toArray(Attack[]::new))
				.waitFor(() -> foe.awake && squad(foe).mayAttack(foe, now));
		foe.name(mob instanceof Beast beast ? beast.kind().label : mob.getType().getDescription().getString());
		return foe;
	}

	/** Runs that many ticks from now, whoever is still around by then. */
	static void later(int ticks, Runnable action) {
		LATER.add(new Later(now + ticks, action));
	}

	/** Switches off everything the game would have it do. */
	static void strip(Mob mob) {
		mob.removeAllGoals(goal -> true);
		mob.getGoalSelector().removeAllGoals(goal -> true);
		((TargetGoals) mob).dungeon$targets().removeAllGoals(goal -> true);
	}

	/** Hits harder for a while. */
	void empower(int ticks) {
		empowered = Math.max(empowered, now + ticks);
	}

	/** What its room does to it, once, right after it's made. */
	void change(float health, float damage, double speed) {
		set(mob, Attributes.MAX_HEALTH, mob.getMaxHealth() * health);
		mob.setHealth(mob.getMaxHealth());
		roomDamage = damage;
		if (speed != 1) {
			set(mob, Attributes.MOVEMENT_SPEED, mob.getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue() * speed);
		}
	}

	/** Only gives a boss a level, Defense and modifiers. Its brain and body are already set up. */
	static Foe boss(Mob mob, int level, int floor, int home, List<Modifier> modifiers) {
		Foe foe = new Foe(mob, Archetype.BRUISER, level, modifiers, floor, home, true);
		foe.awake = true;
		return foe;
	}

	/** A mixin gives every mob this, because the game keeps that list to itself. */
	public interface TargetGoals {
		net.minecraft.world.entity.ai.goal.GoalSelector dungeon$targets();
	}

	private static Squad squad(Foe foe) {
		return foe.squad;
	}

	private static void set(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double value) {
		if (mob.getAttribute(attribute) != null) {
			mob.getAttribute(attribute).setBaseValue(value);
		}
	}

	/** Lv 4 Agile Zombie. An elite's name always shows, everyone else's when you look at them. */
	Foe name(String name) {
		MutableComponent text = Component.literal("Lv " + level + " ").withStyle(style -> style.withColor(0xC3B2D1));
		for (Modifier modifier : modifiers) {
			text.append(Component.literal(modifier.label + " ").withStyle(style -> style.withColor(modifier.color)));
		}
		mob.setCustomName(text.append(Component.literal(name).withStyle(style -> style.withColor(modifiers.isEmpty() ? 0xFFFFFF : 0xFFD35C))));
		mob.setCustomNameVisible(!modifiers.isEmpty());
		return this;
	}

	public static Foe of(Mob mob) {
		return ALL.get(mob);
	}

	public static void clearAll() {
		ALL.clear();
		SQUADS.clear();
		Beasts.clearAll();
		LATER.clear();
	}

	public boolean is(Modifier modifier) {
		return modifiers.contains(modifier);
	}

	public ServerPlayer target() {
		return target;
	}

	public boolean isAwake() {
		return awake;
	}

	public boolean isAttacking() {
		return brain.isAttacking();
	}

	public void wake() {
		awake = true;
	}

	// ---- Every tick ----

	public static void tickAll() {
		long start = System.nanoTime();
		now++;
		for (Later next : List.copyOf(LATER)) {
			if (next.tick <= now && LATER.remove(next)) {
				next.action.run();
			}
		}
		for (Foe foe : List.copyOf(ALL.values())) {
			if (!foe.mob.isAlive() || foe.mob.isRemoved()) {
				ALL.remove(foe.mob);
				foe.squad.foes.remove(foe);
			} else if (!Cutscenes.isPlaying()) {
				foe.tick();
			}
		}
		for (Squad squad : SQUADS.values()) {
			squad.turn += 0.01;
		}
		SQUADS.values().removeIf(squad -> squad.foes.isEmpty());
		took = System.nanoTime() - start;
	}

	private ServerPlayer challenger;
	private int challengedUntil;

	/** Has to come and fight this player for a while, whoever it was after. The newest one wins. Returns false for ones that move themselves. */
	static boolean provoke(Mob mob, ServerPlayer player, int ticks) {
		Foe foe = ALL.get(mob);
		if (foe == null || foe.special) {
			return false;
		}
		if (!foe.awake) {
			foe.wakeAll();
		}
		foe.challenger = player;
		foe.challengedUntil = now + ticks;
		foe.thinkAt = now;
		return true;
	}

	/** Whoever it has to fight right now, or null. */
	private ServerPlayer challenger() {
		if (challenger != null && (now >= challengedUntil || !brain.players().contains(challenger))) {
			challenger = null;
		}
		return challenger;
	}

	private Vec3 lure;
	private int luredUntil;

	/** Goes there instead of after anyone, for this many ticks. Bosses aren't fooled. */
	public static void lure(Mob mob, Vec3 to, int ticks) {
		Foe foe = ALL.get(mob);
		if (foe != null && !foe.special) {
			foe.lure = to;
			foe.luredUntil = now + ticks;
		}
	}

	private void tick() {
		if (now % 20 == mob.getId() % 20) {
			second();
		}
		if (special || Status.isHelpless(mob)) {
			return;
		}
		if (!awake) {
			if (now % 10 == mob.getId() % 10) {
				look();
			}
			return;
		}
		if (dodgeChance() > 0 && now >= dodgeReady) {
			watchForShots();
		}
		if (now < luredUntil && !brain.isAttacking() && challenger() == null) {
			mob.getLookControl().setLookAt(lure.x, lure.y + 1.4, lure.z);
			mob.setTarget(null);
			if (now % 8 == 0) {
				if (mob.position().distanceTo(lure) > 1.8) {
					mob.getNavigation().moveTo(lure.x, lure.y, lure.z, 1.15);
				} else {
					mob.getNavigation().stop();
					mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
				}
			}
			return;
		}
		if (target != null) {
			mob.getLookControl().setLookAt(target, 30, 30);
		}
		if (now >= thinkAt) {
			thinkAt = now + Math.max(5, 11 - floor / 2);
			think();
		}
	}

	/** Waiting in a room nobody has entered yet. */
	private void look() {
		for (ServerPlayer player : brain.players()) {
			if (Dungeon.isEntered(home) || player.distanceTo(mob) < NOTICE && mob.hasLineOfSight(player)) {
				wakeAll();
				return;
			}
		}
	}

	private void wakeAll() {
		squad.foes.forEach(foe -> foe.awake = true);
	}

	private void think() {
		choose();
		if (target == null) {
			mob.getNavigation().stop();
			return;
		}
		mob.setTarget(target);
		if (type != Archetype.RANGER) {
			mob.setAggressive(true); // rangers only raise their bow to shoot
		}
		if (brain.isAttacking() || still) {
			lastSeen = null;
			return;
		}
		Vec3 next = target == challenger ? target.distanceTo(mob) > 2.4 ? target.position() : null : siege != null && target.distanceTo(mob) > 5 ? mob.position().distanceTo(siege) > 2.4 ? siege : null : type.feet.next(this, target);
		if (next == null) {
			going = null;
			mob.getNavigation().stop();
			return;
		}
		if (target != challenger && nearestPlayer() < type.near * 0.75) {
			running++;
		}
		going = next;
		mob.getNavigation().moveTo(next.x, next.y, next.z, 1 + frenzy());
	}

	/** Things that only need a look once a second. */
	private void second() {
		threat.replaceAll((id, amount) -> amount * 0.9F); // old grudges fade
		if (rested > 0) {
			rested--;
		} else if (running > 0) {
			running--;
		}
		if (is(Modifier.REGENERATING)) {
			mob.heal(mob.getMaxHealth() * Modifier.REGEN);
		}
		if (is(Modifier.EMPOWERED) || is(Modifier.GUARDIAN)) {
			for (Foe friend : squad.foes) {
				if (friend != this && friend.mob.distanceTo(mob) < Modifier.AURA) {
					if (is(Modifier.EMPOWERED)) {
						friend.empowered = now + 30;
					} else {
						friend.guarded = Math.max(friend.guarded, now + 30);
					}
				}
			}
			Net.mark((ServerLevel) mob.level(), Area.circle(mob.getX(), mob.getZ(), 1.2), mob.getY(), 20, modifiers.stream().filter(m -> m == Modifier.EMPOWERED || m == Modifier.GUARDIAN).findFirst().get().color, false);
		}
		for (Modifier modifier : modifiers) {
			((ServerLevel) mob.level()).sendParticles(new DustParticleOptions(modifier.color, 1), mob.getX(), mob.getY(0.7), mob.getZ(), 3, mob.getBbWidth() / 2, 0.4, mob.getBbWidth() / 2, 0);
		}
		if (is(Modifier.FRENZIED) || roomFrenzy) {
			AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
			speed.addOrUpdateTransientModifier(new AttributeModifier(DungeonMod.id("frenzy"), frenzy(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
			brain.pause((int) (type.pause * (1 - frenzy())));
		}
		unstick();
	}

	private double frenzy() {
		return is(Modifier.FRENZIED) || roomFrenzy ? Modifier.FRENZY * (1 - mob.getHealth() / mob.getMaxHealth()) : 0;
	}

	/** It wants to go somewhere and isn't getting there. First it tries another way, and in the end it's put somewhere open. */
	private void unstick() {
		if (special || still || going == null || brain.isAttacking() || Status.isHelpless(mob) || !awake) {
			stuck = 0;
			lastSeen = null;
			return;
		}
		Vec3 here = mob.position();
		if (lastSeen != null && here.distanceTo(lastSeen) < 0.35 && here.distanceTo(going) > 1.5) {
			stuck++;
			if (stuck >= 2) {
				double turn = mob.getRandom().nextDouble() * Math.PI * 2;
				Vec3 aside = here.add(Math.cos(turn) * 3, 0, Math.sin(turn) * 3);
				if (canStand(aside)) {
					mob.getNavigation().moveTo(aside.x, aside.y, aside.z, 1);
					thinkAt = now + 25;
				}
			}
			if (stuck >= 6) {
				Vec3 open = Dungeon.openSpot(home, target);
				if (open != null) {
					mob.teleportTo(open.x, open.y, open.z);
					((ServerLevel) mob.level()).sendParticles(ParticleTypes.POOF, open.x, open.y + 0.5, open.z, 8, 0.3, 0.4, 0.3, 0.02);
				}
				stuck = 0;
			}
		} else {
			stuck = 0;
		}
		lastSeen = here;
	}

	// ---- Choosing who ----

	private void choose() {
		if (challenger() != null) {
			target = challenger;
			switched = now;
			return;
		}
		List<ServerPlayer> players = brain.players();
		if (target != null && (!players.contains(target))) {
			target = null;
		}
		if (target != null && now - switched < KEEP_TARGET) {
			return;
		}
		ServerPlayer best = null;
		double most = 0, current = 0;
		float loudest = threat.values().stream().max(Float::compare).orElse(0F);
		for (ServerPlayer player : players) {
			double score = interest(player, players, loudest);
			if (player == target) {
				current = score;
			}
			if (best == null || score > most) {
				best = player;
				most = score;
			}
		}
		if (best != null && best != target && (target == null || most > current * SWITCH)) {
			target = best;
			switched = now;
		}
	}

	/** How much it wants to go after this player. What it cares about is up to its archetype. */
	public double interest(ServerPlayer player, List<ServerPlayer> players, float loudest) {
		Archetype.Eyes eyes = type.eyes;
		double far = player.distanceTo(mob);
		double score = 0.2 + eyes.close() * Math.max(0, 1 - far / 24);
		score += eyes.weak() * (1 - player.getHealth() / player.getMaxHealth());
		boolean alone = players.size() > 1 && players.stream().noneMatch(other -> other != player && other.distanceTo(player) < 8);
		score += alone ? eyes.alone() + (hunts ? Config.get().roomModifiers.predatorAlone : 0) : 0;
		score += loudest > 0 ? eyes.threat() * threat.getOrDefault(player.getUUID(), 0F) / loudest : 0;
		score += Hero.of(player).isHelping() ? eyes.helper() : 0;
		if (eyes.seen() > 0 && mob.hasLineOfSight(player)) {
			score += eyes.seen();
		}
		return Dungeon.canReach(home, player) ? score : score * 0.2;
	}

	// ---- Getting around ----

	double nearestPlayer() {
		return brain.players().stream().mapToDouble(p -> p.distanceTo(mob)).min().orElse(99);
	}

	boolean canStand(Vec3 spot) {
		return Dungeon.sameRoom(mob.position(), spot) && Footwork.clear(this, spot);
	}

	/** Backing off forever is no fun to fight, so after a while it stands its ground. */
	boolean tiredOfRunning() {
		if (running > 9 && rested == 0) {
			rested = 4; // seconds
			running = 0;
		}
		return rested > 0;
	}

	// ---- Dodging ----

	private double dodgeChance() {
		return type.dodge == 0 && !is(Modifier.AGILE) ? 0 : Math.min(0.85, type.dodge + (is(Modifier.AGILE) ? 0.35 : 0) + floor * 0.02);
	}

	/** Every shot is noticed once, and only some of those are worth a try. */
	private void watchForShots() {
		Vec3 middle = mob.getBoundingBox().getCenter();
		for (Bolt bolt : Bolt.flying()) {
			if (!(bolt.owner() instanceof ServerPlayer) || noticed.contains(bolt)) {
				continue;
			}
			Vec3 way = bolt.velocity(), to = middle.subtract(bolt.position());
			double when = to.dot(way) / Math.max(0.01, way.lengthSqr()); // ticks until it's closest
			if (when < 0 || when > 14 || to.length() > 26 || bolt.position().add(way.scale(when)).distanceTo(middle) > mob.getBbWidth() / 2 + 0.8) {
				continue;
			}
			noticed.add(bolt);
			if (mob.getRandom().nextDouble() < dodgeChance()) {
				int reaction = Math.max(1, 5 - floor / 2 + mob.getRandom().nextInt(3));
				if (reaction <= when + 1) { // too slow for this one otherwise
					dodgeReady = now + (is(Modifier.AGILE) ? 40 : 80) + mob.getRandom().nextInt(30);
					LATER.add(new Later(now + reaction, () -> sidestep(way)));
				}
				return;
			}
		}
	}

	private void sidestep(Vec3 shot) {
		if (!mob.isAlive() || Status.isHelpless(mob) || brain.isAttacking()) {
			return;
		}
		Vec3 side = new Vec3(-shot.z, 0, shot.x).normalize().scale(mob.getRandom().nextBoolean() ? 1 : -1);
		for (int i = 0; i < 2; i++, side = side.scale(-1)) {
			if (canStand(mob.position().add(side.scale(2)))) {
				mob.getNavigation().stop();
				mob.setDeltaMovement(side.x * 0.85, 0.16, side.z * 0.85);
				mob.needsSync = true;
				thinkAt = now + 8;
				ServerLevel level = (ServerLevel) mob.level();
				level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + 0.3, mob.getZ(), 7, 0.25, 0.2, 0.25, 0.03);
				level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.BREEZE_SLIDE, SoundSource.HOSTILE, 0.7F, 1.6F);
				dodged++;
				return;
			}
		}
	}

	/** For tests. */
	public int dodged;

	// ---- Taking and dealing damage ----

	/** What's left of a player's hit after this one's Defense and anyone protecting it. */
	public static float soften(Mob mob, float damage) {
		return soften(mob, damage, 0);
	}

	/** through is the percent of its Defense that doesn't count. */
	public static float soften(Mob mob, float damage, float through) {
		Foe foe = ALL.get(mob);
		if (foe == null) {
			return damage;
		}
		return Formulas.afterDefense(damage, foe.defense() * (foe.defense() > 0 ? 1 - Math.min(100, through) / 100 : 1)) * (now < foe.guarded ? Modifier.GUARD : 1) * (now < foe.braced ? BRACED : 1);
	}

	public float defense() {
		return type.defense + (level - 1) * Formulas.DEFENSE_PER_LEVEL + (is(Modifier.ARMORED) ? Modifier.ARMOR : 0);
	}

	static void hurtBy(Mob mob, Hero hero, float damage) {
		Foe foe = ALL.get(mob);
		if (foe != null) {
			foe.threat.merge(hero.player.getUUID(), damage, Float::sum);
			if (!foe.awake) {
				foe.wakeAll();
			}
		}
	}

	/** How much harder this one hits right now. */
	public static float dealing(Mob mob) {
		Foe foe = ALL.get(mob);
		return foe == null ? 1 : (now < foe.empowered ? Modifier.EMPOWER : 1) * foe.roomDamage;
	}

	/** One of its attacks reached a player. */
	static void landed(Mob mob, ServerPlayer player, float damage) {
		Foe foe = ALL.get(mob);
		if (foe == null || !mob.isAlive()) {
			return;
		}
		if (foe.is(Modifier.VAMPIRIC)) {
			mob.heal(Math.min(mob.getMaxHealth() * Modifier.MOST_LIFE, damage / Formulas.SHOWN * Modifier.LIFE_FROM_DAMAGE));
			((ServerLevel) mob.level()).sendParticles(new DustParticleOptions(Modifier.VAMPIRIC.color, 1.2F), mob.getX(), mob.getY(0.6), mob.getZ(), 8, 0.3, 0.4, 0.3, 0);
		}
		if (foe.is(Modifier.CURSED) && now >= foe.curseReady) {
			foe.curseReady = now + 100;
			Status curse = List.of(Status.WEAK, Status.EXPOSED, Status.CHILL).get(mob.getRandom().nextInt(3));
			Status.put(player, curse, 80, curse == Status.CHILL ? 2 : 1, 0, null);
			player.sendOverlayMessage(Component.literal("Cursed: " + curse.label));
		}
	}

	/** Reflective. Returns true if the shot is on its way back. */
	static boolean reflects(Mob mob, Bolt bolt) {
		Foe foe = ALL.get(mob);
		if (foe == null || !foe.is(Modifier.REFLECTIVE) || now < foe.reflectReady || mob.getRandom().nextFloat() >= Modifier.REFLECT_CHANCE) {
			return false;
		}
		foe.reflectReady = now + 50;
		LivingEntity shooter = bolt.owner();
		Vec3 back = shooter.getBoundingBox().getCenter().subtract(bolt.position());
		bolt.turn(mob, back, (player, far) -> foe.brain.hurt((ServerPlayer) player, 14, back.normalize().scale(0.2)));
		((ServerLevel) mob.level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, bolt.position().x, bolt.position().y, bolt.position().z, 10, 0.2, 0.2, 0.2, 0.3);
		mob.level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 0.8F, 1.5F);
		return true;
	}

	/** Called for every one that dies. */
	static void died(Mob mob) {
		Foe foe = ALL.get(mob);
		if (foe == null || !foe.is(Modifier.EXPLOSIVE) || !(mob.level() instanceof ServerLevel level)) {
			return;
		}
		Area area = Area.circle(mob.getX(), mob.getZ(), 3.2);
		double y = mob.getY();
		Net.mark(level, area, y, 24, Net.HARM, true);
		level.playSound(null, mob.getX(), y, mob.getZ(), SoundEvents.CREEPER_PRIMED, SoundSource.HOSTILE, 1, 1);
		LATER.add(new Later(now + 24, () -> {
			level.sendParticles(ParticleTypes.EXPLOSION, area.x(), y + 0.5, area.z(), 8, 1.2, 0.3, 1.2, 0);
			level.playSound(null, area.x(), y, area.z(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1, 1.1F);
			for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(area.x() - 5, y - 2, area.z() - 5, area.x() + 5, y + 3, area.z() + 5))) {
				if (area.contains(player.getX(), player.getZ(), 0.1) && !player.isSpectator() && !Hero.of(player).isSafe()) {
					Combat.strike(mob, player, Modifier.BLAST_DAMAGE * Formulas.mobDamage(foe.level));
					Hero.of(player).shoved(Spell.away(new Vec3(area.x(), 0, area.z()), player).scale(0.7).add(0, 0.35, 0));
				}
			}
		}));
	}

	// ---- What healers give ----

	/** The friend who needs healing most, or null if everyone's fine. */
	Foe hurtFriend() {
		return squad.foes.stream().filter(foe -> foe != this && foe.mob.isAlive() && foe.mob.distanceTo(mob) < 18 && foe.mob.getHealth() < foe.mob.getMaxHealth() * 0.85F)
				.min(java.util.Comparator.comparingDouble(foe -> foe.mob.getHealth() / foe.mob.getMaxHealth())).orElse(null);
	}

	/** Takes a lot less damage for a moment. */
	void brace(int ticks) {
		braced = now + ticks;
	}

	int home() {
		return home;
	}

	boolean isBig() {
		return special || Dungeon.isMini(mob);
	}

	void shelter(int ticks) {
		guarded = now + ticks;
	}
}
