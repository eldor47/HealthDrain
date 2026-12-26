package com.healthdrain.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import com.healthdrain.HealthDrainMod;

public record DrainTimerPayload(int remainingTicks, boolean active) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<DrainTimerPayload> TYPE =
			new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(HealthDrainMod.MOD_ID, "drain_timer"));

	public static final StreamCodec<RegistryFriendlyByteBuf, DrainTimerPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, DrainTimerPayload::remainingTicks,
			ByteBufCodecs.BOOL, DrainTimerPayload::active,
			DrainTimerPayload::new
	);

	/** Seconds shown for a number of ticks. */
	public static int toSeconds(int ticks) {
		return (ticks + 19) / 20; // round up so 1 tick still shows 1s
	}

	/** Whether the client shows the same for both. It only shows full seconds. */
	public boolean looksLike(DrainTimerPayload other) {
		return active == other.active && toSeconds(remainingTicks) == toSeconds(other.remainingTicks);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
