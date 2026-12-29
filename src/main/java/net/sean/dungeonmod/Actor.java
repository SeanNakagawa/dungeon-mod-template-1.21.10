package net.sean.dungeonmod;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * One of our models that's only there to be looked at: someone in a cutscene, a throne, an arm that has come off. Nothing can hit
 * it, target it or bump into it. It has the same looks and moves as a Beast. Moves that begin with story_ were made in the throne
 * room's own space, so whoever plays one stands in its middle and the move takes them everywhere else.
 */
public class Actor extends Entity {
	private static final ResourceKey<EntityType<?>> KEY = ResourceKey.create(Registries.ENTITY_TYPE, DungeonMod.id("actor"));
	public static final EntityType<Actor> TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, KEY,
			EntityType.Builder.<Actor>of(Actor::new, MobCategory.MISC).sized(0.1F, 0.1F).clientTrackingRange(12).updateInterval(1).noSave().build(KEY));

	private static final EntityDataAccessor<String> LOOK = SynchedEntityData.defineId(Actor.class, EntityDataSerializers.STRING);
	/** The move, where in it to start in seconds, and how fast it goes. */
	private static final EntityDataAccessor<String> MOVE = SynchedEntityData.defineId(Actor.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<Integer> COUNT = SynchedEntityData.defineId(Actor.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(Actor.class, EntityDataSerializers.FLOAT);

	private int began;
	private final InterpolationHandler gliding = new InterpolationHandler(this, 2);

	public Actor(EntityType<? extends Actor> type, Level level) {
		super(type, level);
		noPhysics = true;
		setNoGravity(true);
	}

	static void register() {
		// Loads the class, which registers the type.
	}

	public static Actor place(ServerLevel level, String look, Vec3 at, float yaw, String move) {
		Actor actor = new Actor(TYPE, level);
		actor.snapTo(at.x, at.y, at.z, yaw, 0);
		actor.entityData.set(LOOK, look);
		actor.play(move);
		level.addFreshEntity(actor);
		return actor;
	}

	public Actor size(float size) {
		entityData.set(SIZE, size);
		return this;
	}

	public Actor play(String move) {
		return play(move, 0, 1);
	}

	public Actor play(String move, double from, double speed) {
		entityData.set(MOVE, move + " " + from + " " + speed);
		entityData.set(COUNT, entityData.get(COUNT) + 1);
		return this;
	}

	public String look() {
		return entityData.get(LOOK);
	}

	public String move() {
		return entityData.get(MOVE).split(" ")[0];
	}

	public float size() {
		return entityData.get(SIZE);
	}

	public float seconds(float partial) {
		String[] parts = entityData.get(MOVE).split(" ");
		return parts.length < 3 ? 0 : Float.parseFloat(parts[1]) + Math.max(0, tickCount - began + partial) / 20F * Float.parseFloat(parts[2]);
	}

	@Override
	public InterpolationHandler getInterpolation() {
		return gliding;
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			gliding.interpolate();
		}
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(LOOK, "crown");
		builder.define(MOVE, "idle 0 1");
		builder.define(COUNT, 0);
		builder.define(SIZE, 1F);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
		super.onSyncedDataUpdated(data);
		if (COUNT.equals(data)) {
			began = tickCount;
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance) {
		return distance < 220 * 220;
	}
}
