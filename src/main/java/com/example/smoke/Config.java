package com.example.smoke;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class Config {
    public static boolean visible = true, tint = true, smoke = true, worldSmoke = true, sound = true;
    public static boolean bottle = false, effects = true, bars = true;
    public static float size = 1f, length = 1f, thick = 1f, posX = 0.68f, posY = 0.78f, angle = 25f;
    public static float volume = 0.8f, density = 1f, tintPower = 0.3f;
    public static int body = 0xF2F0EA, filter = 0xD08A3E, ember = 0xFF5A14, tintColor = 0x8A6BFF;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("smokemod.properties"); }

    public static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            p.load(r);
            for (var f : Config.class.getFields()) {
                String v = p.getProperty(f.getName());
                if (v == null) continue;
                if (f.getType() == boolean.class) f.setBoolean(null, Boolean.parseBoolean(v));
                else if (f.getType() == float.class) f.setFloat(null, Float.parseFloat(v));
                else f.setInt(null, Integer.parseInt(v));
            }
        } catch (Exception ignored) { }
    }

    public static void save() {
        Properties p = new Properties();
        try (Writer w = Files.newBufferedWriter(file())) {
            for (var f : Config.class.getFields()) p.setProperty(f.getName(), String.valueOf(f.get(null)));
            p.store(w, "Smoke Mod");
        } catch (Exception ignored) { }
    }
}
