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

/** TC4 ItemVoidArmor: self-repairing, 1 warp per piece. */
public class ItemVoidArmor extends TC4Armor implements IWarpingGear {
    public ItemVoidArmor(ArmorMaterial m, int r, int type) {
        super(m, r, type, "voidhelm", "voidchest", "voidlegs", "voidboots");
        repair(() -> resource(16));
    }

    @Override
    public String getArmorTexture17(ItemStack stack, Entity entity, int slot, String type) {
        return stack.getItem() == ConfigItems.itemLegsVoid ? "thaumcraft4:textures/models/void_2.png" : "thaumcraft4:textures/models/void_1.png";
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

    @Override public int getWarp(ItemStack stack, EntityPlayer player) { return 1; }
}
