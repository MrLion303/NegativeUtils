package com.negative.negativeutils.mixin.client;

import com.negative.negativeutils.LockedPackConfig;
import com.negative.negativeutils.NegativeUtilsMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TransferableSelectionList.PackEntry.class)
abstract class TransferablePackEntryMixin {
    private static final ResourceLocation LOCK_TEXTURE =
            new ResourceLocation(NegativeUtilsMod.MOD_ID, "textures/gui/lock.png");
    private static final ResourceLocation ACTION_TEXTURE =
            new ResourceLocation("textures/gui/resource_packs.png");

    @Shadow
    @Final
    private PackSelectionModel.Entry pack;

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"
            )
    )
    private void negativeutils$replaceActionIcon(
            GuiGraphics graphics,
            ResourceLocation texture,
            int x,
            int y,
            float u,
            float v,
            int width,
            int height,
            int textureWidth,
            int textureHeight
    ) {
        if (texture.equals(ACTION_TEXTURE)
                && pack.isSelected()
                && LockedPackConfig.isConfigured(pack.getId())) {
            int lockX = x + 2;
            int lockY = y + 2;

            if (u == 32.0F) {
                // Quitar: zona izquierda del icono.
                lockY = y + 10;
            } else if (u == 96.0F) {
                // Subir: zona superior derecha.
                lockX = x + 18;
            } else if (u == 64.0F) {
                // Bajar: zona inferior derecha.
                lockX = x + 18;
                lockY = y + 18;
            } else {
                graphics.blit(texture, x, y, u, v, width, height, textureWidth, textureHeight);
                return;
            }

            graphics.blit(LOCK_TEXTURE, lockX, lockY, 0.0F, 0.0F, 12, 12, 12, 12);
            return;
        }

        graphics.blit(texture, x, y, u, v, width, height, textureWidth, textureHeight);
    }
}
