package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * One player's class on the server: mana, cooldowns, and the berserker's moves.
 * Times are in ticks, 20 to a second. The numbers worth tuning are at the top.
 */
public class Hero {
	private static final int MAX_MANA = 100;
	private static final float MANA_PER_TICK = 0.175F, MANA_PER_HIT = 3;

	private static final int CHARGE_COOLDOWN = 80; // secondary: Shoulder Charge
	private static final int CYCLONE_MANA = 40, CYCLONE_COOLDOWN = 160, CYCLONE_TICKS = 36; // ability 1: Red Cyclone
	private static final int RAGE_COOLDOWN = 320, RAGE_TICKS = 160; // ability 2: Blood Rage
	private static final float RAGE_COST = 0.2F, RAGE_DAMAGE = 1.4F, RAGE_LIFESTEAL = 0.06F;
	private static final float ULTIMATE_PER_DAMAGE = 0.22F, ULTIMATE_PER_TICK = 0.02F; // percent
	private static final float LOW_HEALTH_BONUS = 0.6F; // up to this much more damage, the lower your health is
	private static final float CRIT_CHANCE = 0.15F, CRIT_DAMAGE = 1.75F;

	private static final AttachmentType<Boolean> STARTED = AttachmentRegistry.create(DungeonMod.id("started"),
			builder -> builder.persistent(Codec.BOOL).copyOnDeath());
	// Saved with the player, and kept when they die.
	private static final AttachmentType<Integer> COINS = AttachmentRegistry.create(DungeonMod.id("coins"),
			builder -> builder.persistent(Codec.INT).copyOnDeath());
	private static final AttachmentType<Integer> FLOOR = AttachmentRegistry.create(DungeonMod.id("floor"),
			builder -> builder.persistent(Codec.INT).copyOnDeath());
	private static final Map<UUID, Hero> HEROES = new HashMap<>();

	private record Later(int tick, Runnable action) {
	}

	public int joined = -1;
	public float mana = MAX_MANA, ultimate;
	private int now;
	private int combo, comboEnds, nextSwing;
	private int chargeReady, cycloneReady, rageReady;
	private int cycloneEnds, rageEnds, chargeEnds, safeUntil, noFallUntil, leapStart = -1, lastHurt;
	private final Set<Mob> charged = new HashSet<>();
	private final List<Later> later = new ArrayList<>();
	private List<Integer> sent = List.of();
	List<Integer> chart = List.of(); // the map this player was last sent

	public static void register() {
		// Loads the class, which registers STARTED.
	}

	public static Hero of(ServerPlayer player) {
		return HEROES.computeIfAbsent(player.getUUID(), id -> new Hero());
	}

	public static void forget(ServerPlayer player) {
		HEROES.remove(player.getUUID());
	}

	public static void forgetAll() {
		HEROES.clear();
	}

	public static void giveKit(ServerPlayer player) {
		player.getInventory().add(new ItemStack(ModItems.BERSERKER_AXE));
		wear(player, EquipmentSlot.OFFHAND, new ItemStack(ModItems.BERSERKER_AXE));
		wear(player, EquipmentSlot.HEAD, new ItemStack(ModItems.BERSERKER_HELMET));
		wear(player, EquipmentSlot.CHEST, new ItemStack(ModItems.BERSERKER_CHESTPLATE));
		wear(player, EquipmentSlot.LEGS, new ItemStack(ModItems.BERSERKER_LEGGINGS));
		wear(player, EquipmentSlot.FEET, new ItemStack(ModItems.BERSERKER_BOOTS));
	}

	private static void wear(ServerPlayer player, EquipmentSlot slot, ItemStack stack) {
		if (player.getItemBySlot(slot).isEmpty()) {
			player.setItemSlot(slot, stack);
		} else {
			player.getInventory().add(stack);
		}
	}

	public static int coins(ServerPlayer player) {
		return player.getAttachedOrElse(COINS, 0);
	}

	public static void addCoins(ServerPlayer player, int amount) {
		player.setAttached(COINS, Math.max(0, coins(player) + amount));
	}

	/** The highest floor this player can enter. */
	public static int unlocked(ServerPlayer player) {
		return player.getAttachedOrElse(FLOOR, 1);
	}

	/** Returns true if that's new for them. */
	public static boolean unlock(ServerPlayer player, int floor) {
		if (floor <= unlocked(player)) {
			return false;
		}
		player.setAttached(FLOOR, floor);
		return true;
	}

