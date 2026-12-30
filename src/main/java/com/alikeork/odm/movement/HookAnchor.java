package com.alikeork.odm.movement;

import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * A single hook attached to a block face. For a static block the local and world coordinates are the
 * same. For a Sable sub-level (Create Aeronautics simulated contraption) the block position, hit point
 * and face are stored in the sub-level's local space, while {@code hitPoint} and {@code face} cache
 * their current world-space values and are refreshed every server tick as the contraption moves.
 * The rope length starts at the firing distance and changes only while the reel key is held (winch
 * shortening) or the payout key is held.
 */
public record HookAnchor(ResourceKey<Level> dimension, BlockPos blockPos, Vec3 localHitPoint, Vec3 hitPoint,
	double ropeLength, Direction localFace, Direction face, @Nullable UUID subLevelId) {
	public static HookAnchor block(ResourceKey<Level> dimension, BlockPos blockPos, Vec3 hitPoint,
		double ropeLength, Direction face) {
		return new HookAnchor(dimension, blockPos, hitPoint, hitPoint, ropeLength, face, face, null);
	}

	public static HookAnchor subLevel(ResourceKey<Level> dimension, UUID subLevelId, BlockPos localBlockPos,
		Vec3 localHitPoint, Vec3 hitPoint, double ropeLength, Direction localFace, Direction face) {
		return new HookAnchor(dimension, localBlockPos, localHitPoint, hitPoint, ropeLength, localFace, face,
			subLevelId);
	}

	public boolean isSubLevel() {
		return subLevelId != null;
	}

	public HookAnchor withRopeLength(double newRopeLength) {
		return newRopeLength == ropeLength ? this
			: new HookAnchor(dimension, blockPos, localHitPoint, hitPoint, newRopeLength, localFace, face, subLevelId);
	}

	public HookAnchor withWorldPose(Vec3 newHitPoint, Direction newFace) {
		if (newHitPoint.equals(hitPoint) && newFace == face)
			return this;
		return new HookAnchor(dimension, blockPos, localHitPoint, newHitPoint, ropeLength, localFace, newFace,
			subLevelId);
	}

	public boolean isInDimension(@Nullable ResourceKey<Level> currentDimension) {
		return dimension.equals(currentDimension);
	}
}
