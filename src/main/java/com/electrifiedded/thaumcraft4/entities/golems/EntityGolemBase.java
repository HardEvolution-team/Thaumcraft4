package com.electrifiedded.thaumcraft4.entities.golems;

import com.electrifiedded.thaumcraft4.Thaumcraft4;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaContainerItem;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.EntityUtils;
import com.electrifiedded.thaumcraft4.entities.InventoryMob;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAvoidCreeperSwell;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIDartAttack;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIGolemAttackOnCollide;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIHurtByTarget;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AINearestAttackableTarget;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AINearestButcherTarget;
import com.electrifiedded.thaumcraft4.entities.ai.fluid.*;
import com.electrifiedded.thaumcraft4.entities.ai.interact.*;
import com.electrifiedded.thaumcraft4.entities.ai.inventory.*;
import com.electrifiedded.thaumcraft4.entities.ai.misc.AIOpenDoor;
import com.electrifiedded.thaumcraft4.entities.ai.misc.AIReturnHome;
import com.electrifiedded.thaumcraft4.entities.projectile.EntityDart;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.util.InventoryUtils;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;

/**
 * TC4 EntityGolemBase. 1.7 DataWatcher ids → DataParameters: 16 carried, 17 owner, 18 toggles, 19 type, 20 decoration,
 * 21 core, 22 colors (hex string, 'h' = none), 23 upgrades (hex string, 'f' = none). TC4 "isAIEnabled false" (paused /
 * standing on a powered golem fetter) → {@link #updateEntityActionState} skips the AI tasks.
 * Item stacks keep the TC4 null convention ({@code itemCarried == null} = empty hands).
 */
public class EntityGolemBase extends EntityGolem implements IEntityAdditionalSpawnData {
    public static final int GUI_GOLEM = 0;
    private static final DataParameter<ItemStack> CARRIED = EntityDataManager.createKey(EntityGolemBase.class, DataSerializers.ITEM_STACK);
    private static final DataParameter<String> OWNER = EntityDataManager.createKey(EntityGolemBase.class, DataSerializers.STRING);
    private static final DataParameter<Byte> TOGGLES = EntityDataManager.createKey(EntityGolemBase.class, DataSerializers.BYTE);
    private static final DataParameter<Byte> TYPE = EntityDataManager.createKey(EntityGolemBase.class, DataSerializers.BYTE);
    private static final DataParameter<String> DECO = EntityDataManager.createKey(EntityGolemBase.class, DataSerializers.STRING);
    private static final DataParameter<Byte> CORE = EntityDataManager.createKey(EntityGolemBase.class, DataSerializers.BYTE);
    private static final DataParameter<String> COLORS = EntityDataManager.createKey(EntityGolemBase.class, DataSerializers.STRING);
    private static final DataParameter<String> UPGRADES = EntityDataManager.createKey(EntityGolemBase.class, DataSerializers.STRING);

    public InventoryMob inventory = new InventoryMob(this, 1);
    public ItemStack itemCarried;
    public FluidStack fluidCarried;
    public ItemStack itemWatched = null;
    public Aspect essentia;
    public int essentiaAmount;
    public boolean advanced = false;
    public int homeFacing = 0;
    public boolean paused = false;
    public boolean inactive = false;
    public boolean flag = false;
    public byte[] colors;
    public byte[] upgrades;
    public String decoration = "";
    public float bootup = -1.0F;
    public EnumGolemType golemType = EnumGolemType.WOOD;
    public int regenTimer = 0;
    protected ArrayList<Marker> markers = new ArrayList<>();
    public int action = 0;
    public int leftArm = 0;
    public int rightArm = 0;
    public int healing = 0;

    public EntityGolemBase(World world) {
        super(world);
        stepHeight = 1.0F;
        colors = new byte[]{-1};
        upgrades = new byte[]{-1};
        setSize(0.4F, 0.95F);
        PathNavigateGround nav = (PathNavigateGround) getNavigator();
        nav.setBreakDoors(true);
        nav.setEnterDoors(true);
        nav.setCanSwim(true);
        enablePersistence();
    }

