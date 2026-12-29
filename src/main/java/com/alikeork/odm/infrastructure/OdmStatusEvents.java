package com.alikeork.odm.infrastructure;

import com.alikeork.odm.accessory.OdmEquipment;
import com.alikeork.odm.item.GasRules;
import com.alikeork.odm.movement.HookAnchor;
import com.alikeork.odm.movement.HookSide;
import com.alikeork.odm.movement.OdmMovementState;
import com.alikeork.odm.movement.network.OdmHudPayload;
import com.alikeork.odm.movement.network.OdmVisualPayload;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Sends the HUD snapshot and the visual (hooks, ropes, blade pose) snapshot when they change.
 */
public final class OdmStatusEvents {
	private static final int PERIODIC_RESYNC_TICKS = 20;

	private OdmStatusEvents() {
	}

	public static void sync(ServerPlayer player) {
		sync(player, false);
	}

	public static void sync(ServerPlayer player, boolean force) {
		OdmMovementState state = OdmMovementState.get(player);
		boolean fullSet = OdmEquipment.hasFullSet(player);
		boolean anyEquipment = OdmEquipment.hasAnyEquipment(player);
		int capacity = OdmConfig.GAS_CAPACITY.get();
		int gas = GasRules.clamp(OdmEquipment.getStoredGas(player), capacity);
		int blades = OdmEquipment.countBlades(player);
		boolean holdingBlades = fullSet && state.isBladesHeld();
		int flags = OdmHudPayload.makeFlags(state.hasHook(HookSide.LEFT), state.hasHook(HookSide.RIGHT), fullSet,
			holdingBlades, anyEquipment);

		boolean changed = !state.isHudSynced(flags, gas, blades);
		boolean periodic = player.tickCount % PERIODIC_RESYNC_TICKS == 0;
		if (force || changed || periodic) {
			state.markHudSynced(flags, gas, blades);
			PacketDistributor.sendToPlayer(player,
				new OdmHudPayload(flags, gas, blades, capacity, OdmConfig.PUMP_PER_USE.get()));
		}
		syncVisual(player, state, holdingBlades, force);
	}

	/**
	 * Sends the current hook and blade pose snapshot to one viewer, e.g. a player who just started tracking.
	 */
	public static void sendVisualTo(ServerPlayer target, ServerPlayer viewer) {
		OdmMovementState state = OdmMovementState.get(target);
		boolean holdingBlades = OdmEquipment.hasFullSet(target) && state.isBladesHeld();
		PacketDistributor.sendToPlayer(viewer, buildVisual(target, state, holdingBlades, false));
	}

	private static void syncVisual(ServerPlayer player, OdmMovementState state, boolean holdingBlades, boolean force) {
		HookAnchor left = state.getHook(HookSide.LEFT);
		HookAnchor right = state.getHook(HookSide.RIGHT);
		int flags = (left != null ? OdmVisualPayload.FLAG_LEFT : 0)
			| (right != null ? OdmVisualPayload.FLAG_RIGHT : 0)
			| (holdingBlades ? OdmVisualPayload.FLAG_BLADES : 0);
		Vec3 leftPoint = left != null ? left.hitPoint() : null;
		Vec3 rightPoint = right != null ? right.hitPoint() : null;
		int lx = quantize(leftPoint != null ? leftPoint.x : 0.0);
		int ly = quantize(leftPoint != null ? leftPoint.y : 0.0);
		int lz = quantize(leftPoint != null ? leftPoint.z : 0.0);
		int llen = left != null ? (int) Math.round(left.ropeLength() * 100.0) : 0;
		int rx = quantize(rightPoint != null ? rightPoint.x : 0.0);
		int ry = quantize(rightPoint != null ? rightPoint.y : 0.0);
		int rz = quantize(rightPoint != null ? rightPoint.z : 0.0);
		int rlen = right != null ? (int) Math.round(right.ropeLength() * 100.0) : 0;
		int snapshotFlags = flags
			| (left != null ? left.face().get3DDataValue() << 8 : 0)
			| (right != null ? right.face().get3DDataValue() << 12 : 0);
		if (!force && !state.visualChanged(snapshotFlags, lx, ly, lz, llen, rx, ry, rz, rlen))
			return;

		state.acceptVisual(snapshotFlags, lx, ly, lz, llen, rx, ry, rz, rlen);
		PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
			buildVisual(player, state, holdingBlades, true));
	}

	private static OdmVisualPayload buildVisual(ServerPlayer player, OdmMovementState state, boolean holdingBlades,
		boolean quantizeLengths) {
		HookAnchor left = state.getHook(HookSide.LEFT);
		HookAnchor right = state.getHook(HookSide.RIGHT);
		int flags = (left != null ? OdmVisualPayload.FLAG_LEFT : 0)
			| (right != null ? OdmVisualPayload.FLAG_RIGHT : 0)
			| (holdingBlades ? OdmVisualPayload.FLAG_BLADES : 0);
		double leftLength = left != null ? left.ropeLength() : 0.0;
		double rightLength = right != null ? right.ropeLength() : 0.0;
		if (quantizeLengths) {
			leftLength = Math.round(leftLength * 100.0) / 100.0;
			rightLength = Math.round(rightLength * 100.0) / 100.0;
		}
		return new OdmVisualPayload(player.getId(), flags, left != null ? left.hitPoint() : null, leftLength,
			left != null ? left.face() : null, right != null ? right.hitPoint() : null, rightLength,
			right != null ? right.face() : null);
	}

	private static int quantize(double value) {
		return (int) Math.round(value * 64.0);
	}
}
