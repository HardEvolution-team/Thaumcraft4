package com.electrifiedded.thaumcraft4.entities.golems;

import com.electrifiedded.archaiclib.legacy.sound.LegacySounds;
import com.electrifiedded.thaumcraft4.Thaumcraft4;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.util.InventoryUtils;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * TC4 EntityTravelingTrunk: hopping chest that follows its owner (teleports when &gt;20 blocks away, follows through
 * dimensions). Upgrades (golem upgrade meta): 0 speed, 1 4th row, 2 defends owner, 3 owner-only + invulnerable +
 * regen, 4 keeps inventory when picked up, 5 vacuums items. Old-AI mob: steers itself with jumps (TC4 isAIEnabled false).
 */
public class EntityTravelingTrunk extends EntityLiving implements IEntityOwnable {
    public static final int GUI_TRUNK = 2;
    private static final DataParameter<Byte> OPEN = EntityDataManager.createKey(EntityTravelingTrunk.class, DataSerializers.BYTE);
    private static final DataParameter<Byte> STAY = EntityDataManager.createKey(EntityTravelingTrunk.class, DataSerializers.BYTE);
    private static final DataParameter<String> OWNER = EntityDataManager.createKey(EntityTravelingTrunk.class, DataSerializers.STRING);
    private static final DataParameter<Byte> UPGRADE = EntityDataManager.createKey(EntityTravelingTrunk.class, DataSerializers.BYTE);
    private static final DataParameter<Byte> ROWS = EntityDataManager.createKey(EntityTravelingTrunk.class, DataSerializers.BYTE);
    private static final DataParameter<Integer> ANGER = EntityDataManager.createKey(EntityTravelingTrunk.class, DataSerializers.VARINT);

    /** TC4 EventHandlerEntity.linkedEntities: trunks that follow their owner into other dimensions. */
    public static final HashMap<String, ArrayList<WeakReference<EntityTravelingTrunk>>> linkedEntities = new HashMap<>();

    public int slotCount = 27;
    public InventoryTrunk inventory = new InventoryTrunk(this, slotCount);
    public float lidrot;
    public float field_768_a;
    public float field_767_b;
    private int jumpDelay;
    private int eatDelay = 0;
    private int attackTime = 0;

    public EntityTravelingTrunk(World world) {
        super(world);
        preventEntitySpawning = true;
        jumpDelay = rand.nextInt(20) + 10;
        isImmuneToFire = true;
        lidrot = 0.0F;
        enablePersistence();
        setSize(0.8F, 0.8F);
        moveHelper = new com.electrifiedded.thaumcraft4.entities.LegacyMove(this);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(75.0);
        getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(OPEN, (byte) 0);
        dataManager.register(STAY, (byte) 0);
        dataManager.register(OWNER, "");
        dataManager.register(UPGRADE, (byte) -1);
        dataManager.register(ROWS, (byte) 3);
        dataManager.register(ANGER, 0);
    }

    @Override
    public float getAIMoveSpeed() { return 0.1F; }

    @Override
    public boolean attackEntityFrom(DamageSource ds, float amount) {
        if (ds == DamageSource.CACTUS) return false;
        return getUpgrade() != 3 && super.attackEntityFrom(ds, amount);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setBoolean("Stay", getStay());
        nbt.setByte("upgrade", (byte) getUpgrade());
        nbt.setString("Owner", getOwnerName());
        nbt.setTag("Inventory", inventory.writeToNBT(new NBTTagList()));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        setStay(nbt.getBoolean("Stay"));
        setUpgrade(nbt.getByte("upgrade"));
        String s = nbt.getString("Owner");
        if (!s.isEmpty()) setOwner(s);
        inventory.readFromNBT(nbt.getTagList("Inventory", 10));
        setInvSize();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (getUpgrade() == 5) pullItems();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (inWater) motionY += 0.033F;
        if (world.isRemote) {
            if (!onGround && motionY < 0.0 && !inWater) lidrot += 0.015F;
            if ((onGround || inWater) && !isOpen()) {
                lidrot -= 0.1F;
                if (lidrot < 0.0F) lidrot = 0.0F;
            }
            if (isOpen()) lidrot += 0.035F;
            float max = isOpen() ? 0.5F : 0.2F;
            if (lidrot > max) lidrot = max;
        } else if (getHealth() < getMaxHealth() && (getUpgrade() == 3 || ticksExisted % 50 == 0)) {
            heal(1.0F);
        }
    }

