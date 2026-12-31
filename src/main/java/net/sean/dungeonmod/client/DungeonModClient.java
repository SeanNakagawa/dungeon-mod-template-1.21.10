package net.sean.dungeonmod.client;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.platform.InputConstants;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.sean.dungeonmod.Arms;
import net.sean.dungeonmod.Crates;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Equipment;
import net.sean.dungeonmod.Gear;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.Move;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Slot;

public class DungeonModClient implements ClientModInitializer {
	private static final Identifier LAYER = DungeonMod.id("combat");
	private static final int BUFFER = 6; // a press this many ticks early still counts

	// These share buttons with the normal game, but only while you hold a class weapon.
	private static final KeyMappingContext FIGHTING = new KeyMappingContext() {
		@Override
		public boolean isActive(Minecraft client) {
			return client.gui.screen() == null && fighting();
		}

		@Override
		public boolean conflicts(KeyMappingContext other) {
			return other == this;
		}
	};
	private static final KeyMappingContext IN_DUNGEON = new KeyMappingContext() {
		@Override
		public boolean isActive(Minecraft client) {
			return client.gui.screen() == null;
		}

		@Override
		public boolean conflicts(KeyMappingContext other) {
			return other == this || other == FIGHTING || other == IN_GAME;
		}
	};

	public static final Map<Slot, KeyMapping> KEYS = new EnumMap<>(Slot.class);
	public static KeyMapping SKILLS, CHARACTER, PING, ABILITIES;
	private static Slot wanted;
	private static int wantedFor;
	private static int lastPhase;
	private static int pushTicks;
	private static boolean guarding; // right click, for weapons that hold it down
	private static boolean flat, stopping; // whether the push also decides up and down, and ends on the spot
	private static int heft; // which way the hammer pulls them, 1 to the right
	private static boolean holding; // left click, for drawing a bow
	private static Vec3 push = Vec3.ZERO;

	public static boolean fighting() {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && !player.isSpectator() && Gear.isFighting(player);
	}

	static boolean holdsShortsword() {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && Gear.isWeapon(player.getMainHandItem()) && Gear.held(player).type() == net.sean.dungeonmod.WeaponType.SHORTSWORD;
	}

	static boolean holdsHandbows() {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && Gear.isFighting(player) && Gear.held(player).type() == net.sean.dungeonmod.WeaponType.HANDBOWS;
	}

	static boolean holdsCharged() {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && Gear.isFighting(player) && Gear.held(player).type().charges();
	}

