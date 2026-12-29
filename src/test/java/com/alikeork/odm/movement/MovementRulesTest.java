package com.alikeork.odm.movement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MovementRulesTest {
	private static final double EPS = 1.0E-9;

	@Test
	void clampSpeedKeepsShortVectors() {
		double[] v = new double[3];
		MovementRules.clampSpeed(0.5, -0.25, 0.75, 2.5, v);
		assertEquals(0.5, v[0], EPS);
		assertEquals(-0.25, v[1], EPS);
		assertEquals(0.75, v[2], EPS);
	}

	@Test
	void clampSpeedScalesLongVectorsToLimit() {
		double[] v = new double[3];
		MovementRules.clampSpeed(3.0, 4.0, 0.0, 2.5, v);
		assertEquals(2.5, Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]), 1.0E-6);
		assertEquals(1.5, v[0], 1.0E-6);
		assertEquals(2.0, v[1], 1.0E-6);
		assertEquals(0.0, v[2], EPS);
	}

	@Test
	void clampSpeedHandlesZeroVectorAndVerticalLimit() {
		double[] zero = new double[3];
		MovementRules.clampSpeed(0.0, 0.0, 0.0, 2.5, zero);
		assertEquals(0.0, zero[0], EPS);
		assertEquals(0.0, zero[1], EPS);
		assertEquals(0.0, zero[2], EPS);

		double[] vertical = new double[3];
		MovementRules.clampSpeed(0.0, -10.0, 0.0, 2.5, vertical);
		assertEquals(0.0, vertical[0], EPS);
		assertEquals(-2.5, vertical[1], 1.0E-6);
		assertEquals(0.0, vertical[2], EPS);
	}

	@Test
	void sideDirectionCombinesLeftAndRight() {
		assertEquals(-1, MovementRules.sideDirection(true, false));
		assertEquals(1, MovementRules.sideDirection(false, true));
		assertEquals(0, MovementRules.sideDirection(true, true));
		assertEquals(0, MovementRules.sideDirection(false, false));
	}

	@Test
	void ropeLengthIsClampedAndShortened() {
		assertEquals(1.5, MovementRules.initialRopeLength(0.2, 1.5), EPS);
		assertEquals(12.0, MovementRules.initialRopeLength(12.0, 1.5), EPS);
		assertEquals(11.7, MovementRules.shortenRope(12.0, 0.3, 1.5), EPS);
		assertEquals(1.5, MovementRules.shortenRope(1.6, 0.3, 1.5), EPS);
		assertEquals(1.5, MovementRules.shortenRope(1.5, 5.0, 1.5), EPS);
	}

	@Test
	void ropeLeavesSlackVelocityUntouched() {
		double[] v = new double[3];
		MovementRules.applyRope(0.4, 0.2, -0.1, 0.0, 8.0, 0.0, 10.0, 0.15, 0.35, v);
		assertEquals(0.4, v[0], EPS);
		assertEquals(0.2, v[1], EPS);
		assertEquals(-0.1, v[2], EPS);
	}

	@Test
	void tautRopeKeepsVelocityTowardAnchorAndPullsInward() {
		// Anchor is 12 blocks straight up; rope length is 10, so the rope is stretched by 2 blocks.
		// Moving up (+y) is toward the anchor, so it is kept; pull 2 * 0.15 = 0.3 is added upward.
		double[] v = new double[3];
		MovementRules.applyRope(0.0, 1.0, 0.0, 0.0, 12.0, 0.0, 10.0, 0.15, 0.35, v);
		assertEquals(0.0, v[0], EPS);
		assertEquals(1.3, v[1], 1.0E-6);
		assertEquals(0.0, v[2], EPS);
	}

	@Test
	void tautRopeRemovesAwayVelocityAndCapsPull() {
		// Anchor is 20 blocks up, rope 10, so stretch is 10 and pull caps at 0.35.
		// Falling (-y) is away from the anchor: that component is removed and pull is added upward.
		double[] v = new double[3];
		MovementRules.applyRope(0.0, -0.5, 0.0, 0.0, 20.0, 0.0, 10.0, 0.15, 0.35, v);
		assertEquals(0.0, v[0], EPS);
		assertEquals(0.35, v[1], 1.0E-6);
		assertEquals(0.0, v[2], EPS);
	}

	@Test
	void tautRopeKeepsTangentialVelocity() {
		// Anchor 12 blocks up, rope 10: downward velocity is cancelled, sideways velocity is kept.
		double[] v = new double[3];
		MovementRules.applyRope(0.5, -1.0, 0.0, 0.0, 12.0, 0.0, 10.0, 0.15, 0.35, v);
		assertEquals(0.5, v[0], EPS);
		assertEquals(0.3, v[1], 1.0E-6);
		assertEquals(0.0, v[2], EPS);
	}

	@Test
	void payoutLengthensRopeSlowlyAndStopsAtCap() {
		assertEquals(10.06, MovementRules.payoutRope(10.0, 0.06, 40.0), EPS);
		assertEquals(40.0, MovementRules.payoutRope(39.98, 0.06, 40.0), EPS);
		assertEquals(10.0, MovementRules.payoutRope(10.0, -1.0, 40.0), EPS);
		assertEquals(0.0, MovementRules.payoutRope(-5.0, 0.06, 40.0), 0.06 + EPS);
	}

	@Test
	void pairSplitsRetractionAndKeepsMidpointReachable() {
		assertEquals(9.9, MovementRules.reelLength(10, 20, 0.3, 1.5, 6), EPS);
		assertEquals(19.8, MovementRules.reelLength(20, 10, 0.3, 1.5, 6), EPS);
		assertEquals(6, MovementRules.reelLength(4, 8, 0.3, 1.5, 6), EPS);
		assertEquals(2, MovementRules.reelLength(2, 2, 4, 2, 0), EPS);
	}

	@Test
	void unequalOpposingHooksPullTowardMidpoint() {
		double[] v = new double[3];
		MovementRules.reelPair(0, 0, 0, -2, 0, 0, 6, 10, 0, 0, 10, 0.22, 0.15, 0.35, v);
		assertEquals(0.22, v[0], EPS);
		MovementRules.reelPair(0, 0, 0, 10, 0, 0, 10, -2, 0, 0, 6, 0.22, 0.15, 0.35, v);
		assertEquals(0.22, v[0], EPS);
	}

	@Test
	void unequalTensionsCannotSteerPoweredPairOffAxis() {
		double[] v = new double[3];
		MovementRules.reelPair(0, 0, 0, -4, 3, 0, 5, 4, 9, 0, 6, 0.22, 0.15, 0.35, v);
		assertEquals(0, v[0], EPS);
		assertTrue(v[1] > 0.22);
		MovementRules.reelPair(0, 0, 0, -4, 0, 0, 4, 4, 0, 0, 4, 0.22, 0.15, 0.35, v);
		assertEquals(0, v[0], EPS);
		assertEquals(0, v[1], EPS);
	}

	@Test
	void swingingDoesNotDependOnHookOrder() {
		double[] a = new double[3], b = new double[3];
		MovementRules.applyPair(1, -2, 0, -4, 3, 1, 3, 6, 1, 2, 5, 0.15, 0.35, a);
		MovementRules.applyPair(1, -2, 0, 6, 1, 2, 5, -4, 3, 1, 3, 0.15, 0.35, b);
		for (int i = 0; i < 3; i++)
			assertEquals(a[i], b[i], EPS);
	}

	@Test
	void inputMaskBitsAreDistinct() {
		int all = MovementRules.INPUT_FORWARD | MovementRules.INPUT_LEFT | MovementRules.INPUT_RIGHT
			| MovementRules.INPUT_REEL | MovementRules.INPUT_BLADES | MovementRules.INPUT_PAYOUT;
		assertEquals(63, all);
		assertTrue(MovementRules.hasInput(MovementRules.INPUT_PAYOUT, MovementRules.INPUT_PAYOUT));
		assertFalse(MovementRules.hasInput(MovementRules.INPUT_REEL, MovementRules.INPUT_PAYOUT));
		assertTrue(MovementRules.hasInput(MovementRules.INPUT_BLADES | MovementRules.INPUT_FORWARD,
			MovementRules.INPUT_BLADES));
		assertFalse(MovementRules.hasInput(MovementRules.INPUT_LEFT, MovementRules.INPUT_RIGHT));
	}
}
