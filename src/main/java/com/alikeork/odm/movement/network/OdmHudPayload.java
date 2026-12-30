package com.alikeork.odm.movement.network;

import com.alikeork.odm.OdmMod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client HUD snapshot: hook flags, set state, gas, blade count and config display values.
 * Contains no client-only classes so the server can build it safely.
 */
public record OdmHudPayload(int flags, int gas, int blades, int capacity, int pumpPerUse)
	implements CustomPacketPayload {
	public static final int FLAG_LEFT_HOOKED = 1;
	public static final int FLAG_RIGHT_HOOKED = 2;
	public static final int FLAG_FULL_SET = 4;
	public static final int FLAG_HOLDING_BLADES = 8;
	public static final int FLAG_ANY_EQUIPMENT = 16;
	public static final int FLAG_LEFT_CONTROL = 32;
	public static final int FLAG_RIGHT_CONTROL = 64;

	public static final Type<OdmHudPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "hud_state"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OdmHudPayload> STREAM_CODEC =
		StreamCodec.composite(ByteBufCodecs.VAR_INT, OdmHudPayload::flags,
			ByteBufCodecs.VAR_INT, OdmHudPayload::gas,
			ByteBufCodecs.VAR_INT, OdmHudPayload::blades,
			ByteBufCodecs.VAR_INT, OdmHudPayload::capacity,
			ByteBufCodecs.VAR_INT, OdmHudPayload::pumpPerUse,
			OdmHudPayload::new);

	@Override
	public Type<OdmHudPayload> type() {
		return TYPE;
	}

	public boolean leftHooked() {
		return (flags & FLAG_LEFT_HOOKED) != 0;
	}

	public boolean rightHooked() {
		return (flags & FLAG_RIGHT_HOOKED) != 0;
	}

	public boolean fullSet() {
		return (flags & FLAG_FULL_SET) != 0;
	}

	public boolean holdingBlades() {
		return (flags & FLAG_HOLDING_BLADES) != 0;
	}

	public boolean anyEquipment() {
		return (flags & FLAG_ANY_EQUIPMENT) != 0;
	}

	public boolean leftControl() {
		return (flags & FLAG_LEFT_CONTROL) != 0;
	}

	public boolean rightControl() {
		return (flags & FLAG_RIGHT_CONTROL) != 0;
	}

	public static int makeFlags(boolean leftHooked, boolean rightHooked, boolean fullSet, boolean holdingBlades,
		boolean anyEquipment, boolean leftControl, boolean rightControl) {
		int flags = 0;
		if (leftHooked)
			flags |= FLAG_LEFT_HOOKED;
		if (rightHooked)
			flags |= FLAG_RIGHT_HOOKED;
		if (fullSet)
			flags |= FLAG_FULL_SET;
		if (holdingBlades)
			flags |= FLAG_HOLDING_BLADES;
		if (anyEquipment)
			flags |= FLAG_ANY_EQUIPMENT;
		if (leftControl)
			flags |= FLAG_LEFT_CONTROL;
		if (rightControl)
			flags |= FLAG_RIGHT_CONTROL;
		return flags;
	}
}
