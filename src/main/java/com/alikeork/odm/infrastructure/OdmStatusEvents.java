package com.alikeork.odm.infrastructure;

import com.alikeork.odm.OdmLang;
import com.alikeork.odm.accessory.OdmEquipment;
import com.alikeork.odm.item.GasRules;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class OdmStatusEvents {
	private static final int UPDATE_INTERVAL_TICKS = 20;

	private OdmStatusEvents() {
	}

	public static void onPlayerTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer player))
			return;
		if (player.tickCount % UPDATE_INTERVAL_TICKS != 0)
			return;
		if (!OdmEquipment.hasAnyEquipment(player))
			return;

		boolean fullSet = OdmEquipment.hasFullSet(player);
		int gas = OdmEquipment.getStoredGas(player);
		int blades = OdmEquipment.countBlades(player);
		Component setStatus = Component.translatable(fullSet ? OdmLang.HUD_SET_READY : OdmLang.HUD_SET_MISSING);
		player.displayClientMessage(
			Component.translatable(OdmLang.HUD_STATUS, setStatus, gas, GasRules.CAPACITY, blades), true);
	}
}
