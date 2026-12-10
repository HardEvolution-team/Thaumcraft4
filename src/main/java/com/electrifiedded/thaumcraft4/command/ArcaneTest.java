package com.electrifiedded.thaumcraft4.command;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.crafting.IArcaneRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.ShapedArcaneRecipe;
import com.electrifiedded.thaumcraft4.blocks.BlockTable;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.container.ContainerArcaneWorkbench;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import com.electrifiedded.thaumcraft4.research.ResearchStacks;
import com.electrifiedded.thaumcraft4.tiles.TileArcaneWorkbench;
import net.minecraft.command.CommandException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

/** Test aid (7.1): /tc4research &lt;p&gt; arcane list | craft &lt;registry name of result&gt; (builds the workbench at the player, fills the grid, takes the result). */
final class ArcaneTest {
    private ArcaneTest() {}

    /** 7.2: crucible over lava with water, heat forced, an item dissolves into aspects, flux spill when over 100 */
    static String crucible(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos pos = p.getPosition().add(4, 0, 0);
        w.setBlockState(pos.down(), net.minecraft.init.Blocks.LAVA.getDefaultState(), 3);
        w.setBlockState(pos, LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 0), 3);
        if (!(w.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileCrucible t)) return "no crucible tile: " + w.getTileEntity(pos);
        int filled = t.getFluidHandler().fill(new net.minecraftforge.fluids.FluidStack(net.minecraftforge.fluids.FluidRegistry.WATER, 1000), true);
        t.heat = 200;
        net.minecraft.item.Item it = net.minecraft.item.Item.getByNameOrId(a.length > 3 ? a[3] : "minecraft:iron_ingot");
        net.minecraft.entity.item.EntityItem ei = new net.minecraft.entity.item.EntityItem(w, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, new ItemStack(it, 3));
        w.spawnEntity(ei);
        t.attemptSmelt(ei);
        StringBuilder b = new StringBuilder();
        for (Aspect as : t.aspects.getAspects()) b.append(as.getTag()).append('=').append(t.aspects.getAmount(as)).append(' ');
        int recipes = 0;
        for (Object o : ThaumcraftApi.getCraftingRecipes()) if (o instanceof com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe) recipes++;
        return "crucible: filled=" + filled + " water=" + t.tank.getFluidAmount() + " heat=" + t.heat + " item dead=" + ei.isDead + " aspects=[" + b.toString().trim() + "] crucibleRecipes=" + recipes;
    }

    /** 6.5/6.6: energized node + relay chain + charger on a workbench; stage 2 of the test (a[3]=="drain") reads the network */
    static String visnet(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos base = p.getPosition().add(3, 0, 8);
        if (a.length > 3 && a[3].equals("drain")) {
            int got = com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler.drainVis(w, base.getX() + 3, base.getY(), base.getZ(), Aspect.AIR, 50);
            net.minecraft.tileentity.TileEntity wb = w.getTileEntity(base.add(9, 0, 0));
            String wandVis = wb instanceof TileArcaneWorkbench t ? String.valueOf(((ItemWandCasting) t.getStackInSlot(10).getItem()).getVis(t.getStackInSlot(10), Aspect.AIR)) : "no workbench";
            net.minecraft.tileentity.TileEntity r1 = w.getTileEntity(base.add(3, 0, 0)), r2 = w.getTileEntity(base.add(6, 0, 0)), ch = w.getTileEntity(base.add(9, 1, 0));
            return "visnet drain: node=" + w.getTileEntity(base) + " meta=" + LegacyMetaBlock.meta(w, base) + " air drained near relay1=" + got + " relay1.parent=" + (r1 instanceof com.electrifiedded.thaumcraft4.tiles.TileVisRelay x && com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler.isNodeValid(x.getParent()))
                    + " relay2.parent=" + (r2 instanceof com.electrifiedded.thaumcraft4.tiles.TileVisRelay y && com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler.isNodeValid(y.getParent()))
                    + " charger.parent=" + (ch instanceof com.electrifiedded.thaumcraft4.tiles.TileVisRelay z && com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler.isNodeValid(z.getParent())) + " wand air vis=" + wandVis + " charger.consume=" + (ch instanceof com.electrifiedded.thaumcraft4.tiles.TileVisRelay z2 ? z2.consumeVis(Aspect.AIR, 5) : -1);
        }
        for (int x = 0; x <= 10; x++) w.setBlockState(base.add(x, -1, 0), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
        w.setBlockState(base.down(), LegacyMetaBlock.state(ConfigBlocks.blockStoneDevice, 9), 3);
        w.setBlockState(base.up(), LegacyMetaBlock.state(ConfigBlocks.blockStoneDevice, 11), 3);
        w.setBlockState(base, LegacyMetaBlock.state(ConfigBlocks.blockAiry, 5), 3);
        for (int x : new int[]{3, 6}) {
            w.setBlockState(base.add(x, 0, 0), LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 14), 3);
            if (w.getTileEntity(base.add(x, 0, 0)) instanceof com.electrifiedded.thaumcraft4.tiles.TileVisRelay r) r.orientation = 1;
        }
        w.setBlockState(base.add(9, 0, 0), LegacyMetaBlock.state(ConfigBlocks.blockTable, 15), 3);
        w.setBlockState(base.add(9, 1, 0), LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 2), 3);
        ItemStack wand = ResearchStacks.wand("thaumium", "greatwood", false);
        if (w.getTileEntity(base.add(9, 0, 0)) instanceof TileArcaneWorkbench t) t.setInventorySlotContents(10, wand);
        return "visnet built at " + base + ": node=" + w.getTileEntity(base) + " relay=" + w.getTileEntity(base.add(3, 0, 0)) + " charger=" + w.getTileEntity(base.add(9, 1, 0));
    }


    /** 6.5: stabilizer + node + powered transducer; runs 1001 transducer ticks -> energized node; "revert" then unpowers it back to a node */
    static String transducer(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos n = p.getPosition().add(-6, 1, 8);
        for (int y = -2; y <= 2; y++) for (int x = -1; x <= 1; x++) w.setBlockToAir(n.add(x, y, 0));
        w.setBlockState(n.down(), LegacyMetaBlock.state(ConfigBlocks.blockStoneDevice, 9), 3);
        com.electrifiedded.thaumcraft4.world.ThaumcraftWorldGenerator.createRandomNodeAt(w, n.getX(), n.getY(), n.getZ(), w.rand, false, false, false);
        w.setBlockState(n.up(), LegacyMetaBlock.state(ConfigBlocks.blockStoneDevice, 11), 3);
        w.setBlockState(n.up().east(), net.minecraft.init.Blocks.REDSTONE_BLOCK.getDefaultState(), 3);
        if (!(w.getTileEntity(n.up()) instanceof com.electrifiedded.thaumcraft4.tiles.TileNodeConverter c)) return "no transducer tile";
        c.checkStatus();
        int status1 = c.status;
        if (w.getTileEntity(n) instanceof com.electrifiedded.thaumcraft4.tiles.TileNode node) node.checkLock();
        byte lock = w.getTileEntity(n) instanceof com.electrifiedded.thaumcraft4.tiles.TileNode node ? node.getLock() : -1;
        for (int i = 0; i < 1002 && w.getTileEntity(n.up()) == c; i++) c.updateEntity();
        String r = "transducer: status=" + status1 + " lock=" + lock + " -> below meta=" + LegacyMetaBlock.meta(w, n) + " tile=" + w.getTileEntity(n)
                + " status now=" + c.status + " count=" + c.count;
        w.neighborChanged(n, net.minecraft.init.Blocks.STONE, n.up());
        r += " | after neighbour update: " + w.getTileEntity(n);
        w.setBlockToAir(n.up().east());
        for (int i = 0; i < 1000; i++) c.updateEntity();
        return r + " | unpowered -> meta=" + LegacyMetaBlock.meta(w, n) + " tile=" + w.getTileEntity(n) + " status=" + c.status;
    }

    /** 6.6: node + wand pedestal (+ focus) with an empty wand; ticks the pedestal 100 times and reports the wand's vis */
    static String wandPedestal(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos n = p.getPosition().add(-10, 1, 8), ped = n.add(3, -1, 0);
        for (int x = -1; x <= 4; x++) for (int y = -1; y <= 2; y++) w.setBlockToAir(n.add(x, y, 0));
        com.electrifiedded.thaumcraft4.world.ThaumcraftWorldGenerator.createRandomNodeAt(w, n.getX(), n.getY(), n.getZ(), w.rand, false, false, false);
        w.setBlockState(ped, LegacyMetaBlock.state(ConfigBlocks.blockStoneDevice, 5), 3);
        boolean focus = a.length > 3 && a[3].equals("focus");
        if (focus) w.setBlockState(ped.up(), LegacyMetaBlock.state(ConfigBlocks.blockStoneDevice, 8), 3);
        if (!(w.getTileEntity(ped) instanceof com.electrifiedded.thaumcraft4.tiles.TileWandPedestal t)) return "no wand pedestal tile";
        ItemStack wand = ResearchStacks.wand("gold", "greatwood", false);
        t.setInventorySlotContents(0, wand);
        String before = w.getTileEntity(n) instanceof com.electrifiedded.thaumcraft4.api.nodes.INode nd ? nd.getAspects().toString() : "no node";
        for (int i = 0; i < 100; i++) t.updateEntity();
        ItemStack s = t.getStackInSlot(0);
        StringBuilder vis = new StringBuilder();
        for (Aspect as : Aspect.getPrimalAspects()) vis.append(as.getTag()).append('=').append(((ItemWandCasting) s.getItem()).getVis(s, as)).append(' ');
        String after = w.getTileEntity(n) instanceof com.electrifiedded.thaumcraft4.api.nodes.INode nd2 ? nd2.getAspects().toString() : "no node";
        return "wandped focus=" + focus + " node before=" + before + " after=" + after + " wand vis: " + vis + " comparator=" + ConfigBlocks.blockStoneDevice.getComparatorInputOverride(w.getBlockState(ped), w, ped);
    }

    /** 8.1: node jar multiblock -> jarred node -> item drop -> placed again -> wand release; brain jar eating XP orbs */
    static String jars(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos o = p.getPosition().add(-14, 1, 12);
        for (int x = -1; x <= 4; x++) for (int y = -1; y <= 4; y++) for (int z = -1; z <= 4; z++) w.setBlockToAir(o.add(x, y, z));
        BlockPos node = o.add(1, 0, 1);
        for (int yy = 0; yy < 4; yy++) for (int xx = 0; xx < 3; xx++) for (int zz = 0; zz < 3; zz++) {
            BlockPos q = o.add(xx, 2 - yy, zz);
            if (yy == 0) w.setBlockState(q, net.minecraft.init.Blocks.WOODEN_SLAB.getDefaultState(), 3);
            else if (!q.equals(node)) w.setBlockState(q, net.minecraft.init.Blocks.GLASS.getDefaultState(), 3);
        }
        com.electrifiedded.thaumcraft4.world.ThaumcraftWorldGenerator.createRandomNodeAt(w, node.getX(), node.getY(), node.getZ(), w.rand, false, false, false);
        String before = w.getTileEntity(node) instanceof com.electrifiedded.thaumcraft4.api.nodes.INode n ? n.getAspects() + " " + n.getNodeType() : "no node";
        boolean fit = com.electrifiedded.thaumcraft4.items.wands.WandTriggers.fitNodeJar(w, o.getX(), o.getY(), o.getZ());
        if (fit) com.electrifiedded.thaumcraft4.items.wands.WandTriggers.replaceNodeJar(w, o.getX(), o.getY(), o.getZ());
        String jarred = w.getTileEntity(node) + (w.getTileEntity(node) instanceof com.electrifiedded.thaumcraft4.tiles.TileJarNode j ? " " + j.getAspects() + " " + j.getNodeType() + " glassLeft=" + (w.getBlockState(o).getBlock() != net.minecraft.init.Blocks.AIR) : "");
        java.util.List<ItemStack> drops = ConfigBlocks.blockJar.getDrops(w, node, w.getBlockState(node), 0);
        String drop = drops.isEmpty() ? "none" : drops.get(0).getItem().getRegistryName() + " " + drops.get(0).getTagCompound();
        w.setBlockToAir(node);
        w.setBlockState(node.down(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
        if (!drops.isEmpty()) p.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, drops.get(0));
        if (!drops.isEmpty()) drops.get(0).onItemUse(p, w, node.down(), net.minecraft.util.EnumHand.MAIN_HAND, net.minecraft.util.EnumFacing.UP, 0.5F, 1, 0.5F);
        String replaced = w.getTileEntity(node) + (w.getTileEntity(node) instanceof com.electrifiedded.thaumcraft4.tiles.TileJarNode j3 ? " " + j3.getAspects() : "");
        String released = "n/a";
        if (w.getTileEntity(node) instanceof com.electrifiedded.thaumcraft4.tiles.TileJarNode j2) {
            j2.onWandRightClick(w, ResearchStacks.wand("iron", "wood", false), p, node.getX(), node.getY(), node.getZ(), 1, 2);
            released = w.getTileEntity(node) instanceof com.electrifiedded.thaumcraft4.tiles.TileNode tn ? "TileNode " + tn.getAspects() : String.valueOf(w.getTileEntity(node));
        }
        // brain
        BlockPos b = o.add(3, 0, 3);
        w.setBlockState(b, LegacyMetaBlock.state(ConfigBlocks.blockJar, 1), 3);
        for (int i = 0; i < 5; i++) w.spawnEntity(new net.minecraft.entity.item.EntityXPOrb(w, b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5, 7));
        int xp = -1;
        if (w.getTileEntity(b) instanceof com.electrifiedded.thaumcraft4.tiles.TileJarBrain br) { br.updateEntity(); xp = br.xp; }
        return "jars: fit=" + fit + " node before=" + before + " | jarred=" + jarred + " | drop=" + drop + " | placed=" + replaced + " | released=" + released
                + " | brain xp=" + xp + " enchantBonus=" + ConfigBlocks.blockJar.getEnchantPowerBonus(w, b) + " comparator=" + ConfigBlocks.blockJar.getComparatorInputOverride(w.getBlockState(b), w, b);
    }

    /** 7.3: builds an infusion altar (central pedestal, matrix, 4 pillars, 4 outer pedestals), registers a test recipe stick + 2 cobblestone -> diamond and runs the cycles */
    static String infusion(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos base = p.getPosition().add(4, 0, 12);
        net.minecraft.block.Block sd = ConfigBlocks.blockStoneDevice;
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            w.setBlockState(base.add(x, -1, z), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            for (int y = 0; y <= 4; y++) w.setBlockToAir(base.add(x, y, z));
        }
        w.setBlockState(base, LegacyMetaBlock.state(sd, 1), 3);
        w.setBlockState(base.up(2), LegacyMetaBlock.state(sd, 2), 3);
        int o = 2;
        for (int[] c : new int[][]{{1, 1}, {1, -1}, {-1, -1}, {-1, 1}}) {
            w.setBlockState(base.add(c[0], 0, c[1]), LegacyMetaBlock.state(sd, 3), 3);
            w.setBlockState(base.add(c[0], 1, c[1]), LegacyMetaBlock.state(sd, 4), 3);
            if (w.getTileEntity(base.add(c[0], 0, c[1])) instanceof com.electrifiedded.thaumcraft4.tiles.TileInfusionPillar t) t.orientation = (byte) o++;
        }
        BlockPos[] outer = {base.add(3, 0, 0), base.add(-3, 0, 0), base.add(0, 0, 3), base.add(0, 0, -3)};
        for (BlockPos q : outer) w.setBlockState(q, LegacyMetaBlock.state(sd, 1), 3);
        com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe r = ThaumcraftApi.addInfusionCraftingRecipe("", new ItemStack(net.minecraft.init.Items.DIAMOND),
                0, new com.electrifiedded.thaumcraft4.api.aspects.AspectList().add(Aspect.AIR, 3), new ItemStack(net.minecraft.init.Items.STICK),
                new ItemStack[]{new ItemStack(net.minecraft.init.Blocks.COBBLESTONE), new ItemStack(net.minecraft.init.Blocks.COBBLESTONE)});
        ((com.electrifiedded.thaumcraft4.tiles.TilePedestal) w.getTileEntity(base)).setInventorySlotContents(0, new ItemStack(net.minecraft.init.Items.STICK));
        ((com.electrifiedded.thaumcraft4.tiles.TilePedestal) w.getTileEntity(outer[0])).setInventorySlotContents(0, new ItemStack(net.minecraft.init.Blocks.COBBLESTONE));
        ((com.electrifiedded.thaumcraft4.tiles.TilePedestal) w.getTileEntity(outer[1])).setInventorySlotContents(0, new ItemStack(net.minecraft.init.Blocks.COBBLESTONE));
        BlockPos jp = base.add(5, 1, 0);
        w.setBlockState(jp, LegacyMetaBlock.state(ConfigBlocks.blockJar, 0), 3);
        com.electrifiedded.thaumcraft4.tiles.TileJarFillable jar = (com.electrifiedded.thaumcraft4.tiles.TileJarFillable) w.getTileEntity(jp);
        jar.addToContainer(Aspect.AIR, 10);
        if (!(w.getTileEntity(base.up(2)) instanceof com.electrifiedded.thaumcraft4.tiles.TileInfusionMatrix m)) return "no matrix tile";
        boolean valid = m.validLocation();
        m.active = true;
        m.craftingStart(p);
        int cycles = 0;
        while (m.crafting && cycles < 300) { m.craftCycle(); cycles++; }
        String res = String.valueOf(((com.electrifiedded.thaumcraft4.tiles.TilePedestal) w.getTileEntity(base)).getStackInSlot(0));
        String o0 = String.valueOf(((com.electrifiedded.thaumcraft4.tiles.TilePedestal) w.getTileEntity(outer[0])).getStackInSlot(0));
        ThaumcraftApi.getCraftingRecipes().remove(r);
        return "infusion at " + base + ": valid=" + valid + " symmetry=" + m.symmetry + " instability=" + m.instability + " cycles=" + cycles + " crafting=" + m.crafting + " centre=" + res + " outer0=" + o0 + " jarAir=" + jar.amount;
    }


    /** 8.2: jar A (30 air) - 4 tubes (valve in the middle) - labelled jar B; `tubes check` reports the amounts after the flow ran */
    static String tubes(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos base = p.getPosition().add(4, 0, -12);
        boolean check = a.length > 3 && a[3].equals("check");
        com.electrifiedded.thaumcraft4.tiles.TileJarFillable ja, jb;
        if (!check) {
            for (int x = -1; x <= 6; x++) for (int y = -1; y <= 3; y++) w.setBlockToAir(base.add(x, y, 0));
            for (int x = -1; x <= 6; x++) w.setBlockState(base.add(x, -1, 0), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            w.setBlockState(base, LegacyMetaBlock.state(ConfigBlocks.blockJar, 0), 3);
            w.setBlockState(base.add(5, 0, 0), LegacyMetaBlock.state(ConfigBlocks.blockJar, 0), 3);
            for (int x = 0; x <= 5; x++) w.setBlockState(base.add(x, 1, 0), LegacyMetaBlock.state(ConfigBlocks.blockTube, x == 2 ? 1 : 0), 3);
            ja = (com.electrifiedded.thaumcraft4.tiles.TileJarFillable) w.getTileEntity(base);
            jb = (com.electrifiedded.thaumcraft4.tiles.TileJarFillable) w.getTileEntity(base.add(5, 0, 0));
            ja.addToContainer(Aspect.AIR, 30);
            jb.aspectFilter = Aspect.AIR;
            jb.aspect = Aspect.AIR;
            return "tubes built at " + base + " jarA=" + ja.amount + " jarB=" + jb.amount;
        }
        ja = (com.electrifiedded.thaumcraft4.tiles.TileJarFillable) w.getTileEntity(base);
        jb = (com.electrifiedded.thaumcraft4.tiles.TileJarFillable) w.getTileEntity(base.add(5, 0, 0));
        return "tubes: jarA=" + ja.amount + " jarB=" + jb.amount + " tube1 suction=" + ((com.electrifiedded.thaumcraft4.tiles.TileTube) w.getTileEntity(base.add(1, 1, 0))).getSuctionAmount(null)
                + " valveFlow=" + ((com.electrifiedded.thaumcraft4.tiles.TileTubeValve) w.getTileEntity(base.add(2, 1, 0))).allowFlow;
    }


    /** 8.3: furnace (cobblestone + coal) with an alembic above; `furnace check` reports furnace vis, alembic content */
    static String furnace(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos base = p.getPosition().add(4, 0, -16);
        boolean check = a.length > 3 && a[3].equals("check");
        if (!check) {
            for (int y = -1; y <= 4; y++) for (int x = -1; x <= 1; x++) w.setBlockToAir(base.add(x, y, 0));
            w.setBlockState(base.down(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            w.setBlockState(base, LegacyMetaBlock.state(ConfigBlocks.blockStoneDevice, 0), 3);
            w.setBlockState(base.up(), LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 1), 3);
            com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnace f = (com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnace) w.getTileEntity(base);
            f.setInventorySlotContents(0, new ItemStack(net.minecraft.init.Items.IRON_INGOT, 8));
            f.setInventorySlotContents(1, new ItemStack(net.minecraft.init.Items.COAL, 8));
            return "furnace built at " + base;
        }
        com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnace f = (com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnace) w.getTileEntity(base);
        com.electrifiedded.thaumcraft4.tiles.TileAlembic al = (com.electrifiedded.thaumcraft4.tiles.TileAlembic) w.getTileEntity(base.up());
        return "furnace: burn=" + f.furnaceBurnTime + " cook=" + f.furnaceCookTime + "/" + f.smeltTime + " vis=" + f.vis + " iron=" + f.getStackInSlot(0).getCount()
                + " alembic=" + al.aspect + "x" + al.amount;
    }


    /** 8.3c: jar (10 METAL) below a centrifuge (tube meta 2) below a tube-less jar: `centrifuge check` reports the in/out aspects */
    static String centrifuge(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos base = p.getPosition().add(4, 0, -20);
        boolean check = a.length > 3 && a[3].equals("check");
        if (!check) {
            for (int y = -1; y <= 4; y++) w.setBlockToAir(base.add(0, y, 0));
            w.setBlockState(base.down(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            w.setBlockState(base, LegacyMetaBlock.state(ConfigBlocks.blockJar, 0), 3);
            w.setBlockState(base.up(), LegacyMetaBlock.state(ConfigBlocks.blockTube, 2), 3);
            w.setBlockState(base.up(2), LegacyMetaBlock.state(ConfigBlocks.blockJar, 0), 3);
            ((com.electrifiedded.thaumcraft4.tiles.TileJarFillable) w.getTileEntity(base)).addToContainer(Aspect.METAL, 10);
            return "centrifuge built at " + base;
        }
        com.electrifiedded.thaumcraft4.tiles.TileCentrifuge c = (com.electrifiedded.thaumcraft4.tiles.TileCentrifuge) w.getTileEntity(base.up());
        com.electrifiedded.thaumcraft4.tiles.TileJarFillable in = (com.electrifiedded.thaumcraft4.tiles.TileJarFillable) w.getTileEntity(base);
        com.electrifiedded.thaumcraft4.tiles.TileJarFillable out = (com.electrifiedded.thaumcraft4.tiles.TileJarFillable) w.getTileEntity(base.up(2));
        return "centrifuge: in=" + c.aspectIn + " out=" + c.aspectOut + " jarBelow=" + in.amount + " jarAbove=" + out.amount + "/" + out.aspect;
    }


    /** 8.3d: reservoir (facing west) next to an alembic holding 5 FIRE; `reservoir check` */
    static String reservoir(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos base = p.getPosition().add(4, 0, -24);
        boolean check = a.length > 3 && a[3].equals("check");
        if (!check) {
            for (int x = -1; x <= 2; x++) w.setBlockToAir(base.add(x, 0, 0));
            w.setBlockState(base.down(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            w.setBlockState(base, ConfigBlocks.blockEssentiaReservoir.getDefaultState(), 3);
            w.setBlockState(base.west(), LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 1), 3);
            ((com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir) w.getTileEntity(base)).facing = net.minecraft.util.EnumFacing.WEST;
            ((com.electrifiedded.thaumcraft4.tiles.TileAlembic) w.getTileEntity(base.west())).addToContainer(Aspect.FIRE, 5);
            return "reservoir built at " + base;
        }
        com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir r = (com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir) w.getTileEntity(base);
        return "reservoir: " + r.essentia.visSize() + " alembic=" + ((com.electrifiedded.thaumcraft4.tiles.TileAlembic) w.getTileEntity(base.west())).amount;
    }


    /** 8.3e: crucible + thaumatorium (lava two below) fed by an alembic; picks the first single-aspect crucible recipe; `thaumatorium check` */
    static String thaumatorium(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos base = p.getPosition().add(4, 1, -28);
        boolean check = a.length > 3 && a[3].equals("check");
        if (!check) {
            for (int y = -3; y <= 4; y++) for (int x = -2; x <= 2; x++) w.setBlockToAir(base.add(x, y, 0));
            w.setBlockState(base.down(3), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            w.setBlockState(base.down(1), net.minecraft.init.Blocks.LAVA.getDefaultState(), 3);
            w.setBlockState(base, LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 0), 3);
            w.setBlockState(base.up(), LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 10), 3);
            w.setBlockState(base.up(2), LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 11), 3);
            w.setBlockState(base.up().west(), LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 1), 3);
            com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe pick = null;
            for (Object o : com.electrifiedded.thaumcraft4.api.ThaumcraftApi.getCraftingRecipes())
                if (o instanceof com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe r && r.aspects.size() == 1 && r.catalyst instanceof ItemStack cs && !cs.isEmpty()) { pick = r; break; }
            if (pick == null) return "no single-aspect crucible recipe";
            com.electrifiedded.thaumcraft4.tiles.TileThaumatorium t = (com.electrifiedded.thaumcraft4.tiles.TileThaumatorium) w.getTileEntity(base.up());
            t.recipeHash.add(pick.hash);
            t.recipeEssentia.add(pick.aspects.copy());
            t.recipePlayer.add(p.getName());
            t.setInventorySlotContents(0, ((ItemStack) pick.catalyst).copy());
            Aspect asp = pick.aspects.getAspects()[0];
            ((com.electrifiedded.thaumcraft4.tiles.TileAlembic) w.getTileEntity(base.up().west())).addToContainer(asp, Math.min(32, pick.aspects.getAmount(asp)));
            return "thaumatorium built at " + base + " recipe " + pick.getRecipeOutput() + " needs " + pick.aspects.getAmount(asp) + " " + asp + " (alembic holds " + Math.min(32, pick.aspects.getAmount(asp)) + ")";
        }
        com.electrifiedded.thaumcraft4.tiles.TileThaumatorium t = (com.electrifiedded.thaumcraft4.tiles.TileThaumatorium) w.getTileEntity(base.up());
        long items = w.getEntitiesWithinAABB(net.minecraft.entity.item.EntityItem.class, new net.minecraft.util.math.AxisAlignedBB(base.add(-3, -1, -3), base.add(4, 4, 4))).size();
        return "thaumatorium: ess=" + t.essentia.visSize() + " input=" + t.inputStack + " items near=" + items + " top=" + (w.getTileEntity(base.up(2)) != null);
    }

    static String run(EntityPlayer p, String[] a) throws CommandException {
        if (a.length < 3) throw new CommandException("arcane list | craft <result item registry name>");
        if (a[2].equals("list")) {
            StringBuilder b = new StringBuilder();
            int n = 0;
            for (Object o : ThaumcraftApi.getCraftingRecipes()) if (o instanceof IArcaneRecipe r) {
                n++;
                if (r.getRecipeOutput() != null && !r.getRecipeOutput().isEmpty()) b.append(r.getRecipeOutput().getItem().getRegistryName()).append(' ');
            }
            return "arcane recipes: " + n + " -> " + b;
        }
        if (a[2].equals("crucible")) return crucible(p, a);
        if (a[2].equals("visnet")) return visnet(p, a);
        if (a[2].equals("transducer")) return transducer(p, a);
        if (a[2].equals("wandped")) return wandPedestal(p, a);
        if (a[2].equals("jars")) return jars(p, a);
        if (a[2].equals("phial")) {
            World w = p.world;
            BlockPos j = p.getPosition().add(5, 0, 5);
            w.setBlockState(j, LegacyMetaBlock.state(ConfigBlocks.blockJar, 0), 3);
            com.electrifiedded.thaumcraft4.tiles.TileJarFillable jar = (com.electrifiedded.thaumcraft4.tiles.TileJarFillable) w.getTileEntity(j);
            jar.addToContainer(com.electrifiedded.thaumcraft4.api.aspects.Aspect.FIRE, 20);
            net.minecraft.item.Item ph = com.electrifiedded.thaumcraft4.config.ConfigItems.itemEssence;
            p.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, new ItemStack(ph, 2, 0));
            Object r1 = ph.onItemUseFirst(p, w, j, net.minecraft.util.EnumFacing.UP, 0.5F, 1, 0.5F, net.minecraft.util.EnumHand.MAIN_HAND);
            int after1 = jar.amount;
            ItemStack full = ItemStack.EMPTY;
            for (ItemStack s : p.inventory.mainInventory) if (s.getItem() == ph && s.getMetadata() == 1) full = s;
            String fullS = full + " " + full.getTagCompound();
            p.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, full.copy());
            full.setCount(0);
            Object r2 = ph.onItemUseFirst(p, w, j, net.minecraft.util.EnumFacing.UP, 0.5F, 1, 0.5F, net.minecraft.util.EnumHand.MAIN_HAND);
            long recipes = net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValuesCollection().stream().filter(r -> r.getRecipeOutput().getItem() == ph).count();
            return "phial: take=" + r1 + " jar=" + after1 + " got=" + fullS + " | pour=" + r2 + " jar=" + jar.amount + " | recipes->phial=" + recipes;
        }
        if (a[2].equals("dye")) {
            net.minecraft.inventory.InventoryCrafting inv = new net.minecraft.inventory.InventoryCrafting(new net.minecraft.inventory.Container() {
                @Override public boolean canInteractWith(EntityPlayer pl) { return true; }
            }, 3, 3);
            inv.setInventorySlotContents(0, new ItemStack(com.electrifiedded.thaumcraft4.config.ConfigItems.itemChestRobe));
            inv.setInventorySlotContents(1, new ItemStack(net.minecraft.init.Items.DYE, 1, 1));
            net.minecraft.item.crafting.IRecipe r = net.minecraft.item.crafting.CraftingManager.findMatchingRecipe(inv, p.world);
            ItemStack out = r == null ? ItemStack.EMPTY : r.getCraftingResult(inv);
            return "dye: recipe=" + (r == null ? null : r.getRegistryName()) + " out=" + out + " nbt=" + out.getTagCompound();
        }
        if (a[2].equals("infusion")) return infusion(p, a);
        if (a[2].equals("tubes")) return tubes(p, a);
        if (a[2].equals("furnace")) return furnace(p, a);
        if (a[2].equals("thaumatorium")) return thaumatorium(p, a);
        if (a[2].equals("reservoir")) return reservoir(p, a);
        if (a[2].equals("centrifuge")) return centrifuge(p, a);
        if (a[2].equals("decon")) return decon(p, a);
        if (a[2].equals("construct")) return construct(p, a);
        if (a[2].equals("infernal")) return infernal(p, a);
        if (a[2].equals("bellows")) return bellows(p, a);
        if (a[2].equals("ear")) return ear(p, a);
        if (a[2].equals("mirrors")) return mirrors(p, a);
        if (a[2].equals("hungry")) return hungry(p);
        if (a[2].equals("spa")) return spa(p);
        if (a[2].equals("scrubber")) return scrubber(p);
        if (a[2].equals("harness")) return harness(p);
        if (a[2].equals("focuskey")) return focuskey(p);
        if (a[2].equals("banner")) return banner(p);
        if (a[2].equals("bore")) return bore(p);
        if (a[2].equals("golem")) return golem(p, a);
        if (a[2].equals("plate")) return plate(p, a);
        if (a[2].equals("lamps")) return lamps(p, a);
        if (a[2].equals("focal")) return focal(p, a);
        if (a[2].equals("fxdoor")) return fxdoor(p, a);
        if (!a[2].equals("craft") || a.length < 4) throw new CommandException("arcane craft <result registry name>");
        ShapedArcaneRecipe rec = null;
        for (Object o : ThaumcraftApi.getCraftingRecipes())
            if (o instanceof ShapedArcaneRecipe s && String.valueOf(s.output.getItem().getRegistryName()).equals(a[3])) { rec = s; break; }
        if (rec == null) return "no shaped arcane recipe for " + a[3];
        World w = p.world;
        BlockPos pos = p.getPosition().add(2, 0, 0);
        w.setBlockState(pos, LegacyMetaBlock.state(ConfigBlocks.blockTable, 15), 3);
        if (!(w.getTileEntity(pos) instanceof TileArcaneWorkbench t)) return "no workbench tile: " + w.getTileEntity(pos);
        if (!rec.research.isEmpty()) Knowledge.completeResearch(p, rec.research);
        ItemStack wand = ResearchStacks.wand("thaumium", "greatwood", false);
        ItemWandCasting wc = (ItemWandCasting) wand.getItem();
        for (Aspect as : Aspect.getPrimalAspects()) wc.addVis(wand, as, 100000, true);
        t.setInventorySlotContents(10, wand);
        for (int y = 0; y < rec.height; y++)
            for (int x = 0; x < rec.width; x++) {
                Object in = rec.input[x + y * rec.width];
                ItemStack st = in instanceof ItemStack s ? s.copy() : in instanceof List<?> l && !l.isEmpty() ? ((ItemStack) l.get(0)).copy() : ItemStack.EMPTY;
                if (st.getMetadata() == 32767) st.setItemDamage(0);
                st.setCount(2);
                t.setInventorySlotContents(x + y * 3, st);
            }
        if (a.length > 4 && a[4].equals("open")) {
            p.openGui(com.electrifiedded.thaumcraft4.Thaumcraft4.instance, BlockTable.GUI_ARCANE_WORKBENCH, w, pos.getX(), pos.getY(), pos.getZ());
            return "opened arcane workbench GUI at " + pos;
        }
        ContainerArcaneWorkbench c = new ContainerArcaneWorkbench(p.inventory, t);
        ItemStack res = c.getSlot(0).getStack().copy();
        net.minecraft.nbt.NBTTagCompound before = wand.getTagCompound().copy();
        ItemStack taken = c.slotClick(0, 0, ClickType.PICKUP, p);
        ItemStack cursor = p.inventory.getItemStack();
        StringBuilder left = new StringBuilder();
        for (int i = 0; i < 9; i++) left.append(t.getStackInSlot(i).isEmpty() ? "-" : String.valueOf(t.getStackInSlot(i).getCount())).append(' ');
        StringBuilder vis = new StringBuilder();
        for (Aspect as : Aspect.getPrimalAspects()) vis.append(as.getTag()).append('=').append(wc.getVis(t.getStackInSlot(10), as)).append(' ');
        return "craft " + a[3] + ": offered=" + res + " cursor=" + cursor + " grid=" + left + "vis=" + vis;
    }

    /** 8.4: deconstruction table (blockTable 14) with 64 diamonds; `decon check` reports aspect/progress, `decon take` pools the aspect through the container */
    static String decon(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos base = p.getPosition().add(4, 0, -32);
        String mode = a.length > 3 ? a[3] : "build";
        if (mode.equals("build")) {
            w.setBlockToAir(base);
            w.setBlockState(base.down(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            w.setBlockState(base, LegacyMetaBlock.state(ConfigBlocks.blockTable, 14), 3);
            ((com.electrifiedded.thaumcraft4.tiles.TileDeconstructionTable) w.getTileEntity(base))
                    .setInventorySlotContents(0, new ItemStack(net.minecraft.init.Items.DIAMOND, 64));
            return "decon built at " + base;
        }
        com.electrifiedded.thaumcraft4.tiles.TileDeconstructionTable t = (com.electrifiedded.thaumcraft4.tiles.TileDeconstructionTable) w.getTileEntity(base);
        if (mode.equals("open")) {
            p.openGui(com.electrifiedded.thaumcraft4.Thaumcraft4.instance, com.electrifiedded.thaumcraft4.blocks.BlockTable.GUI_DECONSTRUCTION_TABLE, w, base.getX(), base.getY(), base.getZ());
            return "decon gui opened";
        }
        if (mode.equals("take")) {
            com.electrifiedded.thaumcraft4.container.ContainerDeconstructionTable c = new com.electrifiedded.thaumcraft4.container.ContainerDeconstructionTable(p.inventory, t);
            Aspect was = t.aspect;
            c.enchantItem(p, 1);
            return "decon take: " + was + " -> pool " + (was == null ? 0 : com.electrifiedded.thaumcraft4.research.KnowledgeCap.get(p).getAspectPool(was)) + " aspectNow=" + t.aspect;
        }
        return "decon: aspect=" + t.aspect + " breaktime=" + t.breaktime + " diamonds=" + t.getStackInSlot(0).getCount();
    }

    /** 8.4: bellows next to a crucible (nozzle facing it); `bellows check` counts it, then powers it with redstone and counts again */
    static String bellows(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos base = p.getPosition().add(4, 0, -36);
        w.setBlockState(base.down(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
        w.setBlockState(base, LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 0), 3);
        BlockPos b = base.east();
        w.setBlockState(b.down(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
        w.setBlockState(b, LegacyMetaBlock.state(ConfigBlocks.blockWoodenDevice, 0), 3);
        com.electrifiedded.thaumcraft4.tiles.TileBellows tb = (com.electrifiedded.thaumcraft4.tiles.TileBellows) w.getTileEntity(b);
        tb.orientation = (byte) net.minecraft.util.EnumFacing.WEST.getIndex();
        int unpowered = com.electrifiedded.thaumcraft4.util.Bellows.count(w, base, net.minecraft.util.EnumFacing.VALUES);
        tb.orientation = (byte) net.minecraft.util.EnumFacing.EAST.getIndex();
        int wrong = com.electrifiedded.thaumcraft4.util.Bellows.count(w, base, net.minecraft.util.EnumFacing.VALUES);
        tb.orientation = (byte) net.minecraft.util.EnumFacing.WEST.getIndex();
        w.setBlockState(b.east(), net.minecraft.init.Blocks.REDSTONE_BLOCK.getDefaultState(), 3);
        int powered = com.electrifiedded.thaumcraft4.util.Bellows.count(w, base, net.minecraft.util.EnumFacing.VALUES);
        w.setBlockToAir(b.east());
        return "bellows: facing=" + unpowered + " wrongWay=" + wrong + " powered=" + powered;
    }

    /** 8.4: Alchemical Construct built block by block (as the wand trigger does); `construct fill` processes diamonds, `construct check` reports, `construct break` knocks a frame part out */
    static String construct(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos c = p.getPosition().add(4, 0, -40);
        String mode = a.length > 3 ? a[3] : "build";
        net.minecraft.block.Block alch = ConfigBlocks.blockAlchemyFurnace;
        if (mode.equals("build")) {
            for (int x = -2; x <= 2; x++) for (int y = -1; y <= 3; y++) for (int z = -2; z <= 2; z++) w.setBlockToAir(c.add(x, y, z));
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) w.setBlockState(c.add(x, -1, z), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            w.setBlockState(c, LegacyMetaBlock.state(alch, 0), 3);
            for (net.minecraft.util.EnumFacing f : net.minecraft.util.EnumFacing.HORIZONTALS) {
                w.setBlockState(c.offset(f), LegacyMetaBlock.state(alch, 1), 3);
                w.setBlockState(c.offset(f).up(), LegacyMetaBlock.state(alch, 3), 3);
            }
            for (int dx = -1; dx <= 1; dx += 2) for (int dz = -1; dz <= 1; dz += 2) {
                w.setBlockState(c.add(dx, 0, dz), LegacyMetaBlock.state(alch, 4), 3);
                w.setBlockState(c.add(dx, 1, dz), LegacyMetaBlock.state(alch, 2), 3);
            }
            com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnaceAdvanced t = (com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnaceAdvanced) w.getTileEntity(c);
            t.heat = 500; t.power1 = 500; t.power2 = 500;
            return "construct built at " + c;
        }
        com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnaceAdvanced t = (com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnaceAdvanced) w.getTileEntity(c);
        if (mode.equals("fill")) {
            boolean ok = t.process(new ItemStack(net.minecraft.init.Items.DIAMOND));
            return "construct fill: processed=" + ok + " vis=" + t.vis + " heat=" + t.heat + " aspects=" + t.aspects.visSize();
        }
        if (mode.equals("break")) {
            w.destroyBlock(c.north().up(), false);
            return "construct break: frame part destroyed";
        }
        com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnaceAdvancedNozzle n = (com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnaceAdvancedNozzle) w.getTileEntity(c.north());
        if (t == null) return "construct: centre now " + w.getBlockState(c).getBlock().getRegistryName() + " north=" + w.getBlockState(c.north()).getBlock().getRegistryName() + "/" + LegacyMetaBlock.meta(w, c.north());
        int got = n.getEssentiaAmount(net.minecraft.util.EnumFacing.NORTH);
        int taken = got > 0 ? n.takeEssentia(n.getEssentiaType(net.minecraft.util.EnumFacing.NORTH), 1, net.minecraft.util.EnumFacing.NORTH) : -1;
        return "construct: vis=" + t.vis + " nozzleSees=" + got + " " + n.getEssentiaType(net.minecraft.util.EnumFacing.NORTH) + " taken=" + taken + " visNow=" + t.vis + " light=" + w.getBlockState(c).getLightValue(w, c);
    }

    /** 8.4: Infernal Furnace from the TC4 blueprint (lava centre, iron bars on the east), converted like the wand does; `infernal feed` smelts iron ore, `infernal check` reports, `infernal break` knocks a corner out */
    static String infernal(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos o = p.getPosition().add(8, 0, a.length > 4 ? Integer.parseInt(a[4]) : -44);
        String mode = a.length > 3 ? a[3] : "build";
        net.minecraft.block.Block ob = net.minecraft.init.Blocks.OBSIDIAN, nb = net.minecraft.init.Blocks.NETHER_BRICK;
        BlockPos centre = o.add(1, 1, 1);
        if (mode.equals("build") || mode.equals("raw")) {
            for (int x = -2; x <= 4; x++) for (int y = -1; y <= 4; y++) for (int z = -2; z <= 4; z++) w.setBlockToAir(o.add(x, y, z));
            for (int x = -2; x <= 4; x++) for (int z = -2; z <= 4; z++) w.setBlockState(o.add(x, -1, z), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            for (int y = 0; y < 3; y++) for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) {
                boolean corner = (x == 0 || x == 2) && (z == 0 || z == 2);
                boolean mid = x == 1 && z == 1;
                net.minecraft.block.Block b = mid ? (y == 0 ? net.minecraft.init.Blocks.AIR : y == 1 ? net.minecraft.init.Blocks.LAVA : ob) : corner ? nb : ob;
                if (y == 1 && x == 2 && z == 1) b = net.minecraft.init.Blocks.IRON_BARS;
                if (b != net.minecraft.init.Blocks.AIR) w.setBlockState(o.add(x, 2 - y, z), b.getDefaultState(), 3);
            }
            boolean fit = com.electrifiedded.thaumcraft4.items.wands.WandTriggers.fitArcaneFurnace(w, o.getX(), o.getY(), o.getZ());
            if (mode.equals("raw")) {
                // real player path: right click a side obsidian with a wand (vis per aspect from arg 5, default 100)
                int vis = a.length > 5 ? Integer.parseInt(a[5]) : 100;
                com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting wi = (com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting) com.electrifiedded.thaumcraft4.config.ConfigItems.itemWandCasting;
                ItemStack wand = WandTest.make("thaumium", "silverwood", false);
                for (com.electrifiedded.thaumcraft4.api.aspects.Aspect asp : com.electrifiedded.thaumcraft4.api.aspects.Aspect.getPrimalAspects()) wi.storeVis(wand, asp, vis * 100);
                p.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, wand);
                com.electrifiedded.thaumcraft4.research.Knowledge.completeResearch(p, "INFERNALFURNACE");
                BlockPos click = o.add(1, 2, 0);
                net.minecraft.util.EnumActionResult res = wi.onItemUseFirst(p, w, click, net.minecraft.util.EnumFacing.NORTH, 0.5F, 0.5F, 0.5F, net.minecraft.util.EnumHand.MAIN_HAND);
                return "infernal raw fit=" + fit + " click " + click + " -> " + res + " centre=" + w.getBlockState(centre).getBlock().getRegistryName()
                        + " wandFire=" + wi.getVis(wand, com.electrifiedded.thaumcraft4.api.aspects.Aspect.FIRE);
            }
            if (fit) com.electrifiedded.thaumcraft4.items.wands.WandTriggers.replaceArcaneFurnace(w, o.getX(), o.getY(), o.getZ());
            return "infernal built at " + o + " fit=" + fit + " centre=" + w.getBlockState(centre).getBlock().getRegistryName() + "/" + LegacyMetaBlock.meta(w, centre);
        }
        if (mode.equals("feed")) {
            com.electrifiedded.thaumcraft4.tiles.TileArcaneFurnace t = (com.electrifiedded.thaumcraft4.tiles.TileArcaneFurnace) w.getTileEntity(centre);
            boolean ok = t.addItemsToInventory(new ItemStack(net.minecraft.init.Blocks.IRON_ORE, 3));
            return "infernal feed: " + ok;
        }
        if (mode.equals("break")) {
            w.destroyBlock(o.add(0, 2, 0), false);
            return "infernal break";
        }
        com.electrifiedded.thaumcraft4.tiles.TileArcaneFurnace t = w.getTileEntity(centre) instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneFurnace f ? f : null;
        long items = w.getEntitiesWithinAABB(net.minecraft.entity.item.EntityItem.class, new net.minecraft.util.math.AxisAlignedBB(o.add(-3, -1, -3), o.add(6, 4, 6))).stream().filter(e -> e.getItem().getItem() == net.minecraft.init.Items.IRON_INGOT).count();
        // note: the dev server stops ticking tile entities ~15 s after boot when nobody is online (vanilla furnaces too)
        long blaze = w.getEntitiesWithinAABB(net.minecraft.entity.monster.EntityBlaze.class, new net.minecraft.util.math.AxisAlignedBB(o.add(-3, -1, -3), o.add(6, 4, 6))).size();
        int ingots = w.getEntitiesWithinAABB(net.minecraft.entity.item.EntityItem.class, new net.minecraft.util.math.AxisAlignedBB(o.add(-3, -1, -3), o.add(6, 4, 6))).stream()
                .filter(e -> e.getItem().getItem() == net.minecraft.init.Items.IRON_INGOT).mapToInt(e -> e.getItem().getCount()).sum();
        return "infernal: tile=" + (t != null) + (t != null ? " cook=" + t.furnaceCookTime + "/" + t.furnaceMaxCookTime + " facing=" + t.facingX + "," + t.facingZ : "") + " ingotStacks=" + items + " ingots=" + ingots + " blazes=" + blaze
                + " corner=" + w.getBlockState(o.add(0, 2, 0)).getBlock().getRegistryName();
    }

    /** 9.1: arcane ear + note block on stone; `ear trigger` plays the note block, `ear check` reads the ear (signal lasts 10 ticks, so send both in one RCON session) */
    static String ear(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos base = p.getPosition().add(4, 0, -44);
        String mode = a.length > 3 ? a[3] : "trigger";
        BlockPos ear = base, nb = base.add(6, 0, 0);
        if (mode.equals("trigger")) {
            for (BlockPos q : new BlockPos[]{ear, nb}) {
                w.setBlockState(q.down(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
                w.setBlockToAir(q.up());
            }
            w.setBlockState(ear, LegacyMetaBlock.state(ConfigBlocks.blockWoodenDevice, 1), 3);
            w.setBlockState(nb, net.minecraft.init.Blocks.NOTEBLOCK.getDefaultState(), 3);
            com.electrifiedded.thaumcraft4.tiles.TileSensor s = (com.electrifiedded.thaumcraft4.tiles.TileSensor) w.getTileEntity(ear);
            s.updateTone();
            s.note = 7;
            net.minecraft.tileentity.TileEntityNote tn = (net.minecraft.tileentity.TileEntityNote) w.getTileEntity(nb);
            tn.note = 7;
            tn.triggerNote(w, nb);
            return "ear trigger: tone=" + s.tone + " note=" + s.note;
        }
        com.electrifiedded.thaumcraft4.tiles.TileSensor s = (com.electrifiedded.thaumcraft4.tiles.TileSensor) w.getTileEntity(ear);
        int power = w.getStrongPower(ear);
        return "ear check: signal=" + s.redstoneSignal + " strongPower=" + power + " tone=" + s.tone;
    }

    /** 9.1: arcane pressure plate with a pig standing on it: modes 0/1/2 (everything / everyone but the owner / only the owner) */
    static String plate(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos pos = p.getPosition().add(4, 0, -48);
        w.setBlockState(pos.down(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
        w.setBlockState(pos, LegacyMetaBlock.state(ConfigBlocks.blockWoodenDevice, 2), 3);
        com.electrifiedded.thaumcraft4.tiles.TileArcanePressurePlate t = (com.electrifiedded.thaumcraft4.tiles.TileArcanePressurePlate) w.getTileEntity(pos);
        t.owner = p.getName();
        net.minecraft.entity.passive.EntityPig pig = new net.minecraft.entity.passive.EntityPig(w);
        pig.setPosition(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        w.spawnEntity(pig);
        com.electrifiedded.thaumcraft4.blocks.BlockWoodenDevice b = (com.electrifiedded.thaumcraft4.blocks.BlockWoodenDevice) ConfigBlocks.blockWoodenDevice;
        StringBuilder sb = new StringBuilder("plate:");
        for (int mode = 0; mode < 3; mode++) {
            t.setting = (byte) mode;
            LegacyMetaBlock.setMeta(w, pos, 2, 2);
            b.onEntityCollidedWithBlock(w, pos.getX(), pos.getY(), pos.getZ(), pig);
            int afterStep = LegacyMetaBlock.meta(w, pos), power = w.getStrongPower(pos.down());
            b.updateTick(w, pos.getX(), pos.getY(), pos.getZ(), w.rand);
            sb.append(" mode").append(mode).append(" meta=").append(afterStep).append(" power(below)=").append(power);
        }
        pig.setDead();
        return sb.toString() + " (pig on the plate: expect meta 3,3,2)";
    }

    /** 9.1 lamps: light lamp ticks -> airy lights, break -> removed; growth lamp on wheat; fertility lamp on 2 cows */
    static String fxdoor(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos b = p.getPosition().add(30, 0, 30);
        StringBuilder sb = new StringBuilder("fxdoor:");
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            w.setBlockState(b.add(x, -1, z), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            for (int y = 0; y < 6; y++) w.setBlockToAir(b.add(x, y, z));
        }
        // door via the item
        ItemStack door = new ItemStack(com.electrifiedded.thaumcraft4.config.ConfigItems.itemArcaneDoor);
        net.minecraft.util.EnumActionResult r = door.getItem().onItemUse(p, w, b.down(), net.minecraft.util.EnumHand.MAIN_HAND, net.minecraft.util.EnumFacing.UP, 0.5F, 1.0F, 0.5F);
        sb.append(" place=").append(r);
        com.electrifiedded.thaumcraft4.tiles.TileOwned lo = w.getTileEntity(b) instanceof com.electrifiedded.thaumcraft4.tiles.TileOwned t1 ? t1 : null;
        com.electrifiedded.thaumcraft4.tiles.TileOwned up = w.getTileEntity(b.up()) instanceof com.electrifiedded.thaumcraft4.tiles.TileOwned t2 ? t2 : null;
        sb.append(" owners=").append(lo == null ? null : lo.owner).append('/').append(up == null ? null : up.owner);
        sb.append(" open0=").append(w.getBlockState(b));
        // owner can open, a stranger cannot
        net.minecraft.block.Block d = ConfigBlocks.blockArcaneDoor;
        d.onBlockActivated(w, b, w.getBlockState(b), p, net.minecraft.util.EnumHand.MAIN_HAND, net.minecraft.util.EnumFacing.NORTH, 0, 0, 0);
        sb.append(" ownerOpen=").append(w.getBlockState(b).getValue(net.minecraft.block.BlockDoor.OPEN));
        if (lo != null) lo.owner = "someoneElse";
        d.onBlockActivated(w, b, w.getBlockState(b), p, net.minecraft.util.EnumHand.MAIN_HAND, net.minecraft.util.EnumFacing.NORTH, 0, 0, 0);
        sb.append(" strangerOpen=").append(w.getBlockState(b).getValue(net.minecraft.block.BlockDoor.OPEN));
        // warding stone makes fences above
        BlockPos ws = b.add(3, 0, 0);
        w.setBlockState(ws.down(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
        w.setBlockState(ws, LegacyMetaBlock.state(ConfigBlocks.blockCosmeticSolid, 3), 3);
        if (w.getTileEntity(ws) instanceof com.electrifiedded.thaumcraft4.tiles.TileWardingStone t) for (int i = 0; i < 205; i++) t.updateEntity();
        else sb.append(" NO_WARDING_TILE");
        sb.append(" fence1=").append(w.getBlockState(ws.up()).getBlock().getRegistryName()).append(':').append(LegacyMetaBlock.meta(w, ws.up()))
          .append(" fence2=").append(LegacyMetaBlock.meta(w, ws.up(2)));
        // bloom turns a taint column back
        BlockPos fl = b.add(-3, 0, 0);
        w.setBlockState(fl, LegacyMetaBlock.state(ConfigBlocks.blockCustomPlant, 4), 3);
        sb.append(" bloomTile=").append(w.getTileEntity(fl) instanceof com.electrifiedded.thaumcraft4.tiles.TileEtherealBloom);
        sb.append(" (fx packets: visEffect/essentia sent via drain tests)");
        com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler.visEffect(w, b.getX(), b.getY(), b.getZ(), b.getX() + 5, b.getY(), b.getZ(), 2);
        return sb.toString();
    }

    static String focal(EntityPlayer p, String[] a) {
        net.minecraft.world.World w = p.world;
        BlockPos b = p.getPosition().add(0, 0, 6);
        w.setBlockState(b, LegacyMetaBlock.state(ConfigBlocks.blockStoneDevice, 13), 3);
        if (!(w.getTileEntity(b) instanceof com.electrifiedded.thaumcraft4.tiles.TileFocalManipulator t)) return "no focal tile";
        net.minecraft.item.Item f = com.electrifiedded.thaumcraft4.config.ConfigItems.itemFocusFire;
        if (f == null) return "no focus item";
        t.setInventorySlotContents(0, new net.minecraft.item.ItemStack(f));
        p.experienceLevel = 0;
        boolean noXp = t.startCraft(com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType.frugal.id, p);
        p.experienceLevel = 40;
        boolean ok = t.startCraft(com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType.frugal.id, p);
        String r = "focal: noXp=" + noXp + " ok=" + ok + " size=" + t.size + " levels=" + p.experienceLevel + " aspects=" + t.aspects.visSize();
        t.aspects = new com.electrifiedded.thaumcraft4.api.aspects.AspectList();
        t.size = 1;
        for (int i = 0; i < 5; i++) t.updateEntity();
        com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic fb = (com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic) f;
        return r + " | after finish: upgrades=" + java.util.Arrays.toString(fb.getAppliedUpgrades(t.getStackInSlot(0))) + " size=" + t.size;
    }

    static String lamps(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos base = p.getPosition().add(-40, 6, 40);
        StringBuilder sb = new StringBuilder("lamps:");
        // light lamp hanging under a stone block
        w.setBlockState(base.up(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
        w.setBlockState(base, LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 7), 3);
        com.electrifiedded.thaumcraft4.tiles.TileArcaneLamp l = (com.electrifiedded.thaumcraft4.tiles.TileArcaneLamp) w.getTileEntity(base);
        l.facing = net.minecraft.util.EnumFacing.UP;
        for (int i = 0; i < 400; i++) l.updateEntity();
        sb.append(" lights=").append(countLights(w, base)).append(" light=").append(w.getBlockState(base).getLightValue(w, base));
        w.setBlockToAir(base);
        sb.append(" afterBreak=").append(countLights(w, base));
        // growth lamp over farmland wheat
        BlockPos g = base.add(20, 0, 0);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            w.setBlockState(g.add(x, -3, z), net.minecraft.init.Blocks.FARMLAND.getDefaultState(), 3);
            w.setBlockState(g.add(x, -2, z), net.minecraft.init.Blocks.WHEAT.getDefaultState(), 3);
        }
        w.setBlockState(g.up(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
        w.setBlockState(g, LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 8), 3);
        com.electrifiedded.thaumcraft4.tiles.TileArcaneLampGrowth gl = (com.electrifiedded.thaumcraft4.tiles.TileArcaneLampGrowth) w.getTileEntity(g);
        gl.facing = net.minecraft.util.EnumFacing.UP;
        gl.charges = 100;
        w.checkLight(g);
        for (int i = 0; i < 300; i++) gl.updateEntity();
        int ages = 0;
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) ages += w.getBlockState(g.add(x, -2, z)).getValue(net.minecraft.block.BlockCrops.AGE);
        sb.append(" growth: charges=").append(gl.charges).append(" wheatAgeSum=").append(ages).append("/175 cropLight=").append(w.getLightFromNeighbors(g.add(0, -1, 0))).append(" light=").append(w.getBlockState(g).getLightValue(w, g));
        // fertility lamp + 2 cows
        BlockPos f = base.add(-20, 0, 0);
        w.setBlockState(f.up(), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
        w.setBlockState(f, LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 13), 3);
        com.electrifiedded.thaumcraft4.tiles.TileArcaneLampFertility fl = (com.electrifiedded.thaumcraft4.tiles.TileArcaneLampFertility) w.getTileEntity(f);
        fl.facing = net.minecraft.util.EnumFacing.UP;
        fl.charges = 4;
        java.util.List<net.minecraft.entity.passive.EntityCow> cows = new java.util.ArrayList<>();
        for (int i = 0; i < 2; i++) {
            net.minecraft.entity.passive.EntityCow c = new net.minecraft.entity.passive.EntityCow(w);
            c.setPosition(f.getX() + 0.5 + i, f.getY() - 2, f.getZ() + 0.5);
            w.spawnEntity(c);
            cows.add(c);
        }
        fl.updateEntity();
        sb.append(" fertility: charges=").append(fl.charges).append(" inLove=").append(cows.get(0).isInLove()).append(",").append(cows.get(1).isInLove());
        cows.forEach(net.minecraft.entity.Entity::setDead);
        return sb.append(" (expect lights>0, afterBreak=0, light 15, wheat grown, fertility charges=2 both in love)").toString();
    }

    private static int countLights(World w, BlockPos c) {
        int n = 0;
        for (BlockPos q : BlockPos.getAllInBoxMutable(c.add(-15, -15, -15), c.add(15, 15, 15)))
            if (w.getBlockState(q).getBlock() == ConfigBlocks.blockAiry && LegacyMetaBlock.meta(w, q) == 3) n++;
        return n;
    }

    private static final java.util.Map<String, BlockPos> GOLEM_ORIGIN = new java.util.HashMap<>();

    /** 11.5: golem regression. `arcane golem <gather|harvest|lumber|butcher|fill>` builds the scene and spawns the golem; `... check` (after ~20 s) reports the result */
    static String golem(EntityPlayer p, String[] a) {
        if (a.length < 4) return "golem: gather|harvest|lumber|butcher|fill [check]";
        String mode = a[3];
        boolean check = a.length > 4 && a[4].equals("check");
        World w = p.world;
        if (!check) GOLEM_ORIGIN.put(mode, p.getPosition().add(20, 0, 20 + "gather harvest lumber butcher fill".indexOf(mode) * 2));
        BlockPos o = GOLEM_ORIGIN.get(mode);
        if (o == null) return "golem: run setup first";
        BlockPos chest = o.add(2, 0, 0);
        if (!check) {
            for (int x = -3; x <= 14; x++) for (int z = -6; z <= 6; z++) for (int y = -1; y <= 6; y++)
                w.setBlockState(o.add(x, y, z), y == -1 ? net.minecraft.init.Blocks.GRASS.getDefaultState() : net.minecraft.init.Blocks.AIR.getDefaultState(), 2);
            for (net.minecraft.entity.Entity e : w.getEntitiesWithinAABB(net.minecraft.entity.item.EntityItem.class, new net.minecraft.util.math.AxisAlignedBB(o.add(-4, -2, -7), o.add(15, 7, 7)))) e.setDead();
            byte core;
            switch (mode) {
                case "gather": core = 2; break;
                case "harvest": core = 3; break;
                case "lumber": core = 7; break;
                case "butcher": core = 9; break;
                case "fill": core = 0; break;
                default: return "golem: unknown mode " + mode;
            }
            w.setBlockState(chest, net.minecraft.init.Blocks.CHEST.getDefaultState(), 3);
            if (mode.equals("fill")) {
                net.minecraft.tileentity.TileEntity te = w.getTileEntity(chest);
                if (te instanceof net.minecraft.inventory.IInventory inv) inv.setInventorySlotContents(0, new ItemStack(net.minecraft.init.Items.COAL, 10));
            }
            BlockPos home = o.add(3, 0, 0);
            if (mode.equals("gather")) for (int i = 0; i < 3; i++) w.spawnEntity(new net.minecraft.entity.item.EntityItem(w, o.getX() + 7.5, o.getY() + 1, o.getZ() + 0.5 + i, new ItemStack(net.minecraft.init.Items.STICK, 4)));
            if (mode.equals("harvest")) {
                for (int x = 5; x <= 9; x++) for (int z = -2; z <= 2; z++) {
                    w.setBlockState(o.add(x, -1, z), net.minecraft.init.Blocks.FARMLAND.getDefaultState(), 2);
                    w.setBlockState(o.add(x, 0, z), net.minecraft.init.Blocks.WHEAT.getDefaultState().withProperty(net.minecraft.block.BlockCrops.AGE, 7), 2);
                }
            }
            if (mode.equals("lumber")) {
                for (int x = 6; x <= 10; x += 2) for (int y = 0; y < 5; y++) w.setBlockState(o.add(x, y, 0), net.minecraft.init.Blocks.LOG.getDefaultState(), 2);
            }
            if (mode.equals("butcher")) for (int i = 0; i < 4; i++) {
                net.minecraft.entity.passive.EntityPig pig = new net.minecraft.entity.passive.EntityPig(w);
                pig.setPosition(o.getX() + 7.5 + i, o.getY(), o.getZ() + 0.5);
                w.spawnEntity(pig);
            }
            com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase g = new com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase(w, com.electrifiedded.thaumcraft4.entities.golems.EnumGolemType.IRON, false);
            g.setCore(core);
            g.setPosition(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
            g.setHomePosAndDistance(home, 32);
            g.setup(net.minecraft.util.EnumFacing.EAST.ordinal());
            w.spawnEntity(g);
            return "golem " + mode + ": spawned core " + core + " at " + home;
        }
        // check
        int items = 0, chestStacks = 0;
        net.minecraft.tileentity.TileEntity te = w.getTileEntity(chest);
        if (te instanceof net.minecraft.inventory.IInventory inv)
            for (int i = 0; i < inv.getSizeInventory(); i++) if (!inv.getStackInSlot(i).isEmpty()) { chestStacks++; items += inv.getStackInSlot(i).getCount(); }
        int wheat = 0, logs = 0, pigs = 0, drops = 0;
        for (BlockPos q : BlockPos.getAllInBox(o.add(-3, -1, -6), o.add(14, 6, 6))) {
            net.minecraft.block.Block b = w.getBlockState(q).getBlock();
            if (b == net.minecraft.init.Blocks.WHEAT && w.getBlockState(q).getValue(net.minecraft.block.BlockCrops.AGE) >= 7) wheat++;
            if (b == net.minecraft.init.Blocks.LOG) logs++;
        }
        for (net.minecraft.entity.passive.EntityPig e : w.getEntitiesWithinAABB(net.minecraft.entity.passive.EntityPig.class, new net.minecraft.util.math.AxisAlignedBB(o.add(-4, -2, -7), o.add(15, 7, 7)))) if (!e.isDead) pigs++;
        for (net.minecraft.entity.item.EntityItem e : w.getEntitiesWithinAABB(net.minecraft.entity.item.EntityItem.class, new net.minecraft.util.math.AxisAlignedBB(o.add(-4, -2, -7), o.add(15, 7, 7)))) drops += e.getItem().getCount();
        int golems = w.getEntitiesWithinAABB(com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase.class, new net.minecraft.util.math.AxisAlignedBB(o.add(-4, -2, -7), o.add(15, 7, 7))).size();
        return "golem " + mode + " check: golems=" + golems + " chestStacks=" + chestStacks + " chestItems=" + items + " ripeWheat=" + wheat + " logs=" + logs + " pigs=" + pigs + " looseItems=" + drops;
    }

    /** 9.2: linked item mirror pair (A -> B, item thrown into A comes out of B) + linked essentia mirror pair with a fire-filled jar in front of B; `mirrors check` */
    static String bore(EntityPlayer p) {
        World w = p.world;
        BlockPos o = p.getPosition().add(-10, 0, 10);
        for (int x = -4; x <= 4; x++) for (int z = -12; z <= 4; z++) for (int y = -1; y <= 6; y++)
            w.setBlockState(o.add(x, y, z), y <= -1 || (z <= -4 && y <= 5) ? net.minecraft.init.Blocks.STONE.getDefaultState() : net.minecraft.init.Blocks.AIR.getDefaultState(), 2);
        BlockPos base = o.add(0, 0, 0), bp = base.up();
        net.minecraft.block.state.IBlockState d4 = LegacyMetaBlock.state(ConfigBlocks.blockWoodenDevice, 4), d5 = LegacyMetaBlock.state(ConfigBlocks.blockWoodenDevice, 5);
        w.setBlockState(base, d4, 3);
        w.setBlockState(bp, d5, 3);
        w.setBlockState(base.east(), net.minecraft.init.Blocks.CHEST.getDefaultState(), 3);
        if (!(w.getTileEntity(base) instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneBoreBase tb) || !(w.getTileEntity(bp) instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneBore bore)) return "bore: no tiles";
        tb.orientation = net.minecraft.util.EnumFacing.EAST;
        bore.baseOrientation = net.minecraft.util.EnumFacing.UP;
        bore.setOrientation(net.minecraft.util.EnumFacing.NORTH, true);
        ItemStack focus = new ItemStack(com.electrifiedded.thaumcraft4.config.ConfigItems.itemFocusExcavation);
        bore.setInventorySlotContents(0, focus);
        bore.setInventorySlotContents(1, new ItemStack(net.minecraft.init.Items.IRON_PICKAXE));
        w.setBlockState(bp.up(), net.minecraft.init.Blocks.REDSTONE_BLOCK.getDefaultState(), 3);
        int dmg0 = bore.getStackInSlot(1).getItemDamage();
        for (int i = 0; i < 600; i++) bore.updateEntity();
        net.minecraft.tileentity.TileEntityChest chest = (net.minecraft.tileentity.TileEntityChest) w.getTileEntity(base.east());
        int items = 0;
        for (int i = 0; i < chest.getSizeInventory(); i++) items += chest.getStackInSlot(i).getCount();
        int air = 0;
        for (int z = -5; z >= -12; z--) for (int x = -2; x <= 2; x++) if (w.isAirBlock(o.add(x, 1, z))) air++;
        return "bore: powered=" + bore.gettingPower() + " focus=" + bore.hasFocus + " pick=" + bore.hasPickaxe + " chestItems=" + items + " airBlocksDug=" + air + " pickDamage=" + (bore.getStackInSlot(1).getItemDamage() - dmg0);
    }

    static String banner(EntityPlayer p) {
        World w = p.world;
        BlockPos pos = p.getPosition().add(5, 0, 5);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { w.setBlockState(pos.add(x, -1, z), net.minecraft.init.Blocks.STONE.getDefaultState(), 3); for (int y = 0; y <= 3; y++) w.setBlockToAir(pos.add(x, y, z)); }
        net.minecraft.util.EnumHand h = net.minecraft.util.EnumHand.MAIN_HAND;
        ItemStack st = new ItemStack(ConfigBlocks.blockWoodenDevice, 1, 8);
        st.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
        st.getTagCompound().setByte("color", (byte) 5);
        p.setHeldItem(h, st);
        net.minecraft.util.EnumActionResult ar = st.onItemUse(p, w, pos.down(), h, net.minecraft.util.EnumFacing.UP, 0.5F, 1F, 0.5F);
        // essence in hand -> emblem
        com.electrifiedded.thaumcraft4.api.aspects.AspectList al = new com.electrifiedded.thaumcraft4.api.aspects.AspectList().add(com.electrifiedded.thaumcraft4.api.aspects.Aspect.FIRE, 1);
        ItemStack ess = new ItemStack(com.electrifiedded.thaumcraft4.config.ConfigItems.itemEssence, 1, 1);
        ((com.electrifiedded.thaumcraft4.items.ItemEssence) ess.getItem()).setAspects(ess, al);
        p.setHeldItem(h, ess);
        boolean r = w.getBlockState(pos).getBlock().onBlockActivated(w, pos, w.getBlockState(pos), p, h, net.minecraft.util.EnumFacing.UP, 0.5F, 0.5F, 0.5F);
        com.electrifiedded.thaumcraft4.tiles.TileBanner t = w.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileBanner b ? b : null;
        return "banner: use=" + ar + " block=" + w.getBlockState(pos).getBlock().getRegistryName() + " tile=" + (t != null) + " color=" + (t == null ? "-" : t.getColor()) + " aspect=" + (t == null ? "-" : t.getAspect()) + " activated=" + r;
    }

    static String spa(EntityPlayer p) {
        World w = p.world;
        BlockPos pos = p.getPosition().add(6, 0, 6);
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            w.setBlockState(pos.add(x, -1, z), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            for (int y = 0; y <= 2; y++) w.setBlockToAir(pos.add(x, y, z));
        }
        w.setBlockState(pos, com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(ConfigBlocks.blockStoneDevice, 12), 3);
        if (!(w.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileSpa t)) return "spa: no tile";
        t.tank.fill(new net.minecraftforge.fluids.FluidStack(net.minecraftforge.fluids.FluidRegistry.WATER, 5000), true);
        t.setInventorySlotContents(0, new ItemStack(com.electrifiedded.thaumcraft4.config.ConfigItems.itemBathSalts, 3));
        BlockPos up = pos.up();
        for (int i = 0; i < 3 * 40 + 1; i++) t.updateEntity();
        t.updateEntity();
        return "spa: above=" + w.getBlockState(up).getBlock().getRegistryName() + " tank=" + t.tank.getFluidAmount() + " salts=" + t.getStackInSlot(0).getCount();
    }

    static String harness(EntityPlayer p) {
        ItemStack h = new ItemStack(com.electrifiedded.thaumcraft4.config.ConfigItems.itemHoverHarness);
        ItemStack jar = new ItemStack(com.electrifiedded.thaumcraft4.config.ConfigItems.itemJarFilled);
        ((com.electrifiedded.thaumcraft4.items.ItemJarFilled) jar.getItem()).setAspects(jar, new com.electrifiedded.thaumcraft4.api.aspects.AspectList().add(Aspect.ENERGY, 2));
        h.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
        h.getTagCompound().setTag("jar", jar.writeToNBT(new net.minecraft.nbt.NBTTagCompound()));
        int f0 = com.electrifiedded.thaumcraft4.items.armor.Hover.fuel(h);
        com.electrifiedded.thaumcraft4.items.armor.Hover.setHover(p.getEntityId(), true);
        boolean flying = false; int ticks = 0;
        for (; ticks < 800; ticks++) { com.electrifiedded.thaumcraft4.items.armor.Hover.handleHoverArmor(p, h); flying |= p.capabilities.isFlying; }
        int f1 = com.electrifiedded.thaumcraft4.items.armor.Hover.fuel(h);
        boolean still = com.electrifiedded.thaumcraft4.items.armor.Hover.getHover(p.getEntityId());
        com.electrifiedded.thaumcraft4.items.armor.Hover.setHover(p.getEntityId(), false);
        return "harness: fuel " + f0 + " -> " + f1 + " after " + ticks + " ticks, wasFlying=" + flying + " stillHovering=" + still + " hoverTag=" + h.getTagCompound().getByte("hover");
    }

    static String focuskey(EntityPlayer p) {
        net.minecraft.item.Item[] fs = {com.electrifiedded.thaumcraft4.config.ConfigItems.itemFocusFire, com.electrifiedded.thaumcraft4.config.ConfigItems.itemFocusFrost, com.electrifiedded.thaumcraft4.config.ConfigItems.itemFocusShock};
        p.inventory.clear();
        p.inventory.addItemStackToInventory(new ItemStack(fs[0]));
        ItemStack pouch = new ItemStack(com.electrifiedded.thaumcraft4.config.ConfigItems.itemFocusPouch);
        net.minecraft.util.NonNullList<ItemStack> pinv = com.electrifiedded.thaumcraft4.items.baubles.ItemFocusPouch.getInventory(pouch);
        pinv.set(0, new ItemStack(fs[1])); pinv.set(5, new ItemStack(fs[2]));
        com.electrifiedded.thaumcraft4.items.baubles.ItemFocusPouch.setInventory(pouch, pinv);
        p.inventory.addItemStackToInventory(pouch);
        ItemStack wand = new ItemStack(com.electrifiedded.thaumcraft4.config.ConfigItems.itemWandCasting);
        wand.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
        com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting w = (com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting) wand.getItem();
        java.util.TreeMap<String, Integer> foci = com.electrifiedded.thaumcraft4.items.wands.WandManager.collectFoci(p, new java.util.HashMap<>());
        StringBuilder sb = new StringBuilder("focuskey: keys=" + foci.keySet());
        String key = "";
        for (int i = 0; i < 4; i++) {
            com.electrifiedded.thaumcraft4.items.wands.WandManager.changeFocus(wand, p.world, p, key);
            net.minecraft.item.Item cur = w.getFocusItem(wand) == null ? null : w.getFocusItem(wand).getItem();
            sb.append(" | ").append(cur == null ? "none" : cur.getRegistryName().getPath()).append(" inv=").append(p.inventory.mainInventory.stream().filter(s -> !s.isEmpty()).count());
            key = ((com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic) cur).getSortingHelper(w.getFocusItem(wand));
        }
        com.electrifiedded.thaumcraft4.items.wands.WandManager.changeFocus(wand, p.world, p, "REMOVE");
        sb.append(" | removed->").append(w.getFocusItem(wand) == null ? "none" : "still").append(" inv=").append(p.inventory.mainInventory.stream().filter(s -> !s.isEmpty()).count())
                .append(" pouch=").append(com.electrifiedded.thaumcraft4.items.baubles.ItemFocusPouch.getInventory(p.inventory.mainInventory.stream().filter(s -> s.getItem() instanceof com.electrifiedded.thaumcraft4.items.baubles.ItemFocusPouch).findFirst().get()).stream().filter(s -> !s.isEmpty()).count());
        return sb.toString();
    }

    static String scrubber(EntityPlayer p) {
        World w = p.world;
        BlockPos pos = p.getPosition().add(6, 0, 6);
        w.setBlockState(pos, com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(ConfigBlocks.blockStoneDevice, 14), 3);
        if (!(w.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileFluxScrubber t)) return "scrubber: no tile";
        BlockPos g = pos.add(3, 0, 2);
        w.setBlockState(g, ConfigBlocks.blockFluxGoo.getDefaultState(), 3);
        int before = w.getBlockState(g).getBlock() == ConfigBlocks.blockFluxGoo ? 1 : 0;
        for (int i = 0; i < 6000 && w.getBlockState(g).getBlock() == ConfigBlocks.blockFluxGoo; i++) { t.power = 100; t.updateEntity(); }
        t.charges = 8; t.updateEntity();
        return "scrubber: goo before=" + before + " after=" + w.getBlockState(g).getBlock().getRegistryName() + " charges=" + t.charges + " essentia=" + t.essentia + " power=" + t.power;
    }

    static String hungry(EntityPlayer p) {
        World w = p.world;
        BlockPos pos = p.getPosition().add(4, 0, 4);
        w.setBlockState(pos, ConfigBlocks.blockChestHungry.getDefaultState(), 3);
        if (!(w.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileChestHungry t)) return "hungry: no tile";
        net.minecraft.entity.item.EntityItem e = new net.minecraft.entity.item.EntityItem(w, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, new ItemStack(net.minecraft.init.Items.APPLE, 5));
        w.spawnEntity(e);
        ((com.electrifiedded.archaiclib.legacy.block.LegacyBlock) ConfigBlocks.blockChestHungry).onEntityCollidedWithBlock(w, pos.getX(), pos.getY(), pos.getZ(), e);
        net.minecraft.nbt.NBTTagCompound tag = t.writeToNBT(new net.minecraft.nbt.NBTTagCompound());
        com.electrifiedded.thaumcraft4.tiles.TileChestHungry t2 = new com.electrifiedded.thaumcraft4.tiles.TileChestHungry();
        t2.readFromNBT(tag);
        return "hungry: slot0=" + t.getStackInSlot(0) + " itemDead=" + e.isDead + " reloaded=" + t2.getStackInSlot(0) + " comparator=" + w.getBlockState(pos).getComparatorInputOverride(w, pos);
    }

    static String mirrors(EntityPlayer p, String[] a) {
        World w = p.world;
        BlockPos o = p.getPosition().add(8, 0, -34);
        boolean check = a.length > 3 && a[3].equals("check");
        net.minecraft.util.EnumHand h = net.minecraft.util.EnumHand.MAIN_HAND;
        if (!check) {
            for (int x = -1; x <= 11; x++) for (int y = 0; y <= 3; y++) for (int z = -2; z <= 8; z++) w.setBlockToAir(o.add(x, y, z));
            for (int x = 0; x <= 10; x += 10) for (int z : new int[]{1, 7}) w.setBlockState(o.add(x, 0, z), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            String[] r = new String[2];
            p.inventory.clear();
            for (int k = 0; k < 2; k++) {
                int zz = k * 6, base = k * 6;
                // blank mirror placed against the wall (clicking the north face of the wall block)
                p.setHeldItem(h, new ItemStack(ConfigBlocks.blockMirror, 1, base));
                p.getHeldItem(h).onItemUse(p, w, o.add(0, 0, zz + 1), h, net.minecraft.util.EnumFacing.NORTH, 0.5F, 0.5F, 1.0F);
                BlockPos pa = o.add(0, 0, zz);
                // use a blank on the placed one -> linked copy goes to the inventory, then place that at B
                p.setHeldItem(h, new ItemStack(ConfigBlocks.blockMirror, 1, base));
                ((com.electrifiedded.thaumcraft4.blocks.BlockMirrorItem) p.getHeldItem(h).getItem()).onItemUseFirst(p, w, pa, net.minecraft.util.EnumFacing.NORTH, 0.5F, 0.5F, 0.5F, h);
                ItemStack linked = ItemStack.EMPTY;
                for (ItemStack s : p.inventory.mainInventory) if (s.getItem() == net.minecraft.item.Item.getItemFromBlock(ConfigBlocks.blockMirror) && s.hasTagCompound()) { linked = s; break; }
                p.inventory.clear();
                if (linked.isEmpty()) { r[k] = "no linked item (A=" + w.getTileEntity(pa) + ")"; continue; }
                p.setHeldItem(h, linked.copy());
                p.getHeldItem(h).onItemUse(p, w, o.add(10, 0, zz + 1), h, net.minecraft.util.EnumFacing.NORTH, 0.5F, 0.5F, 1.0F);
                BlockPos pb = o.add(10, 0, zz);
                r[k] = "k" + k + " metaA=" + LegacyMetaBlock.meta(w, pa) + " metaB=" + LegacyMetaBlock.meta(w, pb) + " tile=" + w.getTileEntity(pa).getClass().getSimpleName()
                        + " linkedA=" + ((com.electrifiedded.thaumcraft4.tiles.TileMirrorLink) w.getTileEntity(pa)).linked + " linkedB=" + ((com.electrifiedded.thaumcraft4.tiles.TileMirrorLink) w.getTileEntity(pb)).linked
                        + " itemTag=" + linked.getTagCompound();
            }
            // essentia jar in front of B2 (north of it), item thrown into A1
            w.setBlockState(o.add(10, 0, 5), LegacyMetaBlock.state(ConfigBlocks.blockJar, 0), 3);
            w.setBlockState(o.add(10, -1, 5), net.minecraft.init.Blocks.STONE.getDefaultState(), 3);
            ((com.electrifiedded.thaumcraft4.tiles.TileJarFillable) w.getTileEntity(o.add(10, 0, 5))).addToContainer(Aspect.FIRE, 5);
            net.minecraft.entity.item.EntityItem ei = new net.minecraft.entity.item.EntityItem(w, o.getX() + 0.5, o.getY() + 0.5, o.getZ() + 0.5, new ItemStack(net.minecraft.init.Items.DIAMOND, 3));
            w.spawnEntity(ei);
            ((com.electrifiedded.thaumcraft4.tiles.TileMirror) w.getTileEntity(o)).transport(ei);
            return r[0] + " | " + r[1];
        }
        BlockPos a1 = o, b1 = o.add(10, 0, 0), a2 = o.add(0, 0, 6), b2 = o.add(10, 0, 6);
        com.electrifiedded.thaumcraft4.tiles.TileMirror ta = (com.electrifiedded.thaumcraft4.tiles.TileMirror) w.getTileEntity(a1);
        int found = 0;
        for (net.minecraft.entity.item.EntityItem e : w.getEntitiesWithinAABB(net.minecraft.entity.item.EntityItem.class, new net.minecraft.util.math.AxisAlignedBB(b1).grow(3))) found += e.getItem().getCount();
        com.electrifiedded.thaumcraft4.tiles.TileMirrorEssentia ea = (com.electrifiedded.thaumcraft4.tiles.TileMirrorEssentia) w.getTileEntity(a2);
        com.electrifiedded.thaumcraft4.tiles.TileJarFillable jar = (com.electrifiedded.thaumcraft4.tiles.TileJarFillable) w.getTileEntity(o.add(10, 0, 5));
        boolean got = ea.takeFromContainer(Aspect.FIRE, 1);
        // break A1: the dropped item must carry the link and B1 must unlink
        java.util.List<ItemStack> drops = ConfigBlocks.blockMirror.getDrops(w, a1, w.getBlockState(a1), 0);
        com.electrifiedded.thaumcraft4.tiles.TileMirror tb = (com.electrifiedded.thaumcraft4.tiles.TileMirror) w.getTileEntity(b1);
        return "itemsAtB=" + found + " pendingB=" + tb.pending() + " pendingA=" + ta.pending() + " instabilityA=" + ta.instability + " essentia took=" + got + " jarLeft=" + jar.amount + " dropsA=" + drops.size() + (drops.isEmpty() ? "" : " dmg=" + drops.get(0).getMetadata())
                + " linkedB1=" + ((com.electrifiedded.thaumcraft4.tiles.TileMirrorLink) w.getTileEntity(b1)).linked + " B2valid=" + ((com.electrifiedded.thaumcraft4.tiles.TileMirrorLink) w.getTileEntity(b2)).isLinkValid();
    }
}
