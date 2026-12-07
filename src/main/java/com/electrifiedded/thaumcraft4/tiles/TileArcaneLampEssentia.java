package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import net.minecraft.block.state.IBlockState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;

/** shared part of TC4 TileArcaneLampGrowth/Fertility: tube input on the facing side, client relight on sync */
public abstract class TileArcaneLampEssentia extends TileThaumcraft implements IEssentiaTransport, ILampFacing {
    public EnumFacing facing = EnumFacing.DOWN;
    public int charges;
    int drawDelay;

    @Override public boolean isTicking() { return true; }
    @Override public EnumFacing getFacing() { return facing; }
    @Override public void setFacing(EnumFacing f) { facing = f; }
    protected abstract Aspect aspect();

    protected void sync() {
        markDirty();
        IBlockState s = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, s, s, 3);
        world.checkLight(pos);
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        super.onDataPacket(net, pkt);
        if (world != null && world.isRemote) {
            world.checkLight(pos);
            world.markBlockRangeForRenderUpdate(pos, pos);
        }
    }

    boolean drawEssentia() {
        if (++drawDelay % 5 != 0) return false;
        TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos, facing);
        if (te instanceof IEssentiaTransport ic) {
            if (!ic.canOutputTo(facing.getOpposite())) return false;
            return ic.getSuctionAmount(facing.getOpposite()) < getSuctionAmount(facing) && ic.takeEssentia(aspect(), 1, facing.getOpposite()) == 1;
        }
        return false;
    }

    @Override public boolean isConnectable(EnumFacing face) { return face == facing; }
    @Override public boolean canInputFrom(EnumFacing face) { return face == facing; }
    @Override public boolean canOutputTo(EnumFacing face) { return false; }
    @Override public void setSuction(Aspect aspect, int amount) {}
    @Override public boolean renderExtendedTube() { return false; }
    @Override public int getMinimumSuction() { return 0; }
    @Override public Aspect getSuctionType(EnumFacing face) { return aspect(); }
    @Override public Aspect getEssentiaType(EnumFacing loc) { return null; }
    @Override public int getEssentiaAmount(EnumFacing loc) { return 0; }
    @Override public int takeEssentia(Aspect aspect, int amount, EnumFacing f) { return 0; }
    @Override public int addEssentia(Aspect aspect, int amount, EnumFacing f) { return 0; }
}
