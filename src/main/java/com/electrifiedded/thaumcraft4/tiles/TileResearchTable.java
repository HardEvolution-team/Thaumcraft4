package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.IScribeTools;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategories;
import com.electrifiedded.thaumcraft4.api.research.ResearchItem;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.research.HexUtils;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.PlayerKnowledge;
import com.electrifiedded.thaumcraft4.research.ResearchNoteData;
import com.electrifiedded.thaumcraft4.research.ResearchNotes;
import com.electrifiedded.thaumcraft4.research.ResearchStacks;
import com.electrifiedded.thaumcraft4.research.ScanManager;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * TC4 TileResearchTable: slot 0 scribing tools, slot 1 research notes; bonus aspects gathered from the surroundings every
 * 30 s. Server-side checks were added to placeAspect (hex must exist, be empty/placed, aspect must be available).
 */
public class TileResearchTable extends TileThaumcraft implements IInventory {
    public NonNullList<ItemStack> contents = NonNullList.withSize(2, ItemStack.EMPTY);
    public AspectList bonusAspects = new AspectList();
    int nextRecalc = 0;
    public ResearchNoteData data = null;

    @Override
    public boolean isTicking() { return true; }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        contents = NonNullList.withSize(2, ItemStack.EMPTY);
        NBTTagList inv = tag.getTagList("Inventory", 10);
        for (int i = 0; i < Math.min(2, inv.tagCount()); i++) {
            NBTTagCompound t = inv.getCompoundTagAt(i);
            int slot = t.getByte("Slot") & 255;
            if (slot < contents.size()) contents.set(slot, new ItemStack(t));
        }
        nextRecalc = tag.getInteger("nextRecalc");
        bonusAspects = new AspectList();
        NBTTagList b = tag.getTagList("bonusAspects", 10);
        for (int i = 0; i < b.tagCount(); i++) {
            Aspect a = Aspect.getAspect(b.getCompoundTagAt(i).getString("tag"));
            if (a != null) bonusAspects.merge(a, 1);
        }
        gatherResults();
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        NBTTagList inv = new NBTTagList();
        for (int i = 0; i < contents.size(); i++) {
            if (!contents.get(i).isEmpty()) {
                NBTTagCompound t = new NBTTagCompound();
                t.setByte("Slot", (byte) i);
                contents.get(i).writeToNBT(t);
                inv.appendTag(t);
            }
        }
        tag.setTag("Inventory", inv);
        tag.setInteger("nextRecalc", nextRecalc);
        NBTTagList b = new NBTTagList();
        for (Aspect a : bonusAspects.getAspects()) {
            if (a != null && bonusAspects.getAmount(a) > 0) {
                NBTTagCompound t = new NBTTagCompound();
                t.setString("tag", a.getTag());
                b.appendTag(t);
            }
        }
        tag.setTag("bonusAspects", b);
    }

    @Override
    public void updateEntity() {
        if (!world.isRemote && nextRecalc++ > 600) {
            nextRecalc = 0;
            recalculateBonus();
            sync();
        }
    }

    /** TC4 markBlockForUpdate + markDirty */
    public void sync() {
        markDirty();
        if (world != null && !world.isRemote) {
            IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    @Override
    public void markDirty() {
        super.markDirty();
        gatherResults();
    }

    public void gatherResults() {
        data = null;
        if (ResearchNotes.isNotes(contents.get(1))) data = ResearchNotes.getData(contents.get(1));
    }

    private boolean available(PlayerKnowledge k, Aspect a) {
        return k.getAspectPool(a) > 0 || bonusAspects.getAmount(a) > 0;
    }

    /** TC4 placeAspect: aspect != null writes it on an empty hex, null erases a placed one (RESEARCHER1/2 may refund). */
    public void placeAspect(int q, int r, Aspect aspect, EntityPlayer player) {
        if (data == null) gatherResults();
        ItemStack notes = contents.get(1);
        if (!ResearchNotes.consumeInkFromTable(contents.get(0), false)) return;
        if (!ResearchNotes.isNotes(notes) || data == null || notes.getMetadata() >= 64 || data.isComplete()) return;
        HexUtils.Hex hex = new HexUtils.Hex(q, r);
        ResearchNoteData.HexEntry cur = data.hexEntries.get(hex.toString());
        if (cur == null) return;
        PlayerKnowledge k = KnowledgeCap.get(player);
        boolean r1 = k.isResearchComplete("RESEARCHER1");
        boolean r2 = k.isResearchComplete("RESEARCHER2");
        ResearchNoteData.HexEntry he;
        if (aspect != null) {
            if (cur.type != 0 || !k.hasDiscoveredAspect(aspect) || !available(k, aspect)) return;
            he = new ResearchNoteData.HexEntry(aspect, 2);
            if (r2 && world.rand.nextFloat() < 0.1F) {
                TC4Sounds.atEntity(player, "minecraft:entity.experience_orb.pickup", 0.2F, 0.9F + world.rand.nextFloat() * 0.2F);
            } else if (k.getAspectPool(aspect) <= 0) {
                bonusAspects.remove(aspect, 1);
            } else {
                Knowledge.addAspectPool(player, aspect, (short) -1);
            }
        } else {
            if (cur.type != 2) return;
            float f = world.rand.nextFloat();
            if (cur.aspect != null && (r1 && f < 0.25F || r2 && f < 0.5F)) {
                TC4Sounds.atEntity(player, "minecraft:entity.experience_orb.pickup", 0.2F, 0.9F + world.rand.nextFloat() * 0.2F);
                Knowledge.addAspectPool(player, cur.aspect, (short) 1);
            }
            he = new ResearchNoteData.HexEntry(null, 0);
        }
        data.hexEntries.put(hex.toString(), he);
        data.hexes.put(hex.toString(), hex);
        ResearchNotes.updateData(notes, data);
        ResearchNotes.consumeInkFromTable(contents.get(0), true);
        if (!world.isRemote && ResearchNotes.checkResearchCompletion(notes, data, k)) {
            notes.setItemDamage(64);
            world.addBlockEvent(pos, getBlockType(), 1, 1);
        }
        sync();
    }

    /** Server side of TC4 PacketAspectCombinationToServer: each aspect from the pool, else from the table bonus. */
    public void combine(EntityPlayer player, Aspect a1, Aspect a2) {
        PlayerKnowledge k = KnowledgeCap.get(player);
        if (!k.hasDiscoveredAspect(a1) || !k.hasDiscoveredAspect(a2)) return;
        int pool1 = k.getAspectPool(a1), bonus1 = bonusAspects.getAmount(a1);
        if (a1 == a2 ? pool1 + bonus1 < 2 : !available(k, a1) || !available(k, a2)) return;
        boolean bonusUsed = false;
        for (Aspect a : new Aspect[]{a1, a2}) {
            if (k.getAspectPool(a) > 0) Knowledge.addAspectPool(player, a, (short) -1);
            else { bonusAspects.remove(a, 1); bonusUsed = true; }
        }
        if (bonusUsed) sync();
        Aspect combo = com.electrifiedded.thaumcraft4.research.AspectMath.getCombinationResult(a1, a2);
        if (combo != null) ScanManager.checkAndSyncAspectKnowledge(player, combo, 1);
    }

    private boolean tryBonus(Aspect a, int chance) {
        if (bonusAspects.getAmount(a) < 1 && world.rand.nextInt(chance) == 0) {
            bonusAspects.merge(a, 1);
            return true;
        }
        return false;
    }

    /** TC4 recalculateBonus, unchanged rules (jar = stage 8 blockJar meta 1, found by name once it exists). */
    private void recalculateBonus() {
        BlockPos up = pos.up();
        if (!world.isDaytime() && world.getLightFromNeighbors(up) < 4 && !world.canSeeSky(up) && world.rand.nextInt(20) == 0)
            bonusAspects.merge(Aspect.ENTROPY, 1);
        int h = world.getActualHeight();
        if (pos.getY() > h * 0.5F && world.rand.nextInt(20) == 0) bonusAspects.merge(Aspect.AIR, 1);
        if (pos.getY() > h * 0.66F && world.rand.nextInt(20) == 0) bonusAspects.merge(Aspect.AIR, 1);
        if (pos.getY() > h * 0.75F && world.rand.nextInt(20) == 0) bonusAspects.merge(Aspect.AIR, 1);
        Block ore = ConfigBlocks.blockCustomOre, crystal = ConfigBlocks.blockCrystal, jar = ResearchStacks.block("blockJar");
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 8; z++) {
                for (int y = -8; y <= 8; y++) {
                    int yy = y + pos.getY();
                    if (yy <= 0 || yy >= h) continue;
                    p.setPos(pos.getX() + x, yy, pos.getZ() + z);
                    IBlockState st = world.getBlockState(p);
                    Block bi = st.getBlock();
                    if (bi == Blocks.AIR) continue;
                    int md = bi.getMetaFromState(st);
                    Material bm = st.getMaterial();
                    if (bi == ore && md == 1) { if (tryBonus(Aspect.AIR, 20)) return; }
                    else if (bi == crystal && md == 0) { if (tryBonus(Aspect.AIR, 10)) return; }
                    else if (bm == Material.FIRE || bm == Material.LAVA || bi == ore && md == 2) { if (tryBonus(Aspect.FIRE, 20)) return; }
                    else if (bi == crystal && md == 1) { if (tryBonus(Aspect.FIRE, 10)) return; }
                    else if (bm == Material.GROUND) { if (tryBonus(Aspect.EARTH, 20)) return; }
                    else if (bi == ore && md == 4) { if (tryBonus(Aspect.EARTH, 20)) return; }
                    else if (bi == crystal && md == 3) { if (tryBonus(Aspect.EARTH, 10)) return; }
                    else if (bm == Material.WATER) { if (tryBonus(Aspect.WATER, 15)) return; }
                    else if (bi == ore && md == 3) { if (tryBonus(Aspect.WATER, 20)) return; }
                    else if (bi == crystal && md == 2) { if (tryBonus(Aspect.WATER, 10)) return; }
                    else if (bm == Material.CIRCUITS || bm == Material.PISTON) { if (tryBonus(Aspect.ORDER, 20)) return; }
                    else if (bi == ore && md == 5) { if (tryBonus(Aspect.ORDER, 20)) return; }
                    else if (bi == crystal && md == 4) { if (tryBonus(Aspect.ORDER, 10)) return; }
                    else if (bi == ore && md == 6) { if (tryBonus(Aspect.ENTROPY, 20)) return; }
                    else if (bi == crystal && md == 5) { if (tryBonus(Aspect.ENTROPY, 10)) return; }
                    if (bi == Blocks.BOOKSHELF && world.rand.nextInt(300) == 0 || jar != Blocks.AIR && bi == jar && md == 1 && world.rand.nextInt(200) == 0) {
                        Aspect[] all = Aspect.aspects.values().toArray(new Aspect[0]);
                        bonusAspects.merge(all[world.rand.nextInt(all.length)], 1);
                        return;
                    }
                }
            }
        }
    }

    /** TC4 duplicate (RESEARCHDUPE): copy a discovery for paper + ink sac + its aspects (+1 each per earlier copy). */
    public void duplicate(EntityPlayer player) {
        if (data == null) gatherResults();
        ItemStack notes = contents.get(1);
        if (!ResearchNotes.isNotes(notes) || data == null || notes.getMetadata() != 64 || notes.getCount() >= notes.getMaxStackSize() && notes.getMaxStackSize() > 1) return;
        if (!KnowledgeCap.get(player).isResearchComplete("RESEARCHDUPE")) return;
        int paper = find(player, new ItemStack(Items.PAPER)), dye = find(player, new ItemStack(Items.DYE, 1, 0));
        if (paper < 0 || dye < 0) return;
        ResearchItem rr = ResearchCategories.getResearch(data.key);
        if (rr == null || rr.tags == null) return;
        PlayerKnowledge k = KnowledgeCap.get(player);
        for (Aspect a : rr.tags.getAspects()) if (k.getAspectPool(a) < rr.tags.getAmount(a) + data.copies) return;
        for (Aspect a : rr.tags.getAspects()) Knowledge.addAspectPool(player, a, (short) -(rr.tags.getAmount(a) + data.copies));
        player.inventory.decrStackSize(find(player, new ItemStack(Items.PAPER)), 1);
        player.inventory.decrStackSize(find(player, new ItemStack(Items.DYE, 1, 0)), 1);
        world.addBlockEvent(pos, getBlockType(), 1, 1);
        data.copies++;
        ResearchNotes.updateData(notes, data);
        notes.grow(1);
        sync();
    }

    private static int find(EntityPlayer p, ItemStack want) {
        for (int i = 0; i < p.inventory.mainInventory.size(); i++) {
            ItemStack s = p.inventory.mainInventory.get(i);
            if (s.getItem() == want.getItem() && s.getMetadata() == want.getMetadata()) return i;
        }
        return -1;
    }

    @Override
    public boolean receiveClientEvent(int id, int type) {
        if (id == 1) {
            if (world.isRemote) TC4Sounds.local(world, pos.getX(), pos.getY(), pos.getZ(), "learn", 1.0F, 1.0F);
            return true;
        }
        return super.receiveClientEvent(id, type);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos.getX() - 1, pos.getY(), pos.getZ() - 1, pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2);
    }

    // ---------------------------------------------------------------- IInventory

    @Override public int getSizeInventory() { return 2; }
    @Override public boolean isEmpty() { return contents.get(0).isEmpty() && contents.get(1).isEmpty(); }
    @Override public ItemStack getStackInSlot(int i) { return contents.get(i); }

    @Override
    public ItemStack decrStackSize(int i, int n) {
        ItemStack r = ItemStackHelper.getAndSplit(contents, i, n);
        if (!r.isEmpty()) markDirty();
        return r;
    }

    @Override public ItemStack removeStackFromSlot(int i) { return ItemStackHelper.getAndRemove(contents, i); }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        contents.set(i, s);
        if (s.getCount() > getInventoryStackLimit()) s.setCount(getInventoryStackLimit());
        markDirty();
    }

    @Override public int getInventoryStackLimit() { return 64; }

    @Override
    public boolean isUsableByPlayer(EntityPlayer p) {
        return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}

    @Override
    public boolean isItemValidForSlot(int i, ItemStack s) {
        if (s.isEmpty()) return false;
        return i == 0 ? s.getItem() instanceof IScribeTools : i == 1 && ResearchNotes.isNotes(s) && s.getMetadata() < 64;
    }

    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int value) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { contents.clear(); }
    @Override public String getName() { return "Research Table"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentString(getName()); }

    @Override
    public boolean shouldRefresh(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.state.IBlockState oldState, net.minecraft.block.state.IBlockState newState) {
        return com.electrifiedded.thaumcraft4.blocks.BlockTable.tileChanges(oldState, newState);
    }
}
