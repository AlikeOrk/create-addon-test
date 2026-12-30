package com.alikeork.odm.compat.ambush;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import com.alikeork.odm.OdmMod;
import com.alikeork.odm.infrastructure.OdmConfig;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;

/**
 * Server-wide cap on simultaneously active Ambush ships, regardless of which source tries to spawn
 * them. Called from the Ambush ShipOperationJournal/SableShipRuntimeAdapter mixin and from the
 * periodic ODM airship spawner before triggering an encounter.
 */
public final class AmbushShipLimiter {
	public static final int DEFAULT_MAX_ACTIVE_SHIPS = 10;
	private static final String AMBUSH_MOD_ID = "ambush";
	private static final String JOURNAL_CLASS = "com.tiyunsol.ambush.ShipOperationJournal";
	private static final String RECORD_CLASS = "com.tiyunsol.ambush.ShipRecord";

	private static boolean handleResolveAttempted;
	private static Handle handle;

	private AmbushShipLimiter() {
	}

	/**
	 * Admission check used by Ambush's ship queue. Fails open when Ambush is missing or its
	 * internals cannot be inspected so ODM itself never prevents Ambush from working.
	 */
	public static boolean tryAdmitNewShip(ServerPlayer owner) {
		if (owner == null || owner.server == null || !ModList.get().isLoaded(AMBUSH_MOD_ID))
			return true;
		int maxActive = maxActiveShips();
		if (maxActive <= 0)
			return true;
		int active = activeShipCount(owner.server);
		if (active < 0)
			return true;
		if (!AirshipSpawnRules.canSpawnMoreShips(active, maxActive)) {
			OdmMod.LOGGER.debug("Ambush ship spawn blocked: {} active ships are already at the cap of {}",
				active, maxActive);
			return false;
		}
		return true;
	}

	public static boolean hasCapacity(MinecraftServer server) {
		if (server == null || !ModList.get().isLoaded(AMBUSH_MOD_ID))
			return true;
		int maxActive = maxActiveShips();
		if (maxActive <= 0)
			return true;
		int active = activeShipCount(server);
		return active < 0 || AirshipSpawnRules.canSpawnMoreShips(active, maxActive);
	}

	public static int activeShipCount(MinecraftServer server) {
		if (server == null)
			return -1;
		Handle resolved = handle();
		if (resolved == null)
			return -1;
		try {
			return resolved.activeShipCount(server);
		} catch (ReflectiveOperationException | RuntimeException error) {
			OdmMod.LOGGER.warn("Could not read Ambush active ship count: {}", error.toString());
			return -1;
		}
	}

	private static int maxActiveShips() {
		try {
			return OdmConfig.AMBUSH_MAX_ACTIVE_SHIPS.get();
		} catch (RuntimeException ignored) {
			return DEFAULT_MAX_ACTIVE_SHIPS;
		}
	}

	private static Handle handle() {
		if (handleResolveAttempted)
			return handle;
		handleResolveAttempted = true;
		try {
			handle = Handle.resolve();
		} catch (ReflectiveOperationException | RuntimeException error) {
			OdmMod.LOGGER.warn("Ambush ship limit is disabled: incompatible Ambush runtime ({})",
				error.getClass().getSimpleName());
		}
		return handle;
	}

	private static final class Handle {
		private final Method getJournal;
		private final Method entries;
		private final Field terminalFailure;
		private final Field captured;
		private final Field cleanupRequested;
		private final Field terminating;

		private Handle(Method getJournal, Method entries, Field terminalFailure, Field captured,
			Field cleanupRequested, Field terminating) {
			this.getJournal = getJournal;
			this.entries = entries;
			this.terminalFailure = terminalFailure;
			this.captured = captured;
			this.cleanupRequested = cleanupRequested;
			this.terminating = terminating;
		}

		private static Handle resolve() throws ReflectiveOperationException {
			Class<?> journalClass = Class.forName(JOURNAL_CLASS);
			Method getJournal = journalClass.getDeclaredMethod("get", MinecraftServer.class);
			getJournal.setAccessible(true);
			Method entries = journalClass.getDeclaredMethod("entries");
			entries.setAccessible(true);

			Class<?> recordClass = Class.forName(RECORD_CLASS);
			Field terminalFailure = recordClass.getDeclaredField("terminalFailure");
			Field captured = recordClass.getDeclaredField("captured");
			Field cleanupRequested = recordClass.getDeclaredField("cleanupRequested");
			Field terminating = recordClass.getDeclaredField("terminating");
			for (Field field : new Field[] {terminalFailure, captured, cleanupRequested, terminating})
				field.setAccessible(true);
			return new Handle(getJournal, entries, terminalFailure, captured, cleanupRequested, terminating);
		}

		private int activeShipCount(MinecraftServer server) throws ReflectiveOperationException {
			Object journal = getJournal.invoke(null, server);
			if (journal == null)
				return 0;
			Object rawEntries = entries.invoke(journal);
			if (!(rawEntries instanceof Iterable<?> records))
				return 0;
			int active = 0;
			for (Object record : records) {
				if (record == null)
					continue;
				if (terminalFailure.getBoolean(record) || captured.getBoolean(record)
					|| cleanupRequested.getBoolean(record) || terminating.getBoolean(record))
					continue;
				active++;
			}
			return active;
		}
	}
}
