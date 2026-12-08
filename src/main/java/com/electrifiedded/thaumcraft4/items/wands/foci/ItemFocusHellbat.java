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

/** TC4 ItemFocusHellbat: summons fire bats at the pointed target. */
public class ItemFocusHellbat extends ItemFocusBasic {
    public IIcon iconOrnament;
    private static final AspectList costBase = new AspectList().add(Aspect.FIRE, 200).add(Aspect.ENTROPY, 100).add(Aspect.AIR, 100);
    private static final AspectList costBomb = new AspectList().add(Aspect.FIRE, 100).add(Aspect.ENTROPY, 200).add(Aspect.AIR, 100);
    private static final AspectList costDevil = new AspectList().add(Aspect.FIRE, 100).add(Aspect.ENTROPY, 100).add(Aspect.AIR, 100).add(Aspect.EARTH, 100);
    public static FocusUpgradeType batbombs = new FocusUpgradeType(13, new ResourceLocation("thaumcraft4", "textures/foci/batbombs.png"),
            "focus.upgrade.batbombs.name", "focus.upgrade.batbombs.text", new AspectList().add(Aspect.ENERGY, 1).add(Aspect.TRAP, 1));
    public static FocusUpgradeType devilbats = new FocusUpgradeType(14, new ResourceLocation("thaumcraft4", "textures/foci/devilbats.png"),
            "focus.upgrade.devilbats.name", "focus.upgrade.devilbats.text", new AspectList().add(Aspect.ARMOR, 1));
    public static FocusUpgradeType vampirebats = new FocusUpgradeType(19, new ResourceLocation("thaumcraft4", "textures/foci/vampirebats.png"),
            "focus.upgrade.vampirebats.name", "focus.upgrade.vampirebats.text", new AspectList().add(Aspect.HUNGER, 1).add(Aspect.LIFE, 1));

    public ItemFocusHellbat() { setCreativeTab(TC4Tab.TAB); }

    @Override public String getSortingHelper(ItemStack s) { return "HH" + super.getSortingHelper(s); }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:focus_hellbat");
        iconOrnament = ir.registerIcon("thaumcraft4:focus_hellbat_orn");
    }

    @Override @SideOnly(Side.CLIENT) public IIcon getOrnament(ItemStack s) { return iconOrnament; }

    @Override
    public ItemStack onFocusRightClick(ItemStack itemstack, World world, EntityPlayer player, RayTraceResult mop) {
        ItemWandCasting wand = (ItemWandCasting) itemstack.getItem();
        Entity pointed = com.electrifiedded.thaumcraft4.items.ItemThaumometer.getPointedEntity(player.world, player, 0.0, 32.0, 1.1F, false);
        if (!(pointed instanceof com.electrifiedded.thaumcraft4.entities.monster.EntityFireBat) && pointed instanceof EntityLivingBase) {
            if (!world.isRemote) {
                if (pointed instanceof EntityPlayer && !world.getMinecraftServer().isPVPEnabled()) return itemstack;
                double px = player.posX, py = player.getEntityBoundingBox().minY + player.height / 2.0F + 0.25, pz = player.posZ;
                px -= Math.cos(player.rotationYaw / 180.0F * 3.141593F) * 0.16F;
                py -= 0.05;
                pz -= Math.sin(player.rotationYaw / 180.0F * 3.141593F) * 0.16F;
                Vec3d look = player.getLook(1.0F);
                px += look.x * 0.5;
                py += look.y * 0.5;
                pz += look.z * 0.5;
                com.electrifiedded.thaumcraft4.entities.monster.EntityFireBat firebat = new com.electrifiedded.thaumcraft4.entities.monster.EntityFireBat(world);
                firebat.setLocationAndAngles(px, py + firebat.height, pz, player.rotationYaw, 0.0F);
                firebat.setAttackTarget((EntityLivingBase) pointed);
                firebat.damBonus = wand.getFocusPotency(itemstack);
                firebat.setIsSummoned(true);
                firebat.setIsBatHanging(false);
                ItemStack fs = wand.getFocusItem(itemstack);
                if (isUpgradedWith(fs, devilbats)) firebat.setIsDevil(true);
                if (isUpgradedWith(fs, batbombs)) firebat.setIsExplosive(true);
                if (isUpgradedWith(fs, vampirebats)) {
                    firebat.owner = player;
                    firebat.setIsVampire(true);
                }
                if (wand.consumeAllVis(itemstack, player, getVisCost(itemstack), true, false) && world.spawnEntity(firebat)) {
                    world.playEvent(2004, new net.minecraft.util.math.BlockPos(px, py, pz), 0);
                    TC4Sounds.atEntity(firebat, "ice", 0.2F, 0.95F + world.rand.nextFloat() * 0.1F);
                } else {
                    TC4Sounds.atEntity(player, "wandfail", 0.1F, 0.8F + world.rand.nextFloat() * 0.1F);
                }
            }
            player.swingArm(EnumHand.MAIN_HAND);
        }
        return itemstack;
    }

    @Override public int getFocusColor(ItemStack s) { return 14431746; }

    @Override
    public AspectList getVisCost(ItemStack s) {
        return isUpgradedWith(s, batbombs) ? costBomb : (isUpgradedWith(s, devilbats) ? costDevil : costBase);
    }

    @Override public int getActivationCooldown(ItemStack f) { return 1000; }

    @Override
    public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack s, int rank) {
        switch (rank) {
            case 1: case 2: case 4: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency};
            case 3: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, batbombs, devilbats};
            case 5: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, vampirebats};
            default: return null;
        }
    }

    @Override
    public boolean canApplyUpgrade(ItemStack f, EntityPlayer player, FocusUpgradeType type, int rank) {
        return !type.equals(vampirebats) || com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper.isResearchComplete(player, "VAMPBAT");
    }
}
