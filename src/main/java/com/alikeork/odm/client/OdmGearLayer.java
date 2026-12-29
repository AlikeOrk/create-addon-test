package com.alikeork.odm.client;

import com.alikeork.odm.OdmMod;
import com.alikeork.odm.movement.network.OdmVisualPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders worn ODM harness pieces. Belts, harness and leg straps are flat skin-UV layers slightly
 * inflated above every skin layer; the ODM unit and blade boxes are a real 3D model at the hips/back.
 */
public final class OdmGearLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public static final ModelLayerLocation OVERLAY_LAYER =
		new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "wearable_overlay"), "main");
	public static final ModelLayerLocation GEAR_LAYER =
		new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "gear_model"), "main");

	private static final ResourceLocation CHEST_TEXTURE =
		ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "textures/entity/layers/chest_harness.png");
	private static final ResourceLocation WAIST_TEXTURE =
		ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "textures/entity/layers/waist_belt.png");
	private static final ResourceLocation LEG_TEXTURE =
		ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "textures/entity/layers/leg_straps.png");
	private static final ResourceLocation GEAR_TEXTURE =
		ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "textures/entity/gear_model.png");

	private final ModelPart overlayBody;
	private final ModelPart overlayLeftLeg;
	private final ModelPart overlayRightLeg;
	private final ModelPart gearBody;

	public OdmGearLayer(PlayerRenderer parent, ModelPart overlayRoot, ModelPart gearRoot) {
		super(parent);
		this.overlayBody = overlayRoot.getChild("body");
		this.overlayLeftLeg = overlayRoot.getChild("left_leg");
		this.overlayRightLeg = overlayRoot.getChild("right_leg");
		this.gearBody = gearRoot.getChild("body");
	}

	public static LayerDefinition createOverlayLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		CubeDeformation inflate = new CubeDeformation(0.45F);
		root.addOrReplaceChild("body",
			CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, inflate),
			PartPose.ZERO);
		root.addOrReplaceChild("left_leg",
			CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, inflate),
			PartPose.offset(1.9F, 12.0F, 0.0F));
		root.addOrReplaceChild("right_leg",
			CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, inflate),
			PartPose.offset(-1.9F, 12.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createGearLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body",
			CubeListBuilder.create()
				// Rounded core housing behind the lower torso.
				.texOffs(0, 48).addBox(-3.0F, 6.2F, 1.8F, 6.0F, 4.0F, 2.0F)
				.texOffs(18, 48).addBox(-2.5F, 5.4F, 2.0F, 5.0F, 1.0F, 2.0F)
				.texOffs(18, 48).addBox(-2.5F, 10.0F, 2.0F, 5.0F, 1.0F, 2.0F)
				.texOffs(36, 48).addBox(-4.0F, 6.2F, 1.9F, 1.0F, 4.0F, 2.0F)
				.texOffs(36, 48).addBox(3.0F, 6.2F, 1.9F, 1.0F, 4.0F, 2.0F)
				.texOffs(44, 48).addBox(2.8F, 8.4F, 1.5F, 2.0F, 1.0F, 2.0F)
				.texOffs(44, 48).addBox(-4.8F, 8.4F, 1.5F, 2.0F, 1.0F, 2.0F)
				// Vertical gas tank on the back with rounded ends and brass bands.
				.texOffs(48, 0).addBox(-1.5F, 6.2F, 3.4F, 3.0F, 5.0F, 2.0F)
				.texOffs(48, 10).addBox(-1.5F, 5.2F, 3.4F, 3.0F, 1.0F, 2.0F)
				.texOffs(48, 10).addBox(-1.5F, 11.2F, 3.4F, 3.0F, 1.0F, 2.0F)
				.texOffs(48, 16).addBox(-1.0F, 4.4F, 3.9F, 2.0F, 1.0F, 1.0F)
				.texOffs(48, 16).addBox(-1.0F, 12.2F, 3.9F, 2.0F, 1.0F, 1.0F)
				.texOffs(48, 22).addBox(-2.0F, 7.0F, 3.2F, 4.0F, 1.0F, 3.0F)
				.texOffs(48, 22).addBox(-2.0F, 9.6F, 3.2F, 4.0F, 1.0F, 3.0F),
			PartPose.ZERO);
		// Thicker wooden blade boxes, tilted backwards in the YZ plane and flared slightly outwards.
		body.addOrReplaceChild("left_box",
			CubeListBuilder.create()
				.texOffs(0, 0).addBox(-1.5F, 0.0F, -2.5F, 3.0F, 8.0F, 5.0F)
				.texOffs(18, 0).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 1.0F, 4.0F)
				.texOffs(18, 0).addBox(-1.5F, 8.0F, -2.0F, 3.0F, 1.0F, 4.0F)
				.texOffs(0, 55).addBox(-2.0F, 2.6F, -3.0F, 4.0F, 1.0F, 6.0F)
				.texOffs(0, 55).addBox(-2.0F, 5.0F, -3.0F, 4.0F, 1.0F, 6.0F),
			PartPose.offsetAndRotation(5.0F, 8.6F, 0.6F, 0.38F, 0.0F, -0.06F));
		body.addOrReplaceChild("right_box",
			CubeListBuilder.create()
				.texOffs(0, 0).addBox(-1.5F, 0.0F, -2.5F, 3.0F, 8.0F, 5.0F)
				.texOffs(18, 0).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 1.0F, 4.0F)
				.texOffs(18, 0).addBox(-1.5F, 8.0F, -2.0F, 3.0F, 1.0F, 4.0F)
				.texOffs(0, 55).addBox(-2.0F, 2.6F, -3.0F, 4.0F, 1.0F, 6.0F)
				.texOffs(0, 55).addBox(-2.0F, 5.0F, -3.0F, 4.0F, 1.0F, 6.0F),
			PartPose.offsetAndRotation(-5.0F, 8.6F, 0.6F, 0.38F, 0.0F, 0.06F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
		AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
		float netHeadYaw, float headPitch) {
		int flags = OdmClientVisuals.equipmentFlags(player);
		if (flags == 0)
			return;

		PlayerModel<AbstractClientPlayer> parent = getParentModel();
		overlayBody.copyFrom(parent.body);
		overlayLeftLeg.copyFrom(parent.leftLeg);
		overlayRightLeg.copyFrom(parent.rightLeg);

		if ((flags & OdmVisualPayload.FLAG_CHEST) != 0)
			overlayBody.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(CHEST_TEXTURE)),
				packedLight, OverlayTexture.NO_OVERLAY);
		if ((flags & OdmVisualPayload.FLAG_WAIST) != 0)
			overlayBody.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(WAIST_TEXTURE)),
				packedLight, OverlayTexture.NO_OVERLAY);
		if ((flags & OdmVisualPayload.FLAG_LEGS) != 0) {
			VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(LEG_TEXTURE));
			overlayLeftLeg.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
			overlayRightLeg.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
		}
		if ((flags & OdmVisualPayload.FLAG_GEAR) != 0) {
			gearBody.copyFrom(parent.body);
			gearBody.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(GEAR_TEXTURE)),
				packedLight, OverlayTexture.NO_OVERLAY);
		}
	}
}
