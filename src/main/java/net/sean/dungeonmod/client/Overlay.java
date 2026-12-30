package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Ability;
import net.sean.dungeonmod.Aim;
import net.sean.dungeonmod.BossFight;
import net.sean.dungeonmod.Combos;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Net.Field;
import net.sean.dungeonmod.Perk;
import net.sean.dungeonmod.Perks;
import net.sean.dungeonmod.RoomModifier;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.Status;
import net.sean.dungeonmod.Tally;

/** Everything on screen that's about other people and things: pings, who you're aiming at, statuses, the party, the boss and the TAB board. */
final class Overlay {
	/** What we know about someone's statuses, and when we heard it. */
	private record Known(List<Integer> values, long at) {
	}

	private record Ping(String name, Vec3 at, int entity, long until, long from) {
	}

	private record Toast(String text, int color, ItemStack stack, long from) {
	}

	private static final Map<Integer, Known> EFFECTS = new HashMap<>();
	private static final Map<String, Ping> PINGS = new HashMap<>();
	private static final List<Toast> TOASTS = new ArrayList<>();
	private static final int TOAST = 4500;

	private Overlay() {
	}

	static void clear() {
		EFFECTS.clear();
		PINGS.clear();
		TOASTS.clear();
	}

	static void effects(Net.Effects effects) {
		if (effects.values().isEmpty()) {
			EFFECTS.remove(effects.entity());
		} else {
			EFFECTS.put(effects.entity(), new Known(effects.values(), Util.getMillis()));
		}
	}

	/** Whether we know that someone has this on them. */
	static boolean has(int entity, Status status) {
		Known known = EFFECTS.get(entity);
		if (known == null) {
			return false;
		}
		for (int[] one : statuses(entity)) {
			if (one[0] == status.ordinal() && one[2] > 0) {
				return true;
			}
		}
		return false;
	}

	static int pings() {
		return PINGS.size();
	}

	/** See Pings.tell for the order. */
	static void ping(String text) {
		String[] parts = text.split("\\|", -1);
		if (parts.length < 7) {
			return;
		}
		if (parts[1].isEmpty()) {
			PINGS.remove(parts[0]);
		} else {
			long now = Util.getMillis();
			PINGS.put(parts[0], new Ping(parts[1], new Vec3(Double.parseDouble(parts[2]), Double.parseDouble(parts[3]), Double.parseDouble(parts[4])), Integer.parseInt(parts[5]), now + Integer.parseInt(parts[6]) * 50L, now));
		}
	}

	/** Name, color and item number, for something you just picked up. */
	static void loot(String text) {
		String[] parts = text.split("\\|");
		if (parts.length == 3) {
			TOASTS.add(new Toast(parts[0], Integer.parseInt(parts[1]), new ItemStack(BuiltInRegistries.ITEM.byId(Integer.parseInt(parts[2]))), Util.getMillis()));
			if (TOASTS.size() > 5) {
				TOASTS.removeFirst();
			}
		}
	}

	static void draw(GuiGraphicsExtractor graphics, Font font, float partial) {
		Minecraft client = Ui.game();
		LocalPlayer player = client.player;
		pings(graphics, font, client, partial);
		fallen(graphics, font, client, player, partial);
		toasts(graphics, font);
		if (player.isSpectator()) {
			party(graphics, font, player);
			return;
		}
		aiming(graphics, font, client, player, partial);
		if (!Popups.isTalking()) { // one thing at a time up there
			target(graphics, font, client, player);
		}
		mine(graphics, font, player);
		party(graphics, font, player);
	}

	// ---- Where things are on screen ----

	/** x and y on screen, or null when it's behind you. */
	private static float[] project(GuiGraphicsExtractor graphics, Vec3 at) {
		Minecraft client = Ui.game();
		Vec3 eye = client.gameRenderer.mainCamera().position(), to = at.subtract(eye);
		double yaw = Math.toRadians(client.gameRenderer.mainCamera().yRot()), pitch = Math.toRadians(client.gameRenderer.mainCamera().xRot());
		Vec3 look = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
		if (to.dot(look) < 0.2) {
			return null;
		}
		Vec3 screen = client.gameRenderer.projectPointToScreen(at);
		return new float[] {(float) (screen.x + 1) / 2 * graphics.guiWidth(), (float) (1 - screen.y) / 2 * graphics.guiHeight()};
	}

