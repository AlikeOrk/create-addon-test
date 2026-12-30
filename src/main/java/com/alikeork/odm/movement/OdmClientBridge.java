package com.alikeork.odm.movement;

import java.util.function.Consumer;

import com.alikeork.odm.infrastructure.network.OdmConfigSnapshotPayload;
import com.alikeork.odm.item.GasRules;
import com.alikeork.odm.movement.network.OdmHudPayload;
import com.alikeork.odm.movement.network.OdmVisualPayload;

/**
 * Common indirection for client-side state. The dedicated server never receives clientbound
 * payloads, so the consumers stay at their no-op defaults there and no client class is loaded.
 * Display stats mirror the last HUD snapshot so common item tooltips can show server config values.
 */
public final class OdmClientBridge {
	private static Consumer<OdmHudPayload> hudHandler = payload -> {
	};
	private static Consumer<OdmVisualPayload> visualHandler = payload -> {
	};
	private static Consumer<OdmConfigSnapshotPayload> configHandler = payload -> {
	};
	private static int gasCapacity = GasRules.DEFAULT_CAPACITY;
	private static int pumpPerUse = GasRules.DEFAULT_PUMP_PER_USE;

	private OdmClientBridge() {
	}

	public static void setHudHandler(Consumer<OdmHudPayload> handler) {
		hudHandler = handler;
	}

	public static void acceptHud(OdmHudPayload payload) {
		hudHandler.accept(payload);
	}

	public static void setVisualHandler(Consumer<OdmVisualPayload> handler) {
		visualHandler = handler;
	}

	public static void acceptVisual(OdmVisualPayload payload) {
		visualHandler.accept(payload);
	}

	public static void setConfigHandler(Consumer<OdmConfigSnapshotPayload> handler) {
		configHandler = handler;
	}

	public static void acceptConfig(OdmConfigSnapshotPayload payload) {
		configHandler.accept(payload);
	}

	public static void setDisplayStats(int capacity, int pumpPerUse) {
		gasCapacity = Math.max(1, Math.min(GasRules.MAX_CAPACITY, capacity));
		OdmClientBridge.pumpPerUse = Math.max(0, pumpPerUse);
	}

	public static void resetDisplayStats() {
		gasCapacity = GasRules.DEFAULT_CAPACITY;
		pumpPerUse = GasRules.DEFAULT_PUMP_PER_USE;
	}

	public static int gasCapacity() {
		return gasCapacity;
	}

	public static int pumpPerUse() {
		return pumpPerUse;
	}
}
