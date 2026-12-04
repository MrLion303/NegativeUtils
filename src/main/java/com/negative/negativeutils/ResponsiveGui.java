package com.negative.negativeutils;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Escala el lienzo completo del menú solo cuando la resolución GUI no alcanza
 * el tamaño de referencia. En escritorio el factor es 1 y no cambia ningún píxel.
 */
public final class ResponsiveGui {
    private ResponsiveGui() {}

    public static float scale(int width, int height, int referenceWidth, int referenceHeight) {
        if (width <= 0 || height <= 0 || referenceWidth <= 0 || referenceHeight <= 0) return 1.0F;
        return Math.min(1.0F, Math.min(
                width / (float) referenceWidth,
                height / (float) referenceHeight));
    }

    public static int logicalWidth(int width, int height, float scale) {
        return Math.max(width, Math.round(width / Math.max(0.01F, scale)));
    }

    public static int logicalHeight(int width, int height, float scale) {
        return Math.max(height, Math.round(height / Math.max(0.01F, scale)));
    }

    /** Centra el lienzo virtual y aplica una sola transformación a todo el menú. */
    public static void begin(GuiGraphics graphics, int width, int height, float scale) {
        int logicalWidth = logicalWidth(width, height, scale);
        int logicalHeight = logicalHeight(width, height, scale);
        graphics.pose().pushPose();
        graphics.pose().translate(width / 2.0D, height / 2.0D, 0.0D);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.pose().translate(-logicalWidth / 2.0D, -logicalHeight / 2.0D, 0.0D);
    }

    /** Convierte los rectángulos de recorte: GuiGraphics no transforma el scissor con PoseStack. */
    public static void enableScissor(
            GuiGraphics graphics,
            int left, int top, int right, int bottom,
            int screenWidth, int screenHeight, float scale
    ) {
        int logicalWidth = logicalWidth(screenWidth, screenHeight, scale);
        int logicalHeight = logicalHeight(screenWidth, screenHeight, scale);
        double physicalLeft = screenWidth / 2.0D + scale * (left - logicalWidth / 2.0D);
        double physicalTop = screenHeight / 2.0D + scale * (top - logicalHeight / 2.0D);
        double physicalRight = screenWidth / 2.0D + scale * (right - logicalWidth / 2.0D);
        double physicalBottom = screenHeight / 2.0D + scale * (bottom - logicalHeight / 2.0D);
        int clippedLeft = Math.max(0, (int) Math.floor(physicalLeft));
        int clippedTop = Math.max(0, (int) Math.floor(physicalTop));
        int clippedRight = Math.min(screenWidth, (int) Math.ceil(physicalRight));
        int clippedBottom = Math.min(screenHeight, (int) Math.ceil(physicalBottom));
        if (clippedRight > clippedLeft && clippedBottom > clippedTop) {
            graphics.enableScissor(clippedLeft, clippedTop, clippedRight, clippedBottom);
        } else {
            graphics.enableScissor(0, 0, 0, 0);
        }
    }

    public static void end(GuiGraphics graphics) {
        graphics.pose().popPose();
    }

    /** Convierte el cursor físico a las coordenadas del mismo lienzo virtual. */
    public static double mouseX(double x, int width, float scale) {
        int logicalWidth = logicalWidth(width, 1, scale);
        return (x - width / 2.0D) / scale + logicalWidth / 2.0D;
    }

    public static double mouseY(double y, int height, float scale) {
        int logicalHeight = logicalHeight(1, height, scale);
        return (y - height / 2.0D) / scale + logicalHeight / 2.0D;
    }
}