	private static Vec3 middle(Entity entity, float partial) {
		return entity.getPosition(partial).add(0, entity.getBbHeight() / 2, 0);
	}

	// ---- Pings ----

	private static void pings(GuiGraphicsExtractor graphics, Font font, Minecraft client, float partial) {
		long now = Util.getMillis();
		for (Iterator<Ping> it = PINGS.values().iterator(); it.hasNext();) {
			Ping ping = it.next();
			Entity on = ping.entity < 0 ? null : client.level.getEntity(ping.entity);
			if (now > ping.until) {
				it.remove();
				continue;
			}
			Vec3 at = on == null ? ping.at.add(0, 0.4, 0) : on.getPosition(partial).add(0, on.getBbHeight() + 0.5, 0);
			float[] spot = project(graphics, at);
			if (spot == null) {
				continue;
			}
			// Keeps to the edge when it's just off screen.
			float x = Math.max(12, Math.min(graphics.guiWidth() - 12, spot[0])), y = Math.max(14, Math.min(graphics.guiHeight() - 40, spot[1]));
			int color = on == null ? 0x5AD8FF : 0xFF6A4A;
			float age = (now - ping.from) / 1000F, pulse = 1 + 0.12F * (float) Math.sin(age * 5) + Math.max(0, 0.8F - age * 3), fade = Math.min(1, (ping.until - now) / 500F);
			diamond(graphics, x, y, 6 * pulse, (int) (fade * 255) << 24 | color);
			diamond(graphics, x, y, 3 * pulse, (int) (fade * 255) << 24 | 0xFFFFFF);
			String far = Math.round(client.player.position().distanceTo(at)) + "m";
			Popups.big(graphics, font, far, x, y + 11, 0.7F, 0xFFFFFF, fade);
			Popups.big(graphics, font, ping.name, x, y - 12, 0.65F, color, fade);
		}
	}

	/** Over every teammate who's down, through walls and at the edge of the screen: how long they have, or how close they are to getting up. */
	private static void fallen(GuiGraphicsExtractor graphics, Font font, Minecraft client, LocalPlayer player, float partial) {
		for (Tally one : ClientState.board) {
			if (!one.down || one.entity == player.getId() || !(client.level.getEntity(one.entity) instanceof Player on)) {
				continue;
			}
			float[] spot = project(graphics, on.getPosition(partial).add(0, 1.35, 0));
			if (spot == null) {
				continue;
			}
			int x = Math.round(Math.max(34, Math.min(graphics.guiWidth() - 34, spot[0]))), y = Math.round(Math.max(40, Math.min(graphics.guiHeight() - 70, spot[1])));
			boolean helped = one.revive > 0, soon = one.left <= 10 && Util.getMillis() / 250 % 2 == 0;
			int color = helped ? 0x7BE07A : soon ? 0xFFFFFF : 0xFF5A4D;
			Popups.big(graphics, font, one.name, x, y - 21, 0.7F, 0xFFFFFF, 1);
			Popups.big(graphics, font, helped ? "Getting up" : one.left + "s", x, y - 12, helped ? 0.9F : 1.3F, color, 1);
			graphics.fill(x - 21, y, x + 21, y + 5, Ui.EDGE);
			graphics.fill(x - 20, y + 1, x - 20 + 40 * Math.min(100, helped ? one.revive : one.left * 100 / 30) / 100, y + 4, 0xFF000000 | (helped ? 0x7BE07A : 0xE8402C));
			if (!helped && on.distanceTo(player) < 5) {
				Popups.big(graphics, font, "Hold " + Hud.key(Slot.PRIMARY) + " to help", x, y + 8, 0.7F, 0xE0D6E8, 1);
			}
		}
	}

