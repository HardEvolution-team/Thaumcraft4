package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.IScribeTools;
import com.electrifiedded.thaumcraft4.blocks.BlockTable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemInkwell (Scribing Tools): 100 uses; used on a table next to another table makes the research table. */
public class ItemInkwell extends Item implements IScribeTools {
    @SideOnly(Side.CLIENT)
    public IIcon icon;

    public ItemInkwell() {
        setMaxStackSize(1);
        setMaxDamage(100);
        setHasSubtypes(false);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:inkwell"); }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return icon; }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, EnumHand hand) {
        return BlockTable.makeResearchTable(world, pos, player, player.getHeldItem(hand)) ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
    }
}
