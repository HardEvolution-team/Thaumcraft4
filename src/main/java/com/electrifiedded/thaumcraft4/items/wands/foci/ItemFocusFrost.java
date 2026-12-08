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

/** TC4 ItemFocusFrost: frost shard / scattershot / ice boulder. */
public class ItemFocusFrost extends ItemFocusBasic {
    private static final AspectList costBase = new AspectList().add(Aspect.WATER, 5).add(Aspect.FIRE, 2).add(Aspect.ENTROPY, 2);
    private static final AspectList costScatter = new AspectList().add(Aspect.WATER, 20).add(Aspect.FIRE, 2).add(Aspect.ENTROPY, 2).add(Aspect.AIR, 5);
    private static final AspectList costBoulder = new AspectList().add(Aspect.WATER, 20).add(Aspect.FIRE, 2).add(Aspect.ENTROPY, 2).add(Aspect.EARTH, 5);
    public static FocusUpgradeType scattershot = new FocusUpgradeType(11, new ResourceLocation("thaumcraft4", "textures/foci/scattershot.png"),
            "focus.upgrade.scattershot.name", "focus.upgrade.scattershot.text", new AspectList().add(Aspect.COLD, 1).add(Aspect.WEAPON, 1));
    public static FocusUpgradeType iceboulder = new FocusUpgradeType(12, new ResourceLocation("thaumcraft4", "textures/foci/iceboulder.png"),
            "focus.upgrade.iceboulder.name", "focus.upgrade.iceboulder.text", new AspectList().add(Aspect.COLD, 1).add(Aspect.CRYSTAL, 1));

    public ItemFocusFrost() { setCreativeTab(TC4Tab.TAB); }

    @Override public String getSortingHelper(ItemStack s) { return "BF" + super.getSortingHelper(s); }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:focus_frost"); }

    @Override
    public ItemStack onFocusRightClick(ItemStack itemstack, World world, EntityPlayer p, RayTraceResult mob) {
        ItemWandCasting wand = (ItemWandCasting) itemstack.getItem();
        if (!world.isRemote && wand.consumeAllVis(itemstack, p, getVisCost(itemstack), true, false)) {
            ItemStack fs = wand.getFocusItem(itemstack);
            int frosty = getUpgradeLevel(fs, FocusUpgradeType.alchemistsfrost);
            com.electrifiedded.thaumcraft4.entities.projectile.EntityFrostShard shard;
            if (isUpgradedWith(fs, scattershot)) {
                shard = null;
                for (int a = 0; a < 5 + wand.getFocusPotency(itemstack) * 2; a++) {
                    shard = new com.electrifiedded.thaumcraft4.entities.projectile.EntityFrostShard(world, p, 8.0F);
                    shard.setDamage(1.0F);
                    shard.fragile = true;
                    shard.setFrosty(frosty);
                    world.spawnEntity(shard);
                }
            } else if (isUpgradedWith(fs, iceboulder)) {
                shard = new com.electrifiedded.thaumcraft4.entities.projectile.EntityFrostShard(world, p, 1.0F);
                shard.setDamage(4 + wand.getFocusPotency(itemstack) * 2);
                shard.bounce = 0.8;
                shard.bounceLimit = 6;
                shard.setFrosty(frosty);
                world.spawnEntity(shard);
            } else {
                shard = new com.electrifiedded.thaumcraft4.entities.projectile.EntityFrostShard(world, p, 1.0F);
                shard.setDamage((float) (3.0 + wand.getFocusPotency(itemstack) * 1.5));
                shard.setFrosty(frosty);
                world.spawnEntity(shard);
            }
            if (shard != null) TC4Sounds.atEntity(shard, "ice", 0.4F, 1.0F + world.rand.nextFloat() * 0.1F);
        }
        p.swingArm(EnumHand.MAIN_HAND);
        return itemstack;
    }

    @Override public int getFocusColor(ItemStack s) { return 5204428; }

    @Override
    public AspectList getVisCost(ItemStack s) {
        return isUpgradedWith(s, scattershot) ? costScatter : (isUpgradedWith(s, iceboulder) ? costBoulder : costBase);
    }

    @Override
    public int getActivationCooldown(ItemStack f) {
        return getUpgradeLevel(f, scattershot) <= 0 && getUpgradeLevel(f, iceboulder) <= 0 ? 200 : 500;
    }

    @Override
    public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack s, int rank) {
        switch (rank) {
            case 1: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, FocusUpgradeType.alchemistsfrost};
            case 2: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency};
            case 3: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, scattershot, iceboulder, FocusUpgradeType.alchemistsfrost};
            case 4: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency};
            case 5: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, FocusUpgradeType.alchemistsfrost};
            default: return null;
        }
    }
}
