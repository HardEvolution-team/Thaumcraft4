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

/** TC4 ItemFocusFire: flame stream (embers) / fireball / fire beam. */
public class ItemFocusFire extends ItemFocusBasic {
    private static final AspectList costBase = new AspectList().add(Aspect.FIRE, 10);
    private static final AspectList costBeam = new AspectList().add(Aspect.FIRE, 10).add(Aspect.ORDER, 3);
    private static final AspectList costBall = new AspectList().add(Aspect.FIRE, 66).add(Aspect.ENTROPY, 33);
    long soundDelay = 0L;
    public static FocusUpgradeType fireball = new FocusUpgradeType(9, new ResourceLocation("thaumcraft4", "textures/foci/fireball.png"),
            "focus.upgrade.fireball.name", "focus.upgrade.fireball.text", new AspectList().add(Aspect.DARKNESS, 1));
    public static FocusUpgradeType firebeam = new FocusUpgradeType(10, new ResourceLocation("thaumcraft4", "textures/foci/firebeam.png"),
            "focus.upgrade.firebeam.name", "focus.upgrade.firebeam.text", new AspectList().add(Aspect.ENERGY, 1).add(Aspect.AIR, 1));

    public ItemFocusFire() { setCreativeTab(TC4Tab.TAB); }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:focus_fire"); }

    @Override public String getSortingHelper(ItemStack s) { return "AF" + super.getSortingHelper(s); }
    @Override public int getFocusColor(ItemStack s) { return 15028484; }

    @Override
    public AspectList getVisCost(ItemStack s) {
        return isUpgradedWith(s, firebeam) ? costBeam : (isUpgradedWith(s, fireball) ? costBall : costBase);
    }

    @Override public int getActivationCooldown(ItemStack s) { return isUpgradedWith(s, fireball) ? 1000 : 0; }
    @Override public boolean isVisCostPerTick(ItemStack s) { return true; }

    @Override
    public WandFocusAnimation getAnimation(ItemStack s) { return isUpgradedWith(s, fireball) ? WandFocusAnimation.WAVE : WandFocusAnimation.CHARGE; }

    @Override
    public ItemStack onFocusRightClick(ItemStack itemstack, World world, EntityPlayer p, RayTraceResult mop) {
        ItemWandCasting wand = (ItemWandCasting) itemstack.getItem();
        if (isUpgradedWith(wand.getFocusItem(itemstack), fireball)) {
            if (wand.consumeAllVis(itemstack, p, getVisCost(itemstack), !p.world.isRemote, false)) {
                if (!world.isRemote) {
                    com.electrifiedded.thaumcraft4.entities.projectile.EntityExplosiveOrb orb = new com.electrifiedded.thaumcraft4.entities.projectile.EntityExplosiveOrb(world, p);
                    orb.strength = orb.strength + wand.getFocusPotency(itemstack) * 0.4F;
                    orb.onFire = isUpgradedWith(wand.getFocusItem(itemstack), FocusUpgradeType.alchemistsfire);
                    world.spawnEntity(orb);
                    world.playEvent(null, 1018, p.getPosition(), 0);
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
    public void onUsingFocusTick(ItemStack itemstack, EntityPlayer p, int count) {
        ItemWandCasting wand = (ItemWandCasting) itemstack.getItem();
        if (!wand.consumeAllVis(itemstack, p, getVisCost(itemstack), false, false)) {
            p.stopActiveHand();
            return;
        }
        if (!p.world.isRemote && soundDelay < System.currentTimeMillis()) {
            TC4Sounds.atEntity(p, "fireloop", 0.33F, 2.0F);
            soundDelay = System.currentTimeMillis() + 500L;
        }
        if (!p.world.isRemote && wand.consumeAllVis(itemstack, p, getVisCost(itemstack), true, false)) {
            ItemStack fs = wand.getFocusItem(itemstack);
            boolean beam = isUpgradedWith(fs, firebeam);
            float scatter = beam ? 0.25F : 15.0F;
            for (int a = 0; a < 2 + wand.getFocusPotency(itemstack); a++) {
                com.electrifiedded.thaumcraft4.entities.projectile.EntityEmber orb = new com.electrifiedded.thaumcraft4.entities.projectile.EntityEmber(p.world, p, scatter);
                orb.damage = 2 + wand.getFocusPotency(itemstack);
                if (beam) {
                    orb.damage += 0.5F;
                    orb.damage *= 1.5F;
                    orb.duration = 30;
                }
                orb.firey = getUpgradeLevel(fs, FocusUpgradeType.alchemistsfire);
                orb.posX += orb.motionX;
                orb.posY += orb.motionY;
                orb.posZ += orb.motionZ;
                p.world.spawnEntity(orb);
            }
        }
    }

    @Override
    public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack s, int rank) {
        switch (rank) {
            case 1: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency};
            case 2: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, FocusUpgradeType.alchemistsfire};
            case 3: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, fireball, firebeam};
            case 4: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, FocusUpgradeType.alchemistsfire};
            case 5: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency};
            default: return null;
        }
    }

    @Override
    public boolean canApplyUpgrade(ItemStack f, EntityPlayer player, FocusUpgradeType type, int rank) {
        return !type.equals(FocusUpgradeType.alchemistsfire) || !isUpgradedWith(f, fireball) || !isUpgradedWith(f, FocusUpgradeType.alchemistsfire);
    }
}
