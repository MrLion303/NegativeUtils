package com.negative.negativeutils;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class AnnouncementEditorScreen extends Screen {
    private static final int MAX_BODY_LENGTH = 4096;

    private record VisualLine(int start, int end) {}

    private final AnnouncementSavedData.Announcement original;
    private EditBox title;
    private EditBox summary;
    private String bodyText = "";
    private int cursor;
    private int selectionAnchor;
    private int firstVisibleLine;
    private int bodyX;
    private int bodyY;
    private int bodyWidth;
    private int bodyHeight;
    private boolean bodyFocused;
    private boolean draggingBody;

    public AnnouncementEditorScreen(AnnouncementSavedData.Announcement original) {
        super(Component.literal(original == null ? "Crear anuncio" : "Editar anuncio"));
        this.original = original;
        if (original != null) {
            bodyText = original.body();
            cursor = bodyText.length();
            selectionAnchor = cursor;
        }
    }

    private float responsiveScale() {
        return ResponsiveGui.scale(width, height, 960, 600);
    }

    private int guiWidth() {
        return ResponsiveGui.logicalWidth(width, height, responsiveScale());
    }

    private int guiHeight() {
        return ResponsiveGui.logicalHeight(width, height, responsiveScale());
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(760, guiWidth() - 28);
        int left = (guiWidth() - panelWidth) / 2;
        int fieldWidth = panelWidth - 48;

        title = makeField(left + 24, 78, fieldWidth, "Título");
        title.setMaxLength(80);
        summary = makeField(left + 24, 126, fieldWidth, "Descripción corta");
        summary.setMaxLength(180);

        if (original != null) {
            title.setValue(original.title());
            summary.setValue(original.summary());
        }

        bodyX = left + 24;
        bodyY = 194;
        bodyWidth = fieldWidth;
        bodyHeight = Math.max(90, guiHeight() - bodyY - 78);

        addRenderableWidget(Button.builder(Component.literal("Volver"),
                button -> Minecraft.getInstance().setScreen(new AnnouncementListScreen(true)))
                .bounds(left + 12, 34, 76, 22).build());

        addRenderableWidget(Button.builder(Component.literal("Guardar"),
                button -> saveAnnouncement())
                .bounds(left + panelWidth - 116, guiHeight() - 48, 94, 24).build());

        if (original != null) {
            addRenderableWidget(Button.builder(Component.literal("Eliminar"),
                    button -> {
                        AnnouncementNetwork.delete(original.id());
                        Minecraft.getInstance().setScreen(new AnnouncementListScreen(true));
                    }).bounds(left + 12, guiHeight() - 48, 94, 24).build());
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
        AnnouncementNetwork.save(original == null ? null : original.id(),
                title.getValue(), summary.getValue(), bodyText);
        Minecraft.getInstance().setScreen(new AnnouncementListScreen(true));
    }

    private void replaceSelection(String inserted) {
        int start = Math.min(cursor, selectionAnchor);
        int end = Math.max(cursor, selectionAnchor);
        String safe = inserted == null ? "" : inserted.replace("\r\n", "\n").replace('\r', '\n');
        int remaining = MAX_BODY_LENGTH - (bodyText.length() - (end - start));
        if (safe.length() > remaining) safe = safe.substring(0, Math.max(0, remaining));
        bodyText = bodyText.substring(0, start) + safe + bodyText.substring(end);
        cursor = start + safe.length();
        selectionAnchor = cursor;
        ensureCursorVisible();
    }

    private boolean hasSelection() {
        return cursor != selectionAnchor;
    }

    private void moveCursor(int next, boolean extendSelection) {
        cursor = Math.max(0, Math.min(bodyText.length(), next));
        if (!extendSelection) selectionAnchor = cursor;
        ensureCursorVisible();
    }

    private void ensureCursorVisible() {
        List<VisualLine> lines = visualLines();
        int row = lineAt(cursor, lines);
        int visibleRows = Math.max(1, (bodyHeight - 18) / 12);
        if (row < firstVisibleLine) firstVisibleLine = row;
        if (row >= firstVisibleLine + visibleRows) firstVisibleLine = row - visibleRows + 1;
        firstVisibleLine = Math.max(0, Math.min(firstVisibleLine, Math.max(0, lines.size() - visibleRows)));
    }

    private int lineAt(int index, List<VisualLine> lines) {
        for (int i = 0; i < lines.size(); i++) {
            VisualLine line = lines.get(i);
            if (index >= line.start() && index <= line.end()) return i;
        }
        return Math.max(0, lines.size() - 1);
    }

    private List<VisualLine> visualLines() {
        List<VisualLine> lines = new ArrayList<>();
        int paragraphStart = 0;
        while (paragraphStart <= bodyText.length()) {
            int newline = bodyText.indexOf('\n', paragraphStart);
            int paragraphEnd = newline < 0 ? bodyText.length() : newline;
            if (paragraphStart == paragraphEnd) {
                lines.add(new VisualLine(paragraphStart, paragraphEnd));
            } else {
                int start = paragraphStart;
                while (start < paragraphEnd) {
                    int end = start;
                    int lastSpace = -1;
                    int usedWidth = 0;
                    while (end < paragraphEnd) {
                        int codePoint = bodyText.codePointAt(end);
                        int nextEnd = end + Character.charCount(codePoint);
                        int glyphWidth = font.width(new String(Character.toChars(codePoint)));
                        if (usedWidth + glyphWidth > bodyWidth - 18 && end > start) break;
                        if (Character.isWhitespace(codePoint)) lastSpace = end;
                        usedWidth += glyphWidth;
                        end = nextEnd;
                    }
                    if (end >= paragraphEnd) {
                        lines.add(new VisualLine(start, paragraphEnd));
                        start = paragraphEnd;
                    } else {
                        int split = lastSpace > start ? lastSpace + 1 : Math.max(start + 1, end);
                        lines.add(new VisualLine(start, split));
                        start = split;
                    }
                }
            }
            if (newline < 0) break;
            paragraphStart = newline + 1;
            if (paragraphStart == bodyText.length()) {
                lines.add(new VisualLine(paragraphStart, paragraphStart));
                break;
            }
        }
        if (lines.isEmpty()) lines.add(new VisualLine(0, 0));
        return lines;
    }

    private int positionAt(double mouseX, VisualLine line) {
        int relativeX = (int)mouseX - (bodyX + 9);
        int best = line.start();
        int bestDistance = Math.abs(relativeX);
        for (int i = line.start(); i < line.end(); i++) {
            int widthAt = font.width(bodyText.substring(line.start(), i + 1));
            int distance = Math.abs(relativeX - widthAt);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = i + 1;
            }
        }
        return best;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        float responsiveScale = responsiveScale();
        int logicalMouseX = (int) ResponsiveGui.mouseX(mouseX, width, responsiveScale);
        int logicalMouseY = (int) ResponsiveGui.mouseY(mouseY, height, responsiveScale);
        ResponsiveGui.begin(graphics, width, height, responsiveScale);

        int panelWidth = Math.min(760, guiWidth() - 28);
        int left = (guiWidth() - panelWidth) / 2;
        graphics.fill(left, 24, left + panelWidth, guiHeight() - 24, 0xE9000000);
        graphics.fill(left, 24, left + panelWidth, 26, 0xFF777777);

        graphics.drawCenteredString(font, original == null ? "Crear anuncio" : "Editar anuncio",
                guiWidth() / 2, 40, 0xFFFFFFFF);
        graphics.drawString(font, "Título", left + 24, 61, 0xFFDDE6EF, false);
        graphics.drawString(font, "Descripción corta", left + 24, 109, 0xFFDDE6EF, false);
        graphics.drawString(font, "Descripción larga", left + 24, 174, 0xFFDDE6EF, false);
        graphics.drawString(font, "Escribe libremente. Usa Enter para saltos de línea y Ctrl+A/C/V para editar.",
                left + 150, 174, 0xFF9AAFC1, false);

        graphics.fill(bodyX - 2, bodyY - 2, bodyX + bodyWidth + 2, bodyY + bodyHeight + 2,
                bodyFocused ? 0xFF54D6FF : 0xFF465361);
        graphics.fill(bodyX, bodyY, bodyX + bodyWidth, bodyY + bodyHeight, 0xFF101820);

        List<VisualLine> lines = visualLines();
        int visibleRows = Math.max(1, (bodyHeight - 16) / 12);
        firstVisibleLine = Math.max(0, Math.min(firstVisibleLine, Math.max(0, lines.size() - visibleRows)));

        int selectionStart = Math.min(cursor, selectionAnchor);
        int selectionEnd = Math.max(cursor, selectionAnchor);
        ResponsiveGui.enableScissor(graphics, bodyX + 4, bodyY + 4, bodyX + bodyWidth - 4,
                bodyY + bodyHeight - 4, width, height, responsiveScale);

        for (int row = 0; row < visibleRows && firstVisibleLine + row < lines.size(); row++) {
            VisualLine line = lines.get(firstVisibleLine + row);
            int y = bodyY + 8 + row * 12;

            if (selectionEnd > line.start() && selectionStart < line.end()) {
                int from = Math.max(selectionStart, line.start());
                int to = Math.min(selectionEnd, line.end());
                int x1 = bodyX + 9 + font.width(bodyText.substring(line.start(), from));
                int x2 = bodyX + 9 + font.width(bodyText.substring(line.start(), to));
                graphics.fill(x1, y - 1, x2, y + 10, 0xFF315D80);
            }

            String lineText = bodyText.substring(line.start(), line.end());
            if (!lineText.isEmpty()) {
                graphics.drawString(font, lineText, bodyX + 9, y, 0xFFE5EAF0, false);
            }

            if (bodyFocused && cursor >= line.start() && cursor <= line.end()
                    && (Util.getMillis() / 500L) % 2L == 0L) {
                int cursorX = bodyX + 9 + font.width(bodyText.substring(line.start(), cursor));
                graphics.fill(cursorX, y - 1, cursorX + 1, y + 10, 0xFFFFFFFF);
            }
        }

        if (bodyText.isEmpty() && !bodyFocused) {
            graphics.drawString(font, "Escribe aquí el contenido completo del anuncio...",
                    bodyX + 9, bodyY + 8, 0xFF667786, false);
        }
        graphics.disableScissor();

        if (lines.size() > visibleRows) {
            int trackX = bodyX + bodyWidth - 7;
            int trackY = bodyY + 5;
            int trackHeight = bodyHeight - 10;
            int thumbHeight = Math.max(22, trackHeight * visibleRows / lines.size());
            int thumbY = trackY + (trackHeight - thumbHeight) * firstVisibleLine
                    / Math.max(1, lines.size() - visibleRows);
            graphics.fill(trackX, trackY, trackX + 3, trackY + trackHeight, 0x66333A43);
            graphics.fill(trackX, thumbY, trackX + 3, thumbY + thumbHeight, 0xFF54D6FF);
        }

        super.render(graphics, logicalMouseX, logicalMouseY, partialTick);
        ResponsiveGui.end(graphics);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float responsiveScale = responsiveScale();
        mouseX = ResponsiveGui.mouseX(mouseX, width, responsiveScale);
        mouseY = ResponsiveGui.mouseY(mouseY, height, responsiveScale);
        if (button == 0 && mouseX >= bodyX && mouseX <= bodyX + bodyWidth
                && mouseY >= bodyY && mouseY <= bodyY + bodyHeight) {
            bodyFocused = true;
            setFocused(null);
            List<VisualLine> lines = visualLines();
            int row = firstVisibleLine + Math.max(0, (int)(mouseY - bodyY - 4) / 12);
            row = Math.max(0, Math.min(row, lines.size() - 1));
            int position = positionAt(mouseX, lines.get(row));
            cursor = position;
            selectionAnchor = position;
            draggingBody = true;
            return true;
        }
        bodyFocused = false;
        draggingBody = false;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        float responsiveScale = responsiveScale();
        mouseX = ResponsiveGui.mouseX(mouseX, width, responsiveScale);
        mouseY = ResponsiveGui.mouseY(mouseY, height, responsiveScale);
        dragX /= responsiveScale;
        dragY /= responsiveScale;
        if (draggingBody && button == 0) {
            List<VisualLine> lines = visualLines();
            int row = firstVisibleLine + Math.max(0, (int)(mouseY - bodyY - 4) / 12);
            row = Math.max(0, Math.min(row, lines.size() - 1));
            cursor = positionAt(mouseX, lines.get(row));
            ensureCursorVisible();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        float responsiveScale = responsiveScale();
        mouseX = ResponsiveGui.mouseX(mouseX, width, responsiveScale);
        mouseY = ResponsiveGui.mouseY(mouseY, height, responsiveScale);
        if (button == 0) draggingBody = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        float responsiveScale = ResponsiveGui.scale(width, height, 960, 600);
        mouseX = ResponsiveGui.mouseX(mouseX, width, responsiveScale);
        mouseY = ResponsiveGui.mouseY(mouseY, height, responsiveScale);
        if (mouseX >= bodyX && mouseX <= bodyX + bodyWidth
                && mouseY >= bodyY && mouseY <= bodyY + bodyHeight) {
            int visibleRows = Math.max(1, (bodyHeight - 16) / 12);
            int maxScroll = Math.max(0, visualLines().size() - visibleRows);
            firstVisibleLine = Math.max(0, Math.min(maxScroll,
                    firstVisibleLine - (int)Math.signum(delta) * 3));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!bodyFocused) return super.keyPressed(keyCode, scanCode, modifiers);

        boolean shift = hasShiftDown();
        boolean control = hasControlDown();

        if (control && keyCode == GLFW.GLFW_KEY_A) {
            selectionAnchor = 0;
            cursor = bodyText.length();
            ensureCursorVisible();
            return true;
        }
        if (control && (keyCode == GLFW.GLFW_KEY_C || keyCode == GLFW.GLFW_KEY_X)) {
            if (hasSelection()) {
                int start = Math.min(cursor, selectionAnchor);
                int end = Math.max(cursor, selectionAnchor);
                Minecraft.getInstance().keyboardHandler.setClipboard(bodyText.substring(start, end));
                if (keyCode == GLFW.GLFW_KEY_X) replaceSelection("");
            }
            return true;
        }
        if (control && keyCode == GLFW.GLFW_KEY_V) {
            replaceSelection(Minecraft.getInstance().keyboardHandler.getClipboard());
            return true;
        }

        switch (keyCode) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                replaceSelection("\n");
                return true;
            }
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (hasSelection()) replaceSelection("");
                else if (cursor > 0) {
                    selectionAnchor = cursor - 1;
                    replaceSelection("");
                }
                return true;
            }
            case GLFW.GLFW_KEY_DELETE -> {
                if (hasSelection()) replaceSelection("");
                else if (cursor < bodyText.length()) {
                    selectionAnchor = cursor + 1;
                    replaceSelection("");
                }
                return true;
            }
            case GLFW.GLFW_KEY_LEFT -> {
                moveCursor(cursor - (cursor > 0 ? 1 : 0), shift);
                return true;
            }
            case GLFW.GLFW_KEY_RIGHT -> {
                moveCursor(cursor + (cursor < bodyText.length() ? 1 : 0), shift);
                return true;
            }
            case GLFW.GLFW_KEY_HOME -> {
                List<VisualLine> lines = visualLines();
                VisualLine line = lines.get(lineAt(cursor, lines));
                moveCursor(line.start(), shift);
                return true;
            }
            case GLFW.GLFW_KEY_END -> {
                List<VisualLine> lines = visualLines();
                VisualLine line = lines.get(lineAt(cursor, lines));
                moveCursor(line.end(), shift);
                return true;
            }
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN -> {
                List<VisualLine> lines = visualLines();
                int row = lineAt(cursor, lines);
                int column = cursor - lines.get(row).start();
                int nextRow = Math.max(0, Math.min(lines.size() - 1,
                        row + (keyCode == GLFW.GLFW_KEY_UP ? -1 : 1)));
                VisualLine next = lines.get(nextRow);
                moveCursor(Math.min(next.end(), next.start() + column), shift);
                return true;
            }
            case GLFW.GLFW_KEY_ESCAPE -> {
                bodyFocused = false;
                return true;
            }
        }

        return true;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (!bodyFocused) return super.charTyped(codePoint, modifiers);
        if (codePoint >= 32 && codePoint != 127 && bodyText.length() < MAX_BODY_LENGTH) {
            replaceSelection(String.valueOf(codePoint));
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
