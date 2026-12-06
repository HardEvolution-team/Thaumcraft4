package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaContainerItem;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileJarFillable;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** TC4 ItemJarFilled: a Warded Jar (meta 0) / Void Jar (3) carrying essentia (and a label filter) in its NBT; placing it restores the content. */
public class ItemJarFilled extends Item implements IEssentiaContainerItem {
    @SideOnly(Side.CLIENT) public IIcon icon;

    public ItemJarFilled() {
        setMaxStackSize(1);
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:blank"); }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int dmg) { return icon; }

    @Override
    public int getMetadata(int dmg) { return dmg; }

    @Override
    public String getTranslationKey(ItemStack stack) { return stack.getMetadata() == 3 ? super.getTranslationKey(stack) + ".void" : super.getTranslationKey(stack); }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> list, ITooltipFlag flag) {
        net.minecraft.entity.player.EntityPlayer player = net.minecraft.client.Minecraft.getMinecraft().player;
        com.electrifiedded.thaumcraft4.research.PlayerKnowledge k = player == null ? null : com.electrifiedded.thaumcraft4.research.KnowledgeCap.get(player);
        AspectList aspects = getAspects(stack);
        if (aspects != null && aspects.size() > 0) {
            for (Aspect tag : aspects.getAspectsSorted())
                list.add(k != null && k.hasDiscoveredAspect(tag) ? tag.getName() + " x " + aspects.getAmount(tag) : net.minecraft.client.resources.I18n.format("tc.aspect.unknown"));
        }
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey("AspectFilter")) {
            Aspect tag = Aspect.getAspect(stack.getTagCompound().getString("AspectFilter"));
            if (tag != null) list.add("§5" + (k != null && k.hasDiscoveredAspect(tag) ? tag.getName() : net.minecraft.client.resources.I18n.format("tc.aspect.unknown")));
        }
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        ItemStack stack = player.getHeldItem(hand);
        IBlockState st = world.getBlockState(pos);
        if (!st.getBlock().isReplaceable(world, pos)) pos = pos.offset(side);
        if (stack.isEmpty() || !player.canPlayerEdit(pos, side, stack)) return EnumActionResult.FAIL;
        Block jar = ConfigBlocks.blockJar;
        if (!world.mayPlace(jar, pos, false, side, player)) return EnumActionResult.FAIL;
        IBlockState ns = LegacyMetaBlock.state(jar, getMetadata(stack.getMetadata()));
        if (!world.setBlockState(pos, ns, 3)) return EnumActionResult.FAIL;
        if (world.getBlockState(pos).getBlock() == jar) {
            jar.onBlockPlacedBy(world, pos, ns, player, stack);
            if (world.getTileEntity(pos) instanceof TileJarFillable t && stack.hasTagCompound()) {
                AspectList aspects = getAspects(stack);
                if (aspects != null && aspects.size() == 1) {
                    t.amount = aspects.getAmount(aspects.getAspects()[0]);
                    t.aspect = aspects.getAspects()[0];
                }
                t.aspectFilter = Aspect.getAspect(stack.getTagCompound().getString("AspectFilter"));
                t.sync();
            }
        }
        net.minecraft.block.SoundType sound = jar.getSoundType(ns, world, pos, player);
        world.playSound(player, pos, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        stack.shrink(1);
        return EnumActionResult.SUCCESS;
    }

    @Override
    public AspectList getAspects(ItemStack stack) {
        if (!stack.hasTagCompound()) return null;
        AspectList aspects = new AspectList();
        aspects.readFromNBT(stack.getTagCompound());
        return aspects.size() > 0 ? aspects : null;
    }

    public Aspect getFilter(ItemStack stack) {
        return stack.hasTagCompound() ? Aspect.getAspect(stack.getTagCompound().getString("AspectFilter")) : null;
    }

    @Override
    public void setAspects(ItemStack stack, AspectList aspects) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        aspects.writeToNBT(stack.getTagCompound());
    }
}
