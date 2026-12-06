package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import net.minecraft.util.EnumFacing;

/** TC4 TileJarFillableVoid (Void Jar): accepts any amount and destroys the overflow. */
public class TileJarFillableVoid extends TileJarFillable {
    @Override
    public int addToContainer(Aspect tt, int am) {
        boolean up = amount < maxAmount;
        if (am == 0) return am;
        if (tt == aspect || amount == 0) {
            aspect = tt;
            amount += am;
            am = 0;
            if (amount > maxAmount) amount = maxAmount;
        }
        if (up) sync();
        return am;
    }

    @Override public int getMinimumSuction() { return aspectFilter != null ? 48 : 32; }
    @Override public int getSuctionAmount(EnumFacing loc) { return aspectFilter != null && amount < maxAmount ? 48 : 32; }

    @Override
    public void updateEntity() {
        if (!world.isRemote && ++count % 5 == 0) fillJar();
    }
}
