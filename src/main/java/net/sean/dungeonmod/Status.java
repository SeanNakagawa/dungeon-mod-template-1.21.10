package net.sean.dungeonmod;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Effects that stick to someone for a while. They work on mobs and players alike, so bosses can use them too. */
public enum Status {
	/** Damage over time. More stacks burn hotter. */
	BURN(5, 0xFF7A2A, "Burning"),
	/** Damage over time from weapons. */
	BLEED(5, 0xB3122A, "Bleeding"),
	/** Slows a little more with every stack, and the fifth one freezes. */
	CHILL(5, 0x8FE3FF, "Chilled"),
	/** Can't move or act. Bosses shrug it off. */
	FREEZE(1, 0xC8F4FF, "Frozen"),
	STUN(1, 0xFFE066, "Stunned"),
	/** Deals a quarter less damage. */
	WEAK(1, 0x8A8A9C, "Weakened"),
	/** Takes a quarter more damage. */
	EXPOSED(1, 0xFF5AC8, "Exposed"),
	/** Damage over time from plants and venom. */
	POISON(5, 0x9BD66B, "Poisoned"),
	/** A third slower. */
	SLOW(1, 0x9A8F7A, "Slowed"),
	/** Can't walk, but can still fight. */
	ROOT(1, 0x4FAE5B, "Rooted"),
	/** Lightning hits harder and spreads. Puts fires out. */
	SOAKED(1, 0x4FA0FF, "Soaked"),
	/** Heals do half, and everything hurts a little more. */
	CURSED(1, 0x8E5AC8, "Cursed"),
	/** The room bends, but only for them. It never bends a warning. */
	WARPED(1, 0x9CC6F7, "Distorted");

	private static final int PULSE = 10; // ticks between burn and bleed damage
	private static final float CHILL_SLOW = 0.12F, SLOW_BY = 0.35F;
	private static final int FREEZE_TICKS = 40;

	/** Whoever changed since everyone nearby last heard about it. */
	private static final java.util.Set<LivingEntity> CHANGED = java.util.Collections.newSetFromMap(new WeakHashMap<>());

	public final int most, color;
	public final String label;

	Status(int most, int color, String label) {
		this.most = most;
		this.color = color;
		this.label = label;
	}

	/** The picture for it, in textures/gui. */
	public String icon() {
		return switch (this) {
			case BURN -> "flame";
			case BLEED -> "drop";
			case CHILL, FREEZE -> "frost";
			case STUN -> "star";
			case WEAK -> "weak";
			case EXPOSED -> "target";
			case POISON -> "poison";
			case SLOW -> "boot";
			case ROOT -> "leaf";
			case SOAKED -> "water";
			case CURSED -> "skull";
			case WARPED -> "eye";
		};
	}

	/** One line about what it does. */
	public String description() {
		return switch (this) {
			case BURN, BLEED, POISON -> "Damage over time.";
			case CHILL -> "Slower with every stack. The fifth one freezes.";
			case FREEZE, STUN -> "Can't move or act.";
			case WEAK -> "Deals a quarter less damage.";
			case EXPOSED -> "Takes a quarter more damage.";
			case SLOW -> "A third slower.";
			case ROOT -> "Can't walk.";
			case SOAKED -> "Lightning hits harder.";
			case CURSED -> "Heals do half, and hits hurt more.";
			case WARPED -> "The room isn't where it looks.";
		};
	}

	private static final class Active {
		int stacks, left;
		float damage; // each pulse for each stack, in shown damage
		Hero from;
	}

	private static final Map<LivingEntity, EnumMap<Status, Active>> ALL = new WeakHashMap<>();
	private static int now;

	public static void put(LivingEntity target, Status status, int ticks, int stacks, float damage, Hero from) {
		if ((status == FREEZE || status == STUN || status == ROOT) && target instanceof Mob mob && Brain.isSteady(mob) && !(mob instanceof Dummy)) { // on a dummy you want to see that it works
			return;
		}
		if (from == null && target instanceof net.minecraft.server.level.ServerPlayer player && Hero.of(player).vanguard.guards.slips()) {
			return; // the hit it came with never landed
		}
		CHANGED.add(target);
		if (status == SOAKED && has(target, BURN)) {
			ALL.get(target).remove(BURN);
		} else if (status == BURN && has(target, SOAKED)) {
			ALL.get(target).remove(SOAKED); // it dries first
			return;
		}
		Active active = ALL.computeIfAbsent(target, key -> new EnumMap<>(Status.class)).computeIfAbsent(status, key -> new Active());
		active.stacks = Math.min(status.most, active.stacks + stacks);
		active.left = Math.max(active.left, ticks);
		active.damage = Math.max(active.damage, damage);
		active.from = from;
		if (status == CHILL && active.stacks == CHILL.most) {
			ALL.get(target).remove(CHILL);
			put(target, FREEZE, FREEZE_TICKS, 1, 0, from);
		}
		apply(target);
	}

