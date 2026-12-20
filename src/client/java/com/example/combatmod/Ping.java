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
            if (max <= min) max = min + 1;
            target = min + rng.nextInt(max - min + 1);
        }

        if (current != target) {
            int diff = target - current;
            int step = diff > 0 ? 1 : -1;
            int speed = Math.max(1, Math.abs(diff) / 20);
            current += step * speed;
            if ((step > 0 && current > target) || (step < 0 && current < target)) current = target;
        }
    }

    public static void reset() {
        current = Math.min(Config.pingMin, Config.pingMax);
        target = current;
        lastChange = System.currentTimeMillis();
    }
}
