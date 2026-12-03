package com.negative.negativeutils;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AnnouncementEditorScreen extends Screen {
    private static final int BODY_ROWS = 8;
    private final AnnouncementSavedData.Announcement original;
    private EditBox title;
    private EditBox summary;
    private final List<EditBox> bodyLines = new ArrayList<>();

    public AnnouncementEditorScreen(AnnouncementSavedData.Announcement original) {
        super(Component.literal(original == null ? "Crear anuncio" : "Editar anuncio"));
        this.original = original;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(650, width - 28);
        int left = (width - panelWidth) / 2;
        int fieldWidth = panelWidth - 48;

        title = makeField(left + 24, 76, fieldWidth, "Título");
        summary = makeField(left + 24, 124, fieldWidth, "Descripción corta");

        bodyLines.clear();
        String[] savedLines = original == null ? new String[0] : original.body().split("\n", -1);
        for (int i = 0; i < BODY_ROWS; i++) {
            EditBox line = makeField(left + 24, 202 + i * 25, fieldWidth, "Línea " + (i + 1));
            line.setMaxLength(256);
            if (i < savedLines.length) line.setValue(savedLines[i]);
            bodyLines.add(line);
        }

        if (original != null) {
            title.setValue(original.title());
            summary.setValue(original.summary());
        }

        addRenderableWidget(Button.builder(Component.literal("Guardar"),
                button -> saveAnnouncement())
                .bounds(left + panelWidth - 222, height - 43, 94, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Cancelar"),
                button -> Minecraft.getInstance().setScreen(new AnnouncementListScreen(true)))
                .bounds(left + panelWidth - 118, height - 43, 94, 22).build());

        if (original != null) {
            addRenderableWidget(Button.builder(Component.literal("Eliminar"),
                    button -> {
                        AnnouncementNetwork.delete(original.id());
                        Minecraft.getInstance().setScreen(new AnnouncementListScreen(true));
                    }).bounds(left + 24, height - 43, 94, 22).build());
        }
    }

    private EditBox makeField(int x, int y, int fieldWidth, String hint) {
        EditBox field = new EditBox(font, x, y, fieldWidth, 20, Component.literal(hint));
        field.setMaxLength(360);
        field.setHint(Component.literal(hint));
        NegativeUtilsGuiStyle.styleField(field);
        addRenderableWidget(field);
        return field;
    }

    private void saveAnnouncement() {
        StringBuilder body = new StringBuilder();
        int lastNonEmpty = -1;
        for (int i = 0; i < bodyLines.size(); i++) {
            if (!bodyLines.get(i).getValue().isBlank()) lastNonEmpty = i;
        }
        for (int i = 0; i <= lastNonEmpty; i++) {
            if (i > 0) body.append('\n');
            body.append(bodyLines.get(i).getValue());
        }
        AnnouncementNetwork.save(original == null ? null : original.id(),
                title.getValue(), summary.getValue(), body.toString());
        Minecraft.getInstance().setScreen(new AnnouncementListScreen(true));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        NegativeUtilsGuiStyle.renderFrame(graphics, width, height);
        int panelWidth = Math.min(650, width - 28);
        int left = (width - panelWidth) / 2;
        graphics.fill(left, 24, left + panelWidth, height - 24, 0xE8141B24);
        graphics.fill(left, 24, left + panelWidth, 26, 0xFF54D6FF);
        graphics.drawCenteredString(font, original == null ? "Crear anuncio" : "Editar anuncio",
                width / 2, 37, 0xFFFFFFFF);
        graphics.drawString(font, "Título", left + 24, 60, 0xFFDDE6EF, false);
        graphics.drawString(font, "Descripción corta (aparece en la lista)", left + 24, 108, 0xFFDDE6EF, false);
        graphics.drawString(font, "Descripción larga (una línea por campo; se mostrará completa al abrir el anuncio)",
                left + 24, 180, 0xFFDDE6EF, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
