package com.electrifiedded.thaumcraft4.items.wands;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.nodes.INode;
import com.electrifiedded.thaumcraft4.api.nodes.NodeModifier;
import com.electrifiedded.thaumcraft4.api.nodes.NodeType;
import com.electrifiedded.thaumcraft4.api.wands.IWandTriggerManager;
import com.electrifiedded.thaumcraft4.api.wands.WandTriggerRegistry;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.EntitySpecialItem;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import com.electrifiedded.thaumcraft4.tiles.TileNode;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * TC4 WandManager.performTrigger + create* (stage 6.4): wand right click on a trigger block builds a device/multiblock.
 * Devices of later stages are looked up by their TC4 registry name (thaumcraft4:blockmetaldevice ...) when the trigger fires,
 * so a trigger simply does nothing until its blocks exist; tile-specific bits go through the static hooks below.
 * Arcane Workbench (blockTable md 0/1) is BlockTable's own IWandable (hook BlockTable.arcaneWorkbench, 7.1).
 */
public class WandTriggers implements IWandTriggerManager {
    public static final WandTriggers INSTANCE = new WandTriggers();

    // ---- hooks for later-stage tiles ----

    /** TC4 ConfigRecipes.initializeCompoundRecipes trigger registrations; call in postInit after all blocks exist. */
    public static void register() {
        reg(0, Blocks.BOOKSHELF, 0);
        reg(1, Blocks.CAULDRON, -1);
        reg(2, Blocks.OBSIDIAN, -1);
        reg(2, Blocks.NETHER_BRICK, -1);
        reg(2, Blocks.IRON_BARS, -1);
        reg(3, block("blockStoneDevice"), 2);
        reg(4, Blocks.GLASS, -1);
        reg(5, block("blockMetalDevice"), 9);
        reg(6, block("blockEldritch"), 0);
        reg(7, block("blockMetalDevice"), 3);
        if (block("blockMetalDevice") != null)
            WandTriggerRegistry.registerWandBlockTrigger(INSTANCE, 7, block("blockMetalDevice"), 9, "Thaumcraft_2");
    }

    private static void reg(int event, Block b, int meta) {
        if (b != null) WandTriggerRegistry.registerWandBlockTrigger(INSTANCE, event, b, meta, "Thaumcraft");
    }

    /** TC4 block by its 1.7 name, null while the stage that adds it is not ported */
    static Block block(String name) {
        ResourceLocation rl = new ResourceLocation(Reference.MOD_ID, name.toLowerCase(java.util.Locale.ROOT));
        if (!ForgeRegistries.BLOCKS.containsKey(rl)) return null;
        return ForgeRegistries.BLOCKS.getValue(rl);
    }

    private static boolean is(World w, BlockPos p, String name, int md) {
        Block b = block(name);
        return b != null && w.getBlockState(p).getBlock() == b && LegacyMetaBlock.meta(w, p) == md;
    }

    private static void set(World w, BlockPos p, Block b, int md, int flags) {
        w.setBlockState(p, LegacyMetaBlock.state(b, md), flags);
    }

