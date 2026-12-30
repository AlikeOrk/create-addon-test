package com.alikeork.odm.infrastructure;

import java.util.List;

import com.alikeork.odm.compat.ambush.AirshipSpawnRules;
import com.alikeork.odm.compat.ambush.AmbushShipLimiter;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server-side tuning values for ODM gear. Loaded by NeoForge before players join.
 */
public final class OdmConfig {
	public static final ModConfigSpec SPEC;

	public static final ModConfigSpec.DoubleValue HOOK_RANGE;
	public static final ModConfigSpec.DoubleValue HOOK_BREAK_DISTANCE;
	public static final ModConfigSpec.IntValue HOOK_SHOT_COST;

	public static final ModConfigSpec.DoubleValue FORWARD_ACCELERATION;
	public static final ModConfigSpec.DoubleValue SIDE_ACCELERATION;
	public static final ModConfigSpec.DoubleValue REEL_RETRACT_SPEED;
	public static final ModConfigSpec.DoubleValue ROPE_STIFFNESS;
	public static final ModConfigSpec.DoubleValue ROPE_MAX_PULL;
	public static final ModConfigSpec.DoubleValue MIN_ROPE_LENGTH;
	public static final ModConfigSpec.DoubleValue PAYOUT_SPEED;

	public static final ModConfigSpec.IntValue GAS_CAPACITY;
	public static final ModConfigSpec.IntValue PUMP_PER_USE;
	public static final ModConfigSpec.IntValue FORWARD_GAS_PER_TICK;
	public static final ModConfigSpec.IntValue SIDE_GAS_PER_TICK;
	public static final ModConfigSpec.IntValue REEL_GAS_PER_TICK;

	public static final ModConfigSpec.DoubleValue MAX_SPEED;
	public static final ModConfigSpec.IntValue FALL_GRACE_TICKS;

	public static final ModConfigSpec.DoubleValue BLADE_DAMAGE;
	public static final ModConfigSpec.DoubleValue BLADE_REACH;
	public static final ModConfigSpec.DoubleValue BLADE_MIN_ATTACK_SPEED;
	public static final ModConfigSpec.DoubleValue BLADE_BLOCK_BREAK_SPEED;
	public static final ModConfigSpec.DoubleValue BLADE_BREAK_MAX_HARDNESS;
	public static final ModConfigSpec.DoubleValue BLADE_HIT_MARGIN;
	public static final ModConfigSpec.DoubleValue BLADE_SEARCH_MARGIN;
	public static final ModConfigSpec.IntValue BLADE_COOLDOWN_TICKS;

	public static final ModConfigSpec.BooleanValue PVP_ENABLED;
	public static final ModConfigSpec.BooleanValue CREATIVE_CONSUMES_RESOURCES;

	public static final ModConfigSpec.BooleanValue AMBUSH_AIRSHIPS_ENABLED;
	public static final ModConfigSpec.IntValue AMBUSH_AIRSHIP_INTERVAL_SECONDS;
	public static final ModConfigSpec.IntValue AMBUSH_AIRSHIP_INITIAL_DELAY_SECONDS;
	public static final ModConfigSpec.ConfigValue<List<? extends String>> AMBUSH_AIRSHIP_ENCOUNTERS;
	public static final ModConfigSpec.IntValue AMBUSH_MAX_ACTIVE_SHIPS;

