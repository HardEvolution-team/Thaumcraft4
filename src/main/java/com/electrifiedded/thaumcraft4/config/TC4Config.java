package com.electrifiedded.thaumcraft4.config;

import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Options of the original thaumcraft.cfg (4.2.3.5), same categories and keys, in config/thaumcraft4.cfg so it
 * never touches Thaumcraft 6's file. Block/item/biome/enchantment/villager IDs are gone (1.12 registries).
 * The "C*" copies of the original are the server values synced to clients - see the player data sync (stage 2.4).
 */
public final class TC4Config {
    private TC4Config() {}

    public static Configuration config;

    // Biomes
    public static int biomeTaintWeight = 2;
    public static int biomeMagicalForestWeight = 5;
    public static int dimensionOuterId = -42;

    // World_Generation
    public static boolean genAura = true, genStructure = true, genCinnibar = true, genAmber = true,
            genInfusedStone = true, genTrees = true, genTaint = true;
    // World_Regeneration
    public static String regenKey = "DEFAULT";
    public static boolean regenAura, regenStructure, regenCinnibar, regenAmber, regenInfusedStone, regenTrees, regenTaint;

    // Research
    public static int researchDifficulty = 0, CresearchDifficulty = 0;
    public static int aspectTotalCap = 100, CaspectTotalCap = 100;

    // Monster_Spawning
    public static boolean spawnAngryZombie = true, spawnFireBat = true, spawnWisp = true, spawnTaintacle = true,
            spawnTaintSpore = true, spawnPech = true, spawnElder = true, championMobs = true;

    // general
    public static boolean allowMirrors = true, CallowMirrors = true;
    public static boolean colorBlind = false, shaders = true, crooked = true;
    public static boolean hardNode = true, ChardNode = true;
    public static boolean wuss = false, Cwuss = false;
    public static boolean dialBottom = false;
    public static int golemDelay = 5, golemIgnoreDelay = 10000, golemLinkQuality = 16;
    public static int notificationDelay = 5000, notificationMax = 15;
    public static int nodeRarity = 36, specialNodeRarity = 18;
    public static boolean showTags = false;
    public static boolean allowCheatSheet = false, CallowCheatSheet = false;
    public static boolean wardedStone = true, CwardedStone = true;
    public static boolean golemChestInteract = true;
    /** registry names, resolved when the portable hole focus is ported */
    public static final List<String> portableHoleBlacklist = new ArrayList<>();
    public static boolean blueBiome = false, taintFromFlux = true, glowyTaint = true;
    public static int taintSpreadRate = 200;

    // Runic_Shielding
    public static int shieldRecharge = 2000, shieldWait = 80, shieldCost = 50;

