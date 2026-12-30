package com.alikeork.odm.infrastructure;

import com.alikeork.odm.combat.BladeCombatHandler;
import com.alikeork.odm.compat.ambush.AmbushAirshipSpawner;
import com.alikeork.odm.movement.OdmMovementController;
import com.alikeork.odm.movement.OdmMovementState;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Server-side player lifecycle and per-tick driver for movement, blades, fall grace and HUD sync.
 */
public final class OdmPlayerEvents {
	private OdmPlayerEvents() {
	}

	public static void onPlayerTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer player))
			return;
		OdmMovementController.tick(player);
		BladeCombatHandler.tick(player);
		OdmStatusEvents.sync(player);
		AmbushAirshipSpawner.tick(player);
	}

	public static void onLivingFall(LivingFallEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player))
			return;
		OdmMovementState state = OdmMovementState.get(player);
		if (state.hasAnyHook() || state.getFallGraceTicks() > 0)
			event.setCanceled(true);
	}

	public static void onLivingDeath(LivingDeathEvent event) {
		if (event.getEntity() instanceof ServerPlayer player)
			OdmMovementController.reset(player);
	}

	public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			OdmMovementController.reset(player);
			OdmStatusEvents.sync(player, true);
		}
	}

	public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			OdmMovementController.reset(player);
			AmbushAirshipSpawner.forget(player);
		}
	}

	public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			OdmMovementController.reset(player);
			OdmStatusEvents.sync(player, true);
		}
	}

	public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			OdmMovementController.reset(player);
			OdmStatusEvents.sync(player, true);
		}
	}

	public static void onStartTracking(PlayerEvent.StartTracking event) {
		if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer)
			OdmStatusEvents.sendVisualTo(target, viewer);
	}
}
