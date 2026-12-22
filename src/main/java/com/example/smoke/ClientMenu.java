package com.example.smoke;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.sounds.SoundEvents;

/** Dark green glass menu. The game blurs the background itself. */
public class ClientMenu extends Screen {
    private static final int W = 210, H = 150;
    private static final String[] LEAF = {
        "......#......", "......#......", ".....###.....", ".#...###...#.",
        ".##..###..##.", "..##.###.##..", "...#######...", "###.#####.###",
        ".###########.", "...#######...", ".....###.....", "....#.#.#....", "......#......"};

    public ClientMenu() { super(Component.literal("Нарко Visuals")); }

    private Component text(String s) {
        return Component.literal(s).withStyle(st -> st.withFont(new FontDescription.Resource(SmokeClient.id("narko"))));
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int x = (width - W) / 2, y = (height - H) / 2;
        g.fill(x, y, x + W, y + H, 0xA0062A18);
        g.fill(x, y, x + W, y + 26, 0x40207A48);
        g.fill(x, y, x + W, y + 1, 0x9060E090);
        g.fill(x, y + H - 1, x + W, y + H, 0x60207A48);
        g.fill(x, y, x + 1, y + H, 0x6040B870);
        g.fill(x + W - 1, y, x + W, y + H, 0x6040B870);

        for (int r = 0; r < LEAF.length; r++)
            for (int c = 0; c < LEAF[r].length(); c++)
                if (LEAF[r].charAt(c) == '#') g.fill(x + 10 + c, y + 6 + r, x + 11 + c, y + 7 + r, 0xFF4CD471);
        g.drawString(font, text("Нарко Visuals"), x + 30, y + 9, 0xFFE4FFEC, true);

        button(g, x + 12, y + 36, "Сигарета", SmokeClient.cigarette, mx, my);
        button(g, x + 12, y + 62, "Звуки", SmokeClient.sounds, mx, my);

        g.drawCenteredString(font, text("cfg begemotika bustit"), width / 2, y + H - 30, 0xFF9BE8B4);
        g.drawCenteredString(font, text("by begemot"), width / 2, y + H - 16, 0xFF5FA879);
    }

    private void button(GuiGraphics g, int x, int y, String name, boolean on, int mx, int my) {
        boolean hover = mx >= x && mx < x + W - 24 && my >= y && my < y + 20;
        g.fill(x, y, x + W - 24, y + 20, hover ? 0x80287A4A : 0x60103F26);
        g.fill(x, y, x + 2, y + 20, on ? 0xFF4CD471 : 0xFF33483B);
        g.drawString(font, text(name), x + 10, y + 6, 0xFFE4FFEC, false);
        g.drawString(font, text(on ? "ON" : "OFF"), x + W - 52, y + 6, on ? 0xFF4CD471 : 0xFF7E9486, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int x = (width - W) / 2 + 12, y = (height - H) / 2;
        if (event.button() == 0 && event.x() >= x && event.x() < x + W - 24) {
            if (event.y() >= y + 36 && event.y() < y + 56) {
                SmokeClient.cigarette = !SmokeClient.cigarette;
                click(SmokeClient.cigarette);
                return true;
            }
            if (event.y() >= y + 62 && event.y() < y + 82) {
                SmokeClient.sounds = !SmokeClient.sounds;
                click(SmokeClient.sounds);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void click(boolean on) {
        SmokeClient.play(SoundEvents.NOTE_BLOCK_CHIME.value(), on ? 1.6f : 0.9f);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
