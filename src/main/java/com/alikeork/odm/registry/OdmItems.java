package com.alikeork.odm.registry;

import com.alikeork.odm.OdmMod;
import com.alikeork.odm.accessory.OdmSlots;
import com.alikeork.odm.item.AccessoryItem;
import com.alikeork.odm.item.BladeItem;
import com.alikeork.odm.item.GasCanisterItem;
import com.alikeork.odm.item.GasRules;
import com.alikeork.odm.item.HandPumpItem;
import com.alikeork.odm.item.HandleItem;
import com.alikeork.odm.item.OdmGearItem;
import com.alikeork.odm.item.OdmToolMaterials;
import com.tterrag.registrate.util.entry.ItemEntry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.SwordItem;
import top.theillusivec4.curios.api.CuriosTags;

public final class OdmItems {
	private OdmItems() {
	}

	public static final ItemEntry<AccessoryItem> CHEST_HARNESS = OdmMod.REGISTRATE
		.item("chest_harness", AccessoryItem::new)
		.properties(p -> p.stacksTo(1))
		.tag(CuriosTags.createItemTag(OdmSlots.BELT_CHEST))
		.model((ctx, prov) -> prov.generated(ctx))
		.lang("Chest Harness")
		.register();

	public static final ItemEntry<AccessoryItem> WAIST_BELT = OdmMod.REGISTRATE
		.item("waist_belt", AccessoryItem::new)
		.properties(p -> p.stacksTo(1))
		.tag(CuriosTags.createItemTag(OdmSlots.BELT_WAIST))
		.model((ctx, prov) -> prov.generated(ctx))
		.lang("Waist Belt")
		.register();

	public static final ItemEntry<AccessoryItem> LEG_STRAPS = OdmMod.REGISTRATE
		.item("leg_straps", AccessoryItem::new)
		.properties(p -> p.stacksTo(1))
		.tag(CuriosTags.createItemTag(OdmSlots.BELT_LEGS))
		.model((ctx, prov) -> prov.generated(ctx))
		.lang("Leg Straps")
		.register();

	public static final ItemEntry<OdmGearItem> GEAR = OdmMod.REGISTRATE
		.item("gear", OdmGearItem::new)
		.properties(p -> p.stacksTo(1))
		.tag(CuriosTags.createItemTag(OdmSlots.GEAR))
		.model((ctx, prov) -> prov.generated(ctx))
		.lang("ODM Gear")
		.register();

	public static final ResourceLocation DRAWN = ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "drawn");

	public static final ItemEntry<HandleItem> LEFT_HANDLE = OdmMod.REGISTRATE
		.item("left_handle", HandleItem::new)
		.properties(p -> p.stacksTo(1))
		.model((ctx, prov) -> prov.handheld(ctx).override().predicate(DRAWN, 1)
			.model(prov.withExistingParent("item/left_handle_drawn", "item/handheld")
				.texture("layer0", "odm:item/left_handle_drawn")))
		.lang("Left Handle")
		.register();

	public static final ItemEntry<HandleItem> RIGHT_HANDLE = OdmMod.REGISTRATE
		.item("right_handle", HandleItem::new)
		.properties(p -> p.stacksTo(1))
		.model((ctx, prov) -> prov.handheld(ctx).override().predicate(DRAWN, 1)
			.model(prov.withExistingParent("item/right_handle_drawn", "item/handheld")
				.texture("layer0", "odm:item/right_handle_drawn")))
		.lang("Right Handle")
		.register();

	public static final ItemEntry<GasCanisterItem> GAS_CANISTER = OdmMod.REGISTRATE
		.item("gas_canister", GasCanisterItem::new)
		.properties(p -> p.stacksTo(1)
			.component(OdmDataComponents.GAS, 0))
		.tag(CuriosTags.createItemTag(OdmSlots.GAS))
		.model((ctx, prov) -> prov.generated(ctx))
		.lang("Gas Canister")
		.register();

	public static final ItemEntry<HandPumpItem> HAND_PUMP = OdmMod.REGISTRATE
		.item("hand_pump", HandPumpItem::new)
		.properties(p -> p.durability(GasRules.PUMP_DURABILITY))
		.model((ctx, prov) -> prov.generated(ctx))
		.lang("Hand Pump")
		.register();

	public static final ItemEntry<BladeItem> BLADE = OdmMod.REGISTRATE
		.item("blade", BladeItem::new)
		.properties(p -> p.attributes(SwordItem.createAttributes(OdmToolMaterials.BLADE, 3.0F, -2.4F)))
		.model((ctx, prov) -> prov.handheld(ctx))
		.lang("ODM Blade")
		.register();

	public static void register() {
		// Forces class initialization so Registrate builders run.
	}
}
