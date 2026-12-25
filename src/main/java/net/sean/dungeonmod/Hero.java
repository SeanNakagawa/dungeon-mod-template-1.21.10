package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntConsumer;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * One player on the server: their stats, mana, cooldowns, class progress and what they're in the middle of.
 * Abilities get one of these and use the helpers at the bottom. Times are in ticks, 20 to a second.
 */
public class Hero {
	private static final int BUFFER = 5; // stats are worked out this often
	private static final float ULTIMATE_PER_TICK = 0.02F;
	private static final int HEAVENBLESSED_REST = 20 * 60;

	// Saved with the player, and kept when they die.
	private static final AttachmentType<Boolean> STARTED = AttachmentRegistry.create(DungeonMod.id("started"),
			builder -> builder.persistent(Codec.BOOL).copyOnDeath());
	private static final AttachmentType<Integer> COINS = AttachmentRegistry.create(DungeonMod.id("coins"),
			builder -> builder.persistent(Codec.INT).copyOnDeath());
	private static final AttachmentType<Integer> FLOOR = AttachmentRegistry.create(DungeonMod.id("floor"),
			builder -> builder.persistent(Codec.INT).copyOnDeath());
	private static final AttachmentType<String> PROGRESS = AttachmentRegistry.create(DungeonMod.id("progress"),
			builder -> builder.persistent(Codec.STRING).copyOnDeath());
	private static final Map<UUID, Hero> HEROES = new HashMap<>();

	private record Later(int tick, Runnable action) {
	}

	private static final class Repeat {
		int tick;
		final int ticks;
		final IntConsumer action;

		Repeat(int ticks, IntConsumer action) {
			this.ticks = ticks;
			this.action = action;
		}
	}

	private record Buff(StatBlock stats, int until) {
	}

	private record Cooldown(int ready, int full) {
	}

	public ServerPlayer player;
	public final Progress progress;
	private boolean joining = true;
	private int now;

	private float mana = 100, ultimate;
	private float shield; // in game health
	private int shieldUntil;

	private StatBlock stats = StatBlock.NONE;
	private Map<String, StatBlock> sources = Map.of();
	private final Map<String, Buff> buffs = new LinkedHashMap<>();
	private final List<Boon> boons = new ArrayList<>();
	private final List<List<Boon>> offers = new ArrayList<>();

	private final Map<String, Cooldown> cooldowns = new HashMap<>();
	private int combo, comboEnds, nextPrimary, busyUntil;
	private int safeUntil, noFallUntil, lastHurt, blessedReady;
	private int leapStart = -1, leapMost;
	private int drawStart = -1, rendUntil;
	private boolean stood; // Final Stand, once a dungeon
	private int helpedAt = -999; // the last time they healed or shielded someone else
	public final Orbs orbs = new Orbs(this);
	private net.minecraft.world.item.ItemStack holding = ItemStack.EMPTY;
	private Runnable landed;
	private final List<Later> later = new ArrayList<>();
	private final List<Repeat> repeats = new ArrayList<>();

	List<Integer> sentStatus = List.of(), sentChart = List.of();
	String sentSheet = "", sentProgress = "", sentOffer = "";

	private Hero(ServerPlayer player) {
		this.player = player;
		progress = Progress.load(player.getAttachedOrElse(PROGRESS, "{}"));
		Equipment.load(player);
	}

	public static void register() {
		// Loads the class, which registers the saved data.
	}

	public static Hero of(ServerPlayer player) {
		Hero hero = HEROES.computeIfAbsent(player.getUUID(), id -> new Hero(player));
		if (hero.player != player) { // the game makes a new one after death
			hero.player = player;
			Equipment.load(player);
		}
		return hero;
	}

	public static void forget(ServerPlayer player) {
		Equipment.save(player);
		Downed.stand(player);
		HEROES.remove(player.getUUID());
	}

	public static void forgetAll() {
		HEROES.clear();
	}

	// ---- What they own ----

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

	public void save() {
		player.setAttached(PROGRESS, progress.save());
		refresh();
	}

