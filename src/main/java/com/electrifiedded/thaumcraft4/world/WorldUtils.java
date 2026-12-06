package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.thaumcraft4.network.MsgBiomeChange;
import com.electrifiedded.thaumcraft4.network.TC4Network;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraftforge.oredict.OreDictionary;

/** World helpers of TC4 Utils/BlockUtils used by worldgen, taint and nodes. */
public final class WorldUtils {
    private WorldUtils() {}

    /** TC4 Utils.setBiomeAt: rewrites one column of the chunk biome array, server sends it to players within 32 blocks. */
    public static void setBiomeAt(World world, int x, int z, Biome biome) {
        if (biome == null) return;
        Chunk chunk = world.getChunk(new BlockPos(x, 0, z));
        byte[] array = chunk.getBiomeArray();
        array[(z & 15) << 4 | x & 15] = (byte) (Biome.getIdForBiome(biome) & 0xFF);
        chunk.setBiomeArray(array);
        chunk.markDirty();
        if (!world.isRemote) {
            TC4Network.CHANNEL.sendToAllAround(new MsgBiomeChange(x, z, (short) Biome.getIdForBiome(biome)),
                    new TargetPoint(world.provider.getDimension(), x, world.getHeight(x, z), z, 32.0));
        } else {
            world.markBlockRangeForRenderUpdate(x, 0, z, x, 255, z);
        }
    }

    /** TC4 Utils.getFirstUncoveredBlockHeight (1.7 looped forever past y 250; capped here). */
    public static int getFirstUncoveredBlockHeight(World world, int x, int z) {
        int y = 10;
        while (y < 250 && !world.isAirBlock(new BlockPos(x, y + 1, z))) y++;
        return y;
    }

    /** TC4 BlockUtils.isAdjacentToSolidBlock. */
    public static boolean isAdjacentToSolidBlock(World world, int x, int y, int z) {
        BlockPos p = new BlockPos(x, y, z);
        for (EnumFacing f : EnumFacing.values())
            if (world.isSideSolid(p.offset(f), f.getOpposite(), false)) return true;
        return false;
    }

    private static int logWood = -1;

    /** TC4 Utils.isWoodLog: anything that sustains leaves or is ore-dictionary logWood. */
    public static boolean isWoodLog(World world, int x, int y, int z) {
        BlockPos p = new BlockPos(x, y, z);
        IBlockState s = world.getBlockState(p);
        if (s.getBlock().isAir(s, world, p)) return false;
        if (s.getBlock().canSustainLeaves(s, world, p)) return true;
        if (logWood < 0) logWood = OreDictionary.getOreID("logWood");
        ItemStack st = new ItemStack(s.getBlock(), 1, s.getBlock().damageDropped(s));
        if (st.isEmpty()) return false;
        for (int id : OreDictionary.getOreIDs(st)) if (id == logWood) return true;
        return false;
    }
}
