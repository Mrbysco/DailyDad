package com.mrbysco.dailydad;

import com.mrbysco.dailydad.callback.ClientEventsCallback;
import com.mrbysco.dailydad.commands.DadCommands;
import com.mrbysco.dailydad.commands.FabricDadCommands;
import com.mrbysco.dailydad.config.JokeConfig;
import com.mrbysco.dailydad.handler.JokeHandler;
import fuzs.forgeconfigapiport.fabric.api.v6.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.v6.client.ConfigScreenFactoryRegistry;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.commands.Commands.CommandSelection;
import net.minecraft.world.InteractionResult;

public class DailyDadFabric implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ConfigRegistry.INSTANCE.register(Constants.MOD_ID, ModConfig.Type.CLIENT, JokeConfig.clientSpec);
		ConfigScreenFactoryRegistry.INSTANCE.register(Constants.MOD_ID);

		ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof ConnectScreen || screen instanceof LevelLoadingScreen) {
				JokeHandler.onScreenOpen(screen);
				ScreenEvents.beforeExtract(screen).register(JokeHandler::onDrawScreen);
				ScreenEvents.afterExtract(screen).register(JokeHandler::onDrawScreen);
			}
		});

		ClientEventsCallback.LOGIN_EVENT.register((player) -> {
			JokeHandler.onLoggedIn(player);
			return InteractionResult.PASS;
		});

		ClientEventsCallback.RESPAWN_EVENT.register((oldPlayer, newPlayer) -> {
			JokeHandler.onPlayerRespawn(oldPlayer, newPlayer);
			return InteractionResult.PASS;
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			if (environment == CommandSelection.DEDICATED) {
				FabricDadCommands.initializeCommands();
			} else {
				//Only registers in singleplayer
				DadCommands.initializeCommands(dispatcher);
			}
		});
	}
}
