package net.sean.dungeonmod;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Everything the server and the players' games tell each other. */
public final class Net {
	private static final Gson GSON = new Gson();

	/** Shapes on the ground, by what they mean for you: red hurts, blue is a player's own, blue-green heals, and gold is a place to stand. */
	public static final int HARM = 0xFF2E2E, OWN = 0x3D8BFF, HEAL = 0x2FE0C0, STAND = 0xFFD35C;

	/** The player pressed one of the class buttons. */
	public record Press(int slot) implements CustomPacketPayload {
		public static final Type<Press> TYPE = new Type<>(DungeonMod.id("press"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Press> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, Press::slot, Press::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** The player picked something on a screen, see register for all of them: floor, class, learn, equip, reset, boon, skip, salvage or reforge, or let go of a drawn bow. */
	public record Act(String what, String which) implements CustomPacketPayload {
		public static final Type<Act> TYPE = new Type<>(DungeonMod.id("act"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Act> CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, Act::what, ByteBufCodecs.STRING_UTF8, Act::which, Act::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** News for one player, by topic, see DungeonModClient.hear for all of them: sheet, progress, offer, cutscene, votes, level, blessed. */
	public record Tell(String topic, String text) implements CustomPacketPayload {
		public static final Type<Tell> TYPE = new Type<>(DungeonMod.id("tell"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Tell> CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, Tell::topic, ByteBufCodecs.stringUtf8(262144), Tell::text, Tell::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Someone started a move. Everyone nearby sees it, and the player doing it also gets pushed. */
	public record Play(int entity, int move) implements CustomPacketPayload {
		public static final Type<Play> TYPE = new Type<>(DungeonMod.id("play"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Play> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, Play::entity, ByteBufCodecs.VAR_INT, Play::move, Play::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** A whole pose for a 3D weapon, see Motion. motion is 0 to end it, ticks is how long all of it takes, and start is where to begin. */
	public record Form(int entity, int motion, float ticks, float start) implements CustomPacketPayload {
		public static final Type<Form> TYPE = new Type<>(DungeonMod.id("form"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Form> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Form::entity, ByteBufCodecs.VAR_INT, Form::motion,
				ByteBufCodecs.FLOAT, Form::ticks, ByteBufCodecs.FLOAT, Form::start, Form::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/**
	 * A spell from the spells package, see client/SpellView. from and until are seconds of it to show, dist and rise are where it's aimed
	 * from the caster's feet, shot picks one of a basic attack's three or is -1, and path is where something that bounces goes.
	 */
	public record Cast(int entity, String id, int rarity, int shot, float from, float until, double x, double y, double z, float yaw, float dist, float rise, int flags,
			List<Integer> mobs, List<Float> path, String choices) implements CustomPacketPayload {
		/** FREE: drawn exactly as designed, without fitting it to the aim. STAYS: doesn't go along with the caster. FROZEN: or with the enemies. */
		public static final int FREE = 1, STAYS = 2, FROZEN = 4, AGAIN = 8, FLOATS = 16, TURNS = 32;
		public static final Type<Cast> TYPE = new Type<>(DungeonMod.id("cast"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Cast> CODEC = StreamCodec.of((buf, c) -> {
			buf.writeVarInt(c.entity);
			buf.writeUtf(c.id);
			buf.writeVarInt(c.rarity);
			buf.writeVarInt(c.shot + 1);
			buf.writeFloat(c.from);
			buf.writeFloat(c.until);
			buf.writeDouble(c.x);
			buf.writeDouble(c.y);
			buf.writeDouble(c.z);
			buf.writeFloat(c.yaw);
			buf.writeFloat(c.dist);
			buf.writeFloat(c.rise);
			buf.writeVarInt(c.flags);
			buf.writeVarInt(c.mobs.size());
			c.mobs.forEach(buf::writeVarInt);
			buf.writeVarInt(c.path.size());
			c.path.forEach(buf::writeFloat);
			buf.writeUtf(c.choices);
		}, buf -> {
			int entity = buf.readVarInt();
			String id = buf.readUtf();
			int rarity = buf.readVarInt(), shot = buf.readVarInt() - 1;
			float from = buf.readFloat(), until = buf.readFloat();
			double x = buf.readDouble(), y = buf.readDouble(), z = buf.readDouble();
			float yaw = buf.readFloat(), dist = buf.readFloat(), rise = buf.readFloat();
			int flags = buf.readVarInt();
			List<Integer> mobs = new java.util.ArrayList<>();
			for (int i = buf.readVarInt(); i > 0; i--) {
				mobs.add(buf.readVarInt());
			}
			List<Float> path = new java.util.ArrayList<>();
			for (int i = buf.readVarInt(); i > 0; i--) {
				path.add(buf.readFloat());
			}
			return new Cast(entity, id, rarity, shot, from, until, x, y, z, yaw, dist, rise, flags, mobs, path, buf.readUtf());
		});

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Who someone is holding on to, and how, see Grip. An empty list lets go. */
	public record Held(int owner, int how, List<Integer> mobs) implements CustomPacketPayload {
		public static final Type<Held> TYPE = new Type<>(DungeonMod.id("held"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Held> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Held::owner, ByteBufCodecs.VAR_INT, Held::how,
				ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Held::mobs, Held::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** An enemy knocked flat, which way, and for how long. */
	public record Fell(int mob, float x, float z, int ticks) implements CustomPacketPayload {
		public static final Type<Fell> TYPE = new Type<>(DungeonMod.id("fell"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Fell> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Fell::mob, ByteBufCodecs.FLOAT, Fell::x,
				ByteBufCodecs.FLOAT, Fell::z, ByteBufCodecs.VAR_INT, Fell::ticks, Fell::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** The red sash between someone and their thrown swords. state is 1 when it's thrown and 0 when it's gone. */
	public record Sash(int owner, double x, double y, double z, int state) implements CustomPacketPayload {
		public static final Type<Sash> TYPE = new Type<>(DungeonMod.id("sash"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Sash> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Sash::owner, ByteBufCodecs.DOUBLE, Sash::x,
				ByteBufCodecs.DOUBLE, Sash::y, ByteBufCodecs.DOUBLE, Sash::z, ByteBufCodecs.VAR_INT, Sash::state, Sash::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Broken ground, for show. */
	public record Crack(double x, double y, double z, float radius, int ticks) implements CustomPacketPayload {
		public static final Type<Crack> TYPE = new Type<>(DungeonMod.id("crack"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Crack> CODEC = StreamCodec.composite(ByteBufCodecs.DOUBLE, Crack::x, ByteBufCodecs.DOUBLE, Crack::y,
				ByteBufCodecs.DOUBLE, Crack::z, ByteBufCodecs.FLOAT, Crack::radius, ByteBufCodecs.VAR_INT, Crack::ticks, Crack::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Something that grows, see Grow. */
	public record Growth(int kind, int key, double x, double y, double z, double x2, double y2, double z2, float size, int ticks, int seed) implements CustomPacketPayload {
		public static final Type<Growth> TYPE = new Type<>(DungeonMod.id("growth"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Growth> CODEC = StreamCodec.of((buf, g) -> {
			buf.writeVarInt(g.kind);
			buf.writeInt(g.key);
			buf.writeDouble(g.x);
			buf.writeDouble(g.y);
			buf.writeDouble(g.z);
			buf.writeDouble(g.x2);
			buf.writeDouble(g.y2);
			buf.writeDouble(g.z2);
			buf.writeFloat(g.size);
			buf.writeVarInt(g.ticks);
			buf.writeVarInt(g.seed);
		}, buf -> new Growth(buf.readVarInt(), buf.readInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readVarInt(), buf.readVarInt()));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Something Elias's magic does, see Rite. */
	public record Rite(int kind, int entity, int seed, float seconds, float[] values) implements CustomPacketPayload {
		public static final Type<Rite> TYPE = new Type<>(DungeonMod.id("rite"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Rite> CODEC = StreamCodec.of((buf, rite) -> {
			buf.writeVarInt(rite.kind);
			buf.writeVarInt(rite.entity + 1);
			buf.writeVarInt(rite.seed);
			buf.writeFloat(rite.seconds);
			buf.writeVarInt(rite.values.length);
			for (float value : rite.values) {
				buf.writeFloat(value);
			}
		}, buf -> {
			int kind = buf.readVarInt(), entity = buf.readVarInt() - 1, seed = buf.readVarInt();
			float seconds = buf.readFloat();
			float[] values = new float[Math.min(600, buf.readVarInt())];
			for (int i = 0; i < values.length; i++) {
				values[i] = buf.readFloat();
			}
			return new Rite(kind, entity, seed, seconds, values);
		});

		@Override
		public Type<Rite> type() {
			return TYPE;
		}
	}

	/** Wind and afterimages, see Assassin.Gust for the kinds and client/Gusts for how they look. Vanguard.Show has more of them, which client/Force draws. */
	public record Gust(int entity, int kind, int seed, int ticks, float power, int color, List<net.minecraft.world.phys.Vec3> points) implements CustomPacketPayload {
		public static final Type<Gust> TYPE = new Type<>(DungeonMod.id("gust"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Gust> CODEC = StreamCodec.of((buf, g) -> {
			buf.writeVarInt(g.entity);
			buf.writeVarInt(g.kind);
			buf.writeVarInt(g.seed);
			buf.writeVarInt(g.ticks);
			buf.writeFloat(g.power);
			buf.writeInt(g.color);
			buf.writeVarInt(g.points.size());
			for (net.minecraft.world.phys.Vec3 point : g.points) {
				buf.writeDouble(point.x);
				buf.writeDouble(point.y);
				buf.writeDouble(point.z);
			}
		}, buf -> {
			int entity = buf.readVarInt(), kind = buf.readVarInt(), seed = buf.readVarInt(), ticks = buf.readVarInt();
			float power = buf.readFloat();
			int color = buf.readInt(), many = Math.min(400, buf.readVarInt());
			List<net.minecraft.world.phys.Vec3> points = new java.util.ArrayList<>();
			for (int i = 0; i < many; i++) {
				points.add(new net.minecraft.world.phys.Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()));
			}
			return new Gust(entity, kind, seed, ticks, power, color, points);
		});

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** A number that pops off whoever got hit. */
	public record Number(int on, double x, double y, double z, int amount, int style, int color, int icon) implements CustomPacketPayload {
		public static final Type<Number> TYPE = new Type<>(DungeonMod.id("number"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Number> CODEC = StreamCodec.of((buf, n) -> {
			buf.writeVarInt(n.on);
			buf.writeDouble(n.x);
			buf.writeDouble(n.y);
			buf.writeDouble(n.z);
			buf.writeVarInt(n.amount);
			buf.writeVarInt(n.style);
			buf.writeInt(n.color);
			buf.writeVarInt(n.icon);
		}, buf -> new Number(buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readVarInt(), buf.readVarInt(), buf.readInt(), buf.readVarInt()));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/**
	 * An item in the air: a thrown axe, an orb, a harpoon. Sent every tick while it moves, and the game fills in between.
	 * owner and index say which floating orb it is, so that one isn't also drawn beside its owner. gone takes it away.
	 */
	public record Prop(int id, int item, int owner, int index, double x, double y, double z, float yaw, float pitch, int spin, float size, boolean gone) implements CustomPacketPayload {
		/** POINT faces where it's going, TUMBLE flips end over end, FLAT spins like a disc, and FLOAT turns slowly. */
		public static final int POINT = 0, TUMBLE = 1, FLAT = 2, FLOAT = 3;
		public static final Type<Prop> TYPE = new Type<>(DungeonMod.id("prop"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Prop> CODEC = StreamCodec.of((buf, p) -> {
			buf.writeVarInt(p.id);
			buf.writeVarInt(p.item);
			buf.writeInt(p.owner);
			buf.writeVarInt(p.index);
			buf.writeDouble(p.x);
			buf.writeDouble(p.y);
			buf.writeDouble(p.z);
			buf.writeFloat(p.yaw);
			buf.writeFloat(p.pitch);
			buf.writeVarInt(p.spin);
			buf.writeFloat(p.size);
			buf.writeBoolean(p.gone);
		}, buf -> new Prop(buf.readVarInt(), buf.readVarInt(), buf.readInt(), buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
				buf.readFloat(), buf.readFloat(), buf.readVarInt(), buf.readFloat(), buf.readBoolean()));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** A straight line in the air: a chain, a wire, an aiming beam. A new one with the same key takes the old one's place. */
	public record Line(int key, double x, double y, double z, double x2, double y2, double z2, float width, int color, int ticks) implements CustomPacketPayload {
		public static final Type<Line> TYPE = new Type<>(DungeonMod.id("line"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Line> CODEC = StreamCodec.of((buf, l) -> {
			buf.writeInt(l.key);
			buf.writeDouble(l.x);
			buf.writeDouble(l.y);
			buf.writeDouble(l.z);
			buf.writeDouble(l.x2);
			buf.writeDouble(l.y2);
			buf.writeDouble(l.z2);
			buf.writeFloat(l.width);
			buf.writeInt(l.color);
			buf.writeVarInt(l.ticks);
		}, buf -> new Line(buf.readInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
				buf.readFloat(), buf.readInt(), buf.readVarInt()));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Where the head of someone's flail is. Everyone's game draws the chain to it from that player's hand. high is for when it's spinning overhead. */
	public record Chain(int owner, double x, double y, double z, int color, boolean high, boolean gone) implements CustomPacketPayload {
		public static final Type<Chain> TYPE = new Type<>(DungeonMod.id("chain"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Chain> CODEC = StreamCodec.of((buf, c) -> {
			buf.writeVarInt(c.owner);
			buf.writeDouble(c.x);
			buf.writeDouble(c.y);
			buf.writeDouble(c.z);
			buf.writeInt(c.color);
			buf.writeBoolean(c.high);
			buf.writeBoolean(c.gone);
		}, buf -> new Chain(buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readInt(), buf.readBoolean(), buf.readBoolean()));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** A shape drawn on the ground. Ones that fill up are warnings: they land when they're full. */
	public record Mark(Area area, double y, int ticks, int color, boolean fills) implements CustomPacketPayload {
		public static final Type<Mark> TYPE = new Type<>(DungeonMod.id("mark"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Mark> CODEC = StreamCodec.of((buf, m) -> {
			buf.writeVarInt(m.area.shape().ordinal());
			buf.writeDouble(m.area.x());
			buf.writeDouble(m.area.z());
			buf.writeFloat(m.area.yaw());
			buf.writeFloat(m.area.a());
			buf.writeFloat(m.area.b());
			buf.writeDouble(m.y);
			buf.writeVarInt(m.ticks);
			buf.writeInt(m.color);
			buf.writeBoolean(m.fills);
		}, buf -> new Mark(new Area(Area.Shape.values()[buf.readVarInt()], buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat()),
				buf.readDouble(), buf.readVarInt(), buf.readInt(), buf.readBoolean()));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Every status on someone: which one, stacks and ticks left, over and over. */
	public record Effects(int entity, List<Integer> values) implements CustomPacketPayload {
		public static final Type<Effects> TYPE = new Type<>(DungeonMod.id("effects"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Effects> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, Effects::entity, ByteBufCodecs.VAR_INT.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list()), Effects::values, Effects::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Everything the HUD shows, in the order of Field. */
	public record Status(List<Integer> values) implements CustomPacketPayload {
		public static final Type<Status> TYPE = new Type<>(DungeonMod.id("status"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Status> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list()), Status::values, Status::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/**
	 * What you've found of the dungeon so far: width and depth, then a room number, state and kind for each cell,
	 * then x, z, direction and whether it's shut for each door. Rooms you haven't found are sent as 0.
	 */
	public record Chart(List<Integer> values) implements CustomPacketPayload {
		public static final Type<Chart> TYPE = new Type<>(DungeonMod.id("chart"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Chart> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list()), Chart::values, Chart::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** COOL is ticks left and FULL is how long it was. The four abilities are their place in Abilities.all(). */
	public enum Field {
		MANA, MAX_MANA, ULTIMATE, BUFFED, SHIELD, LEVEL, XP, XP_NEXT, POINTS,
		COOL_1, FULL_1, COOL_2, FULL_2, COOL_3, FULL_3, SKILL_1, SKILL_2, SKILL_3, SKILL_4,
		PHASE, READY, PLAYERS, READY_COUNT, SECONDS, COINS, FLOOR, UNLOCKED, CLEARED, NEEDED, BOSS, IN_PORTAL, ALIVE, OFFERS,
		ESSENCE, AETHER, DRAW, EXTRA, EXTRA_COOL, EXTRA_FULL, DOWN, REVIVE, MINI,
		/** Seconds until it falls apart, seconds so far, the deepest floor this player can enter, the ability they're picking someone for plus 1, and see Combos. */
		LEFT, TIME, DEEPEST, AIMING, COMBO, COMBO_WITH, COMBO_LEFT,
		/** Momentum out of 10, Guard Integrity plus 1 while a longsword is out, and percent of the time left to dash back. */
		MOMENTUM, GUARD, RETURN,
		/** The hammer's stage plus 1, how many are on the spear plus 1 while charging and percent of the charge left, the hooks' meter plus 1, and whether they're listening for a button. */
		HAMMER, LANCE, LANCE_LEFT, HOOKS, HOOKED,
		/** Where the chakram is, plus 1: 1 in the hand, 2 out, 3 coming back. And how many thrown weapons are still in something. */
		DISC, STUCK,
		/** Percent of Rend that's left. */
		REND,
		/** Percent of the time left to go straight to the axe's slam. */
		SLAM,
		/** Velocity in percent plus 1 while it's unlocked and on, whether it counts as full, and Flashstep's charges plus 1. */
		VELOCITY, FULL_SPEED, STEPS, 
		/** The Assassin ability that's in the middle of something plus 1, percent of its time that's left, and percent stored for Velocity Vault plus 1. */
		GOING, GOING_LEFT, STORED,
		/** Defiance out of 6 plus 1 while it's unlocked and on, how many enemies it counts, percent stored for the next weapon hit, and Iron Bastion's own percent plus 1. */
		DEFIANCE, ENEMIES, CHARGE, BASTION
	}

	/** Stats and where each part comes from, for the inventory. */
	public static final class Sheet {
		public Map<String, Float> total = new HashMap<>();
		public Map<String, Map<String, Float>> parts = new LinkedHashMap<>();
	}

	private Net() {
	}

	public static void register() {
		PayloadTypeRegistry.serverboundPlay().register(Press.TYPE, Press.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Act.TYPE, Act.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Tell.TYPE, Tell.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Play.TYPE, Play.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Form.TYPE, Form.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Held.TYPE, Held.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Cast.TYPE, Cast.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Fell.TYPE, Fell.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Sash.TYPE, Sash.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Crack.TYPE, Crack.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Number.TYPE, Number.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Growth.TYPE, Growth.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Gust.TYPE, Gust.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Rite.TYPE, Rite.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Mark.TYPE, Mark.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Prop.TYPE, Prop.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Line.TYPE, Line.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Chain.TYPE, Chain.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Effects.TYPE, Effects.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Status.TYPE, Status.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Chart.TYPE, Chart.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Press.TYPE, (payload, context) -> {
			if (payload.slot >= 0 && payload.slot < Slot.values().length) {
				if (Dungeon.fight() != null && payload.slot != Slot.SECONDARY.ordinal() && payload.slot != Slot.READY.ordinal()) {
					Dungeon.fight().letGo(context.player());
				}
				Hero.of(context.player()).press(Slot.values()[payload.slot]);
			}
		});
		ServerPlayNetworking.registerGlobalReceiver(Act.TYPE, (payload, context) -> {
			Hero hero = Hero.of(context.player());
			switch (payload.what) {
				case "floor" -> {
					if (payload.which.matches("\\d{1,3}")) {
						Dungeon.chooseFloor(context.player(), Integer.parseInt(payload.which));
					}
				}
				case "class" -> hero.become(HeroClass.byId(payload.which));
				case "learn" -> hero.learn(payload.which);
				case "equip" -> hero.equip(payload.which);
				case "toggle" -> hero.toggle(payload.which);
				case "reset" -> hero.resetSkills();
				case "boon" -> hero.choose(payload.which);
				case "skip" -> Cutscenes.vote(context.player());
				case "grab" -> {
					if (Dungeon.fight() != null && Dungeon.isUp(context.player()) && !Cutscenes.isPlaying()) {
						Dungeon.fight().grab(context.player());
					}
				}
				case "vault" -> hero.assassin.more.jump();
				case "release" -> hero.release();
				case "let_go" -> hero.arms.release(payload.which);
				case "unhook" -> hero.arms.hooks.unhook(payload.which);
				case "filter" -> hero.filter(payload.which);
				case "ping" -> Pings.make(context.player());
				case "altar" -> Altar.answer(context.player(), payload.which);
				case "buy" -> Merchant.buy(hero, payload.which);
				case "upgrade" -> hero.equipUpgrade(payload.which);
				case "unequip" -> hero.unequipUpgrade(payload.which);
				case "pool" -> hero.togglePool(payload.which);
				case "claim" -> Collections.claim(hero, payload.which);
				case "evolve" -> Evolution.evolve(hero, payload.which);
				case "lock" -> hero.lock(payload.which);
				case "sort" -> hero.sort(payload.which);
				case "salvage" -> Smith.salvage(hero, payload.which);
				case "reforge" -> Smith.reforge(hero, payload.which);
				default -> {
				}
			}
		});
	}

	/** Sends whatever changed for this player. */
	static void update(Hero hero) {
		ServerPlayer player = hero.player;
		if (!ServerPlayNetworking.canSend(player, Status.TYPE)) {
			return;
		}
		Integer[] values = new Integer[Field.values().length];
		java.util.Arrays.fill(values, 0);
		put(values, Field.MANA, (int) hero.mana());
		put(values, Field.MAX_MANA, (int) hero.stats().get(Stat.MANA));
		put(values, Field.ULTIMATE, (int) hero.ultimate());
		put(values, Field.BUFFED, hero.isBuffed() ? 1 : 0);
		put(values, Field.SHIELD, Math.round(hero.shieldShown()));
		put(values, Field.LEVEL, hero.level());
		put(values, Field.XP, Formulas.xpInto(hero.progress.track().xp));
		put(values, Field.XP_NEXT, Formulas.xpFor(hero.level()));
		put(values, Field.POINTS, SkillTree.points(hero.heroClass(), hero.progress.track()));
		put(values, Field.COINS, Hero.coins(player));
		put(values, Field.OFFERS, hero.offered() == null ? 0 : 1);
		List<Ability> all = Abilities.all();
		Slot[] slots = {Slot.SECONDARY, Slot.ABILITY_1, Slot.ABILITY_2, Slot.ULTIMATE};
		for (int i = 0; i < slots.length; i++) {
			Ability ability = hero.equipped(slots[i]);
			values[Field.SKILL_1.ordinal() + i] = ability == null ? -1 : all.indexOf(ability);
			if (i < 3 && ability != null) {
				values[Field.COOL_1.ordinal() + i * 2] = hero.cooldownLeft(ability);
				values[Field.FULL_1.ordinal() + i * 2] = hero.cooldownFull(ability);
			}
		}
		put(values, Field.ESSENCE, hero.progress.essence);
		put(values, Field.AETHER, hero.progress.aether);
		put(values, Field.DRAW, Math.max(hero.drawn(), hero.arms.shownCharge()));
		put(values, Field.MOMENTUM, hero.arms.shownMomentum());
		put(values, Field.GUARD, Gear.held(player).type() == WeaponType.LONGSWORD ? 1 + Math.round(hero.arms.guard()) : 0);
		put(values, Field.RETURN, hero.arms.shownReturn());
		WeaponType type = Gear.held(player).type();
		put(values, Field.HAMMER, type == WeaponType.HAMMER ? 1 + hero.arms.hammer.stage() : 0);
		put(values, Field.LANCE, hero.arms.spear.isCharging() ? 1 + hero.arms.spear.caught() : 0);
		put(values, Field.LANCE_LEFT, hero.arms.spear.left());
		put(values, Field.HOOKS, type == WeaponType.HOOKS ? 1 + Math.round(hero.arms.hooks.meter() * 10) : 0);
		put(values, Field.DISC, type == WeaponType.CHAKRAM ? 1 + hero.shots.disc() : 0);
		put(values, Field.STUCK, type.isThrown() && type != WeaponType.CHAKRAM ? Thrown.waiting(hero) : 0);
		put(values, Field.REND, hero.shots.shownRend());
		put(values, Field.SLAM, hero.arms.axe.shownSlam());
		put(values, Field.VELOCITY, hero.assassin.isLearned() ? 1 + Math.round(hero.assassin.velocity()) : 0);
		put(values, Field.FULL_SPEED, hero.assassin.isFull() ? 1 : 0);
		put(values, Field.STEPS, 1 + hero.assassin.charges());
		put(values, Field.DEFIANCE, hero.vanguard.isLearned() ? 1 + hero.vanguard.steps() : 0);
		put(values, Field.ENEMIES, hero.vanguard.enemies());
		put(values, Field.CHARGE, (int) Math.ceil(hero.vanguard.charge()));
		put(values, Field.BASTION, Vanguard.BASTION.equals(hero.vanguard.active()) ? 1 + Math.round(hero.vanguard.meter()) : 0);
		String going = hero.assassin.more.active();
		boolean ours = going == null && hero.vanguard.active() != null;
		going = ours ? hero.vanguard.active() : going;
		put(values, Field.GOING, going == null ? 0 : 1 + all.indexOf(Abilities.get(going)));
		put(values, Field.GOING_LEFT, going == null ? 0 : ours ? hero.vanguard.activeLeft() : hero.assassin.more.activeLeft());
		put(values, Field.STORED, hero.assassin.more.shownStored());
		put(values, Field.HOOKED, hero.arms.hooks.isListening() ? 1 : 0);
		Ability extra = hero.equipped(Slot.EXTRA);
		put(values, Field.EXTRA, extra == null ? 0 : 1 + all.indexOf(extra));
		if (extra != null) {
			put(values, Field.EXTRA_COOL, hero.cooldownLeft(extra));
			put(values, Field.EXTRA_FULL, hero.cooldownFull(extra));
		}
		put(values, Field.DEEPEST, Hero.unlocked(player));
		put(values, Field.AIMING, hero.aiming == null ? 0 : 1 + all.indexOf(hero.aiming));
		Combos.fillStatus(hero, values);
		Downed.fillStatus(player, values);
		Dungeon.fillStatus(player, values);
		List<Integer> status = List.of(values);
		if (!status.equals(hero.sentStatus)) {
			hero.sentStatus = status;
			ServerPlayNetworking.send(player, new Status(status));
		}
		List<Integer> chart = Dungeon.chart(player);
		if (!chart.equals(hero.sentChart)) {
			hero.sentChart = chart;
			ServerPlayNetworking.send(player, new Chart(chart));
		}
		if (player.tickCount % 5 != 0) {
			return;
		}
		Sheet sheet = new Sheet();
		hero.stats().values().forEach((stat, amount) -> sheet.total.put(stat.id(), amount));
		hero.sources().forEach((name, block) -> {
			Map<String, Float> part = new HashMap<>();
			block.values().forEach((stat, amount) -> {
				if (amount != 0) {
					part.put(stat.id(), amount);
				}
			});
			sheet.parts.put(name, part);
		});
		hero.sentSheet = tellIfNew(player, "sheet", GSON.toJson(sheet), hero.sentSheet);
		hero.sentProgress = tellIfNew(player, "progress", hero.progress.save(), hero.sentProgress);
		// What this run gave so far, and what's on them right now.
		String run = Run.now() == null || !Dungeon.isFighting(player) ? "" : String.join(",", hero.boons().stream().map(Boon::id).toList()) + "|"
				+ String.join(",", Run.now().sacrifices().stream().map(Sacrifice::id).toList());
		hero.sentRun = tellIfNew(player, "run", run, hero.sentRun);
		Map<String, Integer> buffs = hero.buffsLeft();
		String names = String.join(",", buffs.keySet());
		if (!names.equals(hero.sentBuffs) || !buffs.isEmpty() && player.tickCount % 20 == 0) {
			hero.sentBuffs = names;
			tell(player, "buffs", String.join(",", buffs.entrySet().stream().map(buff -> buff.getKey() + ":" + buff.getValue()).toList()));
		}
		hero.sentOffer = tellIfNew(player, "offer", hero.offered() == null ? "" : String.join(",", hero.offered().stream().map(Boon::id).toList()), hero.sentOffer);
	}

	private static String tellIfNew(ServerPlayer player, String topic, String text, String before) {
		if (!text.equals(before)) {
			tell(player, topic, text);
		}
		return text;
	}

	static void put(Integer[] values, Field field, int value) {
		values[field.ordinal()] = value;
	}

	public static void tell(ServerPlayer player, String topic, String text) {
		if (ServerPlayNetworking.canSend(player, Tell.TYPE)) {
			ServerPlayNetworking.send(player, new Tell(topic, text));
		}
	}

	public static void number(ServerLevel level, LivingEntity on, int amount, int style, int color, int icon) {
		near(level, new Number(on.getId(), on.getX(), on.getY(0.8), on.getZ(), amount, style, color, icon), on.getX(), on.getZ(), 48);
	}

	/** fills is true for warnings and false for ground effects that just last a while. */
	public static void mark(ServerLevel level, Area area, double y, int ticks, int color, boolean fills) {
		near(level, new Mark(area, y, ticks, color, fills), area.x(), area.z(), 80);
	}

	/** 0 as a key means it's a line of its own. */
	public static void line(ServerLevel level, int key, net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to, double width, int color, int ticks) {
		near(level, new Line(key, from.x, from.y, from.z, to.x, to.y, to.z, (float) width, color, ticks), from.x, from.z, 80);
	}

	static void chain(ServerPlayer owner, net.minecraft.world.phys.Vec3 at, int color, boolean high, boolean gone) {
		near(owner.level(), new Chain(owner.getId(), at.x, at.y, at.z, color, high, gone), owner.getX(), owner.getZ(), 96);
	}

	static void near(ServerLevel level, CustomPacketPayload payload, double x, double z, double range) {
		for (ServerPlayer player : PlayerLookup.level(level)) {
			if (Math.hypot(player.getX() - x, player.getZ() - z) < range && ServerPlayNetworking.canSend(player, payload.type())) {
				ServerPlayNetworking.send(player, payload);
			}
		}
	}

	/** null ends whatever pose they're in. */
	public static void play(ServerPlayer player, Move move) {
		Play payload = new Play(player.getId(), move == null ? 0 : move.ordinal() + 1);
		if (ServerPlayNetworking.canSend(player, Play.TYPE)) {
			ServerPlayNetworking.send(player, payload);
		}
		for (ServerPlayer other : PlayerLookup.tracking(player)) {
			if (other != player) {
				ServerPlayNetworking.send(other, payload);
			}
		}
	}

	private static void around(ServerPlayer player, CustomPacketPayload payload) {
		if (ServerPlayNetworking.canSend(player, payload.type())) {
			ServerPlayNetworking.send(player, payload);
		}
		for (ServerPlayer other : PlayerLookup.tracking(player)) {
			if (other != player) {
				ServerPlayNetworking.send(other, payload);
			}
		}
	}

	static void form(ServerPlayer player, Motion motion, float ticks, float start) {
		around(player, new Form(player.getId(), motion == null ? 0 : motion.ordinal() + 1, ticks, start));
	}

	static void gust(ServerPlayer player, Gust gust) {
		around(player, gust);
	}

	static void cast(ServerPlayer player, Cast cast) {
		around(player, cast);
	}

	static void grip(ServerPlayer player, int how, List<Integer> mobs) {
		around(player, new Held(player.getId(), how, mobs));
	}

	static void sash(ServerPlayer player, net.minecraft.world.phys.Vec3 at, int state) {
		around(player, new Sash(player.getId(), at.x, at.y, at.z, state));
	}

	static void fell(net.minecraft.world.entity.Mob mob, net.minecraft.world.phys.Vec3 way, int ticks) {
		if (mob.level() instanceof ServerLevel level) {
			near(level, new Fell(mob.getId(), (float) way.x, (float) way.z, ticks), mob.getX(), mob.getZ(), 80);
		}
	}

	static void crack(ServerLevel level, net.minecraft.world.phys.Vec3 at, double radius, int ticks) {
		near(level, new Crack(at.x, at.y, at.z, (float) radius, ticks), at.x, at.z, 80);
	}
}
