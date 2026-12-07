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

/** TC4 ItemFortressArmor: special armor (set bonus, masks, goggles upgrade). */
public class ItemFortressArmor extends TC4Armor implements ISpecialArmor, IGoggles, IRevealer {
    private Object models;

    public ItemFortressArmor(ArmorMaterial m, int r, int type) {
        super(m, r, type, "thaumiumfortresshelm", "thaumiumfortresschest", "thaumiumfortresslegs");
        rarity(EnumRarity.RARE).repair(() -> resource(2)).texture("thaumcraft4:textures/models/fortress_armor.png");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel17(EntityLivingBase e, ItemStack stack, int slot) {
        if (models == null) models = new Models(com.electrifiedded.thaumcraft4.client.model.gear.ModelFortressArmor::new);
        return ((Models) models).get(armorType17, e, slot);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, java.util.List<String> list, net.minecraft.client.util.ITooltipFlag flag) {
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey("goggles")) {
            list.add(net.minecraft.util.text.TextFormatting.DARK_PURPLE + net.minecraft.util.text.translation.I18n.translateToLocal("item.ItemGoggles.name"));
        }
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey("mask")) {
            list.add(net.minecraft.util.text.TextFormatting.GOLD + net.minecraft.util.text.translation.I18n.translateToLocal("item.HelmetFortress.mask." + stack.getTagCompound().getInteger("mask")));
        }
        super.addInformation(stack, world, list, flag);
    }

    @Override
    public ArmorProperties getProperties(EntityLivingBase player, ItemStack armor, DamageSource source, double damage, int slot) {
        int priority = 0;
        double ratio = damageReduceAmount / 25.0;
        if (source.isMagicDamage()) { priority = 1; ratio = damageReduceAmount / 35.0; }
        else if (source.isFireDamage() || source.isExplosion()) { priority = 1; ratio = damageReduceAmount / 20.0; }
        else if (source.isUnblockable()) { priority = 0; ratio = 0.0; }
        if (player instanceof EntityPlayer) {
            double set = 0.875;
            for (int a = 1; a < 4; a++) {
                ItemStack piece = ((EntityPlayer) player).inventory.armorInventory.get(a);
                if (!piece.isEmpty() && piece.getItem() instanceof ItemFortressArmor) {
                    set += 0.125;
                    if (piece.hasTagCompound() && piece.getTagCompound().hasKey("mask")) set += 0.05;
                }
            }
            ratio *= set;
        }
        return new ArmorProperties(priority, ratio, armor.getMaxDamage() + 1 - armor.getItemDamage());
    }

    @Override public int getArmorDisplay(EntityPlayer player, ItemStack armor, int slot) { return damageReduceAmount; }

    @Override
    public void damageArmor(EntityLivingBase entity, ItemStack stack, DamageSource source, int damage, int slot) {
        if (source != DamageSource.FALL) stack.damageItem(damage, entity);
    }

    private static boolean goggles(ItemStack s) { return s.hasTagCompound() && s.getTagCompound().hasKey("goggles"); }
    @Override public boolean showNodes(ItemStack stack, EntityLivingBase wearer) { return goggles(stack); }
    @Override public boolean showIngamePopups(ItemStack stack, EntityLivingBase wearer) { return goggles(stack); }
}
