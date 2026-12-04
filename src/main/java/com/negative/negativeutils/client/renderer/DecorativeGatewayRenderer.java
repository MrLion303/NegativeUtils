package com.negative.negativeutils.client.renderer;

import com.negative.negativeutils.DecorativeGatewayBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/**
 * Dibuja el cubo decorativo directamente con la capa endGateway.
 * No reutiliza la geometría de portal: las seis caras reciben la misma capa.
 */
public final class DecorativeGatewayRenderer implements BlockEntityRenderer<DecorativeGatewayBlockEntity> {
    public DecorativeGatewayRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(DecorativeGatewayBlockEntity blockEntity, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        VertexConsumer vertices = buffer.getBuffer(RenderType.endGateway());
        PoseStack.Pose pose = poseStack.last();
        int light = LightTexture.FULL_BRIGHT;

        if (blockEntity.shouldRenderFace(Direction.DOWN)) {
            vertex(vertices, pose, 0, 0, 1, light);
            vertex(vertices, pose, 0, 0, 0, light);
            vertex(vertices, pose, 1, 0, 0, light);
            vertex(vertices, pose, 1, 0, 1, light);
        }
        if (blockEntity.shouldRenderFace(Direction.UP)) {
            vertex(vertices, pose, 0, 1, 0, light);
            vertex(vertices, pose, 0, 1, 1, light);
            vertex(vertices, pose, 1, 1, 1, light);
            vertex(vertices, pose, 1, 1, 0, light);
        }
        if (blockEntity.shouldRenderFace(Direction.NORTH)) {
            vertex(vertices, pose, 0, 0, 0, light);
            vertex(vertices, pose, 0, 1, 0, light);
            vertex(vertices, pose, 1, 1, 0, light);
            vertex(vertices, pose, 1, 0, 0, light);
        }
        if (blockEntity.shouldRenderFace(Direction.SOUTH)) {
            vertex(vertices, pose, 1, 0, 1, light);
            vertex(vertices, pose, 1, 1, 1, light);
            vertex(vertices, pose, 0, 1, 1, light);
            vertex(vertices, pose, 0, 0, 1, light);
        }
        if (blockEntity.shouldRenderFace(Direction.WEST)) {
            vertex(vertices, pose, 0, 0, 1, light);
            vertex(vertices, pose, 0, 1, 1, light);
            vertex(vertices, pose, 0, 1, 0, light);
            vertex(vertices, pose, 0, 0, 0, light);
        }
        if (blockEntity.shouldRenderFace(Direction.EAST)) {
            vertex(vertices, pose, 1, 0, 0, light);
            vertex(vertices, pose, 1, 1, 0, light);
            vertex(vertices, pose, 1, 1, 1, light);
            vertex(vertices, pose, 1, 0, 1, light);
        }
    }

    private static void vertex(VertexConsumer vertices, PoseStack.Pose pose,
                               float x, float y, float z, int packedLight) {
        vertices.vertex(pose.pose(), x, y, z)
                .color(255, 255, 255, 255)
                .uv(x, z)
                .overlayCoords(0)
                .uv2(packedLight)
                .endVertex();
    }
}
