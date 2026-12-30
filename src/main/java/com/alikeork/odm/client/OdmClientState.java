package com.alikeork.odm.client;

import com.alikeork.odm.item.GasRules;
import com.alikeork.odm.movement.OdmClientBridge;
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
	private static boolean leftControl;
	private static boolean rightControl;
	private static int gas;
	private static int blades;
	private static int capacity = GasRules.DEFAULT_CAPACITY;

	private OdmClientState() {
	}

	public static void update(OdmHudPayload payload) {
		hasData = true;
		leftHooked = payload.leftHooked();
		rightHooked = payload.rightHooked();
		fullSet = payload.fullSet();
		holdingBlades = payload.holdingBlades();
		anyEquipment = payload.anyEquipment();
		leftControl = payload.leftControl();
		rightControl = payload.rightControl();
		gas = payload.gas();
		blades = payload.blades();
		capacity = Math.max(1, Math.min(GasRules.MAX_CAPACITY, payload.capacity()));
		OdmClientBridge.setDisplayStats(capacity, payload.pumpPerUse());
	}

	public static void reset() {
		hasData = false;
		leftHooked = false;
		rightHooked = false;
		fullSet = false;
		holdingBlades = false;
		anyEquipment = false;
		leftControl = false;
		rightControl = false;
		gas = 0;
		blades = 0;
		capacity = GasRules.DEFAULT_CAPACITY;
		OdmClientBridge.resetDisplayStats();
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

	public static boolean leftControl() {
		return leftControl;
	}

	public static boolean rightControl() {
		return rightControl;
	}

	public static int gas() {
		return gas;
	}

	public static int blades() {
		return blades;
	}

	public static int capacity() {
		return capacity;
	}
}
