package com.alikeork.odm.movement.network;

import org.jetbrains.annotations.Nullable;

import com.alikeork.odm.OdmMod;

import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * Server to client visual snapshot of one player's hooks, rope lengths, surface faces and blade pose.
 * Sent only when something changes, plus when another player starts tracking the owner.
 */
public record OdmVisualPayload(int entityId, int flags, @Nullable Vec3 leftPoint, double leftLength,
	@Nullable Direction leftFace, @Nullable Vec3 rightPoint, double rightLength,
	@Nullable Direction rightFace) implements CustomPacketPayload {
	public static final int FLAG_LEFT = 1;
	public static final int FLAG_RIGHT = 2;
	public static final int FLAG_BLADES = 4;
	public static final int FLAG_CHEST = 8;
	public static final int FLAG_WAIST = 16;
	public static final int FLAG_LEGS = 32;
	public static final int FLAG_GEAR = 64;

	public static final Type<OdmVisualPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "visual_state"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OdmVisualPayload> STREAM_CODEC =
		StreamCodec.ofMember(OdmVisualPayload::write, OdmVisualPayload::read);

	@Override
	public Type<OdmVisualPayload> type() {
		return TYPE;
	}

	private void write(RegistryFriendlyByteBuf buffer) {
		buffer.writeVarInt(entityId);
		buffer.writeVarInt(flags);
		if ((flags & FLAG_LEFT) != 0) {
			buffer.writeVec3(leftPoint != null ? leftPoint : Vec3.ZERO);
			buffer.writeDouble(leftLength);
			buffer.writeByte(leftFace != null ? leftFace.get3DDataValue() : 0);
		}
		if ((flags & FLAG_RIGHT) != 0) {
			buffer.writeVec3(rightPoint != null ? rightPoint : Vec3.ZERO);
			buffer.writeDouble(rightLength);
			buffer.writeByte(rightFace != null ? rightFace.get3DDataValue() : 0);
		}
	}

	private static OdmVisualPayload read(RegistryFriendlyByteBuf buffer) {
		int entityId = buffer.readVarInt();
		int flags = buffer.readVarInt();
		Vec3 leftPoint = null;
		double leftLength = 0.0;
		Direction leftFace = null;
		if ((flags & FLAG_LEFT) != 0) {
			leftPoint = buffer.readVec3();
			leftLength = buffer.readDouble();
			leftFace = Direction.from3DDataValue(buffer.readUnsignedByte());
		}
		Vec3 rightPoint = null;
		double rightLength = 0.0;
		Direction rightFace = null;
		if ((flags & FLAG_RIGHT) != 0) {
			rightPoint = buffer.readVec3();
			rightLength = buffer.readDouble();
			rightFace = Direction.from3DDataValue(buffer.readUnsignedByte());
		}
		return new OdmVisualPayload(entityId, flags, leftPoint, leftLength, leftFace, rightPoint, rightLength,
			rightFace);
	}
}
