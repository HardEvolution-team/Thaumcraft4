package com.electrifiedded.thaumcraft4.items.armor;

import com.electrifiedded.thaumcraft4.api.*;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.nodes.IRevealer;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.ISpecialArmor;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemVoidRobeArmor: dyeable void robe, self-repair, special armor, goggles on the hood, 2 warp. */
public class ItemVoidRobeArmor extends ItemRobeArmor implements IGoggles, IRevealer, ISpecialArmor, IWarpingGear {
    private Object models;

    public ItemVoidRobeArmor(ArmorMaterial m, int r, int type) {
        super(m, r, type, new String[]{"voidrobehelm", "voidrobechestover", "voidrobelegsover"}, new String[]{"blank", "voidrobechest", "voidrobelegs"});
        rarity(EnumRarity.EPIC).repair(() -> resource(16));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public com.electrifiedded.archaiclib.v1710.api.client.IIcon getIconFromDamageForRenderPass(int meta, int pass) {
        int t = Math.min(armorType17, 2);
        return pass == 0 ? icons[t] : overIcons[t];
    }

    @Override
    public String getArmorTexture17(ItemStack stack, Entity entity, int slot, String type) {
        return type == null ? "thaumcraft4:textures/models/void_robe_armor_overlay.png" : "thaumcraft4:textures/models/void_robe_armor.png";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel17(EntityLivingBase e, ItemStack stack, int slot) {
        if (models == null) models = new Models(com.electrifiedded.thaumcraft4.client.model.gear.ModelRobe::new);
        return ((Models) models).get(armorType17, e, slot);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.onUpdate(stack, world, entity, slot, selected);
        voidRepair(stack, world, entity);
    }

    @Override
    public void onArmorTick(World world, EntityPlayer player, ItemStack armor) {
        super.onArmorTick(world, player, armor);
        if (!world.isRemote && armor.getItemDamage() > 0 && player.ticksExisted % 20 == 0) armor.damageItem(-1, player);
    }

    @Override public boolean showNodes(ItemStack stack, EntityLivingBase wearer) { return armorType17 == 0; }
    @Override public boolean showIngamePopups(ItemStack stack, EntityLivingBase wearer) { return armorType17 == 0; }
    @Override public int getVisDiscount(ItemStack stack, EntityPlayer player, Aspect aspect) { return 5; }
    @Override public int getWarp(ItemStack stack, EntityPlayer player) { return 2; }

    @Override
    public ArmorProperties getProperties(EntityLivingBase player, ItemStack armor, DamageSource source, double damage, int slot) {
        int priority = 0;
        double ratio = damageReduceAmount / 25.0;
        if (source.isMagicDamage()) { priority = 1; ratio = damageReduceAmount / 35.0; }
        else if (source.isUnblockable()) { ratio = 0.0; }
        return new ArmorProperties(priority, ratio, armor.getMaxDamage() + 1 - armor.getItemDamage());
    }

    @Override public int getArmorDisplay(EntityPlayer player, ItemStack armor, int slot) { return damageReduceAmount; }

    @Override
    public void damageArmor(EntityLivingBase entity, ItemStack stack, DamageSource source, int damage, int slot) {
        if (source != DamageSource.FALL) stack.damageItem(damage, entity);
    }
}