	/** Coins used to be items. Any that are still around go into the balance. */
	private static void bankCoins(ServerPlayer player) {
		int found = player.getInventory().countItem(ModItems.COIN);
		if (found > 0 && !player.isCreative()) {
			for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
				if (player.getInventory().getItem(i).is(ModItems.COIN)) {
					player.getInventory().setItem(i, ItemStack.EMPTY);
				}
			}
			addCoins(player, found);
		}
	}

	/** Fresh for a new run. */
	public void refill(ServerPlayer player) {
		mana = MAX_MANA;
		chargeReady = cycloneReady = rageReady = 0;
		player.setHealth(player.getMaxHealth());
	}

	public void tick(ServerPlayer player) {
		now++;
		if (joined >= 0 && now > 10) {
			joined = -1;
			// Your first time in a world starts in town.
			if (player.getAttached(STARTED) == null) {
				player.setAttached(STARTED, true);
				giveKit(player);
				Dungeon.toTown(player);
			} else {
				Dungeon.rejoined(player);
			}
		}
		// No hunger: full enough to sprint, not enough for the game's own healing.
		player.getFoodData().setFoodLevel(17);
		player.getFoodData().setSaturation(0);
		if (now - lastHurt > 100 && now % 40 == 0) {
			player.heal(1);
		}
		if (now % 20 == 0) {
			bankCoins(player);
		}
		mana = Math.min(MAX_MANA, mana + MANA_PER_TICK);
		ultimate = Math.min(100, ultimate + ULTIMATE_PER_TICK);

		for (int i = later.size() - 1; i >= 0; i--) {
			if (later.get(i).tick <= now) {
				later.remove(i).action.run();
			}
		}
		if (now < cycloneEnds) {
			spinStep(player);
		}
		if (now < chargeEnds) {
			chargeStep(player);
		}
		if (leapStart >= 0 && now - leapStart > 5 && (player.onGround() || now - leapStart > 55)) {
			leapStart = -1;
			worldbreaker(player);
		}
		if (now < rageEnds && now % 2 == 0) {
			player.level().sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1, player.getZ(), 2, 0.3, 0.5, 0.3, 0.01);
		}
		send(player);
	}

	private void send(ServerPlayer player) {
		Integer[] values = new Integer[Net.Stat.values().length];
		java.util.Arrays.fill(values, 0);
		values[Net.Stat.MANA.ordinal()] = (int) mana;
		values[Net.Stat.ULTIMATE.ordinal()] = (int) ultimate;
		values[Net.Stat.RAGE.ordinal()] = Math.max(0, rageEnds - now);
		values[Net.Stat.COOL_1.ordinal()] = Math.max(0, chargeReady - now);
		values[Net.Stat.FULL_1.ordinal()] = CHARGE_COOLDOWN;
		values[Net.Stat.COOL_2.ordinal()] = Math.max(0, cycloneReady - now);
		values[Net.Stat.FULL_2.ordinal()] = CYCLONE_COOLDOWN;
		values[Net.Stat.COOL_3.ordinal()] = Math.max(0, rageReady - now);
		values[Net.Stat.FULL_3.ordinal()] = RAGE_COOLDOWN;
		values[Net.Stat.COINS.ordinal()] = coins(player);
		// The game only knows this one on the server.
		values[Net.Stat.DAMAGE.ordinal()] = (int) Math.round(player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 10);
		Dungeon.fillStatus(player, values);
		Net.sendMap(player);
		List<Integer> list = List.of(values);
		if (!list.equals(sent) && ServerPlayNetworking.canSend(player, Net.Status.TYPE)) {
			sent = list;
			ServerPlayNetworking.send(player, new Net.Status(list));
		}
	}

	public boolean allowDamage(ServerPlayer player, DamageSource source) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return true;
		}
		if (source.is(DamageTypeTags.IS_FALL) && (now < noFallUntil || leapStart >= 0 || Dungeon.isHere(player))) {
			return false;
		}
		if (now < safeUntil) {
			return false;
		}
		lastHurt = now;
		return true;
	}

	// ---- Buttons ----

	public void press(ServerPlayer player, Slot slot) {
		if (slot == Slot.READY) {
			Dungeon.toggleReady(player);
			return;
		}
		if (!player.isAlive() || player.isSpectator() || !ModItems.isFighting(player) || leapStart >= 0) {
			return;
		}
		switch (slot) {
			case PRIMARY -> swing(player);
			case SECONDARY -> charge(player);
			case ABILITY_1 -> cyclone(player);
			case ABILITY_2 -> rage(player);
			case ULTIMATE -> leap(player);
			default -> {
			}
		}
	}

	/** Primary: right, left, then both axes into the ground. */
	private void swing(ServerPlayer player) {
		if (now < nextSwing || now < cycloneEnds || now < chargeEnds) {
			return;
		}
		if (now > comboEnds) {
			combo = 0;
		}
		boolean fast = now < rageEnds;
		boolean slam = combo == 2;
		int hitsAt = slam ? 7 : 3;
		nextSwing = now + (slam ? fast ? 10 : 13 : fast ? 5 : 7);
		comboEnds = nextSwing + 14;
		Net.play(player, combo == 0 ? Move.SLASH_RIGHT : combo == 1 ? Move.SLASH_LEFT : Move.SLAM);
		combo = (combo + 1) % 3;
		later.add(new Later(now + hitsAt, () -> {
			ServerLevel level = player.level();
			Vec3 ahead = flatLook(player);
			if (slam) {
				Vec3 center = player.position().add(ahead.scale(1.8));
				sound(player, SoundEvents.MACE_SMASH_GROUND, 0.9F, 1.1F);
				groundBurst(level, center, 1.8, 30);
				for (Mob mob : near(player, center, 2.8)) {
					hit(player, mob, 2, away(center, mob).scale(0.5).add(0, 0.45, 0));
				}
			} else {
				Vec3 spot = player.position().add(ahead.scale(1.6));
				level.sendParticles(ParticleTypes.SWEEP_ATTACK, spot.x, spot.y + 1.1, spot.z, 1, 0, 0, 0, 0);
				sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.1F);
				for (Mob mob : near(player, player.position(), 3.4)) {
					Vec3 to = away(player.position(), mob);
					if (to.dot(ahead) > 0.2 || mob.distanceTo(player) < 1.3) {
						hit(player, mob, 1, ahead.scale(0.28).add(0, 0.08, 0));
					}
				}
			}
		}));
	}

	/** Secondary: a quick shove forward. Nothing can hurt you during it, so it's also the dodge. */
	private void charge(ServerPlayer player) {
		if (now < chargeReady) {
			return;
		}
		chargeReady = now + CHARGE_COOLDOWN;
		chargeEnds = now + 8;
		safeUntil = Math.max(safeUntil, now + 10);
		charged.clear();
		Net.play(player, Move.CHARGE);
		sound(player, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1, 0.8F);
	}

	private void chargeStep(ServerPlayer player) {
		player.level().sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.2, player.getZ(), 2, 0.2, 0.05, 0.2, 0.01);
		for (Mob mob : near(player, player.position(), 1.9)) {
			if (charged.add(mob)) {
				hit(player, mob, 1.2F, flatLook(player).scale(1.1).add(0, 0.35, 0));
			}
		}
	}

	/** Ability 1: spin through everything, dragging it in, then blast it out. */
	private void cyclone(ServerPlayer player) {
		if (now < cycloneReady || mana < CYCLONE_MANA) {
			return;
		}
		mana -= CYCLONE_MANA;
		cycloneReady = now + CYCLONE_COOLDOWN;
		cycloneEnds = now + CYCLONE_TICKS;
		Net.play(player, Move.CYCLONE);
	}

	private void spinStep(ServerPlayer player) {
		int left = cycloneEnds - now;
		ServerLevel level = player.level();
		double angle = now * 1.7;
		for (int i = 0; i < 3; i++) {
			double a = angle + i * 2.09;
			level.sendParticles(ParticleTypes.FLAME, player.getX() + Math.cos(a) * 2.6, player.getY() + 1, player.getZ() + Math.sin(a) * 2.6, 2, 0.1, 0.1, 0.1, 0.01);
		}
		boolean last = left == 1;
		if (left % 3 != 0 && !last) {
			return;
		}
		level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX() + Math.cos(angle) * 1.8, player.getY() + 1.1, player.getZ() + Math.sin(angle) * 1.8, 1, 0, 0, 0, 0);
		sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.5F, last ? 0.7F : 1.4F);
		for (Mob mob : near(player, player.position(), 3.4)) {
			Vec3 out = away(player.position(), mob);
			hit(player, mob, last ? 1.6F : 0.5F, last ? out.scale(1.2).add(0, 0.4, 0) : out.scale(-0.12));
		}
	}

	/** Ability 2: pay health for damage, speed and healing on hit. */
	private void rage(ServerPlayer player) {
		if (now < rageReady) {
			return;
		}
		rageReady = now + RAGE_COOLDOWN;
		rageEnds = now + RAGE_TICKS;
		player.setHealth(Math.max(1, player.getHealth() - player.getMaxHealth() * RAGE_COST));
		Net.play(player, Move.RAGE);
		player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED, RAGE_TICKS, 0, false, false, false));
		later.add(new Later(now + 7, () -> {
			sound(player, SoundEvents.RAVAGER_ROAR, 0.8F, 1.2F);
			player.level().sendParticles(ParticleTypes.LAVA, player.getX(), player.getY() + 1, player.getZ(), 20, 0.4, 0.6, 0.4, 0);
			for (Mob mob : near(player, player.position(), 4.5)) {
				hit(player, mob, 0.5F, away(player.position(), mob).scale(1.1).add(0, 0.3, 0));
			}
		}));
	}

	/** Ultimate: a front flip that ends the room. The landing is worked out in tick. */
	private void leap(ServerPlayer player) {
		if (ultimate < 100) {
			return;
		}
		ultimate = 0;
		leapStart = now;
		cycloneEnds = 0;
		safeUntil = now + 60;
		Net.play(player, Move.LEAP);
		sound(player, SoundEvents.PLAYER_ATTACK_CRIT, 1, 0.6F);
	}

	private void worldbreaker(ServerPlayer player) {
		Net.play(player, Move.LAND);
		noFallUntil = now + 20;
		safeUntil = now + 15;
		Vec3 center = player.position();
		for (int wave = 0; wave < 3; wave++) {
			int step = wave;
			later.add(new Later(now + wave * 5, () -> {
				ServerLevel level = player.level();
				double radius = 3.5 + step * 2;
				sound(player, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 1 - step * 0.12F);
				if (step == 0) {
					level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y + 0.5, center.z, 1, 0, 0, 0, 0);
				}
				groundBurst(level, center, radius, 60);
				for (Mob mob : near(player, center, radius)) {
					hit(player, mob, step == 0 ? 4.5F : 1.5F, away(center, mob).scale(0.4).add(0, step == 0 ? 0.9 : 0.35, 0));
				}
			}));
		}
	}

	// ---- Shared by every move ----

	private void hit(ServerPlayer player, Mob mob, float strength, Vec3 push) {
		float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * strength;
		damage *= 1 + (1 - player.getHealth() / player.getMaxHealth()) * LOW_HEALTH_BONUS;
		if (now < rageEnds) {
			damage *= RAGE_DAMAGE;
		}
		boolean crit = player.getRandom().nextFloat() < CRIT_CHANCE;
		if (crit) {
			damage *= CRIT_DAMAGE;
		}
		mob.setInvulnerableTime(0); // fast moves have to land every hit
		if (!mob.hurtServer(player.level(), player.level().damageSources().playerAttack(player), damage)) {
			return;
		}
		double weight = 1 - mob.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
		if (weight > 0) {
			mob.setDeltaMovement(push.scale(weight));
			mob.needsSync = true;
		}
		mana = Math.min(MAX_MANA, mana + MANA_PER_HIT);
		if (leapStart < 0) {
			ultimate = Math.min(100, ultimate + damage * ULTIMATE_PER_DAMAGE);
		}
		if (now < rageEnds) {
			player.heal(damage * RAGE_LIFESTEAL);
		}
		player.level().sendParticles(crit ? ParticleTypes.CRIT : ParticleTypes.DAMAGE_INDICATOR,
				mob.getX(), mob.getY(0.6), mob.getZ(), crit ? 12 : 3, 0.2, 0.2, 0.2, crit ? 0.4 : 0.1);
	}

	private static List<Mob> near(ServerPlayer player, Vec3 center, double radius) {
		return player.level().getEntitiesOfClass(Mob.class,
				new net.minecraft.world.phys.AABB(center, center).inflate(radius + 1, 3, radius + 1),
				mob -> mob.isAlive() && !(mob instanceof net.minecraft.world.entity.npc.villager.AbstractVillager)
						&& Math.hypot(mob.getX() - center.x, mob.getZ() - center.z) < radius + mob.getBbWidth() / 2);
	}

	private static Vec3 flatLook(ServerPlayer player) {
		double yaw = Math.toRadians(player.getYRot());
		return new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
	}

	private static Vec3 away(Vec3 from, Mob mob) {
		Vec3 out = new Vec3(mob.getX() - from.x, 0, mob.getZ() - from.z);
		return out.lengthSqr() < 0.001 ? new Vec3(0, 0, 1) : out.normalize();
	}

	private static void groundBurst(ServerLevel level, Vec3 center, double radius, int count) {
		BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE_TILES.defaultBlockState());
		for (int i = 0; i < count; i++) {
			double a = Math.PI * 2 * i / count;
			level.sendParticles(dust, center.x + Math.cos(a) * radius, center.y + 0.2, center.z + Math.sin(a) * radius, 3, 0.15, 0.3, 0.15, 0.2);
		}
	}

	private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
	}
}
