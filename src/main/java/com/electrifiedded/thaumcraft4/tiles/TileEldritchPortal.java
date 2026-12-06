package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.world.dim.TeleporterThaumcraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.WorldServer;

import java.util.List;

/** TC4 TileEldritchPortal: transfers players between the overworld and the Outer Lands. */
public class TileEldritchPortal extends TileThaumcraft {
    public int opencount = -1;
    private int count = 0;

    @Override public boolean isTicking() { return true; }
    @Override public double getMaxRenderDistanceSquared() { return 9216.0; }
    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(xCoord - 1, yCoord - 1, zCoord - 1, xCoord + 2, yCoord + 2, zCoord + 2); }

    @Override
    public void updateEntity() {
        super.updateEntity();
        count++;
        if (world.isRemote && (count % 250 == 0 || count == 1))
            world.playSound(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, TC4Sounds.get("evilportal"), net.minecraft.util.SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        if (world.isRemote && opencount < 30) opencount++;
        if (!world.isRemote && count % 5 == 0) {
            List<EntityPlayerMP> ents = world.getEntitiesWithinAABB(EntityPlayerMP.class,
                    new AxisAlignedBB(xCoord, yCoord, zCoord, xCoord + 1, yCoord + 1, zCoord + 1).grow(0.5, 1.0, 0.5));
            for (EntityPlayerMP player : ents) {
                if (player.isRiding() || player.isBeingRidden()) continue;
                if (player.timeUntilPortal > 0) { player.timeUntilPortal = 100; continue; }
                player.timeUntilPortal = 100;
                boolean toOuter = player.dimension != TC4Config.dimensionOuterId;
                WorldServer target = world.getMinecraftServer().getWorld(toOuter ? TC4Config.dimensionOuterId : 0);
                if (target == null) continue;
                player.changeDimension(target.provider.getDimension(), new TeleporterThaumcraft(target));
                if (toOuter && !Knowledge.isResearchComplete(player, "ENTEROUTER")) Knowledge.completeResearch(player, "ENTEROUTER");
            }
        }
    }
}
