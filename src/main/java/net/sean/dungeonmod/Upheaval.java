package net.sean.dungeonmod;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The Vanguard's big moves: Landfall, a leap that loads the next swing, Skybreaker, up and then down wherever you look, and Seismic Rupture, a crack in the floor with a wall at its end. */
public final class Upheaval {
	public static final String LANDFALL = "landfall", SKYBREAKER = "skybreaker", SEISMIC = "seismic_rupture";

	private final Hero hero;
	private final Vanguard vanguard;

	private Vec3 start = Vec3.ZERO, above = Vec3.ZERO; // where Skybreaker began, and where it hangs
	private int began, clicked;
	private boolean confirmed;

	Upheaval(Hero hero, Vanguard vanguard) {
		this.hero = hero;
		this.vanguard = vanguard;
	}

	private static Config.Vanguard config() {
		return Config.get().vanguard;
	}

	static void abilities() {
		Config.Vanguard c = config();
		Abilities.add(Ability.of(LANDFALL, "Landfall", "landfall", Vanguard.ORANGE, 0, c.landCooldown, "A long leap where you look, higher the higher you look. Everyone you land in front of is thrown back and charges your next weapon hit.", hero -> hero.vanguard.upheaval.landfall()));
		Abilities.explain(LANDFALL, null, "Looking straight ahead: 10 blocks far", "Looking up: 6 blocks far and 5 high", "Hits 4.5 blocks in front of you, 1.8 times a normal hit", "Each enemy hit stores 10%, a miniboss 20% and a boss 30%");
		Abilities.add(Ability.of(SKYBREAKER, "Skybreaker", "skybreaker", Vanguard.ORANGE, 0, c.skyCooldown, "Jump straight up and hang there while you pick a spot. Left click, right click or the same button again brings you down on it.", hero -> hero.vanguard.upheaval.skybreaker()));
		Abilities.explain(SKYBREAKER, null, "Up to 3 seconds in the air, 14 blocks to choose from", "2.4 times a normal hit in the middle, less toward the edge of 4 blocks", "Attacks on the ground can't reach you up there, shots can", "On the way down nothing can");
		Abilities.add(Ability.of(SEISMIC, "Seismic Rupture", "seismic_rupture", Vanguard.ORANGE, 0, c.seismicCooldown, "Stomp a crack into the floor that throws enemies to both sides. At its end stone comes up and stays as a wall.", hero -> hero.vanguard.upheaval.seismic()));
		Abilities.explain(SEISMIC, null, "The crack is 6 blocks long and 3 wide, 1.6 times a normal hit", "The wall is 7 blocks wide and 3 high, for 6 seconds", "It stops everyone and every shot, also yours", "Three hits break it, or one from something big");
	}

	/** Why it can't go off even though it's ready. null when it can. */
	String problem(Ability ability) {
		return ability.id().equals(SKYBREAKER) && room() < 0.8 ? "There's no room above you" : null;
	}

	// ---- Landfall ----

	private void landfall() {
		double up = Math.max(0, Math.min(1, -hero.player.getXRot() / 55)), high = config().landHigh + (config().landHighUp - config().landHigh) * up;
		Vec3 ahead = hero.ahead(), from = hero.player.position();
		List<Vec3> arc = vanguard.leap(ahead, config().landFar + (config().landFarUp - config().landFar) * up, high, (int) Math.round(config().landTicks * Math.sqrt(high / config().landHigh)));
		int ticks = arc.size();
		double far = hero.reach(config().landReach);
		float yaw = hero.player.getYRot();
		Vec3 to = arc.getLast();
		vanguard.turn++;
		Assassin.Trip trip = hero.assassin.new Trip();
		arc.forEach(trip::to);
		trip.at(Math.max(1, ticks - 3), () -> hero.play(Move.SMASH));
		trip.then(() -> {
			hero.busyFor(4);
			land(to, ahead, yaw, far);
		});
		hero.play(Move.SOAR);
		hero.sound(Sounds.THUD, 0.8F, 1.1F);
		hero.sound(Sounds.WHOOSH, 0.8F, 0.55F);
		vanguard.show(Vanguard.Show.BLAST, 2, 0, from);
		Net.crack(hero.world(), from, 1.6, 30);
		vanguard.shake(0.8F);
		Net.mark(hero.world(), Area.cone(to.x, to.z, yaw, config().landWidth, far), to.y, ticks, Net.OWN, true);
		hero.assassin.start(trip);
		hero.noFallFor(ticks + 30);
	}

