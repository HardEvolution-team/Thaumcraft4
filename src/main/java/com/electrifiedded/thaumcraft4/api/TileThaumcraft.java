package com.electrifiedded.thaumcraft4.api;

import com.electrifiedded.archaiclib.legacy.tileentity.LegacyTileEntity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;

/** TC4 TileThaumcraft: saves full NBT, but the description packet only carries {@link #writeCustomNBT}. */
public class TileThaumcraft extends LegacyTileEntity {
    @Override
    public boolean isTicking() {
        return false;
    }

    @Override
    public void readLegacyNBT(NBTTagCompound tag) {
        readCustomNBT(tag);
    }

    @Override
    public void writeLegacyNBT(NBTTagCompound tag) {
        writeCustomNBT(tag);
    }

    public void readCustomNBT(NBTTagCompound tag) {}

    public void writeCustomNBT(NBTTagCompound tag) {}

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeCustomNBT(tag);
        return new SPacketUpdateTileEntity(getPos(), -999, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        readCustomNBT(pkt.getNbtCompound());
        onDescriptionPacket(pkt.getNbtCompound());
    }
}
