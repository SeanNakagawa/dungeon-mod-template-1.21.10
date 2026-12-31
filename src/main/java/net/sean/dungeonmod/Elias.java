package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntConsumer;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Floor 9. He lost someone, and he has been working on it ever since. First nobody is there for him, then they're in his way, and in the
 * end they're the only thing he sees. This is the order of it, his scenes, what breaks in his library and what gets out of him. His
 * magic is in EliasMagic, and what's left of it at the end in EliasVoid. Places in here are on the plan of Library.
 */
final class Elias extends BeastFights.Fight {
	enum Part {
		/** He works. Only noise gets to him. */
		STUDY,
		/** The scene where he turns around. */
		TURNS,
		/** Down to 60%. */
		FIRST,
		/** He almost ends all of it, and then he sees her. */
		APPARITION,
		/** Down to nothing, or so it looks. */
		SECOND,
		/** He takes the library apart, and everyone is in the schoolyard. */
		SEPARATION,
		/** Nobody can win this. It only has to end. */
		YARD,
		/** The bouquet. */
		MEMORY,
		/** What's left of him. This is what has to go down. */
		VOID,
		/** She came to get him. */
		REUNION,
		END
	}

	private static final Vec3 DESK = Library.ROOM.at(0, 1.45, -24.1);
	private static final float INTERRUPTED = 0.6F;
	private static final int BLUE = 0x7FB2EE, RED = 0xB23A48, BLACK = 0x3A0B14, WOOD = 0xC9A25A, LASTS = 1200;
	/** What a hit has to do, at level 1, to count as a heavy one. Two of those never land within a second. */
	private static final float HEAVY = 20;

	private final EliasMagic magic = new EliasMagic(this);
	private final EliasVoid last = new EliasVoid(this, magic);
	private Part part = Part.STUDY;
	private int since;
	private boolean over;

	@Override
	protected void start() {
		Beast him = beast("elias", 0.9, 0.25);
		him.setCustomName(Component.literal("Elias"));
		him.teleportTo(DESK.x, DESK.y, DESK.z);
		him.setNoGravity(true);
		him.stand("desk");
		Brain.of(him).seal(true).halt(true).pause(22);
		for (String look : List.of("library_0", "library_1", "library_2", "library_chalk", "library_floats")) {
			scenery(Library.ROOM, look, 0, 0, 0);
		}
		for (Object[] thing : THINGS) {
			pieces.add(new Piece((String) thing[0], num(thing[1]), num(thing[2]), (float) num(thing[3]), (int) num(thing[4])));
		}
		unrest = new Unrest(this);
	}

	private static double num(Object number) {
		return ((Number) number).doubleValue();
	}

	// ---- Pieces for everything ----

	/** Models that belong to one attack or one scene, and go when it's over. */
	private final List<Actor> props = new ArrayList<>();

	/** Everything on the plan was made facing the other way, so it stands right at 180. */
	private Actor scenery(Library.Place place, String look, double x, double y, double z) {
		return Actor.place(level, look, place.at(x, y, z), 180, "idle");
	}

	Actor prop(String look, Vec3 at, float yaw, String move) {
		Actor prop = Actor.place(level, look, at, yaw, move);
		props.add(prop);
		return prop;
	}

	void gone(Actor prop) {
		if (props.remove(prop)) {
			prop.discard();
		}
	}

	/** Someone in a scene. They stand in the middle of the place, and the move takes them everywhere else. */
	private Actor plays(String look, String scene, double from) {
		return prop(look, Library.now().middle, 180, "story_" + scene).play("story_" + scene, from, 1);
	}

	static int ticks(double seconds) {
		return (int) Math.round(seconds * 20);
	}

	static double ease(double part) {
		double p = Math.max(0, Math.min(1, part));
		return p * p * (3 - 2 * p);
	}

	static float yaw(Vec3 from, Vec3 to) {
		return (float) Math.toDegrees(Math.atan2(-(to.x - from.x), to.z - from.z));
	}

	static Vec3 way(double yaw) {
		double rad = Math.toRadians(yaw);
		return new Vec3(-Math.sin(rad), 0, Math.cos(rad));
	}

	double random() {
		return level.getRandom().nextDouble();
	}

	void sound(Vec3 at, SoundEvent sound, double volume, double pitch) {
		level.playSound(null, at.x, at.y, at.z, sound, SoundSource.HOSTILE, (float) volume, (float) pitch);
	}