	private void land(Vec3 at, Vec3 ahead, float yaw, double far) {
		float gain = 0;
		for (Mob mob : Spell.inside(hero.world(), Area.cone(at.x, at.z, yaw, config().landWidth, far), at.y)) {
			if (Brain.isUntouchable(mob) || Grip.isHeld(mob) || !hero.assassin.sees(at, mob)) {
				continue;
			}
			gain += Dungeon.isMini(mob) ? config().landMini : Brain.isSteady(mob) && !(mob instanceof Dummy) ? config().landBoss : config().landEach;
			Combat.hit(hero, mob, Hit.melee(config().land).push(Vanguard.thrown(mob, Spell.away(at, mob), config().landPush)));
			vanguard.sparks(mob, at);
		}
		vanguard.gain(gain);
		boolean most = vanguard.isLoaded();
		vanguard.show(Vanguard.Show.FAN, most ? 2 : 1, config().landWidth, at, at.add(ahead.scale(far)));
		Net.crack(hero.world(), at.add(ahead.scale(far * 0.4)), far * 0.5, 34);
		hero.sound(Sounds.THUD, 1, 0.8F);
		if (gain > 0) {
			hero.sound(Sounds.CHARGE, 0.6F, 0.8F + 0.6F * vanguard.charge() / 100);
		}
		if (most) {
			hero.sound(Sounds.STONE, 0.7F, 1);
		}
		vanguard.shake(1.8F);
		Crates.sweep(hero.player, far);
	}

	// ---- Skybreaker ----

	/** How far up there's room, up to where it normally stops. */
	private double room() {
		Vec3 from = hero.player.position();
		double up = 0;
		while (up < config().skyHigh && hero.assassin.fits(from.add(0, up + 0.25, 0))) {
			up += 0.25;
		}
		return up;
	}

	private void skybreaker() {
		start = hero.player.position();
		above = start.add(0, room(), 0);
		began = clicked = vanguard.now;
		confirmed = false;
		vanguard.begin(Vanguard.Doing.HOVERING, SKYBREAKER, Arms.HOVERING, Move.SOAR);
		hero.noFallFor(config().skyTicks + 60);
		hero.sound(Sounds.THUD, 0.9F, 1);
		hero.sound(Sounds.WHOOSH, 0.9F, 0.5F);
		vanguard.show(Vanguard.Show.BLAST, 3, 0, start);
		Net.crack(hero.world(), start, 2, 40);
		vanguard.shake(1);
		for (Mob mob : hero.assassin.near(start, 3)) {
			Assassin.shove(mob, Spell.away(start, mob).scale(0.3).add(0, 0.1, 0));
		}
		Net.tell(hero.player, "ride", String.format(java.util.Locale.ROOT, "hover %.3f %.3f %.3f %d %d", above.x, above.y, above.z, config().skyRise, config().skyRise + config().skyTicks + 10));
	}

	/** Any button in the air. One that's been held down since before doesn't count. */
	void press(Slot slot, Ability ability) {
		boolean click = slot == Slot.PRIMARY || slot == Slot.SECONDARY;
		if (click) {
			boolean fresh = vanguard.now - clicked > 3;
			clicked = vanguard.now;
			confirmed |= fresh;
		} else if (ability != null && ability.id().equals(SKYBREAKER)) {
			confirmed = true;
		}
	}

	void hovering() {
		int time = vanguard.now - began;
		if (time == config().skyRise + 2) {
			hero.play(Move.HANG);
		}
		if (time % 12 == 0) {
			hero.sound(Sounds.HUM, 0.25F, 0.7F);
		}
		if (time >= config().skyRise && confirmed || time >= config().skyRise + config().skyTicks) {
			down();
		}
	}

	int hoverLeft() {
		return Math.max(0, 100 - (vanguard.now - began - config().skyRise) * 100 / config().skyTicks);
	}

