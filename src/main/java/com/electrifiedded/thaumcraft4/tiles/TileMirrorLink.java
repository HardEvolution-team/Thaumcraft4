package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;

/**
 * Shared half of TC4 TileMirror / TileMirrorEssentia: a mirror remembers the position + dimension of its partner and the
 * link counts as valid only while the partner points back at it. Links are re-checked every 2 s (backing off to 30 s).
 */
public abstract class TileMirrorLink extends TileThaumcraft {
    public boolean linked = false;
    public int linkX, linkY, linkZ, linkDim;
    protected int count = 0, inc = 40;

    protected abstract boolean isPartner(TileEntity te);

    /** called on this mirror once the link was restored (target already linked back) */
    protected void onRestored(World targetWorld) {}

    protected void onInvalidated(TileMirrorLink target) {}

    @Override public boolean isTicking() { return true; }

    public BlockPos linkPos() { return new BlockPos(linkX, linkY, linkZ); }

    protected void sync() {
        markDirty();
        IBlockState s = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, s, s, 3);
    }

    protected static void sync(TileEntity t) {
        t.markDirty();
        IBlockState s = t.getWorld().getBlockState(t.getPos());
        t.getWorld().notifyBlockUpdate(t.getPos(), s, s, 3);
    }

    private TileMirrorLink partner(World tw) {
        if (tw == null) return null;
        TileEntity te = tw.getTileEntity(linkPos());
        return te instanceof TileMirrorLink m && isPartner(te) ? m : null;
    }

    public void restoreLink() {
        if (!isDestinationValid()) return;
        World tw = world.getMinecraftServer() == null ? null : world.getMinecraftServer().getWorld(linkDim);
        TileMirrorLink tm = partner(tw);
        if (tm == null) return;
        tm.linked = true;
        tm.linkX = pos.getX(); tm.linkY = pos.getY(); tm.linkZ = pos.getZ();
        tm.linkDim = world.provider.getDimension();
        sync(tm);
        linked = true;
        onRestored(tw);
        sync();
    }

    public void invalidateLink() {
        World tw = DimensionManager.getWorld(linkDim);
        if (tw == null || !tw.isBlockLoaded(linkPos())) return;
        TileMirrorLink tm = partner(tw);
        if (tm == null) return;
        tm.linked = false;
        onInvalidated(tm);
        markDirty();
        sync(tm);
    }

    private boolean backLinks(TileMirrorLink tm) {
        return tm.linked && tm.linkX == pos.getX() && tm.linkY == pos.getY() && tm.linkZ == pos.getZ() && tm.linkDim == world.provider.getDimension();
    }

    private void unlink() {
        linked = false;
        sync();
    }

    /** full check; clears the link (and syncs) when the partner is gone or no longer points at us */
    public boolean isLinkValid() {
        if (!linked) return false;
        TileMirrorLink tm = partner(DimensionManager.getWorld(linkDim));
        if (tm == null || !backLinks(tm)) {
            if (DimensionManager.getWorld(linkDim) == null) return false;
            unlink();
            return false;
        }
        return true;
    }

    public boolean isLinkValidSimple() {
        if (!linked) return false;
        TileMirrorLink tm = partner(DimensionManager.getWorld(linkDim));
        return tm != null && backLinks(tm);
    }

    /** the stored destination exists and is not already tied to another mirror */
    public boolean isDestinationValid() {
        World tw = DimensionManager.getWorld(linkDim);
        if (tw == null) return false;
        TileMirrorLink tm = partner(tw);
        if (tm == null) { unlink(); return false; }
        return !tm.isLinkValid();
    }

    protected void checkLink() {
        if (count++ % inc == 0) {
            if (!isLinkValidSimple()) {
                if (inc < 600) inc += 20;
                restoreLink();
            } else inc = 40;
        }
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        linked = tag.getBoolean("linked");
        linkX = tag.getInteger("linkX"); linkY = tag.getInteger("linkY"); linkZ = tag.getInteger("linkZ");
        linkDim = tag.getInteger("linkDim");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setBoolean("linked", linked);
        tag.setInteger("linkX", linkX); tag.setInteger("linkY", linkY); tag.setInteger("linkZ", linkZ);
        tag.setInteger("linkDim", linkDim);
    }
}
