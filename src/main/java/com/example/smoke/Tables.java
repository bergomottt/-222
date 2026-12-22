package com.example.smoke;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Client-only 3D tables: boxes projected from world space onto the HUD. Nothing exists on the server. */
final class Tables {
    private static final List<Vec3> list = new ArrayList<>();
    private static Object world;
    // x1, y1, z1, x2, y2, z2, color
    private static final double[][] BOXES = {
        {-.7, 0, -.4, -.6, .7, -.3, 0x5A3A22}, {.6, 0, -.4, .7, .7, -.3, 0x5A3A22},
        {-.7, 0, .3, -.6, .7, .4, 0x5A3A22}, {.6, 0, .3, .7, .7, .4, 0x5A3A22},
        {-.75, .7, -.45, .75, .8, .45, 0x8B5A2B},
        {-.4, .8, -.1, -.22, 1.2, .08, 0xBFE3F0}, {-.34, 1.2, -.04, -.28, 1.38, .02, 0xD8F0F8},
        {.2, .8, -.12, .46, .85, .14, 0x55555F}, {.25, .85, -.02, .48, .88, .02, 0xF2F0EA}};

    static void spawn() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        world = mc.level;
        double yaw = Math.toRadians(mc.player.getYRot());
        list.add(mc.player.position().add(-Math.sin(yaw) * 2, 0, Math.cos(yaw) * 2));
        if (list.size() > 3) list.remove(0);
    }

    static void clear() { list.clear(); }

    static void render(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (world != mc.level) { list.clear(); return; }
        if (list.isEmpty()) return;
        Vec3 eye = mc.player.getEyePosition(partial);
        double yaw = Math.toRadians(mc.player.getViewYRot(partial)), pitch = Math.toRadians(mc.player.getViewXRot(partial));
        Vec3 fwd = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3 up = right.cross(fwd);
        double focal = g.guiHeight() / 2.0 / Math.tan(Math.toRadians(mc.options.fov().get()) / 2);

        List<Vec3> order = new ArrayList<>(list);
        order.sort(Comparator.comparingDouble((Vec3 t) -> -t.distanceToSqr(eye)));
        for (Vec3 t : order) {
            if (t.distanceToSqr(eye) > 24 * 24) continue;
            // tabletop goes after the legs and before the items on it
            for (int n = 0; n < BOXES.length; n++) {
                if (n == 4 && eye.y < t.y + 0.7) continue;
                box(g, BOXES[n], t, eye, right, up, fwd, focal);
            }
            if (eye.y < t.y + 0.7) box(g, BOXES[4], t, eye, right, up, fwd, focal);
        }
    }

    private static final int[][] FACES = {{0,1,3,2},{4,6,7,5},{0,4,5,1},{2,3,7,6},{0,2,6,4},{1,5,7,3}};
    private static final float[] LIGHT = {0.7f, 0.85f, 0.5f, 1f, 0.75f, 0.65f};

    private static void box(GuiGraphics g, double[] b, Vec3 t, Vec3 eye, Vec3 right, Vec3 up, Vec3 fwd, double focal) {
        double[] rel = {eye.x - t.x, eye.y - t.y, eye.z - t.z};
        boolean[] seen = {rel[0] < b[0], rel[0] > b[3], rel[1] < b[1], rel[1] > b[4], rel[2] < b[2], rel[2] > b[5]};
        for (int f = 0; f < 6; f++) {
            if (!seen[f]) continue;
            float[][] p = new float[4][];
            boolean ok = true;
            for (int i = 0; i < 4 && ok; i++) {
                int v = FACES[f][i];
                Vec3 d = t.add(b[(v & 4) != 0 ? 3 : 0], b[(v & 2) != 0 ? 4 : 1], b[(v & 1) != 0 ? 5 : 2]).subtract(eye);
                double z = d.dot(fwd);
                if (z < 0.15) ok = false;
                else p[i] = new float[]{(float) (g.guiWidth() / 2.0 + d.dot(right) / z * focal),
                        (float) (g.guiHeight() / 2.0 - d.dot(up) / z * focal), 0};
            }
            if (ok) SmokeHud.polygon(SmokeHud.face(p, SmokeHud.shade((int) b[6], LIGHT[f])),
                    r -> g.fill(r[0], r[1], r[2], r[3], r[4]));
        }
    }
}
