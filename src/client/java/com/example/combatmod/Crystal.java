package com.example.combatmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.phys.Vec3;

public class Crystal {
    // ===== أوتو كرستال: أوبسيديان مرة وحدة، وبعدها كرستال وتفجير =====
    private static int cTimer = 0;
    private static int cPrev = -1;
    private static BlockPos base = null;

    private static boolean isBase(Minecraft mc, BlockPos pos) {
        var st = mc.level.getBlockState(pos);
        return st.is(Blocks.OBSIDIAN) || st.is(Blocks.BEDROCK);
    }

    public static void crystal(Minecraft mc) {
        if (cTimer > 0) { cTimer--; return; }
        LocalPlayer p = mc.player;
        Inventory inv = p.getInventory();
        LivingEntity t = Util.nearest(mc, 6, true);

        if (t == null) {
            base = null;
            if (cPrev != -1) { inv.setSelectedSlot(cPrev); cPrev = -1; }
            return;
        }

        // 1) فجّر أي كرستال قريب من الهدف
        var crystals = mc.level.getEntitiesOfClass(EndCrystal.class,
                t.getBoundingBox().inflate(3.5), c -> c.distanceTo(p) <= 4.5);
        if (!crystals.isEmpty()) {
            Util.attack(mc, crystals.get(0));
            cTimer = 2;
            return;
        }

        int obs = Util.findHotbar(inv, s -> s.is(Items.OBSIDIAN));
        int cry = Util.findHotbar(inv, s -> s.is(Items.END_CRYSTAL));
        if (obs == -1 || cry == -1) return;

        // 2) أعد استخدام نفس الأوبسيديان
        if (base != null && (!isBase(mc, base) || base.distSqr(t.blockPosition()) > 16
                || p.getEyePosition().distanceTo(Vec3.atCenterOf(base)) > 4.5)) {
            base = null;
        }
        if (base != null) {
            if (!Util.isAir(mc, base.above())) return;
            if (cPrev == -1) cPrev = inv.getSelectedSlot();
            inv.setSelectedSlot(cry);
            Util.place(mc, base, Direction.UP);
            cTimer = 2;
            return;
        }

        // 3) دوّر على مكان جنب الهدف
        BlockPos tp = t.blockPosition();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                BlockPos q = tp.offset(dx, 0, dz);
                if (p.getEyePosition().distanceTo(Vec3.atCenterOf(q)) > 4.5) continue;
                if (!Util.isAir(mc, q.above()) || !Util.isAir(mc, q.above(2))) continue;

                if (isBase(mc, q)) { base = q; return; }
                if (Util.isAir(mc, q) && Util.solid(mc, q.below())) {
                    if (cPrev == -1) cPrev = inv.getSelectedSlot();
                    inv.setSelectedSlot(obs);
                    Util.place(mc, q.below(), Direction.UP);
                    base = q;
                    cTimer = 2;
                    return;
                }
            }
        }
    }

    // ===== أوتو أنكر: يحط أنكر، يشحنه بجلوستون، ويفجّره =====
    private static int aTimer = 0;
    private static int aPrev = -1;
    private static BlockPos anchor = null;

    public static void anchor(Minecraft mc) {
        if (aTimer > 0) { aTimer--; return; }
        LocalPlayer p = mc.player;
        Inventory inv = p.getInventory();
        LivingEntity t = Util.nearest(mc, 6, true);

        if (t == null) {
            anchor = null;
            if (aPrev != -1) { inv.setSelectedSlot(aPrev); aPrev = -1; }
            return;
        }

        int an = Util.findHotbar(inv, s -> s.is(Items.RESPAWN_ANCHOR));
        int gs = Util.findHotbar(inv, s -> s.is(Items.GLOWSTONE));
        if (an == -1 || gs == -1) return;

        if (anchor != null && !mc.level.getBlockState(anchor).is(Blocks.RESPAWN_ANCHOR)) anchor = null;

        if (anchor == null) {
            BlockPos tp = t.blockPosition();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    BlockPos q = tp.offset(dx, 0, dz);
                    if (p.getEyePosition().distanceTo(Vec3.atCenterOf(q)) > 4.5) continue;
                    if (Util.isAir(mc, q) && Util.solid(mc, q.below())) {
                        if (aPrev == -1) aPrev = inv.getSelectedSlot();
                        inv.setSelectedSlot(an);
                        Util.place(mc, q.below(), Direction.UP);
                        anchor = q;
                        aTimer = 2;
                        return;
                    }
                }
            }
            return;
        }

        int charge = mc.level.getBlockState(anchor).getValue(RespawnAnchorBlock.CHARGE);
        if (charge == 0) {
            inv.setSelectedSlot(gs);
            Util.place(mc, anchor, Direction.UP);
            aTimer = 2;
            return;
        }

        // مشحون: فجّره بأي شي غير الجلوستون
        for (int i = 0; i < 9; i++) {
            if (!inv.getItem(i).is(Items.GLOWSTONE)) {
                inv.setSelectedSlot(i);
                Util.place(mc, anchor, Direction.UP);
                anchor = null;
                aTimer = 3;
                return;
            }
        }
    }
          }
