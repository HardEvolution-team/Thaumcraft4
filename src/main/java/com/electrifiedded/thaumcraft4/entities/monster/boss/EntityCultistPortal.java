package com.electrifiedded.thaumcraft4.entities.monster.boss;

import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.EntitySpecialItem;
import com.electrifiedded.thaumcraft4.entities.monster.EntityCultist;
import com.electrifiedded.thaumcraft4.entities.monster.EntityCultistCleric;
import com.electrifiedded.thaumcraft4.entities.monster.EntityCultistKnight;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.archaiclib.legacy.world.LegacyWorld;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.World;

import java.util.List;

/**
 * TC4 EntityCultistPortal: the crimson portal of the cultist boss room. It spawns waves of knights/clerics (faster the more
 * cultists are alive), then a Crimson Praetor at stage 12; destroy it before it overwhelms you.
 */
public class EntityCultistPortal extends EntityMob {
    int stage = 0;
    int stagecounter = 200;
    public int pulse = 0;
    private final BossInfoServer bossInfo = new BossInfoServer(getDisplayName(), BossInfo.Color.RED, BossInfo.Overlay.PROGRESS);

    public EntityCultistPortal(World world) {
        super(world);
        isImmuneToFire = true;
        experienceValue = 30;
        setSize(1.5F, 3.0F);
    }

    @Override public int getTotalArmorValue() { return 5; }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) { super.writeEntityToNBT(nbt); nbt.setInteger("stage", stage); }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) { super.readEntityFromNBT(nbt); stage = nbt.getInteger("stage"); }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(500.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(0.0);
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0);
    }

    @Override public void addTrackingPlayer(EntityPlayerMP p) { super.addTrackingPlayer(p); bossInfo.addPlayer(p); }
    @Override public void removeTrackingPlayer(EntityPlayerMP p) { super.removeTrackingPlayer(p); bossInfo.removePlayer(p); }
    @Override public boolean canBeCollidedWith() { return true; }
    @Override public boolean canBePushed() { return false; }
    @Override public void move(MoverType type, double x, double y, double z) {}
    @Override protected void updateAITasks() {}
    @Override public boolean isInRangeToRenderDist(double d) { return d < 4096.0; }
    @Override public int getBrightnessForRender() { return 15728880; }
    @Override public float getBrightness() { return 1.0F; }
    @Override protected float getSoundVolume() { return 0.75F; }
    @Override public int getTalkInterval() { return 540; }
    @Override protected SoundEvent getAmbientSound() { return TC4Sounds.get("monolith"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return TC4Sounds.get("zap"); }
    @Override protected SoundEvent getDeathSound() { return TC4Sounds.get("shock"); }
    @Override public void fall(float distance, float damageMultiplier) {}
    @Override public boolean isPotionApplicable(PotionEffect p) { return false; }
    @Override public void addPotionEffect(PotionEffect p) {}
    @Override protected boolean canDespawn() { return false; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        EntitySpecialItem pearl = new EntitySpecialItem(world, posX, posY + height / 2.0F, posZ, new ItemStack(ConfigItems.itemEldritchObject, 1, 3));
        pearl.setPickupDelay(10);
        pearl.motionY = 0.1F;
        pearl.motionX = pearl.motionZ = 0.0;
        world.spawnEntity(pearl);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!world.isRemote) {
            if (stagecounter <= 0) {
                if (world.getClosestPlayerToEntity(this, 48.0) != null) {
                    world.setEntityState(this, (byte) 16);
                    if (stage <= 4) { stagecounter = 15 + rand.nextInt(10 - stage) - stage; spawnMinions(); }
                    else if (stage == 12) { stagecounter = 50 + getTiming() * 2 + rand.nextInt(50); spawnBoss(); }
                    else { int t = getTiming(); stagecounter = t + rand.nextInt(5 + t / 3); spawnMinions(); }
                    stage++;
                } else stagecounter = 30 + rand.nextInt(30);
            } else {
                stagecounter--;
                // TC4 also raised four banner blocks at stage 0 (tile banner = stage 9.3); the loot crates stay
                if (stagecounter > 20 && stagecounter < 150 && stage == 0 && stagecounter % 13 == 0) {
                    int ax = (int) posX + rand.nextInt(5) - rand.nextInt(5), b = (int) posZ + rand.nextInt(5) - rand.nextInt(5);
                    if (ax != (int) posX && b != (int) posZ && world.isAirBlock(new BlockPos(ax, (int) posY, b))) {
                        world.setEntityState(this, (byte) 16);
                        float rr = world.rand.nextFloat();
                        LegacyWorld.setBlock(world, ax, (int) posY, b, ConfigBlocks.blockLootCrate, rr < 0.05F ? 2 : rr < 0.2F ? 1 : 0, 3);
                        TC4Sounds.atEntity(this, "wandfail", 1.0F, 1.0F);
                    }
                }
            }
            if (stage < 12) heal(1.0F);
            bossInfo.setPercent(getHealth() / getMaxHealth());
        }
        if (pulse > 0) pulse--;
    }

    int getTiming() {
        List<EntityCultist> l = world.getEntitiesWithinAABB(EntityCultist.class, new AxisAlignedBB(posX - 32, posY - 32, posZ - 32, posX + 32, posY + 32, posZ + 32));
        return l.size() * 20;
    }

    void spawnMinions() {
        EntityCultist cultist = rand.nextFloat() > 0.33 ? new EntityCultistKnight(world) : new EntityCultistCleric(world);
        cultist.setPosition(posX + rand.nextFloat() - rand.nextFloat(), posY + 0.25, posZ + rand.nextFloat() - rand.nextFloat());
        cultist.onInitialSpawn(world.getDifficultyForLocation(getPosition()), null);
        cultist.spawnExplosionParticle();
        cultist.setHomePosAndDistance(new BlockPos((int) posX, (int) posY, (int) posZ), 32);
        world.spawnEntity(cultist);
        TC4Sounds.atEntity(cultist, "wandfail", 1.0F, 1.0F);
        if (stage > 12) attackEntityFrom(DamageSource.OUT_OF_WORLD, 5 + rand.nextInt(5));
    }

    void spawnBoss() {
        EntityCultistLeader leader = new EntityCultistLeader(world);
        leader.setPosition(posX + rand.nextFloat() - rand.nextFloat(), posY + 0.25, posZ + rand.nextFloat() - rand.nextFloat());
        leader.onInitialSpawn(world.getDifficultyForLocation(getPosition()), null);
        leader.setHomePosAndDistance(new BlockPos((int) posX, (int) posY, (int) posZ), 32);
        leader.spawnExplosionParticle();
        world.spawnEntity(leader);
        TC4Sounds.atEntity(leader, "wandfail", 1.0F, 1.0F);
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer p) {
        if (getDistanceSq(p) < 3.0 && p.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 8.0F))
            TC4Sounds.atEntity(this, "zap", 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.1F + 1.0F);
    }

    @Override
    public void handleStatusUpdate(byte msg) {
        if (msg == 16) { pulse = 10; spawnExplosionParticle(); }
        else super.handleStatusUpdate(msg);
    }

    @Override
    public void onDeath(DamageSource cause) {
        if (!world.isRemote) world.newExplosion(this, posX, posY, posZ, 2.0F, false, false);
        super.onDeath(cause);
    }
}
