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

/** TC4 ItemBootsTraveller: step assist, speed boost on ground, air control, softer falls. */
public class ItemBootsTraveller extends TC4Armor {
    /** TC4 EventHandlerEntity.prevStep: step height before the boots changed it (restored by ArmorEvents). */
    public static final java.util.Map<Integer, Float> prevStep = new java.util.HashMap<>();

    public ItemBootsTraveller(ArmorMaterial m, int r, int type) {
        super(m, r, type, "bootstraveler");
        setMaxDamage(350);
        rarity(EnumRarity.RARE).texture("thaumcraft4:textures/models/bootstraveler.png");
    }

    @Override
    public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
        if (!player.capabilities.isFlying && player.moveForward > 0.0F) {
            if (player.world.isRemote && !player.isSneaking()) {
                prevStep.putIfAbsent(player.getEntityId(), player.stepHeight);
                player.stepHeight = 1.0F;
            }
            if (player.onGround) {
                float bonus = 0.055F;
                if (player.isInWater()) bonus /= 4.0F;
                player.moveRelative(0.0F, 0.0F, 1.0F, bonus);
            } else if (Hover.getHover(player.getEntityId())) {
                player.jumpMovementFactor = 0.03F;
            } else {
                player.jumpMovementFactor = 0.05F;
            }
        }
        if (player.fallDistance > 0.0F) player.fallDistance -= 0.25F;
    }
}
