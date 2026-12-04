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
    private List<FormattedCharSequence> bodyLines = List.of();
    private List<FormattedCharSequence> summaryLines = List.of();

    public AnnouncementDetailScreen(AnnouncementSavedData.Announcement announcement) {
        super(Component.literal(announcement.title()));
        this.announcement = announcement;
    }

    private float responsiveScale() {
        return ResponsiveGui.scale(width, height, 900, 540);
    }

    private int guiWidth() {
        return ResponsiveGui.logicalWidth(width, height, responsiveScale());
    }

    private int guiHeight() {
        return ResponsiveGui.logicalHeight(width, height, responsiveScale());
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(700, guiWidth() - 32);
        int left = (guiWidth() - panelWidth) / 2;
        addRenderableWidget(Button.builder(Component.literal("Volver"),
                button -> Minecraft.getInstance().setScreen(new AnnouncementListScreen(false)))
                .bounds(left + 12, 32, 76, 22).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        float responsiveScale = responsiveScale();
        int logicalMouseX = (int) ResponsiveGui.mouseX(mouseX, width, responsiveScale);
        int logicalMouseY = (int) ResponsiveGui.mouseY(mouseY, height, responsiveScale);
        ResponsiveGui.begin(graphics, width, height, responsiveScale);

        int panelWidth = Math.min(700, guiWidth() - 32);
        int left = (guiWidth() - panelWidth) / 2;
        int right = left + panelWidth;
        int innerLeft = left + 28;
        int innerWidth = panelWidth - 56;

        graphics.fill(left, 24, right, guiHeight() - 24, 0xE9000000);
        graphics.fill(left, 24, right, 26, 0xFF777777);
        graphics.drawCenteredString(font, announcement.title(), guiWidth() / 2, 39, 0xFFFFFFFF);

        summaryLines = font.split(Component.literal(announcement.summary()), innerWidth);
        int summaryY = 61;
        for (int i = 0; i < summaryLines.size(); i++) {
            graphics.drawString(font, summaryLines.get(i), innerLeft, summaryY + i * 11,
                    0xFFB8C6D6, false);
        }

        int dividerY = summaryY + Math.max(1, summaryLines.size()) * 11 + 7;
        graphics.fill(left + 18, dividerY, right - 18, dividerY + 1, 0x6654D6FF);
        contentTop = dividerY + 12;
        contentBottom = guiHeight() - 56;
        bodyLines = font.split(Component.literal(announcement.body()), innerWidth);

        int visibleLines = Math.max(1, (contentBottom - contentTop) / 12);
        int maxScroll = Math.max(0, bodyLines.size() - visibleLines);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        ResponsiveGui.enableScissor(graphics, left + 18, contentTop, right - 18,
                Math.max(contentTop + 1, contentBottom), width, height, responsiveScale);
        for (int i = 0; i < visibleLines && i + scroll < bodyLines.size(); i++) {
            graphics.drawString(font, bodyLines.get(i + scroll), innerLeft,
                    contentTop + i * 12, 0xFFE5EAF0, false);
        }
        graphics.disableScissor();

        if (maxScroll > 0) {
            int viewHeight = Math.max(1, contentBottom - contentTop);
            int totalHeight = bodyLines.size() * 12;
            int barHeight = Math.max(24, (int)(viewHeight * (viewHeight / (double)totalHeight)));
            barHeight = Math.min(viewHeight, barHeight);
            int barY = contentTop + (int)((viewHeight - barHeight) * (scroll / (double)maxScroll));
            graphics.fill(right - 11, contentTop, right - 8, contentBottom, 0x66333A43);
            graphics.fill(right - 11, barY, right - 8, barY + barHeight, 0xFF54D6FF);
        }

        super.render(graphics, logicalMouseX, logicalMouseY, partialTick);
        ResponsiveGui.end(graphics);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float responsiveScale = responsiveScale();
        mouseX = ResponsiveGui.mouseX(mouseX, width, responsiveScale);
        mouseY = ResponsiveGui.mouseY(mouseY, height, responsiveScale);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        float responsiveScale = responsiveScale();
        mouseX = ResponsiveGui.mouseX(mouseX, width, responsiveScale);
        mouseY = ResponsiveGui.mouseY(mouseY, height, responsiveScale);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        float responsiveScale = ResponsiveGui.scale(width, height, 900, 540);
        mouseX = ResponsiveGui.mouseX(mouseX, width, responsiveScale);
        mouseY = ResponsiveGui.mouseY(mouseY, height, responsiveScale);
        scroll -= (int)Math.signum(delta) * 3;
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
