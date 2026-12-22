package com.example.smoke;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public class SmokeClient implements ClientModInitializer {
    public static int inhale, exhale;
    public static float burned;          // 0..1
    public static float smoked, drunk, liquid = 1f;   // scales and bottle level, 0..1
    public static int drink;
    private boolean bDown, hDown;

    public static void startDrink() {
        if (drink > 0) return;
        if (!Config.bottle) { Config.bottle = true; return; }
        drink = 30;
    }
    private boolean homeDown, gDown;

    static boolean key(int code) { return GLFW.glfwGetKey(GLFW.glfwGetCurrentContext(), code) == GLFW.GLFW_PRESS; }

    static void sound(String name) {
        if (!Config.sound) return;
        SoundEvent e = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("smokemod", name));
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(e, 1f, Config.volume));
    }

    public static void startPuff() {
        if (inhale > 0 || exhale > 0) return;
        inhale = 30;
        sound("puff");
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("smokemod", "cigarette"),
                (g, delta) -> SmokeHud.render(g, delta.getGameTimeDeltaPartialTick(false)));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) { inhale = exhale = drink = 0; World.clear(); return; }
        boolean home = key(GLFW.GLFW_KEY_HOME), g = key(GLFW.GLFW_KEY_G);
        if (home && !homeDown) {
            if (mc.screen instanceof ClientMenu menu) menu.onClose();
            else if (mc.screen == null) mc.setScreen(new ClientMenu());
        }
        if (g && !gDown && mc.screen == null && Config.visible) startPuff();
        boolean b = key(GLFW.GLFW_KEY_B), h = key(GLFW.GLFW_KEY_H);
        if (b && !bDown && mc.screen == null) startDrink();
        if (h && !hDown && mc.screen == null) World.spawnTable();
        bDown = b;
        hDown = h;
        if (drink > 0 && --drink == 0) {
            drunk = Math.min(1f, drunk + 0.17f);
            liquid -= 0.2f;
            if (liquid < 0.05f) liquid = 1f;   // new bottle
        }
        smoked = Math.max(0f, smoked - 0.0003f);
        drunk = Math.max(0f, drunk - 0.0003f);
        Effects.tick();
        World.tick(mc);
        homeDown = home;
        gDown = g;

        if (inhale > 0 && --inhale == 0) {
            exhale = 40;
            sound("exhale");
            burned += 0.08f;
            smoked = Math.min(1f, smoked + 0.13f);
            if (burned > 0.8f) burned = 0f;   // new cigarette
        } else if (exhale > 0) {
            exhale--;
            if (Config.worldSmoke && exhale > 15 && exhale % 3 == 0) {
                Vec3 look = mc.player.getLookAngle();
                Vec3 m = mc.player.getEyePosition().add(look.scale(0.6)).add(0, -0.2, 0);
                mc.level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, m.x, m.y, m.z,
                        look.x * 0.04, look.y * 0.04 + 0.005, look.z * 0.04);
            }
        }
        SmokeHud.tick();
    }
}
