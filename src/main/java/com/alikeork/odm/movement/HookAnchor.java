package com.alikeork.odm.movement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * A single hook attached to a block face. The rope length starts at the firing distance and changes
 * only while the winch is active (reeling and a short linger after release) or during payout.
 */
public record HookAnchor(ResourceKey<Level> dimension, BlockPos blockPos, Vec3 hitPoint, double ropeLength,
	Direction face) {
	public HookAnchor withRopeLength(double newRopeLength) {
		return newRopeLength == ropeLength ? this : new HookAnchor(dimension, blockPos, hitPoint, newRopeLength, face);
	}

	public boolean isInDimension(@Nullable ResourceKey<Level> currentDimension) {
		return dimension.equals(currentDimension);
	}
}
