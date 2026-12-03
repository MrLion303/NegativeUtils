package com.negative.negativeutils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;
import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class AnnouncementNetwork {
    private static final String PROTOCOL = "2";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(NegativeUtilsMod.MOD_ID, "announcements"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static boolean registered;

    private AnnouncementNetwork() {}

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.registerMessage(0, RequestPacket.class, RequestPacket::encode, RequestPacket::decode, RequestPacket::handle);
        CHANNEL.registerMessage(1, SavePacket.class, SavePacket::encode, SavePacket::decode, SavePacket::handle);
        CHANNEL.registerMessage(2, DeletePacket.class, DeletePacket::encode, DeletePacket::decode, DeletePacket::handle);
        CHANNEL.registerMessage(3, OpenPacket.class, OpenPacket::encode, OpenPacket::decode, OpenPacket::handle);
        CHANNEL.registerMessage(4, SyncPacket.class, SyncPacket::encode, SyncPacket::decode, SyncPacket::handle);
        CHANNEL.registerMessage(5, NewAnnouncementPacket.class, NewAnnouncementPacket::encode,
                NewAnnouncementPacket::decode, NewAnnouncementPacket::handle);
        CHANNEL.registerMessage(6, MarkReadPacket.class, MarkReadPacket::encode,
                MarkReadPacket::decode, MarkReadPacket::handle);
        CHANNEL.registerMessage(7, ReadSyncPacket.class, ReadSyncPacket::encode,
                ReadSyncPacket::decode, ReadSyncPacket::handle);
    }

    public static void requestAnnouncements() {
        CHANNEL.sendToServer(new RequestPacket());
    }

    public static void openPlayerMenu(ServerPlayer player) {
        syncToPlayer(player);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenPacket(false));
    }

    public static void openAdminMenu(ServerPlayer player) {
        if (!player.hasPermissions(2)) return;
        syncToPlayer(player);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenPacket(true));
    }

    public static void syncAll(AnnouncementSavedData data) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), new SyncPacket(data.getAnnouncements()));
    }

    private static void syncToPlayer(ServerPlayer player) {
        syncStateToPlayer(player);
    }

    private static void notifyNewAnnouncement() {
        CHANNEL.send(PacketDistributor.ALL.noArg(), new NewAnnouncementPacket());
    }

    public static void save(UUID id, String title, String summary, String body) {
        CHANNEL.sendToServer(new SavePacket(id, title, summary, body));
    }

    public static void delete(UUID id) {
        CHANNEL.sendToServer(new DeletePacket(id));
    }

    public static void markRead(UUID id) {
        if (id != null) CHANNEL.sendToServer(new MarkReadPacket(id));
    }

    private static void syncStateToPlayer(ServerPlayer player) {
        AnnouncementSavedData announcements = AnnouncementSavedData.get(player.getServer());
        AnnouncementReadSavedData reads = AnnouncementReadSavedData.get(player.getServer());
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncPacket(announcements.getAnnouncements()));
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ReadSyncPacket(reads.readIds(player.getUUID())));
    }

    private record RequestPacket() {
        static void encode(RequestPacket packet, FriendlyByteBuf buffer) {}
        static RequestPacket decode(FriendlyByteBuf buffer) { return new RequestPacket(); }
        static void handle(RequestPacket packet, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    syncStateToPlayer(player);
                }
            });
            context.setPacketHandled(true);
        }
    }

    private record SavePacket(UUID id, String title, String summary, String body) {
        static void encode(SavePacket packet, FriendlyByteBuf buffer) {
            buffer.writeBoolean(packet.id != null);
            if (packet.id != null) buffer.writeUUID(packet.id);
            buffer.writeUtf(packet.title, 160);
            buffer.writeUtf(packet.summary, 360);
            buffer.writeUtf(packet.body, 8192);
        }

        static SavePacket decode(FriendlyByteBuf buffer) {
            UUID id = buffer.readBoolean() ? buffer.readUUID() : null;
            return new SavePacket(id, buffer.readUtf(160), buffer.readUtf(360), buffer.readUtf(8192));
        }

        static void handle(SavePacket packet, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null || !player.hasPermissions(2)) return;

                AnnouncementSavedData data = AnnouncementSavedData.get(player.getServer());
                boolean created;
                if (packet.id == null) {
                    AnnouncementSavedData.Announcement announcement =
                            data.create(packet.title, packet.summary, packet.body);
                    if (announcement == null) {
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                "El anuncio necesita un título."));
                        return;
                    }
                    created = true;
                } else {
                    if (!data.update(packet.id, packet.title, packet.summary, packet.body)) {
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                "No se pudo actualizar: el anuncio ya no existe o el título está vacío."));
                        return;
                    }
                    created = false;
                }

                syncAll(data);
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        created ? "Anuncio creado." : "Anuncio actualizado."));
                if (created) notifyNewAnnouncement();
            });
            context.setPacketHandled(true);
        }
    }

    private record DeletePacket(UUID id) {
        static void encode(DeletePacket packet, FriendlyByteBuf buffer) { buffer.writeUUID(packet.id); }
        static DeletePacket decode(FriendlyByteBuf buffer) { return new DeletePacket(buffer.readUUID()); }
        static void handle(DeletePacket packet, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null || !player.hasPermissions(2)) return;
                AnnouncementSavedData data = AnnouncementSavedData.get(player.getServer());
                if (data.delete(packet.id)) {
                    syncAll(data);
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Anuncio eliminado."));
                }
            });
            context.setPacketHandled(true);
        }
    }

    private record OpenPacket(boolean admin) {
        static void encode(OpenPacket packet, FriendlyByteBuf buffer) { buffer.writeBoolean(packet.admin); }
        static OpenPacket decode(FriendlyByteBuf buffer) { return new OpenPacket(buffer.readBoolean()); }
        static void handle(OpenPacket packet, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> AnnouncementClientPacketHandler.open(packet.admin)));
            context.setPacketHandled(true);
        }
    }

    private static class SyncPacket {
        private final List<AnnouncementSavedData.Announcement> announcements;

        SyncPacket(List<AnnouncementSavedData.Announcement> announcements) {
            this.announcements = List.copyOf(announcements);
        }

        static void encode(SyncPacket packet, FriendlyByteBuf buffer) {
            buffer.writeVarInt(packet.announcements.size());
            for (AnnouncementSavedData.Announcement announcement : packet.announcements) {
                buffer.writeUUID(announcement.id());
                buffer.writeUtf(announcement.title(), 160);
                buffer.writeUtf(announcement.summary(), 360);
                buffer.writeUtf(announcement.body(), 8192);
            }
        }

        static SyncPacket decode(FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            if (count < 0 || count > 512) throw new IllegalArgumentException("Cantidad de anuncios inválida.");
            List<AnnouncementSavedData.Announcement> announcements = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                announcements.add(new AnnouncementSavedData.Announcement(
                        buffer.readUUID(), buffer.readUtf(160), buffer.readUtf(360), buffer.readUtf(8192)));
            }
            return new SyncPacket(announcements);
        }

        static void handle(SyncPacket packet, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> AnnouncementClientPacketHandler.sync(packet.announcements)));
            context.setPacketHandled(true);
        }
    }

    private record MarkReadPacket(UUID announcementId) {
        static void encode(MarkReadPacket packet, FriendlyByteBuf buffer) {
            buffer.writeUUID(packet.announcementId);
        }

        static MarkReadPacket decode(FriendlyByteBuf buffer) {
            return new MarkReadPacket(buffer.readUUID());
        }

        static void handle(MarkReadPacket packet, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) return;

                AnnouncementSavedData announcements = AnnouncementSavedData.get(player.getServer());
                boolean exists = announcements.getAnnouncements().stream()
                        .anyMatch(announcement -> announcement.id().equals(packet.announcementId));
                if (!exists) return;

                AnnouncementReadSavedData reads = AnnouncementReadSavedData.get(player.getServer());
                reads.markRead(player.getUUID(), packet.announcementId);
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                        new ReadSyncPacket(reads.readIds(player.getUUID())));
            });
            context.setPacketHandled(true);
        }
    }

    private static class ReadSyncPacket {
        private final Set<UUID> readIds;

        ReadSyncPacket(Set<UUID> readIds) {
            this.readIds = Set.copyOf(readIds);
        }

        static void encode(ReadSyncPacket packet, FriendlyByteBuf buffer) {
            buffer.writeVarInt(packet.readIds.size());
            for (UUID id : packet.readIds) buffer.writeUUID(id);
        }

        static ReadSyncPacket decode(FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            if (count < 0 || count > 10000) throw new IllegalArgumentException("Lista de anuncios vistos inválida.");
            Set<UUID> ids = new HashSet<>();
            for (int i = 0; i < count; i++) ids.add(buffer.readUUID());
            return new ReadSyncPacket(ids);
        }

        static void handle(ReadSyncPacket packet, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> AnnouncementClientPacketHandler.syncRead(packet.readIds)));
            context.setPacketHandled(true);
        }
    }

    private record NewAnnouncementPacket() {
        static void encode(NewAnnouncementPacket packet, FriendlyByteBuf buffer) {}
        static NewAnnouncementPacket decode(FriendlyByteBuf buffer) { return new NewAnnouncementPacket(); }
        static void handle(NewAnnouncementPacket packet, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> AnnouncementClientPacketHandler.notifyNewAnnouncement()));
            context.setPacketHandled(true);
        }
    }
}
