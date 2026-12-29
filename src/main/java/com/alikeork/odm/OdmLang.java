package com.alikeork.odm;

public final class OdmLang {
	public static final String TOOLTIP_GAS = "tooltip.odm.gas";
	public static final String TOOLTIP_HAND_PUMP = "tooltip.odm.hand_pump";
	public static final String TOOLTIP_BLADE = "tooltip.odm.blade";
	public static final String HUD_STATUS = "hud.odm.status";
	public static final String HUD_SET_READY = "hud.odm.set_ready";
	public static final String HUD_SET_MISSING = "hud.odm.set_missing";

	private OdmLang() {
	}

	public static String curioSlotKey(String slot) {
		return "curios.identifier." + slot;
	}
}
