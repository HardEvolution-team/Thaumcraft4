package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;

import java.util.List;

/** TC4 TileWardingStone (paving stone of warding, cosmetic solid meta 3): pushes mobs away and keeps warding fence blocks 1-2 above it. */
public class TileWardingStone extends TileThaumcraft {
    int count = 0;

    @Override public boolean isTicking() { return true; }

    public boolean gettingPower() { return world.isBlockPowered(pos); }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (world.isRemote) return;
        if (count == 0) count = world.rand.nextInt(100);
        if (count % 5 == 0 && !gettingPower()) {
            List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                    new AxisAlignedBB(xCoord, yCoord, zCoord, xCoord + 1, yCoord + 3, zCoord + 1).grow(0.1));
            for (EntityLivingBase e : targets) {
                if (!e.onGround && !(e instanceof EntityPlayer)) {
                    e.addVelocity(-MathHelper.sin((e.rotationYaw + 180.0F) * (float) Math.PI / 180.0F) * 0.2F, -0.1,
                            MathHelper.cos((e.rotationYaw + 180.0F) * (float) Math.PI / 180.0F) * 0.2F);
                }
            }
        }
        if (++count % 100 == 0) {
            for (int up = 1; up <= 2; up++) {
                BlockPos p = pos.up(up);
                IBlockState s = world.getBlockState(p);
                boolean light = s.getBlock() == ConfigBlocks.blockAiry && LegacyMetaBlock.meta(s) == 3;
                if (!light && s.getBlock().isReplaceable(world, p)) world.setBlockState(p, LegacyMetaBlock.state(ConfigBlocks.blockAiry, 4), 3);
            }
        }
    }
}
