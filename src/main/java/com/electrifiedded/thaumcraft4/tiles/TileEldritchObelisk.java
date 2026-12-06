package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.entities.IEldritchMob;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.AxisAlignedBB;

import java.util.List;

/** TC4 TileEldritchObelisk: eldritch mobs within 6 blocks get Strength + Regeneration. */
public class TileEldritchObelisk extends TileThaumcraft {
    private int counter = 0;

    @Override public boolean isTicking() { return true; }
    @Override public double getMaxRenderDistanceSquared() { return 9216.0; }
    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(xCoord, yCoord, zCoord, xCoord + 1, yCoord + 5, zCoord + 1); }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (!world.isRemote && counter++ % 20 == 0) {
            AxisAlignedBB box = new AxisAlignedBB(xCoord + 0.5 - 6, yCoord - 6, zCoord + 0.5 - 6, xCoord + 0.5 + 6, yCoord + 6, zCoord + 0.5 + 6);
            List<EntityLivingBase> list = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
            for (EntityLivingBase e : list) {
                if (e instanceof IEldritchMob && !e.isPotionActive(MobEffects.REGENERATION)) {
                    e.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 40, 0, true, true));
                    e.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 40, 0, true, true));
                }
            }
        }
    }
}
