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

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
