package com.example.smoke;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Scales and soft "hallucinations" (slow color waves, no flashing). */
final class Effects {
    private static float time, power, drawn;
    private static final Canvas layer = new Canvas("fx", 4);

    static void tick() {
        time++;
        float level = Math.max(SmokeClient.smoked, SmokeClient.drunk);
        boolean on = Config.effects && (level >= 0.95f || (power > 0 && level > 0.75f));
        power = Math.max(0f, Math.min(1f, power + (on ? 0.02f : -0.02f)));
    }

    static void render(GuiGraphics g) {
        int w = g.guiWidth(), h = g.guiHeight();
        if (power > 0 && Config.effects) {
            int rgb = java.awt.Color.HSBtoRGB(time / 400f, 0.7f, 1f) & 0xFFFFFF;
            g.fill(0, 0, w, h, ((int) (40 * power) << 24) | rgb);
            if (drawn != time) {
                drawn = time;
                layer.begin(g);
                for (int i = 0; i < 9; i++) {
                    float x = w * (0.5f + 0.45f * (float) Math.sin(time * 0.011f + i * 2.1f));
                    float y = h * (0.5f + 0.42f * (float) Math.cos(time * 0.014f + i * 1.3f));
                    int c = java.awt.Color.HSBtoRGB(time / 300f + i / 9f, 0.8f, 1f) & 0xFFFFFF;
                    layer.disc(x, y, 14 + 8 * (float) Math.sin(time * 0.05f + i), ((int) (60 * power) << 24) | c);
                }
                layer.end();
            }
            layer.draw(g);
            for (int k = 0; k < 6; k++) {
                int a = (int) ((60 - k * 9) * power) << 24, d = k * 8;
                g.fill(d, d, w - d, d + 8, a);
                g.fill(d, h - d - 8, w - d, h - d, a);
                g.fill(d, d + 8, d + 8, h - d - 8, a);
                g.fill(w - d - 8, d + 8, w - d, h - d - 8, a);
            }
        }
        if (Config.bars) {
            bar(g, 8, "Курение", SmokeClient.smoked, 0xFFFF7A33);
            bar(g, 28, "Трезвость", 1f - SmokeClient.drunk, 0xFF44DD77);
        }
    }

    private static void bar(GuiGraphics g, int y, String name, float v, int color) {
        g.drawString(Minecraft.getInstance().font, name + " " + Math.round(v * 100) + "%", 8, y, 0xFFFFFFFF, true);
        g.fill(8, y + 11, 108, y + 15, 0xAA000000);
        g.fill(8, y + 11, 8 + Math.round(v * 100), y + 15, color);
    }
}