    public EntityGolemBase(World world, EnumGolemType type, boolean adv) {
        this(world);
        golemType = type;
        advanced = adv;
        upgrades = new byte[golemType.upgrades + (advanced ? 1 : 0)];
        java.util.Arrays.fill(upgrades, (byte) -1);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0);
        getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(1.0);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.6);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(CARRIED, ItemStack.EMPTY);
        dataManager.register(OWNER, "");
        dataManager.register(TOGGLES, (byte) 0);
        dataManager.register(TYPE, (byte) 0);
        dataManager.register(DECO, "");
        dataManager.register(CORE, (byte) -1);
        dataManager.register(COLORS, "");
        dataManager.register(UPGRADES, "");
    }

    public boolean setupGolemInventory() {
        if (!ItemGolemCore.hasInventory(getCore())) return false;
        if (getCore() > -1) {
            int invSize;
            switch (getCore()) {
                case 3: case 4: case 6: invSize = 0; break;
                case 5: invSize = 1 + getUpgradeAmount(2); break;
                default: invSize = 6 + getUpgradeAmount(2) * 6;
            }
            InventoryMob inv2 = new InventoryMob(this, invSize);
            for (int a = 0; a < inventory.inventory.length && a < inv2.inventory.length; a++) inv2.inventory[a] = inventory.inventory[a];
            inventory = inv2;
        }
        byte[] old = colors;
        colors = new byte[inventory.slotCount];
        for (int a = 0; a < inventory.slotCount; a++) colors[a] = a < old.length ? old[a] : -1;
        return true;
    }

    public boolean setupGolem() {
        if (!world.isRemote) dataManager.set(TYPE, (byte) golemType.ordinal());
        boolean heavy = getGolemType() == EnumGolemType.STONE || getGolemType() == EnumGolemType.IRON || getGolemType() == EnumGolemType.THAUMIUM;
        setPathPriority(PathNodeType.WATER, heavy ? 0.0F : -1.0F);
        if (getGolemType().fireResist) isImmuneToFire = true;
        int bonus = getGolemDecoration().contains("H") ? 5 : 0;
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(getGolemType().health + bonus);
        int damage = 2 + getGolemStrength() + getUpgradeAmount(1);
        if (getGolemDecoration().contains("M")) damage += 2;
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(damage);
        tasks.taskEntries.clear();
        targetTasks.taskEntries.clear();
        if (getCore() > -1) tasks.addTask(0, new AIAvoidCreeperSwell(this));
        switch (getCore()) {
            case 0:
                tasks.addTask(0, new AIHomeReplace(this));
                tasks.addTask(1, new AIHomePlace(this));
                tasks.addTask(2, new AIHomeDrop(this));
                tasks.addTask(3, new AIFillTake(this));
                tasks.addTask(4, new AIFillGoto(this));
                break;
            case 1:
                tasks.addTask(0, new AIHomeReplace(this));
                tasks.addTask(1, new AIEmptyPlace(this));
                tasks.addTask(2, new AIEmptyDrop(this));
                tasks.addTask(3, new AIEmptyGoto(this));
                tasks.addTask(4, new AIHomeTake(this));
                break;
            case 2:
                tasks.addTask(0, new AIHomeReplace(this));
                tasks.addTask(1, new AIHomePlace(this));
                tasks.addTask(2, new AIItemPickup(this));
                break;
            case 3:
                tasks.addTask(2, new AIHarvestCrops(this));
                break;
            case 4:
                if (decoration.contains("R")) tasks.addTask(2, new AIDartAttack(this));
                tasks.addTask(3, new AIGolemAttackOnCollide(this));
                targetTasks.addTask(1, new AIHurtByTarget(this, false));
                targetTasks.addTask(2, new AINearestAttackableTarget(this, 0, true));
                break;
            case 5:
                tasks.addTask(1, new AILiquidEmpty(this));
                tasks.addTask(2, new AILiquidGather(this));
                tasks.addTask(3, new AILiquidGoto(this));
                break;
            case 6:
                tasks.addTask(1, new AIEssentiaEmpty(this));
                tasks.addTask(2, new AIEssentiaGather(this));
                tasks.addTask(3, new AIEssentiaGoto(this));
                break;
            case 7:
                tasks.addTask(2, new AIHarvestLogs(this));
                break;
            case 8:
                tasks.addTask(0, new AIHomeReplace(this));
                tasks.addTask(0, new AIUseItem(this));
                tasks.addTask(4, new AIHomeTake(this));
                break;
            case 9:
                if (decoration.contains("R")) tasks.addTask(2, new AIDartAttack(this));
                tasks.addTask(3, new AIGolemAttackOnCollide(this));
                targetTasks.addTask(1, new AINearestButcherTarget(this, 0, true));
                break;
            case 10:
                tasks.addTask(0, new AIHomeReplace(this));
                tasks.addTask(1, new AISortingPlace(this));
                tasks.addTask(3, new AISortingGoto(this));
                tasks.addTask(4, new AIHomeTakeSorting(this));
                break;
            case 11:
                tasks.addTask(2, new AIFish(this));
                break;
            default:
        }
        if (getCore() > -1) {
            tasks.addTask(5, new AIOpenDoor(this, true));
            tasks.addTask(6, new AIReturnHome(this));
            tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
            tasks.addTask(8, new EntityAILookIdle(this));
        }
        return true;
    }

    public int getCarryLimit() {
        int base = world.isRemote ? getGolemType().carry : golemType.carry;
        return base + Math.min(16, Math.max(4, base)) * getUpgradeAmount(1);
    }

    public int getFluidCarryLimit() {
        return MathHelper.floor(Math.sqrt(getCarryLimit())) * 1000;
    }

    @Override
    public float getAIMoveSpeed() {
        if (paused || inactive) return 0.0F;
        float speed = golemType.speed * (decoration.contains("B") ? 1.1F : 1.0F);
        if (decoration.contains("P")) speed *= 0.88F;
        speed *= 1.0F + getUpgradeAmount(0) * 0.15F;
        if (advanced) speed *= 1.1F;
        if (isInWater() && (getGolemType() == EnumGolemType.STONE || getGolemType() == EnumGolemType.IRON || getGolemType() == EnumGolemType.THAUMIUM)) speed *= 2.0F;
        return speed;
    }

    public void setup(int side) {
        homeFacing = side;
        setupGolem();
        setupGolemInventory();
    }

    public boolean isAIEnabledTC4() {
        return !paused && !inactive;
    }

    /** TC4 isAIEnabled() == false (paused in GUI / on a powered fetter): 1.12 skips updateEntityActionState when movement is blocked. */
    @Override
    protected boolean isMovementBlocked() {
        return super.isMovementBlocked() || !isAIEnabledTC4();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (action > 0) action--;
        if (leftArm > 0) leftArm--;
        if (rightArm > 0) rightArm--;
        if (healing > 0) healing--;
        BlockPos below = new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY) - 1, MathHelper.floor(posZ));
        IBlockState bs = below.getY() >= 0 ? world.getBlockState(below) : null;
        inactive = bs != null && bs.getBlock() == ConfigBlocks.blockCosmeticSolid && bs.getBlock().getMetaFromState(bs) == 10;
        if (!world.isRemote) {
            if (regenTimer > 0) {
                regenTimer--;
            } else {
                regenTimer = golemType.regenDelay;
                if (decoration.contains("F")) regenTimer = (int) (regenTimer * 0.66F);
                if (getHealth() < getMaxHealth()) {
                    world.setEntityState(this, (byte) 5);
                    heal(1.0F);
                }
            }
            BlockPos home = getHomePosition();
            if (getDistanceSq(home.getX(), home.getY(), home.getZ()) >= 2304.0 || isEntityInsideOpaqueBlock()) {
                for (int dy = 1; dy >= -1; dy--) {
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            BlockPos p = home.add(dx, dy, dz);
                            if (world.getBlockState(p.down()).isSideSolid(world, p.down(), net.minecraft.util.EnumFacing.UP) && !world.getBlockState(p).isNormalCube()) {
                                setLocationAndAngles(p.getX() + 0.5F, p.getY(), p.getZ() + 0.5F, rotationYaw, rotationPitch);
                                getNavigator().clearPath();
                                return;
                            }
                        }
                    }
                }
            }
        } else if (bootup > 0.0F && getCore() > -1) {
            bootup = bootup * (bootup / 33.1F);
            TC4Sounds.local(world, posX, posY, posZ, "cameraticks", bootup * 0.2F, bootup);
        }
    }

    public float getRange() {
        float dmod = 16 + getUpgradeAmount(3) * 4;
        if (decoration.contains("G")) dmod += Math.max(dmod * 0.1F, 1.0F);
        if (advanced) dmod += Math.max(dmod * 0.2F, 2.0F);
        return dmod;
    }

    public boolean isWithinHomeDistance(int x, int y, int z) {
        float dmod = getRange();
        return getHomePosition().distanceSq(x, y, z) < dmod * dmod;
    }

    @Override
    public boolean isWithinHomeDistanceFromPosition(BlockPos pos) {
        return isWithinHomeDistance(pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public void onDeath(DamageSource ds) {
        if (!world.isRemote) org.apache.logging.log4j.LogManager.getLogger("Thaumcraft").info("[Thaumcraft] " + this + " was killed by " + ds.getTrueSource() + " (" + ds.getDamageType() + ")");
        super.onDeath(ds);
    }

    @Override
    public void setFire(int t) {
        if (!golemType.fireResist) super.setFire(t);
    }

    @Override protected boolean canDespawn() { return false; }
    @Override protected void despawnEntity() {}
    @Override protected int decreaseAirSupply(int air) { return air; }

    public short getColors(int slot) {
        String s = dataManager.get(COLORS);
        if (slot < s.length()) return s.charAt(slot) == 'h' ? -1 : Short.parseShort("" + s.charAt(slot), 16);
        return -1;
    }

    private void syncColors() {
        StringBuilder s = new StringBuilder();
        for (byte c : colors) s.append(c == -1 ? "h" : Integer.toHexString(c));
        dataManager.set(COLORS, s.toString());
    }

    public void setColors(int slot, int color) {
        colors[slot] = (byte) color;
        syncColors();
    }

    public byte getUpgrade(int slot) {
        String s = dataManager.get(UPGRADES);
        if (slot < s.length()) {
            byte t = Byte.parseByte("" + s.charAt(slot), 16);
            return t == 15 ? -1 : t;
        }
        return -1;
    }

    public int getUpgradeAmount(int type) {
        int a = 0;
        for (byte b : upgrades) if (type == b) a++;
        return a;
    }

    private void syncUpgrades() {
        StringBuilder s = new StringBuilder();
        for (byte c : upgrades) s.append(c == -1 ? "f" : Integer.toHexString(c));
        dataManager.set(UPGRADES, s.toString());
    }

    public void setUpgrade(int slot, byte upgrade) {
        upgrades[slot] = upgrade;
        syncUpgrades();
    }

    public ArrayList<Byte> getColorsMatching(ItemStack match) {
        ArrayList<Byte> l = new ArrayList<>();
        if (inventory.inventory != null && inventory.inventory.length > 0) {
            boolean allNull = true;
            for (int a = 0; a < inventory.inventory.length; a++) {
                if (inventory.inventory[a] != null) allNull = false;
                if (InventoryUtils.areItemStacksEqual(inventory.inventory[a], match, checkOreDict(), ignoreDamage(), ignoreNBT())) l.add(colors[a]);
            }
            if (allNull) for (int a = 0; a < inventory.inventory.length; a++) l.add(colors[a]);
        }
        return l;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        BlockPos h = getHomePosition();
        nbt.setInteger("HomeX", h.getX());
        nbt.setInteger("HomeY", h.getY());
        nbt.setInteger("HomeZ", h.getZ());
        nbt.setByte("HomeFacing", (byte) homeFacing);
        nbt.setByte("GolemType", (byte) golemType.ordinal());
        nbt.setByte("Core", getCore());
        nbt.setString("Decoration", decoration);
        nbt.setByte("toggles", getTogglesValue());
        nbt.setBoolean("advanced", advanced);
        nbt.setByteArray("colors", colors);
        nbt.setByteArray("upgrades", upgrades);
        if (getCore() == 5 && fluidCarried != null) fluidCarried.writeToNBT(nbt);
        if (getCore() == 6 && essentia != null && essentiaAmount > 0) {
            nbt.setString("essentia", essentia.getTag());
            nbt.setByte("essentiaAmount", (byte) essentiaAmount);
        }
        NBTTagCompound c = new NBTTagCompound();
        if (itemCarried != null) itemCarried.writeToNBT(c);
        nbt.setTag("ItemCarried", c);
        nbt.setString("Owner", getOwnerName() == null ? "" : getOwnerName());
        NBTTagList tl = new NBTTagList();
        for (Marker l : markers) {
            NBTTagCompound m = new NBTTagCompound();
            m.setInteger("x", l.x);
            m.setInteger("y", l.y);
            m.setInteger("z", l.z);
            m.setInteger("dim", l.dim);
            m.setByte("side", l.side);
            m.setByte("color", l.color);
            tl.appendTag(m);
        }
        nbt.setTag("Markers", tl);
        nbt.setTag("Inventory", inventory.writeToNBT(new NBTTagList()));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        homeFacing = nbt.getByte("HomeFacing");
        setHomePosAndDistance(new BlockPos(nbt.getInteger("HomeX"), nbt.getInteger("HomeY"), nbt.getInteger("HomeZ")), 32);
        advanced = nbt.getBoolean("advanced");
        EnumGolemType t = EnumGolemType.getType(nbt.getByte("GolemType"));
        golemType = t == null ? EnumGolemType.WOOD : t;
        setCore(nbt.getByte("Core"));
        if (getCore() == 5) fluidCarried = FluidStack.loadFluidStackFromNBT(nbt);
        if (getCore() == 6) {
            essentia = Aspect.getAspect(nbt.getString("essentia"));
            if (essentia != null) essentiaAmount = nbt.getByte("essentiaAmount");
        }
        setTogglesValue(nbt.getByte("toggles"));
        itemCarried = InventoryUtils.n(new ItemStack(nbt.getCompoundTag("ItemCarried")));
        updateCarried();
        decoration = nbt.getString("Decoration");
        setGolemDecoration(decoration);
        String owner = nbt.getString("Owner");
        if (!owner.isEmpty()) setOwner(owner);
        markers.clear();
        NBTTagList list = nbt.getTagList("Markers", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound m = list.getCompoundTagAt(i);
            markers.add(new Marker(m.getInteger("x"), m.getInteger("y"), m.getInteger("z"), m.getInteger("dim"), m.getByte("side"), m.getByte("color")));
        }
        int ul = golemType.upgrades + (advanced ? 1 : 0);
        byte[] saved = nbt.getByteArray("upgrades");
        upgrades = new byte[ul];
        for (int a = 0; a < ul; a++) upgrades[a] = a < saved.length ? saved[a] : -1;
        syncUpgrades();
        setupGolem();
        setupGolemInventory();
        inventory.readFromNBT(nbt.getTagList("Inventory", 10));
        byte[] old = nbt.getByteArray("colors");
        colors = new byte[inventory.slotCount];
        for (int a = 0; a < inventory.slotCount; a++) colors[a] = a < old.length ? old[a] : -1;
        syncColors();
    }

    public String getOwnerName() { return dataManager.get(OWNER); }
    public void setOwner(String name) { dataManager.set(OWNER, name); }
    public void setMarkers(ArrayList<Marker> markers) { this.markers = markers; }

    public ArrayList<Marker> getMarkers() {
        validateMarkers();
        return markers;
    }

    protected void validateMarkers() {
        ArrayList<Marker> n = new ArrayList<>();
        for (Marker m : markers) if (m.dim == world.provider.getDimension()) n.add(m);
        markers = n;
    }

    public EntityLivingBase getOwner() {
        return world.getPlayerEntityByName(getOwnerName());
    }

    @Override
    protected void damageEntity(DamageSource ds, float amount) {
        if (ds.isFireDamage() && golemType.fireResist) return;
        if (ds == DamageSource.IN_WALL || ds == DamageSource.OUT_OF_WORLD) {
            BlockPos h = getHomePosition();
            setLocationAndAngles(h.getX() + 0.5, h.getY() + 0.5, h.getZ() + 0.5, 0.0F, 0.0F);
        }
        super.damageEntity(ds, amount);
    }

    public float getHealthPercentage() {
        return getHealth() / getMaxHealth();
    }

    public void setCarried(ItemStack stack) {
        itemCarried = InventoryUtils.n(stack);
        updateCarried();
    }

    public boolean hasSomething() { return inventory.hasSomething(); }

    public ItemStack getCarried() {
        if (itemCarried != null && itemCarried.getCount() <= 0) setCarried(null);
        return itemCarried;
    }

    public int getCarrySpace() {
        return itemCarried == null ? getCarryLimit()
                : Math.min(getCarryLimit() - itemCarried.getCount(), itemCarried.getMaxStackSize() - itemCarried.getCount());
    }

    public boolean[] getToggles() {
        byte b = getTogglesValue();
        boolean[] r = new boolean[8];
        for (int i = 0; i < 8; i++) r[i] = (b & (1 << i)) != 0;
        return r;
    }

    public byte getTogglesValue() { return dataManager.get(TOGGLES); }

    public void setToggle(int index, boolean tog) {
        boolean[] fz = getToggles();
        fz[index] = tog;
        int b = 0;
        for (int i = 0; i < 8; i++) if (fz[i]) b |= 1 << i;
        dataManager.set(TOGGLES, (byte) b);
    }

    public void setTogglesValue(byte tog) { dataManager.set(TOGGLES, tog); }
    public boolean canAttackHostiles() { return !getToggles()[1]; }
    public boolean canAttackAnimals() { return !getToggles()[2]; }
    public boolean canAttackPlayers() { return !getToggles()[3]; }
    public boolean canAttackCreepers() { return !getToggles()[4]; }
    public boolean checkOreDict() { return getToggles()[5]; }
    public boolean ignoreDamage() { return getToggles()[6]; }
    public boolean ignoreNBT() { return getToggles()[7]; }

    public EnumGolemType getGolemType() {
        EnumGolemType t = EnumGolemType.getType(dataManager.get(TYPE));
        return t == null ? EnumGolemType.STRAW : t;
    }

    public int getGolemStrength() { return getGolemType().strength + getUpgradeAmount(1); }
    public void setCore(byte core) { dataManager.set(CORE, core); }
    public byte getCore() { return dataManager.get(CORE); }
    public String getGolemDecoration() { return dataManager.get(DECO); }
    public void setGolemDecoration(String s) { dataManager.set(DECO, decoration); }

    public ItemStack getCarriedForDisplay() {
        ItemStack s = dataManager.get(CARRIED);
        return s.isEmpty() ? null : s;
    }

    public void updateCarried() {
        ItemStack disp = ItemStack.EMPTY;
        if (itemCarried != null) {
            disp = itemCarried.copy();
        } else if (getCore() == 5 && fluidCarried != null && fluidCarried.amount > 0) {
            disp = FluidUtil.getFilledBucket(new FluidStack(fluidCarried, 1000));
        } else if (getCore() == 6 && ConfigItems.itemJarFilled != null) {
            disp = new ItemStack(ConfigItems.itemJarFilled);
            int amt = (int) (64.0F * ((float) essentiaAmount / getCarryLimit()));
            if (essentia != null && essentiaAmount > 0) ((IEssentiaContainerItem) disp.getItem()).setAspects(disp, new AspectList().add(essentia, amt));
        }
        dataManager.set(CARRIED, disp);
    }

    @Override protected float getSoundVolume() { return 0.1F; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        dropStuff();
    }

    public void dropStuff() {
        if (!world.isRemote && itemCarried != null) entityDropItem(itemCarried, 0.5F);
    }

    protected boolean addDecoration(String type, ItemStack stack) {
        if (decoration.contains(type)) return false;
        if ((type.equals("F") || type.equals("H")) && (decoration.contains("F") || decoration.contains("H"))) return false;
        if ((type.equals("G") || type.equals("V")) && (decoration.contains("G") || decoration.contains("V"))) return false;
        if ((type.equals("B") || type.equals("P")) && (decoration.contains("P") || decoration.contains("B"))) return false;
        decoration = decoration + type;
        if (!world.isRemote) {
            setGolemDecoration(decoration);
            stack.shrink(1);
            TC4Sounds.atEntity(this, "cameraclack", 1.0F, 1.0F);
        }
        setupGolem();
        return true;
    }

    public boolean customInteraction(EntityPlayer player, EnumHand hand) {
        ItemStack held = player.getHeldItem(hand);
        if (!held.isEmpty() && held.getItem() == ConfigItems.itemGolemBell) return false;
        if (!held.isEmpty() && held.getItem() == ConfigItems.itemGolemDecoration) {
            addDecoration(ItemGolemDecoration.getDecoChar(held.getMetadata()), held);
            player.swingArm(hand);
            return false;
        }
        if (!held.isEmpty() && held.getItem() == Items.COOKIE) {
            held.shrink(1);
            player.swingArm(hand);
            for (int i = 0; i < 3; i++) {
                world.spawnParticle(EnumParticleTypes.HEART, posX + rand.nextFloat() * width * 2.0F - width, posY + 0.5 + rand.nextFloat() * height,
                        posZ + rand.nextFloat() * width * 2.0F - width, rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02);
                playSound(SoundEvents.ENTITY_GENERIC_EAT, 0.3F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
                // TC4 applied speed only on the client (bug: never reached the server); applied on the server here
                if (!world.isRemote) {
                    int duration = 600;
                    PotionEffect cur = getActivePotionEffect(MobEffects.SPEED);
                    if (cur != null && cur.getDuration() < 2400) duration += cur.getDuration();
                    addPotionEffect(new PotionEffect(MobEffects.SPEED, duration, 0));
                }
            }
            heal(5.0F);
            return false;
        }
        if (getCore() > -1 && ItemGolemCore.hasGUI(getCore()) && (held.isEmpty() || !(held.getItem() instanceof ItemWandCasting)) && !world.isRemote) {
            player.openGui(Thaumcraft4.instance, GUI_GOLEM, world, getEntityId(), 0, 0);
        }
        return false;
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (player.isSneaking()) return false;
        ItemStack held = player.getHeldItem(hand);
        if (getCore() > -1 && !held.isEmpty() && held.getItem() == ConfigItems.itemGolemBell) return false;
        if (getCore() == -1 && !held.isEmpty() && held.getItem() == ConfigItems.itemGolemCore && held.getMetadata() != 100) {
            setCore((byte) held.getMetadata());
            setupGolem();
            setupGolemInventory();
            held.shrink(1);
            TC4Sounds.atEntity(this, "upgrade", 0.5F, 1.0F);
            player.swingArm(hand);
            world.setEntityState(this, (byte) 7);
            return true;
        }
        if (!held.isEmpty() && held.getItem() == ConfigItems.itemGolemUpgrade) {
            for (int a = 0; a < upgrades.length; a++) {
                if (getUpgrade(a) == -1 && getUpgradeAmount(held.getMetadata()) < 2) {
                    setUpgrade(a, (byte) held.getMetadata());
                    setupGolem();
                    setupGolemInventory();
                    held.shrink(1);
                    TC4Sounds.atEntity(this, "upgrade", 0.5F, 1.0F);
                    player.swingArm(hand);
                    return true;
                }
            }
            return false;
        }
        return customInteraction(player, hand);
    }

    public int getActionTimer() { return 3 - Math.abs(action - 3); }

    public void startActionTimer() {
        if (action == 0) {
            action = 6;
            world.setEntityState(this, (byte) 4);
        }
    }

    public void startLeftArmTimer() {
        if (leftArm == 0) {
            leftArm = 5;
            world.setEntityState(this, (byte) 6);
        }
    }

    public void startRightArmTimer() {
        if (rightArm == 0) {
            rightArm = 5;
            world.setEntityState(this, (byte) 8);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleStatusUpdate(byte id) {
        if (id == 4) action = 6;
        else if (id == 5) {
            healing = 5;
            int bonus = getGolemDecoration().contains("H") ? 5 : 0;
            getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(getGolemType().health + bonus);
        } else if (id == 6) leftArm = 5;
        else if (id == 8) rightArm = 5;
        else if (id == 7) bootup = 33.0F;
        else super.handleStatusUpdate(id);
    }

    @Override
    public EntityLivingBase getAttackTarget() {
        EntityLivingBase e = super.getAttackTarget();
        return e != null && !e.isEntityAlive() ? null : e;
    }

    @Override
    public int getTotalArmorValue() {
        int v = super.getTotalArmorValue() + golemType.armor;
        if (decoration.contains("V")) v++;
        if (decoration.contains("P")) v += 4;
        return Math.min(v, 20);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        float f = (float) getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        int i = 0;
        if (target instanceof EntityLivingBase) {
            f += EnchantmentHelper.getModifierForCreature(getHeldItemMainhand(), ((EntityLivingBase) target).getCreatureAttribute());
            i += EnchantmentHelper.getKnockbackModifier(this);
        }
        boolean hit = target.attackEntityFrom(DamageSource.causeMobDamage(this), f);
        if (hit) {
            if (decoration.contains("V") && target instanceof EntityLivingBase) EntityUtils.setRecentlyHit((EntityLivingBase) target, 100);
            if (i > 0) {
                target.addVelocity(-MathHelper.sin(rotationYaw * (float) Math.PI / 180.0F) * i * 0.5F, 0.1, MathHelper.cos(rotationYaw * (float) Math.PI / 180.0F) * i * 0.5F);
                motionX *= 0.6;
                motionZ *= 0.6;
            }
            int j = EnchantmentHelper.getFireAspectModifier(this) + getUpgradeAmount(2);
            if (j > 0) target.setFire(j * 4);
            if (target instanceof EntityLivingBase) EnchantmentHelper.applyThornEnchantments((EntityLivingBase) target, this);
            EnchantmentHelper.applyArthropodEnchantments(this, target);
        }
        return hit;
    }

    @Override
    public boolean attackEntityFrom(DamageSource ds, float amount) {
        paused = false;
        if (ds == DamageSource.CACTUS) return false;
        if (getGolemType() == EnumGolemType.THAUMIUM && ds == DamageSource.MAGIC) amount *= 0.5F;
        Entity src = ds.getImmediateSource();
        if (src != null && getUpgradeAmount(5) > 0 && src.getEntityId() != getEntityId()) {
            src.attackEntityFrom(DamageSource.causeThornsDamage(this), getUpgradeAmount(5) * 2 + rand.nextInt(2 * getUpgradeAmount(5)));
            src.playSound(SoundEvents.ENCHANT_THORNS_HIT, 0.5F, 1.0F);
        }
        return super.attackEntityFrom(ds, amount);
    }

    @Override
    public boolean canAttackClass(Class<? extends EntityLivingBase> c) {
        return EntityVillager.class != c && EntityGolemBase.class != c && EntityBat.class != c;
    }

    public boolean isValidTarget(Entity target) {
        if (!target.isEntityAlive()) return false;
        if (target instanceof EntityPlayer && target.getName().equals(getOwnerName())) return false;
        if (!isWithinHomeDistance(MathHelper.floor(target.posX), MathHelper.floor(target.posY), MathHelper.floor(target.posZ))) return false;
        boolean animal = (target instanceof EntityAnimal || target instanceof IAnimals) && !(target instanceof IMob)
                && (!(target instanceof EntityTameable) || !((EntityTameable) target).isTamed()) && !(target instanceof EntityGolem);
        if (getCore() == 9) {
            return animal && !(target instanceof EntityAnimal && ((EntityAnimal) target).isChild());
        }
        if (canAttackCreepers() && getUpgradeAmount(4) > 0 && target instanceof EntityCreeper) return true;
        if (canAttackHostiles() && (target instanceof EntityMob || target instanceof IMob) && !(target instanceof EntityCreeper)) return true;
        if (canAttackAnimals() && getUpgradeAmount(4) > 0 && animal) return true;
        return canAttackPlayers() && getUpgradeAmount(4) > 0 && target instanceof EntityPlayer;
    }

    public void attackEntityWithRangedAttack(EntityLivingBase target) {
        EntityDart dart = new EntityDart(world, this, target, 1.6F, 7.0F - getUpgradeAmount(3) * 1.75F);
        float f = (float) getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        dart.setDamage(f * 0.4F);
        TC4Sounds.atEntity(this, "golemironshoot", 0.5F, 1.0F / (getRNG().nextFloat() * 0.4F + 0.6F));
        world.spawnEntity(dart);
        startLeftArmTimer();
    }

    public int getAttackSpeed() { return 20 - (advanced ? 2 : 0); }

    @Override protected SoundEvent getAmbientSound() { return TC4Sounds.get("cameraclack"); }
    @Override protected SoundEvent getHurtSound(DamageSource ds) { return TC4Sounds.get("cameraclack"); }
    @Override protected SoundEvent getDeathSound() { return TC4Sounds.get("cameraclack"); }
    @Override public EnumCreatureAttribute getCreatureAttribute() { return EnumCreatureAttribute.UNDEFINED; }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeByte(getCore());
        data.writeBoolean(advanced);
        data.writeByte(inventory.slotCount);
        data.writeByte(upgrades.length);
        for (byte b : upgrades) data.writeByte(b);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        try {
            setCore(data.readByte());
            advanced = data.readBoolean();
            if (getCore() >= 0) bootup = 0.0F;
            inventory = new InventoryMob(this, data.readByte());
            colors = new byte[inventory.slotCount];
            java.util.Arrays.fill(colors, (byte) -1);
            upgrades = new byte[data.readByte()];
            for (int a = 0; a < upgrades.length; a++) upgrades[a] = data.readByte();
            int bonus = getGolemDecoration().contains("H") ? 5 : 0;
            getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(getGolemType().health + bonus);
        } catch (Exception ignored) {
        }
    }

    @Override
    public String getName() {
        return hasCustomName() ? getCustomNameTag() : I18n.translateToLocal("item.ItemGolemPlacer." + getGolemType().ordinal() + ".name");
    }
}
