package com.electrifiedded.thaumcraft4.items.wands;

import baubles.api.BaublesApi;
import baubles.api.cap.IBaublesItemHandler;
import com.electrifiedded.thaumcraft4.api.IVisDiscountGear;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.HashMap;
import java.util.function.BiPredicate;

/**
 * TC4 WandManager, stage 6.1 part: vis discount, vis from inventory, focus cooldowns, focus area NBT.
 * Wand triggers / multiblock creation (performTrigger) come with 6.4, focus switching (changeFocus, toggleMisc) with 9.4/10.5.
 */
public class WandManager {
    static final HashMap<Integer, Long> cooldownServer = new HashMap<>();
    static final HashMap<Integer, Long> cooldownClient = new HashMap<>();

    /** Stage 10.3 hook: Amulet of Vis Storage (bauble) consumeAllVis(stack, player, cost, true, true). */
    public static BiPredicate<ItemStack, EntityPlayer> isVisAmulet = (s, p) -> false;
    public interface AmuletConsumer { boolean consume(ItemStack amulet, EntityPlayer player, AspectList cost); }
    public static AmuletConsumer amuletConsume = (s, p, c) -> false;

    public static float getTotalVisDiscount(EntityPlayer player, Aspect aspect) {
        if (player == null) return 0.0F;
        int total = 0;
        IBaublesItemHandler baubles = BaublesApi.getBaublesHandler(player);
        if (baubles != null) {
            for (int a = 0; a < baubles.getSlots(); a++) {
                ItemStack s = baubles.getStackInSlot(a);
                if (!s.isEmpty() && s.getItem() instanceof IVisDiscountGear g) total += g.getVisDiscount(s, player, aspect);
            }
        }
        for (ItemStack s : player.inventory.armorInventory)
            if (!s.isEmpty() && s.getItem() instanceof IVisDiscountGear g) total += g.getVisDiscount(s, player, aspect);
        int level = -1;
        if (TC4Potions.VIS_EXHAUST != null && player.isPotionActive(TC4Potions.VIS_EXHAUST))
            level = player.getActivePotionEffect(TC4Potions.VIS_EXHAUST).getAmplifier();
        if (TC4Potions.INF_VIS_EXHAUST != null && player.isPotionActive(TC4Potions.INF_VIS_EXHAUST))
            level = Math.max(level, player.getActivePotionEffect(TC4Potions.INF_VIS_EXHAUST).getAmplifier());
        if (level >= 0) total -= (level + 1) * 10;
        return total / 100.0F;
    }

    /** cost in centivis (like ItemWandCasting.consumeAllVis); amulets first, then wands from the last inventory slot. */
    public static boolean consumeVisFromInventory(EntityPlayer player, AspectList cost) {
        IBaublesItemHandler baubles = BaublesApi.getBaublesHandler(player);
        if (baubles != null) {
            for (int a = 0; a < baubles.getSlots(); a++) {
                ItemStack s = baubles.getStackInSlot(a);
                if (!s.isEmpty() && isVisAmulet.test(s, player) && amuletConsume.consume(s, player, cost)) return true;
            }
        }
        for (int i = player.inventory.mainInventory.size() - 1; i >= 0; i--) {
            ItemStack item = player.inventory.mainInventory.get(i);
            if (!item.isEmpty() && item.getItem() instanceof ItemWandCasting w && w.consumeAllVis(item, player, cost, true, true)) return true;
        }
        return false;
    }

    // ---- focus cooldowns (ms) ----

    public static boolean isOnCooldown(EntityLivingBase e) {
        HashMap<Integer, Long> m = e.world.isRemote ? cooldownClient : cooldownServer;
        Long t = m.get(e.getEntityId());
        return t != null && t > System.currentTimeMillis();
    }

    public static float getCooldown(EntityLivingBase e) {
        Long t = e.world.isRemote ? cooldownClient.get(e.getEntityId()) : null;
        return t == null ? 0.0F : (t - System.currentTimeMillis()) / 1000.0F;
    }

    public static void setCooldown(EntityLivingBase e, int cd) {
        if (cd == 0) {
            cooldownClient.remove(e.getEntityId());
            cooldownServer.remove(e.getEntityId());
        } else (e.world.isRemote ? cooldownClient : cooldownServer).put(e.getEntityId(), System.currentTimeMillis() + cd);
    }

    // ---- focus area NBT (architect upgrade) ----

    public static int getAreaDim(ItemStack stack) {
        return stack.hasTagCompound() ? stack.getTagCompound().getInteger("aread") : 0;
    }

    public static int getAreaX(ItemStack stack) { return getArea(stack, "areax"); }
    public static int getAreaY(ItemStack stack) { return getArea(stack, "areay"); }
    public static int getAreaZ(ItemStack stack) { return getArea(stack, "areaz"); }

    private static int getArea(ItemStack stack, String key) {
        ItemWandCasting wand = (ItemWandCasting) stack.getItem();
        int max = wand.getFocus(stack) == null ? 1 : wand.getFocus(stack).getMaxAreaSize(wand.getFocusItem(stack));
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey(key)) {
            int a = stack.getTagCompound().getInteger(key);
            return a > max ? max : a;
        }
        return max;
    }

    public static void setAreaX(ItemStack stack, int area) { setArea(stack, "areax", area); }
    public static void setAreaY(ItemStack stack, int area) { setArea(stack, "areay", area); }
    public static void setAreaZ(ItemStack stack, int area) { setArea(stack, "areaz", area); }
    public static void setAreaDim(ItemStack stack, int dim) { setArea(stack, "aread", dim); }

    private static void setArea(ItemStack stack, String key, int v) {
        if (stack.hasTagCompound()) stack.getTagCompound().setInteger(key, v);
    }
}