	public static boolean has(LivingEntity target, Status status) {
		return stacks(target, status) > 0;
	}

	public static int stacks(LivingEntity target, Status status) {
		EnumMap<Status, Active> active = ALL.get(target);
		return active == null || !active.containsKey(status) ? 0 : active.get(status).stacks;
	}

	/** Ends just this one early. */
	public static void end(LivingEntity target, Status status) {
		if (has(target, status)) {
			ALL.get(target).remove(status);
			CHANGED.add(target);
			apply(target);
		}
	}

	/** Every status on them, as number, stacks and ticks left. */
	static java.util.List<Integer> list(LivingEntity target) {
		java.util.List<Integer> list = new java.util.ArrayList<>();
		if (ALL.containsKey(target)) {
			ALL.get(target).forEach((status, active) -> list.addAll(java.util.List.of(status.ordinal(), active.stacks, active.left)));
		}
		return list;
	}

	/** Whether anything bad is on them. */
	public static boolean any(LivingEntity target) {
		return ALL.containsKey(target) && !ALL.get(target).isEmpty();
	}

	public static boolean isHelpless(LivingEntity target) {
		return has(target, FREEZE) || has(target, STUN) || Grip.isHeld(target);
	}

	public static void cleanse(LivingEntity target) {
		if (ALL.containsKey(target)) {
			ALL.get(target).clear();
			CHANGED.add(target);
			apply(target);
			ALL.remove(target);
		}
	}

	/** How much more or less damage this one takes. */
	public static float taken(LivingEntity target) {
		return 1 + (has(target, EXPOSED) ? 0.25F : 0) + (has(target, CURSED) ? 0.1F : 0);
	}

	/** How much more or less damage this one deals. */
	public static float dealt(LivingEntity attacker) {
		return has(attacker, WEAK) ? 0.75F : 1;
	}

	public static void clearAll() {
		ALL.clear();
		CHANGED.clear();
	}

	public static void tickAll() {
		now++;
		if (now % 4 == 0) { // hits come fast, so news goes out in one go
			for (LivingEntity target : CHANGED) {
				if (target.level() instanceof ServerLevel level && target.isAlive()) {
					Net.near(level, new Net.Effects(target.getId(), list(target)), target.getX(), target.getZ(), 64);
				}
			}
			CHANGED.clear();
		}
		for (LivingEntity target : java.util.List.copyOf(ALL.keySet())) {
			EnumMap<Status, Active> active = ALL.get(target);
			if (!target.isAlive() || target.isRemoved() || !(target.level() instanceof ServerLevel level)) {
				ALL.remove(target);
				continue;
			}
			boolean changed = false;
			for (Iterator<Map.Entry<Status, Active>> it = active.entrySet().iterator(); it.hasNext();) {
				Map.Entry<Status, Active> entry = it.next();
				Status status = entry.getKey();
				Active on = entry.getValue();
				if (now % 5 == 0) {
					level.sendParticles(status.particle(), target.getX(), target.getY(0.5), target.getZ(), 2, target.getBbWidth() / 3, target.getBbHeight() / 4, target.getBbWidth() / 3, 0.01);
				}
				if (on.damage > 0 && now % PULSE == 0) {
					Combat.pulse(target, on.damage * on.stacks, status.color, status == BURN ? Combat.FIRE_ICON : status == POISON ? Combat.LEAF_ICON : Combat.BLOOD_ICON, on.from);
					if (!target.isAlive()) {
						break;
					}
				}
				if (--on.left <= 0) {
					it.remove();
					changed = true;
					CHANGED.add(target);
				}
			}
			if (changed) {
				apply(target);
			}
			if (active.isEmpty()) {
				ALL.remove(target);
			}
		}
	}

	private ParticleOptions particle() {
		return switch (this) {
			case BURN -> ParticleTypes.FLAME;
			case CHILL, FREEZE -> ParticleTypes.SNOWFLAKE;
			case SOAKED -> ParticleTypes.FALLING_WATER;
			default -> new DustParticleOptions(color, 0.8F);
		};
	}

	// Slows and stops them to match what's on them now.
	private static void apply(LivingEntity target) {
		boolean stopped = has(target, FREEZE) || has(target, STUN);
		float slow = stopped || has(target, ROOT) ? 1 : Math.min(0.8F, stacks(target, CHILL) * CHILL_SLOW + (has(target, SLOW) ? SLOW_BY : 0));
		AttributeInstance speed = target.getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed != null) {
			if (slow > 0) {
				speed.addOrUpdateTransientModifier(new AttributeModifier(DungeonMod.id("status_slow"), -slow, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			} else {
				speed.removeModifier(DungeonMod.id("status_slow"));
			}
		}
		if (target instanceof Mob mob) {
			mob.setNoAi(stopped || Grip.isHeld(mob));
		}
	}
}
