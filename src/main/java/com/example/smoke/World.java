package com.example.smoke;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Client-only tables and drinking buddies. Not entities, nothing is sent to the server. */
final class World {
    private static final class Thing {
        Vec3 pos; double yaw; boolean table, drinks, visible = true;
        double[][] boxes;
    }
    private static final List<Thing> things = new ArrayList<>();
    private static final Canvas layer = new Canvas("world", 2);
    private static Object level;
    private static int ticks, version, lastKey;

    // x1, y1, z1, x2, y2, z2, color
    private static final double[][] TABLE = {
        {-.7,0,-.4,-.6,.7,-.3,0x5A3A22}, {.6,0,-.4,.7,.7,-.3,0x5A3A22},
        {-.7,0,.3,-.6,.7,.4,0x5A3A22}, {.6,0,.3,.7,.7,.4,0x5A3A22},
        {-.75,.7,-.45,.75,.8,.45,0x8B5A2B},
        {-.4,.8,-.1,-.22,1.2,.08,0xBFE3F0}, {-.34,1.2,-.04,-.28,1.38,.02,0xD8F0F8},
        {.2,.8,-.12,.46,.85,.14,0x55555F}, {.25,.85,-.02,.48,.88,.02,0xF2F0EA}};
    private static final int[] SHIRTS = {0x3366CC, 0xAA3344, 0x338855, 0x7744AA, 0xCC8822};

    private static double[][] buddy(int i, boolean drinks, boolean raised) {
        List<double[]> b = new ArrayList<>(List.of(new double[][]{
            {-.24,0,-.12,-.01,.7,.12,0x2B3050}, {.01,0,-.12,.24,.7,.12,0x2B3050},
            {-.25,.7,-.13,.25,1.4,.13,SHIRTS[i % 5]},
            {-.45,.72,-.11,-.26,1.4,.11,SHIRTS[i % 5]},
            {-.25,1.4,-.25,.25,1.9,.25,0xC98F6B}, {-.26,1.8,-.26,.26,1.92,.26,0x3A2616},
            {-.14,1.62,.25,-.06,1.68,.26,0x222233}, {.06,1.62,.25,.14,1.68,.26,0x222233}}));
        double y = raised ? 1.38 : 0.98;
        b.add(new double[]{.26, raised ? 1.2 : .9, 0, .45, 1.4, raised ? .36 : .3, SHIRTS[i % 5]});
        if (drinks) {
            b.add(new double[]{.29,y,.3,.41,y+.3,.42,0x9CCFE4});
            b.add(new double[]{.32,y+.3,.33,.38,y+.45,.39,0xD8F0F8});
        } else {
            b.add(new double[]{.3,y+.1,.3,.34,y+.14,.55,0xF2F0EA});
            b.add(new double[]{.3,y+.1,.55,.34,y+.14,.58,0xFF5A14});
        }
        return b.toArray(double[][]::new);
    }

    static void spawnTable() {
        if (things.stream().filter(t -> t.table).count() >= 3) things.remove(things.stream().filter(t -> t.table).findFirst().get());
        add(true, false, 0, 2);
    }

    static void spawnBuddy(boolean drinks) {
        int n = (int) things.stream().filter(t -> !t.table).count();
        if (n < 5) add(false, drinks, new int[]{0, -35, 35, -70, 70}[n], 3);
    }

