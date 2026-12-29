package com.alikeork.odm.movement;

import java.util.HashMap;
import java.util.Map;

import com.alikeork.odm.registry.OdmAttachments;

import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.Nullable;

/**
 * Per-player ODM runtime state. Not serialized: hooks and grace are cleared on logout, death, respawn and
 * dimension change. Held inputs mirror the client input payload.
 */
public final class OdmMovementState {
	@Nullable
	private HookAnchor leftHook;
	@Nullable
	private HookAnchor rightHook;
	private int fallGraceTicks;
	private int inputMask;
	private final Map<Integer, Integer> bladeCooldowns = new HashMap<>();
	private int lastHudFlags = -1;
	private int lastHudGas = -1;
	private int lastHudBlades = -1;

	public static OdmMovementState get(Player player) {
		return player.getData(OdmAttachments.MOVEMENT_STATE.get());
	}

	@Nullable
	public HookAnchor getHook(HookSide side) {
		return side == HookSide.LEFT ? leftHook : rightHook;
	}

	public void setHook(HookSide side, @Nullable HookAnchor anchor) {
		if (side == HookSide.LEFT)
			leftHook = anchor;
		else
			rightHook = anchor;
	}

	public boolean hasHook(HookSide side) {
		return getHook(side) != null;
	}

	public boolean hasAnyHook() {
		return leftHook != null || rightHook != null;
	}

	public int getFallGraceTicks() {
		return fallGraceTicks;
	}

	public void setFallGraceTicks(int fallGraceTicks) {
		this.fallGraceTicks = Math.max(0, fallGraceTicks);
	}

	public int getInputMask() {
		return inputMask;
	}

	public void setInputMask(int inputMask) {
		this.inputMask = inputMask;
	}

	public boolean isForwardHeld() {
		return MovementRules.hasInput(inputMask, MovementRules.INPUT_FORWARD);
	}

	public boolean isLeftHeld() {
		return MovementRules.hasInput(inputMask, MovementRules.INPUT_LEFT);
	}

	public boolean isRightHeld() {
		return MovementRules.hasInput(inputMask, MovementRules.INPUT_RIGHT);
	}

	public boolean isReelHeld() {
		return MovementRules.hasInput(inputMask, MovementRules.INPUT_REEL);
	}

	public boolean isBladesHeld() {
		return MovementRules.hasInput(inputMask, MovementRules.INPUT_BLADES);
	}

	public boolean isBladeReady(int entityId, int currentTick) {
		Integer readyAt = bladeCooldowns.get(entityId);
		return readyAt == null || currentTick >= readyAt;
	}

	public void setBladeCooldown(int entityId, int readyAtTick) {
		bladeCooldowns.put(entityId, readyAtTick);
	}

	public void pruneBladeCooldowns(int currentTick) {
		if (!bladeCooldowns.isEmpty())
			bladeCooldowns.values().removeIf(readyAt -> readyAt <= currentTick);
	}

	/**
	 * Clears hooks, fall grace and combat cooldowns but keeps held inputs.
	 * Used when equipment or the canister is removed.
	 */
	public void clearRuntime() {
		leftHook = null;
		rightHook = null;
		fallGraceTicks = 0;
		bladeCooldowns.clear();
	}

	/**
	 * Full reset: runtime state plus held inputs and the HUD sync snapshot.
	 */
	public void clearAll() {
		clearRuntime();
		inputMask = 0;
		lastHudFlags = -1;
		lastHudGas = -1;
		lastHudBlades = -1;
	}

	public boolean isHudSynced(int flags, int gas, int blades) {
		return flags == lastHudFlags && gas == lastHudGas && blades == lastHudBlades;
	}

	public void markHudSynced(int flags, int gas, int blades) {
		lastHudFlags = flags;
		lastHudGas = gas;
		lastHudBlades = blades;
	}
}
