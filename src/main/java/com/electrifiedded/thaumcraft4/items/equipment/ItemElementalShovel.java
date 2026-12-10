package com.electrifiedded.thaumcraft4.items.equipment;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.IRepairable;
import com.electrifiedded.thaumcraft4.items.armor.TC4Armor;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.util.ToolUtils;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.*;

/** TC4 ItemElementalShovel (Shovel of the Earthmover): 3x3 digging, right click places a 3x3 of the clicked block. */
public class ItemElementalShovel extends ItemSpade implements IRepairable, com.electrifiedded.thaumcraft4.api.IArchitect {
    /** 1.7 tools were held like tools (1.12 only picks item/handheld for isFull3D). */
    @Override public boolean isFull3D() { return true; }

    private static final Set<Block> EFFECTIVE = new HashSet<>(Arrays.asList(Blocks.GRASS, Blocks.DIRT, Blocks.SAND, Blocks.GRAVEL,
            Blocks.SNOW_LAYER, Blocks.SNOW, Blocks.CLAY, Blocks.FARMLAND, Blocks.SOUL_SAND, Blocks.MYCELIUM));
    int side = 0;

    public ItemElementalShovel(ToolMaterial m) { super(m); setCreativeTab(TC4Tab.TAB); }
    public IIcon icon;

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:elementalshovel"); }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return icon; }

    @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.RARE; }

    @Override
    public boolean getIsRepairable(ItemStack a, ItemStack b) {
        ItemStack r = TC4Armor.resource(2);
        return !r.isEmpty() && r.isItemEqual(b) || super.getIsRepairable(a, b);
    }
    /** offsets of the placement plane, TC4 orientation modes 0/1/2 ("or" NBT, changed with the focus key) */
    private static int[] offs(ItemStack stack, EntityPlayer player, int side, int aa, int bb) {
        int xx = 0, yy = 0, zz = 0;
        byte o = getOrientation(stack);
        int l = MathHelper.floor(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
        if (o == 1) {
            yy = bb;
            if (side <= 1) { if (l != 0 && l != 2) zz = aa; else xx = aa; }
            else if (side <= 3) zz = aa;
            else xx = aa;
        } else if (o == 2) {
            if (side <= 1) { yy = bb; if (l != 0 && l != 2) zz = aa; else xx = aa; }
            else { zz = bb; xx = aa; }
        } else if (side <= 1) { xx = aa; zz = bb; }
        else if (side <= 3) { xx = aa; yy = bb; }
        else { zz = aa; yy = bb; }
        return new int[]{xx, yy, zz};
    }

    private static boolean replaceable(World world, BlockPos p) {
        IBlockState s = world.getBlockState(p);
        Block b = s.getBlock();
        return world.isAirBlock(p) || b == Blocks.VINE || b == Blocks.TALLGRASS || s.getMaterial() == net.minecraft.block.material.Material.WATER
                || b == Blocks.DEADBUSH || b.isReplaceable(world, p);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing face, float hx, float hy, float hz) {
        ItemStack stack = player.getHeldItem(hand);
        int side = face.getIndex();
        IBlockState state = world.getBlockState(pos);
        Block bi = state.getBlock();
        int md = bi.getMetaFromState(state);
        if (world.getTileEntity(pos) != null) return EnumActionResult.PASS;
        for (int aa = -1; aa <= 1; aa++) {
            for (int bb = -1; bb <= 1; bb++) {
                int[] o = offs(stack, player, side, aa, bb);
                BlockPos p = pos.add(o[0] + face.getXOffset(), o[1] + face.getYOffset(), o[2] + face.getZOffset());
                if (!replaceable(world, p)) continue;
                IBlockState place = null;
                if (player.capabilities.isCreativeMode || consume(player, Item.getItemFromBlock(bi), md)) place = state;
                else if (bi == Blocks.GRASS && consume(player, Item.getItemFromBlock(Blocks.DIRT), 0)) place = Blocks.DIRT.getDefaultState();
                if (place == null) continue;
                world.playSound(null, p, place.getBlock().getSoundType(place, world, p, player).getPlaceSound(), SoundCategory.BLOCKS, 0.6F, 0.9F + world.rand.nextFloat() * 0.2F);
                if (!world.isRemote) {
                    world.setBlockState(p, place, 3);
                    stack.damageItem(1, player);
                    MsgBlockSparkle.send(world, p, place == state ? 8401408 : 3);
                }
                player.swingArm(hand);
            }
        }
        return EnumActionResult.SUCCESS;
    }

    private static boolean consume(EntityPlayer player, Item item, int meta) {
        if (item == Items.AIR) return false;
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack s = player.inventory.getStackInSlot(i);
            if (s.getItem() == item && s.getMetadata() == meta) {
                s.shrink(1);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, EntityPlayer player) {
        if (!ToolUtils.isHarvesting()) side = ToolUtils.lookSide(player);
        return super.onBlockStartBreak(stack, pos, player);
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, IBlockState state, BlockPos pos, EntityLivingBase ent) {
        if (ent.isSneaking() || ToolUtils.isHarvesting()) return super.onBlockDestroyed(stack, world, state, pos, ent);
        if (!world.isRemote && ent instanceof EntityPlayer
                && (net.minecraftforge.common.ForgeHooks.isToolEffective(world, pos, stack) || EFFECTIVE.contains(state.getBlock()))) {
            ToolUtils.areaHarvest(stack, world, pos, side, (EntityPlayer) ent, EFFECTIVE);
        }
        return super.onBlockDestroyed(stack, world, state, pos, ent);
    }

    @Override
    public ArrayList<BlockPos> getArchitectBlocks(ItemStack stack, World world, int x, int y, int z, int side, EntityPlayer player) {
        ArrayList<BlockPos> b = new ArrayList<>();
        if (!player.isSneaking()) return b;
        EnumFacing f = EnumFacing.byIndex(side);
        for (int aa = -1; aa <= 1; aa++) for (int bb = -1; bb <= 1; bb++) {
            int[] o = offs(stack, player, side, aa, bb);
            BlockPos p = new BlockPos(x + o[0] + f.getXOffset(), y + o[1] + f.getYOffset(), z + o[2] + f.getZOffset());
            if (replaceable(world, p)) b.add(p);
        }
        return b;
    }

    @Override
    public boolean showAxis(ItemStack stack, World world, EntityPlayer player, int side, EnumAxis axis) { return false; }

    public static byte getOrientation(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().hasKey("or") ? stack.getTagCompound().getByte("or") : 0;
    }

    public static void setOrientation(ItemStack stack, byte o) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
        stack.getTagCompound().setByte("or", (byte) (o % 3));
    }
}
