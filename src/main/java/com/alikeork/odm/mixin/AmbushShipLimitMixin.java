package com.alikeork.odm.mixin;

import com.alikeork.odm.compat.ambush.AmbushShipLimiter;
import com.google.gson.JsonObject;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gates every Ambush ship record creation (encounters, natural airships, commands, invasions,
 * formations, skirmishes and toolgun placements) through the server-wide active ship cap.
 */
@Mixin(targets = "com.tiyunsol.ambush.SableShipRuntimeAdapter")
public abstract class AmbushShipLimitMixin {
	@Inject(
		method = "queueOne(Lnet/minecraft/server/level/ServerPlayer;Lcom/google/gson/JsonObject;Lnet/minecraft/world/phys/Vec3;)I",
		at = @At("HEAD"),
		cancellable = true,
		remap = false)
	private static void odm$limitActiveShips(ServerPlayer owner, JsonObject action, Vec3 precomputedAnchor,
		CallbackInfoReturnable<Integer> callback) {
		if (!AmbushShipLimiter.tryAdmitNewShip(owner))
			callback.setReturnValue(0);
	}
}
