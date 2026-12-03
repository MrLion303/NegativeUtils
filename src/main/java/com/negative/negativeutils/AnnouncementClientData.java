package com.negative.negativeutils;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class AnnouncementClientData {
    private static List<AnnouncementSavedData.Announcement> announcements = List.of();
    private static Set<UUID> readIds = Set.of();

    private AnnouncementClientData() {}

    public static void setAnnouncements(List<AnnouncementSavedData.Announcement> values) {
        announcements = List.copyOf(values);
    }

    public static List<AnnouncementSavedData.Announcement> getAnnouncements() {
        return announcements;
    }

    public static void setReadIds(Set<UUID> values) {
        readIds = Set.copyOf(values);
    }

    public static boolean hasRead(UUID id) {
        return readIds.contains(id);
    }

    public static void clear() {
        announcements = List.of();
        readIds = Set.of();
    }
}
