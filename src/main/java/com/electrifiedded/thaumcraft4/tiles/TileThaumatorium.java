package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;

import javax.annotation.Nullable;
import java.util.ArrayList;

/**
 * TC4 TileThaumatorium (metal device 10, with the 11 "top" above it): an automatic crucible. Holds one catalyst item, a list of
 * chosen crucible recipes (1 + 2 per brain-in-a-box), sucks the needed essentia through tubes, and spits the result into the
 * inventory it faces (or drops it). Needs heat two blocks below (lava / fire / nitor-lit air).
 */
public class TileThaumatorium extends TileThaumcraft implements IAspectContainer, IEssentiaTransport, ISidedInventory {
    public ItemStack inputStack = ItemStack.EMPTY;
    public AspectList essentia = new AspectList();
    public ArrayList<Integer> recipeHash = new ArrayList<>();
    public ArrayList<AspectList> recipeEssentia = new ArrayList<>();
    public ArrayList<String> recipePlayer = new ArrayList<>();
    public int currentCraft = -1;
    public int maxRecipes = 1;
    public EnumFacing facing = EnumFacing.NORTH;
    public Aspect currentSuction = null;
    int venting = 0;
    int counter = 0;
    boolean heated = false;
    CrucibleRecipe currentRecipe = null;
    public Container eventHandler;

    /** set by the brain-in-a-box block (9.x): extra recipe slots from boxes next to the thaumatorium; default none */
    public static java.util.function.ToIntBiFunction<net.minecraft.world.World, BlockPos[]> brainboxCounter = (w, p) -> 0;

