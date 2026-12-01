package com.negative.negativeutils.mixin.client;

import com.negative.negativeutils.LockedPackConfig;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.screens.packs.PackSelectionModel$SelectedPackEntry")
abstract class PackSelectionSelectedEntryMixin {
    @Inject(method = "unselect", at = @At("HEAD"), cancellable = true)
    private void negativeutils$preventUnselect(CallbackInfo callback) {
        PackSelectionModel.Entry entry = (PackSelectionModel.Entry) (Object) this;
        if (entry.isSelected() && LockedPackConfig.isConfigured(entry.getId())) {
            callback.cancel();
        }
    }
}
