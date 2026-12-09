package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemPrimalArrow: ammo for the Bone Bow, one meta per primal aspect (air, fire, water, earth, order, entropy). */
public class ItemPrimalArrow extends Item {
    private static final String[] NAMES = {"air", "fire", "water", "earth", "order", "entropy"};
    public IIcon[] icon = new IIcon[6];
    public ItemPrimalArrow() { setMaxStackSize(64); setHasSubtypes(true); setMaxDamage(0); setCreativeTab(TC4Tab.TAB); }
    @SideOnly(Side.CLIENT) public void registerIcons(IIconRegister ir) { for (int i = 0; i < 6; i++) icon[i] = ir.registerIcon("thaumcraft4:el_arrow_" + NAMES[i]); }
    public IIcon getIconFromDamage(int meta) { return icon[Math.max(0, Math.min(5, meta))]; }
    @Override public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) { if (isInCreativeTab(tab)) for (int a = 0; a <= 5; a++) items.add(new ItemStack(this, 1, a)); }
    @Override public String getTranslationKey(ItemStack stack) { return super.getTranslationKey() + "." + stack.getMetadata(); }
}
