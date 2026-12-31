package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.client.fx.TC4Fx;
import com.electrifiedded.thaumcraft4.client.fx.TC4Particles;

/** TC4 TileNitor (blockAiry meta 1): the flame of a placed Nitor - red motes with a smaller yellow core, rising and shrinking. */
public class TileNitor extends TileThaumcraft {
    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (!world.isRemote) return;
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
        if (world.rand.nextInt(9 - TC4Fx.count(2)) == 0)
            TC4Particles.wisp(world, x, y, z, pos.getX() + 0.3F + world.rand.nextFloat() * 0.4F, y, pos.getZ() + 0.3F + world.rand.nextFloat() * 0.4F, 0.5F, 4, true, -0.025F);
        if (world.rand.nextInt(15 - TC4Fx.count(4)) == 0)
            TC4Particles.wisp(world, x, y, z, pos.getX() + 0.4F + world.rand.nextFloat() * 0.2F, y, pos.getZ() + 0.4F + world.rand.nextFloat() * 0.2F, 0.25F, 1, true, -0.02F);
    }
}
