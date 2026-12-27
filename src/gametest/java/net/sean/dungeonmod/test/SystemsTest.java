package net.sean.dungeonmod.test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Archetype;
import net.sean.dungeonmod.Bolt;
import net.sean.dungeonmod.Combat;
import net.sean.dungeonmod.Crates;
import net.sean.dungeonmod.Downed;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.EquipSlot;
import net.sean.dungeonmod.Equipment;
import net.sean.dungeonmod.Foe;
import net.sean.dungeonmod.Formulas;
import net.sean.dungeonmod.Gear;
import net.sean.dungeonmod.Hero;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.Hit;
import net.sean.dungeonmod.Loot;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Modifier;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.OrbKind;
import net.sean.dungeonmod.Rarity;
import net.sean.dungeonmod.Reforge;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.Smith;
import net.sean.dungeonmod.Stat;
import net.sean.dungeonmod.Status;
import net.sean.dungeonmod.Thrown;
import net.sean.dungeonmod.Trait;
import net.sean.dungeonmod.WeaponType;
import net.sean.dungeonmod.client.SmithScreen;

/** Weapons, equipment, the blacksmith, enemy AI and playing with a second person. Keeps going after a problem and lists them all at the end. */
@SuppressWarnings("UnstableApiUsage")
public class SystemsTest extends PlaythroughTest {
	protected final List<String> problems = new ArrayList<>();
	protected static final Vec3 PIT = Rooms.ARENA;

	protected interface Step {
		void run();
	}

	protected void step(String name, Step step) {
		System.out.println("STEP " + name);
		try {
			step.run();
		} catch (AssertionError problem) {
			problems.add(name + ": " + problem.getMessage());
			System.out.println("PROBLEM " + name + ": " + problem.getMessage());
		}
		context.setScreen(() -> null);
		server(server -> {
			calm(server);
			player(server).setHealth(player(server).getMaxHealth());
		});
		context.waitTicks(3);
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			this.world = world;
			world.getServer().waitFor(server -> !server.getPlayerList().getPlayers().isEmpty() && Dungeon.isHere(player(server)), 400);
			context.waitTicks(80);
			camera(CameraType.THIRD_PERSON_BACK);
			step("smith", this::smith);
			step("equipment", this::equipment);
			step("loot", this::loot);
			server(server -> {
				for (int slice = 0; slice < Rooms.ARENA_SLICES; slice++) {
					Rooms.buildArena(player(server).level(), slice);
				}
				player(server).teleportTo(PIT.x, PIT.y, PIT.z);
			});
			context.waitTicks(60);
			weapons();
			step("pierce and multishot", this::pierce);
			step("homing", this::homing);
			step("longbow with the real button", this::draw);
			step("rend", this::rend);
			step("reel", this::reel);
			orbs();
			traits();
			archetypes();
			step("dodging", this::dodging);
			step("obstacles", this::obstacles);
			step("teamwork", this::teamwork);
			modifiers();
			step("many enemies", this::crowd);
			step("levels", this::levels);
			step("two players", this::twoPlayers);
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	// ---- Helpers ----

	/** Everything that isn't the player, gone. */
	protected static void calm(MinecraftServer server) {
		ServerLevel level = player(server).level();
		level.getEntitiesOfClass(Mob.class, player(server).getBoundingBox().inflate(80)).stream().filter(mob -> net.sean.dungeonmod.Npc.of(mob) == null && !(mob instanceof net.sean.dungeonmod.Dummy)).forEach(Mob::discard);
		Bolt.clearAll();
		Status.clearAll();
		Hero hero = hero(server);
		hero.startFresh();
		hero.recharge();
	}

	protected void at(double x, double z, float yaw) {
		server(server -> player(server).teleportTo(PIT.x + x, PIT.y, PIT.z + z));
		context.getInput().lookAt(yaw, 1);
		context.waitTicks(3);
	}

	/** Holds this in the first slot, as the class it's for. */
	protected void hold(Item item) {
		server(server -> {
			ServerPlayer player = player(server);
			player.getInventory().clearContent();
			ItemStack stack = new ItemStack(item);
			Gear.Weapon weapon = stack.get(Gear.WEAPON);
			if (weapon != null) {
				HeroClass best = weapon.type().classes().getFirst();
				if (hero(server).heroClass() != best) {
					hero(server).progress.track(best).kit = true;
					hero(server).become(best);
				}
			}
			player.getInventory().setItem(0, stack);
			player.getInventory().setSelectedSlot(0);
			player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket(0));
		});
		context.waitTicks(8);
		server(server -> hero(server).recharge());
	}

	protected Mob target(double ahead, double aside) {
		return ask(server -> {
			ServerPlayer player = player(server);
			Mob mob = EntityTypes.ZOMBIE.create(player.level(), EntitySpawnReason.TRIGGERED);
			mob.snapTo(player.getX() + aside, player.getY(), player.getZ() + ahead, 180, 0);
			mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(5000);
			mob.setHealth(5000);
			mob.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
			mob.removeAllGoals(goal -> true);
			player.level().addFreshEntity(mob);
			return mob;
		});
	}

	protected Foe foe(Archetype type, double x, double z, Modifier... modifiers) {
		return ask(server -> {
			Foe foe = Dungeon.spawnFoe(player(server).level(), type, PIT.add(x, 0, z), 1, -1, List.of(modifiers));
			foe.wake();
			return foe;
		});
	}

	private double far(Mob mob) {
		return ask(server -> (double) mob.distanceTo(player(server)));
	}

	protected void sturdy(boolean on) {
		server(server -> {
			hero(server).progress.upgrades.clear();
			if (on) {
				hero(server).progress.upgrades.put(Stat.MAX_HEALTH.id(), 900F);
				hero(server).progress.upgrades.put(Stat.DEFENSE.id(), 400F);
			}
			hero(server).save();
			player(server).setHealth(player(server).getMaxHealth());
		});
		context.waitTicks(6);
	}

