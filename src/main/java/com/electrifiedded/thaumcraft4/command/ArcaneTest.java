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
}
