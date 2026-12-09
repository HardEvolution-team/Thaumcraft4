package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe;
import com.electrifiedded.thaumcraft4.api.wands.IWandable;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import com.electrifiedded.thaumcraft4.crafting.CrucibleCrafting;
import com.electrifiedded.thaumcraft4.entities.EntitySpecialItem;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import net.minecraftforge.fml.common.FMLCommonHandler;

import javax.annotation.Nullable;

/** TC4 TileCrucible: water tank + aspect pool, heated from below, items thrown in dissolve into aspects or finish a recipe. */
public class TileCrucible extends TileThaumcraft implements IWandable, IAspectContainer {
    public short heat = 0;
    public AspectList aspects = new AspectList();
    public final int maxTags = 100;
    int bellows = -1;
    public final FluidTank tank = new FluidTank(new FluidStack(FluidRegistry.WATER, 0), 1000);
    private long counter = -100L;

    /** only water goes in (TC4 canFill), anything can be drained by pipes */
    private final IFluidHandler handler = new IFluidHandler() {
        @Override public IFluidTankProperties[] getTankProperties() { return tank.getTankProperties(); }

        @Override
        public int fill(FluidStack resource, boolean doFill) {
            if (resource == null || resource.getFluid() != FluidRegistry.WATER) return 0;
            int r = tank.fill(resource, doFill);
            if (doFill && r > 0) changed();
            return r;
        }

        @Nullable @Override
        public FluidStack drain(FluidStack resource, boolean doDrain) {
            if (resource == null || tank.getFluid() == null || !resource.isFluidEqual(tank.getFluid())) return null;
            return drain(resource.amount, doDrain);
        }

        @Nullable @Override
        public FluidStack drain(int maxDrain, boolean doDrain) {
            FluidStack r = tank.drain(maxDrain, doDrain);
            if (doDrain && r != null) changed();
            return r;
        }
    };

    public IFluidHandler getFluidHandler() { return handler; }

    @Override public boolean isTicking() { return true; }

