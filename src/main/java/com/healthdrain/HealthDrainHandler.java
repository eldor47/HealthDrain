package com.healthdrain;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;

import com.healthdrain.network.DrainTimerPayload;

public final class HealthDrainHandler {
	private static final Identifier MAX_HEALTH_MODIFIER_ID =
			Identifier.fromNamespaceAndPath(HealthDrainMod.MOD_ID, "max_health_drain");

	private HealthDrainHandler() {
	}

	public static void tickPlayer(ServerPlayer player, HealthDrainConfig config) {
		if (!config.enabled || !config.isTargeted(player.getGameProfile().name())) {
			clearModifier(player);
			syncTimer(player, 0, false);
			return;
		}

		int ticks = player.getAttachedOrCreate(HealthDrainAttachments.DRAIN_TICKS);
		int healthLost = player.getAttachedOrCreate(HealthDrainAttachments.HEALTH_LOST);
		int maxLoss = Math.max(0, config.startingHealth() - config.minimumHealth());
		int interval = config.intervalTicks();

		if (healthLost >= maxLoss) {
			applyMaxHealth(player, config, healthLost);
			syncTimer(player, 0, false);
			return;
		}

		boolean advancing = !config.onlySurvivalAdventure || isSurvivalOrAdventure(player);
		if (advancing) {
			ticks++;

			if (ticks >= interval) {
				int intervals = ticks / interval;
				ticks = ticks % interval;
				int nextLost = Math.min(maxLoss, healthLost + intervals * config.healthLostPerInterval());
				if (nextLost > healthLost) {
					healthLost = nextLost;
					playLossSound(player, config);
					if (config.notifyOnLoss) {
						double remaining = HealthDrainConfig.toHearts(
								Math.max(config.minimumHealth(), config.startingHealth() - healthLost)
						);
						player.sendSystemMessage(
								Component.literal("Max health reduced to " + formatHearts(remaining) + ".")
						);
					}
				}
			}

			player.setAttached(HealthDrainAttachments.DRAIN_TICKS, ticks);
			player.setAttached(HealthDrainAttachments.HEALTH_LOST, healthLost);
		}

		applyMaxHealth(player, config, healthLost);

		boolean stillDraining = healthLost < maxLoss;
		int remainingTicks = stillDraining ? Math.max(0, interval - ticks) : 0;
		syncTimer(player, remainingTicks, stillDraining);
	}

	public static void applyMaxHealth(ServerPlayer player, HealthDrainConfig config, int healthLost) {
		AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth == null) {
			return;
		}

		int healthPoints = Math.max(config.minimumHealth(), config.startingHealth() - healthLost);
		double target = healthPoints;
		double base = maxHealth.getBaseValue();
		double amount = target - base;

		if (amount == 0.0) {
			maxHealth.removeModifier(MAX_HEALTH_MODIFIER_ID);
		} else {
			// Every new modifier is sent to all nearby players, so only replace it when it changes.
			AttributeModifier current = maxHealth.getModifier(MAX_HEALTH_MODIFIER_ID);
			if (current == null || current.amount() != amount) {
				maxHealth.addOrUpdateTransientModifier(new AttributeModifier(
						MAX_HEALTH_MODIFIER_ID,
						amount,
						AttributeModifier.Operation.ADD_VALUE
				));
			}
		}

		if (player.getHealth() > player.getMaxHealth()) {
			player.setHealth(player.getMaxHealth());
		}
	}

	public static void onJoin(ServerPlayer player, HealthDrainConfig config) {
		resendTimer(player);

		if (!config.enabled || !config.isTargeted(player.getGameProfile().name())) {
			clearModifier(player);
			syncTimer(player, 0, false);
			return;
		}

		int healthLost = player.getAttachedOrCreate(HealthDrainAttachments.HEALTH_LOST);
		applyMaxHealth(player, config, healthLost);
		int ticks = player.getAttachedOrCreate(HealthDrainAttachments.DRAIN_TICKS);
		int maxLoss = Math.max(0, config.startingHealth() - config.minimumHealth());
		boolean stillDraining = healthLost < maxLoss;
		int remainingTicks = stillDraining ? Math.max(0, config.intervalTicks() - ticks) : 0;
		syncTimer(player, remainingTicks, stillDraining);
	}

	/** Makes the next sync send the timer even if it looks the same, e.g. after a respawn. */
	public static void resendTimer(ServerPlayer player) {
		player.removeAttached(HealthDrainAttachments.LAST_SENT_TIMER);
	}

	/** Sends the timer when the client would show something else, so about once a second. */
	private static void syncTimer(ServerPlayer player, int remainingTicks, boolean active) {
		DrainTimerPayload timer = new DrainTimerPayload(remainingTicks, active);
		DrainTimerPayload lastSent = player.getAttached(HealthDrainAttachments.LAST_SENT_TIMER);
		if (lastSent != null && lastSent.looksLike(timer)) {
			return;
		}

		if (ServerPlayNetworking.canSend(player, DrainTimerPayload.TYPE)) {
			ServerPlayNetworking.send(player, timer);
			player.setAttached(HealthDrainAttachments.LAST_SENT_TIMER, timer);
		}
	}

	private static void playLossSound(ServerPlayer player, HealthDrainConfig config) {
		LossSound choice = config.lossSound;
		if (choice == null || choice.sound() == null) {
			return;
		}
		// null except-entity so the player themself hears it (player.playSound excludes self).
		player.level().playSound(
				null,
				player.getX(),
				player.getY(),
				player.getZ(),
				choice.sound(),
				SoundSource.PLAYERS,
				1.0F,
				1.0F
		);
	}

	private static void clearModifier(ServerPlayer player) {
		AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth != null) {
			maxHealth.removeModifier(MAX_HEALTH_MODIFIER_ID);
		}
	}

	private static boolean isSurvivalOrAdventure(ServerPlayer player) {
		GameType type = player.gameMode();
		return type == GameType.SURVIVAL || type == GameType.ADVENTURE;
	}

	private static String formatHearts(double hearts) {
		if (Math.abs(hearts - 0.5) < 0.001) {
			return "half a heart";
		}
		if (hearts == Math.rint(hearts)) {
			int whole = (int) Math.rint(hearts);
			return whole + " heart" + (whole == 1 ? "" : "s");
		}
		return hearts + " hearts";
	}
}
