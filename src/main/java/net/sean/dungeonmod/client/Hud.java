package net.sean.dungeonmod.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Ability;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Layout;
import net.sean.dungeonmod.Net.Field;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.Slot;

/** Health and mana bars where the hearts and hunger were, abilities beside the hotbar, and the run's status up top. */
public final class Hud {
	private static final int EDGE = 0xFF120B19, INK = 0xFFFFFFFF, DIM = 0xFFC3B2D1;
	static final int HEALTH_SHOWN = 5; // one point of game health reads as this many
	private static final HudElement NOTHING = (graphics, delta) -> {
	};

	private static final int CELL = 13; // one dungeon cell on the map, in pixels
	/** Where the free space starts under what's at the top, and under the map. */
	static int below = 6, mapBottom = 4;

	private Hud() {
	}

	public static void register() {
		for (Identifier hidden : new Identifier[] {VanillaHudElements.HEALTH_BAR, VanillaHudElements.ARMOR_BAR, VanillaHudElements.FOOD_BAR}) {
			HudElementRegistry.replaceElement(hidden, vanilla -> NOTHING);
		}
		// Our own XP bar takes this spot while you fight.
		for (Identifier shared : new Identifier[] {VanillaHudElements.EXPERIENCE_LEVEL, VanillaHudElements.INFO_BAR, VanillaHudElements.INFO_BAR_FOREGROUND}) {
			HudElementRegistry.replaceElement(shared, vanilla -> (graphics, delta) -> {
				if (!DungeonModClient.fighting()) {
					vanilla.extractRenderState(graphics, delta);
				}
			});
		}
		// Cutscenes have the screen to themselves.
		for (Identifier busy : new Identifier[] {VanillaHudElements.HOTBAR, VanillaHudElements.CROSSHAIR, VanillaHudElements.INFO_BAR, VanillaHudElements.INFO_BAR_FOREGROUND,
				VanillaHudElements.EXPERIENCE_LEVEL, VanillaHudElements.HELD_ITEM_TOOLTIP, VanillaHudElements.BOSS_BAR, VanillaHudElements.OVERLAY_MESSAGE, VanillaHudElements.MOB_EFFECTS}) {
			HudElementRegistry.replaceElement(busy, vanilla -> (graphics, delta) -> {
				if (!CutscenePlayer.isPlaying() && !(busy == VanillaHudElements.CROSSHAIR && Sights.hidesCrosshair())) {
					vanilla.extractRenderState(graphics, delta);
				}
			});
		}
		HudElementRegistry.addLast(DungeonMod.id("cutscene"), (graphics, delta) -> CutscenePlayer.draw(graphics, Minecraft.getInstance().font, delta.getGameTimeDeltaPartialTick(true)));
		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, DungeonMod.id("bars"), Hud::draw);
		// Ours says a lot more than the game's own list of names.
		HudElementRegistry.replaceElement(VanillaHudElements.PLAYER_LIST, vanilla -> (graphics, delta) -> {
			Minecraft client = Minecraft.getInstance();
			if (ClientState.get(Field.PHASE) == 0 || ClientState.board.isEmpty()) {
				vanilla.extractRenderState(graphics, delta);
			} else if (client.options.keyPlayerList.isDown() && !CutscenePlayer.isPlaying()) {
				Overlay.board(graphics, client.font);
			}
		});
	}

	private static void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		if (player == null || CutscenePlayer.isPlaying()) {
			return;
		}
		int middle = graphics.guiWidth() / 2, bottom = graphics.guiHeight();
		if (AltarScreen.isRevealing()) { // the card has the middle of the screen to itself
			Overlay.draw(graphics, client.font, delta.getGameTimeDeltaPartialTick(true));
			AltarScreen.drawReveal(graphics, client.font);
			return;
		}
		Sights.draw(graphics, client.font, delta.getGameTimeDeltaPartialTick(true));
		status(graphics, client.font, middle);
		if (ClientState.get(Field.PHASE) > 0) {
			Overlay.draw(graphics, client.font, delta.getGameTimeDeltaPartialTick(true));
		}
		Popups.draw(graphics, client.font);
		downed(graphics, client.font, middle);
		if (player.isSpectator() || player.isCreative() && !DungeonModClient.fighting()) {
			return;
		}
		int y = bottom - 41;
		boolean fighting = DungeonModClient.fighting();
		int health = Math.round(player.getHealth() * HEALTH_SHOWN), most = Math.round(player.getMaxHealth() * HEALTH_SHOWN);
		bar(graphics, client.font, middle - 91, y, fighting ? 106 : 182, player.getHealth() / player.getMaxHealth(),
				ClientState.get(Field.BUFFED) > 0 ? 0xFFFF7A1A : 0xFFE8402C, health + " / " + most);
		int shield = ClientState.get(Field.SHIELD);
		if (shield > 0) { // sits on top of the health bar
			int wide = Math.min(fighting ? 104 : 180, (fighting ? 104 : 180) * shield / Math.max(1, most));
			graphics.fill(middle - 90, y + 1, middle - 90 + wide, y + 4, 0xFFBFD8FF);
		}
		if (!fighting) {
			return;
		}
		int mana = ClientState.get(Field.MANA), mostMana = Math.max(1, ClientState.get(Field.MAX_MANA));
		bar(graphics, client.font, middle + 19, y, 72, mana / (float) mostMana, 0xFF2F8FE8, Integer.toString(mana));
		// XP toward the next level
		int xp = ClientState.get(Field.XP), next = Math.max(1, ClientState.get(Field.XP_NEXT)), color = 0xFF000000 | ClientState.progress.heroClass().color;
		graphics.fill(middle - 91, bottom - 29, middle + 91, bottom - 24, EDGE);
		graphics.fill(middle - 90, bottom - 28, middle - 90 + 180 * Math.min(xp, next) / next, bottom - 25, color);
		graphics.pose().pushMatrix();
		graphics.pose().translate(middle, bottom - 29);
		graphics.pose().scale(0.6F, 0.6F);
		String level = "Level " + ClientState.get(Field.LEVEL);
		graphics.text(client.font, level, -client.font.width(level) / 2, 0, INK, true);
		graphics.pose().popMatrix();

		extra(graphics, client.font, middle - 91 - (player.getOffhandItem().isEmpty() ? 26 : 55), bottom - 21, mana);
		Meters.draw(graphics, client.font, middle);
		velocity(graphics, middle + 92, bottom);
		defiance(graphics, client.font, middle + 92, bottom);
		int x = middle + 98 + (player.getOffhandItem().isEmpty() ? 0 : 2);
		ability(graphics, client.font, x, bottom - 21, Slot.SECONDARY, 0, mana);
		ability(graphics, client.font, x + 21, bottom - 21, Slot.ABILITY_1, 1, mana);
		ability(graphics, client.font, x + 42, bottom - 21, Slot.ABILITY_2, 2, mana);
		ultimate(graphics, client.font, x + 66, bottom - 27);
	}

	private static int price(Ability ability) {
		return net.sean.dungeonmod.Config.get().abilitiesCostMana ? ability.mana() : 0;
	}

	/** Velocity: upright, just left of the abilities. The notch is where the stronger versions start. */
	private static void velocity(GuiGraphicsExtractor graphics, int x, int bottom) {
		int shown = ClientState.get(Field.VELOCITY) - 1, high = 34, top = bottom - 1 - high;
		if (shown < 0) {
			return;
		}
		boolean full = ClientState.get(Field.FULL_SPEED) > 0;
		graphics.fill(x, top, x + 5, top + high, full ? 0xFFF4F8FF : EDGE);
		graphics.fill(x + 1, top + 1, x + 4, top + high - 1, EDGE);
		int tall = (high - 2) * shown / 100, end = top + high - 1;
		graphics.fill(x + 1, end - tall, x + 4, end, full ? 0xFFE6F1FF : 0xFF7F9DC4);
		graphics.fill(x + 1, end - tall, x + 2, end, full ? 0xFFFFFFFF : 0xFFA9C2E2);
		if (full) { // streaks that run up it
			for (int i = 0; i < 3; i++) {
				int at = (int) ((net.minecraft.util.Util.getMillis() / 14 + i * 11) % (high - 2));
				if (at < tall - 3) {
					graphics.fill(x + 1 + i, end - at - 4, x + 2 + i, end - at, 0xFF8FB4E8);
				}
			}
		}
		int stored = ClientState.get(Field.STORED) - 1; // for Velocity Vault
		if (stored >= 0) {
			int rise = (high - 2) * stored / 100;
			graphics.fill(x - 4, top, x - 1, top + high, EDGE);
			graphics.fill(x - 3, end - rise, x - 2, end, 0xFFFFC46B);
		}
		int notch = end - (high - 2) * 80 / 100;
		graphics.fill(x - 1, notch, x + 6, notch + 1, full ? 0xFFFFFFFF : 0xFFC3B2D1);
	}

	/** Defiance, in the same place, since nobody has both: six notches. The thin one next to it is what's stored for the next hit, or what Iron Bastion has taken. */
	private static void defiance(GuiGraphicsExtractor graphics, Font font, int x, int bottom) {
		int steps = ClientState.get(Field.DEFIANCE) - 1, high = 34, top = bottom - 1 - high, end = top + high - 1;
		int bastion = ClientState.get(Field.BASTION) - 1, stored = bastion >= 0 ? bastion : ClientState.get(Field.CHARGE);
		if (stored > 0 || bastion == 0) {
			boolean full = stored >= 80; // where stone comes out of the ground
			boolean blink = full && net.minecraft.util.Util.getMillis() / 120 % 2 == 0;
			graphics.fill(x - 4, top, x - 1, top + high, EDGE);
			graphics.fill(x - 3, end - (high - 2) * Math.min(100, stored) / 100, x - 2, end, blink ? 0xFFFFE0A0 : full ? 0xFFFFA63D : 0xFFE0701E);
		}
		if (steps < 0) {
			return;
		}
		boolean full = steps >= 6;
		graphics.fill(x, top, x + 5, top + high, EDGE);
		for (int i = 0; i < 6; i++) {
			int low = end - i * 16 / 3, up = end - (i + 1) * 16 / 3 + 1;
			graphics.fill(x + 1, up, x + 4, low, i >= steps ? 0xFF3A3338 : full ? 0xFFFF3A22 : SkillScreen.mix(0x8A6A62, 0xE8402C, steps / 6F) | 0xFF000000);
			if (i < steps) {
				graphics.fill(x + 1, up, x + 2, low, 0x50FFFFFF);
			}
		}
		if (full) { // sparks off the top
			long time = net.minecraft.util.Util.getMillis();
			for (int i = 0; i < 4; i++) {
				int up = (int) ((time / 45 + i * 5) % 14), off = (int) ((i * 7 + time / 700) % 5);
				graphics.fill(x + off, top + 6 - up, x + off + 1, top + 7 - up, up < 7 ? 0xFFFFD27A : 0xC0FF7A2A);
			}
		}
		if (steps == 0) {
			return;
		}
		net.sean.dungeonmod.Config.Vanguard c = net.sean.dungeonmod.Config.get().vanguard;
		String[] lines = {Integer.toString(ClientState.get(Field.ENEMIES)), "+" + Math.round(steps * c.damageEach) + "%", "-" + Math.round(steps * c.guardEach) + "%"};
		int[] colors = {INK, 0xFFFF9A7A, 0xFFBFD8FF};
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + 2.5F, top - 22);
		graphics.pose().scale(0.6F, 0.6F);
		for (int i = 0; i < 3; i++) {
			graphics.text(font, lines[i], -font.width(lines[i]) / 2, i * 10, colors[i], true);
		}
		graphics.pose().popMatrix();
	}

	/** One of the HUD's numbered fields, counting from the first of its kind. */
	private static int nth(Field first, int steps) {
		int at = first.ordinal() + steps;
		return at < ClientState.status.size() ? ClientState.status.get(at) : 0;
	}

	/** The ability in one of the four slots, as the server sees it. */
	private static Ability skill(int which) {
		java.util.List<Ability> all = Abilities.all();
		return all.get(Math.max(0, Math.min(all.size() - 1, nth(Field.SKILL_1, which))));
	}

	private static void bar(GuiGraphicsExtractor graphics, Font font, int x, int y, int width, float full, int color, String label) {
		graphics.fill(x, y, x + width, y + 10, EDGE);
		int fill = Math.round((width - 2) * Math.max(0, Math.min(1, full)));
		graphics.fill(x + 1, y + 1, x + 1 + fill, y + 9, color);
		graphics.fill(x + 1, y + 1, x + 1 + fill, y + 3, 0x50FFFFFF);
		graphics.fill(x + 1, y + 7, x + 1 + fill, y + 9, 0x40000000);
		graphics.text(font, label, x + (width - font.width(label)) / 2, y + 1, INK, true);
	}

	private static void ability(GuiGraphicsExtractor graphics, Font font, int x, int y, Slot slot, int which, int mana) {
		if (nth(Field.SKILL_1, which) < 0) { // this weapon has no right click
			return;
		}
		Ability ability = skill(which);
		int left = nth(Field.COOL_1, which * 2), full = Math.max(1, nth(Field.FULL_1, which * 2));
		graphics.fill(x, y, x + 20, y + 20, EDGE);
		icon(graphics, ability.icon(), x + 2, y + 2, 0xFF000000 | ability.color());
		if (left > 0) {
			graphics.fill(x + 1, y + 19 - Math.round(18F * left / full), x + 19, y + 19, 0xC0120B19);
			String seconds = Integer.toString((left + 19) / 20);
			graphics.text(font, seconds, x + 10 - font.width(seconds) / 2, y + 6, INK, true);
		} else if (mana < price(ability) || isAlone(ability)) {
			graphics.fill(x + 1, y + 1, x + 19, y + 19, 0xA0120B19);
		}
		going(graphics, ability, x, y + 20, 20);
		if (ability.id().equals(net.sean.dungeonmod.Assassin.FLASHSTEP)) {
			String charges = Integer.toString(Math.max(0, ClientState.get(Field.STEPS) - 1));
			graphics.text(font, charges, x + 19 - font.width(charges), y + 12, INK, true);
		}
		label(graphics, font, slot, x + 10, y - 9);
	}

	/** Whether it needs a teammate and there's none close enough. */
	private static boolean isAlone(Ability ability) {
		boolean rally = ability.id().equals(net.sean.dungeonmod.Bulwark.RALLY);
		if (!rally && !ability.id().equals(net.sean.dungeonmod.Bulwark.INTERCEPT)) {
			return false;
		}
		Minecraft client = Minecraft.getInstance();
		double far = rally ? net.sean.dungeonmod.Config.get().vanguard.rallyRange : ability.range();
		return client.level.players().stream().noneMatch(other -> other != client.player && other.isAlive() && !other.isSpectator() && !net.sean.dungeonmod.Downed.is(other) && other.distanceTo(client.player) <= far);
	}

	/** The orb's button, on the other side of the hotbar. Only there while you have one out. */
	private static void extra(GuiGraphicsExtractor graphics, Font font, int x, int y, int mana) {
		int which = ClientState.get(Field.EXTRA) - 1;
		java.util.List<Ability> all = Abilities.all();
		if (which < 0 || which >= all.size()) {
			return;
		}
		Ability ability = all.get(which);
		int left = ClientState.get(Field.EXTRA_COOL), full = Math.max(1, ClientState.get(Field.EXTRA_FULL));
		graphics.fill(x, y, x + 20, y + 20, EDGE);
		icon(graphics, ability.icon(), x + 2, y + 2, 0xFF000000 | ability.color());
		if (left > 0) {
			graphics.fill(x + 1, y + 19 - Math.round(18F * left / full), x + 19, y + 19, 0xC0120B19);
			String seconds = Integer.toString((left + 19) / 20);
			graphics.text(font, seconds, x + 10 - font.width(seconds) / 2, y + 6, INK, true);
		} else if (mana < price(ability)) {
			graphics.fill(x + 1, y + 1, x + 19, y + 19, 0xA0120B19);
		}
		label(graphics, font, Slot.EXTRA, x + 10, y - 9);
	}

	/** While you're down, or helping someone who is. */
	private static void downed(GuiGraphicsExtractor graphics, Font font, int middle) {
		int left = ClientState.get(Field.DOWN), revive = ClientState.get(Field.REVIVE), y = graphics.guiHeight() / 2 + 26;
		if (left == 0 && revive == 0) {
			return;
		}
		String text = left == 0 ? "Helping them up" : revive > 0 ? "Hold on, you're being helped" : "Down! " + left;
		if (left > 0) {
			graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), 0x38A00010);
		}
		Popups.big(graphics, font, text, middle, y, 1.4F, left > 0 && revive == 0 ? 0xFF8A8A : 0x9DFFB0, 1);
		if (left > 0 && revive == 0) {
			Popups.big(graphics, font, "Crawl to a teammate. They can hold left click on you to help you up", middle, y + 14, 1, 0xE0D6E8, 1);
		}
		int part = revive > 0 ? revive : left * 100 / 30;
		graphics.fill(middle - 51, y + 22, middle + 51, y + 28, EDGE);
		graphics.fill(middle - 50, y + 23, middle - 50 + Math.min(100, part), y + 27, revive > 0 ? 0xFF7BE07A : 0xFFE8402C);
	}

	private static void ultimate(GuiGraphicsExtractor graphics, Font font, int x, int y) {
		int charge = ClientState.get(Field.ULTIMATE);
		boolean ready = charge >= 100;
		graphics.fill(x, y, x + 26, y + 26, ready ? 0xFFFFD35C : EDGE);
		graphics.fill(x + 2, y + 2, x + 24, y + 24, EDGE);
		graphics.fill(x + 2, y + 24 - Math.round(22 * charge / 100F), x + 24, y + 24, ready ? 0xFFB8321F : 0xFF5A2A50);
		icon(graphics, skill(3).icon(), x + 5, y + 5, 0xFF000000 | skill(3).color());
		if (!ready) {
			graphics.fill(x + 2, y + 2, x + 24, y + 24, 0x90120B19);
			String text = charge + "%";
			graphics.text(font, text, x + 13 - font.width(text) / 2, y + 9, INK, true);
		}
		going(graphics, skill(3), x, y + 26, 26);
		label(graphics, font, Slot.ULTIMATE, x + 13, y - 9);
	}

	/** How long an ability that's still going has left, along the bottom of its icon. */
	private static void going(GuiGraphicsExtractor graphics, Ability ability, int x, int bottom, int wide) {
		int which = ClientState.get(Field.GOING) - 1;
		if (which >= 0 && Abilities.all().indexOf(ability) == which) {
			graphics.fill(x, bottom - 3, x + wide, bottom, EDGE);
			graphics.fill(x + 1, bottom - 2, x + 1 + (wide - 2) * ClientState.get(Field.GOING_LEFT) / 100, bottom - 1, 0xFFFFC46B);
		}
	}

	/** Whatever the button is bound to, shortened to fit. */
	static String key(Slot slot) {
		String key = DungeonModClient.KEYS.get(slot).getTranslatedKeyMessage().getString();
		return switch (key) {
			case "Left Button" -> "LMB";
			case "Right Button" -> "RMB";
			case "Left Control", "Right Control" -> "Ctrl";
			case "Left Shift", "Right Shift" -> "Shft";
			default -> key.length() > 4 ? key.substring(0, 4) : key;
		};
	}

	private static void label(GuiGraphicsExtractor graphics, Font font, Slot slot, int middle, int y) {
		String key = key(slot);
		graphics.text(font, key, middle - font.width(key) / 2, y, DIM, true);
	}

	static void icon(GuiGraphicsExtractor graphics, String name, int x, int y, int tint) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, DungeonMod.id("textures/gui/" + name + ".png"), x, y, 0, 0, 16, 16, 16, 16, tint);
	}

	private static void status(GuiGraphicsExtractor graphics, Font font, int middle) {
		int phase = ClientState.get(Field.PHASE), mine = ClientState.get(Field.READY);
		if (phase == 0) {
			return;
		}
		String key = DungeonModClient.KEYS.get(Slot.READY).getTranslatedKeyMessage().getString();
		int seconds = ClientState.get(Field.SECONDS);
		String top, under = "";
		if (phase == 2) {
			top = "Entering in " + seconds;
			under = "Press " + key + " to cancel";
		} else if (phase == 1) {
			top = "Floor " + ClientState.get(Field.FLOOR) + ": " + ClientState.get(Field.READY_COUNT) + " of " + ClientState.get(Field.PLAYERS) + " ready";
			under = mine == 1 ? "Waiting for the others" : "Press " + key + " at any time to go in";
		} else if (mine != 2) {
			top = "Dungeon in progress";
			under = "You can join the next run";
		} else if (phase == 4) {
			top = "Dungeon cleared";
			under = "Step into the exit when you're done, " + Ui.clock(seconds) + " left. " + key + " for the results";
		} else {
			int won = ClientState.get(Field.CLEARED), needed = ClientState.get(Field.NEEDED), boss = ClientState.get(Field.BOSS);
			int left = ClientState.get(Field.LEFT);
			// The clock turns into a countdown once it matters.
			top = "Floor " + ClientState.get(Field.FLOOR) + "   " + (left < 300 ? Ui.clock(left) + " left" : Ui.clock(ClientState.get(Field.TIME)));
			int alive = ClientState.get(Field.ALIVE), inside = ClientState.get(Field.IN_PORTAL);
			under = !ClientState.offer.isEmpty() ? "Press " + key + " to choose your upgrade" : boss == 2 ? "Beat the boss" : inside > 0 && inside < alive ? inside + " of " + alive + " in the portal" : won < needed ? "Clear " + (needed - won) + " more " + (needed - won == 1 ? "room" : "rooms") + " to open the boss door"
					: boss == 0 ? "Find the boss door" : alive > 1 ? "Everyone into the portal" : "Step into the portal";
		}
		boolean quiet = phase == 3 && ClientState.get(Field.BOSS) == 2 && ClientState.offer.isEmpty(); // the boss bar says enough
		int y = Overlay.boss(graphics, font, middle);
		if (phase == 3 && ClientState.get(Field.MINI) > 0) {
			y = Math.max(y, 5 + 19 * ClientState.get(Field.MINI)); // under the minibosses' bars
		}
		if (!quiet) {
			int width = Math.max(font.width(top), font.width(under)) + 12;
			graphics.fill(middle - width / 2, y, middle + width / 2, y + (under.isEmpty() ? 14 : 25), 0xB0120B19);
			graphics.text(font, top, middle - font.width(top) / 2, y + 3, INK, true);
			graphics.text(font, under, middle - font.width(under) / 2, y + 14, DIM, true);
			y += under.isEmpty() ? 17 : 28;
		}
		below = Overlay.room(graphics, font, middle, y);
		String coins = String.format(java.util.Locale.ROOT, "%,d", ClientState.get(Field.COINS));
		int right = graphics.guiWidth() - 6;
		graphics.text(font, coins, right - font.width(coins), 8, 0xFFFFD35C, true);
		graphics.blit(RenderPipelines.GUI_TEXTURED, DungeonMod.id("textures/item/coin.png"), right - font.width(coins) - 18, 4, 0, 0, 16, 16, 16, 16);
		int purse = 22;
		if (ClientState.get(Field.ESSENCE) > 0 || ClientState.get(Field.AETHER) > 0) {
			SmithScreen.money(graphics, "essence", ClientState.get(Field.ESSENCE), 0xFF8CF0C8, right, 20);
			SmithScreen.money(graphics, "aether", ClientState.get(Field.AETHER), 0xFFB79CFF, right, 36);
			purse = 56;
		}
		int points = ClientState.get(Field.POINTS);
		if (phase < 3) {
			String character = DungeonModClient.CHARACTER.getTranslatedKeyMessage().getString() + ": Character";
			graphics.text(font, character, right - font.width(character), purse + (points > 0 ? 11 : 0), DIM, true);
		}
		if (points > 0 && phase < 3) {
			String spend = DungeonModClient.SKILLS.getTranslatedKeyMessage().getString() + ": " + points + (points == 1 ? " skill point" : " skill points");
			graphics.text(font, spend, right - font.width(spend), purse, INK, true);
		}
		map(graphics, font);
	}

	/** Rooms you've found, top left. Grey ones are still waiting, bright ones are cleared, and a red bar is a shut door. */
	private static void map(GuiGraphicsExtractor graphics, Font font) {
		java.util.List<Integer> chart = ClientState.chart;
		mapBottom = 4;
		if (chart.size() < 2) {
			return;
		}
		int wide = chart.get(0), deep = chart.get(1), left = 8, top = 8;
		mapBottom = top + deep * CELL + 4;
		graphics.fill(left - 4, top - 4, left + wide * CELL + 4, top + deep * CELL + 4, 0xB0120B19);
		for (int z = 0; z < deep; z++) {
			for (int x = 0; x < wide; x++) {
				int at = 2 + (z * wide + x) * 3, room = chart.get(at), state = chart.get(at + 1);
				if (room == 0) {
					continue;
				}
				int color = color(Layout.Kind.values()[chart.get(at + 2)]);
				if (state == 1) {
					color = Layout.Kind.values()[chart.get(at + 2)] == Layout.Kind.BOSS ? 0xFF6E1F2B : 0xFF5C5566;
				} else if (state == 2 && net.minecraft.util.Util.getMillis() / 300 % 2 == 0) {
					color = INK;
				}
				// Cells of the same room run together.
				int x0 = left + x * CELL + 1, z0 = top + z * CELL + 1;
				boolean east = x + 1 < wide && chart.get(at + 3) == room, south = z + 1 < deep && chart.get(at + wide * 3) == room;
				graphics.fill(x0, z0, x0 + CELL - (east ? 0 : 2), z0 + CELL - (south ? 0 : 2), color);
			}
		}
		for (int i = 2 + wide * deep * 3; i + 3 < chart.size(); i += 4) {
			int x = left + chart.get(i) * CELL, z = top + chart.get(i + 1) * CELL;
			int color = chart.get(i + 3) == 1 ? 0xFFFF3B30 : 0xFFD9CDE6;
			if (chart.get(i + 2) == 1) {
				graphics.fill(x + CELL - 1, z + 4, x + CELL + 1, z + 9, color);
			} else {
				graphics.fill(x + 4, z + CELL - 1, x + 9, z + CELL + 1, color);
			}
		}
		Minecraft client = Minecraft.getInstance();
		for (AbstractClientPlayer other : client.level.players()) {
			double x = (other.getX() - Rooms.ORIGIN_X) / Rooms.CELL, z = (other.getZ() - Rooms.ORIGIN_Z) / Rooms.CELL;
			if (x < 0 || z < 0 || x >= wide || z >= deep || other.isSpectator()) {
				continue;
			}
			int px = left + (int) (x * CELL), pz = top + (int) (z * CELL);
			graphics.fill(px - 2, pz - 2, px + 2, pz + 2, 0xFF000000);
			graphics.fill(px - 1, pz - 1, px + 1, pz + 1, other == client.player ? 0xFF5FE0D6 : 0xFFFFD35C);
		}
	}

	private static int color(Layout.Kind kind) {
		return switch (kind) {
			case START -> 0xFF4FAE5B;
			case BOSS -> 0xFFC2303A;
			case TREASURE -> 0xFFE8B33C;
			case SHRINE -> 0xFFE9E4F2;
			case CRYPT -> 0xFF7E6BB0;
			case BONES -> 0xFFB9AD93;
			case NEST -> 0xFF6E8F4E;
			case BARRACKS -> 0xFFA5774A;
			case EMBER -> 0xFFD0632F;
			case LAIR -> 0xFFD94FB0;
		};
	}
}
