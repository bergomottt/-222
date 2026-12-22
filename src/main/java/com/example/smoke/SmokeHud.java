package com.example.smoke;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.*;

/** 3D cigarette: real cylinder geometry, rotated, shaded and rasterized with fill(). */
public final class SmokeHud {
    private static final int SIDES = 14;
    private static final class Puff { float x, y, vx, vy, r; int age, life; }
    private static final List<Puff> puffs = new ArrayList<>();
    private static final Random rnd = new Random();
    private static float tipX, tipY;
    private static int sw = 320, sh = 240;

    private record Face(float[] x, float[] y, float z, int color) { }

    static void tick() {
        for (Iterator<Puff> it = puffs.iterator(); it.hasNext(); ) {
            Puff p = it.next();
            p.x += p.vx; p.y += p.vy;
            p.vx = p.vx * 0.95f + (rnd.nextFloat() - 0.5f) * 0.15f;
            p.vy = p.vy * 0.95f - 0.04f;
            p.r += 0.35f;
            if (++p.age >= p.life) it.remove();
        }
        if (!Config.smoke || !Config.visible) { puffs.clear(); return; }
        if (rnd.nextFloat() < 0.5f * Config.density) add(tipX, tipY, 0, -0.5f, 1.5f, 35);
        if (SmokeClient.exhale > 15)
            for (int i = 0; i < Math.round(3 * Config.density); i++)
                add(sw / 2f + rnd.nextInt(17) - 8, sh * 0.82f, (rnd.nextFloat() - 0.5f) * 4, -2f - rnd.nextFloat() * 3, 4f, 45);
    }

    private static void add(float x, float y, float vx, float vy, float r, int life) {
        if (puffs.size() > 160) return;
        Puff p = new Puff();
        p.x = x; p.y = y; p.vx = vx; p.vy = vy; p.r = r; p.life = life;
        puffs.add(p);
    }

    static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        sw = g.guiWidth(); sh = g.guiHeight();
        if (mc.player == null || mc.options.hideGui || !Config.visible) return;
        if (!mc.options.getCameraType().isFirstPerson()) return;

        float pull = SmokeClient.inhale > 0 ? (float) Math.sin(Math.PI * (30 - SmokeClient.inhale) / 30.0) : 0f;

        if (Config.tint && pull > 0) {
            int a = (int) (pull * Config.tintPower * 180);
            g.fill(0, 0, sw, sh, (a << 24) | Config.tintColor);
        }

        float unit = sh * 0.011f * Config.size;
        float len = 24 * unit * Config.length, rad = 1.5f * unit * Config.thick;
        float cx = sw * (Config.posX + (0.5f - Config.posX) * pull * 0.5f);
        float cy = sh * (Config.posY + (0.9f - Config.posY) * pull * 0.5f);
        float ashEnd = len * (1f - SmokeClient.burned);

        List<Face> faces = new ArrayList<>();
        float f = len * 0.28f;
        segment(faces, cx, cy, len, rad, 0, f, Config.filter, false);
        segment(faces, cx, cy, len, rad, f, f + len * 0.02f, 0xC9A227, false);
        segment(faces, cx, cy, len, rad, f + len * 0.02f, ashEnd - len * 0.08f, Config.body, false);
        segment(faces, cx, cy, len, rad, ashEnd - len * 0.08f, ashEnd - len * 0.05f, mix(0x552211, Config.ember, pull), pull > 0.1f);
        segment(faces, cx, cy, len, rad * 0.95f, ashEnd - len * 0.05f, ashEnd, 0x8C8884, false);
        cap(faces, cx, cy, len, rad, 0, mix(Config.filter, 0xFFFFFF, 0.3f));
        cap(faces, cx, cy, len, rad * 0.95f, ashEnd, mix(0x6A6460, Config.ember, 0.35f + 0.65f * pull));

        faces.sort(Comparator.comparingDouble(Face::z));
        for (Face face : faces) polygon(g, face);

        float[] tip = project(cx, cy, len, ashEnd, 0, 0);
        tipX = tip[0]; tipY = tip[1];

