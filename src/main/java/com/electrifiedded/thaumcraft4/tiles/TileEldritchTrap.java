package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.network.MsgBlockZap;
import com.electrifiedded.thaumcraft4.network.TC4Network;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraftforge.fml.common.network.NetworkRegistry;

/** TC4 TileEldritchTrap (runed stone, meta 10): zaps and warps players within 3 blocks. */
public class TileEldritchTrap extends TileThaumcraft {
    int count = 20;

    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (!world.isRemote && count-- <= 0) {
            count = 10 + world.rand.nextInt(25);
            EntityPlayer p = world.getClosestPlayer(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, 3.0, false);
            if (p != null) {
                p.attackEntityFrom(DamageSource.MAGIC, 2.0F);
                if (world.rand.nextBoolean()) ThaumcraftApiHelper.addWarpToPlayer(p, 1 + world.rand.nextInt(2), true);
                TC4Network.CHANNEL.sendToAllAround(new MsgBlockZap(xCoord + 0.5F, yCoord + 0.5F, zCoord + 0.5F,
                        (float) p.posX, (float) p.getEntityBoundingBox().minY + p.getEyeHeight(), (float) p.posZ),
                        new NetworkRegistry.TargetPoint(world.provider.getDimension(), xCoord, yCoord, zCoord, 32.0));
            }
        }
    }
}
