package com.alikeork.odm.infrastructure.gametest;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.alikeork.odm.OdmMod;
import com.alikeork.odm.infrastructure.OdmConfig;
import com.alikeork.odm.infrastructure.OdmConfigSync;
import com.alikeork.odm.infrastructure.network.OdmConfigSnapshotPayload;
import com.alikeork.odm.item.GasCanisterItem;
import com.alikeork.odm.registry.OdmAttachments;
import com.alikeork.odm.registry.OdmDataComponents;
import com.alikeork.odm.registry.OdmItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@GameTestHolder(OdmMod.ID)
@PrefixGameTestTemplate(false)
public final class OdmGameTests {
	private static final Map<String, Item> SHAPED_RECIPES = Map.of(
		"chest_harness", OdmItems.CHEST_HARNESS.get(),
		"waist_belt", OdmItems.WAIST_BELT.get(),
		"leg_straps", OdmItems.LEG_STRAPS.get(),
		"right_handle", OdmItems.RIGHT_HANDLE.get(),
		"left_handle", OdmItems.LEFT_HANDLE.get(),
		"gear", OdmItems.GEAR.get(),
		"gas_canister", OdmItems.GAS_CANISTER.get(),
		"hand_pump", OdmItems.HAND_PUMP.get());

	private OdmGameTests() {
	}

	@GameTest(template = "empty", templateNamespace = OdmMod.ID)
	public static void itemsSoundsAndRegistriesAreRegistered(GameTestHelper helper) {
		checkRegistered("item", OdmItems.CHEST_HARNESS.get(), "chest_harness");
		checkRegistered("item", OdmItems.WAIST_BELT.get(), "waist_belt");
		checkRegistered("item", OdmItems.LEG_STRAPS.get(), "leg_straps");
		checkRegistered("item", OdmItems.GEAR.get(), "gear");
		checkRegistered("item", OdmItems.LEFT_HANDLE.get(), "left_handle");
		checkRegistered("item", OdmItems.RIGHT_HANDLE.get(), "right_handle");
		checkRegistered("item", OdmItems.GAS_CANISTER.get(), "gas_canister");
		checkRegistered("item", OdmItems.HAND_PUMP.get(), "hand_pump");
		checkRegistered("item", OdmItems.BLADE.get(), "blade");
		for (String sound : new String[] {"launch", "boost", "draw", "pump", "reel"}) {
			if (!BuiltInRegistries.SOUND_EVENT.containsKey(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, sound)))
				throw new AssertionError("Missing sound event: " + sound);
		}
		if (!BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "gas")))
			throw new AssertionError("Missing gas data component");
		if (!NeoForgeRegistries.ATTACHMENT_TYPES.containsKey(
			ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "movement_state")))
			throw new AssertionError("Missing movement state attachment");
		if (OdmDataComponents.GAS == null || OdmAttachments.MOVEMENT_STATE == null)
			throw new AssertionError("Missing deferred registry holders");
		helper.succeed();
	}

	@GameTest(template = "empty", templateNamespace = OdmMod.ID)
	public static void recipesAreLoadedWithExpectedResults(GameTestHelper helper) {
		RecipeManager recipes = helper.getLevel().getRecipeManager();
		HolderLookup.Provider registries = helper.getLevel().registryAccess();
		for (Map.Entry<String, Item> entry : SHAPED_RECIPES.entrySet())
			checkRecipe(recipes, registries, entry.getKey(), entry.getValue(), 1);
		checkRecipe(recipes, registries, "pressing/blades", OdmItems.BLADE.get(), 4);
		helper.succeed();
	}

	@GameTest(template = "empty", templateNamespace = OdmMod.ID)
	public static void gasComponentClampsAndCopies(GameTestHelper helper) {
		ItemStack stack = new ItemStack(OdmItems.GAS_CANISTER.get());
		if (GasCanisterItem.getGas(stack) != 0)
			throw new AssertionError("Fresh canister should be empty");
		GasCanisterItem.setGas(stack, 250, 1000);
		if (GasCanisterItem.getGas(stack) != 250)
			throw new AssertionError("Gas value was not stored");
		GasCanisterItem.setGas(stack, 1500, 1000);
		if (GasCanisterItem.getGas(stack) != 1000)
			throw new AssertionError("Gas was not clamped to capacity");
		GasCanisterItem.setGas(stack, -5, 1000);
		if (GasCanisterItem.getGas(stack) != 0)
			throw new AssertionError("Negative gas was not clamped to zero");
		GasCanisterItem.setGas(stack, 750, 1000);
		ItemStack copy = stack.copy();
		if (copy.getOrDefault(OdmDataComponents.GAS, -1) != 750)
			throw new AssertionError("Gas component was not copied with the stack");
		helper.succeed();
	}

	@GameTest(template = "empty", templateNamespace = OdmMod.ID)
	public static void configOptionsCoverEveryValueAndClamp(GameTestHelper helper) {
		if (OdmConfig.OPTIONS.size() != 27)
			throw new AssertionError("Expected 27 config options, got " + OdmConfig.OPTIONS.size());
		Set<String> paths = new HashSet<>();
		for (OdmConfig.Option option : OdmConfig.OPTIONS) {
			if (!paths.add(option.path()))
				throw new AssertionError("Duplicate config option path: " + option.path());
			if (option.min() > option.max())
				throw new AssertionError("Invalid range for " + option.path());
			if (option.defaultValue() < option.min() || option.defaultValue() > option.max())
				throw new AssertionError("Default out of range for " + option.path());
			if (option.normalizeNumber(option.max() + 1000.0) != option.max())
				throw new AssertionError("Upper clamp failed for " + option.path());
			if (option.normalizeNumber(option.min() - 1000.0) != option.min())
				throw new AssertionError("Lower clamp failed for " + option.path());
			if (option.normalizeNumber(Double.NaN) != option.defaultValue())
				throw new AssertionError("Non-finite fallback failed for " + option.path());
		}
		OdmConfigSnapshotPayload snapshot = OdmConfigSync.snapshot();
		if (snapshot.values().length != OdmConfig.OPTIONS.size())
			throw new AssertionError("Snapshot size mismatch");
		for (int i = 0; i < snapshot.values().length; i++) {
			double value = snapshot.values()[i];
			OdmConfig.Option option = OdmConfig.OPTIONS.get(i);
			if (value < option.min() || value > option.max())
				throw new AssertionError("Snapshot value out of range for " + option.path());
		}
		helper.succeed();
	}

	private static void checkRegistered(String label, Item item, String path) {
		ResourceLocation id = ResourceLocation.fromNamespaceAndPath(OdmMod.ID, path);
		if (BuiltInRegistries.ITEM.get(id) != item)
			throw new AssertionError("Missing " + label + " registration: " + id);
	}

	private static void checkRecipe(RecipeManager recipes, HolderLookup.Provider registries, String path, Item expected,
		int expectedCount) {
		ResourceLocation id = ResourceLocation.fromNamespaceAndPath(OdmMod.ID, path);
		RecipeHolder<?> holder = recipes.byKey(id).orElse(null);
		if (holder == null)
			throw new AssertionError("Missing recipe: " + id);
		ItemStack result = holder.value().getResultItem(registries);
		if (!result.is(expected))
			throw new AssertionError("Recipe " + id + " produced " + result + " instead of " + expected);
		if (result.getCount() != expectedCount)
			throw new AssertionError("Recipe " + id + " has count " + result.getCount() + ", expected "
				+ expectedCount);
	}
}
