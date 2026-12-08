package com.electrifiedded.thaumcraft4.client.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Client-only helpers for wand foci (kept out of the item classes so the dedicated server never loads them). */
@SideOnly(Side.CLIENT)
public final class FocusFx {
    private FocusFx() {}

    /** TC4 ItemFocusShock.shootLightning: thin bolt from the caster's wand hand to (xx,yy,zz). */
    public static void shootLightning(World world, EntityLivingBase caster, double xx, double yy, double zz) {
        double px = caster.posX, py = caster.posY, pz = caster.posZ;
        boolean self = caster == Minecraft.getMinecraft().player;
        if (!self) py = caster.getEntityBoundingBox().minY + caster.height / 2.0F + 0.25;
        px += -MathHelper.cos(caster.rotationYaw / 180.0F * 3.141593F) * 0.06F;
        py += -0.06F;
        pz += -MathHelper.sin(caster.rotationYaw / 180.0F * 3.141593F) * 0.06F;
        Vec3d look = caster.getLook(1.0F);
        px += look.x * 0.3;
        py += look.y * 0.3;
        pz += look.z * 0.3;
        FXLightningBolt bolt = new FXLightningBolt(world, px, py, pz, xx, yy, zz, world.rand.nextLong(), 6, 0.5F, 8);
        bolt.defaultFractal();
        bolt.setType(2);
        bolt.setWidth(0.125F);
        bolt.finalizeBolt();
    }

    /** Stand-in for proxy.sparkle (full particle pool: stage 14.3). */
    public static void sparkle(World w, double x, double y, double z, double spread) {
        for (int a = 0; a < 5; a++)
            w.spawnParticle(net.minecraft.util.EnumParticleTypes.FIREWORKS_SPARK,
                    x + (w.rand.nextFloat() - w.rand.nextFloat()) * spread, y + (w.rand.nextFloat() - w.rand.nextFloat()) * spread,
                    z + (w.rand.nextFloat() - w.rand.nextFloat()) * spread, 0, 0, 0);
    }
}
