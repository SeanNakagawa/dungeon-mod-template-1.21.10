package net.sean.dungeonmod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Every hit in the mod goes through here. The math itself is in Formulas. */
public final class Combat {
	/** How a damage number looks. */
	public static final int NORMAL = 0, CRIT = 1, OVER_TIME = 2, IMMUNE = 3, HEAL = 4;
	/** The little picture beside it, by what did the damage. */
	public static final int NO_ICON = 0, BLOOD_ICON = 1, FIRE_ICON = 2, FROST_ICON = 3, SHIELD_ICON = 4;

	private static final float ULTIMATE_PER_DAMAGE = 0.04F; // percent

	private Combat() {
	}

	/** A player hits a mob. Returns false if it did nothing. */
	public static boolean hit(Hero hero, Mob mob, Hit hit) {
		ServerPlayer player = hero.player;
		ServerLevel level = player.level();
		if (!mob.isAlive()) {
			return false;
		}
		if (Brain.isUntouchable(mob)) {
			Net.number(level, mob, 0, IMMUNE, 0xB8B8C8, SHIELD_ICON);
			return false;
		}
		Gear.Weapon weapon = hit.weapon == null ? Gear.held(player) : hit.weapon;
		StatBlock stats = hero.stats();
		float damage = Formulas.damage(hit.kind, hit.school, hit.weapon == null ? weapon.power() : weapon.damage(), hit.strength, weapon.fits(hero.heroClass()), stats,
				player.getHealth() / player.getMaxHealth(), hit.distance) * Status.taken(mob) * Status.dealt(player);
		damage *= 0.95F + player.getRandom().nextFloat() * 0.1F;
		boolean crit = Formulas.crits(hit.kind, stats, player.getRandom().nextFloat());
		if (crit) {
			damage = Formulas.crit(damage, stats);
		}
		damage = Foe.soften(mob, damage);
		mob.damageCooldownTime = 0; // the game skips hits that come too soon after another, and fast moves have to land every one
		net.minecraft.world.phys.Vec3 moving = mob.getDeltaMovement();
		if (!mob.hurtServer(level, level.damageSources().playerAttack(player), damage / Formulas.SHOWN)) {
			return false;
		}
		boolean cold = hit.status == Status.CHILL || hit.status == Status.FREEZE, hot = hit.status == Status.BURN;
		boolean magic = hit.kind == Formulas.Kind.MAGIC, blood = magic && hit.school == Formulas.School.BLOOD;
		Net.number(level, mob, Math.max(1, Math.round(damage)), crit ? CRIT : NORMAL,
				crit ? 0xFFD23F : magic && cold ? Status.CHILL.color : magic && hot ? Status.BURN.color : magic ? brighten(hit.school.color) : 0xFFFFFF,
				blood ? BLOOD_ICON : magic && cold ? FROST_ICON : magic && hot ? FIRE_ICON : NO_ICON);
		Foe.hurtBy(mob, hero, damage);
		// Only our own push counts, not the knockback the game adds to every hit. Fast weapons would throw enemies out of reach.
		double weight = 1 - mob.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
		mob.setDeltaMovement(hit.push != null && weight > 0 ? hit.push.scale(weight) : moving);
		mob.needsSync = true;
		if (hit.status != null) {
			// Burns and bleeds do a fifth of the hit's normal damage each pulse.
			boolean ticks = hit.status == Status.BURN || hit.status == Status.BLEED;
			Status.put(mob, hit.status, hit.statusTicks, hit.stacks, ticks ? damage / Math.max(0.5F, hit.strength) / 5 : 0, hero);
		}
		hero.gainMana(hit.mana);
		if (hit.kind == Formulas.Kind.MELEE && !hit.echo && player.getRandom().nextFloat() * 100 < stats.get(Stat.MULTI_HIT)) {
			Hit second = hit.again();
			hero.after(3, () -> hit(hero, mob, second));
		}
		hero.chargeUltimate(damage * ULTIMATE_PER_DAMAGE);
		if (hit.kind != Formulas.Kind.MAGIC && stats.get(Stat.LIFESTEAL) > 0) {
			player.heal(damage / Formulas.SHOWN * stats.get(Stat.LIFESTEAL) / 100);
		}
		if (crit) {
			level.sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY(0.6), mob.getZ(), 12, 0.2, 0.2, 0.2, 0.4);
			level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.7F, 1.3F);
		} else {
			level.sendParticles(hit.kind == Formulas.Kind.MAGIC ? ParticleTypes.ENCHANTED_HIT : ParticleTypes.DAMAGE_INDICATOR, mob.getX(), mob.getY(0.6), mob.getZ(), 3, 0.2, 0.2, 0.2, 0.1);
		}
		return true;
	}

	/** Burn and bleed damage. */
	static void pulse(LivingEntity target, float damage, int color, int icon, Hero from) {
		if (!(target.level() instanceof ServerLevel level) || target instanceof Mob mob && Brain.isUntouchable(mob)) {
			return;
		}
		target.damageCooldownTime = 0;
		net.minecraft.world.phys.Vec3 moving = target.getDeltaMovement();
		if (target.hurtServer(level, level.damageSources().magic(), damage / Formulas.SHOWN)) {
			if (target instanceof Mob) {
				target.setDeltaMovement(moving);
			}
			Net.number(level, target, Math.max(1, Math.round(damage)), OVER_TIME, color, icon);
			if (from != null && target instanceof Mob) {
				from.chargeUltimate(damage * ULTIMATE_PER_DAMAGE);
			}
		}
	}

	/** A mob or boss attack hits a player. damage is in shown health. */
	public static void strike(LivingEntity attacker, ServerPlayer player, float damage) {
		player.hurtServer(player.level(), player.level().damageSources().mobAttack(attacker), damage / Formulas.SHOWN);
	}

	/** Every hit a player takes passes through this first: Defense, statuses, then shields. In game health. */
	public static float incoming(ServerPlayer player, DamageSource source, float amount) {
		Hero hero = Hero.of(player);
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || hero.isSafe()) {
			return amount;
		}
		amount *= Status.taken(player);
		if (source.getEntity() instanceof LivingEntity attacker) {
			amount *= Status.dealt(attacker);
			if (attacker instanceof Mob mob && mob.distanceTo(player) < 5 && Gear.has(player, Trait.THORNS)) {
				float back = Math.max(2, amount * Formulas.SHOWN * 0.3F);
				hero.after(1, () -> pulse(mob, back, 0x9BD66B, NO_ICON, hero));
			}
		}
		amount = Formulas.afterDefense(amount, hero.stats().get(Stat.DEFENSE)) * (1 - hero.stats().get(Stat.TOUGHNESS) / 100);
		float left = hero.absorb(amount);
		// Everyone else sees what you took. You only see it from outside your own head.
		boolean ticking = source.getEntity() == null;
		if (!ticking) { // burns and bleeds show their own
			Net.number(player.level(), player, Math.max(1, Math.round(amount * Formulas.SHOWN)), NORMAL, left > 0 ? 0xFF8A8A : 0xBFD8FF, left > 0 ? NO_ICON : SHIELD_ICON);
		}
		return left;
	}

	private static int brighten(int color) {
		int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255;
		return (r + 255) / 2 << 16 | (g + 255) / 2 << 8 | (b + 255) / 2;
	}
}
