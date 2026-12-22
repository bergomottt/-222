package com.example.smoke;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

public class SmokeState {
    public static final String[] TYPES = {"Классика", "Ментол", "Сигара"};
    public static final String[] PUFFS = {"Лёгкая", "Средняя", "Глубокая"};
    public static int type = 0, strength = 1;
    public static boolean visible = true;
    public static int inhale = 0, exhale = 0;

    public static void startPuff() {
        if (!visible || inhale > 0 || exhale > 0) return;
        inhale = 15 + strength * 10;
    }

    public static void tick(Minecraft client) {
        if (inhale > 0) {
            if (--inhale == 0) exhale = 10 + strength * 10;
            return;
        }
        if (exhale <= 0 || client.level == null) return;
        // раз в 2 тика и немного частиц, чтобы не просаживать FPS
        if (--exhale % 2 != 0) return;

        Vec3 look = client.player.getLookAngle();
        Vec3 mouth = client.player.getEyePosition().add(look.scale(0.7));
        for (int i = 0; i <= strength; i++) {
            client.level.addParticle(ParticleTypes.WHITE_SMOKE,
                    mouth.x, mouth.y - 0.25, mouth.z,
                    look.x * 0.08, look.y * 0.08 + 0.01, look.z * 0.08);
        }
    }
}
