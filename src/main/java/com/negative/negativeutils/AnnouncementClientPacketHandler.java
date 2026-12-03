package com.negative.negativeutils;

import java.util.Set;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
final class AnnouncementClientPacketHandler {
    private AnnouncementClientPacketHandler() {}

    static void open(boolean admin) {
        Minecraft.getInstance().setScreen(new AnnouncementListScreen(admin));
    }

    static void sync(java.util.List<AnnouncementSavedData.Announcement> announcements) {
        AnnouncementClientData.setAnnouncements(announcements);
    }

    static void syncRead(Set<UUID> readIds) {
        AnnouncementClientData.setReadIds(readIds);
    }

    static void notifyNewAnnouncement() {
        AnnouncementNotificationOverlay.show();
    }
}
