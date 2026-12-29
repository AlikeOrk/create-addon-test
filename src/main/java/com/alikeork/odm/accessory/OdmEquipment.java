package com.alikeork.odm.accessory;

import com.alikeork.odm.item.GasCanisterItem;
import com.alikeork.odm.registry.OdmItems;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Reads the ODM loadout: harness pieces from Curios slots, handles from hands and blades from the inventory.
 */
public final class OdmEquipment {
	private OdmEquipment() {
	}

	public static ItemStack getCurioStack(Player player, String slot) {
		return CuriosApi.getCuriosInventory(player)
			.flatMap(inventory -> inventory.getStacksHandler(slot))
			.map(handler -> handler.getStacks().getStackInSlot(0))
			.orElse(ItemStack.EMPTY);
	}

	private static boolean wearing(Player player, String slot, Item item) {
		return getCurioStack(player, slot).is(item);
	}

	public static boolean isGasCanister(ItemStack stack) {
		return stack.is(OdmItems.GAS_CANISTER.get());
	}

	public static ItemStack getGasCanister(Player player) {
		ItemStack stack = getCurioStack(player, OdmSlots.GAS);
		return isGasCanister(stack) ? stack : ItemStack.EMPTY;
	}

	public static boolean hasChestHarness(Player player) {
		return wearing(player, OdmSlots.BELT_CHEST, OdmItems.CHEST_HARNESS.get());
	}

	public static boolean hasWaistBelt(Player player) {
		return wearing(player, OdmSlots.BELT_WAIST, OdmItems.WAIST_BELT.get());
	}

	public static boolean hasLegStraps(Player player) {
		return wearing(player, OdmSlots.BELT_LEGS, OdmItems.LEG_STRAPS.get());
	}

	public static boolean hasGear(Player player) {
		return wearing(player, OdmSlots.GEAR, OdmItems.GEAR.get());
	}

	public static boolean hasLeftHandle(Player player) {
		return player.getOffhandItem().is(OdmItems.LEFT_HANDLE.get());
	}

	public static boolean hasRightHandle(Player player) {
		return player.getMainHandItem().is(OdmItems.RIGHT_HANDLE.get());
	}

	public static boolean hasFullSet(Player player) {
		return hasChestHarness(player)
			&& hasWaistBelt(player)
			&& hasLegStraps(player)
			&& hasGear(player)
			&& hasLeftHandle(player)
			&& hasRightHandle(player);
	}

	public static boolean hasAnyEquipment(Player player) {
		return hasChestHarness(player)
			|| hasWaistBelt(player)
			|| hasLegStraps(player)
			|| hasGear(player)
			|| hasLeftHandle(player)
			|| hasRightHandle(player);
	}

	public static int getStoredGas(Player player) {
		ItemStack canister = getGasCanister(player);
		return canister.isEmpty() ? 0 : GasCanisterItem.getGas(canister);
	}

	public static int countBlades(Player player) {
		int count = 0;
		for (ItemStack stack : player.getInventory().items) {
			if (stack.is(OdmItems.BLADE.get()))
				count += stack.getCount();
		}
		for (ItemStack stack : player.getInventory().offhand) {
			if (stack.is(OdmItems.BLADE.get()))
				count += stack.getCount();
		}
		return count;
	}

	/**
	 * Returns the first non-empty blade stack in the inventory, or an empty stack if none.
	 */
	public static ItemStack findFirstBlade(Player player) {
		for (ItemStack stack : player.getInventory().items) {
			if (!stack.isEmpty() && stack.is(OdmItems.BLADE.get()))
				return stack;
		}
		for (ItemStack stack : player.getInventory().offhand) {
			if (!stack.isEmpty() && stack.is(OdmItems.BLADE.get()))
				return stack;
		}
		return ItemStack.EMPTY;
	}
}
