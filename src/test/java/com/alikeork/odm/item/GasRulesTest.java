package com.alikeork.odm.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GasRulesTest {
	@Test
	void clampsValuesToCapacityRange() {
		assertEquals(0, GasRules.clamp(-5));
		assertEquals(0, GasRules.clamp(0));
		assertEquals(500, GasRules.clamp(500));
		assertEquals(GasRules.CAPACITY, GasRules.clamp(GasRules.CAPACITY));
		assertEquals(GasRules.CAPACITY, GasRules.clamp(GasRules.CAPACITY + 1));
	}

	@Test
	void addNeverDropsBelowZero() {
		assertEquals(0, GasRules.add(0, -1));
		assertEquals(0, GasRules.add(100, -250));
		assertEquals(150, GasRules.add(100, 50));
	}

	@Test
	void addAndPumpCapAtCapacity() {
		assertEquals(1000, GasRules.add(900, 250));
		assertEquals(1000, GasRules.add(GasRules.CAPACITY, 1));
		assertEquals(GasRules.CAPACITY, GasRules.pump(900));
	}

	@Test
	void pumpFillsByQuarterOfCapacity() {
		int gas = 0;
		for (int i = 0; i < 4; i++) {
			assertTrue(GasRules.canPump(gas));
			gas = GasRules.pump(gas);
		}
		assertEquals(GasRules.CAPACITY, gas);
		assertFalse(GasRules.canPump(gas));
		assertTrue(GasRules.isFull(gas));
	}

	@Test
	void pumpStopsAtCapacityFromPartialAmount() {
		int gas = GasRules.pump(GasRules.pump(400));
		assertEquals(900, gas);
		assertEquals(1000, GasRules.pump(gas));
		assertTrue(GasRules.isFull(1000));
		assertTrue(GasRules.canPump(999));
		assertFalse(GasRules.canPump(1000));
	}

	@Test
	void fullAndEmptyFlags() {
		assertTrue(GasRules.isFull(GasRules.CAPACITY));
		assertTrue(GasRules.isFull(GasRules.CAPACITY + 50));
		assertFalse(GasRules.isFull(0));
		assertTrue(GasRules.canPump(0));
	}

	@Test
	void spendingChecksAffordabilityBeforeDeduction() {
		assertTrue(GasRules.canSpend(15, 15));
		assertTrue(GasRules.canSpend(15, 0));
		assertFalse(GasRules.canSpend(14, 15));
		assertFalse(GasRules.canSpend(100, -1));
		assertEquals(85, GasRules.spend(100, 15));
		assertEquals(0, GasRules.spend(15, 15));
		assertEquals(0, GasRules.spend(14, 15));
		assertEquals(0, GasRules.spend(100, 500));
	}
}
