package com.negative.negativeutils;

import net.minecraft.client.gui.GuiGraphics;

/** Mantiene los menús utilizables en resoluciones GUI reducidas. */
public final class ResponsiveGui {
    private ResponsiveGui() {}

    public static float scale(int width, int height, int referenceWidth, int referenceHeight) {
        return Math.max(0.30F, Math.min(1.0F,
                Math.min(width / (float) referenceWidth, height / (float) referenceHeight)));
    }

    public static void begin(GuiGraphics graphics, int width, int height, float scale) {
        begin(graphics, width, height, scale, height);
    }

    /** Escala un lienzo de altura fija y lo centra en la pantalla disponible. */
    public static void begin(GuiGraphics graphics, int width, int height, float scale, int referenceHeight) {
        graphics.pose().pushPose();
        graphics.pose().translate(width / 2.0D, height / 2.0D, 0.0D);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.pose().translate(-width / 2.0D, -referenceHeight / 2.0D, 0.0D);
    }

    public static void end(GuiGraphics graphics) { graphics.pose().popPose(); }

    public static double mouseX(double x, int width, float scale) {
        return (x - width / 2.0D) / scale + width / 2.0D;
    }

    public static double mouseY(double y, int height, float scale) {
        return mouseY(y, height, scale, height);
    }

    public static double mouseY(double y, int height, float scale, int referenceHeight) {
        return (y - height / 2.0D) / scale + referenceHeight / 2.0D;
    }
}