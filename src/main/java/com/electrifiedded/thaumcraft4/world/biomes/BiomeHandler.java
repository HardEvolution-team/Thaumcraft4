package com.electrifiedded.thaumcraft4.world.biomes;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** TC4 BiomeHandler: per BiomeDictionary type aura level, aspect tag and greatwood chance. */
public final class BiomeHandler {
    private BiomeHandler() {}

    public static final HashMap<Type, List<Object>> biomeInfo = new HashMap<>();

    public static void registerBiomeInfo(Type type, int auraLevel, Aspect tag, boolean greatwood, float greatwoodchance) {
        biomeInfo.put(type, Arrays.asList(auraLevel, tag, greatwood, greatwoodchance));
    }

    /** TC4 Config.registerBiomes table. */
    public static void registerDefaults() {
        registerBiomeInfo(Type.WATER, 100, Aspect.WATER, false, 0.0F);
        registerBiomeInfo(Type.OCEAN, 120, Aspect.WATER, false, 0.0F);
        registerBiomeInfo(Type.RIVER, 100, Aspect.WATER, false, 0.0F);
        registerBiomeInfo(Type.WET, 80, Aspect.WATER, false, 0.0F);
        registerBiomeInfo(Type.HOT, 100, Aspect.FIRE, false, 0.0F);
        registerBiomeInfo(Type.DRY, 80, Aspect.ENTROPY, false, 0.0F);
        registerBiomeInfo(Type.NETHER, 120, Aspect.FIRE, false, 0.0F);
        registerBiomeInfo(Type.MESA, 80, Aspect.FIRE, false, 0.0F);
        registerBiomeInfo(Type.DENSE, 100, Aspect.ORDER, false, 0.0F);
        registerBiomeInfo(Type.SNOWY, 80, Aspect.ORDER, false, 0.0F);
        registerBiomeInfo(Type.COLD, 80, Aspect.ORDER, false, 0.0F);
        registerBiomeInfo(Type.MUSHROOM, 140, Aspect.ORDER, false, 0.0F);
        registerBiomeInfo(Type.CONIFEROUS, 100, Aspect.EARTH, true, 0.2F);
        registerBiomeInfo(Type.FOREST, 120, Aspect.EARTH, true, 1.0F);
        registerBiomeInfo(Type.SANDY, 80, Aspect.EARTH, false, 0.0F);
        registerBiomeInfo(Type.BEACH, 80, Aspect.EARTH, false, 0.0F);
        registerBiomeInfo(Type.SAVANNA, 80, Aspect.AIR, true, 0.2F);
        registerBiomeInfo(Type.MOUNTAIN, 100, Aspect.AIR, false, 0.0F);
        registerBiomeInfo(Type.HILLS, 120, Aspect.AIR, false, 0.0F);
        registerBiomeInfo(Type.PLAINS, 80, Aspect.AIR, true, 0.2F);
        registerBiomeInfo(Type.SPARSE, 80, Aspect.ENTROPY, false, 0.0F);
        registerBiomeInfo(Type.SWAMP, 120, Aspect.ENTROPY, true, 0.2F);
        registerBiomeInfo(Type.WASTELAND, 80, Aspect.ENTROPY, false, 0.0F);
        registerBiomeInfo(Type.JUNGLE, 100, Aspect.PLANT, false, 0.0F);
        registerBiomeInfo(Type.LUSH, 100, Aspect.PLANT, true, 0.5F);
        registerBiomeInfo(Type.MAGICAL, 100, null, true, 1.0F);
        registerBiomeInfo(Type.END, 80, Aspect.VOID, false, 0.0F);
        registerBiomeInfo(Type.SPOOKY, 80, Aspect.SOUL, false, 0.0F);
        registerBiomeInfo(Type.DEAD, 50, Aspect.DEATH, false, 0.0F);
        // 1.7 FROZEN (100, ORDER) is SNOWY in 1.12; DESERT (100, FIRE) is HOT+DRY+SANDY
    }

    private static Type[] types(Biome biome) {
        Set<Type> t = biome == null ? Set.of() : BiomeDictionary.getTypes(biome);
        return t.toArray(new Type[0]);
    }

    public static int getBiomeAura(Biome biome) {
        int average = 0, count = 0;
        for (Type type : types(biome)) {
            List<Object> info = biomeInfo.get(type);
            if (info == null) return 100; // TC4: an unknown type threw -> 100
            average += (Integer) info.get(0);
            count++;
        }
        return count == 0 ? 100 : average / count;
    }

    public static Aspect getRandomBiomeTag(Biome biome, Random random) {
        Type[] types = types(biome);
        if (types.length == 0) return null;
        List<Object> info = biomeInfo.get(types[random.nextInt(types.length)]);
        return info == null ? null : (Aspect) info.get(1);
    }

    public static float getBiomeSupportsGreatwood(Biome biome) {
        for (Type type : types(biome)) {
            List<Object> info = biomeInfo.get(type);
            if (info != null && (Boolean) info.get(2)) return (Float) info.get(3);
        }
        return 0.0F;
    }
}
