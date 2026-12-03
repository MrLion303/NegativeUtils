package com.negative.negativeutils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AnnouncementListScreen extends Screen {
    private final boolean admin;
    private double scroll;
    private int panelLeft;
    private int panelWidth;
    private int listTop;
    private int listBottom;
    private int cardLeft;
    private int cardWidth;
    private static final int CARD_HEIGHT = 62;
    private static final int CARD_GAP = 6;

    public AnnouncementListScreen(boolean admin) {
        super(Component.literal(admin ? "Administrar anuncios" : "Anuncios"));
        this.admin = admin;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(760, width - 32);
        panelLeft = (width - panelWidth) / 2;
        if (admin) {
            addRenderableWidget(Button.builder(Component.literal("Crear anuncio"),
                    button -> Minecraft.getInstance().setScreen(new AnnouncementEditorScreen(null)))
                    .bounds(panelLeft + panelWidth - 132, 42, 116, 22).build());
        }
    }

    private List<AnnouncementSavedData.Announcement> orderedAnnouncements() {
        List<AnnouncementSavedData.Announcement> result =
                new ArrayList<>(AnnouncementClientData.getAnnouncements());
        result.sort(Comparator.comparing(announcement -> AnnouncementClientData.hasRead(announcement.id())));
        return result;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        NegativeUtilsGuiStyle.renderFrame(graphics, width, height);
        panelWidth = Math.min(760, width - 32);
        panelLeft = (width - panelWidth) / 2;
        graphics.fill(panelLeft, 24, panelLeft + panelWidth, height - 24, 0xE8141B24);
        graphics.fill(panelLeft, 24, panelLeft + panelWidth, 26, 0xFF54D6FF);
        graphics.drawCenteredString(font, admin ? "Administrar anuncios" : "Anuncios",
                width / 2, 31, 0xFFFFFFFF);

        listTop = 76;
        listBottom = height - 42;
        cardLeft = panelLeft + 14;
        cardWidth = panelWidth - 28;

        List<AnnouncementSavedData.Announcement> announcements = orderedAnnouncements();
        int contentHeight = announcements.size() * (CARD_HEIGHT + CARD_GAP);
        int viewHeight = Math.max(0, listBottom - listTop);
        double maxScroll = Math.max(0, contentHeight - viewHeight);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        graphics.enableScissor(panelLeft + 6, listTop, panelLeft + panelWidth - 6, listBottom);
        if (announcements.isEmpty()) {
            graphics.drawCenteredString(font,
                    admin ? "Todavía no hay anuncios. Pulsa «Crear anuncio» para añadir uno."
                            : "Todavía no hay anuncios.",
                    width / 2, listTop + 24, 0xFFB8C2CC);
        } else {
            for (int i = 0; i < announcements.size(); i++) {
                int y = listTop + i * (CARD_HEIGHT + CARD_GAP) - (int)scroll;
                if (y + CARD_HEIGHT < listTop || y > listBottom) continue;
                drawAnnouncement(graphics, announcements.get(i), i + 1, y);
            }
        }
        graphics.disableScissor();

        if (maxScroll > 0) {
            int barHeight = Math.max(22, (int)(viewHeight * (viewHeight / (double)contentHeight)));
            int barY = listTop + (int)((viewHeight - barHeight) * (scroll / maxScroll));
            graphics.fill(panelLeft + panelWidth - 6, listTop, panelLeft + panelWidth - 3, listBottom, 0x66333A43);
            graphics.fill(panelLeft + panelWidth - 6, barY, panelLeft + panelWidth - 3, barY + barHeight, 0xFF54D6FF);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawAnnouncement(GuiGraphics graphics, AnnouncementSavedData.Announcement announcement,
                                  int number, int y) {
        graphics.fill(cardLeft, y, cardLeft + cardWidth, y + CARD_HEIGHT, 0xB91B222C);
        graphics.fill(cardLeft, y, cardLeft + 3, y + CARD_HEIGHT, 0xFF54D6FF);
        graphics.drawString(font, number + ".", cardLeft + 12, y + 10, 0xFF54D6FF, false);
        int titleColor = AnnouncementClientData.hasRead(announcement.id()) ? 0xFF65D66F : 0xFFFF5555;
        graphics.drawString(font, trim(announcement.title(), 72), cardLeft + 34, y + 9, titleColor, false);

        List<net.minecraft.util.FormattedCharSequence> lines =
                font.split(Component.literal(announcement.summary()), cardWidth - 54);
        int shown = Math.min(2, lines.size());
        for (int i = 0; i < shown; i++) {
            graphics.drawString(font, lines.get(i), cardLeft + 34, y + 31 + i * 10, 0xFFB8C2CC, false);
        }
        if (admin) {
            graphics.drawString(font, "Editar", cardLeft + cardWidth - 52, y + 10, 0xFF54D6FF, false);
        }
    }

    private String trim(String value, int max) {
        if (value == null) return "";
        return value.length() <= max ? value : value.substring(0, max - 3) + "...";
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= cardLeft && mouseX <= cardLeft + cardWidth
                && mouseY >= listTop && mouseY <= listBottom) {
            int index = (int)((mouseY - listTop + scroll) / (CARD_HEIGHT + CARD_GAP));
            List<AnnouncementSavedData.Announcement> announcements = orderedAnnouncements();
            if (index >= 0 && index < announcements.size()) {
                AnnouncementSavedData.Announcement announcement = announcements.get(index);
                if (admin) {
                    Minecraft.getInstance().setScreen(new AnnouncementEditorScreen(announcement));
                } else {
                    AnnouncementNetwork.markRead(announcement.id());
                    Minecraft.getInstance().setScreen(new AnnouncementDetailScreen(announcement));
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        scroll -= delta * 28;
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
