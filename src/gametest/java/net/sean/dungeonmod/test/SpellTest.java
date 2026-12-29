package net.sean.dungeonmod.test;

import java.util.List;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Ability;
import net.sean.dungeonmod.Archetype;
import net.sean.dungeonmod.Bolt;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Foe;
import net.sean.dungeonmod.Formulas;
import net.sean.dungeonmod.Downed;
import net.sean.dungeonmod.Gear;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.Magic;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.SkillTree;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.Status;
import net.sean.dungeonmod.client.AbilityScreen;
import net.sean.dungeonmod.client.SkillScreen;
import net.sean.dungeonmod.client.SpellView;

/** All 44 of the mage's spells: that each one shows up, hurts who it should, and does what its description says. */
@SuppressWarnings("UnstableApiUsage")
public class SpellTest extends SystemsTest {
	private static final List<Item> WANDS = List.of(ModItems.KINDLEWICK, ModItems.SPROUTSPINDLE, ModItems.DUSKHOOK, ModItems.SCRIVENER, ModItems.TANGLESPARK, ModItems.MOONWEIGHT, ModItems.SKIPSTONE, ModItems.NULLNEEDLE);
	/** Which one, and the moments worth a picture. */
	private static final String[] SPELLS = {"flame-dance 1.3 2.2", "salamander 1.6 2.8", "firebird 1.5 3.2 3.95", "koi-pond 1.2 2.2", "frostbloom 1.2 2.2", "high-tide 1.8 3.4", "white-silence 1.8 4.2",
			"swarm-song 1.0 2.2", "ember-dandelion 0.7 2.2", "heartwood 2.6 3.2 4.6", "puppet-strings 1.3 2.2", "long-night 1.6 3.4 3.85", "runewheel 1.4 2.75", "grand-seal 2.4 4.45",
			"thunderhead 1.9 3.2", "eye-of-the-storm 2.6 4.55", "fall-up 1.6 2.95", "worldpull 2.6 4.65", "echoes 1.6 3.4", "twelve-strikes 2.6 4.7", "constellation 1.6 2.65",
			"pocket-galaxy 2.6 4.6", "missing-pieces 1.2 2.1", "broken-sky 2.2 4.0 5.8", "heartbeat 1.0 2.5", "red-harvest 1.9 4.6 6.0", "bubblecatch 1.6 3.0", "rootsnare 1.2 2.25",
			"candle-thief 1.4 2.3", "second-hand 1.0 1.8", "siphon 0.8 2.0"};

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			this.world = world;
			world.getServer().waitFor(server -> !server.getPlayerList().getPlayers().isEmpty() && Dungeon.isHere(player(server)), 400);
			context.waitTicks(80);
			camera(CameraType.THIRD_PERSON_BACK);
			server(server -> {
				for (int slice = 0; slice < Rooms.ARENA_SLICES; slice++) {
					Rooms.buildArena(player(server).level(), slice);
				}
				player(server).teleportTo(PIT.x, PIT.y, PIT.z);
				hero(server).become(HeroClass.MAGE);
			});
			context.waitTicks(60);
			step("menus", this::menus);
			for (int i = 0; i < WANDS.size(); i++) {
				int each = i;
				step("left click of " + new ItemStack(WANDS.get(i)).getHoverName().getString(), () -> basic(each));
			}
			for (int i = 0; i < SPELLS.length; i++) {
				int each = i;
				step(SPELLS[i].split(" ")[0], () -> spell(each));
			}
			step("loose pages", this::pages);
			step("stray spark", this::spark);
			step("toadstool hop", this::hop);
			step("nightstep", this::nightstep);
			step("ward", this::ward);
			step("healing", this::healing);
			step("own eyes", this::eyes);
			step("right click costs no mana and waits", this::cost);
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	private float lost(Mob mob) {
		return ask(server -> (5000 - mob.getHealth()) * Formulas.SHOWN);
	}

	private void wield(Item item, String rarity) {
		hold(item);
		server(server -> {
			player(server).getMainHandItem().set(Gear.RARITY, rarity);
			hero(server).recharge();
		});
	}

