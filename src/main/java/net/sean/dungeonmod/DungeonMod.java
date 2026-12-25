package net.sean.dungeonmod;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.Commands;
import net.minecraft.resources.Identifier;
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
		Gear.register();
		ModItems.register();
		Net.register();
		Hero.register();

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			Cutscenes.tick(server.getPlayerList().getPlayers());
			Dungeon.tick(server);
			Brain.tickAll();
			Bolt.tickAll();
			Status.tickAll();
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				Hero.of(player).tick();
			}
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> Hero.of(handler.player));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> Hero.forget(handler.player));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			Dungeon.reset();
			Hero.forgetAll();
			Brain.clearAll();
			Bolt.clearAll();
			Status.clearAll();
			Cutscenes.stop();
		});
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
				!(entity instanceof ServerPlayer player) || Hero.of(player).allowDamage(source));
		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) ->
				!(entity instanceof ServerPlayer player) || !Hero.of(player).refuseDeath() && !Dungeon.knockedOut(player));
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> Dungeon.mobDied(entity));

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
				.then(Commands.literal("unlock").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)).executes(context -> {
					Hero.unlock(context.getSource().getPlayerOrException(), Layout.FLOORS);
					return 1;
				}))
				.then(Commands.literal("reward").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)).executes(context -> {
					Hero hero = Hero.of(context.getSource().getPlayerOrException());
					hero.offer(Boon.offer(hero.heroClass(), Formulas.luck(hero.stats()), false, hero.player.getRandom()));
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
}
