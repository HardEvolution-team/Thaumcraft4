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

/** TC4 ItemFocusPech: pech blast (nightshade = all six primals, poison). */
public class ItemFocusPech extends ItemFocusBasic {
    IIcon depthIcon = null;
    private static final AspectList cost = new AspectList().add(Aspect.EARTH, 10).add(Aspect.ENTROPY, 10).add(Aspect.WATER, 10);
    private static final AspectList costAll = new AspectList().add(Aspect.AIR, 10).add(Aspect.FIRE, 10).add(Aspect.EARTH, 10)
            .add(Aspect.ORDER, 10).add(Aspect.ENTROPY, 10).add(Aspect.WATER, 10);
    public static FocusUpgradeType nightshade = new FocusUpgradeType(15, new ResourceLocation("thaumcraft4", "textures/foci/nightshade.png"),
            "focus.upgrade.nightshade.name", "focus.upgrade.nightshade.text", new AspectList().add(Aspect.LIFE, 1).add(Aspect.POISON, 1).add(Aspect.MAGIC, 1));

    public ItemFocusPech() { setCreativeTab(TC4Tab.TAB); }

    @Override public String getSortingHelper(ItemStack s) { return "PP" + super.getSortingHelper(s); }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:focus_pech");
        depthIcon = ir.registerIcon("thaumcraft4:focus_pech_depth");
    }

    @Override @SideOnly(Side.CLIENT) public IIcon getFocusDepthLayerIcon(ItemStack s) { return depthIcon; }
    @Override public int getActivationCooldown(ItemStack f) { return 250; }

    @Override
    public ItemStack onFocusRightClick(ItemStack itemstack, World world, EntityPlayer p, RayTraceResult mob) {
        ItemWandCasting wand = (ItemWandCasting) itemstack.getItem();
        if (!world.isRemote && wand.consumeAllVis(itemstack, p, getVisCost(itemstack), true, false)) {
            com.electrifiedded.thaumcraft4.entities.projectile.EntityPechBlast blast = new com.electrifiedded.thaumcraft4.entities.projectile.EntityPechBlast(
                    world, p, wand.getFocusPotency(itemstack), wand.getFocusExtend(itemstack), isUpgradedWith(wand.getFocusItem(itemstack), nightshade));
            world.spawnEntity(blast);
            TC4Sounds.atEntity(blast, "ice", 0.4F, 1.0F + world.rand.nextFloat() * 0.1F);
        }
        p.swingArm(EnumHand.MAIN_HAND);
        return itemstack;
    }

    @Override public int getFocusColor(ItemStack s) { return 2267460; }
    @Override public AspectList getVisCost(ItemStack s) { return isUpgradedWith(s, nightshade) ? costAll : cost; }

    @Override
    public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack s, int rank) {
        switch (rank) {
            case 1: case 3: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency};
            case 2: case 4: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, FocusUpgradeType.extend};
            case 5: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, nightshade};
            default: return null;
        }
    }
}
