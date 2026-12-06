package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;

/** TC4 TileAlchemyFurnaceAdvancedNozzle (blockAlchemyFurnace meta 1): the tube connection of the construct, hands out its essentia. */
public class TileAlchemyFurnaceAdvancedNozzle extends TileThaumcraft implements IAspectContainer, IEssentiaTransport {
    /** null = no furnace next to it (stops ticking) */
    EnumFacing facing = null;
    public TileAlchemyFurnaceAdvanced furnace = null;

    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        if (furnace != null && !furnace.isInvalid()) return;
        furnace = null;
        facing = null;
        if (world.getTotalWorldTime() % 20 != 3) return;
        for (EnumFacing dir : EnumFacing.VALUES) {
            TileEntity tile = world.getTileEntity(pos.offset(dir));
            if (tile instanceof TileAlchemyFurnaceAdvanced f) {
                facing = dir.getOpposite();
                furnace = f;
                break;
            }
        }
    }

    @Override public AspectList getAspects() { return furnace != null ? furnace.aspects : null; }
    @Override public void setAspects(AspectList aspects) {}
    @Override public int addToContainer(Aspect tt, int am) { return am; }

    @Override
    public boolean takeFromContainer(Aspect tt, int am) {
        if (furnace == null || furnace.aspects.getAmount(tt) < am) return false;
        furnace.aspects.remove(tt, am);
        furnace.markDirty();
        furnace.vis = furnace.aspects.visSize();
        net.minecraft.block.state.IBlockState st = world.getBlockState(furnace.getPos());
        world.notifyBlockUpdate(furnace.getPos(), st, st, 3);
        return true;
    }

    @Override public boolean doesContainerContain(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tt, int am) { return furnace != null && furnace.aspects.getAmount(tt) >= am; }
    @Override public int containerContains(Aspect tt) { return furnace == null ? 0 : furnace.aspects.getAmount(tt); }
    @Override public boolean doesContainerAccept(Aspect tag) { return false; }
    @Override public boolean takeFromContainer(AspectList ot) { return false; }

    @Override public boolean isConnectable(EnumFacing face) { return face == facing; }
    @Override public boolean canInputFrom(EnumFacing face) { return false; }
    @Override public boolean canOutputTo(EnumFacing face) { return face == facing; }
    @Override public void setSuction(Aspect aspect, int amount) {}
    @Override public boolean renderExtendedTube() { return false; }
    @Override public int getMinimumSuction() { return 0; }
    @Override public Aspect getSuctionType(EnumFacing face) { return null; }
    @Override public int getSuctionAmount(EnumFacing face) { return 0; }

    @Override
    public Aspect getEssentiaType(EnumFacing loc) {
        if (furnace == null) return null;
        Aspect[] a = furnace.aspects.getAspects();
        return a.length > 0 ? a[0] : null;
    }

    @Override
    public int getEssentiaAmount(EnumFacing loc) {
        Aspect a = getEssentiaType(loc);
        return a == null ? 0 : furnace.aspects.getAmount(a);
    }

    @Override public int takeEssentia(Aspect aspect, int amount, EnumFacing f) { return canOutputTo(f) && takeFromContainer(aspect, amount) ? amount : 0; }
    @Override public int addEssentia(Aspect aspect, int amount, EnumFacing f) { return 0; }
}
