package com.example.combatmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayDeque;

public class Hud {
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean leftWas = false;

    // يُستدعى كل تك: يحسب كليكاتك أنت (حتى لو التريقر طافي)
    public static void tick(Minecraft mc) {
        boolean left = mc.mouseHandler.isLeftPressed() && mc.screen == null;
        if (left && !leftWas) clicks.addLast(System.currentTimeMillis());
        leftWas = left;
    }

    // ضربة التريقر تنحسب بعد
    public static void addTriggerHit() {
        clicks.addLast(System.currentTimeMillis());
    }

    public static int cps() {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();
        return clicks.size();
    }

    public static void render(GuiGraphics g, Minecraft mc) {
        int x = 6, y = 6;
        if (Config.showCps) {
            g.drawString(mc.font, "CPS: " + cps(), x, y, 0xFFFFFFFF);
            y += 14;
        }
        if (!Config.keystrokes) return;
        key(g, mc, "W", mc.options.keyUp.isDown(), x + 24, y, 22);
        key(g, mc, "A", mc.options.keyLeft.isDown(), x, y + 24, 22);
        key(g, mc, "S", mc.options.keyDown.isDown(), x + 24, y + 24, 22);
        key(g, mc, "D", mc.options.keyRight.isDown(), x + 48, y + 24, 22);
        key(g, mc, "L", mc.mouseHandler.isLeftPressed(), x, y + 48, 34);
        key(g, mc, "R", mc.mouseHandler.isRightPressed(), x + 36, y + 48, 34);
    }

    private static void key(GuiGraphics g, Minecraft mc, String t, boolean down, int x, int y, int w) {
        g.fill(x, y, x + w, y + 22, down ? 0xAAFFFFFF : 0x80000000);
        int col = down ? 0xFF000000 : 0xFFFFFFFF;
        g.drawString(mc.font, t, x + (w - mc.font.width(t)) / 2, y + 7, col);
    }
                              }
