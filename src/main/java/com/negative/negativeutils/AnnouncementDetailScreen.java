package com.negative.negativeutils;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public final class AnnouncementDetailScreen extends Screen {
    private final AnnouncementSavedData.Announcement announcement;
    private int scroll;
    private int contentTop;
    private int contentBottom;
    private List<FormattedCharSequence> lines = List.of();

    public AnnouncementDetailScreen(AnnouncementSavedData.Announcement announcement) {
        super(Component.literal(announcement.title()));
        this.announcement = announcement;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Volver"),
                button -> Minecraft.getInstance().setScreen(new AnnouncementListScreen(false)))
                .bounds(width / 2 - 48, height - 42, 96, 22).build());
        contentTop = 102;
        contentBottom = height - 62;
        lines = font.split(Component.literal(announcement.body()), Math.min(620, width - 100));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        NegativeUtilsGuiStyle.renderFrame(graphics, width, height);
        int panelWidth = Math.min(700, width - 32);
        int left = (width - panelWidth) / 2;
        graphics.fill(left, 24, left + panelWidth, height - 24, 0xE8141B24);
        graphics.fill(left, 24, left + panelWidth, 26, 0xFF54D6FF);
        graphics.drawCenteredString(font, announcement.title(), width / 2, 39, 0xFFFFFFFF);

        int innerWidth = panelWidth - 56;
        lines = font.split(Component.literal(announcement.body()), innerWidth);
        contentTop = 82;
        contentBottom = height - 72;
        int visibleLines = Math.max(1, (contentBottom - contentTop) / 12);
        int maxScroll = Math.max(0, lines.size() - visibleLines);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        graphics.fill(left + 18, 65, left + panelWidth - 18, 66, 0x6654D6FF);
        graphics.enableScissor(left + 18, contentTop, left + panelWidth - 18, contentBottom);
        for (int i = 0; i < visibleLines && i + scroll < lines.size(); i++) {
            graphics.drawString(font, lines.get(i + scroll), left + 28, contentTop + i * 12, 0xFFE5EAF0, false);
        }
        graphics.disableScissor();

        if (maxScroll > 0) {
            int viewHeight = contentBottom - contentTop;
            int totalHeight = lines.size() * 12;
            int barHeight = Math.max(24, (int) (viewHeight * (viewHeight / (double) totalHeight)));
            int barY = contentTop + (int) ((viewHeight - barHeight) * (scroll / (double) maxScroll));
            graphics.fill(left + panelWidth - 11, contentTop, left + panelWidth - 8, contentBottom, 0x66333A43);
            graphics.fill(left + panelWidth - 11, barY, left + panelWidth - 8, barY + barHeight, 0xFF54D6FF);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        scroll -= (int) Math.signum(delta) * 3;
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
