package com.negative.negativeutils;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class TimeDelayScreen extends Screen {
    private static final int MIN_DELAY_TICKS = 1;
    private static final int MAX_DELAY_TICKS = 24 * 60 * 60 * 20;

    private final BlockPos blockPos;
    private final int currentDelayTicks;

    private EditBox secondsInput;
    private Component status = Component.empty();
    private int statusColor = 0xFFFFFF;

    public TimeDelayScreen(BlockPos blockPos, int currentDelayTicks) {
        super(Component.literal("Configurar bloque de tiempo"));
        this.blockPos = blockPos;
        this.currentDelayTicks = currentDelayTicks;
    }

    @Override
    protected void init() {
        secondsInput = new EditBox(
                this.font,
                this.width / 2 - 60,
                this.height / 2 - 20,
                120,
                20,
                Component.literal("Segundos")
        );

        secondsInput.setMaxLength(12);
        NegativeUtilsGuiStyle.styleField(secondsInput);
        secondsInput.setValue(formatSeconds(currentDelayTicks));
        secondsInput.setFilter(text ->
                text.isEmpty() || text.matches("\\d*(?:[.,]\\d*)?")
        );

        this.addRenderableWidget(secondsInput);

        this.addRenderableWidget(
                Button.builder(
                                Component.literal("Guardar"),
                                button -> saveDelay()
                        )
                        .bounds(this.width / 2 - 105, this.height / 2 + 20, 100, 20)
                        .build()
        );

        this.addRenderableWidget(
                Button.builder(
                                Component.literal("Cerrar"),
                                button -> this.onClose()
                        )
                        .bounds(this.width / 2 + 5, this.height / 2 + 20, 100, 20)
                        .build()
        );

        this.setInitialFocus(secondsInput);
    }

    private static String formatSeconds(int ticks) {
        return java.math.BigDecimal.valueOf(ticks)
                .divide(java.math.BigDecimal.valueOf(20))
                .stripTrailingZeros()
                .toPlainString();
    }

    private void saveDelay() {
        try {
            String value = secondsInput.getValue().trim().replace(',', '.');
            double seconds = Double.parseDouble(value);
            if (!Double.isFinite(seconds)) {
                throw new NumberFormatException("Tiempo no finito");
            }

            if (seconds < 0.05 || seconds > 86400.0) {
                setStatus("Elige entre 0.05 y 86400 segundos.", 0xFF5555);
                return;
            }

            long requestedTicks = Math.round(seconds * 20.0);
            int ticks = (int) Math.max(MIN_DELAY_TICKS, Math.min(MAX_DELAY_TICKS, requestedTicks));
            TimeDelayNetwork.setDelay(blockPos, ticks);
            setStatus("Se envió la demora al servidor.", 0x55FF55);
        } catch (NumberFormatException exception) {
            setStatus("Escribe una cantidad válida de segundos.", 0xFF5555);
        }
    }

    private void setStatus(String text, int color) {
        status = Component.literal(text);
        statusColor = color;
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        this.renderBackground(graphics);
        NegativeUtilsGuiStyle.renderFrame(graphics, width, height);
        super.render(graphics, mouseX, mouseY, partialTick);

        graphics.drawCenteredString(
                this.font,
                "Bloque de tiempo",
                this.width / 2,
                this.height / 2 - 65,
                0xFFFFFF
        );

        graphics.drawCenteredString(
                this.font,
                "Demora en segundos (0.05-86400)",
                this.width / 2,
                this.height / 2 - 40,
                0xAAAAAA
        );

        graphics.drawCenteredString(
                this.font,
                status,
                this.width / 2,
                this.height / 2 + 50,
                statusColor
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}