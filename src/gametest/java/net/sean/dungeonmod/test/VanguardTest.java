package net.sean.dungeonmod.test;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Combat;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Formulas;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.SkillTree;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.Stat;
import net.sean.dungeonmod.StatBlock;
import net.sean.dungeonmod.Status;
import net.sean.dungeonmod.Vanguard;
import net.sean.dungeonmod.client.Energy;
import net.sean.dungeonmod.client.Force;
import net.sean.dungeonmod.client.SkillScreen;

/** The Berserker's bruiser: the branch, Defiance, the stored charge, how damage reduction adds up, and the first four abilities. */
@SuppressWarnings("UnstableApiUsage")
public class VanguardTest extends SystemsTest {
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
			step("defiance", this::defiance);
			step("reduction", this::reduction);
			step("groundbreaker", this::groundbreaker);
			step("groundbreaker at an edge", this::edge);
			step("power absorption", this::absorption);
			step("the charge", this::charge);
			step("bulldoze", this::bulldoze);
			step("bulldoze at an edge", this::bulldozeEdge);
			step("iron bastion", this::bastion);
			step("energy", this::energy);
			step("poses", this::poses);
			step("first person", this::eyes);
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	// ---- Helpers ----

	protected void ready(Item weapon, String ability, Slot slot) {
		hold(weapon);
		server(server -> {
			calm(server);
			hero(server).equip(slot.name() + ":" + ability);
		});
		at(0, -10, 0);
		context.getInput().lookAt(0, 8);
		context.waitTicks(4);
		check(ask(server -> hero(server).equipped(slot).id()).equals(ability), ability + " isn't on its button");
	}

	protected Vec3 where() {
		return ask(server -> player(server).position());
	}

	protected float lost(Mob mob) {
		return ask(server -> 5000 - mob.getHealth());
	}

	protected double far(Mob mob) {
		return ask(server -> (double) mob.distanceTo(player(server)));
	}

	/** This part of their full health, after Defense and before anything else. Returns the part they really lost. */
	protected float struck(Mob mob, double part) {
		return ask(server -> {
			var player = player(server);
			player.setHealth(player.getMaxHealth());
			player.damageCooldownTime = 0;
			float defense = hero(server).stats().get(Stat.DEFENSE);
			Combat.strike(mob, player, (float) (player.getMaxHealth() * Formulas.SHOWN * part / Formulas.afterDefense(1, defense)));
			float lost = 1 - player.getHealth() / player.getMaxHealth();
			player.setHealth(player.getMaxHealth());
			return lost;
		});
	}

	private float arms() {
		return context.computeOnClient(client -> Energy.shown(client.player));
	}

	protected void close(String what, double is, double wanted, double off) {
		System.out.println("POWER " + what + ": " + is);
		check(Math.abs(is - wanted) <= off, what + " is " + is + " and should be " + wanted);
	}

	// ---- The branch ----

	private void tree() {
		hold(ModItems.BERSERKER_AXE);
		server(server -> {
			hero(server).become(HeroClass.BERSERKER);
			hero(server).gainXp(60000);
			hero(server).learn("might");
			hero(server).learn(Vanguard.PATH);
			hero(server).learn("assassin");
			check(!hero(server).progress.track().nodes.containsKey("assassin"), "only one path at a time");
			hero(server).learn(Vanguard.DEFIANCE);
			check(!hero(server).progress.track().nodes.containsKey(Vanguard.DEFIANCE), "Defiance needs one of the first three");
			for (int i = 0; i < 2; i++) {
				for (SkillTree.Node node : SkillTree.of(HeroClass.BERSERKER)) {
					if (node.x() < -4) {
						hero(server).learn(node.id());
					}
				}
			}
			for (SkillTree.Node node : SkillTree.of(HeroClass.BERSERKER)) {
				check(node.x() > -4 || hero(server).progress.track().rank(node) == 1, node.id() + " can't be learned");
			}
		});
		context.waitTicks(10);
		context.setScreen(SkillScreen::new);
		context.waitTicks(5);
		double[] spot = context.computeOnClient(client -> SkillScreen.whereIs(Vanguard.DEFIANCE));
		context.getInput().setCursorPos(spot[0] * scale(), spot[1] * scale());
		context.waitTicks(3);
		shot("v01-tree");
	}

