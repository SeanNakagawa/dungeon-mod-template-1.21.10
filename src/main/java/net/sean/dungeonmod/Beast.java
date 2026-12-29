package net.sean.dungeonmod;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Everything that lives in the Overgrown Catacombs. One entity type for all of them: its look says which model and moves it has,
 * and Beasts what it is and how it fights. The client plays the moves, this only says which one and since when.
 */
public class Beast extends Mob {
	private static final ResourceKey<EntityType<?>> KEY = ResourceKey.create(Registries.ENTITY_TYPE, DungeonMod.id("beast"));
	public static final EntityType<Beast> TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, KEY,
			EntityType.Builder.<Beast>of(Beast::new, MobCategory.MONSTER).sized(1, 2).clientTrackingRange(10).build(KEY));

	private static final EntityDataAccessor<String> LOOK = SynchedEntityData.defineId(Beast.class, EntityDataSerializers.STRING);
	/** The move, a space, and where in it to start, in seconds. */
	private static final EntityDataAccessor<String> MOVE = SynchedEntityData.defineId(Beast.class, EntityDataSerializers.STRING);
	/** Goes up with every move, so the same one twice in a row starts over. */
	private static final EntityDataAccessor<Integer> COUNT = SynchedEntityData.defineId(Beast.class, EntityDataSerializers.INT);

	/** What it does when it does nothing. Usually idle. */
	private static final EntityDataAccessor<String> STANCE = SynchedEntityData.defineId(Beast.class, EntityDataSerializers.STRING);

	/** Something around it with a move of its own, like Aurelia's Dial: its look, the move, where that starts and which way it faces. Empty for nothing. */
	private static final EntityDataAccessor<String> AURA = SynchedEntityData.defineId(Beast.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<Integer> AURAS = SynchedEntityData.defineId(Beast.class, EntityDataSerializers.INT);
	private int surrounded;

	// On the client: when the move began, how far into a step it is, and how much it's walking.
	private int began;
	private float step, stepWas, going, goingWas;
	/** Whatever its kind wants to remember about it. */
	boolean once;
	int counter;
	double kept;

	public Beast(EntityType<? extends Beast> type, Level level) {
		super(type, level);
	}

	static void register() {
		FabricDefaultAttributeRegistry.register(TYPE, createMobAttributes().add(Attributes.MAX_HEALTH, 28).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.FOLLOW_RANGE, 40)
				.add(Attributes.ATTACK_DAMAGE, 1).add(Attributes.STEP_HEIGHT, 1.1));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(LOOK, "sporeling_a");
		builder.define(MOVE, "");
		builder.define(COUNT, 0);
		builder.define(STANCE, "idle");
		builder.define(AURA, "");
		builder.define(AURAS, 0);
	}

	public String look() {
		return entityData.get(LOOK);
	}

	public Beasts.Kind kind() {
		return Beasts.of(look());
	}

	/** Turns it into this one. */
	public Beast become(String look) {
		entityData.set(LOOK, look);
		refreshDimensions();
		return this;
	}

	public String stance() {
		return entityData.get(STANCE);
	}

	public Beast stand(String stance) {
		entityData.set(STANCE, stance);
		return this;
	}

	/** Puts something around it, or takes it away with an empty look. yaw is which way that faces, whatever the body does. */
	public void surround(String look, String move, float yaw, double size) {
		entityData.set(AURA, look.isEmpty() ? "" : look + " " + move + " " + yaw + " " + size);
		entityData.set(AURAS, entityData.get(AURAS) + 1);
	}

	/** Its look, its move, its yaw and its size, or nothing. */
	public String[] aura() {
		return entityData.get(AURA).isEmpty() ? null : entityData.get(AURA).split(" ");
	}

	public float auraSeconds(float partial) {
		return Math.max(0, tickCount - surrounded + partial) / 20F;
	}

	public void play(String move) {
		play(move, 0);
	}

	/** from is in seconds, for moves that start slower than they need to here. */
	public void play(String move, double from) {
		entityData.set(MOVE, move.isEmpty() ? "" : move + " " + from);
		entityData.set(COUNT, entityData.get(COUNT) + 1);
	}

	/** Goes back to standing or walking. */
	public void rest() {
		if (!entityData.get(MOVE).isEmpty()) {
			play("");
		}
	}

	public String move() {
		return entityData.get(MOVE).split(" ")[0];
	}

	/** Seconds into its move. */
	public float seconds(float partial) {
		String[] parts = entityData.get(MOVE).split(" ");
		return (parts.length > 1 ? Float.parseFloat(parts[1]) : 0) + Math.max(0, tickCount - began + partial) / 20F;
	}

	public float ticksSince(float partial) {
		return Math.max(0, tickCount - began + partial);
	}

	/** How far its feet are, in seconds of its walk. */
	public float step(float partial) {
		return stepWas + (step - stepWas) * partial;
	}

	/** 0 standing to 1 walking. */
	public float going(float partial) {
		return goingWas + (going - goingWas) * partial;
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
		super.onSyncedDataUpdated(data);
		if (LOOK.equals(data)) {
			refreshDimensions();
		} else if (COUNT.equals(data)) {
			began = tickCount;
		} else if (AURAS.equals(data)) {
			surrounded = tickCount;
		}
	}

	@Override
	protected EntityDimensions getDefaultDimensions(Pose pose) {
		Beasts.Kind kind = kind();
		return EntityDimensions.scalable(kind.wide, kind.high).withEyeHeight(kind.high * 0.78F);
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			double moved = Math.hypot(getX() - xo, getZ() - zo);
			goingWas = going;
			going += ((moved > 0.012 && isAlive() ? 1 : 0) - going) * 0.3F;
			stepWas = step;
			step += (float) Math.min(0.11, moved / kind().pace);
		} else if (isAlive()) {
			Beasts.tick(this);
		}
	}

	// ---- Dying takes as long as its last move does ----

	@Override
	public void die(DamageSource source) {
		boolean first = isAlive() || !isDeadOrDying() || deathTime == 0 && !once2;
		once2 = true;
		super.die(source);
		if (first && !level().isClientSide()) {
			play(kind().death);
			Beasts.dying(this);
		}
	}

	private boolean once2;

	@Override
	protected void tickDeath() {
		deathTime++;
		setDeltaMovement(0, getDeltaMovement().y, 0);
		if (!level().isClientSide() && !isRemoved() && deathTime >= kind().deathTicks) {
			remove(Entity.RemovalReason.KILLED);
		}
	}

	@Override
	public boolean isPushable() {
		return isAlive() && kind().wide < 1.8F && super.isPushable();
	}

	/** Half of them have no lungs, but all of them make a noise when you hit them. */
	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return kind().hurt;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return kind().dies;
	}

	@Override
	protected void playStepSound(BlockPos at, BlockState on) {
		playSound(kind().steps, kind().wide > 1.8F ? 0.7F : 0.25F, kind().wide > 1.8F ? 0.6F : 1.1F);
	}

	@Override
	public float getVoicePitch() {
		return Math.max(0.5F, 1.5F - kind().high * 0.17F) + (getRandom().nextFloat() - 0.5F) * 0.15F;
	}

	/** Models reach well past the part you can hit. */
	public AABB drawn() {
		return getBoundingBox().inflate(4.5 + kind().wide * 1.4);
	}

	@Override
	public void checkDespawn() {
	}

	@Override
	public boolean requiresCustomPersistence() {
		return true;
	}
}
