package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileMirror;
import com.electrifiedded.thaumcraft4.tiles.TileMirrorEssentia;
import com.electrifiedded.thaumcraft4.tiles.TileMirrorLink;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** TC4 BlockMirrorItem: right-clicking a placed, unlinked mirror with a blank one makes a linked copy (the pair); placing a linked one restores the link. */
public class BlockMirrorItem extends ItemBlockMeta {
    public BlockMirrorItem(Block block) { super(block); }

    @Override
    public String getTranslationKey(ItemStack stack) { return super.getTranslationKey() + "." + (stack.getMetadata() < 6 ? 0 : 6); }

    @Override public EnumRarity getRarity(ItemStack stack) { return EnumRarity.UNCOMMON; }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, EnumHand hand) {
        if (world.getBlockState(pos).getBlock() != ConfigBlocks.blockMirror) return EnumActionResult.PASS;
        if (world.isRemote) { player.swingArm(hand); return EnumActionResult.PASS; }
        ItemStack stack = player.getHeldItem(hand);
        boolean ess = stack.getMetadata() > 5;
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileMirrorLink tm && ess == (tm instanceof TileMirrorEssentia)) {
            if (!tm.isLinkValid()) {
                ItemStack st = stack.copy();
                st.setCount(1);
                st.setItemDamage(ess ? 7 : 1);
                st.setTagInfo("linkX", new NBTTagInt(pos.getX()));
                st.setTagInfo("linkY", new NBTTagInt(pos.getY()));
                st.setTagInfo("linkZ", new NBTTagInt(pos.getZ()));
                st.setTagInfo("linkDim", new NBTTagInt(world.provider.getDimension()));
                st.setTagInfo("dimname", new NBTTagString(world.provider.getDimensionType().getName()));
                TC4Sounds.atEntityPos(world, pos, "jar", 1.0F, 2.0F);
                if (!player.inventory.addItemStackToInventory(st)) world.spawnEntity(new EntityItem(world, player.posX, player.posY, player.posZ, st));
                if (!player.capabilities.isCreativeMode) stack.shrink(1);
                player.inventoryContainer.detectAndSendChanges();
            } else player.sendMessage(new TextComponentString("§5§oThat mirror is already linked to a valid destination."));
        }
        return EnumActionResult.PASS;
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, IBlockState newState) {
        boolean ret = super.placeBlockAt(stack, player, world, pos, side, hx, hy, hz, newState);
        if (ret && !world.isRemote && stack.hasTagCompound() && world.getTileEntity(pos) instanceof TileMirrorLink tm) {
            NBTTagCompound t = stack.getTagCompound();
            tm.linkX = t.getInteger("linkX");
            tm.linkY = t.getInteger("linkY");
            tm.linkZ = t.getInteger("linkZ");
            tm.linkDim = t.getInteger("linkDim");
            tm.restoreLink();
        }
        return ret;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> list, ITooltipFlag flag) {
        if (stack.hasTagCompound()) {
            NBTTagCompound t = stack.getTagCompound();
            list.add("Linked to " + t.getInteger("linkX") + "," + t.getInteger("linkY") + "," + t.getInteger("linkZ") + " in " + t.getString("dimname"));
        }
    }
}
