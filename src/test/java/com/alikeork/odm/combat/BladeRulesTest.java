package com.alikeork.odm.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BladeRulesTest {
	private static final double EPS = 1.0E-9;

	@Test
	void damageNeedsAirborneSpeed() {
		assertTrue(BladeRules.isFastEnough(false, 0.36, 0.6));
		assertTrue(BladeRules.isFastEnough(false, 1.0, 0.6));
		assertFalse(BladeRules.isFastEnough(true, 4.0, 0.6));
		assertFalse(BladeRules.isFastEnough(false, 0.35, 0.6));
		assertFalse(BladeRules.isFastEnough(false, 0.0, 0.1));
		assertTrue(BladeRules.isFastEnough(false, 0.0, 0.0));
	}

	@Test
	void blockBreakingNeedsHigherSpeed() {
		double fast = 1.5 * 1.5;
		assertTrue(BladeRules.canBreakBlock(false, fast, 1.5, 1.5F, 10.0));
		assertFalse(BladeRules.canBreakBlock(false, fast, 1.5, 1.5F, 1.0));
		assertFalse(BladeRules.canBreakBlock(false, 0.8 * 0.8, 1.5, 1.5F, 10.0));
		assertFalse(BladeRules.canBreakBlock(true, fast, 1.5, 1.5F, 10.0));
	}

	@Test
	void unbreakableBlocksAreNeverBroken() {
		assertFalse(BladeRules.canBreakBlock(false, 9.0, 1.5, -1.0F, 10.0));
		assertFalse(BladeRules.canBreakBlock(false, 9.0, 1.5, 50.0F, 10.0));
		assertTrue(BladeRules.canBreakBlock(false, 9.0, 1.5, 10.0F, 10.0));
	}

	@Test
	void thresholdsScaleWithConfig() {
		assertTrue(BladeRules.isFastEnough(false, 0.25, 0.5));
		assertFalse(BladeRules.isFastEnough(false, 0.24, 0.5));
		assertEquals(0.6, Math.sqrt(0.36), EPS);
	}
}
