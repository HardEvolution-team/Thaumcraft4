package com.electrifiedded.thaumcraft4.events;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.api.IRepairable;
import com.electrifiedded.thaumcraft4.api.IRepairableExtended;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import com.electrifiedded.thaumcraft4.enchantment.TC4Enchantments;
import com.electrifiedded.thaumcraft4.research.AspectMath;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.function.BiPredicate;

/** Player tick parts of TC4 EventHandlerEntity for the enchantments: Haste speed and Repair mending. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class EnchantmentEvents {
    /** takes vis (primal aspects, centivis as TC4) from wands in the inventory; installed in stage 6 */
    public static BiPredicate<EntityPlayer, AspectList> consumeVisFromInventory = (p, cost) -> false;
    /** items that must not be repaired by the tick (TC4: the hover harness) */
    public static java.util.function.Predicate<ItemStack> repairExcluded = s -> false;

    private EnchantmentEvents() {}

    @SubscribeEvent
    public static void livingUpdate(LivingEvent.LivingUpdateEvent e) {
        if (!(e.getEntityLiving() instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) e.getEntityLiving();
        if (!player.world.isRemote && player.ticksExisted % 40 == 0 && !player.capabilities.isCreativeMode) {
            for (int a = 0; a < 9; a++) {
                ItemStack is = player.inventory.mainInventory.get(a);
                if (!is.isEmpty() && is.getItemDamage() > 0 && is.getItem() instanceof IRepairable && !repairExcluded.test(is)) doRepair(is, player);
            }
            for (ItemStack is : player.inventory.armorInventory) {
                if (!is.isEmpty() && is.getItemDamage() > 0 && is.getItem() instanceof IRepairable) doRepair(is, player);
            }
        }
        updateSpeed(player);
    }

    public static void doRepair(ItemStack is, EntityPlayer player) {
        int level = Math.min(2, EnchantmentHelper.getEnchantmentLevel(TC4Enchantments.REPAIR, is));
        if (level <= 0) return;
        AspectList cost = AspectGenerator.getAspects(is);
        if (cost == null || cost.size() == 0) return;
        cost = AspectMath.reduceToPrimals(cost);
        AspectList finalCost = new AspectList();
        for (Aspect a : cost.getAspects()) finalCost.merge(a, (int) Math.sqrt(cost.getAmount(a) * 2) * level);
        if (is.getItem() instanceof IRepairableExtended) {
            if (((IRepairableExtended) is.getItem()).doRepair(is, player, level) && consumeVisFromInventory.test(player, finalCost))
                is.damageItem(-level, player);
        } else if (consumeVisFromInventory.test(player, finalCost)) {
            is.damageItem(-level, player);
        }
    }

    private static void updateSpeed(EntityPlayer player) {
        ItemStack boots = player.getItemStackFromSlot(EntityEquipmentSlot.FEET);
        if (player.capabilities.isFlying || boots.isEmpty() || player.moveForward <= 0.0F) return;
        int haste = EnchantmentHelper.getEnchantmentLevel(TC4Enchantments.HASTE, boots);
        if (haste <= 0) return;
        float bonus = haste * 0.015F;
        if (player.isAirBorne) bonus /= 2.0F;
        if (player.isInWater()) bonus /= 2.0F;
        player.moveRelative(0.0F, 0.0F, 1.0F, bonus);
    }
}
