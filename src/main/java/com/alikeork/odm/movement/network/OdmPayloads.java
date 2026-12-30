package com.alikeork.odm.movement.network;

import com.alikeork.odm.infrastructure.OdmConfigSync;
import com.alikeork.odm.infrastructure.network.OdmConfigRequestPayload;
import com.alikeork.odm.infrastructure.network.OdmConfigSnapshotPayload;
import com.alikeork.odm.infrastructure.network.OdmConfigUpdatePayload;
import com.alikeork.odm.movement.OdmClientBridge;
import com.alikeork.odm.movement.OdmMovementController;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class OdmPayloads {
	private static final String PROTOCOL_VERSION = "6";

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

		registrar.playToServer(OdmConfigRequestPayload.TYPE, OdmConfigRequestPayload.STREAM_CODEC,
			(payload, context) -> {
				if (context.player() instanceof ServerPlayer player)
					OdmConfigSync.sendSnapshot(player);
			});

		registrar.playToServer(OdmConfigUpdatePayload.TYPE, OdmConfigUpdatePayload.STREAM_CODEC,
			(payload, context) -> {
				if (context.player() instanceof ServerPlayer player)
					OdmConfigSync.applyUpdate(player, payload.index(), payload.value());
			});

		registrar.playToClient(OdmConfigSnapshotPayload.TYPE, OdmConfigSnapshotPayload.STREAM_CODEC,
			(payload, context) -> OdmClientBridge.acceptConfig(payload));
	}
}
