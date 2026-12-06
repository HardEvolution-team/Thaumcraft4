package com.electrifiedded.thaumcraft4.items.wands;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.research.ResearchStacks;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemWandCap: 0 iron, 1 gold, 2 thaumium, 3 copper, 4 silver, 5 silver inert, 6 thaumium inert, 7 void, 8 void inert. */
public class ItemWandCap extends Item {
    static final String[] NAMES = {"iron", "gold", "thaumium", "copper", "silver", "silver_inert", "thaumium_inert", "void", "void_inert"};
    @SideOnly(Side.CLIENT)
    public IIcon[] icon;

    public ItemWandCap() {
        setMaxStackSize(64);
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icon = new IIcon[NAMES.length];
        for (int i = 0; i < NAMES.length; i++) icon[i] = ir.registerIcon("thaumcraft4:wand_cap_" + NAMES[i]);
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return icon[meta < 0 || meta >= icon.length ? 0 : meta];
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) return;
        items.add(new ItemStack(this, 1, 0));
        items.add(new ItemStack(this, 1, 1));
        if (ResearchStacks.found("ingotCopper")) items.add(new ItemStack(this, 1, 3));
        if (ResearchStacks.found("ingotSilver")) {
            items.add(new ItemStack(this, 1, 4));
            items.add(new ItemStack(this, 1, 5));
        }
        for (int m : new int[]{2, 6, 7, 8}) items.add(new ItemStack(this, 1, m));
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return super.getTranslationKey() + "." + stack.getMetadata();
    }
}
