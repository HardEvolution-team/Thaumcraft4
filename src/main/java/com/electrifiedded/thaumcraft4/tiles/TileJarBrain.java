package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;

import java.util.List;
import java.util.Random;

/** TC4 TileJarBrain (blockJar 1): pulls and eats XP orbs within 6 blocks (up to 2000 xp); the brain turns to look at the nearest player. */
public class TileJarBrain extends TileJar {
    private static final Random rand = new Random();
    public float field_40063_b, field_40061_d, field_40059_f, field_40066_q;
    public float rota, rotb;
    public int xp = 0;
    public int xpMax = 2000;
    public int eatDelay = 0;
    long lastsigh = System.currentTimeMillis() + 1500L;

    @Override public void readCustomNBT(NBTTagCompound t) { xp = t.getInteger("XP"); }
    @Override public void writeCustomNBT(NBTTagCompound t) { t.setInteger("XP", xp); }

    @Override
    public void updateEntity() {
        super.updateEntity();
        Entity entity = null;
        if (xp > xpMax) xp = xpMax;
        if (xp < xpMax) {
            entity = getClosestXPOrb();
            if (entity != null && eatDelay == 0) {
                double dx = (xCoord + 0.5 - entity.posX) / 7.0, dy = (yCoord + 0.5 - entity.posY) / 7.0, dz = (zCoord + 0.5 - entity.posZ) / 7.0;
                double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                double f = 1.0 - d;
                if (f > 0.0) {
                    f *= f;
                    entity.motionX += dx / d * f * 0.15;
                    entity.motionY += dy / d * f * 0.33;
                    entity.motionZ += dz / d * f * 0.15;
                }
            }
        }
        if (world.isRemote) {
            rotb = rota;
            if (entity == null) {
                entity = world.getClosestPlayer(xCoord + 0.5F, yCoord + 0.5F, zCoord + 0.5F, 6.0, false);
                if (entity != null && lastsigh < System.currentTimeMillis()) {
                    TC4Sounds.local(world, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, "brain", 0.15F, 0.8F + world.rand.nextFloat() * 0.4F);
                    lastsigh = System.currentTimeMillis() + 5000L + world.rand.nextInt(25000);
                }
            }
            if (entity != null) {
                double d = entity.posX - (xCoord + 0.5F), d1 = entity.posZ - (zCoord + 0.5F);
                field_40066_q = (float) Math.atan2(d1, d);
                field_40059_f += 0.1F;
                if (field_40059_f < 0.5F || rand.nextInt(40) == 0) {
                    float f3 = field_40061_d;
                    do field_40061_d += rand.nextInt(4) - rand.nextInt(4); while (f3 == field_40061_d);
                }
            } else field_40066_q += 0.01F;
            while (rota >= 3.141593F) rota -= 6.283185F;
            while (rota < -3.141593F) rota += 6.283185F;
            while (field_40066_q >= 3.141593F) field_40066_q -= 6.283185F;
            while (field_40066_q < -3.141593F) field_40066_q += 6.283185F;
            float f = field_40066_q - rota;
            while (f >= 3.141593F) f -= 6.283185F;
            while (f < -3.141593F) f += 6.283185F;
            rota += f * 0.04F;
        }
        if (eatDelay > 0) eatDelay--;
        else if (xp < xpMax) {
            List<EntityXPOrb> ents = world.getEntitiesWithinAABB(EntityXPOrb.class,
                    new AxisAlignedBB(xCoord - 0.1, yCoord - 0.1, zCoord - 0.1, xCoord + 1.1, yCoord + 1.1, zCoord + 1.1));
            if (!ents.isEmpty()) {
                for (EntityXPOrb eo : ents) {
                    xp += eo.getXpValue();
                    world.playSound(null, eo.posX, eo.posY, eo.posZ, SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.BLOCKS, 0.1F,
                            (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F + 1.0F);
                    eo.setDead();
                }
                sync();
            }
        }
    }

    public void sync() {
        markDirty();
        if (world != null && !world.isRemote) {
            net.minecraft.block.state.IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    public Entity getClosestXPOrb() {
        double cdist = Double.MAX_VALUE;
        Entity orb = null;
        for (EntityXPOrb eo : world.getEntitiesWithinAABB(EntityXPOrb.class, new AxisAlignedBB(pos).grow(6.0))) {
            double d = getDistanceTo(eo.posX, eo.posY, eo.posZ);
            if (d < cdist) { orb = eo; cdist = d; }
        }
        return orb;
    }

    public double getDistanceTo(double x, double y, double z) {
        double a = xCoord + 0.5 - x, b = yCoord + 0.5 - y, c = zCoord + 0.5 - z;
        return a * a + b * b + c * c;
    }
}