	private void menus() {
		hold(ModItems.KINDLEWICK);
		server(server -> {
			hero(server).progress.track().nodes.put("spellcraft", 1);
			hero(server).progress.track().nodes.put("flame-dance", 1);
			hero(server).progress.track().nodes.put("koi-pond", 1);
			hero(server).progress.track().nodes.put("firebird", 1);
			hero(server).save();
			for (SkillTree.Node node : SkillTree.of(HeroClass.MAGE)) {
				if (node.isAbility() && Abilities.school(node.ability()) != null) {
					check(!Abilities.details(node.ability()).isEmpty(), node.name() + " doesn't explain itself");
				}
			}
			check(SkillTree.of(HeroClass.MAGE).stream().filter(node -> node.isAbility() && Abilities.school(node.ability()) != null).count() == 29, "not all of the spells are in the tree");
		});
		context.waitTicks(4);
		context.setScreen(SkillScreen::new);
		context.waitTicks(4);
		shot("a0-tree");
		context.setScreen(() -> new AbilityScreen(Slot.ABILITY_1));
		context.waitTicks(4);
		int[] at = context.computeOnClient(client -> AbilityScreen.whereIs("koi-pond"));
		double scale = context.computeOnClient(client -> (double) client.getWindow().getGuiScale());
		context.getInput().setCursorPos(at[0] * scale, at[1] * scale);
		context.waitTicks(3);
		shot("a1-abilities");
		context.setScreen(() -> new AbilityScreen(Slot.ULTIMATE));
		context.waitTicks(3);
		shot("a2-ultimates");
		context.setScreen(() -> new AbilityScreen(Slot.SECONDARY));
		context.waitTicks(3);
		shot("a3-weapon");
		context.setScreen(() -> null);
		context.waitTicks(3);
	}

	private void basic(int which) {
		String name = "b" + which;
		wield(WANDS.get(which), which % 2 == 0 ? "rare" : "legendary");
		at(0, -10, 0);
		Mob mob = target(7, 0);
		context.getInput().lookAt(0, 3);
		context.waitTicks(4);
		server(server -> hero(server).press(Slot.PRIMARY));
		context.waitTicks(5);
		shot(name + "-flies");
		context.waitTicks(6);
		shot(name + "-hits");
		context.waitTicks(20);
		check(lost(mob) > 0, "it missed");
		// Right up close, up high, and with nobody there.
		server(server -> mob.snapTo(player(server).getX(), player(server).getY(), player(server).getZ() + 2, 180, 0));
		float before = lost(mob);
		context.waitTicks(4);
		server(server -> hero(server).press(Slot.PRIMARY));
		context.waitTicks(28);
		check(lost(mob) > before, "it missed from two blocks away");
		server(server -> mob.discard());
		context.getInput().lookAt(0, -10);
		context.waitTicks(3);
		server(server -> hero(server).press(Slot.PRIMARY));
		context.waitTicks(9);
		shot(name + "-nobody");
		context.waitTicks(30);
	}

	private void spell(int which) {
		String[] parts = SPELLS[which].split(" ");
		String id = parts[0], name = String.format("c%02d-%s-", which, id);
		Ability ability = Abilities.get(id);
		wield(ModItems.TRAINING_STAFF, ability.ultimate() || which % 3 == 0 ? "legendary" : which % 3 == 1 ? "rare" : "epic");
		at(0, -11, 0);
		Mob[] mobs = {target(8.5, 0), target(9.5, 1.8), target(10, -1.9), target(7.2, 1.2)};
		context.getInput().lookAt(0, 10);
		context.waitTicks(5);
		server(server -> ability.cast().accept(hero(server)));
		double now = 0;
		long worst = 0;
		int most = 0;
		for (int i = 1; i < parts.length; i++) {
			double then = Double.parseDouble(parts[i]);
			context.waitTicks((int) Math.round((then - now) * 20));
			now = then;
			most = Math.max(most, context.computeOnClient(client -> SpellView.pieces));
			worst = Math.max(worst, context.computeOnClient(client -> SpellView.took));
			shot(name + i);
		}
		check(most > 10, "there was nothing to see");
		context.waitTicks((int) ((7 - Math.min(6.5, now)) * 20) / (ability.ultimate() ? 1 : 2));
		int hurt = 0;
		float all = 0;
		for (Mob mob : mobs) {
			hurt += lost(mob) > 0 ? 1 : 0;
			all += lost(mob);
		}
		System.out.printf("POWER %s: hurt %d of 4, %.0f in all, %d faces, %.1f ms%n", id, hurt, all, most, worst / 1.0E6);
		check(hurt >= 2, "it only hurt " + hurt + " of 4");
		server(server -> {
			for (Mob mob : mobs) {
				check(!mob.isInvisible() && !mob.isPermanentlyInvulnerable(), "someone is still gone");
				check(mob.level().noCollision(mob), "someone is stuck in a wall");
			}
		});
	}

