package com.alikeork.odm.item;

import java.util.List;

import com.alikeork.odm.OdmLang;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;

public class BladeItem extends SwordItem {
	public static final int MAX_STACK_SIZE = 4;

	public BladeItem(Properties properties) {
		super(OdmToolMaterials.BLADE, properties);
	}

	@Override
	public int getDefaultMaxStackSize() {
		return MAX_STACK_SIZE;
	}

	@Override
	public int getMaxStackSize(ItemStack stack) {
		return MAX_STACK_SIZE;
	}

	@Override
	public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
		if (!stack.isEmpty() && stack.getDamageValue() >= stack.getMaxDamage())
			stack.setDamageValue(0);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents,
		TooltipFlag tooltipFlag) {
		super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
		tooltipComponents.add(Component.translatable(OdmLang.TOOLTIP_BLADE, OdmToolMaterials.BLADE_TOTAL_DAMAGE,
			OdmToolMaterials.BLADE_USES).withStyle(ChatFormatting.GRAY));
	}
}
