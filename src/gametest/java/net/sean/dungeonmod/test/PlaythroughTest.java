package net.sean.dungeonmod.test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Ability;
import net.sean.dungeonmod.Attack;
import net.sean.dungeonmod.Attacks;
import net.sean.dungeonmod.Boon;
import net.sean.dungeonmod.Brain;
import net.sean.dungeonmod.Combat;
import net.sean.dungeonmod.Cutscenes;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Formulas;
import net.sean.dungeonmod.Hero;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.Layout;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Riches;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.SkillTree;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.Stat;
import net.sean.dungeonmod.Status;
import net.sean.dungeonmod.client.ChoiceScreen;
import net.sean.dungeonmod.client.ClassScreen;
import net.sean.dungeonmod.client.CutscenePlayer;
import net.sean.dungeonmod.client.DungeonModClient;
import net.sean.dungeonmod.client.SkillScreen;

/** Plays the mod by itself with real key presses, checks that the rules hold, and takes pictures along the way. */
@SuppressWarnings("UnstableApiUsage")
public class PlaythroughTest implements FabricClientGameTest {
	protected ClientGameTestContext context;
	protected TestSingleplayerContext world;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			this.world = world;
			quick();
			world.getServer().waitFor(server -> !server.getPlayerList().getPlayers().isEmpty() && Dungeon.isHere(player(server)), 400);
			context.waitTicks(60);
			camera(CameraType.THIRD_PERSON_BACK);
			town();
			run();
			skills();
			classes();
			rules();
			goingDown();
			deepFloors();
		pictures();
		}
	}

	// ---- The pieces ----

	/** Shorter events and a shorter stay after the boss, so the test doesn't take all day. */
	protected static void quick() {
		net.sean.dungeonmod.Config config = net.sean.dungeonmod.Config.get();
		config.events.defendSeconds = 7;
		config.events.survivalSeconds = 5;
		config.events.shrineSeconds = 7;
		config.run.secondsAfterBoss = 14;
	}

	protected void town() {
		shot("01-town");
		context.setScreen(() -> new net.minecraft.client.gui.screens.inventory.InventoryScreen(Minecraft.getInstance().player));
		context.waitTicks(5);
		shot("02-stats-short");
		double[] at = context.computeOnClient(client -> new double[] {
				client.getWindow().getWidth() / (double) client.getWindow().getGuiScaledWidth(), client.gui.screen().width, client.gui.screen().height});
		double left = (at[1] - 176) / 2, top = (at[2] - 166) / 2;
		context.getInput().setCursorPos((left + 130) * at[0], (top + 71) * at[0]); // "All stats"
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(3);
		context.getInput().setCursorPos((left + 230) * at[0], (top + 91) * at[0]); // a row, for its tooltip
		context.waitTicks(3);
		shot("03-stats-open");
		context.getInput().setCursorPos((left + 130) * at[0], (top + 71) * at[0]);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.setScreen(() -> null);
		context.setScreen(() -> new ClassScreen(null));
		context.waitTicks(3);
		shot("04-classes");
		context.setScreen(() -> null);
		press(Slot.READY);
		context.waitTicks(5);
		shot("05-gate");
		context.getInput().pressKey(DungeonModClient.KEYS.get(Slot.READY)); // again to go
	}

	protected void run() {
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.FIGHT, 300, "the run never started");
		context.waitTicks(20);
		server(server -> check(!Dungeon.mobs().isEmpty(), "the next rooms should already have mobs"));
		shot("06-start");
		int before = ask(server -> Hero.coins(player(server))); // the moves below may already clear the room
		visit();
		context.waitTicks(20);
		shot("07-first-fight");
		// The whole berserker kit, on the real buttons.
		shots(Slot.PRIMARY, "08-swing", 4, 5);
		shots(Slot.PRIMARY, "09-swing", 4, 5);
		shots(Slot.PRIMARY, "10-slam", 4, 5);
		context.waitTicks(12);
		shots(Slot.ABILITY_1, "12-cyclone", 10);
		context.waitTicks(30);
		shots(Slot.ABILITY_2, "13-rage", 10);
		context.waitTicks(12);
		server(server -> hero(server).recharge());
		context.waitTicks(3);
		shots(Slot.ULTIMATE, "14-worldbreaker", 9, 12);
		context.waitTicks(15);
		clear();
		context.waitTicks(35);
		shot("15-coins");
		check(ask(server -> Hero.coins(player(server))) > before, "clearing a room should pay");
		check(ask(server -> player(server).getInventory().countItem(ModItems.COIN)) == 0, "coins shouldn't go in a pocket");

		// A shard helps right away, and a reward gives a choice.
		// Buffs from the fight can run out meanwhile, so this looks at what the run gave.
		int upgrades = ask(server -> hero(server).boons().size());
		server(server -> Dungeon.shard(player(server).level(), player(server).position().add(0, 1, 0)));
		context.waitTicks(60);
		// Now and then it's tossed too far to fly over by itself, so walk to it like anyone would.
		server(server -> {
			if (hero(server).boons().size() <= upgrades) {
				var player = player(server);
				var shard = player.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, player.getBoundingBox().inflate(24),
						item -> item.getItem().is(ModItems.HEALTH_SHARD) || item.getItem().is(ModItems.ARMOR_SHARD) || item.getItem().is(ModItems.MANA_SHARD));
				check(!shard.isEmpty(), "the shard is gone, but it gave nothing");
				System.out.println("POWER shard landed " + shard.getFirst().distanceTo(player) + " blocks away");
				check(shard.getFirst().distanceTo(player) > 5, "the shard is right there, but it didn't come");
				player.teleportTo(shard.getFirst().getX(), shard.getFirst().getY(), shard.getFirst().getZ());
			}
		});
		waitFor(server -> hero(server).boons().size() > upgrades, 100, "the shard did nothing");
		server(server -> Dungeon.reward(player(server).level(), player(server).position(), false));
		context.waitTicks(20);
		check(context.computeOnClient(client -> client.gui.screen() instanceof ChoiceScreen), "walking into a reward should open the choice");
		shot("16-pick-one");
		choose();

		Set<Layout.Kind> seen = new HashSet<>();
		int rooms = 0;
		while (visit()) {
			context.waitTicks(12);
			Layout.Kind kind = ask(server -> Dungeon.layout().rooms.get(Rooms.roomAt(Dungeon.layout(), player(server).position())).kind);
			choose();
			if (seen.add(kind)) {
				shot("17-" + kind.name().toLowerCase(java.util.Locale.ROOT));
			}
			clear();
			breakThings();
			context.waitTicks(25);
			choose();
			check(rooms++ < 40, "rooms never finish");
		}
		server(server -> {
			Vec3 at = Rooms.center(Dungeon.layout().boss);
			player(server).teleportTo(at.x, at.y, at.z - 6);
		});
		context.waitTicks(25);
		shot("18-portal");
		server(server -> {
			Vec3 at = Rooms.center(Dungeon.layout().boss);
			player(server).teleportTo(at.x, at.y, at.z);
		});
		waitFor(server -> Dungeon.atBoss(), 100, "the portal didn't work");
		context.waitTicks(44);
		check(context.computeOnClient(client -> CutscenePlayer.isPlaying()), "the intro didn't play");
		shot("19-cutscene-1");
		context.waitTicks(40);
		shot("19-cutscene-2");
		context.getInput().holdKeyFor(options -> options.keyJump, 3); // skip the rest
		waitFor(server -> !Cutscenes.isPlaying(), 20, "skipping didn't work");
		context.waitTicks(5);
		check(!context.computeOnClient(client -> CutscenePlayer.isPlaying()), "the camera never came back");

		// Every ready-made attack, so each warning gets a picture.
		int purple = 0xB06CFF;
		attack("20-slam", Attacks.slam(24, 5, 5), 18);
		attack("21-charge", Attacks.charge(22, 3.2, 14, 5), 16);
		attack("22-swipe", Attacks.swipe(22, 110, 9, 5), 16);
		attack("23-shockwave", Attacks.shockwave(22, 3, 3.5F, 5), 40);
		attack("24-barrage", Attacks.barrage(3, 14, 2.6, 5, purple), 26);
		attack("25-volley", Attacks.volley(18, 12, 360, 3, 5, purple), 34);
		server(server -> {
			Mob boss = Dungeon.boss();
			boss.setHealth(boss.getMaxHealth() * 0.45F);
		});
		context.waitTicks(4);
		server(server -> {
			check(Brain.of(Dungeon.boss()).phase() == 1, "no second phase");
			check(Brain.isUntouchable(Dungeon.boss()), "it should be safe while it changes");
			player(server).setHealth(player(server).getMaxHealth());
		});
		shot("26-second-phase");
		context.waitTicks(50);
		server(server -> check(!Brain.isUntouchable(Dungeon.boss()), "it stayed safe"));
		server(server -> player(server).setHealth(player(server).getMaxHealth()));
		clear();
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.CLEARED, 100, "the boss didn't count");
		context.waitTicks(30);
		shot("27-loot");
		context.waitTicks(70);
		shot("28-results");
		check(context.computeOnClient(client -> client.gui.screen() instanceof net.sean.dungeonmod.client.ResultsScreen), "the results didn't open");
		choose();
		server(server -> player(server).teleportTo(Rooms.EXIT.x, Rooms.EXIT.y, Rooms.EXIT.z + 4));
		context.getInput().lookAt(180, 8);
		context.waitTicks(10);
		shot("28-exit");
		server(server -> player(server).teleportTo(Rooms.EXIT.x, Rooms.EXIT.y, Rooms.EXIT.z));
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.LOBBY, 400, "never went home");
		context.waitTicks(20);
		server(server -> {
			check(hero(server).boons().isEmpty(), "run upgrades should be gone in town");
			long loot = java.util.stream.IntStream.range(0, player(server).getInventory().getContainerSize()).mapToObj(player(server).getInventory()::getItem)
					.filter(stack -> net.sean.dungeonmod.Gear.isGear(stack) && net.sean.dungeonmod.Gear.rarity(stack) != net.sean.dungeonmod.Rarity.COMMON).count();
			check(loot >= 2, "the boss gives two good items, and only " + loot + " came home");
			check(Hero.unlocked(player(server)) == 2, "floor 2 didn't unlock");
			check(Hero.coins(player(server)) >= 200, "the boss should pay well");
		});
	}

	private int chests, crates;

	/** Opens and smashes everything in the rooms so far. */
	private void breakThings() {
		server(server -> {
			ServerPlayer player = player(server);
			for (net.minecraft.core.BlockPos pos : List.copyOf(net.sean.dungeonmod.Crates.chests())) {
				check(net.sean.dungeonmod.Crates.open(player, pos), "the chest wouldn't open");
				check(!net.sean.dungeonmod.Crates.open(player, pos), "a chest only opens once");
				chests++;
			}
		});
		List<net.minecraft.core.BlockPos> here = ask(server -> List.copyOf(net.sean.dungeonmod.Crates.crates())); // more show up as doors open
		for (int i = 0; i < 3; i++) {
			server(server -> here.forEach(pos -> {
				net.sean.dungeonmod.Crates.hit(player(server), pos);
				crates++;
			}));
			context.waitTicks(3);
		}
		if (chests > 0 && !chestShot) {
			chestShot = true;
			shot("17-chest");
		}
		check(ask(server -> here.stream().noneMatch(net.sean.dungeonmod.Crates.crates()::contains)), "three hits should break a crate");
	}

	private boolean chestShot;

	protected void skills() {
		server(server -> hero(server).gainXp(6000));
		context.waitTicks(4);
		shot("29-level-up");
		int points = ask(server -> SkillTree.points(hero(server).heroClass(), hero(server).progress.track()));
		context.setScreen(SkillScreen::new);
		context.waitTicks(5);
		// Buy the first one with a real click.
		double[] middle = context.computeOnClient(client -> SkillScreen.whereIs("might"));
		middle = new double[] {middle[0] * scale(), middle[1] * scale()};
		context.getInput().setCursorPos(middle[0], middle[1]);
		context.waitTicks(1);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(4);
		check(ask(server -> SkillTree.points(hero(server).heroClass(), hero(server).progress.track())) == points - 1, "clicking a skill didn't buy it");
		server(server -> {
			Hero hero = hero(server);
			hero.learn("endless"); // not reachable yet
			check(hero.progress.track().nodes.size() == 1, "skipped ahead in the tree");
			hero.learn("wide_arcs");
			hero.learn("throwing");
			hero.learn("blood_hunger");
			hero.learn("leech");
			hero.learn("endless");
			check(hero.equipped(Slot.ABILITY_1).id().equals("axe_throw"), "a new ability should go in its slot");
			check(hero.equipped(Slot.ULTIMATE).id().equals("endless_rage"), "a new ultimate should go in its slot");
			hero.equip("red_cyclone");
			check(hero.equipped(Slot.ABILITY_1).id().equals("red_cyclone"), "couldn't switch back");
			hero.equip("axe_throw");
		});
		context.waitTicks(8);
		shot("30-skill-tree");
		double[] throwing = context.computeOnClient(client -> SkillScreen.whereIs("throwing"));
		context.getInput().setCursorPos(throwing[0] * scale(), throwing[1] * scale());
		context.waitTicks(3);
		shot("31-skill-tooltip");
		context.setScreen(() -> null);
	}

	/** Every ability of every class, on something that can take it. */
	protected void classes() {
		server(server -> server.getPlayerList().getPlayers().forEach(p -> p.teleportTo(0.5, 65, 14)));
		context.getInput().lookAt(180, 5);
		for (HeroClass hero : HeroClass.values()) {
			server(server -> {
				hero(server).become(hero);
				hero(server).gainXp(20000);
			});
			context.waitTicks(3);
			server(server -> { // take out this class's weapon
				var inventory = player(server).getInventory();
				for (int i = 0; i < 36; i++) { // in the backpack when there's loot in the way
					if (inventory.getItem(i).is(weapon(hero))) {
						int slot = i < 9 ? i : 0;
						ItemStack there = inventory.getItem(slot);
						inventory.setItem(slot, inventory.getItem(i));
						if (slot != i) {
							inventory.setItem(i, there);
						}
						inventory.setSelectedSlot(slot);
						player(server).connection.send(new net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket(slot));
						return;
					}
				}
				throw new AssertionError("no weapon for " + hero);
			});
			for (Slot slot : HeroClass.CHOICES) {
				List<String> all = ask(server -> SkillTree.of(hero).stream().filter(node -> node.slot() == slot).map(SkillTree.Node::ability)
						.filter(id -> Abilities.school(id) == null).toList()); // SpellTest has the spells
				List<String> names = new java.util.ArrayList<>(List.of(hero.starting(slot)));
				names.addAll(all);
				for (String name : names) {
					Mob dummy = ask(server -> dummy(server));
					float full = dummy.getHealth();
					server(server -> {
						Hero one = hero(server);
						one.player.setHealth(one.player.getMaxHealth());
						one.progress.track().nodes.put(SkillTree.of(hero).stream().filter(node -> name.equals(node.ability())).map(SkillTree.Node::id).findFirst().orElse("none"), 1);
						one.equip(name);
						one.recharge();
						check(one.equipped(slot).id().equals(name), "couldn't equip " + name);
						one.press(slot);
					});
					if (Abilities.get(name).aim() != null || Set.of("terminal_incision", "skybreaker").contains(name)) { // these wait for a click
						context.waitTicks(Abilities.get(name).aim() == null ? 12 : 5);
						press(Slot.PRIMARY);
					}
					context.waitTicks(12);
					shot("40-" + hero.id() + "-" + name);
					context.waitTicks(Set.of("terminal_incision", "thousandfold_assault", "iron_bastion", "power_absorption", "defiant_counter", "razor_ward", "seismic_rupture").contains(name) ? 110 : 60); // those take longer
					Ability ability = Abilities.get(name);
					boolean hurts = !Set.of("arcane_shield", "blink", "backstep", "dead_calm", "endless_rage", "blood_rage", "empower", "flashstep", "updraft", "rewind", "velocity_vault", "power_absorption", "landfall", "skybreaker", "calibrated_severance", "defiant_counter", "unbreakable", "guardians_wall", "challenge", "rally", "intercept").contains(name);
					server(server -> {
						check(!hurts || dummy.getHealth() < full, ability.name() + " did no damage");
						dummy.discard();
						player(server).teleportTo(0.5, 65, 14);
						player(server).getInventory();
					});
					context.waitTicks(3);
					context.getInput().lookAt(180, 5);
				}
			}
			// Left and right click with its weapon.
			Mob dummy = ask(server -> dummy(server));
			float full = dummy.getHealth();
			server(server -> hero(server).recharge());
			press(Slot.PRIMARY);
			context.waitTicks(6);
			shot("41-" + hero.id() + "-primary");
			context.waitTicks(10);
			check(ask(server -> dummy.getHealth()) < full, hero + "'s left click did no damage");
			check((ask(server -> hero(server).equipped(Slot.SECONDARY)) != null) == (hero != HeroClass.MAGE), hero + "'s starter weapon has the wrong right click");
			server(server -> dummy.discard());
			server(server -> player(server).teleportTo(0.5, 65, 14));
		}
		server(server -> {
			hero(server).become(HeroClass.MAGE);
			check(hero(server).level() > 5, "each class should keep its own level");
			hero(server).become(HeroClass.BERSERKER);
			hero(server).resetSkills();
			check(hero(server).progress.track().nodes.isEmpty(), "reset didn't");
			player(server).getInventory().setItem(0, new ItemStack(ModItems.BERSERKER_AXE));
			player(server).getInventory().setSelectedSlot(0);
			player(server).connection.send(new net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket(0));
		});
		context.waitTicks(10);
	}

	/** The numbers, in the real game. */
	protected void rules() {
		server(server -> {
			ServerPlayer player = player(server);
			Hero hero = hero(server);
			// Defense
			player.setHealth(player.getMaxHealth());
			player.damageCooldownTime = 0;
			Mob dummy = dummy(server);
			float before = player.getHealth(), defense = hero.stats().get(Stat.DEFENSE);
			Combat.strike(dummy, player, 50);
			float lost = (before - player.getHealth()) * Formulas.SHOWN, expected = Formulas.afterDefense(50, defense);
			check(defense > 50 && Math.abs(lost - expected) < 1, "Defense: lost " + lost + ", expected " + expected);
			// Shields go first
			player.damageCooldownTime = 0;
			player.setHealth(player.getMaxHealth());
			hero.shield(100, 100);
			Combat.strike(dummy, player, 50);
			check(player.getHealth() == player.getMaxHealth(), "the shield let something through");
			// Heavenblessed
			hero.progress.upgrades.put(Stat.HEAVENBLESSED.id(), 100F);
			hero.save();
			check(hero.stats().get(Stat.HEAVENBLESSED) == Stat.HEAVENBLESSED.cap, "the cap doesn't hold");
			boolean saved = false;
			for (int i = 0; i < 300 && !saved; i++) {
				saved = hero.refuseDeath();
			}
			check(saved && Math.abs(player.getHealth() - player.getMaxHealth() / 3) < 0.1, "Heavenblessed should leave a third");
			check(!hero.refuseDeath(), "Heavenblessed should rest");
			hero.progress.upgrades.clear();
			hero.save();
			// Chill turns into a freeze
			for (int i = 0; i < 5; i++) {
				Status.put(dummy, Status.CHILL, 40, 1, 0, hero);
			}
			check(Status.has(dummy, Status.FREEZE) && dummy.isNoAi(), "five chills should freeze");
			dummy.discard();
			// Riches always add up
			for (int amount : new int[] {1, 4, 23, 77, 250, 999, 12345}) {
				check(Riches.split(amount, player.getRandom()).stream().mapToInt(Riches.Piece::worth).sum() == amount, "riches lost some of " + amount);
			}
			// Rewards are three different ones this class can use
			for (int i = 0; i < 200; i++) {
				List<Boon> offer = Boon.offer(hero, i % 2 == 0, player.getRandom());
				check(offer.stream().distinct().count() == 3 && offer.stream().allMatch(b -> b.hero() == null || b.hero() == hero.heroClass()), "bad offer " + offer);
			}
			// Nothing wears out
			for (var item : List.of(ModItems.BERSERKER_CHESTPLATE, Items.WOODEN_SWORD)) {
				ItemStack stack = new ItemStack(item);
				stack.hurtAndBreak(500, player, EquipmentSlot.MAINHAND);
				check(!stack.isEmpty() && stack.getDamageValue() == 0, item + " can still break");
			}
			check(player.getFoodData().getFoodLevel() == 17, "hunger is still moving");
		});
	}

	protected void goingDown() {
		context.runOnClient(client -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new net.sean.dungeonmod.Net.Act("floor", "2")));
		context.waitTicks(5);
		press(Slot.READY);
		context.waitTicks(3);
		context.getInput().pressKey(DungeonModClient.KEYS.get(Slot.READY));
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.FIGHT, 300, "floor 2 didn't start");
		visit();
		context.waitTicks(10);
		int coins = ask(server -> Hero.coins(player(server)));
		server(server -> {
			check(Dungeon.floor() == 2 && Dungeon.layout().floor == 2, "wrong floor");
			player(server).hurtServer(player(server).level(), player(server).damageSources().genericKill(), 100000);
		});
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.LOBBY, 100, "the run kept going");
		context.waitTicks(20);
		shot("61-failed");
		choose();
		server(server -> {
			ServerPlayer player = player(server);
			check(Dungeon.isHere(player) && player.getX() < 100 && !player.isSpectator() && player.getHealth() == player.getMaxHealth() && Hero.coins(player) >= coins,
					"going down didn't bring you home");
		});
	}

	/** The bigger floors, start to finish. */
	protected void deepFloors() {
		server(server -> {
			Hero.unlock(player(server), Layout.FLOORS);
			player(server).getAbilities().invulnerable = true;
		});
		for (int floor : new int[] {3, 5, 7}) {
			int wanted = floor;
			context.runOnClient(client -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new net.sean.dungeonmod.Net.Act("floor", String.valueOf(wanted))));
			context.waitTicks(5);
			press(Slot.READY);
			context.waitTicks(3);
			context.getInput().pressKey(DungeonModClient.KEYS.get(Slot.READY));
			waitFor(server -> Dungeon.phase() == Dungeon.Phase.FIGHT, 300, "floor " + floor + " didn't start");
			check(ask(server -> Dungeon.floor()) == floor, "wrong floor");
			int rooms = 0;
			while (visit()) {
				context.waitTicks(8);
				choose();
				if (rooms == 3) {
					shot("6" + floor + "-floor");
				}
				clear();
				breakThings();
				context.waitTicks(12);
				choose();
				check(rooms++ < 60, "rooms never finish on floor " + floor);
			}
			server(server -> {
				Vec3 at = Rooms.center(Dungeon.layout().boss);
				player(server).teleportTo(at.x, at.y, at.z);
			});
			waitFor(server -> Dungeon.atBoss(), 200, "the portal didn't work on floor " + floor);
			waitFor(server -> !Cutscenes.isPlaying(), 500, "the intro never ended"); // all of it this time
			context.waitTicks(100); // let the boss pick its own attacks
			shot("6" + floor + "-boss");
			clear();
			waitFor(server -> Dungeon.phase() == Dungeon.Phase.CLEARED, 200, "the boss didn't count on floor " + floor);
			context.waitTicks(70);
			choose();
			waitFor(server -> Dungeon.phase() == Dungeon.Phase.LOBBY, 500, "never went home from floor " + floor);
			context.waitTicks(20);
		}
		System.out.println("OPENED " + chests + " chests, crate hits " + crates);
		check(chests > 0 && crates > 0, "no chests or crates on four floors");
		server(server -> player(server).getAbilities().invulnerable = false);
	}

	protected void pictures() {
		context.setScreen(() -> new net.minecraft.client.gui.screens.options.controls.KeyBindsScreen(null, Minecraft.getInstance().options));
		context.waitTicks(5);
		for (int i = 0; i < 60; i++) {
			context.getInput().scroll(-3);
		}
		context.waitTicks(5);
		shot("50-controls");
		context.setScreen(() -> null);
		server(server -> player(server).setGameMode(GameType.CREATIVE));
		context.waitTicks(5);
		context.getInput().pressKey(options -> options.keyInventory);
		context.waitTicks(5);
		context.runOnClient(client -> {
			if (client.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen screen) {
				screen.setSelectedTab(BuiltInRegistries.CREATIVE_MODE_TAB.getValue(DungeonMod.id("dungeon")));
			}
		});
		double[] at = context.computeOnClient(client -> new double[] {scaleOf(client), client.gui.screen().width, client.gui.screen().height});
		context.getInput().setCursorPos(((at[1] - 195) / 2 + 18) * at[0], ((at[2] - 136) / 2 + 26) * at[0]);
		context.waitTicks(5);
		shot("51-creative-tab");
		context.setScreen(() -> null);
	}

	// ---- Helpers ----

	protected interface Ask<T> {
		T from(MinecraftServer server);
	}

	protected void server(java.util.function.Consumer<MinecraftServer> action) {
		world.getServer().runOnServer(action::accept);
	}

	protected <T> T ask(Ask<T> question) {
		return world.getServer().computeOnServer(question::from);
	}

	protected void waitFor(java.util.function.Predicate<MinecraftServer> done, int ticks, String problem) {
		for (int i = 0; i < ticks; i++) {
			if (ask(done::test)) {
				return;
			}
			context.waitTick();
		}
		shot("99-stuck");
		throw new AssertionError(problem);
	}

	protected static void check(boolean good, String problem) {
		if (!good) {
			throw new AssertionError(problem);
		}
	}

	protected void shot(String name) {
		context.takeScreenshot(name);
	}

	protected void shots(Slot slot, String name, int... waits) {
		press(slot);
		for (int i = 0; i < waits.length; i++) {
			context.waitTicks(waits[i]);
			shot(name + "-" + (i + 1));
		}
	}

	protected void camera(CameraType type) {
		context.runOnClient(client -> client.options.setCameraType(type));
		context.waitTicks(5);
	}

	protected static double scaleOf(Minecraft client) {
		return client.getWindow().getWidth() / (double) client.getWindow().getGuiScaledWidth();
	}

	protected double scale() {
		return context.computeOnClient(PlaythroughTest::scaleOf);
	}

	protected void press(Slot slot) {
		// Real mouse buttons, so a wrong default can't slip through.
		if (slot == Slot.PRIMARY || slot == Slot.SECONDARY) {
			context.getInput().pressMouse(slot == Slot.PRIMARY ? InputConstants.MOUSE_BUTTON_LEFT : InputConstants.MOUSE_BUTTON_RIGHT);
		} else {
			context.getInput().pressKey(DungeonModClient.KEYS.get(slot));
		}
	}

	/** Takes the first upgrade if one is on offer. */
	protected void choose() {
		for (int i = 0; i < 5 && ask(server -> hero(server).offered() != null); i++) {
			server(server -> hero(server).choose(hero(server).offered().getFirst().id()));
			context.waitTicks(8);
		}
		context.runOnClient(client -> {
			if (client.gui.screen() instanceof ChoiceScreen || client.gui.screen() instanceof net.sean.dungeonmod.client.ResultsScreen) {
				client.gui.setScreen(null);
			}
		});
	}

	protected void attack(String name, Attack attack, int wait) {
		server(server -> {
			ServerPlayer player = player(server);
			player.setHealth(player.getMaxHealth());
			Vec3 at = Rooms.ARENA;
			Dungeon.boss().teleportTo(at.x, at.y, at.z);
			player.teleportTo(at.x, at.y, at.z - 6);
			Brain.of(Dungeon.boss()).start(attack);
		});
		context.getInput().lookAt(0, 28);
		context.waitTicks(wait);
		shot(name);
		context.waitTicks(45);
	}

	/** Steps into a room that's been found but not entered. Returns false when there are none left. */
	protected boolean visit() {
		boolean went = ask(server -> {
			Layout layout = Dungeon.layout();
			for (Layout.Door door : layout.doors) {
				if (door.boss() || !Dungeon.isOpen(door)) {
					continue;
				}
				for (int id : new int[] {door.from(), door.to()}) {
					if (Dungeon.state(id) == Dungeon.SEEN) {
						Vec3 spot = Rooms.center(id == door.from() ? door.cell() : door.next()).add(0, 0, -4);
						player(server).setHealth(player(server).getMaxHealth());
						player(server).teleportTo(spot.x, spot.y, spot.z);
						return true;
					}
				}
			}
			return false;
		});
		context.waitTicks(3);
		return went;
	}

	/** Beats every mob in the room you're in until it counts as cleared, or everything at the boss. */
	protected void clear() {
		for (int i = 0; i < 250; i++) {
			boolean done = ask(server -> {
				if (Dungeon.phase() != Dungeon.Phase.FIGHT) {
					return true;
				}
				int here = Dungeon.atBoss() ? -1 : Rooms.roomAt(Dungeon.layout(), player(server).position());
				for (Mob mob : List.copyOf(Dungeon.mobs())) {
					if (mob.isAlive() && (Dungeon.atBoss() || Rooms.roomAt(Dungeon.layout(), mob.position()) == here)) {
						mob.hurtServer(player(server).level(), mob.damageSources().genericKill(), 100000);
					}
				}
				if (!Dungeon.atBoss()) { // something may have thrown us out of the way
					player(server).setHealth(player(server).getMaxHealth());
				}
				return !Dungeon.atBoss() && (here < 0 || Dungeon.state(here) == Dungeon.DONE);
			});
			if (done) {
				return;
			}
			context.waitTicks(4);
		}
		check(false, "that room never got cleared");
	}

	protected static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	protected static Hero hero(MinecraftServer server) {
		return Hero.of(player(server));
	}

	protected static net.minecraft.world.item.Item weapon(HeroClass hero) {
		return switch (hero) {
			case BERSERKER -> ModItems.BERSERKER_AXE;
			case MAGE -> ModItems.TRAINING_STAFF;
			case MARKSMAN -> ModItems.TRAINING_BOW;
		};
	}

	/** A zombie that can take a beating, a few blocks north of the player. */
	protected static Mob dummy(MinecraftServer server) {
		ServerPlayer player = player(server);
		Mob mob = EntityTypes.ZOMBIE.create(player.level(), EntitySpawnReason.TRIGGERED);
		mob.snapTo(player.getX(), player.getY(), player.getZ() - 2.6, 0, 0);
		mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
		mob.setHealth(1000);
		mob.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
		mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); // or the sun gets it
		player.level().addFreshEntity(mob);
		return mob;
	}
}
