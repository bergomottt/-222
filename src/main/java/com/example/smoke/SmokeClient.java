package com.example.smoke;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.lwjgl.glfw.GLFW;

public class SmokeClient implements ClientModInitializer {
    public static boolean cigarette = true;
    public static boolean sounds = true;
    /** Ticks left in the current animation. */
    public static int puff, drink;
    public static final int PUFF_TIME = 50, DRINK_TIME = 40;

    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath("smokemod", path); }

    public static void play(SoundEvent sound, float pitch) {
        if (sounds) Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch));
    }

    private static void own(String name) { play(SoundEvent.createVariableRangeEvent(id(name)), 1f); }

    private static KeyMapping key(String name, InputConstants.Type type, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.smokemod." + name, type, code, KeyMapping.Category.MISC));
    }

    @Override
    public void onInitializeClient() {
        // Any keyboard key or mouse button can be assigned in Options > Controls
        KeyMapping puffKey = key("puff", InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_4);
        KeyMapping drinkKey = key("drink", InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_5);
        KeyMapping menuKey = key("menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.consumeClick()) mc.setScreen(new ClientMenu());
            while (puffKey.consumeClick()) if (cigarette && puff == 0 && drink == 0) puff = PUFF_TIME;
            while (drinkKey.consumeClick()) if (puff == 0 && drink == 0) drink = DRINK_TIME;
            if (puff > 0) {
                if (puff == PUFF_TIME - 12) own("puff");
                if (puff == 14) own("exhale");
                puff--;
            }
            if (drink > 0) drink--;
        });

        HudElementRegistry.addLast(id("hands"), (g, delta) -> Hands.render(g, delta.getGameTimeDeltaPartialTick(false)));
    }
}
