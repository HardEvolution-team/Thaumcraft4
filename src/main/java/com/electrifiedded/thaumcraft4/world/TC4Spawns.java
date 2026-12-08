package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.monster.*;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;

import java.util.Calendar;

/** TC4 ConfigEntities.initEntitySpawns + the per-biome mob lists of TC4's own biomes (stage 4.7). Call in postInit. */
public final class TC4Spawns {
    private TC4Spawns() {}

    public static void init() {
        EnumCreatureType m = EnumCreatureType.MONSTER;
        for (Biome b : Biome.REGISTRY) {
            if (b == null) continue;
            if (TC4Config.spawnAngryZombie && !b.getSpawnableList(m).isEmpty() && !own(b))
                TC4Biomes.addModSpawns(b, m, EntityBrainyZombie.class, 10, 1, 1);
        }
        if (TC4Config.spawnPech)
            for (Biome b : BiomeDictionary.getBiomes(BiomeDictionary.Type.MAGICAL))
                if (!b.getSpawnableList(m).isEmpty()) TC4Biomes.addModSpawns(b, m, EntityPech.class, 10, 1, 1);
        if (TC4Config.spawnFireBat) {
            for (Biome b : BiomeDictionary.getBiomes(BiomeDictionary.Type.NETHER)) TC4Biomes.addModSpawns(b, m, EntityFireBat.class, 10, 1, 2);
            Calendar c = Calendar.getInstance();
            if (c.get(Calendar.MONTH) == Calendar.OCTOBER && c.get(Calendar.DAY_OF_MONTH) == 31)
                for (Biome b : Biome.REGISTRY) if (b != null && !b.getSpawnableList(m).isEmpty()) TC4Biomes.addModSpawns(b, m, EntityFireBat.class, 5, 1, 2);
        }
        if (TC4Config.spawnWisp)
            for (Biome b : BiomeDictionary.getBiomes(BiomeDictionary.Type.NETHER)) TC4Biomes.addModSpawns(b, m, EntityWisp.class, 5, 1, 1);

        // own biomes (their constructors left these out until the mobs existed)
        if (TC4Config.spawnTaintacle) TC4Biomes.addModSpawns(TC4Biomes.biomeTaint, m, EntityTaintacle.class, 1, 1, 1);
        if (TC4Config.spawnPech) TC4Biomes.addModSpawns(TC4Biomes.biomeMagicalForest, m, EntityPech.class, 10, 1, 2);
        if (TC4Config.spawnWisp) {
            TC4Biomes.addModSpawns(TC4Biomes.biomeMagicalForest, m, EntityWisp.class, 10, 1, 2);
            TC4Biomes.addModSpawns(TC4Biomes.biomeEerie, m, EntityWisp.class, 3, 1, 1);
        }
        TC4Biomes.addModSpawns(TC4Biomes.biomeEerie, m, EntityBrainyZombie.class, 32, 1, 1);
        TC4Biomes.addModSpawns(TC4Biomes.biomeEerie, m, EntityGiantBrainyZombie.class, 8, 1, 1);
        if (TC4Config.spawnElder) {
            TC4Biomes.addModSpawns(TC4Biomes.biomeEerie, m, EntityEldritchGuardian.class, 1, 1, 1);
            TC4Biomes.addModSpawns(TC4Biomes.biomeEldritchLands, m, EntityEldritchGuardian.class, 1, 1, 1);
        }
        TC4Biomes.addModSpawns(TC4Biomes.biomeEldritchLands, m, EntityInhabitedZombie.class, 1, 1, 1);
    }

    private static boolean own(Biome b) {
        return b == TC4Biomes.biomeTaint || b == TC4Biomes.biomeEerie || b == TC4Biomes.biomeEldritchLands || b == TC4Biomes.biomeMagicalForest;
    }
}
