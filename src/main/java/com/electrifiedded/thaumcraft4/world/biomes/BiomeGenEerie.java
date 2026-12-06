package com.electrifiedded.thaumcraft4.world.biomes;

import com.electrifiedded.archaiclib.legacy.world.LegacyBiome;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 BiomeGenEerie: never generated, spread around dark/sinister aura nodes (TileNode, stage 4.3). */
public class BiomeGenEerie extends LegacyBiome {
    public BiomeGenEerie() {
        super(new BiomeProperties("Eerie").setTemperature(0.5F).setRainfall(0.5F).setWaterColor(3035999));
        spawnableCreatureList.clear();
        spawnableCreatureList.add(new SpawnListEntry(EntityBat.class, 3, 1, 1));
        spawnableMonsterList.add(new SpawnListEntry(EntityWitch.class, 8, 1, 1));
        spawnableMonsterList.add(new SpawnListEntry(EntityEnderman.class, 4, 1, 1));
        // Brainy zombie (32) + giant (8), Wisp (3), Eldritch Guardian (1) via TC4Biomes.addModSpawns (stage 4.7 / 12)
        decorator.treesPerChunk = 2;
        decorator.flowersPerChunk = 1;
        decorator.grassPerChunk = 2;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getGrassColorAtPos(BlockPos pos) { return getModdedBiomeGrassColor(4212800); }

    @Override
    @SideOnly(Side.CLIENT)
    public int getFoliageColorAtPos(BlockPos pos) { return getModdedBiomeFoliageColor(4215616); }

    @Override
    @SideOnly(Side.CLIENT)
    public int getSkyColorByTemp(float t) { return 2237081; }
}
