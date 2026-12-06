package com.electrifiedded.thaumcraft4.entities.ai.misc;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.world.WorldUtils;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** TC4 AIConvertGrass: the tainted sheep "eats" grass and leaves fibrous taint (and taint biome) behind. */
public class AIConvertGrass extends EntityAIBase {
    private final EntityLiving entity;
    private final World world;
    int timer = 0;

    public AIConvertGrass(EntityLiving e) {
        this.entity = e;
        this.world = e.world;
        setMutexBits(7);
    }

    private static boolean isTallGrass(World w, BlockPos p) {
        return w.getBlockState(p).getBlock() == Blocks.TALLGRASS
                && w.getBlockState(p).getValue(BlockTallGrass.TYPE) == BlockTallGrass.EnumType.GRASS;
    }

    @Override
    public boolean shouldExecute() {
        if (entity.getRNG().nextInt(250) != 0) return false;
        BlockPos p = new BlockPos(entity);
        return isTallGrass(world, p) || world.getBlockState(p.down()).getBlock() == Blocks.GRASS;
    }

    @Override
    public void startExecuting() {
        timer = 40;
        world.setEntityState(entity, (byte) 10);
        entity.getNavigator().clearPath();
    }

    @Override public void resetTask() { timer = 0; }
    @Override public boolean shouldContinueExecuting() { return timer > 0; }
    public int getTimer() { return timer; }

    @Override
    public void updateTask() {
        timer = Math.max(0, timer - 1);
        if (timer != 4) return;
        BlockPos p = new BlockPos(entity);
        if (world.getBlockState(p).getBlock() == Blocks.TALLGRASS) {
            world.playEvent(2001, p, Block.getStateId(Blocks.TALLGRASS.getDefaultState()));
            world.setBlockState(p, LegacyMetaBlock.state(ConfigBlocks.blockTaintFibres, 0), 3);
            WorldUtils.setBiomeAt(world, p.getX(), p.getZ(), TC4Biomes.biomeTaint);
            entity.eatGrassBonus();
        } else if (world.getBlockState(p.down()).getBlock() == Blocks.GRASS) {
            world.playEvent(2001, p.down(), Block.getStateId(Blocks.GRASS.getDefaultState()));
            world.setBlockState(p, LegacyMetaBlock.state(ConfigBlocks.blockTaintFibres, 0), 3);
            WorldUtils.setBiomeAt(world, p.getX(), p.getZ(), TC4Biomes.biomeTaint);
            entity.eatGrassBonus();
        }
    }
}
