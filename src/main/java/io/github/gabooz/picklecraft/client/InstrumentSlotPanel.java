package io.github.gabooz.picklecraft.client;

import io.github.gabooz.picklecraft.instrument.Instruments;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class InstrumentSlotPanel {
    private InstrumentSlotPanel() {}

    public static void draw(GuiGraphicsExtractor graphics, int left, int top) {
        for (int i = 0; i < Instruments.COUNT; i++) {
            int x = left + Instruments.x(i) - 1;
            int y = top + Instruments.y(i) - 1;
            graphics.fill(x, y, x + 18, y + 18, 0xff4f4334);
            graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xff84735c);
        }
    }
}
