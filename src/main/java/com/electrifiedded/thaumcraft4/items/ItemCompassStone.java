package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemCompassStone (Sinister Stone): meta 0 dormant, 1 active icon. (TC4 4.2 never filled its sinister-node list, so it only ever shows the icon of its meta.) */
public class ItemCompassStone extends Item {
    public IIcon[] icon = new IIcon[2];
    public ItemCompassStone() { setMaxStackSize(1); setHasSubtypes(true); setMaxDamage(0); setCreativeTab(TC4Tab.TAB); }
    @SideOnly(Side.CLIENT) public void registerIcons(IIconRegister ir) {
        icon[0] = ir.registerIcon("thaumcraft4:sinister_stone");
        icon[1] = ir.registerIcon("thaumcraft4:sinister_stone_active");
    }
    @SideOnly(Side.CLIENT) public IIcon getIconFromDamage(int meta) { return meta == 1 ? icon[1] : icon[0]; }
    @Override public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) { if (isInCreativeTab(tab)) items.add(new ItemStack(this, 1, 0)); }
    @Override public EnumRarity getRarity(ItemStack stack) { return EnumRarity.RARE; }
}