	private static void diamond(GuiGraphicsExtractor graphics, float x, float y, float size, int color) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().rotate((float) (Math.PI / 4));
		graphics.pose().scale(size / 8, size / 8);
		graphics.fill(-6, -6, 6, 6, color);
		graphics.pose().popMatrix();
	}

	// ---- Picking someone ----

	/** Corners around someone, a name, and the two buttons. The same for abilities that need a target and for combos. */
	private static void bracket(GuiGraphicsExtractor graphics, Font font, LivingEntity on, int color, float partial) {
		float[] top = project(graphics, on.getPosition(partial).add(0, on.getBbHeight() + 0.15, 0)), bottom = project(graphics, on.getPosition(partial)), middle = project(graphics, middle(on, partial));
		if (top == null || bottom == null || middle == null) {
			return;
		}
		float half = Math.max(9, Math.abs(bottom[1] - top[1]) / 2 + 3), beat = (float) Math.sin(Util.getMillis() / 140.0) * 1.2F, wide = half * 0.62F + 3 + beat, high = half + beat;
		int solid = 0xFF000000 | color;
		for (int sx : new int[] {-1, 1}) {
			for (int sy : new int[] {-1, 1}) {
				int cx = Math.round(middle[0] + sx * wide), cy = Math.round(middle[1] + sy * high);
				graphics.fill(Math.min(cx, cx - sx * 6), cy - 1, Math.max(cx, cx - sx * 6) + 1, cy + 1, solid);
				graphics.fill(cx - 1, Math.min(cy, cy - sy * 7), cx + 1, Math.max(cy, cy - sy * 7) + 1, solid);
			}
		}
		diamond(graphics, middle[0], middle[1] - high - 6, 3.5F, solid);
		Popups.big(graphics, font, on.getName().getString(), middle[0], middle[1] - high - 15, 0.8F, 0xFFFFFF, 1);
	}

	private static void prompt(GuiGraphicsExtractor graphics, Font font, String key, String text, int x, int y, int color) {
		int wide = font.width(key) + 6;
		graphics.fill(x, y, x + wide, y + 12, Ui.EDGE);
		graphics.fill(x + 1, y + 1, x + wide - 1, y + 11, 0xFF000000 | color);
		graphics.text(font, key, x + 3, y + 2, Ui.INK, true);
		graphics.text(font, text, x + wide + 4, y + 2, Ui.INK, true);
	}

	private static void aiming(GuiGraphicsExtractor graphics, Font font, Minecraft client, LocalPlayer player, float partial) {
		int x = graphics.guiWidth() / 2 + 18, y = graphics.guiHeight() / 2 - 14, which = ClientState.get(Field.AIMING) - 1;
		List<Ability> all = Abilities.all();
		if (which >= 0 && which < all.size() && all.get(which).aim() != null) {
			Ability ability = all.get(which);
			LivingEntity target = Aim.find(player, ability.aim(), ability.range());
			if (target != null) {
				bracket(graphics, font, target, ability.aim().color, partial);
			}
			graphics.text(font, ability.name(), x, y - 12, 0xFF000000 | ability.aim().color, true);
			prompt(graphics, font, Hud.key(Slot.PRIMARY), target == null ? ability.aim() == Aim.Side.ALLY ? "Look at a teammate" : "Look at an enemy" : "Use on " + target.getName().getString(), x, y, target == null ? 0x4A4052 : ability.aim().color);
			prompt(graphics, font, Hud.key(Slot.SECONDARY), "Cancel", x, y + 15, 0x4A4052);
			return;
		}
		if (Ride.isHovering()) {
			graphics.text(font, "Skybreaker", x, y - 12, 0xFF000000 | net.sean.dungeonmod.Net.OWN, true);
			prompt(graphics, font, Hud.key(Slot.PRIMARY), "Come down there", x, y, 0x2A5FB4);
			prompt(graphics, font, Hud.key(Slot.SECONDARY), "Come down there", x, y + 15, 0x2A5FB4);
			return;
		}
		if (ClientState.boss.grab) {
			prompt(graphics, font, Hud.key(Slot.SECONDARY), "Hold and walk back", x, y, 0x8D8078);
			return;
		}
		int combo = ClientState.get(Field.COMBO) - 1;
		if (combo >= 0 && combo < Combos.ALL.size() && client.level.getEntity(ClientState.get(Field.COMBO_WITH)) instanceof LivingEntity partner) {
			Combos.Combo one = Combos.ALL.get(combo);
			int left = ClientState.get(Field.COMBO_LEFT);
			bracket(graphics, font, partner, one.color(), partial);
			graphics.text(font, one.name(), x, y - 12, 0xFF000000 | one.color(), true);
			prompt(graphics, font, Hud.key(Slot.ULTIMATE), left < 0 ? "Waiting for them, " + (-left + 19) / 20 : left > 0 ? "Join in, " + (left + 19) / 20 : "Combine ultimates", x, y, left > 0 && Util.getMillis() / 200 % 2 == 0 ? 0xFFFFFF : one.color());
		}
	}

	// ---- Statuses ----

	/** Which status, stacks, and seconds left, for whoever has some. */
	private static List<int[]> statuses(int entity) {
		Known known = EFFECTS.get(entity);
		List<int[]> list = new ArrayList<>();
		if (known == null) {
			return list;
		}
		int gone = (int) ((Util.getMillis() - known.at) / 50);
		for (int i = 0; i + 2 < known.values.size(); i += 3) {
			int left = known.values.get(i + 2) - gone;
			if (left > -10) {
				list.add(new int[] {known.values.get(i), known.values.get(i + 1), Math.max(0, left)});
			}
		}
		return list;
	}

	private static void chip(GuiGraphicsExtractor graphics, Font font, String icon, int color, String seconds, int stacks, int x, int y, boolean bad) {
		graphics.fill(x, y, x + 13, y + 13, bad ? 0xFF5A1420 : 0xFF14402A);
		graphics.fill(x + 1, y + 1, x + 12, y + 12, 0xFF160E1E);
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + 1.5F, y + 1.5F);
		graphics.pose().scale(0.62F, 0.62F);
		Hud.icon(graphics, icon, 0, 0, 0xFF000000 | color);
		graphics.pose().popMatrix();
		if (stacks > 1) {
			Ui.tiny(graphics, font, Integer.toString(stacks), x + 9, y + 7, 0.6F, Ui.INK);
		}
		if (!seconds.isEmpty()) {
			Ui.small(graphics, font, seconds, x + 6.5F, y + 13, 0.6F, Ui.DIM);
		}
	}

	/** Bad things on you above your health, good things beside them. */
	private static void mine(GuiGraphicsExtractor graphics, Font font, LocalPlayer player) {
		int x = graphics.guiWidth() / 2 - 91, y = graphics.guiHeight() - 63, i = 0;
		if (player.isCreative() && !DungeonModClient.fighting()) {
			return;
		}
		String first = null;
		for (int[] one : statuses(player.getId())) {
			Status status = Status.values()[one[0]];
			chip(graphics, font, status.icon(), status.color, (one[2] + 19) / 20 + "s", one[1], x + i++ * 15, y, true);
			first = first == null ? status.label + ": " + status.description() : first;
		}
		if (first != null) { // the first one in words, so you learn what the pictures mean
			Ui.tiny(graphics, font, first, x, y - 7, 0.65F, 0xFFFFB0B0);
		}
		int right = graphics.guiWidth() / 2 + 78;
		for (Map.Entry<String, Long> buff : ClientState.buffs.entrySet()) {
			long left = (buff.getValue() - Util.getMillis() + 999) / 1000;
			if (left <= 0 || right < x + i * 15) {
				continue;
			}
			Perk perk = Perks.get(buff.getKey());
			Ability ability = Abilities.get(buff.getKey());
			chip(graphics, font, perk != null ? perk.icon : ability != null ? ability.icon() : "buff", ability != null ? ability.color() : 0xFFD35C, left + "s", 1, right, y, false);
			right -= 15;
		}
	}

	/** Who you're looking at: a name, a health bar and what's on them. */
	private static void target(GuiGraphicsExtractor graphics, Font font, Minecraft client, LocalPlayer player) {
		LivingEntity on = Aim.find(player, Aim.Side.ENEMY, 40);
		LivingEntity friend = Aim.find(player, Aim.Side.ALLY, 30);
		if (on == null) {
			on = friend;
		}
		if (on == null || on instanceof net.minecraft.world.entity.npc.villager.Villager || on instanceof net.sean.dungeonmod.Beast beast && (beast.move().equals("hidden") || beast.kind().label.isEmpty())) {
			return;
		}
		boolean boss = !ClientState.boss.name.isEmpty() && !(on instanceof Player) && on.getMaxHealth() > 60 && on.getCustomName() != null && ClientState.boss.name.startsWith(on.getName().getString());
		int middle = graphics.guiWidth() / 2, y = Hud.below;
		List<int[]> statuses = statuses(on.getId());
		if (!boss) { // a boss has its own bar already
			String name = on.getName().getString();
			graphics.fill(middle - 56, y, middle + 56, y + 16, 0xB0120B19);
			Ui.small(graphics, font, name, middle, y + 1, Math.min(0.8F, 106F / font.width(name)), Ui.INK);
			graphics.fill(middle - 53, y + 10, middle + 53, y + 14, Ui.EDGE);
			graphics.fill(middle - 52, y + 11, middle - 52 + Math.round(104 * Math.max(0, on.getHealth() / on.getMaxHealth())), y + 13, on instanceof Player ? 0xFF5AB4FF : 0xFFE8402C);
			y += 18;
		}
		int x = middle - Math.min(6, statuses.size()) * 15 / 2;
		for (int i = 0; i < Math.min(6, statuses.size()); i++) {
			Status status = Status.values()[statuses.get(i)[0]];
			chip(graphics, font, status.icon(), status.color, (statuses.get(i)[2] + 19) / 20 + "s", statuses.get(i)[1], x + i * 15, y, true);
		}
	}

	// ---- The party ----

	/** Teammates on the left: health, mana, and whether their ultimate is ready. */
	private static void party(GuiGraphicsExtractor graphics, Font font, LocalPlayer player) {
		int x = 6, y = Hud.mapBottom + 6;
		for (Tally one : ClientState.board) {
			if (one.id.equals(player.getUUID().toString()) || y > graphics.guiHeight() - 60) {
				continue;
			}
			HeroClass hero = HeroClass.byId(one.hero);
			graphics.fill(x, y, x + 78, y + 22, 0xA0120B19);
			graphics.fill(x, y, x + 2, y + 22, 0xFF000000 | hero.color);
			Ui.tiny(graphics, font, font.plainSubstrByWidth(one.name, 76), x + 5, y + 2, 0.75F, one.down || one.out ? Ui.RED : Ui.INK);
			graphics.fill(x + 5, y + 10, x + 62, y + 15, Ui.EDGE);
			graphics.fill(x + 6, y + 11, x + 6 + 55 * Math.min(one.health, one.mostHealth) / Math.max(1, one.mostHealth), y + 14, one.down ? 0xFF8A2A2A : 0xFFE8402C);
			graphics.fill(x + 5, y + 16, x + 62, y + 19, Ui.EDGE);
			graphics.fill(x + 6, y + 17, x + 6 + 55 * Math.min(one.mana, one.mostMana) / Math.max(1, one.mostMana), y + 18, 0xFF2F8FE8);
			ultimate(graphics, font, one.ultimate, x + 65, y + 8, 11);
			if (one.down || one.out) {
				Ui.tiny(graphics, font, one.out ? "Out" : one.revive > 0 ? "Getting up" : "Down " + one.left + "s", x + (one.out ? 30 : 16), y + 9, 0.7F, Ui.INK);
			}
			for (int[] status : statuses(one.entity)) {
				Hud.icon(graphics, Status.values()[status[0]].icon(), x + 80, y + 3, 0xFF000000 | Status.values()[status[0]].color);
				break;
			}
			y += 25;
		}
	}

	private static void ultimate(GuiGraphicsExtractor graphics, Font font, int charge, int x, int y, int size) {
		boolean ready = charge >= 100;
		graphics.fill(x, y, x + size, y + size, ready ? Ui.GOLD : 0xFF4B3760);
		graphics.fill(x + 1, y + 1, x + size - 1, y + size - 1, Ui.EDGE);
		graphics.fill(x + 1, y + size - 1 - (size - 2) * Math.min(100, charge) / 100, x + size - 1, y + size - 1, ready ? 0xFFFFB43C : 0xFF5A2A70);
		if (ready) {
			Ui.small(graphics, font, "!", x + size / 2F, y + size / 2F - 3.5F, 0.8F, Ui.INK);
		}
	}

	/** The TAB board. */
	static void board(GuiGraphicsExtractor graphics, Font font) {
		List<Tally> rows = ClientState.board;
		String[] columns = {"Health", "Kills", "Deaths", "Damage", "Healed", "Self", "Ultimate"};
		int[] spots = {163, 203, 232, 270, 310, 344, 384};
		int wide = 412, x = (graphics.guiWidth() - wide) / 2, high = 28 + rows.size() * 17, y = Math.max(20, (graphics.guiHeight() - high) / 3);
		Ui.panel(graphics, x, y, wide, high, 0x9B7BFF);
		graphics.text(font, "Party", x + 9, y + 9, Ui.INK, true);
		for (int c = 0; c < columns.length; c++) {
			Ui.small(graphics, font, columns[c], x + spots[c], y + 10, 0.8F, Ui.DIM);
		}
		for (int i = 0; i < rows.size(); i++) {
			Tally one = rows.get(i);
			HeroClass hero = HeroClass.byId(one.hero);
			int row = y + 23 + i * 17;
			graphics.fill(x + 5, row, x + wide - 5, row + 15, i % 2 == 0 ? Ui.ROW : 0xFF1F1527);
			graphics.fill(x + 5, row, x + 8, row + 15, 0xFF000000 | hero.color);
			graphics.text(font, font.plainSubstrByWidth(one.name, 66), x + 12, row + 4, one.down || one.out ? Ui.RED : Ui.INK, false);
			Ui.tiny(graphics, font, hero.label + " " + one.level, x + 80, row + 5, 0.7F, 0xFF000000 | SkillScreen.mix(hero.color, 0xFFFFFF, 0.3F));
			graphics.fill(x + 144, row + 10, x + 183, row + 13, Ui.EDGE);
			graphics.fill(x + 144, row + 10, x + 144 + 39 * Math.min(one.health, one.mostHealth) / Math.max(1, one.mostHealth), row + 13, 0xFFE8402C);
			Ui.small(graphics, font, one.out ? "Out" : one.down ? "Down" : one.health + " / " + one.mostHealth, x + spots[0], row + 2, 0.75F, Ui.INK);
			Object[] values = {one.kills, one.deaths, Ui.number(one.damage), Ui.number(one.healed), Ui.number(one.healedSelf)};
			for (int c = 0; c < values.length; c++) {
				Ui.small(graphics, font, String.valueOf(values[c]), x + spots[c + 1], row + 4, 0.9F, c == 2 ? 0xFFFFC890 : c == 3 ? 0xFF9DFFB0 : Ui.INK);
			}
			ultimate(graphics, font, one.ultimate, x + spots[6] - 7, row + 1, 13);
			if (one.ultimate < 100) {
				Ui.tiny(graphics, font, one.ultimate + "%", x + spots[6] + 9, row + 5, 0.65F, Ui.DIM);
			}
		}
	}

	// ---- The boss, the room and loot ----

	/** Its name, one bar with a line at each phase, and what to do about it. Returns where the next thing can go. */
	static int boss(GuiGraphicsExtractor graphics, Font font, int middle) {
		BossFight.Bar bar = ClientState.boss;
		if (bar.name.isEmpty()) {
			return 6;
		}
		int wide = 200, x = middle - wide / 2, y = 15;
		Popups.big(graphics, font, bar.name, middle, 9, 1, 0xFFFFFF, 1);
		graphics.fill(x - 1, y - 1, x + wide + 1, y + 9, bar.sealed ? 0xFF8A93A8 : 0xFF000000 | SkillScreen.mix(bar.color, 0x000000, 0.3F));
		graphics.fill(x, y, x + wide, y + 8, Ui.EDGE);
		int fill = Math.round(wide * Math.max(0, Math.min(1, bar.part)));
		graphics.fill(x, y, x + fill, y + 8, bar.sealed ? 0xFF6A7080 : 0xFF000000 | bar.color);
		graphics.fill(x, y, x + fill, y + 2, 0x50FFFFFF);
		for (double mark : bar.marks) {
			int at = x + (int) Math.round(wide * mark);
			graphics.fill(at - 1, y - 2, at + 1, y + 10, 0xFFFFFFFF);
		}
		if (bar.sealed) {
			Hud.icon(graphics, "lock", x - 18, y - 4, 0xFFC8D0E0);
		}
		if (!bar.hint.isEmpty()) {
			Popups.big(graphics, font, bar.hint, middle, y + 16, 0.85F, bar.sealed ? 0xC8D0E0 : 0xFFE08A, 1);
		}
		return y + (bar.hint.isEmpty() ? 13 : 23);
	}

	/** The event going on in this room, and what's different about it. Returns where the next thing can go. */
	static int room(GuiGraphicsExtractor graphics, Font font, int middle, int y) {
		var room = ClientState.room;
		if (!room.event.isEmpty()) {
			int wide = Math.max(font.width(room.event), font.width(room.goal)) + 34;
			graphics.fill(middle - wide / 2, y, middle + wide / 2, y + 24, 0xC0120B19);
			graphics.fill(middle - wide / 2, y, middle - wide / 2 + 2, y + 24, 0xFF000000 | room.color);
			Hud.icon(graphics, room.icon, middle - wide / 2 + 5, y + 4, 0xFF000000 | room.color);
			graphics.text(font, room.event, middle - wide / 2 + 25, y + 3, 0xFF000000 | room.color, true);
			graphics.text(font, room.goal, middle - wide / 2 + 25, y + 13, Ui.INK, true);
			if (room.part >= 0) {
				graphics.fill(middle - wide / 2, y + 24, middle + wide / 2, y + 27, Ui.EDGE);
				graphics.fill(middle - wide / 2, y + 24, middle - wide / 2 + wide * Math.min(100, room.part) / 100, y + 26, 0xFF000000 | room.color);
			}
			y += 30;
		}
		if (!room.modifiers.isEmpty()) {
			List<RoomModifier> modifiers = room.modifiers.stream().map(RoomModifier::valueOf).toList();
			int all = modifiers.stream().mapToInt(modifier -> font.width(modifier.label) + 20).sum(), x = middle - all / 2;
			for (RoomModifier modifier : modifiers) {
				int wide = font.width(modifier.label) + 18;
				graphics.fill(x, y, x + wide, y + 12, 0xC0120B19);
				graphics.pose().pushMatrix();
				graphics.pose().translate(x + 2, y + 1);
				graphics.pose().scale(0.62F, 0.62F);
				Hud.icon(graphics, modifier.icon, 0, 0, 0xFF000000 | modifier.color);
				graphics.pose().popMatrix();
				graphics.text(font, modifier.label, x + 15, y + 2, 0xFF000000 | SkillScreen.mix(modifier.color, 0xFFFFFF, 0.3F), true);
				x += wide + 2;
			}
			y += 15;
		}
		if (!room.ahead.isEmpty()) {
			Popups.big(graphics, font, "Next room: " + room.ahead, middle, graphics.guiHeight() / 2F + 40, 1, 0xFFE08A, 1);
		}
		return y;
	}

	private static void toasts(GuiGraphicsExtractor graphics, Font font) {
		long now = Util.getMillis();
		TOASTS.removeIf(toast -> now - toast.from > TOAST);
		int y = graphics.guiHeight() - 70;
		for (int i = TOASTS.size() - 1; i >= 0; i--) {
			Toast toast = TOASTS.get(i);
			float age = now - toast.from, slide = Math.min(1, age / 160), fade = Math.min(1, (TOAST - age) / 400);
			int wide = font.width(toast.text) + 26, x = graphics.guiWidth() - 4 - Math.round(wide * slide);
			int alpha = (int) (fade * 176) << 24;
			graphics.fill(x, y, x + wide, y + 18, alpha | 0x120B19);
			graphics.fill(x, y, x + 2, y + 18, (int) (fade * 255) << 24 | toast.color);
			if (fade > 0.6F) {
				graphics.item(toast.stack, x + 4, y + 1);
			}
			graphics.text(font, toast.text, x + 23, y + 5, Math.max(8, (int) (fade * 255)) << 24 | toast.color, true);
			y -= 20;
		}
	}
}
