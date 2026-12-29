package com.alikeork.odm.infrastructure.data;

import java.util.concurrent.CompletableFuture;

import com.alikeork.odm.OdmLang;
import com.alikeork.odm.OdmMod;
import com.alikeork.odm.accessory.OdmSlots;
import com.tterrag.registrate.providers.ProviderType;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class OdmDatagen {
	private OdmDatagen() {
	}

	public static void addRegistrateData() {
		OdmMod.REGISTRATE.addDataGenerator(ProviderType.LANG, provider -> {
			provider.add(OdmLang.TOOLTIP_GAS, "Gas: %s / %s");
			provider.add(OdmLang.TOOLTIP_HAND_PUMP,
				"Hold right-click to refill a canister (+250 gas)");
			provider.add(OdmLang.TOOLTIP_BLADE, "Heavy ODM blade: %s damage, %s uses");
			provider.add(OdmLang.HUD_STATUS, "ODM: %s | Gas: %s/%s | Blades: %s | Hooks: L %s, R %s");
			provider.add(OdmLang.HUD_SET_READY, "set ready");
			provider.add(OdmLang.HUD_SET_MISSING, "set incomplete");
			provider.add(OdmLang.HUD_HOOK_ON, "on");
			provider.add(OdmLang.HUD_HOOK_OFF, "off");
			provider.add(OdmLang.KEY_CATEGORY, "ODM Gear");
			provider.add(OdmLang.KEY_BOOST_FORWARD, "Forward boost (hold)");
			provider.add(OdmLang.KEY_BOOST_LEFT, "Left boost (hold)");
			provider.add(OdmLang.KEY_BOOST_RIGHT, "Right boost (hold)");
			provider.add(OdmLang.KEY_REEL, "Reel in (hold)");
			provider.add(OdmLang.KEY_BLADES, "Blades (hold)");
			provider.add(OdmLang.KEY_RELEASE_ALL, "Release all hooks");
			provider.add(OdmLang.curioSlotKey(OdmSlots.BELT_CHEST), "Chest Harness");
			provider.add(OdmLang.curioSlotKey(OdmSlots.BELT_WAIST), "Waist Belt");
			provider.add(OdmLang.curioSlotKey(OdmSlots.BELT_LEGS), "Leg Straps");
			provider.add(OdmLang.curioSlotKey(OdmSlots.GEAR), "ODM Gear");
			provider.add(OdmLang.curioSlotKey(OdmSlots.GAS), "Gas Canister");
		});
	}

	public static void gatherData(GatherDataEvent event) {
		if (!event.getMods().contains(OdmMod.ID))
			return;

		DataGenerator generator = event.getGenerator();
		PackOutput output = generator.getPackOutput();
		CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
		ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

		if (event.includeServer()) {
			generator.addProvider(true,
				new OdmCuriosDataProvider(output, existingFileHelper, lookupProvider));
			generator.addProvider(true, new OdmRecipeProvider(output, lookupProvider));

			OdmPressingRecipeGen pressing = new OdmPressingRecipeGen(output, lookupProvider);
			generator.addProvider(true, new DataProvider() {
				@Override
				public String getName() {
					return "ODM processing recipes";
				}

				@Override
				public CompletableFuture<?> run(CachedOutput cache) {
					return pressing.run(cache);
				}
			});
		}

		if (event.includeClient())
			generator.addProvider(true, new OdmRuLangProvider(output));
	}
}
