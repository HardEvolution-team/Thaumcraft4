package com.electrifiedded.thaumcraft4.items.wands.foci;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.items.wands.WandManager;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.electrifiedded.thaumcraft4.api.IArchitect;
import com.electrifiedded.thaumcraft4.blocks.MaterialTaint;
import com.electrifiedded.thaumcraft4.events.BlockSwapEvents;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/** TC4 ItemFocusTrade (Equal Trade): sneak-click picks a block, click replaces blocks with it from the player's inventory. */
public class ItemFocusTrade extends ItemFocusBasic implements IArchitect {
    public IIcon iconOrnament;
    private static final AspectList cost = new AspectList().add(Aspect.ENTROPY, 5).add(Aspect.EARTH, 5).add(Aspect.ORDER, 5);
    private static AspectList cost2 = null;

    public ItemFocusTrade() { setCreativeTab(TC4Tab.TAB); }

    @Override public String getSortingHelper(ItemStack s) { return "BT" + super.getSortingHelper(s); }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:focus_trade");
        iconOrnament = ir.registerIcon("thaumcraft4:focus_trade_orn");
    }

    @Override @SideOnly(Side.CLIENT) public IIcon getOrnament(ItemStack s) { return iconOrnament; }

    private static RayTraceResult lookedBlock(World world, EntityPlayer p) {
        double reach = p instanceof net.minecraft.entity.player.EntityPlayerMP mp ? mp.interactionManager.getBlockReachDistance() : 5.0;
        net.minecraft.util.math.Vec3d eye = p.getPositionEyes(1.0F), look = p.getLook(1.0F);
        return world.rayTraceBlocks(eye, eye.add(look.x * reach, look.y * reach, look.z * reach), false);
    }

    @Override
    public ItemStack onFocusRightClick(ItemStack itemstack, World world, EntityPlayer player, RayTraceResult ignored) {
        RayTraceResult mop = lookedBlock(world, player);
        ItemWandCasting wand = (ItemWandCasting) itemstack.getItem();
        if (mop == null || mop.typeOfHit != RayTraceResult.Type.BLOCK) return itemstack;
        BlockPos pos = mop.getBlockPos();
        IBlockState state = world.getBlockState(pos);
        if (player.isSneaking()) {
            if (!world.isRemote && world.getTileEntity(pos) == null) {
                ItemStack out = state.getBlock().getPickBlock(state, mop, world, pos, player);
                if (out.isEmpty()) out = new ItemStack(state.getBlock(), 1, state.getBlock().damageDropped(state));
                storePickedBlock(itemstack, out);
            } else player.swingArm(EnumHand.MAIN_HAND);
        } else {
            ItemStack pb = getPickedBlock(itemstack);
            if (pb != null && world.isRemote) player.swingArm(EnumHand.MAIN_HAND);
            else if (pb != null && world.getTileEntity(pos) == null && state.getMaterial() != MaterialTaint.TAINT) {
                int slot = player.inventory.currentItem;
                if (isUpgradedWith(wand.getFocusItem(itemstack), FocusUpgradeType.architect)) {
                    for (BlockPos c : getArchitectBlocks(itemstack, world, pos.getX(), pos.getY(), pos.getZ(), mop.sideHit.getIndex(), player))
                        BlockSwapEvents.addSwapper(world, c, world.getBlockState(c), pb, 0, player, slot);
                } else {
                    BlockSwapEvents.addSwapper(world, pos, state, pb, 3 + wand.getFocusEnlarge(itemstack), player, slot);
                }
            }
        }
        return itemstack;
    }

    @Override
    public boolean onEntitySwing(EntityLivingBase player, ItemStack stack) {
        if (!player.world.isRemote && player instanceof EntityPlayer p) {
            ItemStack pb = getPickedBlock(stack);
            RayTraceResult mop = lookedBlock(player.world, p);
            if (mop != null && mop.typeOfHit == RayTraceResult.Type.BLOCK) {
                BlockPos pos = mop.getBlockPos();
                IBlockState state = player.world.getBlockState(pos);
                if (pb != null && player.world.getTileEntity(pos) == null && state.getMaterial() != MaterialTaint.TAINT)
                    BlockSwapEvents.addSwapper(player.world, pos, state, pb, 0, p, p.inventory.currentItem);
            }
        }
        return super.onEntitySwing(player, stack);
    }

    public void storePickedBlock(ItemStack stack, ItemStack out) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound().setTag("picked", out.writeToNBT(new NBTTagCompound()));
    }

    public ItemStack getPickedBlock(ItemStack stack) {
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey("picked")) {
            ItemStack out = new ItemStack(stack.getTagCompound().getCompoundTag("picked"));
            return out.isEmpty() ? null : out;
        }
        return null;
    }

    @Override public int getFocusColor(ItemStack s) { return 8747923; }

    @Override
    public AspectList getVisCost(ItemStack s) {
        if (isUpgradedWith(s, FocusUpgradeType.silktouch)) {
            if (cost2 == null) {
                cost2 = new AspectList().add(Aspect.AIR, 1).add(Aspect.FIRE, 1).add(Aspect.EARTH, 1).add(Aspect.WATER, 1).add(Aspect.ORDER, 1).add(Aspect.ENTROPY, 1);
                cost2.add(cost);
            }
            return cost2;
        }
        return cost;
    }

    @Override
    public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack s, int rank) {
        switch (rank) {
            case 1: case 2: case 4: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.enlarge};
            case 3: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.enlarge, FocusUpgradeType.treasure, FocusUpgradeType.architect};
            case 5: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.enlarge, FocusUpgradeType.silktouch};
            default: return null;
        }
    }

    @Override public int getMaxAreaSize(ItemStack f) { return 3 + getUpgradeLevel(f, FocusUpgradeType.enlarge) * 2; }

    @Override
    public ArrayList<BlockPos> getArchitectBlocks(ItemStack stack, World world, int x, int y, int z, int side, EntityPlayer player) {
        IBlockState bi = world.getBlockState(new BlockPos(x, y, z));
        ArrayList<BlockPos> out = new ArrayList<>();
        Set<BlockPos> checked = new HashSet<>();
        if (side != 2 && side != 3) check(world, x, y, z, bi, new BlockPos(x, y, z), side, com.electrifiedded.thaumcraft4.items.wands.WandManager.getAreaX(stack),
                com.electrifiedded.thaumcraft4.items.wands.WandManager.getAreaZ(stack), out, player, checked);
        else check(world, x, y, z, bi, new BlockPos(x, y, z), side, com.electrifiedded.thaumcraft4.items.wands.WandManager.getAreaZ(stack),
                com.electrifiedded.thaumcraft4.items.wands.WandManager.getAreaX(stack), out, player, checked);
        return out;
    }

    private void check(World world, int x, int y, int z, IBlockState bi, BlockPos pos, int side, int sizeX, int sizeZ,
                       ArrayList<BlockPos> list, EntityPlayer player, Set<BlockPos> checked) {
        if (!checked.add(pos)) return;
        switch (side) {
            case 0: case 1:
                if (Math.abs(pos.getX() - x) > sizeX || Math.abs(pos.getZ() - z) > sizeZ) return;
                break;
            case 2: case 3:
                if (Math.abs(pos.getX() - x) > sizeX || Math.abs(pos.getY() - y) > sizeZ) return;
                break;
            default:
                if (Math.abs(pos.getY() - y) > sizeX || Math.abs(pos.getZ() - z) > sizeZ) return;
        }
        if (world.getBlockState(pos) == bi && BlockSwapEvents.isBlockExposed(world, pos) && !world.isAirBlock(pos)
                && bi.getBlockHardness(world, pos) >= 0.0F && world.isBlockModifiable(player, pos)) {
            list.add(pos);
            for (EnumFacing dir : EnumFacing.values())
                if (dir.getIndex() != side && dir.getOpposite().getIndex() != side) check(world, x, y, z, bi, pos.offset(dir), side, sizeX, sizeZ, list, player, checked);
        }
    }

    @Override
    public boolean showAxis(ItemStack stack, World world, EntityPlayer player, int side, EnumAxis axis) {
        int dim = com.electrifiedded.thaumcraft4.items.wands.WandManager.getAreaDim(stack);
        switch (side) {
            case 0: case 1: return axis == EnumAxis.X && (dim == 0 || dim == 1) || axis == EnumAxis.Z && (dim == 0 || dim == 2);
            case 2: case 3: return axis == EnumAxis.Y && (dim == 0 || dim == 1) || axis == EnumAxis.X && (dim == 0 || dim == 2);
            default: return axis == EnumAxis.Y && (dim == 0 || dim == 1) || axis == EnumAxis.Z && (dim == 0 || dim == 2);
        }
    }
}
