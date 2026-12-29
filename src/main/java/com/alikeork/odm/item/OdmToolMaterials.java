package com.alikeork.odm.item;

import com.simibubi.create.AllItems;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

public final class OdmToolMaterials {
	public static final int BLADE_USES = 10;
	public static final float BLADE_ATTACK_DAMAGE_BONUS = 8.0F;
	/** 1 (bare hand) + 3 (SwordItem base) + tier bonus. */
	public static final int BLADE_TOTAL_DAMAGE = (int) (1.0F + 3.0F + BLADE_ATTACK_DAMAGE_BONUS);

	public static final Tier BLADE = new Tier() {
		@Override
		public int getUses() {
			return BLADE_USES;
		}

		@Override
		public float getSpeed() {
			return 6.0F;
		}

		@Override
		public float getAttackDamageBonus() {
			return BLADE_ATTACK_DAMAGE_BONUS;
		}

		@Override
		public TagKey<Block> getIncorrectBlocksForDrops() {
			return BlockTags.INCORRECT_FOR_IRON_TOOL;
		}

		@Override
		public int getEnchantmentValue() {
			return 14;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return Ingredient.of(AllItems.IRON_SHEET.get());
		}
	};

	private OdmToolMaterials() {
	}
}
