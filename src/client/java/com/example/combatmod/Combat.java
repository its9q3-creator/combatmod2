package com.example.combatmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

public class Combat {
    private static long lastHit = 0;

    // ===== التريقر =====
    private static boolean canTriggerWith(ItemStack s) {
        if (s.isEmpty()) return false;
        if (s.has(DataComponents.FOOD)) return false;
        return !(s.is(Items.FIREWORK_ROCKET) || s.is(Items.TRIDENT)
                || s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE));
    }

    public static void trigger(Minecraft mc) {
        if (!Config.trigger || Config.delayMs < 10) return;
        if (!canTriggerWith(mc.player.getMainHandItem())) return;
        long now = System.currentTimeMillis();
        if (now - lastHit < Config.delayMs) return;

        if (mc.hitResult instanceof EntityHitResult res
                && res.getEntity() instanceof LivingEntity t && t.isAlive()) {
            Util.attack(mc, t);
            lastHit = now;
            Hud.addTriggerHit();
        }
    }

    // ===== أوتو ميس: ويند تشارج ثم ستن سلام =====
    private static int maceStage = 0;
    private static int windCd = 0;
    private static int macePrev = -1;
    private static boolean restorePitch = false;
    private static float savedPitch = 0f;

    public static void mace(Minecraft mc) {
        LocalPlayer p = mc.player;
        Inventory inv = p.getInventory();

        if (windCd > 0) windCd--;
        if (restorePitch) { p.setXRot(savedPitch); restorePitch = false; }

        boolean falling = !p.onGround() && p.getDeltaMovement().y < 0 && p.fallDistance > 1.0;
        LivingEntity near = Util.nearest(mc, 6, false);

        if (p.onGround() && near != null && windCd == 0 && maceStage == 0) {
            int wc = Util.findHotbar(inv, s -> s.is(Items.WIND_CHARGE));
            int mace = Util.findHotbar(inv, s -> s.is(Items.MACE));
            if (wc != -1 && mace != -1) {
                if (macePrev == -1) macePrev = inv.getSelectedSlot();
                inv.setSelectedSlot(wc);
                savedPitch = p.getXRot();
                p.setXRot(90f);
                restorePitch = true;
                mc.gameMode.useItem(p, InteractionHand.MAIN_HAND);
                windCd = 40;
                return;
            }
        }

        if (falling && near != null) {
            if (mc.hitResult instanceof EntityHitResult res
                    && res.getEntity() instanceof LivingEntity t && t.isAlive()) {
                int axe = Util.findHotbar(inv, s -> s.is(ItemTags.AXES));
                int mace = Util.findHotbar(inv, s -> s.is(Items.MACE));
                switch (maceStage) {
                    case 0 -> {
                        if (macePrev == -1) macePrev = inv.getSelectedSlot();
                        if (axe != -1) { inv.setSelectedSlot(axe); maceStage = 1; }
                        else if (mace != -1) { inv.setSelectedSlot(mace); maceStage = 3; }
                    }
                    case 1 -> { Util.attack(mc, t); maceStage = 2; }
                    case 2 -> { if (mace != -1) inv.setSelectedSlot(mace); maceStage = 3; }
                    case 3 -> { Util.attack(mc, t); maceStage = 4; }
                    default -> { }
                }
            }
        } else if (p.onGround() && windCd < 30) {
            maceStage = 0;
            if (macePrev != -1) { inv.setSelectedSlot(macePrev); macePrev = -1; }
        }
    }

    // ===== أوتو كوبويب: يبني كوبويب تحت رجل اللاعب =====
    private static int webCd = 0;
    private static int webPrev = -1;

    public static void cobweb(Minecraft mc) {
        if (webCd > 0) { webCd--; return; }
        Inventory inv = mc.player.getInventory();
        LivingEntity t = Util.nearest(mc, 4.5, true);

        if (t == null) { restoreWeb(inv); return; }

        int slot = Util.findHotbar(inv, s -> s.is(Items.COBWEB));
        if (slot == -1) return;

        BlockPos feet = t.blockPosition();
        BlockPos below = feet.below();
        if (!Util.isAir(mc, feet) || Util.isAir(mc, below)) { restoreWeb(inv); return; }

        if (webPrev == -1) webPrev = inv.getSelectedSlot();
        inv.setSelectedSlot(slot);
        Util.place(mc, below, Direction.UP);
        webCd = Config.webDelay;
    }

    private static void restoreWeb(Inventory inv) {
        if (webPrev != -1) { inv.setSelectedSlot(webPrev); webPrev = -1; }
    }

    // ===== أوتو توتم: كل ضغطة تحط توتم باليد الثانية =====
    private static boolean totemWas = false;

    public static void totem(Minecraft mc) {
        boolean down = Util.keyDown(mc, Config.totemKey);
        if (down && !totemWas) putTotem(mc);
        totemWas = down;
    }

    private static void putTotem(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;
        AbstractContainerMenu m = p.inventoryMenu;
        for (int i = 9; i <= 44; i++) {
            if (m.getSlot(i).getItem().is(Items.TOTEM_OF_UNDYING)) {
                mc.gameMode.handleInventoryMouseClick(m.containerId, i, 0, ClickType.PICKUP, p);
                mc.gameMode.handleInventoryMouseClick(m.containerId, 45, 0, ClickType.PICKUP, p);
                mc.gameMode.handleInventoryMouseClick(m.containerId, i, 0, ClickType.PICKUP, p);
                return;
            }
        }
    }
                                                    }
