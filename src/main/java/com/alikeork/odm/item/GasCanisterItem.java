package com.alikeork.odm.item;

import java.util.List;

import com.alikeork.odm.OdmLang;
import com.alikeork.odm.movement.OdmClientBridge;
import com.alikeork.odm.registry.OdmDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class GasCanisterItem extends Item implements ICurioItem {
	public GasCanisterItem(Properties properties) {
		super(properties);
	}

	public static int getGas(ItemStack stack) {
		return Math.max(0, Math.min(GasRules.MAX_CAPACITY, stack.getOrDefault(OdmDataComponents.GAS, 0)));
	}

	public static void setGas(ItemStack stack, int gas, int capacity) {
		stack.set(OdmDataComponents.GAS, GasRules.clamp(gas, capacity));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents,
		TooltipFlag tooltipFlag) {
		super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
		int capacity = OdmClientBridge.gasCapacity();
		tooltipComponents.add(Component.translatable(OdmLang.TOOLTIP_GAS,
			GasRules.clamp(getGas(stack), capacity), capacity).withStyle(ChatFormatting.GRAY));
	}
}