    @Override public boolean isTicking() { return true; }
    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos.getX() - 1, pos.getY(), pos.getZ() - 1, pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2); }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        facing = EnumFacing.byIndex(tag.getByte("facing"));
        essentia.readFromNBT(tag);
        maxRecipes = tag.getByte("maxrec");
        recipeEssentia = new ArrayList<>();
        recipeHash = new ArrayList<>();
        recipePlayer = new ArrayList<>();
        for (int hash : tag.getIntArray("recipes")) {
            CrucibleRecipe recipe = ThaumcraftApi.getCrucibleRecipeFromHash(hash);
            if (recipe != null) {
                recipeEssentia.add(recipe.aspects.copy());
                recipePlayer.add("");
                recipeHash.add(hash);
            }
        }
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setByte("facing", (byte) facing.getIndex());
        tag.setByte("maxrec", (byte) maxRecipes);
        essentia.writeToNBT(tag);
        int[] hashes = new int[recipeHash.size()];
        for (int a = 0; a < hashes.length; a++) hashes[a] = recipeHash.get(a);
        tag.setIntArray("recipes", hashes);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        NBTTagList list = tag.getTagList("Items", 10);
        inputStack = list.tagCount() > 0 ? new ItemStack(list.getCompoundTagAt(0)) : ItemStack.EMPTY;
        NBTTagList players = tag.getTagList("OutputPlayer", 8);
        for (int a = 0; a < players.tagCount(); a++) if (recipePlayer.size() > a) recipePlayer.set(a, players.getStringTagAt(a));
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList list = new NBTTagList();
        if (!inputStack.isEmpty()) {
            NBTTagCompound c = new NBTTagCompound();
            c.setByte("Slot", (byte) 0);
            inputStack.writeToNBT(c);
            list.appendTag(c);
        }
        tag.setTag("Items", list);
        NBTTagList players = new NBTTagList();
        for (String s : recipePlayer) if (s != null) players.appendTag(new NBTTagString(s));
        tag.setTag("OutputPlayer", players);
        return tag;
    }

    void sync() {
        markDirty();
        IBlockState s = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, s, s, 3);
    }

    boolean checkHeat() {
        IBlockState st = world.getBlockState(pos.down(2));
        Material mat = st.getMaterial();
        return mat == Material.LAVA || mat == Material.FIRE || st.getBlock() == ConfigBlocks.blockAiry && LegacyMetaBlock.meta(st) == 1;
    }

    public ItemStack getCurrentOutputRecipe() {
        if (currentCraft >= 0 && currentCraft < recipeHash.size()) {
            CrucibleRecipe recipe = ThaumcraftApi.getCrucibleRecipeFromHash(recipeHash.get(currentCraft));
            if (recipe != null) return recipe.getRecipeOutput().copy();
        }
        return ItemStack.EMPTY;
    }

    private IItemHandler outputHandler() {
        TileEntity te = world.getTileEntity(pos.offset(facing));
        return te == null ? null : te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, facing.getOpposite());
    }

    @Override
    public void updateEntity() {
        if (!world.isRemote) {
            if (counter == 0 || counter % 40 == 0) {
                heated = checkHeat();
                getUpgrades();
            }
            counter++;
            if (heated && !gettingPower() && counter % 5 == 0 && !recipeHash.isEmpty()) {
                if (inputStack.isEmpty()) { currentSuction = null; return; }
                if (currentCraft < 0 || currentCraft >= recipeHash.size() || currentRecipe == null || !currentRecipe.catalystMatches(inputStack)) {
                    for (int a = 0; a < recipeHash.size(); a++) {
                        CrucibleRecipe recipe = ThaumcraftApi.getCrucibleRecipeFromHash(recipeHash.get(a));
                        if (recipe != null && recipe.catalystMatches(inputStack)) { currentCraft = a; currentRecipe = recipe; break; }
                    }
                }
                if (currentCraft < 0 || currentCraft >= recipeHash.size()) return;
                IItemHandler inv = outputHandler();
                if (inv != null) {
                    ItemStack out = getCurrentOutputRecipe();
                    if (!ItemHandlerHelper.insertItemStacked(inv, out, true).isEmpty()) return;
                }
                boolean done = true;
                currentSuction = null;
                for (Aspect aspect : recipeEssentia.get(currentCraft).getAspectsSorted()) {
                    if (essentia.getAmount(aspect) < recipeEssentia.get(currentCraft).getAmount(aspect)) { currentSuction = aspect; done = false; break; }
                }
                if (done) completeRecipe();
                else if (currentSuction != null) fill();
            }
        } else if (venting > 0) {
            venting--;
            float fx = 0.1F - world.rand.nextFloat() * 0.2F, fz = 0.1F - world.rand.nextFloat() * 0.2F, fy = 0.1F - world.rand.nextFloat() * 0.2F;
            float fx2 = 0.1F - world.rand.nextFloat() * 0.2F, fz2 = 0.1F - world.rand.nextFloat() * 0.2F, fy2 = 0.1F - world.rand.nextFloat() * 0.2F;
            world.spawnParticle(net.minecraft.util.EnumParticleTypes.SMOKE_NORMAL, pos.getX() + 0.5F + fx + facing.getXOffset() / 2.0F, pos.getY() + 0.5F + fy,
                    pos.getZ() + 0.5F + fz + facing.getZOffset() / 2.0F, facing.getXOffset() / 4.0F + fx2, fy2, facing.getZOffset() / 4.0F + fz2);
        }
    }

    private void completeRecipe() {
        if (currentRecipe == null || currentCraft >= recipeHash.size() || !currentRecipe.matches(essentia, inputStack) || inputStack.isEmpty()) return;
        ItemStack used = inputStack.copy();
        inputStack.shrink(1);
        if (inputStack.isEmpty()) inputStack = ItemStack.EMPTY;
        essentia = new AspectList();
        ItemStack dropped = getCurrentOutputRecipe();
        EntityPlayer p = world.getPlayerEntityByName(recipePlayer.get(currentCraft));
        if (p != null) {
            InventoryBasic fake = new InventoryBasic("fake", false, 1);
            fake.setInventorySlotContents(0, used);
            FMLCommonHandler.instance().firePlayerCraftingEvent(p, dropped, fake);
        }
        IItemHandler inv = outputHandler();
        if (inv != null) dropped = ItemHandlerHelper.insertItemStacked(inv, dropped, false);
        if (!dropped.isEmpty()) {
            EntityItem ei = new EntityItem(world, pos.getX() + 0.5 + facing.getXOffset() * 0.66, pos.getY() + 0.33 - facing.getYOffset(), pos.getZ() + 0.5 + facing.getZOffset() * 0.66, dropped.copy());
            ei.motionX = 0.075F * facing.getXOffset();
            ei.motionY = 0.025F;
            ei.motionZ = 0.075F * facing.getZOffset();
            world.spawnEntity(ei);
            world.addBlockEvent(pos, getBlockType(), 0, 0);
        }
        world.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.25F, 2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);
        currentCraft = -1;
        sync();
    }

    void fill() {
        for (int y = 0; y <= 1; y++) {
            for (EnumFacing dir : EnumFacing.VALUES) {
                if (dir == facing || dir == EnumFacing.DOWN || (y == 0 && dir == EnumFacing.UP)) continue;
                TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos.up(y), dir);
                if (te == null) continue;
                IEssentiaTransport ic = (IEssentiaTransport) te;
                if (ic.getEssentiaAmount(dir.getOpposite()) > 0 && ic.getSuctionAmount(dir.getOpposite()) < getSuctionAmount(null) && getSuctionAmount(null) >= ic.getMinimumSuction()) {
                    int ess = ic.takeEssentia(currentSuction, 1, dir.getOpposite());
                    if (ess > 0) { addToContainer(currentSuction, ess); return; }
                }
            }
        }
    }

    @Override
    public int addToContainer(Aspect tt, int am) {
        if (currentRecipe == null) return am;
        int ce = currentRecipe.aspects.getAmount(tt) - essentia.getAmount(tt);
        if (ce > 0) {
            int add = Math.min(ce, am);
            essentia.add(tt, add);
            sync();
            return am - add;
        }
        return am;
    }

    @Override
    public boolean takeFromContainer(Aspect tt, int am) {
        if (essentia.getAmount(tt) >= am) { essentia.remove(tt, am); sync(); return true; }
        return false;
    }

    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContain(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tt, int am) { return essentia.getAmount(tt) >= am; }
    @Override public int containerContains(Aspect tt) { return essentia.getAmount(tt); }
    @Override public boolean doesContainerAccept(Aspect tag) { return true; }

    @Override
    public boolean receiveClientEvent(int id, int param) {
        if (id >= 0) { if (world.isRemote) venting = 7; return true; }
        return super.receiveClientEvent(id, param);
    }

    @Override public boolean isConnectable(EnumFacing face) { return face != facing; }
    @Override public boolean canInputFrom(EnumFacing face) { return face != facing; }
    @Override public boolean canOutputTo(EnumFacing face) { return false; }
    @Override public void setSuction(Aspect aspect, int amount) { currentSuction = aspect; }
    @Override public Aspect getSuctionType(EnumFacing loc) { return currentSuction; }
    @Override public int getSuctionAmount(EnumFacing loc) { return currentSuction != null ? 128 : 0; }
    @Override public Aspect getEssentiaType(EnumFacing loc) { return null; }
    @Override public int getEssentiaAmount(EnumFacing loc) { return 0; }
    @Override public int takeEssentia(Aspect aspect, int amount, EnumFacing face) { return 0; }
    @Override public int addEssentia(Aspect aspect, int amount, EnumFacing face) { return canInputFrom(face) ? amount - addToContainer(aspect, amount) : 0; }
    @Override public int getMinimumSuction() { return 0; }
    @Override public boolean renderExtendedTube() { return false; }
    @Override public AspectList getAspects() { return essentia; }
    @Override public void setAspects(AspectList aspects) { essentia = aspects; }

    // ---- the single input slot ------------------------------------------------------------------------------------
    @Override public int getSizeInventory() { return 1; }
    @Override public boolean isEmpty() { return inputStack.isEmpty(); }
    @Override public ItemStack getStackInSlot(int i) { return inputStack; }

    @Override
    public ItemStack decrStackSize(int i, int n) {
        if (inputStack.isEmpty()) return ItemStack.EMPTY;
        ItemStack r = inputStack.splitStack(n);
        if (inputStack.isEmpty()) inputStack = ItemStack.EMPTY;
        if (eventHandler != null) eventHandler.onCraftMatrixChanged(this);
        markDirty();
        return r;
    }

    @Override
    public ItemStack removeStackFromSlot(int i) {
        ItemStack r = inputStack;
        inputStack = ItemStack.EMPTY;
        return r;
    }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        inputStack = s;
        if (s.getCount() > getInventoryStackLimit()) s.setCount(getInventoryStackLimit());
        if (eventHandler != null) eventHandler.onCraftMatrixChanged(this);
        markDirty();
    }

    @Override public String getName() { return "container.thaumatorium"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentTranslation(getName()); }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUsableByPlayer(EntityPlayer p) { return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0; }
    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}
    @Override public boolean isItemValidForSlot(int i, ItemStack s) { return true; }
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int v) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { inputStack = ItemStack.EMPTY; }
    @Override public int[] getSlotsForFace(EnumFacing f) { return new int[]{0}; }
    @Override public boolean canInsertItem(int i, ItemStack s, EnumFacing f) { return true; }
    @Override public boolean canExtractItem(int i, ItemStack s, EnumFacing f) { return true; }

    @Override public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing f) { return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(cap, f); }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing f) {
        if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) new InvWrapper(this);
        return super.getCapability(cap, f);
    }

    public boolean gettingPower() { return world.isBlockPowered(pos) || world.isBlockPowered(pos.down()) || world.isBlockPowered(pos.up()); }

    /** extra recipe slots: +2 per brain-in-a-box next to the thaumatorium facing it (metal device 12, stage 9) */
    public void getUpgrades() {
        int mr = 1;
        for (int yy = 0; yy <= 1; yy++) {
            for (EnumFacing dir : EnumFacing.VALUES) {
                if (dir == EnumFacing.DOWN || dir == facing) continue;
                BlockPos q = pos.add(dir.getXOffset(), yy + dir.getYOffset(), dir.getZOffset());
                IBlockState st = world.getBlockState(q);
                if (st.getBlock() == ConfigBlocks.blockMetalDevice && LegacyMetaBlock.meta(st) == 12 && brainboxFacing.test(world.getTileEntity(q), dir.getOpposite())) mr += 2;
            }
        }
        if (mr != maxRecipes) {
            maxRecipes = mr;
            while (recipeHash.size() > maxRecipes) {
                int last = recipeHash.size() - 1;
                recipeHash.remove(last);
                recipeEssentia.remove(last);
                recipePlayer.remove(last);
            }
            sync();
        }
    }

    /** (tile, side it must face) -> is it a brain in a box facing the thaumatorium; replaced when stage 9 adds TileBrainbox */
    public static java.util.function.BiPredicate<TileEntity, EnumFacing> brainboxFacing = (t, f) -> false;
}
