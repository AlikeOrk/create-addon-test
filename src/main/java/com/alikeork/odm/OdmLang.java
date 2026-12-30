package com.alikeork.odm;

public final class OdmLang {
	public static final String TOOLTIP_GAS = "tooltip.odm.gas";
	public static final String TOOLTIP_HAND_PUMP = "tooltip.odm.hand_pump";
	public static final String TOOLTIP_BLADE = "tooltip.odm.blade";
	public static final String SUBTITLE_LAUNCH = "subtitles.odm.launch";
	public static final String SUBTITLE_BOOST = "subtitles.odm.boost";
	public static final String SUBTITLE_DRAW = "subtitles.odm.draw";
	public static final String SUBTITLE_PUMP = "subtitles.odm.pump";
	public static final String SUBTITLE_REEL = "subtitles.odm.reel";

	public static final String KEY_CATEGORY = "key.categories.odm";
	public static final String KEY_BOOST_FORWARD = "key.odm.boost_forward";
	public static final String KEY_BOOST_LEFT = "key.odm.boost_left";
	public static final String KEY_BOOST_RIGHT = "key.odm.boost_right";
	public static final String KEY_REEL = "key.odm.reel";
	public static final String KEY_BLADES = "key.odm.blades";
	public static final String KEY_PAYOUT = "key.odm.payout";
	public static final String KEY_RELEASE_ALL = "key.odm.release_all";
	public static final String KEY_DEBUG_MENU = "key.odm.debug_menu";

	public static final String DEBUG_TITLE = "gui.odm.debug.title";
	public static final String DEBUG_HINT = "gui.odm.debug.hint";
	public static final String DEBUG_TAB_HOOKS = "gui.odm.debug.tab.hooks";
	public static final String DEBUG_TAB_MOVEMENT = "gui.odm.debug.tab.movement";
	public static final String DEBUG_TAB_GAS = "gui.odm.debug.tab.gas";
	public static final String DEBUG_TAB_BLADES = "gui.odm.debug.tab.blades";
	public static final String DEBUG_TAB_GENERAL = "gui.odm.debug.tab.general";
	public static final String DEBUG_ON = "gui.odm.debug.on";
	public static final String DEBUG_OFF = "gui.odm.debug.off";

	private OdmLang() {
	}

	public static String curioSlotKey(String slot) {
		return "curios.identifier." + slot;
	}

	public static String configOptionKey(String path) {
		return "config.odm." + path;
	}
}
