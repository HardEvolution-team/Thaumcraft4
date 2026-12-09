package com.electrifiedded.thaumcraft4.util;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

import java.util.*;

/** TC4 BlockUtils bits used by the tools: area harvest, furthest-log felling, look-side. */
public final class ToolUtils {
    private ToolUtils() {}

    /** guards against recursion: a harvest from a tool calls the tool's onBlockDestroyed again */
    private static boolean harvesting;

    public static boolean isHarvesting() { return harvesting; }

    /** TC4 BlockUtils.harvestBlock(world, player, x, y, z, ...): break as the player would (events, drops, xp). */
    public static boolean harvest(World world, EntityPlayer player, BlockPos pos) {
        if (!(player instanceof EntityPlayerMP) || harvesting) return false;
        harvesting = true;
        try {
            // fake players (golems) have no connection: ForgeHooks.onBlockBreakEvent would NPE on it
            if (((EntityPlayerMP) player).connection == null) return world.destroyBlock(pos, true);
            return ((EntityPlayerMP) player).interactionManager.tryHarvestBlock(pos);
        } finally {
            harvesting = false;
        }
    }

    /** 1.7 side index of the block face the player is looking at (TC4 BlockUtils.getTargetBlock). */
    public static int lookSide(EntityPlayer player) {
        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F);
        double reach = 5.0;
        RayTraceResult r = player.world.rayTraceBlocks(eye, eye.add(look.x * reach, look.y * reach, look.z * reach), true, false, false);
        return r != null && r.typeOfHit == RayTraceResult.Type.BLOCK ? r.sideHit.getIndex() : 0;
    }

    /** the 3x3 plane offsets of TC4's area tools for a 1.7 side */
    public static BlockPos planeOffset(int side, int a, int b) {
        if (side <= 1) return new BlockPos(a, 0, b);
        if (side <= 3) return new BlockPos(a, b, 0);
        return new BlockPos(0, b, a);
    }

    /** TC4 shovel/crusher onBlockDestroyed: harvest the effective blocks of the 3x3 plane around pos. */
    public static void areaHarvest(ItemStack stack, World world, BlockPos pos, int side, EntityPlayer player, Set<Block> extra) {
        IBlockState origin = world.getBlockState(pos);
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) continue;
                BlockPos p = pos.add(planeOffset(side, a, b));
                if (!world.isBlockModifiable(player, p)) continue;
                IBlockState s = world.getBlockState(p);
                if (s.getBlock().isAir(s, world, p) || s.getBlockHardness(world, p) < 0.0F) continue;
                if (ForgeHooks.isToolEffective(world, p, stack) || extra.contains(s.getBlock())) {
                    if (harvest(world, player, p)) stack.damageItem(1, player);
                    if (stack.isEmpty()) return;
                }
            }
        }
    }

    /**
     * TC4 BlockUtils.breakFurthestBlock: of the logs connected to pos (same block, 26-neighbourhood, within range),
     * break the one furthest away - repeated clicks fell the tree from the top.
     */
    public static boolean breakFurthestBlock(World world, BlockPos pos, EntityPlayer player, int range) {
        Block block = world.getBlockState(pos).getBlock();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        queue.add(pos);
        seen.add(pos);
        BlockPos far = pos;
        double best = 0;
        while (!queue.isEmpty() && seen.size() < 1024) {
            BlockPos c = queue.poll();
            for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) for (int z = -1; z <= 1; z++) {
                BlockPos n = c.add(x, y, z);
                if (seen.contains(n) || Math.abs(n.getX() - pos.getX()) > range || Math.abs(n.getZ() - pos.getZ()) > range
                        || n.getY() - pos.getY() > range * 3 || n.getY() < pos.getY()) continue;
                if (world.getBlockState(n).getBlock() != block) continue;
                seen.add(n);
                queue.add(n);
                double d = n.distanceSq(pos);
                if (d > best) { best = d; far = n; }
            }
        }
        return harvest(world, player, far);
    }

    /** TC4 Utils.resetFloatCounter: keep the server from kicking a player held up by magic for "flying". */
    public static void resetFloatCounter(EntityPlayerMP p) {
        try {
            net.minecraftforge.fml.common.ObfuscationReflectionHelper.setPrivateValue(net.minecraft.network.NetHandlerPlayServer.class, p.connection, 0, "field_147365_f");
        } catch (Exception ignored) {
        }
    }

    public static EnumFacing facing(int side) { return EnumFacing.byIndex(side); }
}
