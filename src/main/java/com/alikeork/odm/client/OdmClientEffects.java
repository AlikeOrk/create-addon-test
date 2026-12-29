package com.alikeork.odm.client;

import com.alikeork.odm.movement.MovementRules;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

/**
 * Client-side gas exhaust and blade sparks for the local player. Purely cosmetic, no server traffic.
 */
public final class OdmClientEffects {
	private static boolean prevBlades;

	private OdmClientEffects() {
	}

	public static void tick(LocalPlayer player, int mask, boolean fullSet) {
		ClientLevel level = (ClientLevel) player.level();
		boolean hooked = OdmClientState.leftHooked() || OdmClientState.rightHooked();
		boolean boost = hooked && (mask & (MovementRules.INPUT_FORWARD | MovementRules.INPUT_LEFT
			| MovementRules.INPUT_RIGHT)) != 0;
		boolean blades = fullSet && (mask & MovementRules.INPUT_BLADES) != 0;

		if (boost && (player.tickCount & 1) == 0) {
			Vec3 look = player.getLookAngle();
			double spread = (player.getRandom().nextDouble() - 0.5) * 0.3;
			level.addParticle(ParticleTypes.CLOUD,
				player.getX() - look.x * 0.5 + spread, player.getY() + 0.8,
				player.getZ() - look.z * 0.5 - spread, -look.x * 0.09, -0.02, -look.z * 0.09);
		}

		if (blades) {
			Vec3 look = player.getLookAngle();
			if (!prevBlades)
				level.addParticle(ParticleTypes.SWEEP_ATTACK, player.getX() + look.x * 1.3,
					player.getY() + 1.05, player.getZ() + look.z * 1.3, look.x, look.y, look.z);
			if ((player.tickCount & 1) == 0) {
				double yaw = Math.toRadians(player.yBodyRot);
				double sideX = -Math.cos(yaw) * 0.42;
				double sideZ = -Math.sin(yaw) * 0.42;
				level.addParticle(ParticleTypes.CRIT, player.getX() + look.x * 0.75 + sideX,
					player.getY() + 1.1, player.getZ() + look.z * 0.75 + sideZ, 0.0, 0.0, 0.0);
				level.addParticle(ParticleTypes.CRIT, player.getX() + look.x * 0.75 - sideX,
					player.getY() + 1.1, player.getZ() + look.z * 0.75 - sideZ, 0.0, 0.0, 0.0);
			}
		}
		prevBlades = blades;
	}

	public static void reset() {
		prevBlades = false;
	}
}
