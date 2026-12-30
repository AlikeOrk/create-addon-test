package com.alikeork.odm.infrastructure.network;

import com.alikeork.odm.OdmMod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server request for the current config snapshot, sent when the debug menu opens.
 */
public record OdmConfigRequestPayload() implements CustomPacketPayload {
	public static final OdmConfigRequestPayload INSTANCE = new OdmConfigRequestPayload();

	public static final Type<OdmConfigRequestPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "config_request"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OdmConfigRequestPayload> STREAM_CODEC =
		StreamCodec.unit(INSTANCE);

	@Override
	public Type<OdmConfigRequestPayload> type() {
		return TYPE;
	}
}
