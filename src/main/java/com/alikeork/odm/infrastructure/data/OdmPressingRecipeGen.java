package com.alikeork.odm.infrastructure.data;

import java.util.concurrent.CompletableFuture;

import com.alikeork.odm.OdmMod;
import com.alikeork.odm.registry.OdmItems;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.PressingRecipeGen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;

public final class OdmPressingRecipeGen extends PressingRecipeGen {
	public OdmPressingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries, OdmMod.ID);
		create("blades", b -> b.require(AllItems.IRON_SHEET.get())
			.output(OdmItems.BLADE.get(), 4));
	}
}
