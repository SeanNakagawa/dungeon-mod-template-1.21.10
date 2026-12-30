package net.sean.dungeonmod.test;

import java.util.List;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Archetype;
import net.sean.dungeonmod.Bolt;
import net.sean.dungeonmod.Brain;
import net.sean.dungeonmod.Bulwark;
import net.sean.dungeonmod.Combat;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Foe;
import net.sean.dungeonmod.Formulas;
import net.sean.dungeonmod.Hero;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.Hit;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.SkillTree;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.Stat;
import net.sean.dungeonmod.Upheaval;
import net.sean.dungeonmod.Vanguard;
import net.sean.dungeonmod.Walls;
import net.sean.dungeonmod.client.Barriers;

/** The rest of the Vanguard: the big moves, the walls, the counters and what they do for a teammate. */
@SuppressWarnings("UnstableApiUsage")
public class BulwarkTest extends VanguardTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			this.world = world;
			world.getServer().waitFor(server -> !server.getPlayerList().getPlayers().isEmpty() && Dungeon.isHere(player(server)), 400);
			context.waitTicks(80);
			camera(CameraType.THIRD_PERSON_BACK);
			hold(ModItems.BERSERKER_AXE);
			server(server -> {
				for (int slice = 0; slice < Rooms.ARENA_SLICES; slice++) {
					Rooms.buildArena(player(server).level(), slice);
				}
				player(server).teleportTo(PIT.x, PIT.y, PIT.z);
				hero(server).become(HeroClass.BERSERKER);
				hero(server).gainXp(60000);
				for (SkillTree.Node node : SkillTree.of(HeroClass.BERSERKER)) {
					if (node.x() < -4) {
						hero(server).progress.track().nodes.put(node.id(), 1);
					}
				}
			});
			context.waitTicks(60);
			step("landfall", this::landfall);
			step("skybreaker", this::skybreaker);
			step("skybreaker under a roof and at an edge", this::skybreakerEdge);
			step("severance", this::severance);
			step("defiant counter", this::counter);
			step("razor ward", this::razor);
			step("unbreakable", this::unbreakable);
			step("guardian's wall", this::wall);
			step("seismic rupture", this::seismic);
			step("challenge", this::challenge);
			step("together", this::together);
			step("fronts", this::fronts);
			step("a teammate", this::teammate);
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	// ---- Helpers ----

	private void ready(String ability, Slot slot) {
		ready(ModItems.BERSERKER_AXE, ability, slot);
	}

	private String doing() {
		return ask(server -> hero(server).vanguard.doing());
	}

	private int rests(String ability) {
		return ask(server -> hero(server).cooldownLeft(Abilities.get(ability)));
	}

	/** One whose hits go the same way a real enemy's do, but that does nothing by itself. */
	private Mob fighter(double ahead, double aside) {
		Mob mob = target(ahead, aside);
		server(server -> Brain.give(mob).quiet());
		return mob;
	}

	private float health() {
		return ask(server -> player(server).getHealth());
	}

	private void shoot(Mob mob, float damage) {
		server(server -> {
			Vec3 from = mob.getEyePosition();
			Bolt.from(mob).speed(0.8).range(30).onHit((hit, far) -> Combat.strike(mob, (ServerPlayer) hit, damage)).fire(player(server).position().add(0, 1.1, 0).subtract(from));
		});
	}

	// ---- The big moves ----

	private void landfall() {
		ready(Upheaval.LANDFALL, Slot.ABILITY_1);
		Vec3 from = where();
		Mob one = target(12, 0), two = target(12.5, 1.6), behind = target(6, 0);
		context.waitTicks(3);
		press(Slot.ABILITY_1);
		context.waitTicks(6);
		shot("w01-up");
		context.waitTicks(6);
		shot("w01-down");
		context.waitTicks(3);
		shot("w01-landed");
		context.waitTicks(8);
		close("landfall", where().z - from.z, 10, 1.2);
		System.out.println("POWER landfall: " + lost(one));
		check(lost(one) > 0 && lost(two) > 0 && lost(behind) == 0, "it hits what's in front of where they land: " + lost(one) + ", " + lost(two) + ", " + lost(behind));
		close("stored from two", ask(server -> hero(server).vanguard.charge()), 20, 0.1);
		ready(Upheaval.LANDFALL, Slot.ABILITY_1);
		context.getInput().lookAt(0, -60);
		Vec3 start = where();
		press(Slot.ABILITY_1);
		double top = 0;
		for (int i = 0; i < 18; i++) {
			context.waitTick();
			top = Math.max(top, where().y - start.y);
			if (i == 9) {
				shot("w01-high");
			}
		}
		context.waitTicks(10);
		close("how high, looking up", top, 5, 0.8);
		close("how far, looking up", where().z - start.z, 6, 1.2);
		check(Math.abs(where().y - start.y) < 0.2, "they should be back on the floor");
	}

	private void skybreaker() {
		ready(Upheaval.SKYBREAKER, Slot.ABILITY_1);
		Vec3 from = where();
		Mob middle = target(7, 0), edge = target(7, 3.8), away = target(1, 0);
		context.waitTicks(3);
		press(Slot.ABILITY_1);
		context.waitTicks(14);
		check(doing().equals("HOVERING"), "they should hang in the air, not " + doing());
		close("how high they hang", where().y - from.y, 5.5, 0.5);
		context.getInput().lookAt(0, 45);
		context.waitTicks(8);
		shot("w02-hang");
		Vec3 marked = context.computeOnClient(client -> Upheaval.spot(client.player));
		press(Slot.PRIMARY);
		context.waitTicks(4);
		shot("w02-down");
		context.waitTicks(5);
		shot("w02-crash");
		context.waitTicks(4);
		check(marked != null && where().distanceTo(marked) < 1, "they come down where the circle was: " + where() + " and " + marked);
		System.out.println("POWER skybreaker: middle " + lost(middle) + ", edge " + lost(edge));
		check(lost(middle) > 0 && lost(edge) > 0 && lost(middle) > lost(edge) && lost(away) == 0, "less toward the edge: " + lost(middle) + ", " + lost(edge) + ", " + lost(away));
		check(rests(Upheaval.SKYBREAKER) > 280, "it rests from here");
		context.waitTicks(20);
		// Nothing pressed: it comes down by itself.
		ready(Upheaval.SKYBREAKER, Slot.ABILITY_1);
		press(Slot.ABILITY_1);
		context.waitTicks(62);
		check(doing().equals("HOVERING"), "3 seconds up there");
		context.waitTicks(24);
		check(doing().equals("NOTHING") && Math.abs(where().y - from.y) < 0.2, "and then down: " + doing() + " at " + (where().y - from.y));
		context.waitTicks(15);
	}

	private void skybreakerEdge() {
		ready(Upheaval.SKYBREAKER, Slot.ABILITY_1);
		pit(true, 6);
		Vec3 from = where();
		press(Slot.ABILITY_1);
		context.waitTicks(12);
		server(server -> hero(server).player.level());
		press(Slot.SECONDARY);
		context.waitTicks(20);
		Vec3 to = where();
		pit(false, 6);
		System.out.println("POWER skybreaker over a pit ended " + to.subtract(from));
		context.waitTicks(10);
	}

	// ---- Turning hits away ----

	private void severance() {
		ready(Bulwark.SEVERANCE, Slot.ABILITY_2);
		Mob mob = target(2.4, 0);
		context.waitTicks(4);
		float full = health();
		press(Slot.ABILITY_2);
		context.waitTicks(1);
		server(server -> Combat.strike(mob, player(server), 100));
		context.waitTicks(2);
		shot("w03-turned");
		check(health() == full, "nothing should get through");
		check(lost(mob) > 0, "and they take it instead");
		System.out.println("POWER severance gave back " + lost(mob) * Formulas.SHOWN + " of 100");
		check(ask(server -> hero(server).vanguard.guards.chain()) == 1, "that's one");
		for (int i = 2; i <= 5; i++) {
			context.waitTicks(10);
			press(Slot.ABILITY_2);
			context.waitTicks(1);
			server(server -> Combat.strike(mob, player(server), 100));
			context.waitTicks(1);
			int many = i;
			check(health() == full, "hit " + i + " got through");
			check(i == 5 || ask(server -> hero(server).vanguard.guards.chain()) == many, "that should be " + many);
		}
		shot("w03-fifth");
		context.waitTicks(4);
		check(ask(server -> hero(server).vanguard.guards.chain()) == -1, "five is the most");
		check(rests(Bulwark.SEVERANCE) > 80 && rests(Bulwark.SEVERANCE) <= 100, "five take 5 seconds off: " + rests(Bulwark.SEVERANCE));
		context.waitTicks(6);
		check(far(mob) > 3.5, "the last one is pushed away: " + far(mob));

		// Too early, and nothing came.
		ready(Bulwark.SEVERANCE, Slot.ABILITY_2);
		Mob late = target(2.4, 0);
		press(Slot.ABILITY_2);
		context.waitTicks(12);
		server(server -> Combat.strike(late, player(server), 60));
		context.waitTicks(1);
		check(health() < full, "a third of a second is all there is");
		check(rests(Bulwark.SEVERANCE) > 170, "and it rests the whole time: " + rests(Bulwark.SEVERANCE));
		press(Slot.PRIMARY);
		context.waitTicks(5);
		check(lost(late) == 0, "no attacking right after a miss");

		// A shot goes back.
		ready(Bulwark.SEVERANCE, Slot.ABILITY_2);
		Mob archer = target(5, 0);
		context.waitTicks(4);
		shoot(archer, 100);
		context.waitTicks(2);
		press(Slot.ABILITY_2);
		context.waitTicks(4);
		shot("w03-shot");
		context.waitTicks(10);
		check(health() == ask(server -> player(server).getMaxHealth()), "the shot shouldn't hurt");
		check(lost(archer) > 0, "it should fly back");
	}

	private void counter() {
		ready(Bulwark.COUNTER, Slot.ABILITY_2);
		Mob front = target(2.2, 0), back = target(-2.2, 0);
		context.waitTicks(8);
		press(Slot.ABILITY_2);
		context.waitTicks(7);
		check(doing().equals("COUNTERING"), "their weapon should be up");
		shot("w04-crossed");
		float before = ask(server -> hero(server).vanguard.guard());
		check(struck(back, 0.3) > 0.25 * (1 - before / 100), "not from behind");
		check(struck(front, 0.3) < 0.3 * 0.45, "60% less from the front");
		context.waitTicks(3);
		shot("w04-kick");
		context.waitTicks(8);
		check(lost(front) > 0 && lost(back) == 0, "whoever hits it gets a boot: " + lost(front) + ", " + lost(back));
		check(far(front) > 4, "4 blocks far: " + far(front));
		Vec3 from = where();
		context.getInput().holdKeyFor(options -> options.keyUp, 20);
		double walked = where().distanceTo(from);
		check(walked > 0.8 && walked < 3.4, "they walk slowly: " + walked);
		press(Slot.ABILITY_2);
		context.waitTicks(4);
		check(doing().equals("NOTHING") && rests(Bulwark.COUNTER) > 250, "the same button ends it");
		context.waitTicks(10);
	}

	private void razor() {
		ready(Bulwark.RAZOR, Slot.ABILITY_2);
		Mob one = target(3, 0), two = target(4, 1), three = target(4.5, -1), four = target(4.9, 0.3), back = target(-2, 0);
		context.waitTicks(4);
		press(Slot.ABILITY_2);
		context.waitTicks(12);
		shot("w05-blades");
		context.waitTicks(1);
		shot("w05-blades-2");
		context.waitTicks(26);
		System.out.println("POWER razor: " + lost(one) + ", " + lost(two) + ", " + lost(three) + ", " + lost(four));
		check(lost(one) > 0 && lost(two) > 0 && lost(back) == 0, "it cuts what's in front");
		check(struck(one, 0.3) < 0.3 * 0.6, "and stops some of what comes from there");
		context.waitTicks(60);
		check(doing().equals("NOTHING") && rests(Bulwark.RAZOR) > 200, "4 seconds, then it rests");
	}

	private void unbreakable() {
		ready(Bulwark.UNBREAKABLE, Slot.ABILITY_2);
		Mob mob = target(2, 0);
		for (int i = 0; i < 5; i++) {
			target(-2, i - 2);
		}
		context.waitTicks(8);
		float plain = struck(mob, 0.4);
		press(Slot.ABILITY_2);
		context.waitTicks(10);
		shot("w06-plates");
		check(context.computeOnClient(client -> Bulwark.plates(client.player)) == 6, "one plate for each");
		close("guard with six", ask(server -> hero(server).vanguard.guards.guard()), 30, 0.01);
		close("lost with six", struck(mob, 0.4), plain - 0.4 * 0.3, 0.012);
		Vec3 from = where();
		press(Slot.PRIMARY);
		context.waitTicks(12);
		check(lost(mob) > 0, "they can still fight");
		server(server -> Brain.give(mob).quiet());
		server(server -> Brain.of(mob).hurt(player(server), 10, new Vec3(0, 0.3, -2)));
		context.waitTicks(10);
		check(where().distanceTo(from) < 1.2, "with six nothing pushes them: " + where().distanceTo(from));
		context.waitTicks(130);
		check(ask(server -> hero(server).vanguard.guards.guard()) == 0 && rests(Bulwark.UNBREAKABLE) > 350, "it ends after 8 seconds: " + rests(Bulwark.UNBREAKABLE));
	}

	// ---- The walls ----

	private void wall() {
		ready(Bulwark.WALL, Slot.ABILITY_2);
		Mob far = fighter(6, 0), near = fighter(1.2, 0.8);
		context.waitTicks(4);
		press(Slot.ABILITY_2);
		context.waitTicks(10);
		shot("w07-wall");
		check(context.computeOnClient(client -> Barriers.walls()) == 1, "there should be a wall to see");
		float full = health();
		server(server -> Brain.of(far).hurt(player(server), 20, Vec3.ZERO));
		context.waitTicks(3);
		shot("w07-hit");
		check(health() == full, "a swing from the other side stops at the wall");
		float left = ask(server -> Walls.left(hero(server)));
		check(left < 1 && left > 0, "and costs it health: " + left);
		shoot(far, 100);
		context.waitTicks(10);
		check(health() == full && ask(server -> Walls.left(hero(server))) < left, "so does a shot");
		server(server -> Brain.of(near).hurt(player(server), 20, Vec3.ZERO));
		context.waitTicks(1);
		check(health() < full, "but not from their own side");
		server(server -> Bolt.from(player(server)).speed(1.2).range(30).onHit((mob, how) -> Combat.hit(hero(server), (Mob) mob, Hit.projectile(0.2, how))).fire(new Vec3(0, 0, 1)));
		context.waitTicks(3);
		shot("w07-through");
		context.waitTicks(8);
		check(lost(far) > 0 || lost(near) > 0, "their own shots go through");
		server(server -> Brain.of(far).hurt(player(server), player(server).getMaxHealth() * Formulas.SHOWN * 0.6F, Vec3.ZERO));
		context.waitTicks(4);
		shot("w07-cracked");
		server(server -> Brain.of(far).hurt(player(server), player(server).getMaxHealth() * Formulas.SHOWN, Vec3.ZERO));
		context.waitTicks(2);
		shot("w07-broken");
		context.waitTicks(4);
		check(ask(server -> Walls.left(hero(server))) == 0 && context.computeOnClient(client -> Barriers.walls()) == 0, "it breaks when its health is gone");
		check(rests(Bulwark.WALL) > 320, "and rests from then");
		// It ends by itself too, and they walk through it.
		ready(Bulwark.WALL, Slot.ABILITY_2);
		Vec3 from = where();
		press(Slot.ABILITY_2);
		context.waitTicks(4);
		context.getInput().holdKeyFor(options -> options.keyUp, 25);
		check(where().z - from.z > 3, "they can walk through: " + (where().z - from.z));
		context.waitTicks(140);
		check(context.computeOnClient(client -> Barriers.walls()) == 0, "8 seconds");
	}

	private void seismic() {
		ready(Upheaval.SEISMIC, Slot.ABILITY_1);
		Mob left = target(3, 0.8), right = target(4, -0.8), out = target(3, 3.5);
		context.waitTicks(3);
		press(Slot.ABILITY_1);
		context.waitTicks(11);
		shot("w08-crack");
		context.waitTicks(13);
		shot("w08-wall");
		System.out.println("POWER seismic: " + lost(left));
		check(lost(left) > 0 && lost(right) > 0 && lost(out) == 0, "it hits along the crack: " + lost(left) + ", " + lost(right) + ", " + lost(out));
		check(ask(server -> left.getX() - PIT.x) > 1.4 && ask(server -> right.getX() - PIT.x) < -1.4, "and throws them to both sides");
		int blocks = ask(server -> Walls.blocks());
		check(blocks >= 18, "there should be a wall: " + blocks);
		check(context.computeOnClient(client -> Barriers.walls()) == 1, "and it should be there to see");
		Vec3 from = where();
		context.getInput().holdKey(options -> options.keyUp);
		context.waitTicks(40);
		context.getInput().releaseKey(options -> options.keyUp);
		check(where().z - from.z < 7, "nobody walks through: " + (where().z - from.z));
		shot("w08-close");
		context.waitTicks(66);
		shot("w08-crumbling");
		context.waitTicks(18);
		check(ask(server -> Walls.blocks()) == 0 && context.computeOnClient(client -> Barriers.walls()) == 0, "6 seconds");
		// Three hits break it.
		ready(Upheaval.SEISMIC, Slot.ABILITY_1);
		Mob mob = fighter(10, 0);
		press(Slot.ABILITY_1);
		context.waitTicks(26);
		float full = health();
		for (int i = 0; i < 3; i++) {
			check(ask(server -> Walls.blocks()) > 0, "it broke after " + i);
			server(server -> Brain.of(mob).hurt(player(server), 10, Vec3.ZERO));
			context.waitTicks(12);
		}
		check(ask(server -> Walls.blocks()) == 0, "three hits should be enough");
		check(health() == full, "and none of them got through");
	}

	// ---- For the team ----

	private void challenge() {
		ready(Bulwark.CHALLENGE, Slot.ABILITY_1);
		sturdy(true);
		Foe archer = foe(Archetype.RANGER, 0, -3), bruiser = foe(Archetype.BRUISER, 2, -4), away = foe(Archetype.RANGER, 0, 8);
		context.waitTicks(3);
		press(Slot.ABILITY_1);
		context.waitTicks(8);
		shot("w09-challenge");
		check(ask(server -> archer.target()) == ask(server -> player(server)), "the archer should be after them");
		context.waitTicks(50);
		double close = far(archer.mob);
		check(close < 4.5, "even an archer has to come close: " + close);
		check(ask(server -> away.mob.distanceTo(player(server))) > 5, "but not whoever was too far away");
		sturdy(false);
	}

	/** The three pairs that have to work with each other. */
	private void together() {
		ready(Bulwark.SEVERANCE, Slot.ABILITY_2);
		server(server -> hero(server).equip(Slot.ABILITY_1.name() + ":" + Upheaval.LANDFALL));
		context.waitTicks(3);
		Vec3 from = where();
		Mob mob = target(2.4, 0);
		context.waitTicks(3);
		press(Slot.ABILITY_2);
		context.waitTicks(1);
		server(server -> Combat.strike(mob, player(server), 50));
		context.waitTicks(8);
		press(Slot.ABILITY_1);
		context.waitTicks(30);
		check(where().z - from.z > 8, "Landfall right after Severance: " + (where().z - from.z));
		ready(Bulwark.WALL, Slot.ABILITY_2);
		server(server -> hero(server).equip(Slot.ABILITY_1.name() + ":" + Bulwark.CHALLENGE));
		context.waitTicks(3);
		press(Slot.ABILITY_1);
		context.waitTicks(8);
		press(Slot.ABILITY_2);
		context.waitTicks(8);
		check(ask(server -> Walls.left(hero(server))) > 0 && rests(Bulwark.CHALLENGE) > 200, "the wall right after Challenge");
	}

	private void fronts() {
		camera(CameraType.THIRD_PERSON_FRONT);
		ready(Bulwark.COUNTER, Slot.ABILITY_2);
		press(Slot.ABILITY_2);
		context.waitTicks(8);
		shot("w10-counter");
		ready(Bulwark.RAZOR, Slot.ABILITY_2);
		press(Slot.ABILITY_2);
		context.waitTicks(8);
		shot("w10-razor");
		ready(Bulwark.UNBREAKABLE, Slot.ABILITY_2);
		for (int i = 0; i < 6; i++) {
			target(-3, i - 2.5);
		}
		context.waitTicks(4);
		press(Slot.ABILITY_2);
		context.waitTicks(4);
		shot("w10-harden");
		context.waitTicks(16);
		shot("w10-plates");
		ready(Bulwark.CHALLENGE, Slot.ABILITY_1);
		press(Slot.ABILITY_1);
		context.waitTicks(8);
		shot("w10-shout");
		ready(Upheaval.SKYBREAKER, Slot.ABILITY_1);
		press(Slot.ABILITY_1);
		context.waitTicks(16);
		shot("w10-hang");
		press(Slot.ABILITY_1);
		context.waitTicks(8);
		shot("w10-crash");
		context.waitTicks(20);
		ready(Upheaval.SEISMIC, Slot.ABILITY_1);
		press(Slot.ABILITY_1);
		context.waitTicks(7);
		shot("w10-stomp");
		camera(CameraType.THIRD_PERSON_BACK);
	}

	private void teammate() {
		ready(Bulwark.RALLY, Slot.ABILITY_1);
		press(Slot.ABILITY_1);
		context.waitTicks(4);
		check(rests(Bulwark.RALLY) == 0, "alone it shouldn't go off");
		shot("w11-alone");
		ServerPlayer friend = ask(SystemsTest::join);
		context.waitTicks(30);
		server(server -> {
			Vec3 at = player(server).position();
			friend.teleportTo(at.x + 0.5, at.y, at.z + 5);
			friend.setHealth(friend.getMaxHealth());
		});
		context.waitTicks(10);
		press(Slot.ABILITY_1);
		context.waitTicks(11);
		shot("w11-rally");
		check(rests(Bulwark.RALLY) > 300, "now it should");
		check(ask(server -> Hero.of(friend).stats().get(Stat.TOUGHNESS)) >= 20, "20% less damage for the friend");

		ready(Bulwark.INTERCEPT, Slot.ABILITY_1);
		server(server -> {
			Vec3 at = player(server).position();
			friend.teleportTo(at.x + 1.2, at.y, at.z + 4);
		});
		Mob mob = target(5.5, 1.8);
		context.waitTicks(6);
		press(Slot.ABILITY_1);
		context.waitTicks(4);
		press(Slot.PRIMARY);
		context.waitTicks(8);
		shot("w11-intercept");
		check(ask(server -> Bulwark.covers(friend) == player(server).getId()), "the shield should be around the friend");
		float full = ask(server -> friend.getHealth());
		server(server -> {
			friend.damageCooldownTime = 0;
			Combat.strike(mob, friend, 5);
		});
		context.waitTicks(1);
		check(ask(server -> friend.getHealth()) == full, "it takes the hit");
		shot("w11-flash");
		check(lost(mob) == 0, "nothing goes off yet");
		server(server -> {
			friend.damageCooldownTime = 0;
			Combat.strike(mob, friend, player(server).getMaxHealth() * Formulas.SHOWN * 0.65F);
		});
		context.waitTicks(4);
		shot("w11-burst");
		check(ask(server -> Bulwark.covers(friend)) == -1, "it should break");
		check(lost(mob) > 0, "and burst");
		close("stored", ask(server -> hero(server).vanguard.charge()), 60, 0.1);
		check(rests(Bulwark.INTERCEPT) > 280, "and rest");
		server(server -> server.getPlayerList().remove(friend));
		context.waitTicks(10);
	}
}