	private void defiance() {
		ready(ModItems.BERSERKER_AXE, Vanguard.GROUNDBREAKER, Slot.ABILITY_1);
		Mob one = target(3, 0), two = target(2, 2), three = target(-3, 1), out = target(8.5, 0);
		context.waitTicks(8);
		check(ask(server -> hero(server).vanguard.steps()) == 3, "three enemies gave " + ask(server -> hero(server).vanguard.steps()));
		check(arms() == 0, "Defiance shouldn't light their arms");
		shot("v02-defiance-3");
		for (int i = 0; i < 3; i++) {
			target(-2, i - 1);
		}
		context.waitTicks(8);
		check(ask(server -> hero(server).vanguard.steps()) == 6, "six should be full");
		close("defiance damage", ask(server -> hero(server).vanguard.damage()), 21, 0.01);
		shot("v02-defiance-6");
		float lost = struck(one, 0.4);
		close("lost of 40% with full Defiance", lost, 0.4 * 0.85, 0.01);
		server(server -> player(server).level().getEntitiesOfClass(Mob.class, player(server).getBoundingBox().inflate(20)).forEach(Mob::discard));
		context.waitTicks(30);
		check(ask(server -> hero(server).vanguard.steps()) == 6, "it should hold for 2 seconds");
		context.waitTicks(35);
		int less = ask(server -> hero(server).vanguard.steps());
		check(less == 4 || less == 5, "and then drop one a second, not to " + less);
		server(server -> hero(server).toggle(Vanguard.DEFIANCE));
		context.waitTicks(3);
		check(ask(server -> !hero(server).vanguard.isLearned() && hero(server).vanguard.steps() == 0), "it can be switched off");
		server(server -> hero(server).toggle(Vanguard.DEFIANCE));
		check(three.isRemoved() && two.isRemoved() && out.isRemoved(), "they should be gone");
	}

	/** Everything adds up, and there's a limit. */
	private void reduction() {
		ready(ModItems.BERSERKER_AXE, Vanguard.ABSORPTION, Slot.ABILITY_2);
		Mob mob = target(2.5, 0);
		context.waitTicks(8);
		float each = ask(server -> hero(server).vanguard.guard());
		close("one enemy's guard", each, 2.5, 0.01);
		server(server -> hero(server).buff("test", StatBlock.of(Stat.TOUGHNESS, 40), 400));
		context.waitTicks(2);
		float tough = ask(server -> hero(server).stats().get(Stat.TOUGHNESS));
		close("lost with some Damage Reduction", struck(mob, 0.5), 0.5 * (1 - (tough + each) / 100), 0.01);
		press(Slot.ABILITY_2);
		context.waitTicks(5);
		close("lost with arms up too", struck(mob, 0.5), 0.5 * (1 - Math.min(85, tough + each + 55) / 100), 0.01);
		server(server -> hero(server).buff("test", StatBlock.of(Stat.TOUGHNESS, 75), 400));
		context.waitTicks(2);
		close("lost at the limit of a block", struck(mob, 0.5), 0.5 * 0.15, 0.01);
		press(Slot.ABILITY_2);
		context.waitTicks(5);
		close("lost at the limit without one", struck(mob, 0.5), 0.5 * 0.25, 0.01);
	}

	// ---- Groundbreaker ----

