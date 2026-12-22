package com.example.smoke;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import java.lang.reflect.Field;

/** HUD-style menu: tabs, toggles, sliders, color swatches. */
public class ClientMenu extends Screen {
    private static final String[] TABS = {"Сигарета", "Цвета", "Дым и экран", "Звук", "Предметы"};
    private static final int[] COLORS = {0xF2F0EA, 0x202025, 0xD08A3E, 0xFF5A14, 0xFF3355, 0xFF66CC, 0x8A6BFF, 0x3388FF, 0x22DDEE, 0x44DD77, 0xEEDD33, 0x8B5A2B};
    private static final int ACCENT = 0xFF8A6BFF, W = 320, H = 196;
    private static int tab;
    private boolean wasDown = true, click, down;
    private String dragging;
    private int mx, my;

    public ClientMenu() { super(Component.literal("Smoke")); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int x, int y, float d) { }
    @Override public void onClose() { Config.save(); super.onClose(); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        mx = mouseX; my = mouseY;
        down = GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        click = down && !wasDown;
        wasDown = down;
        if (!down) dragging = null;

        int x = Math.max(4, (width - W) / 2), y = Math.max(4, (height - H) / 2);
        g.fill(x, y, x + W, y + H, 0xE6101018);
        g.fill(x, y, x + W, y + 2, ACCENT);
        g.fill(x, y + 2, x + 92, y + H, 0xFF171724);
        g.drawString(font, "НАРКО VISUALS", x + 9, y + 11, ACCENT, false);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 30 + i * 20;
            boolean over = over(x + 4, ty, 84, 17);
            if (tab == i || over) g.fill(x + 4, ty, x + 88, ty + 17, tab == i ? 0x558A6BFF : 0x22FFFFFF);
            if (tab == i) g.fill(x + 4, ty, x + 6, ty + 17, ACCENT);
            g.drawString(font, TABS[i], x + 11, ty + 5, 0xFFFFFFFF, false);
            if (over && click) tab = i;
        }

        int cx = x + 104, cy = y + 14;
        switch (tab) {
            case 0 -> {
                toggle(g, cx, cy, "Показывать", "visible");
                slider(g, cx, cy + 22, "Размер", "size", 0.4f, 2.5f);
                slider(g, cx, cy + 46, "Длина", "length", 0.5f, 1.8f);
                slider(g, cx, cy + 70, "Толщина", "thick", 0.5f, 2.5f);
                slider(g, cx, cy + 94, "Позиция X", "posX", 0.1f, 0.9f);
                slider(g, cx, cy + 118, "Позиция Y", "posY", 0.3f, 0.95f);
                slider(g, cx, cy + 142, "Наклон", "angle", -80f, 80f);
            }
            case 1 -> {
                swatches(g, cx, cy, "Бумага", "body");
                swatches(g, cx, cy + 40, "Фильтр", "filter");
                swatches(g, cx, cy + 80, "Огонёк", "ember");
                swatches(g, cx, cy + 120, "Экран при затяжке", "tintColor");
            }
            case 2 -> {
                toggle(g, cx, cy, "Дым", "smoke");
                toggle(g, cx, cy + 22, "Дым в мире", "worldSmoke");
                slider(g, cx, cy + 44, "Густота", "density", 0.2f, 2f);
                toggle(g, cx, cy + 74, "Цвет экрана", "tint");
                slider(g, cx, cy + 96, "Сила цвета", "tintPower", 0.05f, 1f);
            }
            case 3 -> {
                toggle(g, cx, cy, "Звук затяжки", "sound");
                slider(g, cx, cy + 22, "Громкость", "volume", 0f, 1f);
            }
            default -> {
                toggle(g, cx, cy, "Бутылка в руке", "bottle");
                toggle(g, cx, cy + 20, "Шкалы на экране", "bars");
                toggle(g, cx, cy + 40, "Галлюцинации", "effects");
                if (button(g, cx, cy + 62, "Поставить стол")) Tables.spawn();
                if (button(g, cx, cy + 84, "Убрать столы")) Tables.clear();
                if (button(g, cx, cy + 106, "Сбросить шкалы")) SmokeClient.smoked = SmokeClient.drunk = 0f;
            }
        }
        g.drawString(font, "G затяжка  B глоток  H стол", x + 104, y + H - 12, 0xFF777788, false);
    }

    private boolean button(GuiGraphics g, int x, int y, String label) {
        boolean o = over(x, y, 200, 18);
        g.fill(x, y, x + 200, y + 18, o ? ACCENT : 0xFF2A2A38);
        g.drawString(font, label, x + 8, y + 5, 0xFFFFFFFF, false);
        return o && click;
    }

    private boolean over(int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    private static Field field(String n) {
        try { return Config.class.getField(n); } catch (Exception e) { throw new IllegalStateException(e); }
    }

    private void toggle(GuiGraphics g, int x, int y, String label, String name) {
        try {
            Field f = field(name);
            if (click && over(x, y, 200, 14)) f.setBoolean(null, !f.getBoolean(null));
            boolean on = f.getBoolean(null);
            g.drawString(font, label, x, y + 3, 0xFFDDDDEE, false);
            g.fill(x + 176, y + 1, x + 200, y + 13, on ? ACCENT : 0xFF3A3A48);
            int k = on ? x + 189 : x + 178;
            g.fill(k, y + 3, k + 9, y + 11, 0xFFFFFFFF);
        } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
    }

    private void slider(GuiGraphics g, int x, int y, String label, String name, float min, float max) {
        try {
            Field f = field(name);
            if (click && over(x, y, 201, 20)) dragging = name;
            if (name.equals(dragging)) f.setFloat(null, min + (max - min) * Math.max(0, Math.min(1, (mx - x) / 200f)));
            float v = f.getFloat(null);
            int fill = (int) (200 * (v - min) / (max - min));
            g.drawString(font, label, x, y, 0xFFDDDDEE, false);
            String s = String.format("%.2f", v);
            g.drawString(font, s, x + 200 - font.width(s), y, 0xFF9999AA, false);
            g.fill(x, y + 12, x + 200, y + 16, 0xFF3A3A48);
            g.fill(x, y + 12, x + fill, y + 16, ACCENT);
            g.fill(x + fill - 2, y + 10, x + fill + 2, y + 18, 0xFFFFFFFF);
        } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
    }

    private void swatches(GuiGraphics g, int x, int y, String label, String name) {
        try {
            Field f = field(name);
            g.drawString(font, label, x, y, 0xFFDDDDEE, false);
            for (int i = 0; i < COLORS.length; i++) {
                int sx = x + i * 17, sy = y + 12;
                if (click && over(sx, sy, 15, 15)) f.setInt(null, COLORS[i]);
                if (f.getInt(null) == COLORS[i]) g.fill(sx - 1, sy - 1, sx + 16, sy + 16, 0xFFFFFFFF);
                g.fill(sx, sy, sx + 15, sy + 15, 0xFF000000 | COLORS[i]);
            }
        } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
    }
}
