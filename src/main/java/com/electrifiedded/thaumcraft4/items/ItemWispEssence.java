package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemWispEssence: dropped by wisps, two of the wisp's aspect; one sub-item per aspect. */
public class ItemWispEssence extends ItemCrystalEssence {
    @SideOnly(Side.CLIENT) @Override public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:wispessence"); }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) return;
        for (Aspect tag : Aspect.aspects.values()) {
            ItemStack i = new ItemStack(this, 1, 0);
            setAspects(i, new AspectList().add(tag, 2));
            items.add(i);
        }
    }

    /** TC4 essence keeps no aspect until a wisp sets one (no random fill like the crystal). */
    @Override public void onUpdate(ItemStack stack, World world, Entity e, int slot, boolean held) {}
    @Override public void onCreated(ItemStack stack, World world, EntityPlayer p) {}
}
