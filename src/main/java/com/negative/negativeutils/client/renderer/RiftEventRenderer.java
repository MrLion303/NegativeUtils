package com.negative.negativeutils.client.renderer;

import com.negative.negativeutils.NegativeUtilsMod;
import com.negative.negativeutils.RiftEventEntity;
import com.negative.negativeutils.RiftEntity;
import com.negative.negativeutils.client.model.RiftModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class RiftEventRenderer extends MobRenderer<RiftEventEntity, RiftModel<RiftEventEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(NegativeUtilsMod.MOD_ID, "textures/entity/rift.png");

    public RiftEventRenderer(EntityRendererProvider.Context context) {
        super(context, new RiftModel<>(context.bakeLayer(RiftModel.LAYER_LOCATION)), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(RiftEventEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void setupRotations(RiftEventEntity entity, PoseStack poseStack,
                                  float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTicks);
        poseStack.translate(0.0D, RiftEntity.MODEL_CENTER_OFFSET, 0.0D);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.scale(RiftEntity.EXIT_RENDER_SCALE, RiftEntity.EXIT_RENDER_SCALE, RiftEntity.EXIT_RENDER_SCALE);
        poseStack.translate(0.0D, -RiftEntity.MODEL_CENTER_OFFSET, 0.0D);
    }

    @Override
    public boolean shouldRender(RiftEventEntity entity, Frustum frustum,
                                double cameraX, double cameraY, double cameraZ) {
        return frustum.isVisible(entity.getBoundingBox().inflate(12.0D));
    }

    @Override
    protected boolean shouldShowName(RiftEventEntity entity) {
        return false;
    }
}
