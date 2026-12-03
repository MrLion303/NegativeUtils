package com.negative.negativeutils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public final class AnnouncementSavedData extends SavedData {
    private static final String DATA_NAME = "negativeutils_announcements";
    private final List<Announcement> announcements = new ArrayList<>();

    public static AnnouncementSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                AnnouncementSavedData::load, AnnouncementSavedData::new, DATA_NAME);
    }

    public static AnnouncementSavedData load(CompoundTag tag) {
        AnnouncementSavedData data = new AnnouncementSavedData();
        ListTag list = tag.getList("Announcements", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag saved = list.getCompound(i);
            if (!saved.hasUUID("Id")) continue;
            data.announcements.add(new Announcement(
                    saved.getUUID("Id"),
                    clean(saved.getString("Title"), 80),
                    clean(saved.getString("Summary"), 180),
                    clean(saved.getString("Body"), 4096)));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Announcement announcement : announcements) {
            CompoundTag saved = new CompoundTag();
            saved.putUUID("Id", announcement.id());
            saved.putString("Title", announcement.title());
            saved.putString("Summary", announcement.summary());
            saved.putString("Body", announcement.body());
            list.add(saved);
        }
        tag.put("Announcements", list);
        return tag;
    }

    public Announcement create(String title, String summary, String body) {
        String cleanTitle = clean(title, 80);
        if (cleanTitle.isBlank()) return null;
        Announcement announcement = new Announcement(UUID.randomUUID(), cleanTitle,
                clean(summary, 180), clean(body, 4096));
        announcements.add(announcement);
        setDirty();
        return announcement;
    }

    public boolean update(UUID id, String title, String summary, String body) {
        if (id == null) return false;
        String cleanTitle = clean(title, 80);
        if (cleanTitle.isBlank()) return false;
        for (int i = 0; i < announcements.size(); i++) {
            if (!announcements.get(i).id().equals(id)) continue;
            announcements.set(i, new Announcement(id, cleanTitle,
                    clean(summary, 180), clean(body, 4096)));
            setDirty();
            return true;
        }
        return false;
    }

    public boolean delete(UUID id) {
        boolean removed = announcements.removeIf(announcement -> announcement.id().equals(id));
        if (removed) setDirty();
        return removed;
    }

    public List<Announcement> getAnnouncements() {
        return List.copyOf(announcements);
    }

    private static String clean(String value, int maxLength) {
        if (value == null) return "";
        String normalized = value.replace("\r\n", "\n").replace('\r', '\n').trim();
        return normalized.length() <= maxLength ? normalized : normalized.substring(0, maxLength);
    }

    public record Announcement(UUID id, String title, String summary, String body) {}
}
