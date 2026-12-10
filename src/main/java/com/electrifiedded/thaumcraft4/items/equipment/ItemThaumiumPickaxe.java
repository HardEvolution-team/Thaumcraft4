package com.electrifiedded.thaumcraft4.items.equipment;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.IRepairable;
import com.electrifiedded.thaumcraft4.api.IWarpingGear;
import com.electrifiedded.thaumcraft4.items.armor.TC4Armor;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemThaumiumPickaxe. */
public class ItemThaumiumPickaxe extends net.minecraft.item.ItemPickaxe implements IRepairable {
    /** 1.7 tools were held like tools (1.12 only picks item/handheld for isFull3D). */
    @Override public boolean isFull3D() { return true; }

    public IIcon icon;

    public ItemThaumiumPickaxe(ToolMaterial m) {
        super(m);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:thaumiumpick"); }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return icon; }

    @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.UNCOMMON; }

    @Override
    public boolean getIsRepairable(ItemStack a, ItemStack b) {
        ItemStack r = TC4Armor.resource(2);
        return !r.isEmpty() && r.isItemEqual(b) || super.getIsRepairable(a, b);
    }
}
