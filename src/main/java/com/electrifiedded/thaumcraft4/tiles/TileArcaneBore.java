package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.IRepairable;
import com.electrifiedded.thaumcraft4.api.IRepairableExtended;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler;
import com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType;
import com.electrifiedded.thaumcraft4.api.wands.IWandable;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import com.electrifiedded.thaumcraft4.enchantment.TC4Enchantments;
import com.electrifiedded.thaumcraft4.items.equipment.ItemElementalPickaxe;
import com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusExcavation;
import com.electrifiedded.thaumcraft4.network.MsgBoreDig;
import com.electrifiedded.thaumcraft4.research.AspectMath;
import com.electrifiedded.thaumcraft4.util.InventoryUtils;
import com.electrifiedded.thaumcraft4.util.SpecialMining;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.mojang.authlib.GameProfile;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * TC4 TileArcaneBore (wooden device meta 5): digs a spiral of blocks in front of it (focus of Excavation + pickaxe), output goes into the
 * inventory / on the floor at the bore base. The beams and dig particles are simplified until the FX stage (14.3).
 */
public class TileArcaneBore extends TileThaumcraft implements IInventory, IWandable {
    public int spiral = 0;
    public float currentRadius = 0.0F;
    public int maxRadius = 2;
    public float vRadX, vRadZ, tRadX, tRadZ, mRadX, mRadZ;
    private int count = 0;
    public int topRotation = 0;
    long soundDelay = 0L;
    int beamlength = 0;
    /** client beam hook (14.3): (bore, target x/y/z, impact) */
    public interface BeamFx { void beams(TileArcaneBore bore, double bx, double by, double bz, int impact); }
    public static BeamFx beamFx = (b, x, y, z, i) -> { };
    public Object beam1, beam2;
    TileArcaneBoreBase base = null;
    private final NonNullList<ItemStack> contents = NonNullList.withSize(2, ItemStack.EMPTY);
    public int rotX, rotZ, tarX, tarZ, speedX, speedZ;
    public boolean hasFocus = false, hasPickaxe = false;
    int lastX, lastZ, lastY;
    boolean toDig = false;
    int digX, digZ, digY;
    IBlockState digState = Blocks.AIR.getDefaultState();
    float radInc = 0.0F;
    int paused = 100, maxPause = 100;
    long repairCounter = 0L;
    boolean first = true;
    public EnumFacing orientation = EnumFacing.UP;
    public EnumFacing baseOrientation = EnumFacing.UP;
    FakePlayer fakePlayer = null;
    private AspectList repairCost = new AspectList();
    private final AspectList currentRepairVis = new AspectList();
    public int fortune = 0, speed = 0, area = 0;
    int blockCount = 0;
    private float speedyTime;

    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        if (!world.isRemote && speedyTime < 20.0F) {
            speedyTime += VisNetHandler.drainVis(world, pos.getX(), pos.getY(), pos.getZ(), Aspect.ENTROPY, 100) / 5.0F;
            if (speedyTime < 20.0F && base != null && base.drawEssentia()) speedyTime += 20.0F;
        }
        if (!world.isRemote && fakePlayer == null) fakePlayer = FakePlayerFactory.get((WorldServer) world, new GameProfile((UUID) null, "FakeThaumcraftBore"));
        if (world.isRemote && first) { setOrientation(orientation, true); first = false; }

        if (rotX < tarX) { rotX += speedX; if (rotX < tarX) speedX++; else speedX = (int) (speedX / 3.0F); }
        else if (rotX > tarX) { rotX += speedX; if (rotX > tarX) speedX--; else speedX = (int) (speedX / 3.0F); }
        else speedX = 0;
        if (rotZ < tarZ) { rotZ += speedZ; if (rotZ < tarZ) speedZ++; else speedZ = (int) (speedZ / 3.0F); }
        else if (rotZ > tarZ) { rotZ += speedZ; if (rotZ > tarZ) speedZ--; else speedZ = (int) (speedZ / 3.0F); }
        else speedZ = 0;

        if (gettingPower() && areItemsValid()) dig();
        else if (world.isRemote) {
            if (topRotation % 90 != 0) topRotation += Math.min(10, 90 - topRotation % 90);
            vRadX *= 0.9F;
            vRadZ *= 0.9F;
        }

