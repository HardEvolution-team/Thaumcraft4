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
    public static Block blockArcaneDoor;
    public static Block blockCrystal;
    public static Block blockEldritch, blockEldritchPortal, blockEldritchNothing, blockHole, blockWarded, blockMirror;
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
    public static Block blockChestHungry, blockLifter;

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
        blockArcaneDoor = new com.electrifiedded.thaumcraft4.blocks.BlockArcaneDoor().setTranslationKey("blockArcaneDoor");
        LegacyGameRegistry.registerBlock(blockArcaneDoor, (net.minecraft.item.Item) null, "blockArcaneDoor");
        for (Class<? extends net.minecraft.tileentity.TileEntity> c : java.util.List.<Class<? extends net.minecraft.tileentity.TileEntity>>of(
                com.electrifiedded.thaumcraft4.tiles.TileWardingStone.class, com.electrifiedded.thaumcraft4.tiles.TileWardingStoneFence.class,
                com.electrifiedded.thaumcraft4.tiles.TileEtherealBloom.class, com.electrifiedded.thaumcraft4.tiles.TileNitor.class))
            GameRegistry.registerTileEntity(c, new ResourceLocation(Reference.MOD_ID, c.getSimpleName()));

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

        blockMirror = new com.electrifiedded.thaumcraft4.blocks.BlockMirror().setTranslationKey("blockMirror");
        LegacyGameRegistry.registerBlock(blockMirror, com.electrifiedded.thaumcraft4.blocks.BlockMirrorItem.class, "blockMirror");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileMirror.class, new ResourceLocation(Reference.MOD_ID, "TileMirror"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileMirrorEssentia.class, new ResourceLocation(Reference.MOD_ID, "TileMirrorEssentia"));
        blockHole = new com.electrifiedded.thaumcraft4.blocks.BlockHole().setTranslationKey("blockHole");
        LegacyGameRegistry.registerBlock(blockHole, (net.minecraft.item.Item) null, "blockHole");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileHole.class, new ResourceLocation(Reference.MOD_ID, "TileHole"));

        blockWarded = new com.electrifiedded.thaumcraft4.blocks.BlockWarded().setTranslationKey("blockWarded");
        LegacyGameRegistry.registerBlock(blockWarded, (net.minecraft.item.Item) null, "blockWarded");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileWarded.class, new ResourceLocation(Reference.MOD_ID, "TileWarded"));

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
        blockMetalDevice = new BlockMetalDevice().setTranslationKey("blockMetalDevice");
        LegacyGameRegistry.registerBlock(blockMetalDevice, BlockMetalDeviceItem.class, "blockMetalDevice");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileVisRelay.class, new ResourceLocation(Reference.MOD_ID, "TileVisRelay"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileArcaneLamp.class, new ResourceLocation(Reference.MOD_ID, "TileArcaneLamp"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileArcaneLampGrowth.class, new ResourceLocation(Reference.MOD_ID, "TileArcaneLampGrowth"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileArcaneLampFertility.class, new ResourceLocation(Reference.MOD_ID, "TileArcaneLampFertility"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileMagicWorkbenchCharger.class, new ResourceLocation(Reference.MOD_ID, "TileMagicWorkbenchCharger"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileNodeEnergized.class, new ResourceLocation(Reference.MOD_ID, "TileNodeEnergized"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileCrucible.class, new ResourceLocation(Reference.MOD_ID, "TileCrucible"));

        blockStoneDevice = new BlockStoneDevice().setTranslationKey("blockStoneDevice");
        LegacyGameRegistry.registerBlock(blockStoneDevice, com.electrifiedded.thaumcraft4.blocks.ItemBlockStoneDevice.class, "blockStoneDevice");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TilePedestal.class, new ResourceLocation(Reference.MOD_ID, "TilePedestal"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileInfusionPillar.class, new ResourceLocation(Reference.MOD_ID, "TileInfusionPillar"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileInfusionMatrix.class, new ResourceLocation(Reference.MOD_ID, "TileInfusionMatrix"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileWandPedestal.class, new ResourceLocation(Reference.MOD_ID, "TileWandPedestal"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileNodeStabilizer.class, new ResourceLocation(Reference.MOD_ID, "TileNodeStabilizer"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileNodeConverter.class, new ResourceLocation(Reference.MOD_ID, "TileNodeConverter"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileArcaneBore.class, new ResourceLocation(Reference.MOD_ID, "TileArcaneBore"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileArcaneBoreBase.class, new ResourceLocation(Reference.MOD_ID, "TileArcaneBoreBase"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileBanner.class, new ResourceLocation(Reference.MOD_ID, "TileBanner"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileFluxScrubber.class, new ResourceLocation(Reference.MOD_ID, "TileFluxScrubber"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileSpa.class, new ResourceLocation(Reference.MOD_ID, "TileSpa"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileFocalManipulator.class, new ResourceLocation(Reference.MOD_ID, "TileFocalManipulator"));

        blockJar = new BlockJar().setTranslationKey("blockJar");
        LegacyGameRegistry.registerBlock(blockJar, BlockJarItem.class, "blockJar");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileJarFillable.class, new ResourceLocation(Reference.MOD_ID, "TileJarFillable"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileJarFillableVoid.class, new ResourceLocation(Reference.MOD_ID, "TileJarFillableVoid"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileJarBrain.class, new ResourceLocation(Reference.MOD_ID, "TileJarBrain"));
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileJarNode.class, new ResourceLocation(Reference.MOD_ID, "TileJarNode"));
        blockEssentiaReservoir = new BlockEssentiaReservoir().setTranslationKey("blockEssentiaReservoir");
        LegacyGameRegistry.registerBlock(blockEssentiaReservoir, com.electrifiedded.thaumcraft4.blocks.BlockEssentiaReservoirItem.class, "blockEssentiaReservoir");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir.class, new ResourceLocation(Reference.MOD_ID, "TileEssentiaReservoir"));
        blockLifter = new com.electrifiedded.thaumcraft4.blocks.BlockLifter().setTranslationKey("blockLifter");
        LegacyGameRegistry.registerBlock(blockLifter, "blockLifter");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileLifter.class, new ResourceLocation(Reference.MOD_ID, "TileLifter"));
        blockChestHungry = new com.electrifiedded.thaumcraft4.blocks.BlockChestHungry().setTranslationKey("blockChestHungry");
        LegacyGameRegistry.registerBlock(blockChestHungry, "blockChestHungry");
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileChestHungry.class, new ResourceLocation(Reference.MOD_ID, "TileChestHungry"));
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
    }

    /** Aura nodes (4.3): airy md 0, silverwood knot, obsidian totem node (cosmetic solid md 8). */
    private static void initNodes() {
        GameRegistry.registerTileEntity(com.electrifiedded.thaumcraft4.tiles.TileNode.class, new ResourceLocation(Reference.MOD_ID, "TileNode"));
        com.electrifiedded.thaumcraft4.research.ScanManager.nodeAspects = (w, id) -> {
            com.electrifiedded.thaumcraft4.api.nodes.INode n = com.electrifiedded.thaumcraft4.tiles.TileNode.byId(w, id);
            if (n == null) return null;
            com.electrifiedded.thaumcraft4.api.aspects.AspectList ta = n.getAspects();
            com.electrifiedded.thaumcraft4.api.aspects.AspectList tags = new com.electrifiedded.thaumcraft4.api.aspects.AspectList();
            for (com.electrifiedded.thaumcraft4.api.aspects.Aspect a : ta.getAspectsSorted()) tags.merge(a, Math.max(4, ta.getAmount(a) / 10));
            switch (n.getNodeType()) {
                case UNSTABLE -> tags.merge(com.electrifiedded.thaumcraft4.api.aspects.Aspect.ENTROPY, 4);
                case HUNGRY -> tags.merge(com.electrifiedded.thaumcraft4.api.aspects.Aspect.HUNGER, 4);
                case TAINTED -> tags.merge(com.electrifiedded.thaumcraft4.api.aspects.Aspect.TAINT, 4);
                case PURE -> { tags.merge(com.electrifiedded.thaumcraft4.api.aspects.Aspect.HEAL, 2); tags.add(com.electrifiedded.thaumcraft4.api.aspects.Aspect.ORDER, 2); }
                case DARK -> { tags.merge(com.electrifiedded.thaumcraft4.api.aspects.Aspect.DEATH, 2); tags.add(com.electrifiedded.thaumcraft4.api.aspects.Aspect.DARKNESS, 2); }
                default -> { }
            }
            return tags.size() > 0 ? tags : null;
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
    }

    private static net.minecraftforge.fluids.Fluid fluid(String name) {
        String n = name.toLowerCase(java.util.Locale.ROOT);
        ResourceLocation tex = new ResourceLocation(Reference.MOD_ID, "blocks/" + n);
        return com.electrifiedded.archaiclib.legacy.fluid.LegacyFluids.create(n, tex, tex, 0xFFFFFFFF);
    }
}
