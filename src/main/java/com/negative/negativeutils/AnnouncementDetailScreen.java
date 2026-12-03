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

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Volver"),
                button -> Minecraft.getInstance().setScreen(new AnnouncementListScreen(false)))
                .bounds(width / 2 - 48, height - 42, 96, 22).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        NegativeUtilsGuiStyle.renderFrame(graphics, width, height);

        int panelWidth = Math.min(700, width - 32);
        int left = (width - panelWidth) / 2;
        int right = left + panelWidth;
        int innerLeft = left + 28;
        int innerWidth = panelWidth - 56;

        graphics.fill(left, 24, right, height - 24, 0xE8141B24);
        graphics.fill(left, 24, right, 26, 0xFF54D6FF);

        // Encabezado: título del anuncio.
        graphics.drawCenteredString(font, announcement.title(), width / 2, 39, 0xFFFFFFFF);

        // La descripción corta siempre queda visible debajo del título.
        summaryLines = font.split(Component.literal(announcement.summary()), innerWidth);
        int summaryY = 61;
        for (int i = 0; i < summaryLines.size(); i++) {
            graphics.drawString(font, summaryLines.get(i), innerLeft, summaryY + i * 11,
                    0xFFB8C6D6, false);
        }

        // Separador y comienzo del texto completo.
        int dividerY = summaryY + Math.max(1, summaryLines.size()) * 11 + 7;
        graphics.fill(left + 18, dividerY, right - 18, dividerY + 1, 0x6654D6FF);

        contentTop = dividerY + 12;
        contentBottom = height - 72;
        bodyLines = font.split(Component.literal(announcement.body()), innerWidth);

        int visibleLines = Math.max(1, (contentBottom - contentTop) / 12);
        int maxScroll = Math.max(0, bodyLines.size() - visibleLines);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        // La descripción larga es la única parte desplazable.
        graphics.enableScissor(left + 18, contentTop, right - 18, Math.max(contentTop + 1, contentBottom));
        for (int i = 0; i < visibleLines && i + scroll < bodyLines.size(); i++) {
            graphics.drawString(font, bodyLines.get(i + scroll), innerLeft,
                    contentTop + i * 12, 0xFFE5EAF0, false);
        }
        graphics.disableScissor();

        if (maxScroll > 0) {
            int viewHeight = Math.max(1, contentBottom - contentTop);
            int totalHeight = bodyLines.size() * 12;
            int barHeight = Math.max(24, (int) (viewHeight * (viewHeight / (double) totalHeight)));
            barHeight = Math.min(viewHeight, barHeight);
            int barY = contentTop + (int) ((viewHeight - barHeight) * (scroll / (double) maxScroll));
            graphics.fill(right - 11, contentTop, right - 8, contentBottom, 0x66333A43);
            graphics.fill(right - 11, barY, right - 8, barY + barHeight, 0xFF54D6FF);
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
