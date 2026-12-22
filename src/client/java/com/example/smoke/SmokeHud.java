package com.example.smoke;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class SmokeHud {
    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!SmokeState.visible || mc.player == null || mc.options.hideGui
                || !mc.options.getCameraType().isFirstPerson()) return;

        boolean in = SmokeState.inhale > 0;
        int w = g.guiWidth(), h = g.guiHeight();
        // во время затяжки сигарета подносится ко рту
        float x = in ? w * 0.54f : w * 0.70f;
        float y = in ? h * 0.80f : h * 0.74f;

        int body = SmokeState.type == 2 ? 0xFF6B4226 : 0xFFF2F2F2;
        int filter = SmokeState.type == 1 ? 0xFF3FA66B
                : SmokeState.type == 2 ? 0xFF4A2D18 : 0xFFD08A3E;
        int thick = SmokeState.type == 2 ? 14 : 9;

        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().rotate(0.5f);
        g.fill(0, 0, 60, thick, body);
        g.fill(60, 0, 84, thick, filter);
        g.fill(-4, 0, 0, thick, in ? 0xFFFF6A00 : 0xFF777777);
        g.fill(48, thick, 66, thick + 40, 0xFFC68E6E); // пальцы
        g.pose().popMatrix();
    }
}
