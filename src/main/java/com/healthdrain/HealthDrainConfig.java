package com.healthdrain;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class HealthDrainConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("healthdrain.json");

	/** Whether the drain effect is active. */
	public boolean enabled = true;

	/** Seconds between each max-health reduction. Default: 90. */
	public int intervalSeconds = 90;

	/** Hearts removed from max health each interval. Supports halves (e.g. 0.5). */
	public double heartsLostPerInterval = 1.0;

	/** Starting max hearts before any drain. Default: 10. */
	public double startingHearts = 10.0;

	/** Lowest max hearts the drain will leave you with. Default: 0.5 (half a heart). */
	public double minimumHearts = 0.5;

	/** Skip drain while in Creative or Spectator. */
	public boolean onlySurvivalAdventure = true;

	/** Send a chat message when max hearts decrease. */
	public boolean notifyOnLoss = true;

	/** Show an on-screen countdown until the next heart loss. */
	public boolean showCountdownTimer = true;

	/** Sound played when max hearts decrease. */
	public LossSound lossSound = LossSound.HURT;

	/**
	 * Manhunt / multiplayer mode: when true, only {@link #targetPlayerName} is drained.
	 * Everyone else is unaffected.
	 */
	public boolean targetMode = false;

	/**
	 * Exact Minecraft username of the player who should be drained when target mode is on.
	 * Matching is case-insensitive. Leave empty to drain nobody while target mode is enabled.
	 */
	public String targetPlayerName = "";

	public static HealthDrainConfig load() {
		HealthDrainConfig config = new HealthDrainConfig();
		if (Files.exists(PATH)) {
			try (Reader reader = Files.newBufferedReader(PATH)) {
				HealthDrainConfig loaded = GSON.fromJson(reader, HealthDrainConfig.class);
				if (loaded != null) {
					config = loaded;
				}
			} catch (IOException e) {
				HealthDrainMod.LOGGER.error("Failed to read config, using defaults", e);
			}
		}
		config.sanitize();
		config.save();
		return config;
	}

	public void save() {
		sanitize();
		try {
			Files.createDirectories(PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(PATH)) {
				GSON.toJson(this, writer);
			}
		} catch (IOException e) {
			HealthDrainMod.LOGGER.error("Failed to write config", e);
		}
	}

	public void sanitize() {
		intervalSeconds = Math.max(1, intervalSeconds);
		heartsLostPerInterval = snapToHalfHearts(Math.max(0.5, heartsLostPerInterval));
		startingHearts = snapToHalfHearts(Math.max(0.5, startingHearts));
		minimumHearts = snapToHalfHearts(Math.max(0.5, Math.min(minimumHearts, startingHearts)));
		if (lossSound == null) {
			lossSound = LossSound.HURT;
		}
		if (targetPlayerName == null) {
			targetPlayerName = "";
		} else {
			targetPlayerName = targetPlayerName.trim();
		}
	}

	/** True if this player should currently receive the drain effect. */
	public boolean isTargeted(String playerName) {
		if (!enabled) {
			return false;
		}
		if (!targetMode) {
			return true;
		}
		if (targetPlayerName == null || targetPlayerName.isEmpty() || playerName == null) {
			return false;
		}
		return targetPlayerName.equalsIgnoreCase(playerName);
	}

	public int intervalTicks() {
		return intervalSeconds * 20;
	}

	/** Max health in half-hearts (HP points). */
	public int startingHealth() {
		return toHealthPoints(startingHearts);
	}

	public int minimumHealth() {
		return toHealthPoints(minimumHearts);
	}

	public int healthLostPerInterval() {
		return toHealthPoints(heartsLostPerInterval);
	}

	public static int toHealthPoints(double hearts) {
		return (int) Math.round(hearts * 2.0);
	}

	public static double toHearts(int healthPoints) {
		return healthPoints / 2.0;
	}

	private static double snapToHalfHearts(double hearts) {
		return Math.round(hearts * 2.0) / 2.0;
	}
}
