package com.electrifiedded.thaumcraft4.world.dim;

import com.electrifiedded.thaumcraft4.tiles.TileEldritchPortal;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ITeleporter;

/** TC4 TeleporterThaumcraft: puts the entity beside the nearest eldritch portal (no portal creation). */
public class TeleporterThaumcraft implements ITeleporter {
    private final WorldServer target;

    public TeleporterThaumcraft(WorldServer target) { this.target = target; }

    @Override
    public void placeEntity(World world, Entity e, float yaw) {
        BlockPos best = null;
        double bd = 128.0 * 128.0;
        for (TileEntity te : new java.util.ArrayList<>(target.loadedTileEntityList)) {
            if (!(te instanceof TileEldritchPortal)) continue;
            double d = te.getDistanceSq(e.posX, te.getPos().getY(), e.posZ);
            if (d < bd) { bd = d; best = te.getPos(); }
        }
        e.motionX = e.motionY = e.motionZ = 0.0;
        if (best != null) {
            e.setLocationAndAngles(best.getX() + 0.5 + (target.rand.nextBoolean() ? 1 : -1), best.getY(), best.getZ() + 0.5 + (target.rand.nextBoolean() ? 1 : -1), yaw, e.rotationPitch);
        } else {
            BlockPos top = target.getTopSolidOrLiquidBlock(new BlockPos(e.posX, 0, e.posZ));
            e.setLocationAndAngles(top.getX() + 0.5, top.getY() + 1, top.getZ() + 0.5, yaw, 0.0F);
        }
    }
}
