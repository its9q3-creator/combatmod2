package com.example.combatmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class CombatScreen extends Screen {
    private int listening = 0;
    private final List<Runnable> refreshers = new ArrayList<>();

    public CombatScreen() { super(Component.literal("Combat Menu")); }

    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }

    private void refreshAll() {
        for (Runnable r : refreshers) r.run();
    }

    private Button btn(int x, int y, int w, Supplier<String> label, Runnable action) {
        Button b = Button.builder(Component.literal(label.get()), bb -> {
            action.run();
            refreshAll();
        }).bounds(x, y, w, 20).build();
        addRenderableWidget(b);
        refreshers.add(() -> b.setMessage(Component.literal(label.get())));
        return b;
    }

    private Button keyBtn(int x, int y, int w, int id, Supplier<String> label) {
        Button b = Button.builder(Component.literal(label.get()), bb -> {
            listening = id;
            bb.setMessage(Component.literal("Press a key..."));
        }).bounds(x, y, w, 20).build();
        addRenderableWidget(b);
        refreshers.add(() -> b.setMessage(Component.literal(label.get())));
        return b;
    }

    @Override
    protected void init() {
        refreshers.clear();
        int lx = width / 2 - 155, rx = width / 2 + 5, w = 150;
        int y0 = height / 2 - 100, s = 22;

        // ===== يسار: Combat/HUD =====
        btn(lx, y0, w, () -> "Trigger: " + onOff(Config.trigger),
                () -> Config.trigger = !Config.trigger);

        keyBtn(lx, y0 + s, w, 1, () -> "Trigger Key: " + Util.keyName(Config.triggerKey));

        addRenderableWidget(new AbstractSliderButton(lx, y0 + s * 2, w, 20,
                Component.literal("Delay: " + Config.delayMs + "ms"), (Config.delayMs - 1) / 999.0) {
            @Override protected void updateMessage() {
                setMessage(Component.literal("Delay: " + (1 + (int) Math.round(value * 999)) + "ms"));
            }
            @Override protected void applyValue() {
                Config.delayMs = 1 + (int) Math.round(value * 999);
            }
        });

        addRenderableWidget(new AbstractSliderButton(lx, y0 + s * 3, w, 20,
                Component.literal("Hitbox: " + Config.hitbox), Config.hitbox / 100.0) {
            @Override protected void updateMessage() {
                setMessage(Component.literal("Hitbox: " + Math.round(value * 100)));
            }
            @Override protected void applyValue() {
                Config.hitbox = (int) Math.round(value * 100);
            }
        });

        btn(lx, y0 + s * 4, w, () -> "Crosshair: " + Config.CROSSHAIRS[Config.crosshair],
                () -> Config.crosshair = (Config.crosshair + 1) % Config.CROSSHAIRS.length);

        btn(lx, y0 + s * 5, w, () -> "Show CPS: " + onOff(Config.showCps),
                () -> Config.showCps = !Config.showCps);

        btn(lx, y0 + s * 6, w, () -> "Show Keys: " + onOff(Config.showKeys),
                () -> Config.showKeys = !Config.showKeys);

        addRenderableWidget(Button.builder(Component.literal("Edit HUD (R-Alt)"),
                bb -> minecraft.setScreen(new HudEditScreen()))
                .bounds(lx, y0 + s * 7, w, 20).build());

        // ===== يمين: Mace/Crystal/Place =====
        btn(rx, y0, w, () -> "Axe Mace: " + onOff(Config.axeMace), () -> {
            Config.axeMace = !Config.axeMace;
            if (Config.axeMace) Config.swordMace = false;
        });

        btn(rx, y0 + s, w, () -> "Sword Mace: " + onOff(Config.swordMace), () -> {
            Config.swordMace = !Config.swordMace;
            if (Config.swordMace) Config.axeMace = false;
        });

        btn(rx, y0 + s * 2, w, () -> "Auto Crystal: " + onOff(Config.autoCrystal),
                () -> Config.autoCrystal = !Config.autoCrystal);

        keyBtn(rx, y0 + s * 3, w, 2, () -> "Chest/Elytra Key: " + Util.keyName(Config.swapKey));

        btn(rx, y0 + s * 4, w, () -> "Fast Place: " + onOff(Config.fastPlace),
                () -> Config.fastPlace = !Config.fastPlace);

        // ===== يمين: Fake Ping =====
        btn(rx, y0 + s * 5, w, () -> "Fake Ping: " + onOff(Config.fakePing), () -> {
            Config.fakePing = !Config.fakePing;
            if (Config.fakePing) Ping.reset();
        });

        addRenderableWidget(new AbstractSliderButton(rx, y0 + s * 6, w, 20,
                Component.literal("Ping Min: " + Config.pingMin), Config.pingMin / 999.0) {
            @Override protected void updateMessage() {
                setMessage(Component.literal("Ping Min: " + (int) Math.round(value * 999)));
            }
            @Override protected void applyValue() {
                Config.pingMin = (int) Math.round(value * 999);
            }
        });

        addRenderableWidget(new AbstractSliderButton(rx, y0 + s * 7, w, 20,
                Component.literal("Ping Max: " + Config.pingMax), Config.pingMax / 999.0) {
            @Override protected void updateMessage() {
                setMessage(Component.literal("Ping Max: " + (int) Math.round(value * 999)));
            }
            @Override protected void applyValue() {
                Config.pingMax = (int) Math.round(value * 999);
            }
        });
