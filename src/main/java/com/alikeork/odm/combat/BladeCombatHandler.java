package com.alikeork.odm.combat;

import com.alikeork.odm.accessory.OdmEquipment;
import com.alikeork.odm.infrastructure.OdmConfig;
import com.alikeork.odm.movement.OdmMovementState;
import com.alikeork.odm.registry.OdmSounds;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Server-side blade sweep while the blades key is held with a full set. Hits living targets in front of
 * the player with a per-target cooldown and consumes blade durability for each successful hit.
 */
public final class BladeCombatHandler {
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
			player.level().playSound(null, player.getX(), player.getY() + 1.0, player.getZ(), OdmSounds.DRAW.get(),
				SoundSource.PLAYERS, 0.55F, 1.0F);
		}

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
				break;

			float damage = (float) (double) OdmConfig.BLADE_DAMAGE.get();
			if (target.hurt(player.damageSources().playerAttack(player), damage)) {
				state.setBladeCooldown(target.getId(),
					player.tickCount + OdmConfig.BLADE_COOLDOWN_TICKS.get());
				damageBlade(player, blade);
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
