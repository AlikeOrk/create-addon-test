package com.alikeork.odm.movement.network;

import com.alikeork.odm.OdmMod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server hook action. The client only sends the intent; the server validates set, gas and raycast.
 */
public record HookActionPayload(byte action) implements CustomPacketPayload {
	public static final byte TOGGLE_LEFT = 0;
	public static final byte TOGGLE_RIGHT = 1;
	public static final byte RELEASE_ALL = 2;

	public static final Type<HookActionPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "hook_action"));

	public static final StreamCodec<RegistryFriendlyByteBuf, HookActionPayload> STREAM_CODEC =
		StreamCodec.composite(ByteBufCodecs.BYTE, HookActionPayload::action, HookActionPayload::new);

	@Override
	public Type<HookActionPayload> type() {
		return TYPE;
	}
}
