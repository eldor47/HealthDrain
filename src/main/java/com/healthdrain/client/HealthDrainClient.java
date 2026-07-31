package com.healthdrain.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;

import com.healthdrain.HealthDrainMod;
import com.healthdrain.network.DrainTimerPayload;

public class HealthDrainClient implements ClientModInitializer {
	private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(HealthDrainMod.MOD_ID, "drain_timer");

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(DrainTimerPayload.TYPE, (payload, context) ->
				context.client().execute(() -> DrainTimerClientState.update(payload.remainingTicks(), payload.active()))
		);

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> DrainTimerClientState.clear());

		// Draw with the status bars so we sit just above the heart row.
		HudElementRegistry.attachElementBefore(VanillaHudElements.HEALTH_BAR, HUD_ID, HealthDrainClient::renderTimer);
	}

	private static void renderTimer(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		if (!HealthDrainMod.getConfig().showCountdownTimer) {
			return;
		}
		if (!DrainTimerClientState.isActive()) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		Player player = client.player;
		if (player == null) {
			return;
		}

		String label = "Next heart: " + DrainTimerClientState.formatCountdown();
		Component text = Component.literal(label);
		Font font = client.font;
		int textWidth = font.width(text);

		// Centered above the hotbar / heart row (hearts are ~39px from the bottom).
		int x = (graphics.guiWidth() - textWidth) / 2;
		int y = graphics.guiHeight() - 55;

		// Colors must include alpha — 0xFFFFFF is fully transparent and draws nothing.
		int color = ARGB.opaque(0xFFFFFF);
		graphics.textWithBackdrop(font, text, x, y, textWidth, color);
	}
}
