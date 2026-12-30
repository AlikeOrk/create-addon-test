package com.alikeork.odm.infrastructure.network;

import com.alikeork.odm.OdmMod;

import io.netty.handler.codec.DecoderException;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client snapshot of every config option in {@link com.alikeork.odm.infrastructure.OdmConfig#OPTIONS}
 * order. Sent on login, on request from the debug menu and after any update.
 */
public record OdmConfigSnapshotPayload(double[] values) implements CustomPacketPayload {
	private static final int MAX_VALUES = 256;

	public static final Type<OdmConfigSnapshotPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "config_snapshot"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OdmConfigSnapshotPayload> STREAM_CODEC =
		StreamCodec.ofMember(OdmConfigSnapshotPayload::write, OdmConfigSnapshotPayload::read);

	public OdmConfigSnapshotPayload {
		values = values.clone();
	}

	@Override
	public Type<OdmConfigSnapshotPayload> type() {
		return TYPE;
	}

	private void write(RegistryFriendlyByteBuf buffer) {
		buffer.writeVarInt(values.length);
		for (double value : values)
			buffer.writeDouble(value);
	}

	private static OdmConfigSnapshotPayload read(RegistryFriendlyByteBuf buffer) {
		int size = buffer.readVarInt();
		if (size < 0 || size > MAX_VALUES)
			throw new DecoderException("Invalid ODM config snapshot size: " + size);
		double[] values = new double[size];
		for (int i = 0; i < size; i++)
			values[i] = buffer.readDouble();
		return new OdmConfigSnapshotPayload(values);
	}
}
