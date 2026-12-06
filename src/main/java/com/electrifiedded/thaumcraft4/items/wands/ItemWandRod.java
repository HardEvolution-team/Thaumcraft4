package com.electrifiedded.thaumcraft4.items.wands;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemWandRod: 0-7 wand rods, 50-57 staff cores, 100 primal staff core. */
public class ItemWandRod extends Item {
    static final String[] NAMES = {"greatwood", "obsidian", "silverwood", "ice", "quartz", "reed", "blaze", "bone"};
    @SideOnly(Side.CLIENT)
    public IIcon[] iconWand, iconStaff;
    @SideOnly(Side.CLIENT)
    public IIcon iconPrimalStaff;

    public ItemWandRod() {
        setMaxStackSize(64);
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        iconWand = new IIcon[8];
        iconStaff = new IIcon[8];
        for (int i = 0; i < 8; i++) {
            iconWand[i] = ir.registerIcon("thaumcraft4:wand_rod_" + NAMES[i]);
            iconStaff[i] = ir.registerIcon("thaumcraft4:staff_rod_" + NAMES[i]);
        }
        iconPrimalStaff = ir.registerIcon("thaumcraft4:staff_rod_primal");
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        if (meta >= 100) return iconPrimalStaff;
        if (meta >= 50) return iconStaff[Math.min(meta - 50, 7)];
        return iconWand[Math.max(0, Math.min(meta, 7))];
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) return;
        for (int i = 0; i < 8; i++) items.add(new ItemStack(this, 1, i));
        for (int i = 0; i < 8; i++) items.add(new ItemStack(this, 1, 50 + i));
        items.add(new ItemStack(this, 1, 100));
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return super.getTranslationKey() + "." + stack.getMetadata();
    }
}
