package com.alikeork.odm.movement;

import java.util.UUID;

import com.alikeork.odm.accessory.OdmEquipment;
import com.alikeork.odm.compat.sable.SableHookCompat;
import com.alikeork.odm.infrastructure.OdmConfig;
import com.alikeork.odm.item.GasCanisterItem;
import com.alikeork.odm.item.GasRules;
import com.alikeork.odm.movement.network.HookActionPayload;
import com.alikeork.odm.registry.OdmSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

/**
 * Server-side authority for hook anchors, gas spending, flight forces and fall grace.
 */
public final class OdmMovementController {
	private static final ThreadLocal<double[]> VELOCITY_SCRATCH = ThreadLocal.withInitial(() -> new double[3]);
	private static final boolean SABLE_LOADED = ModList.get().isLoaded("sable");

	private OdmMovementController() {
	}

	public static void handleAction(ServerPlayer player, byte action) {
		switch (action) {
			case HookActionPayload.TOGGLE_LEFT -> toggleHook(player, HookSide.LEFT);
			case HookActionPayload.TOGGLE_RIGHT -> toggleHook(player, HookSide.RIGHT);
			case HookActionPayload.RELEASE_ALL -> releaseAll(player);
			default -> {
			}
		}
	}

	public static void handleInput(ServerPlayer player, int mask) {
		int sanitized = mask & (MovementRules.INPUT_FORWARD | MovementRules.INPUT_LEFT | MovementRules.INPUT_RIGHT
			| MovementRules.INPUT_REEL | MovementRules.INPUT_BLADES | MovementRules.INPUT_PAYOUT);
		OdmMovementState.get(player).setInputMask(sanitized);
	}

	public static void reset(ServerPlayer player) {
		OdmMovementState.get(player).clearAll();
	}

