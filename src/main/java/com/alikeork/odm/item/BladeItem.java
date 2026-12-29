package com.alikeork.odm.item;

import java.util.List;

import com.alikeork.odm.OdmLang;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;

public class BladeItem extends SwordItem {
	public BladeItem(Properties properties) {
		super(OdmToolMaterials.BLADE, properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents,
		TooltipFlag tooltipFlag) {
		super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
		tooltipComponents.add(Component.translatable(OdmLang.TOOLTIP_BLADE, OdmToolMaterials.BLADE_TOTAL_DAMAGE,
			OdmToolMaterials.BLADE_USES).withStyle(ChatFormatting.GRAY));
	}
}
