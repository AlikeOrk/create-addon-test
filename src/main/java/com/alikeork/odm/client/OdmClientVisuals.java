package com.alikeork.odm.client;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import com.alikeork.odm.movement.network.OdmVisualPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.Direction;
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
	private record Visual(int flags, @Nullable Vec3 leftPoint, @Nullable Direction leftFace,
		@Nullable Vec3 rightPoint, @Nullable Direction rightFace) {
	}

	private static final Map<Integer, Visual> VISUALS = new HashMap<>();
	private static final float ROPE_HALF_WIDTH = 0.04F;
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
		Direction leftFace = left != null && payload.leftFace() != null ? payload.leftFace() : Direction.UP;
		Vec3 right = (flags & OdmVisualPayload.FLAG_RIGHT) != 0 ? payload.rightPoint() : null;
		Direction rightFace = right != null && payload.rightFace() != null ? payload.rightFace() : Direction.UP;
		VISUALS.put(payload.entityId(), new Visual(flags, left, leftFace, right, rightFace));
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
		return visual != null && (visual.flags() & OdmVisualPayload.FLAG_BLADES) != 0;
	}

	public static int equipmentFlags(Entity entity) {
		if (!(entity instanceof AbstractClientPlayer))
			return 0;
		Visual visual = VISUALS.get(entity.getId());
		if (visual == null)
			return 0;
		return visual.flags() & (OdmVisualPayload.FLAG_CHEST | OdmVisualPayload.FLAG_WAIST
			| OdmVisualPayload.FLAG_LEGS | OdmVisualPayload.FLAG_GEAR);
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
		Matrix4f matrix = null;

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
			// Unit vector pointing to the player's right side.
			double rightX = -Math.cos(yaw);
			double rightZ = -Math.sin(yaw);
			double pelvisY = py + player.getBbHeight() * 0.52;
			double lateral = 0.24;
			if (consumer == null) {
				poseStack.pushPose();
				poseStack.translate(-camera.x, -camera.y, -camera.z);
				consumer = buffers.getBuffer(RenderType.debugQuads());
				matrix = poseStack.last().pose();
			}
			// Left hook rope leaves the left pelvis edge (opposite of the right vector).
			if (visual.leftPoint() != null)
				drawHookAndRope(consumer, matrix, px - rightX * lateral, pelvisY, pz - rightZ * lateral,
					visual.leftPoint(), visual.leftFace() != null ? visual.leftFace() : Direction.UP, camera);
			// Right hook rope leaves the right pelvis edge.
			if (visual.rightPoint() != null)
				drawHookAndRope(consumer, matrix, px + rightX * lateral, pelvisY, pz + rightZ * lateral,
					visual.rightPoint(), visual.rightFace() != null ? visual.rightFace() : Direction.UP, camera);
		}
		if (consumer != null) {
			buffers.endBatch(RenderType.debugQuads());
			poseStack.popPose();
		}
	}

	private static void drawHookAndRope(VertexConsumer consumer, Matrix4f matrix, double sx, double sy, double sz,
		Vec3 anchor, Direction face, Vec3 camera) {
		double nx = face.getStepX();
		double ny = face.getStepY();
		double nz = face.getStepZ();
		// The rope meets the claw slightly outside the surface instead of ending inside the block.
		double ex = anchor.x + nx * 0.14;
		double ey = anchor.y + ny * 0.14;
		double ez = anchor.z + nz * 0.14;

		// Camera-facing ribbon so the rope is visible from any angle and direction.
		double dx = ex - sx;
		double dy = ey - sy;
		double dz = ez - sz;
		double mx = (sx + ex) * 0.5;
		double my = (sy + ey) * 0.5;
		double mz = (sz + ez) * 0.5;
		double vx = camera.x - mx;
		double vy = camera.y - my;
		double vz = camera.z - mz;
		double cx = dy * vz - dz * vy;
		double cy = dz * vx - dx * vz;
		double cz = dx * vy - dy * vx;
		double cl = Math.sqrt(cx * cx + cy * cy + cz * cz);
		if (cl < 1.0E-5) {
			cx = -dz;
			cy = 0.0;
			cz = dx;
			cl = Math.sqrt(cx * cx + cz * cz);
			if (cl < 1.0E-5) {
				cx = 1.0;
				cy = 0.0;
				cz = 0.0;
				cl = 1.0;
			}
		}
		double ox = cx / cl * ROPE_HALF_WIDTH;
		double oy = cy / cl * ROPE_HALF_WIDTH;
		double oz = cz / cl * ROPE_HALF_WIDTH;
		addQuad(consumer, matrix,
			sx - ox, sy - oy, sz - oz,
			sx + ox, sy + oy, sz + oz,
			ex + ox, ey + oy, ez + oz,
			ex - ox, ey - oy, ez - oz,
			0.9F, 0.95F, 1.0F, 1.0F);

		// Perpendicular axes for the axis-aligned block face.
		double ux;
		double uy;
		double uz;
		double vx2;
		double vy2;
		double vz2;
		if (nx != 0.0) {
			ux = 0.0;
			uy = 1.0;
			uz = 0.0;
			vx2 = 0.0;
			vy2 = 0.0;
			vz2 = 1.0;
		} else if (ny != 0.0) {
			ux = 1.0;
			uy = 0.0;
			uz = 0.0;
			vx2 = 0.0;
			vy2 = 0.0;
			vz2 = 1.0;
		} else {
			ux = 1.0;
			uy = 0.0;
			uz = 0.0;
			vx2 = 0.0;
			vy2 = 1.0;
			vz2 = 0.0;
		}

		// Shaft protruding from the surface.
		double shaftX = anchor.x + nx * 0.1;
		double shaftY = anchor.y + ny * 0.1;
		double shaftZ = anchor.z + nz * 0.1;
		addCuboid(consumer, matrix, shaftX, shaftY, shaftZ,
			ux * 0.03, uy * 0.03, uz * 0.03,
			vx2 * 0.03, vy2 * 0.03, vz2 * 0.03,
			nx * 0.1, ny * 0.1, nz * 0.1,
			0.24F, 0.28F, 0.33F, 1.0F);

		// Crossed claws near the outer tip.
		double clawX = anchor.x + nx * 0.19;
		double clawY = anchor.y + ny * 0.19;
		double clawZ = anchor.z + nz * 0.19;
		addCuboid(consumer, matrix, clawX, clawY, clawZ,
			ux * 0.09, uy * 0.09, uz * 0.09,
			vx2 * 0.026, vy2 * 0.026, vz2 * 0.026,
			nx * 0.026, ny * 0.026, nz * 0.026,
			0.72F, 0.78F, 0.84F, 1.0F);
		addCuboid(consumer, matrix, clawX, clawY, clawZ,
			ux * 0.026, uy * 0.026, uz * 0.026,
			vx2 * 0.08, vy2 * 0.08, vz2 * 0.08,
			nx * 0.026, ny * 0.026, nz * 0.026,
			0.72F, 0.78F, 0.84F, 1.0F);
		addCuboid(consumer, matrix, anchor.x + nx * 0.235, anchor.y + ny * 0.235, anchor.z + nz * 0.235,
			ux * 0.024, uy * 0.024, uz * 0.024,
			vx2 * 0.024, vy2 * 0.024, vz2 * 0.024,
			nx * 0.024, ny * 0.024, nz * 0.024,
			0.94F, 0.97F, 1.0F, 1.0F);
	}

	private static void addCuboid(VertexConsumer consumer, Matrix4f matrix, double cx, double cy, double cz,
		double ux, double uy, double uz, double vx, double vy, double vz, double wx, double wy, double wz,
		float r, float g, float b, float a) {
		double[] p = new double[24];
		int i = 0;
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sy = -1; sy <= 1; sy += 2) {
				for (int sz = -1; sz <= 1; sz += 2) {
					p[i++] = cx + sx * ux + sy * vx + sz * wx;
					p[i++] = cy + sx * uy + sy * vy + sz * wy;
					p[i++] = cz + sx * uz + sy * vz + sz * wz;
				}
			}
		}
		// Corner index bits: ix * 4 + iy * 2 + iz.
		addFace(consumer, matrix, p, 0, 1, 3, 2, r, g, b, a);
		addFace(consumer, matrix, p, 4, 5, 7, 6, r, g, b, a);
		addFace(consumer, matrix, p, 0, 1, 5, 4, r, g, b, a);
		addFace(consumer, matrix, p, 2, 3, 7, 6, r, g, b, a);
		addFace(consumer, matrix, p, 0, 2, 6, 4, r, g, b, a);
		addFace(consumer, matrix, p, 1, 3, 7, 5, r, g, b, a);
	}

	private static void addFace(VertexConsumer consumer, Matrix4f matrix, double[] p,
		int a, int b, int c, int d, float r, float g, float bl, float alpha) {
		addQuad(consumer, matrix,
			p[a * 3], p[a * 3 + 1], p[a * 3 + 2],
			p[b * 3], p[b * 3 + 1], p[b * 3 + 2],
			p[c * 3], p[c * 3 + 1], p[c * 3 + 2],
			p[d * 3], p[d * 3 + 1], p[d * 3 + 2],
			r, g, bl, alpha);
	}

	private static void addQuad(VertexConsumer consumer, Matrix4f matrix,
		double x1, double y1, double z1,
		double x2, double y2, double z2,
		double x3, double y3, double z3,
		double x4, double y4, double z4,
		float r, float g, float b, float a) {
		consumer.addVertex(matrix, (float) x1, (float) y1, (float) z1).setColor(r, g, b, a);
		consumer.addVertex(matrix, (float) x2, (float) y2, (float) z2).setColor(r, g, b, a);
		consumer.addVertex(matrix, (float) x3, (float) y3, (float) z3).setColor(r, g, b, a);
		consumer.addVertex(matrix, (float) x4, (float) y4, (float) z4).setColor(r, g, b, a);
	}
}
