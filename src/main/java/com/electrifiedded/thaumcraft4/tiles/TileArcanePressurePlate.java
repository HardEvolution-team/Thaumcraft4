package com.electrifiedded.thaumcraft4.tiles;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;

/** TC4 TileArcanePressurePlate: owner + access list + trigger mode (0 everything, 1 everything except the owner, 2 only the owner). */
public class TileArcanePressurePlate extends TileOwned {
    public byte setting = 0;

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        super.readCustomNBT(tag);
        setting = tag.getByte("setting");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        super.writeCustomNBT(tag);
        tag.setByte("setting", setting);
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        super.onDataPacket(net, pkt);
        if (world != null && world.isRemote) world.markBlockRangeForRenderUpdate(pos, pos);
    }
}
