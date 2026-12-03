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
    private static final int WIDTH = 258;
    private static final int HEIGHT = 44;
    private static final int MARGIN = 12;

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
        float targetX = screenWidth - MARGIN - WIDTH;
        float hiddenX = screenWidth + 4;
        float x;
        if (t < ENTER_TICKS) {
            x = hiddenX + (targetX - hiddenX) * ease(t / ENTER_TICKS);
        } else if (t < ENTER_TICKS + HOLD_TICKS) {
            x = targetX;
        } else {
            float progress = (t - ENTER_TICKS - HOLD_TICKS) / EXIT_TICKS;
            x = targetX + (hiddenX - targetX) * ease(progress);
        }

        int drawX = (int)x;
        int drawY = MARGIN;
        graphics.fill(drawX - 1, drawY - 1, drawX + WIDTH + 1, drawY + HEIGHT + 1, 0x99000000);
        graphics.fill(drawX, drawY, drawX + WIDTH, drawY + HEIGHT, 0xFF30343D);
        graphics.fill(drawX, drawY, drawX + WIDTH, drawY + 1, 0xFF626A76);
        graphics.fill(drawX, drawY + HEIGHT - 1, drawX + WIDTH, drawY + HEIGHT, 0xFF626A76);
        graphics.fill(drawX, drawY, drawX + 1, drawY + HEIGHT, 0xFF626A76);
        graphics.fill(drawX + WIDTH - 1, drawY, drawX + WIDTH, drawY + HEIGHT, 0xFF626A76);

        graphics.renderItem(new ItemStack(Items.PAPER), drawX + 10, drawY + 13);

        String key = AnnouncementClientModEvents.OPEN_ANNOUNCEMENTS.getTranslatedKeyMessage().getString();
        Minecraft minecraft = Minecraft.getInstance();
        graphics.drawString(minecraft.font, Component.literal("Nuevo anuncio"),
                drawX + 36, drawY + 9, 0xFFFFFFFF, false);
        graphics.drawString(minecraft.font,
                Component.literal("Presiona [" + key + "] para abrir anuncios"),
                drawX + 36, drawY + 25, 0xFFBFC6D0, false);
    }

    private static float ease(float value) {
        float p = Math.max(0.0F, Math.min(1.0F, value));
        return p * p * (3.0F - 2.0F * p);
    }
}
