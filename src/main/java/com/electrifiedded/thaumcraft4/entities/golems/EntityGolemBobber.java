package com.electrifiedded.thaumcraft4.entities.golems;

import io.netty.buffer.ByteBuf;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 EntityGolemBobber: visual fishing float of the fisher golem (TC4's unused bite timers dropped). */
public class EntityGolemBobber extends Entity implements IEntityAdditionalSpawnData {
    private boolean inBlock = false;
    public EntityGolemBase fisher = null;

    public EntityGolemBobber(World world) {
        super(world);
        setSize(0.25F, 0.25F);
        ignoreFrustumCheck = true;
    }

    public EntityGolemBobber(World world, EntityGolemBase golem, int x, int y, int z) {
        this(world);
        fisher = golem;
        double d1 = x + 0.5 - golem.posX, d3 = y + 1 - golem.posY, d5 = z + 0.5 - golem.posZ;
        double d7 = MathHelper.sqrt(d1 * d1 + d3 * d3 + d5 * d5);
        motionX = d1 * 0.1;
        motionY = d3 * 0.1 + MathHelper.sqrt(d7) * 0.08;
        motionZ = d5 * 0.1;
        setPosition(golem.posX, golem.posY, golem.posZ);
    }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeDouble(motionX);
        data.writeDouble(motionY);
        data.writeDouble(motionZ);
        data.writeInt(fisher != null ? fisher.getEntityId() : -1);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        motionX = data.readDouble();
        motionY = data.readDouble();
        motionZ = data.readDouble();
        int fid = data.readInt();
        Entity e = fid >= 0 ? world.getEntityByID(fid) : null;
        fisher = e instanceof EntityGolemBase ? (EntityGolemBase) e : null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double d) {
        double r = getEntityBoundingBox().getAverageEdgeLength() * 4.0 * 64.0;
        return d < r * r;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!world.isRemote) {
            if (fisher == null || !fisher.isEntityAlive()) {
                setDead();
                return;
            }
            if (rand.nextFloat() < 0.02F)
                ((WorldServer) world).spawnParticle(EnumParticleTypes.WATER_SPLASH, posX + rand.nextFloat() - rand.nextFloat(), posY + rand.nextFloat(),
                        posZ + rand.nextFloat() - rand.nextFloat(), 2 + rand.nextInt(2), 0.1, 0.0, 0.1, 0.0);
        }
        if (ticksExisted > 4000) {
            setDead();
            return;
        }
        if (inBlock) {
            inBlock = false;
            motionX *= rand.nextFloat() * 0.2F;
            motionY *= rand.nextFloat() * 0.2F;
            motionZ *= rand.nextFloat() * 0.2F;
        }
        RayTraceResult mop = world.rayTraceBlocks(new Vec3d(posX, posY, posZ), new Vec3d(posX + motionX, posY + motionY, posZ + motionZ));
        if (mop != null && mop.typeOfHit == RayTraceResult.Type.BLOCK) {
            inBlock = true;
            if (world.getBlockState(mop.getBlockPos()).getMaterial() != Material.WATER) setDead();
        }
        if (inBlock) return;
        move(MoverType.SELF, motionX, motionY, motionZ);
        float f5 = MathHelper.sqrt(motionX * motionX + motionZ * motionZ);
        rotationYaw = (float) (Math.atan2(motionX, motionZ) * 180.0 / Math.PI);
        rotationPitch = (float) (Math.atan2(motionY, f5) * 180.0 / Math.PI);
        while (rotationPitch - prevRotationPitch < -180.0F) prevRotationPitch -= 360.0F;
        while (rotationPitch - prevRotationPitch >= 180.0F) prevRotationPitch += 360.0F;
        while (rotationYaw - prevRotationYaw < -180.0F) prevRotationYaw -= 360.0F;
        while (rotationYaw - prevRotationYaw >= 180.0F) prevRotationYaw += 360.0F;
        rotationPitch = prevRotationPitch + (rotationPitch - prevRotationPitch) * 0.2F;
        rotationYaw = prevRotationYaw + (rotationYaw - prevRotationYaw) * 0.2F;
        float f6 = onGround || collidedHorizontally ? 0.5F : 0.92F;
        AxisAlignedBB bb = getEntityBoundingBox();
        double d10 = 0.0;
        for (int j = 0; j < 5; j++) {
            double y0 = bb.minY + (bb.maxY - bb.minY) * j / 5, y1 = bb.minY + (bb.maxY - bb.minY) * (j + 1) / 5;
            if (world.isMaterialInBB(new AxisAlignedBB(bb.minX, y0, bb.minZ, bb.maxX, y1, bb.maxZ), Material.WATER)) d10 += 0.2;
        }
        motionY += 0.04F * (d10 * 2.0 - 1.0);
        if (d10 > 0.0) {
            f6 *= 0.9F;
            motionY *= 0.8;
        }
        motionX *= f6;
        motionY *= f6;
        motionZ *= f6;
        setPosition(posX, posY, posZ);
    }

    @Override protected void entityInit() {}
    @Override protected void readEntityFromNBT(NBTTagCompound nbt) {}
    @Override protected void writeEntityToNBT(NBTTagCompound nbt) {}
    @Override public boolean writeToNBTOptional(NBTTagCompound nbt) { return false; }
}
