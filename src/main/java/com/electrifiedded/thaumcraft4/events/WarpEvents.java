package com.electrifiedded.thaumcraft4.events;

import baubles.api.BaublesApi;
import baubles.api.cap.IBaublesItemHandler;
import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.api.IWarpingGear;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.monster.EntityEldritchGuardian;
import com.electrifiedded.thaumcraft4.entities.monster.EntityMindSpider;
import com.electrifiedded.thaumcraft4.network.MsgMiscEvent;
import com.electrifiedded.thaumcraft4.network.TC4Network;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.PlayerKnowledge;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** TC4 WarpEvents + the warp parts of EventHandlerEntity: every 2000 ticks a random warp event; Death Gaze tick. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class WarpEvents {
    /** TC4: the Grinning Devil mask (mask 0) on a Fortress helm dampens warp events (-2..-5 to the roll) */
    private static boolean maskDampens(EntityPlayer p) {
        net.minecraft.item.ItemStack helm = p.inventory.armorInventory.get(3);
        return helm.getItem() instanceof com.electrifiedded.thaumcraft4.items.armor.ItemFortressArmor && helm.hasTagCompound()
                && helm.getTagCompound().hasKey("mask") && helm.getTagCompound().getInteger("mask") == 0;
    }

    private WarpEvents() {}

    /** TC4 EventHandlerWorld.onCrafting: sticky warp for warping recipes; phials survive label inscribing; slot 4 survives metal device 3 */
    @SubscribeEvent
    public static void onCrafting(net.minecraftforge.fml.common.gameevent.PlayerEvent.ItemCraftedEvent e) {
        net.minecraft.item.ItemStack out = e.crafting;
        int warp = com.electrifiedded.thaumcraft4.api.ThaumcraftApi.getWarp(out);
        if (!TC4Config.wuss && warp > 0 && !e.player.world.isRemote)
            com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper.addStickyWarpToPlayer(e.player, warp);
        if (out.getItem() == com.electrifiedded.thaumcraft4.config.ConfigItems.itemResource && out.getMetadata() == 13 && out.hasTagCompound())
            for (int i = 0; i < 9 && i < e.craftMatrix.getSizeInventory(); i++) {
                net.minecraft.item.ItemStack s = e.craftMatrix.getStackInSlot(i);
                if (s.getItem() instanceof com.electrifiedded.thaumcraft4.items.ItemEssence) s.grow(1);
            }
        if (out.getItem() == net.minecraft.item.Item.getItemFromBlock(com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockMetalDevice) && out.getMetadata() == 3
                && e.craftMatrix.getSizeInventory() > 4)
            e.craftMatrix.getStackInSlot(4).grow(1);
    }

    @SubscribeEvent
    public static void playerTick(LivingEvent.LivingUpdateEvent e) {
        // TC4 EventHandlerEntity: give back the step height that Boots of the Traveller raised (client side)
        if (e.getEntityLiving() instanceof net.minecraft.entity.player.EntityPlayer && e.getEntityLiving().world.isRemote) {
            net.minecraft.entity.player.EntityPlayer p = (net.minecraft.entity.player.EntityPlayer) e.getEntityLiving();
            Float prev = com.electrifiedded.thaumcraft4.items.armor.ItemBootsTraveller.prevStep.get(p.getEntityId());
            if (prev != null && (p.isSneaking() || p.inventory.armorInventory.get(0).getItem() != com.electrifiedded.thaumcraft4.config.ConfigItems.itemBootsTraveller)) {
                p.stepHeight = prev;
                com.electrifiedded.thaumcraft4.items.armor.ItemBootsTraveller.prevStep.remove(p.getEntityId());
            }
        }
        if (!(e.getEntityLiving() instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) e.getEntityLiving();
        if (!TC4Config.wuss && player.ticksExisted > 0 && player.ticksExisted % 2000 == 0 && !player.isPotionActive(TC4Potions.WARP_WARD))
            checkWarpEvent(player);
        if (player.ticksExisted % 10 == 0 && player.isPotionActive(TC4Potions.DEATH_GAZE)) checkDeathGaze(player);
    }

    private static void sendMisc(EntityPlayerMP p, short type) {
        if (p.connection != null && p.connection.netManager.channel() != null) TC4Network.CHANNEL.sendTo(new MsgMiscEvent(type), p);
    }

    private static void msg(EntityPlayer p, String key) {
        p.sendMessage(new TextComponentString("§5§o" + I18n.translateToLocal(key)));
    }

    private static void effect(EntityPlayer p, Potion pot, int dur, int amp, boolean ambient, boolean clearCure, Item... cures) {
        PotionEffect pe = new PotionEffect(pot, dur, amp, ambient, true);
        if (clearCure) {
            List<ItemStack> l = new ArrayList<>();
            for (Item c : cures) if (c != null) l.add(new ItemStack(c));
            pe.setCurativeItems(l);
        }
        p.addPotionEffect(pe);
    }

    /** @param force test aid: skip the random gate (counter pumped up) */
    public static void checkWarpEvent(EntityPlayerMP player) {
        PlayerKnowledge k = KnowledgeCap.get(player);
        int warp = k.getWarpTotal();
        int actualwarp = k.warpPerm + k.warpSticky;
        warp += getWarpFromGear(player);
        int counter = k.warpCounter;
        Random rand = player.world.rand;
        int r = rand.nextInt(100);
        if (counter > 0 && warp > 0 && r <= Math.sqrt(counter)) {
            warp = Math.min(100, (warp + warp + counter) / 3);
            counter = (int) (counter - Math.max(5.0, Math.sqrt(counter) * 2.0));
            k.warpCounter = counter;
            int eff = rand.nextInt(warp);
            if (maskDampens(player)) eff -= 2 + rand.nextInt(4);
            sendMisc(player, MsgMiscEvent.WARP_EVENT);
            Item brain = com.electrifiedded.thaumcraft4.config.ConfigItems.itemZombieBrain;
            if (eff > 0) {
                if (eff <= 4) {
                    grantResearch(player, 1);
                    msg(player, "warp.text.3");
                } else if (eff > 8) {
                    if (eff <= 12) msg(player, "warp.text.11");
                    else if (eff <= 16) { effect(player, TC4Potions.VIS_EXHAUST, 5000, Math.min(3, warp / 15), true, true); msg(player, "warp.text.1"); }
                    else if (eff <= 20) { effect(player, TC4Potions.THAUMARHIA, Math.min(32000, 10 * warp), 0, true, true); msg(player, "warp.text.15"); }
                    else if (eff <= 24) { effect(player, TC4Potions.UNNATURAL_HUNGER, 5000, Math.min(3, warp / 15), true, true, Items.ROTTEN_FLESH, brain); msg(player, "warp.text.2"); }
                    else if (eff <= 28) msg(player, "warp.text.12");
                    else if (eff <= 32) spawnMist(player, warp, 1);
                    else if (eff <= 36) effect(player, TC4Potions.BLURRED_VISION, Math.min(32000, 10 * warp), 0, true, false);
                    else if (eff <= 40) { effect(player, TC4Potions.SUN_SCORNED, 5000, Math.min(3, warp / 15), true, true); msg(player, "warp.text.5"); }
                    else if (eff <= 44) { player.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, 1200, Math.min(3, warp / 15), true, true)); msg(player, "warp.text.9"); }
                    else if (eff <= 48) { effect(player, TC4Potions.INF_VIS_EXHAUST, 6000, Math.min(3, warp / 15), false, true); msg(player, "warp.text.1"); }
                    else if (eff <= 52) { player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, Math.min(40 * warp, 6000), 0, true, true)); msg(player, "warp.text.10"); }
                    else if (eff <= 56) { effect(player, TC4Potions.DEATH_GAZE, 6000, Math.min(3, warp / 15), true, true); msg(player, "warp.text.4"); }
                    else if (eff <= 60) suddenlySpiders(player, warp, false);
                    else if (eff <= 64) msg(player, "warp.text.13");
                    else if (eff <= 68) spawnMist(player, warp, warp / 30);
                    else if (eff <= 72) player.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, Math.min(32000, 5 * warp), 0, true, true));
                    else if (eff == 76) {
                        if (k.warpSticky > 0) Knowledge.addWarp(player, 1, -1);
                        msg(player, "warp.text.14");
                    } else if (eff <= 80) { effect(player, TC4Potions.UNNATURAL_HUNGER, 6000, Math.min(3, warp / 15), true, true, Items.ROTTEN_FLESH, brain); msg(player, "warp.text.2"); }
                    else if (eff <= 84) { grantResearch(player, warp / 10); msg(player, "warp.text.3"); }
                    else if (eff > 88) {
                        if (eff <= 92) suddenlySpiders(player, warp, true);
                        else spawnMist(player, warp, warp / 15);
                    }
                }
            }
            if (actualwarp > 10 && !Knowledge.isResearchComplete(player, "BATHSALTS") && !Knowledge.isResearchComplete(player, "@BATHSALTS")) {
                msg(player, "warp.text.8");
                Knowledge.completeResearch(player, "@BATHSALTS");
            }
            if (actualwarp > 25 && !Knowledge.isResearchComplete(player, "ELDRITCHMINOR")) {
                grantResearch(player, 10);
                Knowledge.completeResearch(player, "ELDRITCHMINOR");
            }
            if (actualwarp > 50 && !Knowledge.isResearchComplete(player, "ELDRITCHMAJOR")) {
                grantResearch(player, 20);
                Knowledge.completeResearch(player, "ELDRITCHMAJOR");
            }
        }
        Knowledge.addWarp(player, 2, -1, true);
    }

    private static void spawnMist(EntityPlayerMP player, int warp, int guardian) {
        sendMisc(player, MsgMiscEvent.MIST_EVENT);
        if (guardian > 0) {
            guardian = Math.min(8, guardian);
            for (int a = 0; a < guardian; a++) spawnGuardian(player);
        }
        msg(player, "warp.text.6");
    }

    private static void grantResearch(EntityPlayer player, int times) {
        int amt = 1 + player.world.rand.nextInt(Math.max(1, times));
        for (int a = 0; a < amt; a++) {
            Aspect aspect = Aspect.getPrimalAspects().get(player.world.rand.nextInt(6));
            Knowledge.addAspectPool(player, aspect, (short) 1);
        }
    }

    /** random spot 7..24 blocks away on solid ground with free space; null if none in 50 tries */
    private static BlockPos findSpot(EntityPlayer player, EntityLiving mob) {
        World w = player.world;
        Random rand = w.rand;
        int i = MathHelper.floor(player.posX), j = MathHelper.floor(player.posY), k = MathHelper.floor(player.posZ);
        for (int l = 0; l < 50; l++) {
            int i1 = i + (7 + rand.nextInt(18)) * (rand.nextInt(3) - 1);
            int j1 = j + (7 + rand.nextInt(18)) * (rand.nextInt(3) - 1);
            int k1 = k + (7 + rand.nextInt(18)) * (rand.nextInt(3) - 1);
            BlockPos pos = new BlockPos(i1, j1, k1);
            if (!w.isBlockLoaded(pos)) continue;
            if (w.getBlockState(pos.down()).isSideSolid(w, pos.down(), net.minecraft.util.EnumFacing.UP)) {
                mob.setPosition(i1 + 0.5, j1, k1 + 0.5);
                if (w.getCollisionBoxes(mob, mob.getEntityBoundingBox()).isEmpty() && !w.containsAnyLiquid(mob.getEntityBoundingBox())) return pos;
            }
        }
        return null;
    }

    private static void spawnGuardian(EntityPlayer player) {
        EntityEldritchGuardian eg = new EntityEldritchGuardian(player.world);
        if (findSpot(player, eg) != null) {
            eg.setAttackTarget(player);
            player.world.spawnEntity(eg);
        }
    }

    private static void suddenlySpiders(EntityPlayer player, int warp, boolean real) {
        int spawns = Math.min(50, warp);
        for (int a = 0; a < spawns; a++) {
            EntityMindSpider spider = new EntityMindSpider(player.world);
            if (findSpot(player, spider) == null) continue;
            if (!real) {
                spider.setViewer(player.getName());
                spider.setHarmless(true);
            }
            spider.setAttackTarget(player);
            player.world.spawnEntity(spider);
        }
        msg(player, "warp.text.7");
    }

    public static void checkDeathGaze(EntityPlayer player) {
        PotionEffect pe = player.getActivePotionEffect(TC4Potions.DEATH_GAZE);
        if (pe == null) return;
        int range = Math.min(8 + pe.getAmplifier() * 3, 24);
        Vec3d look = player.getLook(1.0F).normalize();
        Vec3d eye = player.getPositionEyes(1.0F);
        for (Entity entity : player.world.getEntitiesWithinAABBExcludingEntity(player, player.getEntityBoundingBox().grow(range))) {
            if (!(entity instanceof EntityLivingBase) || !entity.canBeCollidedWith()) continue;
            EntityLivingBase t = (EntityLivingBase) entity;
            if (!t.isEntityAlive() || t.isPotionActive(MobEffects.WITHER)) continue;
            if (entity instanceof EntityPlayer && !player.world.getMinecraftServer().isPVPEnabled()) continue;
            Vec3d d = new Vec3d(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ).subtract(eye);
            double dist = d.length();
            if (dist > range || dist < 0.001 || d.normalize().dotProduct(look) < 0.75 || !player.canEntityBeSeen(entity)) continue;
            t.setRevengeTarget(player);
            t.setLastAttackedEntity(player);
            if (entity instanceof EntityCreature) ((EntityCreature) entity).setAttackTarget(player);
            t.addPotionEffect(new PotionEffect(MobEffects.WITHER, 80));
        }
    }

    private static int getWarpFromGear(EntityPlayer player) {
        int w = finalWarp(player.getHeldItemMainhand(), player);
        for (ItemStack s : player.inventory.armorInventory) w += finalWarp(s, player);
        IBaublesItemHandler baubles = BaublesApi.getBaublesHandler(player);
        if (baubles != null) for (int a = 0; a < Math.min(4, baubles.getSlots()); a++) w += finalWarp(baubles.getStackInSlot(a), player);
        return w;
    }

    public static int finalWarp(ItemStack s, EntityPlayer p) {
        return !s.isEmpty() && s.getItem() instanceof IWarpingGear ? ((IWarpingGear) s.getItem()).getWarp(s, p) : 0;
    }
}