	private void groundbreaker() {
		ready(ModItems.BERSERKER_AXE, Vanguard.GROUNDBREAKER, Slot.ABILITY_1);
		Mob near = target(4, 0), side = target(-3.9, 0), out = target(5.6, 0);
		context.waitTicks(3);
		press(Slot.ABILITY_1);
		context.waitTicks(4);
		shot("v03-stomp-up");
		context.waitTicks(5);
		shot("v03-stomp");
		check(lost(near) > 0 && lost(side) > 0 && lost(out) == 0, "a stomp hits 4.5 blocks around: " + lost(near) + ", " + lost(side) + " and " + lost(out));
		check(ask(server -> Status.has(near, Status.STUN)), "a stomp should throw them off");
		check(context.computeOnClient(client -> Force.count()) > 20, "there should be sparks");
		check(context.computeOnClient(client -> Force.stones()) == 0, "but never stone");
		check(ask(server -> hero(server).cooldownLeft(Abilities.get(Vanguard.GROUNDBREAKER))) > 60, "it has to rest");
		System.out.println("POWER stomp: " + lost(near));

		ready(ModItems.BERSERKER_AXE, Vanguard.GROUNDBREAKER, Slot.ABILITY_1);
		Mob ahead = target(11, 0);
		Vec3 from = where();
		double before = ask(server -> ahead.getZ());
		context.getInput().holdKey(options -> options.keyUp);
		context.waitTicks(1);
		press(Slot.ABILITY_1);
		context.waitTicks(6);
		shot("v03-leap-up");
		context.waitTicks(8);
		context.getInput().releaseKey(options -> options.keyUp);
		shot("v03-leap");
		context.waitTicks(14);
		close("leap", where().z - from.z, 9.3, 1.3);
		check(lost(ahead) > 0, "the leap should hit whoever is there");
		check(ask(server -> ahead.getZ()) - before > 1, "and shove them on");

		leaps("a moment after letting go of the key", 9.3, () -> {
			context.getInput().holdKey(options -> options.keyUp);
			context.waitTicks(3);
			context.getInput().releaseKey(options -> options.keyUp);
			context.waitTicks(2);
		});
		leaps("in the middle of a jump", 9.3, () -> {
			context.getInput().holdKey(options -> options.keyJump);
			context.waitTicks(4);
			context.getInput().releaseKey(options -> options.keyJump);
		});
		server(server -> wall(player(server).level(), true));
		leaps("over a low wall", 9, () -> {
			context.getInput().holdKey(options -> options.keyUp);
			context.waitTicks(1);
		});
		server(server -> wall(player(server).level(), false));
	}

