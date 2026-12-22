package com.example.smoke;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import java.lang.reflect.Field;

/** HUD-style menu: tabs, toggles, sliders, color swatches. */
public class ClientMenu extends Screen {
    private static final String[] TABS = {"Сигарета", "Дым и звук", "Мир", "Цвета"};
    private static final int[] COLORS = {0xF2F0EA, 0x202025, 0xD08A3E, 0xFF5A14, 0xFF3355, 0xFF66CC, 0x8A6BFF, 0x3388FF, 0x22DDEE, 0x44DD77, 0xEEDD33, 0x8B5A2B};
    private static final int ACCENT = 0xFF7C5CFF, W = 110;
    private boolean wasDown = true, click, down;
    private String dragging;
    private int mx, my;

    public ClientMenu() { super(Component.literal("Smoke")); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int x, int y, float d) { }
    @Override public void onClose() { Config.save(); super.onClose(); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        float s = Math.min(1f, Math.min(width / 466f, height / 236f));
        mx = (int) (mouseX / s); my = (int) (mouseY / s);
        down = GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        click = down && !wasDown;
        wasDown = down;
        if (!down) dragging = null;

        g.fill(0, 0, width, height, 0x70000008);
        g.pose().pushMatrix();
        g.pose().scale(s, s);
        int vw = (int) (width / s), vh = (int) (height / s);
        int left = (vw - 458) / 2, y = (vh - 222) / 2;
        g.drawCenteredString(font, "НАРКО VISUALS", vw / 2, y, ACCENT);
        for (int i = 0; i < 4; i++) {
            int x = left + i * (W + 6);
            panel(g, x, y + 13, W, 208, 0xF20E0E14);
            panel(g, x, y + 13, W, 20, 0xFF181822);
            g.drawCenteredString(font, TABS[i], x + W / 2, y + 19, 0xFFFFFFFF);
            g.fill(x + 8, y + 33, x + W - 8, y + 34, ACCENT);
            int cx = x + 5, cy = y + 40;
            if (i == 0) {
                toggle(g, cx, cy, "Сигарета", "visible");
                slider(g, cx, cy + 20, "Размер", "size", 0.4f, 2.5f);
                slider(g, cx, cy + 42, "Длина", "length", 0.5f, 1.8f);
                slider(g, cx, cy + 64, "Толщина", "thick", 0.5f, 2.5f);
                slider(g, cx, cy + 86, "Позиция X", "posX", 0.1f, 0.9f);
                slider(g, cx, cy + 108, "Позиция Y", "posY", 0.3f, 0.95f);
                slider(g, cx, cy + 130, "Наклон", "angle", -80f, 80f);
            } else if (i == 1) {
                toggle(g, cx, cy, "Дым", "smoke");
                toggle(g, cx, cy + 17, "Дым в мире", "worldSmoke");
                slider(g, cx, cy + 36, "Густота", "density", 0.2f, 2f);
                toggle(g, cx, cy + 60, "Цвет экрана", "tint");
                slider(g, cx, cy + 79, "Сила цвета", "tintPower", 0.05f, 1f);
                toggle(g, cx, cy + 103, "Звук", "sound");
                slider(g, cx, cy + 122, "Громкость", "volume", 0f, 1f);
                toggle(g, cx, cy + 146, "Глюки", "effects");
                toggle(g, cx, cy + 163, "Шкалы", "bars");
            } else if (i == 2) {
                toggle(g, cx, cy, "Бутылка", "bottle");
                if (button(g, cx, cy + 20, "+ Стол")) World.spawnTable();
                if (button(g, cx, cy + 40, "+ С бутылкой")) World.spawnBuddy(true);
                if (button(g, cx, cy + 60, "+ С сигаретой")) World.spawnBuddy(false);
                if (button(g, cx, cy + 80, "Убрать всё")) World.clear();
                if (button(g, cx, cy + 100, "Сброс шкал")) SmokeClient.smoked = SmokeClient.drunk = 0f;
            } else {
                swatches(g, cx, cy, "Бумага", "body");
                swatches(g, cx, cy + 42, "Фильтр", "filter");
                swatches(g, cx, cy + 84, "Огонёк", "ember");
                swatches(g, cx, cy + 126, "Экран", "tintColor");
            }
        }
        g.pose().popMatrix();
    }

    private void panel(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x + 2, y, x + w - 2, y + h, c);
        g.fill(x, y + 2, x + 2, y + h - 2, c);
        g.fill(x + w - 2, y + 2, x + w, y + h - 2, c);
    }

    private boolean button(GuiGraphics g, int x, int y, String label) {
        boolean o = over(x, y, 100, 17);
        g.fill(x, y, x + 100, y + 17, o ? ACCENT : 0xFF2A2A38);
        g.drawString(font, label, x + 5, y + 5, 0xFFFFFFFF, false);
        return o && click;
    }

    private boolean over(int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    private static Field field(String n) {
        try { return Config.class.getField(n); } catch (Exception e) { throw new IllegalStateException(e); }
    }

    private void toggle(GuiGraphics g, int x, int y, String label, String name) {
        try {
            Field f = field(name);
            if (click && over(x, y, 100, 14)) f.setBoolean(null, !f.getBoolean(null));
            boolean on = f.getBoolean(null);
            g.drawString(font, label, x, y + 3, 0xFFDDDDEE, false);
            g.fill(x + 80, y + 2, x + 100, y + 12, on ? ACCENT : 0xFF3A3A48);
            int k = on ? x + 91 : x + 82;
            g.fill(k, y + 4, k + 7, y + 10, 0xFFFFFFFF);
        } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
    }

    private void slider(GuiGraphics g, int x, int y, String label, String name, float min, float max) {
        try {
            Field f = field(name);
            if (click && over(x, y, 101, 20)) dragging = name;
            if (name.equals(dragging)) f.setFloat(null, min + (max - min) * Math.max(0, Math.min(1, (mx - x) / 100f)));
            float v = f.getFloat(null);
            int fill = (int) (100 * (v - min) / (max - min));
            g.drawString(font, label, x, y, 0xFFDDDDEE, false);
            String s = String.format("%.2f", v);
            g.drawString(font, s, x + 100 - font.width(s), y, 0xFF9999AA, false);
            g.fill(x, y + 12, x + 100, y + 15, 0xFF3A3A48);
            g.fill(x, y + 12, x + fill, y + 15, ACCENT);
            g.fill(x + fill - 2, y + 10, x + fill + 2, y + 17, 0xFFFFFFFF);
        } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
    }

    private void swatches(GuiGraphics g, int x, int y, String label, String name) {
        try {
            Field f = field(name);
            g.drawString(font, label, x, y, 0xFFDDDDEE, false);
            for (int i = 0; i < COLORS.length; i++) {
                int sx = x + (i % 6) * 17, sy = y + 11 + (i / 6) * 14;
                if (click && over(sx, sy, 15, 12)) f.setInt(null, COLORS[i]);
                if (f.getInt(null) == COLORS[i]) g.fill(sx - 1, sy - 1, sx + 16, sy + 13, 0xFFFFFFFF);
                g.fill(sx, sy, sx + 15, sy + 12, 0xFF000000 | COLORS[i]);
            }
        } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
    }
}
