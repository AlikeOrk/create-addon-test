package com.alikeork.odm;

import org.slf4j.Logger;

import com.alikeork.odm.infrastructure.data.OdmDatagen;
import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(OdmMod.ID)
public class OdmMod {
	public static final String ID = "odm";
	public static final String NAME = "ODM Gear";
	public static final Logger LOGGER = LogUtils.getLogger();

	public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(ID);

	public OdmMod(IEventBus modEventBus, ModContainer modContainer) {
		REGISTRATE.registerEventListeners(modEventBus);
		modEventBus.addListener(OdmDatagen::gatherData);
		LOGGER.info("{} initializing", NAME);
	}

	public static CreateRegistrate registrate() {
		return REGISTRATE;
	}
}
