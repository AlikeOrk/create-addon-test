package com.alikeork.odm.registry;

import com.alikeork.odm.OdmMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OdmSounds {
	private static final DeferredRegister<SoundEvent> SOUNDS =
		DeferredRegister.create(Registries.SOUND_EVENT, OdmMod.ID);

	public static final DeferredHolder<SoundEvent, SoundEvent> LAUNCH = register("launch");
	public static final DeferredHolder<SoundEvent, SoundEvent> BOOST = register("boost");
	public static final DeferredHolder<SoundEvent, SoundEvent> DRAW = register("draw");
	public static final DeferredHolder<SoundEvent, SoundEvent> PUMP = register("pump");

	private OdmSounds() {
	}

	private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
		return SOUNDS.register(name,
			() -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, name)));
	}

	public static void register(IEventBus modEventBus) {
		SOUNDS.register(modEventBus);
	}
}
