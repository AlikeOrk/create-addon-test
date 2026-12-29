package com.alikeork.odm.registry;

import com.alikeork.odm.OdmMod;

import net.minecraft.world.item.ItemStack;

public final class OdmCreativeTabs {
	private OdmCreativeTabs() {
	}

	public static void register() {
		OdmMod.REGISTRATE
			.defaultCreativeTab("odm_gear", builder -> builder.icon(() -> new ItemStack(OdmItems.GEAR.get())))
			.register();
	}
}
