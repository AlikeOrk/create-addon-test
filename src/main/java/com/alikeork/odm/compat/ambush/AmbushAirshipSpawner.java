package com.alikeork.odm.compat.ambush;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.alikeork.odm.OdmMod;
import com.alikeork.odm.infrastructure.OdmConfig;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.neoforged.fml.ModList;

/**
 * Optional periodic airship spawns using Ambush encounters. Ambush classes are only touched through
 * reflection so ODM still loads and runs when Ambush is not installed.
 */
public final class AmbushAirshipSpawner {
	private static final String AMBUSH_MOD_ID = "ambush";
	private static final String RUNTIME_CLASS = "com.tiyunsol.ambush.AmbushRuntime";
	private static final int TICKS_PER_SECOND = 20;

	private static final Map<UUID, PlayerSchedule> SCHEDULES = new HashMap<>();

	private static boolean runtimeResolveAttempted;
	private static RuntimeHandle runtimeHandle;

	private AmbushAirshipSpawner() {
	}

	public static void tick(ServerPlayer player) {
		if (!ModList.get().isLoaded(AMBUSH_MOD_ID) || !OdmConfig.AMBUSH_AIRSHIPS_ENABLED.get())
			return;
		if (player.isSpectator() || !player.isAlive())
			return;
		if (player.serverLevel().getDifficulty() == Difficulty.PEACEFUL)
			return;

		RuntimeHandle runtime = runtime();
		if (runtime == null)
			return;

		PlayerSchedule schedule = SCHEDULES.computeIfAbsent(player.getUUID(),
			uuid -> new PlayerSchedule(secondsToTicks(OdmConfig.AMBUSH_AIRSHIP_INITIAL_DELAY_SECONDS.get())));
		if (schedule.ticksUntilSpawn > 0) {
			schedule.ticksUntilSpawn--;
			return;
		}

		schedule.ticksUntilSpawn = secondsToTicks(OdmConfig.AMBUSH_AIRSHIP_INTERVAL_SECONDS.get());
		spawnAround(player, runtime, schedule);
	}

	public static void forget(ServerPlayer player) {
		SCHEDULES.remove(player.getUUID());
	}

	private static void spawnAround(ServerPlayer player, RuntimeHandle runtime, PlayerSchedule schedule) {
		if (!AmbushShipLimiter.hasCapacity(player.server)) {
			OdmMod.LOGGER.debug("Skipped periodic Ambush airship around {}: active ship cap reached",
				player.getGameProfile().getName());
			return;
		}

		List<String> configured = AirshipSpawnRules.normalizeEncounters(OdmConfig.AMBUSH_AIRSHIP_ENCOUNTERS.get());
		if (configured.isEmpty())
			return;

		String dimension = player.serverLevel().dimension().location().toString();
		List<String> available = new ArrayList<>(configured.size());
		for (String encounterId : configured) {
			if (runtime.supportsDimension(encounterId, dimension))
				available.add(encounterId);
		}
		if (available.isEmpty()) {
			OdmMod.LOGGER.debug("No configured Ambush airship encounters are available in dimension {}", dimension);
			return;
		}

		int roll = player.getRandom().nextInt(Integer.MAX_VALUE);
		String encounterId = AirshipSpawnRules.pickEncounter(available, schedule.lastEncounter, roll);
		if (encounterId == null)
			return;

		// The force-spawn path of Ambush bypasses unlocks, progression and cooldowns, but still
		// validates the dimension, difficulty, loaded chunks, ship site and assembly limits.
		CommandSourceStack source = player.createCommandSourceStack().withPermission(4);
		if (runtime.trigger(player, encounterId, source)) {
			schedule.lastEncounter = encounterId;
			OdmMod.LOGGER.info("Spawned periodic Ambush airship {} around {}",
				encounterId, player.getGameProfile().getName());
		} else {
			OdmMod.LOGGER.debug("Ambush airship {} could not be spawned around {}",
				encounterId, player.getGameProfile().getName());
		}
	}

	private static int secondsToTicks(int seconds) {
		return Math.max(1, seconds * TICKS_PER_SECOND);
	}

	private static RuntimeHandle runtime() {
		if (runtimeResolveAttempted)
			return runtimeHandle;
		runtimeResolveAttempted = true;
		try {
			runtimeHandle = RuntimeHandle.resolve();
		} catch (ReflectiveOperationException | RuntimeException error) {
			OdmMod.LOGGER.warn("Ambush airship spawning is disabled: incompatible Ambush runtime ({})",
				error.getClass().getSimpleName());
		}
		return runtimeHandle;
	}

	private static final class PlayerSchedule {
		private int ticksUntilSpawn;
		private String lastEncounter;

		private PlayerSchedule(int ticksUntilSpawn) {
			this.ticksUntilSpawn = ticksUntilSpawn;
		}
	}

	private static final class RuntimeHandle {
		private final Object runtime;
		private final Field registryField;
		private final Method findDefinition;
		private final Method dimensions;
		private final Method trigger;

		private RuntimeHandle(Object runtime, Field registryField, Method findDefinition, Method dimensions,
			Method trigger) {
			this.runtime = runtime;
			this.registryField = registryField;
			this.findDefinition = findDefinition;
			this.dimensions = dimensions;
			this.trigger = trigger;
		}

		private static RuntimeHandle resolve() throws ReflectiveOperationException {
			Class<?> runtimeClass = Class.forName(RUNTIME_CLASS);
			Field instanceField = runtimeClass.getDeclaredField("INSTANCE");
			instanceField.setAccessible(true);
			Object runtime = instanceField.get(null);
			if (runtime == null)
				throw new IllegalStateException("Ambush runtime is not initialized");

			Field registryField = runtimeClass.getDeclaredField("registry");
			registryField.setAccessible(true);
			Method findDefinition = registryField.getType().getDeclaredMethod("find", String.class);
			findDefinition.setAccessible(true);
			Method dimensions = findDefinition.getReturnType().getDeclaredMethod("dimensions");
			dimensions.setAccessible(true);
			Method trigger = runtimeClass.getDeclaredMethod("trigger", ServerPlayer.class, String.class,
				boolean.class, boolean.class, CommandSourceStack.class);
			trigger.setAccessible(true);
			return new RuntimeHandle(runtime, registryField, findDefinition, dimensions, trigger);
		}

		private boolean supportsDimension(String encounterId, String dimension) {
			try {
				Object registry = registryField.get(runtime);
				Object definition = findDefinition.invoke(registry, encounterId);
				if (definition == null)
					return false;
				Object rawDimensions = dimensions.invoke(definition);
				if (!(rawDimensions instanceof List<?> allowed))
					return false;
				return allowed.isEmpty() || allowed.contains(dimension);
			} catch (ReflectiveOperationException | RuntimeException error) {
				return false;
			}
		}

		private boolean trigger(ServerPlayer player, String encounterId, CommandSourceStack source) {
			try {
				Object result = trigger.invoke(runtime, player, encounterId, true, true, source);
				return Boolean.TRUE.equals(result);
			} catch (InvocationTargetException error) {
				Throwable cause = error.getCause() == null ? error : error.getCause();
				OdmMod.LOGGER.warn("Ambush airship spawn {} failed: {}", encounterId, cause.toString());
				return false;
			} catch (ReflectiveOperationException | RuntimeException error) {
				OdmMod.LOGGER.warn("Could not invoke Ambush airship spawn {}: {}", encounterId, error.toString());
				return false;
			}
		}
	}
}
