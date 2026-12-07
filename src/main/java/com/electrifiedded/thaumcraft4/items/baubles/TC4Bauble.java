package com.electrifiedded.thaumcraft4.items.baubles;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.IRunicArmor;
import com.electrifiedded.thaumcraft4.events.RunicEvents;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Shared base of the TC4 baubles (1.7 ItemRunic + IBauble): per-meta icons, ".meta" names, dirty-marking of the runic shield. */
public abstract class TC4Bauble extends Item implements IBauble, IRunicArmor {
    protected final String[] iconNames;
    protected final int[] subMetas;
    @SideOnly(Side.CLIENT) protected IIcon[] icons;

    protected TC4Bauble(int[] subMetas, String... iconNames) {
        this.iconNames = iconNames;
        this.subMetas = subMetas;
        setMaxStackSize(1);
        setMaxDamage(0);
        setNoRepair();
        setHasSubtypes(subMetas.length > 1);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icons = new IIcon[iconNames.length];
        for (int i = 0; i < iconNames.length; i++) icons[i] = ir.registerIcon("thaumcraft4:" + iconNames[i]);
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return icons[Math.max(0, Math.min(meta, icons.length - 1))]; }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return hasSubtypes ? super.getTranslationKey() + "." + stack.getMetadata() : super.getTranslationKey();
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) { return EnumRarity.RARE; }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) for (int m : subMetas) items.add(new ItemStack(this, 1, m));
    }

    @Override public abstract BaubleType getBaubleType(ItemStack stack);
    @Override public int getRunicCharge(ItemStack stack) { return 0; }
    @Override public void onEquipped(ItemStack stack, EntityLivingBase player) { if (getRunicCharge(stack) > 0) RunicEvents.isDirty = true; }
    @Override public void onUnequipped(ItemStack stack, EntityLivingBase player) { if (getRunicCharge(stack) > 0) RunicEvents.isDirty = true; }
}
