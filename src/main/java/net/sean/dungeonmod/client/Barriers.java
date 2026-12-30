package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Bulwark;
import net.sean.dungeonmod.Config;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Vanguard.Show;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** What the Vanguard puts between their team and everyone else: Guardian's Wall, the stone from Seismic Rupture, Unbreakable's plates and Intercept's. Also the short things that fly off their defenses. */
public final class Barriers {
	private static final int BLUE = Net.OWN, ORANGE = 0xFF8A2A, PALE = 0xFFE0A0;

	private static final class Panel {
		private final Vec3 middle, out;
		private final int seed;
		private int age, left;
		private float health;
		private final List<float[]> ripples = new ArrayList<>(); // along, up, age, and whether it was a friend

		private Panel(Net.Gust gust) {
			middle = gust.points().getFirst();
			out = gust.points().get(1).subtract(middle);
			seed = gust.seed();
		}

		private Vec3 side() {
			return new Vec3(-out.z, 0, out.x);
		}
	}

	private static final class Heap {
		private final List<Vec3> pieces;
		private final List<ItemStack> stacks = new ArrayList<>();
		private final int seed;
		private final float yaw;
		private int age, left;
		private float hits;

		private Heap(Net.Gust gust) {
			pieces = gust.points();
			seed = gust.seed();
			Vec3 along = pieces.getLast().subtract(pieces.getFirst());
			yaw = (float) Math.toDegrees(Math.atan2(along.z, along.x));
			for (Vec3 piece : pieces) {
				Item item = Minecraft.getInstance().level.getBlockState(BlockPos.containing(piece.x, piece.y - 0.5, piece.z)).getBlock().asItem();
				stacks.add(new ItemStack(item == Items.AIR ? Items.DEEPSLATE_TILES : item));
			}
		}
	}

	/** Anything that's gone again in a moment. */
	private static final class Brief {
		private final Net.Gust gust;
		private final float turn;
		private int age;

		private Brief(Net.Gust gust) {
			this.gust = gust;
			turn = new Random(gust.seed()).nextFloat() * 2 - 1;
		}
	}

	private static final Map<Integer, Panel> PANELS = new HashMap<>();
	private static final Map<Integer, Heap> HEAPS = new HashMap<>();
	private static final List<Brief> BRIEF = new ArrayList<>();
	private static final Map<Integer, Integer> FLASHES = new HashMap<>();

	private Barriers() {
	}

	static void clear() {
		PANELS.clear();
		HEAPS.clear();
		BRIEF.clear();
		FLASHES.clear();
	}

	/** For testing: how many walls are drawn. */
	public static int walls() {
		return PANELS.size() + HEAPS.size();
	}

