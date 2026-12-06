package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.damagesource.DamageSourceThaumcraft;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidFinite;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** TC4 liquid death: finite (4 quanta), dissolves living things for level+1 damage. Slimy bubbles FX -> 14.3. */
public class BlockFluidDeath extends BlockFluidFinite {
    public BlockFluidDeath(Fluid fluid) {
        super(fluid, Material.WATER);
        setCreativeTab(TC4Tab.TAB);
        setQuantaPerBlock(4);
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        if (!world.isRemote && entity instanceof EntityLivingBase)
            entity.attackEntityFrom(DamageSourceThaumcraft.dissolve, state.getValue(LEVEL) + 1);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        if (rand.nextInt(50) == 0)
            world.playSound(pos.getX() + rand.nextFloat(), pos.getY() + 1.0, pos.getZ() + rand.nextFloat(), SoundEvents.BLOCK_LAVA_POP,
                    SoundCategory.BLOCKS, 0.1F + rand.nextFloat() * 0.1F, 0.9F + rand.nextFloat() * 0.15F, false);
        super.randomDisplayTick(state, world, pos, rand);
    }
}
