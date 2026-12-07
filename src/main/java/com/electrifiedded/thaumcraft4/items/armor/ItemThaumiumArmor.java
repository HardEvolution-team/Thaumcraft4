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

/** TC4 ItemThaumiumArmor. */
public class ItemThaumiumArmor extends TC4Armor {
    public ItemThaumiumArmor(ArmorMaterial m, int r, int type) {
        super(m, r, type, "thaumiumhelm", "thaumiumchest", "thaumiumlegs", "thaumiumboots");
        repair(() -> resource(2));
    }

    @Override
    public String getArmorTexture17(ItemStack stack, Entity entity, int slot, String type) {
        return stack.getItem() == ConfigItems.itemLegsThaumium ? "thaumcraft4:textures/models/thaumium_2.png" : "thaumcraft4:textures/models/thaumium_1.png";
    }
}
