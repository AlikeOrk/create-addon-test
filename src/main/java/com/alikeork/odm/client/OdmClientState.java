package com.alikeork.odm.client;

import com.alikeork.odm.movement.network.OdmHudPayload;

/**
 * Last HUD snapshot received from the server. Client thread only.
 */
public final class OdmClientState {
	private static boolean hasData;
	private static boolean leftHooked;
	private static boolean rightHooked;
	private static boolean fullSet;
	private static boolean holdingBlades;
	private static boolean anyEquipment;
	private static int gas;
	private static int blades;

	private OdmClientState() {
	}

	public static void update(OdmHudPayload payload) {
		hasData = true;
		leftHooked = payload.leftHooked();
		rightHooked = payload.rightHooked();
		fullSet = payload.fullSet();
		holdingBlades = payload.holdingBlades();
		anyEquipment = payload.anyEquipment();
		gas = payload.gas();
		blades = payload.blades();
	}

	public static void reset() {
		hasData = false;
		leftHooked = false;
		rightHooked = false;
		fullSet = false;
		holdingBlades = false;
		anyEquipment = false;
		gas = 0;
		blades = 0;
	}

	public static boolean hasData() {
		return hasData;
	}

	public static boolean leftHooked() {
		return leftHooked;
	}

	public static boolean rightHooked() {
		return rightHooked;
	}

	public static boolean fullSet() {
		return fullSet;
	}

	public static boolean holdingBlades() {
		return holdingBlades;
	}

	public static boolean anyEquipment() {
		return anyEquipment;
	}

	public static int gas() {
		return gas;
	}

	public static int blades() {
		return blades;
	}
}
