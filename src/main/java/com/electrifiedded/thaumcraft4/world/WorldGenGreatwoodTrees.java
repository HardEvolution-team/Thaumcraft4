package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.archaiclib.legacy.world.LegacyTreeGen;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraftforge.common.IPlantable;

import java.util.Random;

/**
 * TC4 WorldGenGreatwoodTrees: vanilla 1.7 big-oak algorithm with a 2x2 trunk, generated twice (second crown on top);
 * 1 in 8 worldgen trees hide a cave spider spawner + dungeon chest under the trunk with webs around.
 */
public class WorldGenGreatwoodTrees extends LegacyTreeGen {
    static final byte[] otherCoordPairs = {2, 0, 0, 1, 2, 1};
    Random rand = new Random();
    World worldObj;
    int[] basePos = {0, 0, 0};
    int heightLimit = 0;
    int height;
    double heightAttenuation = 0.618;
    double branchSlope = 0.38;
    double scaleWidth = 1.2;
    double leafDensity = 0.9;
    int trunkSize = 2;
    int heightLimitLimit = 11;
    int leafDistanceLimit = 4;
    int[][] leafNodes;

    public WorldGenGreatwoodTrees(boolean notify) {
        super(notify);
    }

    private Block block(int x, int y, int z) {
        return worldObj.getBlockState(new BlockPos(x, y, z)).getBlock();
    }

    void generateLeafNodeList() {
        height = (int) (heightLimit * heightAttenuation);
        if (height >= heightLimit) height = heightLimit - 1;
        int var1 = (int) (1.382 + Math.pow(leafDensity * heightLimit / 13.0, 2.0));
        if (var1 < 1) var1 = 1;
        int[][] var2 = new int[var1 * heightLimit][4];
        int var3 = basePos[1] + heightLimit - leafDistanceLimit;
        int var4 = 1;
        int var5 = basePos[1] + height;
        int var6 = var3 - basePos[1];
        var2[0][0] = basePos[0];
        var2[0][1] = var3;
        var2[0][2] = basePos[2];
        var2[0][3] = var5;
        var3--;
        while (var6 >= 0) {
            int var7 = 0;
            float var8 = layerSize(var6);
            if (var8 < 0.0F) {
                var3--;
                var6--;
            } else {
                for (double var9 = 0.5; var7 < var1; var7++) {
                    double var11 = scaleWidth * var8 * (rand.nextFloat() + 0.328);
                    double var13 = rand.nextFloat() * 2.0 * Math.PI;
                    int var15 = MathHelper.floor(var11 * Math.sin(var13) + basePos[0] + var9);
                    int var16 = MathHelper.floor(var11 * Math.cos(var13) + basePos[2] + var9);
                    int[] var17 = {var15, var3, var16};
                    int[] var18 = {var15, var3 + leafDistanceLimit, var16};
                    if (checkBlockLine(var17, var18) == -1) {
                        int[] var19 = {basePos[0], basePos[1], basePos[2]};
                        double var20 = Math.sqrt(Math.pow(Math.abs(basePos[0] - var17[0]), 2.0) + Math.pow(Math.abs(basePos[2] - var17[2]), 2.0));
                        double var22 = var20 * branchSlope;
                        if (var17[1] - var22 > var5) var19[1] = var5;
                        else var19[1] = (int) (var17[1] - var22);
                        if (checkBlockLine(var19, var17) == -1) {
                            var2[var4][0] = var15;
                            var2[var4][1] = var3;
                            var2[var4][2] = var16;
                            var2[var4][3] = var19[1];
                            var4++;
                        }
                    }
                }
                var3--;
                var6--;
            }
        }
        leafNodes = new int[var4][4];
        System.arraycopy(var2, 0, leafNodes, 0, var4);
    }

    void genTreeLayer(int x, int y, int z, float size, byte axis, Block leaves) {
        int var7 = (int) (size + 0.618);
        byte var8 = otherCoordPairs[axis];
        byte var9 = otherCoordPairs[axis + 3];
        int[] var10 = {x, y, z};
        int[] var11 = {0, 0, 0};
        var11[axis] = var10[axis];
        for (int var12 = -var7; var12 <= var7; var12++) {
            var11[var8] = var10[var8] + var12;
            for (int var13 = -var7; var13 <= var7; var13++) {
                double var15 = Math.pow(Math.abs(var12) + 0.5, 2.0) + Math.pow(Math.abs(var13) + 0.5, 2.0);
                if (var15 > size * size) continue;
                var11[var9] = var10[var9] + var13;
                if (var11[1] < 0 || var11[1] > 255) continue;
                BlockPos p = new BlockPos(var11[0], var11[1], var11[2]);
                IBlockState s = worldObj.getBlockState(p);
                Block b = s.getBlock();
                if ((b == Blocks.AIR || b == ConfigBlocks.blockMagicalLeaves) && b.canBeReplacedByLeaves(s, worldObj, p)) {
                    setBlockAndNotifyAdequately(worldObj, var11[0], var11[1], var11[2], leaves, 0);
                }
            }
        }
    }

