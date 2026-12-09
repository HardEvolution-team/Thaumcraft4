package com.electrifiedded.thaumcraft4;

import com.electrifiedded.archaiclib.legacy.sound.LegacyModSounds;
import com.electrifiedded.archaiclib.original.OriginalModAssets;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Thaumcraft 4 Legacy - reimplementation of Thaumcraft 4.2.3.5 (Azanor, 1.7.10) for 1.12.2.
 * Own modid/domain/package so it can be installed together with Thaumcraft 6 (modid "thaumcraft").
 * No original asset is shipped: they are served from the original jar in archaic_originals/,
 * its "thaumcraft" domain remapped to "thaumcraft4" (and hidden, so it never clashes with TC6).
 */
@Mod(modid = Reference.MOD_ID, name = Reference.MOD_NAME, version = Reference.VERSION,
        dependencies = "required-after:archaiclib@[1.62.0,);required-after:baubles;after:jei")
public class Thaumcraft4 {
    public static final String ORIGINAL_MOD_ID = "thaumcraft";
    public static final String ORIGINAL_NAME = "Thaumcraft-1.7.10-4.2.3.5.jar - Thaumcraft 4.2.3.5 for 1.7.10 (by Azanor)";
    public static final String ORIGINAL_URL = "https://www.curseforge.com/minecraft/mc-mods/thaumcraft/files/2227552";
    public static final Logger LOG = LogManager.getLogger(Reference.MOD_ID);

    @Mod.Instance(Reference.MOD_ID)
    public static Thaumcraft4 instance;

    public Thaumcraft4() {
        OriginalModAssets.mapDomain(Reference.MOD_ID, ORIGINAL_MOD_ID);
        OriginalModAssets.require(Reference.MOD_ID, ORIGINAL_MOD_ID, ORIGINAL_NAME, ORIGINAL_URL, ORIGINAL_MOD_ID);
        // the 1.7 sounds.json has unqualified names (1.12 would look in minecraft:); we ship a converted copy (tools/convsounds.py)
        OriginalModAssets.hide(Reference.MOD_ID, "sounds.json");
        LegacyModSounds.autoRegister(Reference.MOD_ID);
    }

    @EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        com.electrifiedded.thaumcraft4.research.KnowledgeCap.register();
        com.electrifiedded.thaumcraft4.network.TC4Network.init();
        net.minecraftforge.fml.common.network.NetworkRegistry.INSTANCE.registerGuiHandler(this, new TC4GuiHandler());
        TC4Config.load(new java.io.File(e.getModConfigurationDirectory(), Reference.MOD_ID + ".cfg"));
        com.electrifiedded.thaumcraft4.config.ConfigBlocks.init();
        com.electrifiedded.thaumcraft4.config.ConfigItems.init();
        com.electrifiedded.thaumcraft4.config.ConfigEntities.init();
        com.electrifiedded.thaumcraft4.entities.golems.EntityTravelingTrunk.Follow.register();
        if (e.getSide().isClient()) com.electrifiedded.thaumcraft4.client.ClientInit.preInit();
    }

    @EventHandler
    public void init(FMLInitializationEvent e) {
        com.electrifiedded.thaumcraft4.world.biomes.BiomeHandler.registerDefaults();
        com.electrifiedded.thaumcraft4.world.dim.OuterLands.init();
        net.minecraftforge.fml.common.registry.GameRegistry.registerWorldGenerator(com.electrifiedded.thaumcraft4.world.ThaumcraftWorldGenerator.INSTANCE, 0);
        com.electrifiedded.thaumcraft4.config.ConfigItems.registerOres();
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent e) {
        long t = System.nanoTime();
        com.electrifiedded.thaumcraft4.crafting.AspectGenerator.install();
        com.electrifiedded.thaumcraft4.crafting.AspectGenerator.addOwnEnchantments();
        com.electrifiedded.thaumcraft4.config.ConfigItems.postInit();
        com.electrifiedded.thaumcraft4.util.SpecialMining.init();
        com.electrifiedded.thaumcraft4.config.ConfigAspects.init();
        com.electrifiedded.thaumcraft4.config.ConfigRecipes.init();
        // TC4 ConfigRecipes l.1777/3623: robe + void robe dyeing (special IRecipe, not in the generated file)
        com.electrifiedded.archaiclib.legacy.registry.LegacyRecipes.addRecipe(new com.electrifiedded.thaumcraft4.crafting.RecipesRobeArmorDyes().setRegistryName(new net.minecraft.util.ResourceLocation("thaumcraft4", "robearmordye")));
        com.electrifiedded.thaumcraft4.config.ConfigResearch.init();
        com.electrifiedded.thaumcraft4.items.wands.WandTriggers.register();
        com.electrifiedded.thaumcraft4.compat.TC4Jei.register();
        com.electrifiedded.thaumcraft4.research.ResearchClues.install();
        com.electrifiedded.thaumcraft4.world.TC4Loot.init();
        com.electrifiedded.thaumcraft4.world.TC4Spawns.init();
        LOG.info("Registered aspects of {} objects and {} entity tags in {} ms",
                com.electrifiedded.thaumcraft4.api.ThaumcraftApi.objectTags.size(),
                com.electrifiedded.thaumcraft4.api.ThaumcraftApi.scanEntities.size(), (System.nanoTime() - t) / 1000000);
    }

    @EventHandler
    public void serverStarting(FMLServerStartingEvent e) {
        e.registerServerCommand(new com.electrifiedded.thaumcraft4.command.CommandAspects());
        e.registerServerCommand(new com.electrifiedded.thaumcraft4.command.CommandResearch());
        e.registerServerCommand(new com.electrifiedded.thaumcraft4.command.CommandGen());
    }
}
