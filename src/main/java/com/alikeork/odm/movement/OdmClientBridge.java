package com.alikeork.odm.movement;

import java.util.function.Consumer;

import com.alikeork.odm.movement.network.OdmHudPayload;

/**
 * Common indirection for client-side HUD handling. The dedicated server never receives clientbound
 * payloads, so the consumer stays at its no-op default there and no client class is loaded.
 */
public final class OdmClientBridge {
	private static Consumer<OdmHudPayload> hudHandler = payload -> {
	};

	private OdmClientBridge() {
	}

	public static void setHudHandler(Consumer<OdmHudPayload> handler) {
		hudHandler = handler;
	}

	public static void acceptHud(OdmHudPayload payload) {
		hudHandler.accept(payload);
	}
}
