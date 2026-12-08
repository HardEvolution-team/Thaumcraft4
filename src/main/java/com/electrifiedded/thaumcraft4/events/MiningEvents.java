package com.electrifiedded.thaumcraft4.events;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType;
import com.electrifiedded.thaumcraft4.items.equipment.ItemElementalPickaxe;
import com.electrifiedded.thaumcraft4.items.equipment.ItemPrimalCrusher;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusExcavation;
import com.electrifiedded.thaumcraft4.util.SpecialMining;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** TC4 EventHandlerWorld.harvestEvent: elemental pickaxe / primal crusher / excavation focus with dowsing turn ore drops into clusters. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public class MiningEvents {
    @SubscribeEvent
    public static void harvest(BlockEvent.HarvestDropsEvent e) {
        EntityPlayer p = e.getHarvester();
        if (p == null || e.getDrops().isEmpty()) return;
        ItemStack held = p.getHeldItem(EnumHand.MAIN_HAND);
        if (held.isEmpty()) return;
        int fortune = EnchantmentHelper.getEnchantmentLevel(net.minecraft.init.Enchantments.FORTUNE, held);
        boolean ok = held.getItem() instanceof ItemElementalPickaxe || held.getItem() instanceof ItemPrimalCrusher;
        if (held.getItem() instanceof ItemWandCasting w && w.getFocus(held) != null && w.getFocus(held).isUpgradedWith(w.getFocusItem(held), ItemFocusExcavation.dowsing)) {
            ok = true;
            fortune = w.getFocus(held).getUpgradeLevel(w.getFocusItem(held), FocusUpgradeType.treasure);
        }
        if (!ok) return;
        float chance = 0.2F + fortune * 0.075F;
        for (int a = 0; a < e.getDrops().size(); a++) {
            ItemStack is = e.getDrops().get(a);
            ItemStack smr = SpecialMining.find(is, chance, e.getWorld().rand);
            if (!is.isItemEqual(smr)) {
                e.getDrops().set(a, smr);
                if (!e.getWorld().isRemote)
                    e.getWorld().playSound(null, e.getPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.BLOCKS, 0.2F, 0.7F + e.getWorld().rand.nextFloat() * 0.2F);
            }
        }
    }
}
