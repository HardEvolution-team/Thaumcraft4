package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import java.util.ArrayList;

/** TC4 TileOwned: owner + access list (warded glass/stone, arcane doors). */
public class TileOwned extends TileThaumcraft {
    public String owner = "";
    public ArrayList<String> accessList = new ArrayList<>();
    public boolean safeToRemove = false;

    @Override
    public void readLegacyNBT(NBTTagCompound tag) {
        super.readLegacyNBT(tag);
        NBTTagList list = tag.getTagList("access", 10);
        accessList = new ArrayList<>();
        for (int i = 0; i < list.tagCount(); i++) accessList.add(list.getCompoundTagAt(i).getString("name"));
    }

    @Override
    public void writeLegacyNBT(NBTTagCompound tag) {
        super.writeLegacyNBT(tag);
        NBTTagList list = new NBTTagList();
        for (String name : accessList) {
            NBTTagCompound c = new NBTTagCompound();
            c.setString("name", name);
            list.appendTag(c);
        }
        tag.setTag("access", list);
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        owner = tag.getString("owner");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setString("owner", owner);
    }
}
