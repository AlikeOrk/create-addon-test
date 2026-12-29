package com.alikeork.odm.infrastructure;

import com.alikeork.odm.accessory.OdmEquipment;
import com.alikeork.odm.item.GasRules;
import com.alikeork.odm.movement.HookSide;
import com.alikeork.odm.movement.OdmMovementState;
import com.alikeork.odm.movement.network.OdmHudPayload;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Sends the HUD snapshot to the owning client when it changes (and periodically as a resync).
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
		if (!force && !changed && !periodic)
			return;

		state.markHudSynced(flags, gas, blades);
		PacketDistributor.sendToPlayer(player,
			new OdmHudPayload(flags, gas, blades, capacity, OdmConfig.PUMP_PER_USE.get()));
	}
}
