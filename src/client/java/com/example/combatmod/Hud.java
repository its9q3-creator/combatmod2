package com.example.combatmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.EntityHitResult;

import java.util.ArrayDeque;

public class Hud {
    public static final int KEYS_W = 64;
    public static final int KEYS_H = 70;

    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean leftWas = false;
    private static long flashUntil = 0;

    public static void addHit() {
        long n = System.currentTimeMillis();
        clicks.addLast(n);
        flashUntil = n + 90;
    }

    public static int cps() {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();
        return clicks.size();
    }

    private static void trackMouse(Minecraft mc) {
        boolean left = mc.mouseHandler.isLeftPressed();
        if (left && !leftWas && mc.screen == null) clicks.addLast(System.currentTimeMillis());
        leftWas = left;
    }

    public static void render(GuiGraphics g, Minecraft mc) {
        trackMouse(mc);
        if (mc.player == null) return;
        if (Config.showCps) g.drawString(mc.font, "CPS: " + cps(), Config.cpsX, Config.cpsY, 0xFFFFFFFF);
        if (Config.showKeys) drawKeys(g, mc, Config.keysX, Config.keysY);
        if (Config.fakePing) {
            String txt = Ping.value() + "ms";
            g.drawString(mc.font, txt, g.guiWidth() - mc.font.width(txt) - 6, 6, 0xFFFFFFFF);
        }
    }

    private static void box(GuiGraphics
