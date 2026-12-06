package com.electrifiedded.thaumcraft4;

import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

/** TC4 CreativeTabThaumcraft (icon: the wand once stage 6 exists, a thaumium ingot until then). */
public final class TC4Tab extends CreativeTabs {
    public static final TC4Tab TAB = new TC4Tab();

    private TC4Tab() {
        super("thaumcraft"); // TC4 label: itemGroup.thaumcraft comes from the original lang
    }

    @Override
    public ItemStack createIcon() {
        return ConfigItems.itemResource != null ? new ItemStack(ConfigItems.itemResource, 1, 2) : ItemStack.EMPTY;
    }
}
