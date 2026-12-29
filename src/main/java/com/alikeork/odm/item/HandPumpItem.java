package com.alikeork.odm.item;

import java.util.List;

import com.alikeork.odm.OdmLang;
import com.alikeork.odm.accessory.OdmEquipment;
import com.alikeork.odm.infrastructure.OdmConfig;
import com.alikeork.odm.movement.OdmClientBridge;
import com.alikeork.odm.registry.OdmSounds;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class HandPumpItem extends Item {
	public HandPumpItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack pump = player.getItemInHand(hand);
		if (!canPump(player, hand))
			return InteractionResultHolder.fail(pump);

		player.startUsingItem(hand);
		return InteractionResultHolder.sidedSuccess(pump, level.isClientSide);
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return GasRules.PUMP_DURATION_TICKS;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!(entity instanceof Player player))
			return stack;

		InteractionHand hand = entity.getUsedItemHand();
		ItemStack canister = findTarget(player, hand);
		if (canister.isEmpty())
			return stack;

		if (!level.isClientSide) {
			int capacity = OdmConfig.GAS_CAPACITY.get();
			int gas = GasCanisterItem.getGas(canister);
			if (!GasRules.canPump(gas, capacity))
				return stack;

			GasCanisterItem.setGas(canister, GasRules.pump(gas, capacity, OdmConfig.PUMP_PER_USE.get()), capacity);
			stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
			level.playSound(null, player.getX(), player.getY(), player.getZ(), OdmSounds.PUMP.get(),
				SoundSource.PLAYERS, 0.7F, 1.0F);
		}
		return stack;
	}

	public static boolean canPump(Player player, InteractionHand hand) {
		ItemStack target = findTarget(player, hand);
		if (target.isEmpty())
			return false;
		int capacity = player.level().isClientSide ? OdmClientBridge.gasCapacity() : OdmConfig.GAS_CAPACITY.get();
		return GasRules.canPump(GasCanisterItem.getGas(target), capacity);
	}

	/**
	 * Resolves the canister to refuel: the one in the Curios gas slot, otherwise the one in the other hand.
	 */
	public static ItemStack findTarget(Player player, InteractionHand hand) {
		ItemStack slotted = OdmEquipment.getGasCanister(player);
		if (!slotted.isEmpty())
			return slotted;

		InteractionHand otherHand =
			hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		ItemStack other = player.getItemInHand(otherHand);
		return OdmEquipment.isGasCanister(other) ? other : ItemStack.EMPTY;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents,
		TooltipFlag tooltipFlag) {
		super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
		tooltipComponents.add(Component.translatable(OdmLang.TOOLTIP_HAND_PUMP, OdmClientBridge.pumpPerUse())
			.withStyle(ChatFormatting.GRAY));
	}
}
