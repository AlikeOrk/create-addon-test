package com.alikeork.odm.compat.ambush;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Pure rules for periodically spawning Ambush airships, kept free of Minecraft classes for unit tests.
 */
public final class AirshipSpawnRules {
	/**
	 * Hostile airship and balloon encounters from Ambush 1.2.0 that do not require createbigcannons and
	 * have no progression conditions. All of them belong to the Overworld by default.
	 */
	public static final List<String> DEFAULT_ENCOUNTERS = List.of(
		"ambush:_pillager_tiny_3man_ship",
		"ambush:_pillager_tiny_tnt_ship",
		"ambush:_pillager_ship",
		"ambush:_skelly_tiny_35_ship",
		"ambush:_skelly_small_50_ship",
		"ambush:_illager_berry_ship",
		"ambush:_illager_melon_broadside_ship",
		"ambush:_skelly_tiny_10_balloon",
		"ambush:_skelly_small_30_balloon");

	private static final Pattern NAMESPACE = Pattern.compile("[a-z0-9_.-]+");
	private static final Pattern PATH = Pattern.compile("[a-z0-9_./-]+");

	private AirshipSpawnRules() {
	}

	/**
	 * Canonicalizes an Ambush encounter id. Ids without a namespace default to {@code ambush:}.
	 *
	 * @return the canonical id or {@code null} if the value is not a valid resource location
	 */
	public static String normalizeEncounterId(String raw) {
		if (raw == null)
			return null;
		String value = raw.trim().toLowerCase(Locale.ROOT);
		if (value.isEmpty())
			return null;
		int colon = value.indexOf(':');
		String namespace = colon < 0 ? "ambush" : value.substring(0, colon);
		String path = colon < 0 ? value : value.substring(colon + 1);
		if (!NAMESPACE.matcher(namespace).matches() || !PATH.matcher(path).matches())
			return null;
		return namespace + ":" + path;
	}

	public static List<String> normalizeEncounters(Iterable<? extends String> raw) {
		LinkedHashSet<String> result = new LinkedHashSet<>();
		if (raw == null)
			return List.of();
		for (String candidate : raw) {
			String normalized = normalizeEncounterId(candidate);
			if (normalized != null)
				result.add(normalized);
		}
		return List.copyOf(result);
	}

	/**
	 * Picks an encounter by a non-negative roll, avoiding an immediate repeat when more than one
	 * encounter is configured.
	 */
	public static String pickEncounter(List<String> encounters, String lastEncounter, int roll) {
		if (encounters == null || encounters.isEmpty())
			return null;
		int size = encounters.size();
		int index = Math.floorMod(roll, size);
		String picked = encounters.get(index);
		if (size > 1 && picked.equals(lastEncounter))
			picked = encounters.get((index + 1) % size);
		return picked;
	}

	/**
	 * @return whether another ship may be admitted under the active ship cap; non-positive cap disables it
	 */
	public static boolean canSpawnMoreShips(int activeShips, int maxActiveShips) {
		return maxActiveShips <= 0 || activeShips < maxActiveShips;
	}
}
