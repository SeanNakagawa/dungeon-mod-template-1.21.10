package net.sean.dungeonmod;

import java.util.Comparator;
import java.util.List;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The marksman's weapons, one of these for each player and all of it on the server: charging, aiming, what left click fires and what
 * right click does. What's in the air already lives in Bolt, Thrown and Disc and doesn't care what they hold next.
 * Every number is in Config, under marksman.
 */
public final class Shots {
	/** How someone is aiming: not, Eagle's Focus, through a scope, or down iron sights. Everyone's game knows. */
	public static final int HIP = 0, FOCUS = 1, SCOPE = 2, SIGHTS = 3;
	private static final AttachmentType<Integer> AIMING = AttachmentRegistry.create(DungeonMod.id("aiming"),
			builder -> builder.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all()));
	/** Whether their chakram is out, so nobody draws it in their hand. */
	private static final AttachmentType<Boolean> EMPTY = AttachmentRegistry.create(DungeonMod.id("empty_handed"),
			builder -> builder.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));
	/** 1 with a special bolt loaded, 2 while a repeater is overloaded. */
	private static final AttachmentType<Integer> LOADED = AttachmentRegistry.create(DungeonMod.id("loaded"),
			builder -> builder.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all()));

	private static final int BRASS = 0xE0B060;

	private final Hero hero;
	private int now;
	private ItemStack charging = ItemStack.EMPTY; // the very one that's being drawn, not just one like it
	private int chargeFrom = -1, chargeSlot;
	private boolean full;
	private int aim, aimUntil;
	private int overUntil, jamUntil;
	private boolean piercing;
	private int sprayed = -99;
	private boolean spraying, left;
	private int rendUntil, rendId; // see Thrown
	private int fanFrom = -1, fanHeld;

	Shots(Hero hero) {
		this.hero = hero;
	}

	public static void register() {
		// Loads the class, which registers the attachments.
	}

	private static Config.Marksman config() {
		return Config.get().marksman;
	}

	public static int aiming(Player player) {
		return player.getAttachedOrElse(AIMING, HIP);
	}

	public static boolean isEmptyHanded(Player player) {
		return player.getAttachedOrElse(EMPTY, false);
	}

	public static int loaded(Player player) {
		return player.getAttachedOrElse(LOADED, 0);
	}

	private WeaponType type() {
		return Gear.held(hero.player).type();
	}

	// ---- Charging, the same for everything that does it ----

	/** Left click, every tick it's down. Returns whether that's all there is to it for now. */
	boolean primary() {
		WeaponType type = type();
		if (!type.charges()) {
			return false;
		}
		if (chargeFrom < 0 && hero.canAttack()) {
			chargeFrom = now;
			charging = hero.player.getMainHandItem();
			chargeSlot = hero.player.getInventory().getSelectedSlot();
			full = false;
			hero.form(type == WeaponType.LONGBOW ? Motion.LONGBOW_DRAW : type == WeaponType.CROSSBOW ? Motion.CROSSBOW_CRANK : Motion.BALLISTA_CRANK, time(type));
			hero.sound(type == WeaponType.LONGBOW ? SoundEvents.CROSSBOW_LOADING_START.value() : SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 0.7F, type == WeaponType.BALLISTA ? 0.5F : 0.8F);
		}
		return true;
	}

	/** Ticks to a full charge. */
	private int time(WeaponType type) {
		return Formulas.swing(type.swing, hero.stats());
	}

	/** From 0 to 100, and 0 when nothing is charging. */
	public int charge() {
		return fanFrom >= 0 ? Math.max(1, (int) Math.round(tight() * 100)) : chargeFrom < 0 ? 0 : Math.max(1, Math.min(100, (now - chargeFrom) * 100 / time(type())));
	}

	/** Left click came up. */
	void release() {
		if (chargeFrom < 0) {
			return;
		}
		float part = charge() / 100F;
		WeaponType type = type();
		boolean still = isStillHeld();
		chargeFrom = -1;
		charging = ItemStack.EMPTY;
		if (!still || Status.isHelpless(hero.player) || Downed.is(hero.player)) {
			hero.form(null, 0);
			return;
		}
		Gear.Weapon weapon = Gear.held(hero.player);
		hero.restPrimary(switch (type) {
			case LONGBOW -> arrow(weapon, part);
			case CROSSBOW -> bolt(weapon, part);
			default -> heavy(weapon, part);
		});
	}

	private boolean isStillHeld() {
		return hero.player.getMainHandItem() == charging && hero.player.getInventory().getSelectedSlot() == chargeSlot;
	}

	// ---- Rend ----

	/** The number of the Rend that's going on, or 0. */
	int rending() {
		return rendUntil > 0 ? rendId : 0;
	}

	/** Percent of it that's left. */
	int shownRend() {
		return rendUntil <= 0 ? 0 : Math.max(1, (rendUntil - now) * 100 / Math.max(1, config().rendTicks));
	}

	/** Over, by itself or because they pressed again. */
	private void pull() {
		rendUntil = 0;
		hero.endBuff("rend");
		hero.cool(Abilities.RENDING, config().rendCooldown);
		if (type() == WeaponType.KNIFE) {
			hero.form(Motion.KNIFE_REND, 14);
		} else {
			hero.play(Move.PULL);
		}
		hero.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.9F, 1.4F);
		hero.after(3, () -> Thrown.pull(hero));
	}

	// ---- Hand crossbows: crossed and pulled back for as long as they hold on ----

	/** Right click, every tick it's down. Returns whether this weapon has something to hold. */
	boolean hold() {
		if (type() != WeaponType.HANDBOWS) {
			return false;
		}
		fanHeld = now;
		if (fanFrom < 0 && hero.isReady(Abilities.FAN)) {
			fanFrom = now;
			hero.form(Motion.HANDBOWS_PULL, config().fanTight);
			hero.sound(SoundEvents.CROSSBOW_LOADING_START.value(), 0.9F, 1.2F);
		}
		return true;
	}

	/** Right click came up. */
	void letGo() {
		if (fanFrom >= 0) {
			fan();
		}
	}

	/** From 0 to 1, how tight the spread is. */
	private double tight() {
		return Math.min(1, (now - fanFrom) / (double) Math.max(1, config().fanTight));
	}

	private void letDown() {
		if (chargeFrom >= 0) {
			chargeFrom = -1;
			charging = ItemStack.EMPTY;
			hero.form(null, 0);
		}
	}

	// ---- Every tick ----

	void tick() {
		now++;
		WeaponType type = type();
		if (chargeFrom >= 0 && (!isStillHeld() || Status.isHelpless(hero.player) || Downed.is(hero.player))) {
			letDown();
		}
		if (chargeFrom >= 0) {
			slow(type == WeaponType.LONGBOW ? config().longbowSlow : type == WeaponType.CROSSBOW ? config().crossbowSlow : config().ballistaSlow);
			int time = now - chargeFrom, ticks = time(type);
			if (type != WeaponType.LONGBOW && time < ticks && time % (type == WeaponType.BALLISTA ? 5 : 4) == 0) { // the ratchet
				hero.sound(SoundEvents.TRIPWIRE_CLICK_ON, 0.5F, 0.7F + 0.7F * time / ticks);
			}
			if (time >= ticks && !full) {
				full = true;
				if (type == WeaponType.LONGBOW) {
					hero.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 0.5F, 1.8F);
				} else {
					hero.sound(SoundEvents.CROSSBOW_LOADING_END.value(), 1, type == WeaponType.BALLISTA ? 0.6F : 0.9F); // locked in
				}
			}
		}
		if (rendUntil > 0) {
			if (now >= rendUntil || !type.isThrown()) {
				pull();
			} else if (now % 5 == 0) {
				hero.world().sendParticles(new net.minecraft.core.particles.DustParticleOptions(0xFF5A4A, 0.8F), hero.player.getX(), hero.player.getY() + 1, hero.player.getZ(), 4, 0.35, 0.5, 0.35, 0);
			}
		}
		if (fanFrom >= 0) {
			slow(20);
			int time = now - fanFrom;
			if (Status.isHelpless(hero.player) || Downed.is(hero.player)) {
				fanFrom = -1;
				hero.form(null, 0);
			} else if (time >= config().fanMost || now - fanHeld > 4) {
				fan();
			} else if (time == config().fanTight) {
				hero.sound(SoundEvents.CROSSBOW_LOADING_END.value(), 1, 1.5F);
			} else if (time < config().fanTight && time % 5 == 0) {
				hero.sound(SoundEvents.TRIPWIRE_CLICK_ON, 0.5F, 0.8F + time * 0.02F);
			}
		}
		if (aim != HIP) {
			slow(aim == FOCUS ? config().focusSlow : aim == SCOPE ? config().scopeSlow : config().sightsSlow);
			if (aim == FOCUS && now >= aimUntil || Status.isHelpless(hero.player) || Downed.is(hero.player)) {
				aim(HIP);
			}
		}
		if (overUntil > 0 && now >= overUntil) {
			overUntil = 0;
			jamUntil = now + config().overloadRest;
			if (type == WeaponType.REPEATER) {
				hero.restPrimary(config().overloadRest);
				hero.form(Motion.REPEATER_VENT, config().overloadRest);
				hero.sound(SoundEvents.FIRE_EXTINGUISH, 0.7F, 1.2F);
			}
		}
		if (spraying && now - sprayed > 6) {
			spraying = false;
			hero.form(null, 0);
		}
		if (spraying) {
			slow(config().bellowsSlow);
		}
		boolean empty = Disc.of(hero) != null;
		if (empty != isEmptyHanded(hero.player)) {
			if (empty) {
				hero.player.setAttached(EMPTY, true);
			} else {
				hero.player.removeAttached(EMPTY);
			}
		}
		int loaded = piercing && type == WeaponType.CROSSBOW ? 1 : overUntil > 0 && type == WeaponType.REPEATER ? 2 : 0;
		if (loaded != loaded(hero.player)) {
			if (loaded == 0) {
				hero.player.removeAttached(LOADED);
			} else {
				hero.player.setAttached(LOADED, loaded);
			}
		}
	}

	private void slow(float percent) {
		if (percent > 0) {
			hero.quietBuff("shots", StatBlock.of(Stat.MOVE_SPEED, -percent), 3);
		}
	}

	/** Another weapon came out, or they went down. Charge and aim are gone for good, a loaded bolt goes back in the bag. Cooldowns keep running. */
	void reset() {
		chargeFrom = -1;
		charging = ItemStack.EMPTY;
		aim(HIP);
		overUntil = 0;
		piercing = spraying = false;
		fanFrom = -1;
	}

	private void aim(int how) {
		if (aim == how) {
			return;
		}
		aim = how;
		if (how == HIP) {
			hero.player.removeAttached(AIMING);
		} else {
			hero.player.setAttached(AIMING, how);
		}
	}

	public int aim() {
		return aim;
	}

	/** Extra damage for a headshot, in percent. */
	float headBonus() {
		return aim == FOCUS ? config().focusHead : 0;
	}

	public boolean isLoaded() {
		return piercing;
	}

	public boolean isOverloaded() {
		return overUntil > 0;
	}

	/** 0 when it can be thrown, 1 when it's out, 2 when it's on its way back. */
	int disc() {
		Disc disc = Disc.of(hero);
		return disc == null ? 0 : disc.isComing() ? 2 : 1;
	}

	// ---- Left click ----

	/** Returns the ticks until the next one, or -1 if this isn't one of ours. */
	int fire(Gear.Weapon weapon) {
		return switch (weapon.type()) {
			case SHORTBOW -> quick(weapon);
			case REPEATER -> repeat(weapon);
			case HANDBOWS -> alternate(weapon);
			case RIFLE -> rifle(weapon);
			case PISTOL -> pistol(weapon);
			case CHAKRAM -> disc(weapon);
			case BELLOWS -> spray(weapon);
			case MORTAR -> grenade(weapon, false);
			default -> -1;
		};
	}

	private int swing(Gear.Weapon weapon) {
		return Formulas.swing(weapon.type().swing, hero.stats());
	}

	/** One shot in the air, with everything it does on the way. each later enemy in line takes keeps times what the one before did. */
	private Bolt shot(Gear.Weapon weapon, double strength, double speed, double gravity, int pierce, double keeps, double push, float armor) {
		double homing = Arsenal.home(hero, 0);
		int[] hits = {0};
		return Bolt.from(hero.player).speed(homing > 0 ? speed * 0.6 : speed).size(0.25).range(weapon.type().reach).gravity(homing > 0 ? 0 : gravity).homing(homing)
				.pierce(Arsenal.pierce(hero) + pierce).color(homing > 0 ? 0x9DFFB0 : 0xD9C9A8).quiet()
				.onHit((mob, far) -> Combat.hit(hero, (Mob) mob, Hit.projectile(strength * Math.pow(keeps, hits[0]++), far).using(weapon).armor(armor).push(hero.look().scale(push))));
	}

	private void arrows(Gear.Weapon weapon, double strength, double speed, double wobble, int pierce, double keeps, float armor, Item look, double size) {
		for (Vec3 way : Arsenal.volley(hero, hero.aim(wobble), 5)) {
			shot(weapon, strength, speed, 0.012, pierce, keeps, 0.18 + strength * 0.1, armor).look(look, Net.Prop.POINT, size)
					.onEnd(at -> hero.soundAt(at, SoundEvents.ARROW_HIT, 0.5F, 1.2F)).fire(way);
		}
	}

	/** Only a full draw is worth the whole Attack. It also flies further and faster. */
	private int arrow(Gear.Weapon weapon, float part) {
		Config.Marksman c = config();
		hero.form(Motion.LONGBOW_LOOSE, 7);
		double strength = c.weakest + (1 - c.weakest) * part * part;
		hero.sound(SoundEvents.ARROW_SHOOT, 0.9F, 0.6F + part * 0.5F);
		for (Vec3 way : Arsenal.volley(hero, hero.aim(part >= 1 ? aim == FOCUS ? 0 : 0.15 : 1.2 - part), 4)) {
			shot(weapon, strength, 1.5 + c.longbowSpeed * part, 0.012 - 0.006 * part, part >= 1 ? 1 : 0, 0.8, 0.2 + part * 0.2, 0).range(weapon.type().reach * (0.4 + 0.6 * part))
					.look(Items.ARROW, Net.Prop.POINT, 0.9).trail(part >= 1 ? ParticleTypes.CRIT : null).onEnd(at -> hero.soundAt(at, SoundEvents.ARROW_HIT, 0.5F, 1.2F)).fire(way);
		}
		if (part >= 1) {
			hero.sound(SoundEvents.PLAYER_ATTACK_CRIT, 0.5F, 0.8F);
		}
		return 6;
	}

	private int quick(Gear.Weapon weapon) {
		int wait = swing(weapon);
		hero.form(Motion.SHORTBOW_SHOT, wait);
		hero.sound(SoundEvents.ARROW_SHOOT, 0.7F, 1.35F);
		arrows(weapon, 1, 2.4, 1, 0, 0.8, 0, Items.ARROW, 0.75);
		return wait;
	}

	private int bolt(Gear.Weapon weapon, float part) {
		Config.Marksman c = config();
		boolean special = piercing;
		piercing = false;
		hero.form(Motion.CROSSBOW_FIRE, 10);
		hero.sound(SoundEvents.CROSSBOW_SHOOT, 1, special ? 0.65F : 0.9F);
		double strength = (c.weakest + (1 - c.weakest) * part) * (special ? c.piercingStrength : 1);
		int through = (int) Math.floor(c.crossbowPierce * part + 0.01) + (special ? c.piercingMore : 0);
		for (Vec3 way : Arsenal.volley(hero, hero.aim(0.3), 4)) {
			Bolt bolt = shot(weapon, strength, 2.6 + part, 0.006, through, special ? 0.92 : c.crossbowKeeps, 0.35, special ? c.piercingArmor : c.crossbowArmor)
					.look(ModItems.HEAVY_BOLT, Net.Prop.POINT, 0.9).onEnd(at -> hero.soundAt(at, SoundEvents.TRIDENT_HIT_GROUND, 0.6F, 1.4F));
			if (special) {
				bolt.color(0x7FD4FF).trail(ParticleTypes.ELECTRIC_SPARK);
				hero.sound(SoundEvents.TRIDENT_THUNDER.value(), 0.35F, 2);
			}
			bolt.fire(way);
		}
		return 11;
	}

	private int repeat(Gear.Weapon weapon) {
		if (now < jamUntil) {
			return jamUntil - now;
		}
		Config.Marksman c = config();
		int wait = swing(weapon);
		if (overUntil > 0) { // it winds up while it lasts
			double heat = 1 - (overUntil - now) / (double) c.overloadTicks;
			wait = Math.max(2, (int) Math.round(wait * (0.65 - 0.3 * Math.min(1, heat * 2))));
			hero.sound(SoundEvents.CROSSBOW_SHOOT, 0.8F, 1.4F + (float) heat * 0.5F);
			if (hero.player.getRandom().nextFloat() * 100 < c.overloadExtra) {
				arrows(weapon, 0.7, 2.8, 3, 0, 0.8, 0, ModItems.HEAVY_BOLT, 0.65);
			}
			Vec3 at = hero.hand().add(hero.look().scale(0.7));
			hero.world().sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 2, 0.05, 0.05, 0.05, 0.02);
		} else {
			hero.sound(SoundEvents.CROSSBOW_SHOOT, 0.8F, 1.35F);
		}
		hero.form(Motion.REPEATER_FIRE, wait);
		arrows(weapon, 1, 2.8, 0.8, 0, 0.8, 0, ModItems.HEAVY_BOLT, 0.7);
		return wait;
	}

	/** Whose turn it is: returns true when it's the left hand's. */
	boolean swap() {
		left = !left;
		return left;
	}

	private int alternate(Gear.Weapon weapon) {
		int wait = swing(weapon);
		left = !left;
		hero.form(left ? Motion.HANDBOWS_LEFT : Motion.HANDBOWS_RIGHT, wait + 1);
		hero.sound(SoundEvents.CROSSBOW_SHOOT, 0.65F, left ? 1.75F : 1.6F);
		arrows(weapon, 1, 2.6, 1.2, 0, 0.8, 0, ModItems.HEAVY_BOLT, 0.55);
		return wait;
	}

	private int heavy(Gear.Weapon weapon, float part) {
		Config.Marksman c = config();
		hero.form(Motion.BALLISTA_FIRE, 18);
		hero.sound(SoundEvents.CROSSBOW_SHOOT, 1.2F, 0.5F);
		hero.sound(SoundEvents.WIND_CHARGE_BURST.value(), 0.7F + part * 0.5F, 0.6F);
		double strength = 0.12 + 0.88 * part * part;
		shot(weapon, strength, 2 + c.ballistaSpeed * part, 0.004, (int) Math.round(c.ballistaPierce * part), c.ballistaKeeps, 0.4 + part * 0.6, 40).size(0.45)
				.look(ModItems.BALLISTA_BOLT, Net.Prop.POINT, 1.6).trail(part >= 1 ? ParticleTypes.CLOUD : null)
				.onEnd(at -> {
					hero.soundAt(at, SoundEvents.TRIDENT_HIT_GROUND, 1.2F, 0.6F);
					hero.world().sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 12, 0.2, 0.2, 0.2, 0.3);
				}).fire(hero.aim(0.1));
		hero.push(hero.player.getDeltaMovement().add(hero.look().scale(-c.ballistaKick * part)));
		Net.tell(hero.player, "kick", Double.toString(1 + 4 * part));
		return 18;
	}

	// ---- Guns: whoever is on the line is hit the moment it goes off ----

	/** Returns how many it hit. falls is how much is left at the far end of its reach. */
	private int bullet(Gear.Weapon weapon, Vec3 way, double good, double falls, double push) {
		ServerPlayer player = hero.player;
		Vec3 eye = player.getEyePosition(), end = eye.add(way.scale(weapon.type().reach));
		HitResult wall = hero.world().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		Vec3 reached = wall.getLocation(), stop = reached;
		int left = 1 + Arsenal.pierce(hero), hits = 0;
		List<Mob> line = hero.world().getEntitiesOfClass(Mob.class, new AABB(eye, reached).inflate(1), mob -> Spell.isTarget(mob)
				&& (mob.getBoundingBox().inflate(0.12).clip(eye, reached).isPresent() || Heads.of(mob).clip(eye, reached).isPresent())).stream()
				.sorted(Comparator.comparingDouble(mob -> mob.distanceToSqr(eye))).toList();
		for (Mob mob : line) {
			if (left-- <= 0) {
				break;
			}
			double far = mob.distanceTo(player), keeps = far <= good ? 1 : 1 - (1 - falls) * Math.min(1, (far - good) / Math.max(1, weapon.type().reach - good));
			Heads.now = new Heads.Path(eye, way, 0);
			if (Combat.hit(hero, mob, Hit.projectile(keeps * Math.pow(0.8, hits), far).using(weapon).push(way.scale(push)))) {
				hits++;
			}
			Heads.now = null;
			if (left == 0) {
				stop = mob.getBoundingBox().inflate(0.12).clip(eye, stop).orElse(mob.getBoundingBox().getCenter());
			}
		}
		if (wall.getType() != HitResult.Type.MISS && left > 0) {
			hero.world().sendParticles(ParticleTypes.SMOKE, stop.x, stop.y, stop.z, 4, 0.04, 0.04, 0.04, 0.01);
			hero.world().sendParticles(ParticleTypes.CRIT, stop.x, stop.y, stop.z, 3, 0.04, 0.04, 0.04, 0.15);
			hero.soundAt(stop, SoundEvents.STONE_HIT, 0.8F, 1.6F);
			if (wall instanceof net.minecraft.world.phys.BlockHitResult block) {
				Crates.hit(player, block.getBlockPos());
			}
		}
		Net.line(hero.world(), 0, muzzle(), stop, 0.018, 0xC0FFE9B8, 3);
		return hits;
	}

	private Vec3 muzzle() {
		Vec3 ahead = hero.look(), side = new Vec3(-hero.ahead().z, 0, hero.ahead().x);
		return aim == HIP ? hero.player.getEyePosition().add(ahead.scale(1.1)).add(side.scale(0.28)).add(0, -0.25, 0) : hero.player.getEyePosition().add(ahead.scale(1.4)).add(0, -0.1, 0);
	}

	private void flash(int smoke, float volume, float pitch, double kick) {
		Vec3 at = muzzle();
		for (ServerPlayer viewer : hero.world().players()) {
			if (viewer != hero.player || aim != SCOPE) { // through a scope it would be all they see
				hero.world().sendParticles(viewer, ParticleTypes.SMOKE, false, false, at.x, at.y, at.z, viewer == hero.player && aim != HIP ? 2 : smoke, 0.06, 0.06, 0.06, 0.02);
				hero.world().sendParticles(viewer, ParticleTypes.SMALL_FLAME, false, false, at.x, at.y, at.z, 3, 0.03, 0.03, 0.03, 0.03);
			}
		}
		hero.sound(SoundEvents.FIREWORK_ROCKET_BLAST, volume, pitch);
		Net.tell(hero.player, "kick", Double.toString(kick));
	}

	private int rifle(Gear.Weapon weapon) {
		int wait = swing(weapon);
		hero.form(Motion.RIFLE_FIRE, wait);
		flash(6, 1, 0.95F, config().rifleKick);
		hero.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.25F, 1.9F);
		for (Vec3 way : Arsenal.volley(hero, aim == SCOPE ? hero.look() : hero.aim(config().rifleHip), 3)) {
			bullet(weapon, way, 60, 0.7, 0.3);
		}
		hero.after(Math.round(wait * 0.45F), () -> hero.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 0.5F, 1.8F)); // the bolt, back and forth
		hero.after(Math.round(wait * 0.72F), () -> hero.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 0.5F, 1.9F));
		return wait;
	}

	private int pistol(Gear.Weapon weapon) {
		int wait = swing(weapon);
		hero.form(Motion.PISTOL_FIRE, wait);
		flash(3, 0.8F, 1.5F, config().pistolKick);
		for (Vec3 way : Arsenal.volley(hero, aim == SIGHTS ? hero.look() : hero.aim(config().pistolHip), 4)) {
			bullet(weapon, way, 16, 0.4, 0.12);
		}
		hero.after(Math.round(wait * 0.6F), () -> hero.sound(SoundEvents.LEVER_CLICK, 0.5F, 1.9F));
		return wait;
	}

	// ---- Chakram ----

	private int disc(Gear.Weapon weapon) {
		if (!Disc.launch(hero, weapon, hero.player.getMainHandItem().getItem(), hero.aim(0.2))) {
			return 2;
		}
		hero.form(Motion.DISC_THROW, 9);
		hero.sound(SoundEvents.TRIDENT_THROW.value(), 0.9F, 1.5F);
		return 9;
	}

	/** It's back in the hand. */
	void caught() {
		hero.sound(SoundEvents.TRIDENT_RETURN, 0.8F, 1.7F);
		hero.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.6F, 1.8F);
		if (type() == WeaponType.CHAKRAM) {
			hero.form(Motion.DISC_CATCH, 6);
			hero.restPrimary(2);
		}
	}

	// ---- Cinder Bellows ----

	private int spray(Gear.Weapon weapon) {
		Config.Marksman c = config();
		if (!spraying) {
			spraying = true;
			hero.form(Motion.BELLOWS_SPRAY, 20);
			hero.sound(SoundEvents.FIRECHARGE_USE, 0.7F, 0.8F);
		}
		sprayed = now;
		if (hero.count("bellows", 2)) {
			hero.sound(SoundEvents.BLAZE_SHOOT, 0.3F, 0.6F + hero.player.getRandom().nextFloat() * 0.2F);
		}
		flames(c.bellowsReach, c.bellowsWidth, 14);
		for (Mob mob : cone(c.bellowsReach, c.bellowsWidth)) {
			Combat.hit(hero, mob, Hit.projectile(1, 0).using(weapon).push(hero.ahead().scale(0.04)).with(Status.BURN, c.bellowsBurn));
		}
		Crates.sweep(hero.player, 3);
		return swing(weapon);
	}

	/** Everyone in a cone they can see, up and down included. */
	private List<Mob> cone(double reach, double wide) {
		Vec3 eye = hero.player.getEyePosition(), look = hero.look();
		double least = Math.cos(Math.toRadians(wide / 2));
		return hero.world().getEntitiesOfClass(Mob.class, new AABB(eye, eye).inflate(reach + 1), mob -> {
			Vec3 to = mob.getBoundingBox().getCenter().subtract(eye);
			double far = to.length() - mob.getBbWidth() / 2;
			return Spell.isTarget(mob) && far < reach && (far < 1 || to.normalize().dot(look) > least - 0.08) && hero.player.hasLineOfSight(mob);
		});
	}

	private void flames(double reach, double wide, int count) {
		Vec3 from = hero.player.getEyePosition().add(hero.look().scale(0.9)).add(0, -0.3, 0).add(new Vec3(-hero.ahead().z, 0, hero.ahead().x).scale(aim == HIP ? 0.25 : 0));
		var random = hero.player.getRandom();
		for (int i = 0; i < count; i++) {
			Vec3 way = hero.look().add(new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(Math.toRadians(wide) * 0.2)).normalize();
			double pace = reach * (0.05 + random.nextDouble() * 0.045);
			// With a count of 0 the game takes the last numbers as one particle's speed.
			hero.world().sendParticles(i % 5 == 0 ? ParticleTypes.LARGE_SMOKE : i % 3 == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.FLAME, from.x, from.y, from.z, 0, way.x * pace, way.y * pace, way.z * pace, 1);
		}
	}

	// ---- Rivet Mortar ----

	private int grenade(Gear.Weapon weapon, boolean cluster) {
		Config.Marksman c = config();
		int wait = swing(weapon);
		hero.form(Motion.MORTAR_FIRE, Math.min(18, wait));
		hero.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.35F, 1.7F);
		hero.sound(SoundEvents.PISTON_EXTEND, 1, 0.7F);
		hero.quietBuff("mortar", StatBlock.of(Stat.MOVE_SPEED, -c.mortarSlow), 10);
		Vec3 at = muzzle();
		hero.world().sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 6, 0.1, 0.1, 0.1, 0.03);
		lob(weapon, ModItems.GRENADE, cluster ? 1.15 : 1, c.mortarSpeed, hero.aim(0.3).add(0, 0.12, 0), at, c.mortarBounce)
				.color(cluster ? 0xFF8A3A : BRASS).trail(ParticleTypes.SMOKE)
				.fuse(cluster ? c.mortarFuse - 5 : c.mortarFuse)
				.onEnd(spot -> {
					if (!cluster) {
						Arsenal.blast(hero, weapon, spot, c.mortarRadius, 1);
						return;
					}
					hero.soundAt(spot, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1, 1.3F);
					Arsenal.blast(hero, weapon, spot, c.mortarRadius * 0.6, c.clusterStrength);
					for (int i = 0; i < c.clusterPieces; i++) {
						double a = Math.PI * 2 * i / c.clusterPieces;
						lob(weapon, ModItems.GRENADE, 0.55, 0.42, new Vec3(Math.cos(a), 1.5, Math.sin(a)), spot.add(0, 0.3, 0), 0).color(0xFF8A3A)
								.onEnd(piece -> Arsenal.blast(hero, weapon, piece, c.clusterRadius, c.clusterStrength)).fire(new Vec3(Math.cos(a), 1.5, Math.sin(a)));
					}
				}).fire(hero.aim(0.3).add(0, 0.12, 0));
		return wait;
	}

	/** Something heavy in an arc. Touching an enemy always sets it off. */
	private Bolt lob(Gear.Weapon weapon, Item look, double size, double pace, Vec3 way, Vec3 from, double bounce) {
		return Bolt.from(hero.player).at(from).speed(pace).size(0.3).range(120).gravity(config().mortarGravity).bounce(bounce > 0 ? 99 : 0, bounce).look(look, Net.Prop.FLOAT, size).quiet()
				.onHit((mob, far) -> {
				});
	}

	// ---- Right click ----

	/** Returns whether it was one of ours. */
	boolean secondary() {
		WeaponType type = type();
		Ability ability = Abilities.secondary(Gear.held(hero.player));
		if (ability == null || type.kind != Formulas.Kind.PROJECTILE) {
			return false;
		}
		if (type == WeaponType.RIFLE || type == WeaponType.PISTOL) {
			if (hero.isFree()) {
				aim(aim != HIP ? HIP : type == WeaponType.RIFLE ? SCOPE : SIGHTS);
				hero.sound(aim == HIP ? SoundEvents.SPYGLASS_STOP_USING : SoundEvents.SPYGLASS_USE, 0.7F, type == WeaponType.RIFLE ? 1.1F : 1.5F);
			}
			return true;
		}
		if (type == WeaponType.LONGBOW && aim == FOCUS) {
			aim(HIP);
			return true;
		}
		if (type == WeaponType.CHAKRAM) {
			Disc disc = Disc.of(hero);
			if (disc != null && disc.isReady()) {
				disc.recall();
			}
			return true;
		}
		if (rendUntil > 0 && type.isThrown()) {
			pull(); // again before it's over: everything comes back now
			return true;
		}
		if (!hero.isReady(ability.id())) {
			return true;
		}
		Gear.Weapon weapon = Gear.held(hero.player);
		Config.Marksman c = config();
		int cooldown = switch (type) {
			case LONGBOW -> {
				aim(FOCUS);
				aimUntil = now + c.focusTicks;
				hero.sound(SoundEvents.SPYGLASS_USE, 1, 0.8F);
				hero.sound(SoundEvents.PHANTOM_FLAP, 0.4F, 1.8F);
				yield c.focusCooldown;
			}
			case SHORTBOW -> volley(weapon);
			case CROSSBOW -> {
				if (piercing) {
					yield 0;
				}
				piercing = true;
				if (chargeFrom < 0) {
					hero.form(Motion.CROSSBOW_LOAD, 12);
				}
				hero.sound(SoundEvents.CROSSBOW_LOADING_END.value(), 1, 1.4F);
				hero.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.7F, 1.6F);
				yield c.piercingCooldown;
			}
			case REPEATER -> {
				overUntil = now + c.overloadTicks;
				jamUntil = 0;
				hero.sound(SoundEvents.PISTON_CONTRACT, 1, 1.5F);
				hero.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.5F, 1.7F);
				hero.restPrimary(0);
				yield c.overloadCooldown;
			}
			case BALLISTA -> anchor(weapon);
			case KNIFE, TOMAHAWK, JAVELIN -> {
				rendUntil = now + c.rendTicks;
				rendId++;
				hero.buff("rend", StatBlock.of(Stat.ATTACK_SPEED, c.rendSpeed), c.rendTicks);
				hero.sound(SoundEvents.TRIDENT_THUNDER.value(), 0.4F, 1.9F);
				Spell.ripple(hero.world(), hero.player.position(), 1.6, 0xFF5A4A);
				hero.casted(ability);
				yield 0; // it rests once it's over
			}
			case BELLOWS -> backdraft(weapon);
			case MORTAR -> {
				hero.restPrimary(grenade(weapon, true));
				yield c.clusterCooldown;
			}
			default -> 0;
		};
		if (cooldown > 0) {
			hero.cool(ability.id(), cooldown);
			hero.casted(ability);
		}
		return true;
	}

	/** A quick fan of arrows. Each one finds its own target. */
	private int volley(Gear.Weapon weapon) {
		Config.Marksman c = config();
		hero.form(Motion.SHORTBOW_VOLLEY, 11);
		hero.busyFor(8);
		hero.after(4, () -> {
			hero.sound(SoundEvents.ARROW_SHOOT, 1, 0.9F);
			hero.sound(SoundEvents.CROSSBOW_SHOOT, 0.5F, 1.8F);
			Vec3 look = hero.look();
			for (int i = 0; i < c.volleyArrows; i++) {
				double t = c.volleyArrows == 1 ? 0 : i / (c.volleyArrows - 1.0) - 0.5;
				Vec3 way = look.yRot((float) Math.toRadians(c.volleyWidth * t)).add(0, (i % 3 - 1) * 0.035, 0);
				shot(weapon, c.volleyStrength, 2.3, 0.014, 0, 0.8, 0.2, 0).range(30).look(Items.ARROW, Net.Prop.POINT, 0.7).fire(way);
			}
		});
		return c.volleyCooldown;
	}

	/** Every bolt at once, both arms flung wide. The longer they were held back, the closer together the bolts are. */
	private void fan() {
		Config.Marksman c = config();
		double tight = tight(), wide = c.fanWidth + (c.fanLeast - c.fanWidth) * tight;
		fanFrom = -1;
		if (type() != WeaponType.HANDBOWS) {
			return;
		}
		Gear.Weapon weapon = Gear.held(hero.player);
		hero.form(Motion.HANDBOWS_FAN, 14);
		hero.busyFor(6);
		hero.restPrimary(8);
		hero.sound(SoundEvents.CROSSBOW_SHOOT, 1, 1.2F);
		hero.sound(SoundEvents.CROSSBOW_SHOOT, 0.8F, 1.7F);
		hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.5F);
		Net.tell(hero.player, "kick", Double.toString(1 + tight));
		Vec3 look = hero.look();
		var random = hero.player.getRandom();
		for (int i = 0; i < c.fanBolts; i++) {
			double t = c.fanBolts == 1 ? 0 : i / (c.fanBolts - 1.0) - 0.5;
			Vec3 way = look.yRot((float) Math.toRadians(wide * t)).add(0, (i % 3 - 1) * 0.0009 * wide + (random.nextDouble() - 0.5) * 0.0006 * wide, 0);
			shot(weapon, c.fanStrength, 2.5, 0.01, 0, 0.8, 0.22, 0).range(20 + 14 * tight).look(ModItems.HEAVY_BOLT, Net.Prop.POINT, 0.5).fire(way);
		}
		hero.cool(Abilities.FAN, c.fanCooldown);
		hero.casted(Abilities.get(Abilities.FAN));
	}

	/** See Harpoon. */
	private int anchor(Gear.Weapon weapon) {
		letDown();
		hero.form(Motion.BALLISTA_FIRE, 16);
		hero.busyFor(12);
		hero.sound(SoundEvents.CROSSBOW_SHOOT, 1.2F, 0.5F);
		hero.sound(SoundEvents.TRIDENT_THROW.value(), 1, 0.6F);
		hero.sound(SoundEvents.CHAIN_PLACE, 1, 0.6F);
		Net.tell(hero.player, "kick", "3");
		Harpoon.launch(hero, weapon, hero.look());
		hero.restPrimary(14);
		return config().anchorCooldown;
	}

	private int backdraft(Gear.Weapon weapon) {
		Config.Marksman c = config();
		spraying = false;
		hero.form(Motion.BELLOWS_BLAST, 14);
		hero.busyFor(8);
		hero.after(4, () -> {
			hero.sound(SoundEvents.FIRECHARGE_USE, 1.2F, 0.6F);
			hero.sound(SoundEvents.WIND_CHARGE_BURST.value(), 0.8F, 0.8F);
			Net.tell(hero.player, "kick", "2.5");
			for (int i = 0; i < 4; i++) {
				hero.after(i, () -> flames(c.backdraftReach * 1.3, c.backdraftWidth, 26));
			}
			for (Mob mob : cone(c.backdraftReach, c.backdraftWidth)) {
				Combat.hit(hero, mob, Hit.projectile(c.backdraftStrength, 0).using(weapon).push(Spell.away(hero.player.position(), mob).scale(c.backdraftPush).add(0, 0.28, 0)).with(Status.BURN, c.bellowsBurn, 2));
			}
			Crates.sweep(hero.player, c.backdraftReach);
			Vec3 spot = hero.player.position().add(hero.ahead().scale(c.backdraftReach * 0.6));
			Spell.zone(hero, spot, 2.4, c.backdraftFire, 10, 0xFF7A2A, pulse -> {
				hero.world().sendParticles(ParticleTypes.FLAME, spot.x, spot.y + 0.15, spot.z, 16, 1.1, 0.05, 1.1, 0.02);
				for (Mob mob : Spell.around(hero.world(), spot, 2.4)) {
					Combat.hit(hero, mob, Hit.projectile(0.6, 0).using(weapon).with(Status.BURN, 40));
				}
			});
		});
		return c.backdraftCooldown;
	}

}
