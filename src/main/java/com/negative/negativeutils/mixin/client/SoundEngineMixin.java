package com.negative.negativeutils.mixin.client;

import java.util.Map;

import com.negative.negativeutils.client.SoundFadeClientHandler;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundEngine.class)
abstract class SoundEngineMixin {
    @Shadow
    @Final
    private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;

    @Invoker("calculateVolume")
    protected abstract float negativeutils$calculateVolume(SoundInstance sound);

    @Inject(method = "tick", at = @At("TAIL"))
    private void negativeutils$updateSoundFades(boolean paused, CallbackInfo callback) {
        SoundFadeClientHandler.tick(
                (SoundEngine) (Object) this,
                instanceToChannel,
                this::negativeutils$calculateVolume
        );
    }
}
