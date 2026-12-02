package com.negative.negativeutils.client;

import com.negative.negativeutils.ModBlocks;
import com.negative.negativeutils.NegativeUtilsMod;
import com.negative.negativeutils.client.renderer.DecorativeGatewayRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = NegativeUtilsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PortalBlockClientEvents {
    private PortalBlockClientEvents() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlocks.DECORATIVE_GATEWAY_BLOCK_ENTITY.get(),
                DecorativeGatewayRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayers(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.PORTAL_TIEMPO_BLOCK.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.PORTAL_ALMA_BLOCK.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.PORTAL_ESPACIO_BLOCK.get(), RenderType.translucent());
        });
    }
}
