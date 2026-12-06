package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.Thaumcraft4;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import com.electrifiedded.thaumcraft4.enchantment.TC4Enchantments;
import com.electrifiedded.thaumcraft4.entities.ai.pech.AIPechItemEntityGoto;
import com.electrifiedded.thaumcraft4.entities.ai.pech.AIPechTradePlayer;
import com.electrifiedded.thaumcraft4.entities.projectile.EntityPechBlast;
import com.electrifiedded.thaumcraft4.items.ItemManaBean;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.research.ResearchStacks;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemNameTag;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.PotionType;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** TC4 EntityPech: forager (0), thaumaturge (1, wand + pech blasts) and stalker (2, bow); tamed by valuables, then trades. */
public class EntityPech extends EntityMob implements IRangedAttackMob {
    private static final DataParameter<Byte> TYPE = EntityDataManager.createKey(EntityPech.class, DataSerializers.BYTE);
    private static final DataParameter<Integer> ANGER = EntityDataManager.createKey(EntityPech.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> TAMED = EntityDataManager.createKey(EntityPech.class, DataSerializers.BOOLEAN);
    public static final int GUI_PECH = 1;

    public ItemStack[] loot = new ItemStack[9];
    public boolean trading = false;
    public boolean updateAINextTick = false;
    private final EntityAIAttackRanged aiArrowAttack = new EntityAIAttackRanged(this, 0.6, 20, 50, 15.0F);
    private final EntityAIAttackRanged aiBlastAttack = new EntityAIAttackRanged(this, 0.6, 20, 30, 15.0F);
    private final EntityAIAttackMelee aiMeleeAttack = new EntityAIAttackMelee(this, 0.6, false);
    private final EntityAIAvoidEntity<EntityPlayer> aiAvoidPlayer = new EntityAIAvoidEntity<>(this, EntityPlayer.class, 8.0F, 0.5, 0.6);
    public float mumble = 0.0F;
    int chargecount = 0;
    static HashMap<Item, Integer> valuedItems;
    /** pech type -&gt; list of {value, stack} */
    public static HashMap<Integer, ArrayList<Object[]>> tradeInventory;

    public EntityPech(World world) {
        super(world);
        for (int i = 0; i < loot.length; i++) loot[i] = ItemStack.EMPTY;
        setSize(0.6F, 1.8F);
        if (getNavigator() instanceof PathNavigateGround) {
            ((PathNavigateGround) getNavigator()).setBreakDoors(false);
            ((PathNavigateGround) getNavigator()).setEnterDoors(true);
        }
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new AIPechTradePlayer(this));
        tasks.addTask(3, new AIPechItemEntityGoto(this));
        tasks.addTask(5, new EntityAIOpenDoor(this, true));
        tasks.addTask(6, new EntityAIMoveTowardsRestriction(this, 0.5));
        tasks.addTask(6, new EntityAIMoveThroughVillage(this, 1.0, false));
        tasks.addTask(9, new EntityAIWander(this, 0.6));
        tasks.addTask(9, new EntityAIWatchClosest2(this, EntityPlayer.class, 3.0F, 1.0F));
        tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, 8.0F));
        tasks.addTask(11, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        if (world != null && !world.isRemote) setCombatTask();
        inventoryHandsDropChances[0] = 0.2F;
    }

    @Override
    public String getName() {
        if (hasCustomName()) return getCustomNameTag();
        return switch (getPechType()) {
            case 1 -> I18n.translateToLocal("entity.thaumcraft4.Pech.1.name");
            case 2 -> I18n.translateToLocal("entity.thaumcraft4.Pech.2.name");
            default -> I18n.translateToLocal("entity.thaumcraft4.Pech.name");
        };
    }

    @Override
    public void setItemStackToSlot(EntityEquipmentSlot slot, ItemStack stack) {
        super.setItemStackToSlot(slot, stack);
        if (!world.isRemote && slot == EntityEquipmentSlot.MAINHAND) updateAINextTick = true;
    }

    /** TC4 addRandomArmor */
    @Override
    protected void setEquipmentBasedOnDifficulty(DifficultyInstance difficulty) {
        super.setEquipmentBasedOnDifficulty(difficulty);
        ItemStack held;
        switch (rand.nextInt(20)) {
            case 0, 12 -> {
                held = new ItemStack(ConfigItems.itemWandCasting);
                ItemWandCasting w = (ItemWandCasting) held.getItem();
                Item focus = ResearchStacks.item("itemFocusPech");
                if (focus != Items.AIR) w.setFocus(held, new ItemStack(focus));
                w.addVis(held, Aspect.EARTH, 2 + rand.nextInt(6), true);
                w.addVis(held, Aspect.ENTROPY, 2 + rand.nextInt(6), true);
                w.addVis(held, Aspect.WATER, 2 + rand.nextInt(6), true);
                w.addVis(held, Aspect.AIR, rand.nextInt(4), true);
                w.addVis(held, Aspect.FIRE, rand.nextInt(4), true);
                w.addVis(held, Aspect.ORDER, rand.nextInt(4), true);
            }
            case 1 -> held = new ItemStack(Items.STONE_SWORD);
            case 2, 4, 10, 11, 13 -> held = new ItemStack(Items.BOW);
            case 3 -> held = new ItemStack(Items.STONE_AXE);
            case 5 -> held = new ItemStack(Items.IRON_SWORD);
            case 6 -> held = new ItemStack(Items.IRON_AXE);
            case 7 -> held = new ItemStack(Items.FISHING_ROD);
            case 8 -> held = new ItemStack(Items.STONE_PICKAXE);
            case 9 -> held = new ItemStack(Items.IRON_PICKAXE);
            default -> held = ItemStack.EMPTY;
        }
        if (!held.isEmpty()) setItemStackToSlot(EntityEquipmentSlot.MAINHAND, held);
    }

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        data = super.onInitialSpawn(difficulty, data);
        setEquipmentBasedOnDifficulty(difficulty);
        ItemStack held = getHeldItemMainhand();
        if (held.getItem() == ConfigItems.itemWandCasting) {
            setPechType(1);
            inventoryHandsDropChances[0] = 0.1F;
        } else if (!held.isEmpty()) {
            if (held.getItem() == Items.BOW) setPechType(2);
            setEnchantmentBasedOnDifficulty(difficulty);
        }
        setCanPickUpLoot(rand.nextFloat() < 0.75F * difficulty.getClampedAdditionalDifficulty());
        return data;
    }

    @Override
    public boolean getCanSpawnHere() {
        Biome biome = world.getBiome(new BlockPos(this));
        boolean magicBiome = BiomeDictionary.hasType(biome, BiomeDictionary.Type.MAGICAL) && biome != TC4Biomes.biomeTaint;
        int count = world.getEntitiesWithinAABB(EntityPech.class, getEntityBoundingBox().grow(16.0)).size();
        if (world.provider.getDimension() != 0 && biome != TC4Biomes.biomeMagicalForest && biome != TC4Biomes.biomeEerie) magicBiome = false;
        return count < 4 && magicBiome && super.getCanSpawnHere();
    }

    @Override public float getEyeHeight() { return height * 0.66F; }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(TYPE, (byte) 0);
        dataManager.register(ANGER, 0);
        dataManager.register(TAMED, false);
    }

    public int getPechType() { return dataManager.get(TYPE); }
    public int getAnger() { return dataManager.get(ANGER); }
    public boolean isTamed() { return dataManager.get(TAMED); }
    public void setPechType(int t) { dataManager.set(TYPE, (byte) t); }
    public void setAnger(int a) { dataManager.set(ANGER, a); }
    public void setTamed(boolean t) { dataManager.set(TAMED, t); }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(30.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(6.0);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.5);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("PechType", (byte) getPechType());
        nbt.setShort("Anger", (short) getAnger());
        nbt.setBoolean("Tamed", isTamed());
        NBTTagList list = new NBTTagList();
        for (ItemStack s : loot) list.appendTag(s.writeToNBT(new NBTTagCompound()));
        nbt.setTag("Loot", list);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        if (nbt.hasKey("PechType")) setPechType(nbt.getByte("PechType"));
        setAnger(nbt.getShort("Anger"));
        setTamed(nbt.getBoolean("Tamed"));
        if (nbt.hasKey("Loot")) {
            NBTTagList list = nbt.getTagList("Loot", 10);
            for (int i = 0; i < loot.length; i++) loot[i] = new ItemStack(list.getCompoundTagAt(i));
        }
        updateAINextTick = true;
    }

    @Override
    protected boolean canDespawn() {
        int q = 0;
        for (ItemStack s : loot) if (!s.isEmpty()) q++;
        return q < 5;
    }

    @Override public boolean canBeLeashedTo(EntityPlayer player) { return false; }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        for (ItemStack s : loot) if (!s.isEmpty() && world.rand.nextFloat() < 0.88F) entityDropItem(s.copy(), 1.5F);
        List<Aspect> aspects = Aspect.getPrimalAspects();
        for (int a = 0; a < 1 + looting; a++) {
            if (rand.nextBoolean()) {
                ItemStack is = new ItemStack(ConfigItems.itemManaBean);
                ((ItemManaBean) is.getItem()).setAspects(is, new AspectList().add(aspects.get(rand.nextInt(aspects.size())), 1));
                entityDropItem(is, 1.5F);
            }
        }
        if (world.rand.nextInt(10) < 1 + looting) entityDropItem(new ItemStack(ConfigItems.itemResource, 1, 18), 1.5F);
    }

    /** 1.7 rare drop: knowledge fragment */
    @Override
    protected void dropLoot(boolean recentlyHit, int looting, DamageSource src) {
        super.dropLoot(recentlyHit, looting, src);
        if (recentlyHit && rand.nextInt(200) - looting < 5) entityDropItem(new ItemStack(ConfigItems.itemResource, 1, 9), 1.5F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleStatusUpdate(byte id) {
        if (id == 16) {
            mumble = (float) Math.PI;
        } else if (id == 17) {
            mumble = (float) (Math.PI * 2);
        } else if (id == 18) {
            MobFX.around(this, EnumParticleTypes.VILLAGER_HAPPY, 5, 0.5);
        } else if (id == 19) {
            MobFX.around(this, EnumParticleTypes.VILLAGER_ANGRY, 5, 0.5);
            mumble = (float) (Math.PI * 2);
        } else {
            super.handleStatusUpdate(id);
        }
    }

    @Override
    public void playLivingSound() {
        if (!world.isRemote) {
            if (rand.nextInt(3) == 0) {
                for (Entity e : world.getEntitiesWithinAABBExcludingEntity(this, getEntityBoundingBox().grow(4.0, 2.0, 4.0))) {
                    if (e instanceof EntityPech) {
                        world.setEntityState(this, (byte) 17);
                        SoundEvent s = TC4Sounds.get("pech_trade");
                        if (s != null) playSound(s, getSoundVolume(), getSoundPitch());
                        return;
                    }
                }
            }
            world.setEntityState(this, (byte) 16);
        }
        super.playLivingSound();
    }

    @Override public int getTalkInterval() { return 120; }
    @Override protected float getSoundVolume() { return 0.4F; }
    @Override protected SoundEvent getAmbientSound() { return TC4Sounds.get("pech_idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource src) { return TC4Sounds.get("pech_hit"); }
    @Override protected SoundEvent getDeathSound() { return TC4Sounds.get("pech_death"); }

    public void setCombatTask() {
        tasks.removeTask(aiMeleeAttack);
        tasks.removeTask(aiArrowAttack);
        tasks.removeTask(aiBlastAttack);
        ItemStack held = getHeldItemMainhand();
        if (held.getItem() == Items.BOW) tasks.addTask(2, aiArrowAttack);
        else if (held.getItem() == ConfigItems.itemWandCasting) tasks.addTask(2, aiBlastAttack);
        else tasks.addTask(2, aiMeleeAttack);
        if (isTamed()) tasks.removeTask(aiAvoidPlayer);
        else tasks.addTask(4, aiAvoidPlayer);
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float f) {
        if (getPechType() == 2) {
            EntityTippedArrow arrow = new EntityTippedArrow(world, this);
            double dx = target.posX - posX;
            double dy = target.getEntityBoundingBox().minY + target.height / 3.0F - arrow.posY;
            double dz = target.posZ - posZ;
            double h = MathHelper.sqrt(dx * dx + dz * dz);
            arrow.shoot(dx, dy + h * 0.2, dz, 1.6F, 14 - world.getDifficulty().getId() * 4);
            int power = EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.POWER, this);
            int punch = EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.PUNCH, this);
            arrow.setDamage(f * 2.0F + rand.nextGaussian() * 0.25 + world.getDifficulty().getId() * 0.11F);
            if (power > 0) arrow.setDamage(arrow.getDamage() + power * 0.5 + 0.5);
            if (punch > 0) arrow.setKnockbackStrength(punch);
            playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F / (getRNG().nextFloat() * 0.4F + 0.8F));
            world.spawnEntity(arrow);
        } else if (getPechType() == 1) {
            EntityPechBlast blast = new EntityPechBlast(world, this, 1, 0, rand.nextFloat() < 0.1F);
            double d0 = target.posX + target.motionX - posX;
            double d1 = target.posY + target.getEyeHeight() - 1.5 - posY;
            double d2 = target.posZ + target.motionZ - posZ;
            float h = MathHelper.sqrt(d0 * d0 + d2 * d2);
            blast.shoot(d0, d1 + h * 0.1F, d2, 1.5F, 4.0F);
            SoundEvent s = TC4Sounds.get("ice");
            if (s != null) playSound(s, 0.4F, 1.0F + rand.nextFloat() * 0.1F);
            world.spawnEntity(blast);
        }
        swingArm(EnumHand.MAIN_HAND);
    }

    @Override public void setSwingingArms(boolean swinging) {}

    private void becomeAngryAt(Entity e) {
        if (getAnger() <= 0) {
            world.setEntityState(this, (byte) 19);
            SoundEvent s = TC4Sounds.get("pech_charge");
            if (s != null) playSound(s, getSoundVolume(), getSoundPitch());
        }
        if (e instanceof EntityLivingBase) setAttackTarget((EntityLivingBase) e);
        setAnger(400 + rand.nextInt(400));
        setTamed(false);
        updateAINextTick = true;
    }

    @Override
    public int getTotalArmorValue() { return Math.min(20, super.getTotalArmorValue() + 2); }

    @Override
    public boolean attackEntityFrom(DamageSource src, float amount) {
        if (isEntityInvulnerable(src)) return false;
        Entity e = src.getTrueSource();
        if (e instanceof EntityPlayer) {
            for (Entity o : world.getEntitiesWithinAABBExcludingEntity(this, getEntityBoundingBox().grow(32.0, 16.0, 32.0)))
                if (o instanceof EntityPech) ((EntityPech) o).becomeAngryAt(e);
            becomeAngryAt(e);
        }
        return super.attackEntityFrom(src, amount);
    }

    @Override
    public void onUpdate() {
        if (mumble > 0.0F) mumble *= 0.75F;
        if (!world.isRemote && getAnger() > 0) setAnger(getAnger() - 1);
        if (!world.isRemote && getAnger() > 0 && getAttackTarget() == null) {
            EntityPlayer p = world.getNearestAttackablePlayer(this, 16.0, 16.0);
            setAttackTarget(p);
            if (p != null) {
                if (chargecount > 0) chargecount--;
                if (chargecount == 0) {
                    chargecount = 100;
                    SoundEvent s = TC4Sounds.get("pech_charge");
                    if (s != null) playSound(s, getSoundVolume(), getSoundPitch());
                }
                world.setEntityState(this, (byte) 17);
            }
        }
        if (world.isRemote && rand.nextInt(15) == 0 && getAnger() > 0) MobFX.around(this, EnumParticleTypes.VILLAGER_ANGRY, 1, 0.5);
        if (world.isRemote && rand.nextInt(25) == 0 && isTamed()) MobFX.around(this, EnumParticleTypes.VILLAGER_HAPPY, 1, 0.5);
        super.onUpdate();
    }

    @Override
    protected void updateAITasks() {
        if (updateAINextTick) {
            updateAINextTick = false;
            setCombatTask();
        }
        super.updateAITasks();
        if (ticksExisted % 40 == 0) heal(1.0F);
    }

    private static boolean sameStrict(ItemStack a, ItemStack b) {
        return ItemStack.areItemsEqual(a, b) && ItemStack.areItemStackTagsEqual(a, b);
    }

    public boolean canPickup(ItemStack s) {
        if (s == null || s.isEmpty()) return false;
        if (!isTamed() && valued().containsKey(s.getItem())) return true;
        for (ItemStack l : loot) {
            if (l.isEmpty()) return true;
            if (sameStrict(s, l) && s.getCount() + l.getCount() <= l.getMaxStackSize()) return true;
        }
        return false;
    }

    /** Takes what it can of the stack; returns the rest (EMPTY when all was taken). */
    public ItemStack pickupItem(ItemStack s) {
        if (s.isEmpty()) return s;
        if (!isTamed() && isValued(s)) {
            if (rand.nextInt(10) < getValue(s)) {
                setTamed(true);
                updateAINextTick = true;
                world.setEntityState(this, (byte) 18);
            }
            s.shrink(1);
            return s;
        }
        for (int a = 0; a < loot.length; a++) {
            ItemStack l = loot[a];
            if (!s.isEmpty() && !l.isEmpty() && l.getCount() < l.getMaxStackSize() && sameStrict(s, l)) {
                int sz = Math.min(s.getCount(), l.getMaxStackSize() - l.getCount());
                l.grow(sz);
                s.shrink(sz);
            }
        }
        for (int a = 0; a < loot.length; a++) {
            if (!s.isEmpty() && loot[a].isEmpty()) {
                loot[a] = s.copy();
                return ItemStack.EMPTY;
            }
        }
        return s;
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        ItemStack held = player.getHeldItem(hand);
        if (!player.isSneaking() && !(held.getItem() instanceof ItemNameTag)) {
            if (!world.isRemote && isTamed()) {
                player.openGui(Thaumcraft4.instance, GUI_PECH, world, getEntityId(), 0, 0);
                return true;
            }
            return super.processInteract(player, hand);
        }
        return false;
    }

    public boolean isValued(ItemStack item) {
        if (item == null || item.isEmpty()) return false;
        if (valued().containsKey(item.getItem())) return true;
        AspectList al = AspectGenerator.getAspects(item);
        return al != null && al.getAmount(Aspect.GREED) > 0;
    }

    public int getValue(ItemStack item) {
        if (item == null || item.isEmpty()) return 0;
        Integer v = valued().get(item.getItem());
        if (v != null && v > 0) return v;
        AspectList al = AspectGenerator.getAspects(item);
        return al == null ? 0 : Math.min(32, al.getAmount(Aspect.GREED));
    }

    static HashMap<Item, Integer> valued() {
        if (valuedItems == null) buildTables();
        return valuedItems;
    }

    public static ArrayList<Object[]> trades(int type) {
        if (tradeInventory == null) buildTables();
        return tradeInventory.getOrDefault(type, tradeInventory.get(0));
    }

    private static ItemStack potion(PotionType t) { return PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), t); }

    private static ItemStack book(Enchantment e) { return net.minecraft.item.ItemEnchantedBook.getEnchantedItemStack(new EnchantmentData(e, 1)); }

    private static void add(ArrayList<Object[]> l, int v, ItemStack s) { if (!s.isEmpty()) l.add(new Object[]{v, s}); }

    /** TC4 static tables (built lazily: items of later stages are looked up by field, absent ones are left out). */
    private static synchronized void buildTables() {
        if (valuedItems != null) return;
        HashMap<Item, Integer> v = new HashMap<>();
        v.put(ConfigItems.itemManaBean, 1);
        v.put(Items.GOLD_INGOT, 2);
        v.put(Items.GOLDEN_APPLE, 2);
        v.put(Items.ENDER_PEARL, 3);
        v.put(Items.DIAMOND, 4);
        v.put(Items.EMERALD, 5);
        HashMap<Integer, ArrayList<Object[]>> t = new HashMap<>();
        ArrayList<Object[]> forInv = new ArrayList<>();
        add(forInv, 1, new ItemStack(ConfigItems.itemManaBean));
        add(forInv, 1, new ItemStack(ConfigItems.itemNugget, 1, 16));
        add(forInv, 1, new ItemStack(ConfigItems.itemNugget, 1, 31));
        add(forInv, 1, new ItemStack(ConfigItems.itemNugget, 1, 21));
        if (ResearchStacks.found("ingotCopper")) add(forInv, 1, new ItemStack(ConfigItems.itemNugget, 1, 17));
        if (ResearchStacks.found("ingotTin")) add(forInv, 1, new ItemStack(ConfigItems.itemNugget, 1, 18));
        if (ResearchStacks.found("ingotSilver")) add(forInv, 1, new ItemStack(ConfigItems.itemNugget, 1, 19));
        if (ResearchStacks.found("ingotLead")) add(forInv, 1, new ItemStack(ConfigItems.itemNugget, 1, 20));
        add(forInv, 2, new ItemStack(Items.BLAZE_ROD));
        add(forInv, 2, new ItemStack(ConfigBlocks.blockCustomPlant, 1, 0));
        add(forInv, 2, potion(PotionTypes.STRENGTH));
        add(forInv, 2, potion(PotionTypes.SWIFTNESS));
        add(forInv, 3, new ItemStack(Items.EXPERIENCE_BOTTLE));
        add(forInv, 3, new ItemStack(ConfigItems.itemResource, 1, 9));
        add(forInv, 3, new ItemStack(Items.GOLDEN_APPLE, 1, 0));
        add(forInv, 3, potion(PotionTypes.LONG_STRENGTH));
        add(forInv, 3, potion(PotionTypes.LONG_NIGHT_VISION));
        add(forInv, 5, new ItemStack(Items.GOLDEN_APPLE, 1, 1));
        add(forInv, 4, new ItemStack(ResearchStacks.item("itemPickThaumium")));
        add(forInv, 5, new ItemStack(ConfigBlocks.blockCustomPlant, 1, 1));
        add(forInv, 5, new ItemStack(ConfigBlocks.blockCustomPlant, 1, 1));
        t.put(0, forInv);
        ArrayList<Object[]> forMag = new ArrayList<>();
        add(forMag, 1, new ItemStack(ConfigItems.itemManaBean));
        for (int a = 0; a < 6; a++) add(forMag, 1, new ItemStack(ConfigItems.itemShard, 1, a));
        add(forMag, 1, new ItemStack(ConfigItems.itemResource, 1, 9));
        add(forMag, 2, new ItemStack(ConfigItems.itemResource, 1, 9));
        add(forMag, 2, potion(PotionTypes.REGENERATION));
        add(forMag, 2, potion(PotionTypes.HEALING));
        if (TC4Enchantments.HASTE != null) add(forMag, 3, book(TC4Enchantments.HASTE));
        add(forMag, 3, new ItemStack(Items.GOLDEN_APPLE, 1, 0));
        add(forMag, 3, potion(PotionTypes.STRONG_REGENERATION));
        add(forMag, 3, potion(PotionTypes.STRONG_HEALING));
        for (int a = 0; a < 7; a++) add(forMag, 4, new ItemStack(ConfigBlocks.blockCrystal, 1, a));
        add(forMag, 5, new ItemStack(Items.GOLDEN_APPLE, 1, 1));
        if (TC4Enchantments.REPAIR != null) add(forMag, 5, book(TC4Enchantments.REPAIR));
        add(forMag, 5, new ItemStack(ResearchStacks.item("itemFocusPouch")));
        add(forMag, 5, new ItemStack(ResearchStacks.item("itemFocusPech")));
        add(forMag, 5, new ItemStack(ResearchStacks.item("itemAmuletVis"), 1, 0));
        t.put(1, forMag);
        ArrayList<Object[]> forArc = new ArrayList<>();
        add(forArc, 1, new ItemStack(ConfigItems.itemManaBean));
        for (int a = 0; a < 15; a++) add(forArc, 1, new ItemStack(ConfigBlocks.blockCandle, 1, a));
        add(forArc, 2, new ItemStack(Items.GHAST_TEAR));
        add(forArc, 2, potion(PotionTypes.SWIFTNESS));
        add(forArc, 2, potion(PotionTypes.STRENGTH));
        add(forArc, 2, book(Enchantments.POWER));
        add(forArc, 3, new ItemStack(Items.EXPERIENCE_BOTTLE));
        add(forArc, 3, new ItemStack(ConfigItems.itemResource, 1, 9));
        add(forArc, 3, potion(PotionTypes.LONG_INVISIBILITY));
        add(forArc, 3, potion(PotionTypes.STRONG_REGENERATION));
        add(forArc, 3, new ItemStack(Items.GOLDEN_APPLE, 1, 0));
        add(forArc, 5, new ItemStack(Items.GOLDEN_APPLE, 1, 1));
        add(forArc, 4, new ItemStack(ResearchStacks.item("itemBootsThaumium")));
        add(forArc, 5, new ItemStack(ResearchStacks.item("itemRingRunic"), 1, 0));
        add(forArc, 5, book(Enchantments.FLAME));
        add(forArc, 5, book(Enchantments.INFINITY));
        t.put(2, forArc);
        tradeInventory = t;
        valuedItems = v;
    }
}