        if (!world.isRemote && hasPickaxe && !getStackInSlot(1).isEmpty()) {
            if (repairCounter++ % 40L == 0L && getStackInSlot(1).isItemDamaged()) doRepair(getStackInSlot(1), fakePlayer);
            if (repairCost != null && repairCost.size() > 0 && repairCounter % 5L == 0L) {
                for (Aspect a : repairCost.getAspects())
                    if (currentRepairVis.getAmount(a) < repairCost.getAmount(a))
                        currentRepairVis.add(a, VisNetHandler.drainVis(world, pos.getX(), pos.getY(), pos.getZ(), a, repairCost.getAmount(a)));
            }
            fakePlayer.ticksExisted = (int) repairCounter;
            try { getStackInSlot(1).updateAnimation(world, fakePlayer, 0, true); } catch (Exception ignored) {}
        }
    }

    private void doRepair(ItemStack is, EntityPlayer player) {
        int level = Math.min(2, EnchantmentHelper.getEnchantmentLevel(TC4Enchantments.REPAIR, is));
        if (level <= 0) return;
        if (is.getItem() instanceof IRepairable) {
            AspectList cost = AspectGenerator.getAspects(is);
            if (cost == null || cost.size() == 0) return;
            cost = AspectMath.reduceToPrimals(cost);
            for (Aspect a : cost.getAspects()) if (a != null) repairCost.merge(a, (int) Math.sqrt(cost.getAmount(a) * 2) * level);
            boolean doIt = true;
            if (is.getItem() instanceof IRepairableExtended ext) doIt = ext.doRepair(is, player, level);
            if (doIt) for (Aspect a : repairCost.getAspects()) if (currentRepairVis.getAmount(a) < repairCost.getAmount(a)) { doIt = false; break; }
            if (doIt) {
                for (Aspect a : repairCost.getAspects()) currentRepairVis.reduce(a, repairCost.getAmount(a));
                is.damageItem(-level, player);
                markDirty();
            }
        } else repairCost = new AspectList();
    }

    private boolean areItemsValid() {
        boolean notNearBroken = !(hasPickaxe && getStackInSlot(1).getItemDamage() + 1 >= getStackInSlot(1).getMaxDamage());
        return hasFocus && hasPickaxe && getStackInSlot(1).isItemStackDamageable() && notNearBroken;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        fortune = 0;
        area = 0;
        speed = 0;
        ItemStack f = getStackInSlot(0);
        if (f.getItem() instanceof ItemFocusExcavation fe) {
            fortune = fe.getUpgradeLevel(f, FocusUpgradeType.treasure);
            area = fe.getUpgradeLevel(f, FocusUpgradeType.enlarge);
            speed += fe.getUpgradeLevel(f, FocusUpgradeType.potency);
            hasFocus = true;
        } else hasFocus = false;
        ItemStack p = getStackInSlot(1);
        if (p.getItem() instanceof ItemPickaxe) {
            hasPickaxe = true;
            int fo = EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, p);
            if (fo > fortune) fortune = fo;
            speed += EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, p);
        } else hasPickaxe = false;
    }

    private boolean silkFocus() {
        ItemStack f = getStackInSlot(0);
        return f.getItem() instanceof ItemFocusExcavation fe && fe.isUpgradedWith(f, FocusUpgradeType.silktouch);
    }

    private boolean dowsing() {
        ItemStack f = getStackInSlot(0);
        return getStackInSlot(1).getItem() instanceof ItemElementalPickaxe || (f.getItem() instanceof ItemFocusBasic fb && fb.isUpgradedWith(f, ItemFocusExcavation.dowsing));
    }

    private void dig() {
        if (rotX != tarX || rotZ != tarZ) {
            if (world.isRemote) {
                if (topRotation % 90 != 0) topRotation += Math.min(10, 90 - topRotation % 90);
                vRadX *= 0.9F;
                vRadZ *= 0.9F;
            }
            return;
        }
        if (!world.isRemote) serverDig(); else clientAnim();
    }

    private void serverDig() {
        boolean dug = false;
        if (base == null && world.getTileEntity(pos.add(0, baseOrientation.getOpposite().getYOffset(), 0)) instanceof TileArcaneBoreBase b) base = b;
        if (--count > 0) return;
        if (toDig) {
            toDig = false;
            BlockPos dp = new BlockPos(digX, digY, digZ);
            IBlockState st = world.getBlockState(dp);
            Block bi = st.getBlock();
            if (!bi.isAir(st, world, dp)) {
                int tfortune = fortune;
                boolean silk = false;
                if (EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, getStackInSlot(1)) > 0 && bi.canSilkHarvest(world, dp, st, fakePlayer)) { silk = true; tfortune = 0; }
                if (!silk && silkFocus() && bi.canSilkHarvest(world, dp, st, fakePlayer)) { silk = true; tfortune = 0; }
                world.addBlockEvent(pos, ConfigBlocks.blockWoodenDevice, 99, Block.getIdFromBlock(bi) + ((bi.getMetaFromState(st) & 15) << 12));
                List<ItemStack> items = new ArrayList<>();
                if (silk) {
                    Item it = Item.getItemFromBlock(bi);
                    if (it != net.minecraft.init.Items.AIR) items.add(new ItemStack(it, 1, bi.damageDropped(st)));
                } else {
                    NonNullList<ItemStack> d = NonNullList.create();
                    bi.getDrops(d, world, dp, st, tfortune);
                    items.addAll(d);
                }
                for (EntityItem e : world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(dp, dp.add(1, 1, 1)).grow(1.0))) {
                    items.add(e.getItem().copy());
                    e.setDead();
                }
                for (ItemStack is : items) {
                    ItemStack dropped = is.copy();
                    if (!silk && dowsing()) dropped = SpecialMining.find(is, 0.2F + tfortune * 0.075F, world.rand);
                    if (base == null) continue;
                    TileEntity inv = world.getTileEntity(base.getPos().offset(base.orientation));
                    ItemStack rest = dropped;
                    if (inv instanceof IInventory ii && base.orientation.getAxis().isHorizontal())
                        rest = InventoryUtils.placeItemStackIntoInventory(dropped, ii, base.orientation.getOpposite().getIndex(), true);
                    if (rest != null && !rest.isEmpty()) {
                        EntityItem ei = new EntityItem(world, pos.getX() + 0.5 + base.orientation.getXOffset() * 0.66, pos.getY() + 0.4 + baseOrientation.getOpposite().getYOffset(),
                                pos.getZ() + 0.5 + base.orientation.getZOffset() * 0.66, rest.copy());
                        ei.motionX = 0.075F * base.orientation.getXOffset();
                        ei.motionY = 0.025F;
                        ei.motionZ = 0.075F * base.orientation.getZOffset();
                        world.spawnEntity(ei);
                    }
                }
            }
            ItemStack pick = getStackInSlot(1);
            if (!pick.isEmpty() && pick.attemptDamageItem(1, world.rand, null)) setInventorySlotContents(1, ItemStack.EMPTY);
            else setInventorySlotContents(1, pick);
            world.setBlockToAir(new BlockPos(digX, digY, digZ));
            if (base != null) lampLight();
            dug = true;
        }
        findNextBlockToDig();
        if (dug && speedyTime > 0.0F) speedyTime--;
    }

    /** a nearby Arcane Lamp beside the base lights the tunnel: invisible light blocks along the bore axis */
    private void lampLight() {
        for (int lb = 2; lb < 6; lb++) {
            EnumFacing d = EnumFacing.byIndex(lb);
            if (world.getTileEntity(base.getPos().offset(d)) instanceof TileArcaneLamp) {
                int dd = world.rand.nextInt(32) * 2;
                int xx = pos.getX() + orientation.getXOffset() + orientation.getXOffset() * dd;
                int yy = pos.getY() + orientation.getYOffset() + orientation.getYOffset() * dd;
                int zz = pos.getZ() + orientation.getZOffset() + orientation.getZOffset() * dd;
                int p = dd / 2 % 4;
                if (orientation.getXOffset() != 0) zz += p == 0 ? 3 : (p != 1 && p != 3 ? -3 : 0);
                else xx += p == 0 ? 3 : (p != 1 && p != 3 ? -3 : 0);
                if (p == 3 && orientation.getYOffset() == 0) yy -= 2;
                BlockPos lp = new BlockPos(xx, yy, zz);
                if (world.isAirBlock(lp) && world.getBlockState(lp).getBlock() != ConfigBlocks.blockAiry && world.getLightFromNeighbors(lp) < 15)
                    world.setBlockState(lp, LegacyMetaBlock.state(ConfigBlocks.blockAiry, 3), 3);
                break;
            }
        }
    }

    private void clientAnim() {
        paused++;
        if (world.isAirBlock(pos)) { invalidate(); return; }
        if (paused < maxPause && soundDelay < System.currentTimeMillis()) {
            soundDelay = System.currentTimeMillis() + 1200L + world.rand.nextInt(100);
            TC4Sounds.local(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, "rumble", 0.25F, 0.9F + world.rand.nextFloat() * 0.2F);
        }
        if (beamlength > 0 && paused > maxPause) beamlength--;
        if (toDig) {
            paused = 0;
            beamlength = 64;
            IBlockState st = world.getBlockState(new BlockPos(digX, digY, digZ));
            maxPause = 10 + Math.max(10 - speed, (int) (st.getBlockHardness(world, new BlockPos(digX, digY, digZ)) * 2.0F) - speed * 2);
            if (speedyTime <= 0.0F) maxPause *= 4;
            toDig = false;
            double xd = pos.getX() + 0.5 - (digX + 0.5), yd = pos.getY() + 0.5 - (digY + 0.5), zd = pos.getZ() + 0.5 - (digZ + 0.5);
            double h = MathHelper.sqrt(xd * xd + zd * zd);
            float rx = (float) (Math.atan2(zd, xd) * 180.0 / Math.PI);
            float rz = (float) (-(Math.atan2(yd, h) * 180.0 / Math.PI)) + 90.0F;
            tRadX = MathHelper.wrapDegrees((float) rotX) + rx;
            if (orientation.getIndex() == 5) {
                if (tRadX > 180.0F) tRadX -= 360.0F;
                if (tRadX < -180.0F) tRadX += 360.0F;
            }
            tRadZ = rz - rotZ;
            if (orientation.getIndex() <= 1) {
                tRadZ += 180.0F;
                if (vRadX - tRadX >= 180.0F) vRadX -= 360.0F;
                if (vRadX - tRadX <= -180.0F) vRadX += 360.0F;
            }
            mRadX = Math.abs((vRadX - tRadX) / 6.0F);
            mRadZ = Math.abs((vRadZ - tRadZ) / 6.0F);
            if (speedyTime > 0.0F) speedyTime--;
        }
        if (paused < maxPause) {
            if (vRadX < tRadX) vRadX += mRadX; else if (vRadX > tRadX) vRadX -= mRadX;
            if (vRadZ < tRadZ) vRadZ += mRadZ; else if (vRadZ > tRadZ) vRadZ -= mRadZ;
        } else { vRadX *= 0.9F; vRadZ *= 0.9F; }
        mRadX *= 0.9F;
        mRadZ *= 0.9F;
        float vx = rotX + 90 - vRadX, vz = rotZ + 90 - vRadZ;
        float dX = MathHelper.sin(vx / 180.0F * (float) Math.PI) * MathHelper.cos(vz / 180.0F * (float) Math.PI);
        float dZ = MathHelper.cos(vx / 180.0F * (float) Math.PI) * MathHelper.cos(vz / 180.0F * (float) Math.PI);
        float dY = MathHelper.sin(vz / 180.0F * (float) Math.PI);
        Vec3d from = new Vec3d(pos.getX() + 0.5 + dX, pos.getY() + 0.5 + dY, pos.getZ() + 0.5 + dZ);
        Vec3d to = new Vec3d(pos.getX() + 0.5 + dX * beamlength, pos.getY() + 0.5 + dY * beamlength, pos.getZ() + 0.5 + dZ * beamlength);
        RayTraceResult mop = world.rayTraceBlocks(from, to, false, true, false);
        if (mop != null && paused < maxPause && !world.isAirBlock(mop.getBlockPos())) boreDigFx(mop.getBlockPos(), world.getBlockState(mop.getBlockPos()), 1);
        topRotation += beamlength / 6;
        if (beamlength > 0 && paused < maxPause) {
            double bx = mop != null ? mop.hitVec.x : to.x, by = mop != null ? mop.hitVec.y : to.y, bz = mop != null ? mop.hitVec.z : to.z;
            beamFx.beams(this, bx, by, bz, mop != null && !world.isAirBlock(mop.getBlockPos()) ? 3 : 0);
        }
        if (world.isAirBlock(new BlockPos(digX, digY, digZ)) && digState.getBlock() != Blocks.AIR) {
            SoundType sn = digState.getBlock().getSoundType(digState, world, new BlockPos(digX, digY, digZ), null);
            world.playSound(digX + 0.5F, digY + 0.5F, digZ + 0.5F, sn.getBreakSound(), SoundCategory.BLOCKS, (sn.getVolume() + 1.0F) / 2.0F, sn.getPitch() * 0.8F, false);
            boreDigFx(new BlockPos(digX, digY, digZ), digState, 10);
            digState = Blocks.AIR.getDefaultState();
        }
    }

    /** TC4 proxy.boreDigFx: block crack particles flying towards the bore nozzle (vanilla particles until 14.3) */
    private void boreDigFx(BlockPos at, IBlockState st, int n) {
        for (int i = 0; i < n; i++) {
            double tx = pos.getX() + orientation.getXOffset() + 0.5 - (at.getX() + 0.5), ty = pos.getY() + orientation.getYOffset() + 0.5 - (at.getY() + 0.5), tz = pos.getZ() + orientation.getZOffset() + 0.5 - (at.getZ() + 0.5);
            double len = Math.max(1.0, Math.sqrt(tx * tx + ty * ty + tz * tz));
            world.spawnParticle(EnumParticleTypes.BLOCK_CRACK, at.getX() + world.rand.nextFloat(), at.getY() + world.rand.nextFloat(), at.getZ() + world.rand.nextFloat(),
                    tx / len * 0.3, ty / len * 0.3, tz / len * 0.3, Block.getStateId(st));
        }
    }

    private void findNextBlockToDig() {
        if (radInc == 0.0F) radInc = (maxRadius + area) / 360.0F;
        int x = lastX, z = lastZ, y = lastY;
        while (x == lastX && z == lastZ && y == lastY) {
            spiral += 2;
            if (spiral >= 360) spiral -= 360;
            currentRadius += radInc;
            if (currentRadius > maxRadius + area || currentRadius < -(maxRadius + area)) radInc *= -1.0F;
            double[] v = {0.0, currentRadius, 0.0};
            v = rotZ(v, spiral / 180.0F * (float) Math.PI);
            v = rotY(v, (float) (Math.PI / 2) * orientation.getXOffset());
            v = rotX(v, (float) (Math.PI / 2) * orientation.getYOffset());
            x = MathHelper.floor(pos.getX() + orientation.getXOffset() + 0.5 + v[0]);
            y = MathHelper.floor(pos.getY() + orientation.getYOffset() + 0.5 + v[1]);
            z = MathHelper.floor(pos.getZ() + orientation.getZOffset() + 0.5 + v[2]);
        }
        lastX = x; lastZ = z; lastY = y;
        x += orientation.getXOffset(); y += orientation.getYOffset(); z += orientation.getZOffset();
        for (int depth = 0; depth < 64; depth++) {
            x += orientation.getXOffset(); y += orientation.getYOffset(); z += orientation.getZOffset();
            BlockPos p = new BlockPos(x, y, z);
            IBlockState st = world.getBlockState(p);
            Block block = st.getBlock();
            if (st.getBlockHardness(world, p) < 0.0F) break;
            if (!world.isAirBlock(p) && block.canCollideCheck(st, false) && st.getCollisionBoundingBox(world, p) != null) {
                digX = x; digY = y; digZ = z;
                if (++blockCount > 2) blockCount = 0;
                count = Math.max(10 - speed, (int) (st.getBlockHardness(world, p) * 2.0F) - speed * 2);
                if (speedyTime < 1.0F) count *= 4;
                toDig = true;
                Vec3d a = new Vec3d(pos.getX() + 0.5 + orientation.getXOffset(), pos.getY() + 0.5 + orientation.getYOffset(), pos.getZ() + 0.5 + orientation.getZOffset());
                Vec3d b = new Vec3d(digX + 0.5, digY + 0.5, digZ + 0.5);
                RayTraceResult mop = world.rayTraceBlocks(a, b, false, true, false);
                if (mop != null && mop.typeOfHit == RayTraceResult.Type.BLOCK) {
                    BlockPos mp = mop.getBlockPos();
                    IBlockState ms = world.getBlockState(mp);
                    if (ms.getBlockHardness(world, mp) > -1.0F && ms.getCollisionBoundingBox(world, mp) != null) {
                        count = Math.max(10 - speed, (int) (ms.getBlockHardness(world, mp) * 2.0F) - speed * 2);
                        if (speedyTime < 1.0F) count *= 4;
                        digX = mp.getX(); digY = mp.getY(); digZ = mp.getZ();
                    }
                }
                sendDigEvent();
                break;
            }
        }
    }

    private static double[] rotX(double[] v, float a) { float c = MathHelper.cos(a), s = MathHelper.sin(a); return new double[]{v[0], v[1] * c + v[2] * s, v[2] * c - v[1] * s}; }
    private static double[] rotY(double[] v, float a) { float c = MathHelper.cos(a), s = MathHelper.sin(a); return new double[]{v[0] * c + v[2] * s, v[1], v[2] * c - v[0] * s}; }
    private static double[] rotZ(double[] v, float a) { float c = MathHelper.cos(a), s = MathHelper.sin(a); return new double[]{v[0] * c + v[1] * s, v[1] * c - v[0] * s, v[2]}; }

    public boolean gettingPower() {
        return world.isBlockPowered(pos) || world.isBlockPowered(pos.add(0, baseOrientation.getOpposite().getYOffset(), 0));
    }

    public void setOrientation(EnumFacing or, boolean initial) {
        orientation = or;
        lastX = 0;
        lastZ = 0;
        switch (or.getIndex()) {
            case 0 -> { tarZ = 180; tarX = 0; }
            case 1 -> { tarZ = 0; tarX = 0; }
            case 2 -> { tarZ = 90; tarX = 270; }
            case 3 -> { tarZ = 90; tarX = 90; }
            case 4 -> { tarZ = 90; tarX = 0; }
            default -> { tarZ = 90; tarX = 180; }
        }
        if (initial) { rotX = tarX; rotZ = tarZ; }
        toDig = false;
        radInc = 0.0F;
        paused = 100;
        tRadX = tRadZ = mRadX = mRadZ = 0.0F;
        digX = digY = digZ = 0;
        if (world != null && !world.isRemote) { IBlockState s = world.getBlockState(pos); world.notifyBlockUpdate(pos, s, s, 3); }
    }

    @Override
    public void readLegacyNBT(NBTTagCompound t) {
        super.readLegacyNBT(t);
        speedyTime = t.getShort("SpeedyTime");
        setOrientation(orientation, true);
    }

    @Override
    public void writeLegacyNBT(NBTTagCompound t) {
        super.writeLegacyNBT(t);
        t.setShort("SpeedyTime", (short) speedyTime);
    }

    @Override
    public void readCustomNBT(NBTTagCompound t) {
        orientation = EnumFacing.byIndex(t.getInteger("orientation"));
        baseOrientation = EnumFacing.byIndex(t.getInteger("baseOrientation"));
        contents.clear();
        for (int i = 0; i < 2; i++) contents.set(i, ItemStack.EMPTY);
        NBTTagList l = t.getTagList("Inventory", 10);
        for (int i = 0; i < l.tagCount(); i++) {
            NBTTagCompound c = l.getCompoundTagAt(i);
            int s = c.getByte("Slot") & 255;
            if (s < 2) contents.set(s, new ItemStack(c));
        }
        markDirty();
    }

    @Override
    public void writeCustomNBT(NBTTagCompound t) {
        t.setInteger("orientation", orientation.getIndex());
        t.setInteger("baseOrientation", baseOrientation.getIndex());
        NBTTagList l = new NBTTagList();
        for (int i = 0; i < 2; i++) {
            if (contents.get(i).isEmpty()) continue;
            NBTTagCompound c = new NBTTagCompound();
            c.setByte("Slot", (byte) i);
            contents.get(i).writeToNBT(c);
            l.appendTag(c);
        }
        t.setTag("Inventory", l);
    }

    /** block event 99: the dug block's break sound + particles (param = block id | meta << 12) */
    @Override
    public boolean receiveClientEvent(int id, int j) {
        if (id != 99) return super.receiveClientEvent(id, j);
        try {
            if (world.isRemote && (j & 4095) > 0) {
                Block b = Block.getBlockById(j & 4095);
                IBlockState st = b.getStateFromMeta(j >> 12 & 15);
                SoundType sn = b.getSoundType(st, world, new BlockPos(digX, digY, digZ), null);
                world.playSound(digX + 0.5F, digY + 0.5F, digZ + 0.5F, sn.getBreakSound(), SoundCategory.BLOCKS, (sn.getVolume() + 1.0F) / 2.0F, sn.getPitch() * 0.8F, false);
                boreDigFx(new BlockPos(digX, digY, digZ), st, 10);
            }
        } catch (Exception ignored) {}
        return true;
    }

    public void getDigEvent(int j) {
        digX = pos.getX() + ((j >> 16 & 0xFF) - 64);
        digY = pos.getY() + ((j >> 8 & 0xFF) - 64);
        digZ = pos.getZ() + ((j & 0xFF) - 64);
        toDig = true;
        digState = world.getBlockState(new BlockPos(digX, digY, digZ));
    }

    public void sendDigEvent() {
        int c = ((digX - pos.getX() + 64) & 0xFF) << 16 | ((digY - pos.getY() + 64) & 0xFF) << 8 | ((digZ - pos.getZ() + 64) & 0xFF);
        MsgBoreDig.send(world, pos, c);
    }

    // ---- inventory: 0 focus, 1 pickaxe --------------------------------------------------------------------------
    @Override public int getSizeInventory() { return 2; }
    @Override public boolean isEmpty() { return contents.get(0).isEmpty() && contents.get(1).isEmpty(); }
    @Override public ItemStack getStackInSlot(int i) { return contents.get(i); }
    @Override public ItemStack decrStackSize(int i, int n) { ItemStack r = ItemStackHelper.getAndSplit(contents, i, n); markDirty(); return r; }
    @Override public ItemStack removeStackFromSlot(int i) { return ItemStackHelper.getAndRemove(contents, i); }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        contents.set(i, s);
        if (s.getCount() > getInventoryStackLimit()) s.setCount(getInventoryStackLimit());
        markDirty();
        if (world != null && !world.isRemote) { IBlockState st = world.getBlockState(pos); world.notifyBlockUpdate(pos, st, st, 3); }
    }

    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUsableByPlayer(EntityPlayer p) { return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0; }
    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}
    @Override public boolean isItemValidForSlot(int i, ItemStack s) { return true; }
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int v) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { contents.clear(); for (int i = 0; i < 2; i++) contents.set(i, ItemStack.EMPTY); }
    @Override public String getName() { return "Arcane Bore"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentString(getName()); }
    @Override public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos.add(-1, -1, -1), pos.add(2, 2, 2)); }

    // ---- wand ---------------------------------------------------------------------------------------------------
    @Override
    public int onWandRightClick(World w, ItemStack wand, EntityPlayer player, int x, int y, int z, int side, int md) {
        setOrientation(EnumFacing.byIndex(side), false);
        TC4Sounds.local(w, x + 0.5, y + 0.5, z + 0.5, "tool", 0.5F, 0.9F + w.rand.nextFloat() * 0.2F);
        player.swingArm(EnumHand.MAIN_HAND);
        markDirty();
        return 0;
    }

    @Override public ItemStack onWandRightClick(World w, ItemStack wand, EntityPlayer player) { return null; }
    @Override public void onUsingWandTick(ItemStack wand, EntityPlayer player, int count) {}
    @Override public void onWandStoppedUsing(ItemStack wand, World w, EntityPlayer player, int count) {}
}
