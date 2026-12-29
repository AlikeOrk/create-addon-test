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

	public static double shortenRope(double ropeLength, double retractSpeed, double minRopeLength) {
		return Math.max(Math.max(0.0, minRopeLength), ropeLength - Math.max(0.0, retractSpeed));
	}

	public static double payoutRope(double ropeLength, double payoutSpeed, double maxRopeLength) {
		return Math.min(Math.max(0.0, maxRopeLength), Math.max(0.0, ropeLength) + Math.max(0.0, payoutSpeed));
	}

	/** Share a single winch budget. Neither rope may prevent reaching the midpoint. */
	public static double reelLength(double length, double other, double speed, double minimum, double halfSpan) {
		double total = length + other;
		double share = total > 0 ? length / total : 0;
		return shortenRope(length, speed * share, Math.max(minimum, halfSpan));
	}

	/**
	 * Applies a maximum-length rope constraint to the velocity.
	 * When stretched beyond {@code ropeLength}, the radial velocity component pointing away from
	 * the anchor is removed (velocity toward the anchor is kept) and an inward pull proportional
	 * to the stretch is added.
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

	/** A powered pair acts as one winch. Average offsets before normalizing, even for unequal distances. */
	public static void reelPair(double vx, double vy, double vz,
		double ax, double ay, double az, double lengthA, double bx, double by, double bz, double lengthB,
		double acceleration, double stiffness, double maxPull, double[] out) {
		double dx = (ax + bx) * 0.5, dy = (ay + by) * 0.5, dz = (az + bz) * 0.5;
		double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
		double stretchA = Math.sqrt(ax * ax + ay * ay + az * az) - lengthA;
		double stretchB = Math.sqrt(bx * bx + by * by + bz * bz) - lengthB;
		double stretch = (Math.max(0, stretchA) + Math.max(0, stretchB)) * 0.5;
		applyRope(vx, vy, vz, dx, dy, dz, Math.max(0, distance - stretch), stiffness, maxPull, out);
		if (distance < 1.0E-6)
			return;
		// Brake along the winch axis near the target, leaving tangential movement intact.
		double toward = (out[0] * dx + out[1] * dy + out[2] * dz) / distance;
		double scale = Math.min(acceleration, distance - toward) / distance;
		out[0] += dx * scale;
		out[1] += dy * scale;
		out[2] += dz * scale;
	}
}