    public static void load(File file) {
        Configuration c = config = new Configuration(file);
        c.load();
        String B = "Biomes", W = "World_Generation", R = "World_Regeneration", RS = "Research", M = "Monster_Spawning",
                G = Configuration.CATEGORY_GENERAL, S = "Runic_Shielding";

        biomeTaintWeight = c.getInt("taint_biome_weight", B, 2, 0, 1000, "higher values increases number of taint biomes. If you are using biome addon mods you probably want to increase this weight quite a bit");
        biomeMagicalForestWeight = c.getInt("magical_forest_biome_weight", B, 5, 0, 1000, "higher values increases number of magical forest biomes. If you are using biome addon mods you probably want to increase this weight quite a bit");
        dimensionOuterId = c.get(B, "outer_lands_dim", -42, "Outer Lands dimension id").getInt();

        genAura = c.getBoolean("generate_aura_nodes", W, true, "");
        genStructure = c.getBoolean("generate_structures", W, true, "");
        genCinnibar = c.getBoolean("generate_cinnibar_ore", W, true, "");
        genAmber = c.getBoolean("generate_amber_ore", W, true, "");
        genInfusedStone = c.getBoolean("generate_infused_stone", W, true, "");
        genTrees = c.getBoolean("generate_trees", W, true, "");
        genTaint = c.getBoolean("generate_taint", W, true, "Can taint biomes generate at worldgen");

        regenKey = c.getString("regen_key", R, "DEFAULT", "This key is used to keep track of which chunk have been generated/regenerated. Changing it will cause the regeneration code to run again, so only change it if you want it to happen. Useful to regen only one world feature at a time.");
        regenAura = c.getBoolean("aura_nodes", R, false, "");
        regenStructure = c.getBoolean("structures", R, false, "");
        regenCinnibar = c.getBoolean("cinnibar_ore", R, false, "");
        regenAmber = c.getBoolean("amber_ore", R, false, "");
        regenInfusedStone = c.getBoolean("infused_stone", R, false, "");
        regenTrees = c.getBoolean("trees", R, false, "");
        regenTaint = c.getBoolean("taint", R, false, "");

        CresearchDifficulty = researchDifficulty = c.getInt("research_difficulty", RS, 0, -1, 1, "0 = normal, -1 = easy (all research items are directly purchased with RP), 1 = Hard (all research items need to be solved via the research table)");
        CaspectTotalCap = aspectTotalCap = c.getInt("aspect_total_cap", RS, 100, 1, Integer.MAX_VALUE, "The total amount of RP you can have in your pool per aspect before the scanning soft cap kicks in.");

        spawnAngryZombie = c.getBoolean("spawn_angry_zombies", M, true, "");
        spawnFireBat = c.getBoolean("spawn_fire_bats", M, true, "");
        spawnWisp = c.getBoolean("spawn_wisps", M, true, "");
        spawnTaintacle = c.getBoolean("spawn_taintacles", M, true, "");
        spawnTaintSpore = c.getBoolean("spawn_taint_spores", M, true, "");
        spawnPech = c.getBoolean("spawn_pechs", M, true, "");
        spawnElder = c.getBoolean("spawn_eldercreatures", M, true, "");
        championMobs = c.getBoolean("champion_mobs", M, true, "Setting this to false will disable spawning champion mobs. Even when false they will still have a greatly reduced chance of spawning in certain dangerous places.");

        CallowMirrors = allowMirrors = c.getBoolean("allow_mirrors", G, true, "Setting this to false will disable arcane mirror research and crafting recipes.");
        colorBlind = c.getBoolean("color_blind", G, false, "Setting this to true will make certain colors higher contrast or darker to prevent them from being 'invisible' to color blind people.");
        shaders = c.getBoolean("shaders", G, true, "This setting will disable certain thaumcraft shaders for those who experience FPS drops.");
        crooked = c.getBoolean("crooked", G, true, "Hate crooked labels, kittens, puppies and all things awesome? If yes, set this to false.");
        ChardNode = hardNode = c.getBoolean("hard_mode_nodes", G, true, "Negative nodes like hungry, tainted or dark nodes will have additional, much nastier, effects.");
        Cwuss = wuss = c.getBoolean("wuss_mode", G, false, "Setting this to true disables Warp and similar mechanics. You wuss.");
        dialBottom = c.getBoolean("wand_dial_bottom", G, false, "Set to true to have the wand dial display in the bottom left instead of the top left.");
        golemDelay = c.getInt("golem_delay", G, 5, 1, 1000, "How many ticks a golem waits between checking for tasks. Setting it higher will save server ticks, but will make the golems slower to react.");
        golemIgnoreDelay = c.getInt("golem_ignore_delay", G, 10000, 1000, Integer.MAX_VALUE, "How many milliseconds a golem will ignore an item after it has failed to find a destination or use for it. Min value 1000");
        golemLinkQuality = c.getInt("golem_link_quality", G, 16, 0, 64, "The fx quality of the line connecting golems to marked blocks. Setting this below 4 deactives the effect entirely.");
        notificationDelay = c.getInt("notification_delay", G, 5000, 0, Integer.MAX_VALUE, "Determines how fast notifications scroll downwards.");
        notificationMax = c.getInt("notification_max", G, 15, 0, 1000, "The maximum amount of notifications that are displayed onscreen.");
        nodeRarity = c.getInt("node_rarity", G, 36, 1, Integer.MAX_VALUE, "How rare nodes are in the world. The number means there will be (on average) one node per N chunks.");
        specialNodeRarity = c.getInt("special_node_rarity", G, 18, 1, Integer.MAX_VALUE, "The chance of a node being special (pure, dark, unstable, etc.). The number means roughly 1 in N nodes will be special, so setting the number to 5 will mean 1 in 5 nodes may be special.");
        showTags = c.getBoolean("display_aspects", G, false, "");
        CallowCheatSheet = allowCheatSheet = c.getBoolean("allow_cheat_sheet", G, false, "");
        CwardedStone = wardedStone = c.getBoolean("allow_warded_stone", G, true, "");
        golemChestInteract = c.getBoolean("golem_chest_interact", G, true, "");
        portableHoleBlacklist.clear();
        for (String s : c.getString("portablehole_blacklist", G, "minecraft:iron_door", "This is a comma-delimited list of any block names the portable hole is not allowed to pass through.").split(","))
            if (!s.trim().isEmpty()) portableHoleBlacklist.add(s.trim());
        blueBiome = c.getBoolean("blue_magical_forest", G, false, "");
        taintFromFlux = c.getBoolean("biome_taint_from_flux", G, true, "Can Taint be caused by flux effects.");
        taintSpreadRate = c.getInt("biome_taint_spread", G, 200, 0, Integer.MAX_VALUE, "The chance per block update (1 in n) of the Taint biome spreading. Setting it to 0 prevents the spread of Taint biomes.");
        glowyTaint = c.getBoolean("glowing_taint", G, true, "Setting this to false will remove the glowing purple nodules from taint fibres. This might prevent crashes some people experience and improve performance.");

        shieldRecharge = c.getInt("runic_recharge_speed", S, 2000, 500, Integer.MAX_VALUE, "How many milliseconds pass between runic shielding recharge ticks. Lower values equals faster recharge. Minimum of 500.");
        shieldWait = c.getInt("runic_recharge_delay", S, 80, 0, Integer.MAX_VALUE, "How many game ticks pass after a shield has been reduced to zero before it can start recharging again. Minimum of 0.");
        shieldCost = c.getInt("runic_cost", S, 50, 0, Integer.MAX_VALUE, "How much aer and terra centi-vis (0.01 vis) it costs to reacharge a single unit of shielding. Minimum of 0.");

        if (c.hasChanged()) c.save();
    }
}
