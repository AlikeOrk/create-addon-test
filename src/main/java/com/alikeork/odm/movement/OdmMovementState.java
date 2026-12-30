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
	private final int[] lastVisual = {-1, 0, 0, 0, 0, 0, 0, 0, 0};
	private boolean bladeSoundPlayed;
	private boolean reelActive;
	private int reelLingerTicks;
	private int boostSoundCooldown;
	private boolean hasTrackedPosition;
	private double lastX;
	private double lastY;
	private double lastZ;
	private double trackedSpeedSqr;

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

	public boolean isPayoutHeld() {
		return MovementRules.hasInput(inputMask, MovementRules.INPUT_PAYOUT);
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
		bladeSoundPlayed = false;
		reelActive = false;
		reelLingerTicks = 0;
		boostSoundCooldown = 0;
	}

	/**
	 * Full reset: runtime state plus held inputs and the sync snapshots.
	 */
	public void clearAll() {
		clearRuntime();
		inputMask = 0;
		lastHudFlags = -1;
		lastHudGas = -1;
		lastHudBlades = -1;
		lastVisual[0] = -1;
		hasTrackedPosition = false;
		trackedSpeedSqr = 0.0;
	}

	/**
	 * Tracks the player's actual server-side movement per tick. Teleports (over 10 blocks in one tick)
	 * are ignored so they cannot look like flight speed.
	 */
	public void updateTrackedSpeed(double x, double y, double z) {
		if (hasTrackedPosition) {
			double dx = x - lastX;
			double dy = y - lastY;
			double dz = z - lastZ;
			double sqr = dx * dx + dy * dy + dz * dz;
			trackedSpeedSqr = sqr > 100.0 ? 0.0 : sqr;
		} else {
			hasTrackedPosition = true;
			trackedSpeedSqr = 0.0;
		}
		lastX = x;
		lastY = y;
		lastZ = z;
	}

	public double getTrackedSpeedSqr() {
		return trackedSpeedSqr;
	}

	public boolean visualChanged(int flags, int lx, int ly, int lz, int llen, int rx, int ry, int rz, int rlen) {
		return lastVisual[0] != flags || lastVisual[1] != lx || lastVisual[2] != ly || lastVisual[3] != lz
			|| lastVisual[4] != llen || lastVisual[5] != rx || lastVisual[6] != ry || lastVisual[7] != rz
			|| lastVisual[8] != rlen;
	}

	public void acceptVisual(int flags, int lx, int ly, int lz, int llen, int rx, int ry, int rz, int rlen) {
		lastVisual[0] = flags;
		lastVisual[1] = lx;
		lastVisual[2] = ly;
		lastVisual[3] = lz;
		lastVisual[4] = llen;
		lastVisual[5] = rx;
		lastVisual[6] = ry;
		lastVisual[7] = rz;
		lastVisual[8] = rlen;
	}

	public boolean isBladeSoundPlayed() {
		return bladeSoundPlayed;
	}

	public void setBladeSoundPlayed(boolean bladeSoundPlayed) {
		this.bladeSoundPlayed = bladeSoundPlayed;
	}

	public boolean isReelActive() {
		return reelActive;
	}

	public void setReelActive(boolean reelActive) {
		this.reelActive = reelActive;
	}

	public int getReelLingerTicks() {
		return reelLingerTicks;
	}

	public void setReelLingerTicks(int reelLingerTicks) {
		this.reelLingerTicks = Math.max(0, reelLingerTicks);
	}

	public int getBoostSoundCooldown() {
		return boostSoundCooldown;
	}

	public void setBoostSoundCooldown(int boostSoundCooldown) {
		this.boostSoundCooldown = Math.max(0, boostSoundCooldown);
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
