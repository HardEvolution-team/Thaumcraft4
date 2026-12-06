package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidFinite;
import net.minecraftforge.fluids.Fluid;

/** TC4 flux gas: rising finite gas; 1/10 per touch gives vis exhaustion or nausea to the living (not tainted/undead) and thins out. */
public class BlockFluxGas extends BlockFluidFinite {
    public BlockFluxGas(Fluid fluid) {
        super(fluid, MaterialTaint.FLUX_GOO);
        setCreativeTab(TC4Tab.TAB);
        densityDir = 1;
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        if (world.isRemote || world.rand.nextInt(10) != 0 || !(entity instanceof EntityLivingBase)) return;
        EntityLivingBase e = (EntityLivingBase) entity;
        if (e instanceof ITaintedMob || e.isEntityUndead() || TC4Potions.VIS_EXHAUST == null
                || e.isPotionActive(TC4Potions.VIS_EXHAUST) || e.isPotionActive(MobEffects.NAUSEA)) return;
        int md = state.getValue(LEVEL);
        if (world.rand.nextBoolean()) {
            PotionEffect pe = new PotionEffect(TC4Potions.VIS_EXHAUST, 1200, md / 3, true, true);
            pe.setCurativeItems(new java.util.ArrayList<>());
            e.addPotionEffect(pe);
        } else {
            e.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 80 + md * 20, 0, false, true));
        }
        if (md > 0) world.setBlockState(pos, state.withProperty(LEVEL, md - 1), 3);
        else world.setBlockToAir(pos);
    }

    @Override
    public boolean isReplaceable(IBlockAccess world, BlockPos pos) {
        return world.getBlockState(pos).getValue(LEVEL) < 2;
    }
}
