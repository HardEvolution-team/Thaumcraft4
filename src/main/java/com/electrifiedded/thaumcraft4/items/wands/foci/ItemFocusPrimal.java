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

/** TC4 ItemFocusPrimal: primal orb (random cost of all six primals). */
public class ItemFocusPrimal extends ItemFocusBasic {
    IIcon depthIcon = null;
    public static FocusUpgradeType seeker = new FocusUpgradeType(16, new ResourceLocation("thaumcraft4", "textures/foci/seeker.png"),
            "focus.upgrade.seeker.name", "focus.upgrade.seeker.text", new AspectList().add(Aspect.SENSES, 1).add(Aspect.MIND, 1));

    public ItemFocusPrimal() { setCreativeTab(TC4Tab.TAB); }

    @Override public String getSortingHelper(ItemStack s) { return "FP" + super.getSortingHelper(s); }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:focus_primal");
        depthIcon = ir.registerIcon("thaumcraft4:focus_primal_depth");
    }

    @Override @SideOnly(Side.CLIENT) public IIcon getFocusDepthLayerIcon(ItemStack s) { return depthIcon; }
    @Override public int getActivationCooldown(ItemStack f) { return 500; }

    @Override
    public ItemStack onFocusRightClick(ItemStack itemstack, World world, EntityPlayer p, RayTraceResult mob) {
        ItemWandCasting wand = (ItemWandCasting) itemstack.getItem();
        if (!world.isRemote && wand.consumeAllVis(itemstack, p, getVisCost(itemstack), true, false)) {
            com.electrifiedded.thaumcraft4.entities.projectile.EntityPrimalOrb shard = new com.electrifiedded.thaumcraft4.entities.projectile.EntityPrimalOrb(
                    world, p, isUpgradedWith(wand.getFocusItem(itemstack), seeker));
            world.spawnEntity(shard);
            TC4Sounds.atEntity(shard, "ice", 0.3F, 0.8F + world.rand.nextFloat() * 0.1F);
        }
        p.swingArm(EnumHand.MAIN_HAND);
        return itemstack;
    }

    @Override public int getFocusColor(ItemStack s) { return 10854849; }

    @Override
    public AspectList getVisCost(ItemStack s) {
        java.util.Random rand = new java.util.Random(System.currentTimeMillis() / 200L);
        return new AspectList().add(Aspect.WATER, 50 + rand.nextInt(5) * 50).add(Aspect.AIR, 50 + rand.nextInt(5) * 50)
                .add(Aspect.EARTH, 50 + rand.nextInt(5) * 50).add(Aspect.FIRE, 50 + rand.nextInt(5) * 50)
                .add(Aspect.ORDER, 50 + rand.nextInt(5) * 50).add(Aspect.ENTROPY, 50 + rand.nextInt(5) * 50);
    }

    @Override
    public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack s, int rank) {
        if (rank < 1 || rank > 5) return null;
        return rank == 3 ? new FocusUpgradeType[]{FocusUpgradeType.frugal, seeker} : new FocusUpgradeType[]{FocusUpgradeType.frugal};
    }
}
