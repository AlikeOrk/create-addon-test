package com.alikeork.odm.movement.network;

import com.alikeork.odm.movement.OdmClientBridge;
import com.alikeork.odm.movement.OdmMovementController;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class OdmPayloads {
	private static final String PROTOCOL_VERSION = "3";

	private OdmPayloads() {
	}

	public static void register(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

		registrar.playToServer(HookActionPayload.TYPE, HookActionPayload.STREAM_CODEC,
			(payload, context) -> {
				if (context.player() instanceof ServerPlayer player)
					OdmMovementController.handleAction(player, payload.action());
			});

		registrar.playToServer(InputStatePayload.TYPE, InputStatePayload.STREAM_CODEC,
			(payload, context) -> {
				if (context.player() instanceof ServerPlayer player)
					OdmMovementController.handleInput(player, payload.mask());
			});

		registrar.playToClient(OdmHudPayload.TYPE, OdmHudPayload.STREAM_CODEC,
			(payload, context) -> OdmClientBridge.acceptHud(payload));

		registrar.playToClient(OdmVisualPayload.TYPE, OdmVisualPayload.STREAM_CODEC,
			(payload, context) -> OdmClientBridge.acceptVisual(payload));
	}
}
