package com.negative.negativeutils.client;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;

import com.negative.negativeutils.mixin.client.SoundEngineMixin;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

/** Administra el fade de sonidos activos en el cliente. */
public final class SoundFadeClientHandler {
    private static final long FADE_DURATION_NANOS = 1_000_000_000L;

    private static final List<FadeRequest> PENDING = new ArrayList<>();
    private static final Map<SoundInstance, FadeState> FADING = new IdentityHashMap<>();

    private SoundFadeClientHandler() {
    }

    public static void startFade(SoundSource category, ResourceLocation sound) {
        PENDING.add(new FadeRequest(category, sound));
    }

    public static void tick(
            SoundEngine soundEngine,
            Map<SoundInstance, ChannelAccess.ChannelHandle> channels,
            ToDoubleFunction<SoundInstance> volumeGetter
    ) {
        if (PENDING.isEmpty() && FADING.isEmpty()) {
            return;
        }

        long now = System.nanoTime();

        if (!PENDING.isEmpty()) {
            List<FadeRequest> requests = new ArrayList<>(PENDING);
            PENDING.clear();

            List<SoundInstance> activeSounds = new ArrayList<>(channels.keySet());
            for (FadeRequest request : requests) {
                for (SoundInstance sound : activeSounds) {
                    if (!request.matches(sound)) {
                        continue;
                    }

                    FadeState current = FADING.get(sound);
                    float startGain = current == null ? 1.0F : current.gainAt(now);
                    if (startGain > 0.0F) {
                        FADING.put(sound, new FadeState(now, startGain));
                    }
                }
            }
        }

        Iterator<Map.Entry<SoundInstance, FadeState>> iterator =
                FADING.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<SoundInstance, FadeState> entry = iterator.next();
            SoundInstance sound = entry.getKey();
            ChannelAccess.ChannelHandle channelHandle = channels.get(sound);

            if (channelHandle == null || channelHandle.isStopped()) {
                iterator.remove();
                continue;
            }

            float gain = entry.getValue().gainAt(now);
            if (gain <= 0.0F) {
                soundEngine.stop(sound);
                iterator.remove();
                continue;
            }

            float currentVolume = (float) Math.max(
                    0.0D,
                    volumeGetter.applyAsDouble(sound)
            );
            float fadedVolume = currentVolume * gain;
            channelHandle.execute(channel -> channel.setVolume(fadedVolume));
        }
    }

    private record FadeRequest(SoundSource category, ResourceLocation sound) {
        private boolean matches(SoundInstance instance) {
            return (category == null || instance.getSource() == category)
                    && (sound == null || instance.getLocation().equals(sound));
        }
    }

    private record FadeState(long startedAtNanos, float startGain) {
        private float gainAt(long now) {
            long elapsed = Math.max(0L, now - startedAtNanos);
            float progress = Math.min(
                    1.0F,
                    elapsed / (float) FADE_DURATION_NANOS
            );
            return startGain * (1.0F - progress);
        }
    }
}
