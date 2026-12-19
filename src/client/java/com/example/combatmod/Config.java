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
            for (Fie
