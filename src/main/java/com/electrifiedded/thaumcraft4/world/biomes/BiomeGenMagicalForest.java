package com.electrifiedded.thaumcraft4.world.biomes;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.legacy.world.LegacyBiome;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.world.WorldGenBigMagicTree;
import com.electrifiedded.thaumcraft4.world.WorldGenGreatwoodTrees;
import com.electrifiedded.thaumcraft4.world.WorldGenManaPods;
import com.electrifiedded.thaumcraft4.world.WorldGenSilverwoodTrees;
import com.electrifiedded.thaumcraft4.world.WorldUtils;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenBlockBlob;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** TC4 BiomeGenMagicalForest: big magic oaks, greatwood/silverwood, red flowers, mossy blobs, big mushrooms, mana pods, vishrooms by logs. */
public class BiomeGenMagicalForest extends LegacyBiome {
    protected final WorldGenBigMagicTree bigTree = new WorldGenBigMagicTree(false);
    private static final WorldGenBlockBlob blobs = new WorldGenBlockBlob(Blocks.MOSSY_COBBLESTONE, 0);
    private static final BlockFlower.EnumFlowerType[] RED = BlockFlower.EnumFlowerType.getTypes(BlockFlower.EnumFlowerColor.RED);

    public BiomeGenMagicalForest() {
        super(new BiomeProperties("Magical Forest").setTemperature(0.7F).setRainfall(0.6F)
                .setBaseHeight(0.2F).setHeightVariation(0.2F).setWaterColor(30702));
        spawnableCreatureList.add(new SpawnListEntry(EntityWolf.class, 2, 1, 3));
        spawnableCreatureList.add(new SpawnListEntry(EntityHorse.class, 2, 1, 3));
        spawnableMonsterList.add(new SpawnListEntry(EntityWitch.class, 3, 1, 1));
        spawnableMonsterList.add(new SpawnListEntry(EntityEnderman.class, 3, 1, 1));
        // Pech (10,1,2) and Wisp (10,1,2) are added with the mobs (stage 4.7 / 12) via TC4Biomes.addModSpawns
        decorator.treesPerChunk = 2;
        decorator.flowersPerChunk = 10;
        decorator.grassPerChunk = 12;
        decorator.waterlilyPerChunk = 6;
        decorator.mushroomsPerChunk = 6;
        flowers.clear();
        for (BlockFlower.EnumFlowerType t : RED) addFlower(Blocks.RED_FLOWER.getDefaultState().withProperty(Blocks.RED_FLOWER.getTypeProperty(), t), 10);
    }

    @Override
    public WorldGenAbstractTree getTreeFeature17(Random r) {
        return r.nextInt(14) == 0 ? new WorldGenSilverwoodTrees(false, 8, 5)
                : (r.nextInt(10) == 0 ? new WorldGenGreatwoodTrees(false) : bigTree);
    }

    @Override
    public WorldGenerator getRandomWorldGenForGrass(Random r) {
        return new WorldGenTallGrass(r.nextInt(4) == 0 ? BlockTallGrass.EnumType.FERN : BlockTallGrass.EnumType.GRASS);
    }

    /** 1.7 decorator picked from the flower list (all red flowers); 1.12 vanilla would pick dandelion/poppy. */
    @Override
    public BlockFlower.EnumFlowerType pickRandomFlower(Random r, BlockPos pos) {
        return RED[r.nextInt(RED.length)];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getGrassColorAtPos(BlockPos pos) {
        return getModdedBiomeGrassColor(TC4Config.blueBiome ? 6728396 : 5635969);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getFoliageColorAtPos(BlockPos pos) {
        return getModdedBiomeFoliageColor(TC4Config.blueBiome ? 7851246 : 6750149);
    }

    @Override
    public void decorate(World world, Random random, int x, int z) {
        int k = random.nextInt(3);
        for (int l = 0; l < k; l++) {
            int i1 = x + random.nextInt(16) + 8, j1 = z + random.nextInt(16) + 8;
            blobs.generate(world, random, new BlockPos(i1, world.getHeight(i1, j1), j1));
        }
        for (int a = 0; a < 4; a++)
            for (int b = 0; b < 4; b++) {
                int i1 = x + a * 4 + 1 + 8 + random.nextInt(3), j1 = z + b * 4 + 1 + 8 + random.nextInt(3);
                int k1 = world.getHeight(i1, j1);
                if (random.nextInt(40) == 0) new WorldGenBigMushroom().generate(world, random, new BlockPos(i1, k1, j1));
            }
        super.decorate(world, random, x, z);
        WorldGenManaPods pods = new WorldGenManaPods();
        for (int a = 0; a < 10; a++)
            pods.generate(world, random, new BlockPos(x + random.nextInt(16) + 8, 64, z + random.nextInt(16) + 8));
        for (int a = 0; a < 8; a++) {
            int xx = x + random.nextInt(16), zz = z + random.nextInt(16);
            int yy = world.getHeight(xx, zz);
            while (yy > 50 && world.getBlockState(new BlockPos(xx, yy, zz)).getBlock() != Blocks.GRASS) yy--;
            BlockPos g = new BlockPos(xx, yy, zz), up = g.up();
            if (world.getBlockState(g).getBlock() == Blocks.GRASS
                    && world.getBlockState(up).getBlock().isReplaceable(world, up)
                    && isBlockAdjacentToWood(world, xx, yy + 1, zz)) {
                IBlockState vishroom = LegacyMetaBlock.state(ConfigBlocks.blockCustomPlant, 5);
                world.setBlockState(up, vishroom, 2);
            }
        }
    }

    private static boolean isBlockAdjacentToWood(World world, int x, int y, int z) {
        for (int xx = -1; xx <= 1; xx++)
            for (int yy = -1; yy <= 1; yy++)
                for (int zz = -1; zz <= 1; zz++)
                    if ((xx != 0 || yy != 0 || zz != 0) && WorldUtils.isWoodLog(world, x + xx, y + yy, z + zz)) return true;
        return false;
    }
}
