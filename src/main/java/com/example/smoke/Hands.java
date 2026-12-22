package com.example.smoke;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** First-person hand with a cigarette or bottle, drawn over the HUD. */
public final class Hands {
    private static float ease(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    /** 0..1: goes up, holds, comes back down. */
    private static float lift(float progress) {
        return ease(progress / 0.3f) * ease((1 - progress) / 0.3f);
    }

    public static void render(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.options.getCameraType().isFirstPerson() || mc.options.hideGui) return;
        boolean drinking = SmokeClient.drink > 0;
        if (!drinking && !SmokeClient.cigarette) return;

        int w = g.guiWidth(), h = g.guiHeight();
        float left = drinking ? SmokeClient.drink : SmokeClient.puff;
        float total = drinking ? SmokeClient.DRINK_TIME : SmokeClient.PUFF_TIME;
        float progress = left > 0 ? 1 - (left - partial) / total : 0;
        float up = left > 0 ? lift(progress) : 0;
        float breathe = (float) Math.sin((mc.player.tickCount + partial) * 0.08f) * 2;

        // from the lower right corner towards the mouth
        float x = w * 0.74f + (w * 0.54f - w * 0.74f) * up;
        float y = h * 0.80f + (h * 0.70f - h * 0.80f) * up + breathe;

        var pose = g.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(h / 240f, h / 240f);
        pose.rotate(-0.45f - 0.25f * up);

        // arm
        g.fill(0, 8, 34, 130, 0xFFC68E6F);
        g.fill(26, 8, 34, 130, 0xFFA87357);
        g.fill(0, 55, 34, 130, 0xFF1F5C3A);
        g.fill(26, 55, 34, 130, 0xFF17462C);

        if (drinking) {
            pose.pushMatrix();
            pose.rotate(-1.1f * up);
            g.fill(2, -38, 28, 26, 0xE02E7D46);
            g.fill(10, -58, 20, -38, 0xE02E7D46);
            g.fill(10, -63, 20, -58, 0xFFD4AF37);
            g.fill(2, -18, 28, 6, 0xFFE8E4D0);
            g.fill(5, -34, 9, 22, 0x60FFFFFF);
            pose.popMatrix();
        } else {
            g.fill(-30, 6, 12, 13, 0xFFF2F0EA);   // paper
            g.fill(2, 6, 16, 13, 0xFFD9903D);     // filter
            boolean inhale = progress > 0.3f && progress < 0.65f;
            g.fill(-35, 6, -30, 13, inhale ? 0xFFFFD23F : 0xFFE8541E);
            // smoke from the tip
            float time = mc.player.tickCount + partial;
            for (int i = 0; i < 8; i++) {
                float t = (time * 0.02f + i / 8f) % 1f;
                int sx = -34 + (int) (Math.sin(t * 7 + i) * 5), sy = 4 - (int) (t * 55);
                int size = 2 + (int) (t * 5), alpha = (int) ((1 - t) * 90);
                g.fill(sx, sy, sx + size, sy + size, alpha << 24 | 0xDDDDDD);
            }
        }
        // fingers over the item
        g.fill(-2, -2, 9, 12, 0xFFD09A7A);
        g.fill(12, -2, 23, 12, 0xFFD09A7A);
        g.fill(0, 11, 34, 26, 0xFFC68E6F);
        pose.popMatrix();

        // exhale cloud
        if (!drinking && left > 0 && progress > 0.7f) {
            float t = (progress - 0.7f) / 0.3f;
            for (int i = 0; i < 24; i++) {
                int cx = w / 2 + (int) (Math.sin(i * 2.4f) * t * w * 0.18f);
                int cy = (int) (h * 0.66f - t * h * 0.18f + Math.cos(i * 1.7f) * t * 24);
                int size = 5 + (int) (t * 16) + i % 5;
                g.fill(cx, cy, cx + size, cy + size, (int) ((1 - t) * 55) << 24 | 0xE6E6E6);
            }
        }
    }
}
