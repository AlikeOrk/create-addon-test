package com.alikeork.odm.infrastructure.data;

import com.alikeork.odm.OdmMod;

import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class OdmDatagen {
	private OdmDatagen() {
	}

	public static void gatherData(GatherDataEvent event) {
		if (!event.getMods().contains(OdmMod.ID))
			return;

		// Providers for recipes, models, Curios slots, tags and languages are added in stage 2.
	}
}