    private void link(EntityPlayer owner) {
        ArrayList<WeakReference<EntityTravelingTrunk>> ll = linkedEntities.computeIfAbsent(owner.getName(), k -> new ArrayList<>());
        ll.removeIf(r -> r.get() == null || r.get().isDead);
        for (WeakReference<EntityTravelingTrunk> r : ll) if (r.get() == this) return;
        ll.add(new WeakReference<>(this));
    }

    @Override
    protected void updateAITasks() {
        if (getAnger() > 0) setAnger(getAnger() - 1);
        if (eatDelay > 0) eatDelay--;
        if (attackTime > 0) attackTime--;
        fallDistance = 0.0F;
        EntityPlayer owner = getOwnerEntity();
        if (owner == null) return;
        link(owner);
        if (!getStay() && getDistance(owner) > 20.0F) {
            int i = MathHelper.floor(owner.posX) - 2, j = MathHelper.floor(owner.posZ) - 2, k = MathHelper.floor(owner.getEntityBoundingBox().minY);
            for (int l = 0; l <= 4; l++) {
                for (int i1 = 0; i1 <= 4; i1++) {
                    BlockPos p = new BlockPos(i + l, k, j + i1);
                    if ((l < 1 || i1 < 1 || l > 3 || i1 > 3)
                            && (world.isBlockNormalCube(p.down(), false) || world.getBlockState(p.down()).getMaterial() == Material.WATER)
                            && !world.isBlockNormalCube(p, false) && !world.isBlockNormalCube(p.up(), false)) {
                        world.playSound(null, p.getX() + 0.5, k, p.getZ() + 0.5, SoundEvents.ENTITY_ENDERMEN_TELEPORT, net.minecraft.util.SoundCategory.NEUTRAL, 0.5F, 1.0F);
                        setLocationAndAngles(p.getX() + 0.5F, k, p.getZ() + 0.5F, rotationYaw, rotationPitch);
                        setAttackTarget(null);
                        return;
                    }
                }
            }
        }
        if (getAttackTarget() != null && getAttackTarget().isDead) {
            setAttackTarget(null);
            setAnger(5);
        }
        EntityLivingBase rev = owner.getRevengeTarget();
        if (!getStay() && getUpgrade() == 2 && getAnger() == 0 && getAttackTarget() == null && rev != null && !rev.isDead && canEntityBeSeen(rev)) {
            setAnger(600);
            setAttackTarget(rev);
        }
        boolean move = false;
        EntityLivingBase t = getAttackTarget();
        if (getAnger() > 0 && t != null && !t.isDead && t != owner) {
            faceEntity(t, 10.0F, 20.0F);
            move = true;
            if (attackTime <= 0 && getDistance(t) < 1.5 && t.getEntityBoundingBox().maxY > getEntityBoundingBox().minY && t.getEntityBoundingBox().minY < getEntityBoundingBox().maxY) {
                attackTime = 10 + world.rand.nextInt(5);
                t.attackEntityFrom(DamageSource.causeMobDamage(this), 4.0F);
                world.setEntityState(this, (byte) 17);
                playSound(SoundEvents.ENTITY_BLAZE_HURT, 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
            }
        }
        if (getDistance(owner) > 5.0F && getAnger() == 0 && !getStay()) {
            faceEntity(owner, 10.0F, 20.0F);
            move = true;
        }
        if ((onGround || inWater) && jumpDelay-- <= 0 && move) {
            boolean fast = getUpgrade() == 0;
            jumpDelay = (rand.nextInt(10) + 5) / 3;
            isJumping = true;
            field_768_a = 1.0F;
            moveStrafing = 1.0F - rand.nextFloat() * 2.0F;
            moveForward = fast ? 8.0F : 6.0F;
            if (inWater) moveForward *= 0.75F;
            jumpMovementFactor = fast ? 0.04F : 0.03F;
            playSound(SoundEvents.BLOCK_CHEST_CLOSE, 0.1F, world.rand.nextFloat() * 0.1F + 0.9F);
        } else {
            isJumping = false;
            if (onGround) moveStrafing = moveForward = 0.0F;
        }
    }

    /** 1.12 resets the jump factor in onLivingUpdate; keep TC4's long trunk hops. */
    @Override
    public void travel(float strafe, float vertical, float forward) {
        if (!onGround && field_768_a > 0) jumpMovementFactor = getUpgrade() == 0 ? 0.04F : 0.03F;
        super.travel(strafe, vertical, forward);
    }

    @Override protected boolean canDespawn() { return false; }
    @Override public void onCollideWithPlayer(EntityPlayer p) {}
    @Override protected SoundEvent getHurtSound(DamageSource ds) { return SoundEvents.BLOCK_WOOD_STEP; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_ITEM_BREAK; }
    @Override protected float getSoundVolume() { return 0.5F; }

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        setInvSize();
        return super.onInitialSpawn(difficulty, data);
    }

