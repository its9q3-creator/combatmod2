package com.example.combatmod;

import java.util.Random;

public class Ping {
    private static long lastChange = System.currentTimeMillis();
    private static int current = 40;
    private static int target = 40;
    private static final Random rng = new Random();

    public static int value() {
        tick();
        return current;
    }

    private static void tick() {
        long now = System.currentTimeMillis();
        long intervalMs = Config.pingIntervalSec * 1000L;

        if (now - lastChange >= intervalMs) {
            lastChange = now;
            int min = Math.min(Config.pingMin, Config.pingMax);
            int max = Math.max(Config.pingMin, Config.pingMax);
            if (max
