package com.example.combatmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class CombatScreen extends Screen {
    private static int tab = 0;
    private int next = 0;

    private IntConsumer listenSetter = null;
    private Button listenBtn = null;
    private Supplier<Component> listenLabel = null;

    public CombatScreen() { super(Component.literal("Combat Menu")); }

    private int colX() { return (next % 2 == 0) ? width / 2 - 155 : width / 2 + 5; }
    private int rowY() { return 50 + (next / 2) * 24; }

    @Override
    protected void init() {
        next = 0;
        listenSetter = null;

        String[] names = {"Combat", "Crystal", "Utility"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            addRenderableWidget(Button.builder(
                    Component.literal((tab == i ? "> " : "") + names[i]), b -> {
                        tab = idx;
                        rebuildWidgets();
                    }).bounds(width / 2 - 155 + i * 105, 20, 100, 20).build());
        }

        if (tab == 0) {
            toggle("Trigger", () -> Config.trigger, v -> Config.trigger = v);
            keyBtn("Trigger Key", () -> Config.triggerKey, v -> Config.triggerKey = v);
            slider("Delay", 1, 1000, () -> Config.delayMs, v -> Config.delayMs = v, "ms");
            slider("Hitbox", 0, 100, () -> Config.hitbox, v -> Config.hitbox = v, "");
            toggle("Auto Mace", () -> Config.autoMace, v -> Config.autoMace = v);
        } else if (tab == 1) {
            toggle("Auto Crystal", () -> Config.autoCrystal, v -> Config.autoCrystal = v);
            toggle("Auto Anchor", () -> Config.autoAnchor, v -> Config.autoAnchor = v);
            toggle("Auto Cobweb", () -> Config.autoCobweb, v -> Config.autoCobweb = v);
            slider("Web Delay", 1, 20, () -> Config.webDelay, v -> Config.webDelay = v, "t");
        } else {
            toggle("Auto Totem", () -> Config.autoTotem, v -> Config.autoTotem = v);
            keyBtn("Totem Key", () -> Config.totemKey, v -> Config.totemKey = v);
            toggle("Keystrokes", () -> Config.keystrokes, v -> Config.keystrokes = v);
            toggle("Show CPS", () -> Config.showCps, v -> Config.showCps = v);
        }

        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
                .bounds(width / 2 - 100, height - 30, 200, 20).build());
    }

    private Component tLabel(String name, boolean on) {
        return Component.literal(name + ": " + (on ? "ON" : "OFF"));
    }

    private void toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
        int x = colX(), y = rowY();
        next++;
        addRenderableWidget(Button.builder(tLabel(name, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(tLabel(name, get.getAsBoolean()));
        }).bounds(x, y, 150, 20).build());
    }

    private void keyBtn(String name, IntSupplier get, IntConsumer set) {
        int x = colX(), y = rowY();
        next++;
        Supplier<Component> label = () -> Component.literal(name + ": " + Config.keyName(get.getAsInt()));
        addRenderableWidget(Button.builder(label.get(), b -> {
            listenSetter = set;
            listenBtn = b;
            listenLabel = label;
            b.setMessage(Component.literal("Press a key..."));
        }).bounds(x, y, 150, 20).build());
    }

    private void slider(String name, int min, int max, IntSupplier get, IntConsumer set, String unit) {
        int x = colX(), y = rowY();
        next++;
        addRenderableWidget(new AbstractSliderButton(x, y, 150, 20,
                Component.literal(name + ": " + get.getAsInt() + unit),
                (get.getAsInt() - min) / (double) (max - min)) {
            private int val() { return min + (int) Math.round(value * (max - min)); }
            @Override protected void updateMessage() {
                setMessage(Component.literal(name + ": " + val() + unit));
            }
            @Override protected void applyValue() { set.accept(val()); }
        });
    }

    // Backspace = بدون زر
    @Override
    public void tick() {
        super.tick();
        if (listenSetter == null) return;
        for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
            if (InputConstants.isKeyDown(minecraft.getWindow(), k)) {
                if (k == GLFW.GLFW_KEY_ESCAPE) return;
                listenSetter.accept(k == GLFW.GLFW_KEY_BACKSPACE ? -1 : k);
                listenBtn.setMessage(listenLabel.get());
                listenSetter = null;
                return;
            }
        }
    }

    @Override
    public void removed() {
        super.removed();
        Config.save();
    }
      }
