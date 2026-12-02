package com.negative.negativeutils;

import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
final class NegativeUtilsClientPacketHandler {
    private NegativeUtilsClientPacketHandler() {
    }

    static void openTimeDelayEditor(BlockPos pos, int delayTicks) {
        Minecraft.getInstance().setScreen(new TimeDelayScreen(pos, delayTicks));
    }

    static void openCommandSequenceEditor(BlockPos pos, String commands) {
        Minecraft.getInstance().setScreen(
                new CommandSequenceScreen(pos, commands)
        );
    }

    static void openCommunicatorEditor(BlockPos pos, String commands) {
        Minecraft.getInstance().setScreen(
                new CommandSequenceScreen(pos, commands, true)
        );
    }

    static void openDiscordTokenScreen() {
        Minecraft.getInstance().setScreen(new DiscordTokenScreen());
    }

    static void openAdminPanel() {
        Minecraft.getInstance().setScreen(new AdminPanelScreen());
    }

    static void refreshAdminPanel() {
        if (Minecraft.getInstance().screen instanceof AdminPanelScreen screen) {
            screen.refreshData();
        }
    }

    static void openWaypointEditor(java.util.UUID id, String commandId, String name, String dimension,
                                   double x, double y, double z, int color, String icon, String corner,
                                   boolean trackerMode, String trackedPlayerName) {
        Minecraft.getInstance().setScreen(
                new WaypointScreen(id, commandId, name, dimension, x, y, z, color, icon, corner,
                        trackerMode, trackedPlayerName)
        );
    }

    static void openWaypointList() {
        Minecraft.getInstance().setScreen(new WaypointListScreen());
    }

    static void openCameraEditor(java.util.UUID id, String commandId, String name, String targetType,
                                 String dimension, double x, double y, double z, int entityId,
                                 String playerName, java.util.UUID playerUuid, boolean forceLook) {
        Minecraft.getInstance().setScreen(new CameraScreen(id, commandId, name, targetType,
                dimension, x, y, z, entityId, playerName, playerUuid, forceLook));
    }

    static void acceptDiscordEmotes(Map<String, Integer> mapping, byte[] atlas) {
        DiscordEmoteClientData.accept(mapping, atlas);
    }

    static void updateCountdown(
            boolean configured,
            boolean running,
            boolean finished,
            long endTimeMillis,
            long pausedRemainingMillis,
            String displayText,
            int displayColor,
            String displayPosition
    ) {
        CountdownClientData.update(
                configured,
                running,
                finished,
                endTimeMillis,
                pausedRemainingMillis,
                displayText,
                displayColor,
                displayPosition
        );
    }

    static void showDiscoveryToast(String notificationText) {
        ClientToastHandler.showDiscovery(notificationText);
    }
}
