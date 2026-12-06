package com.electrifiedded.thaumcraft4.entities.monster.boss;

import com.electrifiedded.thaumcraft4.api.entities.IEldritchMob;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.EntitySpecialItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

/** TC4 EntityThaumcraftBoss: aggro table (switches target to whoever deals clearly more damage), multi-player buffs, damage cap/anger, boss bar. */
public class EntityThaumcraftBoss extends EntityMob {
    private static final DataParameter<Integer> ANGER = EntityDataManager.createKey(EntityThaumcraftBoss.class, DataSerializers.VARINT);
    public static final AttributeModifier[] HPBUFF = new AttributeModifier[5], DMGBUFF = new AttributeModifier[5];

    static {
        String[] hp = {"54d621c1-dd4d-4b43-8bd2-5531c8875797", "f51257dc-b7fa-4f7a-92d7-75d68e8592c4", "3d6b2e42-4141-4364-b76d-0e8664bbd0bb", "02c97a08-801c-4131-afa2-1427a6151934", "0f354f6a-33c5-40be-93be-81b1338567f1"};
        String[] dm = {"534f8c57-929a-48cf-bbd6-0fd851030748", "d317a76e-0e7c-4c61-acfd-9fa286053b32", "ff462d63-26a2-4363-830e-143ed97e2a4f", "cf1eb39e-0c67-495f-887c-0d3080828d2f", "3cfab9da-2701-43d8-ac07-885f16fa4117"};
        for (int i = 0; i < 5; i++) {
            HPBUFF[i] = new AttributeModifier(UUID.fromString(hp[i]), "HEALTH BUFF " + (i + 1), 50.0, 0);
            DMGBUFF[i] = new AttributeModifier(UUID.fromString(dm[i]), "DAMAGE BUFF " + (i + 1), 0.5, 0);
        }
    }

    private final HashMap<Integer, Integer> aggro = new HashMap<>();
    protected int spawnTimer = 0;
    protected final BossInfoServer bossInfo = new BossInfoServer(getDisplayName(), BossInfo.Color.PURPLE, BossInfo.Overlay.NOTCHED_6);

    public EntityThaumcraftBoss(World world) {
        super(world);
        experienceValue = 50;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(ANGER, 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(0.95);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(40.0);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        if (nbt.hasKey("HomeD")) setHomePosAndDistance(new BlockPos(nbt.getInteger("HomeX"), nbt.getInteger("HomeY"), nbt.getInteger("HomeZ")), nbt.getInteger("HomeD"));
        if (hasCustomName()) bossInfo.setName(getDisplayName());
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        if (hasHome() && getMaximumHomeDistance() > 0.0F) {
            nbt.setInteger("HomeD", (int) getMaximumHomeDistance());
            nbt.setInteger("HomeX", getHomePosition().getX());
            nbt.setInteger("HomeY", getHomePosition().getY());
            nbt.setInteger("HomeZ", getHomePosition().getZ());
        }
    }

    @Override
    public void setCustomNameTag(String name) {
        super.setCustomNameTag(name);
        bossInfo.setName(getDisplayName());
    }

    @Override public void addTrackingPlayer(EntityPlayerMP player) { super.addTrackingPlayer(player); bossInfo.addPlayer(player); }
    @Override public void removeTrackingPlayer(EntityPlayerMP player) { super.removeTrackingPlayer(player); bossInfo.removePlayer(player); }

    @Override
    protected void updateAITasks() {
        if (getSpawnTimer() == 0) super.updateAITasks();
        if (getAttackTarget() != null && getAttackTarget().isDead) setAttackTarget(null);
        bossInfo.setPercent(getHealth() / getMaxHealth());
    }

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        setHomePosAndDistance(new BlockPos((int) posX, (int) posY, (int) posZ), 24);
        return data;
    }

