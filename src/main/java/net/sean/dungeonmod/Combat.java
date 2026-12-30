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
	public static final int NORMAL = 0, CRIT = 1, OVER_TIME = 2, IMMUNE = 3, HEAL = 4, HEAD = 5, ENHANCED = 6;
	/** The little picture beside it, by what did the damage. */
	public static final int NO_ICON = 0, BLOOD_ICON = 1, FIRE_ICON = 2, FROST_ICON = 3, SHIELD_ICON = 4, LEAF_ICON = 5, ZAP_ICON = 6, DARK_ICON = 7;

	/** One of our own hits is going through right now, which shows its own number. */
	static boolean landing;

	private static final float ULTIMATE_PER_DAMAGE = 0.04F; // percent

	private Combat() {
	}

	/** A player hits a mob. Returns false if it did nothing. */
	public static boolean hit(Hero hero, Mob mob, Hit hit) {
		ServerPlayer player = hero.player;
		ServerLevel level = player.level();
		if (!mob.isAlive() || Grip.isHeld(mob)) {
			return false;
		}
		if (Brain.isUntouchable(mob)) {
			Net.number(level, mob, 0, IMMUNE, 0xB8B8C8, SHIELD_ICON);
			if (Dungeon.fight() != null) {
				Dungeon.fight().warded(hero, mob, hit);
			}
			return false;
		}
		Gear.Weapon weapon = hit.weapon == null ? Gear.held(player) : hit.weapon;
		// Everything that adds damage is one sum, so nothing multiplies out of hand.
		StatBlock stats = hero.stats().plus(StatBlock.of(Stat.DAMAGE, hero.more(mob, hit) + (hit.isAbility() ? hero.stats().get(Stat.ABILITY_DAMAGE) : 0), Stat.CRIT_CHANCE, hit.crit));
		float damage = Formulas.damage(hit.kind, hit.school, hit.weapon == null ? weapon.power() : weapon.damage(), hit.strength, weapon.fits(hero.heroClass()), stats,
				player.getHealth() / player.getMaxHealth(), hit.distance) * Status.taken(mob) * Status.dealt(player);
		damage *= 0.95F + player.getRandom().nextFloat() * 0.1F;
		// A headshot is always a crit, and then Crit Chance decides whether it's more than that.
		boolean plain = hit.weapon != null && hit.weapon.type() == WeaponType.MORTAR; // bombs don't aim, so they never crit
		boolean head = !plain && hit.kind == Formulas.Kind.PROJECTILE && !hit.proc && !hit.echo && Heads.isStruck(mob), lucky = !plain && Formulas.crits(hit.kind, stats, player.getRandom().nextFloat());
		boolean crit = head || lucky, enhanced = head && lucky;
		if (enhanced) {
			damage = Formulas.enhanced(damage, stats);
		} else if (crit) {
			damage = Formulas.crit(damage, stats);
		}
		if (head) {
			damage *= 1 + hero.shots.headBonus() / 100;
		}
		damage = Foe.soften(mob, damage, hit.armor);
		if (Dungeon.fight() != null) {
			damage *= Dungeon.fight().soften(hero, mob, hit);
		}
		float left = mob.getHealth() * Formulas.SHOWN;
		mob.damageCooldownTime = 0; // the game skips hits that come too soon after another, and fast moves have to land every one
		net.minecraft.world.phys.Vec3 moving = mob.getDeltaMovement();
		if (!hurt(mob, level, level.damageSources().playerAttack(player), damage)) {
			return false;
		}
		boolean cold = hit.status == Status.CHILL || hit.status == Status.FREEZE, hot = hit.status == Status.BURN;
		boolean magic = hit.kind == Formulas.Kind.MAGIC, blood = magic && hit.school == School.BLOOD;
		int icon = !magic ? NO_ICON : cold ? FROST_ICON : hot ? FIRE_ICON : schoolIcon(hit.school);
		if (!(mob instanceof Beast beast && beast.kind().label.isEmpty())) { // how hard you hit a bookshelf means nothing
			Net.number(level, mob, Math.max(1, Math.round(damage)), enhanced ? ENHANCED : head ? HEAD : crit ? CRIT : NORMAL,
					enhanced ? 0xFF5AD2 : head ? 0xFF8A3A : crit ? 0xFFD23F : magic && cold ? Status.CHILL.color : magic && hot ? Status.BURN.color : magic ? brighten(hit.school.color) : 0xFFFFFF,
					blood ? BLOOD_ICON : icon);
		}
		if (hit.kind == Formulas.Kind.PROJECTILE && !hit.proc) { // for the marks around the crosshair
			Net.tell(player, "hit", (enhanced ? 3 : head ? 2 : crit ? 1 : 0) + (mob.isDeadOrDying() ? " kill" : ""));
		}
		Foe.hurtBy(mob, hero, damage);
		// Only our own push counts, not the knockback the game adds to every hit. Fast weapons would throw enemies out of reach.
		double weight = 1 - mob.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
		mob.setDeltaMovement(hit.push != null && weight > 0 ? hit.push.scale(weight) : moving);
		mob.needsSync = true;
		if (hit.status != null) {
			// Burns and bleeds do a fifth of the hit's normal damage each pulse.
			boolean ticks = hit.status == Status.BURN || hit.status == Status.BLEED || hit.status == Status.POISON;
			Status.put(mob, hit.status, Math.round(hit.statusTicks * hero.lasting(hit.status)), hit.stacks, ticks ? damage / Math.max(0.5F, hit.strength) / 5 : 0, hero);
		}
		if (magic && !hit.proc) {
			Reactions.check(hero, mob, hit, damage);
		}
		Run.dealt(hero, mob, Math.min(damage, left));
		if (Dungeon.fight() != null) {
			Dungeon.fight().landed(hero, mob, Math.min(damage, left));
		}
		Evolution.hit(hero, mob, hit, Math.min(damage, left), crit);
		if (hit.weapon != null && !hit.proc) {
			hero.assassin.landed();
			hero.vanguard.landed(mob, hit);
		}
		if (!hit.proc && !hit.light) {
			hero.struck(new Perk.Struck(hero, mob, hit, damage, crit));
		}
		if (mob.isDeadOrDying()) {
			hero.slew(mob, hit);
		}
		hero.gainMana(hit.mana);
		if (hit.kind == Formulas.Kind.MELEE && !hit.echo && !hit.proc && !hit.light && player.getRandom().nextFloat() * 100 < stats.get(Stat.MULTI_HIT)) {
			Hit second = hit.again();
			hero.after(3, () -> hit(hero, mob, second));
		}
		if (!hit.free) {
			hero.chargeUltimate(damage * ULTIMATE_PER_DAMAGE);
		}
		if (hit.kind != Formulas.Kind.MAGIC && !hit.light && stats.get(Stat.LIFESTEAL) > 0) {
			hero.receive(Math.min(damage, left) / Formulas.SHOWN * stats.get(Stat.LIFESTEAL) / 100, hero);
		}
		if (crit) {
			level.sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY(0.6), mob.getZ(), 12, 0.2, 0.2, 0.2, 0.4);
			level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.7F, 1.3F);
		} else {
			level.sendParticles(hit.kind == Formulas.Kind.MAGIC ? ParticleTypes.ENCHANTED_HIT : ParticleTypes.DAMAGE_INDICATOR, mob.getX(), mob.getY(0.6), mob.getZ(), 3, 0.2, 0.2, 0.2, 0.1);
		}
		return true;
	}

	private static boolean hurt(LivingEntity target, ServerLevel level, DamageSource source, float damage) {
		landing = true;
		try {
			return target.hurtServer(level, source, damage / Formulas.SHOWN);
		} finally {
			landing = false;
		}
	}

	/** Burn and bleed damage. */
	static void pulse(LivingEntity target, float damage, int color, int icon, Hero from) {
		if (!(target.level() instanceof ServerLevel level) || target instanceof Mob mob && (Brain.isUntouchable(mob) || Grip.isHeld(mob))) {
			return;
		}
		target.damageCooldownTime = 0;
		float left = target.getHealth() * Formulas.SHOWN;
		net.minecraft.world.phys.Vec3 moving = target.getDeltaMovement();
		if (hurt(target, level, level.damageSources().magic(), damage)) {
			if (target instanceof Mob) {
				target.setDeltaMovement(moving);
			}
			Net.number(level, target, Math.max(1, Math.round(damage)), OVER_TIME, color, icon);
			if (from != null && target instanceof Mob) {
				from.chargeUltimate(damage * ULTIMATE_PER_DAMAGE);
				Run.dealt(from, (Mob) target, Math.min(damage, left));
				if (target.isDeadOrDying()) {
					from.slew((Mob) target, null);
				}
			}
		}
	}

	/** A mob or boss attack hits a player. damage is in shown health. Returns false when they turned it away. */
	public static boolean strike(LivingEntity attacker, ServerPlayer player, float damage) {
		if (Hero.of(player).vanguard.guards.severs(attacker, damage)) {
			return false;
		}
		player.hurtServer(player.level(), player.level().damageSources().mobAttack(attacker), damage / Formulas.SHOWN);
		return true;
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
		float whole = Formulas.afterDefense(amount, hero.stats().get(Stat.DEFENSE)), tough = hero.stats().get(Stat.TOUGHNESS);
		// Everything that makes it smaller is one sum with a limit, so nothing multiplies out of hand here either.
		float met = Math.max(0, whole * (1 - tough / 100)), weapon = met <= 0 ? 0 : 100 * (1 - hero.arms.soak(source, met) / met); // a raised longsword
		float stance = hero.vanguard.blocks(source), cut = tough + hero.vanguard.guard() + hero.vanguard.guards.guard() + stance + weapon;
		boolean blocked = weapon > 0 || stance > 0 && hero.vanguard.isBlocking();
		cut = Math.min(cut, Math.max(weapon, blocked ? Config.get().vanguard.mostBlocking : Config.get().vanguard.mostReduction));
		amount = whole * (1 - cut / 100);
		hero.vanguard.took(source, whole, whole * Math.min(stance, Math.max(0, cut)) / 100);
		float left = hero.absorb(hero.vanguard.guards.cover(source, amount));
		// Everyone else sees what you took. You only see it from outside your own head.
		boolean ticking = source.getEntity() == null;
		if (!ticking) { // burns and bleeds show their own
			Net.number(player.level(), player, Math.max(1, Math.round(amount * Formulas.SHOWN)), NORMAL, left > 0 && !blocked ? 0xFF8A8A : 0xBFD8FF, left > 0 && !blocked ? NO_ICON : SHIELD_ICON);
		}
		return left;
	}

	/** A trap goes off under a player. percent is of their full health, and Defense, shields and dodging all still count. */
	public static boolean trap(ServerPlayer player, float percent) {
		Hero hero = Hero.of(player);
		if (hero.isSafe() || player.isSpectator() || player.isCreative()) {
			return false;
		}
		float before = player.getHealth() + hero.shieldShown() / Formulas.SHOWN;
		if (!player.hurtServer(player.level(), player.level().damageSources().cactus(), player.getMaxHealth() * percent / 100)) {
			return false;
		}
		float lost = (before - player.getHealth() - hero.shieldShown() / Formulas.SHOWN) * Formulas.SHOWN;
		Net.number(player.level(), player, Math.max(1, Math.round(lost)), NORMAL, 0xFF8A8A, NO_ICON);
		return true;
	}

	private static int schoolIcon(School school) {
		return switch (school) {
			case FIRE -> FIRE_ICON;
			case WATER -> FROST_ICON;
			case NATURE -> LEAF_ICON;
			case STORM -> ZAP_ICON;
			case DARK -> DARK_ICON;
			case BLOOD -> BLOOD_ICON;
			default -> NO_ICON;
		};
	}

	private static int brighten(int color) {
		int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255;
		return (r + 255) / 2 << 16 | (g + 255) / 2 << 8 | (b + 255) / 2;
	}
}