	static {
		ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

		builder.push("hooks");
		HOOK_RANGE = builder
			.comment("Maximum distance in blocks for the hook raycast from the player's eyes.")
			.defineInRange("hookRange", 100.0, 2.0, 128.0);
		HOOK_BREAK_DISTANCE = builder
			.comment("A hook detaches when the player gets farther than this distance from its anchor.")
			.defineInRange("hookBreakDistance", 150.0, 2.0, 256.0);
		HOOK_SHOT_COST = builder
			.comment("Gas spent per hook shot attempt, even if the raycast misses.")
			.defineInRange("hookShotCost", 10, 0, 1000);
		builder.pop();

		builder.push("movement");
		FORWARD_ACCELERATION = builder
			.comment("Forward boost acceleration per tick while a hook is attached (blocks/tick^2).")
			.defineInRange("forwardAcceleration", 0.15, 0.0, 2.0);
		SIDE_ACCELERATION = builder
			.comment("Sideways boost acceleration per tick while a hook is attached (blocks/tick^2).")
			.defineInRange("sideAcceleration", 0.11, 0.0, 2.0);
		REEL_RETRACT_SPEED = builder
			.comment("How many blocks of rope the winch retracts per tick while the reel key is held.")
			.defineInRange("reelRetractSpeed", 1.3, 0.01, 4.0);
		ROPE_STIFFNESS = builder
			.comment("Correction acceleration per block the rope is stretched beyond its length.")
			.defineInRange("ropeStiffness", 0.12, 0.0, 2.0);
		ROPE_MAX_PULL = builder
			.comment("Maximum rope constraint acceleration per tick (blocks/tick^2).")
			.defineInRange("ropeMaxPull", 0.5, 0.0, 2.0);
		MAX_SPEED = builder
			.comment("Maximum player speed in blocks per tick while using ODM gear.")
			.defineInRange("maxSpeed", 5.7, 0.1, 10.0);
		MIN_ROPE_LENGTH = builder
			.comment("Shortest allowed rope length in blocks for both firing and reeling.")
			.defineInRange("minRopeLength", 1.0, 0.5, 10.0);
		PAYOUT_SPEED = builder
			.comment("Blocks of rope let out per tick while the payout key is held. Payout costs no gas.")
			.defineInRange("payoutSpeed", 0.08, 0.01, 1.0);
		builder.pop();

		builder.push("gas");
		GAS_CAPACITY = builder
			.comment("Maximum amount of gas a canister can hold.")
			.defineInRange("capacity", 4000, 100, 10000);
		PUMP_PER_USE = builder
			.comment("Gas added per completed hand pump use (clamped to capacity).")
			.defineInRange("pumpPerUse", 800, 1, 10000);
		FORWARD_GAS_PER_TICK = builder
			.comment("Gas spent per tick while boosting forward.")
			.defineInRange("forwardGasPerTick", 2, 0, 1000);
		SIDE_GAS_PER_TICK = builder
			.comment("Gas spent per tick while boosting sideways.")
			.defineInRange("sideGasPerTick", 2, 0, 1000);
		REEL_GAS_PER_TICK = builder
			.comment("Gas spent per tick while reeling.")
			.defineInRange("reelGasPerTick", 1, 0, 1000);
		builder.pop();

		FALL_GRACE_TICKS = builder
			.comment("Ticks of fall damage immunity after the last hook is released.")
			.defineInRange("fallGraceTicks", 40, 0, 200);

		builder.push("blades");
		BLADE_DAMAGE = builder
			.comment("Damage dealt by a blade hit.")
			.defineInRange("bladeDamage", 12.0, 0.0, 100.0);
		BLADE_REACH = builder
			.comment("How far in front of the player blades can hit, in blocks.")
			.defineInRange("bladeReach", 3.0, 0.5, 8.0);
		BLADE_MIN_ATTACK_SPEED = builder
			.comment("Minimum airborne player speed in blocks/tick required for blades to deal damage.")
			.defineInRange("minAttackSpeed", 0.4, 0.0, 5.0);
		BLADE_BLOCK_BREAK_SPEED = builder
			.comment("Minimum airborne player speed in blocks/tick required for blades to break blocks.")
			.defineInRange("blockBreakSpeed", 1.15, 0.0, 5.0);
		BLADE_BREAK_MAX_HARDNESS = builder
			.comment("Maximum block hardness blades may break at high speed (obsidian has hardness 50).")
			.defineInRange("breakMaxHardness", 10.0, 0.0, 100.0);
		BLADE_HIT_MARGIN = builder
			.comment("Extra hitbox margin in blocks added to blade targets.")
			.defineInRange("hitMargin", 0.25, 0.0, 2.0);
		BLADE_SEARCH_MARGIN = builder
			.comment("Extra search radius in blocks around the blade reach when looking for targets.")
			.defineInRange("searchMargin", 1.5, 0.0, 8.0);
		BLADE_COOLDOWN_TICKS = builder
			.comment("Per-target cooldown between blade hits, in ticks.")
			.defineInRange("bladeCooldownTicks", 10, 0, 200);
		PVP_ENABLED = builder
			.comment("Whether blades can damage other players.")
			.define("pvpEnabled", true);
		builder.pop();

		CREATIVE_CONSUMES_RESOURCES = builder
			.comment("Whether creative players spend gas and blade durability. Damage is unaffected.")
			.define("creativeConsumesResources", false);

		builder.push("ambushAirships");
		AMBUSH_AIRSHIPS_ENABLED = builder
			.comment("Periodically spawn Ambush mod airships around each player. Requires the Ambush mod.")
			.define("enabled", true);
		AMBUSH_AIRSHIP_INTERVAL_SECONDS = builder
			.comment("Seconds between periodic Ambush airship spawn attempts for each player.")
			.defineInRange("intervalSeconds", 180, 10, 86400);
		AMBUSH_AIRSHIP_INITIAL_DELAY_SECONDS = builder
			.comment("Seconds after a player joins before the first airship spawn attempt.")
			.defineInRange("initialDelaySeconds", 15, 0, 86400);
		AMBUSH_AIRSHIP_ENCOUNTERS = builder
			.comment(
				"Ambush encounter ids randomly chosen for periodic airship spawns. Ids without a namespace",
				"get the ambush: namespace. Encounters are skipped in dimensions they do not support.")
			.defineList("encounters", AirshipSpawnRules.DEFAULT_ENCOUNTERS,
				() -> "ambush:_pillager_tiny_3man_ship",
				value -> value instanceof String text && AirshipSpawnRules.normalizeEncounterId(text) != null);
		AMBUSH_MAX_ACTIVE_SHIPS = builder
			.comment(
				"Maximum number of simultaneously active Ambush ships across the server, regardless of spawn source",
				"(periodic spawns, natural airships, commands, invasions, toolgun). Extra ship spawns are rejected.")
			.defineInRange("maxActiveShips", AmbushShipLimiter.DEFAULT_MAX_ACTIVE_SHIPS, 1, 192);
		builder.pop();

		SPEC = builder.build();
	}

	private OdmConfig() {
	}

	public static void register(ModContainer modContainer) {
		modContainer.registerConfig(ModConfig.Type.SERVER, SPEC);
	}
}