    float layerSize(int par1) {
        if (par1 < heightLimit * 0.3) return -1.618F;
        float var2 = heightLimit / 2.0F;
        float var3 = heightLimit / 2.0F - par1;
        float var4;
        if (var3 == 0.0F) var4 = var2;
        else if (Math.abs(var3) >= var2) var4 = 0.0F;
        else var4 = (float) Math.sqrt(Math.pow(Math.abs(var2), 2.0) - Math.pow(Math.abs(var3), 2.0));
        return var4 * 0.5F;
    }

    float leafSize(int par1) {
        return par1 >= 0 && par1 < leafDistanceLimit ? (par1 != 0 && par1 != leafDistanceLimit - 1 ? 3.0F : 2.0F) : -1.0F;
    }

    void generateLeafNode(int x, int y, int z) {
        for (int yy = y, end = y + leafDistanceLimit; yy < end; yy++) {
            genTreeLayer(x, yy, z, leafSize(yy - y), (byte) 1, ConfigBlocks.blockMagicalLeaves);
        }
    }

    void placeBlockLine(int[] from, int[] to, Block log) {
        int[] var4 = {0, 0, 0};
        byte var6 = 0;
        for (byte var5 = 0; var5 < 3; var5++) {
            var4[var5] = to[var5] - from[var5];
            if (Math.abs(var4[var5]) > Math.abs(var4[var6])) var6 = var5;
        }
        if (var4[var6] == 0) return;
        byte var7 = otherCoordPairs[var6];
        byte var8 = otherCoordPairs[var6 + 3];
        byte var9 = (byte) (var4[var6] > 0 ? 1 : -1);
        double var10 = (double) var4[var7] / var4[var6];
        double var12 = (double) var4[var8] / var4[var6];
        int[] var14 = {0, 0, 0};
        for (int var15 = 0, var16 = var4[var6] + var9; var15 != var16; var15 += var9) {
            var14[var6] = MathHelper.floor(from[var6] + var15 + 0.5);
            var14[var7] = MathHelper.floor(from[var7] + var15 * var10 + 0.5);
            var14[var8] = MathHelper.floor(from[var8] + var15 * var12 + 0.5);
            int var17 = 0;
            int var18 = Math.abs(var14[0] - from[0]);
            int var19 = Math.abs(var14[2] - from[2]);
            int var20 = Math.max(var18, var19);
            if (var20 > 0) {
                if (var18 == var20) var17 = 4;
                else if (var19 == var20) var17 = 8;
            }
            if (var14[1] >= 0 && var14[1] <= 255) setBlockAndNotifyAdequately(worldObj, var14[0], var14[1], var14[2], log, var17);
        }
    }

    void generateLeaves() {
        for (int[] n : leafNodes) generateLeafNode(n[0], n[1], n[2]);
    }

    boolean leafNodeNeedsBase(int par1) {
        return par1 >= heightLimit * 0.2;
    }

    void generateTrunk() {
        int var1 = basePos[0], var2 = basePos[1], var3 = basePos[1] + height, var4 = basePos[2];
        int[] a = {var1, var2, var4};
        int[] b = {var1, var3, var4};
        placeBlockLine(a, b, ConfigBlocks.blockMagicalLog);
        if (trunkSize == 2) {
            a[0]++; b[0]++;
            placeBlockLine(a, b, ConfigBlocks.blockMagicalLog);
            a[2]++; b[2]++;
            placeBlockLine(a, b, ConfigBlocks.blockMagicalLog);
            a[0]--; b[0]--;
            placeBlockLine(a, b, ConfigBlocks.blockMagicalLog);
        }
    }

    void generateLeafNodeBases() {
        int[] base = {basePos[0], basePos[1], basePos[2]};
        for (int[] n : leafNodes) {
            int[] to = {n[0], n[1], n[2]};
            base[1] = n[3];
            if (leafNodeNeedsBase(base[1] - basePos[1])) placeBlockLine(base, to, ConfigBlocks.blockMagicalLog);
        }
    }