	/** Riches that ended up in a pocket, like from the creative menu, go into the balance. */
	private void bankRiches() {
		if (player.isCreative()) {
			return;
		}
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			int worth = Riches.worth(stack);
			if (worth > 0) {
				addCoins(player, worth);
				player.getInventory().setItem(i, ItemStack.EMPTY);
			}
		}
	}

	// ---- Class ----

	public HeroClass heroClass() {
		return progress.heroClass();
	}

	public int level() {
		return Formulas.level(progress.track().xp);
	}

	public void become(HeroClass next) {
		if (Dungeon.isFighting(player)) {
			player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("You can change class back in town"));
			return;
		}
		progress.hero = next.id();
		cooldowns.clear();
		buffs.clear();
		ultimate = 0;
		if (!progress.track().kit) {
			progress.track().kit = true;
			giveKit();
		}
		save();
		player.setHealth(player.getMaxHealth());
		mana = stats.get(Stat.MANA);
	}

	public void giveKit() {
		switch (heroClass()) {
			case BERSERKER -> {
				take(new ItemStack(ModItems.BERSERKER_AXE));
				wear(EquipmentSlot.OFFHAND, new ItemStack(ModItems.BERSERKER_AXE));
				wear(EquipmentSlot.HEAD, new ItemStack(ModItems.BERSERKER_HELMET));
				wear(EquipmentSlot.CHEST, new ItemStack(ModItems.BERSERKER_CHESTPLATE));
				wear(EquipmentSlot.LEGS, new ItemStack(ModItems.BERSERKER_LEGGINGS));
				wear(EquipmentSlot.FEET, new ItemStack(ModItems.BERSERKER_BOOTS));
			}
			case MAGE -> take(new ItemStack(ModItems.TRAINING_STAFF));
			case MARKSMAN -> take(new ItemStack(ModItems.TRAINING_BOW));
		}
	}

	public void take(ItemStack stack) {
		if (!player.getInventory().add(stack)) {
			player.level().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack));
		}
	}

	private void wear(EquipmentSlot slot, ItemStack stack) {
		if (player.getItemBySlot(slot).isEmpty()) {
			player.setItemSlot(slot, stack);
		} else {
			take(stack);
		}
	}

	public void gainXp(int amount) {
		int before = level();
		progress.track().xp += amount;
		int after = level();
		if (after > before) {
			sound(SoundEvents.PLAYER_LEVELUP, 1, 1);
			player.level().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1, player.getZ(), 40, 0.4, 0.8, 0.4, 0.3);
			Net.tell(player, "level", Integer.toString(after));
			save();
			player.setHealth(player.getMaxHealth());
		} else {
			player.setAttached(PROGRESS, progress.save());
		}
	}

	/** Spends a point in the skill tree. */
	public void learn(String id) {
		SkillTree.Node node = SkillTree.find(heroClass(), id);
		if (node == null || SkillTree.problem(heroClass(), progress.track(), node) != null) {
			return;
		}
		progress.track().nodes.merge(id, 1, Integer::sum);
		if (node.isAbility()) { // a new toy goes straight in its slot
			equip(node.ability());
		}
		save();
	}

	public void equip(String ability) {
		for (Slot slot : HeroClass.CHOICES) {
			if (SkillTree.options(heroClass(), progress.track(), slot).contains(ability)) {
				progress.track().picks.put(slot.name(), ability);
				save();
				return;
			}
		}
	}

	/** Free for now, but not in the middle of a run. */
	public void resetSkills() {
		if (!Dungeon.isFighting(player)) {
			progress.track().nodes.clear();
			progress.track().picks.clear();
			save();
		}
	}

	// ---- Stats ----

	/** Everything counted, capped and adjusted for class. */
	public StatBlock stats() {
		return stats;
	}

	public Map<String, StatBlock> sources() {
		return sources;
	}

	private void refresh() {
		Map<String, StatBlock> parts = new LinkedHashMap<>();
		HeroClass hero = heroClass();
		StatBlock base = StatBlock.NONE;
		for (Stat stat : Stat.values()) {
			base = base.plus(StatBlock.of(stat, stat.base));
		}
		parts.put("Base", base);
		parts.put(hero.label, hero.base.plus(hero.perLevel.times(level() - 1)));
		parts.put("Gear", Gear.worn(player, hero));
		parts.put("Skills", SkillTree.stats(hero, progress.track()));
		parts.put("Upgrades", progress.upgradeStats());
		StatBlock run = StatBlock.NONE;
		for (Boon boon : boons) {
			run = run.plus(boon.stats());
		}
		parts.put("This dungeon", run);
		StatBlock now = StatBlock.NONE;
		for (Buff buff : buffs.values()) {
			now = now.plus(buff.stats);
		}
		parts.put("Right now", now);
		StatBlock total = StatBlock.NONE;
		for (StatBlock part : parts.values()) {
			total = total.plus(part);
		}
		sources = parts;
		stats = Formulas.effective(total, hero.roles);

		// The game itself has to know about these two.
		float before = player.getMaxHealth();
		modify(Attributes.MAX_HEALTH, "max_health", Math.max(10, stats.get(Stat.MAX_HEALTH)) / Formulas.SHOWN - 20, AttributeModifier.Operation.ADD_VALUE);
		modify(Attributes.MOVEMENT_SPEED, "move_speed", stats.get(Stat.MOVE_SPEED) / 100, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
		boolean crawling = Downed.is(player);
		modify(Attributes.MOVEMENT_SPEED, "crawling", crawling ? -0.75 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
		modify(Attributes.JUMP_STRENGTH, "crawling", crawling ? -1 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
		if (player.getMaxHealth() > before && player.isAlive() && before > 0) {
			player.setHealth(player.getHealth() + player.getMaxHealth() - before); // more health comes filled
		} else if (player.getHealth() > player.getMaxHealth()) {
			player.setHealth(player.getMaxHealth());
		}
	}

	private void modify(net.minecraft.core.Holder<Attribute> attribute, String name, double amount, AttributeModifier.Operation operation) {
		AttributeInstance instance = player.getAttribute(attribute);
		if (instance != null) {
			AttributeModifier old = instance.getModifier(DungeonMod.id(name));
			if (old == null || Math.abs(old.amount() - amount) > 0.0001) {
				instance.addOrUpdateTransientModifier(new AttributeModifier(DungeonMod.id(name), amount, operation));
			}
		}
	}

	// ---- One dungeon's worth of upgrades ----

	public List<Boon> boons() {
		return boons;
	}

	public void addBoon(Boon boon) {
		boons.add(boon);
		refresh();
	}

	public void offer(List<Boon> choices) {
		offers.add(choices);
	}

	/** The choice on screen right now, or null. */
	public List<Boon> offered() {
		return offers.isEmpty() ? null : offers.getFirst();
	}

	public void choose(String id) {
		List<Boon> choices = offered();
		if (choices != null) {
			choices.stream().filter(boon -> boon.id().equals(id)).findFirst().ifPresent(boon -> {
				offers.removeFirst();
				addBoon(boon);
				sound(SoundEvents.BEACON_POWER_SELECT, 0.8F, 1.4F);
			});
		}
	}

	/** Everything ready to use, for testing. */
	public void recharge() {
		mana = stats.get(Stat.MANA);
		ultimate = 100;
		cooldowns.clear();
		busyUntil = 0;
	}

	/** Goes down: everything they were doing stops. */
	void fall() {
		repeats.clear();
		later.clear();
		buffs.clear();
		landed = null;
		leapStart = drawStart = -1;
		rendUntil = 0;
		shield = 0;
		orbs.callBack();
		Status.cleanse(player);
		Net.play(player, null);
		refresh();
	}

	/** Before and after every run. */
	public void startFresh() {
		stood = false;
		rendUntil = 0;
		drawStart = -1;
		orbs.callBack();
		Downed.stand(player);
		boons.clear();
		offers.clear();
		buffs.clear();
		cooldowns.clear();
		repeats.clear();
		later.clear();
		landed = null;
		leapStart = -1;
		shield = 0;
		busyUntil = 0;
		Status.cleanse(player);
		refresh();
		mana = stats.get(Stat.MANA);
		player.setHealth(player.getMaxHealth());
	}

	// ---- Every tick ----

	public void tick() {
		now++;
		if (now == 1) {
			refresh();
			mana = stats.get(Stat.MANA);
		}
		if (joining && now > 10) {
			joining = false;
			// Your first time in a world starts in town.
			if (player.getAttached(STARTED) == null) {
				player.setAttached(STARTED, true);
				progress.track().kit = true;
				giveKit();
				save();
				Dungeon.toTown(player);
			} else {
				Dungeon.rejoined(player);
			}
		}
		// No hunger: full enough to sprint, not enough for the game's own healing.
		player.getFoodData().setFoodLevel(17);
		player.getFoodData().setSaturation(0);
		if (buffs.values().removeIf(buff -> now >= buff.until) || now % BUFFER == 0) {
			refresh();
		}
		if (now % 20 == 0) {
			Equipment.save(player);
			bankRiches();
		}
		if (now - lastHurt > 100 && now % 40 == 0 && !Downed.is(player)) {
			player.heal(player.getMaxHealth() * 0.03F);
		}
		mana = Math.min(stats.get(Stat.MANA), mana + stats.get(Stat.MANA_REGEN) / 20);
		chargeUltimate(ULTIMATE_PER_TICK);
		if (now >= shieldUntil) {
			shield = 0;
		}

		for (Later next : List.copyOf(later)) {
			if (next.tick <= now && later.remove(next)) {
				next.action.run();
			}
		}
		for (Repeat repeat : List.copyOf(repeats)) {
			if (!repeats.contains(repeat)) {
				continue;
			}
			repeat.action.accept(repeat.tick++);
			if (repeat.tick >= repeat.ticks) {
				repeats.remove(repeat);
			}
		}
		if (leapStart >= 0 && now - leapStart > 5 && (player.onGround() || now - leapStart > leapMost)) {
			leapStart = -1;
			noFallFor(20);
			Runnable action = landed;
			landed = null;
			action.run();
		}
		if (!ItemStack.isSameItem(holding, player.getMainHandItem())) { // put it away halfway through
			holding = player.getMainHandItem().copy();
			drawStart = -1;
			combo = 0;
		}
		if (rendUntil > 0 && now >= rendUntil) {
			rendUntil = 0;
			play(Move.PULL);
			sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.8F, 1.3F);
			after(2, () -> Thrown.pull(this));
		}
		if (!stood && player.isAlive() && !Downed.is(player) && player.getHealth() < player.getMaxHealth() * 0.2F && Dungeon.isFighting(player) && Gear.has(player, Trait.FINAL_STAND)) {
			finalStand();
		}
		orbs.tick();
		Net.update(this);
	}

	private void finalStand() {
		stood = true;
		buff("final_stand", StatBlock.of(Stat.TOUGHNESS, 50, Stat.DAMAGE, 50), 200);
		sound(SoundEvents.RAVAGER_ROAR, 1, 0.9F);
		sound(SoundEvents.TOTEM_USE, 0.5F, 0.8F);
		Spell.ripple(world(), player.position(), 3, 0xDC143C);
		Net.tell(player, "title", Trait.FINAL_STAND.label);
	}

	// ---- Buttons ----

	public void press(Slot slot) {
		if (slot == Slot.READY) {
			Dungeon.toggleReady(player);
			return;
		}
		if (Downed.is(player) || slot == Slot.PRIMARY && !player.isSpectator() && Downed.help(player)) {
			return; // helping someone up comes before hitting something
		}
		if (!player.isAlive() || player.isSpectator() || !Gear.isFighting(player) || leapStart >= 0 || Cutscenes.isWatching(player)
				|| Status.has(player, Status.STUN) || Status.has(player, Status.FREEZE)) {
			return;
		}
		switch (slot) {
			case PRIMARY -> {
				if (now >= nextPrimary && now >= busyUntil) {
					if (now > comboEnds) {
						combo = 0;
					}
					Gear.Weapon weapon = Gear.held(player);
					if (rendUntil > 0) {
						play(Move.THROW);
						sound(SoundEvents.TRIDENT_THROW.value(), 0.6F, 1.8F);
						Thrown.rend(this, weapon, player.getMainHandItem().getItem(), aim(0.8), rendUntil - now + 40);
						nextPrimary = now + 2;
						return;
					}
					if (weapon.type() == WeaponType.LONGBOW) { // drawn until release()
						if (drawStart < 0) {
							drawStart = now;
							play(Move.DRAW);
							sound(SoundEvents.CROSSBOW_LOADING_START.value(), 0.6F, 0.8F);
						}
						return;
					}
					nextPrimary = now + Arsenal.primary(this, weapon, combo++);
					comboEnds = nextPrimary + 14;
				}
			}
			case SECONDARY, ABILITY_1, ABILITY_2, ULTIMATE -> cast(equipped(slot));
			case EXTRA -> {
				if (equipped(slot) != null) {
					cast(equipped(slot));
				}
			}
			default -> {
			}
		}
	}

	public Ability equipped(Slot slot) {
		if (slot == Slot.EXTRA) { // whatever's floating around you
			OrbKind orb = Gear.orb(player);
			return orb == null ? null : Abilities.get(orb.extra);
		}
		return slot == Slot.SECONDARY ? Abilities.secondary(Gear.held(player)) : Abilities.get(progress.track().picked(heroClass(), slot));
	}

	/** Left click came up. Only a drawn longbow cares. */
	public void release() {
		if (drawStart >= 0 && Gear.held(player).type() == WeaponType.LONGBOW && !Status.isHelpless(player) && !Downed.is(player)) {
			nextPrimary = now + Arsenal.loose(this, Gear.held(player), drawn() / 100F);
		}
		drawStart = -1;
	}

	/** How far the bow is drawn, from 0 to 100. */
	public int drawn() {
		return drawStart < 0 ? 0 : Math.max(1, Math.min(100, (now - drawStart) * 100 / Formulas.swing(WeaponType.LONGBOW.swing, stats)));
	}

	/** Every main attack is a throw until it ends. */
	void startRend(int ticks) {
		rendUntil = now + ticks;
		nextPrimary = now;
	}

	private void cast(Ability ability) {
		if (now < busyUntil) {
			return;
		}
		if (ability.ultimate()) {
			if (ultimate < 100) {
				return;
			}
			ultimate = 0;
		} else {
			if (cooldownLeft(ability) > 0) {
				return;
			}
			if (mana >= ability.mana()) {
				mana -= ability.mana();
			} else if (Gear.has(player, Trait.BLOOD_PACT)) {
				player.setHealth(Math.max(1, player.getHealth() - ability.mana() * 0.1F / Formulas.SHOWN));
				world().sendParticles(new net.minecraft.core.particles.DustParticleOptions(0xB3122A, 1.2F), player.getX(), player.getY() + 1, player.getZ(), 12, 0.3, 0.5, 0.3, 0);
				sound(SoundEvents.WARDEN_HEARTBEAT, 1, 1.4F);
			} else {
				return;
			}
			int wait = Formulas.cooldown(ability.cooldown(), stats);
			cooldowns.put(ability.id(), new Cooldown(now + wait, wait));
		}
		ability.cast().accept(this);
	}

	public int cooldownLeft(Ability ability) {
		Cooldown cooldown = cooldowns.get(ability.id());
		return cooldown == null ? 0 : Math.max(0, cooldown.ready - now);
	}

	public int cooldownFull(Ability ability) {
		Cooldown cooldown = cooldowns.get(ability.id());
		return cooldown == null ? Math.max(1, ability.cooldown()) : cooldown.full;
	}

	// ---- Getting hurt ----

	public boolean isSafe() {
		return now < safeUntil || Cutscenes.isWatching(player) || Downed.is(player);
	}

	public boolean allowDamage(DamageSource source) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return true;
		}
		if (source.is(DamageTypeTags.IS_FALL) && (now < noFallUntil || leapStart >= 0 || Dungeon.isHere(player)) || isSafe()) {
			return false;
		}
		lastHurt = now;
		return true;
	}

	/** Takes what it can off a hit. In game health. */
	float absorb(float amount) {
		float taken = Math.min(shield, amount);
		shield -= taken;
		if (taken > 0 && shield <= 0) {
			sound(SoundEvents.SHIELD_BREAK.value(), 0.7F, 1.2F);
		}
		return amount - taken;
	}

	/** Heavenblessed. Returns true if they live after all. */
	public boolean refuseDeath() {
		if (now < blessedReady || player.getRandom().nextFloat() * 100 >= stats.get(Stat.HEAVENBLESSED)) {
			return false;
		}
		blessedReady = now + HEAVENBLESSED_REST;
		player.setHealth(player.getMaxHealth() / 3);
		safeFor(30);
		repeat(100, tick -> {
			if (tick % 10 == 0) {
				player.heal(player.getMaxHealth() * 0.02F);
			}
		});
		sound(SoundEvents.TOTEM_USE, 0.8F, 1.2F);
		player.level().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1, player.getZ(), 60, 0.4, 0.8, 0.4, 0.4);
		Spell.ripple(player.level(), player.position(), 3, 0xFFF1B8);
		Net.tell(player, "blessed", "");
		return true;
	}

	// ---- For the bars ----

	public float mana() {
		return mana;
	}

	public float ultimate() {
		return ultimate;
	}

	public float shieldShown() {
		return shield * Formulas.SHOWN;
	}

	public boolean isBuffed() {
		return !buffs.isEmpty();
	}

	// ---- Helpers for abilities ----

	public ServerLevel world() {
		return player.level();
	}

	/** Where they're looking. */
	public Vec3 look() {
		return player.getLookAngle();
	}

	/** Where they're facing, flat. */
	public Vec3 ahead() {
		double yaw = Math.toRadians(player.getYRot());
		return new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
	}

	/** About where their main hand is. */
	public Vec3 hand() {
		Vec3 ahead = ahead();
		return player.position().add(0, player.getBbHeight() * 0.62, 0).add(ahead.scale(0.45)).add(-ahead.z * 0.35, 0, ahead.x * 0.35);
	}

	public Vec3 aim() {
		return aim(1);
	}

	/** Where a shot goes: straight for a good Deadeye, a little off without it. wobble is how much this weapon strays compared to a bow. */
	public Vec3 aim(double wobble) {
		double off = Math.toRadians(Formulas.spread(stats)) * wobble;
		return look().yRot((float) (player.getRandom().nextGaussian() * off * 0.4)).add(0, player.getRandom().nextGaussian() * off * 0.4, 0);
	}

	public double reach(double blocks) {
		return Formulas.reach(blocks, stats);
	}

	public void after(int ticks, Runnable action) {
		later.add(new Later(now + ticks, action));
	}

	/** Runs every tick for this long, with 0, 1, 2 and so on. */
	public void repeat(int ticks, IntConsumer action) {
		repeats.add(new Repeat(ticks, action));
	}

	/** Runs once they touch the ground, or after most ticks. They can't be hurt or act until then. */
	public void whenLanded(int most, Runnable action) {
		leapStart = now;
		leapMost = most;
		landed = action;
		safeFor(most);
	}

	/** Nothing can hurt them. */
	public void safeFor(int ticks) {
		safeUntil = Math.max(safeUntil, now + ticks);
	}

	/** Can't attack or cast. */
	public void busyFor(int ticks) {
		busyUntil = Math.max(busyUntil, now + ticks);
	}

	public void noFallFor(int ticks) {
		noFallUntil = Math.max(noFallUntil, now + ticks);
	}

	/** Stats for a while. The same id again starts it over. */
	public void buff(String id, StatBlock stats, int ticks) {
		buffs.put(id, new Buff(stats, now + ticks));
		refresh();
	}

	/** amount is in shown health. Mending makes it bigger. Keeps the larger one if there already is one. */
	public void shield(float amount, int ticks) {
		shield = Math.max(shield, amount * (1 + stats.get(Stat.MENDING) / 100) / Formulas.SHOWN);
		shieldUntil = now + ticks;
	}

	/** Heals someone, in shown health. Mending makes it bigger. */
	public void mend(ServerPlayer target, float amount) {
		float healed = amount * (1 + stats.get(Stat.MENDING) / 100);
		target.heal(healed / Formulas.SHOWN);
		if (target != player) {
			helpedAt = now;
		}
		Net.number(world(), target, Math.round(healed), Combat.HEAL, 0x7BE07A, Combat.NO_ICON);
	}

	/** Whether they've been keeping others alive lately. Smart enemies notice. */
	public boolean isHelping() {
		return now - helpedAt < 120;
	}

	/** Pays a part of their maximum health, but never the last of it. */
	public void spendHealth(float part) {
		player.setHealth(Math.max(1, player.getHealth() - player.getMaxHealth() * part));
	}

	public void gainMana(float amount) {
		mana = Math.min(stats.get(Stat.MANA), mana + amount);
	}

	public void chargeUltimate(float percent) {
		if (leapStart < 0) {
			ultimate = Math.min(100, ultimate + percent);
		}
	}

	/** Throws them. */
	public void push(Vec3 speed) {
		player.setDeltaMovement(speed);
		player.connection.send(new ClientboundSetEntityMotionPacket(player));
	}

	public void play(Move move) {
		Net.play(player, move);
	}

	public void sound(SoundEvent sound, float volume, float pitch) {
		soundAt(player.position(), sound, volume, pitch);
	}

	public void soundAt(Vec3 at, SoundEvent sound, float volume, float pitch) {
		player.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
	}
}
