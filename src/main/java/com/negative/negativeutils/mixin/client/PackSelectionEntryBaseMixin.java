package com.negative.negativeutils.mixin.client;

import com.negative.negativeutils.LockedPackConfig;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(targets = "net.minecraft.client.gui.screens.packs.PackSelectionModel$EntryBase")
abstract class PackSelectionEntryBaseMixin {
    @Shadow @Final private Pack pack;
    @Shadow protected abstract List<Pack> getSelfList();

    @Inject(method = "isRequired", at = @At("HEAD"), cancellable = true)
    private void negativeutils$showUnlockControls(CallbackInfoReturnable<Boolean> callback) {
        if (negativeutils$isLockedActive()) callback.setReturnValue(false);
    }

    @Inject(method = "isFixedPosition", at = @At("HEAD"), cancellable = true)
    private void negativeutils$showMoveControls(CallbackInfoReturnable<Boolean> callback) {
        if (negativeutils$isLockedActive()) callback.setReturnValue(false);
    }

    @Inject(method = "canMoveUp", at = @At("HEAD"), cancellable = true)
    private void negativeutils$showMoveUpLock(CallbackInfoReturnable<Boolean> callback) {
        if (negativeutils$isLockedActive()) callback.setReturnValue(true);
        else if (negativeutils$hasLockedNeighbor(-1)) callback.setReturnValue(false);
    }

    @Inject(method = "canMoveDown", at = @At("HEAD"), cancellable = true)
    private void negativeutils$showMoveDownLock(CallbackInfoReturnable<Boolean> callback) {
        if (negativeutils$isLockedActive()) callback.setReturnValue(true);
        else if (negativeutils$hasLockedNeighbor(1)) callback.setReturnValue(false);
    }

    @Inject(method = "toggleSelection", at = @At("HEAD"), cancellable = true)
    private void negativeutils$preventToggle(CallbackInfo callback) {
        if (negativeutils$isLockedActive()) callback.cancel();
    }

    @Inject(method = "move", at = @At("HEAD"), cancellable = true)
    private void negativeutils$preventMove(int offset, CallbackInfo callback) {
        if (negativeutils$isLockedActive()) callback.cancel();
    }

    @Inject(method = "moveUp", at = @At("HEAD"), cancellable = true)
    private void negativeutils$preventMoveUp(CallbackInfo callback) {
        if (negativeutils$isLockedActive()) callback.cancel();
    }

    @Inject(method = "moveDown", at = @At("HEAD"), cancellable = true)
    private void negativeutils$preventMoveDown(CallbackInfo callback) {
        if (negativeutils$isLockedActive()) callback.cancel();
    }

    private boolean negativeutils$isLockedActive() {
        return ((PackSelectionModel.Entry) (Object) this).isSelected()
                && LockedPackConfig.isConfigured(pack.getId());
    }

    private boolean negativeutils$hasLockedNeighbor(int offset) {
        if (!((PackSelectionModel.Entry) (Object) this).isSelected()) return false;
        List<Pack> selected = getSelfList();
        int index = selected.indexOf(pack);
        int neighborIndex = index + offset;
        return index >= 0 && neighborIndex >= 0 && neighborIndex < selected.size()
                && LockedPackConfig.isConfigured(selected.get(neighborIndex).getId());
    }
}