    @Override
    public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing f) {
        return cap == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || super.hasCapability(cap, f);
    }

    @SuppressWarnings("unchecked")
    @Nullable @Override
    public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing f) {
        return cap == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY ? (T) handler : super.getCapability(cap, f);
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        heat = tag.getShort("Heat");
        tank.readFromNBT(tag);
        if (tag.hasKey("Empty")) tank.setFluid(null);
        aspects.readFromNBT(tag);
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setShort("Heat", heat);
        tank.writeToNBT(tag);
        aspects.writeToNBT(tag);
    }

    void changed() {
        markDirty();
        if (world != null && !world.isRemote) {
            IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    private boolean heatSource(BlockPos below) {
        IBlockState st = world.getBlockState(below);
        Material mat = st.getMaterial();
        return mat == Material.LAVA || mat == Material.FIRE
                || st.getBlock() == ConfigBlocks.blockAiry && ConfigBlocks.blockAiry != null && LegacyMetaBlock.meta(st) == 1;
    }

    @Override
    public void updateEntity() {
        counter++;
        int prevheat = heat;
        if (!world.isRemote) {
            if (bellows < 0) getBellows();
            if (tank.getFluidAmount() <= 0) {
                if (heat > 0) heat--;
            } else if (heatSource(pos.down())) {
                if (heat < 200) {
                    heat = (short) (heat + 1 + bellows * 2);
                    if (prevheat < 151 && heat >= 151) changed();
                }
            } else if (heat > 0) {
                heat--;
                if (heat == 149) changed();
            }
            if (tagAmount() > 100 && counter % 5L == 0L) {
                takeRandomFromSource();
                spill();
            }
            if (counter > 100L && heat > 150) {
                counter = 0L;
                if (tagAmount() > 0) {
                    Aspect[] all = aspects.getAspects();
                    Aspect a = all[world.rand.nextInt(all.length)];
                    if (a.isPrimal()) a = all[world.rand.nextInt(all.length)];
                    tank.drain(2, true);
                    aspects.remove(a, 1);
                    if (!a.isPrimal()) aspects.add(a.getComponents()[world.rand.nextBoolean() ? 0 : 1], 1);
                    else spill();
                }
                changed();
            }
        } else if (tank.getFluidAmount() > 0) {
            drawEffects();
        }
        if (world.isRemote && prevheat < 151 && heat >= 151) heat++;
    }

    private float[] bubbleColor() {
        if (aspects.size() == 0) return new float[]{1, 1, 1};
        int col = aspects.getAspects()[world.rand.nextInt(aspects.size())].getColor();
        return new float[]{(col >> 16 & 255) / 255.0F, (col >> 8 & 255) / 255.0F, (col & 255) / 255.0F};
    }

    private void drawEffects() {
        if (heat > 150) {
            float[] c = bubbleColor();
            com.electrifiedded.thaumcraft4.client.fx.TC4Particles.bubble(world, xCoord + 0.2F + world.rand.nextFloat() * 0.6F, yCoord + 0.1F + getFluidHeight(),
                    zCoord + 0.2F + world.rand.nextFloat() * 0.6F, 3, c[0], c[1], c[2], 0.003 * Math.max(1, (heat - 150) / 50.0));
            if (tagAmount() > 100)
                for (int a = 0; a < 2; a++)
                    { float[] dc = bubbleColor(); com.electrifiedded.thaumcraft4.client.fx.TC4Particles.drop(world, xCoord + world.rand.nextFloat(), yCoord + 1, zCoord + world.rand.nextFloat(), dc[0], dc[1], dc[2]); }
        }
        if (world.rand.nextInt(6) == 0 && aspects.size() > 0) {
            int color = aspects.getAspects()[world.rand.nextInt(aspects.size())].getColor();
            world.spawnParticle(EnumParticleTypes.SPELL_MOB, xCoord + (5 + world.rand.nextInt(22)) / 32.0F + 0.015625F, yCoord + 0.05F + getFluidHeight(),
                    zCoord + (5 + world.rand.nextInt(22)) / 32.0F + 0.015625F, (color >> 16 & 255) / 255.0, (color >> 8 & 255) / 255.0, (color & 255) / 255.0);
        }
    }

    public void spill() {
        if (world.rand.nextInt(4) != 0) return;
        Block goo = ConfigBlocks.blockFluxGoo, gas = ConfigBlocks.blockFluxGas;
        if (goo == null || gas == null) return;
        BlockPos up = pos.up();
        if (world.isAirBlock(up)) {
            LegacyMetaBlock.setMeta(world, up, 0, 0);
            world.setBlockState(up, (world.rand.nextBoolean() ? gas : goo).getDefaultState(), 3);
        } else {
            IBlockState st = world.getBlockState(up);
            int md = LegacyMetaBlock.meta(st);
            if ((st.getBlock() == goo || st.getBlock() == gas) && md < 7) {
                world.setBlockState(up, LegacyMetaBlock.state(st.getBlock(), md + 1), 3);
            } else {
                BlockPos o = pos.add(-1 + world.rand.nextInt(3), -1 + world.rand.nextInt(3), -1 + world.rand.nextInt(3));
                if (world.isAirBlock(o)) world.setBlockState(o, (world.rand.nextBoolean() ? gas : goo).getDefaultState(), 3);
            }
        }
    }

    public void spillRemnants() {
        if (tank.getFluidAmount() > 0 || aspects.visSize() > 0) {
            tank.setFluid(null);
            for (int a = 0; a < aspects.visSize() / 2; a++) spill();
            aspects = new AspectList();
            changed();
            world.addBlockEvent(pos, world.getBlockState(pos).getBlock(), 2, 5);
        }
    }

    public void ejectItem(ItemStack items) {
        boolean first = true;
        do {
            ItemStack out = items.copy();
            if (out.getCount() > out.getMaxStackSize()) out.setCount(out.getMaxStackSize());
            items.shrink(out.getCount());
            EntitySpecialItem e = new EntitySpecialItem(world, xCoord + 0.5F, yCoord + 0.71F, zCoord + 0.5F, out);
            e.motionY = 0.1F;
            e.motionX = first ? 0.0 : (world.rand.nextFloat() - world.rand.nextFloat()) * 0.01F;
            e.motionZ = first ? 0.0 : (world.rand.nextFloat() - world.rand.nextFloat()) * 0.01F;
            world.spawnEntity(e);
            first = false;
        } while (items.getCount() > 0);
    }

    public void attemptSmelt(EntityItem entity) {
        boolean bubble = false, event = false;
        ItemStack item = entity.getItem().copy();
        String username = entity.getThrower() == null ? "" : entity.getThrower();
        int stacksize = item.getCount();
        for (int a = 0; a < stacksize; a++) {
            CrucibleRecipe rc = CrucibleCrafting.find(username, aspects, item);
            if (rc != null && tank.getFluidAmount() > 0) {
                ItemStack out = rc.getRecipeOutput().copy();
                EntityPlayer p = world.getPlayerEntityByName(username);
                if (p != null) FMLCommonHandler.instance().firePlayerCraftingEvent(p, out, new net.minecraft.inventory.InventoryBasic("crucible", false, 1));
                aspects = rc.removeMatching(aspects);
                tank.drain(50, true);
                ejectItem(out);
                event = true;
                stacksize--;
                counter = -250L;
            } else {
                AspectList ot = AspectGenerator.getAspects(item);
                if (ot == null || ot.size() == 0) {
                    entity.motionY = 0.35F;
                    entity.motionX = (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F;
                    entity.motionZ = (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F;
                    world.playSound(null, entity.posX, entity.posY, entity.posZ, net.minecraft.init.SoundEvents.ENTITY_ITEM_PICKUP,
                            net.minecraft.util.SoundCategory.BLOCKS, 0.2F, (world.rand.nextFloat() - world.rand.nextFloat()) * 0.7F + 1.0F);
                    return;
                }
                for (Aspect tag : ot.getAspects()) aspects.add(tag, ot.getAmount(tag));
                bubble = true;
                stacksize--;
                counter = -150L;
            }
        }
        if (bubble) {
            TC4Sounds.atEntity(entity, "bubble", 0.2F, 1.0F + world.rand.nextFloat() * 0.4F);
            changed();
            world.addBlockEvent(pos, world.getBlockState(pos).getBlock(), 2, 1);
        }
        if (event) {
            changed();
            world.addBlockEvent(pos, world.getBlockState(pos).getBlock(), 2, 5);
        }
        if (stacksize <= 0) entity.setDead();
        else {
            item.setCount(stacksize);
            entity.setItem(item);
        }
        markDirty();
    }

    public int tagAmount() {
        int tt = 0;
        if (aspects.size() <= 0) return 0;
        for (Aspect tag : aspects.getAspects()) tt += aspects.getAmount(tag);
        return tt;
    }

    public float getFluidHeight() {
        float base = 0.3F + 0.5F * ((float) tank.getFluidAmount() / tank.getCapacity());
        float out = base + tagAmount() / 100.0F * (1.0F - base);
        if (out > 1.0F) out = 1.001F;
        if (out == 1.0F) out = 0.9999F;
        return out;
    }

    public AspectList takeRandomFromSource() {
        AspectList output = new AspectList();
        if (aspects.size() > 0) {
            Aspect tag = aspects.getAspects()[world.rand.nextInt(aspects.getAspects().length)];
            output.add(tag, 1);
            aspects.remove(tag, 1);
        }
        changed();
        return output;
    }

    @Override
    public boolean receiveClientEvent(int i, int j) {
        if (i == 1) {
            if (world.isRemote) MsgBlockSparkle.clientSparkle(world, pos, -9999);
            return true;
        } else if (i != 2) {
            return super.receiveClientEvent(i, j);
        }
        TC4Sounds.local(world, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, "bubble", 0.2F, 1.0F + world.rand.nextFloat() * 0.4F);
        if (world.isRemote) {
            for (int q = 0; q < 10 + j * 2; q++) {
                float[] c = bubbleColor();
                com.electrifiedded.thaumcraft4.client.fx.TC4Particles.bubble(world, xCoord + 0.2 + world.rand.nextFloat() * 0.6, yCoord + 0.1 + getFluidHeight(),
                        zCoord + 0.2 + world.rand.nextFloat() * 0.6, 1, c[0], c[1], c[2], 0.003 * Math.max(1, j));
            }
        }
        return true;
    }

    public void getBellows() {
        bellows = 0;
        Block bellowsBlock = ConfigBlocks.blockWoodenDevice;
        for (int a = 2; a < 6; a++) {
            BlockPos p = pos.offset(EnumFacing.byIndex(a));
            IBlockState st = world.getBlockState(p);
            if (st.getBlock() == bellowsBlock && LegacyMetaBlock.meta(st) == 0) bellows++;
        }
    }

    @Override public int onWandRightClick(World world, ItemStack wandstack, EntityPlayer player, int x, int y, int z, int side, int md) { return 0; }

    @Override
    public ItemStack onWandRightClick(World world, ItemStack wandstack, EntityPlayer player) {
        if (!world.isRemote && player.isSneaking()) spillRemnants();
        return wandstack;
    }

    @Override public void onUsingWandTick(ItemStack wandstack, EntityPlayer player, int count) {}
    @Override public void onWandStoppedUsing(ItemStack wandstack, World world, EntityPlayer player, int count) {}

    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos); }

    @Override public AspectList getAspects() { return aspects; }
    @Override public void setAspects(AspectList aspects) {}
    @Override public int addToContainer(Aspect tag, int amount) { return 0; }
    @Override public boolean takeFromContainer(Aspect tag, int amount) { return false; }
    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amount) { return false; }
    @Override public boolean doesContainerContain(AspectList ot) { return false; }
    @Override public int containerContains(Aspect tag) { return 0; }
    @Override public boolean doesContainerAccept(Aspect tag) { return true; }
}
