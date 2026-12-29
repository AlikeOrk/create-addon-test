package com.alikeork.odm.registry;

import com.alikeork.odm.OdmMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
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
	public static final DeferredHolder<SoundEvent, SoundEvent> REEL = register("reel");

	private OdmSounds() {
	}

	private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
		return SOUNDS.register(name,
			() -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, name)));
	}

	/**
	 * Plays a sound from a point in front of the player so OpenAL pans it evenly to both channels
	 * (a positional source at the listener's exact position can end up only on one side).
	 */
	public static void playInFront(Level level, Player player, SoundEvent sound, float volume, float pitch) {
		Vec3 look = player.getViewVector(1.0F);
		level.playSound(null, player.getX() + look.x * 1.4, player.getEyeY() + look.y * 1.4,
			player.getZ() + look.z * 1.4, sound, SoundSource.PLAYERS, volume, pitch);
	}

	public static void register(IEventBus modEventBus) {
		SOUNDS.register(modEventBus);
	}
}