	static void add(Net.Gust gust) {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || gust.points().isEmpty()) {
			return;
		}
		switch (gust.kind()) {
			case Show.WALL -> {
				if (gust.ticks() <= 0) {
					Panel gone = PANELS.remove(gust.entity());
					if (gone != null) {
						Random random = new Random(gone.seed);
						for (int i = 0; i < 26; i++) {
							Force.burst(gone.middle.add(gone.side().scale((random.nextDouble() - 0.5) * wide())).add(0, random.nextDouble() * high(), 0), 2);
						}
					}
					return;
				}
				Panel panel = PANELS.computeIfAbsent(gust.entity(), id -> new Panel(gust));
				panel.left = gust.ticks();
				panel.health = gust.power();
			}
			case Show.RIPPLE -> {
				Panel panel = PANELS.get(gust.entity());
				if (panel != null) {
					Vec3 to = gust.points().getFirst().subtract(panel.middle);
					panel.ripples.add(new float[] {(float) to.dot(panel.side()), (float) to.y, 0, gust.color() == 0 ? 1 : 0});
					if (gust.color() != 0) {
						Force.burst(gust.points().getFirst(), 6);
					}
				}
			}
			case Show.STONES -> {
				if (gust.ticks() <= 0) {
					Heap gone = HEAPS.remove(gust.entity());
					if (gone != null && gone.left > 8) {
						gone.pieces.forEach(piece -> Force.rubble(piece.add(0, 1.4, 0), 3));
					} else if (gone != null) {
						gone.pieces.forEach(piece -> Force.rubble(piece.add(0, 0.3, 0), 1));
					}
					return;
				}
				Heap heap = HEAPS.computeIfAbsent(gust.entity(), id -> new Heap(gust));
				heap.left = gust.ticks();
				if (gust.power() > heap.hits) {
					heap.pieces.forEach(piece -> Force.rubble(piece.add(0, 1.8, 0), 1));
				}
				heap.hits = gust.power();
			}
			case Show.FLASH -> FLASHES.put(gust.entity(), 5);
			default -> BRIEF.add(new Brief(gust));
		}
	}

	static void tick(Minecraft client) {
		PANELS.values().forEach(panel -> {
			panel.age++;
			panel.left--;
			panel.ripples.forEach(ripple -> ripple[2]++);
			panel.ripples.removeIf(ripple -> ripple[2] > 14);
		});
		PANELS.values().removeIf(panel -> panel.left < -10);
		HEAPS.values().forEach(heap -> {
			heap.age++;
			heap.left--;
			if (heap.left == 20 || heap.left == 13) { // the end is coming, from the top
				heap.pieces.forEach(piece -> Force.rubble(piece.add(0, heap.left == 20 ? 2.4 : 1.4, 0), 1));
			}
		});
		HEAPS.values().removeIf(heap -> heap.left < -10);
		BRIEF.forEach(brief -> brief.age++);
		BRIEF.removeIf(brief -> brief.age >= brief.gust.ticks() || brief.gust.kind() == Show.MARKED && client.level.getEntity(brief.gust.entity()) == null);
		FLASHES.replaceAll((id, left) -> left - 1);
		FLASHES.values().removeIf(left -> left <= 0);
	}

	private static double wide() {
		return Config.get().vanguard.wallWide;
	}

	private static double high() {
		return Config.get().vanguard.wallHigh;
	}

	static void register() {
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (entityRenderer instanceof AvatarRenderer<?> avatar) {
				registrationHelper.register(new Plates(avatar));
			}
		});
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft client = Minecraft.getInstance();
			if (client.level == null) {
				return;
			}
			float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
			Vec3 camera = context.levelState().cameraRenderState.pos;
			PoseStack poses = context.poseStack();
			SubmitNodeCollector collector = context.submitNodeCollector();
			HEAPS.values().forEach(heap -> heap(client, poses, collector, camera, heap, partial));
			List<Panel> panels = List.copyOf(PANELS.values());
			List<Brief> brief = List.copyOf(BRIEF);
			List<AbstractClientPlayer> covered = client.level.players().stream().filter(player -> Bulwark.covers(player) >= 0 && !player.isInvisible()).toList();
			if (panels.isEmpty() && brief.isEmpty() && covered.isEmpty()) {
				return;
			}
			collector.submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, buffer) -> {
				Pen pen = new Pen(pose, buffer, camera);
				panels.forEach(panel -> panel(pen, panel, partial));
				covered.forEach(player -> cover(pen, client, player, partial));
				brief.forEach(one -> brief(pen, client, one, partial));
			});
		});
	}

	/** Draws in the world's own coordinates. */
	private record Pen(PoseStack.Pose pose, VertexConsumer buffer, Vec3 camera) {
		void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
			quad(a, b, c, d, color, color);
		}

		/** The second color is for the last two corners. */
		void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color, int end) {
			if (color >>> 24 < 3 && end >>> 24 < 3) {
				return;
			}
			corner(a, color);
			corner(b, color);
			corner(c, end);
			corner(d, end);
		}

		private void corner(Vec3 at, int color) {
			buffer.addVertex(pose, (float) (at.x - camera.x), (float) (at.y - camera.y), (float) (at.z - camera.z)).setColor(color);
		}

		/** A strip that always turns its face to you. */
		void line(Vec3 from, Vec3 to, double wide, int color) {
			line(from, to, wide, wide, color);
		}

		void line(Vec3 from, Vec3 to, double wide, double end, int color) {
			Vec3 side = to.subtract(from).cross(from.add(to).scale(0.5).subtract(camera));
			if (side.lengthSqr() > 1e-9) {
				side = side.normalize();
				quad(from.add(side.scale(wide)), from.subtract(side.scale(wide)), to.subtract(side.scale(end)), to.add(side.scale(end)), color);
			}
		}
	}

	private static int argb(int rgb, double alpha) {
		return (int) (Math.max(0, Math.min(1, alpha)) * 255) << 24 | rgb & 0xFFFFFF;
	}

	private static float ease(float t) {
		t = Math.max(0, Math.min(1, t));
		return t * t * (3 - 2 * t);
	}

	// ---- Guardian's Wall ----

	private static void panel(Pen pen, Panel panel, float partial) {
		double wide = wide(), high = high() * ease((panel.age + partial) / 6), cell = 0.25, time = Force.seconds();
		float fade = Math.max(0, Math.min(1, (panel.left - partial) / 8));
		int across = (int) Math.round(wide / cell), up = (int) Math.round(high() / cell);
		Vec3 side = panel.side(), corner = panel.middle.subtract(side.scale(wide / 2)).add(0, 0.02, 0);
		for (int i = 0; i < across; i++) {
			for (int j = 0; j < up; j++) {
				double x = (i + 0.5) * cell, y = (j + 0.5) * cell;
				if (y > high) {
					break;
				}
				// How far in from the edge, which never quite holds still.
				double in = Math.min(Math.min(x, wide - x), high - y) + 0.07 * Math.sin(time * 5 + x * 3.1 + y * 4.3) + 0.05 * Math.sin(time * 8.3 - x * 5 + y * 2);
				double edge = Math.max(0, 1 - in / 0.42), glow = 0;
				double alpha = 0.15 + 0.05 * Math.sin(time * 1.9 + x * 1.7 - y * 1.3) + 0.03 * Math.sin(time * 3.3 - x * 2.9);
				boolean friend = false;
				for (float[] ripple : panel.ripples) {
					double age = ripple[2] + partial, off = Math.hypot(x - wide / 2 - ripple[0], y - ripple[1]) - age * (ripple[3] > 0 ? 0.08 : 0.16);
					double much = Math.max(0, 1 - Math.abs(off) / 0.28) * Math.max(0, 1 - age / 14);
					if (much > glow) {
						glow = much;
						friend = ripple[3] > 0;
					}
				}
				int color = edge > 0.02 ? SkillScreen.mix(BLUE, ORANGE, (float) Math.min(1, edge * 1.6)) : BLUE;
				if (glow > 0) {
					color = SkillScreen.mix(color, friend ? 0xBFE0FF : PALE, (float) glow);
				}
				Vec3 a = corner.add(side.scale(i * cell)).add(0, j * cell, 0), b = a.add(side.scale(cell)), top = new Vec3(0, Math.min(cell, high - j * cell), 0);
				pen.quad(a, b, b.add(top), a.add(top), argb(color, fade * (alpha + 0.55 * edge * edge + (friend ? 0.25 : 0.5) * glow)));
			}
		}
		// Cracks, more of them the less is left.
		Random random = new Random(panel.seed);
		int most = 9;
		for (int i = 0; i < most; i++) {
			double x = (0.12 + 0.76 * random.nextDouble()) * wide, y = (0.12 + 0.7 * random.nextDouble()) * high(), way = random.nextDouble() * Math.PI * 2;
			boolean on = (1 - panel.health) * most > i + 0.2;
			for (int k = 0; k < 5; k++) {
				way += (random.nextDouble() - 0.5) * 1.7;
				double far = 0.18 + random.nextDouble() * 0.3, nx = Math.max(0.03, Math.min(wide - 0.03, x + Math.cos(way) * far)), ny = Math.max(0.03, Math.min(high() - 0.03, y + Math.sin(way) * far));
				if (on && y < high && ny < high) {
					Vec3 from = corner.add(side.scale(x)).add(0, y, 0), to = corner.add(side.scale(nx)).add(0, ny, 0);
					pen.line(from, to, 0.045, 0.03, argb(ORANGE, 0.55 * fade));
					pen.line(from, to, 0.017, 0.01, argb(PALE, 0.95 * fade));
				}
				x = nx;
				y = ny;
			}
		}
	}

	// ---- Seismic Rupture's wall ----

	private static void heap(Minecraft client, PoseStack poses, SubmitNodeCollector collector, Vec3 camera, Heap heap, float partial) {
		Random random = new Random(heap.seed);
		int rows = Config.get().vanguard.stoneHigh;
		float left = heap.left - partial, age = heap.age + partial, half = (heap.pieces.size() - 1) / 2F;
		for (int i = 0; i < heap.pieces.size(); i++) {
			Vec3 piece = heap.pieces.get(i);
			float up = ease((age - Math.abs(i - half) * 0.7F) / 4);
			for (int j = 0; j < rows; j++) {
				float turn = (random.nextFloat() - 0.5F) * 26, tip = (random.nextFloat() - 0.5F) * 22 - 5, roll = (random.nextFloat() - 0.5F) * 22, out = (random.nextFloat() - 0.5F) * 0.22F, size = 1.08F + random.nextFloat() * 0.16F;
				float gone = (j + 1) * 7 - 1 - left; // ticks since this row let go
				if (gone > 7) {
					continue;
				}
				float fall = Math.max(0, gone);
				double y = piece.y + 0.42 + j * 0.96 - (rows + 0.6) * (1 - up) - fall * fall * 0.035;
				Vec3 at = new Vec3(piece.x + out, y, piece.z - out);
				ItemStackRenderState state = new ItemStackRenderState();
				client.getItemModelResolver().updateForTopItem(state, heap.stacks.get(i), ItemDisplayContext.NONE, client.level, null, 0);
				if (state.isEmpty()) {
					continue;
				}
				float more = 1 + heap.hits * 0.5F;
				poses.pushPose();
				poses.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
				poses.rotate(Axis.YP, (float) Math.toRadians(-heap.yaw + turn));
				poses.rotate(Axis.XP, (float) Math.toRadians(tip * more + fall * 7));
				poses.rotate(Axis.ZP, (float) Math.toRadians(roll * more));
				size *= 1 - fall / 14;
				poses.scale(size, size, size);
				state.submit(poses, collector, LightCoordsUtil.getLightCoords(client.level, BlockPos.containing(piece.x, piece.y + j + 0.5, piece.z)), OverlayTexture.NO_OVERLAY, 0);
				poses.popPose();
			}
		}
	}

	// ---- Intercept ----

	private static void cover(Pen pen, Minecraft client, Player player, float partial) {
		double time = Force.seconds(), flash = FLASHES.getOrDefault(player.getId(), 0) / 5.0;
		Vec3 at = player.getPosition(partial);
		boolean own = player == client.player && client.options.getCameraType().isFirstPerson();
		double low = own ? 0.05 : 0.25, top = own ? 0.75 : 1.75, far = own ? 1.1 : 0.85;
		for (int plate = 0; plate < 2; plate++) {
			double begin = time * 2.4 + plate * Math.PI, wide = Math.toRadians(74);
			int parts = 8;
			for (int i = 0; i < parts; i++) {
				double one = begin + wide * i / parts, two = begin + wide * (i + 1) / parts;
				Vec3 a = at.add(Math.cos(one) * far, 0, Math.sin(one) * far), b = at.add(Math.cos(two) * far, 0, Math.sin(two) * far);
				boolean side = i == 0 || i == parts - 1;
				int body = argb(ORANGE, (side ? 0.75 : 0.32 + 0.08 * Math.sin(time * 7 + i)) + 0.4 * flash), edge = argb(PALE, 0.8 + 0.2 * flash);
				double bend = 0.12 * Math.sin(Math.PI * (i + 0.5) / parts);
				pen.quad(a.add(0, low - bend, 0), b.add(0, low - bend, 0), b.add(0, top + bend, 0), a.add(0, top + bend, 0), body);
				pen.quad(a.add(0, top + bend, 0), b.add(0, top + bend, 0), b.add(0, top + bend + 0.06, 0), a.add(0, top + bend + 0.06, 0), edge);
				pen.quad(a.add(0, low - bend - 0.06, 0), b.add(0, low - bend - 0.06, 0), b.add(0, low - bend, 0), a.add(0, low - bend, 0), edge);
			}
		}
		Entity from = client.level.getEntity(Bulwark.covers(player));
		if (from != null) {
			Vec3 start = from.getPosition(partial).add(0, from == client.player && client.options.getCameraType().isFirstPerson() ? 0.9 : 1.15, 0);
			pen.line(start, at.add(0, 1.05, 0), 0.012 + 0.03 * flash, argb(flash > 0 ? PALE : ORANGE, 0.5 + 0.5 * flash));
		}
	}

	// ---- The short ones ----

	private static void brief(Pen pen, Minecraft client, Brief brief, float partial) {
		Net.Gust gust = brief.gust;
		float age = brief.age + partial, part = Math.min(1, age / gust.ticks());
		Vec3 first = gust.points().getFirst(), second = gust.points().size() > 1 ? gust.points().get(1) : first.add(0, 0, 1);
		switch (gust.kind()) {
			case Show.CUT -> { // two blades of pressed air, one right behind the other
				Vec3 way = second.subtract(first).normalize(), side = way.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(way);
				double lean = brief.turn * 0.7;
				Vec3 across = side.scale(Math.cos(lean)).add(up.scale(Math.sin(lean)));
				for (int k = 0; k < 2; k++) {
					Vec3 at = first.lerp(second, Math.max(0, part * 1.05 - k * 0.09));
					double size = 0.55 + 0.5 * part;
					int parts = 10;
					for (int i = 0; i < parts; i++) {
						double a = i * 2.0 / parts - 1, b = (i + 1) * 2.0 / parts - 1;
						Vec3 one = at.add(across.scale(a * size)).add(way.scale(0.5 * size * (1 - a * a))), two = at.add(across.scale(b * size)).add(way.scale(0.5 * size * (1 - b * b)));
						Vec3 backOne = one.subtract(way.scale(0.34 * size * (1 - a * a))), backTwo = two.subtract(way.scale(0.34 * size * (1 - b * b)));
						double strong = (k == 0 ? 0.85 : 0.4) * Math.min(1, (1 - part) * 2.5);
						pen.quad(one, two, backTwo, backOne, argb(0xF4F8FF, strong), argb(0x9DB8DC, strong * 0.15));
						Vec3 thick = side.cross(across).lengthSqr() > 2 ? up : across.cross(way).scale(0.05 * (1 - a * a));
						pen.quad(one.add(thick), two.add(thick), two.subtract(thick), one.subtract(thick), argb(0xFFFFFF, strong));
					}
				}
			}
			case Show.SEVER -> {
				Vec3 way = second.subtract(first).normalize(), side = way.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(way);
				double lean = (brief.turn < 0 ? -1 : 1) * (0.5 + 0.35 * Math.abs(brief.turn)), far = 0.7 + 0.9 * ease(age / 2), left = 1 - part;
				Vec3 along = side.scale(Math.cos(lean)).add(up.scale(Math.sin(lean)));
				int warm = SkillScreen.mix(0xFFFFFF, 0xFFB44A, Math.min(1, (gust.color() - 1) / 4F));
				for (int k : new int[] {-1, 1}) {
					pen.line(first, first.add(along.scale(far * k)), 0.11 * left, 0, argb(ORANGE, 0.55 * left));
					pen.line(first, first.add(along.scale(far * k)), 0.05 * left, 0, argb(warm, left * 1.5));
				}
			}
			case Show.MARKED -> { // a point that hangs over its head
				Entity mob = client.level.getEntity(gust.entity());
				if (mob == null) {
					return;
				}
				double beat = 0.06 * Math.sin(Force.seconds() * 7), size = 0.2 + 0.05 * gust.power();
				Vec3 at = mob.getPosition(partial).add(0, gust.power() + 0.62 + beat, 0), to = at.subtract(pen.camera), right = new Vec3(-to.z, 0, to.x).normalize();
				float fade = Math.min(1, Math.min(age / 3, (gust.ticks() - age) / 6));
				for (int k = 0; k < 2; k++) {
					double s = k == 0 ? size * 1.35 : size, down = k == 0 ? 0.05 : 0;
					int color = k == 0 ? argb(0x2A0E08, 0.8 * fade) : argb(0xFF5A2A, fade), high = k == 0 ? color : argb(0xFFC46B, fade);
					Vec3 near = k == 0 ? to.normalize().scale(0.02) : Vec3.ZERO, tip = at.add(0, -s - down, 0).add(near), top = at.add(0, s * 0.55 + down, 0).add(near), dip = at.add(0, s * 0.2, 0).add(near);
					pen.quad(tip, tip, dip, top.add(right.scale(s)), color, high);
					pen.quad(tip, tip, top.add(right.scale(-s)), dip, color, high);
				}
			}
			case Show.SHINE -> {
				Entity who = client.level.getEntity(gust.entity());
				if (who != null) {
					Vec3 at = who.getPosition(partial);
					double y = -0.2 + 2.1 * part, left = Math.min(1, (1 - part) * 3);
					band(pen, at.add(0, y, 0), 0.52, 0.34, argb(0xE8EEF8, 0.0), argb(0xF4F8FF, 0.6 * left));
					band(pen, at.add(0, y + 0.34, 0), 0.52, 0.07, argb(0xFFFFFF, 0.9 * left), argb(0xFFFFFF, 0.9 * left));
				}
			}
			case Show.WAVE -> {
				double far = gust.power() * (1 - (1 - part) * (1 - part)), left = 1 - part;
				band(pen, first.add(0, 0.03, 0), Math.max(0.3, far), 0.5 * left + 0.08, argb(0xFFB46A, 0.75 * left), argb(0xD8E2F0, 0));
				band(pen, first.add(0, 0.03, 0), Math.max(0.2, far - 0.5), 0.25 * left + 0.05, argb(0xD8E2F0, 0.5 * left), argb(0xD8E2F0, 0));
			}
			default -> {
			}
		}
	}

	/** A ring that stands up, with one color at its foot and another at its top. */
	private static void band(Pen pen, Vec3 center, double radius, double high, int low, int top) {
		int parts = radius > 2 ? 48 : 16;
		for (int i = 0; i < parts; i++) {
			double one = Math.PI * 2 * i / parts, two = Math.PI * 2 * (i + 1) / parts;
			Vec3 a = center.add(Math.cos(one) * radius, 0, Math.sin(one) * radius), b = center.add(Math.cos(two) * radius, 0, Math.sin(two) * radius);
			pen.quad(a, b, b.add(0, high, 0), a.add(0, high, 0), low, top);
		}
	}

	// ---- Unbreakable ----

	/** One plate for each enemy it counted: where on the body, in the model's pixels with y down, and which way it leans. The front ones go first and the last. */
	private static final float[][] PLATES = {{-2.5F, 3.2F, -3.5F, 8}, {2.5F, 3.2F, 3.5F, 8}, {2.5F, 3.2F, -3.5F, -8}, {-2.5F, 3.2F, 3.5F, -8}, {0, 8.6F, -3.3F, 0}, {0, 8.6F, 3.3F, 0}};

	private static final class Plates extends RenderLayer<AvatarRenderState, PlayerModel> {
		Plates(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
			super(parent);
		}

		@Override
		public void submit(PoseStack poses, SubmitNodeCollector collector, int light, AvatarRenderState state, float yaw, float pitch) {
			Minecraft client = Minecraft.getInstance();
			if (state.isInvisible || client.level == null || !(client.level.getEntity(state.id) instanceof Player player) || Bulwark.plates(player) <= 0
					|| player == client.player && client.options.getCameraType().isFirstPerson()) {
				return;
			}
			int many = Bulwark.plates(player);
			poses.pushPose();
			getParentModel().body.translateAndRotate(poses);
			Matrix4f place = new Matrix4f(poses.last().pose());
			poses.popPose();
			collector.submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(), (pose, buffer) -> {
				double time = Force.seconds();
				for (int i = 0; i < Math.min(many, PLATES.length); i++) {
					float[] one = PLATES[i];
					float off = (float) (0.25 * Math.sin(time * 3 + i * 1.9)), z = one[2] + Math.signum(one[2]) * (0.25F + off);
					double lean = Math.toRadians(one[3]);
					// An outline first, and a lighter middle on top of it. Pointed at the bottom, like a scale.
					for (int k = 0; k < 2; k++) {
						float w = k == 0 ? 2.5F : 1.95F, h = k == 0 ? 2.8F : 2.25F, out = z + Math.signum(z) * k * 0.08F;
						double beat = 0.5 + 0.5 * Math.sin(time * 6 + i * 1.3);
						int color = k == 0 ? argb(0xFF7A1E, 0.85) : argb(SkillScreen.mix(0xFF9A3A, 0xFFD98A, (float) beat), 0.62), low = k == 0 ? color : argb(0xFF6A14, 0.5);
						float[][] shape = {{-w, -h}, {w, -h}, {w, h * 0.35F}, {0, h}, {-w, h * 0.35F}};
						Vector3f[] c = new Vector3f[5];
						for (int s = 0; s < 5; s++) {
							float x = (float) (shape[s][0] * Math.cos(lean) - shape[s][1] * Math.sin(lean)), y = (float) (shape[s][0] * Math.sin(lean) + shape[s][1] * Math.cos(lean));
							c[s] = place.transformPosition(new Vector3f((one[0] + x) / 16, (one[1] + y) / 16, out / 16));
						}
						for (int[] side : new int[][] {{0, 1, 2, 4}, {4, 2, 3, 3}}) {
							for (int s : side) {
								buffer.addVertex(pose, c[s].x, c[s].y, c[s].z).setColor(s < 2 ? color : low);
							}
						}
					}
				}
			});
		}
	}
}
