package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.nodes.NodeModifier;
import com.electrifiedded.thaumcraft4.api.nodes.NodeType;
import com.electrifiedded.thaumcraft4.blocks.BlockAiry;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * TC4 TileNodeConverter "Node Transducer" (blockStoneDevice 11): powered, over a node on an unpowered stabilizer, it drains the
 * node for 1000 ticks and turns it into an energized node (status 1); unpowered over an energized node it reverts it (status 2).
 * The node bolts (TC4 proxy.nodeBolt) are part of the FX stage.
 */
public class TileNodeConverter extends TileThaumcraft {
    public int count = -1;
    public int status = 0;

    @Override public boolean isTicking() { return true; }

    private BlockPos below() { return pos.down(); }
    private boolean airyBelow(int md) { return world.getBlockState(below()).getBlock() == ConfigBlocks.blockAiry && LegacyMetaBlock.meta(world, below()) == md; }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (count == -1) checkStatus();
        if (status == 1 && !world.isRemote && count >= 1000) {
            if (world.getTileEntity(below()) instanceof TileNode node) {
                AspectList base = node.getAspectsBase();
                NodeType type = node.getNodeType();
                NodeModifier mod = node.getNodeModifier();
                world.setBlockState(below(), LegacyMetaBlock.state(ConfigBlocks.blockAiry, 5), 3);
                if (world.getTileEntity(below()) instanceof TileNodeEnergized en) {
                    en.setNodeModifier(mod);
                    en.setNodeType(type);
                    en.setAspects(base.copy());
                    en.setupNode();
                }
                checkStatus();
                world.addBlockEvent(pos, getBlockType(), 10, 10);
                sync();
            }
        }
        if (status == 2 && !world.isRemote && count <= 50) {
            if (world.getTileEntity(below()) instanceof TileNodeEnergized en) {
                AspectList base = en.getAuraBase();
                NodeType type = en.getNodeType();
                NodeModifier mod = en.getNodeModifier();
                world.setBlockState(below(), LegacyMetaBlock.state(ConfigBlocks.blockAiry, 0), 3);
                if (world.getTileEntity(below()) instanceof TileNode node) {
                    node.setNodeModifier(mod);
                    node.setNodeType(type);
                    node.setAspects(base.copy());
                    for (Aspect a : node.getAspects().getAspects()) node.takeFromContainer(a, node.getAspects().getAmount(a));
                }
                world.addBlockEvent(pos, getBlockType(), 10, 10);
                status = 0;
                sync();
            }
        }
        if (status != 0 && world.isBlockPowered(pos)) {
            if (count < 1000) {
                count++;
                if (!world.isRemote && world.getTileEntity(below()) instanceof TileNode nd) {
                    AspectList al = nd.getAspects();
                    if (al.getAspects().length > 0) {
                        nd.takeFromContainer(al.getAspects()[world.rand.nextInt(al.getAspects().length)], 1);
                        if (count % 5 == 0 || nd.getAspects().visSize() == 0) {
                            IBlockState s = world.getBlockState(below());
                            world.notifyBlockUpdate(below(), s, s, 3);
                        }
                    }
                }
            }
        } else if (count > 0) count--;
        if (count > 1000) count = 1000;
    }

    private boolean hasStabilizer() {
        BlockPos p = pos.down(2);
        return !world.isBlockPowered(p) && world.getTileEntity(p) instanceof TileNodeStabilizer;
    }

    public void checkStatus() {
        if (count == -1) count = 0;
        if (status != 2 || count <= 50 || hasStabilizer() && airyBelow(5)) {
            if (world.isBlockPowered(pos) && airyBelow(0) && hasStabilizer()) {
                status = 1;
                sync();
            } else if (airyBelow(5)) {
                status = 2;
                count = 1000;
                sync();
            } else status = 0;
        } else {
            BlockAiry.explodify(world, pos.getX(), pos.getY() - 1, pos.getZ());
            status = 0;
            count = 50;
            sync();
        }
    }

    private void sync() {
        markDirty();
        IBlockState s = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, s, s, 3);
    }

    @Override
    public void readCustomNBT(NBTTagCompound t) {
        status = t.getInteger("status");
        count = t.getInteger("count");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound t) {
        t.setInteger("status", status);
        t.setInteger("count", count);
    }

    @Override
    public boolean receiveClientEvent(int i, int j) {
        if (i == 10 && j == 10) {
            if (world.isRemote) {
                com.electrifiedded.thaumcraft4.util.MobFX.burst(world, pos.getX() + 0.5, pos.getY() - 0.5, pos.getZ() + 0.5, 1.0F);
                SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", "craftfail"));
                if (s != null) world.playSound(pos.getX() + 0.5, pos.getY() - 0.5, pos.getZ() + 0.5, s, SoundCategory.BLOCKS, 0.5F, 1.0F, false);
            }
            return true;
        }
        return super.receiveClientEvent(i, j);
    }
}
