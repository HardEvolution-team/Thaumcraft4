package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.archaiclib.legacy.world.LegacyTreeGen;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;

import java.util.Random;

/** TC4 WorldGenBigMagicTree: the 1.7 vanilla big oak (WorldGenBigTree) with a lower, wider crown; used by the magical forest and taint biomes. */
public class WorldGenBigMagicTree extends LegacyTreeGen {
    static final byte[] otherCoordPairs = {2, 0, 0, 1, 2, 1};
    final Random rand = new Random();
    World worldObj;
    final int[] basePos = {0, 0, 0};
    int heightLimit;
    int height;
    double heightAttenuation = 0.6618;
    double branchDensity = 1.0;
    double branchSlope = 0.381;
    double scaleWidth = 1.0;
    double leafDensity = 1.0;
    int trunkSize = 1;
    int heightLimitLimit = 12;
    int leafDistanceLimit = 3;
    int[][] leafNodes;

    public WorldGenBigMagicTree(boolean notify) {
        super(notify);
    }

    private Block blockAt(int x, int y, int z) {
        if (y < 0 || y >= 256) return Blocks.AIR;
        return worldObj.getBlockState(new BlockPos(x, y, z)).getBlock();
    }

    void generateLeafNodeList() {
        height = (int) (heightLimit * heightAttenuation);
        if (height >= heightLimit) height = heightLimit - 1;
        int i = (int) (1.382 + Math.pow(leafDensity * heightLimit / 13.0, 2.0));
        if (i < 1) i = 1;
        int[][] aint = new int[i * heightLimit][4];
        int j = basePos[1] + heightLimit - leafDistanceLimit;
        int k = 1;
        int l = basePos[1] + height;
        int i1 = j - basePos[1];
        aint[0][0] = basePos[0];
        aint[0][1] = j;
        aint[0][2] = basePos[2];
        aint[0][3] = l;
        j--;
        while (i1 >= 0) {
            float f = layerSize(i1);
            if (f >= 0.0F) {
                for (int j1 = 0; j1 < i; j1++) {
                    double d0 = 0.5;
                    double d1 = scaleWidth * f * (rand.nextFloat() + 0.328);
                    double d2 = rand.nextFloat() * 2.0 * Math.PI;
                    int k1 = MathHelper.floor(d1 * Math.sin(d2) + basePos[0] + d0);
                    int l1 = MathHelper.floor(d1 * Math.cos(d2) + basePos[2] + d0);
                    int[] aint1 = {k1, j, l1};
                    int[] aint2 = {k1, j + leafDistanceLimit, l1};
                    if (checkBlockLine(aint1, aint2) == -1) {
                        int[] aint3 = {basePos[0], basePos[1], basePos[2]};
                        double d3 = Math.sqrt(Math.pow(Math.abs(basePos[0] - aint1[0]), 2.0) + Math.pow(Math.abs(basePos[2] - aint1[2]), 2.0));
                        double d4 = d3 * branchSlope;
                        aint3[1] = aint1[1] - d4 > l ? l : (int) (aint1[1] - d4);
                        if (checkBlockLine(aint3, aint1) == -1) {
                            aint[k][0] = k1;
                            aint[k][1] = j;
                            aint[k][2] = l1;
                            aint[k][3] = aint3[1];
                            k++;
                        }
                    }
                }
            }
            j--;
            i1--;
        }
        leafNodes = new int[k][4];
        System.arraycopy(aint, 0, leafNodes, 0, k);
    }

    void genTreeLayer(int x, int y, int z, float radius, byte axis, Block block) {
        int i1 = (int) (radius + 0.618);
        byte b1 = otherCoordPairs[axis];
        byte b2 = otherCoordPairs[axis + 3];
        int[] aint = {x, y, z};
        int[] aint1 = {0, 0, 0};
        aint1[axis] = aint[axis];
        for (int j1 = -i1; j1 <= i1; j1++) {
            aint1[b1] = aint[b1] + j1;
            for (int k1 = -i1; k1 <= i1; k1++) {
                double d0 = Math.pow(Math.abs(j1) + 0.5, 2.0) + Math.pow(Math.abs(k1) + 0.5, 2.0);
                if (d0 > radius * radius) continue;
                aint1[b2] = aint[b2] + k1;
                if (aint1[1] < 0 || aint1[1] >= 256) continue;
                Block l1 = blockAt(aint1[0], aint1[1], aint1[2]);
                if (l1 == Blocks.AIR || l1 == Blocks.LEAVES)
                    setBlockAndNotifyAdequately(worldObj, aint1[0], aint1[1], aint1[2], block, 0);
            }
        }
    }

    float layerSize(int y) {
        if (y < heightLimit * 0.3) return -1.618F;
        float f = heightLimit / 2.0F;
        float f1 = heightLimit / 2.0F - y;
        float f2;
        if (f1 == 0.0F) f2 = f;
        else if (Math.abs(f1) >= f) f2 = 0.0F;
        else f2 = (float) Math.sqrt(Math.pow(Math.abs(f), 2.0) - Math.pow(Math.abs(f1), 2.0));
        return f2 * 0.5F;
    }

    float leafSize(int y) {
        return y >= 0 && y < leafDistanceLimit ? (y != 0 && y != leafDistanceLimit - 1 ? 3.0F : 2.0F) : -1.0F;
    }

    void generateLeafNode(int x, int y, int z) {
        for (int l = y, i1 = y + leafDistanceLimit; l < i1; l++)
            genTreeLayer(x, l, z, leafSize(l - y), (byte) 1, Blocks.LEAVES);
    }

