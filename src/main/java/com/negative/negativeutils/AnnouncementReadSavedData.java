package com.negative.negativeutils;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public final class AnnouncementReadSavedData extends SavedData {
    private static final String DATA_NAME = "negativeutils_announcement_reads";
    private final Map<UUID, Set<UUID>> readByPlayer = new HashMap<>();

    public static AnnouncementReadSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                AnnouncementReadSavedData::load, AnnouncementReadSavedData::new, DATA_NAME);
    }

    public static AnnouncementReadSavedData load(CompoundTag tag) {
        AnnouncementReadSavedData data = new AnnouncementReadSavedData();
        ListTag players = tag.getList("Players", Tag.TAG_COMPOUND);
        for (int i = 0; i < players.size(); i++) {
            CompoundTag savedPlayer = players.getCompound(i);
            if (!savedPlayer.hasUUID("Player")) continue;
            UUID playerId = savedPlayer.getUUID("Player");
            Set<UUID> read = new HashSet<>();
            ListTag announcements = savedPlayer.getList("Read", Tag.TAG_COMPOUND);
            for (int j = 0; j < announcements.size(); j++) {
                CompoundTag savedAnnouncement = announcements.getCompound(j);
                if (savedAnnouncement.hasUUID("Id")) read.add(savedAnnouncement.getUUID("Id"));
            }
            data.readByPlayer.put(playerId, read);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag players = new ListTag();
        for (Map.Entry<UUID, Set<UUID>> entry : readByPlayer.entrySet()) {
            CompoundTag savedPlayer = new CompoundTag();
            savedPlayer.putUUID("Player", entry.getKey());
            ListTag announcements = new ListTag();
            for (UUID announcementId : entry.getValue()) {
                CompoundTag savedAnnouncement = new CompoundTag();
                savedAnnouncement.putUUID("Id", announcementId);
                announcements.add(savedAnnouncement);
            }
            savedPlayer.put("Read", announcements);
            players.add(savedPlayer);
        }
        tag.put("Players", players);
        return tag;
    }

    public Set<UUID> readIds(UUID playerId) {
        return Set.copyOf(readByPlayer.getOrDefault(playerId, Set.of()));
    }

    public void markRead(UUID playerId, UUID announcementId) {
        if (playerId == null || announcementId == null) return;
        if (readByPlayer.computeIfAbsent(playerId, ignored -> new HashSet<>()).add(announcementId)) {
            setDirty();
        }
    }
}
