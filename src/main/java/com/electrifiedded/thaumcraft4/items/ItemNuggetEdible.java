package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 chicken/beef/pork/fish nuggets: 1 hunger, 0.3 saturation, eaten in 10 ticks. */
public class ItemNuggetEdible extends ItemFood {
    public final String iconName;
    @SideOnly(Side.CLIENT)
    public IIcon icon;

    public ItemNuggetEdible(String iconName) {
        super(1, 0.3F, false);
        this.iconName = iconName;
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 10;
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:" + iconName);
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return icon;
    }
}
