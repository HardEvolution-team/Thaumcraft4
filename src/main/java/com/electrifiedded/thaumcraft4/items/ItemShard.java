package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.blocks.BlockCustomOreItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemShard: 0..5 air/fire/water/earth/order/entropy (tinted), 6 balanced. */
public class ItemShard extends Item {
    @SideOnly(Side.CLIENT)
    public IIcon icon;
    @SideOnly(Side.CLIENT)
    public IIcon iconBalanced;

    public ItemShard() {
        setMaxStackSize(64);
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:shard");
        iconBalanced = ir.registerIcon("thaumcraft4:shard_balanced");
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return meta == 6 ? iconBalanced : icon;
    }

    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        int m = stack.getMetadata();
        return m == 6 || m < 0 || m > 5 ? 0xFFFFFF : BlockCustomOreItem.colors[m + 1];
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) for (int a = 0; a <= 6; a++) items.add(new ItemStack(this, 1, a));
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return super.getTranslationKey() + "." + stack.getMetadata();
    }
}