    public void setInvSize() {
        setRows(getUpgrade() == 1 ? 4 : 3);
        slotCount = getRows() * 9;
        inventory.slotCount = slotCount;
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (player.isSneaking()) return false;
        ItemStack held = player.getHeldItem(hand);
        if (!held.isEmpty() && held.getItem() == ConfigItems.itemGolemBell) return getUpgrade() == 3 && !getOwnerName().equals(player.getName());
        if (getUpgrade() == -1 && !held.isEmpty() && held.getItem() == ConfigItems.itemGolemUpgrade) {
            setUpgrade(held.getMetadata());
            setInvSize();
            held.shrink(1);
            TC4Sounds.atEntity(this, "upgrade", 0.5F, 1.0F);
            player.swingArm(hand);
            return true;
        }
        if (!held.isEmpty() && held.getItem() instanceof ItemFood && getHealth() < getMaxHealth()) {
            ItemFood food = (ItemFood) held.getItem();
            heal(food.getHealAmount(held));
            held.shrink(1);
            playSound(getHealth() == getMaxHealth() ? SoundEvents.ENTITY_PLAYER_BURP : SoundEvents.ENTITY_GENERIC_EAT, 0.5F, world.rand.nextFloat() * 0.5F + 0.5F);
            world.setEntityState(this, (byte) 18);
            lidrot = 0.15F;
            return true;
        }
        if (!world.isRemote) {
            if (getUpgrade() == 3 && !getOwnerName().equals(player.getName())) return true;
            player.openGui(Thaumcraft4.instance, GUI_TRUNK, world, getEntityId(), 0, 0);
            return false;
        }
        return true;
    }

    void showHeartsOrSmokeFX(boolean hearts) {
        EnumParticleTypes s = hearts ? EnumParticleTypes.HEART : EnumParticleTypes.EXPLOSION_NORMAL;
        for (int i = 0; i < (hearts ? 1 : 7); i++)
            world.spawnParticle(s, posX + rand.nextFloat() * width * 2.0F - width, posY + 0.5 + rand.nextFloat() * height, posZ + rand.nextFloat() * width * 2.0F - width,
                    rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02);
    }

