package com.example.combatmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;

import java.util.function.Predicate;

public class Util {
    public static boolean keyDown(Minecraft mc, int key) {
        return key != -1 && InputConstants.isKeyDown(mc.getWindow(), key);
    }

    public static String keyName(int key) {
        if (key == -1) return "NONE";
        String n = GLFW.glfwGetKeyName(key, 0);
        if (n != null) return n.toUpperCase();
        return switch (key) {
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "L-SHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "R-SHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "L-CTRL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "R-CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT -> "L-ALT";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "R-ALT";
            case GLFW.GLFW_KEY_TAB -> "TAB";
            case GLFW.GLFW_KEY_CAPS_LOCK -> "CAPS";
            default -> "KEY " + key;
        };
    }

    public static int findHotbar(Inventory inv, Predicate<ItemStack> m) {
        for (int i = 0; i < 9; i++) if (m.test(inv.getItem(i))) return i;
        return -1;
    }

    public static LivingEntity hitLiving(Minecraft mc) {
        if (mc.hitResult instanceof EntityHitResult res
                && res.getEntity() instanceof LivingEntity le && le.isAlive()) {
            return le;
        }
        return null;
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

    public static void attack(Minecraft mc, Entity target) {
        mc.gameMode.attack(mc.player, target);
        mc.player.swing(InteractionHand.MAIN_HAND);
        Hud.addHit();
    }

    public static boolean isAir(Minecraft mc, BlockPos pos) {
        return mc.level.getBlockState(pos).isAir();
    }

    public static boolean isSolid(Minecraft mc, BlockPos pos) {
        return !mc.level.getBlockState(pos).getCollisionShape(mc.level, pos).isEmpty();
    }
}