    static void wandSound(World w, double x, double y, double z) {
        SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(Reference.MOD_ID, "wand"));
        if (s != null) w.playSound(null, x, y, z, s, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    private static AspectList primals(int n) {
        return new AspectList().add(Aspect.FIRE, n).add(Aspect.EARTH, n).add(Aspect.ORDER, n).add(Aspect.AIR, n).add(Aspect.ENTROPY, n).add(Aspect.WATER, n);
    }

    @Override
    public boolean performTrigger(World world, ItemStack wand, EntityPlayer player, int x, int y, int z, int side, int event) {
        switch (event) {
            case 0: return createThaumonomicon(wand, player, world, x, y, z);
            case 1: return createCrucible(world, x, y, z);
            case 2: if (Knowledge.isResearchComplete(player, "INFERNALFURNACE")) return createArcaneFurnace(wand, player, world, x, y, z); break;
            case 3: if (Knowledge.isResearchComplete(player, "INFUSION")) return createInfusionAltar(wand, player, world, x, y, z); break;
            case 4: if (Knowledge.isResearchComplete(player, "NODEJAR")) return createNodeJar(wand, player, world, x, y, z); break;
            case 5: if (Knowledge.isResearchComplete(player, "THAUMATORIUM")) return createThaumatorium(wand, player, world, x, y, z, side); break;
            case 6: if (Knowledge.isResearchComplete(player, "OCULUS")) return createOculus(wand, player, world, x, y, z); break;
            case 7: if (Knowledge.isResearchComplete(player, "ADVALCHEMYFURNACE")) return createAdvancedAlchemicalFurnace(wand, player, world, x, y, z); break;
            default:
        }
        return false;
    }

    // ---- 0: bookshelf -> Thaumonomicon ----

    public static boolean createThaumonomicon(ItemStack stack, EntityPlayer player, World world, int x, int y, int z) {
        if (world.isRemote || ConfigItems.itemThaumonomicon == null) return false;
        if (((ItemWandCasting) stack.getItem()).getFocus(stack) != null) return false;
        BlockPos pos = new BlockPos(x, y, z);
        world.setBlockToAir(pos);
        EntitySpecialItem e = new EntitySpecialItem(world, x + 0.5F, y + 0.3F, z + 0.5F, new ItemStack(ConfigItems.itemThaumonomicon));
        e.motionX = e.motionY = e.motionZ = 0.0;
        world.spawnEntity(e);
        MsgBlockSparkle.send(world, pos, -9999);
        wandSound(world, x + 0.5, y + 0.5, z + 0.5);
        return true;
    }

    // ---- 1: cauldron -> crucible (blockMetalDevice 0, 7.2) ----

    public static boolean createCrucible(World world, int x, int y, int z) {
        Block md = block("blockMetalDevice");
        if (world.isRemote || md == null) return false;
        BlockPos pos = new BlockPos(x, y, z);
        wandSound(world, x + 0.5, y + 0.5, z + 0.5);
        world.setBlockToAir(pos);
        set(world, pos, md, 0, 3);
        world.notifyNeighborsOfStateChange(pos, md, true);
        world.addBlockEvent(pos, md, 1, 1);
        return true;
    }

    // ---- 3: infusion altar ----

    public static boolean createInfusionAltar(ItemStack stack, EntityPlayer player, World world, int x, int y, int z) {
        ItemWandCasting wand = (ItemWandCasting) stack.getItem();
        for (int xx = x - 2; xx <= x; xx++)
            for (int yy = y - 2; yy <= y; yy++)
                for (int zz = z - 2; zz <= z; zz++)
                    if (fitInfusionAltar(world, xx, yy, zz) && wand.consumeAllVisCrafting(stack, player, primals(25), true)) {
                        if (world.isRemote) return false;
                        replaceInfusionAltar(world, xx, yy, zz);
                        return true;
                    }
        return false;
    }

    public static boolean fitInfusionAltar(World world, int x, int y, int z) {
        if (block("blockStoneDevice") == null || ConfigBlocks.blockCosmeticSolid == null) return false;
        // 1 = arcane stone block (cosmetic solid 6), 2 = arcane stone bricks (7), 3 = runic matrix (stone device 2), 4 = pedestal
        int[][][] bp = {{{0, 0, 0}, {0, 3, 0}, {0, 0, 0}}, {{1, 0, 1}, {0, 0, 0}, {1, 0, 1}}, {{2, 0, 2}, {0, 4, 0}, {2, 0, 2}}};
        for (int yy = 0; yy < 3; yy++)
            for (int xx = 0; xx < 3; xx++)
                for (int zz = 0; zz < 3; zz++) {
                    BlockPos p = new BlockPos(x + xx, y - yy + 2, z + zz);
                    switch (bp[yy][xx][zz]) {
                        case 0: if (!world.isAirBlock(p)) return false; break;
                        case 1: if (world.getBlockState(p).getBlock() != ConfigBlocks.blockCosmeticSolid || LegacyMetaBlock.meta(world, p) != 6) return false; break;
                        case 2: if (world.getBlockState(p).getBlock() != ConfigBlocks.blockCosmeticSolid || LegacyMetaBlock.meta(world, p) != 7) return false; break;
                        case 3: if (!is(world, p, "blockStoneDevice", 2)) return false; break;
                        case 4: if (!(world.getTileEntity(p) instanceof com.electrifiedded.thaumcraft4.tiles.TilePedestal)) return false; break;
                        default:
                    }
                }
        return true;
    }

    public static void replaceInfusionAltar(World world, int x, int y, int z) {
        Block sd = block("blockStoneDevice");
        int[][][] bp = {{{0, 0, 0}, {0, 9, 0}, {0, 0, 0}}, {{1, 0, 1}, {0, 0, 0}, {1, 0, 1}}, {{2, 0, 3}, {0, 0, 0}, {4, 0, 5}}};
        for (int yy = 0; yy < 3; yy++)
            for (int xx = 0; xx < 3; xx++)
                for (int zz = 0; zz < 3; zz++) {
                    int v = bp[yy][xx][zz];
                    if (v == 0) continue;
                    BlockPos p = new BlockPos(x + xx, y - yy + 2, z + zz);
                    if (v == 1) {
                        set(world, p, sd, 4, 3);
                        world.addBlockEvent(p, sd, 1, 0);
                    } else if (v < 9) {
                        set(world, p, sd, 3, 3);
                        if (world.getTileEntity(p) instanceof com.electrifiedded.thaumcraft4.tiles.TileInfusionPillar ip) ip.orientation = (byte) v;
                        notify(world, p);
                        world.addBlockEvent(p, sd, 1, 0);
                    } else {
                        if (world.getTileEntity(p) instanceof com.electrifiedded.thaumcraft4.tiles.TileInfusionMatrix im) im.active = true;
                        notify(world, p);
                    }
                }
        wandSound(world, x + 0.5, y + 0.5, z + 0.5);
    }

    private static void notify(World w, BlockPos p) {
        w.notifyBlockUpdate(p, w.getBlockState(p), w.getBlockState(p), 3);
    }

    // ---- 4: node in a jar ----

    public static boolean createNodeJar(ItemStack stack, EntityPlayer player, World world, int x, int y, int z) {
        ItemWandCasting wand = (ItemWandCasting) stack.getItem();
        for (int xx = x - 2; xx <= x; xx++)
            for (int yy = y - 3; yy <= y; yy++)
                for (int zz = z - 2; zz <= z; zz++)
                    if (fitNodeJar(world, xx, yy, zz) && wand.consumeAllVisCrafting(stack, player, primals(70), true)) {
                        if (world.isRemote) return false;
                        replaceNodeJar(world, xx, yy, zz);
                        return true;
                    }
        return false;
    }

    private static final int[][][] NODE_JAR = {
            {{1, 1, 1}, {1, 1, 1}, {1, 1, 1}}, {{2, 2, 2}, {2, 2, 2}, {2, 2, 2}}, {{2, 2, 2}, {2, 3, 2}, {2, 2, 2}}, {{2, 2, 2}, {2, 2, 2}, {2, 2, 2}}};

    static boolean containsMatch(boolean strict, List<ItemStack> inputs, ItemStack... targets) {
        for (ItemStack input : inputs) for (ItemStack t : targets) if (OreDictionary.itemMatches(input, t, strict)) return true;
        return false;
    }

    public static boolean fitNodeJar(World world, int x, int y, int z) {
        for (int yy = 0; yy < 4; yy++)
            for (int xx = 0; xx < 3; xx++)
                for (int zz = 0; zz < 3; zz++) {
                    BlockPos p = new BlockPos(x + xx, y - yy + 2, z + zz);
                    Block b = world.getBlockState(p).getBlock();
                    int v = NODE_JAR[yy][xx][zz];
                    if (v == 1 && !containsMatch(false, OreDictionary.getOres("slabWood"), new ItemStack(b, 1, LegacyMetaBlock.meta(world, p)))) return false;
                    if (v == 2 && b != Blocks.GLASS) return false;
                    if (v == 3) {
                        TileEntity t = world.getTileEntity(p);
                        if (!(t instanceof INode) || t instanceof com.electrifiedded.thaumcraft4.tiles.TileJarNode) return false;
                    }
                }
        return true;
    }

    public static void replaceNodeJar(World world, int x, int y, int z) {
        if (world.isRemote) return;
        Block jar = ConfigBlocks.blockJar;
        for (int yy = 0; yy < 4; yy++)
            for (int xx = 0; xx < 3; xx++)
                for (int zz = 0; zz < 3; zz++) {
                    BlockPos p = new BlockPos(x + xx, y - yy + 2, z + zz);
                    if (NODE_JAR[yy][xx][zz] == 3) {
                        INode node = (INode) world.getTileEntity(p);
                        AspectList na = node.getAspects().copy();
                        NodeType nt = node.getNodeType();
                        NodeModifier nm = node.getNodeModifier();
                        if (world.rand.nextFloat() < 0.75F) {
                            if (nm == null) nm = NodeModifier.PALE;
                            else if (nm == NodeModifier.BRIGHT) nm = null;
                            else if (nm == NodeModifier.PALE) nm = NodeModifier.FADING;
                        }
                        String nid = node.getId();
                        node.setAspects(new AspectList());
                        world.removeTileEntity(p);
                        set(world, p, jar, 2, 3);
                        if (world.getTileEntity(p) instanceof com.electrifiedded.thaumcraft4.tiles.TileJarNode jn) {
                            jn.setAspects(na);
                            jn.setNodeModifier(nm);
                            jn.setNodeType(nt);
                            jn.setId(nid);
                            jn.markDirty();
                        }
                        world.addBlockEvent(p, jar, 9, 0);
                    } else world.setBlockToAir(p);
                }
        wandSound(world, x + 0.5, y + 0.5, z + 0.5);
    }

    // ---- 5: thaumatorium (alembic-less: metal device 9 above a crucible) ----

    public static boolean createThaumatorium(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side) {
        Block md = block("blockMetalDevice");
        if (md == null) return false;
        ItemWandCasting wand = (ItemWandCasting) stack.getItem();
        if (!is(world, new BlockPos(x, y + 1, z), "blockMetalDevice", 9) || !is(world, new BlockPos(x, y - 1, z), "blockMetalDevice", 0)) {
            if (!is(world, new BlockPos(x, y - 1, z), "blockMetalDevice", 9) || !is(world, new BlockPos(x, y - 2, z), "blockMetalDevice", 0)) return false;
            y--;
        }
        if (!wand.consumeAllVisCrafting(stack, player, new AspectList().add(Aspect.FIRE, 15).add(Aspect.ORDER, 30).add(Aspect.WATER, 30), true) || world.isRemote)
            return false;
        BlockPos p = new BlockPos(x, y, z), up = p.up();
        set(world, p, md, 10, 2);
        set(world, up, md, 11, 2);
        if (world.getTileEntity(p) instanceof com.electrifiedded.thaumcraft4.tiles.TileThaumatorium th) th.facing = EnumFacing.byIndex(side);
        notify(world, p);
        notify(world, up);
        world.notifyNeighborsOfStateChange(p, md, true);
        world.notifyNeighborsOfStateChange(up, md, true);
        MsgBlockSparkle.send(world, p, -9999);
        MsgBlockSparkle.send(world, up, -9999);
        wandSound(world, x + 0.5, y + 0.5, z + 0.5);
        return true;
    }

    // ---- 2: infernal furnace ----

    public static boolean createArcaneFurnace(ItemStack stack, EntityPlayer player, World world, int x, int y, int z) {
        if (block("blockArcaneFurnace") == null) return false;
        ItemWandCasting wand = (ItemWandCasting) stack.getItem();
        AspectList cost = new AspectList().add(Aspect.FIRE, 50).add(Aspect.EARTH, 50);
        boolean fitFound = false;
        for (int xx = x - 2; xx <= x; xx++)
            for (int yy = y - 2; yy <= y; yy++)
                for (int zz = z - 2; zz <= z; zz++)
                    if (fitArcaneFurnace(world, xx, yy, zz)) {
                        fitFound = true;
                        if (wand.consumeAllVisCrafting(stack, player, cost, true)) {
                            if (world.isRemote) return false;
                            replaceArcaneFurnace(world, xx, yy, zz);
                            return true;
                        }
                    }
        // port addition: TC4 failed silently; tell the player why (server side only, once per click)
        if (!world.isRemote) {
            if (fitFound) {
                int f = (int) (50 * wand.getConsumptionModifier(stack, player, Aspect.FIRE, true));
                int t = (int) (50 * wand.getConsumptionModifier(stack, player, Aspect.EARTH, true));
                player.sendStatusMessage(new net.minecraft.util.text.TextComponentString("§5Infernal Furnace: not enough vis — need "
                        + f + " Ignis + " + t + " Terra in the wand (have " + wand.getVis(stack, Aspect.FIRE) / 100 + " / " + wand.getVis(stack, Aspect.EARTH) / 100
                        + ", capacity " + wand.getMaxVis(stack) / 100 + ")"), true);
            } else if (lavaNear(world, x, y, z)) {
                player.sendStatusMessage(new net.minecraft.util.text.TextComponentString("§5Infernal Furnace: structure not recognised — 3x3x3: nether brick corners,"
                        + " obsidian edges/faces, lava source in the centre, EMPTY top centre, exactly one iron bars in a middle-layer side"), true);
            }
        }
        return false;
    }

    private static boolean lavaNear(World w, int x, int y, int z) {
        for (BlockPos p : BlockPos.getAllInBox(new BlockPos(x - 2, y - 2, z - 2), new BlockPos(x + 2, y + 2, z + 2))) {
            Block b = w.getBlockState(p).getBlock();
            if (b == Blocks.LAVA || b == Blocks.FLOWING_LAVA) return true;
        }
        return false;
    }

    public static boolean fitArcaneFurnace(World world, int x, int y, int z) {
        Block bo = Blocks.OBSIDIAN, bn = Blocks.NETHER_BRICK, bf = Blocks.IRON_BARS, bl = Blocks.LAVA, air = Blocks.AIR;
        Block[][][] bp = {
                {{bn, bo, bn}, {bo, air, bo}, {bn, bo, bn}}, {{bn, bo, bn}, {bo, bl, bo}, {bn, bo, bn}}, {{bn, bo, bn}, {bo, bo, bo}, {bn, bo, bn}}};
        boolean fence = false;
        for (int yy = 0; yy < 3; yy++)
            for (int xx = 0; xx < 3; xx++)
                for (int zz = 0; zz < 3; zz++) {
                    BlockPos p = new BlockPos(x + xx, y - yy + 2, z + zz);
                    Block b = world.isAirBlock(p) ? air : world.getBlockState(p).getBlock();
                    if (b == Blocks.FLOWING_LAVA) b = Blocks.LAVA; // a settled lava source is sometimes the flowing block at level 0
                    if (b != bp[yy][xx][zz]) {
                        if (yy != 1 || fence || b != bf || xx == zz || xx != 1 && zz != 1) return false;
                        fence = true;
                    }
                }
        return fence;
    }

    public static void replaceArcaneFurnace(World world, int x, int y, int z) {
        Block af = block("blockArcaneFurnace");
        for (int yy = 0; yy < 3; yy++) {
            int step = 1;
            for (int zz = 0; zz < 3; zz++)
                for (int xx = 0; xx < 3; xx++) {
                    BlockPos p = new BlockPos(x + xx, y + yy, z + zz);
                    Block b = world.getBlockState(p).getBlock();
                    int md = step;
                    if (b == Blocks.LAVA || b == Blocks.FLOWING_LAVA) md = 0;
                    if (b == Blocks.IRON_BARS) md = 10;
                    if (!world.isAirBlock(p)) {
                        set(world, p, af, md, 0);
                        world.addBlockEvent(p, af, 1, 4);
                    }
                    step++;
                }
        }
        for (int yy = 0; yy < 3; yy++)
            for (int zz = 0; zz < 3; zz++)
                for (int xx = 0; xx < 3; xx++) notify(world, new BlockPos(x + xx, y + yy, z + zz));
        wandSound(world, x + 0.5, y + 0.5, z + 0.5);
    }

    // ---- 6: eldritch altar + dark node -> portal ----

    private static boolean createOculus(ItemStack stack, EntityPlayer player, World world, int x, int y, int z) {
        Block portal = ConfigBlocks.blockEldritchPortal;
        if (world.isRemote) return false;
        BlockPos p = new BlockPos(x, y, z), up = p.up();
        if (world.getTileEntity(up) instanceof TileNode n && n.getNodeType() == NodeType.DARK
                && world.getTileEntity(p) instanceof com.electrifiedded.thaumcraft4.tiles.TileEldritchAltar altar && altar.getEyes() == 4 && !altar.isOpen() && altar.checkForMaze()
                && ((ItemWandCasting) stack.getItem()).consumeAllVisCrafting(stack, player, primals(100), true)) {
            wandSound(world, x + 0.5, y + 0.5, z + 0.5);
            altar.setOpen(true);
            altar.markDirty();
            world.setBlockToAir(up);
            world.setBlockState(up, portal.getDefaultState());
            notify(world, p);
        }
        return false; // TC4 returns false here too
    }

    // ---- 7: advanced alchemical furnace ----

    private static boolean createAdvancedAlchemicalFurnace(ItemStack stack, EntityPlayer player, World world, int x, int y, int z) {
        Block alch = block("blockAlchemyFurnace");
        if (world.isRemote || alch == null) return false;
        int[][][] bp = {{{4, 4, 4}, {4, 3, 4}, {4, 4, 4}}, {{1, 2, 1}, {2, 0, 2}, {1, 2, 1}}};
        for (int a = -1; a <= 1; a++)
            for (int b = -1; b <= 1; b++)
                for (int c = -1; c <= 1; c++) {
                    BlockPos centre = new BlockPos(x + a, y + b, z + c);
                    if (!is(world, centre, "blockStoneDevice", 0)) continue;
                    for (int aa = -1; aa <= 1; aa++)
                        for (int bb = 0; bb <= 1; bb++)
                            for (int cc = -1; cc <= 1; cc++) {
                                BlockPos q = centre.add(aa, bb, cc);
                                switch (bp[bb][aa + 1][cc + 1]) {
                                    case 1: if (!is(world, q, "blockMetalDevice", 1)) return false; break;
                                    case 2: if (!is(world, q, "blockMetalDevice", 9)) return false; break;
                                    case 4: if (!is(world, q, "blockMetalDevice", 3)) return false; break;
                                    case 3: if (!is(world, q, "blockStoneDevice", 0)) return false; break;
                                    default:
                                }
                            }
                    if (!((ItemWandCasting) stack.getItem()).consumeAllVisCrafting(stack, player,
                            new AspectList().add(Aspect.FIRE, 50).add(Aspect.WATER, 50).add(Aspect.ORDER, 50), true)) return false;
                    set(world, centre, alch, 0, 3);
                    for (EnumFacing f : EnumFacing.HORIZONTALS) {
                        set(world, centre.offset(f), alch, 1, 3);
                        set(world, centre.offset(f).up(), alch, 3, 3);
                    }
                    for (int dx = -1; dx <= 1; dx += 2)
                        for (int dz = -1; dz <= 1; dz += 2) {
                            set(world, centre.add(dx, 0, dz), alch, 4, 3);
                            set(world, centre.add(dx, 1, dz), alch, 2, 3);
                        }
                    wandSound(world, centre.getX() + 0.5, centre.getY() + 0.5, centre.getZ() + 0.5);
                    for (int aa = -1; aa <= 1; aa++)
                        for (int bb = 0; bb <= 1; bb++)
                            for (int cc = -1; cc <= 1; cc++) MsgBlockSparkle.send(world, centre.add(aa, bb, cc), -9999);
                    return true;
                }
        return false;
    }
}
