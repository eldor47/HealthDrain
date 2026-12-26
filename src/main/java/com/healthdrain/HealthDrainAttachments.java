package com.healthdrain;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;

import com.healthdrain.network.DrainTimerPayload;

/**
 * Per-player data for the drain timer.
 * Progress is persistent: it survives death and world reloads.
 */
public final class HealthDrainAttachments {
	public static final AttachmentType<Integer> DRAIN_TICKS = AttachmentRegistry.create(
			Identifier.fromNamespaceAndPath(HealthDrainMod.MOD_ID, "drain_ticks"),
			builder -> builder
					.initializer(() -> 0)
					.persistent(Codec.INT)
					.copyOnDeath()
	);

	/** Half-hearts (HP) removed from starting max health so far. */
	public static final AttachmentType<Integer> HEALTH_LOST = AttachmentRegistry.create(
			Identifier.fromNamespaceAndPath(HealthDrainMod.MOD_ID, "health_lost"),
			builder -> builder
					.initializer(() -> 0)
					.persistent(Codec.INT)
					.copyOnDeath()
	);

	/** The timer state this player's client was last sent. Not saved. */
	public static final AttachmentType<DrainTimerPayload> LAST_SENT_TIMER = AttachmentRegistry.create(
			Identifier.fromNamespaceAndPath(HealthDrainMod.MOD_ID, "last_sent_timer")
	);

	private HealthDrainAttachments() {
	}

	/** Ensures static attachment fields are initialized. */
	public static void bootstrap() {
		// no-op: class loading registers the attachment types
	}
}
