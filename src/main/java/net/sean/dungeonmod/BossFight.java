package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * One boss fight: who's in it, when it can be hurt, and everything around it. Attacks themselves come from Attacks and run in
 * each body's Brain. To make a new boss, extend this, build the bodies in start, and add a line to Bosses.
 */
public abstract class BossFight {
	private static final Gson GSON = new Gson();

	/** What the bar at the top shows. */
	public static final class Bar {
		public String name = "", hint = "";
		public float part;
		public int color;
		public boolean sealed;
		public List<Double> marks = new ArrayList<>();
		/** Whether whoever sees this can get hold of something right now, by holding right click. */
		public boolean grab;
	}

	protected ServerLevel level;
	protected int floor, strength, ticks;
	protected float party = 1;
	protected Bosses.Boss boss;
	/** Everyone who has to go down. The first one is the face of the fight. */
	protected final List<Mob> bodies = new ArrayList<>();

	final void begin(Bosses.Boss boss, ServerLevel level, int floor, int players) {
		this.boss = boss;
		this.level = level;
		this.floor = floor;
		strength = Formulas.mobLevel(floor, 1) + 4;
		party = Dungeon.party(players) * (Run.made("blood_offering") ? Config.get().altars.bossHealth : 1);
		start();
		bodies.forEach(body -> body.setNoAi(true)); // until the intro is over
	}

	/** Builds the arena's extras and the bodies. */
	protected abstract void start();

	/** Every tick once the intro is over. */
	protected void tick() {
	}

	/** One line about what to do right now, or empty. */
	protected String hint() {
		return "";
	}

	/** Parts of its health where something changes, for the lines on its bar. */
	protected List<Double> marks() {
		return List.of(0.5);
	}

	/** For fights whose bar says something else than how healthy everyone is. */
	protected void dress(Bar bar) {
	}

	/** For tests: how far the story is, and on to the next piece of it. */
	public String part() {
		return "";
	}

	public void hurry() {
	}

	/** The same, but only this far, where that means something. */
	public void hurry(double much) {
	}

	/** A body is about to die. Return true if it doesn't, and leave it with some health. */
	boolean refuseDeath(Mob mob) {
		return false;
	}

	/** Whether this death is the end of the fight. */
	boolean isLast(Mob mob) {
		return bodies.contains(mob) && bodies.stream().noneMatch(body -> body != mob && body.isAlive());
	}

	/** Someone hit a mob that nothing can hurt right now. */
	void warded(Hero hero, Mob mob, Hit hit) {
	}

	/** A hit went through, on any mob in the fight. */
	void landed(Hero hero, Mob mob, float damage) {
	}

	/** What a hit on this mob is multiplied by, for fights where it matters where it came from. */
	float soften(Hero hero, Mob mob, Hit hit) {
		return 1;
	}

	/** Whether this player is close to something they can hold on to. */
	boolean canGrab(ServerPlayer player) {
		return false;
	}

	/** They're holding right click there. Comes every tick. */
	void grab(ServerPlayer player) {
	}

	/** They did something else with their hands. */
	void letGo(ServerPlayer player) {
	}

	/** What happens around its intro, tick by tick, or null. */
	java.util.function.IntConsumer intro() {
		return null;
	}

	/** Whether everyone has to see its scenes to the end, because somebody here never has. */
	final boolean mustWatch() {
		return Dungeon.fighters(level).stream().anyMatch(player -> Hero.of(player).progress.bosses.getOrDefault(boss.id(), 0) == 0);
	}

	/** Something in the arena was right clicked. */
	boolean click(ServerPlayer player, BlockPos pos) {
		return false;
	}

	public Mob main() {
		return bodies.getFirst();
	}

	public List<Mob> bodies() {
		return bodies;
	}

	public Bosses.Boss boss() {
		return boss;
	}

	final void wake() {
		bodies.forEach(body -> body.setNoAi(false));
	}

	final void step() {
		ticks++;
		if (!isGone()) {
			tick();
		}
	}

	/** Nobody is left, however that happened. */
	final boolean isGone() {
		return bodies.stream().noneMatch(body -> body.isAlive() && !body.isRemoved());
	}

	final Bar bar() {
		Bar bar = new Bar();
		bar.name = boss.name();
		bar.color = boss.color();
		bar.hint = hint();
		float health = 0, most = 0;
		for (Mob body : bodies) {
			health += body.isAlive() ? body.getHealth() : 0;
			most += body.getMaxHealth();
		}
		bar.part = Math.round(health / Math.max(1, most) * 1000) / 1000F;
		bar.sealed = bodies.stream().filter(LivingEntity::isAlive).allMatch(Brain::isUntouchable);
		bar.marks = marks();
		dress(bar);
		return bar;
	}

	/** Puts the bar on everyone's screen, or takes it away. */
	static void show(List<ServerPlayer> players, BossFight fight) {
		if (fight == null) {
			players.forEach(player -> Net.tell(player, "boss", ""));
			return;
		}
		Bar bar = fight.bar();
		for (ServerPlayer player : players) {
			bar.grab = fight.canGrab(player);
			Net.tell(player, "boss", GSON.toJson(bar));
		}
	}

	// ---- Pieces for fights ----

	/** health is compared to a boss on the first floor. Goals from the normal game are switched off, so it only does what we say. */
	protected Mob body(EntityType<? extends Mob> type, Vec3 at, double health, double scale, double speed, ItemStack weapon) {
		Mob mob = Dungeon.spawn(level, type, at, weapon);
		Foe.strip(mob);
		Dungeon.set(mob, Attributes.MAX_HEALTH, 360 * health * Formulas.mobHealth(strength) * party);
		mob.setHealth(mob.getMaxHealth());
		Dungeon.set(mob, Attributes.SCALE, scale);
		Dungeon.set(mob, Attributes.KNOCKBACK_RESISTANCE, 1);
		Dungeon.set(mob, Attributes.MOVEMENT_SPEED, speed);
		Dungeon.set(mob, Attributes.FOLLOW_RANGE, 60);
		mob.setCustomName(Component.literal(boss.name()));
		mob.setYRot(180);
		mob.yBodyRot = mob.yHeadRot = 180;
		Brain.give(mob).steady().power(Formulas.mobDamage(strength) * 0.85F).pause(26);
		Foe.boss(mob, strength, floor, Dungeon.layout().boss.id, List.of());
		bodies.add(mob);
		return mob;
	}

	/** Walks after its target whenever it isn't attacking. */
	protected void chase(Mob mob, double near) {
		Brain brain = Brain.of(mob);
		if (ticks % 8 != 0 || brain == null || brain.isAttacking() || Brain.isUntouchable(mob)) {
			return;
		}
		ServerPlayer target = brain.target();
		if (target != null) {
			mob.setTarget(target);
			mob.getLookControl().setLookAt(target, 30, 30);
			if (mob.distanceTo(target) > near) {
				mob.getNavigation().moveTo(target.getX(), target.getY(), target.getZ(), 1);
			} else {
				mob.getNavigation().stop();
			}
		}
	}

	protected List<ServerPlayer> players() {
		return Dungeon.fighters(level).stream().filter(Dungeon::isUp).toList();
	}

	protected void say(String title, String under) {
		Dungeon.fighters(level).forEach(player -> Net.tell(player, "notice", title + "|" + under + "|" + boss.color()));
	}

	/** Small enemies it called that are still around. */
	protected int helpers() {
		return (int) Dungeon.mobs().stream().filter(mob -> mob.isAlive() && !bodies.contains(mob)).count();
	}
}
