package com.example.combatmod;

import com.example.combatmod.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

public class Combat {
    private static long lastHit = 0;

    private static int maceStage = 0;
    private static int macePrev = -1;
    private static int maceTimer = 0;
    private static LivingEntity maceTarget = null;

    private static int swapStage = 0;
    private static int swapPrev = -1;
    private static boolean swapWas = false;

    private static int cTimer = 0;
    private static int cPrev = -1;

    private static boolean canTriggerWith(ItemStack s) {
        if (s.isEmpty()) return false;
        if (s.has(DataComponents.FOOD)) return false;
        return !(s.is(Items.FIREWORK_ROCKET) || s.is(Items.TRIDENT)
                || s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE));
    }

    public static void trigger(Minecraft mc) {
        if (!Config.trigger || Config.delayMs < 10) return;
        if (mc.player.isUsingItem()) return; // لا تضرب وإنت صاد بالدرع أو ماسك قوس وغيره
        if (maceStage != 0) return;
        if (!canTriggerWith(mc.player.getMainHandItem())) return;

        long now = System.currentTimeMillis();
        if (now - lastHit < Config.delayMs) return;

        LivingEntity t = Util.hitLiving(mc);
        if (t == null) return;
        Util.attack(mc, t);
        lastHit = now;
    }

    public static void mace(Minecraft mc) {
        LocalPlayer p = mc.player;
        Inventory inv = p.getInventory();

        if (!Config.axeMace && !Config.swordMace) {
            if (maceStage != 0) resetMace(inv);
            return;
        }

        if (maceStage == 0) {
            if (p.onGround() || p.fallDistance < 1.5 || p.getDeltaMovement().y >= 0) return;
            LivingEntity t = Util.hitLiving(mc);
            if (t == null) return;

            int mace = Util.findHotbar(inv, s -> s.is(Items.MACE));
            if (mace == -1) return;

            Predicate<ItemStack> wp = Config.axeMace
                    ? (s -> s.is(ItemTags.AXES))
                    : (s -> s.is(ItemTags.SWORDS));
            int weapon = Util.findHotbar(inv, wp);

            macePrev = inv.getSelectedSlot();
            maceTarget = t;
            maceTimer = 0;

            if (weapon != -1) {
                inv.setSelectedSlot(weapon);
                Util.attack(mc, t);
                maceStage = 1;
            } else {
                inv.setSelectedSlot(mace);
                Util.attack(mc, t);
                maceStage = 2;
            }
            return;
        }

        if (maceStage == 1) {
            int mace = Util.findHotbar(inv, s -> s.is(Items.MACE));
            if (mace != -1) inv.setSelectedSlot(mace);
            if (maceTarget != null && maceTarget.isAlive() && p.distanceTo(maceTarget) <= 4.5) {
                Util.attack(mc, maceTarget);
            }
            maceStage = 2;
            return;
        }

        maceTimer++;
        if (p.onGround() || maceTimer > 60) resetMace(inv);
    }

    private static void resetMace(Inventory inv) {
        if (macePrev != -1) inv.setSelectedSlot(macePrev);
        macePrev = -1;
        maceStage = 0;
        maceTarget = null;
        maceTimer = 0;
    }

    public static void swap(Minecraft mc) {
        LocalPlayer p = mc.player;
        Inventory inv = p.getInventory();

        boolean down = Util.keyDown(mc, Config.swapKey);
        boolean edge = down && !swapWas;
        swapWas = down;

        if (swapStage == 1) {
            if (swapPrev != -1) inv.setSelectedSlot(swapPrev);
            swapPrev = -1;
            swapStage = 0;
            return;
        }
        if (!edge) return;

        boolean wearingElytra = p.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);
        Predicate<ItemStack> want = wearingElytra
                ? (s -> s.is(ItemTags.CHEST_ARMOR))
                : (s -> s.is(Items.ELYTRA));
        int slot = Util.findHotbar(inv, want);
        if (slot == -1) return;

        swapPrev = inv.getSelectedSlot();
        inv.setSelectedSlot(slot);
        mc.gameMode.useItem(p, InteractionHand.MAIN_HAND);
        swapStage = 1;
    }

    public static void fastPlace(Minecraft mc) {
        if (!Config.fastPlace) return;
        if (mc.player.getMainHandItem().getItem() instanceof BlockItem) {
            ((MinecraftAccessor) mc).combatmod$setRightClickDelay(0);
        }
    }

    public static void crystal(Minecraft mc) {
        if (cTimer > 0) { cTimer--; return; }
        LocalPlayer p = mc.player;
        Inventory inv = p.getInventory();
        LivingEntity t = Util.nearest(mc, 6, false);

        if (t == null) {
            if (cPrev != -1) { inv.setSelectedSlot(cPrev); cPrev = -1; }
            return;
        }

        var crystals = mc.level.getEntitiesOfClass(EndCrystal.class,
                t.getBoundingBox().inflate(3.5), c -> c.distanceTo(p) <= 4.5);
        if (!crystals.isEmpty()) {
            Util.attack(mc, crystals.get(0));
            cTimer = 2;
            return;
        }

        int obsSlot = Util.findHotbar(inv, s -> s.is(Items.OBSIDIAN));
        int crySlot = Util.findHotbar(inv, s -> s.is(Items.END_CRYSTAL));
        if (obsSlot == -1 || crySlot == -1) return;

        BlockPos tp = t.blockPosition();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                BlockPos q = tp.offset(dx, 0, dz);
                if (p.getEyePosition().distanceTo(Vec3.atCenterOf(q)) > 4.5) continue;
                if (!Util.isAir(mc, q.above()) || !Util.isAir(mc, q.above(2))) continue;

                var st = mc.level.getBlockState(q);
                if (st.is(Blocks.OBSIDIAN) || st.is(Blocks.BEDROCK)) {
                    if (cPrev == -1) cPrev = inv.getSelectedSlot();
                    inv.setSelectedSlot(crySlot);
                    Vec3 hit = Vec3.atCenterOf(q).add(0, 0.5, 0);
                    mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, new BlockHitResult(hit, Direction.UP, q, false));
                    p.swing(InteractionHand.MAIN_HAND);
                    cTimer = 2;
                    return;
                } else if (st.isAir() && Util.isSolid(mc, q.below())) {
                    if (cPrev == -1) cPrev = inv.getSelectedSlot();
                    inv.setSelectedSlot(obsSlot);
                    BlockPos base = q.below();
                    Vec3 hit = Vec3.atCenterOf(base).add(0, 0.5, 0);
                    mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, new BlockHitResult(hit, Direction.UP, base, false));
                    p.swing(InteractionHand.MAIN_HAND);
                    cTimer = 2;
                    return;
                }
            }
        }
    }
}
