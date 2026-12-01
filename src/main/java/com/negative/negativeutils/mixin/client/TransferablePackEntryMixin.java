package com.negative.negativeutils.mixin.client;

import com.negative.negativeutils.NegativeUtilsMod;
import com.negative.negativeutils.LockedPackConfig;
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

    @Shadow
    @Final
    private PackSelectionModel.Entry pack;

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
            )
    )
    private void negativeutils$replaceActionIcon(
            GuiGraphics graphics,
            ResourceLocation sprite,
            int x,
            int y,
            int width,
            int height
    ) {
        if (pack.isSelected() && LockedPackConfig.isConfigured(pack.getId())) {
            graphics.blit(LOCK_TEXTURE, x, y, 0.0F, 0.0F, width, height, 12, 12);
        } else {
            graphics.blitSprite(sprite, x, y, width, height);
        }
    }
}
