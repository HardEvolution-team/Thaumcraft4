package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectSource;
import com.electrifiedded.thaumcraft4.util.EssentiaHandler;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;

/**
 * TC4 TileMirrorEssentia: an essentia source that hands out whatever machines around the linked partner can pull
 * (one point at a time, through that partner's own EssentiaHandler range of 8).
 */
public class TileMirrorEssentia extends TileMirrorLink implements IAspectSource {
    public EnumFacing linkedFacing = null;

    @Override protected boolean isPartner(TileEntity te) { return te instanceof TileMirrorEssentia; }

    private static EnumFacing facingOf(World w, net.minecraft.util.math.BlockPos p) {
        return EnumFacing.byIndex(com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.meta(w, p) % 6);
    }

    @Override protected void onRestored(World tw) { linkedFacing = facingOf(tw, linkPos()); }
    @Override protected void onInvalidated(TileMirrorLink target) { ((TileMirrorEssentia) target).linkedFacing = null; }

    @Override public AspectList getAspects() { return null; }
    @Override public void setAspects(AspectList aspects) {}
    @Override public boolean doesContainerAccept(Aspect tag) { return false; }
    @Override public int addToContainer(Aspect tag, int amount) { return 0; }

    @Override
    public boolean takeFromContainer(Aspect tag, int amount) {
        if (!isLinkValid() || amount > 1) return false;
        World tw = DimensionManager.getWorld(linkDim);
        if (tw == null) return false;
        if (linkedFacing == null) linkedFacing = facingOf(tw, linkPos());
        TileEntity te = tw.getTileEntity(linkPos());
        return te instanceof TileMirrorEssentia && EssentiaHandler.drainEssentia(te, tag, linkedFacing, 8, true);
    }

    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amount) { return false; }
    @Override public boolean doesContainerContain(AspectList ot) { return false; }
    @Override public int containerContains(Aspect tag) { return 0; }

    @Override
    public void updateEntity() {
        if (!world.isRemote) checkLink();
    }
}
