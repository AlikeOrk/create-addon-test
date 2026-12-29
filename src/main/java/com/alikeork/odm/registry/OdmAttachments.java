package com.alikeork.odm.registry;

import java.util.function.Supplier;

import com.alikeork.odm.OdmMod;
import com.alikeork.odm.movement.OdmMovementState;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class OdmAttachments {
	private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
		DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, OdmMod.ID);

	public static final Supplier<AttachmentType<OdmMovementState>> MOVEMENT_STATE = ATTACHMENT_TYPES
		.register("movement_state", () -> AttachmentType.builder(OdmMovementState::new).build());

	private OdmAttachments() {
	}

	public static void register(IEventBus modEventBus) {
		ATTACHMENT_TYPES.register(modEventBus);
	}
}
