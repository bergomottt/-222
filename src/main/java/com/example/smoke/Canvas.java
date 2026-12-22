package com.example.smoke;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import java.util.Arrays;

/** Software canvas: shapes are drawn in memory, uploaded only when changed, shown with ONE blit. */
final class Canvas {
    private final Identifier id;
    private final int scale;
    private DynamicTexture tex;
    private int[] buf;
    private int w, h, x0, y0, x1, y1, ox0, oy0, ox1, oy1;

    Canvas(String name, int scale) {
        this.id = Identifier.fromNamespaceAndPath("smokemod", "canvas/" + name);
        this.scale = scale;
    }

    void begin(GuiGraphics g) {
        int nw = g.guiWidth() / scale + 1, nh = g.guiHeight() / scale + 1;
        if (tex == null || nw != w || nh != h) {
            w = nw; h = nh;
            tex = new DynamicTexture(() -> id.toString(), w, h, true);
            Minecraft.getInstance().getTextureManager().register(id, tex);
            buf = new int[w * h];
            x1 = y1 = 0; x0 = w; y0 = h;
        }
        ox0 = x0; oy0 = y0; ox1 = x1; oy1 = y1;
        for (int y = y0; y < y1; y++) Arrays.fill(buf, y * w + x0, y * w + x1, 0);
        x0 = w; y0 = h; x1 = y1 = 0;
    }

    private void span(int y, int l, int r, int c) {
        l = Math.max(0, l); r = Math.min(w, r);
        if (y < 0 || y >= h || r <= l) return;
        x0 = Math.min(x0, l); x1 = Math.max(x1, r); y0 = Math.min(y0, y); y1 = Math.max(y1, y + 1);
        int a = c >>> 24;
        if (a == 255) { Arrays.fill(buf, y * w + l, y * w + r, c); return; }
        for (int i = y * w + l; i < y * w + r; i++) {
            int d = buf[i], da = (d >>> 24) * (255 - a) / 255, oa = a + da;
            if (oa == 0) continue;
            int red = ((c >> 16 & 255) * a + (d >> 16 & 255) * da) / oa;
            int green = ((c >> 8 & 255) * a + (d >> 8 & 255) * da) / oa;
            int blue = ((c & 255) * a + (d & 255) * da) / oa;
            buf[i] = oa << 24 | red << 16 | green << 8 | blue;
        }
    }

    void poly(float[] px, float[] py, int color) {
        float min = Float.MAX_VALUE, max = -Float.MAX_VALUE;
        for (float v : py) { min = Math.min(min, v / scale); max = Math.max(max, v / scale); }
        for (int row = Math.max(0, (int) min); row <= Math.min(h - 1, (int) max); row++) {
            float yc = row + 0.5f, left = Float.MAX_VALUE, right = -Float.MAX_VALUE;
            for (int i = 0, n = px.length; i < n; i++) {
                int j = (i + 1) % n;
                float ay = py[i] / scale, by = py[j] / scale;
                if ((ay <= yc) == (by <= yc)) continue;
                float x = (px[i] + (yc - ay) / (by - ay) * (px[j] - px[i])) / scale;
                left = Math.min(left, x); right = Math.max(right, x);
            }
            if (right >= left) span(row, Math.round(left), Math.round(right) + 1, color);
        }
    }

    void disc(float x, float y, float radius, int color) {
        float cx = x / scale, cy = y / scale, r = radius / scale;
        for (int dy = (int) -r; dy <= r; dy++) {
            int half = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            span((int) cy + dy, (int) cx - half, (int) cx + half + 1, color);
        }
    }

    void end() {
        NativeImage img = tex.getPixels();
        for (int y = Math.min(y0, oy0); y < Math.max(y1, oy1); y++)
            for (int x = Math.min(x0, ox0); x < Math.max(x1, ox1); x++)
                img.setPixel(x, y, buf[y * w + x]);
        tex.upload();
    }

    void draw(GuiGraphics g) {
        if (tex == null || x1 <= x0) return;
        int bw = x1 - x0, bh = y1 - y0;
        g.blit(RenderPipelines.GUI_TEXTURED, id, x0 * scale, y0 * scale, x0, y0, bw * scale, bh * scale, bw, bh, w, h);
    }
}
