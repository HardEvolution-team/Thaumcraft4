package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidFinite;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * TC4 flux goo: finite, slows and vis-exhausts what wades through it, evaporates into flux gas, levels 2-5 / 6+ turn
 * into thaumic slimes, level 6+ may taint the biome into fibrous taint.
 */
public class BlockFluxGoo extends BlockFluidFinite {


    private SoundType gore;

    public BlockFluxGoo(Fluid fluid) {
        super(fluid, MaterialTaint.FLUX_GOO);
        setCreativeTab(TC4Tab.TAB);
    }

    static SoundEvent sound(String name) {
        return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", name));
    }

    @Override
    public SoundType getSoundType(IBlockState state, World world, BlockPos pos, @Nullable Entity entity) {
        if (gore == null) {
            SoundEvent s = sound("gore");
            if (s == null) return SoundType.SLIME;
            gore = new SoundType(1.0F, 1.0F, s, s, s, s, s);
        }
        return gore;
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        int md = state.getValue(LEVEL);
        if (entity instanceof com.electrifiedded.thaumcraft4.entities.monster.EntityThaumicSlime slime) {
            if (!world.isRemote && slime.getSlimeSize() < md && world.rand.nextBoolean()) {
                slime.setSlimeSize(slime.getSlimeSize() + 1);
                if (md > 1) world.setBlockState(pos, state.withProperty(LEVEL, md - 1), 3);
                else world.setBlockToAir(pos);
            }
            return;
        }
        float q = getQuantaPercentage(world, pos);
        entity.motionX *= 1.0F - q;
        entity.motionZ *= 1.0F - q;
        if (entity instanceof EntityLivingBase && TC4Potions.VIS_EXHAUST != null) {
            PotionEffect pe = new PotionEffect(TC4Potions.VIS_EXHAUST, 600, md / 3, true, true);
            pe.setCurativeItems(new java.util.ArrayList<>());
            ((EntityLivingBase) entity).addPotionEffect(pe);
        }
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        super.updateTick(world, pos, state, rand);
        state = world.getBlockState(pos);
        if (state.getBlock() != this) return;
        int meta = state.getValue(LEVEL);
        boolean airAbove = world.isAirBlock(pos.up());
        if (meta >= 2 && meta < 6 && airAbove && rand.nextInt(25) == 0) {
            spawnSlime(world, pos, 1);
        } else if (meta >= 6 && airAbove) {
            if (rand.nextInt(25) == 0) spawnSlime(world, pos, 2);
            else if (TC4Config.taintFromFlux && rand.nextInt(50) == 0) {
                com.electrifiedded.thaumcraft4.world.WorldUtils.setBiomeAt(world, pos.getX(), pos.getZ(), com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes.biomeTaint);
                world.setBlockState(pos, com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockTaintFibres, 0), 3);
                world.addBlockEvent(pos, com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockTaintFibres, 1, 0);
            }
        } else if (rand.nextInt(30) == 0) {
            if (meta == 0) world.setBlockToAir(pos);
            else {
                world.setBlockState(pos, state.withProperty(LEVEL, meta - 1), 3);
                Block gas = com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockFluxGas;
                if (gas != null && rand.nextBoolean() && world.isAirBlock(pos.up())) world.setBlockState(pos.up(), gas.getDefaultState(), 3);
            }
        }
    }

    private void spawnSlime(World world, BlockPos pos, int size) {
        world.setBlockToAir(pos);
        com.electrifiedded.thaumcraft4.entities.monster.EntityThaumicSlime slime = new com.electrifiedded.thaumcraft4.entities.monster.EntityThaumicSlime(world);
        slime.setLocationAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        slime.setSlimeSize(size);
        world.spawnEntity(slime);
        SoundEvent s = sound("gore");
        if (s != null) world.playSound(null, pos, s, net.minecraft.util.SoundCategory.HOSTILE, 1.0F, 1.0F);
    }

    @Override
    public boolean isReplaceable(IBlockAccess world, BlockPos pos) {
        return world.getBlockState(pos).getValue(LEVEL) < 2;
    }
}
