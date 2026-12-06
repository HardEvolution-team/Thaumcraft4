package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

/**
 * TC4 blockWoodenDevice. Ported so far: 6 greatwood planks, 7 silverwood planks. Devices come with their stages:
 * 0 arcane bellows, 1 arcane ear, 2/3 arcane pressure plate, 4 bore base, 5 arcane bore (stage 9), 8 banners (9.3).
 */
public class BlockWoodenDevice extends LegacyBlock {
    @SideOnly(Side.CLIENT)
    public IIcon iconDefault, iconSilverwood, iconGreatwood;

    public BlockWoodenDevice() {
        super(Material.WOOD);
        setHardness(2.5F);
        setResistance(10.0F);
        setStepSound(SoundType.WOOD);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        iconDefault = ir.registerIcon("thaumcraft4:woodplain");
        iconSilverwood = ir.registerIcon("thaumcraft4:planks_silverwood");
        iconGreatwood = ir.registerIcon("thaumcraft4:planks_greatwood");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta == 6) return iconGreatwood;
        if (meta == 7) return iconSilverwood;
        return iconDefault;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 6));
        list.add(new ItemStack(item, 1, 7));
    }

    @Override
    public int damageDropped(int meta) {
        return meta == 3 ? 2 : meta;
    }

    @Override
    public boolean isSideSolid(net.minecraft.block.state.IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return true;
    }

    @Override
    public int getFlammability(IBlockAccess world, BlockPos pos, EnumFacing face) {
        int m = meta(world, pos);
        return m == 6 || m == 7 ? 20 : 0;
    }

    @Override
    public int getFireSpreadSpeed(IBlockAccess world, BlockPos pos, EnumFacing face) {
        int m = meta(world, pos);
        return m == 6 || m == 7 ? 5 : 0;
    }
}
