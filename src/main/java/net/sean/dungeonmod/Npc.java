package net.sean.dungeonmod;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Everyone you can talk to. The ones with a spot live in town, and the others turn up inside dungeons. */
public enum Npc {
	SMITH("dungeon_smith", "Blacksmith", VillagerProfession.WEAPONSMITH, Smith.SPOT, 90),
	MERCHANT("dungeon_merchant", "Upgrade Merchant", VillagerProfession.CARTOGRAPHER, new Vec3(-8.5, Places.FLOOR, 9.5), -90),
	KEEPER("dungeon_keeper", "Keeper of Paths", VillagerProfession.LIBRARIAN, new Vec3(-8.5, Places.FLOOR, -9.5), -90),
	TRAINER("dungeon_trainer", "Class Trainer", VillagerProfession.FLETCHER, new Vec3(8.5, Places.FLOOR, -9.5), 90),
	PEDDLER("dungeon_peddler", "Wandering Peddler", VillagerProfession.LEATHERWORKER, null, 0),
	HERMIT("dungeon_hermit", "Hermit", VillagerProfession.CLERIC, null, 0);

	final String tag, label;
	private final ResourceKey<VillagerProfession> job;
	public final Vec3 spot;
	private final float yaw;

	Npc(String tag, String label, ResourceKey<VillagerProfession> job, Vec3 spot, float yaw) {
		this.tag = tag;
		this.label = label;
		this.job = job;
		this.spot = spot;
		this.yaw = yaw;
	}

	/** Who this is, or null. */
	public static Npc of(Entity entity) {
		if (entity instanceof Villager) {
			for (Npc npc : values()) {
				if (entity.entityTags().contains(npc.tag)) {
					return npc;
				}
			}
		}
		return null;
	}

	/** Makes sure there's exactly one of everybody in town. */
	static void tick(ServerLevel level) {
		for (Npc npc : values()) {
			if (npc.spot == null) {
				continue;
			}
			List<Villager> all = level.getEntitiesOfClass(Villager.class, new AABB(npc.spot, npc.spot).inflate(24), villager -> of(villager) == npc);
			for (int i = 1; i < all.size(); i++) {
				all.get(i).discard();
			}
			if (all.isEmpty()) {
				npc.appear(level, npc.spot, npc.yaw);
			}
		}
	}

	Villager appear(ServerLevel level, Vec3 at, float yaw) {
		Villager villager = EntityTypes.VILLAGER.create(level, EntitySpawnReason.TRIGGERED);
		villager.snapTo(at.x, at.y, at.z, yaw, 0);
		villager.yBodyRot = villager.yHeadRot = yaw;
		villager.addTag(tag);
		villager.setNoAi(true);
		villager.setPersistenceRequired();
		villager.setPermanentlyInvulnerable(true);
		villager.setVillagerData(villager.getVillagerData().withProfession(level.registryAccess(), job).withLevel(5));
		villager.setCustomName(Component.literal(label));
		villager.setCustomNameVisible(true);
		level.addFreshEntity(villager);
		return villager;
	}

	/** Someone right clicked them. */
	static void talk(Hero hero, Entity entity) {
		switch (of(entity)) {
			case SMITH -> Net.tell(hero.player, "smith", "salvage");
			case MERCHANT, PEDDLER, HERMIT -> Merchant.open(hero, entity);
			case TRAINER -> Net.tell(hero.player, "class", "");
			case KEEPER -> Net.tell(hero.player, "character", "rewards");
			case null -> {
			}
		}
	}
}
