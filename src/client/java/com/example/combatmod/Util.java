package com.example.combatmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

public class Util {
    public static boolean keyDown(Minecraft mc, int key) {
        return key != -1 && InputConstants.isKeyDown(mc.getWindow(), key);
    }

    public static int findHotbar(Inventory inv, Predicate<ItemStack> m) {
        for (int i = 0; i < 9; i++) if (m.test(inv.getItem(i))) return i;
        return -1;
    }

    public static LivingEntity nearest(Minecraft mc, double range, boolean playersOnly) {
        LocalPlayer p = mc.player;
        LivingEntity best = null;
        double bd = range * range;
        for (Entity en : mc.level.getEntities(p, p.getBoundingBox().inflate(range),
                x -> x instanceof LivingEntity le && le.isAlive() && !(x instanceof ArmorStand)
                        && (!playersOnly || x instanceof Player))) {
            double d = en.distanceToSqr(p);
            if (d < bd) { bd = d; best = (LivingEntity) en; }
        }
        return best;
    }

    public static void attack(Minecraft mc, Entity t) {
        mc.gameMode.attack(mc.player, t);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }

    public static boolean isAir(Minecraft mc, BlockPos pos) {
        return mc.level.getBlockState(pos).isAir();
    }

    public static boolean solid(Minecraft mc, BlockPos pos) {
        return !mc.level.getBlockState(pos).getCollisionShape(mc.level, pos).isEmpty();
    }

    // يضغط كليك يمين على وجه بلوك (للبناء أو للتفاعل)
    public static void place(Minecraft mc, BlockPos against, Direction face) {
        Vec3 hit = Vec3.atCenterOf(against)
                .add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(hit, face, against, false));
        mc.player.swing(InteractionHand.MAIN_HAND);
    }
          }
