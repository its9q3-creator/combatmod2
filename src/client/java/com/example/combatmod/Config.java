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

    public static boolean keystrokes = true;
    public static boolean showCps = true;

    public static boolean autoMace = false;
    public static boolean autoCrystal = false;
    public static boolean autoAnchor = false;
    public static boolean autoCobweb = false;
    public static int webDelay = 4;
    public static boolean autoTotem = false;
    public static int totemKey = -1;

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("combatmod.json");
    }

    private static boolean isSetting(Field f) {
        return Modifier.isPublic(f.getModifiers()) && Modifier.isStatic(f.getModifiers());
    }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            for (Field f : Config.class.getDeclaredFields()) {
                if (!isSetting(f)) continue;
                if (f.getType() == boolean.class) o.addProperty(f.getName(), f.getBoolean(null));
                else if (f.getType() == int.class) o.addProperty(f.getName(), f.getInt(null));
            }
            Files.writeString(path(), new GsonBuilder().setPrettyPrinting().create().toJson(o));
        } catch (Exception ignored) { }
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                JsonObject o = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
                for (Field f : Config.class.getDeclaredFields()) {
                    if (!isSetting(f) || !o.has(f.getName())) continue;
                    if (f.getType() == boolean.class) f.setBoolean(null, o.get(f.getName()).getAsBoolean());
                    else if (f.getType() == int.class) f.setInt(null, o.get(f.getName()).getAsInt());
                }
            }
        } catch (Exception ignored) { }
        delayMs = Math.max(1, Math.min(1000, delayMs));
        hitbox = Math.max(0, Math.min(100, hitbox));
        webDelay = Math.max(1, Math.min(20, webDelay));
    }

    public static String keyName(int key) {
        if (key == -1) return "NONE";
        String n = GLFW.glfwGetKeyName(key, 0);
        if (n != null) return n.toUpperCase();
        return switch (key) {
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "L-SHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "R-SHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "L-CTRL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "R-CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT -> "L-ALT";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "R-ALT";
            case GLFW.GLFW_KEY_TAB -> "TAB";
            case GLFW.GLFW_KEY_CAPS_LOCK -> "CAPS";
            default -> "KEY " + key;
        };
    }
}
