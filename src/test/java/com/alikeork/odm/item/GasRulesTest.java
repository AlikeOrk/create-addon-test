package com.alikeork.odm.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GasRulesTest {
	private static final int CAPACITY = GasRules.DEFAULT_CAPACITY;

	@Test
	void clampsValuesToCapacityRange() {
		assertEquals(0, GasRules.clamp(-5, CAPACITY));
		assertEquals(0, GasRules.clamp(0, CAPACITY));
		assertEquals(500, GasRules.clamp(500, CAPACITY));
		assertEquals(CAPACITY, GasRules.clamp(CAPACITY, CAPACITY));
		assertEquals(CAPACITY, GasRules.clamp(CAPACITY + 1, CAPACITY));
	}

	@Test
	void addNeverDropsBelowZero() {
		assertEquals(0, GasRules.add(0, -1, CAPACITY));
		assertEquals(0, GasRules.add(100, -250, CAPACITY));
		assertEquals(150, GasRules.add(100, 50, CAPACITY));
	}

	@Test
	void addAndPumpCapAtCapacity() {
		assertEquals(CAPACITY, GasRules.add(CAPACITY - 100, 250, CAPACITY));
		assertEquals(CAPACITY, GasRules.add(CAPACITY, 1, CAPACITY));
		assertEquals(CAPACITY, GasRules.pump(CAPACITY - 100, CAPACITY, GasRules.DEFAULT_PUMP_PER_USE));
	}

	@Test
	void pumpFillsByDefaultPumpAmount() {
		int pumps = (CAPACITY + GasRules.DEFAULT_PUMP_PER_USE - 1) / GasRules.DEFAULT_PUMP_PER_USE;
		int gas = 0;
		for (int i = 0; i < pumps; i++) {
			assertTrue(GasRules.canPump(gas, CAPACITY));
			gas = GasRules.pump(gas, CAPACITY, GasRules.DEFAULT_PUMP_PER_USE);
		}
		assertEquals(CAPACITY, gas);
		assertFalse(GasRules.canPump(gas, CAPACITY));
		assertTrue(GasRules.isFull(gas, CAPACITY));
	}

	@Test
	void pumpStopsAtCapacityFromPartialAmount() {
		int gas = GasRules.pump(400, 1000, 350);
		assertEquals(750, gas);
		assertEquals(1000, GasRules.pump(gas, 1000, 350));
		assertTrue(GasRules.isFull(1000, 1000));
		assertTrue(GasRules.canPump(999, 1000));
		assertFalse(GasRules.canPump(1000, 1000));
	}

	@Test
	void fullAndEmptyFlags() {
		assertTrue(GasRules.isFull(CAPACITY, CAPACITY));
		assertTrue(GasRules.isFull(CAPACITY + 50, CAPACITY));
		assertFalse(GasRules.isFull(0, CAPACITY));
		assertTrue(GasRules.canPump(0, CAPACITY));
	}

	@Test
	void configurableCapacityAndPumpAmount() {
		assertEquals(1350, GasRules.pump(1000, 2000, 350));
		assertEquals(1200, GasRules.pump(1000, 1200, 350));
		assertEquals(485, GasRules.spend(1000, 15, 500));
		assertFalse(GasRules.canPump(1000, 500));
		assertEquals(GasRules.MAX_CAPACITY, GasRules.pump(10, Integer.MAX_VALUE, Integer.MAX_VALUE));
	}

	@Test
	void spendingChecksAffordabilityBeforeDeduction() {
		assertTrue(GasRules.canSpend(15, 15));
		assertTrue(GasRules.canSpend(15, 0));
		assertFalse(GasRules.canSpend(14, 15));
		assertFalse(GasRules.canSpend(100, -1));
		assertEquals(85, GasRules.spend(100, 15, CAPACITY));
		assertEquals(0, GasRules.spend(15, 15, CAPACITY));
		assertEquals(0, GasRules.spend(14, 15, CAPACITY));
		assertEquals(0, GasRules.spend(100, 500, CAPACITY));
	}
}