	private void pages() {
		wield(ModItems.SCRIVENER, "epic");
		at(0, -12, 0);
		Mob near = target(4, 0.3), far = target(12, -0.4), beside = target(6, 4);
		context.getInput().lookAt(0, 5);
		context.waitTicks(4);
		server(server -> Abilities.get("loose-pages").cast().accept(hero(server)));
		context.waitTicks(16);
		shot("d0-pages");
		float once = lost(near);
		check(once > 0, "the bird missed");
		context.waitTicks(14);
		shot("d1-runes");
		context.waitTicks(20);
		check(lost(near) > once * 1.8 && lost(far) > 0 && lost(beside) == 0, "near " + lost(near) + ", far " + lost(far) + ", beside " + lost(beside));
	}

	private void spark() {
		wield(ModItems.TANGLESPARK, "legendary");
		at(0, -8, 0);
		server(server -> {
			for (int x = -3; x <= 3; x++) {
				for (int y = 0; y < 3; y++) {
					player(server).level().setBlock(BlockPos.containing(PIT.x + x, PIT.y + y, PIT.z - 1), Blocks.STONE.defaultBlockState(), 3);
				}
			}
		});
		Mob mob = target(4, 0);
		context.getInput().lookAt(0, 0);
		context.waitTicks(4);
		server(server -> Abilities.get("stray-spark").cast().accept(hero(server)));
		context.waitTicks(22);
		shot("d2-spark");
		context.waitTicks(20);
		shot("d3-spark-back");
		context.waitTicks(80);
		check(lost(mob) > 0, "it went past");
		float back = lost(mob);
		System.out.println("POWER stray-spark: " + back);
		server(server -> {
			for (int x = -3; x <= 3; x++) {
				for (int y = 0; y < 3; y++) {
					player(server).level().setBlock(BlockPos.containing(PIT.x + x, PIT.y + y, PIT.z - 1), Blocks.AIR.defaultBlockState(), 3);
				}
			}
		});
	}

	private void hop() {
		wield(ModItems.TRAINING_STAFF, "rare");
		at(0, -12, 0);
		Vec3 from = ask(server -> player(server).position());
		server(server -> Abilities.get("toadstool-hop").cast().accept(hero(server)));
		context.waitTicks(8);
		shot("d4-toadstool");
		context.waitTicks(10);
		double high = ask(server -> player(server).getY() - PIT.y);
		shot("d5-flying");
		context.waitTicks(40);
		double far = ask(server -> player(server).position().subtract(from).horizontalDistance());
		System.out.println("POWER toadstool: " + far + " far, " + high + " high");
		check(far > 6 && far < 16, "it went " + far + " blocks");
		check(high > 1.5, "only " + high + " high");
		check(ask(server -> player(server).getHealth() >= player(server).getMaxHealth() - 0.1), "landing hurt");
	}

	private void nightstep() {
		wield(ModItems.TRAINING_STAFF, "legendary");
		at(0, -10, 0);
		Foe foe = foe(Archetype.BRUISER, 0, -4);
		context.getInput().lookAt(0, 12);
		context.waitTicks(4);
		Vec3 from = ask(server -> player(server).position());
		server(server -> Abilities.get("nightstep").cast().accept(hero(server)));
		context.waitTicks(18);
		shot("d6-under");
		check(ask(server -> Magic.copies()) == 1, "no copy");
		check(ask(server -> player(server).isInvisible()), "you can still see them");
		context.waitTicks(22);
		shot("d7-behind");
		check(ask(server -> player(server).position().distanceTo(from)) > 4, "they didn't get anywhere");
		check(!ask(server -> player(server).isInvisible()), "they're still invisible");
		context.waitTicks(30);
		check(ask(server -> Magic.copies()) == 0, "the copy is still there");
		System.out.println("POWER nightstep: copy did " + ask(server -> foe.mob.getMaxHealth() - foe.mob.getHealth()));
		server(server -> foe.mob.discard());
	}

