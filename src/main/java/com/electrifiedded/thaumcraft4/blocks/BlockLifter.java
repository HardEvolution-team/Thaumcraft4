package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.client.fx.TC4Particles;
import com.electrifiedded.thaumcraft4.tiles.TileLifter;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** TC4 BlockLifter (Arcane Levitator). Drawn as a plain cube with the lifter textures (TC4 used a custom model). */
public class BlockLifter extends LegacyBlock {
    public IIcon iconTop, iconBottom, iconSide;

    public BlockLifter() {
        super(Material.WOOD);
        setHardness(2.5F);
        setResistance(15.0F);
        setStepSound(SoundType.WOOD);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override @SideOnly(Side.CLIENT) public void registerBlockIcons(IIconRegister ir) {
        iconTop = ir.registerIcon("thaumcraft4:liftertop");
        iconBottom = ir.registerIcon("thaumcraft4:arcaneearbottom");
        iconSide = ir.registerIcon("thaumcraft4:lifterside");
    }

    @Override public IIcon getIcon(int side, int meta) { return side == 0 ? iconBottom : side == 1 ? iconTop : iconSide; }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new TileLifter(); }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World w, BlockPos pos, Random r) {
        if (w.getTileEntity(pos) instanceof TileLifter t && !t.gettingPower() && t.rangeAbove > 0)
            TC4Particles.sparkle(w, pos.getX() + 0.2F + r.nextFloat() * 0.6F, pos.getY() + 1, pos.getZ() + 0.2F + r.nextFloat() * 0.6F, 1.0F, 3, -0.3F);
    }

    @Override public boolean canConnectRedstone(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) { return side != null && side.getAxis().isHorizontal(); }

    @Override
    public void onBlockAdded(World world, BlockPos pos, IBlockState state) {
        updateStack(world, pos);
        super.onBlockAdded(world, pos, state);
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        updateStack(world, pos);
        super.breakBlock(world, pos, state);
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
        if (world.getTileEntity(pos) instanceof TileLifter t && t.gettingPower() != t.lastPowerState) updateStack(world, pos);
        super.neighborChanged(state, world, pos, blockIn, fromPos);
    }

    private void updateStack(World world, BlockPos pos) {
        for (int c = 1; world.getBlockState(pos.down(c)).getBlock() == this; c++)
            if (world.getTileEntity(pos.down(c)) instanceof TileLifter t) t.requiresUpdate = true;
    }
}
