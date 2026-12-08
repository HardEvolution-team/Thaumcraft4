package com.electrifiedded.thaumcraft4.items.wands.foci;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.items.wands.WandManager;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.util.DamageSource;
import java.util.ArrayList;

/** TC4 ItemFocusShock: lightning bolt / chain lightning / earthshock orb. */
public class ItemFocusShock extends ItemFocusBasic {
    private static final AspectList costBase = new AspectList().add(Aspect.AIR, 25);
    private static final AspectList costChain = new AspectList().add(Aspect.AIR, 40).add(Aspect.WATER, 10);
    private static final AspectList costGround = new AspectList().add(Aspect.AIR, 75).add(Aspect.EARTH, 25);
    public static FocusUpgradeType chainlightning = new FocusUpgradeType(17, new ResourceLocation("thaumcraft4", "textures/foci/chainlightning.png"),
            "focus.upgrade.chainlightning.name", "focus.upgrade.chainlightning.text", new AspectList().add(Aspect.WEATHER, 1));
    public static FocusUpgradeType earthshock = new FocusUpgradeType(18, new ResourceLocation("thaumcraft4", "textures/foci/earthshock.png"),
            "focus.upgrade.earthshock.name", "focus.upgrade.earthshock.text", new AspectList().add(Aspect.WEATHER, 1));

    public ItemFocusShock() { setCreativeTab(TC4Tab.TAB); }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:focus_shock"); }

    @Override public String getSortingHelper(ItemStack s) { return "BL" + super.getSortingHelper(s); }
    @Override public int getFocusColor(ItemStack s) { return 10466239; }

    @Override
    public AspectList getVisCost(ItemStack s) {
        return isUpgradedWith(s, chainlightning) ? costChain : (isUpgradedWith(s, earthshock) ? costGround : costBase);
    }

    @Override
    public int getActivationCooldown(ItemStack f) { return isUpgradedWith(f, chainlightning) ? 500 : (isUpgradedWith(f, earthshock) ? 1000 : 250); }

    @Override
    public WandFocusAnimation getAnimation(ItemStack s) { return isUpgradedWith(s, earthshock) ? WandFocusAnimation.WAVE : WandFocusAnimation.CHARGE; }

    @Override
    public ItemStack onFocusRightClick(ItemStack itemstack, World world, EntityPlayer p, RayTraceResult mop) {
        ItemWandCasting wand = (ItemWandCasting) itemstack.getItem();
        if (isUpgradedWith(wand.getFocusItem(itemstack), earthshock)) {
            if (wand.consumeAllVis(itemstack, p, getVisCost(itemstack), !p.world.isRemote, false)) {
                if (!world.isRemote) {
                    com.electrifiedded.thaumcraft4.entities.projectile.EntityShockOrb orb = new com.electrifiedded.thaumcraft4.entities.projectile.EntityShockOrb(world, p);
                    orb.area = orb.area + getUpgradeLevel(wand.getFocusItem(itemstack), FocusUpgradeType.enlarge) * 2;
                    orb.damage = (int) (orb.damage + wand.getFocusPotency(itemstack) * 1.33);
                    world.spawnEntity(orb);
                    TC4Sounds.atEntity(orb, "zap", 1.0F, 1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F);
                }
                p.swingArm(EnumHand.MAIN_HAND);
            }
        } else {
            startUsing(p, itemstack);
            WandManager.setCooldown(p, -1);
        }
        return itemstack;
    }

    @Override
    public void onUsingFocusTick(ItemStack stack, EntityPlayer p, int count) { doLightningBolt(stack, p, count); }

    public void doLightningBolt(ItemStack stack, EntityPlayer p, int count) {
        ItemWandCasting wand = (ItemWandCasting) stack.getItem();
        if (!wand.consumeAllVis(stack, p, getVisCost(stack), !p.world.isRemote, false)) {
            p.stopActiveHand();
            return;
        }
        World world = p.world;
        int potency = wand.getFocusPotency(stack);
        Entity pointed = com.electrifiedded.thaumcraft4.items.ItemThaumometer.getPointedEntity(world, p, 0.0, 20.0, 1.1F, false);
        if (world.isRemote) {
            RayTraceResult mop = trace(p, 20.0);
            Vec3d v = p.getLook(2.0F);
            double px = p.posX + v.x * 10.0, py = p.posY + v.y * 10.0, pz = p.posZ + v.z * 10.0;
            if (mop != null && mop.hitVec != null) {
                px = mop.hitVec.x;
                py = mop.hitVec.y;
                pz = mop.hitVec.z;
                com.electrifiedded.thaumcraft4.client.fx.FocusFx.sparkle(world, px, py, pz, 0.3);
            }
            if (pointed != null) {
                px = pointed.posX;
                py = pointed.getEntityBoundingBox().minY + pointed.height / 2.0F;
                pz = pointed.posZ;
                com.electrifiedded.thaumcraft4.client.fx.FocusFx.sparkle(world, px, py, pz, 0.6);
            }
            com.electrifiedded.thaumcraft4.client.fx.FocusFx.shootLightning(world, p, px, py, pz);
        } else {
            TC4Sounds.at(world, p.posX, p.posY, p.posZ, "shock", 0.25F, 1.0F);
            boolean pvp = world.getMinecraftServer().isPVPEnabled();
            if (pointed instanceof EntityLivingBase && (!(pointed instanceof EntityPlayer) || pvp)) {
                ItemStack fs = wand.getFocusItem(stack);
                int cl = getUpgradeLevel(fs, chainlightning) * 2;
                pointed.attackEntityFrom(DamageSource.causePlayerDamage(p), (cl > 0 ? 6 : 4) + potency);
                if (cl > 0) {
                    cl += getUpgradeLevel(fs, FocusUpgradeType.enlarge) * 2;
                    EntityLivingBase center = (EntityLivingBase) pointed;
                    ArrayList<Integer> targets = new ArrayList<>();
                    targets.add(pointed.getEntityId());
                    while (cl > 0) {
                        cl--;
                        double d = Double.MAX_VALUE;
                        Entity closest = null;
                        for (Entity e : world.getEntitiesWithinAABB(EntityLivingBase.class, center.getEntityBoundingBox().grow(8.0))) {
                            if (e == p || targets.contains(e.getEntityId()) || e instanceof EntityPlayer && !pvp) continue;
                            double dd = e.getDistanceSq(center);
                            if (dd < d) {
                                closest = e;
                                d = dd;
                            }
                        }
                        if (closest != null) {
                            com.electrifiedded.thaumcraft4.network.MsgBlockZap.send(world, (float) center.posX, (float) (center.posY + center.height / 2),
                                    (float) center.posZ, (float) closest.posX, (float) (closest.posY + closest.height / 2), (float) closest.posZ);
                            targets.add(closest.getEntityId());
                            closest.attackEntityFrom(DamageSource.causePlayerDamage(p), 4 + potency);
                            center = (EntityLivingBase) closest;
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean canApplyUpgrade(ItemStack f, EntityPlayer player, FocusUpgradeType type, int rank) {
        return !type.equals(FocusUpgradeType.enlarge) || isUpgradedWith(f, chainlightning) || isUpgradedWith(f, earthshock);
    }

    @Override
    public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack s, int rank) {
        switch (rank) {
            case 1: case 2: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency};
            case 3: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, chainlightning, earthshock};
            case 4: case 5: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, FocusUpgradeType.enlarge};
            default: return null;
        }
    }
}