	void bits(Vec3 at, Block block, int many, double wide, double speed) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, block.defaultBlockState()), at.x, at.y, at.z, many, wide, wide, wide, speed);
	}

	Brain brain() {
		return Brain.of(main());
	}

	Vec3 at(double x, double y, double z) {
		return Library.now().at(x, y, z);
	}

	/** On the floor right there. */
	Vec3 floor(Vec3 at) {
		return new Vec3(at.x, Library.now().floor(at.x, at.z), at.z);
	}

	/** The closest place to this one where people can be. */
	Vec3 keep(Vec3 at) {
		Library.Place place = Library.now();
		Vec3 out = at.subtract(place.middle);
		if (place == Library.ROOM) {
			return floor(place.at(Math.max(-24, Math.min(24, out.x)), 0, Math.max(-21, Math.min(29, out.z))));
		}
		double most = place == Library.YARD ? 27 : 22, mz = place == Library.YARD ? -2 : 0, far = Math.hypot(out.x, out.z - mz);
		return far <= most ? floor(at) : floor(place.at(out.x * most / far, 0, mz + (out.z - mz) * most / far));
	}

	/** Somewhere to stand, between that near and that far from there. */
	Vec3 around(Vec3 from, double near, double far) {
		for (int i = 0; i < 30; i++) {
			double turn = random() * Math.PI * 2, r = near + random() * (far - near);
			Vec3 at = from.add(Math.cos(turn) * r, 0, Math.sin(turn) * r);
			if (keep(at).multiply(1, 0, 1).distanceTo(at.multiply(1, 0, 1)) < 0.1 && Library.now().isFree(at.x, at.z, 1)) {
				return floor(at);
			}
		}
		return floor(from);
	}

	private void next(Part to) {
		part = to;
		since = 0;
		nextShade = ticks + 160;
	}

	boolean isVoid() {
		return part == Part.VOID;
	}

	/** How far gone he is, from 1 to 5, the way his magic counts it. */
	int stage() {
		return part.ordinal() < Part.SECOND.ordinal() ? 1 : part.ordinal() < Part.YARD.ordinal() ? 3 : part.ordinal() < Part.VOID.ordinal() ? 4 : 5;
	}

	private String stance() {
		return stage() == 1 ? "idle" : stage() == 3 ? "stage3" : stage() == 4 ? "stage4" : "idle";
	}

	static void turn(Mob mob, float yaw) {
		mob.setYRot(yaw);
		mob.yBodyRot = mob.yHeadRot = yaw;
	}

	void speak(String... lines) {
		String line = lines[level.getRandom().nextInt(lines.length)];
		Dungeon.fighters(level).forEach(player -> player.sendOverlayMessage(Component.literal((part == Part.VOID ? "" : "Elias: ") + line)));
		spoke = ticks;
	}

	private int spoke;

	// ---- What keeps it fair ----

	private final Map<UUID, Integer> heavy = new HashMap<>();
	/** He got to the end of a page, so what comes next is worse. */
	boolean inspired;

	void harm(Brain brain, ServerPlayer player, float damage, Vec3 push) {
		if (Hero.of(player).isSafe()) {
			return;
		}
		if (damage >= HEAVY) {
			if (ticks - heavy.getOrDefault(player.getUUID(), -100) < 20) {
				return;
			}
			heavy.put(player.getUUID(), ticks);
		}
		brain.hurt(player, damage * (inspired ? 1.3F : 1), push);
	}

	void strike(Brain brain, Area area, float damage, Vec3 push, Beasts.Touch touch) {
		for (ServerPlayer player : brain.inside(area)) {
			boolean safe = Hero.of(player).isSafe();
			harm(brain, player, damage, push);
			if (!safe) {
				touch.on(brain, player);
			}
		}
	}

	/** The same, but it throws them away from its middle. */
	void blast(Brain brain, Area area, float damage, double push) {
		for (ServerPlayer player : brain.inside(area)) {
			harm(brain, player, damage, Spell.away(new Vec3(area.x(), 0, area.z()), player).scale(push).add(0, 0.35, 0));
		}
	}

	/** Nothing that was still going on goes on. Before every scene. */
	private void clear() {
		Bolt.clearAll();
		brain().forget();
		beast().rest();
		List.copyOf(props).forEach(this::gone);
		magic.clear();
		inspired = false;
		Rite.stop(level, Library.now().middle);
		Dungeon.fighters(level).forEach(player -> Status.end(player, Status.WARPED));
		shades.forEach(shade -> {
			returns(shade);
			shade.discard();
		});
		shades.clear();
		coming = 0;
	}

	private void hide() {
		Beast body = beast();
		body.play("hidden");
		Vec3 at = Library.now().middle;
		body.teleportTo(at.x, at.y, at.z);
		body.setDeltaMovement(Vec3.ZERO);
		brain().halt(true).seal(true);
		Status.cleanse(body);
	}

	private void appear(String look, Vec3 at, float yaw) {
		Beast body = beast();
		body.setNoGravity(false);
		body.become(look).stand(stance());
		body.teleportTo(at.x, at.y, at.z);
		turn(body, yaw);
		body.play("");
		brain().halt(false).seal(false).breathe(30);
	}

	/** Everyone next to each other in the place the fight is in now. */
	private void bring(double z) {
		List<ServerPlayer> all = Dungeon.fighters(level);
		for (int i = 0; i < all.size(); i++) {
			Dungeon.place(all.get(i), level, floor(at((i - (all.size() - 1) / 2.0) * 2.4, 0, z)));
		}
	}

	/** The next place, and everyone in it, if they aren't there yet. */
	private void go(Library.Place place, double z) {
		if (Library.now() != place) {
			Library.go(place);
			bring(z);
		}
	}

	/** A moment in the fight that belongs to him. Everyone keeps their own eyes, but nobody can fight. cue gets the tick it's at. */
	private void scene(String id, IntConsumer cue, Runnable then) {
		clear();
		hide();
		if (mustWatch()) {
			Cutscenes.playAll(id, Dungeon.fighters(level), Library.now().middle, 0, then);
		} else {
			Cutscenes.play(id, Dungeon.fighters(level), Library.now().middle, 0, then);
		}
		if (Cutscenes.isPlaying()) {
			Cutscenes.during(cue);
		}
	}

	private void sceneEnds() {
		List.copyOf(props).forEach(this::gone);
		Rite.stop(level, Library.now().middle);
	}

	@Override
	IntConsumer intro() {
		return tick -> {
			if (tick % 34 == 20) {
				sound(DESK, SoundEvents.BOOK_PAGE_TURN, 2, 0.8 + random() * 0.3);
			}
		};
	}

	// ---- Tick by tick ----

	@Override
	protected void tick() {
		since++;
		knots();
		shades();
		keepIn();
		switch (part) {
			case STUDY -> study();
			case FIRST, SECOND, YARD, VOID -> fighting();
			default -> {
			}
		}
	}

	private void fighting() {
		Mob him = main();
		if (part == Part.FIRST && him.getHealth() <= him.getMaxHealth() * INTERRUPTED) {
			him.setHealth(him.getMaxHealth() * INTERRUPTED);
			apparition();
			return;
		}
		if (part == Part.YARD) {
			him.setHealth(Math.min(him.getMaxHealth(), him.getHealth() + him.getMaxHealth() / 360)); // whatever anybody does to him
			if (since >= LASTS) {
				memory();
				return;
			}
		}
		if (part != Part.VOID) {
			manifest();
			chase(him, part == Part.YARD ? 12 : 9);
		} else {
			chase(him, 7);
		}
		magic.tick();
		if (part == Part.VOID) {
			last.tick();
		}
		if (ticks - spoke > 340 && !brain().doing().equals("silence")) {
			switch (part) {
				case FIRST -> speak("Leave me be.", "Not now...", "Please. I'm working.");
				case SECOND -> speak("I'm just so close.", "Please... just a little longer.", "I know what I'm doing.");
				case YARD -> speak("Where are you?", "Get out of my head...");
				default -> speak("You have tired me long enough.", "I have no more patience for this.", "You will not keep me from her.");
			}
		}
	}

	/** Nobody leaves a place that has nothing around it. */
	private void keepIn() {
		if (ticks % 5 != 0 || Library.now() == Library.ROOM) {
			return;
		}
		for (ServerPlayer player : Dungeon.fighters(level)) {
			Vec3 out = player.position().subtract(Library.now().middle);
			if (out.y < -2.5 || Math.hypot(out.x, out.z + (Library.now() == Library.YARD ? 2 : 0)) > (Library.now() == Library.YARD ? 31 : 28)) {
				Vec3 back = keep(player.position());
				player.teleportTo(back.x, back.y + 0.1, back.z);
				player.setDeltaMovement(Vec3.ZERO);
				Hero.of(player).noFallFor(30);
			}
		}
	}

	// ---- What breaks in the library ----

	/** What it is, x, z, yaw and which of its versions. */
	private static final Object[][] THINGS = {
			{"shelf", -27.1, -27, 90, 0}, {"shelf", -27.1, -21.6, 90, 1}, {"shelf", -27.1, -16.2, 90, 2}, {"shelf", -27.1, -5, 90, 0}, {"shelf", -27.1, 0.4, 90, 1}, {"shelf", -27.1, 5.8, 90, 2},
			{"shelf", -27.1, 16.5, 90, 0}, {"shelf", -27.1, 22, 90, 1}, {"shelf", -17.2, -12, 90, 2}, {"shelf", -17.2, 10, 90, 0}, {"table", -21.5, -8, 197, 1}, {"table", -13, 18, 197, 2},
			{"table", -21.5, 14, 197, 0}, {"jar", -12, -24.5, 180, 1}, {"jar", -14.6, -19.5, 180, 2}, {"jar", -21.8, 1.5, 180, 0}, {"jar", -22.5, 25, 180, 1}, {"orrery", -12.5, -13.5, 180, 2},
			{"orrery", -22, 19.6, 180, 0}, {"ladder", -26, -10.7, 90, 1}, {"ladder", -26, 11.4, 90, 2}, {"stand", -7, -14, 180, 0}, {"stand", -9.5, 2, 180, 1}, {"stand", -9.5, 13, 180, 2},
			{"stand", -7, 26, 180, 0}, {"stand", -20, -3.6, 180, 1}, {"shelf", 27.1, -27, 270, 2}, {"shelf", 27.1, -21.6, 270, 0}, {"shelf", 27.1, -16.2, 270, 1}, {"shelf", 27.1, -5, 270, 2},
			{"shelf", 27.1, 0.4, 270, 0}, {"shelf", 27.1, 5.8, 270, 1}, {"shelf", 27.1, 16.5, 270, 2}, {"shelf", 27.1, 22, 270, 0}, {"shelf", 17.2, -12, 270, 1}, {"shelf", 17.2, 10, 270, 2},
			{"table", 21.5, -8, 163, 0}, {"table", 13, 18, 163, 1}, {"table", 21.5, 14, 163, 2}, {"jar", 12, -24.5, 180, 0}, {"jar", 14.6, -19.5, 180, 1}, {"jar", 21.8, 1.5, 180, 2},
			{"jar", 22.5, 25, 180, 0}, {"orrery", 12.5, -13.5, 180, 1}, {"orrery", 22, 19.6, 180, 2}, {"ladder", 26, -10.7, 270, 0}, {"ladder", 26, 11.4, 270, 1}, {"stand", 7, -14, 180, 2},
			{"stand", 9.5, 2, 180, 0}, {"stand", 9.5, 13, 180, 1}, {"stand", 7, 26, 180, 2}, {"stand", 20, -3.6, 180, 0}, {"shelf", -13.5, -33, 180, 1}, {"shelf", -8, -33, 180, 2}, {"shelf", 8, -33, 180, 0},
			{"shelf", 13.5, -33, 180, 1}
	};
	/** How much noise it takes before he looks up. There's about half more than that in the room. */
	private static final double ENOUGH = 215;
	private static final double[] LEAKS = {0.3, 0.6, 0.85};
	/** For each quarter of the meter: how often an old ward answers a hit, and how often it doesn't hold any more. */
	private static final double[] WARDS = {0, 0.45, 0.5, 0.5}, FAILS = {0, 0, 0.5, 0.75};

	private final List<Piece> pieces = new ArrayList<>();
	private Unrest unrest;
	private double noise;
	private int leaked, bent;

	final class Piece {
		final String id;
		final int variant, need, points, stages;
		final double x, z;
		final float yaw;
		/** Until he turns around it's something you can hit. After that it only stands there, in whatever state it's in. */
		private Beast body;
		private Actor rest;
		private int stage;
		private double hits;
		/** What he once put on it to keep it safe caught the last hit. It never catches two in a row. */
		private boolean caught;
		private final Map<UUID, Integer> struck = new HashMap<>();
		/** Taken apart by Unmaking, and never coming back. */
		boolean unmade;

		private Piece(String id, double x, double z, float yaw, int variant) {
			this.id = id;
			this.x = x;
			this.z = z;
			this.yaw = yaw;
			this.variant = variant;
			need = switch (id) {
				case "shelf" -> 12;
				case "ladder" -> 4;
				case "stand" -> 3;
				default -> 8;
			} - (id.equals("jar") ? 2 : 0);
			points = switch (id) {
				case "shelf" -> 10;
				case "ladder", "stand" -> 2;
				default -> 5;
			};
			stages = id.equals("shelf") ? 3 : id.equals("ladder") || id.equals("stand") ? 1 : 2;
			body = ((Beast) Dungeon.spawn(level, Beast.TYPE, at(), ItemStack.EMPTY)).become(look());
			Foe.strip(body);
			body.setNoAi(true);
			body.setNoGravity(true);
			body.setSilent(true);
			body.noPhysics = true; // it stands in the blocks that stop you, and would suffocate in there
			turn(body, yaw);
			Dungeon.set(body, Attributes.MAX_HEALTH, 100000);
			Dungeon.set(body, Attributes.KNOCKBACK_RESISTANCE, 1);
			body.setHealth(body.getMaxHealth());
		}

		Vec3 at() {
			return Library.ROOM.at(x, 0, z);
		}

		private String look() {
			return "book_" + id + "_" + stage + (id.equals("shelf") ? "abc".charAt(variant) : "");
		}

		private Vec3 middle() {
			return at().add(0, id.equals("shelf") ? 3.5 : id.equals("ladder") ? 2.5 : 1.4, 0);
		}

		/** Every hit counts the same, whoever it's from. */
		private void hit(ServerPlayer from) {
			if (body == null || ticks - struck.getOrDefault(from.getUUID(), -100) < 10) {
				return;
			}
			struck.put(from.getUUID(), ticks);
			double counts = Math.min(need - hits, ward(from) ? 0.5 : 1);
			hits += counts;
			noise += points * counts / need;
			sound(middle(), body.kind().hurt, 1.3, 0.8 + random() * 0.3);
			int now = Math.min(stages, (int) (hits * stages / need + 1e-6));
			if (now == stage) {
				body.play("hit");
				bits(middle(), body.kind().bits, 8, 0.7, 0.1);
				return;
			}
			breaks(now);
		}

		/** Old runes on whatever matters to him. They take half of a hit, until the room is too loud for them to hold. */
		private boolean ward(ServerPlayer from) {
			int quarter = Unrest.quarter(noise / ENOUGH);
			if (quarter == 0 || !id.equals("shelf") && !id.equals("table") && !id.equals("orrery") || caught || random() > WARDS[quarter]) {
				caught = false;
				return false;
			}
			boolean holds = random() > FAILS[quarter];
			caught = holds;
			boolean shelf = id.equals("shelf");
			Vec3 to = shelf ? out() : from.position().subtract(at()).multiply(1, 0, 1).normalize(), along = new Vec3(-to.z, 0, to.x);
			double side = shelf ? Math.max(-1.6, Math.min(1.6, from.position().subtract(at()).dot(along))) : 0;
			Vec3 rim = at().add(to.scale(shelf ? 0.5 : 1.7)).add(along.scale(side)).add(0, shelf ? 2 : 1.4, 0);
			float faces = yaw(Vec3.ZERO, to);
			if (holds) {
				Rite.circle(rim, 1.25, 1).stand(faces).open(0, 0.1).fill(0.15, 0.4, 0.2).shatter(0.5, 0.4).send(level);
				sound(rim, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6, 0.8 + random() * 0.2);
			} else { // it tries
				Rite.circle(rim, 1.25, 1).stand(faces).open(0, 0.05).blinks().shakes(0.35).fill(0.1, 0.05, 0.2).shatter(0.18, 0.7).send(level);
				Rite.send(level, Rite.ARCS, null, rim, 0.4, rim.x, rim.y, rim.z, 1.3, 4, Rite.SKY, 0.04);
				sound(rim, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.4, 0.7 + random() * 0.2);
			}
			return holds;
		}

		private void breaks(int now) {
			stage = now;
			boolean shelf = id.equals("shelf");
			sound(middle(), body.kind().dies, 2, shelf ? 0.6 : 0.8);
			if (shelf || stage == stages) {
				sound(middle(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 0.7, 0.7);
			}
			Rite.burst(level, middle(), 0, shelf ? 46 : 20, 5, 1.6, 0.26, id.equals("jar") ? Rite.SKY : Rite.WOOD, false, 0.2, 9, shelf ? 2.6 : 1, shelf ? 4 : 1);
			if (stage < stages) {
				body.become(look()).play("hit");
				return;
			}
			if (id.equals("jar") || id.equals("orrery")) { // there was a little of it in there
				Rite.circle(middle(), 1.6, 1).stand(yaw).open(0, 0.1).shatter(0.25, 0.7).send(level);
				Rite.send(level, Rite.ARCS, null, middle(), 0.8, middle().x, middle().y, middle().z, 2.2, 6, Rite.SKY, 0.05);
			}
			Library.open(level, at(), shelf ? 3 : 1.6);
			settle();
		}

		/** Nobody can hit it any more. */
		private void settle() {
			if (body != null) {
				body.discard();
				body = null;
				rest = Actor.place(level, look(), at(), yaw, "idle");
			}
		}

		/** Into the room. */
		Vec3 out() {
			return way(yaw + 180);
		}

		Vec3 front() {
			return at().add(out().scale(id.equals("shelf") ? 0.6 : 0));
		}

		/** Nobody has touched it. */
		boolean isWhole() {
			return body != null && stage == 0;
		}

		boolean isStanding() {
			return body != null;
		}

		void quake() {
			if (body != null) {
				body.play("quake");
			}
		}

		void rattle() {
			if (body != null) {
				body.play("rattle");
			}
		}

		/** The ladder comes down by itself. Returns whether it still stood there to do that. */
		boolean topples() {
			if (!isWhole() || part != Part.STUDY) {
				return false;
			}
			noise += points * (1 - hits / need);
			settle();
			rest.play("topple");
			sound(middle(), SoundEvents.LADDER_BREAK, 1.6, 0.5);
			return true;
		}

		void lies() {
			stage = stages;
			rest.discard();
			rest = Actor.place(level, look(), at(), yaw, "idle");
			Vec3 lands = at().add(out().scale(5));
			Rite.burst(level, lands.add(0, 0.3, 0), 0, 30, 4, 1.2, 0.2, Rite.WOOD, true, 0.3, 7, 3, 0.3);
			sound(lands, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 0.7, 0.8);
			Library.open(level, at(), 1.6);
		}

		boolean stands() {
			return !unmade && stage < stages;
		}

		void unmake() {
			unmade = true;
			settle();
			rest.discard();
			Library.open(level, at(), id.equals("shelf") ? 3 : 1.6);
		}
	}

	List<Piece> furniture() {
		return pieces;
	}

	long fallenLadders() {
		return pieces.stream().filter(piece -> piece.id.equals("ladder") && !piece.isWhole()).count();
	}

	/** Everyone who's still on their feet. */
	List<ServerPlayer> upright() {
		return Dungeon.fighters(level).stream().filter(Dungeon::isUp).toList();
	}

	List<Piece> shelves() {
		return pieces.stream().filter(piece -> piece.id.equals("shelf") && !piece.unmade && Math.abs(piece.x) > 26).toList();
	}

	private void study() {
		Vec3 at = main().position();
		if (at.distanceTo(DESK) > 0.05) {
			main().teleportTo(DESK.x, DESK.y, DESK.z);
		}
		main().setDeltaMovement(Vec3.ZERO);
		if (ticks % 70 == 0) {
			sound(DESK, SoundEvents.BOOK_PAGE_TURN, 1.6, 0.8 + random() * 0.3);
		}
		if (leaked < LEAKS.length && noise >= ENOUGH * LEAKS[leaked]) {
			emerge(leaked < 2 ? Beasts.CLUSTER : Beasts.ENTANGLED, leaked > 0); // the first one shows where they come from
			if (leaked++ > 0) {
				speak("Not now...");
			}
			nextShade = ticks + 500;
		} else if (leaked > 1 && ticks >= nextShade && shadesLeft(2) > 0) {
			emerge(Beasts.CLUSTER, true);
			nextShade = ticks + 500;
		}
		unrest.tick(Math.min(1, noise / ENOUGH));
		if (noise >= ENOUGH) {
			turns();
		}
	}

	// ---- What stops them from hurting him ----

	private final Map<UUID, Integer> pushed = new HashMap<>();
	private int answered;

	@Override
	void warded(Hero hero, Mob mob, Hit hit) {
		if (mob != main() || part != Part.STUDY || Cutscenes.isPlaying()) {
			return;
		}
		ServerPlayer player = hero.player;
		Vec3 heart = mob.position().add(0, 1.4, 0), to = player.getEyePosition().subtract(heart).normalize(), rim = heart.add(to.scale(1.6));
		if (ticks - answered < 6) {
			return;
		}
		answered = ticks;
		// He doesn't even look up. It's just there, and gone again.
		Rite.circle(rim, 1.3, 1).stand(yaw(heart, player.position())).open(0, 0.1).fill(0.1, 0.3, 0.2).shatter(0.35, 0.5).send(level);
		sound(rim, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6, 0.6 + random() * 0.2);
		if (hit.kind != Formulas.Kind.PROJECTILE && player.distanceTo(mob) < 5.5) {
			if (ticks - pushed.getOrDefault(player.getUUID(), -100) >= 20) {
				pushed.put(player.getUUID(), ticks);
				hero.push(Spell.away(mob.position(), player).scale(0.95).add(0, 0.3, 0));
				hero.noFallFor(40);
			}
		}
		Piece jar = bent > 0 ? null : pieces.stream().filter(piece -> piece.id.equals("jar") && piece.body != null).min(java.util.Comparator.comparingDouble(piece -> piece.at().distanceTo(player.position()))).orElse(null);
		if (jar != null) { // the first one shows what does work
			bent++;
			Vec3 end = jar.middle();
			Rite.send(level, Rite.SHOT, null, rim, 1.2, rim.x, rim.y, rim.z, end.x, end.y, end.z, 0.45, Rite.SKY, 1.5);
			Foe.later(9, () -> {
				if (part == Part.STUDY && jar.body != null) {
					noise += jar.points * (1 - jar.hits / (double) jar.need);
					jar.breaks(jar.stages);
				}
			});
		} else if (hit.kind == Formulas.Kind.PROJECTILE) {
			Bolt.from(mob).at(rim).speed(0.55).size(0.15).range(6).gravity(0.05).look(Items.ARROW, Net.Prop.TUMBLE, 1).quiet().only(anyone -> false).fire(to.add((random() - 0.5) * 2, 0.7, 0));
		}
	}

	@Override
	void landed(Hero hero, Mob mob, float damage) {
		if (mob == main()) {
			magic.hurt(damage);
			return;
		}
		for (Piece piece : pieces) {
			if (piece.body == mob) {
				mob.setHealth(mob.getMaxHealth());
				if (part == Part.STUDY) {
					piece.hit(hero.player);
				}
				return;
			}
		}
		magic.landed(mob);
	}

	@Override
	float soften(Hero hero, Mob mob, Hit hit) {
		return mob == main() ? magic.soften(hero, hit) : 1;
	}

	// ---- What gets out of him ----

	private final List<Beast> shades = new ArrayList<>();
	private int nextShade, coming;

	private static int weight(Beasts.Kind kind) {
		return kind == Beasts.MASS ? 3 : 1;
	}

	int shadesLeft(int most) {
		return most - coming - shades.stream().mapToInt(shade -> weight(shade.kind())).sum();
	}

	private void manifest() {
		if (ticks < nextShade || brain().isAttacking() && !magic.isPlain(brain().doing())) {
			return;
		}
		int stage = stage(), left = shadesLeft(stage == 1 ? 3 : stage == 3 ? 5 : 6);
		if (left <= 0) {
			nextShade = ticks + 60;
			return;
		}
		double roll = random();
		Beasts.Kind kind = stage == 1 ? roll < 0.75 ? Beasts.CLUSTER : Beasts.ENTANGLED : roll < 0.45 ? Beasts.CLUSTER : roll < 0.82 || left < 3 ? Beasts.ENTANGLED : Beasts.MASS;
		emerge(kind, random() < 0.4);
		nextShade = ticks + (stage == 1 ? 320 : stage == 3 ? 220 : 170);
	}

	/** It always comes out of him: strands first, then something at the end of them, and then they tear. close is when they reach for somebody. */
	void emerge(Beasts.Kind kind, boolean close) {
		Mob him = main();
		Vec3 from = part == Part.STUDY ? Library.ROOM.at(0, 0, -18) : him.position();
		Vec3 at = around(from, part == Part.STUDY ? 0 : 3.6, part == Part.STUDY ? 4 : 6);
		List<ServerPlayer> up = upright();
		if (close && !up.isEmpty()) {
			Vec3 near = up.get((int) (random() * up.size())).position();
			at = around(near, kind == Beasts.MASS ? 5 : 3.6, kind == Beasts.MASS ? 7 : 5.6);
			sound(at, SoundEvents.SCULK_CATALYST_BLOOM, 1.6, 0.6); // so they know before it's there
		}
		double size = kind == Beasts.MASS ? 2.4 : kind == Beasts.ENTANGLED ? 1.6 : 1.1;
		Vec3 there = at;
		Rite.send(level, Rite.EMERGE, him, him.position(), 5.6, 0, 1.5, -0.1, at.x, at.y, at.z, size);
		sound(him.position(), SoundEvents.WARDEN_HEARTBEAT, 2, 0.6);
		sound(him.position(), SoundEvents.SCULK_CATALYST_BLOOM, 1.6, 0.5);
		coming += weight(kind);
		Part when = part;
		brain().after(42, () -> {
			coming -= weight(kind);
			if (when == part) {
				Beast shade = shade(kind, there, "emerge", 40);
				shade.once = random() < 0.2;
			}
		});
	}

	Beast shade(Beasts.Kind kind, Vec3 at, String move, int busy) {
		Foe foe = Dungeon.raise(level, kind, kind.id, at, Math.max(1, strength - 2), Dungeon.layout().boss.id, 0.7F);
		Beast shade = (Beast) foe.mob;
		shade.play(move);
		Brain.of(shade).breathe(busy + 6);
		shade.setNoAi(true);
		Foe.later(busy, () -> shade.setNoAi(false));
		sound(at, SoundEvents.SCULK_SHRIEKER_SHRIEK, 0.5, 0.6);
		shades.add(shade);
		return shade;
	}

	/** They were his. Black dust goes back to where it came from. */
	private void returns(Beast shade) {
		Vec3 from = shade.position().add(0, shade.getBbHeight() / 2, 0), to = main().position().add(0, 1.4, 0);
		Rite.burst(level, from, 0, (int) (30 * shade.getBbWidth()), 3, 1, 0.3, Rite.DARK, false, 0.3, 0, shade.getBbWidth(), 1);
		if (to.distanceTo(from) < 60) {
			for (int i = 0; i < 3 + shade.getBbWidth(); i++) {
				Rite.send(level, Rite.SHOT, null, from, 2, from.x + random() - 0.5, from.y + random() - 0.5, from.z + random() - 0.5, to.x, to.y, to.z, 0.8 + i * 0.12, Rite.DARK, 0.6 + random() * 2);
			}
		}
	}

	private void shades() {
		shades.removeIf(shade -> {
			if (shade.isAlive() && !shade.isRemoved()) {
				return false;
			}
			returns(shade);
			return true;
		});
	}

	// ---- He turns around ----

	private void turns() {
		next(Part.TURNS);
		pieces.forEach(Piece::settle);
		scene("elias_turning", tick -> {
			if (tick == 0) {
				plays("elias", "turning", 9);
				unrest.drop();
			}
			unrest.move();
			if (tick == 20) { // all of it comes down at once
				Rite.circle(at(0, 2.2, -19.9), 3, 1).stand(0).open(0, 0.05).fill(0.2, 0.3, 0.3).shatter(0.4, 0.9).send(level);
				sound(at(0, 2, -20), SoundEvents.GLASS_BREAK, 2, 0.5);
				sound(at(0, 2, -20), SoundEvents.AMETHYST_CLUSTER_BREAK, 2, 0.6);
			}
			if (tick == 62) {
				sound(at(0, 2, -22), SoundEvents.WOOL_STEP, 2, 0.6);
			}
		}, () -> {
			sceneEnds();
			unrest.settle();
			next(Part.FIRST);
			brain().only(1, magic.first()).pause(16);
			appear("elias", at(0, 0, -20.7), 0);
			spoke = ticks;
			nextShade = ticks + 220;
		});
	}

	// ---- The Apparition ----

	private void apparition() {
		next(Part.APPARITION);
		unrest.clear(); // it's all in what he pulls in now
		scene("elias_apparition", tick -> {
			double t = tick / 20.0;
			Vec3 middle = at(0, 0, 0);
			if (tick == 0) {
				plays("elias", "apparition", 0);
				plays("elizabeth", "apparition", 0);
				plays("held_book", "apparition", 0);
				plays("scene_floats", "apparition", 0);
				Rite.circle(middle, 9, 1).open(0.6, 2.4).fill(0.1, 0.4, 3).spin(0.7).shatter(6.6, 0.8).send(level);
				Rite.circle(at(0, 7.4, 0), 4.6, 1).open(0.6, 2.4).fill(0.05, 0.2, 3).spin(-1.4).shatter(6.6, 0.8).send(level);
				Rite.circle(at(0, 2.6, -2.2), 3.6, 1).stand(0).open(0.6, 2.4).spin(1.6).fill(0, 0.12, 3).shatter(6.6, 0.8).send(level);
				Rite.send(level, Rite.STREAM, null, middle, 6.7, middle.x, middle.y, middle.z, 14, 5, 110, Rite.SKY);
				sound(middle, SoundEvents.BEACON_ACTIVATE, 3, 0.5);
			}
			if (t > 0.8 && t < 6.6) {
				if (tick % 10 == 0) {
					sound(middle, SoundEvents.BREEZE_IDLE_AIR, 2, 0.5 + t * 0.12);
				}
				for (ServerPlayer player : Dungeon.fighters(level)) {
					Vec3 out = middle.subtract(player.position()).multiply(1, 0, 1);
					if (out.length() > 5.6 && tick % 2 == 0) {
						player.setDeltaMovement(out.normalize().scale(0.12 + 0.05 * t).add(0, Math.min(0, player.getDeltaMovement().y), 0));
						player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(player));
					}
				}
			}
			if (tick == 132) { // and it stops
				sound(middle, SoundEvents.BEACON_DEACTIVATE, 3, 0.5);
				sound(middle, SoundEvents.CHISELED_BOOKSHELF_BREAK, 2, 0.5);
			}
			if (tick == 142) {
				prop("book_seat", at(5.4, 0, -2.2), 208, "idle");
				Rite.motes(level, null, at(5.4, 0.4, -2.2), 11.5, 1.1, 2.8, 10, 0.08, Rite.WARM);
				sound(at(5.4, 1, -2.2), SoundEvents.AMETHYST_BLOCK_CHIME, 1.4, 1.4);
			}
			if (tick == 390) {
				props.stream().filter(prop -> prop.look().equals("book_seat")).toList().forEach(this::gone);
			}
			if (tick == 330) {
				sound(middle, SoundEvents.WARDEN_HEARTBEAT, 2, 0.7);
			}
			if (tick == 400) { // he holds himself together
				Rite.circle(middle, 2.8, 3).open(0, 0.8).fill(0.1, 0.3, 1).spin(0.9).last(5.8).send(level);
				Rite.circle(at(0, 1.5, 0), 1.7, 3).open(0, 0.8).spin(-2).fill(0, 0.05, 1).last(5.8).send(level);
				Rite.circle(at(0, 2.6, 0), 1.3, 3).open(0, 0.8).spin(2).fill(0, 0.05, 1).last(5.8).send(level);
				sound(middle, SoundEvents.RESPAWN_ANCHOR_CHARGE, 2, 0.6);
			}
		}, () -> {
			sceneEnds();
			next(Part.SECOND);
			brain().only(1, magic.second()).pause(14);
			appear("elias", at(0, 0, 0), 0);
			spoke = ticks;
		});
	}

	// ---- The schoolyard ----

	private final List<Actor> yard = new ArrayList<>();
	private boolean alive;

	private void yard(boolean alive) {
		if (!yard.isEmpty() && this.alive == alive) {
			return;
		}
		this.alive = alive;
		yard.forEach(Actor::discard);
		yard.clear();
		String how = alive ? "alive" : "dead";
		yard.add(scenery(Library.YARD, "yard_far_" + how, 0, 0, 0));
		yard.add(scenery(Library.YARD, "yard_bench_" + how, 0, 0, 0));
		yard.add(scenery(Library.YARD, "tree_" + how, 0, 0, -10));
	}

	private static final double SLAM = 7.6;

	/** He takes the library apart, and the same circle comes back for what he remembers. */
	private void separation() {
		next(Part.SEPARATION);
		yard(true);
		Library.wither(level, 0, 99, false);
		scene("elias_separation", tick -> {
			double t = tick / 20.0;
			if (tick == 0) {
				plays("elias", "separation", 0);
				double[] across = {-1, 1, -0.5, 0.7, -0.9, 0.3};
				for (int i = 0; i < 6; i++) {
					double h = 0.3 + i * 0.42;
					Rite.circle(at(across[i] * 7, 2 + i * 37 % 5, -3 - i % 3 * 2), 1.6 + i % 3 * 0.7, 3).stand(-across[i] * 23).open(h, 0.3).shatter(h + 1.1, 0.7).spin(2).send(level);
				}
				Rite.circle(at(0, 9, -8.5), 11, 3).stand(0).open(2.8, 1.8).fill(0.05, 0.35, SLAM).spin(0.9).thick(1.1).shakes(0.1).drift(new Vec3(0, 0, 16.9), SLAM).grow(30, SLAM, 1.2).last(10.2).send(level);
				Rite.send(level, Rite.WAVE, null, at(0, 0, -8.5), 11, at(0, 0, 0).x, at(0, 0, 0).y, -8.5, 16.9, 27, 20, SLAM, 2.6);
			}
			if (tick > 60 && t < SLAM && tick % 14 == 0) {
				sound(at(0, 6, -8), SoundEvents.BEACON_AMBIENT, 3, 0.5 + t * 0.1);
				sound(at(0, 6, -8), SoundEvents.AMETHYST_BLOCK_RESONATE, 2, 0.5 + t * 0.12);
			}
			if (t == SLAM) {
				sound(at(0, 4, 0), SoundEvents.WARDEN_SONIC_BOOM, 4, 0.5);
				sound(at(0, 4, 0), SoundEvents.GENERIC_EXPLODE.value(), 3, 0.5);
			}
			if (tick == 206) {
				List.copyOf(props).forEach(this::gone);
				go(Library.YARD, 11);
				plays("elias", "separation", 10.3);
			}
			if (tick == 260) { // it isn't done
				Rite.circle(at(0, 5, 28), 15, 3).stand(0).open(0, 0.3).fill(0, 0.05, 2).spin(2.4).thick(1.2).shakes(0.05).drift(new Vec3(0, 0, -10), 0).grow(0.9, 0, 3.4).last(3.45).send(level);
				sound(at(0, 3, 10), SoundEvents.BEACON_AMBIENT, 4, 1.4);
			}
			if (tick > 260 && tick <= 328) {
				double was = 38 - (tick - 261) * 0.5, now = 38 - (tick - 260) * 0.5; // everything it has passed is dead
				Library.wither(level, now, tick == 261 ? 99 : was, true);
			}
			if (tick == 328) {
				dead();
				Rite.burst(level, at(0, 1.4, -6), 0, 200, 22, 0.8, 0.3, Rite.FADED, false, 0, 0, 0, 0);
				Rite.send(level, Rite.LEAVES, null, at(0, 0, -10), 9, at(0, 0, 0).x, at(0, 0, 0).y, -10, 8, 9, 330, Rite.LEAF);
				sound(at(0, 2, -6), SoundEvents.BEACON_DEACTIVATE, 3, 0.5);
			}
			if (tick > 328 && tick % 12 == 0) {
				sound(at(0, 5, -10), SoundEvents.AZALEA_LEAVES_FALL, 2, 0.6);
			}
		}, () -> {
			sceneEnds();
			go(Library.YARD, 11);
			dead();
			next(Part.YARD);
			main().setHealth(main().getMaxHealth() * 0.02F);
			brain().only(1, magic.third()).pause(8);
			appear("elias", at(0, 0, -6), 0);
			spoke = ticks;
		});
	}

	private void dead() {
		Library.wither(level, 0, 99, true);
		yard(false);
	}

	// ---- The Memory ----

	private void memory() {
		next(Part.MEMORY);
		scene("elias_memory", tick -> {
			double t = tick / 20.0;
			if (tick == 0) {
				for (String look : List.of("elias", "elias_student", "elizabeth", "bouquet", "bouquet_withered")) {
					plays(look, "memory", 0);
				}
				for (int i = 0; i < 6; i++) { // the storm, before it stops
					Rite.circle(at(Math.cos(i * 2.4) * 9, 0, 6 + Math.sin(i * 2.4) * 8), 3.6, 4).open(i * 0.4, 0.4).fill(0.2, 0.5, 2).shatter(4, 0.4).send(level);
				}
				Rite.send(level, Rite.TENDRILS, null, at(0, 1.8, 7), 5.4, at(0, 0, 0).x, at(0, 1.8, 0).y, 7, 3);
			}
			if (tick < 84 && tick % 16 == 0) {
				sound(at(0, 2, 4), SoundEvents.WARDEN_HEARTBEAT, 3, 0.7);
			}
			if (tick == 100) {
				Rite.motes(level, null, at(0, 0.2, -4.4), 16, 1.4, 3.4, 16, 0.07, Rite.WARM);
				sound(at(0, 1, -4.4), SoundEvents.AMETHYST_BLOCK_CHIME, 1.6, 1.3);
			}
			if (tick >= 176 && tick <= 260) { // it's as green as it was, for as long as he believes it
				Library.wither(level, (tick - 176) * 0.55, (tick - 175) * 0.55, false);
			}
			if (tick == 200) {
				yard(true);
				Rite.send(level, Rite.LEAVES, null, at(0, 0, -6), 11, at(0, 0, 0).x, at(0, 0, 0).y, -6, 11, 10, 90, Rite.SPRING);
				sound(at(0, 4, -10), SoundEvents.AZALEA_LEAVES_PLACE, 2, 0.8);
			}
			if (tick == 416) {
				sound(at(0, 1, -4), SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6, 0.6);
			}
			if (tick >= 424 && tick <= 480) {
				Library.wither(level, (tick - 424) * 0.8, (tick - 423) * 0.8, true);
				if (tick % 6 == 0) {
					Rite.burst(level, at(0, 1.2, -4), 0, 14, 0.8, 1.6, 0.12, Rite.ASH, false, 0, 3, 0.8, 0.8);
				}
			}
			if (tick == 436) {
				dead();
				Rite.send(level, Rite.LEAVES, null, at(0, 0, -10), 6, at(0, 0, 0).x, at(0, 0, 0).y, -10, 8, 9, 200, Rite.LEAF);
			}
			if (tick == 470) {
				Rite.motes(level, null, at(0, 0.2, -4), 3, 0.7, 2.4, 50, 0.11, Rite.ASH);
				sound(at(0, 1, -4), SoundEvents.WITHER_SKELETON_HURT, 0.6, 0.5);
			}
			if (t == 28) {
				sound(at(0, 2, -2), SoundEvents.WARDEN_HEARTBEAT, 3, 0.6);
			}
		}, () -> {
			sceneEnds();
			abyss();
			go(Library.VOID, 13);
			next(Part.VOID);
			main().setHealth(main().getMaxHealth());
			main().setCustomName(Component.literal("The Hollow Valentine"));
			brain().only(1, last.attacks()).pause(10);
			appear("elias_hollow", at(0, 0, 0), 0);
			brain().breathe(50);
			sound(at(0, 2, 0), SoundEvents.WARDEN_ROAR, 3, 0.5);
			speak("You have tired me long enough.");
		});
	}

	private boolean built;

	private void abyss() {
		if (!built) {
			built = true;
			for (String look : List.of("void_near", "void_far", "void_floats")) {
				scenery(Library.VOID, look, 0, 0, 0);
			}
			scenery(Library.VOID, "tree_void", 0, 0, -8);
		}
	}

	// ---- The Reunion ----

	private static final int HOME = 922;

	private void reunion() {
		next(Part.REUNION);
		scene("elias_reunion", tick -> {
			if (tick == 0) {
				for (String look : List.of("elias_hollow", "elias", "elias_student", "elizabeth")) {
					plays(look, "reunion", 0);
				}
				Rite.send(level, Rite.TENDRILS, null, at(-0.6, 2, 0), 15, at(-0.6, 0, 0).x, at(0, 2, 0).y, 0, 2.4);
			}
			if (tick == 146) {
				sound(at(5, 1, 0), SoundEvents.AMETHYST_BLOCK_CHIME, 2, 1.2);
			}
			if (tick == 470) {
				sound(at(0, 1, 0), SoundEvents.BEACON_DEACTIVATE, 1, 0.6);
			}
			if (tick == 628) { // she's the light in here
				Rite.motes(level, null, at(3.7, 0.2, 0), 8, 0.8, 4, 70, 0.11, Rite.WARM);
				sound(at(3.7, 1, 0), SoundEvents.AMETHYST_BLOCK_RESONATE, 2, 0.8);
			}
			if (tick == 730) {
				sound(at(3.7, 1, 0), SoundEvents.WOOL_FALL, 2, 0.6);
			}
			if (tick == 856) {
				Rite.motes(level, null, at(3.8, 0.1, 0), 3.4, 0.5, 4, 90, 0.09, Rite.LAST);
			}
			if (tick == HOME) {
				List.copyOf(props).forEach(this::gone);
				go(Library.ROOM, -6);
				plays("elias_student", "reunion", HOME / 20.0);
				plays("scene_floats", "reunion", HOME / 20.0);
				Rite.motes(level, null, at(3.8, 0.1, 0), 2.4, 0.5, 4, 60, 0.09, Rite.LAST);
			}
			if (tick > HOME + 20 && tick < HOME + 90 && tick % 13 == 0) {
				sound(at(random() * 16 - 8, 0, -10 + random() * 12), SoundEvents.BOOK_PUT, 1.4, 0.6 + random() * 0.3);
			}
		}, () -> {
			sceneEnds();
			go(Library.ROOM, -6);
			over = true;
			Vec3 at = at(0, 0, -12);
			main().teleportTo(at.x, at.y, at.z);
			brain().seal(false);
			main().kill(level);
		});
	}

	// ---- When he's out of health ----

	@Override
	boolean refuseDeath(Mob mob) {
		if (pieces.stream().anyMatch(piece -> piece.body == mob)) {
			mob.setHealth(mob.getMaxHealth());
			return true;
		}
		if (mob != main() || over) {
			return false;
		}
		mob.setHealth(1);
		if (part == Part.FIRST) {
			mob.setHealth(mob.getMaxHealth() * INTERRUPTED); // it can't be skipped
		} else if (part == Part.SECOND || part == Part.VOID) {
			boolean second = part == Part.SECOND;
			next(second ? Part.SEPARATION : Part.REUNION);
			brain().halt(true).seal(true);
			Foe.later(1, second ? this::separation : this::reunion); // not in the middle of somebody's swing
		}
		return true;
	}

	@Override
	boolean isLast(Mob mob) {
		return mob == main() && over;
	}

	// ---- What the bar says ----

	@Override
	protected List<Double> marks() {
		return part == Part.STUDY ? List.of(LEAKS[0], LEAKS[1], LEAKS[2]) : part == Part.FIRST ? List.of(0.6) : part == Part.VOID ? List.of(0.5) : List.of();
	}

	@Override
	protected void dress(Bar bar) {
		bar.color = part == Part.YARD ? RED : part == Part.VOID ? BLACK : BLUE;
		if (part == Part.STUDY) {
			bar.name = "Disruption";
			bar.color = WOOD;
			bar.part = (float) Math.min(1, noise / ENOUGH);
			bar.sealed = false;
		} else if (part == Part.VOID) {
			bar.name = "The Hollow Valentine";
		}
	}

	@Override
	protected String hint() {
		return switch (part) {
			case STUDY -> noise < 20 ? "Nothing reaches him. Break something" : "";
			case YARD -> "He can't be stopped here. Survive for " + (LASTS - since + 19) / 20 + "s";
			case FIRST, SECOND, VOID -> magic.hint();
			default -> "";
		};
	}

	@Override
	public String part() {
		return part.name();
	}

	@Override
	public void hurry(double much) {
		noise = ENOUGH * much;
	}

	@Override
	public void hurry() {
		switch (part) {
			case STUDY -> noise = ENOUGH;
			case FIRST -> main().setHealth(main().getMaxHealth() * INTERRUPTED);
			case SECOND, VOID -> main().hurtServer(level, level.damageSources().genericKill(), 1000000);
			case YARD -> since = LASTS;
			default -> {
			}
		}
	}
}
