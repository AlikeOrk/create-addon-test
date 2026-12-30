package com.alikeork.odm.item;

/**
 * Pure gas and pump rules, kept free of Minecraft classes so they can be unit tested.
 * Capacity and pump amount are passed in from the server config; the constants here are
 * defaults and the hard upper bound used by the item data component codec.
 */
public final class GasRules {
	public static final int DEFAULT_CAPACITY = 4000;
	public static final int MAX_CAPACITY = 10000;
	public static final int DEFAULT_PUMP_PER_USE = 800;
	public static final int PUMP_DURATION_TICKS = 20;
	public static final int PUMP_DURABILITY = 8;

	private GasRules() {
	}

	private static int sanitizeCapacity(int capacity) {
		return Math.max(0, Math.min(MAX_CAPACITY, capacity));
	}

	public static int clamp(int gas, int capacity) {
		return Math.max(0, Math.min(sanitizeCapacity(capacity), gas));
	}

	public static int add(int current, int delta, int capacity) {
		long result = (long) clamp(current, capacity) + delta;
		if (result <= 0)
			return 0;
		return (int) Math.min(result, sanitizeCapacity(capacity));
	}

	public static int pump(int current, int capacity, int perUse) {
		return add(current, Math.max(0, perUse), capacity);
	}

	public static boolean isFull(int gas, int capacity) {
		return clamp(gas, capacity) >= sanitizeCapacity(capacity);
	}

	public static boolean canPump(int gas, int capacity) {
		return !isFull(gas, capacity);
	}

	public static boolean canSpend(int gas, int cost) {
		return cost >= 0 && Math.max(0, gas) >= cost;
	}

	public static int spend(int gas, int cost, int capacity) {
		return add(gas, -Math.max(0, cost), capacity);
	}
}