    public int getAnger() { return dataManager.get(ANGER); }
    public void setAnger(int a) { dataManager.set(ANGER, a); }
    public int getSpawnTimer() { return spawnTimer; }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (getSpawnTimer() > 0) spawnTimer--;
        if (getAnger() > 0) setAnger(getAnger() - 1);
        if (world.isRemote && rand.nextInt(15) == 0 && getAnger() > 0)
            world.spawnParticle(EnumParticleTypes.VILLAGER_ANGRY, posX + rand.nextFloat() * width - width / 2.0, getEntityBoundingBox().minY + height + rand.nextFloat() * 0.5,
                    posZ + rand.nextFloat() * width - width / 2.0, rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02);
        if (!world.isRemote) {
            if (ticksExisted % 30 == 0) heal(1.0F);
            if (getAttackTarget() != null && ticksExisted % 20 == 0) retarget();
        }
    }

    private void retarget() {
        ArrayList<Integer> dl = new ArrayList<>();
        int players = 0;
        int hei = getAttackTarget().getEntityId();
        int ad = aggro.getOrDefault(hei, 0), ld = ad;
        Entity newTarget = null;
        for (Integer ei : aggro.keySet()) {
            int ca = aggro.get(ei);
            if (ca > ad + 25 && ca > ad * 1.1 && ca > ld) {
                newTarget = world.getEntityByID(hei);
                if (newTarget != null && !newTarget.isDead && !(getDistanceSq(newTarget) > 16384.0)) {
                    hei = ei;
                    ld = ei;
                    if (newTarget instanceof EntityPlayer) players++;
                } else dl.add(ei);
            }
        }
        for (Integer ei : dl) aggro.remove(ei);
        if (newTarget != null && hei != getAttackTarget().getEntityId()) setAttackTarget((EntityLivingBase) newTarget);
        float om = getMaxHealth();
        IAttributeInstance hp = getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH), dmg = getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        for (int a = 0; a < 5; a++) { dmg.removeModifier(DMGBUFF[a]); hp.removeModifier(HPBUFF[a]); }
        for (int a = 0; a < Math.min(5, players - 1); a++) { hp.applyModifier(HPBUFF[a]); dmg.applyModifier(DMGBUFF[a]); }
        double mm = getMaxHealth() / om;
        setHealth((float) (getHealth() * mm));
    }

    @Override public boolean isEntityInvulnerable(DamageSource src) { return super.isEntityInvulnerable(src) || getSpawnTimer() > 0; }
    @Override public boolean canBePushed() { return super.canBePushed() && getSpawnTimer() <= 0; }
    @Override public boolean canBreatheUnderwater() { return true; }
    @Override protected int decreaseAirSupply(int air) { return air; }
    @Override public void setInWeb() {}
    @Override public boolean canPickUpLoot() { return false; }
    @Override protected boolean canDespawn() { return false; }
    @Override public boolean isOnSameTeam(Entity e) { return e instanceof com.electrifiedded.thaumcraft4.api.entities.IEldritchMob || super.isOnSameTeam(e); }

    /** TC4 dropFewItems: the primordial pearl (as a never-despawning-looking special item) and a rare loot bag */
    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        EntitySpecialItem pearl = new EntitySpecialItem(world, posX, posY + height / 2.0F, posZ, new ItemStack(ConfigItems.itemEldritchObject, 1, 3));
        pearl.setPickupDelay(10);
        pearl.motionY = 0.1F;
        pearl.motionX = pearl.motionZ = 0.0;
        world.spawnEntity(pearl);
        entityDropItem(new ItemStack(ConfigItems.itemLootbag, 1, 2), 1.5F);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (!world.isRemote) {
            if (source.getTrueSource() instanceof EntityLivingBase) {
                int target = source.getTrueSource().getEntityId();
                int ad = (int) damage;
                if (aggro.containsKey(target)) ad += aggro.get(target);
                aggro.put(target, ad);
            }
            if (damage > 35.0F) {
                if (getAnger() == 0) {
                    addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 200, (int) (damage / 15.0F)));
                    addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 200, (int) (damage / 40.0F)));
                    addPotionEffect(new PotionEffect(MobEffects.SPEED, 200, (int) (damage / 40.0F)));
                    setAnger(200);
                    if (source.getTrueSource() instanceof EntityPlayer p) p.sendMessage(new TextComponentString(getName() + " ").appendSibling(new TextComponentTranslation("tc.boss.enrage")));
                }
                damage = 35.0F;
            }
        }
        return super.attackEntityFrom(source, damage);
    }

    public void generateName() {}
}