	/**
	 * Works on both sides, so the circle on their screen is the spot they get: where they look, or as close to it as they could
	 * really get to. null when there's nothing.
	 */
	public static Vec3 spot(Player player) {
		Vec3 feet = player.position(), eye = player.getEyePosition(), look = player.getLookAngle();
		HitResult hit = clip(player, eye, eye.add(look.scale(40)));
		Vec3 to = hit.getLocation().subtract(look.scale(0.3)).subtract(feet).multiply(1, 0, 1);
		double most = Config.get().vanguard.skyRange;
		if (hit.getType() == HitResult.Type.MISS && look.y > -0.1) {
			to = new Vec3(look.x, 0, look.z).normalize().scale(most);
		}
		double far = Math.min(most, to.length());
		Vec3 way = to.lengthSqr() < 0.001 ? Vec3.ZERO : to.normalize();
		for (double d = far; ; d -= 0.5) {
			Vec3 at = under(player, feet.add(way.scale(Math.max(0, d))));
			if (at != null) {
				return at;
			}
			if (d <= 0) {
				return null;
			}
		}
	}

	private static HitResult clip(Player player, Vec3 from, Vec3 to) {
		return player.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
	}

	/** The floor below this point, if they fit there, can see it and can get to it. */
	private static Vec3 under(Player player, Vec3 at) {
		Vec3 feet = player.position(), eye = player.getEyePosition();
		if (clip(player, eye, at.add(0, 1.2, 0)).getType() != HitResult.Type.MISS) {
			return null; // something in the way already up here
		}
		HitResult floor = clip(player, at.add(0, 0.9, 0), at.add(0, -14, 0));
		if (floor.getType() == HitResult.Type.MISS) {
			return null;
		}
		Vec3 spot = floor.getLocation();
		if (!fits(player, spot) || clip(player, eye, spot.add(0, 0.25, 0)).getType() != HitResult.Type.MISS) {
			return null;
		}
		int parts = Math.max(1, (int) Math.ceil(feet.distanceTo(spot) / 0.5));
		for (int i = 1; i < parts; i++) {
			if (!fits(player, feet.lerp(spot, i / (double) parts).add(0, 0.05, 0))) {
				return null;
			}
		}
		return spot;
	}

	private static boolean fits(Player player, Vec3 at) {
		return player.level().noCollision(player, player.getBoundingBox().move(at.subtract(player.position())).deflate(0.05).move(0, 0.05, 0));
	}

	private void down() {
		Vec3 spot = spot(hero.player);
		if (spot == null) {
			spot = start;
		}
		for (Mob mob : hero.assassin.near(spot, 5)) { // beside something big, never inside it
			double room = mob.getBbWidth() / 2 + 0.7;
			if (Assassin.isHeavy(mob) && Math.hypot(mob.getX() - spot.x, mob.getZ() - spot.z) < room) {
				Vec3 beside = hero.assassin.beside(new Vec3(spot.x + (above.x - spot.x) * 0.3, mob.getY(), spot.z + (above.z - spot.z) * 0.3), mob, 0.4);
				spot = beside == null ? spot : beside;
			}
		}
		Vec3 free = hero.assassin.free(spot), to = free == null ? start : free;
		int ticks = config().skyDown;
		double radius = hero.reach(config().skyRadius);
		vanguard.settle(); // from here on it's a trip like any other
		Assassin.Trip trip = hero.assassin.new Trip().from(hero.player.position().distanceTo(above) < 1.5 ? hero.player.position() : above).fixed(Arms.HOVERING);
		trip.go(to, ticks);
		trip.then(() -> crash(to, radius));
		trip.cut(() -> hero.cool(SKYBREAKER, config().skyCooldown));
		hero.play(Move.DIVE);
		hero.sound(Sounds.WHOOSH, 1, 0.8F);
		hero.safeFor(ticks + 2);
		Net.mark(hero.world(), Area.circle(to.x, to.z, radius), to.y, ticks, Net.OWN, true);
		hero.assassin.start(trip);
		hero.noFallFor(ticks + 40);
	}