    private static void add(boolean table, boolean drinks, int turn, double dist) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        level = mc.level;
        double a = Math.toRadians(mc.player.getYRot() + turn);
        Thing t = new Thing();
        t.pos = mc.player.position().add(-Math.sin(a) * dist, 0, Math.cos(a) * dist);
        t.yaw = a + Math.PI;   // faces the player
        t.table = table; t.drinks = drinks;
        t.boxes = table ? TABLE : buddy((int) things.stream().filter(o -> !o.table).count(), drinks, false);
        things.add(t);
        version++;
    }

    static void clear() { things.clear(); version++; }

    static void tick(Minecraft mc) {
        if (level != mc.level) { if (!things.isEmpty()) clear(); return; }
        ticks++;
        int i = 0;
        for (Thing t : things) {
            if (!t.table) {
                boolean raised = (ticks + i * 27) % 120 < 25;
                if ((ticks + i * 27) % 120 == 0 || (ticks + i * 27) % 120 == 25) { t.boxes = buddy(i, t.drinks, raised); version++; }
                i++;
            }
            if (ticks % 4 == 0) {   // hide things behind walls
                Vec3 eye = mc.player.getEyePosition(), aim = t.pos.add(0, t.table ? 0.9 : 1.7, 0);
                boolean seen = mc.level.clip(new ClipContext(eye, aim, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.MISS;
                if (seen != t.visible) { t.visible = seen; version++; }
            }
        }
    }

    static void render(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (things.isEmpty() || level != mc.level) return;
        Vec3 eye = mc.player.getEyePosition(partial);
        float yr = mc.player.getViewYRot(partial), xr = mc.player.getViewXRot(partial);
        int fov = mc.options.fov().get();
        int key = Objects.hash(eye.x, eye.y, eye.z, yr, xr, fov, version, g.guiWidth(), g.guiHeight());
        if (key != lastKey) {
            lastKey = key;
            double yaw = Math.toRadians(yr), pitch = Math.toRadians(xr);
            Vec3 fwd = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
            Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
            Vec3 up = right.cross(fwd);
            double focal = g.guiHeight() / 2.0 / Math.tan(Math.toRadians(fov) / 2);
            layer.begin(g);
            List<Thing> order = new ArrayList<>(things);
            order.sort(Comparator.comparingDouble((Thing t) -> -t.pos.distanceToSqr(eye)));
            for (Thing t : order) {
                if (!t.visible || t.pos.distanceToSqr(eye) > 24 * 24) continue;
                draw(t, eye, right, up, fwd, focal, g.guiWidth() / 2.0, g.guiHeight() / 2.0);
            }
            layer.end();
        }
        layer.draw(g);
    }

    private static final int[][] FACES = {{0,1,3,2},{4,6,7,5},{0,4,5,1},{2,3,7,6},{0,2,6,4},{1,5,7,3}};
    private static final float[] LIGHT = {0.7f, 0.85f, 0.5f, 1f, 0.75f, 0.9f};

    private static void draw(Thing t, Vec3 eye, Vec3 right, Vec3 up, Vec3 fwd, double focal, double midX, double midY) {
        Vec3 side = new Vec3(-Math.cos(t.yaw), 0, -Math.sin(t.yaw)), front = new Vec3(-Math.sin(t.yaw), 0, Math.cos(t.yaw));
        Vec3 d = eye.subtract(t.pos);
        double ex = d.dot(side), ey = d.y, ez = d.dot(front);
        List<double[]> boxes = new ArrayList<>(Arrays.asList(t.boxes));
        if (!t.table) boxes.sort(Comparator.comparingDouble((double[] b) ->
                -(Math.pow((b[0] + b[3]) / 2 - ex, 2) + Math.pow((b[1] + b[4]) / 2 - ey, 2) + Math.pow((b[2] + b[5]) / 2 - ez, 2))));
        else if (ey < 0.75) Collections.reverse(boxes);
        for (double[] b : boxes) {
            boolean[] seen = {ex < b[0], ex > b[3], ey < b[1], ey > b[4], ez < b[2], ez > b[5]};
            for (int f = 0; f < 6; f++) {
                if (!seen[f]) continue;
                float[] px = new float[4], py = new float[4];
                boolean ok = true;
                for (int i = 0; i < 4 && ok; i++) {
                    int v = FACES[f][i];
                    Vec3 p = t.pos.add(side.scale(b[(v & 4) != 0 ? 3 : 0])).add(front.scale(b[(v & 1) != 0 ? 5 : 2]))
                            .add(0, b[(v & 2) != 0 ? 4 : 1], 0).subtract(eye);
                    double z = p.dot(fwd);
                    if (z < 0.15) ok = false;
                    else { px[i] = (float) (midX + p.dot(right) / z * focal); py[i] = (float) (midY - p.dot(up) / z * focal); }
                }
                if (ok) layer.poly(px, py, SmokeHud.shade((int) b[6], LIGHT[f]));
            }
        }
    }
}
