package com.alikeork.odm.client;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import com.alikeork.odm.movement.network.OdmVisualPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/**
 * Client-only copies of other players' hooks and blade pose, used for rope rendering and arm animation.
 * Also answers the drawn-handle item model predicate for any player.
 */
public final class OdmClientVisuals {
	private record Visual(boolean blades, Vec3 leftPoint, Vec3 rightPoint) {
	}

	private static final Map<Integer, Visual> VISUALS = new HashMap<>();
	private static final float ROPE_THICKNESS = 0.018F;
	private static final float HOOK_SIZE = 0.055F;
	private static ClientLevel lastLevel;

	private OdmClientVisuals() {
	}

	public static void update(OdmVisualPayload payload) {
		int flags = payload.flags();
		if (flags == 0) {
			VISUALS.remove(payload.entityId());
			return;
		}
		Vec3 left = (flags & OdmVisualPayload.FLAG_LEFT) != 0 ? payload.leftPoint() : null;
		Vec3 right = (flags & OdmVisualPayload.FLAG_RIGHT) != 0 ? payload.rightPoint() : null;
		VISUALS.put(payload.entityId(),
			new Visual((flags & OdmVisualPayload.FLAG_BLADES) != 0, left, right));
	}

	public static void clear() {
		VISUALS.clear();
		lastLevel = null;
	}

	public static void tickLevel(ClientLevel level) {
		if (level != lastLevel) {
			VISUALS.clear();
			lastLevel = level;
		}
	}

	public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
		clear();
	}

	public static boolean holdingBlades(Entity entity) {
		if (!(entity instanceof AbstractClientPlayer))
			return false;
		if (entity == Minecraft.getInstance().player)
			return OdmClientState.holdingBlades();
		Visual visual = VISUALS.get(entity.getId());
		return visual != null && visual.blades();
	}

	public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
		if (!holdingBlades(event.getEntity()))
			return;
		PlayerRenderer renderer = event.getRenderer();
		HumanoidModel<?> model = renderer.getModel();
		model.rightArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
		model.leftArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
	}

	public static void onRenderLevel(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || VISUALS.isEmpty())
			return;
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null)
			return;

		PoseStack poseStack = event.getPoseStack();
		Vec3 camera = event.getCamera().getPosition();
		float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
		MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
		VertexConsumer consumer = null;

		Iterator<Map.Entry<Integer, Visual>> iterator = VISUALS.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<Integer, Visual> entry = iterator.next();
			Visual visual = entry.getValue();
			Entity entity = level.getEntity(entry.getKey());
			if (!(entity instanceof AbstractClientPlayer player)) {
				iterator.remove();
				continue;
			}
			if (visual.leftPoint() == null && visual.rightPoint() == null)
				continue;

			double px = Mth.lerp(partial, player.xo, player.getX());
			double py = Mth.lerp(partial, player.yo, player.getY());
			double pz = Mth.lerp(partial, player.zo, player.getZ());
			double yaw = Math.toRadians(player.getPreciseBodyRotation(partial));
			double rightX = -Math.cos(yaw);
			double rightZ = -Math.sin(yaw);
			double handY = py + player.getBbHeight() * 0.78;
			if (consumer == null) {
				poseStack.pushPose();
				poseStack.translate(-camera.x, -camera.y, -camera.z);
				consumer = buffers.getBuffer(RenderType.lines());
			}
			if (visual.leftPoint() != null)
				drawTether(poseStack, consumer, px + rightX * 0.27, handY, pz + rightZ * 0.27, visual.leftPoint());
			if (visual.rightPoint() != null)
				drawTether(poseStack, consumer, px - rightX * 0.27, handY, pz - rightZ * 0.27, visual.rightPoint());
		}
		if (consumer != null) {
			buffers.endBatch(RenderType.lines());
			poseStack.popPose();
		}
	}

	private static void drawTether(PoseStack poseStack, VertexConsumer consumer, double sx, double sy, double sz,
		Vec3 point) {
		double ex = point.x;
		double ey = point.y;
		double ez = point.z;
		LevelRenderer.renderLineBox(poseStack, consumer,
			Math.min(sx, ex) - ROPE_THICKNESS, Math.min(sy, ey) - ROPE_THICKNESS, Math.min(sz, ez) - ROPE_THICKNESS,
			Math.max(sx, ex) + ROPE_THICKNESS, Math.max(sy, ey) + ROPE_THICKNESS, Math.max(sz, ez) + ROPE_THICKNESS,
			0.86F, 0.9F, 0.92F, 1.0F);
		LevelRenderer.renderLineBox(poseStack, consumer,
			ex - HOOK_SIZE, ey - HOOK_SIZE, ez - HOOK_SIZE, ex + HOOK_SIZE, ey + HOOK_SIZE, ez + HOOK_SIZE,
			0.64F, 0.33F, 0.28F, 1.0F);
	}
}
