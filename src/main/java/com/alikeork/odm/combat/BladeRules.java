package com.alikeork.odm.combat;

/**
 * Pure speed and hardness rules for blades, kept free of Minecraft classes for unit tests.
 */
public final class BladeRules {
	private BladeRules() {
	}

	public static boolean isFastEnough(boolean onGround, double speedSqr, double minSpeed) {
		double min = Math.max(0.0, minSpeed);
		return !onGround && speedSqr + 1.0E-12 >= min * min;
	}

	public static boolean canBreakBlock(boolean onGround, double speedSqr, double minSpeed, float destroySpeed,
		double maxHardness) {
		return destroySpeed >= 0.0F && destroySpeed <= (float) Math.max(0.0, maxHardness)
			&& isFastEnough(onGround, speedSqr, minSpeed);
	}
}
