package com.electrifiedded.thaumcraft4.world.biomes;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * TC4 biomes (Config.initBiomes / ThaumcraftWorldGenerator.initialize): registry names thaumcraft4:taint,
 * magical_forest, eerie, eldritch. Magical Forest and Tainted Land join the WARM and COOL overworld lists with the
 * configured weights (0 = not generated); Eerie only spreads from nodes, Eldritch belongs to the Outer Lands.
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class TC4Biomes {
    public static Biome biomeTaint, biomeMagicalForest, biomeEerie, biomeEldritchLands;

    private TC4Biomes() {}

    @SubscribeEvent
    public static void register(RegistryEvent.Register<Biome> e) {
        biomeTaint = reg(e, new BiomeGenTaint(), "taint", Type.MAGICAL, Type.WASTELAND);
        biomeMagicalForest = reg(e, new BiomeGenMagicalForest(), "magical_forest", Type.MAGICAL, Type.FOREST);
        biomeEerie = reg(e, new BiomeGenEerie(), "eerie", Type.MAGICAL, Type.SPOOKY);
        biomeEldritchLands = reg(e, new BiomeGenEldritch(), "eldritch", Type.MAGICAL, Type.SPOOKY, Type.END);
        add(biomeMagicalForest, TC4Config.biomeMagicalForestWeight);
        add(biomeTaint, TC4Config.biomeTaintWeight);
    }

    private static Biome reg(RegistryEvent.Register<Biome> e, Biome b, String name, Type... types) {
        b.setRegistryName(new ResourceLocation(Reference.MOD_ID, name));
        e.getRegistry().register(b);
        BiomeDictionary.addTypes(b, types);
        return b;
    }

    private static void add(Biome b, int weight) {
        if (weight <= 0) return;
        BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(b, weight));
        BiomeManager.addBiome(BiomeManager.BiomeType.COOL, new BiomeManager.BiomeEntry(b, weight));
    }

    /** For the mob stages: TC4 put its mobs straight into the biome spawn lists. */
    public static void addModSpawns(Biome b, EnumCreatureType type, Class<? extends EntityLiving> cls, int weight, int min, int max) {
        if (b != null) b.getSpawnableList(type).add(new Biome.SpawnListEntry(cls, weight, min, max));
    }
}
