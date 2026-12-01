package com.negative.negativeutils.mixin.client;

import com.negative.negativeutils.LockedPackConfig;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

@Mixin(PackSelectionModel.class)
abstract class PackSelectionModelMixin {
    @Shadow
    @Final
    List<Pack> selected;

    @Inject(method = "getSelected", at = @At("HEAD"))
    private void negativeutils$sortLockedPacks(CallbackInfoReturnable<Stream<PackSelectionModel.Entry>> callback) {
        LockedPackConfig.reload();
        LockedPackConfig.sortSelected(selected);
    }
}
