package com.alikeork.odm;

public final class OdmLang {
	public static final String TOOLTIP_GAS = "tooltip.odm.gas";
	public static final String TOOLTIP_HAND_PUMP = "tooltip.odm.hand_pump";
	public static final String TOOLTIP_BLADE = "tooltip.odm.blade";
	public static final String HUD_STATUS = "hud.odm.status";
	public static final String HUD_SET_READY = "hud.odm.set_ready";
	public static final String HUD_SET_MISSING = "hud.odm.set_missing";
	public static final String HUD_HOOK_ON = "hud.odm.hook_on";
	public static final String HUD_HOOK_OFF = "hud.odm.hook_off";

	public static final String KEY_CATEGORY = "key.categories.odm";
	public static final String KEY_BOOST_FORWARD = "key.odm.boost_forward";
	public static final String KEY_BOOST_LEFT = "key.odm.boost_left";
	public static final String KEY_BOOST_RIGHT = "key.odm.boost_right";
	public static final String KEY_REEL = "key.odm.reel";
	public static final String KEY_BLADES = "key.odm.blades";
	public static final String KEY_RELEASE_ALL = "key.odm.release_all";

	private OdmLang() {
	}

	public static String curioSlotKey(String slot) {
		return "curios.identifier." + slot;
	}
}
