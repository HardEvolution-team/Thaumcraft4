package com.electrifiedded.thaumcraft4.config;

import com.electrifiedded.archaiclib.legacy.registry.LegacyGameRegistry;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.blocks.*;
import com.electrifiedded.thaumcraft4.tiles.TileOwned;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemSlab;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** TC4 ConfigBlocks: same field and registry names (lower-cased by 1.12), registered in preInit. */
public class ConfigBlocks {
    public static Block blockCustomOre;
    public static Block blockCosmeticOpaque;
    public static Block blockCosmeticSolid;
    public static Block blockStairsArcaneStone;
    public static Block blockStairsEldritch;
    public static Block blockSlabStone;
    public static Block blockDoubleSlabStone;
    public static Block blockMagicalLog;
    public static Block blockMagicalLeaves;
    public static Block blockCustomPlant;
    public static Block blockWoodenDevice;
    public static Block blockAlchemyFurnace;
    public static Block blockArcaneFurnace;
    public static Block blockStairsGreatwood;
    public static Block blockStairsSilverwood;
    public static Block blockSlabWood;
    public static Block blockDoubleSlabWood;
    public static Block blockManaPod;
    public static Block blockCandle;
    public static Block blockAiry;
    public static Block blockCrystal;
    public static Block blockEldritch, blockEldritchPortal, blockEldritchNothing;
    public static Block blockLootUrn;
    public static Block blockLootCrate;
    public static net.minecraftforge.fluids.Fluid FLUXGOO, FLUXGAS, FLUIDPURE, FLUIDDEATH;
    public static Block blockFluxGoo;
    public static Block blockFluxGas;
    public static Block blockFluidPure;
    public static Block blockFluidDeath;
    public static Block blockTaint;
    public static Block blockTaintFibres;
    public static Block blockTable;
    public static Block blockMetalDevice;
    public static Block blockStoneDevice;
    public static Block blockJar;
    public static Block blockTube;
    public static Block blockEssentiaReservoir;

