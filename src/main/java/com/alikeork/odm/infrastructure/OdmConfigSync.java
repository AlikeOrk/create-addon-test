package com.alikeork.odm.infrastructure;

import com.alikeork.odm.infrastructure.network.OdmConfigSnapshotPayload;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Server-side authority for the debug menu: builds config snapshots, applies validated updates,
 * saves {@code odm-server.toml} and keeps connected clients in sync.
 */
public final class OdmConfigSync {
	private OdmConfigSync() {
	}

	public static OdmConfigSnapshotPayload snapshot() {
		double[] values = new double[OdmConfig.OPTIONS.size()];
		for (int i = 0; i < values.length; i++)
			values[i] = OdmConfig.OPTIONS.get(i).getNumber();
		return new OdmConfigSnapshotPayload(values);
	}

	public static void sendSnapshot(ServerPlayer player) {
		PacketDistributor.sendToPlayer(player, snapshot());
	}

	public static void applyUpdate(ServerPlayer player, int index, double value) {
		if (index < 0 || index >= OdmConfig.OPTIONS.size())
			return;
		OdmConfig.OPTIONS.get(index).setNumber(value);
		OdmConfig.SPEC.save();
		MinecraftServer server = player.getServer();
		if (server == null)
			return;
		OdmConfigSnapshotPayload snapshot = snapshot();
		for (ServerPlayer online : server.getPlayerList().getPlayers()) {
			PacketDistributor.sendToPlayer(online, snapshot);
			OdmStatusEvents.sync(online, true);
		}
	}
}
