package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaContainerItem;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileJarNode;
import com.electrifiedded.thaumcraft4.api.nodes.NodeModifier;
import com.electrifiedded.thaumcraft4.api.nodes.NodeType;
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

/** TC4 ItemJarNode "BlockJarNodeItem": a jarred aura node (aspects, type, modifier, id in NBT); placing it puts the node jar back. */
public class ItemJarNode extends Item implements IEssentiaContainerItem {
    @SideOnly(Side.CLIENT) public IIcon icon;

    public ItemJarNode() {
        setMaxDamage(0);
        setMaxStackSize(1);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:blank"); }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int dmg) { return icon; }

    @Override public int getMetadata(int dmg) { return dmg; }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> list, ITooltipFlag flag) {
        net.minecraft.entity.player.EntityPlayer player = net.minecraft.client.Minecraft.getMinecraft().player;
        com.electrifiedded.thaumcraft4.research.PlayerKnowledge k = player == null ? null : com.electrifiedded.thaumcraft4.research.KnowledgeCap.get(player);
        NodeType type = getNodeType(stack);
        String desc = "§9" + net.minecraft.client.resources.I18n.format("nodetype." + type + ".name");
        if (getNodeModifier(stack) != null) desc += ", " + net.minecraft.client.resources.I18n.format("nodemod." + getNodeModifier(stack) + ".name");
        list.add(desc);
        AspectList aspects = getAspects(stack);
        if (aspects != null && aspects.size() > 0)
            for (Aspect tag : aspects.getAspectsSorted())
                list.add(k != null && k.hasDiscoveredAspect(tag) ? tag.getName() + " x " + aspects.getAmount(tag) : net.minecraft.client.resources.I18n.format("tc.aspect.unknown"));
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        ItemStack stack = player.getHeldItem(hand);
        IBlockState st = world.getBlockState(pos);
        if (!st.getBlock().isReplaceable(world, pos)) pos = pos.offset(side);
        if (stack.isEmpty() || !player.canPlayerEdit(pos, side, stack)) return EnumActionResult.FAIL;
        Block jar = ConfigBlocks.blockJar;
        if (!world.mayPlace(jar, pos, false, side, player)) return EnumActionResult.FAIL;
        IBlockState ns = LegacyMetaBlock.state(jar, 2);
        if (!world.setBlockState(pos, ns, 3)) return EnumActionResult.FAIL;
        if (world.getBlockState(pos).getBlock() == jar) {
            jar.onBlockPlacedBy(world, pos, ns, player, stack);
            if (world.getTileEntity(pos) instanceof TileJarNode t && stack.hasTagCompound()) {
                AspectList aspects = getAspects(stack);
                if (aspects != null) {
                    t.setAspects(aspects);
                    t.setNodeType(getNodeType(stack));
                    t.setNodeModifier(getNodeModifier(stack));
                    t.setId(getNodeId(stack));
                    t.markDirty();
                }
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

    @Override
    public void setAspects(ItemStack stack, AspectList aspects) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        aspects.writeToNBT(stack.getTagCompound());
    }

    public void setNodeAttributes(ItemStack stack, NodeType type, NodeModifier mod, String id) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound().setInteger("nodetype", type.ordinal());
        if (mod != null) stack.getTagCompound().setInteger("nodemod", mod.ordinal());
        stack.getTagCompound().setString("nodeid", id);
    }

    public NodeType getNodeType(ItemStack stack) {
        return !stack.hasTagCompound() ? NodeType.NORMAL : NodeType.values()[stack.getTagCompound().getInteger("nodetype")];
    }

    public NodeModifier getNodeModifier(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().hasKey("nodemod") ? NodeModifier.values()[stack.getTagCompound().getInteger("nodemod")] : null;
    }

    public String getNodeId(ItemStack stack) { return !stack.hasTagCompound() ? "0" : stack.getTagCompound().getString("nodeid"); }
}
