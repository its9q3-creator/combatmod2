package com.example.combatmod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class HudEditScreen extends Screen {
    private int dragging = 0;
    private int offX = 0;
    private int offY = 0;
    private boolean wasDown = false;
    private boolean altWas = true;

    public HudEditScreen() { super(Component.literal("Edit HUD")); }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static void outline(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x - 1, y - 1, x + w + 1, y, c);
        g.fill(x - 1, y + h, x + w + 1, y + h + 1, c);
        g.fill(x - 1, y, x, y + h, c);
        g.fill(x + w, y, x + w + 1, y + h, c);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);

        int cpsW = minecraft.font.width("CPS: 000");
        int cpsH = 10;
        boolean down = minecraft.mouseHandler.isLeftPressed();

        if (down && !wasDown && dragging == 0) {
            if (inside(mx, my, Config.cpsX, Config.cpsY, cpsW, cpsH)) {
                dragging = 1; offX = mx - Config.cpsX; offY = my - Config.cpsY;
            } else if (inside(mx, my, Config.keysX, Config.keysY, Hud.KEYS_W, Hud.KEYS_H)) {
                dragging = 2; offX = mx - Config.keysX; offY = my - Config.keysY;
            }
        }
        if (!down && dragging != 0) {
            dragging = 0;
            Config.save();
        }
        wasDown = down;

        if (dragging == 1) {
            Config.cpsX = Math.max(0, Math.min(width - cpsW, mx - offX));
            Config.cpsY = Math.max(0, Math.min(height - cpsH, my - offY));
        } else if (dragging == 2) {
            Config.keysX = Math.max(0, Math.min(width - Hud.KEYS_W, mx - offX));
            Config.keysY = Math.max(0, Math.min(height - Hud.KEYS_H, my - offY));
        }

        outline(g, Config.cpsX, Config.cpsY, cpsW, cpsH, 0xFFFFFF55);
        outline(g, Config.keysX, Config.keysY, Hud.KEYS_W, Hud.KEYS_H, 0xFFFFFF55);

        String hint = "Drag to move  -  Right Alt / Esc to close";
        g.drawString(minecraft.font, hint, (width - minecraft.font.width(hint)) / 2, height - 20, 0xFFFFFFFF);
    }

    @Override
    public void tick() {
        super.tick();
        boolean alt = Util.keyDown(minecraft, GLFW.GLFW_KEY_RIGHT_ALT);
        if (alt && !altWas) { onClose(); return; }
        altWas = alt;
    }

    @Override
    public void removed() {
        super.removed();
        Config.save();
    }
}