    void placeBlockLine(int[] from, int[] to, Block block) {
        int[] d = {0, 0, 0};
        byte b1 = 0;
        for (byte b0 = 0; b0 < 3; b0++) {
            d[b0] = to[b0] - from[b0];
            if (Math.abs(d[b0]) > Math.abs(d[b1])) b1 = b0;
        }
        if (d[b1] == 0) return;
        byte b2 = otherCoordPairs[b1];
        byte b3 = otherCoordPairs[b1 + 3];
        byte b4 = (byte) (d[b1] > 0 ? 1 : -1);
        double d0 = (double) d[b2] / d[b1];
        double d1 = (double) d[b3] / d[b1];
        int[] p = {0, 0, 0};
        for (int j = 0, k = d[b1] + b4; j != k; j += b4) {
            p[b1] = MathHelper.floor(from[b1] + j + 0.5);
            p[b2] = MathHelper.floor(from[b2] + j * d0 + 0.5);
            p[b3] = MathHelper.floor(from[b3] + j * d1 + 0.5);
            int meta = 0;
            int l = Math.abs(p[0] - from[0]);
            int i1 = Math.abs(p[2] - from[2]);
            int j1 = Math.max(l, i1);
            if (j1 > 0) {
                if (l == j1) meta = 4;
                else if (i1 == j1) meta = 8;
            }
            if (p[1] >= 0 && p[1] < 256) setBlockAndNotifyAdequately(worldObj, p[0], p[1], p[2], block, meta);
        }
    }

    void generateLeaves() {
        for (int[] n : leafNodes) generateLeafNode(n[0], n[1], n[2]);
    }

    boolean leafNodeNeedsBase(int y) {
        return y >= heightLimit * 0.2;
    }

    void generateTrunk() {
        int i = basePos[0], j = basePos[1], k = basePos[1] + height, l = basePos[2];
        int[] a = {i, j, l};
        int[] b = {i, k, l};
        placeBlockLine(a, b, Blocks.LOG);
        if (trunkSize == 2) {
            a[0]++; b[0]++;
            placeBlockLine(a, b, Blocks.LOG);
            a[2]++; b[2]++;
            placeBlockLine(a, b, Blocks.LOG);
            a[0]--; b[0]--;
            placeBlockLine(a, b, Blocks.LOG);
        }
    }

    void generateLeafNodeBases() {
        int[] a = {basePos[0], basePos[1], basePos[2]};
        for (int[] n : leafNodes) {
            int[] b = {n[0], n[1], n[2]};
            a[1] = n[3];
            if (leafNodeNeedsBase(a[1] - basePos[1])) placeBlockLine(a, b, Blocks.LOG);
        }
    }

    int checkBlockLine(int[] from, int[] to) {
        int[] d = {0, 0, 0};
        byte b1 = 0;
        for (byte b0 = 0; b0 < 3; b0++) {
            d[b0] = to[b0] - from[b0];
            if (Math.abs(d[b0]) > Math.abs(d[b1])) b1 = b0;
        }
        if (d[b1] == 0) return -1;
        byte b2 = otherCoordPairs[b1];
        byte b3 = otherCoordPairs[b1 + 3];
        byte b4 = (byte) (d[b1] > 0 ? 1 : -1);
        double d0 = (double) d[b2] / d[b1];
        double d1 = (double) d[b3] / d[b1];
        int[] p = {0, 0, 0};
        int i = 0, j = d[b1] + b4;
        for (; i != j; i += b4) {
            p[b1] = from[b1] + i;
            p[b2] = MathHelper.floor(from[b2] + i * d0);
            p[b3] = MathHelper.floor(from[b3] + i * d1);
            Block k = blockAt(p[0], p[1], p[2]);
            if (k != Blocks.AIR && k != Blocks.LEAVES) break;
        }
        return i == j ? -1 : Math.abs(i);
    }

    boolean validTreeLocation() {
        int[] a = {basePos[0], basePos[1], basePos[2]};
        int[] b = {basePos[0], basePos[1] + heightLimit - 1, basePos[2]};
        BlockPos soilPos = new BlockPos(basePos[0], basePos[1] - 1, basePos[2]);
        IBlockState soil = worldObj.getBlockState(soilPos);
        if (!soil.getBlock().canSustainPlant(soil, worldObj, soilPos, EnumFacing.UP, (IPlantable) Blocks.SAPLING)) return false;
        int j = checkBlockLine(a, b);
        if (j == -1) return true;
        if (j < 6) return false;
        heightLimit = j;
        return true;
    }

    public void setScale(double h, double w, double density) {
        heightLimitLimit = (int) (h * 12.0);
        if (h > 0.5) leafDistanceLimit = 3;
        scaleWidth = w;
        leafDensity = density * 0.8;
    }

    @Override
    public boolean generate(World world, Random random, int x, int y, int z) {
        worldObj = world;
        rand.setSeed(random.nextLong());
        basePos[0] = x;
        basePos[1] = y;
        basePos[2] = z;
        // 1.7 kept heightLimit from the previous call (the biome reuses one instance) - same here
        if (heightLimit == 0) heightLimit = 11 + rand.nextInt(heightLimitLimit);
        if (!validTreeLocation()) return false;
        generateLeafNodeList();
        generateLeaves();
        generateTrunk();
        generateLeafNodeBases();
        return true;
    }
}
