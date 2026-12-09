package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemSanityChecker: creative-only relic (no behaviour of its own in TC4 4.2; the warp counter reads it elsewhere). */
public class ItemSanityChecker extends Item {
    public IIcon icon;
    public ItemSanityChecker() { setMaxStackSize(1); setHasSubtypes(false); setMaxDamage(0); setCreativeTab(TC4Tab.TAB); }
    @SideOnly(Side.CLIENT) public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:sanitychecker"); }
    public IIcon getIconFromDamage(int meta) { return icon; }
    @Override public EnumRarity getRarity(ItemStack stack) { return EnumRarity.UNCOMMON; }
}
