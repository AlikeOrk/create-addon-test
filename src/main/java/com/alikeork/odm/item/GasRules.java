package com.alikeork.odm.item;

/**
 * Pure gas and pump rules, kept free of Minecraft classes so they can be unit tested.
 */
public final class GasRules {
	public static final int CAPACITY = 1000;
	public static final int PUMP_PER_USE = 250;
	public static final int PUMP_DURATION_TICKS = 20;
	public static final int PUMP_DURABILITY = 8;

	private GasRules() {
	}

	public static int clamp(int gas) {
		return Math.max(0, Math.min(CAPACITY, gas));
	}

	public static int add(int current, int delta) {
		long result = (long) clamp(current) + delta;
		if (result <= 0)
			return 0;
		return (int) Math.min(result, CAPACITY);
	}

	public static int pump(int current) {
		return add(current, PUMP_PER_USE);
	}

	public static boolean isFull(int gas) {
		return clamp(gas) >= CAPACITY;
	}

	public static boolean canPump(int gas) {
		return !isFull(gas);
	}
}