        for (Puff p : puffs) {
            int a = (int) (38 * (1f - (float) p.age / p.life));
            for (int k = 3; k >= 1; k--) disc(g, p.x, p.y, p.r * k / 3f, (a << 24) | 0xD8D8DC);
        }
    }

    // t: distance along the cigarette; (ry, rz): offset from its axis. Returns screen x, y, depth.
    private static float[] project(float cx, float cy, float len, float t, float ry, float rz) {
        double yaw = Math.toRadians(-35), roll = Math.toRadians(Config.angle);
        double x = t - len / 2, y = ry, z = rz;
        double x1 = x * Math.cos(yaw) - z * Math.sin(yaw), z1 = x * Math.sin(yaw) + z * Math.cos(yaw);
        double x2 = x1 * Math.cos(roll) - y * Math.sin(roll), y2 = x1 * Math.sin(roll) + y * Math.cos(roll);
        // the lit end points slightly toward the player
        double depth = -z1;
        double s = 600 / (600 - depth);
        return new float[]{(float) (cx - x2 * s), (float) (cy - y2 * s), (float) depth};
    }

    private static void segment(List<Face> out, float cx, float cy, float len, float rad, float a, float b, int color, boolean glow) {
        if (b <= a) return;
        for (int i = 0; i < SIDES; i++) {
            double u = Math.PI * 2 * i / SIDES, v = Math.PI * 2 * (i + 1) / SIDES, m = (u + v) / 2;
            float[][] p = {
                project(cx, cy, len, a, (float) Math.cos(u) * rad, (float) Math.sin(u) * rad),
                project(cx, cy, len, b, (float) Math.cos(u) * rad, (float) Math.sin(u) * rad),
                project(cx, cy, len, b, (float) Math.cos(v) * rad, (float) Math.sin(v) * rad),
                project(cx, cy, len, a, (float) Math.cos(v) * rad, (float) Math.sin(v) * rad)};
            float light = glow ? 1f : (float) (0.55 + 0.45 * Math.max(0, -Math.cos(m) * 0.7 + Math.sin(m) * 0.7));
            out.add(face(p, shade(color, light)));
        }
    }

    private static void cap(List<Face> out, float cx, float cy, float len, float rad, float t, int color) {
        float[][] p = new float[SIDES][];
        for (int i = 0; i < SIDES; i++) {
            double u = Math.PI * 2 * i / SIDES;
            p[i] = project(cx, cy, len, t, (float) Math.cos(u) * rad, (float) Math.sin(u) * rad);
        }
        out.add(face(p, 0xFF000000 | color));
    }

    private static Face face(float[][] p, int color) {
        float[] x = new float[p.length], y = new float[p.length];
        float z = 0;
        for (int i = 0; i < p.length; i++) { x[i] = p[i][0]; y[i] = p[i][1]; z += p[i][2] / p.length; }
        return new Face(x, y, z, color);
    }

    private static void polygon(GuiGraphics g, Face f) {
        float min = Float.MAX_VALUE, max = -Float.MAX_VALUE;
        for (float y : f.y) { min = Math.min(min, y); max = Math.max(max, y); }
        for (int row = (int) Math.floor(min); row <= (int) Math.ceil(max); row++) {
            float yc = row + 0.5f, left = Float.MAX_VALUE, right = -Float.MAX_VALUE;
            for (int i = 0, n = f.x.length; i < n; i++) {
                int j = (i + 1) % n;
                if ((f.y[i] <= yc) == (f.y[j] <= yc)) continue;
                float x = f.x[i] + (yc - f.y[i]) / (f.y[j] - f.y[i]) * (f.x[j] - f.x[i]);
                left = Math.min(left, x); right = Math.max(right, x);
            }
            if (right >= left) g.fill(Math.round(left), row, Math.round(right) + 1, row + 1, f.color);
        }
    }

    private static void disc(GuiGraphics g, float x, float y, float r, int color) {
        for (int dy = (int) -r; dy <= r; dy += 2) {
            int w = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            g.fill((int) x - w, (int) y + dy, (int) x + w, (int) y + dy + 2, color);
        }
    }

    private static int shade(int c, float l) {
        return 0xFF000000 | ((int) ((c >> 16 & 255) * l) << 16) | ((int) ((c >> 8 & 255) * l) << 8) | (int) ((c & 255) * l);
    }

    private static int mix(int a, int b, float t) {
        int r = (int) ((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t);
        int gr = (int) ((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return r << 16 | gr << 8 | bl;
    }
}
