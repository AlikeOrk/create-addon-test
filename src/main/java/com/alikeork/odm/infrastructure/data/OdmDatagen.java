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
				"Hold right-click to refill a canister (+%s gas)");
			provider.add(OdmLang.TOOLTIP_BLADE, "Heavy ODM blade: %s damage, %s uses");
			provider.add(OdmLang.SUBTITLE_LAUNCH, "ODM hook launched");
			provider.add(OdmLang.SUBTITLE_BOOST, "ODM gas boost");
			provider.add(OdmLang.SUBTITLE_DRAW, "ODM blades drawn");
			provider.add(OdmLang.SUBTITLE_PUMP, "Hand pump");
			provider.add(OdmLang.SUBTITLE_REEL, "ODM rope reeling");
			provider.add(OdmLang.KEY_CATEGORY, "ODM Gear");
			provider.add(OdmLang.KEY_BOOST_FORWARD, "Forward boost (hold)");
			provider.add(OdmLang.KEY_BOOST_LEFT, "Left boost (hold)");
			provider.add(OdmLang.KEY_BOOST_RIGHT, "Right boost (hold)");
			provider.add(OdmLang.KEY_REEL, "Reel in (hold)");
			provider.add(OdmLang.KEY_BLADES, "Blades (hold)");
			provider.add(OdmLang.KEY_PAYOUT, "Let out rope (hold)");
			provider.add(OdmLang.KEY_RELEASE_ALL, "Release all hooks");
			provider.add(OdmLang.KEY_DEBUG_MENU, "Debug menu");
			provider.add(OdmLang.DEBUG_TITLE, "ODM debug menu");
			provider.add(OdmLang.DEBUG_HINT, "Changes apply instantly · Enter — apply value · Wheel — scroll");
			provider.add(OdmLang.DEBUG_TAB_HOOKS, "Hooks");
			provider.add(OdmLang.DEBUG_TAB_MOVEMENT, "Movement");
			provider.add(OdmLang.DEBUG_TAB_GAS, "Gas");
			provider.add(OdmLang.DEBUG_TAB_BLADES, "Blades");
			provider.add(OdmLang.DEBUG_TAB_GENERAL, "General");
			provider.add(OdmLang.DEBUG_ON, "On");
			provider.add(OdmLang.DEBUG_OFF, "Off");
			provider.add(OdmLang.configOptionKey("hooks.hookRange"), "Hook range");
			provider.add(OdmLang.configOptionKey("hooks.hookBreakDistance"), "Hook break distance");
			provider.add(OdmLang.configOptionKey("hooks.hookShotCost"), "Hook shot gas cost");
			provider.add(OdmLang.configOptionKey("movement.forwardAcceleration"), "Forward acceleration");
			provider.add(OdmLang.configOptionKey("movement.sideAcceleration"), "Side acceleration");
			provider.add(OdmLang.configOptionKey("movement.reelRetractSpeed"), "Reel retract speed");
			provider.add(OdmLang.configOptionKey("movement.ropeStiffness"), "Rope stiffness");
			provider.add(OdmLang.configOptionKey("movement.ropeMaxPull"), "Rope max pull");
			provider.add(OdmLang.configOptionKey("movement.maxSpeed"), "Max speed");
			provider.add(OdmLang.configOptionKey("movement.minRopeLength"), "Min rope length");
			provider.add(OdmLang.configOptionKey("movement.payoutSpeed"), "Payout speed");
			provider.add(OdmLang.configOptionKey("gas.capacity"), "Gas capacity");
			provider.add(OdmLang.configOptionKey("gas.pumpPerUse"), "Pump per use");
			provider.add(OdmLang.configOptionKey("gas.forwardGasPerTick"), "Forward gas/tick");
			provider.add(OdmLang.configOptionKey("gas.sideGasPerTick"), "Side gas/tick");
			provider.add(OdmLang.configOptionKey("gas.reelGasPerTick"), "Reel gas/tick");
			provider.add(OdmLang.configOptionKey("blades.bladeDamage"), "Blade damage");
			provider.add(OdmLang.configOptionKey("blades.bladeReach"), "Blade reach");
			provider.add(OdmLang.configOptionKey("blades.minAttackSpeed"), "Blade min attack speed");
			provider.add(OdmLang.configOptionKey("blades.blockBreakSpeed"), "Blade block break speed");
			provider.add(OdmLang.configOptionKey("blades.breakMaxHardness"), "Blade max block hardness");
			provider.add(OdmLang.configOptionKey("blades.hitMargin"), "Blade hit margin");
			provider.add(OdmLang.configOptionKey("blades.searchMargin"), "Blade search margin");
			provider.add(OdmLang.configOptionKey("blades.bladeCooldownTicks"), "Blade cooldown (ticks)");
			provider.add(OdmLang.configOptionKey("blades.pvpEnabled"), "Blade PvP");
			provider.add(OdmLang.configOptionKey("fallGraceTicks"), "Fall grace (ticks)");
			provider.add(OdmLang.configOptionKey("creativeConsumesResources"), "Creative consumes resources");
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
