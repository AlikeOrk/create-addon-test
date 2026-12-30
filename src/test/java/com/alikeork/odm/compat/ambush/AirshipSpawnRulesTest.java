package com.alikeork.odm.compat.ambush;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class AirshipSpawnRulesTest {
	@Test
	void normalizeEncounterIdAddsDefaultNamespaceAndLowercases() {
		assertEquals("ambush:_pillager_tiny_3man_ship",
			AirshipSpawnRules.normalizeEncounterId(" _Pillager_Tiny_3Man_Ship "));
		assertEquals("ambush:_pillager_tiny_3man_ship",
			AirshipSpawnRules.normalizeEncounterId("ambush:_pillager_tiny_3man_ship"));
		assertEquals("custom:ship/patrol", AirshipSpawnRules.normalizeEncounterId("custom:ship/patrol"));
	}

	@Test
	void normalizeEncounterIdRejectsInvalidValues() {
		assertNull(AirshipSpawnRules.normalizeEncounterId(null));
		assertNull(AirshipSpawnRules.normalizeEncounterId("  "));
		assertNull(AirshipSpawnRules.normalizeEncounterId("ambush:"));
		assertNull(AirshipSpawnRules.normalizeEncounterId(":ship"));
		assertNull(AirshipSpawnRules.normalizeEncounterId("ambush:ship:extra"));
		assertNull(AirshipSpawnRules.normalizeEncounterId("ambush:ship with spaces"));
	}

	@Test
	void normalizeEncountersDeduplicatesPreservingOrder() {
		assertEquals(List.of("ambush:_pillager_ship", "ambush:_skelly_tiny_35_ship"),
			AirshipSpawnRules.normalizeEncounters(List.of("_pillager_ship", "ambush:_pillager_ship",
				"invalid id", "ambush:_skelly_tiny_35_ship")));
		assertTrue(AirshipSpawnRules.normalizeEncounters(null).isEmpty());
	}

	@Test
	void pickEncounterAvoidsImmediateRepeatsWhenPossible() {
		List<String> encounters = List.of("ambush:a", "ambush:b", "ambush:c");
		assertEquals("ambush:b", AirshipSpawnRules.pickEncounter(encounters, null, 1));
		assertEquals("ambush:c", AirshipSpawnRules.pickEncounter(encounters, "ambush:b", 1));
		assertEquals("ambush:b", AirshipSpawnRules.pickEncounter(encounters, "ambush:c", 4));
		assertEquals("ambush:a", AirshipSpawnRules.pickEncounter(List.of("ambush:a"), "ambush:a", 7));
		assertNull(AirshipSpawnRules.pickEncounter(List.of(), "ambush:a", 0));
	}

	@Test
	void defaultEncountersAreValidUniqueAmbushIds() {
		List<String> normalized = AirshipSpawnRules.normalizeEncounters(AirshipSpawnRules.DEFAULT_ENCOUNTERS);
		assertEquals(AirshipSpawnRules.DEFAULT_ENCOUNTERS.size(), normalized.size());
		for (String id : normalized)
			assertTrue(id.startsWith("ambush:"), id);
	}

	@Test
	void activeShipCapAllowsUpToLimitAndRejectsBeyond() {
		assertTrue(AirshipSpawnRules.canSpawnMoreShips(0, 10));
		assertTrue(AirshipSpawnRules.canSpawnMoreShips(9, 10));
		assertFalse(AirshipSpawnRules.canSpawnMoreShips(10, 10));
		assertFalse(AirshipSpawnRules.canSpawnMoreShips(11, 10));
		assertTrue(AirshipSpawnRules.canSpawnMoreShips(1000, 0));
	}
}