	// ---- Town ----

	private void smith() {
		check(ask(server -> player(server).level().getEntitiesOfClass(net.minecraft.world.entity.npc.villager.Villager.class, player(server).getBoundingBox().inflate(40), villager -> net.sean.dungeonmod.Npc.of(villager) == net.sean.dungeonmod.Npc.SMITH).size()) == 1, "there should be one blacksmith");
		server(server -> {
			ServerPlayer player = player(server);
			player.teleportTo(Smith.SPOT.x - 2.2, Smith.SPOT.y, Smith.SPOT.z);
			player.getInventory().setItem(3, Loot.roll(ModItems.LONGSWORD, Rarity.LEGENDARY, 1, HeroClass.BERSERKER, player.getRandom()));
			player.getInventory().setItem(4, Loot.roll(ModItems.WAND, Rarity.EPIC, 1, HeroClass.MAGE, player.getRandom()));
			player.getInventory().setItem(5, Loot.roll(ModItems.LANTERN, Rarity.RARE, 1, HeroClass.BERSERKER, player.getRandom()));
		});
		context.getInput().lookAt(-90, 5);
		context.waitTicks(10);
		press(Slot.SECONDARY); // a real right click with a weapon out
		context.waitTicks(10);
		check(context.computeOnClient(client -> client.gui.screen() instanceof SmithScreen), "right clicking the blacksmith didn't open his screen");
		shot("70-smith-salvage");
		act("salvage", "4");
		act("salvage", "3");
		server(server -> {
			check(hero(server).progress.aether == 32 && hero(server).progress.essence == 75, "salvage paid " + hero(server).progress.essence + " and " + hero(server).progress.aether);
			check(player(server).getInventory().getItem(3).isEmpty() && player(server).getInventory().getItem(4).isEmpty(), "salvaged items should be gone");
		});
		act("reforge", "5:lucky");
		server(server -> {
			ItemStack lantern = player(server).getInventory().getItem(5);
			check(Gear.reforge(lantern) == Reforge.byId("lucky"), "reforging didn't stick");
			check(Gear.stats(lantern).get(Stat.LUCK) > lantern.get(Gear.STATS).get(Stat.LUCK), "a reforge should add stats");
			check(hero(server).progress.essence == 55, "reforging should cost 20, left with " + hero(server).progress.essence);
		});
		act("reforge", "5:mighty"); // melee only
		check(ask(server -> Gear.reforge(player(server).getInventory().getItem(5)).id()).equals("lucky"), "a lantern can't be Mighty");
		context.setScreen(() -> new SmithScreen("reforge"));
		context.waitTicks(4);
		double[] size = context.computeOnClient(client -> new double[] {scaleOf(client), client.gui.screen().width, client.gui.screen().height});
		int[] spot = context.computeOnClient(client -> ((SmithScreen) client.gui.screen()).spot(5));
		context.getInput().setCursorPos(spot[0] * size[0], spot[1] * size[0]);
		context.waitTicks(2);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(4);
		shot("71-smith-reforge");
	}