	private void wall(net.minecraft.server.level.ServerLevel level, boolean up) {
		for (int x = -4; x <= 4; x++) {
			level.setBlockAndUpdate(BlockPos.containing(PIT.x + x, PIT.y + 0.5, PIT.z - 7), up ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
		}
	}

	private void leaps(String what, double wanted, Runnable first) {
		ready(ModItems.BERSERKER_AXE, Vanguard.GROUNDBREAKER, Slot.ABILITY_1);
		Vec3 from = where();
		first.run();
		press(Slot.ABILITY_1);
		context.waitTicks(4);
		context.getInput().releaseKey(options -> options.keyUp);
		context.waitTicks(26);
		close("leap " + what, where().z - from.z, wanted, 1.5);
	}

	/** A leap never ends down a hole, but it crosses one it can clear. */
	private void edge() {
		ready(ModItems.BERSERKER_AXE, Vanguard.GROUNDBREAKER, Slot.ABILITY_1);
		pit(true, 3);
		double y = where().y;
		context.getInput().holdKey(options -> options.keyUp);
		context.waitTicks(1);
		press(Slot.ABILITY_1);
		context.waitTicks(3);
		context.getInput().releaseKey(options -> options.keyUp);
		context.waitTicks(20);
		double after = where().y;
		pit(false, 3);
		check(Math.abs(after - y) < 0.6, "they fell in: " + (after - y));
		ready(ModItems.BERSERKER_AXE, Vanguard.GROUNDBREAKER, Slot.ABILITY_1);
		pit(true, 1);
		Vec3 from = where();
		context.getInput().holdKey(options -> options.keyUp);
		press(Slot.ABILITY_1);
		context.waitTicks(3);
		context.getInput().releaseKey(options -> options.keyUp);
		context.waitTicks(22);
		Vec3 over = where();
		pit(false, 1);
		check(over.z - from.z > 8 && Math.abs(over.y - from.y) < 0.6, "they should clear a gap of 7: " + over.subtract(from));
	}

	private final java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> floor = new java.util.HashMap<>();

	/** A hole across the way, this many blocks ahead of where ready puts them. */
	protected void pit(boolean open, int ahead) {
		server(server -> {
			var level = player(server).level();
			if (open) {
				BlockPos under = BlockPos.containing(PIT.x, PIT.y - 0.5, PIT.z - 10 + ahead);
				for (int x = -5; x <= 5; x++) {
					for (int z = 0; z < 7; z++) {
						for (int y = 0; y > -5; y--) {
							BlockPos pos = under.offset(x, y, z);
							floor.put(pos, level.getBlockState(pos));
							level.setBlockAndUpdate(pos, y == -4 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
						}
					}
				}
			} else {
				floor.forEach(level::setBlockAndUpdate);
				floor.clear();
				player(server).teleportTo(PIT.x, PIT.y, PIT.z - 10);
			}
		});
		context.waitTicks(3);
	}

	// ---- Power Absorption and what it stores ----

	private void absorption() {
		ready(ModItems.BERSERKER_AXE, Vanguard.ABSORPTION, Slot.ABILITY_2);
		Mob front = target(2.5, 0), back = target(-2, 2);
		context.waitTicks(8);
		press(Slot.ABILITY_2);
		context.waitTicks(6);
		check(ask(server -> hero(server).vanguard.doing()).equals("ABSORBING"), "the arms should be up");
		shot("v04-arms-up");
		float behind = struck(back, 0.3);
		check(ask(server -> hero(server).vanguard.charge()) == 0, "a hit in the back stores nothing");
		float ahead = struck(front, 0.3);
		check(ahead < behind * 0.55, "from the front it's less: " + ahead + " and " + behind);
		// 55% of 30% is 16.5%, out of the 40% for a full charge.
		close("charge after a hit of 30%", ask(server -> hero(server).vanguard.charge()), 41, 1.5);
		context.waitTicks(3);
		press(Slot.PRIMARY);
		context.waitTicks(6);
		check(lost(front) == 0, "no attacking with your arms up");
		shot("v04-absorbed");
		press(Slot.ABILITY_2);
		context.waitTicks(4);
		check(ask(server -> hero(server).vanguard.doing()).equals("NOTHING"), "the same button lowers them");
		check(ask(server -> hero(server).cooldownLeft(Abilities.get(Vanguard.ABSORPTION))) > 170, "only now it rests");
		check(ask(server -> hero(server).vanguard.charge()) > 30, "the charge stays");
		context.waitTicks(125);
		check(ask(server -> hero(server).vanguard.charge()) == 0, "for 6 seconds");
		context.waitTicks(8);
		check(arms() == 0, "and then their arms are plain again: " + arms());
		ready(ModItems.BERSERKER_AXE, Vanguard.ABSORPTION, Slot.ABILITY_2);
		press(Slot.ABILITY_2);
		context.waitTicks(92);
		check(ask(server -> hero(server).vanguard.doing()).equals("ABSORBING"), "the arms stay up for 5 seconds");
		context.waitTicks(14);
		check(ask(server -> hero(server).vanguard.doing()).equals("NOTHING"), "and then they come down");
	}

	private void charge() {
		for (Item weapon : new Item[] {ModItems.BERSERKER_AXE, ModItems.HAMMER}) {
			ready(weapon, Vanguard.ABSORPTION, Slot.ABILITY_2);
			float plain = 9999;
			for (int i = 0; i < 4; i++) { // the least of a few, since some are crits
				Mob mob = target(2, 0);
				context.waitTicks(3);
				press(Slot.PRIMARY);
				context.waitTicks(30);
				plain = lost(mob) > 0 ? Math.min(plain, lost(mob)) : plain;
				server(server -> mob.discard());
			}
			context.waitTicks(20);
			ready(weapon, Vanguard.ABSORPTION, Slot.ABILITY_2);
			server(server -> hero(server).vanguard.set(100));
			context.waitTicks(16);
			shot("v05-full-" + weapon.getDescriptionId().replaceAll(".*\\.", ""));
			check(arms() > 0.95, "their arms should be full: " + arms());
			press(Slot.PRIMARY); // at nobody
			context.waitTicks(24);
			check(ask(server -> hero(server).vanguard.charge()) == 100, "a miss doesn't use it up");
			Mob next = target(2, 0), second = target(4, 0.4);
			double from = far(next);
			context.waitTicks(3);
			press(Slot.PRIMARY);
			context.waitTicks(9);
			shot("v05-let-go-" + weapon.getDescriptionId().replaceAll(".*\\.", ""));
			context.waitTicks(18);
			System.out.println("POWER plain " + plain + ", charged " + lost(next) + " and behind " + lost(second));
			check(lost(next) > plain * 2.4, "a full charge should add a lot: " + lost(next) + " instead of " + plain);
			check(lost(second) > 0, "and reach whoever is behind");
			close("thrown", far(next) - from, 5, 2);
			check(ask(server -> hero(server).vanguard.charge()) == 0, "and it's used up");
		}
	}

	// ---- Bulldoze ----

	private void bulldoze() {
		ready(ModItems.BERSERKER_AXE, Vanguard.BULLDOZE, Slot.ABILITY_1);
		at(0, -14, 0);
		Vec3 from = where();
		Mob one = target(4, 0.2), two = target(8, -0.2), aside = target(6, 4), end = target(19.5, 0.3), behind = target(14.5, 3);
		context.waitTicks(3);
		press(Slot.ABILITY_1);
		context.waitTicks(12);
		shot("v06-run");
		context.waitTicks(10);
		shot("v06-run-2");
		context.waitTicks(19);
		shot("v06-ram");
		context.waitTicks(12);
		close("bulldozed", where().z - from.z, 17, 3);
		System.out.println("POWER bulldoze: " + lost(one) + ", " + lost(two) + ", at the end " + lost(end));
		check(lost(one) > 0 && lost(two) > 0 && lost(aside) == 0, "whoever is in the way is hit: " + lost(one) + ", " + lost(two) + ", " + lost(aside));
		check(lost(behind) > 0, "the end should hit all around them");
		check(lost(end) > lost(one), "the end should hit harder: " + lost(end));
		double off = ask(server -> Math.abs(one.getX() - player(server).getX()));
		check(off > 0.8, "they should be shoved aside");

		// Steering, and a boss in the way.
		ready(ModItems.BERSERKER_AXE, Vanguard.BULLDOZE, Slot.ABILITY_1);
		at(0, -6, 0);
		context.getInput().holdKey(options -> options.keyRight);
		press(Slot.ABILITY_1);
		context.waitTicks(38);
		context.getInput().releaseKey(options -> options.keyRight);
		float turned = ask(server -> player(server).getYRot());
		context.waitTicks(14);
		close("turned", Math.abs(net.minecraft.util.Mth.wrapDegrees(turned)), 110, 25);
		ready(ModItems.BERSERKER_AXE, Vanguard.BULLDOZE, Slot.ABILITY_1);
		Mob dummy = ask(server -> {
			var made = net.sean.dungeonmod.Dummy.TYPE.create(player(server).level(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
			made.snapTo(PIT.x, PIT.y, PIT.z - 4, 180, 0);
			player(server).level().addFreshEntity(made);
			return (Mob) made;
		});
		context.waitTicks(3);
		press(Slot.ABILITY_1);
		context.waitTicks(30);
		check(ask(server -> hero(server).vanguard.doing()).equals("NOTHING"), "something big should stop them");
		check(where().z < PIT.z - 4, "and they don't run through it");
		server(server -> dummy.discard());
	}

	private void bulldozeEdge() {
		ready(ModItems.BERSERKER_AXE, Vanguard.BULLDOZE, Slot.ABILITY_1);
		pit(true, 7);
		double y = where().y;
		press(Slot.ABILITY_1);
		context.waitTicks(45);
		Vec3 after = where();
		pit(false, 7);
		check(Math.abs(after.y - y) < 0.6, "they ran into the pit");
		check(after.z > PIT.z - 7, "they should get to the edge");
	}

	// ---- Iron Bastion ----

	private void bastion() {
		ready(ModItems.BERSERKER_AXE, Vanguard.BASTION, Slot.ABILITY_2);
		Mob near = target(3, 0), out = target(6, 0);
		context.waitTicks(8);
		Vec3 from = where();
		press(Slot.ABILITY_2);
		context.waitTicks(9);
		shot("v07-kneel");
		check(ask(server -> hero(server).vanguard.doing()).equals("KNEELING"), "they should be kneeling");
		check(struck(near, 0.3) < 0.3 * 0.3, "70% less from everyone");
		close("meter after a hit of 30%", ask(server -> hero(server).vanguard.meter()), 50, 1);
		struck(near, 0.3);
		check(ask(server -> hero(server).vanguard.meter()) > 99, "60% is all of it");
		context.getInput().holdKey(options -> options.keyUp);
		context.waitTicks(16);
		context.getInput().releaseKey(options -> options.keyUp);
		check(where().distanceTo(from) < 0.3, "nothing should move them: " + where().distanceTo(from));
		shot("v07-full");
		server(server -> player(server).setHealth(player(server).getMaxHealth() * 0.5F));
		context.waitTicks(21);
		float healed = ask(server -> player(server).getHealth() / player(server).getMaxHealth());
		close("healed in a second", healed - 0.5, 0.03, 0.016);
		press(Slot.ABILITY_2);
		context.waitTicks(7);
		shot("v07-blast");
		check(context.computeOnClient(client -> Force.stones()) > 10, "a full one should tear up the ground");
		check(lost(near) > 0 && lost(out) > 0, "a full one reaches 7 blocks: " + lost(near) + " and " + lost(out));
		float full = lost(near);
		check(ask(server -> hero(server).cooldownLeft(Abilities.get(Vanguard.BASTION))) > 300, "it rests from now on");

		ready(ModItems.BERSERKER_AXE, Vanguard.BASTION, Slot.ABILITY_2);
		Mob close = target(3, 0), away = target(5.6, 0);
		context.waitTicks(3);
		press(Slot.ABILITY_2);
		context.waitTicks(20);
		press(Slot.ABILITY_2);
		context.waitTicks(8);
		System.out.println("POWER bastion: empty " + lost(close) + ", full " + full);
		check(lost(close) > 0 && lost(away) == 0, "an empty one reaches 4 blocks");
		check(full > lost(close) * 3.5, "a full one is much stronger");
		check(context.computeOnClient(client -> Force.stones()) == 0, "and an empty one breaks nothing");

		// Knocked out of it: nothing goes off.
		ready(ModItems.BERSERKER_AXE, Vanguard.BASTION, Slot.ABILITY_2);
		Mob last = target(2, 0);
		context.waitTicks(3);
		press(Slot.ABILITY_2);
		context.waitTicks(10);
		server(server -> Status.put(player(server), Status.STUN, 20, 1, 0, null));
		context.waitTicks(10);
		check(ask(server -> hero(server).vanguard.doing()).equals("NOTHING") && lost(last) == 0, "whoever is stunned lets nothing go");
		context.waitTicks(20); // until it wears off
	}

	// ---- How it looks ----

	private void energy() {
		for (Item weapon : new Item[] {ModItems.BERSERKER_AXE, ModItems.HAMMER}) {
			String name = weapon.getDescriptionId().replaceAll(".*\\.", "");
			ready(weapon, Vanguard.ABSORPTION, Slot.ABILITY_2);
			camera(CameraType.THIRD_PERSON_FRONT);
			for (int part : new int[] {0, 15, 50, 75, 100}) {
				server(server -> hero(server).vanguard.set(part));
				context.waitTicks(18);
				shot("v08-" + name + "-" + part);
			}
			camera(CameraType.THIRD_PERSON_BACK);
		}
	}

	private void poses() {
		camera(CameraType.THIRD_PERSON_FRONT);
		ready(ModItems.BERSERKER_AXE, Vanguard.ABSORPTION, Slot.ABILITY_2);
		server(server -> hero(server).vanguard.set(60));
		press(Slot.ABILITY_2);
		context.waitTicks(10);
		shot("v10-brace");
		ready(ModItems.BERSERKER_AXE, Vanguard.BASTION, Slot.ABILITY_2);
		press(Slot.ABILITY_2);
		context.waitTicks(8);
		server(server -> hero(server).vanguard.setMeter(60));
		context.waitTicks(12);
		shot("v10-kneel");
		press(Slot.ABILITY_2);
		context.waitTicks(8);
		shot("v10-burst");
		ready(ModItems.BERSERKER_AXE, Vanguard.BULLDOZE, Slot.ABILITY_1);
		press(Slot.ABILITY_1);
		context.waitTicks(10);
		shot("v10-bulldoze");
		context.waitTicks(35);
		shot("v10-ram");
		context.waitTicks(8);
		ready(ModItems.BERSERKER_AXE, Vanguard.GROUNDBREAKER, Slot.ABILITY_1);
		context.getInput().holdKey(options -> options.keyUp);
		context.waitTicks(1);
		press(Slot.ABILITY_1);
		context.waitTicks(8);
		shot("v10-leap");
		context.waitTicks(5);
		context.getInput().releaseKey(options -> options.keyUp);
		shot("v10-land");
		context.waitTicks(20);
		camera(CameraType.THIRD_PERSON_BACK);
	}

	private void eyes() {
		for (Item weapon : new Item[] {ModItems.BERSERKER_AXE, ModItems.HAMMER}) {
			String name = weapon.getDescriptionId().replaceAll(".*\\.", "");
			ready(weapon, Vanguard.ABSORPTION, Slot.ABILITY_2);
			camera(CameraType.FIRST_PERSON);
			for (int part : new int[] {15, 60, 100}) {
				server(server -> hero(server).vanguard.set(part));
				context.waitTicks(18);
				shot("v09-eyes-" + name + "-" + part);
			}
			if (weapon == ModItems.HAMMER) {
				target(2, 0);
				server(server -> hero(server).vanguard.set(0));
				context.waitTicks(4);
				press(Slot.PRIMARY);
				context.waitTicks(1);
				server(server -> hero(server).vanguard.set(100));
				context.waitTicks(6);
				shot("v09-eyes-swing");
				context.waitTicks(20);
			}
			press(Slot.ABILITY_2);
			context.waitTicks(10);
			check(context.computeOnClient(client -> !client.options.getCameraType().isFirstPerson()), "the camera should step back");
			press(Slot.ABILITY_2);
			context.waitTicks(20);
			check(context.computeOnClient(client -> client.options.getCameraType().isFirstPerson()), "and go back in after");
			camera(CameraType.THIRD_PERSON_BACK);
		}
	}
}