    int checkBlockLine(int[] from, int[] to) {
        int[] var3 = {0, 0, 0};
        byte var5 = 0;
        for (byte var4 = 0; var4 < 3; var4++) {
            var3[var4] = to[var4] - from[var4];
            if (Math.abs(var3[var4]) > Math.abs(var3[var5])) var5 = var4;
        }
        if (var3[var5] == 0) return -1;
        byte var6 = otherCoordPairs[var5];
        byte var7 = otherCoordPairs[var5 + 3];
        byte var8 = (byte) (var3[var5] > 0 ? 1 : -1);
        double var9 = (double) var3[var6] / var3[var5];
        double var11 = (double) var3[var7] / var3[var5];
        int[] var13 = {0, 0, 0};
        int var14 = 0;
        int var15;
        for (var15 = var3[var5] + var8; var14 != var15; var14 += var8) {
            var13[var5] = from[var5] + var14;
            var13[var6] = MathHelper.floor(from[var6] + var14 * var9);
            var13[var7] = MathHelper.floor(from[var7] + var14 * var11);
            if (var13[1] < 0 || var13[1] > 255) continue; // 1.7 out-of-range reads were air
            Block b = block(var13[0], var13[1], var13[2]);
            if (b != Blocks.AIR && b != ConfigBlocks.blockMagicalLeaves) break;
        }
        return var14 == var15 ? -1 : Math.abs(var14);
    }

    boolean validTreeLocation(int x, int z) {
        int[] a = {basePos[0] + x, basePos[1], basePos[2] + z};
        int[] b = {basePos[0] + x, basePos[1] + heightLimit - 1, basePos[2] + z};
        BlockPos soilPos = new BlockPos(basePos[0] + x, basePos[1] - 1, basePos[2] + z);
        if (soilPos.getY() < 0) return false;
        IBlockState soil = worldObj.getBlockState(soilPos);
        if (!soil.getBlock().canSustainPlant(soil, worldObj, soilPos, EnumFacing.UP, (IPlantable) Blocks.SAPLING)) return false;
        int var4 = checkBlockLine(a, b);
        if (var4 == -1) return true;
        if (var4 < 6) return false;
        heightLimit = var4;
        return true;
    }

    private boolean touching(int x, int y, int z, Block b) {
        for (EnumFacing f : EnumFacing.values()) if (worldObj.getBlockState(new BlockPos(x, y, z).offset(f)).getBlock() == b) return true;
        return false;
    }

    public boolean generate(World world, Random random, int x, int y, int z, boolean spiders) {
        worldObj = world;
        rand.setSeed(random.nextLong());
        basePos[0] = x;
        basePos[1] = y;
        basePos[2] = z;
        if (heightLimit == 0) heightLimit = heightLimitLimit + rand.nextInt(heightLimitLimit);
        boolean valid = false;
        search:
        for (int a = -1; a < 2; a++) {
            next:
            for (int b = -1; b < 2; b++) {
                for (int i = 0; i < trunkSize; i++)
                    for (int j = 0; j < trunkSize; j++)
                        if (!validTreeLocation(i + a, j + b)) continue next;
                valid = true;
                basePos[0] += a;
                basePos[2] += b;
                break search;
            }
        }
        if (!valid) return false;
        generateLeafNodeList();
        generateLeaves();
        generateLeafNodeBases();
        generateTrunk();
        scaleWidth = 1.66;
        basePos[0] = x;
        basePos[1] = y + height;
        basePos[2] = z;
        generateLeafNodeList();
        generateLeaves();
        generateLeafNodeBases();
        generateTrunk();
        if (spiders && y > 2) {
            BlockPos sp = new BlockPos(x, y - 1, z);
            world.setBlockState(sp, Blocks.MOB_SPAWNER.getDefaultState(), 3);
            TileEntity te = world.getTileEntity(sp);
            if (te instanceof TileEntityMobSpawner spawner) {
                spawner.getSpawnerBaseLogic().setEntityId(new ResourceLocation("cave_spider"));
                for (int a = 0; a < 50; a++) {
                    int xx = x - 7 + random.nextInt(14);
                    int yy = y + random.nextInt(10);
                    int zz = z - 7 + random.nextInt(14);
                    BlockPos w = new BlockPos(xx, yy, zz);
                    if (world.isAirBlock(w) && (touching(xx, yy, zz, ConfigBlocks.blockMagicalLeaves) || touching(xx, yy, zz, ConfigBlocks.blockMagicalLog))) {
                        world.setBlockState(w, Blocks.WEB.getDefaultState(), 3);
                    }
                }
                BlockPos cp = new BlockPos(x, y - 2, z);
                world.setBlockState(cp, Blocks.CHEST.getDefaultState(), 3);
                if (world.getTileEntity(cp) instanceof TileEntityChest chest) chest.setLootTable(LootTableList.CHESTS_SIMPLE_DUNGEON, rand.nextLong());
            }
        }
        return true;
    }

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        return generate(world, rand, x, y, z, rand.nextInt(8) == 0);
    }
}
