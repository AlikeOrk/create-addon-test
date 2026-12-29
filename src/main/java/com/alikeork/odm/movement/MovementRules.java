package com.alikeork.odm.movement;

/**
 * Pure movement math and input bit helpers, kept free of Minecraft classes so they can be unit tested.
 */
public final class MovementRules {
	public static final int INPUT_FORWARD = 1;
	public static final int INPUT_LEFT = 2;
	public static final int INPUT_RIGHT = 4;
	public static final int INPUT_REEL = 8;
	public static final int INPUT_BLADES = 16;

	public static final double MIN_ROPE_LENGTH = 1.5;

	private MovementRules() {
	}

	public static boolean hasInput(int mask, int bit) {
		return (mask & bit) != 0;
	}

	/**
	 * @return -1 for left, +1 for right, 0 when neither or both sides are held.
	 */
	public static int sideDirection(boolean leftHeld, boolean rightHeld) {
		return (rightHeld ? 1 : 0) - (leftHeld ? 1 : 0);
	}

	public static double[] clampSpeed(double x, double y, double z, double maxSpeed) {
		double limit = Math.max(0.0, maxSpeed);
		double lengthSqr = x * x + y * y + z * z;
		if (lengthSqr <= limit * limit || lengthSqr == 0.0)
			return new double[] { x, y, z };
		double scale = limit / Math.sqrt(lengthSqr);
		return new double[] { x * scale, y * scale, z * scale };
	}

	public static double initialRopeLength(double distance) {
		return Math.max(MIN_ROPE_LENGTH, distance);
	}

	public static double shortenRope(double ropeLength, double retractSpeed) {
		return Math.max(MIN_ROPE_LENGTH, ropeLength - Math.max(0.0, retractSpeed));
	}

	/**
	 * Applies a maximum-length rope constraint to the velocity.
	 * When stretched beyond {@code ropeLength}, the radial velocity component pointing away from
	 * the anchor is removed (velocity toward the anchor is kept) and an inward pull proportional
	 * to the stretch is added.
	 *
	 * @param dx         vector from the player to the anchor
	 * @param ropeLength fixed rope length
	 * @return new velocity {x, y, z}
	 */
	public static double[] applyRope(double vx, double vy, double vz, double dx, double dy, double dz,
		double ropeLength, double stiffness, double maxPull) {
		double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
		if (distance <= ropeLength || distance == 0.0)
			return new double[] { vx, vy, vz };

		double nx = dx / distance;
		double ny = dy / distance;
		double nz = dz / distance;

		// Projection on the anchor direction: negative means moving away and stretching the rope.
		double toward = vx * nx + vy * ny + vz * nz;
		if (toward < 0.0) {
			vx -= nx * toward;
			vy -= ny * toward;
			vz -= nz * toward;
		}

		double pull = Math.min(maxPull, Math.max(0.0, (distance - ropeLength) * stiffness));
		if (pull > 0.0) {
			vx += nx * pull;
			vy += ny * pull;
			vz += nz * pull;
		}
		return new double[] { vx, vy, vz };
	}
}
