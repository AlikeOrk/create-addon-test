package com.alikeork.odm.client;

import com.alikeork.odm.infrastructure.OdmConfig;
import com.alikeork.odm.infrastructure.network.OdmConfigSnapshotPayload;

import net.minecraft.client.Minecraft;

/**
 * Client-side copy of the server config snapshot, shown by the debug menu. Client thread only.
 */
public final class OdmClientConfigState {
	private static double[] values = defaults();

	private OdmClientConfigState() {
	}

	private static double[] defaults() {
		double[] defaults = new double[OdmConfig.OPTIONS.size()];
		for (int i = 0; i < defaults.length; i++)
			defaults[i] = OdmConfig.OPTIONS.get(i).defaultValue();
		return defaults;
	}

	public static void update(OdmConfigSnapshotPayload payload) {
		double[] incoming = payload.values();
		if (incoming.length != OdmConfig.OPTIONS.size())
			return;
		values = incoming.clone();
		if (Minecraft.getInstance().screen instanceof OdmDebugScreen screen)
			screen.onConfigSnapshot();
	}

	public static double value(int index) {
		return index >= 0 && index < values.length ? values[index] : 0.0;
	}

	public static void setLocal(int index, double value) {
		if (index >= 0 && index < values.length)
			values[index] = value;
	}

	public static void reset() {
		values = defaults();
	}
}