	private void ward() {
		wield(ModItems.TRAINING_STAFF, "rare");
		at(0, -10, 0);
		Mob archer = target(9, 0);
		context.getInput().lookAt(0, 0);
		context.waitTicks(4);
		server(server -> Abilities.get("ward").cast().accept(hero(server)));
		context.waitTicks(14);
		boolean[] reached = {false};
		for (int i = 0; i < 4; i++) {
			server(server -> Bolt.from(archer).speed(0.8).size(0.3).range(30).onHit((who, far) -> reached[0] = true).fire(player(server).getEyePosition().subtract(archer.getEyePosition())));
			context.waitTicks(8);
			if (i == 1) {
				shot("d8-ward");
			}
		}
		context.waitTicks(4);
		check(!reached[0], "a shot got through");
		context.waitTicks(50);
		server(server -> Bolt.from(archer).speed(0.8).size(0.3).range(30).onHit((who, far) -> reached[0] = true).fire(player(server).getEyePosition().subtract(archer.getEyePosition())));
		context.waitTicks(14);
		check(reached[0], "it should be gone by now");
	}

	private void eyes() {
		camera(CameraType.FIRST_PERSON);
		for (String id : new String[] {"red-harvest", "worldpull", "flame-dance", "heartwood"}) {
			wield(ModItems.TRAINING_STAFF, "epic");
			at(0, -10, 0);
			context.getInput().lookAt(0, 12);
			target(4, 0);
			server(server -> Abilities.get(id).cast().accept(hero(server)));
			for (int i = 1; i <= 4; i++) {
				context.waitTicks(28);
				shot("e-" + id + "-" + i);
			}
		}
		camera(CameraType.THIRD_PERSON_BACK);
	}

	private void healing() {
		wield(ModItems.TRAINING_STAFF, "rare");
		at(0, -10, 0);
		context.getInput().lookAt(0, 60);
		for (String id : new String[] {"koi-pond", "ember-dandelion", "heartwood"}) {
			server(server -> player(server).setHealth(4));
			context.waitTicks(4);
			context.getInput().lookAt(0, 20);
			context.waitTicks(4);
			server(server -> Abilities.get(id).cast().accept(hero(server)));
			for (int i = 0; i < 12; i++) { // walk into it
				context.waitTicks(2);
			}
			server(server -> player(server).teleportTo(player(server).getX(), PIT.y, PIT.z - 10 + (id.equals("heartwood") ? 8 : 5)));
			for (int i = 0; i < 7; i++) {
				context.waitTicks(8);
				System.out.println("POWER " + id + " " + ask(server -> player(server).getHealth() + " " + player(server).position().subtract(PIT) + " " + player(server).isAlive() + " " + Downed.is(player(server))));
			}
			float now = ask(server -> player(server).getHealth());
			check(now > 7, id + " only healed to " + now);
			at(0, -10, 0);
			context.waitTicks(60);
		}
	}

	private void cost() {
		wield(ModItems.NULLNEEDLE, "rare");
		at(0, -10, 0);
		Mob mob = target(7, 0);
		context.getInput().lookAt(0, 8);
		context.waitTicks(4);
		server(server -> player(server).setHealth(6));
		float mana = ask(server -> hero(server).mana()), health = 6;
		context.getInput().pressMouse(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTicks(8);
		check(ask(server -> hero(server).mana()) >= mana, "abilities cost no mana for now");
		check(ask(server -> hero(server).cooldownLeft(Abilities.get("siphon"))) > 60, "it has no cooldown");
		context.waitTicks(50);
		check(lost(mob) > 0 && ask(server -> player(server).getHealth()) > health, "it should heal from what it takes");
		check(ask(server -> !Status.isHelpless(player(server))), "");
	}
}
