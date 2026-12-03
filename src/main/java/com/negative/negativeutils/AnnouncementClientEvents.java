package com.negative.negativeutils;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = NegativeUtilsMod.MOD_ID,
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class AnnouncementClientEvents {
    private AnnouncementClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        AnnouncementNotificationOverlay.tick();

        if (AnnouncementClientModEvents.OPEN_ANNOUNCEMENTS.consumeClick()
                && Minecraft.getInstance().player != null) {
            Minecraft.getInstance().setScreen(new AnnouncementListScreen(false));
            AnnouncementNetwork.requestAnnouncements();
        }
    }

    @SubscribeEvent
    public static void onDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        AnnouncementClientData.clear();
    }
}
