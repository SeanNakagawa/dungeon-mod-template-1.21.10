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
	private boolean stood; // Final Stand, once a dungeon
	private int helpedAt = -999; // the last time they healed or shielded someone else
	public final Orbs orbs = new Orbs(this);
	public final Arms arms = new Arms(this);
	public final Shots shots = new Shots(this);
	public final Assassin assassin = new Assassin(this);
	public final Vanguard vanguard = new Vanguard(this);
	/** When each kind of weapon can attack again. Putting one away and taking it back out doesn't change that. */
	private final Map<WeaponType, Integer> ready = new java.util.EnumMap<>(WeaponType.class);
	private WeaponType heldType;
	private int heldSlot;
	/** Their loot filter, as their own game last sent it. */
	private LootRules rules = new LootRules();
	/** Charged by a command and not by fighting, so town doesn't take it away. */
	private boolean granted;
	private int jumped = -99;
	private net.minecraft.world.item.ItemStack holding = ItemStack.EMPTY;
	private Runnable landed;
	private final List<Later> later = new ArrayList<>();
	private final List<Repeat> repeats = new ArrayList<>();

	List<Integer> sentStatus = List.of(), sentChart = List.of();
	String sentSheet = "", sentProgress = "", sentOffer = "", sentBoard = "", sentRoom = "", sentRun = "", sentBuffs = "";

	/** What's switched on by gear, sets, upgrades and this run, each one once. */
	private Map<String, Perk> perks = Map.of();
	private final Map<String, Integer> resting = new HashMap<>(), counting = new HashMap<>();
	private Vec3 stood0 = Vec3.ZERO;
	private int movedAt;
	/** Spells and abilities to pick a target for, see Aim. */
	Ability aiming;
	int aimingUntil;
	/** The game sends a press a few times to be sure, so the button that just started or ended aiming has to rest. */
	private Slot quiet;
	private int quietUntil;
	private Slot pressing;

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
		if (HEROES.containsKey(player.getUUID())) {
			Evolution.settle(HEROES.get(player.getUUID()));
		}
		if (HEROES.containsKey(player.getUUID())) {
			HEROES.get(player.getUUID()).arms.reset(); // whoever they're holding shouldn't hang there forever
		}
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

	/** Switches a passive skill on or off. */
	public void toggle(String id) {
		SkillTree.Node node = SkillTree.find(heroClass(), id);
		if (node != null && node.isPassive() && progress.track().rank(node) > 0) {
			if (!progress.track().off.remove(id)) {
				progress.track().off.add(id);
			}
			save();
		}
	}

	/** The ability, or a slot and an ability with a colon between them. Without a slot it goes where the skill tree says. */
	public void equip(String what) {
		String[] parts = what.split(":");
		String ability = parts[parts.length - 1];
		SkillTree.Node node = SkillTree.of(heroClass()).stream().filter(one -> ability.equals(one.ability())).findFirst().orElse(null);
		for (Slot slot : HeroClass.CHOICES) {
			boolean wanted = parts.length > 1 ? slot.name().equals(parts[0]) : node != null ? node.slot() == slot : heroClass().starting(slot).equals(ability);
			if (wanted && SkillTree.options(heroClass(), progress.track(), slot).contains(ability)) {
				progress.track().pick(heroClass(), slot, ability);
				save();
				return;
			}
		}
	}

	/** Loadouts are for town. what is the upgrade, and after a colon the one that makes room for it. */
	public void equipUpgrade(String what) {
		String[] parts = what.split(":");
		if (!Dungeon.isFighting(player) && Upgrade.equip(progress, unlocked(player), parts[0], parts.length > 1 ? parts[1] : "")) {
			save();
			sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.8F, 1.3F);
		}
	}

	public void unequipUpgrade(String what) {
		if (!Dungeon.isFighting(player) && progress.track().equipped.remove(what)) {
			save();
		}
	}

	/** Puts a run reward in their pool, or takes it out. */
	public void togglePool(String what) {
		if (!Dungeon.isFighting(player) && Boon.toggle(progress, unlocked(player), what)) {
			save();
		}
	}

	/** Locked items can't be salvaged, and sorting leaves them where they are. what is the inventory slot. */
	public void lock(String what) {
		ItemStack stack = Smith.stack(player, what);
		if (Gear.isGear(stack)) {
			if (Gear.isLocked(stack)) {
				stack.remove(Gear.LOCKED);
			} else {
				stack.set(Gear.LOCKED, 1);
			}
		}
	}

	/** Sorts the backpack, not the hotbar: gear first, best first by what they asked for, then everything else. */
	public void sort(String by) {
		java.util.Comparator<ItemStack> order = switch (by) {
			case "rarity" -> java.util.Comparator.comparingInt(stack -> -Gear.rarity(stack).ordinal());
			case "level" -> java.util.Comparator.comparingInt(stack -> -Gear.itemLevel(stack));
			case "power" -> java.util.Comparator.comparingDouble(stack -> -Gear.score(stack, heroClass()));
			case "newest" -> java.util.Comparator.comparingInt(stack -> -stack.getOrDefault(Gear.FOUND, 0));
			default -> null;
		};
		if (order == null) {
			return;
		}
		List<Integer> slots = new ArrayList<>();
		List<ItemStack> stacks = new ArrayList<>();
		for (int i = 9; i < 36; i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (!Gear.isLocked(stack)) {
				slots.add(i);
				if (!stack.isEmpty()) {
					stacks.add(stack);
				}
			}
		}
		stacks.sort(java.util.Comparator.<ItemStack>comparingInt(stack -> Gear.isGear(stack) ? 0 : 1).thenComparing((a, b) -> Gear.isGear(a) && Gear.isGear(b) ? order.compare(a, b) : 0));
		for (int i = 0; i < slots.size(); i++) {
			player.getInventory().setItem(slots.get(i), i < stacks.size() ? stacks.get(i) : ItemStack.EMPTY);
		}
	}

	/** Free for now, but not in the middle of a run. */
	public void resetSkills() {
		if (!Dungeon.isFighting(player)) {
			progress.track().nodes.clear();
			progress.track().picks.clear();
			progress.track().off.clear();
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

	void refresh() {
		Map<String, StatBlock> parts = new LinkedHashMap<>();
		HeroClass hero = heroClass();
		StatBlock base = StatBlock.NONE;
		for (Stat stat : Stat.values()) {
			base = base.plus(StatBlock.of(stat, stat.base));
		}
		parts.put("Base", base);
		parts.put(hero.label, hero.base.plus(hero.perLevel.times(level() - 1)));
		parts.put("Gear", Gear.worn(player, hero));
		StatBlock sets = StatBlock.NONE;
		List<GearSet.Tier> tiers = GearSet.active(player);
		for (GearSet.Tier tier : tiers) {
			sets = sets.plus(tier.stats());
		}
		parts.put("Sets", sets);
		parts.put("Skills", SkillTree.stats(hero, progress.track()));
		StatBlock owned = progress.upgradeStats();
		List<Upgrade> equipped = Upgrade.equipped(progress, unlocked(player));
		for (Upgrade upgrade : equipped) {
			owned = owned.plus(upgrade.stats());
		}
		parts.put("Upgrades", owned);
		// Collect every perk once, whatever it comes from.
		Map<String, Perk> on = new LinkedHashMap<>();
		Gear.active(player).forEach(stack -> Gear.perks(stack).forEach(id -> on.put(id, Perks.get(id))));
		tiers.forEach(tier -> on.put(String.valueOf(tier.perk()), Perks.get(tier.perk())));
		equipped.forEach(upgrade -> on.put(String.valueOf(upgrade.perk()), Perks.get(upgrade.perk())));
		boons.forEach(boon -> on.put(String.valueOf(boon.perk()), Perks.get(boon.perk())));
		on.values().removeIf(java.util.Objects::isNull);
		perks = on;
		StatBlock run = StatBlock.NONE;
		for (Boon boon : boons) {
			run = run.plus(boon.stats());
		}
		parts.put("This dungeon", run);
		StatBlock given = StatBlock.NONE;
		if (Run.now() != null && Dungeon.isFighting(player)) {
			for (Sacrifice sacrifice : Run.now().sacrifices()) {
				given = given.plus(sacrifice.stats());
			}
			given = given.plus(RoomModifier.stats(player));
		}
		parts.put("Altars and rooms", given);
		StatBlock moment = StatBlock.NONE;
		for (Perk perk : on.values()) {
			if (perk.live != null) {
				moment = moment.plus(perk.live.apply(this));
			}
		}
		StatBlock now = moment;
		for (Buff buff : buffs.values()) {
			now = now.plus(buff.stats);
		}
		parts.put("Right now", now);
		StatBlock total = StatBlock.NONE;
		for (StatBlock part : parts.values()) {
			total = total.plus(part);
		}
		if (Run.made("soul_contract") && Dungeon.isFighting(player)) { // a part of what they have, so it's worked out last
			StatBlock price = StatBlock.of(Stat.MAX_HEALTH, total.get(Stat.MAX_HEALTH) * Config.get().altars.health / 100);
			parts.put("Soul Contract", price);
			total = total.plus(price);
		}
		sources = parts;
		stats = Formulas.effective(total, hero.roles);

		// The game itself has to know about these two.
		float before = player.getMaxHealth();
		modify(Attributes.MAX_HEALTH, "max_health", Math.max(10, stats.get(Stat.MAX_HEALTH)) / Formulas.SHOWN - 20, AttributeModifier.Operation.ADD_VALUE);
		modify(Attributes.MOVEMENT_SPEED, "move_speed", stats.get(Stat.MOVE_SPEED) / 100, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
		modify(Attributes.MOVEMENT_SPEED, "velocity", assassin.speed(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
		modify(Attributes.KNOCKBACK_RESISTANCE, "braced", vanguard.isBlocking() ? 1 : vanguard.guards.steady(), AttributeModifier.Operation.ADD_VALUE); // the arms decide how far a hit pushes them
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
		granted = true;
		mana = stats.get(Stat.MANA);
		ultimate = 100;
		assassin.refill();
		cooldowns.clear();
		busyUntil = 0;
	}

	/** Goes down: everything they were doing stops. */
	void fall() {
		repeats.clear();
		later.clear();
		buffs.clear();
		aiming = null;
		landed = null;
		leapStart = -1;
		shield = 0;
		orbs.callBack();
		arms.reset();
		shots.reset();
		assassin.reset();
		vanguard.reset();
		Status.cleanse(player);
		Net.play(player, null);
		refresh();
	}

	/** Before and after every run. */
	public void startFresh() {
		stood = false;
		aiming = null;
		resting.clear();
		counting.clear();
		orbs.callBack();
		arms.reset();
		shots.reset();
		assassin.reset();
		vanguard.reset();
		Downed.stand(player);
		arms.hooks.empty();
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
			player.heal(player.getMaxHealth() * 0.03F * (Status.has(player, Status.CURSED) ? 0.5F : 1));
		}
		mana = Math.min(stats.get(Stat.MANA), mana + Math.max(0, stats.get(Stat.MANA_REGEN)) / 20 * RoomModifier.regen(player));
		if (player.position().distanceToSqr(stood0) > 0.0025) {
			movedAt = now;
			stood0 = player.position();
		}
		if (aiming != null && (now > aimingUntil || Downed.is(player) || Status.isHelpless(player))) {
			aiming = null;
		}
		chargeUltimate(ULTIMATE_PER_TICK);
		if (!granted && Dungeon.isHere(player) && !Dungeon.isFighting(player)) {
			ultimate = 0; // it's earned in a run, and town isn't one
		}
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
		if (!ItemStack.isSameItem(holding, player.getMainHandItem()) || heldSlot != player.getInventory().getSelectedSlot()) { // put it away halfway through
			if (heldType != null) {
				ready.put(heldType, nextPrimary);
			}
			heldType = Gear.isFighting(player) ? Gear.held(player).type() : null;
			heldSlot = player.getInventory().getSelectedSlot();
			nextPrimary = Math.max(now + 3, ready.getOrDefault(heldType, 0));
			shots.reset();
			Evolution.settle(this);
			holding = player.getMainHandItem().copy();
				combo = 0;
			arms.reset();
		shots.reset();
			if (holding.has(Gear.ORB)) {
				player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Put this in your off hand to use it, with a weapon or with nothing in the other"));
			}
		}
		if (!stood && player.isAlive() && !Downed.is(player) && player.getHealth() < player.getMaxHealth() * 0.2F && Dungeon.isFighting(player) && Gear.has(player, Trait.FINAL_STAND)) {
			finalStand();
		}
		orbs.tick();
		arms.tick();
		shots.tick();
		assassin.tick();
		vanguard.tick();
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
		if (slot == quiet && now < quietUntil) {
			return;
		}
		if (Downed.is(player) || slot == Slot.PRIMARY && !player.isSpectator() && Downed.help(player)) {
			return; // helping someone up comes before hitting something
		}
		if (!player.isAlive() || player.isSpectator() || !Gear.isFighting(player) || leapStart >= 0 || Cutscenes.isWatching(player)
				|| Status.has(player, Status.STUN) || Status.has(player, Status.FREEZE)) {
			return;
		}
		pressing = slot;
		if (assassin.more.press(slot) || vanguard.press(slot)) {
			return;
		}
		if (slot == Slot.PRIMARY && aiming == null && arms.primary()) {
			return;
		}
		switch (slot) {
			case PRIMARY -> {
				if (aiming != null) {
					confirm();
					return;
				}
				if (now >= nextPrimary && now >= busyUntil) {
					if (now > comboEnds) {
						combo = 0;
					}
					Gear.Weapon weapon = Gear.held(player);
					if (shots.primary()) { // charging until release()
						return;
					}
					nextPrimary = now + Arsenal.primary(this, weapon, combo++);
					comboEnds = nextPrimary + 14;
					if (weapon.kind() == Formulas.Kind.MAGIC) {
						casted(null);
					}
				}
			}
			case SECONDARY, ABILITY_1, ABILITY_2, ULTIMATE -> {
				if ((slot == Slot.ABILITY_1 || slot == Slot.ABILITY_2) && Gear.held(player).type() == WeaponType.HOOKS && arms.hooks.takes(slot)) {
					hush(slot); // the same press comes a few times
					return;
				}
				if (aiming != null) {
					boolean same = aiming == equipped(slot);
					hush(slot);
					aiming = null; // right click, or the same button again, calls it off
					if (same || slot == Slot.SECONDARY) {
						return;
					}
				}
				if (slot == Slot.SECONDARY) {
					if (Casts.secondary(Gear.held(player)) != null) { // a magic weapon with a spell on it
						cast(equipped(slot));
						return;
					}
					if (shots.hold()) { // comes every tick while it's down
						return;
					}
					if (shots.secondary()) {
						hush(slot); // the same press comes a few times
						return;
					}
					arms.secondary();
					return;
				}
				if (slot == Slot.ULTIMATE && Combos.press(this)) {
					return;
				}
				cast(equipped(slot));
				if (aiming != null) {
					hush(slot);
				}
			}
			case EXTRA -> {
				if (equipped(slot) != null) {
					cast(equipped(slot));
				}
			}
			default -> {
			}
		}
	}

	private void hush(Slot slot) {
		hush(slot, 8);
	}

	void hush(Slot slot, int ticks) {
		quiet = slot;
		quietUntil = now + ticks;
	}

	public Ability equipped(Slot slot) {
		if (slot == Slot.EXTRA) { // whatever's floating around you
			OrbKind orb = Gear.orb(player);
			return orb == null ? null : Abilities.get(orb.extra);
		}
		return slot == Slot.SECONDARY ? Abilities.secondary(Gear.held(player)) : Abilities.get(progress.track().picked(heroClass(), slot));
	}

	/** Left click came up. */
	public void release() {
		arms.hooks.primaryUp();
		shots.release();
	}

	/** How far the bow is drawn, from 0 to 100. */
	public int drawn() {
		return shots.charge();
	}

	/** Whether it could be used right now. */
	private boolean canCast(Ability ability) {
		return now >= busyUntil && (ability.ultimate() ? ultimate >= 100 : cooldownLeft(ability) <= 0
				&& (mana >= Formulas.cost(ability.mana(), stats) || Gear.has(player, Trait.BLOOD_PACT)));
	}

	/** True when there's no point: no room, or nobody to hit. That costs nothing. */
	private boolean refuses(Ability ability, net.minecraft.world.entity.LivingEntity target) {
		String problem = canCast(ability) ? Vanguard.isOurs(ability) ? vanguard.problem(ability, target) : assassin.problem(ability, target) : null;
		if (problem == null) {
			return false;
		}
		if (!problem.isEmpty()) {
			player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(problem));
		}
		sound(SoundEvents.DISPENSER_FAIL, 0.6F, 1.4F);
		hush(pressing);
		return true;
	}

	private void cast(Ability ability) {
		if (ability.aim() != null) { // first they pick someone, see confirm
			if (canCast(ability)) {
				aiming = ability;
				aimingUntil = now + Aim.TICKS;
				sound(SoundEvents.SPYGLASS_USE, 0.8F, 1.4F);
			}
			return;
		}
		if (refuses(ability, null)) {
			return;
		}
		if (pay(ability)) {
			if (Assassin.isOurs(ability) || Vanguard.isOurs(ability)) {
				hush(pressing, ability.id().equals(Assassin.FLASHSTEP) ? 4 : ability.id().equals(Bulwark.SEVERANCE) || ability.id().equals(Upheaval.SKYBREAKER) ? 7 : 8); // the same press comes a few times
			}
			ability.cast().accept(this);
			casted(ability);
		}
	}

	/** Left click while picking someone. The server looks for itself who that is. */
	private void confirm() {
		Ability ability = aiming;
		net.minecraft.world.entity.LivingEntity target = Aim.find(player, ability.aim(), ability.range());
		if (target == null) {
			sound(SoundEvents.DISPENSER_FAIL, 0.6F, 1.4F);
			return;
		}
		if (refuses(ability, target)) {
			return;
		}
		aiming = null;
		if (pay(ability)) {
			ability.on().accept(this, target);
			casted(ability);
		}
		nextPrimary = Math.max(nextPrimary, now + 8);
	}

	/** Uses up a full ultimate for a combo. */
	void spendUltimate() {
		granted = false;
		ultimate = 0;
	}

	/** Takes what it costs. Returns false and takes nothing if they can't use it now. */
	private boolean pay(Ability ability) {
		if (now < busyUntil) {
			return false;
		}
		int price = Formulas.cost(ability.mana(), stats);
		if (ability.ultimate()) {
			if (ultimate < 100) {
				return false;
			}
			granted = false;
			ultimate = 0;
		} else {
			if (cooldownLeft(ability) > 0) {
				return false;
			}
			if (mana >= price) {
				mana -= price;
			} else if (Gear.has(player, Trait.BLOOD_PACT)) {
				player.setHealth(Math.max(1, player.getHealth() - price * 0.1F / Formulas.SHOWN));
				world().sendParticles(new net.minecraft.core.particles.DustParticleOptions(0xB3122A, 1.2F), player.getX(), player.getY() + 1, player.getZ(), 12, 0.3, 0.5, 0.3, 0);
				sound(SoundEvents.WARDEN_HEARTBEAT, 1, 1.4F);
			} else {
				return false;
			}
			int wait = Formulas.cooldown(ability.cooldown(), stats);
			cooldowns.put(ability.id(), new Cooldown(now + wait, wait));
		}
		return true;
	}

	boolean isFree() {
		return now >= busyUntil;
	}

	boolean canAttack() {
		return now >= busyUntil && now >= nextPrimary;
	}

	/** Whether a weapon's right click could go off now. */
	boolean isReady(String id) {
		return now >= busyUntil && cooldownLeft(Abilities.get(id)) <= 0;
	}

	/** Starts a weapon's cooldown. It's one for each type, so a second sword doesn't get around it. */
	void cool(String id, int ticks) {
		int wait = Formulas.cooldown(ticks, stats);
		cooldowns.put(id, new Cooldown(now + wait, wait));
	}

	/** The next left click is this step of the combo, for this many ticks. */
	void skipTo(int step, int ticks) {
		combo = step;
		nextPrimary = now;
		comboEnds = now + ticks;
	}

	/** Left click has to wait this long, and the combo doesn't end while it does. */
	void restPrimary(int ticks) {
		nextPrimary = now + ticks;
		comboEnds = nextPrimary + 14;
	}

	public int cooldownLeft(Ability ability) {
		if (ability == null) {
			return 0;
		}
		if (assassin.left(ability) >= 0) {
			return assassin.left(ability);
		}
		Cooldown cooldown = cooldowns.get(ability.id());
		return cooldown == null ? 0 : Math.max(0, cooldown.ready - now);
	}

	public int cooldownFull(Ability ability) {
		if (assassin.left(ability) >= 0) {
			return assassin.rest(ability);
		}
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
			assassin.more.slip(source);
			return false;
		}
		lastHurt = now;
		float before = player.getHealth();
		later.add(new Later(now + 1, () -> {
			if (player.getHealth() < before) {
				hurt(before - player.getHealth());
			}
		}));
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
				receive(player.getMaxHealth() * 0.02F, this);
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
		return (shield + vanguard.guards.covered()) * Formulas.SHOWN;
	}

	public boolean isBuffed() {
		return buffs.keySet().stream().anyMatch(id -> !id.startsWith(QUIET));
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

	/** The way they're walking, flat, or where they look while they stand still. */
	public Vec3 heading() {
		net.minecraft.world.entity.player.Input keys = player.getLastClientInput();
		Vec3 ahead = ahead(), right = new Vec3(-ahead.z, 0, ahead.x);
		Vec3 way = ahead.scale((keys.forward() ? 1 : 0) - (keys.backward() ? 1 : 0)).add(right.scale((keys.right() ? 1 : 0) - (keys.left() ? 1 : 0)));
		return way.lengthSqr() < 0.1 ? ahead : way.normalize();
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

	/** Whatever they were in the middle of ended early. */
	void unbusy() {
		busyUntil = Math.min(busyUntil, now);
	}

	public void noFallFor(int ticks) {
		noFallUntil = Math.max(noFallUntil, now + ticks);
	}

	/** Stats for a while. The same id again starts it over. */
	public void buff(String id, StatBlock stats, int ticks) {
		buffs.put(id, new Buff(stats, now + ticks));
		refresh();
	}

	private static final String QUIET = "_";

	/** The same, but for things that aren't a reward and don't belong on screen, like being slow while you block. */
	void quietBuff(String id, StatBlock stats, int ticks) {
		boolean first = !buffs.containsKey(QUIET + id);
		buffs.put(QUIET + id, new Buff(stats, now + ticks));
		if (first) {
			refresh();
		}
	}

	void endBuff(String id) {
		if (buffs.remove(id) != null) {
			refresh();
		}
	}

	/** Their own shot went off close by. It throws them the other way and stings a little. Nobody else feels it. */
	void rocketJump(Vec3 at, double radius) {
		Vec3 body = player.position().add(0, player.getBbHeight() / 2, 0);
		double far = at.distanceTo(player.position().add(0, 0.2, 0));
		if (far > radius || now - jumped < 4 || Downed.is(player)) {
			return;
		}
		jumped = now;
		double power = 0.95 * (1 - 0.45 * far / radius);
		Vec3 away = body.subtract(at).normalize(), speed = player.getDeltaMovement().scale(0.4).add(away.scale(power));
		push(new Vec3(speed.x, Math.max(speed.y, power * 0.72), speed.z));
		noFallFor(120);
		float price = Math.min(player.getHealth() - 1, player.getMaxHealth() * 0.04F);
		if (price > 0 && !isSafe()) {
			player.setHealth(player.getHealth() - price);
			lastHurt = now;
			Net.number(world(), player, Math.max(1, Math.round(price * Formulas.SHOWN)), Combat.NORMAL, 0xFF8A8A, Combat.NO_ICON);
		}
	}

	/** Their game sends its filter when they join and whenever they change it. */
	public void filter(String text) {
		try {
			LootRules next = new com.google.gson.Gson().fromJson(text, LootRules.class);
			rules = next != null && next.isValid() ? next : rules;
		} catch (com.google.gson.JsonParseException problem) {
			DungeonMod.LOGGER.warn("Couldn't read {}'s loot filter", player.getName().getString());
		}
	}

	public LootRules rules() {
		return rules;
	}

	/** amount is in shown health. Mending makes it bigger. Keeps the larger one if there already is one. */
	public void shield(float amount, int ticks) {
		shield = Math.max(shield, amount * (1 + stats.get(Stat.MENDING) / 100) / Formulas.SHOWN);
		shieldUntil = now + ticks;
	}

	/** Shields a teammate, or themself. */
	public void ward(ServerPlayer target, float amount, int ticks) {
		Hero.of(target).shield(amount * (1 + stats.get(Stat.MENDING) / 100), ticks);
		if (target != player) {
			helpedAt = now;
			helped(target, amount);
		}
	}

	/** Heals someone, in shown health. Mending makes it bigger. */
	public void mend(ServerPlayer target, float amount) {
		float healed = amount * (1 + stats.get(Stat.MENDING) / 100);
		healed = Hero.of(target).receive(healed / Formulas.SHOWN, this) * Formulas.SHOWN;
		helped(target, healed);
		if (target != player) {
			helpedAt = now;
		}
		Net.number(world(), target, Math.round(healed), Combat.HEAL, 0x7BE07A, Combat.NO_ICON);
	}

	/**
	 * Every heal ends up here, in game health. What they take from it depends on their own Healing Received and on curses.
	 * from is who gets the credit. Returns what it would heal with room for it.
	 */
	public float receive(float amount, Hero from) {
		if (Downed.is(player) || !player.isAlive() || amount <= 0) {
			return 0;
		}
		amount *= Math.max(0, 1 + stats.get(Stat.HEALING) / 100) * (Status.has(player, Status.CURSED) ? 0.5F : 1);
		float missing = player.getMaxHealth() - player.getHealth();
		player.heal(amount);
		Run.healed(from, player, Math.min(amount, missing) * Formulas.SHOWN);
		return amount;
	}

	/** Heals a part of their own health and shows it. */
	void restore(float part) {
		float healed = receive(player.getMaxHealth() * part, this) * Formulas.SHOWN;
		if (healed >= 1) {
			Net.number(world(), player, Math.round(healed), Combat.HEAL, 0x7BE07A, Combat.NO_ICON);
		}
	}

	// ---- Perks. See Perk for what sets them off. ----

	public boolean hasPerk(String id) {
		return perks.containsKey(id);
	}

	public java.util.Collection<Perk> perks() {
		return perks.values();
	}

	private boolean rested(Perk perk) {
		return resting.getOrDefault(perk.id, 0) <= now;
	}

	private void rest(Perk perk) {
		if (perk.rest > 0) {
			resting.put(perk.id, now + perk.rest);
		}
	}

	/** Percent of extra damage for this hit from everything with a condition, up to the cap. */
	float more(net.minecraft.world.entity.Mob mob, Hit hit) {
		double more = vanguard.more(hit);
		for (Perk perk : perks.values()) {
			if (perk.more != null) {
				more += perk.more.percent(this, mob, hit);
			}
		}
		return (float) Math.min(Config.get().upgrades.conditionalDamageCap, more);
	}

	/** How much longer their statuses last: 1.5 is half again as long. */
	float lasting(Status status) {
		float longer = 1;
		for (Perk perk : perks.values()) {
			longer += perk.lasting.getOrDefault(status, 0F);
		}
		return Math.min(2, longer);
	}

	/** How many enemies lightning jumps to after the first. */
	public int jumps(int plain) {
		return plain + perks.values().stream().mapToInt(perk -> perk.jumps).sum();
	}

	void struck(Perk.Struck struck) {
		for (Perk perk : List.copyOf(perks.values())) {
			if (perk.onHit != null && rested(perk) && perk.hitWhen.test(struck)) {
				rest(perk);
				perk.onHit.accept(struck);
			}
		}
	}

	/** They finished off a mob. hit is null when a burn or something like it did. */
	void slew(net.minecraft.world.entity.Mob mob, Hit hit) {
		Run.killed(this, mob);
		if (Dungeon.counts(mob)) {
			Evolution.add(this, "kills");
		}
		RoomModifier.slain(this, mob);
		if (hit != null && hit.proc) {
			return; // what a perk kills doesn't set off more perks
		}
		Perk.Slain slain = new Perk.Slain(this, mob, hit);
		for (Perk perk : List.copyOf(perks.values())) {
			if (perk.onKill != null && rested(perk) && perk.killWhen.test(slain)) {
				rest(perk);
				perk.onKill.accept(slain);
			}
		}
	}

	/** A spell or ability went off. ability is null for a magic weapon's main attack. */
	void casted(Ability ability) {
		for (Perk perk : List.copyOf(perks.values())) {
			if (perk.onCast != null && rested(perk) && perk.castWhen.test(this, ability)) {
				rest(perk);
				perk.onCast.accept(this, ability);
			}
		}
	}

	private void helped(ServerPlayer target, float amount) {
		Perk.Helped helped = new Perk.Helped(this, target, amount);
		for (Perk perk : List.copyOf(perks.values())) {
			if (perk.onHelp != null && rested(perk) && perk.helpWhen.test(helped)) {
				rest(perk);
				perk.onHelp.accept(helped);
			}
		}
	}

	/** After they really lost health, in game health. */
	void hurt(float amount) {
		if (Downed.is(player) || !player.isAlive()) {
			return;
		}
		assassin.hurt();
		for (Perk perk : List.copyOf(perks.values())) {
			if (perk.onHurt != null && rested(perk) && perk.hurtWhen.test(this)) {
				rest(perk);
				perk.onHurt.accept(this, amount * Formulas.SHOWN);
			}
		}
	}

	/** True every time this has been asked so many times. */
	boolean count(String what, int every) {
		int next = counting.merge(what, 1, Integer::sum);
		if (next >= every) {
			counting.remove(what);
			return true;
		}
		return false;
	}

	/** A buff that builds up with every call, up to most of them. */
	void stack(String id, int most, StatBlock each, int ticks) {
		int many = buffs.containsKey(id) ? Math.min(most, counting.getOrDefault(id, 0) + 1) : 1;
		counting.put(id, many);
		buffs.put(id, new Buff(each.times(many), now + ticks));
	}

	/** Ticks since they last moved. */
	public int still() {
		return now - movedAt;
	}

	/** Takes this many ticks off every cooldown. */
	void hasten(int ticks) {
		cooldowns.replaceAll((id, cooldown) -> new Cooldown(cooldown.ready - ticks, cooldown.full));
	}

	void refund(Ability ability) {
		cooldowns.remove(ability.id());
	}

	/** What's helping them right now, as id and ticks left. */
	Map<String, Integer> buffsLeft() {
		Map<String, Integer> left = new LinkedHashMap<>();
		buffs.forEach((id, buff) -> {
			if (!id.startsWith(QUIET)) {
				left.put(id, buff.until - now);
			}
		});
		return left;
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

	/** Gives part of a spent one back. In town, where nothing charges, that still counts. */
	void refundUltimate(float percent) {
		granted = Dungeon.isHere(player) && !Dungeon.isFighting(player);
		chargeUltimate(percent);
	}

	public void chargeUltimate(float percent) {
		if (leapStart < 0) {
			ultimate = Math.min(100, ultimate + percent);
		}
	}

	/** An enemy's hit throws them, less so while something holds them in place. */
	void shoved(Vec3 speed) {
		double steady = vanguard.guards.steady();
		if (steady < 1) {
			push(speed.scale(1 - steady));
		}
	}

	/** Throws them. */
	public void push(Vec3 speed) {
		if (vanguard.isRooted()) {
			return;
		}
		player.setDeltaMovement(speed);
		player.connection.send(new ClientboundSetEntityMotionPacket(player));
	}

	/** A whole pose for a 3D weapon. null goes back to how they normally stand with it. ticks is how long it should take. */
	public void form(Motion motion, float ticks) {
		form(motion, ticks, 0);
	}

	public void form(Motion motion, float ticks, float start) {
		Net.form(player, motion, ticks, start);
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
