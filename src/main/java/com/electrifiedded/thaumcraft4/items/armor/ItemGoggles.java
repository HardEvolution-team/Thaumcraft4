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

/** TC4 ItemGoggles (Goggles of Revealing). */
public class ItemGoggles extends TC4Armor implements IVisDiscountGear, IRevealer, IGoggles {
    public ItemGoggles(ArmorMaterial m, int r, int type) {
        super(m, r, type, "gogglesrevealing");
        setMaxDamage(350);
        rarity(EnumRarity.RARE).repair(() -> new ItemStack(Items.GOLD_INGOT)).texture("thaumcraft4:textures/models/goggles.png");
    }

    @Override public int getVisDiscount(ItemStack stack, EntityPlayer player, Aspect aspect) { return 5; }
    @Override public boolean showNodes(ItemStack stack, EntityLivingBase wearer) { return true; }
    @Override public boolean showIngamePopups(ItemStack stack, EntityLivingBase wearer) { return true; }
}
