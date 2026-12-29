package net.sean.dungeonmod.test;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Assassin;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.SkillTree;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.client.AbilityScreen;
import net.sean.dungeonmod.client.Gusts;
import net.sean.dungeonmod.client.SkillScreen;

/** The Berserker's speedster: the branch, Velocity, and every ability in its normal and its full Velocity version. */
@SuppressWarnings("UnstableApiUsage")
public class AssassinTest extends SystemsTest {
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
			});
			context.waitTicks(60);
			step("tree", this::tree);
			step("velocity", this::velocity);
			step("flashstep", this::flashstep);
			step("flashstep around someone", this::bend);
			step("flashstep at a wall", this::wall);
			step("ricochet", this::ricochet);
			step("dead stop", this::deadStop);
			step("eyewall", this::eyewall);
			step("first person", this::eyes);
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	// ---- Helpers ----

	/** Ready to go: daggers out, this ability on its button, and this much Velocity. */
	protected void ready(String ability, Slot slot, float velocity) {
		hold(ModItems.DAGGER);
		server(server -> {
			calm(server);
			player(server).setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.DAGGER));
			hero(server).equip(slot.name() + ":" + ability);
		});
		at(0, -10, 0);
		context.getInput().lookAt(0, 8);
		context.waitTicks(4);
		check(ask(server -> hero(server).equipped(slot).id()).equals(ability), ability + " isn't on its button");
		server(server -> hero(server).assassin.set(velocity));
		context.waitTicks(1);
	}

	protected Vec3 where() {
		return ask(server -> player(server).position());
	}

	protected float lost(Mob mob) {
		return ask(server -> 5000 - mob.getHealth());
	}

	protected boolean isUp(String ability) {
		return ask(server -> hero(server).cooldownLeft(Abilities.get(ability)) <= 0);
	}

	/** Press, then the left click that picks whoever is in the middle. */
	protected void pick(Slot slot) {
		press(slot);
		context.waitTicks(4);
		press(Slot.PRIMARY);
	}

	// ---- The branch ----

	protected void tree() {
		hold(ModItems.DAGGER);
		server(server -> {
			hero(server).become(HeroClass.BERSERKER);
			hero(server).gainXp(60000);
			hero(server).learn(Assassin.FLASHSTEP);
			check(hero(server).progress.track().nodes.isEmpty(), "Flashstep needs the branch first");
			for (String id : new String[] {"might", Assassin.PATH}) {
				hero(server).learn(id);
			}
			hero(server).learn(Assassin.VELOCITY);
			check(!hero(server).progress.track().nodes.containsKey(Assassin.VELOCITY), "Velocity needs one of the early three");
			for (SkillTree.Node node : SkillTree.of(HeroClass.BERSERKER)) {
				if (node.x() > 4) {
					hero(server).learn(node.id());
				}
			}
			for (SkillTree.Node node : SkillTree.of(HeroClass.BERSERKER)) { // again, for the ones whose way in came later in the list
				if (node.x() > 4) {
					hero(server).learn(node.id());
				}
			}
			for (SkillTree.Node node : SkillTree.of(HeroClass.BERSERKER)) {
				check(node.x() < 4 || hero(server).progress.track().rank(node) == 1, node.id() + " can't be learned");
			}
		});
		context.waitTicks(10);
		context.setScreen(SkillScreen::new);
		context.waitTicks(5);
		double[] spot = context.computeOnClient(client -> SkillScreen.whereIs(Assassin.VELOCITY));
		context.getInput().setCursorPos(spot[0] * scale(), spot[1] * scale());
		context.waitTicks(3);
		shot("s01-tree");
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(8);
		check(ask(server -> !hero(server).assassin.isLearned()), "a click should switch Velocity off");
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(8);
		check(ask(server -> hero(server).assassin.isLearned()), "and another one back on");
		context.setScreen(AbilityScreen::new);
		context.waitTicks(5);
		shot("s02-abilities");
		context.setScreen(() -> null);
	}

	private void velocity() {
		ready(Assassin.FLASHSTEP, Slot.ABILITY_1, 0);
		at(0, -10.5, 0);
		context.getInput().holdKey(options -> options.keyUp);
		context.waitTicks(40);
		float two = ask(server -> hero(server).assassin.velocity());
		context.getInput().releaseKey(options -> options.keyUp);
		System.out.println("POWER velocity after 2 s: " + two);
		check(two > 14 && two < 24, "2 seconds of running gave " + two);
		server(server -> hero(server).assassin.set(100));
		context.waitTicks(4);
		shot("s03-bar-full");
		context.waitTicks(16);
		check(ask(server -> hero(server).assassin.velocity()) > 99, "it should hold for a moment");
		context.waitTicks(40);
		float draining = ask(server -> hero(server).assassin.velocity());
		check(draining < 70 && draining > 20, "it should be draining: " + draining);
		context.waitTicks(50);
		check(ask(server -> hero(server).assassin.velocity()) == 0, "it should be empty");
		server(server -> hero(server).assassin.set(100));
		context.waitTicks(8);
		double fast = ask(server -> player(server).getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED));
		server(server -> hero(server).assassin.set(0));
		context.waitTicks(8);
		double slow = ask(server -> player(server).getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED));
		check(fast > slow * 1.2, "a full bar should make them faster: " + fast + " and " + slow);
		// A hit costs 10, and landing one stops the drain.
		Mob mob = target(1.8, 0);
		server(server -> {
			hero(server).assassin.set(90);
			mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1); // the daggers would push it out of reach
			net.sean.dungeonmod.Combat.strike(mob, player(server), 5);
		});
		context.waitTicks(5);
		float after = ask(server -> hero(server).assassin.velocity());
		check(after > 70 && after < 81, "a hit should cost 10, and standing still a little more, left with " + after);
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(80);
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
		check(ask(server -> hero(server).assassin.velocity()) > 75, "hitting should keep it up: " + ask(server -> hero(server).assassin.velocity()));
		// What running at each stage looks like.
		server(server -> mob.discard());
		for (int stage : new int[] {50, 100}) {
			at(0, -11, 0);
			server(server -> hero(server).assassin.set(stage));
			context.getInput().holdKey(options -> options.keyUp);
			context.waitTicks(16);
			shot("s04-run-" + stage);
			context.getInput().releaseKey(options -> options.keyUp);
			context.waitTicks(4);
		}
	}

	// ---- First kit ----

	private void flashstep() {
		for (int velocity : new int[] {0, 100}) {
			ready(Assassin.FLASHSTEP, Slot.ABILITY_1, velocity);
			Vec3 from = where();
			press(Slot.ABILITY_1);
			context.waitTicks(3);
			shot("s05-flashstep-" + velocity);
			context.waitTicks(6);
			double far = where().z - from.z;
			check(far > 5.5 && far < 8.5, "went " + far);
			check(ask(server -> hero(server).cooldownLeft(Abilities.get(Assassin.FLASHSTEP))) == 0, "there should be charges left");
			check(context.computeOnClient(client -> client.player.getDeltaMovement().horizontalDistance()) < 0.1, "they're still sliding");
		}
		// All four in a row, and then none.
		ready(Assassin.FLASHSTEP, Slot.ABILITY_1, 0);
		at(0, -11, 0);
		for (int i = 0; i < 4; i++) {
			context.getInput().lookAt(i * 90, 8);
			context.waitTicks(2);
			Vec3 from = where();
			press(Slot.ABILITY_1);
			context.waitTicks(6);
			check(where().distanceTo(from) > 3, "step " + (i + 1) + " went " + where().distanceTo(from));
		}
		check(!isUp(Assassin.FLASHSTEP), "four steps should use all of it");
		context.waitTicks(64);
		check(isUp(Assassin.FLASHSTEP), "one should be back after 3 seconds");
	}

	private void bend() {
		ready(Assassin.FLASHSTEP, Slot.ABILITY_1, 100);
		Mob mob = target(3.5, 0);
		context.waitTicks(3);
		Vec3 from = where(), stood = ask(server -> mob.position());
		press(Slot.ABILITY_1);
		context.waitTicks(2);
		shot("s06-bend");
		context.waitTicks(6);
		check(where().z - from.z > 5, "it should go around: " + (where().z - from.z));
		check(lost(mob) == 0, "Flashstep does no damage");
		check(ask(server -> mob.position()).distanceTo(stood) > 0.2, "at full Velocity they should be nudged");
	}

	private void wall() {
		ready(Assassin.FLASHSTEP, Slot.ABILITY_1, 0);
		server(server -> {
			BlockPos feet = player(server).blockPosition();
			for (int x = -4; x <= 4; x++) {
				for (int y = 0; y < 4; y++) {
					player(server).level().setBlockAndUpdate(feet.offset(x, y, 1), Blocks.STONE.defaultBlockState());
				}
			}
		});
		context.waitTicks(3);
		Vec3 from = where();
		for (int i = 0; i < 2; i++) {
			press(Slot.ABILITY_1);
			context.waitTicks(8);
		}
		check(where().distanceTo(from) < 1, "it went through a wall");
		context.getInput().lookAt(180, 8);
		context.waitTicks(3);
		for (int i = 0; i < 3; i++) {
			check(isUp(Assassin.FLASHSTEP), "a wall shouldn't cost a charge");
		}
		server(server -> {
			BlockPos feet = BlockPos.containing(from);
			for (int x = -4; x <= 4; x++) {
				for (int y = 0; y < 4; y++) {
					player(server).level().setBlockAndUpdate(feet.offset(x, y, 1), Blocks.AIR.defaultBlockState());
				}
			}
		});
	}

	private void ricochet() {
		for (int velocity : new int[] {0, 100}) {
			ready(Assassin.RICOCHET, Slot.ABILITY_2, velocity);
			Mob one = target(6, 0), two = target(8, 4), three = target(9, -2);
			context.waitTicks(3);
			Vec3 home = where();
			pick(Slot.ABILITY_2);
			context.waitTicks(4);
			shot("s07-ricochet-" + velocity + "-a");
			context.waitTicks(4);
			shot("s07-ricochet-" + velocity + "-b");
			context.waitTicks(16);
			int hit = (lost(one) > 0 ? 1 : 0) + (lost(two) > 0 ? 1 : 0) + (lost(three) > 0 ? 1 : 0);
			check(lost(one) > 0, "the one they picked wasn't hit");
			check(hit == (velocity == 0 ? 2 : 3), "hit " + hit);
			check(where().distanceTo(home) < 0.6, "should be home again, but it's " + where().distanceTo(home) + " away");
			check(!isUp(Assassin.RICOCHET), "no cooldown");
			calmly();
		}
		ready(Assassin.RICOCHET, Slot.ABILITY_2, 0);
		Mob alone = target(6, 0);
		context.waitTicks(3);
		pick(Slot.ABILITY_2);
		context.waitTicks(20);
		System.out.println("POWER ricochet alone: " + lost(alone));
		check(lost(alone) > 0, "alone, it should take both");
	}

	protected void calmly() {
		server(SystemsTest::calm);
		context.waitTicks(3);
	}

	private void deadStop() {
		for (int velocity : new int[] {0, 100}) {
			ready(Assassin.DEAD_STOP, Slot.ABILITY_2, velocity);
			Mob mob = target(7, 0), behind = target(9, 0.8);
			context.waitTicks(3);
			Vec3 stood = ask(server -> mob.position()), other = ask(server -> behind.position());
			pick(Slot.ABILITY_2);
			context.waitTicks(6);
			shot("s08-dead-stop-" + velocity + "-a");
			context.waitTicks(3);
			shot("s08-dead-stop-" + velocity + "-b");
			context.waitTicks(20);
			double thrown = ask(server -> mob.position()).distanceTo(stood), pushed = ask(server -> behind.position()).distanceTo(other);
			System.out.println("POWER dead stop threw " + thrown + " and " + pushed);
			check(lost(mob) > 0, "no damage");
			check(thrown > 4 && thrown < 11, "threw it " + thrown);
			check(pushed > 1, "whoever's behind should move too");
			check(where().z < stood.z, "they should stop in front of it");
			calmly();
		}
	}

	private void eyewall() {
		for (int velocity : new int[] {0, 100}) {
			ready(Assassin.EYEWALL, Slot.ULTIMATE, velocity);
			at(0, 0, 0);
			server(server -> hero(server).assassin.set(velocity));
			Mob one = target(2, 1), two = target(-3, -1), out = target(10.5, 0);
			context.waitTicks(3);
			Vec3 center = where();
			press(Slot.ULTIMATE);
			context.waitTicks(4);
			shot("s09-eyewall-" + velocity + "-a");
			context.waitTicks(26);
			shot("s09-eyewall-" + velocity + "-b");
			double far = where().distanceTo(center);
			check(Math.abs(far - (velocity == 0 ? 5 : 7)) < 1, "running " + far + " blocks out");
			context.waitTicks(25);
			shot("s09-eyewall-" + velocity + "-c");
			context.waitTicks(30);
			System.out.println("POWER eyewall " + velocity + ": " + lost(one) + " and " + lost(two));
			check(lost(one) > 0 && lost(two) > 0, "everyone inside should be hurt");
			check(lost(out) == 0, "outside is safe");
			check(ask(server -> hero(server).ultimate()) < 30, "it shouldn't charge itself: " + ask(server -> hero(server).ultimate()));
			check(where().z - center.z > 3, "they should stop where they're looking");
			shot("s09-eyewall-" + velocity + "-d");
			calmly();
		}
	}

	/** Through their own eyes: running, a dash, and the way out and back for an ultimate. */
	private void eyes() {
		ready(Assassin.FLASHSTEP, Slot.ABILITY_1, 100);
		at(0, -11, 0);
		camera(CameraType.FIRST_PERSON);
		server(server -> hero(server).assassin.set(100));
		context.getInput().holdKey(options -> options.keyUp);
		context.waitTicks(12);
		shot("s10-eyes-run");
		context.getInput().releaseKey(options -> options.keyUp);
		at(0, -10, 0);
		press(Slot.ABILITY_1);
		context.waitTicks(2);
		shot("s10-eyes-step");
		ready(Assassin.EYEWALL, Slot.ULTIMATE, 0);
		at(0, 0, 0);
		target(2, 1);
		context.waitTicks(3);
		press(Slot.ULTIMATE);
		context.waitTicks(20);
		check(context.computeOnClient(client -> !client.options.getCameraType().isFirstPerson()), "the camera should step back");
		context.waitTicks(80);
		check(context.computeOnClient(client -> client.options.getCameraType().isFirstPerson()), "and go back in after");
		camera(CameraType.THIRD_PERSON_BACK);
		context.waitTicks(20);
		System.out.println("POWER gusts left: " + context.computeOnClient(client -> Gusts.count()));
		check(context.computeOnClient(client -> Gusts.count()) < 30, "old wind is still around");
	}
}
