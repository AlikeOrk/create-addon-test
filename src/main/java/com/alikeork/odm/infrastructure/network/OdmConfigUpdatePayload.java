package com.alikeork.odm.infrastructure.network;

import com.alikeork.odm.OdmMod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server request to change one config option (index into
 * {@link com.alikeork.odm.infrastructure.OdmConfig#OPTIONS}) to a new numeric value. The server
 * clamps it to the option range before saving.
 */
public record OdmConfigUpdatePayload(int index, double value) implements CustomPacketPayload {
	public static final Type<OdmConfigUpdatePayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "config_update"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OdmConfigUpdatePayload> STREAM_CODEC =
		StreamCodec.composite(ByteBufCodecs.VAR_INT, OdmConfigUpdatePayload::index,
			ByteBufCodecs.DOUBLE, OdmConfigUpdatePayload::value,
			OdmConfigUpdatePayload::new);

	@Override
	public Type<OdmConfigUpdatePayload> type() {
		return TYPE;
	}
}
