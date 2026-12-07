package com.electrifiedded.thaumcraft4.world.biomes;

import com.electrifiedded.archaiclib.legacy.world.LegacyBiome;
import com.electrifiedded.thaumcraft4.world.WorldGenBigMagicTree;
import com.electrifiedded.thaumcraft4.world.WorldUtils;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBlockBlob;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/**
 * TC4 BiomeGenTaint "Tainted Land": no animals, taint blobs and fibrous taint on the surface, the biome claims the
 * columns it decorates.
 */
public class BiomeGenTaint extends LegacyBiome {
    protected final WorldGenBigMagicTree bigTree = new WorldGenBigMagicTree(false);

    public BiomeGenTaint() {
        super(new BiomeProperties("Tainted Land").setWaterColor(13373832));
        decorator.treesPerChunk = 2;
        decorator.flowersPerChunk = -999;
        decorator.grassPerChunk = 2;
        decorator.reedsPerChunk = -999;
        spawnableCreatureList.clear();
        spawnableMonsterList.clear();
        spawnableWaterCreatureList.clear();
        // Taintacle (1,1,1) is added with the mob (stage 4.7 / 12) via TC4Biomes.addModSpawns
    }

    @Override
    public void decorate(World world, Random random, int x, int z) {
        super.decorate(world, random, x, z);
        decorateSpecial(world, random, x, z);
    }

    @Override
    public WorldGenAbstractTree getTreeFeature17(Random r) {
        return r.nextInt(8) == 0 ? bigTree : super.getTreeFeature17(r);
    }

    public void decorateSpecial(World world, Random random, int x, int z) {
        int k = random.nextInt(3);
        for (int l = 0; l < k; l++) {
            int i1 = x + random.nextInt(16) + 8, j1 = z + random.nextInt(16) + 8;
            new WorldGenBlockBlob(com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockTaint, 0).generate(world, random, new BlockPos(i1, world.getHeight(i1, j1), j1));
        }
        for (int a = 0; a < 10; a++) {
            int xx = x + random.nextInt(16), zz = z + random.nextInt(16);
            int yy = world.getHeight(xx, zz) - 1;
            BlockPos p = new BlockPos(xx, yy, zz);
            Block l1 = world.getBlockState(p).getBlock();
            IBlockState fibres = com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockTaintFibres, 0);
            if (l1 == Blocks.AIR) continue;
            if (l1 == Blocks.GRASS) world.setBlockState(p.up(), fibres, 2);
            else if (l1.isReplaceable(world, p) && world.getBlockState(p.down()).getBlock() == Blocks.GRASS) world.setBlockState(p, fibres, 2);
        }
        for (int a = 0; a < 8; a++) {
            int xx = x + random.nextInt(16), zz = z + random.nextInt(16);
            int yy = WorldUtils.getFirstUncoveredBlockHeight(world, xx, zz) + 1;
            BlockPos p = new BlockPos(xx, yy, zz);
            if (world.getBiome(p) != this) WorldUtils.setBiomeAt(world, xx, zz, TC4Biomes.biomeTaint);
            if (world.isAirBlock(p) && WorldUtils.isAdjacentToSolidBlock(world, xx, yy, zz)) world.setBlockState(p, com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockTaintFibres, 0), 2);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getGrassColorAtPos(BlockPos pos) { return getModdedBiomeGrassColor(7160201); }

    @Override
    @SideOnly(Side.CLIENT)
    public int getFoliageColorAtPos(BlockPos pos) { return getModdedBiomeFoliageColor(8154503); }

    @Override
    @SideOnly(Side.CLIENT)
    public int getSkyColorByTemp(float t) { return 8144127; }
}
