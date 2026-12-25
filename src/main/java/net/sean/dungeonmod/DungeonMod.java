package net.sean.dungeonmod;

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
		ModItems.register();
		Net.register();
		Hero.register();

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			Dungeon.tick(server);
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				Hero.of(player).tick(player);
			}
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> Hero.of(handler.player).joined = server.getTickCount());
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> Hero.forget(handler.player));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			Dungeon.reset();
			Hero.forgetAll();
		});
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
				!(entity instanceof ServerPlayer player) || Hero.of(player).allowDamage(player, source));
		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) ->
				!(entity instanceof ServerPlayer player) || !Dungeon.knockedOut(player));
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
					Hero.giveKit(context.getSource().getPlayerOrException());
					return 1;
				}))
				.then(Commands.literal("leave").executes(context -> {
					Dungeon.toOverworld(context.getSource().getPlayerOrException());
					return 1;
				}))));
	}
}
