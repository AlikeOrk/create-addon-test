package com.alikeork.odm.combat;

import com.alikeork.odm.accessory.OdmEquipment;
import com.alikeork.odm.infrastructure.OdmConfig;
import com.alikeork.odm.movement.OdmMovementState;
import com.alikeork.odm.registry.OdmSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Server-side blade sweep while the blades key is held with a full set. Damage needs sufficient
 * airborne speed; at an even higher speed the blades also break blocks along their path.
 */
public final class BladeCombatHandler {
	private static final int MAX_BLOCKS_PER_TICK = 8;

	private BladeCombatHandler() {
	}

	public static void tick(ServerPlayer player) {
		OdmMovementState state = OdmMovementState.get(player);
		if (player.isSpectator() || !player.isAlive() || !OdmEquipment.hasFullSet(player)) {
			state.setBladeSoundPlayed(false);
			return;
		}
		if (!state.isBladesHeld() || OdmEquipment.findFirstBlade(player).isEmpty()) {
			state.setBladeSoundPlayed(false);
			return;
		}
		if (!state.isBladeSoundPlayed()) {
			state.setBladeSoundPlayed(true);
			OdmSounds.playInFront(player.level(), player, OdmSounds.DRAW.get(), 0.55F, 1.0F);
		}

		double speedSqr = state.getTrackedSpeedSqr();
		boolean onGround = player.onGround();
		if (!BladeRules.isFastEnough(onGround, speedSqr, OdmConfig.BLADE_MIN_ATTACK_SPEED.get()))
			return;

		ServerLevel level = player.serverLevel();
		Vec3 look = player.getViewVector(1.0F);
		Vec3 origin = player.position().add(0.0, player.getBbHeight() * 0.5, 0.0);
		double reach = OdmConfig.BLADE_REACH.get();
		Vec3 end = origin.add(look.x * reach, look.y * reach, look.z * reach);
		double hitMargin = OdmConfig.BLADE_HIT_MARGIN.get();
		double searchMargin = OdmConfig.BLADE_SEARCH_MARGIN.get();

		AABB search = new AABB(origin, end).inflate(Math.max(hitMargin, searchMargin));
		for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, search,
			entity -> canTarget(player, entity))) {
			if (!target.isAlive() || !state.isBladeReady(target.getId(), player.tickCount))
				continue;

			AABB box = target.getBoundingBox().inflate(hitMargin);
			boolean touching = box.contains(origin) || box.clip(origin, end).isPresent();
			if (!touching)
				continue;

			ItemStack blade = OdmEquipment.findFirstBlade(player);
			if (blade.isEmpty())
				return;

			float damage = (float) (double) OdmConfig.BLADE_DAMAGE.get();
			if (target.hurt(player.damageSources().playerAttack(player), damage)) {
				state.setBladeCooldown(target.getId(),
					player.tickCount + OdmConfig.BLADE_COOLDOWN_TICKS.get());
				damageBlade(player, blade);
			}
		}

		if (player.mayBuild()
			&& BladeRules.isFastEnough(onGround, speedSqr, OdmConfig.BLADE_BLOCK_BREAK_SPEED.get()))
			breakBlocks(player, level, origin, end, onGround, speedSqr);
	}

	private static void breakBlocks(ServerPlayer player, ServerLevel level, Vec3 origin, Vec3 end,
		boolean onGround, double speedSqr) {
		double minSpeed = OdmConfig.BLADE_BLOCK_BREAK_SPEED.get();
		double maxHardness = OdmConfig.BLADE_BREAK_MAX_HARDNESS.get();
		AABB sweep = new AABB(origin, end).inflate(0.2);
		int minX = Mth.floor(sweep.minX);
		int minY = Mth.floor(sweep.minY);
		int minZ = Mth.floor(sweep.minZ);
		int maxX = Mth.floor(sweep.maxX);
		int maxY = Mth.floor(sweep.maxY);
		int maxZ = Mth.floor(sweep.maxZ);
		int broken = 0;

		for (BlockPos pos : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ)) {
			BlockState blockState = level.getBlockState(pos);
			if (blockState.isAir())
				continue;
			float destroySpeed = blockState.getDestroySpeed(level, pos);
			if (!BladeRules.canBreakBlock(onGround, speedSqr, minSpeed, destroySpeed, maxHardness))
				continue;
			AABB box = new AABB(pos).inflate(0.2);
			if (!box.contains(origin) && box.clip(origin, end).isEmpty())
				continue;

			ItemStack blade = OdmEquipment.findFirstBlade(player);
			if (blade.isEmpty())
				return;
			if (player.gameMode.destroyBlock(pos)) {
				damageBlade(player, blade);
				if (++broken >= MAX_BLOCKS_PER_TICK)
					return;
			}
		}
	}

	private static boolean canTarget(ServerPlayer player, LivingEntity entity) {
		if (entity == player || !entity.isAlive() || entity.isSpectator())
			return false;
		if (entity instanceof Player target) {
			if (!OdmConfig.PVP_ENABLED.get())
				return false;
			if (target.isCreative() || target.isSpectator())
				return false;
		}
		return true;
	}

	private static void damageBlade(ServerPlayer player, ItemStack blade) {
		if (!player.isCreative() || OdmConfig.CREATIVE_CONSUMES_RESOURCES.get()) {
			if (player.isCreative()) {
				// ItemStack#hurtAndBreak skips creative players, so apply the configured durability manually.
				int nextDamage = blade.getDamageValue() + 1;
				if (nextDamage >= blade.getMaxDamage()) {
					blade.shrink(1);
					if (!blade.isEmpty())
						blade.setDamageValue(0);
				} else {
					blade.setDamageValue(nextDamage);
				}
			} else {
				blade.hurtAndBreak(1, player.serverLevel(), player, item -> {
				});
				// A stack of blades breaks one blade at a time; the remaining blades stay undamaged.
				if (!blade.isEmpty() && blade.getDamageValue() >= blade.getMaxDamage())
					blade.setDamageValue(0);
			}
		}
	}
}
