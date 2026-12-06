package com.electrifiedded.thaumcraft4.potions;

import com.electrifiedded.archaiclib.legacy.item.LegacySheetPotion;
import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.api.damagesource.DamageSourceThaumcraft;
import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.function.Supplier;

/** The 9 TC4 potions (registry names thaumcraft4:&lt;1.7 name&gt;), icons from the original misc/potions.png. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class TC4Potions {
    static final ResourceLocation SHEET = new ResourceLocation(Reference.MOD_ID, "textures/misc/potions.png");

    public static Potion FLUX_TAINT, VIS_EXHAUST, INF_VIS_EXHAUST, UNNATURAL_HUNGER, WARP_WARD, DEATH_GAZE, BLURRED_VISION, SUN_SCORNED, THAUMARHIA;
    /** Flux Goo block, set when the fluid blocks exist (stage 3.6); Thaumarhia does nothing until then */
    public static Supplier<Block> fluxGoo = () -> null;

    private TC4Potions() {}

    private static class P extends LegacySheetPotion {
        P(String name, boolean bad, int color, int ix, int iy) {
            super(bad, color, SHEET, ix, iy);
            setPotionName("potion." + name);
            setRegistryName(Reference.MOD_ID, name);
            setEffectiveness(0.25);
        }
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<Potion> e) {
        FLUX_TAINT = new P("fluxtaint", true, 6697847, 3, 1) {
            @Override public void performEffect(EntityLivingBase t, int amp) {
                if (t instanceof ITaintedMob) t.heal(1.0F);
                else if (!t.isEntityUndead() && (!(t instanceof EntityPlayer) || t.getMaxHealth() > 1.0F))
                    t.attackEntityFrom(DamageSourceThaumcraft.taint, 1.0F);
            }
            @Override public boolean isReady(int duration, int amp) { int k = 40 >> amp; return k <= 0 || duration % k == 0; }
        };
        VIS_EXHAUST = new P("visexhaust", true, 6702199, 5, 1);
        INF_VIS_EXHAUST = new P("infvisexhaust", true, 6706551, 6, 1) {
            @Override public void performEffect(EntityLivingBase t, int amp) {
                for (EntityLivingBase o : t.world.getEntitiesWithinAABB(EntityLivingBase.class, t.getEntityBoundingBox().grow(4.0))) {
                    if (o.isPotionActive(INF_VIS_EXHAUST)) continue;
                    if (amp > 0) o.addPotionEffect(new PotionEffect(INF_VIS_EXHAUST, 6000, amp - 1, false, true));
                    else o.addPotionEffect(new PotionEffect(VIS_EXHAUST, 6000, 0, false, true));
                }
            }
            @Override public boolean isReady(int duration, int amp) { return duration % 40 == 0; }
        };
        UNNATURAL_HUNGER = new P("unhunger", true, 4482611, 7, 1) {
            @Override public void performEffect(EntityLivingBase t, int amp) {
                if (!t.world.isRemote && t instanceof EntityPlayer) ((EntityPlayer) t).addExhaustion(0.025F * (amp + 1));
            }
            @Override public boolean isReady(int duration, int amp) { return true; }
        };
        WARP_WARD = new P("warpward", false, 14742263, 3, 2);
        DEATH_GAZE = new P("deathgaze", true, 6702131, 4, 2);
        BLURRED_VISION = new P("blurred", true, 8421504, 5, 2);
        SUN_SCORNED = new P("sunscorned", true, 16308330, 6, 2) {
            @Override public void performEffect(EntityLivingBase t, int amp) {
                if (t.world.isRemote) return;
                float f = t.getBrightness();
                if (f > 0.5F && t.world.rand.nextFloat() * 30.0F < (f - 0.4F) * 2.0F && t.world.canSeeSky(new BlockPos(t))) t.setFire(4);
                else if (f < 0.25F && t.world.rand.nextFloat() > f * 2.0F) t.heal(1.0F);
            }
            @Override public boolean isReady(int duration, int amp) { return duration % 40 == 0; }
        };
        THAUMARHIA = new P("thaumarhia", true, 6702199, 7, 2) {
            @Override public void performEffect(EntityLivingBase t, int amp) {
                Block goo = fluxGoo.get();
                if (goo == null || t.world.isRemote || t.world.rand.nextInt(15) != 0) return;
                BlockPos p = new BlockPos(t);
                if (t.world.isAirBlock(p)) t.world.setBlockState(p, goo.getDefaultState());
            }
            @Override public boolean isReady(int duration, int amp) { return duration % 20 == 0; }
        };
        e.getRegistry().registerAll(FLUX_TAINT, VIS_EXHAUST, INF_VIS_EXHAUST, UNNATURAL_HUNGER, WARP_WARD, DEATH_GAZE,
                BLURRED_VISION, SUN_SCORNED, THAUMARHIA);
    }
}
