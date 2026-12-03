package com.negative.negativeutils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public final class AnnouncementNotificationOverlay {
    private static int elapsed = -1;
    private static final int ENTER_TICKS = 12;
    private static final int HOLD_TICKS = 50;
    private static final int EXIT_TICKS = 12;
    private static final int WIDTH = 340;
    private static final int HEIGHT = 58;

    private AnnouncementNotificationOverlay() {}

    public static void show() {
        elapsed = 0;
    }

    public static void tick() {
        if (elapsed >= 0 && ++elapsed >= ENTER_TICKS + HOLD_TICKS + EXIT_TICKS) {
            elapsed = -1;
        }
    }

    public static void render(ForgeGui gui, GuiGraphics graphics, float partialTick,
                              int screenWidth, int screenHeight) {
        if (elapsed < 0) return;

        float t = elapsed + partialTick;
        float targetX = screenWidth - WIDTH - 16;
        float x;
        if (t < ENTER_TICKS) {
            x = -WIDTH + (targetX + WIDTH) * ease(t / ENTER_TICKS);
        } else if (t < ENTER_TICKS + HOLD_TICKS) {
            x = targetX;
        } else {
            float progress = (t - ENTER_TICKS - HOLD_TICKS) / EXIT_TICKS;
            x = targetX + (-WIDTH - targetX) * ease(progress);
        }

        int drawX = (int) x;
        int drawY = 18;
        graphics.fill(drawX - 2, drawY - 2, drawX + WIDTH + 2, drawY + HEIGHT + 2, 0x99000000);
        graphics.fill(drawX, drawY, drawX + WIDTH, drawY + HEIGHT, 0xFF30343D);
        graphics.fill(drawX, drawY, drawX + WIDTH, drawY + 2, 0xFF626A76);
        graphics.fill(drawX, drawY + HEIGHT - 2, drawX + WIDTH, drawY + HEIGHT, 0xFF626A76);
        graphics.fill(drawX, drawY, drawX + 2, drawY + HEIGHT, 0xFF626A76);
        graphics.fill(drawX + WIDTH - 2, drawY, drawX + WIDTH, drawY + HEIGHT, 0xFF626A76);

        graphics.pose().pushPose();
        graphics.pose().translate(drawX + 18, drawY + 15, 0);
        graphics.pose().scale(2.0F, 2.0F, 1.0F);
        graphics.renderItem(new ItemStack(Items.PAPER), 0, 0);
        graphics.pose().popPose();

        String key = AnnouncementClientModEvents.OPEN_ANNOUNCEMENTS.getTranslatedKeyMessage().getString();
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.font.drawShadow(graphics.pose(), Component.literal("Nuevo anuncio"),
                drawX + 60, drawY + 13, 0xFFFFFFFF);
        minecraft.font.drawShadow(graphics.pose(),
                Component.literal("Presiona [" + key + "] para abrir anuncios"),
                drawX + 60, drawY + 34, 0xFFBFC6D0);
    }

    private static float ease(float value) {
        float p = Math.max(0.0F, Math.min(1.0F, value));
        return p * p * (3.0F - 2.0F * p);
    }
}
