package com.electrifiedded.thaumcraft4.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.function.IntPredicate;

/**
 * Replacement of TC4's CodeChickenLib RayTracer for tubes: the sub-part of a tube block under the crosshair.
 * 0-5 = the arm towards that side (only where {@code arm} is true), 6 = the centre cube, -1 = nothing.
 */
public final class TubeHit {
    private TubeHit() {}

    public static final double MIN = 0.42, MAX = 0.58;

    /** the arm boxes in block-local coordinates (side = EnumFacing index) */
    public static AxisAlignedBB arm(int side) {
        return switch (side) {
            case 0 -> new AxisAlignedBB(MIN, 0, MIN, MAX, 0.5, MAX);
            case 1 -> new AxisAlignedBB(MIN, 0.5, MIN, MAX, 1, MAX);
            case 2 -> new AxisAlignedBB(MIN, MIN, 0, MAX, MAX, 0.5);
            case 3 -> new AxisAlignedBB(MIN, MIN, 0.5, MAX, MAX, 1);
            case 4 -> new AxisAlignedBB(0, MIN, MIN, 0.5, MAX, MAX);
            default -> new AxisAlignedBB(0.5, MIN, MIN, 1, MAX, MAX);
        };
    }

    public static final AxisAlignedBB CENTER = new AxisAlignedBB(0.34375, 0.34375, 0.34375, 0.65625, 0.65625, 0.65625);

    /** TC4 RayTracer.retraceBlock(...).subHit */
    public static int subHit(World world, EntityPlayer player, BlockPos pos, IntPredicate arm) {
        double reach = player instanceof net.minecraft.entity.player.EntityPlayerMP mp
                ? mp.interactionManager.getBlockReachDistance() : 5.0;
        Vec3d from = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F);
        Vec3d to = from.add(look.x * reach, look.y * reach, look.z * reach);
        int best = -1;
        double bestD = Double.MAX_VALUE;
        for (int s = 0; s <= 6; s++) {
            if (s < 6 && !arm.test(s)) continue;
            AxisAlignedBB box = (s == 6 ? CENTER : arm(s)).offset(pos);
            RayTraceResult r = box.calculateIntercept(from, to);
            if (r != null) {
                double d = from.squareDistanceTo(r.hitVec);
                if (d < bestD) { bestD = d; best = s; }
            }
        }
        return best;
    }

    public static EnumFacing face(int i) { return EnumFacing.byIndex(i); }
}
