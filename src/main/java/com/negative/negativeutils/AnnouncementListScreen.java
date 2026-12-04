package com.negative.negativeutils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AnnouncementListScreen extends Screen {
    private final boolean admin;
    private int filter;
    private double scroll;
    private int panelLeft;
    private int panelWidth;
    private int listTop;
    private int listBottom;
    private int cardLeft;
    private int cardWidth;
    private static final int CARD_HEIGHT = 64;
    private static final int CARD_GAP = 5;

    public AnnouncementListScreen(boolean admin) {
        super(Component.literal(admin ? "Administrar anuncios" : "Anuncios"));
        this.admin = admin;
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
        panelWidth = Math.min(720, guiWidth() - 36);
        panelLeft = (guiWidth() - panelWidth) / 2;
        if (admin) {
            addRenderableWidget(Button.builder(Component.literal("Crear"),
                    button -> Minecraft.getInstance().setScreen(new AnnouncementEditorScreen(null)))
                    .bounds(panelLeft + panelWidth - 106, 47, 94, 24).build());
        }
    }

    private List<AnnouncementSavedData.Announcement> visibleAnnouncements() {
        List<AnnouncementSavedData.Announcement> result = new ArrayList<>();
        for (AnnouncementSavedData.Announcement announcement : AnnouncementClientData.getAnnouncements()) {
            boolean read = AnnouncementClientData.hasRead(announcement.id());
            if (filter == 0 || (filter == 1 && !read) || (filter == 2 && read)) result.add(announcement);
        }
        if (filter == 0) {
            result.sort(Comparator.comparing(announcement -> AnnouncementClientData.hasRead(announcement.id())));
        }
        return result;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        float responsiveScale = responsiveScale();
        int logicalMouseX = (int) ResponsiveGui.mouseX(mouseX, width, responsiveScale);
        int logicalMouseY = (int) ResponsiveGui.mouseY(mouseY, height, responsiveScale);
        ResponsiveGui.begin(graphics, width, height, responsiveScale);
        panelWidth = Math.min(720, guiWidth() - 36);
        panelLeft = (guiWidth() - panelWidth) / 2;
        int panelTop = 30;

        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, guiHeight() - 24, 0xB9000000);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 2, 0xFF777777);
        graphics.drawCenteredString(font, admin ? "Administrar anuncios" : "Anuncios",
                guiWidth() / 2, 12, 0xFFFFFFFF);

        int tabX = panelLeft + 12;
        drawTab(graphics, tabX, 47, 116, "All", 0);
        drawTab(graphics, tabX + 122, 47, 145, "Sin leer", 1);
        drawTab(graphics, tabX + 273, 47, 132, "Leídos", 2);

        listTop = 82;
        listBottom = guiHeight() - 38;
        cardLeft = panelLeft + 12;
        cardWidth = panelWidth - 24;

        List<AnnouncementSavedData.Announcement> announcements = visibleAnnouncements();
        int contentHeight = announcements.size() * (CARD_HEIGHT + CARD_GAP);
        int viewHeight = Math.max(0, listBottom - listTop);
        double maxScroll = Math.max(0, contentHeight - viewHeight);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        ResponsiveGui.enableScissor(graphics, panelLeft + 6, listTop, panelLeft + panelWidth - 6, listBottom,
                width, height, responsiveScale);
        if (announcements.isEmpty()) {
            String empty = AnnouncementClientData.getAnnouncements().isEmpty()
                ? "Todavía no hay anuncios."
                : filter == 1 ? "Ya has leído todos los anuncios." : "Todavía no has leído anuncios.";
            graphics.drawCenteredString(font, empty, guiWidth() / 2, listTop + 24, 0xFFB8B8B8);
        } else {
            for (int i = 0; i < announcements.size(); i++) {
                int y = listTop + i * (CARD_HEIGHT + CARD_GAP) - (int)scroll;
                if (y + CARD_HEIGHT < listTop || y > listBottom) continue;
                drawAnnouncement(graphics, announcements.get(i), y);
            }
        }
        graphics.disableScissor();

        if (maxScroll > 0) {
            int barHeight = Math.max(22, (int)(viewHeight * (viewHeight / (double)contentHeight)));
            int barY = listTop + (int)((viewHeight - barHeight) * (scroll / maxScroll));
            graphics.fill(panelLeft + panelWidth - 5, listTop, panelLeft + panelWidth - 2, listBottom, 0x66333333);
            graphics.fill(panelLeft + panelWidth - 5, barY, panelLeft + panelWidth - 2, barY + barHeight, 0xFFB8B8B8);
        }

        super.render(graphics, logicalMouseX, logicalMouseY, partialTick);
        ResponsiveGui.end(graphics);
    }

    private void drawTab(GuiGraphics graphics, int x, int y, int tabWidth, String text, int tab) {
        int background = filter == tab ? 0xFF292929 : 0xFF777777;
        graphics.fill(x, y, x + tabWidth, y + 24, 0xFF050505);
        graphics.fill(x + 2, y + 2, x + tabWidth - 2, y + 22, background);
        graphics.drawCenteredString(font, text, x + tabWidth / 2, y + 8,
                filter == tab ? 0xFFFFFFFF : 0xFFE5E5E5);
    }

    private void drawAnnouncement(GuiGraphics graphics, AnnouncementSavedData.Announcement announcement, int y) {
        boolean read = AnnouncementClientData.hasRead(announcement.id());
        graphics.fill(cardLeft, y, cardLeft + cardWidth, y + CARD_HEIGHT, 0xB9000000);
        graphics.fill(cardLeft, y + CARD_HEIGHT - 1, cardLeft + cardWidth, y + CARD_HEIGHT, 0x33222222);
        graphics.renderItem(new ItemStack(Items.PAPER), cardLeft + 14, y + 22);

        int textX = cardLeft + 62;
        int titleColor = read ? 0xFF65D66F : 0xFFFF5555;
        graphics.drawString(font, trim(announcement.title(), 68), textX, y + 12, titleColor, false);
        graphics.drawString(font, trim(announcement.summary(), 76), textX, y + 34, 0xFFBDBDBD, false);

        if (admin) {
            int right = cardLeft + cardWidth - 14;
            graphics.drawString(font, "Editar", right - 40, y + 42, 0xFFB8B8B8, false);
        }
    }

    private String trim(String value, int max) {
        if (value == null) return "";
        return value.length() <= max ? value : value.substring(0, Math.max(0, max - 3)) + "...";
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float responsiveScale = responsiveScale();
        mouseX = ResponsiveGui.mouseX(mouseX, width, responsiveScale);
        mouseY = ResponsiveGui.mouseY(mouseY, height, responsiveScale);
        if (button == 0) {
            int tabY = 47;
            int tabX = panelLeft + 12;
            if (mouseY >= tabY && mouseY <= tabY + 24) {
                if (inside(mouseX, tabX, 116)) { filter = 0; scroll = 0; return true; }
                if (inside(mouseX, tabX + 122, 145)) { filter = 1; scroll = 0; return true; }
                if (inside(mouseX, tabX + 273, 132)) { filter = 2; scroll = 0; return true; }
            }

            if (admin && mouseY >= tabY && mouseY <= tabY + 24
                    && mouseX >= panelLeft + panelWidth - 106 && mouseX <= panelLeft + panelWidth - 12) {
                Minecraft.getInstance().setScreen(new AnnouncementEditorScreen(null));
                return true;
            }

            if (mouseX >= cardLeft && mouseX <= cardLeft + cardWidth
                    && mouseY >= listTop && mouseY <= listBottom) {
                int index = (int)((mouseY - listTop + scroll) / (CARD_HEIGHT + CARD_GAP));
                List<AnnouncementSavedData.Announcement> announcements = visibleAnnouncements();
                if (index >= 0 && index < announcements.size()) {
                    AnnouncementSavedData.Announcement announcement = announcements.get(index);
                    AnnouncementNetwork.markRead(announcement.id());
                    if (admin) {
                        Minecraft.getInstance().setScreen(new AnnouncementEditorScreen(announcement));
                    } else {
                        Minecraft.getInstance().setScreen(new AnnouncementDetailScreen(announcement));
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean inside(double mouseX, int x, int tabWidth) {
        return mouseX >= x && mouseX <= x + tabWidth;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        float responsiveScale = ResponsiveGui.scale(width, height, 900, 540);
        mouseX = ResponsiveGui.mouseX(mouseX, width, responsiveScale);
        mouseY = ResponsiveGui.mouseY(mouseY, height, responsiveScale);
        scroll -= delta * 28;
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
