package com.alikeork.odm.movement;

/**
 * Pure movement math and input bit helpers, kept free of Minecraft classes so they can be unit tested.
 * Vector results are written into caller-provided arrays (length >= 3) to avoid allocations per tick.
 */
public final class MovementRules {
	public static final int INPUT_FORWARD = 1;
	public static final int INPUT_LEFT = 2;
	public static final int INPUT_RIGHT = 4;
	public static final int INPUT_REEL = 8;
	public static final int INPUT_BLADES = 16;
	public static final int INPUT_PAYOUT = 32;

	/** Ticks the winch keeps shortening the rope after the reel key is released (0.25 s). */
	public static final int REEL_LINGER_TICKS = 5;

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

	public static void clampSpeed(double x, double y, double z, double maxSpeed, double[] out) {
		double limit = Math.max(0.0, maxSpeed);
		double lengthSqr = x * x + y * y + z * z;
		if (lengthSqr <= limit * limit || lengthSqr == 0.0) {
			out[0] = x;
			out[1] = y;
			out[2] = z;
			return;
		}
		double scale = limit / Math.sqrt(lengthSqr);
		out[0] = x * scale;
		out[1] = y * scale;
		out[2] = z * scale;
	}

	public static double initialRopeLength(double distance, double minRopeLength) {
		return Math.max(Math.max(0.0, minRopeLength), distance);
	}

	/**
	 * One tick of an active winch on a single rope. The winch retracts the rope by
	 * {@code retractSpeed}, but also takes up all slack: if the player already ended up closer
	 * than that, the rope shortens by the same distance the player closed. The rope never
	 * shortens below {@code minRopeLength}.
	 */
	public static double reelRope(double ropeLength, double distanceToAnchor, double retractSpeed,
		double minRopeLength) {
		double minimum = Math.max(0.0, minRopeLength);
		double retracted = Math.max(minimum, Math.max(0.0, ropeLength) - Math.max(0.0, retractSpeed));
		double distance = Math.max(0.0, distanceToAnchor);
		return Math.max(minimum, Math.min(retracted, distance));
	}

	/**
	 * Updates the post-release winch timer. Powered reeling refreshes the linger window; otherwise
	 * it counts down one tick.
	 */
	public static int updateReelLinger(int remainingTicks, boolean powered) {
		if (powered)
			return REEL_LINGER_TICKS;
		return Math.max(0, remainingTicks - 1);
	}

	public static double payoutRope(double ropeLength, double payoutSpeed, double maxRopeLength) {
		return Math.min(Math.max(0.0, maxRopeLength), Math.max(0.0, ropeLength) + Math.max(0.0, payoutSpeed));
	}

	/**
	 * Applies a maximum-length rope constraint to the velocity. Rope tension exists only when the
	 * player is farther from the anchor than the current rope length. A stretched rope cancels the
	 * radial velocity component pointing away from the anchor (velocity toward the anchor is kept)
	 * and adds an inward pull proportional to the stretch.
	 *
	 * @param dx vector from the player to the anchor
	 * @param out receives the new velocity {x, y, z}
	 */
	public static void applyRope(double vx, double vy, double vz, double dx, double dy, double dz,
		double ropeLength, double stiffness, double maxPull, double[] out) {
		double length = Math.max(0.0, ropeLength);
		double distanceSqr = dx * dx + dy * dy + dz * dz;
		if (distanceSqr <= length * length || distanceSqr == 0.0) {
			out[0] = vx;
			out[1] = vy;
			out[2] = vz;
			return;
		}

		double distance = Math.sqrt(distanceSqr);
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

		double pull = Math.min(Math.max(0.0, maxPull), Math.max(0.0, (distance - length) * stiffness));
		if (pull > 0.0) {
			vx += nx * pull;
			vy += ny * pull;
			vz += nz * pull;
		}
		out[0] = vx;
		out[1] = vy;
		out[2] = vz;
	}

	/** Average the two possible constraint orders for passive swinging. */
	public static void applyPair(double vx, double vy, double vz,
		double ax, double ay, double az, double lengthA, double bx, double by, double bz, double lengthB,
		double stiffness, double maxPull, double[] out) {
		applyRope(vx, vy, vz, ax, ay, az, lengthA, stiffness, maxPull, out);
		applyRope(out[0], out[1], out[2], bx, by, bz, lengthB, stiffness, maxPull, out);
		double x = out[0], y = out[1], z = out[2];
		applyRope(vx, vy, vz, bx, by, bz, lengthB, stiffness, maxPull, out);
		applyRope(out[0], out[1], out[2], ax, ay, az, lengthA, stiffness, maxPull, out);
		out[0] = (x + out[0]) * 0.5;
		out[1] = (y + out[1]) * 0.5;
		out[2] = (z + out[2]) * 0.5;
	}
}
