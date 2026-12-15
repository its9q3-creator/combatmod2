package com.example.combatmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CombatMod implements ClientModInitializer {
    private static boolean keyWas = false;

    // يستخدمه الميكسن: توسيع التصويب بس، بدون ما يكبر الصندوق بالرسم
    public static float hitbox() { return Config.hitbox * 0.01f; }

    @Override
    public void onInitializeClient() {
        Config.load();

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("combatmod", "hud"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            Hud.render(graphics, mc);
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.level == null) return;

            Hud.tick(mc);

            boolean a = Util.keyDown(mc, GLFW.GLFW_KEY_A);
            boolean x = Util.keyDown(mc, GLFW.GLFW_KEY_X);
            boolean z = Util.keyDown(mc, GLFW.GLFW_KEY_Z);
            boolean down = Util.keyDown(mc, Config.triggerKey);

            // فتح القائمة بـ A + X + Z
            if (mc.screen == null && a && x && z) {
                keyWas = down;
                mc.setScreen(new CombatScreen());
                return;
            }

            // زر التريقر
            if (down && !keyWas && mc.screen == null) {
                Config.trigger = !Config.trigger;
                mc.player.displayClientMessage(
                        Component.literal("Trigger: " + (Config.trigger ? "ON" : "OFF")), true);
                Config.save();
            }
            keyWas = down;

            if (mc.screen != null) return;

            if (Config.autoMace) Combat.mace(mc);
            if (Config.autoCrystal) Crystal.crystal(mc);
            if (Config.autoAnchor) Crystal.anchor(mc);
            if (Config.autoCobweb) Combat.cobweb(mc);
            if (Config.autoTotem) Combat.totem(mc);
            Combat.trigger(mc);
        });
    }
                  }
