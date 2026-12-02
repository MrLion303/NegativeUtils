package com.negative.negativeutils.client.renderer;

import com.negative.negativeutils.DecorativeGatewayBlockEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.TheEndPortalRenderer;

public final class DecorativeGatewayRenderer extends TheEndPortalRenderer<DecorativeGatewayBlockEntity> {
    public DecorativeGatewayRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected RenderType renderType() {
        return RenderType.endGateway();
    }
}
