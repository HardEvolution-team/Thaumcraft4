package com.electrifiedded.thaumcraft4.world.biomes;

import com.electrifiedded.archaiclib.legacy.world.LegacyBiome;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** TC4 BiomeGenEldritch: the only biome of the Outer Lands dimension (stage 13.4); no decoration, no rain, black sky. */
public class BiomeGenEldritch extends LegacyBiome {
    public BiomeGenEldritch() {
        super(new BiomeProperties("Eldritch").setRainDisabled());
        spawnableMonsterList.clear();
        spawnableCreatureList.clear();
        spawnableWaterCreatureList.clear();
        spawnableCaveCreatureList.clear();
        // Inhabited zombie (1) + Eldritch Guardian (1) via TC4Biomes.addModSpawns (stage 12/13)
        topBlock = Blocks.DIRT.getDefaultState();
        fillerBlock = Blocks.DIRT.getDefaultState();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getSkyColorByTemp(float t) { return 0; }

    @Override
    public void decorate(World world, Random random, int x, int z) {}
}