    public static void init() {
        blockCustomOre = new BlockCustomOre().setTranslationKey("blockCustomOre");
        LegacyGameRegistry.registerBlock(blockCustomOre, BlockCustomOreItem.class, "blockCustomOre");
        blockCustomOre.setHarvestLevel("pickaxe", 2, com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(blockCustomOre, 0));
        blockCustomOre.setHarvestLevel("pickaxe", 2, com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(blockCustomOre, 7));

        blockCosmeticOpaque = new BlockCosmeticOpaque().setTranslationKey("blockCosmeticOpaque");
        LegacyGameRegistry.registerBlock(blockCosmeticOpaque, ItemBlockMeta.class, "blockCosmeticOpaque");
        blockCosmeticSolid = new BlockCosmeticSolid().setTranslationKey("blockCosmeticSolid");
        LegacyGameRegistry.registerBlock(blockCosmeticSolid, ItemBlockMeta.class, "blockCosmeticSolid");

        blockStairsArcaneStone = new BlockCosmeticStairs(LegacyMetaBlock.state(blockCosmeticSolid, 7)).setTranslationKey("blockStairsArcaneStone");
        LegacyGameRegistry.registerBlock(blockStairsArcaneStone, "blockStairsArcaneStone");
        blockStairsEldritch = new BlockCosmeticStairs(LegacyMetaBlock.state(blockCosmeticSolid, 11)).setTranslationKey("blockStairsEldritch");
        LegacyGameRegistry.registerBlock(blockStairsEldritch, "blockStairsEldritch");

        String[] stone = {"arcane", "eldritch"};
        blockSlabStone = new BlockCosmeticSlab.Half(Material.ROCK, SoundType.STONE, stone, () -> blockSlabStone)
                .setHardness(2.0F).setResistance(10.0F).setTranslationKey("blockCosmeticSlabStone");
        blockDoubleSlabStone = new BlockCosmeticSlab.Double(Material.ROCK, SoundType.STONE, stone, () -> blockSlabStone)
                .setHardness(2.0F).setResistance(10.0F).setTranslationKey("blockCosmeticDoubleSlabStone");
        LegacyGameRegistry.registerBlock(blockSlabStone, new ItemSlab(blockSlabStone, (BlockCosmeticSlab) blockSlabStone,
                (BlockCosmeticSlab) blockDoubleSlabStone).setHasSubtypes(true), "blockCosmeticSlabStone");
        LegacyGameRegistry.registerBlock(blockDoubleSlabStone, (net.minecraft.item.Item) null, "blockCosmeticDoubleSlabStone");

        blockCustomPlant = new BlockCustomPlant().setTranslationKey("blockCustomPlant");
        LegacyGameRegistry.registerBlock(blockCustomPlant, BlockCustomPlantItem.class, "blockCustomPlant");
        blockMagicalLog = new BlockMagicalLog().setTranslationKey("blockMagicalLog");
        LegacyGameRegistry.registerBlock(blockMagicalLog, new ItemBlockNamed(blockMagicalLog, BlockMagicalLog.woodType, 3), "blockMagicalLog");
        blockMagicalLeaves = new BlockMagicalLeaves().setTranslationKey("blockMagicalLeaves");
        LegacyGameRegistry.registerBlock(blockMagicalLeaves, new ItemBlockNamed(blockMagicalLeaves, BlockMagicalLeaves.leafType, 1), "blockMagicalLeaves");
        blockWoodenDevice = new BlockWoodenDevice().setTranslationKey("blockWoodenDevice");
        LegacyGameRegistry.registerBlock(blockWoodenDevice, BlockWoodenDeviceItem.class, "blockWoodenDevice");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileBellows.class, new ResourceLocation(Reference.MOD_ID, "TileBellows"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileSensor.class, new ResourceLocation(Reference.MOD_ID, "TileSensor"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileArcanePressurePlate.class, new ResourceLocation(Reference.MOD_ID, "TileArcanePressurePlate"));

        blockStairsGreatwood = new BlockCosmeticStairs(LegacyMetaBlock.state(blockWoodenDevice, 6)).setTranslationKey("blockStairsGreatwood");
        LegacyGameRegistry.registerBlock(blockStairsGreatwood, "blockStairsGreatwood");
        blockStairsSilverwood = new BlockCosmeticStairs(LegacyMetaBlock.state(blockWoodenDevice, 7)).setTranslationKey("blockStairsSilverwood");
        LegacyGameRegistry.registerBlock(blockStairsSilverwood, "blockStairsSilverwood");
        Blocks.FIRE.setFireInfo(blockStairsGreatwood, 5, 20);
        Blocks.FIRE.setFireInfo(blockStairsSilverwood, 5, 20);

        String[] wood = {"greatwood", "silverwood"};
        blockSlabWood = new BlockCosmeticSlab.Half(Material.WOOD, SoundType.WOOD, wood, () -> blockSlabWood)
                .setHardness(2.0F).setResistance(5.0F).setTranslationKey("blockCosmeticSlabWood");
        blockDoubleSlabWood = new BlockCosmeticSlab.Double(Material.WOOD, SoundType.WOOD, wood, () -> blockSlabWood)
                .setHardness(2.0F).setResistance(5.0F).setTranslationKey("blockCosmeticDoubleSlabWood");
        LegacyGameRegistry.registerBlock(blockSlabWood, new ItemSlab(blockSlabWood, (BlockCosmeticSlab) blockSlabWood,
                (BlockCosmeticSlab) blockDoubleSlabWood).setHasSubtypes(true), "blockCosmeticSlabWood");
        LegacyGameRegistry.registerBlock(blockDoubleSlabWood, (net.minecraft.item.Item) null, "blockCosmeticDoubleSlabWood");
        Blocks.FIRE.setFireInfo(blockSlabWood, 5, 20);
        Blocks.FIRE.setFireInfo(blockDoubleSlabWood, 5, 20);

        blockManaPod = new BlockManaPod().setTranslationKey("blockManaPod");
        LegacyGameRegistry.registerBlock(blockManaPod, (net.minecraft.item.Item) null, "blockManaPod");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileManaPod.class, new ResourceLocation(Reference.MOD_ID, "TileManaPod"));

        blockCandle = new BlockCandle().setTranslationKey("blockCandle");
        LegacyGameRegistry.registerBlock(blockCandle, ItemBlockMeta.class, "blockCandle");
        blockAiry = new BlockAiry().setTranslationKey("blockAiry");
        LegacyGameRegistry.registerBlock(blockAiry, ItemBlockMeta.class, "blockAiry");
        com.electrifiedded.thaumcraft4.items.ItemResource.airyBlock = () -> blockAiry;

        blockCrystal = new BlockCrystal().setTranslationKey("blockCrystal");
        LegacyGameRegistry.registerBlock(blockCrystal, BlockCrystalItem.class, "blockCrystal");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileCrystal.class, new ResourceLocation(Reference.MOD_ID, "TileCrystal"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileEldritchCrystal.class, new ResourceLocation(Reference.MOD_ID, "TileEldritchCrystal"));

        blockEldritch = new com.electrifiedded.thaumcraft4.blocks.BlockEldritch().setTranslationKey("blockEldritch");
        LegacyGameRegistry.registerBlock(blockEldritch, ItemBlockMeta.class, "blockEldritch");
        blockEldritchPortal = new com.electrifiedded.thaumcraft4.blocks.BlockEldritchPortal().setTranslationKey("blockEldritchPortal");
        LegacyGameRegistry.registerBlock(blockEldritchPortal, (net.minecraft.item.Item) null, "blockEldritchPortal");
        blockEldritchNothing = new com.electrifiedded.thaumcraft4.blocks.BlockEldritchNothing().setTranslationKey("blockEldritchNothing");
        LegacyGameRegistry.registerBlock(blockEldritchNothing, (net.minecraft.item.Item) null, "blockEldritchNothing");
        for (Class<? extends net.minecraft.tileentity.TileEntity> c : java.util.List.<Class<? extends net.minecraft.tileentity.TileEntity>>of(
                com.electrifiedded.thaumcraft4.tiles.TileEldritchAltar.class, com.electrifiedded.thaumcraft4.tiles.TileEldritchObelisk.class,
                com.electrifiedded.thaumcraft4.tiles.TileEldritchCap.class, com.electrifiedded.thaumcraft4.tiles.TileEldritchLock.class,
                com.electrifiedded.thaumcraft4.tiles.TileEldritchCrabSpawner.class, com.electrifiedded.thaumcraft4.tiles.TileEldritchTrap.class,
                com.electrifiedded.thaumcraft4.tiles.TileEldritchPortal.class, com.electrifiedded.thaumcraft4.tiles.TileEldritchNothing.class))
            GameRegistry.registerTileEntity(c, new ResourceLocation(Reference.MOD_ID, c.getSimpleName()));
        com.electrifiedded.thaumcraft4.world.ThaumcraftWorldGenerator.eldritchRing = new com.electrifiedded.thaumcraft4.world.WorldGenEldritchRing();

        blockLootUrn = new BlockLoot(Material.CLAY, "urn", 1).setTranslationKey("blockLootUrn");
        LegacyGameRegistry.registerBlock(blockLootUrn, BlockLootItem.class, "blockLootUrn");
        blockLootCrate = new BlockLoot(Material.WOOD, "crate", 2).setStepSound(SoundType.WOOD).setTranslationKey("blockLootCrate");
        LegacyGameRegistry.registerBlock(blockLootCrate, BlockLootItem.class, "blockLootCrate");

        blockTable = new BlockTable().setTranslationKey("blockTable");
        LegacyGameRegistry.registerBlock(blockTable, BlockTableItem.class, "blockTable");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileTable.class, new ResourceLocation(Reference.MOD_ID, "TileTable"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileResearchTable.class, new ResourceLocation(Reference.MOD_ID, "TileResearchTable"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileArcaneWorkbench.class, new ResourceLocation(Reference.MOD_ID, "TileArcaneWorkbench"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileDeconstructionTable.class, new ResourceLocation(Reference.MOD_ID, "TileDeconstructionTable"));
        BlockTable.extraTiles = md -> md == 15 ? new com.electrifiedded.thaumcraft4.tiles.TileArcaneWorkbench()
                : md == 14 ? new com.electrifiedded.thaumcraft4.tiles.TileDeconstructionTable() : null;
        BlockTable.extraGuis = md -> md == 15 ? BlockTable.GUI_ARCANE_WORKBENCH : md == 14 ? BlockTable.GUI_DECONSTRUCTION_TABLE : -1;
        BlockTable.arcaneWorkbenchTile = com.electrifiedded.thaumcraft4.tiles.TileArcaneWorkbench::new;
        blockMetalDevice = new BlockMetalDevice().setTranslationKey("blockMetalDevice");
        LegacyGameRegistry.registerBlock(blockMetalDevice, BlockMetalDeviceItem.class, "blockMetalDevice");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileVisRelay.class, new ResourceLocation(Reference.MOD_ID, "TileVisRelay"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileArcaneLamp.class, new ResourceLocation(Reference.MOD_ID, "TileArcaneLamp"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileArcaneLampGrowth.class, new ResourceLocation(Reference.MOD_ID, "TileArcaneLampGrowth"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileArcaneLampFertility.class, new ResourceLocation(Reference.MOD_ID, "TileArcaneLampFertility"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileMagicWorkbenchCharger.class, new ResourceLocation(Reference.MOD_ID, "TileMagicWorkbenchCharger"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileNodeEnergized.class, new ResourceLocation(Reference.MOD_ID, "TileNodeEnergized"));
        {
            java.util.function.IntFunction<net.minecraft.tileentity.TileEntity> a2 = BlockAiry.tiles;
            BlockAiry.tiles = md -> md == 5 ? new com.electrifiedded.thaumcraft4.tiles.TileNodeEnergized() : a2.apply(md);
        }
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileCrucible.class, new ResourceLocation(Reference.MOD_ID, "TileCrucible"));
        com.electrifiedded.thaumcraft4.network.MsgPlayerCompleteToServer.createNote = com.electrifiedded.thaumcraft4.research.ResearchNotes::createNoteHook;

        blockStoneDevice = new BlockStoneDevice().setTranslationKey("blockStoneDevice");
        LegacyGameRegistry.registerBlock(blockStoneDevice, ItemBlockMeta.class, "blockStoneDevice");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TilePedestal.class, new ResourceLocation(Reference.MOD_ID, "TilePedestal"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileInfusionPillar.class, new ResourceLocation(Reference.MOD_ID, "TileInfusionPillar"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileInfusionMatrix.class, new ResourceLocation(Reference.MOD_ID, "TileInfusionMatrix"));
        com.electrifiedded.thaumcraft4.items.wands.WandTriggers.isPedestal = t -> t instanceof com.electrifiedded.thaumcraft4.tiles.TilePedestal;
        com.electrifiedded.thaumcraft4.items.wands.WandTriggers.infusionPillar = (t, o) -> {
            if (t instanceof com.electrifiedded.thaumcraft4.tiles.TileInfusionPillar p) p.orientation = (byte) (int) o;
        };
        com.electrifiedded.thaumcraft4.items.wands.WandTriggers.infusionMatrix = t -> {
            if (t instanceof com.electrifiedded.thaumcraft4.tiles.TileInfusionMatrix m) m.active = true;
        };

        blockJar = new BlockJar().setTranslationKey("blockJar");
        LegacyGameRegistry.registerBlock(blockJar, BlockJarItem.class, "blockJar");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileJarFillable.class, new ResourceLocation(Reference.MOD_ID, "TileJarFillable"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileJarFillableVoid.class, new ResourceLocation(Reference.MOD_ID, "TileJarFillableVoid"));

        com.electrifiedded.thaumcraft4.items.wands.WandTriggers.thaumatoriumFacing = (t, f) -> { if (t instanceof com.electrifiedded.thaumcraft4.tiles.TileThaumatorium th) th.facing = f; };
        blockEssentiaReservoir = new BlockEssentiaReservoir().setTranslationKey("blockEssentiaReservoir");
        LegacyGameRegistry.registerBlock(blockEssentiaReservoir, ItemBlockMeta.class, "blockEssentiaReservoir");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir.class, new ResourceLocation(Reference.MOD_ID, "TileEssentiaReservoir"));
        blockTube = new BlockTube().setTranslationKey("blockTube");
        LegacyGameRegistry.registerBlock(blockTube, BlockTubeItem.class, "blockTube");
        for (Class<? extends net.minecraft.tileentity.TileEntity> c : java.util.List.of(com.electrifiedded.thaumcraft4.tiles.TileTube.class,
                com.electrifiedded.thaumcraft4.tiles.TileTubeValve.class, com.electrifiedded.thaumcraft4.tiles.TileTubeFilter.class,
                com.electrifiedded.thaumcraft4.tiles.TileTubeBuffer.class, com.electrifiedded.thaumcraft4.tiles.TileTubeRestrict.class,
                com.electrifiedded.thaumcraft4.tiles.TileTubeOneway.class, com.electrifiedded.thaumcraft4.tiles.TileAlembic.class, com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnace.class, com.electrifiedded.thaumcraft4.tiles.TileCentrifuge.class, com.electrifiedded.thaumcraft4.tiles.TileEssentiaCrystalizer.class, com.electrifiedded.thaumcraft4.tiles.TileThaumatorium.class, com.electrifiedded.thaumcraft4.tiles.TileThaumatoriumTop.class))
            GameRegistry.registerTileEntity(c, new ResourceLocation(Reference.MOD_ID, c.getSimpleName()));

        blockAlchemyFurnace = new BlockAlchemyFurnace().setTranslationKey("blockAlchemyFurnace");
        LegacyGameRegistry.registerBlock(blockAlchemyFurnace, (net.minecraft.item.Item) null, "blockAlchemyFurnace");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnaceAdvanced.class, new ResourceLocation(Reference.MOD_ID, "TileAlchemyFurnaceAdvanced"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnaceAdvancedNozzle.class, new ResourceLocation(Reference.MOD_ID, "TileAlchemyFurnaceAdvancedNozzle"));

        blockArcaneFurnace = new BlockArcaneFurnace().setTranslationKey("blockArcaneFurnace");
        LegacyGameRegistry.registerBlock(blockArcaneFurnace, (net.minecraft.item.Item) null, "blockArcaneFurnace");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileArcaneFurnace.class, new ResourceLocation(Reference.MOD_ID, "TileArcaneFurnace"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileArcaneFurnaceNozzle.class, new ResourceLocation(Reference.MOD_ID, "TileArcaneFurnaceNozzle"));

        initFluids();
        initTaint();

        GameRegistry.registerTileEntity(TileOwned.class, new ResourceLocation(Reference.MOD_ID, "TileOwned"));
        initNodes();
    }

    /** Taint (4.6): crusted taint / tainted soil / flesh, fibrous taint; wires the flux-goo, node and biome hooks. */
    private static void initTaint() {
        blockTaint = new BlockTaint().setTranslationKey("blockTaint");
        LegacyGameRegistry.registerBlock(blockTaint, ItemBlockMeta.class, "blockTaint");
        blockTaintFibres = new BlockTaintFibres().setTranslationKey("blockTaintFibres");
        LegacyGameRegistry.registerBlock(blockTaintFibres, ItemBlockMeta.class, "blockTaintFibres");
        BlockFluxGoo.tainter = (world, pos) -> {
            com.electrifiedded.thaumcraft4.world.WorldUtils.setBiomeAt(world, pos.getX(), pos.getZ(),
                    com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes.biomeTaint);
            world.setBlockState(pos, LegacyMetaBlock.state(blockTaintFibres, 0), 3);
            world.addBlockEvent(pos, blockTaintFibres, 1, 0);
            return true;
        };
        com.electrifiedded.thaumcraft4.tiles.TileNode.fibreSpreader = BlockTaintFibres::spreadFibres;
        com.electrifiedded.thaumcraft4.world.biomes.BiomeGenTaint.blobs =
                new net.minecraft.world.gen.feature.WorldGenBlockBlob(blockTaint, 0); // default state = meta 0 crust
        com.electrifiedded.thaumcraft4.world.biomes.BiomeGenTaint.fibres = LegacyMetaBlock.state(blockTaintFibres, 0);
    }

    /** Aura nodes (4.3): airy md 0, silverwood knot, obsidian totem node (cosmetic solid md 8). */
    private static void initNodes() {
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileNode.class, new ResourceLocation(Reference.MOD_ID, "TileNode"));
        java.util.function.IntFunction<net.minecraft.tileentity.TileEntity> airy = BlockAiry.tiles;
        BlockAiry.tiles = md -> md == 0 ? new com.electrifiedded.thaumcraft4.tiles.TileNode() : airy.apply(md);
        com.electrifiedded.thaumcraft4.blocks.BlockMagicalLog.knotTile = com.electrifiedded.thaumcraft4.tiles.TileNode::new;
        java.util.function.IntFunction<net.minecraft.tileentity.TileEntity> cosm = com.electrifiedded.thaumcraft4.blocks.BlockCosmeticSolid.tiles;
        com.electrifiedded.thaumcraft4.blocks.BlockCosmeticSolid.tiles = md -> md == 8 ? new com.electrifiedded.thaumcraft4.tiles.TileNode() : cosm.apply(md);
        com.electrifiedded.thaumcraft4.research.ScanManager.nodeAspects = (w, id) -> {
            com.electrifiedded.thaumcraft4.api.nodes.INode n = com.electrifiedded.thaumcraft4.tiles.TileNode.byId(w, id);
            return n != null ? n.getAspects() : null;
        };
        com.electrifiedded.thaumcraft4.items.ItemThaumometer.nodeId = (w, p) ->
                w.getTileEntity(p) instanceof com.electrifiedded.thaumcraft4.api.nodes.INode n ? n.getId() : null;
    }

    /** TC4 fluids (names as in TC4, lower-cased; TC4 never registered flux gas, 1.12 needs it for the fluid model). */
    private static void initFluids() {
        FLUXGOO = fluid("fluxGoo").setGaseous(false).setLuminosity(7).setDensity(8).setViscosity(6000);
        FLUXGAS = fluid("fluxGas").setGaseous(true).setLuminosity(7).setDensity(-4).setViscosity(2500);
        FLUIDPURE = fluid("fluidPure").setGaseous(false).setLuminosity(10).setViscosity(1000).setRarity(net.minecraft.item.EnumRarity.RARE);
        FLUIDDEATH = fluid("fluidDeath").setGaseous(false).setLuminosity(8).setViscosity(1500).setRarity(net.minecraft.item.EnumRarity.RARE);
        blockFluxGoo = new BlockFluxGoo(FLUXGOO).setTranslationKey("blockFluxGoo");
        LegacyGameRegistry.registerBlock(blockFluxGoo, new BlockFluidTC4Item(blockFluxGoo, 8), "blockFluxGoo");
        blockFluxGas = new BlockFluxGas(FLUXGAS).setTranslationKey("blockFluxGas");
        LegacyGameRegistry.registerBlock(blockFluxGas, new BlockFluidTC4Item(blockFluxGas, 8), "blockFluxGas");
        blockFluidPure = new BlockFluidPure(FLUIDPURE).setTranslationKey("blockFluidPure");
        LegacyGameRegistry.registerBlock(blockFluidPure, "blockFluidPure");
        blockFluidDeath = new BlockFluidDeath(FLUIDDEATH).setTranslationKey("blockFluidDeath");
        LegacyGameRegistry.registerBlock(blockFluidDeath, "blockFluidDeath");
        for (Block b : new Block[]{blockFluxGoo, blockFluxGas, blockFluidPure, blockFluidDeath})
            com.electrifiedded.archaiclib.legacy.fluid.LegacyFluids.ignoreLevel(b);
        BlockAiry.fluxGoo = () -> blockFluxGoo;
        BlockAiry.fluxGas = () -> blockFluxGas;
        com.electrifiedded.thaumcraft4.potions.TC4Potions.fluxGoo = () -> blockFluxGoo;
    }

    private static net.minecraftforge.fluids.Fluid fluid(String name) {
        String n = name.toLowerCase(java.util.Locale.ROOT);
        ResourceLocation tex = new ResourceLocation(Reference.MOD_ID, "blocks/" + n);
        return com.electrifiedded.archaiclib.legacy.fluid.LegacyFluids.create(n, tex, tex, 0xFFFFFFFF);
    }
}