	/** Looking at something right click opens: a chest, the blacksmith or his table. */
	public static boolean canClick() {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || client.level.dimension() != Dungeon.LEVEL) {
			return false;
		}
		return client.hitResult instanceof BlockHitResult block && block.getType() != net.minecraft.world.phys.HitResult.Type.MISS
				&& Crates.isClickable(client.level.getBlockState(block.getBlockPos()).getBlock())
				|| client.hitResult instanceof EntityHitResult entity && entity.getEntity() instanceof net.minecraft.world.entity.npc.villager.Villager;
	}

	@Override
	public void onInitializeClient() {
		Tendrils.register();
		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(net.sean.dungeonmod.Dummy.TYPE, DummyRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(net.sean.dungeonmod.Beast.TYPE, BeastRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(net.sean.dungeonmod.Actor.TYPE, ActorRenderer::new);
		KeyMapping.Category category = KeyMapping.Category.register(DungeonMod.id("dungeon"));
		key(Slot.PRIMARY, "primary", InputConstants.Type.MOUSE, InputConstants.MOUSE_BUTTON_LEFT, category, FIGHTING);
		key(Slot.SECONDARY, "secondary", InputConstants.Type.MOUSE, InputConstants.MOUSE_BUTTON_RIGHT, category, FIGHTING);
		key(Slot.ABILITY_1, "ability_1", InputConstants.Type.KEYBOARD, InputConstants.KEY_G, category, FIGHTING);
		key(Slot.ABILITY_2, "ability_2", InputConstants.Type.KEYBOARD, InputConstants.KEY_Z, category, FIGHTING);
		key(Slot.ULTIMATE, "ultimate", InputConstants.Type.KEYBOARD, InputConstants.KEY_Q, category, FIGHTING);
		key(Slot.EXTRA, "extra", InputConstants.Type.KEYBOARD, InputConstants.KEY_LCONTROL, category, FIGHTING);
		key(Slot.READY, "ready", InputConstants.Type.KEYBOARD, InputConstants.KEY_Y, category, IN_DUNGEON);

		SKILLS = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.dungeon-mod.skills", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, category), IN_DUNGEON);

		CHARACTER = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.dungeon-mod.character", InputConstants.Type.KEYBOARD, InputConstants.KEY_U, category), IN_DUNGEON);
		ABILITIES = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.dungeon-mod.abilities", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, category), IN_DUNGEON);
		PING = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.dungeon-mod.ping", InputConstants.Type.MOUSE, InputConstants.MOUSE_BUTTON_MIDDLE, category), IN_DUNGEON);

		PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(WeaponMotion.LAYER, 1400, WeaponMotion::new);
		PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, 1500, player -> new CombatAnimation(player instanceof net.minecraft.world.entity.player.Player person ? person : null));
		ClientPlayNetworking.registerGlobalReceiver(Net.Status.TYPE, (payload, context) -> {
			int before = ClientState.get(Net.Field.COINS);
			boolean known = !ClientState.status.isEmpty();
			ClientState.status = payload.values();
			if (known && ClientState.get(Net.Field.COINS) > before) {
				Popups.coins(ClientState.get(Net.Field.COINS) - before);
			}
		});
		ClientPlayNetworking.registerGlobalReceiver(Net.Number.TYPE, (payload, context) -> Popups.number(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Growth.TYPE, (payload, context) -> Growths.add(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Prop.TYPE, (payload, context) -> Props.add(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Line.TYPE, (payload, context) -> Props.add(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Chain.TYPE, (payload, context) -> Chains.add(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Cast.TYPE, (payload, context) -> SpellView.add(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Held.TYPE, (payload, context) -> Carried.add(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Fell.TYPE, (payload, context) -> Carried.add(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Sash.TYPE, (payload, context) -> Swings.add(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Crack.TYPE, (payload, context) -> Swings.add(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Form.TYPE, (payload, context) -> {
			Minecraft client = context.client();
			if (client.level != null && client.level.getEntity(payload.entity()) instanceof AbstractClientPlayer player && WeaponMotion.of(player) != null) {
				if (payload.motion() == 0) {
					WeaponMotion.of(player).stop();
					return;
				}
				WeaponMotion.of(player).play(net.sean.dungeonmod.Motion.values()[payload.motion() - 1], payload.ticks(), payload.start());
				if (player == client.player) {
					wantedFor = 0; // that press was used
					heft = payload.motion() - 1 == net.sean.dungeonmod.Motion.HAMMER_LEFT.ordinal() ? -1 : payload.motion() - 1 == net.sean.dungeonmod.Motion.HAMMER_RIGHT.ordinal() ? 1 : 0;
				}
			}
		});
		ClientPlayNetworking.registerGlobalReceiver(Net.Gust.TYPE, (payload, context) -> {
			if (payload.kind() >= net.sean.dungeonmod.Vanguard.Show.CUT) {
				Barriers.add(payload);
			} else if (payload.kind() >= net.sean.dungeonmod.Vanguard.Show.BLAST) {
				Force.add(payload);
			} else {
				Gusts.add(payload);
			}
		});
		ClientPlayNetworking.registerGlobalReceiver(Net.Rite.TYPE, (payload, context) -> Rites.add(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Mark.TYPE, (payload, context) -> Marks.add(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Effects.TYPE, (payload, context) -> Overlay.effects(payload));
		ClientPlayNetworking.registerGlobalReceiver(Net.Tell.TYPE, (payload, context) -> hear(context.client(), payload.topic(), payload.text()));
		ClientPlayNetworking.registerGlobalReceiver(Net.Play.TYPE, (payload, context) -> {
			Minecraft client = context.client();
			if (client.level != null && client.level.getEntity(payload.entity()) instanceof AbstractClientPlayer player) {
				if (payload.move() == 0) {
					CombatAnimation animation = animation(player);
					if (animation != null) {
						animation.stop();
					}
				} else {
					play(client, player, Move.values()[payload.move() - 1]);
				}
			}
		});
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> LootFilter.send());
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ClientState.clear();
			CutscenePlayer.stop();
			Marks.clear();
			Props.clear();
			Chains.clear();
			Carried.clear();
			Swings.clear();
			Growths.clear();
			SpellView.clear();
			Ride.stop();
			Calm.stop();
			Gusts.clear();
			Force.clear();
			Energy.clear();
			Barriers.clear();
			Rites.clear();
			GuardView.stop();
			Sights.stop();
			Overlay.clear();
			lastPhase = 0;
		});
		// Q is the ultimate, so it can't also throw your weapon on the floor. This runs before the game reads it.
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			CutscenePlayer.tick(client);
			while (fighting() && client.options.keyDrop.consumeClick()) {
			}
			// And in the dungeon, middle click is a ping. In creative it still picks blocks everywhere else.
			while (inDungeon(client) && client.options.keyPickItem.consumeClick()) {
			}
		});
		ClientTickEvents.END_CLIENT_TICK.register(DungeonModClient::tick);
		ClientPlayNetworking.registerGlobalReceiver(Net.Chart.TYPE, (payload, context) -> ClientState.chart = payload.values());
		Hud.register();
		StatsPanel.register();
		Marks.register();
		Props.register();
		Chains.register();
		Swings.register();
		Gusts.register();
		Force.register();
		Energy.register();
		Barriers.register();
		Rites.register();
		Growths.register();
		SpellView.register();
		Sights.register();
		EquipmentPanel.register();
		LootFilter.register();
		ClientState.loadPins();
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			if (!Gear.isGear(stack) || lines.isEmpty()) {
				return;
			}
			LocalPlayer player = Minecraft.getInstance().player;
			lines.set(0, Gear.title(stack));
			lines.addAll(1, Gear.describe(stack, player == null ? net.minecraft.world.item.ItemStack.EMPTY : Equipment.wornInstead(player, stack)));
			lines.addAll(Gear.describeSet(stack, player));
			lines.add(Gear.bottom(stack));
		});
	}

	private static void hear(Minecraft client, String topic, String text) {
		switch (topic) {
			case "sheet" -> ClientState.readSheet(text);
			case "progress" -> ClientState.progress = net.sean.dungeonmod.Progress.load(text);
			case "offer" -> {
				ClientState.readOffer(text);
				if (!ClientState.offer.isEmpty() && client.gui.screen() == null) {
					client.gui.setScreen(new ChoiceScreen());
				}
			}
			case "cutscene" -> CutscenePlayer.start(text);
			case "votes" -> CutscenePlayer.votes(text);
			case "level" -> {
				HeroClass hero = ClientState.progress.heroClass();
				Popups.banner("Level " + text, "Press " + SKILLS.getTranslatedKeyMessage().getString() + " to spend your skill point", SkillScreen.mix(hero.color, 0xFFFFFF, 0.4F));
			}
			case "character" -> client.gui.setScreen(new CharacterScreen(text));
			case "shop" -> {
				if (client.gui.screen() instanceof ShopScreen shop) {
					shop.stock(text);
				} else {
					client.gui.setScreen(new ShopScreen(text));
				}
			}
			case "altar" -> {
				if (text.isEmpty()) {
					if (client.gui.screen() instanceof AltarScreen altar && !altar.isDecided()) {
						client.gui.setScreen(null);
					}
				} else {
					client.gui.setScreen(new AltarScreen(java.util.Arrays.stream(text.split(",")).map(net.sean.dungeonmod.Sacrifice::byId).filter(java.util.Objects::nonNull).toList()));
				}
			}
			case "sacrifice" -> {
				String[] parts = text.split("\\|");
				net.sean.dungeonmod.Sacrifice card = net.sean.dungeonmod.Sacrifice.byId(parts[0]);
				if (card != null && !(client.gui.screen() instanceof AltarScreen)) { // whoever picked it is watching it land already
					AltarScreen.reveal(card, parts[1]);
				}
			}
			case "results" -> {
				ClientState.results = new com.google.gson.Gson().fromJson(text, net.sean.dungeonmod.Run.Results.class);
				client.gui.setScreen(new ResultsScreen(ClientState.results));
			}
			case "page" -> client.gui.setScreen(new PageScreen(text));
			case "board" -> ClientState.board = List.of(new com.google.gson.Gson().fromJson(text, net.sean.dungeonmod.Tally[].class));
			case "room" -> ClientState.room = new com.google.gson.Gson().fromJson(text, net.sean.dungeonmod.Encounter.Shown.class);
			case "boss" -> ClientState.boss = text.isEmpty() ? new net.sean.dungeonmod.BossFight.Bar() : new com.google.gson.Gson().fromJson(text, net.sean.dungeonmod.BossFight.Bar.class);
			case "run" -> ClientState.readRun(text);
			case "buffs" -> ClientState.readBuffs(text);
			case "ping" -> Overlay.ping(text);
			case "loot" -> Overlay.loot(text);
			case "hit" -> Sights.hit(text);
			case "kick" -> Sights.kick(Float.parseFloat(text));
			case "dash" -> { // speed each tick, and for how many
				String[] parts = text.split(" ");
				push = new Vec3(Double.parseDouble(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
				pushTicks = Integer.parseInt(parts[3]);
				flat = true;
				if (client.player != null) {
					client.player.setDeltaMovement(push);
					stopping = pushTicks > 0;
					pushTicks = Math.max(0, pushTicks - 1);
				}
			}
			case "calm" -> Calm.set(client, text);
			case "ride" -> Ride.start(client.player, text);
			case "notice" -> { // words, smaller words, and maybe a color
				String[] parts = text.split("\\|");
				Popups.banner(parts[0], parts.length > 1 ? parts[1] : "", parts.length > 2 ? Integer.parseInt(parts[2]) : 0xFFFFFF);
			}
			case "class" -> client.gui.setScreen(new ClassScreen(null));
			case "smith" -> client.gui.setScreen(new SmithScreen(text));
			case "title" -> Popups.banner(text, "", 0xFFFFFF);
			case "blessed" -> Popups.banner("Heavenblessed", "Not today", 0xFFF1B8);
			default -> {
			}
		}
	}

	private static boolean inDungeon(Minecraft client) {
		return client.level != null && client.level.dimension() == Dungeon.LEVEL && client.player != null && !client.player.isCreative();
	}

	private static void key(Slot slot, String name, InputConstants.Type type, int code, KeyMapping.Category category, KeyMappingContext context) {
		KEYS.put(slot, KeyMappingHelper.registerKeyMapping(new KeyMapping("key.dungeon-mod." + name, type, code, category), context));
	}

	private static void tick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.level == null) {
			return;
		}
		for (AbstractClientPlayer other : client.level.players()) {
			CombatAnimation animation = animation(other);
			if (animation != null && animation.isActive()) {
				animation.tick();
				other.yBodyRot = other.getYRot(); // face where you're swinging
			}
			WeaponMotion motion = WeaponMotion.of(other);
			if (motion != null) {
				motion.tick(animation != null && animation.isActive());
				if (motion.playing() != null || motion.isActive()) { // and with one of these, always where you're looking
					other.yBodyRot = other.getYRot();
				}
			}
		}
		if (client.isPaused()) {
			return;
		}
		Props.tick();
		Chains.tick();
		Swings.tick();
		SpellView.tick(client);
		Ride.tick(client, player);
		lean(player);
		Carried.tick(client);
		GuardView.tick(client);
		Calm.tick(client);
		Gusts.tick(client);
		Force.tick(client);
		Energy.tick(client);
		Barriers.tick(client);
		Rites.tick(client);
		Sights.tick(client);
		if (pushTicks > 0) {
			pushTicks--;
			player.setDeltaMovement(push.x, flat ? push.y : player.getDeltaMovement().y, push.z);
		} else if (stopping) {
			stopping = flat = false;
			player.setDeltaMovement(push.scale(0.12));
		}

		for (Slot slot : Slot.values()) {
			while (KEYS.get(slot).consumeClick()) {
				if (slot == Slot.READY && !ClientState.offer.isEmpty()) {
					client.gui.setScreen(new ChoiceScreen());
					continue;
				}
				if (slot == Slot.READY && ClientState.get(Net.Field.PHASE) == 4 && ClientState.results != null) {
					client.gui.setScreen(new ResultsScreen(ClientState.results)); // another look before you go
					continue;
				}
				if (slot == Slot.READY && ClientState.get(Net.Field.PHASE) == 1 && ClientState.get(Net.Field.READY) == 0) {
					client.gui.setScreen(new GateScreen());
					continue;
				}
				if (slot == Slot.SECONDARY && ClientState.boss.grab) {
					continue; // they're holding on to something
				}
				if (slot == Slot.SECONDARY && canClick()) {
					continue; // that click was for the chest
				}
				if (slot == Slot.SECONDARY && Arms.isHeld(Gear.held(player).type())) {
					guarding = true;
					ClientPlayNetworking.send(new Net.Press(Slot.SECONDARY.ordinal())); // even if it's up again before the end of this tick
					continue;
				}
				wanted = slot;
				wantedFor = slot == Slot.READY ? 1 : BUFFER;
			}
		}
		while (CHARACTER.consumeClick()) {
			client.gui.setScreen(new CharacterScreen(ClientState.get(Net.Field.READY) == 2 ? "run" : ""));
		}
		while (PING.consumeClick()) {
			if (client.level.dimension() == Dungeon.LEVEL) {
				ClientPlayNetworking.send(new Net.Act("ping", ""));
			}
		}
		while (ABILITIES.consumeClick()) {
			client.gui.setScreen(new AbilityScreen());
		}
		while (SKILLS.consumeClick()) {
			client.gui.setScreen(new SkillScreen());
		}
		if (ClientState.boss.grab && (KEYS.get(Slot.SECONDARY).isDown() || !fighting() && client.options.keyUse.isDown()) && client.gui.screen() == null) { // with or without a weapon
			ClientPlayNetworking.send(new Net.Act("grab", ""));
		}
		if (guarding) { // every tick, for as long as it's down
			if (KEYS.get(Slot.SECONDARY).isDown() && fighting() && client.gui.screen() == null) {
				ClientPlayNetworking.send(new Net.Press(Slot.SECONDARY.ordinal()));
			} else {
				guarding = false;
				ClientPlayNetworking.send(new Net.Act("let_go", client.gui.screen() == null && fighting() ? "" : "menu"));
			}
		}
		if (wantedFor > 0) {
			wantedFor--;
			ClientPlayNetworking.send(new Net.Press(wanted.ordinal()));
		} else if (KEYS.get(Slot.PRIMARY).isDown()) {
			ClientPlayNetworking.send(new Net.Press(Slot.PRIMARY.ordinal())); // hold to keep swinging
		} else if (!fighting() && ClientState.get(Net.Field.PHASE) == 3 && client.gui.screen() == null && client.options.keyAttack.isDown()) {
			ClientPlayNetworking.send(new Net.Press(Slot.PRIMARY.ordinal())); // you can help someone up with empty hands too
		}
		boolean down = KEYS.get(Slot.PRIMARY).isDown();
		if (holding && !down) {
			ClientPlayNetworking.send(new Net.Act("release", ""));
		}
		holding = down;

		// The run is made to be seen from behind. F5 still changes it.
		int phase = ClientState.get(Net.Field.PHASE);
		if (phase == 3 && lastPhase != 3 && ClientState.get(Net.Field.READY) == 2 && client.options.getCameraType().isFirstPerson()) {
			client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		}
		lastPhase = phase;
	}

	/** A heavy swing takes them along with it a little, if they're walking. Less once the hammer carries itself. */
	private static void lean(LocalPlayer player) {
		WeaponMotion motion = WeaponMotion.of(player);
		if (heft == 0 || motion == null || motion.playing() == null) {
			return;
		}
		float k = (motion.part(0) - 0.32F) / 0.44F;
		Vec3 speed = player.getDeltaMovement();
		if (k > 0 && k < 1 && player.onGround() && speed.horizontalDistance() > 0.04) {
			double yaw = Math.toRadians(player.getYRot()), pull = 0.028 * Math.sin(k * Math.PI) * (ClientState.get(Net.Field.HAMMER) > 2 ? 0.4 : 1) * heft;
			player.setDeltaMovement(speed.add(-Math.cos(yaw) * pull, 0, -Math.sin(yaw) * pull));
		}
	}

	private static CombatAnimation animation(AbstractClientPlayer player) {
		return PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER) instanceof CombatAnimation animation ? animation : null;
	}

	private static void play(Minecraft client, AbstractClientPlayer player, Move move) {
		CombatAnimation animation = animation(player);
		if (animation != null) {
			animation.play(move);
		}
		if (player != client.player) {
			return;
		}
		if (move != Move.LAND) {
			wantedFor = 0; // that press was used
		}
		double yaw = Math.toRadians(player.getYRot());
		Vec3 ahead = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
		Vec3 speed = player.getDeltaMovement();
		switch (move) {
			case SLASH_RIGHT, SLASH_LEFT, BACKHAND, CLEAVE_RIGHT, CLEAVE_LEFT -> {
				if (player.onGround()) {
					player.setDeltaMovement(speed.add(ahead.scale(0.22)));
				}
			}
			case CUT_RIGHT, CUT_LEFT, LUNGE, CROSS -> { // a step, not a leap
				if (player.onGround()) {
					player.setDeltaMovement(speed.add(ahead.scale(move == Move.CROSS ? 0.16 : 0.08)));
				}
			}
			case SLAM -> player.setDeltaMovement(speed.x * 0.3 + ahead.x * 0.3, 0.36, speed.z * 0.3 + ahead.z * 0.3);
			case CHARGE -> {
				push = ahead.scale(1.05);
				pushTicks = 7;
				flat = false;
			}
			case LEAP -> {
				player.setDeltaMovement(ahead.x * 0.55, 0.95, ahead.z * 0.55);
				push = ahead.scale(0.42);
				pushTicks = 14;
				flat = false;
			}
			default -> {
			}
		}
		if (client.options.getCameraType().isFirstPerson() && move != Move.RAGE && move != Move.CAST_LONG && move != Move.DRAW && move != Move.READ && move != Move.RELOAD && move != Move.GUARD && move != Move.SPIN && move != Move.DASH && move != Move.BRACE && move != Move.BULLDOZE && move != Move.KNEEL) {
			InteractionHand hand = move == Move.SLASH_LEFT || move == Move.STAB_LEFT || move == Move.CUT_LEFT || move == Move.OFF_HAND_GUN ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
			player.swing(hand, SwingAnimation.DEFAULT, false);
		}
	}
}
