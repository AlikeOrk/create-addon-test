package com.alikeork.odm.infrastructure.data;

import java.util.concurrent.CompletableFuture;

import com.alikeork.odm.OdmMod;
import com.alikeork.odm.accessory.OdmSlots;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import top.theillusivec4.curios.api.CuriosDataProvider;

public final class OdmCuriosDataProvider extends CuriosDataProvider {
	public OdmCuriosDataProvider(PackOutput output, ExistingFileHelper fileHelper,
		CompletableFuture<HolderLookup.Provider> registries) {
		super(OdmMod.ID, output, fileHelper, registries);
	}

	@Override
	public void generate(HolderLookup.Provider registries, ExistingFileHelper fileHelper) {
		createSlot(OdmSlots.BELT_CHEST)
			.order(140)
			.size(1)
			.icon(curios("slot/empty_body_slot"))
			.addValidator(curios("tag"));
		createSlot(OdmSlots.BELT_WAIST)
			.order(150)
			.size(1)
			.icon(curios("slot/empty_belt_slot"))
			.addValidator(curios("tag"));
		createSlot(OdmSlots.BELT_LEGS)
			.order(160)
			.size(1)
			.icon(curios("slot/empty_curio_slot"))
			.addValidator(curios("tag"));
		createSlot(OdmSlots.GEAR)
			.order(170)
			.size(1)
			.icon(curios("slot/empty_back_slot"))
			.addValidator(curios("tag"));
		createSlot(OdmSlots.GAS)
			.order(180)
			.size(1)
			.icon(curios("slot/empty_charm_slot"))
			.addValidator(curios("tag"));

		createEntities("players")
			.addPlayer()
			.addSlots(OdmSlots.BELT_CHEST, OdmSlots.BELT_WAIST, OdmSlots.BELT_LEGS, OdmSlots.GEAR, OdmSlots.GAS);
	}

	private static ResourceLocation curios(String path) {
		return ResourceLocation.fromNamespaceAndPath("curios", path);
	}
}
