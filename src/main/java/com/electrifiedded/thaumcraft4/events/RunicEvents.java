package com.electrifiedded.thaumcraft4.events;

import baubles.api.BaublesApi;
import baubles.api.cap.IBaublesItemHandler;
import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.api.IRunicArmor;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.items.armor.ItemFortressArmor;
import com.electrifiedded.thaumcraft4.items.baubles.ItemAmuletRunic;
import com.electrifiedded.thaumcraft4.items.baubles.ItemGirdleRunic;
import com.electrifiedded.thaumcraft4.items.baubles.ItemRingRunic;
import com.electrifiedded.thaumcraft4.items.wands.WandManager;
import com.electrifiedded.thaumcraft4.network.MsgRunicCharge;
import com.electrifiedded.thaumcraft4.network.TC4Network;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import java.util.HashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * TC4 EventHandlerRunic: runic shielding from IRunicArmor armour + baubles (charge recharges with aer+terra vis,
 * absorbs damage; charged/kinetic/regen/emergency upgrades), fortress-mask effects and the charge/warp tooltip.
 * Champion damage modifiers live in ChampionEvents. Server-side maps keyed by entity id like TC4.
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class RunicEvents {
    public static final HashMap<Integer, Integer> runicCharge = new HashMap<>();
    private static final HashMap<Integer, Long> nextCycle = new HashMap<>();
    private static final HashMap<Integer, Integer> lastCharge = new HashMap<>();
    /** max, charged, kinetic, healing, emergency */
    public static final HashMap<Integer, Integer[]> runicInfo = new HashMap<>();
    private static final HashMap<String, Long> upgradeCooldown = new HashMap<>();
    public static boolean isDirty = true;
    private static int rechargeDelay = 0;

    private RunicEvents() {}

    private static void send(EntityPlayer p, int charge, int max) {
        if (p instanceof EntityPlayerMP mp && mp.connection != null) TC4Network.CHANNEL.sendTo(new MsgRunicCharge(p.getEntityId(), (short) charge, max), mp);
    }

    @SubscribeEvent
    public static void livingTick(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntity().world.isRemote || !(event.getEntity() instanceof EntityPlayer player)) return;
        int id = player.getEntityId();
        if (isDirty || player.ticksExisted % 40 == 0) {
            int max = 0, charged = 0, kinetic = 0, healing = 0, emergency = 0;
            isDirty = false;
            for (ItemStack s : player.inventory.armorInventory) max += getFinalCharge(s);
            IBaublesItemHandler b = BaublesApi.getBaublesHandler(player);
            if (b != null) for (int a = 0; a < b.getSlots(); a++) {
                ItemStack s = b.getStackInSlot(a);
                if (s.isEmpty() || !(s.getItem() instanceof IRunicArmor)) continue;
                if (s.getItem() instanceof ItemRingRunic) { if (s.getMetadata() == 2) charged++; else if (s.getMetadata() == 3) healing++; }
                else if (s.getItem() instanceof ItemAmuletRunic && s.getMetadata() == 1) emergency++;
                else if (s.getItem() instanceof ItemGirdleRunic && s.getMetadata() == 1) kinetic++;
                max += getFinalCharge(s);
            }
            if (max > 0) {
                runicInfo.put(id, new Integer[]{max, charged, kinetic, healing, emergency});
                Integer c = runicCharge.get(id);
                if (c != null && c > max) { runicCharge.put(id, max); send(player, max, max); }
            } else {
                runicInfo.remove(id);
                runicCharge.put(id, 0);
                if (lastCharge.getOrDefault(id, -1) != 0) { send(player, 0, 0); lastCharge.put(id, 0); }
            }
        }
        if (rechargeDelay > 0) { rechargeDelay--; return; }
        Integer[] info = runicInfo.get(id);
        if (info == null) return;
        long time = System.currentTimeMillis();
        int charge = runicCharge.getOrDefault(id, 0);
        if (charge > info[0]) charge = info[0];
        else if (charge < info[0] && nextCycle.getOrDefault(id, 0L) < time
                && WandManager.consumeVisFromInventory(player, new AspectList().add(Aspect.AIR, TC4Config.shieldCost).add(Aspect.EARTH, TC4Config.shieldCost))) {
            nextCycle.put(id, time + TC4Config.shieldRecharge - info[1] * 500L);
            runicCharge.put(id, ++charge);
        }
        if (lastCharge.getOrDefault(id, -1) != charge) { send(player, charge, info[0]); lastCharge.put(id, charge); }
    }

    private static int mask(EntityLivingBase e) {
        ItemStack helm = e.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
        return !helm.isEmpty() && helm.getItem() instanceof ItemFortressArmor && helm.hasTagCompound() && helm.getTagCompound().hasKey("mask")
                ? helm.getTagCompound().getInteger("mask") : -1;
    }

    @SubscribeEvent
    public static void entityHurt(LivingHurtEvent event) {
        DamageSource src = event.getSource();
        Entity direct = src.getImmediateSource();
        if (direct instanceof EntityPlayer leecher && mask(leecher) == 2 && leecher.world.rand.nextFloat() < event.getAmount() / 12.0F) leecher.heal(1.0F);
        if (!(event.getEntityLiving() instanceof EntityPlayer player) || player.world.isRemote) return;
        if (direct instanceof EntityLivingBase attacker && mask(player) == 1 && player.world.rand.nextFloat() < event.getAmount() / 10.0F)
            attacker.addPotionEffect(new PotionEffect(MobEffects.WITHER, 80));
        if (src == DamageSource.DROWN || src == DamageSource.WITHER || src == DamageSource.OUT_OF_WORLD || src == DamageSource.STARVE) return;
        int id = player.getEntityId();
        Integer[] info = runicInfo.get(id);
        int charge = runicCharge.getOrDefault(id, 0);
        if (info == null || charge <= 0) return;
        long time = System.currentTimeMillis();
        TC4Sounds.atEntity(player, "runicShieldEffect", 0.66F, 1.1F + player.world.rand.nextFloat() * 0.1F); // TC4 PacketFXShield 
        if (!player.world.isRemote) com.electrifiedded.thaumcraft4.network.TC4Network.CHANNEL.sendToAllTracking(new com.electrifiedded.thaumcraft4.network.MsgShieldFx(player.getEntityId()), player);
        if (player instanceof net.minecraft.entity.player.EntityPlayerMP mp) com.electrifiedded.thaumcraft4.network.TC4Network.CHANNEL.sendTo(new com.electrifiedded.thaumcraft4.network.MsgShieldFx(player.getEntityId()), mp);
        float amount = event.getAmount();
        if (charge > amount) { charge = (int) (charge - amount); amount = 0.0F; }
        else { amount -= charge; charge = 0; }
        event.setAmount(amount);
        String key = id + ":2";
        if (charge <= 0 && info[2] > 0 && upgradeCooldown.getOrDefault(key, 0L) < time) {
            upgradeCooldown.put(key, time + 20000L);
            player.world.newExplosion(player, player.posX, player.posY + player.height / 2.0F, player.posZ, 1.5F + info[2] * 0.5F, false, false);
        }
        key = id + ":3";
        if (charge <= 0 && info[3] > 0 && upgradeCooldown.getOrDefault(key, 0L) < time) {
            upgradeCooldown.put(key, time + 20000L);
            player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 240, info[3]));
            TC4Sounds.atEntity(player, "runicShieldEffect", 1.0F, 1.0F);
        }
        key = id + ":4";
        if (charge <= 0 && info[4] > 0 && upgradeCooldown.getOrDefault(key, 0L) < time) {
            upgradeCooldown.put(key, time + 60000L);
            charge = Math.min(info[0], 8 * info[4]);
            isDirty = true;
            TC4Sounds.atEntity(player, "runicShieldCharge", 1.0F, 1.0F);
        }
        if (charge <= 0) rechargeDelay = TC4Config.shieldWait;
        runicCharge.put(id, charge);
        send(player, charge, info[0]);
        lastCharge.put(id, charge);
    }

    public static int getFinalCharge(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IRunicArmor armor)) return 0;
        return armor.getRunicCharge(stack) + getHardening(stack);
    }

    public static int getHardening(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IRunicArmor)) return 0;
        return stack.hasTagCompound() && stack.getTagCompound().hasKey("RS.HARDEN") ? stack.getTagCompound().getByte("RS.HARDEN") : 0;
    }
}
