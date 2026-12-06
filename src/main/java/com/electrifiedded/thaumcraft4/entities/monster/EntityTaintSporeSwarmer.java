package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 EntityTaintSporeSwarmer: big spore on crusted taint; every 25 s near a player it releases a taint swarm. */
public class EntityTaintSporeSwarmer extends EntityTaintSpore {
    int spawnCounter = 500;

    public EntityTaintSporeSwarmer(World world) {
        super(world);
        setSporeSize(10);
    }

    @Override
    public void setSporeSize(int s) {
        dataManager.set(SIZE, (byte) s);
        setSize(1.0F, 1.0F);
        setPosition(posX, posY, posZ);
        experienceValue = s;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(75.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(1.0);
    }

    @Override
    public boolean attackEntityFrom(DamageSource src, float amount) {
        if (world.isRemote) sploosh(10);
        return super.attackEntityFrom(src, amount);
    }

    @Override
    protected void sporeOnUpdate() {
        pushOutOfBlocks(posX, posY, posZ);
        if (spawnCounter > 0) spawnCounter--;
        if (spawnCounter <= 0 && world.getNearestAttackablePlayer(this, 16.0, 16.0) != null) {
            spawnCounter = 500;
            swarmBurst(1);
        }
        if (world.isRemote && world.rand.nextInt(20) < (500 - spawnCounter) / 25) com.electrifiedded.thaumcraft4.util.MobFX.swarm(world, this);
        if (deathTime == 1) swarmBurst(1);
    }

    @Override public void onCollideWithPlayer(EntityPlayer p) {}

    protected void swarmBurst(int amt) {
        if (world.isRemote) return;
        TC4Sounds.atEntity(this, "gore", 1.0F, 0.9F + world.rand.nextFloat() * 0.1F);
        for (int a = 0; a < amt; a++) {
            EntityTaintSwarm swarm = new EntityTaintSwarm(world);
            swarm.setLocationAndAngles(posX, posY + 0.5, posZ, world.rand.nextFloat() * 360.0F, 0.0F);
            world.spawnEntity(swarm);
        }
        world.setEntityState(this, (byte) 6);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleStatusUpdate(byte id) {
        if (id == 6) {
            spawnCounter = 500;
            sploosh(25);
        } else {
            super.handleStatusUpdate(id);
        }
    }

    @Override public int getTalkInterval() { return 200; }
    @Override protected SoundEvent getAmbientSound() { return TC4Sounds.get("roots"); }

    @SideOnly(Side.CLIENT)
    @Override
    public int getBrightnessForRender() {
        BlockPos p = new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY + height * 0.66), MathHelper.floor(posZ));
        return world.isBlockLoaded(p) ? world.getCombinedLight(p, 0) : 0;
    }

    @Override
    public float getBrightness() {
        BlockPos p = new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY + height * 0.66), MathHelper.floor(posZ));
        return world.isBlockLoaded(p) ? world.getLightBrightness(p) : 0.0F;
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        for (int a = 0; a <= 1; a++) TaintMobs.drop(this, true);
    }
}
