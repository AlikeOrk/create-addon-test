package com.alikeork.odm.movement.network;

import com.alikeork.odm.OdmMod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server held input mask (boost/reel/blades bits, see {@link com.alikeork.odm.movement.MovementRules}).
 */
public record InputStatePayload(int mask) implements CustomPacketPayload {
	public static final Type<InputStatePayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "input_state"));

	public static final StreamCodec<RegistryFriendlyByteBuf, InputStatePayload> STREAM_CODEC =
		StreamCodec.composite(ByteBufCodecs.VAR_INT, InputStatePayload::mask, InputStatePayload::new);

	@Override
	public Type<InputStatePayload> type() {
		return TYPE;
	}
}