	private static void toggleHook(ServerPlayer player, HookSide side) {
		if (player.isSpectator() || player.isDeadOrDying())
			return;
		if (!canControlHook(player, side))
			return;
		OdmMovementState state = OdmMovementState.get(player);

		if (state.hasHook(side)) {
			state.setHook(side, null);
			return;
		}

		ItemStack canister = OdmEquipment.getGasCanister(player);
		if (canister.isEmpty())
			return;

		int shotCost = OdmConfig.HOOK_SHOT_COST.get();
		int capacity = OdmConfig.GAS_CAPACITY.get();
		int gas = GasRules.clamp(GasCanisterItem.getGas(canister), capacity);
		if (!GasRules.canSpend(gas, shotCost))
			return;

		// The gas is spent on the attempt even if the raycast misses.
		if (shouldConsumeResources(player))
			GasCanisterItem.setGas(canister, GasRules.spend(gas, shotCost, capacity), capacity);

		Level level = player.level();
		double eyeX = player.getX();
		double eyeY = player.getEyeY();
		double eyeZ = player.getZ();
		OdmSounds.playInFront(level, player, OdmSounds.LAUNCH.get(), 0.8F, 1.0F);
		if (level instanceof ServerLevel serverLevel)
			serverLevel.sendParticles(ParticleTypes.CLOUD, eyeX, eyeY - 0.5, eyeZ, 3, 0.12, 0.1, 0.12, 0.02);
		double range = OdmConfig.HOOK_RANGE.get();
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getViewVector(1.0F);
		Vec3 end = eye.add(look.scale(range));
		BlockHitResult hit = level.clip(
			new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		if (hit.getType() != HitResult.Type.BLOCK)
			return;

		BlockPos blockPos;
		Vec3 localHitPoint;
		Vec3 hitPoint;
		Direction localFace;
		Direction face;
		UUID subLevelId = null;

		if (SABLE_LOADED && SableHookCompat.isSubLevelHit(level, hit)) {
			// Sable returns sub-level hits in the contraption's local plot space.
			SableHookCompat.SubLevelHit subLevelHit = SableHookCompat.resolveHit(level, hit);
			if (subLevelHit == null)
				return;
			blockPos = subLevelHit.localBlockPos();
			localHitPoint = subLevelHit.localHitPoint();
			hitPoint = subLevelHit.worldHitPoint();
			localFace = subLevelHit.localFace();
			face = subLevelHit.worldFace();
			subLevelId = subLevelHit.subLevelId();
		} else {
			blockPos = hit.getBlockPos();
			BlockState blockState = level.getBlockState(blockPos);
			if (blockState.getCollisionShape(level, blockPos).isEmpty())
				return;
			hitPoint = hit.getLocation();
			localHitPoint = hitPoint;
			localFace = hit.getDirection();
			face = localFace;
		}

		if (level instanceof ServerLevel serverLevel)
			serverLevel.sendParticles(ParticleTypes.CRIT, hitPoint.x, hitPoint.y, hitPoint.z, 6, 0.08, 0.08, 0.08,
				0.05);
		double centerX = player.getX();
		double centerY = player.getY() + player.getBbHeight() * 0.5;
		double centerZ = player.getZ();
		double dx = hitPoint.x - centerX;
		double dy = hitPoint.y - centerY;
		double dz = hitPoint.z - centerZ;
		double ropeLength = MovementRules.initialRopeLength(Math.sqrt(dx * dx + dy * dy + dz * dz),
			OdmConfig.MIN_ROPE_LENGTH.get());
		HookAnchor anchor = subLevelId != null
			? HookAnchor.subLevel(level.dimension(), subLevelId, blockPos, localHitPoint, hitPoint, ropeLength,
				localFace, face)
			: HookAnchor.block(level.dimension(), blockPos, hitPoint, ropeLength, face);
		state.setHook(side, anchor);
	}

	private static void releaseAll(ServerPlayer player) {
		OdmMovementState state = OdmMovementState.get(player);
		if (canControlHook(player, HookSide.LEFT))
			state.setHook(HookSide.LEFT, null);
		if (canControlHook(player, HookSide.RIGHT))
			state.setHook(HookSide.RIGHT, null);
	}

	/**
	 * A hook can be fired, detached, released, reeled or paid out only while the ODM gear is worn and
	 * the corresponding handle is in its hand: offhand for the left hook, main hand for the right hook.
	 */
	private static boolean canControlHook(ServerPlayer player, HookSide side) {
		if (!OdmEquipment.hasWornGear(player))
			return false;
		return side == HookSide.LEFT ? OdmEquipment.hasLeftHandle(player) : OdmEquipment.hasRightHandle(player);
	}

	/**
	 * Runs every server tick after the player tick. Validates anchors, applies inputs, gas costs, rope
	 * constraints and fall grace. Never touches creative abilities or flight flags.
	 */
	public static void tick(ServerPlayer player) {
		OdmMovementState state = OdmMovementState.get(player);
		state.updateTrackedSpeed(player.getX(), player.getY(), player.getZ());
		state.pruneBladeCooldowns(player.tickCount);

		if (player.isSpectator() || player.isDeadOrDying()) {
			if (state.hasAnyHook() || state.getFallGraceTicks() > 0)
				state.clearRuntime();
			return;
		}

		if (!OdmEquipment.hasWornGear(player)) {
			if (state.hasAnyHook() || state.getFallGraceTicks() > 0)
				state.clearRuntime();
			return;
		}

		ItemStack canister = OdmEquipment.getGasCanister(player);
		if (canister.isEmpty()) {
			if (state.hasAnyHook() || state.getFallGraceTicks() > 0)
				state.clearRuntime();
			return;
		}

		double centerX = player.getX();
		double centerY = player.getY() + player.getBbHeight() * 0.5;
		double centerZ = player.getZ();

		validateAnchor(player, state, HookSide.LEFT, centerX, centerY, centerZ);
		validateAnchor(player, state, HookSide.RIGHT, centerX, centerY, centerZ);

		boolean hooked = state.hasAnyHook();
		if (hooked) {
			state.setFallGraceTicks(OdmConfig.FALL_GRACE_TICKS.get());
		} else if (state.getFallGraceTicks() > 0) {
			if (player.onGround())
				state.setFallGraceTicks(0);
			else
				state.setFallGraceTicks(state.getFallGraceTicks() - 1);
		}

		if (!hooked) {
			state.setBoostSoundCooldown(0);
			state.setReelActive(false);
			return;
		}

		HookAnchor left = state.getHook(HookSide.LEFT);
		HookAnchor right = state.getHook(HookSide.RIGHT);
		boolean leftControl = OdmEquipment.hasLeftHandle(player);
		boolean rightControl = OdmEquipment.hasRightHandle(player);
		// Ropes stay attached without their handle, but only controlled ropes can be reeled or paid out.
		boolean controllableHooked = (left != null && leftControl) || (right != null && rightControl);

		Vec3 oldVelocity = player.getDeltaMovement();
		double vx = oldVelocity.x;
		double vy = oldVelocity.y;
		double vz = oldVelocity.z;

		int capacity = OdmConfig.GAS_CAPACITY.get();
		int gas = GasRules.clamp(GasCanisterItem.getGas(canister), capacity);
		int spent = 0;
		boolean forwardHeld = state.isForwardHeld();
		int sideDirection = MovementRules.sideDirection(state.isLeftHeld(), state.isRightHeld());
		Vec3 look = forwardHeld || sideDirection != 0 ? player.getViewVector(1.0F) : null;
		boolean boosting = false;

		if (forwardHeld) {
			int cost = OdmConfig.FORWARD_GAS_PER_TICK.get();
			if (GasRules.canSpend(gas - spent, cost)) {
				spent += cost;
				boosting = true;
				double accel = OdmConfig.FORWARD_ACCELERATION.get();
				vx += look.x * accel;
				vy += look.y * accel;
				vz += look.z * accel;
			}
		}

		if (sideDirection != 0) {
			int cost = OdmConfig.SIDE_GAS_PER_TICK.get();
			double rightX = -look.z;
			double rightZ = look.x;
			double rightLengthSqr = rightX * rightX + rightZ * rightZ;
			if (rightLengthSqr > 1.0E-6 && GasRules.canSpend(gas - spent, cost)) {
				spent += cost;
				boosting = true;
				double scale = sideDirection * OdmConfig.SIDE_ACCELERATION.get() / Math.sqrt(rightLengthSqr);
				vx += rightX * scale;
				vz += rightZ * scale;
			}
		}

		int reelCost = OdmConfig.REEL_GAS_PER_TICK.get();
		boolean reelPowered = controllableHooked && state.isReelHeld() && GasRules.canSpend(gas - spent, reelCost);
		if (reelPowered) {
			spent += reelCost;
			if (!state.isReelActive())
				OdmSounds.playInFront(player.level(), player, OdmSounds.REEL.get(), 0.55F, 1.0F);
		}
		state.setReelActive(reelPowered);
		if (spent > 0 && shouldConsumeResources(player))
			GasCanisterItem.setGas(canister, GasRules.spend(gas, spent, capacity), capacity);
		if (boosting) {
			int cooldown = state.getBoostSoundCooldown();
			if (cooldown <= 0) {
				OdmSounds.playInFront(player.level(), player, OdmSounds.BOOST.get(), 0.28F,
					0.94F + player.getRandom().nextFloat() * 0.12F);
				cooldown = 45;
			}
			state.setBoostSoundCooldown(cooldown - 1);
		} else {
			state.setBoostSoundCooldown(0);
		}

		double[] velocity = VELOCITY_SCRATCH.get();
		double stiffness = OdmConfig.ROPE_STIFFNESS.get();
		double maxPull = OdmConfig.ROPE_MAX_PULL.get();
		double speed = OdmConfig.REEL_RETRACT_SPEED.get();
		double minimum = OdmConfig.MIN_ROPE_LENGTH.get();
		double payoutSpeed = OdmConfig.PAYOUT_SPEED.get();
		double maxRope = Math.max(minimum, OdmConfig.HOOK_BREAK_DISTANCE.get());
		boolean payout = state.isPayoutHeld() && !reelPowered;
		HookAnchor first = left != null ? left : right;
		Vec3 a = first.hitPoint();
		double ax = a.x - centerX, ay = a.y - centerY, az = a.z - centerZ;
		if (left != null && right != null) {
			Vec3 b = right.hitPoint();
			double bx = b.x - centerX, by = b.y - centerY, bz = b.z - centerZ;
			double la = left.ropeLength(), lb = right.ropeLength();
			boolean leftChanged = false;
			boolean rightChanged = false;
			if (reelPowered) {
				if (leftControl) {
					la = MovementRules.shortenRope(la, speed, minimum);
					leftChanged = true;
				}
				if (rightControl) {
					lb = MovementRules.shortenRope(lb, speed, minimum);
					rightChanged = true;
				}
			} else if (payout) {
				if (leftControl) {
					la = MovementRules.payoutRope(la, payoutSpeed, maxRope);
					leftChanged = true;
				}
				if (rightControl) {
					lb = MovementRules.payoutRope(lb, payoutSpeed, maxRope);
					rightChanged = true;
				}
			}
			if (leftChanged)
				state.setHook(HookSide.LEFT, left.withRopeLength(la));
			if (rightChanged)
				state.setHook(HookSide.RIGHT, right.withRopeLength(lb));
			// Pull comes only from the rope constraint: a winch-shortened rope is stretched and pulls inward.
			MovementRules.applyPair(vx, vy, vz, ax, ay, az, la, bx, by, bz, lb, stiffness, maxPull, velocity);
		} else {
			HookSide side = left != null ? HookSide.LEFT : HookSide.RIGHT;
			boolean control = left != null ? leftControl : rightControl;
			double length = first.ropeLength();
			if (control && reelPowered) {
				length = MovementRules.shortenRope(length, speed, minimum);
				state.setHook(side, first.withRopeLength(length));
			} else if (control && payout) {
				length = MovementRules.payoutRope(length, payoutSpeed, maxRope);
				state.setHook(side, first.withRopeLength(length));
			}
			MovementRules.applyRope(vx, vy, vz, ax, ay, az, length, stiffness, maxPull, velocity);
		}

		MovementRules.clampSpeed(velocity[0], velocity[1], velocity[2], OdmConfig.MAX_SPEED.get(), velocity);
		double dx = velocity[0] - oldVelocity.x, dy = velocity[1] - oldVelocity.y, dz = velocity[2] - oldVelocity.z;
		if (dx * dx + dy * dy + dz * dz > 1.0E-8) {
			player.setDeltaMovement(velocity[0], velocity[1], velocity[2]);
			// Lets the server tell the client about the new velocity (ClientboundSetEntityMotionPacket).
			player.hurtMarked = true;
		}
	}

	private static void validateAnchor(ServerPlayer player, OdmMovementState state, HookSide side,
		double centerX, double centerY, double centerZ) {
		HookAnchor anchor = state.getHook(side);
		if (anchor == null)
			return;

		Level level = player.level();
		if (!anchor.isInDimension(level.dimension())) {
			state.setHook(side, null);
			return;
		}

		if (anchor.isSubLevel()) {
			if (!SABLE_LOADED) {
				state.setHook(side, null);
				return;
			}
			HookAnchor updated = SableHookCompat.updateAnchor(level, anchor);
			if (updated == null) {
				state.setHook(side, null);
				return;
			}
			if (updated != anchor)
				state.setHook(side, updated);
			anchor = updated;
		} else {
			BlockPos pos = anchor.blockPos();
			if (!level.isLoaded(pos)) {
				state.setHook(side, null);
				return;
			}

			if (level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
				state.setHook(side, null);
				return;
			}
		}

		double breakDistance = OdmConfig.HOOK_BREAK_DISTANCE.get();
		Vec3 hit = anchor.hitPoint();
		double dx = hit.x - centerX;
		double dy = hit.y - centerY;
		double dz = hit.z - centerZ;
		if (dx * dx + dy * dy + dz * dz > breakDistance * breakDistance)
			state.setHook(side, null);
	}

	private static boolean shouldConsumeResources(ServerPlayer player) {
		return !player.isCreative() || OdmConfig.CREATIVE_CONSUMES_RESOURCES.get();
	}
}
