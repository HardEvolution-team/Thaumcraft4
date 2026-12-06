package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;

/** TC4 TileArcaneFurnaceNozzle: a nozzle block of the Infernal Furnace sucks fire essentia from a tube to speed the furnace up. */
public class TileArcaneFurnaceNozzle extends TileThaumcraft implements IEssentiaTransport {
    EnumFacing facing = null;
    TileArcaneFurnace furnace = null;
    int drawDelay = 0;

    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        if (furnace == null || furnace.isInvalid()) {
            furnace = null;
            facing = null;
            if (world.getTotalWorldTime() % 20 != 7) return;
            for (EnumFacing dir : EnumFacing.VALUES) {
                TileEntity tile = world.getTileEntity(pos.offset(dir));
                if (tile instanceof TileArcaneFurnace f) {
                    facing = dir.getOpposite();
                    furnace = f;
                    break;
                }
            }
        }
        if (!world.isRemote && furnace != null && furnace.speedyTime < 60 && drawEssentia()) furnace.speedyTime += 600;
    }

    boolean drawEssentia() {
        if (++drawDelay % 5 != 0) return false;
        TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos, facing);
        if (te instanceof IEssentiaTransport ic) {
            if (!ic.canOutputTo(facing.getOpposite())) return false;
            return ic.getSuctionAmount(facing.getOpposite()) < getSuctionAmount(facing) && ic.takeEssentia(Aspect.FIRE, 1, facing.getOpposite()) == 1;
        }
        return false;
    }

    @Override public boolean isConnectable(EnumFacing face) { return facing != null; }
    @Override public boolean canInputFrom(EnumFacing face) { return facing != null; }
    @Override public boolean canOutputTo(EnumFacing face) { return false; }
    @Override public void setSuction(Aspect aspect, int amount) {}
    @Override public boolean renderExtendedTube() { return false; }
    @Override public int getMinimumSuction() { return 0; }
    @Override public Aspect getSuctionType(EnumFacing face) { return Aspect.FIRE; }
    @Override public int getSuctionAmount(EnumFacing face) { return furnace != null && furnace.speedyTime < 40 ? 128 : 0; }
    @Override public Aspect getEssentiaType(EnumFacing loc) { return null; }
    @Override public int getEssentiaAmount(EnumFacing loc) { return 0; }
    @Override public int takeEssentia(Aspect aspect, int amount, EnumFacing facing) { return 0; }
    @Override public int addEssentia(Aspect aspect, int amount, EnumFacing facing) { return 0; }
}
