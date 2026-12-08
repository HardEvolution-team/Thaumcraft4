package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.item.*;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemBathSalts: lifespan 200 ticks as an item entity (dissolves in the Purifying Fluid / used in recipes). */
public class ItemBathSalts extends Item {
    @SideOnly(Side.CLIENT) public IIcon icon;
    public ItemBathSalts() { setCreativeTab(TC4Tab.TAB); setHasSubtypes(false); }
    @SideOnly(Side.CLIENT) public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:bath_salts"); }
    @SideOnly(Side.CLIENT) public IIcon getIconFromDamage(int meta) { return icon; }
    @Override public int getEntityLifespan(ItemStack stack, World world) { return 200; }
}
