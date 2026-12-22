package com.example.smoke;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SmokeScreen extends Screen {
    public SmokeScreen() {
        super(Component.literal("Smoke Menu"));
    }

    @Override
    protected void init() {
        add(0, "Сигарета: " + SmokeState.TYPES[SmokeState.type], () -> {
            SmokeState.type = (SmokeState.type + 1) % 3;
            rebuildWidgets();
        });
        add(1, "Затяжка: " + SmokeState.PUFFS[SmokeState.strength], () -> {
            SmokeState.strength = (SmokeState.strength + 1) % 3;
            rebuildWidgets();
        });
        add(2, SmokeState.visible ? "Убрать сигарету" : "Достать сигарету", () -> {
            SmokeState.visible = !SmokeState.visible;
            rebuildWidgets();
        });
        add(3, "Затянуться (G)", () -> {
            SmokeState.startPuff();
            onClose();
        });
    }

    private void add(int row, String text, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run())
                .bounds(width / 2 - 80, height / 2 - 48 + row * 24, 160, 20).build());
    }
}
