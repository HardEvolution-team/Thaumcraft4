package com.electrifiedded.thaumcraft4.items.armor;

import baubles.api.BaublesApi;
import baubles.api.cap.IBaublesItemHandler;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.enchantment.TC4Enchantments;
import com.electrifiedded.thaumcraft4.items.ItemJarFilled;
import com.electrifiedded.thaumcraft4.items.baubles.ItemGirdleHover;
import com.electrifiedded.thaumcraft4.network.MsgFlyToServer;
import com.electrifiedded.thaumcraft4.network.TC4Network;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.util.ToolUtils;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import java.util.HashMap;
import java.util.function.Predicate;

/**
 * TC4 Hover: per-player hover state of the Thaumostatic Harness (flight powered by a jar of Potentia: 1 essentia per 360 ticks,
 * 288 with the Girdle of Featherfall). The harness item stores the jar in NBT "jar", the hover flag in "hover" and the burn counter in "charge".
 */
public class Hover {
    public static final int EFFICIENCY = 360;
    static final HashMap<Integer, Boolean> hovering = new HashMap<>();
    static final HashMap<Integer, Long> timing = new HashMap<>();
    /** set by ClientInit: is this the local (client) player */
    public static Predicate<EntityPlayer> isLocalPlayer = p -> false;

    private static boolean girdle(EntityPlayer player) {
        IBaublesItemHandler b = BaublesApi.getBaublesHandler(player);
        return b != null && b.getSlots() > 3 && b.getStackInSlot(3).getItem() instanceof ItemGirdleHover;
    }

    /** potentia essentia in the jar of the harness */
    public static int fuel(ItemStack armor) {
        if (!armor.hasTagCompound() || !armor.getTagCompound().hasKey("jar")) return 0;
        ItemStack jar = new ItemStack(armor.getTagCompound().getCompoundTag("jar"));
        if (jar.getItem() instanceof ItemJarFilled j && jar.hasTagCompound()) {
            AspectList a = j.getAspects(jar);
            if (a != null && a.size() > 0) return a.getAmount(Aspect.ENERGY);
        }
        return 0;
    }

    public static boolean toggleHover(EntityPlayer player, int playerId, ItemStack armor) {
        boolean hover = getHover(playerId);
        if (!hover && fuel(armor) <= 0) return false;
        hovering.put(playerId, !hover);
        if (player.world.isRemote) {
            TC4Network.CHANNEL.sendToServer(new MsgFlyToServer(!hover));
            TC4Sounds.local(player.world, player.posX, player.posY, player.posZ, !hover ? "hhon" : "hhoff", 0.33F, 1.0F);
        }
        return !hover;
    }

    public static void setHover(int playerId, boolean hover) { hovering.put(playerId, hover); }

    public static boolean getHover(int playerId) { return hovering.getOrDefault(playerId, false); }

    public static void handleHoverArmor(EntityPlayer player, ItemStack armor) {
        int id = player.getEntityId();
        NBTTagCompound tag = armor.hasTagCompound() ? armor.getTagCompound() : null;
        if (!hovering.containsKey(id) && tag != null && tag.hasKey("hover")) {
            hovering.put(id, tag.getByte("hover") == 1);
            if (player.world.isRemote) TC4Network.CHANNEL.sendToServer(new MsgFlyToServer(tag.getByte("hover") == 1));
        }
        boolean hover = getHover(id);
        player.capabilities.isFlying = hover;
        if (player.world.isRemote && isLocalPlayer.test(player)) {
            if (hover && expendCharge(player, armor)) {
                long now = System.currentTimeMillis();
                if (timing.getOrDefault(id, 0L) < now) {
                    timing.put(id, now + 1200L);
                    TC4Sounds.local(player.world, player.posX, player.posY, player.posZ, "jacobs", 0.05F, 1.0F + player.world.rand.nextFloat() * 0.05F);
                }
                int haste = TC4Enchantments.HASTE == null ? 0 : EnchantmentHelper.getEnchantmentLevel(TC4Enchantments.HASTE, armor);
                float mod = 0.7F + 0.075F * haste;
                if (girdle(player)) mod += 0.21F;
                if (mod > 1.0F) mod = 1.0F;
                player.motionX *= mod;
                player.motionZ *= mod;
            } else if (hover) {
                toggleHover(player, id, armor);
            }
        } else {
            if (!armor.hasTagCompound()) armor.setTagCompound(new NBTTagCompound());
            tag = armor.getTagCompound();
            if (!tag.hasKey("hover")) tag.setByte("hover", (byte) (hover ? 1 : 0));
            if (hover && expendCharge(player, armor)) {
                if (player instanceof EntityPlayerMP mp) ToolUtils.resetFloatCounter(mp);
                player.fallDistance = 0.0F;
                if (tag.getByte("hover") != 1) tag.setByte("hover", (byte) 1);
            } else {
                if (hover) toggleHover(player, id, armor);
                player.fallDistance *= 0.75F;
                if (tag.getByte("hover") == 1) tag.setByte("hover", (byte) 0);
            }
        }
    }

    public static boolean expendCharge(EntityPlayer player, ItemStack is) {
        if (!is.hasTagCompound() || !is.getTagCompound().hasKey("jar")) return false;
        NBTTagCompound tag = is.getTagCompound();
        ItemStack jar = new ItemStack(tag.getCompoundTag("jar"));
        int fuel = fuel(is);
        float mod = girdle(player) ? 0.8F : 1.0F;
        if (!tag.hasKey("charge")) tag.setShort("charge", (short) 0);
        if (fuel > 0) {
            short charge = tag.getShort("charge");
            if (charge < EFFICIENCY * mod) {
                tag.setShort("charge", (short) (charge + 1));
                return true;
            }
            tag.setShort("charge", (short) 0);
            ItemJarFilled j = (ItemJarFilled) jar.getItem();
            if (--fuel > 0) j.setAspects(jar, new AspectList().add(Aspect.ENERGY, fuel));
            else j.setAspects(jar, new AspectList().remove(Aspect.ENERGY));
            tag.setTag("jar", jar.writeToNBT(new NBTTagCompound()));
            return fuel > 0;
        }
        return false;
    }
}
