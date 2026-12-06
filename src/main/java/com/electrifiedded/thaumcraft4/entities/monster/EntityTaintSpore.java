package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/** TC4 EntityTaintSpore: sac on a spore-stalk fibre (taint fibres meta 4); grows, bursts into tainted crawlers when touched. */
public class EntityTaintSpore extends EntityMob implements ITaintedMob, IEntityAdditionalSpawnData {
    protected static final DataParameter<Byte> SIZE = EntityDataManager.createKey(EntityTaintSpore.class, DataSerializers.BYTE);
    protected int growth = 0;
    public float displaySize = 0.0F;

    public EntityTaintSpore(World world) {
        super(world);
        setSporeSize(2);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(SIZE, (byte) 1);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setInteger("Size", getSporeSize() - 1);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        setSporeSize(nbt.getInteger("Size") + 1);
    }

    public void setSporeSize(int s) {
        dataManager.set(SIZE, (byte) s);
        float size = Math.max(0.15F * s, 0.5F);
        setSize(size, size);
        setPosition(posX, posY, posZ);
        experienceValue = s;
    }

    public int getSporeSize() { return dataManager.get(SIZE); }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(1.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(1.0);
    }

    @Override public boolean canBeCollidedWith() { return true; }
    @Override public boolean canBePushed() { return false; }

    protected boolean onStalk() {
        BlockPos p = new BlockPos(MathHelper.floor(posX), MathHelper.floor(getEntityBoundingBox().minY) - 1, MathHelper.floor(posZ));
        IBlockState s = world.getBlockState(p);
        return s.getBlock() == ConfigBlocks.blockTaintFibres && LegacyMetaBlock.meta(s) == 4;
    }

    @Override
    public void move(MoverType type, double x, double y, double z) {
        if (!onStalk()) super.move(type, 0.0, Math.min(0.0, y), 0.0);
    }

    @Override protected void updateAITasks() {}
    @Override public boolean isInRangeToRenderDist(double d) { return d < 4096.0; }
    @SideOnly(Side.CLIENT) @Override public int getBrightnessForRender() { return 15728880; }
    @Override public float getBrightness() { return 1.0F; }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!world.isRemote && ticksExisted % 20 == 0 && world.getBiome(new BlockPos(this)) != TC4Biomes.biomeTaint)
            damageEntity(DamageSource.STARVE, 1.0F);
        sporeOnUpdate();
    }

    protected void sporeOnUpdate() {
        if (getSporeSize() < 10 && growth++ == 1200) {
            setSporeSize(getSporeSize() + 1);
            growth = 0;
        }
        if (world.isRemote) {
            if (displaySize < getSporeSize()) displaySize += 0.02F;
            if (world.rand.nextInt(10) < getSporeSize() / 3) MobFX.swarm(world, this);
        }
        if (!onStalk() || deathTime > 0) spiderBurst();
    }

    @Override public void onCollideWithPlayer(EntityPlayer p) { spiderBurst(); }

    protected void spiderBurst() {
        if (!world.isRemote) {
            TC4Sounds.atEntity(this, "gore", 1.0F, 0.9F + world.rand.nextFloat() * 0.1F);
            int q = getSporeSize() / 3 + world.rand.nextInt(getSporeSize() / 2 + 1);
            for (int a = 0; a < q; a++) {
                EntityTaintSpider s = new EntityTaintSpider(world);
                s.setLocationAndAngles(posX + world.rand.nextFloat() - world.rand.nextFloat(), posY + world.rand.nextFloat(),
                        posZ + world.rand.nextFloat() - world.rand.nextFloat(), world.rand.nextFloat() * 360.0F, 0.0F);
                world.spawnEntity(s);
            }
            if (onStalk()) {
                BlockPos p = new BlockPos(MathHelper.floor(posX), MathHelper.floor(getEntityBoundingBox().minY) - 1, MathHelper.floor(posZ));
                world.setBlockState(p, LegacyMetaBlock.state(ConfigBlocks.blockTaintFibres, 3), 3);
            }
            setDead();
        } else {
            sploosh(50);
        }
    }

    protected void sploosh(int amt) {
        for (int a = 0; a < amt; a++) MobFX.sploosh(this);
    }

    @Override public void writeSpawnData(ByteBuf data) { data.writeFloat(getSporeSize()); }

    @Override
    public void readSpawnData(ByteBuf data) {
        try {
            displaySize = data.readFloat();
        } catch (Exception ignored) {
        }
    }

    @Override protected float getSoundVolume() { return 0.1F; }
    @Override public int getTalkInterval() { return 200; }
    @Override protected SoundEvent getAmbientSound() { return TC4Sounds.get("swarm"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return TC4Sounds.get("gore"); }
    @Override protected SoundEvent getDeathSound() { return TC4Sounds.get("gore"); }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) { TaintMobs.drop(this, true); }
}
