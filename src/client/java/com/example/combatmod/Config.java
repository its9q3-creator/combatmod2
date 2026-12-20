package com.example.combatmod;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static boolean trigger = true;
    public static int triggerKey = GLFW.GLFW_KEY_R;
    public static int delayMs = 500;
    public static int hitbox = 30;

    public static boolean axeMace = false;
    public static boolean swordMace = false;
    public static boolean autoCrystal = false;
    public static int swapKey = -1;
    public static boolean fastPlace = false;

    public static boolean fakePing = false;
    public static int pingMin = 20;
    public static int pingMax = 55;
    public static int pingIntervalSec = 10;

    public static boolean showCps = true;
    public static boolean showKeys = true;
    public static int crosshair = 0;
    public static int cpsX = 6;
    public static int cpsY = 6;
    public static int keysX = 6;
    public static int keysY = 24;

    public static final String[] CROSSHAIRS = {"Vanilla", "Dot", "Cross", "Cross + Dot", "Circle", "Square"};

    public static float hitboxBlocks() { return hitbox * 0.01f; }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("combatmod.json");
    }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            for (Field f : Config.class.getDeclaredFields()) {
                int m = f.getModifiers();
                if (!Modifier.isPublic(m) || !Modifier.isStatic(m) || Modifier.isFinal(m)) continue;
                if (f.getType() == boolean.class) o.addProperty(f.getName(), f.getBoolean(null));
                else if (f.getType() == int.class) o.addProperty(f.getName(), f.getInt(null));
            }
            Files.writeString(path(), new GsonBuilder().setPrettyPrinting().create().toJson(o));
        } catch (Exception ignored) { }
    }

    public static void load() {
        try {
            Path p = path();
            if (!Files.exists(p)) return;
            JsonObject o = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            for (Field f : Config.class.getDeclaredFields()) {
                int m = f.getModifiers();
                if (!Modifier.isPublic(m) || !Modifier.isStatic(m) || Modifier.isFinal(m)) continue;
                if (!o.has(f.getName())) continue;
                if (f.getType() == boolean.class) f.setBoolean(null, o.get(f.getName()).getAsBoolean());
                else if (f.getType() == int.class) f.setInt(null, o.get(f.getName()).getAsInt());
            }
        } catch (Exception ignored) { }
        delayMs = Math.max(1, Math.min(1000, delayMs));
        hitbox = Math.max(0, Math.min(100, hitbox));
        pingMin = Math.max(0, Math.min(999, pingMin));
        pingMax = Math.max(0, Math.min(999, pingMax));
        pingIntervalSec = Math.max(1, Math.min(60, pingIntervalSec));
        if (crosshair < 0 || crosshair >= CROSSHAIRS.length) crosshair = 0;
        if (axeMace && swordMace) swordMace = false;
    }
}
