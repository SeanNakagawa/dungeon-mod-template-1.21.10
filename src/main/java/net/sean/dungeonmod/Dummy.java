package net.sean.dungeonmod;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** A training dummy. Every weapon and spell works on it like on any enemy, but it never loses health, moves or goes away. Only an empty hand in creative breaks it. */
public class Dummy extends Mob {
	/** The looks, which are also the names of the files in assets/dungeon-mod/sculpts. */
	public static final String[] LOOKS = {"dummy_scarecrow", "dummy_squire", "dummy_oak"};

	private static final ResourceKey<EntityType<?>> KEY = ResourceKey.create(Registries.ENTITY_TYPE, DungeonMod.id("training_dummy"));
	public static final EntityType<Dummy> TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, KEY,
			EntityType.Builder.<Dummy>of(Dummy::new, MobCategory.MISC).sized(0.9F, 2.75F).eyeHeight(2.1F).clientTrackingRange(8).build(KEY));
	private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(Dummy.class, EntityDataSerializers.INT);

	private static final double STIFF = 0.42, CALM = 0.82, SWING = 0.17;

	private Vec3 home;
	// How far it leans on the client, forward and sideways, now and a tick ago. The head follows a little later.
	private double leanX, leanZ, wasX, wasZ, speedX, speedZ, headX, headZ, headWasX, headWasZ;

	public Dummy(EntityType<? extends Dummy> type, Level level) {
		super(type, level);
		setNoAi(true);
		setNoGravity(true);
		setPersistenceRequired();
	}

	static void register() {
		FabricDefaultAttributeRegistry.register(TYPE, createMobAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.MOVEMENT_SPEED, 0));
	}

	public static Dummy place(ServerLevel level, Vec3 at, float yaw, int look) {
		Dummy dummy = TYPE.create(level, EntitySpawnReason.TRIGGERED);
		dummy.snapTo(at.x, at.y, at.z, yaw, 0);
		dummy.yBodyRot = dummy.yHeadRot = yaw;
		dummy.entityData.set(LOOK, look);
		level.addFreshEntity(dummy);
		return dummy;
	}

	/** Three of them stand by the dungeon gate. They're only put there once, so breaking one is for good. */
	static void tickTown(ServerLevel level) {
		BlockPos done = new BlockPos(1, 11, 0);
		if (level.getBlockState(done).is(Blocks.BEDROCK)) {
			return;
		}
		RandomSource random = RandomSource.create(3);
		for (int x = 5; x <= 12; x++) {
			for (int z = -23; z <= -14; z++) {
				BlockPos ground = new BlockPos(x, Places.FLOOR - 1, z);
				if (Math.hypot(x, z) < 25 && level.getBlockState(ground).is(Blocks.GRASS_BLOCK) && Math.hypot(x - 8.5, z + 18.5) + random.nextFloat() < 5) {
					level.setBlock(ground, Places.pick(random, Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.DIRT_PATH, Blocks.GRAVEL).defaultBlockState(), 2);
					if (level.getBlockState(ground.above()).getCollisionShape(level, ground.above()).isEmpty()) {
						level.setBlock(ground.above(), Blocks.AIR.defaultBlockState(), 2);
					}
				}
			}
		}
		for (int i = 0; i < LOOKS.length; i++) {
			place(level, new Vec3(i == 1 ? 9.5 : 8.5, Places.FLOOR, -15.5 - i * 3), 90, i);
		}
		level.setBlock(done, Blocks.BEDROCK.defaultBlockState(), 2);
	}

	public String look() {
		return LOOKS[Mth.clamp(entityData.get(LOOK), 0, LOOKS.length - 1)];
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(LOOK, 0);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("look", entityData.get(LOOK));
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		entityData.set(LOOK, input.getIntOr("look", 0));
	}

	// ---- Hits ----

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (isRemoved()) {
			return false;
		}
		boolean ours = Combat.landing;
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !ours && source.getDirectEntity() instanceof ServerPlayer player && player.isCreative() && player.getMainHandItem().isEmpty()) {
			fallApart(level);
			return true;
		}
		if (!ours && source.getEntity() == null) {
			return false; // the weather, or whatever it stands in
		}
		if (!ours) { // the mod's own hits already show a number
			Net.number(level, this, Math.max(1, Math.round(amount * Formulas.SHOWN)), Combat.NORMAL, 0xFFFFFF, Combat.NO_ICON);
		}
		level.broadcastDamageEvent(this, source);
		return true;
	}

	private void fallApart(ServerLevel level) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), getX(), getY(0.6), getZ(), 40, 0.3, 0.7, 0.3, 0.1);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_PLANKS.defaultBlockState()), getX(), getY(0.4), getZ(), 25, 0.3, 0.7, 0.3, 0.1);
		level.playSound(null, getX(), getY(), getZ(), SoundEvents.ARMOR_STAND_BREAK, SoundSource.NEUTRAL, 1, 0.9F);
		discard();
	}

	@Override
	public void remove(RemovalReason reason) {
		new Throwable("POWER dummy removed " + reason + " at " + position()).printStackTrace(System.out);
		super.remove(reason);
	}

	@Override
	public void kill(ServerLevel level) {
		fallApart(level);
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ARMOR_STAND_HIT;
	}

	/** On the client, for every hit. */
	@Override
	public void handleDamageEvent(DamageSource source) {
		super.handleDamageEvent(source);
		Vec3 from = source.getSourcePosition();
		Vec3 away = from == null ? new Vec3(random.nextDouble() - 0.5, 0, random.nextDouble() - 0.5).scale(0.6) : new Vec3(getX() - from.x, 0, getZ() - from.z).normalize();
		double yaw = Math.toRadians(getYRot());
		// Its own front and side. Fast hits add up, but only so far.
		speedX = Mth.clamp(speedX + (away.x * -Math.sin(yaw) + away.z * Math.cos(yaw)) * SWING, -0.24, 0.24);
		speedZ = Mth.clamp(speedZ + (away.x * -Math.cos(yaw) - away.z * Math.sin(yaw)) * SWING, -0.24, 0.24);
	}

	// ---- Standing still ----

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			wasX = leanX;
			wasZ = leanZ;
			headWasX = headX;
			headWasZ = headZ;
			speedX = (speedX - leanX * STIFF) * CALM;
			speedZ = (speedZ - leanZ * STIFF) * CALM;
			leanX += speedX;
			leanZ += speedZ;
			headX += (leanX - headX) * 0.45;
			headZ += (leanZ - headZ) * 0.45;
			return;
		}
		if (home == null) {
			home = position();
		} else if (position().distanceToSqr(home) > 1e-6) {
			super.setPos(home.x, home.y, home.z);
			needsSync = true;
		}
		setHealth(getMaxHealth());
	}

	/** Forward, then to its right, in radians. */
	public float[] lean(float partial) {
		double x = Mth.lerp(partial, wasX, leanX), z = Mth.lerp(partial, wasZ, leanZ);
		return new float[] {(float) x, (float) z, (float) (Mth.lerp(partial, headWasX, headX) - x), (float) (Mth.lerp(partial, headWasZ, headZ) - z)};
	}

	@Override
	public void setPos(double x, double y, double z) {
		if (home == null) {
			super.setPos(x, y, z);
		}
	}

	@Override
	public void setDeltaMovement(Vec3 speed) {
	}

	@Override
	public void push(double x, double y, double z) {
	}

	@Override
	public void push(Entity other) {
	}

	@Override
	protected void pushEntities() {
	}

	@Override
	public void travel(Vec3 input) {
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean canBeLeashed() {
		return false;
	}

	@Override
	public void checkDespawn() {
	}

	@Override
	public boolean requiresCustomPersistence() {
		return true;
	}

	/** Puts one down, looking at whoever placed it. */
	static final class Kit extends Item {
		private final int look;

		Kit(Properties properties, int look) {
			super(properties);
			this.look = look;
		}

		private static boolean isFree(Level level, BlockPos at) {
			return level.getBlockState(at).getCollisionShape(level, at).isEmpty();
		}

		@Override
		public InteractionResult useOn(UseOnContext context) {
			BlockPos at = context.getClickedPos().relative(context.getClickedFace());
			if (!isFree(context.getLevel(), at) || !isFree(context.getLevel(), at.above())) {
				return InteractionResult.FAIL;
			}
			if (context.getLevel() instanceof ServerLevel level) {
				place(level, Vec3.atBottomCenterOf(at), Math.round((context.getRotation() + 180) / 45) * 45, look);
				level.playSound(null, at, SoundEvents.ARMOR_STAND_PLACE, SoundSource.BLOCKS, 0.8F, 0.9F);
				ItemStack stack = context.getItemInHand();
				if (context.getPlayer() == null || !context.getPlayer().isCreative()) {
					stack.shrink(1);
				}
			}
			return InteractionResult.SUCCESS;
		}
	}
}
