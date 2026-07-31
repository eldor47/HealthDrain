package com.healthdrain;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HealthDrainConfigScreen {
	private HealthDrainConfigScreen() {
	}

	public static Screen create(Screen parent) {
		HealthDrainConfig config = HealthDrainMod.getConfig();

		ConfigBuilder builder = ConfigBuilder.create()
				.setParentScreen(parent)
				.setTitle(Component.literal("Health Drain"))
				.setSavingRunnable(config::save);

		ConfigEntryBuilder entries = builder.entryBuilder();

		ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));
		ConfigCategory multiplayer = builder.getOrCreateCategory(Component.literal("Multiplayer"));
		ConfigCategory display = builder.getOrCreateCategory(Component.literal("Display"));
		ConfigCategory audio = builder.getOrCreateCategory(Component.literal("Audio"));

		general.addEntry(entries.startTextDescription(Component.literal(
				"Health Drain lowers your maximum hearts on a timer. " +
						"Progress is saved per player and kept on death. " +
						"The countdown only advances while the world is ticking (paused singleplayer does not drain)."
		)).build());

		general.addEntry(entries.startBooleanToggle(Component.literal("Enabled"), config.enabled)
				.setDefaultValue(true)
				.setTooltip(
						Component.literal("Master switch for the mod."),
						Component.literal("When off, max health returns to normal and the countdown hides.")
				)
				.setSaveConsumer(value -> config.enabled = value)
				.build());

		general.addEntry(entries.startIntField(Component.literal("Interval (seconds)"), config.intervalSeconds)
				.setDefaultValue(90)
				.setMin(1)
				.setTooltip(
						Component.literal("Seconds between each max-health drop."),
						Component.literal("Default is 90 (one and a half minutes).")
				)
				.setSaveConsumer(value -> config.intervalSeconds = value)
				.build());

		general.addEntry(entries.startDoubleField(Component.literal("Hearts lost each interval"), config.heartsLostPerInterval)
				.setDefaultValue(1.0)
				.setMin(0.5)
				.setTooltip(
						Component.literal("How many max hearts to remove each interval."),
						Component.literal("Supports half hearts: 0.5, 1.0, 1.5, …")
				)
				.setSaveConsumer(value -> config.heartsLostPerInterval = value)
				.build());

		general.addEntry(entries.startDoubleField(Component.literal("Starting hearts"), config.startingHearts)
				.setDefaultValue(10.0)
				.setMin(0.5)
				.setTooltip(
						Component.literal("Max hearts at the start of a run."),
						Component.literal("Vanilla default is 10 hearts.")
				)
				.setSaveConsumer(value -> config.startingHearts = value)
				.build());

		general.addEntry(entries.startDoubleField(Component.literal("Minimum hearts"), config.minimumHearts)
				.setDefaultValue(0.5)
				.setMin(0.5)
				.setTooltip(
						Component.literal("Lowest max hearts the drain will leave you with."),
						Component.literal("0.5 = half a heart. Drain stops once this floor is reached.")
				)
				.setSaveConsumer(value -> config.minimumHearts = value)
				.build());

		general.addEntry(entries.startBooleanToggle(Component.literal("Only Survival / Adventure"), config.onlySurvivalAdventure)
				.setDefaultValue(true)
				.setTooltip(
						Component.literal("Only count down and drain in Survival or Adventure."),
						Component.literal("Creative and Spectator pause the timer while this is on.")
				)
				.setSaveConsumer(value -> config.onlySurvivalAdventure = value)
				.build());

		multiplayer.addEntry(entries.startTextDescription(Component.literal(
				"Manhunt-style targeting: only one player is drained. " +
						"On a LAN world, set this on the host. " +
						"On a dedicated server, edit the server's config/healthdrain.json (client Mod Menu won't affect the server)."
		)).build());

		multiplayer.addEntry(entries.startBooleanToggle(Component.literal("Target mode"), config.targetMode)
				.setDefaultValue(false)
				.setTooltip(
						Component.literal("When on, only the target player loses max hearts."),
						Component.literal("Everyone else is completely unaffected (no drain, no timer).")
				)
				.setSaveConsumer(value -> config.targetMode = value)
				.build());

		multiplayer.addEntry(entries.startTextField(Component.literal("Target player name"), config.targetPlayerName)
				.setDefaultValue("")
				.setTooltip(
						Component.literal("Minecraft username of the runner / target."),
						Component.literal("Case-insensitive. Leave empty to drain nobody while target mode is on.")
				)
				.setSaveConsumer(value -> config.targetPlayerName = value == null ? "" : value.trim())
				.build());

		display.addEntry(entries.startTextDescription(Component.literal(
				"HUD and chat feedback when hearts are lost."
		)).build());

		display.addEntry(entries.startBooleanToggle(Component.literal("Show countdown timer"), config.showCountdownTimer)
				.setDefaultValue(true)
				.setTooltip(
						Component.literal("Show time remaining until the next max-heart loss."),
						Component.literal("Displayed above the hotbar / heart row.")
				)
				.setSaveConsumer(value -> config.showCountdownTimer = value)
				.build());

		display.addEntry(entries.startBooleanToggle(Component.literal("Notify on loss"), config.notifyOnLoss)
				.setDefaultValue(true)
				.setTooltip(Component.literal("Send a chat message whenever max hearts decrease."))
				.setSaveConsumer(value -> config.notifyOnLoss = value)
				.build());

		audio.addEntry(entries.startTextDescription(Component.literal(
				"Sound played when your maximum hearts are reduced."
		)).build());

		audio.addEntry(entries.startEnumSelector(Component.literal("Loss sound"), LossSound.class, config.lossSound)
				.setDefaultValue(LossSound.HURT)
				.setEnumNameProvider(value -> Component.literal(((LossSound) value).label()))
				.setTooltip(
						Component.literal("Choose the sound effect for heart loss."),
						Component.literal("Options: Off, Player Hurt, Anvil, Totem.")
				)
				.setSaveConsumer(value -> config.lossSound = value)
				.build());

		return builder.build();
	}
}
