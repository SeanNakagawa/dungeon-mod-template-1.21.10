package net.sean.dungeonmod;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.Commands;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DungeonMod implements ModInitializer {
	public static final String MOD_ID = "dungeon-mod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		Config.load();
		Gear.register();
		ModItems.register();
		HallBlocks.register();
		Actor.register();
		Dummy.register();
		Beast.register();
		Net.register();
		Hero.register();
		Equipment.register();
		Downed.register();
		Arms.register();
		Assassin.register();
		Vanguard.register();
		Sounds.register();
		Shots.register();
		// Bosses on deep floors have more health than the game normally allows.
		((net.sean.dungeonmod.mixin.RangedAttributeAccessor) net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH.value()).dungeon$setMax(1_000_000);

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			Cutscenes.tick(server.getPlayerList().getPlayers());
			Dungeon.tick(server);
			Foe.tickAll();
			Brain.tickAll();
			Bolt.tickAll();
			Walls.tickAll();
			Thrown.tickAll();
			Disc.tickAll();
		Harpoon.tickAll();
			Magic.tickAll();
			Status.tickAll();
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				Hero.of(player).tick();
			}
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> Hero.of(handler.player));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> Hero.forget(handler.player));
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> Walls.clearAll()); // before it's saved, since one of them is made of blocks
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			Dungeon.reset();
			Dungeon.firstFloor();
			Hero.forgetAll();
			Foe.clearAll();
			Brain.clearAll();
			Bolt.clearAll();
			Thrown.clearAll();
			Disc.clearAll();
		Harpoon.clearAll();
			Magic.clearAll();
			Status.clearAll();
			Grip.clearAll();
			Pings.clearAll();
			Cutscenes.stop();
		});
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
				!(entity instanceof ServerPlayer player) || Hero.of(player).allowDamage(source));
		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> !Dungeon.refusesDeath(entity) && (
				!(entity instanceof ServerPlayer player) || !Hero.of(player).refuseDeath() && !Dungeon.knockedOut(player)));
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			Dungeon.mobDied(entity);
			if (entity instanceof net.minecraft.world.entity.Mob mob) {
				Foe.died(mob);
			}
		});

		// Right click: everyone in town, the blacksmith's table, and everything in a dungeon that does something.
		UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (Npc.of(entity) == null && !(level.isClientSide() && level.dimension() == Dungeon.LEVEL && entity instanceof net.minecraft.world.entity.npc.villager.Villager)) {
				return InteractionResult.PASS;
			}
			if (player instanceof ServerPlayer clicked) {
				Npc.talk(Hero.of(clicked), entity);
			}
			return InteractionResult.SUCCESS;
		});
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (level.dimension() != Dungeon.LEVEL || !Crates.isClickable(level.getBlockState(hit.getBlockPos()).getBlock())) {
				return InteractionResult.PASS;
			}
			if (player instanceof ServerPlayer clicked) {
				if (level.getBlockState(hit.getBlockPos()).is(net.minecraft.world.level.block.Blocks.SMITHING_TABLE)) {
					Net.tell(clicked, "smith", "reforge");
				} else {
					Dungeon.clicked(clicked, hit.getBlockPos());
				}
			}
			return InteractionResult.SUCCESS;
		});

		LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
			if (Dungeon.isOurs(context.getOptional(LootContextParams.THIS_ENTITY))) {
				drops.clear();
			}
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(Commands.literal("dungeon")
				.then(Commands.literal("town").executes(context -> {
					Dungeon.toTown(context.getSource().getPlayerOrException());
					return 1;
				}))
				.then(Commands.literal("ready").executes(context -> {
					Dungeon.toggleReady(context.getSource().getPlayerOrException());
					return 1;
				}))
				.then(Commands.literal("kit").executes(context -> {
					Hero.of(context.getSource().getPlayerOrException()).giveKit();
					return 1;
				}))
				.then(Commands.literal("leave").executes(context -> {
					Dungeon.toOverworld(context.getSource().getPlayerOrException());
					return 1;
				}))
				// For testing. These need cheats.
				.then(Commands.literal("xp").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
						.then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000000)).executes(context -> {
							Hero.of(context.getSource().getPlayerOrException()).gainXp(IntegerArgumentType.getInteger(context, "amount"));
							return 1;
						})))
				.then(Commands.literal("coins").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
						.then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000000)).executes(context -> {
							Hero.addCoins(context.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(context, "amount"));
							return 1;
						})))
				.then(Commands.literal("essence").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
						.then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000000)).executes(context -> {
							Hero hero = Hero.of(context.getSource().getPlayerOrException());
							hero.progress.essence += IntegerArgumentType.getInteger(context, "amount");
							hero.progress.aether += IntegerArgumentType.getInteger(context, "amount");
							hero.save();
							return 1;
						})))
				.then(Commands.literal("reload").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)).executes(context -> {
					boolean good = Config.load();
					context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(good ? "Read config/dungeon-mod-balance.json" : "Couldn't read it. Check the log"), false);
					return good ? 1 : 0;
				}))
				.then(Commands.literal("upgrades").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)).executes(context -> {
					Hero hero = Hero.of(context.getSource().getPlayerOrException());
					Upgrade.ALL.forEach(upgrade -> hero.progress.own(upgrade.id()));
					hero.save();
					return 1;
				}))
				.then(Commands.literal("ultimate").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)).executes(context -> {
					Hero.of(context.getSource().getPlayerOrException()).recharge();
					return 1;
				}))
				// Something particular in the room you're in: an event, a modifier, altar, peddler, trap or secret.
				.then(Commands.literal("try").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
						.then(Commands.argument("what", StringArgumentType.word()).suggests((context, builder) -> {
							RoomEvent.KINDS.forEach(kind -> builder.suggest(kind.id()));
							for (RoomModifier modifier : RoomModifier.values()) {
								builder.suggest(modifier.name().toLowerCase(java.util.Locale.ROOT));
							}
							java.util.List.of("altar", "peddler", "trap", "secret").forEach(builder::suggest);
							return builder.buildFuture();
						}).executes(context -> Dungeon.force(context.getSource().getPlayerOrException(), StringArgumentType.getString(context, "what")) ? 1 : 0)))
				// Skips to the boss of the floor you're on.
				.then(Commands.literal("boss").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)).executes(context ->
						Dungeon.skipToBoss(context.getSource().getServer()) ? 1 : 0))
				.then(Commands.literal("loot").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)).executes(context -> {
					Hero hero = Hero.of(context.getSource().getPlayerOrException());
					hero.take(Loot.roll(hero.player.getRandom(), Hero.unlocked(hero.player), 3, hero.heroClass(), Rarity.UNCOMMON));
					return 1;
				}))
				.then(Commands.literal("foe").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
						.then(Commands.argument("type", StringArgumentType.word()).suggests((context, builder) -> {
							Archetype.all().forEach(type -> builder.suggest(type.id));
							Beasts.all().forEach(kind -> builder.suggest(kind.id));
							return builder.buildFuture();
						}).executes(context -> foe(context, "")).then(Commands.argument("modifier", StringArgumentType.word()).suggests((context, builder) -> {
							for (Modifier modifier : Modifier.values()) {
								builder.suggest(modifier.name().toLowerCase(java.util.Locale.ROOT));
							}
							return builder.buildFuture();
						}).executes(context -> foe(context, StringArgumentType.getString(context, "modifier"))))))
				.then(Commands.literal("unlock").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)).executes(context -> {
					Hero.unlock(context.getSource().getPlayerOrException(), Layout.FLOORS);
					return 1;
				}))
				.then(Commands.literal("reward").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)).executes(context -> {
					Hero hero = Hero.of(context.getSource().getPlayerOrException());
					hero.offer(Boon.offer(hero, false, hero.player.getRandom()));
					return 1;
				}))
				.then(Commands.literal("cutscene").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
						.then(Commands.argument("id", StringArgumentType.word()).suggests((context, builder) -> {
							Cutscene.ids().forEach(builder::suggest);
							return builder.buildFuture();
						}).executes(context -> {
							ServerPlayer player = context.getSource().getPlayerOrException();
							Cutscenes.play(StringArgumentType.getString(context, "id"), java.util.List.of(player), player.position(), player.getYRot(), () -> {
							});
							return 1;
						})))));
	}

	/** An enemy to try things on, a few blocks ahead. */
	private static int foe(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> context, String modifier) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = context.getSource().getPlayerOrException();
		Archetype type = Archetype.byId(StringArgumentType.getString(context, "type"));
		Beasts.Kind kind = Beasts.byId(StringArgumentType.getString(context, "type"));
		if (type == null && kind == null) {
			return 0;
		}
		java.util.List<Modifier> modifiers = java.util.Arrays.stream(Modifier.values()).filter(one -> one.name().equalsIgnoreCase(modifier)).toList();
		if (kind != null) {
			Dungeon.spawnBeast(player.level(), kind, null, player.position().add(Hero.of(player).ahead().scale(6)), Formulas.mobLevel(Dungeon.floor(), 0), -1, modifiers).wake();
			return 1;
		}
		Dungeon.spawnFoe(player.level(), type, player.position().add(Hero.of(player).ahead().scale(6)), Formulas.mobLevel(Dungeon.floor(), 0), -1, modifiers).wake();
		return 1;
	}
}
