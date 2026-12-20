package com.example.combatmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CombatMod implements ClientModInitializer {
    private static boolean keyWas = false;
    private static boolean altWas = false;

    @Override
    public void onInitializeClient() {
        Config.load();

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("combatmod", "hud"),
                (g, delta) -> Hud.render(g, Minecraft.getInstance()));

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (g, delta) -> {
            if (Config.crosshair == 0) original.render(g, delta);
            else Hud.drawCrosshair(g, Minecraft.getInstance());
        });

        ClientTickEvents.END_CLIENT_TICK.register(CombatMod::tick);
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;

        boolean w = Util.keyDown(mc, GLFW.GLFW_KEY_W);
        boolean e = Util.keyDown(mc, GLFW.GLFW_KEY_E);
        boolean r = Util.keyDown(mc, GLFW.GLFW_KEY_R);
        boolean down = Util.keyDown(mc, Config.triggerKey);
        boolean alt = Util.keyDown(mc, GLFW.GLFW_KEY_RIGHT_ALT);
        boolean altEdge = alt && !altWas;
        altWas = alt;

        if (mc.screen == null && w && e && r) {
            keyWas = down;
            mc.setScreen(new CombatScreen());
            return;
        }

        if (mc.screen == null && altEdge) {
            mc.setScreen(new HudEditScreen());
            return;
        }

        if (down && !keyWas && mc.screen == null) {
            Config.trigger = !Config.trigger;
            Config.save();
        }
        keyWas = down;

        if (mc.screen != null) return;

        Combat.swap(mc);
        Combat.mace(mc);
        if (Config.autoCrystal) Combat.crystal(mc);
        Combat.fastPlace(mc);
        Combat.trigger(mc);
    }
}