	protected void act(String what, String which) {
		context.runOnClient(client -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new Net.Act(what, which)));
		context.waitTicks(4);
	}

	private void equipment() {
		server(server -> {
			ServerPlayer player = player(server);
			player.getInventory().setItem(9, new ItemStack(ModItems.COPPER_RING));
			player.getInventory().setItem(10, new ItemStack(ModItems.BLOOD_RING));
			player.getInventory().setItem(11, new ItemStack(ModItems.NECKLACE));
			player.getInventory().setItem(12, Loot.roll(ModItems.BERSERKER_HELMET, Rarity.MYTHIC, 1, HeroClass.BERSERKER, player.getRandom()));
			player.getInventory().setItem(13, Loot.roll(ModItems.COPPER_RING, Rarity.EPIC, 1, HeroClass.BERSERKER, player.getRandom()));
			// Shift click, the way the game does it.
			for (int slot : new int[] {9, 10, 11}) {
				player.inventoryMenu.quickMoveStack(player, slot);
			}
			var worn = Equipment.of(player);
			check(worn.getItem(EquipSlot.RING_1.ordinal()).is(ModItems.COPPER_RING) && worn.getItem(EquipSlot.RING_2.ordinal()).is(ModItems.BLOOD_RING), "both rings should be on");
			check(worn.getItem(EquipSlot.NECKLACE.ordinal()).is(ModItems.NECKLACE), "the necklace should be on");
			var gauntlets = player.inventoryMenu.getSlot(Equipment.FIRST + EquipSlot.GAUNTLETS.ordinal());
			check(!gauntlets.mayPlace(new ItemStack(ModItems.NECKLACE)) && gauntlets.mayPlace(new ItemStack(ModItems.GAUNTLETS)), "a necklace doesn't go on your hands");
			check(Gear.has(player, Trait.BLOOD_PACT) && Gear.has(player, Trait.THORNS), "effects should be on");
		});
		context.waitTicks(10);
		server(server -> {
			ServerPlayer player = player(server);
			check(hero(server).sources().get("Gear").get(Stat.MAX_HEALTH) >= 25, "the necklace's health doesn't count");
			Equipment.save(player);
			Equipment.of(player).clearContent();
			Equipment.load(player);
			check(Equipment.of(player).getItem(EquipSlot.NECKLACE.ordinal()).is(ModItems.NECKLACE), "equipment isn't saved");
		});
		context.waitTicks(4);
		check(context.computeOnClient(client -> Equipment.of(client.player).getItem(EquipSlot.RING_1.ordinal()).is(ModItems.COPPER_RING)), "the player's own game doesn't know about the ring");
		context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
		context.waitTicks(4);
		double[] at = context.computeOnClient(client -> new double[] {scaleOf(client), client.gui.screen().width, client.gui.screen().height});
		double left = (at[1] - 176) / 2, top = (at[2] - 166) / 2;
		context.getInput().setCursorPos((left + 8 + 3 * 18 + 8) * at[0], (top + 84 + 8) * at[0]);
		context.waitTicks(4);
		shot("72-compare-helmet");
		context.getInput().setCursorPos((left + 8 + 4 * 18 + 8) * at[0], (top + 84 + 8) * at[0]);
		context.waitTicks(4);
		shot("73-compare-ring");
		context.getInput().setCursorPos((left + Equipment.PANEL_X + 5 + 8) * at[0], (top + 12 + 36 + 8) * at[0]);
		context.waitTicks(4);
		shot("74-worn-ring");
		// A real click takes the ring off, and doesn't throw it on the floor.
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(4);
		check(ask(server -> player(server).inventoryMenu.getCarried().is(ModItems.COPPER_RING)), "clicking the ring should pick it up");
		context.waitTicks(12); // or it counts as a double click
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(4);
		check(ask(server -> Equipment.of(player(server)).getItem(EquipSlot.RING_1.ordinal()).is(ModItems.COPPER_RING)), "clicking again should put it back");
		server(server -> Equipment.of(player(server)).clearContent());
	}

	private void loot() {
		server(server -> {
			var random = player(server).getRandom();
			float best = 0;
			for (Rarity rarity : Rarity.values()) {
				float low = 9999, high = 0;
				Set<Float> seen = new HashSet<>();
				for (int i = 0; i < 300; i++) {
					ItemStack stack = Loot.roll(ModItems.HAMMER, rarity, 1, HeroClass.BERSERKER, random);
					float attack = stack.get(Gear.WEAPON).damage();
					low = Math.min(low, attack);
					high = Math.max(high, attack);
					seen.add(attack);
					check(Gear.bottom(stack).getString().startsWith(rarity.label + " Hammer"), "bottom line says " + Gear.bottom(stack).getString());
				}
				check(low > best, rarity + " can be worse than the one before: " + low + " after " + best);
				check(seen.size() > 4, "stats should vary");
				best = high;
			}
			for (HeroClass hero : HeroClass.values()) {
				for (int i = 0; i < 500; i++) {
					ItemStack stack = Loot.roll(random, 1 + i % 10, 1, hero, Rarity.RARE);
					check(Gear.isGear(stack) && Gear.rarity(stack).ordinal() >= Rarity.RARE.ordinal() && !Gear.typeName(stack).isEmpty(), "odd loot: " + stack);
				}
			}
		});
	}

	// ---- Weapons ----

	private void weapons() {
		for (Item item : ModItems.WEAPONS) {
			WeaponType type = new ItemStack(item).get(Gear.WEAPON).type();
			if (type == WeaponType.ORB) {
				continue;
			}
			step(new ItemStack(item).getHoverName().getString(), () -> {
				hold(item);
				at(0, -10, 0);
				double ahead = type == WeaponType.CHAIN ? 7 : type == WeaponType.SPEAR ? 4.8 : type == WeaponType.BELLOWS ? 4 : type.kind == Formulas.Kind.MELEE ? 2.2 : 9;
				Mob mob = target(ahead, 0);
				camera(CameraType.THIRD_PERSON_FRONT);
				context.waitTicks(3);
				float full = mob.getHealth();
				server(server -> hero(server).press(Slot.PRIMARY));
				if (type.charges()) {
					context.waitTicks(type.swing + 4);
					check(ask(server -> hero(server).drawn()) == 100, "it should be fully drawn");
					shot("80-" + type.id() + "-drawn");
					server(server -> hero(server).release());
				}
				context.waitTicks(type == WeaponType.TOME ? 18 : type.kind == Formulas.Kind.MELEE ? Math.min(8, 2 + type.swing / 2) : type.isGun() ? 1 : 3);
				shot("80-" + type.id() + (Gear.has(new ItemStack(item), Trait.HOMING) ? "-homing" : ""));
				camera(CameraType.THIRD_PERSON_BACK);
				context.waitTicks(type == WeaponType.TOME ? 24 : 16);
				for (int i = 0; i < 2 && type == WeaponType.REPEATER && ask(server -> mob.getHealth()) >= full; i++) {
					server(server -> hero(server).press(Slot.PRIMARY)); // its bolts wobble, so one can miss
					context.waitTicks(16);
				}
				check(ask(server -> mob.getHealth()) < full, "did no damage from " + ahead + " blocks");
				if (type.isThrown()) {
					if (type == WeaponType.CHAKRAM) {
						context.waitTicks(60);
						check(ask(server -> net.sean.dungeonmod.Disc.count()) == 0, "it never came back");
					} else {
						check(ask(server -> Thrown.stuck(hero(server))) == 1, "it should still be in there");
						server(server -> hero(server).press(Slot.SECONDARY));
						context.waitTicks(25);
						check(ask(server -> Thrown.count()) == 0, "it never came back");
					}
				}
				// And how fast it really goes when you hold the button.
				if (!type.charges()) {
					float before = mob.getHealth();
					for (int i = 0; i < 60; i++) {
						server(server -> {
							mob.snapTo(player(server).getX(), player(server).getY(), player(server).getZ() + ahead, 180, 0);
							hero(server).press(Slot.PRIMARY);
						});
						context.waitTick();
					}
					context.waitTicks(20);
					float dealt = (before - ask(server -> mob.getHealth())) * Formulas.SHOWN;
					System.out.printf("POWER %s: %.0f a second%n", type.id(), dealt / 3);
					check(dealt > 60, "holding the button did almost nothing: " + dealt);
				}
			});
		}
		step("a pair of daggers", () -> {
			hold(ModItems.DAGGER);
			at(0, -10, 0);
			server(server -> player(server).setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.DAGGER)));
			Mob mob = target(1.8, 0);
			float full = mob.getHealth();
			for (int i = 0; i < 40; i++) {
				server(server -> hero(server).press(Slot.PRIMARY));
				context.waitTick();
				if (i == 20) {
					shot("81-daggers");
				}
			}
			check(ask(server -> mob.getHealth()) < full, "no damage");
		});
	}

	private void pierce() {
		hold(ModItems.LONGBOW);
		at(0, -12, 0);
		Mob near = target(6, 0), behind = target(10, 0);
		server(server -> hero(server).press(Slot.PRIMARY));
		context.waitTicks(24);
		server(server -> hero(server).release());
		context.waitTicks(14);
		check(near.getHealth() < 5000 && behind.getHealth() < 5000, "a longbow arrow should go through one enemy");
		hold(ModItems.TRAINING_BOW);
		at(0, -12, 0);
		int[] want = {1, 2, 3, 4};
		for (int i = 0; i < 4; i++) {
			int extra = i;
			server(server -> {
				Bolt.clearAll();
				hero(server).progress.upgrades.put(Stat.MULTISHOT.id(), extra * 100F);
				hero(server).save();
				hero(server).recharge();
			});
			context.waitTicks(12);
			int shots = ask(server -> {
				Bolt.clearAll();
				hero(server).press(Slot.PRIMARY);
				return Bolt.flying().size();
			});
			// 299 is as high as it goes, so the last one is almost always 4.
			check(shots == want[i] || i == 3 && shots == 3, extra * 100 + "% Multishot shot " + shots);
			if (i == 3) {
				context.waitTicks(3);
				shot("82-multishot");
			}
		}
		check(Formulas.extra(210, 0.05F) == 3 && Formulas.extra(210, 0.5F) == 2 && Formulas.extra(40, 0.39F) == 1 && Formulas.extra(40, 0.41F) == 0, "the math is off");
		sturdy(false);
	}

	private void homing() {
		hold(ModItems.SEEKER_BOW);
		at(0, -12, 20);
		Mob mob = target(12, 3);
		context.getInput().lookAt(20, 0); // the target is the other way
		context.waitTicks(3);
		server(server -> hero(server).press(Slot.PRIMARY));
		context.waitTicks(4);
		shot("83-homing");
		context.waitTicks(26);
		check(mob.getHealth() < 5000, "the seeker arrow missed");
	}

	private void draw() {
		hold(ModItems.LONGBOW);
		at(0, -12, 0);
		Mob mob = target(8, 0);
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(28);
		check(ask(server -> hero(server).drawn()) == 100, "holding left click should draw it, got " + ask(server -> hero(server).drawn()));
		check(mob.getHealth() == 5000, "it fired before letting go");
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(14);
		check(mob.getHealth() < 5000, "letting go should fire");
	}

	private void rend() {
		hold(ModItems.KNIFE);
		at(0, -10, 0);
		Mob mob = target(8, 0);
		double before = far(mob);
		server(server -> {
			hero(server).progress.track().nodes.put("rending", 1);
			hero(server).equip("rend");
			hero(server).recharge();
			hero(server).press(Slot.ABILITY_2);
		});
		for (int i = 0; i < 90; i++) {
			server(server -> hero(server).press(Slot.PRIMARY));
			context.waitTick();
		}
		int stuck = ask(server -> Thrown.stuck(hero(server)));
		check(stuck > 25, "only " + stuck + " stuck in");
		float low = mob.getHealth();
		shot("84-rend-stuck");
		context.waitTicks(14);
		shot("85-rend-pull");
		context.waitTicks(30);
		check(low - mob.getHealth() > 40, "pulling them out should hurt: " + (low - mob.getHealth()));
		check(ask(server -> Thrown.count()) == 0, "some never came back");
		double after = far(mob);
		check(after < before && after > 1.5, "the pull went from " + before + " to " + after);
	}

	private void reel() {
		hold(ModItems.RIFLE);
		at(0, -16, 0);
		Mob one = target(12, 0), two = target(20, 0.4);
		server(server -> {
			hero(server).progress.track().nodes.put("reel", 1);
			hero(server).equip("deadmans_reel");
			hero(server).recharge();
			hero(server).press(Slot.ABILITY_1);
		});
		double start = ask(server -> player(server).getZ());
		float health = ask(server -> player(server).getHealth());
		context.waitTicks(8);
		float low = ask(server -> one.getHealth()); // the harpoon has hit, and the handcannon hasn't
		shot("86-reel-out");
		check(ask(server -> Status.isHelpless(one)), "hooked enemies shouldn't move");
		double closest = 99;
		for (int i = 0; i < 40; i++) {
			context.waitTick();
			closest = Math.min(closest, far(two));
			if (i == 9) {
				shot("87-reel-in");
			}
			if (i == 16) {
				shot("88-reel-blast");
			}
		}
		check(closest < 5, "the far one only got to " + closest);
		check(low - one.getHealth() > 10, "the handcannon should hit hard: " + (low - one.getHealth()));
		check(ask(server -> !Status.isHelpless(one) && !Status.isHelpless(two)), "they should be able to move again");
		check(ask(server -> player(server).getZ()) < start - 1, "the kick should throw you back");
		check(ask(server -> player(server).getHealth()) >= health, "the kick shouldn't hurt");
	}

	private void orb(Item orb) {
		hold(ModItems.WAND);
		server(server -> player(server).setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(orb)));
		at(0, -10, 0);
		context.waitTicks(25);
	}

	private void orbs() {
		step("mending orb", () -> {
			orb(ModItems.MENDING_ORB);
			check(ask(server -> Gear.orb(player(server))) == OrbKind.MENDING, "it should be floating");
			shot("90-orbs-idle");
			server(server -> player(server).setHealth(4));
			context.waitTicks(30);
			check(ask(server -> player(server).getHealth()) > 6, "no healing");
			server(server -> {
				hero(server).recharge();
				hero(server).press(Slot.EXTRA);
			});
			context.waitTicks(20);
			check(ask(server -> hero(server).shieldShown()) > 0, "Mending Burst should shield");
		});
		step("warding orb", () -> {
			orb(ModItems.WARDING_ORB);
			Mob mob = target(10, 0);
			sturdy(false);
			float before = ask(server -> player(server).getHealth());
			server(server -> Bolt.from(mob).speed(0.8).color(0xFF5A48).onHit((hit, far) -> Combat.strike(mob, (ServerPlayer) hit, 100))
					.fire(player(server).getBoundingBox().getCenter().subtract(mob.getEyePosition())));
			context.waitTicks(30);
			check(ask(server -> player(server).getHealth()) >= before, "the shot got through");
			check(mob.getHealth() < 5000, "it should have gone back");
			context.waitTicks(20);
			server(server -> {
				hero(server).recharge();
				hero(server).press(Slot.EXTRA);
			});
			context.waitTicks(10);
			shot("91-ward-dome");
		});
		step("stinging orb", () -> {
			orb(ModItems.STINGING_ORB);
			Mob mob = target(6, 1);
			context.waitTicks(10);
			shot("92-stinging");
			context.waitTicks(20);
			check(mob.getHealth() < 5000, "it never stung");
		});
		step("orb of rings", () -> {
			orb(ModItems.RING_ORB);
			Mob mob = target(9, 0);
			server(server -> hero(server).recharge());
			context.getInput().pressKey(net.sean.dungeonmod.client.DungeonModClient.KEYS.get(Slot.EXTRA)); // really Left Control
			context.waitTicks(12);
			shot("93-rings-charge");
			context.waitTicks(10);
			shot("94-rings-out");
			context.waitTicks(30);
			check(mob.getHealth() < 4960, "Ring Storm barely did anything: " + mob.getHealth());
		});
		step("orb rules", () -> {
			hold(ModItems.LONGSWORD);
			server(server -> {
				player(server).setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.STINGING_ORB));
				check(Gear.orb(player(server)) == OrbKind.STINGING, "orbs go with a two-handed weapon too");
				check(Gear.worn(player(server), HeroClass.MAGE).get(Stat.ARCANA) > 0, "and so do their stats");
			});
			hold(ModItems.SHORTSWORD);
			server(server -> {
				player(server).setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.STINGING_ORB));
				check(Gear.orb(player(server)) == OrbKind.STINGING, "one-handed is fine for anyone");
				check(Gear.worn(player(server), HeroClass.BERSERKER).get(Stat.ARCANA) < Gear.worn(player(server), HeroClass.MAGE).get(Stat.ARCANA), "but weaker");
				player(server).setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
			});
		});
	}

	private void traits() {
		step("blood pact", () -> {
			hold(ModItems.WAND);
			server(server -> Equipment.of(player(server)).setItem(EquipSlot.RING_1.ordinal(), new ItemStack(ModItems.BLOOD_RING)));
			context.waitTicks(6);
			server(server -> {
				Hero hero = hero(server);
				hero.recharge();
				hero.gainMana(-hero.mana());
				float before = hero.player.getHealth();
				int cost = hero.equipped(Slot.ABILITY_1).mana();
				hero.press(Slot.ABILITY_1);
				float lost = (before - hero.player.getHealth()) * Formulas.SHOWN;
				check(hero.cooldownLeft(hero.equipped(Slot.ABILITY_1)) > 0, "it should cast without mana");
				check(Math.abs(lost - cost * 0.1F) < 0.2, "cost " + lost + " health instead of " + cost * 0.1F);
				Equipment.of(player(server)).clearContent();
			});
		});
		step("thorns", () -> {
			hold(ModItems.BERSERKER_AXE);
			at(0, -10, 0);
			server(server -> Equipment.of(player(server)).setItem(EquipSlot.NECKLACE.ordinal(), new ItemStack(ModItems.NECKLACE)));
			Mob mob = target(2, 0);
			server(server -> Combat.strike(mob, player(server), 60));
			context.waitTicks(6);
			check(mob.getHealth() < 5000, "hitting you should hurt it");
			server(server -> Equipment.of(player(server)).clearContent());
		});
	}

	// ---- Enemies ----

	private void archetypes() {
		sturdy(true);
		step("bruiser", () -> {
			hold(ModItems.BERSERKER_AXE);
			at(0, -10, 0);
			Foe foe = foe(Archetype.BRUISER, 0, 2);
			float before = ask(server -> player(server).getHealth());
			boolean hit = false;
			for (int i = 0; i < 40; i++) { // you heal fast, so it has to be watched
				context.waitTicks(4);
				hit |= ask(server -> player(server).getHealth()) < before;
				if (i == 20) {
					shot("100-bruiser");
				}
			}
			check(far(foe.mob) < 8, "it should come close, it's " + far(foe.mob) + " away");
			check(hit, "it never hit");
		});
		step("ranger", () -> {
			at(0, 0, 0);
			Foe foe = foe(Archetype.RANGER, 0, 4);
			float before = ask(server -> player(server).getHealth());
			double most = 0;
			boolean hit = false;
			for (int i = 0; i < 26; i++) {
				context.waitTicks(5);
				most = Math.max(most, far(foe.mob));
				hit |= ask(server -> player(server).getHealth()) < before;
				if (i == 14) {
					shot("101-ranger");
				}
			}
			check(most > 7, "it should back off, it got to " + most);
			check(hit, "it never hit someone standing still");
		});
		step("assassin", () -> {
			at(0, 0, 0);
			Foe foe = foe(Archetype.ASSASSIN, 0, 9); // right in front
			double behind = 1;
			boolean hit = false;
			float before = ask(server -> player(server).getHealth());
			for (int i = 0; i < 45; i++) {
				context.waitTicks(3);
				hit |= ask(server -> player(server).getHealth()) < before;
				behind = Math.min(behind, ask(server -> {
					Vec3 to = foe.mob.position().subtract(player(server).position());
					return new Vec3(to.x, 0, to.z).normalize().dot(hero(server).ahead());
				}));
			}
			shot("102-assassin");
			check(behind < 0.1, "it never got around to the side or back: " + behind);
			check(hit, "it never hit");
		});
		step("healer", () -> {
			at(0, -12, 0);
			Foe tank = foe(Archetype.BRUISER, 0, -5), healer = foe(Archetype.SUPPORT, 1, -3);
			context.waitTicks(20);
			server(server -> tank.mob.setHealth(tank.mob.getMaxHealth() * 0.4F));
			boolean healed = false;
			double gap = 0;
			for (int i = 0; i < 40; i++) {
				context.waitTicks(4);
				gap += (far(healer.mob) - far(tank.mob)) / 40;
				healed |= ask(server -> tank.mob.getHealth()) > tank.mob.getMaxHealth() * 0.5F;
				if (i == 8) {
					shot("103-healer");
				}
			}
			check(healed, "it never healed its friend");
			check(gap > 2, "the healer should stay behind, on average it was " + gap + " further away");
		});
		step("caster", () -> {
			at(0, 0, 0);
			Foe foe = foe(Archetype.CASTER, 0, 5);
			float before = ask(server -> player(server).getHealth());
			boolean shown = false, hit = false;
			double away = 0;
			for (int i = 0; i < 40; i++) {
				context.waitTicks(4);
				away += far(foe.mob) / 40;
				hit |= ask(server -> player(server).getHealth()) < before;
				if (!shown && ask(server -> foe.isAttacking())) {
					shown = true;
					context.waitTicks(10);
					shot("104-caster");
				}
			}
			check(away > 4.5, "it should keep some distance: " + away);
			check(hit, "it never hit someone standing still");
		});
		step("swarm", () -> {
			at(0, 0, 0);
			List<Foe> foes = new ArrayList<>();
			for (int i = 0; i < 6; i++) {
				foes.add(foe(Archetype.SWARM, i - 2.5, 9));
			}
			boolean[] sides = new boolean[4];
			int most = 0;
			for (int i = 0; i < 40; i++) {
				context.waitTicks(3);
				for (Foe foe : foes) {
					if (far(foe.mob) < 4) {
						int side = ask(server -> (int) ((Math.toDegrees(Math.atan2(foe.mob.getZ() - player(server).getZ(), foe.mob.getX() - player(server).getX())) + 360) % 360 / 90));
						sides[side] = true;
					}
				}
				most = Math.max(most, ask(server -> (int) foes.stream().filter(Foe::isAttacking).count()));
			}
			shot("105-swarm");
			int covered = 0;
			for (boolean side : sides) {
				covered += side ? 1 : 0;
			}
			check(covered >= 3, "they only came from " + covered + " sides");
			check(most <= 2, most + " attacked at once, and one player should only get 2");
		});
	}

	private void dodging() {
		hold(ModItems.RIFLE);
		at(0, -14, 0);
		Foe foe = foe(Archetype.RANGER, 0, 0, Modifier.AGILE);
		server(server -> {
			foe.mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(5000);
			foe.mob.setHealth(5000);
		});
		int shots = 0;
		for (int i = 0; i < 60; i++) {
			server(server -> Bolt.from(player(server)).speed(1.6).range(40).onHit((mob, far) -> Combat.hit(hero(server), (Mob) mob, Hit.projectile(0.2, far)))
					.fire(foe.mob.getBoundingBox().getCenter().subtract(player(server).getEyePosition())));
			shots++;
			context.waitTicks(7);
		}
		System.out.println("DODGED " + foe.dodged + " of " + shots);
		check(foe.dodged > 1, "it never dodged");
		check(foe.dodged < shots * 0.6, "it dodged " + foe.dodged + " of " + shots + ", which is too good");
	}

	private void obstacles() {
		at(0, -8, 0);
		server(server -> {
			for (int x = -7; x <= 7; x++) {
				for (int y = 0; y < 4; y++) {
					player(server).level().setBlock(BlockPos.containing(PIT.x + x, PIT.y + y, PIT.z), Blocks.STONE.defaultBlockState(), 3);
				}
			}
		});
		Foe foe = foe(Archetype.BRUISER, 0, 5);
		context.waitTicks(220);
		double end = far(foe.mob);
		server(server -> {
			for (int x = -7; x <= 7; x++) {
				for (int y = 0; y < 4; y++) {
					player(server).level().setBlock(BlockPos.containing(PIT.x + x, PIT.y + y, PIT.z), Blocks.AIR.defaultBlockState(), 3);
				}
			}
		});
		check(end < 5, "it didn't find its way around a wall: " + end);
	}

	private void teamwork() {
		at(0, -6, 0);
		foe(Archetype.BRUISER, 0, 4);
		foe(Archetype.ASSASSIN, 2, 5);
		foe(Archetype.RANGER, -3, 7);
		foe(Archetype.CASTER, 3, 7);
		foe(Archetype.SUPPORT, 0, 9);
		foe(Archetype.SWARM, -1, 5);
		float before = ask(server -> player(server).getHealth());
		boolean hit = false;
		for (int i = 0; i < 45; i++) {
			context.waitTicks(4);
			hit |= ask(server -> player(server).getHealth()) < before;
			if (i % 22 == 21) {
				shot("10" + (6 + i / 22) + "-teamwork");
			}
		}
		check(hit, "nobody did anything");
	}

	private void modifiers() {
		step("armored and guardian", () -> {
			at(0, -10, 0);
			Foe plain = foe(Archetype.BRUISER, 0, 8), armored = foe(Archetype.BRUISER, 2, 8, Modifier.ARMORED);
			server(server -> check(Foe.soften(armored.mob, 100) < Foe.soften(plain.mob, 100) - 10, "armor doesn't help"));
			float before = ask(server -> Foe.soften(plain.mob, 100));
			foe(Archetype.SUPPORT, 1, 9, Modifier.GUARDIAN);
			context.waitTicks(24);
			check(ask(server -> Foe.soften(plain.mob, 100)) < before * 0.8F, "a guardian should protect its friends");
			foe(Archetype.SUPPORT, -1, 9, Modifier.GUARDIAN); // a second one adds nothing
			context.waitTicks(24);
			check(ask(server -> Foe.soften(plain.mob, 100)) > before * 0.7F, "guardians stack");
		});
		step("empowering", () -> {
			at(0, -10, 0);
			Foe plain = foe(Archetype.BRUISER, 0, 8);
			foe(Archetype.BRUISER, 1, 9, Modifier.EMPOWERED);
			context.waitTicks(24);
			check(ask(server -> Foe.dealing(plain.mob)) > 1.2F, "its friends should hit harder");
		});
		step("vampiric and cursed", () -> {
			sturdy(true);
			at(0, 0, 0);
			Foe vampire = foe(Archetype.SWARM, 0, 3, Modifier.VAMPIRIC, Modifier.CURSED);
			server(server -> vampire.mob.setHealth(vampire.mob.getMaxHealth() * 0.3F));
			boolean cursed = false;
			for (int i = 0; i < 40; i++) {
				context.waitTicks(3);
				cursed |= ask(server -> Status.any(player(server)));
			}
			check(ask(server -> vampire.mob.getHealth()) > vampire.mob.getMaxHealth() * 0.32F, "it should heal from its hits");
			check(cursed, "its hits should leave something behind");
		});
		step("explosive", () -> {
			at(0, 0, 0);
			Foe bomb = foe(Archetype.BRUISER, 0, 1.5, Modifier.EXPLOSIVE);
			float before = ask(server -> player(server).getHealth());
			server(server -> bomb.mob.hurtServer(player(server).level(), bomb.mob.damageSources().genericKill(), 100000));
			context.waitTicks(12);
			shot("108-explosive");
			context.waitTicks(20);
			check(ask(server -> player(server).getHealth()) < before, "it didn't go off");
		});
		step("frenzied and regenerating", () -> {
			at(0, -10, 0);
			Foe mad = foe(Archetype.BRUISER, 0, 8, Modifier.FRENZIED), slow = foe(Archetype.BRUISER, 4, 8, Modifier.REGENERATING);
			double calm = ask(server -> mad.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
			server(server -> {
				mad.mob.setHealth(mad.mob.getMaxHealth() * 0.2F);
				slow.mob.setHealth(slow.mob.getMaxHealth() * 0.5F);
			});
			context.waitTicks(80);
			check(ask(server -> mad.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)) > calm * 1.25, "it should speed up");
			check(ask(server -> slow.mob.getHealth()) > slow.mob.getMaxHealth() * 0.51F, "it should heal");
		});
		step("reflective", () -> {
			hold(ModItems.RIFLE);
			at(0, -10, 0);
			Foe mirror = foe(Archetype.BRUISER, 0, 0, Modifier.REFLECTIVE);
			server(server -> {
				mirror.mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(5000);
				mirror.mob.setHealth(5000);
				mirror.mob.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
			});
			boolean back = false;
			for (int i = 0; i < 60 && !back; i++) {
				server(server -> Bolt.from(player(server)).speed(1).range(40).onHit((mob, far) -> Combat.hit(hero(server), (Mob) mob, Hit.projectile(0.2, far)))
						.fire(mirror.mob.getBoundingBox().getCenter().subtract(player(server).getEyePosition())));
				for (int t = 0; t < 14; t++) {
					context.waitTick();
					back |= ask(server -> Bolt.flying().stream().anyMatch(bolt -> bolt.owner() == mirror.mob));
				}
			}
			check(back, "it never sent one back");
		});
		step("picking modifiers", () -> server(server -> {
			for (int i = 0; i < 5000; i++) {
				List<Modifier> picked = Modifier.pick(3, player(server).getRandom());
				for (Modifier one : picked) {
					List<Modifier> others = new ArrayList<>(picked);
					others.remove(one);
					check(one.goesWith(others), "these don't go together: " + picked);
				}
			}
		}));
	}

	private void crowd() {
		sturdy(true);
		at(0, 0, 0);
		List<Archetype> types = Archetype.all();
		for (int i = 0; i < 60; i++) {
			double turn = i * 0.6, wide = 6 + i % 12;
			foe(types.get(i % types.size()), Math.cos(turn) * wide, Math.sin(turn) * wide);
		}
		long total = 0, worst = 0;
		for (int i = 0; i < 100; i++) {
			context.waitTick();
			long took = ask(server -> Foe.took);
			total += took;
			worst = Math.max(worst, took);
			if (i == 60) {
				shot("109-crowd");
			}
		}
		System.out.printf("CROWD 60 enemies: %.2f ms a tick on average, %.2f at worst%n", total / 1e8, worst / 1e6);
		check(total / 1e8 < 8, "thinking takes " + total / 1e8 + " ms a tick");
	}

	private void levels() {
		server(server -> {
			ServerLevel level = player(server).level();
			Mob low = Dungeon.spawnFoe(level, Archetype.BRUISER, PIT.add(5, 0, 5), Formulas.mobLevel(1, 0), -1, List.of()).mob;
			Foe high = Dungeon.spawnFoe(level, Archetype.BRUISER, PIT.add(-5, 0, 5), Formulas.mobLevel(10, 0), -1, List.of());
			check(high.level > 40 && high.mob.getMaxHealth() > low.getMaxHealth() * 3, "floor 10 should be a lot tougher: " + low.getMaxHealth() + " and " + high.mob.getMaxHealth());
			check(high.defense() > Foe.of(low).defense() + 40, "and better armored");
			check(high.mob.getCustomName().getString().startsWith("Lv " + high.level), "its name should show its level: " + high.mob.getCustomName().getString());
		});
	}

	// ---- Two players ----

	/** Someone else, as far as the server knows. */
	protected static ServerPlayer join(MinecraftServer server) {
		CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "Friend"), false);
		ServerPlayer friend = new ServerPlayer(server, player(server).level(), cookie.gameProfile(), cookie.clientInformation());
		Connection connection = new Connection(PacketFlow.SERVERBOUND);
		new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection, friend, cookie);
		return friend;
	}

	private void twoPlayers() {
		sturdy(false);
		hold(ModItems.BERSERKER_AXE);
		ServerPlayer friend = ask(SystemsTest::join);
		context.waitTicks(40);
		server(server -> Dungeon.toTown(player(server)));
		context.waitTicks(20);
		server(server -> {
			check(server.getPlayerList().getPlayers().size() == 2, "the friend didn't join");
			check(Dungeon.isHere(friend), "a new player should start in town");
			Dungeon.toggleReady(player(server));
		});
		context.waitTicks(80);
		check(ask(server -> Dungeon.phase()) == Dungeon.Phase.LOBBY, "it shouldn't start until both are ready");
		server(server -> Dungeon.toggleReady(friend));
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.FIGHT, 300, "the run never started");
		context.waitTicks(10);
		server(server -> {
			check(Dungeon.isFighting(player(server)) && Dungeon.isFighting(friend), "both should be in the run");
			// Who they go for: the same two people, seen by different enemies.
			ServerPlayer me = player(server);
			friend.teleportTo(me.getX() + 1, me.getY(), me.getZ());
			friend.setHealth(friend.getMaxHealth() * 0.3F);
			me.setHealth(me.getMaxHealth());
			Vec3 near = me.position().add(0, 0, 6);
			Foe assassin = Dungeon.spawnFoe(me.level(), Archetype.ASSASSIN, near, 1, -1, List.of());
			List<ServerPlayer> both = List.of(me, friend);
			check(assassin.interest(friend, both, 0) > assassin.interest(me, both, 0), "an assassin should want the weak one");
			Foe bruiser = Dungeon.spawnFoe(me.level(), Archetype.BRUISER, near, 1, -1, List.of());
			Combat.hit(Hero.of(me), bruiser.mob, Hit.melee(0.5));
			bruiser.wake();
			assassin.wake();
			friend.setHealth(friend.getMaxHealth());
		});
		context.waitTicks(30);
		server(server -> {
			for (Mob mob : List.copyOf(Dungeon.mobs())) {
				Foe foe = Foe.of(mob);
				if (foe != null && foe.type == Archetype.BRUISER && foe.isAwake()) {
					check(foe.target() == player(server), "the bruiser should go for whoever hit it");
				}
			}
			Dungeon.mobs().stream().filter(mob -> Foe.of(mob) != null && Foe.of(mob).isAwake()).toList().forEach(Mob::discard);
			player(server).setHealth(player(server).getMaxHealth());
			kill(player(server));
		});
		context.waitTicks(20);
		server(server -> {
			check(Downed.is(player(server)) && !player(server).isSpectator(), "with a friend up you should go down, not out");
			check(player(server).getAttributeValue(Attributes.MOVEMENT_SPEED) < 0.04, "crawling should be slow");
			check(player(server).getPose() == net.minecraft.world.entity.Pose.SWIMMING, "you should be lying down");
		});
		shot("110-down");
		context.getInput().holdKeyFor(options -> options.keyUp, 20);
		server(server -> {
			friend.teleportTo(player(server).getX() + 1.2, player(server).getY(), player(server).getZ());
			friend.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, player(server).position());
		});
		for (int i = 0; i < 80; i++) {
			server(server -> Hero.of(friend).press(Slot.PRIMARY));
			context.waitTick();
			if (i == 50) {
				shot("111-revive");
			}
		}
		check(ask(server -> Downed.is(player(server))), "4 seconds shouldn't be enough");
		for (int i = 0; i < 20; i++) {
			server(server -> Hero.of(friend).press(Slot.PRIMARY));
			context.waitTick();
		}
		check(ask(server -> !Downed.is(player(server)) && player(server).getHealth() > 1), "4.5 seconds should do it");
		context.waitTicks(60);
		server(server -> kill(player(server)));
		context.waitTicks(Downed.TICKS - 40);
		check(ask(server -> Downed.is(player(server))), "you get 30 seconds");
		context.waitTicks(80);
		server(server -> {
			check(player(server).isSpectator() && !Downed.is(player(server)), "after 30 seconds you're out");
			check(player(server).getCamera() == friend, "and you watch your friend");
		});
		shot("112-out");
		server(server -> kill(friend));
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.LOBBY, 100, "with nobody up the run should end");
		context.waitTicks(20);
		server(server -> {
			check(!player(server).isSpectator() && !friend.isSpectator() && Dungeon.isHere(player(server)), "both should be back in town");
			server.getPlayerList().remove(friend);
		});
	}

	protected static void kill(ServerPlayer player) {
		player.damageCooldownTime = 0;
		player.hurtServer(player.level(), player.damageSources().genericKill(), 100000);
	}
}
