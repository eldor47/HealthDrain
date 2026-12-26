package com.healthdrain;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.healthdrain.network.DrainTimerPayload;

public class HealthDrainMod implements ModInitializer {
	public static final String MOD_ID = "healthdrain";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static HealthDrainConfig config;

	@Override
	public void onInitialize() {
		config = HealthDrainConfig.load();
		HealthDrainAttachments.bootstrap();

		PayloadTypeRegistry.clientboundPlay().register(DrainTimerPayload.TYPE, DrainTimerPayload.CODEC);

		ServerPlayerEvents.JOIN.register(player -> HealthDrainHandler.onJoin(player, getConfig()));
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> HealthDrainHandler.resendTimer(newPlayer));
		ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> HealthDrainHandler.resendTimer(player));

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			HealthDrainConfig current = getConfig();
			for (var player : server.getPlayerList().getPlayers()) {
				HealthDrainHandler.tickPlayer(player, current);
			}
		});

		LOGGER.info(
				"Health Drain ready — lose {} heart(s) every {}s (min {}). Config: Mods menu or config/healthdrain.json",
				config.heartsLostPerInterval,
				config.intervalSeconds,
				config.minimumHearts
		);
	}

	public static HealthDrainConfig getConfig() {
		return config;
	}

	public static void reloadConfig() {
		config = HealthDrainConfig.load();
	}
}
