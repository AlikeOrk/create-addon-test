package com.alikeork.odm.infrastructure.data;

import java.util.concurrent.CompletableFuture;

import com.alikeork.odm.OdmMod;
import com.alikeork.odm.registry.OdmItems;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

public final class OdmRecipeProvider extends RecipeProvider {
	public OdmRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected void buildRecipes(RecipeOutput recipeOutput) {
		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OdmItems.CHEST_HARNESS.get())
			.pattern("L L")
			.pattern("NGN")
			.pattern("L L")
			.define('L', Items.LEATHER)
			.define('N', Items.STRING)
			.define('G', Items.IRON_INGOT)
			.unlockedBy("has_leather", has(Items.LEATHER))
			.save(recipeOutput, recipeId("chest_harness"));

		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OdmItems.WAIST_BELT.get())
			.pattern("LGL")
			.pattern(" N ")
			.define('L', Items.LEATHER)
			.define('G', Items.IRON_INGOT)
			.define('N', Items.STRING)
			.unlockedBy("has_leather", has(Items.LEATHER))
			.save(recipeOutput, recipeId("waist_belt"));

		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OdmItems.LEG_STRAPS.get())
			.pattern("L L")
			.pattern("NUN")
			.pattern(" L ")
			.define('L', Items.LEATHER)
			.define('N', Items.STRING)
			.define('U', Items.IRON_NUGGET)
			.unlockedBy("has_leather", has(Items.LEATHER))
			.save(recipeOutput, recipeId("leg_straps"));

		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OdmItems.RIGHT_HANDLE.get())
			.pattern("L ")
			.pattern("HU")
			.define('L', Items.LEATHER)
			.define('H', AllBlocks.SHAFT.get())
			.define('U', Items.IRON_NUGGET)
			.unlockedBy("has_leather", has(Items.LEATHER))
			.save(recipeOutput, recipeId("right_handle"));

		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OdmItems.LEFT_HANDLE.get())
			.pattern(" L")
			.pattern("UH")
			.define('L', Items.LEATHER)
			.define('U', Items.IRON_NUGGET)
			.define('H', AllBlocks.SHAFT.get())
			.unlockedBy("has_leather", has(Items.LEATHER))
			.save(recipeOutput, recipeId("left_handle"));

		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OdmItems.GEAR.get())
			.pattern("IAI")
			.pattern("HCH")
			.pattern("L L")
			.define('I', AllItems.IRON_SHEET.get())
			.define('A', AllItems.ANDESITE_ALLOY.get())
			.define('H', AllBlocks.SHAFT.get())
			.define('C', AllBlocks.COGWHEEL.get())
			.define('L', Items.LEATHER)
			.unlockedBy("has_iron_sheet", has(AllItems.IRON_SHEET.get()))
			.save(recipeOutput, recipeId("gear"));

		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OdmItems.GAS_CANISTER.get())
			.pattern("ILI")
			.pattern(" A ")
			.define('I', AllItems.IRON_SHEET.get())
			.define('L', Items.LEATHER)
			.define('A', AllItems.ANDESITE_ALLOY.get())
			.unlockedBy("has_iron_sheet", has(AllItems.IRON_SHEET.get()))
			.save(recipeOutput, recipeId("gas_canister"));

		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OdmItems.HAND_PUMP.get())
			.pattern(" G ")
			.pattern("GHG")
			.pattern(" L ")
			.define('G', Items.IRON_INGOT)
			.define('H', AllBlocks.SHAFT.get())
			.define('L', Items.LEATHER)
			.unlockedBy("has_leather", has(Items.LEATHER))
			.save(recipeOutput, recipeId("hand_pump"));
	}

	private static ResourceLocation recipeId(String name) {
		return ResourceLocation.fromNamespaceAndPath(OdmMod.ID, name);
	}
}
