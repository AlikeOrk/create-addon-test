package com.alikeork.odm.compat.sable;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.alikeork.odm.movement.HookAnchor;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Optional Sable (used by Create Aeronautics for simulated contraptions) hook integration.
 * This class references Sable types and must only be loaded after checking that the {@code sable}
 * mod is present. Static blocks stay in the main level; sub-level blocks are addressed by the
 * sub-level UUID and local plot coordinates so the anchor can follow a moving/rotating contraption.
 */
public final class SableHookCompat {
	private SableHookCompat() {
	}

	public record SubLevelHit(UUID subLevelId, BlockPos localBlockPos, Vec3 localHitPoint, Vec3 worldHitPoint,
		Direction localFace, Direction worldFace) {
	}

	/**
	 * {@code Level#clip} is patched by Sable to include sub-levels. A hit inside a sub-level has its
	 * block position and location in that sub-level's plot coordinates, which belong to a plot chunk.
	 */
	public static boolean isSubLevelHit(Level level, BlockHitResult hit) {
		return Sable.HELPER.getContaining(level, hit.getBlockPos()) != null;
	}

	@Nullable
	public static SubLevelHit resolveHit(Level level, BlockHitResult hit) {
		SubLevel subLevel = Sable.HELPER.getContaining(level, hit.getBlockPos());
		if (subLevel == null || subLevel.isRemoved())
			return null;

		Pose3dc pose = subLevel.logicalPose();
		Vec3 localPoint = hit.getLocation();
		Direction localFace = hit.getDirection();
		return new SubLevelHit(subLevel.getUniqueId(), hit.getBlockPos(), localPoint,
			pose.transformPosition(localPoint), localFace, transformDirection(pose, localFace));
	}

	/**
	 * Re-resolves a sub-level anchor against the contraption's current pose and block state.
	 *
	 * @return the anchor with refreshed world-space hit point and face, or {@code null} if it is gone
	 */
	@Nullable
	public static HookAnchor updateAnchor(Level level, HookAnchor anchor) {
		UUID subLevelId = anchor.subLevelId();
		if (subLevelId == null)
			return null;

		SubLevelContainer container = SubLevelContainer.getContainer(level);
		if (container == null)
			return null;
		SubLevel subLevel = container.getSubLevel(subLevelId);
		if (subLevel == null || subLevel.isRemoved())
			return null;

		BlockPos localPos = anchor.blockPos();
		if (!level.isLoaded(localPos) || level.getBlockState(localPos).getCollisionShape(level, localPos).isEmpty())
			return null;

		Pose3dc pose = subLevel.logicalPose();
		Vec3 worldHitPoint = pose.transformPosition(anchor.localHitPoint());
		Direction worldFace = transformDirection(pose, anchor.localFace());
		return anchor.withWorldPose(worldHitPoint, worldFace);
	}

	private static Direction transformDirection(Pose3dc pose, Direction localFace) {
		Vec3 normal = pose.transformNormal(
			new Vec3(localFace.getStepX(), localFace.getStepY(), localFace.getStepZ()));
		if (!Double.isFinite(normal.x) || !Double.isFinite(normal.y) || !Double.isFinite(normal.z)
			|| normal.lengthSqr() < 1.0E-8)
			return localFace;
		return Direction.getNearest(normal.x, normal.y, normal.z);
	}
}
