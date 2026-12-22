package com.example.smoke;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class SmokeClient implements ClientModInitializer {
    private boolean homeWasDown, gWasDown;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("smokemod", "cigarette"),
                SmokeHud::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            if (!client.isPaused()) SmokeState.tick(client);

            long window = client.getWindow().handle();
            boolean home = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_HOME) == GLFW.GLFW_PRESS;
            boolean g = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_G) == GLFW.GLFW_PRESS;
            if (client.screen == null) {
                if (home && !homeWasDown) client.setScreen(new SmokeScreen());
                if (g && !gWasDown) SmokeState.startPuff();
            }
            homeWasDown = home;
            gWasDown = g;
        });
    }
}
