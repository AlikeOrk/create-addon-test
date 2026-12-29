package com.alikeork.odm.movement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MovementRulesTest {
	private static final double EPS = 1.0E-9;

	@Test
	void clampSpeedKeepsShortVectors() {
		double[] v = MovementRules.clampSpeed(0.5, -0.25, 0.75, 2.5);
		assertEquals(0.5, v[0], EPS);
		assertEquals(-0.25, v[1], EPS);
		assertEquals(0.75, v[2], EPS);
	}

	@Test
	void clampSpeedScalesLongVectorsToLimit() {
		double[] v = MovementRules.clampSpeed(3.0, 4.0, 0.0, 2.5);
		assertEquals(2.5, Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]), 1.0E-6);
		assertEquals(1.5, v[0], 1.0E-6);
		assertEquals(2.0, v[1], 1.0E-6);
		assertEquals(0.0, v[2], EPS);
	}

	@Test
	void clampSpeedHandlesZeroVectorAndVerticalLimit() {
		double[] zero = MovementRules.clampSpeed(0.0, 0.0, 0.0, 2.5);
		assertEquals(0.0, zero[0], EPS);
		assertEquals(0.0, zero[1], EPS);
		assertEquals(0.0, zero[2], EPS);

		double[] vertical = MovementRules.clampSpeed(0.0, -10.0, 0.0, 2.5);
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
		assertEquals(MovementRules.MIN_ROPE_LENGTH, MovementRules.initialRopeLength(0.2), EPS);
		assertEquals(12.0, MovementRules.initialRopeLength(12.0), EPS);
		assertEquals(11.7, MovementRules.shortenRope(12.0, 0.3), EPS);
		assertEquals(MovementRules.MIN_ROPE_LENGTH, MovementRules.shortenRope(1.6, 0.3), EPS);
		assertEquals(MovementRules.MIN_ROPE_LENGTH, MovementRules.shortenRope(1.5, 5.0), EPS);
	}

	@Test
	void ropeLeavesSlackVelocityUntouched() {
		double[] v = MovementRules.applyRope(0.4, 0.2, -0.1, 0.0, 8.0, 0.0, 10.0, 0.15, 0.35);
		assertEquals(0.4, v[0], EPS);
		assertEquals(0.2, v[1], EPS);
		assertEquals(-0.1, v[2], EPS);
	}

	@Test
	void tautRopeKeepsVelocityTowardAnchorAndPullsInward() {
		// Anchor is 12 blocks straight up; rope length is 10, so the rope is stretched by 2 blocks.
		// Moving up (+y) is toward the anchor, so it is kept; pull 2 * 0.15 = 0.3 is added upward.
		double[] v = MovementRules.applyRope(0.0, 1.0, 0.0, 0.0, 12.0, 0.0, 10.0, 0.15, 0.35);
		assertEquals(0.0, v[0], EPS);
		assertEquals(1.3, v[1], 1.0E-6);
		assertEquals(0.0, v[2], EPS);
	}

	@Test
	void tautRopeRemovesAwayVelocityAndCapsPull() {
		// Anchor is 20 blocks up, rope 10, so stretch is 10 and pull caps at 0.35.
		// Falling (-y) is away from the anchor: that component is removed and pull is added upward.
		double[] v = MovementRules.applyRope(0.0, -0.5, 0.0, 0.0, 20.0, 0.0, 10.0, 0.15, 0.35);
		assertEquals(0.0, v[0], EPS);
		assertEquals(0.35, v[1], 1.0E-6);
		assertEquals(0.0, v[2], EPS);
	}

	@Test
	void tautRopeKeepsTangentialVelocity() {
		// Anchor 12 blocks up, rope 10: downward velocity is cancelled, sideways velocity is kept.
		double[] v = MovementRules.applyRope(0.5, -1.0, 0.0, 0.0, 12.0, 0.0, 10.0, 0.15, 0.35);
		assertEquals(0.5, v[0], EPS);
		assertEquals(0.3, v[1], 1.0E-6);
		assertEquals(0.0, v[2], EPS);
	}

	@Test
	void inputMaskBitsAreDistinct() {
		int all = MovementRules.INPUT_FORWARD | MovementRules.INPUT_LEFT | MovementRules.INPUT_RIGHT
			| MovementRules.INPUT_REEL | MovementRules.INPUT_BLADES;
		assertEquals(31, all);
		assertTrue(MovementRules.hasInput(MovementRules.INPUT_BLADES | MovementRules.INPUT_FORWARD,
			MovementRules.INPUT_BLADES));
		assertFalse(MovementRules.hasInput(MovementRules.INPUT_LEFT, MovementRules.INPUT_RIGHT));
	}
}
