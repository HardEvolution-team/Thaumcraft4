package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;

/** TC4 TileMagicWorkbenchCharger (Wand Recharge Pedestal): a relay on top of an arcane workbench that charges its wand (5 vis per aspect and tick). */
public class TileMagicWorkbenchCharger extends TileVisRelay {
    @Override public boolean isSource() { return false; }
    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos.down(), pos.up()).grow(1); }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (world.isRemote) return;
        TileEntity te = world.getTileEntity(pos.down());
        if (!(te instanceof TileArcaneWorkbench tm)) return;
        ItemStack wand = tm.getStackInSlot(10);
        if (!(wand.getItem() instanceof ItemWandCasting w)) return;
        AspectList al = w.getAspectsWithRoom(wand);
        if (al.size() <= 0) return;
        boolean changed = false;
        for (Aspect aspect : al.getAspects()) {
            int drain = Math.min(5, w.getMaxVis(wand) - w.getVis(wand, aspect));
            if (drain > 0) {
                int got = consumeVis(aspect, drain);
                if (got > 0) { w.addRealVis(wand, aspect, got, true); changed = true; }
            }
        }
        if (changed) tm.sync();
    }
}
