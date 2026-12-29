package net.sean.dungeonmod.test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.*;
import net.sean.dungeonmod.client.AltarScreen;
import net.sean.dungeonmod.client.CharacterScreen;
import net.sean.dungeonmod.client.DungeonModClient;
import net.sean.dungeonmod.client.ResultsScreen;
import net.sean.dungeonmod.client.ShopScreen;
import net.sean.dungeonmod.client.SmithScreen;

/** Schools of magic, upgrades, sets, evolution, events, modifiers, altars, secrets, traps, bosses, scoring and doing things together. */
@SuppressWarnings("UnstableApiUsage")
public class ExpansionTest extends SystemsTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			this.world = world;
			quick();
			world.getServer().waitFor(server -> !server.getPlayerList().getPlayers().isEmpty() && Dungeon.isHere(player(server)), 400);
			context.waitTicks(80);
			camera(CameraType.THIRD_PERSON_BACK);
			step("plans", this::plans);
			step("score", this::score);
			step("shop", this::shop);
			step("loadout", this::loadout);
			step("reward pool", this::pool);
			step("collections", this::collections);
			step("sets", this::sets);
			step("evolution", this::evolution);
			step("loot filter", this::filter);
			server(server -> {
				for (int slice = 0; slice < Rooms.ARENA_SLICES; slice++) {
					Rooms.buildArena(player(server).level(), slice);
				}
				player(server).teleportTo(PIT.x, PIT.y, PIT.z);
			});
			context.waitTicks(60);
			schools();
			step("reactions", this::reactions);
			step("perks", this::perks);
			step("traps", this::traps);
			step("status icons", this::icons);
			step("aimed abilities", this::aimed);
			start(5);
			for (RoomEvent.Kind kind : RoomEvent.KINDS) {
				step("event " + kind.id(), () -> event(kind));
			}
			for (RoomModifier modifier : RoomModifier.values()) {
				step("modifier " + modifier.label, () -> modifier(modifier));
			}
			step("altar", this::altar);
			step("peddler", this::peddler);
			step("secrets", this::secrets);
			step("run screen", this::runScreen);
			leave();
			for (Bosses.Boss boss : Bosses.ALL) {
				if (boss.floor() > 1 && !List.of("hollow_stag", "reliquary", "aurelia", "hanged_seraph", "throne_knight").contains(boss.id())) { // those have their own tests
					step("boss " + boss.name(), () -> boss(boss));
				}
			}
			step("together", this::together);
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	private void screen(java.util.function.Predicate<net.minecraft.client.gui.screens.Screen> is, String problem) {
		check(context.computeOnClient(client -> is.test(client.gui.screen())), problem);
	}

	private void hover(double x, double y) {
		double[] at = context.computeOnClient(client -> {
			double scale = client.getWindow().getGuiScale();
			return new double[] {(client.getWindow().getGuiScaledWidth() / 2.0 + x) * scale, (client.getWindow().getGuiScaledHeight() / 2.0 + y) * scale};
		});
		context.getInput().setCursorPos(at[0], at[1]);
		context.waitTicks(3);
	}

	private Entity npc(Npc which) {
		return ask(server -> player(server).level().getEntitiesOfClass(Villager.class, player(server).getBoundingBox().inflate(60), one -> Npc.of(one) == which).stream().min(java.util.Comparator.comparingDouble(one -> one.distanceToSqr(player(server)))).orElse(null));
	}

	// ---- Without a run ----

	private void plans() {
		int events = 0, modified = 0, secrets = 0, altars = 0, merchants = 0;
		Set<String> kinds = new HashSet<>();
		Set<Secret.What> whats = EnumSet.noneOf(Secret.What.class);
		for (int seed = 0; seed < 600; seed++) {
			Layout layout = new Layout(seed % Layout.FLOORS + 1, seed * 7919L);
			List<String> here = layout.rooms.stream().filter(room -> room.event != null).map(room -> room.event).toList();
			check(new HashSet<>(here).size() == here.size(), "the same event twice in one dungeon");
			check(layout.start.event == null && layout.boss.event == null, "an event at the start or the boss");
			for (Layout.Room room : layout.rooms) {
				if (room.event != null) {
					RoomEvent.Kind kind = RoomEvent.byId(room.event);
					check(kind.firstFloor() <= layout.floor && (kind.where() == null ? room.kind.hasMobs() : kind.where() == room.kind), room.event + " doesn't belong in " + room.kind);
				}
				for (RoomModifier modifier : room.modifiers) {
					List<RoomModifier> rest = new ArrayList<>(room.modifiers);
					rest.remove(modifier);
					check(modifier.firstFloor <= layout.floor && modifier.goesWith(rest), "bad modifiers " + room.modifiers);
				}
				modified += room.modifiers.isEmpty() ? 0 : 1;
				altars += room.altar ? 1 : 0;
				merchants += room.merchant ? 1 : 0;
			}
			for (Secret secret : layout.secrets) {
				check(secret.side() == 0 ? secret.cell().x() == 0 : secret.side() == 1 ? secret.cell().x() == layout.width - 1 : secret.cell().z() == 0, "a secret isn't on the outside");
				whats.add(secret.what());
			}
			events += here.size();
			kinds.addAll(here);
			secrets += layout.secrets.size();
		}
		System.out.println("POWER 600 plans: " + events + " events, " + modified + " modified rooms, " + secrets + " secrets, " + altars + " altars, " + merchants + " peddlers");
		check(kinds.size() == RoomEvent.KINDS.size() && whats.size() == Secret.What.values().length, "some never come up: " + kinds + whats);
		for (Boon boon : Boon.all(HeroClass.MAGE)) {
			check(boon.perk() == null || Perks.get(boon.perk()) != null, "no perk for " + boon.id());
		}
		for (Upgrade upgrade : Upgrade.ALL) {
			check(upgrade.perk() == null || Perks.get(upgrade.perk()) != null, "no perk for " + upgrade.id());
			check(!upgrade.lines().isEmpty(), upgrade.id() + " says nothing");
		}
		for (Bosses.Boss boss : Bosses.ALL) {
			check(!Drops.pool(boss.id()).isEmpty() && Collections.of(boss.id()).size() == Config.get().collections.kills.length, "no drops or rewards for " + boss.id());
		}
	}

	private void score() {
		Config.Scoring config = new Config().scoring;
		Score.Facts best = new Score.Facts();
		best.won = true;
		best.minutes = 4;
		best.rooms = best.roomsMost = 6;
		best.kills = best.killsMost = 30;
		check(Score.of(best, config).rank() == Score.Rank.S, "a perfect run should be an S, not " + Score.of(best, config));
		Score.Facts worst = new Score.Facts();
		worst.won = true;
		worst.minutes = 60;
		worst.roomsMost = 20;
		worst.killsMost = 200;
		worst.secretsMost = 2;
		worst.eventsMost = 3;
		worst.downs = 20;
		worst.deaths = 5;
		check(Score.of(worst, config).rank() == Score.Rank.C, "winning is always at least a C, not " + Score.of(worst, config));
		worst.won = false;
		check(Score.of(worst, config).rank() == Score.Rank.F, "losing right away should be an F");
		best.won = false;
		check(Score.of(best, config).rank() == Score.Rank.D, "losing at the end should be a D, not " + Score.of(best, config));
		check(Score.pay(100, Score.Rank.S, 1, config) > Score.pay(100, Score.Rank.C, 1, config) && Score.pay(100, Score.Rank.C, 5, config) > Score.pay(100, Score.Rank.C, 1, config), "better and deeper should pay more");
	}

	private void shop() {
		Entity merchant = npc(Npc.MERCHANT);
		check(merchant != null && npc(Npc.KEEPER) != null && npc(Npc.SMITH) != null, "someone is missing in town");
		server(server -> {
			player(server).teleportTo(merchant.getX() + 3, merchant.getY(), merchant.getZ());
			Hero.addCoins(player(server), 5000 - Hero.coins(player(server)));
			hero(server).progress.owned.clear();
		});
		context.getInput().lookAt(90, 10);
		context.waitTicks(12);
		shot("e01-merchants");
		act("buy", merchant.getId() + ":up:hearty");
		act("buy", merchant.getId() + ":up:hearty"); // only once
		act("buy", merchant.getId() + ":up:phoenix"); // he doesn't have it
		context.waitTicks(5);
		server(server -> {
			check(hero(server).progress.owned.equals(List.of("hearty")), "should own just one: " + hero(server).progress.owned);
			check(Hero.coins(player(server)) == 5000 - Upgrade.byId("hearty").price(), "paid the wrong amount");
			check(hero(server).progress.track().equipped.isEmpty(), "buying shouldn't equip it");
		});
		screen(one -> one instanceof ShopScreen, "the shop should be open");
		hover(-120, -40);
		shot("e02-shop");
		context.setScreen(() -> null);
		server(server -> player(server).teleportTo(0.5, Places.FLOOR, 25));
		context.waitTicks(3);
		act("buy", merchant.getId() + ":up:padded");
		context.waitTicks(3);
		check(ask(server -> !hero(server).progress.owned.contains("padded")), "bought from across town");
	}

	private void loadout() {
		server(server -> {
			for (Upgrade upgrade : Upgrade.ALL) {
				hero(server).progress.own(upgrade.id());
			}
			hero(server).progress.track().equipped.clear();
			hero(server).save();
		});
		float health = ask(server -> hero(server).stats().get(Stat.MAX_HEALTH));
		for (String id : List.of("hearty", "hearty", "padded", "glass_heart", "stone_heart", "giantslayer", "opening_move", "finisher", "rush", "sharp", "light_step", "clear_channel")) {
			act("upgrade", id);
		}
		context.waitTicks(6);
		server(server -> {
			List<String> on = Upgrade.equipped(hero(server).progress, 1).stream().map(Upgrade::id).toList();
			check(on.equals(List.of("hearty", "padded", "glass_heart", "giantslayer", "finisher", "rush")), "wrong loadout " + on);
			check(hero(server).stats().get(Stat.MAX_HEALTH) == health + 20 - 25, "the health is off: " + hero(server).stats().get(Stat.MAX_HEALTH));
			check(hero(server).hasPerk("rush") && !hero(server).hasPerk("phoenix"), "the wrong perks are on");
			// Everything at once from an older save still only counts what fits.
			hero(server).progress.track().equipped = new ArrayList<>(Upgrade.ALL.stream().map(Upgrade::id).toList());
			check(Upgrade.equipped(hero(server).progress, 1).size() == 6 && Upgrade.equipped(hero(server).progress, 10).size() == 8, "too many slots");
			hero(server).progress.track().equipped = new ArrayList<>(on);
			Progress again = Progress.load(hero(server).progress.save());
			check(again.owned.size() == Upgrade.ALL.size() && again.track().equipped.equals(on), "it isn't saved");
		});
		act("upgrade", "sharp:rush");
		context.waitTicks(4);
		check(ask(server -> hero(server).progress.track().equipped.contains("sharp") && !hero(server).progress.track().equipped.contains("rush")), "replacing didn't work");
		context.setScreen(() -> new CharacterScreen("upgrades"));
		context.waitTicks(4);
		hover(-30, -30);
		shot("e03-upgrades");
	}

	private void pool() {
		server(server -> hero(server).progress.track().xp = 20000);
		context.waitTicks(3);
		int before = ask(server -> Boon.pool(hero(server).progress, 10).size());
		check(before <= Config.get().rewards.pool, "the pool is too big: " + before);
		String first = ask(server -> Boon.pool(hero(server).progress, Hero.unlocked(player(server))).getFirst().id());
		act("pool", first);
		context.waitTicks(3);
		server(server -> {
			check(Boon.pool(hero(server).progress, Hero.unlocked(player(server))).stream().noneMatch(boon -> boon.id().equals(first)), "it's still in the pool");
			for (int i = 0; i < 200; i++) {
				check(Boon.offer(hero(server), false, player(server).getRandom()).stream().noneMatch(boon -> boon.id().equals(first)), "something left out came up");
			}
		});
		context.setScreen(() -> new CharacterScreen("rewards"));
		context.waitTicks(4);
		hover(-60, -20);
		shot("e04-rewards");
		server(server -> {
			hero(server).progress.track().pool = null;
			hero(server).progress.track().xp = 0;
			hero(server).save();
		});
	}

	private void collections() {
		server(server -> {
			hero(server).progress.bosses.put("unburied", 6);
			hero(server).progress.bosses.put("old_root", 1);
			hero(server).progress.owned.remove("unburied_will");
			hero(server).save();
		});
		act("claim", "unburied:1");
		act("claim", "unburied:1");
		act("claim", "unburied:2");
		context.waitTicks(4);
		server(server -> {
			check(hero(server).progress.owned.contains("unburied_will"), "the reward never came");
			check(hero(server).progress.claimed.get("unburied").equals(List.of(1)), "claimed the wrong ones " + hero(server).progress.claimed);
		});
		context.setScreen(() -> new CharacterScreen("bosses"));
		context.waitTicks(4);
		hover(24, -40);
		shot("e05-bosses");
	}

	private void sets() {
		server(server -> {
			ServerPlayer player = player(server);
			List<Item> pieces = ModItems.SETS.subList(0, 4);
			EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
			GearSet set = GearSet.byId("gravekeeper");
			for (int i = 0; i < 4; i++) {
				player.setItemSlot(slots[i], new ItemStack(pieces.get(i)));
				check(set.worn(player) == i + 1, "counts " + set.worn(player) + " of " + (i + 1));
			}
			check(set.size() == 4 && GearSet.active(player).size() == 3, "not every bonus is on");
		});
		context.waitTicks(8);
		check(ask(server -> hero(server).hasPerk("grave_vigil") && hero(server).hasPerk("grave_feast")), "the set does nothing");
		context.getInput().lookAt(150, 12);
		camera(CameraType.THIRD_PERSON_FRONT);
		context.waitTicks(4);
		shot("e06-gravekeeper");
		for (int s = 1; s < 4; s++) {
			int from = s * 4;
			server(server -> {
				EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
				for (int i = 0; i < 4; i++) {
					player(server).setItemSlot(slots[i], new ItemStack(ModItems.SETS.get(from + i)));
				}
			});
			context.waitTicks(6);
			shot("e06-set-" + s);
		}
		camera(CameraType.THIRD_PERSON_BACK);
		context.setScreen(() -> new net.minecraft.client.gui.screens.inventory.InventoryScreen(net.minecraft.client.Minecraft.getInstance().player));
		context.waitTicks(4);
		hover(-72, -65);
		shot("e07-set-tooltip");
	}

	private void evolution() {
		server(server -> {
			player(server).teleportTo(Smith.SPOT.x - 2.2, Smith.SPOT.y, Smith.SPOT.z);
			player(server).getInventory().clearContent();
			ItemStack axe = new ItemStack(ModItems.BERSERKER_AXE), bow = new ItemStack(ModItems.TRAINING_BOW);
			axe.set(Gear.GROWTH, Map.of("kills", 80, "damage", 40000));
			axe.set(Gear.REFORGE, "keen");
			bow.set(Gear.GROWTH, Map.of("hits", 120, "kills", 20, "crits", 44));
			player(server).getInventory().setItem(0, axe);
			player(server).getInventory().setItem(1, bow);
		});
		context.waitTicks(6);
		act("evolve", "1:splinterbow"); // not ready
		context.setScreen(() -> new SmithScreen("evolve"));
		context.waitTicks(4);
		click(-168 + 12 + 9, -104 + 34 + 9);
		shot("e08-evolve");
		act("evolve", "0:gorefeast");
		context.waitTicks(5);
		server(server -> {
			ItemStack axe = player(server).getInventory().getItem(0);
			check(Evolution.taken(axe) != null && Evolution.taken(axe).id().equals("gorefeast"), "it didn't evolve");
			check(Gear.reforge(axe) != null && Gear.stats(axe).get(Stat.CRIT_CHANCE) >= 6 && Gear.stats(axe).get(Stat.ATTACK_POWER) >= 8, "the reforge or the new stats are gone");
			check(axe.get(Gear.WEAPON).damage() > 35, "it should hit harder");
			check(Evolution.taken(player(server).getInventory().getItem(1)) == null, "the bow wasn't ready");
		});
		check(ask(server -> hero(server).hasPerk("gorefeast")), "its new effect isn't on");
	}

	private void click(double x, double y) {
		hover(x, y);
		context.getInput().pressMouse(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(3);
	}

	private void filter() {
		server(server -> {
			ServerPlayer player = player(server);
			player.getInventory().clearContent();
			player.getInventory().setItem(0, new ItemStack(ModItems.BERSERKER_AXE));
			for (int i = 9; i < 34; i++) {
				player.getInventory().setItem(i, i % 6 == 0 ? new ItemStack(net.minecraft.world.item.Items.BONE) : Loot.roll(player.getRandom(), 1 + i % 5, 4, HeroClass.BERSERKER, Rarity.COMMON));
			}
			player.getInventory().setItem(20, Loot.unique(ModItems.UNBURIED_GREATSWORD, 3, player.getRandom()));
		});
		act("lock", "9");
		context.waitTicks(3);
		ItemStack locked = ask(server -> player(server).getInventory().getItem(9).copy());
		act("sort", "rarity");
		context.waitTicks(4);
		server(server -> {
			var bag = player(server).getInventory();
			check(ItemStack.matches(bag.getItem(9), locked) && Gear.isLocked(locked), "a locked item moved");
			int last = 99, gear = 0;
			for (int i = 10; i < 36; i++) {
				if (Gear.isGear(bag.getItem(i))) {
					check(Gear.rarity(bag.getItem(i)).ordinal() <= last, "not sorted");
					last = Gear.rarity(bag.getItem(i)).ordinal();
					gear++;
				}
			}
			check(gear > 15, "things went missing: " + gear);
		});
		act("salvage", "9");
		context.waitTicks(3);
		check(ask(server -> !player(server).getInventory().getItem(9).isEmpty()), "a locked item got salvaged");
		context.setScreen(() -> new net.minecraft.client.gui.screens.inventory.InventoryScreen(net.minecraft.client.Minecraft.getInstance().player));
		context.waitTicks(4);
		click(-88 - 47 + 22, -83 + 98 + 6); // Filter
		click(-88 + 179 + 50, -83 + 24 + 6); // Show: Weapons
		hover(-200, 60);
		shot("e09-filter");
		click(-88 + 179 + 50, -83 + 24 + 6);
		for (int i = 0; i < 3; i++) {
			click(-88 + 179 + 50, -83 + 24 + 6);
		}
		click(-88 + 179 + 13, -83 + 13); // no commons
		context.waitTicks(3);
		check(ask(server -> !hero(server).rules().rarities[0] && hero(server).rules().isOn()), "the server never heard about the filter");
		check(ask(server -> hero(server).rules().leaves(new ItemStack(ModItems.HAMMER)) && !hero(server).rules().leaves(new ItemStack(ModItems.UNBURIED_GREATSWORD))), "commons should go and uniques never");
		shot("e09-filter-commons");
		click(-88 + 179 + 50, -83 + 164 + 7); // Reset filter
		context.waitTicks(3);
		check(ask(server -> !hero(server).rules().isOn()), "reset didn't");
		context.setScreen(() -> null);
	}

	// ---- Magic ----

	private void schools() {
		Map<School, Item> weapons = new java.util.LinkedHashMap<>();
		for (Item item : java.util.stream.Stream.concat(ModItems.WEAPONS.stream(), ModItems.UNIQUES.stream()).toList()) {
			Gear.Weapon weapon = new ItemStack(item).get(Gear.WEAPON);
			if (weapon != null && !weapon.cast().isEmpty()) {
				weapons.put(weapon.school(), item);
			}
		}
		step("a weapon for every school", () -> check(weapons.size() == School.values().length, "only " + weapons.keySet()));
		sturdy(true);
		weapons.forEach((school, item) -> step(school.label + " weapon", () -> {
			hold(item);
			at(0, -8, 0);
			Mob near = target(5, 0), beside = target(6, 2);
			context.getInput().holdMouse(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT);
			context.waitTicks(school == School.COSMIC ? 34 : 16);
			shot("e10-" + school.id() + "-1");
			context.waitTicks(50);
			context.getInput().releaseMouse(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT);
			float hurt = ask(server -> 5000 - near.getHealth() + 5000 - beside.getHealth()) * 5;
			System.out.println("POWER " + school.label + " primary " + Math.round(hurt) + " in 3.3s");
			check(hurt > 30, "left click did " + hurt);
		}));
		sturdy(false);
		step("schools keep to themselves", () -> {
			StatBlock fire = StatBlock.of(Stat.FIRE_ARCANA, 50);
			for (School school : School.values()) {
				float with = Formulas.damage(Formulas.Kind.MAGIC, school, 100, 1, true, fire, 1, 0), without = Formulas.damage(Formulas.Kind.MAGIC, school, 100, 1, true, StatBlock.NONE, 1, 0);
				check(school == School.FIRE ? with == without * 1.5F : with == without, "Fire Arcana and " + school);
			}
		});
	}

	private void reactions() {
		hold(ModItems.STORMCALLER);
		at(0, -8, 0);
		Mob wet = target(5, 0), dry = target(6, 1.5);
		server(server -> {
			Status.put(wet, Status.SOAKED, 100, 1, 0, hero(server));
			Combat.hit(hero(server), wet, Hit.magic(School.STORM, 1));
			check(!Status.has(wet, Status.SOAKED) && Status.has(wet, Status.STUN), "lightning and water did nothing");
			check(dry.getHealth() < 5000, "it didn't spread");
			Status.put(wet, Status.ROOT, 100, 1, 0, hero(server));
			Combat.hit(hero(server), wet, Hit.magic(School.FIRE, 1));
			check(!Status.has(wet, Status.ROOT) && Status.has(dry, Status.BURN), "fire and roots did nothing");
			Status.put(wet, Status.BURN, 100, 1, 5, hero(server));
			Status.put(wet, Status.SOAKED, 100, 1, 0, hero(server));
			check(!Status.has(wet, Status.BURN), "water should put it out");
		});
	}

	private void perks() {
		hold(ModItems.BERSERKER_AXE);
		at(0, -8, 0);
		Mob one = target(3, 0), two = target(4, 1.5);
		server(server -> {
			Hero hero = hero(server);
			hero.progress.track().equipped.clear();
			hero.addBoon(Boon.byId("inferno"));
			hero.addBoon(Boon.byId("kindling"));
			hero.addBoon(Boon.byId("open_wounds"));
			check(hero.hasPerk("inferno") && hero.boons().size() == 3, "run upgrades don't give perks");
			for (int i = 0; i < 100; i++) {
				check(Boon.offer(hero, false, player(server).getRandom()).stream().noneMatch(boon -> boon.id().equals("inferno")), "offered the same effect twice");
			}
			one.setHealth(1);
			Status.put(one, Status.BURN, 100, 1, 1, hero);
			Combat.hit(hero, one, Hit.melee(1));
			check(!one.isAlive() && two.getHealth() < 5000 && Status.has(two, Status.BURN), "burning enemies should explode");
		});
		// The cap: every bonus there is, and still no more than that.
		server(server -> {
			Hero hero = hero(server);
			hero.progress.track().equipped = new ArrayList<>(List.of("giantslayer", "finisher", "stoke", "cold_snap", "steady_stance"));
			hero.save();
			two.setHealth(5000);
		});
		context.waitTicks(40);
		server(server -> {
			float before = two.getHealth();
			Combat.hit(hero(server), two, Hit.melee(1).using(new Gear.Weapon(WeaponType.AXE, 100, School.ARCANE)));
			float dealt = (before - two.getHealth()) * 5;
			check(dealt > 0 && dealt < 100 * 3.2F * 1.6F * 1.6F, "one hit did " + dealt);
			hero(server).progress.track().equipped.clear();
			hero(server).save();
		});
	}

	private void traps() {
		hold(ModItems.BERSERKER_AXE);
		at(0, 0, 0);
		server(server -> {
			BlockPos floor = BlockPos.containing(PIT.x, PIT.y - 1, PIT.z + 3);
			player(server).level().setBlock(floor, ModItems.SPIKE_TRAP.defaultBlockState(), 2);
			player(server).level().setBlock(floor.east(2), ModItems.FLAME_VENT.defaultBlockState(), 2);
			player(server).setHealth(player(server).getMaxHealth());
			player(server).teleportTo(PIT.x, PIT.y, PIT.z + 3);
		});
		context.waitTicks(16);
		shot("e11-spikes");
		float lost = ask(server -> 1 - player(server).getHealth() / player(server).getMaxHealth());
		float defense = ask(server -> hero(server).stats().get(Stat.DEFENSE));
		check(Math.abs(lost - 0.15F * 100 / (100 + defense)) < 0.02, "spikes took " + lost + " with " + defense + " Defense");
		context.waitTicks(60);
		check(ask(server -> player(server).getHealth() / player(server).getMaxHealth()) < 1 - lost * 1.4F, "it should go off again");
		server(server -> {
			BlockPos floor = BlockPos.containing(PIT.x, PIT.y - 1, PIT.z + 3);
			player(server).teleportTo(PIT.x + 2, PIT.y, PIT.z + 3);
			player(server).level().setBlock(floor, net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
		});
		context.waitTicks(14);
		check(ask(server -> Status.has(player(server), Status.BURN)), "the vent should burn");
		shot("e11-vent");
		server(server -> player(server).level().setBlock(BlockPos.containing(PIT.x + 2, PIT.y - 1, PIT.z + 3), net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES.defaultBlockState(), 2));
	}

	private void icons() {
		at(0, -8, 0);
		Mob mob = target(5, 0);
		server(server -> {
			for (Status status : List.of(Status.BURN, Status.POISON, Status.SLOW, Status.CURSED)) {
				Status.put(mob, status, 200, 2, status == Status.BURN ? 1 : 0, hero(server));
			}
			for (Status status : List.of(Status.BLEED, Status.WEAK, Status.CURSED)) {
				Status.put(player(server), status, 200, 1, 0, null);
			}
			hero(server).buff("rush", StatBlock.of(Stat.MOVE_SPEED, 15), 200);
		});
		context.waitTicks(12);
		camera(CameraType.FIRST_PERSON);
		context.waitTicks(3);
		shot("e12-statuses");
		camera(CameraType.THIRD_PERSON_BACK);
		// A curse halves heals.
		server(server -> {
			Hero hero = hero(server);
			player(server).setHealth(5);
			hero.receive(4, hero);
			check(Math.abs(player(server).getHealth() - 7) < 0.1, "a cursed heal gave " + (player(server).getHealth() - 5));
			Status.cleanse(player(server));
		});
	}

	private void aimed() {
		hold(ModItems.TRAINING_STAFF);
		server(server -> {
			hero(server).progress.track().xp = 100000;
			for (String node : List.of("focus", "wards", "dooming")) {
				hero(server).learn(node);
			}
		});
		at(0, -8, 0);
		Mob mob = target(8, 0);
		context.waitTicks(4);
		press(Slot.ABILITY_1);
		context.waitTicks(4);
		camera(CameraType.FIRST_PERSON);
		context.waitTicks(3);
		shot("e13-aiming");
		check(ask(server -> !Status.has(mob, Status.CURSED)), "it went off by itself");
		press(Slot.SECONDARY); // no
		context.waitTicks(3);
		press(Slot.PRIMARY);
		context.waitTicks(12);
		check(ask(server -> !Status.has(mob, Status.CURSED)), "it went off after cancelling");
		server(server -> hero(server).recharge());
		press(Slot.ABILITY_1);
		context.waitTicks(3);
		press(Slot.PRIMARY);
		context.waitTicks(4);
		check(ask(server -> Status.has(mob, Status.CURSED) && Status.has(mob, Status.EXPOSED)), "it never went off");
		camera(CameraType.THIRD_PERSON_BACK);
		server(server -> {
			hero(server).resetSkills();
			hero(server).progress.track().xp = 0;
			hero(server).save();
		});
	}

	// ---- In a run ----

	private void start(int floor) {
		server(server -> {
			Hero.unlock(player(server), Layout.FLOORS);
			hero(server).progress.track().equipped.clear();
			hero(server).save();
			Dungeon.toTown(player(server));
		});
		hold(ModItems.BERSERKER_AXE);
		sturdy(true);
		act("floor", String.valueOf(floor));
		context.waitTicks(5);
		server(server -> {
			check(Dungeon.floor() == floor, "wrong floor " + Dungeon.floor());
			Dungeon.toggleReady(player(server));
		});
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.FIGHT, 400, "floor " + floor + " didn't start");
		context.waitTicks(10);
	}

	private void leave() {
		choose();
		server(server -> Dungeon.toTown(player(server)));
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.LOBBY, 100, "the run didn't end when everyone left");
		context.setScreen(() -> null);
		sturdy(false);
	}

	/** An ordinary room with nothing in it, to try things in. Every step before this wiped the enemies out. */
	private void room() {
		server(server -> {
			Layout.Room room = Dungeon.layout().rooms.stream().filter(one -> one.kind.hasMobs() && one.kind != Layout.Kind.LAIR && one.cells.size() == 1).findFirst().orElse(Dungeon.layout().start);
			Vec3 at = Rooms.center(room);
			for (Mob mob : List.copyOf(Dungeon.mobs())) {
				mob.discard();
			}
			player(server).teleportTo(at.x, at.y, at.z - 7);
		});
		context.getInput().lookAt(0, 14);
		context.waitTicks(4);
	}

	private void event(RoomEvent.Kind kind) {
		room();
		int before = ask(server -> Run.now().facts.events);
		check(ask(server -> Dungeon.force(player(server), kind.id())), "couldn't start it");
		context.waitTicks(4);
		if (kind.optional()) {
			server(server -> {
				Vec3 middle = Rooms.center(Dungeon.layout().rooms.get(Rooms.roomAt(Dungeon.layout(), player(server).position())));
				Dungeon.clicked(player(server), BlockPos.containing(kind.id().equals("treasure") ? middle.add(0, 0, -5) : middle));
				if (kind.id().equals("shrine")) {
					player(server).teleportTo(middle.x, middle.y, middle.z - 3);
				}
			});
		}
		context.waitTicks(kind.id().equals("defend") ? 60 : 45);
		shot("e20-" + kind.id());
		for (int i = 0; i < 160 && ask(server -> Run.now().facts.events) == before; i++) {
			server(server -> {
				player(server).setHealth(player(server).getMaxHealth());
				for (Mob mob : List.copyOf(Dungeon.mobs())) {
					mob.hurtServer(player(server).level(), mob.damageSources().genericKill(), 100000);
				}
			});
			context.waitTicks(4);
		}
		check(ask(server -> Run.now().facts.events) == before + 1, "it never ended");
		context.waitTicks(8);
		shot("e21-" + kind.id() + "-won");
		context.waitTicks(30);
		choose();
	}

	private void modifier(RoomModifier modifier) {
		room();
		check(ask(server -> Dungeon.force(player(server), modifier.name())), "couldn't start it");
		if (modifier == RoomModifier.CURSED_GROUND || modifier == RoomModifier.FRAGILE_REALITY) {
			// These two are about where you stand, and a pack can shove you out of the door before anything happens.
			server(server -> Dungeon.mobs().forEach(mob -> Status.put(mob, Status.STUN, 1200, 1, 0, null)));
		}
		context.waitTicks(20);
		shot("e22-" + modifier.name().toLowerCase(java.util.Locale.ROOT));
		switch (modifier) {
			case REINFORCEMENTS -> {
				int now = ask(server -> Dungeon.mobs().size());
				context.waitTicks(Config.get().roomModifiers.reinforcementSeconds * 20 + 5);
				check(ask(server -> Dungeon.mobs().size()) > now, "nobody came");
			}
			case CURSED_GROUND -> {
				waitFor(server -> Status.has(player(server), Status.CURSED), 400, "standing still should curse you");
			}
			case ARCANE_INSTABILITY -> check(ask(server -> hero(server).stats().get(Stat.THRIFT)) >= 35, "abilities don't cost less");
			case FRAGILE_REALITY -> {
				waitFor(server -> {
					BlockPos feet = player(server).blockPosition();
					for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-9, -2, -9), feet.offset(9, 0, 9))) {
						if (pos.getY() == Places.FLOOR - 1 && player(server).level().getBlockState(pos).isAir()) {
							return true;
						}
					}
					return player(server).getY() < Places.FLOOR - 1;
				}, 200, "the floor held");
				shot("e22-fragile_reality-hole");
				context.waitTicks(120);
				check(ask(server -> player(server).getY() > Places.FLOOR - 2), "still falling");
			}
			default -> {
			}
		}
		clear();
		context.waitTicks(4);
	}

	private void altar() {
		room();
		check(ask(server -> Dungeon.force(player(server), "altar")), "no altar");
		context.waitTicks(4);
		shot("e30-altar");
		BlockPos altar = ask(server -> Altar.all().stream().min(java.util.Comparator.comparingDouble(pos -> pos.distSqr(player(server).blockPosition()))).get());
		server(server -> Dungeon.clicked(player(server), altar));
		context.waitTicks(16);
		screen(one -> one instanceof AltarScreen, "the cards aren't there");
		hover(-73, 0);
		context.waitTicks(6);
		shot("e31-cards");
		context.setScreen(() -> null); // walking away costs nothing
		context.waitTicks(4);
		check(ask(server -> Run.now().sacrifices().isEmpty()), "it took something anyway");
		server(server -> Dungeon.clicked(player(server), altar));
		context.waitTicks(16);
		click(-73, 0);
		check(ask(server -> Run.now().sacrifices().isEmpty()), "it should ask first");
		shot("e32-sure");
		click(-54, 93);
		context.waitTicks(1);
		shot("e33-slam");
		context.waitTicks(8);
		shot("e34-magic");
		check(ask(server -> Run.now().sacrifices().size()) == 1, "nothing was sacrificed");
		context.waitTicks(40);
		server(server -> Dungeon.clicked(player(server), altar));
		context.waitTicks(4);
		check(ask(server -> Run.now().sacrifices().size()) == 1 && !context.computeOnClient(client -> client.gui.screen() instanceof AltarScreen), "an altar only works once");
	}

	private void peddler() {
		room();
		server(server -> Hero.addCoins(player(server), 100000));
		check(ask(server -> Dungeon.force(player(server), "peddler")), "no peddler");
		context.waitTicks(4);
		shot("e35-peddler");
		Entity peddler = npc(Npc.PEDDLER);
		server(server -> {
			hero(server).progress.owned.clear();
			hero(server).progress.owned.add("thunderstep");
		});
		context.runOnClient(client -> client.gameMode.interact(client.player, client.level.getEntity(peddler.getId()), new net.minecraft.world.phys.EntityHitResult(client.level.getEntity(peddler.getId())), net.minecraft.world.InteractionHand.MAIN_HAND));
		context.waitTicks(8);
		screen(one -> one instanceof ShopScreen, "he won't talk");
		hover(-150, -45);
		shot("e36-peddler-shop");
	}

	private void secrets() {
		Set<Secret.Way> ways = EnumSet.noneOf(Secret.Way.class);
		List<Secret> all = ask(server -> List.copyOf(Dungeon.layout().secrets));
		for (Secret secret : all) {
			int before = ask(server -> Run.now().facts.secrets);
			server(server -> {
				Vec3 out = Vec3.atBottomCenterOf(Secrets.at(secret, -5, 0, 1));
				player(server).teleportTo(out.x, out.y, out.z);
			});
			context.getInput().lookAt(secret.side() == 0 ? 90 : secret.side() == 1 ? -90 : 180, 8);
			context.waitTicks(8);
			shot("e40-secret-" + secret.way().name().toLowerCase(java.util.Locale.ROOT));
			server(server -> {
				ServerPlayer player = player(server);
				switch (secret.way()) {
					case BUTTON -> Dungeon.clicked(player, Secrets.at(secret, -1, 5, 2));
					case SKULL -> Dungeon.clicked(player, Secrets.at(secret, -2, 5, 2));
					case CANDLES -> {
						Dungeon.clicked(player, Secrets.at(secret, -3, -8, 1));
						Dungeon.clicked(player, Secrets.at(secret, -4, 7, 1));
						check(!Secrets.isFound(secret), "two candles shouldn't be enough");
						Dungeon.clicked(player, Secrets.at(secret, -19, -7, 1));
					}
					case CRACKS -> {
					}
				}
			});
			for (int i = 0; secret.way() == Secret.Way.CRACKS && i < 5; i++) {
				server(server -> Crates.hit(player(server), Secrets.at(secret, 0, 0, 1)));
				context.waitTicks(3);
			}
			check(ask(server -> Secrets.isFound(secret) && Run.now().facts.secrets == before + 1), secret.way() + " didn't open it");
			ways.add(secret.way());
			server(server -> {
				Vec3 in = Vec3.atBottomCenterOf(Secrets.at(secret, 2, 0, 1));
				player(server).teleportTo(in.x, in.y, in.z);
			});
			context.waitTicks(12);
			shot("e41-" + secret.what().name().toLowerCase(java.util.Locale.ROOT));
			server(server -> List.copyOf(Dungeon.mobs()).forEach(Mob::discard));
			choose();
		}
		System.out.println("POWER secrets tried: " + ways + " of " + all.size());
	}

	private void runScreen() {
		server(server -> {
			for (String id : List.of("inferno", "kindling", "vigor", "vigor", "red_mist")) {
				hero(server).addBoon(Boon.byId(id));
			}
		});
		context.waitTicks(8);
		context.setScreen(() -> new CharacterScreen("run"));
		context.waitTicks(4);
		hover(-150, -35);
		shot("e42-this-run");
		context.setScreen(() -> null);
		context.getInput().holdKey(options -> options.keyPlayerList);
		context.waitTicks(12);
		shot("e43-board");
		context.getInput().releaseKey(options -> options.keyPlayerList);
	}

	// ---- Bosses ----

	private void boss(Bosses.Boss boss) {
		start(boss.floor());
		check(ask(Dungeon::skipToBoss), "couldn't skip to the boss");
		waitFor(server -> Dungeon.fight() != null && !Cutscenes.isPlaying(), 400, "the intro never ended");
		check(ask(server -> Dungeon.fight().boss() == boss), "that's the wrong boss");
		context.waitTicks(70);
		context.runOnClient(client -> {
			Vec3 to = Rooms.ARENA.subtract(client.player.position());
			client.player.setYRot((float) Math.toDegrees(Math.atan2(-to.x, to.z)));
			client.player.setXRot(4);
		});
		context.waitTicks(3);
		shot("e50-" + boss.id());
		Mob main = ask(server -> Dungeon.boss());
		switch (boss.id()) {
			case "unburied" -> check(ask(server -> !Brain.isUntouchable(main)), "he should be hurt by anything");
			case "old_root" -> {
				check(ask(server -> Brain.isUntouchable(main)), "it should be closed at first");
				float full = main.getHealth();
				server(server -> Combat.hit(hero(server), main, Hit.melee(1)));
				check(main.getHealth() == full, "it got hurt while closed");
				waitFor(server -> !Brain.isUntouchable(main), 400, "its heart never opened");
				context.waitTicks(5);
				shot("e51-" + boss.id() + "-open");
				server(server -> Combat.hit(hero(server), main, Hit.melee(1)));
				check(main.getHealth() < full, "its heart can't be hurt");
				waitFor(server -> Brain.isUntouchable(main), 300, "it never closed again");
			}
			case "widow" -> {
				check(ask(server -> Brain.isUntouchable(main)), "she should be out of reach at first");
				List<BlockPos> stones = new ArrayList<>();
				for (int i = 0; i < 4; i++) {
					double turn = Math.PI / 4 + i * Math.PI / 2;
					stones.add(BlockPos.containing(Rooms.ARENA.add(Math.cos(turn) * 14, 1, Math.sin(turn) * 14)));
				}
				server(server -> Dungeon.clicked(player(server), stones.get(0)));
				check(ask(server -> Brain.isUntouchable(main)), "one stone shouldn't hold her");
				server(server -> Dungeon.clicked(player(server), stones.get(2)));
				check(ask(server -> !Brain.isUntouchable(main)), "two stones should hold her when you're alone");
				context.waitTicks(12);
				shot("e51-" + boss.id() + "-bound");
				waitFor(server -> Brain.isUntouchable(main), 300, "she never got loose");
			}
			case "twins" -> {
				server(server -> Dungeon.fight().bodies().getFirst().hurtServer(player(server).level(), main.damageSources().genericKill(), 100000));
				context.waitTicks(4);
				check(ask(server -> Dungeon.fight() != null && main.isAlive() && Brain.isUntouchable(main)), "one alone shouldn't stay down");
				shot("e51-" + boss.id() + "-buried");
				waitFor(server -> !Brain.isUntouchable(main), 300, "nobody dug him out");
				check(ask(server -> main.getHealth() > main.getMaxHealth() * 0.3F), "he came back with nothing");
			}
			case "magister" -> {
				check(ask(server -> Brain.isUntouchable(main) && main.getY() > Places.FLOOR + 4), "he should start up high");
				waitFor(server -> !Brain.isUntouchable(main), 700, "he never came down");
				context.waitTicks(20);
				check(ask(server -> main.getY() < Places.FLOOR + 2), "he's hurt up there");
				shot("e51-" + boss.id() + "-down");
				waitFor(server -> Brain.isUntouchable(main), 400, "he never went back up");
			}
			default -> {
			}
		}
		// The second phase, and then the end.
		server(server -> {
			player(server).setHealth(player(server).getMaxHealth());
			main.setHealth(main.getMaxHealth() * 0.4F);
		});
		context.waitTicks(90);
		shot("e52-" + boss.id() + "-late");
		server(server -> player(server).teleportTo(Rooms.EXIT.x, Rooms.EXIT.y, Rooms.EXIT.z)); // right where it opens
		int beaten = ask(server -> hero(server).progress.bosses.getOrDefault(boss.id(), 0));
		clear();
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.CLEARED, 100, "it didn't count");
		check(ask(server -> hero(server).progress.bosses.get(boss.id())) == beaten + 1, "the collection didn't count it");
		context.waitTicks(76);
		screen(one -> one instanceof ResultsScreen, "no results, but " + context.computeOnClient(client -> String.valueOf(client.gui.screen())) + " at " + ask(server -> Dungeon.phase() + " with " + player(server).getHealth() + (player(server).isSpectator() ? " as a spectator" : "")));
		if (boss.floor() == 9) {
			shot("e53-results");
		}
		context.setScreen(() -> null);
		check(ask(server -> Dungeon.phase()) == Dungeon.Phase.CLEARED, "standing where the exit opens shouldn't send you home");
		server(server -> player(server).teleportTo(Rooms.EXIT.x, Rooms.EXIT.y, Rooms.EXIT.z + 5));
		context.waitTicks(3);
		server(server -> player(server).teleportTo(Rooms.EXIT.x, Rooms.EXIT.y, Rooms.EXIT.z));
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.LOBBY && player(server).getX() < 200, 100, "the exit didn't work");
		sturdy(false);
	}

	// ---- Two people ----

	private void together() {
		ServerPlayer friend = ask(SystemsTest::join);
		context.waitTicks(40);
		hold(ModItems.BERSERKER_AXE);
		sturdy(true);
		server(server -> Dungeon.toTown(player(server)));
		act("floor", "1");
		context.waitTicks(5);
		server(server -> {
			Dungeon.toggleReady(player(server));
			Dungeon.toggleReady(friend);
		});
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.FIGHT, 400, "the run never started");
		context.waitTicks(10);
		server(server -> {
			ServerPlayer me = player(server);
			Vec3 at = Rooms.center(Dungeon.layout().start);
			me.teleportTo(at.x + 4, at.y, at.z - 6);
			friend.teleportTo(at.x + 4, at.y, at.z);
			friend.setYRot(180);
			friend.setXRot(0);
			Hero.of(me).recharge();
			Hero.of(friend).recharge();
		});
		context.getInput().lookAt(0, 4);
		context.waitTicks(8);
		camera(CameraType.FIRST_PERSON);
		context.waitTicks(4);
		shot("e60-combo");
		press(Slot.ULTIMATE);
		context.waitTicks(4);
		server(server -> {
			check(hero(server).ultimate() >= 100 && Hero.of(friend).ultimate() >= 100, "an offer shouldn't cost anything");
			Hero.of(friend).press(Slot.ULTIMATE);
			check(hero(server).ultimate() < 50 && Hero.of(friend).ultimate() < 50, "both should be used up now");
		});
		context.waitTicks(6);
		shot("e61-combined");
		// Nobody answers: nothing lost.
		server(server -> {
			Hero.of(player(server)).recharge();
			Hero.of(friend).recharge();
		});
		context.waitTicks(4);
		press(Slot.ULTIMATE);
		context.waitTicks(100);
		check(ask(server -> hero(server).ultimate() >= 100 && Hero.of(friend).ultimate() >= 100), "it ran out and took something");
		// Pings: one each, seen by both, gone after a while.
		camera(CameraType.THIRD_PERSON_BACK);
		context.getInput().lookAt(20, 20);
		context.waitTicks(4);
		act("ping", "");
		context.waitTicks(44); // there's a rest in between
		act("ping", "");
		context.waitTicks(3);
		check(ask(server -> Pings.count()) == 1, "one ping each");
		shot("e62-ping");
		Foe foe = ask(server -> {
			Vec3 at = Rooms.center(Dungeon.layout().start);
			player(server).teleportTo(at.x - 3, at.y, at.z - 8);
			Foe made = Dungeon.spawnFoe(player(server).level(), Archetype.BRUISER, at.add(-3, 0, 1), 1, -1, List.of());
			Status.put(made.mob, Status.ROOT, 400, 1, 0, null);
			return made;
		});
		context.getInput().lookAt(0, 5);
		context.waitTicks(44);
		act("ping", "");
		context.waitTicks(6);
		shot("e63-ping-enemy");
		check(ask(server -> Pings.count()) == 1, "the ping on the enemy is missing");
		server(server -> foe.mob.discard());
		context.waitTicks(3);
		check(ask(server -> Pings.count()) == 0, "a ping outlived its enemy");
		// The board with two people on it.
		context.getInput().holdKey(options -> options.keyPlayerList);
		context.waitTicks(12);
		shot("e64-board");
		context.getInput().releaseKey(options -> options.keyPlayerList);
		// An altar only takes one person at a time.
		server(server -> {
			check(Dungeon.force(player(server), "altar"), "no altar");
			BlockPos altar = Altar.all().stream().min(java.util.Comparator.comparingDouble(pos -> pos.distSqr(player(server).blockPosition()))).get();
			friend.teleportTo(player(server).getX() + 1, player(server).getY(), player(server).getZ());
			Dungeon.clicked(player(server), altar);
			Dungeon.clicked(friend, altar);
			String card = Sacrifice.all().getFirst().id();
			check(Run.now().sacrifices().isEmpty(), "nobody has decided yet: " + card);
		});
		context.waitTicks(5);
		context.setScreen(() -> null);
		// One leaves by the exit, the other stays, and it all still ends.
		check(ask(Dungeon::skipToBoss), "couldn't skip to the boss");
		waitFor(server -> Dungeon.fight() != null && !Cutscenes.isPlaying(), 400, "the intro never ended");
		clear();
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.CLEARED, 100, "the boss didn't count");
		server(server -> friend.teleportTo(Rooms.EXIT.x, Rooms.EXIT.y, Rooms.EXIT.z));
		context.waitTicks(30);
		server(server -> check(friend.getX() < 200 && Dungeon.phase() == Dungeon.Phase.CLEARED && player(server).getX() > 1500, "only the friend should be gone"));
		context.waitTicks(40);
		shot("e65-party-results");
		context.setScreen(() -> null);
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.LOBBY, 400, "nobody sent the last one home");
		server(server -> server.getPlayerList().remove(friend));
	}
}
