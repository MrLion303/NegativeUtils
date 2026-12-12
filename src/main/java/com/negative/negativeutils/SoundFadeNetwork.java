package com.negative.negativeutils;

import com.negative.negativeutils.client.SoundFadeClientHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

/** Envía al cliente la categoría y el identificador de los sonidos que debe atenuar. */
public final class SoundFadeNetwork {
    private static final String PROTOCOL_VERSION = "1";

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(NegativeUtilsMod.MOD_ID, "sound_fade"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static boolean registered;

    private SoundFadeNetwork() {
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }
        registered = true;

        CHANNEL.registerMessage(
                0,
                FadeSoundPacket.class,
                FadeSoundPacket::encode,
                FadeSoundPacket::decode,
                FadeSoundPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }

    public static void fade(
            ServerPlayer player,
            SoundSource category,
            ResourceLocation sound
    ) {
        CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new FadeSoundPacket(category, sound)
        );
    }

    private record FadeSoundPacket(SoundSource category, ResourceLocation sound) {
        private static void encode(FadeSoundPacket packet, FriendlyByteBuf buffer) {
            buffer.writeBoolean(packet.category != null);
            if (packet.category != null) {
                buffer.writeEnum(packet.category);
            }

            buffer.writeBoolean(packet.sound != null);
            if (packet.sound != null) {
                buffer.writeResourceLocation(packet.sound);
            }
        }

        private static FadeSoundPacket decode(FriendlyByteBuf buffer) {
            SoundSource category = buffer.readBoolean()
                    ? buffer.readEnum(SoundSource.class)
                    : null;
            ResourceLocation sound = buffer.readBoolean()
                    ? buffer.readResourceLocation()
                    : null;
            return new FadeSoundPacket(category, sound);
        }

        private static void handle(
                FadeSoundPacket packet,
                Supplier<NetworkEvent.Context> contextSupplier
        ) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT,
                    () -> () -> SoundFadeClientHandler.startFade(
                            packet.category,
                            packet.sound
                    )
            ));
            context.setPacketHandled(true);
        }
    }
}
