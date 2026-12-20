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

    private static void box(GuiGraphics g, Minecraft mc, int x, int y, int w, int h, String label, boolean on) {
        g.fill(x, y, x + w, y + h, on ? 0xB0FFFFFF : 0x80000000);
        int c = on ? 0xFF000000 : 0xFFFFFFFF;
        g.drawString(mc.font, label, x + (w - mc.font.width(label)) / 2, y + (h - 8) / 2, c);
    }

    private static void drawKeys(GuiGraphics g, Minecraft mc, int x, int y) {
        box(g, mc, x + 22, y, 20, 20, "W", mc.options.keyUp.isDown());
        box(g, mc, x, y + 22, 20, 20, "A", mc.options.keyLeft.isDown());
        box(g, mc, x + 22, y + 22, 20, 20, "S", mc.options.keyDown.isDown());
        box(g, mc, x + 44, y + 22, 20, 20, "D", mc.options.keyRight.isDown());

        boolean lmb = mc.mouseHandler.isLeftPressed() || System.currentTimeMillis() < flashUntil;
        boolean rmb = mc.mouseHandler.isRightPressed();

        g.fill(x, y + 44, x + 31, y + 70, lmb ? 0xB0FFFFFF : 0x80000000);
        int lc = lmb ? 0xFF000000 : 0xFFFFFFFF;
        g.drawString(mc.font, "LMB", x + (31 - mc.font.width("LMB")) / 2, y + 48, lc);
        String n = String.valueOf(cps());
        g.drawString(mc.font, n, x + (31 - mc.font.width(n)) / 2, y + 58, lc);

        g.fill(x + 33, y + 44, x + 64, y + 70, rmb ? 0xB0FFFFFF : 0x80000000);
        int rc = rmb ? 0xFF000000 : 0xFFFFFFFF;
        g.drawString(mc.font, "RMB", x + 33 + (31 - mc.font.width("RMB")) / 2, y + 53, rc);
    }

    public static void drawCrosshair(GuiGraphics g, Minecraft mc) {
        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        int c = (mc.hitResult instanceof EntityHitResult) ? 0xFFFF3030 : 0xFFFFFFFF;

        switch (Config.crosshair) {
            case 1 -> g.fill(cx - 1, cy - 1, cx + 1, cy + 1, c);
            case 2 -> cross(g, cx, cy, c);
            case 3 -> {
                cross(g, cx, cy, c);
                g.fill(cx - 1, cy - 1, cx + 1, cy + 1, c);
            }
            case 4 -> {
                for (int i = 0; i < 28; i++) {
                    double a = Math.PI * 2 * i / 28.0;
                    int px = cx + (int) Math.round(Math.cos(a) * 5);
                    int py = cy + (int) Math.round(Math.sin(a) * 5);
                    g.fill(px, py, px + 1, py + 1, c);
                }
            }
            case 5 -> {
                g.fill(cx - 4, cy - 4, cx + 5, cy - 3, c);
                g.fill(cx - 4, cy + 4, cx + 5, cy + 5, c);
                g.fill(cx - 4, cy - 4, cx - 3, cy + 5, c);
                g.fill(cx + 4, cy - 4, cx + 5, cy + 5, c);
            }
            default -> { }
        }
    }

    private static void cross(GuiGraphics g, int cx, int cy, int c) {
        g.fill(cx - 8, cy, cx - 3, cy + 1, c);
        g.fill(cx + 3, cy, cx + 8, cy + 1, c);
        g.fill(cx, cy - 8, cx + 1, cy - 3, c);
        g.fill(cx, cy + 3, cx + 1, cy + 8, c);
    }
}
