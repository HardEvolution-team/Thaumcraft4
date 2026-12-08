package com.electrifiedded.thaumcraft4.entities.golems;

import com.electrifiedded.thaumcraft4.entities.InventoryMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/** TC4 InventoryTrunk: 36 stored slots, only the first rows*9 exposed (rows grow with the storage upgrade). */
public class InventoryTrunk extends InventoryMob {
    public final EntityTravelingTrunk trunk;

    public InventoryTrunk(EntityTravelingTrunk entity, int slots) {
        super(entity, slots);
        trunk = entity;
        inventory = new ItemStack[36];
    }

    @Override public int getSizeInventory() { return Math.min(slotCount, inventory.length); }
    @Override public boolean isUsableByPlayer(EntityPlayer p) { return !trunk.isDead && p.getDistanceSq(trunk) <= 64.0; }

    @Override
    public void readFromNBT(NBTTagList list) {
        inventory = new ItemStack[36];
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound c = list.getCompoundTagAt(i);
            int j = c.getByte("Slot") & 255;
            ItemStack s = new ItemStack(c);
            if (!s.isEmpty() && j < inventory.length) inventory[j] = s;
        }
    }
}
