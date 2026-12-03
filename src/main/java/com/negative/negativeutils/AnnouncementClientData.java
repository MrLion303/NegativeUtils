package com.negative.negativeutils;

import java.util.List;

public final class AnnouncementClientData {
    private static List<AnnouncementSavedData.Announcement> announcements = List.of();

    private AnnouncementClientData() {}

    public static void setAnnouncements(List<AnnouncementSavedData.Announcement> values) {
        announcements = List.copyOf(values);
    }

    public static List<AnnouncementSavedData.Announcement> getAnnouncements() {
        return announcements;
    }

    public static void clear() {
        announcements = List.of();
    }
}
