package com.alikeork.odm;

import org.slf4j.Logger;

import com.alikeork.odm.client.OdmClientSetup;
import com.alikeork.odm.infrastructure.OdmConfig;
import com.alikeork.odm.infrastructure.OdmPlayerEvents;
import com.alikeork.odm.infrastructure.data.OdmDatagen;
import com.alikeork.odm.movement.network.OdmPayloads;
import com.alikeork.odm.registry.OdmAttachments;
import com.alikeork.odm.registry.OdmCreativeTabs;
import com.alikeork.odm.registry.OdmDataComponents;
import com.alikeork.odm.registry.OdmItems;
import com.alikeork.odm.registry.OdmSounds;
import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

@Mod(OdmMod.ID)
public class OdmMod {
	public static final String ID = "odm";
	public static final String NAME = "ODM Gear";
	public static final Logger LOGGER = LogUtils.getLogger();

	public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(ID);

	public OdmMod(IEventBus modEventBus, ModContainer modContainer) {
		REGISTRATE.registerEventListeners(modEventBus);
		OdmDataComponents.register(modEventBus);
		OdmSounds.register(modEventBus);
		OdmAttachments.register(modEventBus);
		OdmCreativeTabs.register();
		OdmItems.register();
		OdmConfig.register(modContainer);
		OdmDatagen.addRegistrateData();
		modEventBus.addListener(OdmDatagen::gatherData);
		modEventBus.addListener(OdmPayloads::register);

		NeoForge.EVENT_BUS.addListener(OdmPlayerEvents::onPlayerTick);
		NeoForge.EVENT_BUS.addListener(OdmPlayerEvents::onLivingFall);
		NeoForge.EVENT_BUS.addListener(OdmPlayerEvents::onLivingDeath);
		NeoForge.EVENT_BUS.addListener(OdmPlayerEvents::onPlayerLoggedIn);
		NeoForge.EVENT_BUS.addListener(OdmPlayerEvents::onPlayerLoggedOut);
		NeoForge.EVENT_BUS.addListener(OdmPlayerEvents::onPlayerRespawn);
		NeoForge.EVENT_BUS.addListener(OdmPlayerEvents::onPlayerChangedDimension);
		NeoForge.EVENT_BUS.addListener(OdmPlayerEvents::onStartTracking);

		if (FMLEnvironment.dist == Dist.CLIENT)
			OdmClientSetup.init(modEventBus);

		LOGGER.info("{} initializing", NAME);
	}

	public static CreateRegistrate registrate() {
		return REGISTRATE;
	}
}