    private void pullItems() {
        if (isDead || getHealth() <= 0.0F) return;
        if (!world.isRemote) {
            for (EntityItem ei : world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(posX - 0.5, posY - 0.5, posZ - 0.5, posX + 0.5, posY + 0.5, posZ + 0.5))) {
                ItemStack stack = ei.getItem().copy();
                ItemStack out = InventoryUtils.placeItemStackIntoInventory(stack, inventory, 0, true);
                if (out == null || out.getCount() != stack.getCount()) {
                    playSound(SoundEvents.ENTITY_GENERIC_EAT, 0.5F, world.rand.nextFloat() * 0.5F + 0.5F);
                    world.setEntityState(this, (byte) 17);
                    if (out != null) ei.setItem(out);
                    else ei.setDead();
                }
            }
        }
        for (EntityItem e : world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(posX - 3, posY - 3, posZ - 3, posX + 3, posY + 3, posZ + 3))) {
            double d6 = e.posX - posX, d8 = e.posY - posY + height * 0.8F, d10 = e.posZ - posZ;
            double d11 = MathHelper.sqrt(d6 * d6 + d8 * d8 + d10 * d10);
            if (d11 <= 0) continue;
            e.motionX -= d6 / d11 * 0.075;
            e.motionY -= d8 / d11 * 0.075;
            e.motionZ -= d10 / d11 * 0.075;
        }
    }

    @Override
    public void onDeath(DamageSource ds) {
        if (!world.isRemote) inventory.dropAllItems();
        super.onDeath(ds);
    }

    @Override public boolean canBreatheUnderwater() { return true; }
    public int getUpgrade() { return dataManager.get(UPGRADE); }
    public void setUpgrade(int u) { dataManager.set(UPGRADE, (byte) u); }
    public int getRows() { return dataManager.get(ROWS); }
    public void setRows(int r) { dataManager.set(ROWS, (byte) r); }
    public int getAnger() { return dataManager.get(ANGER); }
    public void setAnger(int a) { dataManager.set(ANGER, a); }
    public boolean isOpen() { return dataManager.get(OPEN) == 1; }
    public void setOpen(boolean b) { dataManager.set(OPEN, (byte) (b ? 1 : 0)); }
    public boolean getStay() { return dataManager.get(STAY) == 1; }
    public void setStay(boolean b) { dataManager.set(STAY, (byte) (b ? 1 : 0)); }
    public String getOwnerName() { return dataManager.get(OWNER); }
    public void setOwner(String name) { dataManager.set(OWNER, name); }

    @Override
    @Nullable
    public UUID getOwnerId() {
        EntityPlayer p = getOwnerEntity();
        return p == null ? null : p.getUniqueID();
    }

    @Override
    @Nullable
    public Entity getOwner() { return getOwnerEntity(); }

    public EntityPlayer getOwnerEntity() { return world.getPlayerEntityByName(getOwnerName()); }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleStatusUpdate(byte id) {
        if (id == 17) lidrot = 0.15F;
        else if (id == 18) {
            lidrot = 0.15F;
            showHeartsOrSmokeFX(true);
        } else super.handleStatusUpdate(id);
    }

    /** TC4 EventHandlerEntity + travelToDimension: linked, non-staying trunks follow their owner through dimensions. */
    public static class Follow {
        public static void register() { MinecraftForge.EVENT_BUS.register(new Follow()); }

        @SubscribeEvent
        public void onChangedDim(PlayerEvent.PlayerChangedDimensionEvent ev) {
            if (!(ev.player instanceof EntityPlayerMP)) return;
            ArrayList<WeakReference<EntityTravelingTrunk>> ll = linkedEntities.get(ev.player.getName());
            if (ll == null) return;
            EntityPlayer p = ev.player;
            for (WeakReference<EntityTravelingTrunk> r : new ArrayList<>(ll)) {
                EntityTravelingTrunk t = r.get();
                if (t == null || t.isDead || t.getStay() || t.dimension == ev.toDim) continue;
                t.changeDimension(ev.toDim, new ITeleporter() {
                    @Override
                    public void placeEntity(World world, Entity e, float yaw) {
                        e.setLocationAndAngles(p.posX, p.posY + 0.25, p.posZ, e.rotationYaw, e.rotationPitch);
                    }
                });
            }
        }
    }
}
