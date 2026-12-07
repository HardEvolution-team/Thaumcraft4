package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;

import java.util.ArrayList;
import java.util.List;

/** TC4 TileArcaneLampFertility: stores up to 4 victus; every 300 ticks puts a pair of same-type adult animals (max 7 nearby) in love. */
public class TileArcaneLampFertility extends TileArcaneLampEssentia {
    int count;

    @Override protected Aspect aspect() { return Aspect.LIFE; }

    @Override
    public void updateEntity() {
        if (world.isRemote) return;
        if (charges < 4 && drawEssentia()) { charges++; sync(); }
        if (charges > 1 && count++ % 300 == 0) updateAnimals();
    }

    private void updateAnimals() {
        List<EntityAnimal> all = world.getEntitiesWithinAABB(EntityAnimal.class, new AxisAlignedBB(pos).grow(7));
        for (EntityAnimal a : all) {
            if (a.getGrowingAge() != 0 || a.isInLove()) continue;
            List<EntityAnimal> same = new ArrayList<>();
            for (EntityAnimal o : all) if (o.getClass() == a.getClass()) same.add(o);
            if (same.size() > 7) continue;
            EntityAnimal partner = null;
            for (EntityAnimal o : same) {
                if (o.getGrowingAge() != 0 || o.isInLove()) continue;
                if (partner != null) {
                    charges -= 2;
                    o.setInLove(null);
                    partner.setInLove(null);
                    sync();
                    return;
                }
                partner = o;
            }
        }
    }

    @Override public int getSuctionAmount(EnumFacing face) { return face == facing ? 128 - charges * 10 : 0; }

    @Override
    public void readCustomNBT(NBTTagCompound t) {
        facing = EnumFacing.byIndex(t.getInteger("orientation"));
        charges = t.getInteger("charges");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound t) {
        t.setInteger("orientation", facing.getIndex());
        t.setInteger("charges", charges);
    }
}