	private void crash(Vec3 at, double radius) {
		hero.cool(SKYBREAKER, config().skyCooldown);
		hero.play(Move.CRASH);
		hero.busyFor(config().skyKneel);
		Net.tell(hero.player, "ride", "root " + config().skyKneel);
		int mine = ++vanguard.turn;
		hero.after(1, () -> { // the trip's own end comes first
			if (mine == vanguard.turn) {
				hero.arms.act(Arms.KNEELING);
				Net.tell(hero.player, "ride", "root " + (config().skyKneel - 1));
			}
		});
		hero.after(config().skyKneel + 2, () -> {
			if (mine == vanguard.turn) {
				hero.arms.act(Arms.FREE);
			}
		});
		hero.repeat(Move.CRASH.ticks, tick -> { // any key gets them up again
			Input keys = hero.player.getLastClientInput();
			if (tick == config().skyKneel && mine == vanguard.turn && (keys.forward() || keys.backward() || keys.left() || keys.right() || keys.jump())) {
				hero.play(null);
			}
		});
		boolean most = vanguard.isLoaded();
		vanguard.show(Vanguard.Show.BLAST, (float) radius, most ? 2 : 0, at);
		Net.crack(hero.world(), at, radius * 0.9, 60);
		hero.sound(Sounds.THUD, 1, 0.65F);
		hero.sound(Sounds.RELEASE, 0.6F, 0.8F);
		if (most) {
			hero.sound(Sounds.STONE, 0.8F, 0.9F);
		}
		vanguard.shake(2.6F);
		for (Mob mob : hero.assassin.near(at, radius)) {
			if (hero.assassin.sees(at, mob)) {
				double off = Math.max(0, Math.hypot(mob.getX() - at.x, mob.getZ() - at.z) - mob.getBbWidth() / 2 - 0.5) / Math.max(0.5, radius - 0.5);
				Combat.hit(hero, mob, Hit.melee(config().sky * (1 - (1 - config().skyEdge) * Math.min(1, off))).push(Vanguard.thrown(mob, Spell.away(at, mob), config().skyPush)));
				vanguard.sparks(mob, at);
			}
		}
		Crates.sweep(hero.player, radius);
	}

	// ---- Seismic Rupture ----

	private void seismic() {
		int ticks = config().seismicTicks, mine = ++vanguard.turn;
		hero.play(Move.STOMP);
		hero.busyFor(ticks + 5);
		hero.sound(Sounds.CHARGE, 0.4F, 0.6F);
		Net.tell(hero.player, "ride", "root " + (ticks + 3));
		hero.after(ticks, () -> {
			if (mine == vanguard.turn && !Status.isHelpless(hero.player) && !Downed.is(hero.player)) {
				rupture();
			}
		});
	}

	private void rupture() {
		Vec3 at = hero.player.position(), ahead = hero.ahead(), side = new Vec3(-ahead.z, 0, ahead.x), chest = at.add(0, 0.8, 0);
		double most = config().seismicFar;
		double far = Math.min(most, clip(hero.player, chest, chest.add(ahead.scale(most))).getLocation().distanceTo(chest));
		int steps = Math.max(1, (int) Math.ceil(far));
		Set<Mob> done = new HashSet<>();
		hero.sound(Sounds.THUD, 1, 0.75F);
		vanguard.shake(1.6F);
		Net.mark(hero.world(), Area.lane(at.x, at.z, hero.player.getYRot(), config().seismicWide, far), at.y, 12, Net.OWN, false);
		for (int i = 0; i <= steps; i++) {
			double reached = far * i / steps;
			boolean last = i == steps;
			hero.after(1 + i, () -> {
				Vec3 spot = at.add(ahead.scale(reached));
				vanguard.show(Vanguard.Show.BLAST, 1.5F, 2, spot);
				Net.crack(hero.world(), spot, 1.6, 90);
				hero.soundAt(spot, Sounds.STONE, 0.45F, 1.3F);
				for (Mob mob : hero.assassin.near(spot, 3)) {
					Vec3 to = mob.position().subtract(at);
					double along = to.dot(ahead), across = to.dot(side), half = mob.getBbWidth() / 2;
					if (along < -half || along > reached + 0.6 + half || Math.abs(across) > config().seismicWide / 2 + half || !done.add(mob)) {
						continue;
					}
					Combat.hit(hero, mob, Hit.melee(config().seismic).push(Vanguard.thrown(mob, side.scale(across < 0 ? -1 : 1), config().seismicPush)));
					vanguard.sparks(mob, spot.subtract(0, 1, 0));
				}
				if (last) {
					hero.after(2, () -> {
						Vec3 end = at.add(ahead.scale(far < most ? far - 0.6 : far + 0.8));
						if (Walls.stone(hero, end, ahead) > 0) {
							hero.soundAt(end, Sounds.STONE, 1, 0.75F);
							hero.soundAt(end, Sounds.THUD, 0.9F, 0.7F);
							vanguard.show(Vanguard.Show.BLAST, 3, 2, end);
							vanguard.shake(1.6F);
						}
					});
				}
			});
		}
		Crates.sweep(hero.player, 2);
	}
}
