package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.nodes.INode;
import com.electrifiedded.thaumcraft4.api.nodes.NodeModifier;
import com.electrifiedded.thaumcraft4.api.nodes.NodeType;
import com.electrifiedded.thaumcraft4.api.research.ScanResult;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.research.AspectMath;
import com.electrifiedded.thaumcraft4.research.ScanManager;
import com.electrifiedded.thaumcraft4.world.ThaumcraftWorldGenerator;
import com.electrifiedded.thaumcraft4.world.WorldUtils;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * TC4 TileNode (aura node): recharge, discharge into weaker neighbours, decay of empty aspects, modifiers, and the
 * type effects (hungry pull/eat, tainted/dark/pure biome spread, unstable orbs). Same NBT keys as TC4.
 * Pieces of later stages are hooks: node stabilizer lock (9.x), aspect orbs (12.5), giant brainy zombie (12.1),
 * taint fibres (4.6), zap / hungry FX (14.3); wand tapping lives in the wand (stage 6) via {@link #tap}.
 */
public class TileNode extends TileThaumcraft implements INode, com.electrifiedded.thaumcraft4.api.wands.IWandable {
    /**
     * Draw the node after the translucent block layer: it writes no depth, so translucent blocks behind it
     * (taint fibres) used to be painted over it.
     */
    @Override
    public boolean shouldRenderInPass(int pass) { return pass == 1; }

    // ---- hooks for later stages ----
    /** Unstable node spits an aspect orb (EntityAspectOrb). */
    public static OrbSpawner orbSpawner = (w, x, y, z, a) -> { };
    /** Hard-mode dark node: spawns a giant brainy zombie near players (null until 12.1). */
    public static java.util.function.Function<World, net.minecraft.entity.EntityLiving> darkNodeMob = w -> null;
    /** Hard-mode tainted node: BlockTaintFibres.spreadFibres. */
    public static FibreSpreader fibreSpreader = (w, x, y, z) -> false;
    /** Server: PacketFXBlockZap from (fx,fy,fz) to (tx,ty,tz). */
    public static ZapFx zapFx = (w, fx, fy, fz, tx, ty, tz) -> com.electrifiedded.thaumcraft4.network.MsgBlockZap.send(w, fx, fy, fz, tx, ty, tz);
    /** Client: hungry node sucks particles off a block. */
    public static HungryFx hungryFx = (w, pos, node, state) -> { };

    public interface OrbSpawner { void spawn(World world, double x, double y, double z, Aspect aspect); }
    public interface FibreSpreader { boolean spread(World world, int x, int y, int z); }
    public interface ZapFx { void zap(World world, float fx, float fy, float fz, float tx, float ty, float tz); }
    public interface HungryFx { void fx(World world, BlockPos from, BlockPos node, IBlockState state); }

    long lastActive = 0L;
    AspectList aspects = new AspectList();
    AspectList aspectsBase = new AspectList();
    private NodeType nodeType = NodeType.NORMAL;
    private NodeModifier nodeModifier = null;
    int count = 0;
    int regeneration = -1;
    int wait = 0;
    String id = null;
    byte nodeLock = 0;
    boolean catchUp = false;
    /** Wand drain beam (client render). */
    public Entity drainEntity = null;
    public BlockPos drainCollision = null;
    public int drainColor = 0xFFFFFF;
    public Color targetColor = new Color(0xFFFFFF);
    public Color color = new Color(0xFFFFFF);

    @Override
    public boolean isTicking() {
        return true;
    }

    @Override
    public String getId() {
        if (id == null) id = generateId();
        return id;
    }

    public String generateId() {
        id = (world != null ? world.provider.getDimension() : 0) + ":" + xCoord + ":" + yCoord + ":" + zCoord;
        return id;
    }

    /** Finds the loaded node with this id ("dim:x:y:z"), or null. */
    public static INode byId(World world, String id) {
        try {
            String[] p = id.split(":");
            if (p.length != 4 || world.provider.getDimension() != Integer.parseInt(p[0])) return null;
            BlockPos pos = new BlockPos(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
            if (!world.isBlockLoaded(pos)) return null;
            TileEntity te = world.getTileEntity(pos);
            return te instanceof INode n ? n : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public void updateEntity() {
        if (id == null) generateId();
        boolean change = handleHungryNodeFirst(false);
        count++;
        checkLock();
        if (!world.isRemote) {
            change = handleDischarge(change);
            change = handleRecharge(change);
            change = handleTaintNode(change);
            change = handleNodeStability(change);
            change = handleDarkNode(change);
            change = handlePureNode(change);
            change = handleHungryNodeSecond(change);
            if (change) {
                markDirty();
                markBlockForUpdate();
            }
        }
        // client dark nodes fed the Sinister Lodestone (ItemCompassStone) - comes with that item
    }

    public void nodeChange() {
        regeneration = -1;
        markDirty();
        markBlockForUpdate();
    }

    public double getDistanceTo(double x, double y, double z) {
        double dx = xCoord + 0.5 - x, dy = yCoord + 0.5 - y, dz = zCoord + 0.5 - z;
        return dx * dx + dy * dy + dz * dz;
    }

    // ---- IAspectContainer / INode ----

    @Override public AspectList getAspects() { return aspects; }

    @Override public AspectList getAspectsBase() { return aspectsBase; }

    @Override
    public void setAspects(AspectList aspects) {
        this.aspects = aspects;
        this.aspectsBase = aspects.copy();
    }

    @Override
    public int addToContainer(Aspect aspect, int amount) {
        int left = amount + aspects.getAmount(aspect) - aspectsBase.getAmount(aspect);
        left = Math.max(left, 0);
        aspects.add(aspect, amount - left);
        return left;
    }

    @Override
    public boolean takeFromContainer(Aspect aspect, int amount) {
        return aspects.reduce(aspect, amount);
    }

    public Aspect takeRandomPrimalFromSource() {
        Aspect[] primals = aspects.getPrimalAspects();
        if (primals.length == 0) return null;
        Aspect asp = primals[world.rand.nextInt(primals.length)];
        return asp != null && aspects.reduce(asp, 1) ? asp : null;
    }

    public Aspect chooseRandomFilteredFromSource(AspectList filter, boolean preserve) {
        int min = preserve ? 1 : 0;
        List<Aspect> valid = new ArrayList<>();
        for (Aspect a : aspects.getAspects()) if (filter.getAmount(a) > 0 && aspects.getAmount(a) > min) valid.add(a);
        if (valid.isEmpty()) return null;
        Aspect asp = valid.get(world.rand.nextInt(valid.size()));
        return asp != null && aspects.getAmount(asp) > min ? asp : null;
    }

    @Override public NodeType getNodeType() { return nodeType; }

    @Override public void setNodeType(NodeType type) { nodeType = type; }

    @Override public void setNodeModifier(NodeModifier mod) { nodeModifier = mod; }

    @Override public NodeModifier getNodeModifier() { return nodeModifier; }

    @Override public int getNodeVisBase(Aspect aspect) { return aspectsBase.getAmount(aspect); }

    @Override
    public void setNodeVisBase(Aspect aspect, short base) {
        if (aspectsBase.getAmount(aspect) < base) aspectsBase.merge(aspect, base);
        else aspectsBase.reduce(aspect, aspectsBase.getAmount(aspect) - base);
    }

    @Override public boolean takeFromContainer(AspectList ot) { return false; }

    @Override public boolean doesContainerContainAmount(Aspect tag, int amount) { return false; }

    @Override public boolean doesContainerContain(AspectList ot) { return false; }

    @Override public int containerContains(Aspect tag) { return 0; }

    @Override public boolean doesContainerAccept(Aspect tag) { return true; }

    // ---- NBT ----

    private static int regenFor(NodeModifier m) {
        if (m == null) return 600;
        return switch (m) {
            case BRIGHT -> 400;
            case PALE -> 900;
            case FADING -> 0;
        };
    }

    @Override
    public void readLegacyNBT(NBTTagCompound tag) {
        super.readLegacyNBT(tag); // custom part: id, type, modifier, aspects
        lastActive = tag.getLong("lastActive");
        AspectList al = new AspectList();
        NBTTagList list = tag.getTagList("AspectsBase", 10);
        for (int j = 0; j < list.tagCount(); j++) {
            NBTTagCompound rs = list.getCompoundTagAt(j);
            Aspect a = rs.hasKey("key") ? Aspect.getAspect(rs.getString("key")) : null;
            if (a != null) al.add(a, rs.getInteger("amount"));
        }
        short oldBase = tag.getShort("nodeVisBase");
        aspectsBase = new AspectList();
        if (oldBase > 0 && al.size() == 0) {
            for (Aspect a : aspects.getAspects()) aspectsBase.merge(a, oldBase);
        } else aspectsBase = al.copy();
        int regen = regenFor(getNodeModifier());
        long inc = regen * 75L;
        if (regen > 0 && lastActive > 0L && System.currentTimeMillis() > lastActive + inc) catchUp = true;
    }

    @Override
    public void writeLegacyNBT(NBTTagCompound tag) {
        super.writeLegacyNBT(tag);
        tag.setLong("lastActive", lastActive);
        NBTTagList list = new NBTTagList();
        for (Aspect a : aspectsBase.getAspects()) {
            if (a == null) continue;
            NBTTagCompound f = new NBTTagCompound();
            f.setString("key", a.getTag());
            f.setInteger("amount", aspectsBase.getAmount(a));
            list.appendTag(f);
        }
        tag.setTag("AspectsBase", list);
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        String nid = tag.getString("nodeId");
        id = nid.isEmpty() ? null : nid;
        int t = tag.getByte("type");
        setNodeType(NodeType.values()[t >= 0 && t < NodeType.values().length ? t : 0]);
        byte mod = tag.getByte("modifier");
        setNodeModifier(mod >= 0 && mod < NodeModifier.values().length ? NodeModifier.values()[mod] : null);
        aspects = new AspectList();
        aspects.readFromNBT(tag);
        String de = tag.getString("drainer");
        if (!de.isEmpty() && world != null) {
            drainEntity = world.getPlayerEntityByName(de);
            drainCollision = drainEntity != null ? getPos() : null;
        } else {
            drainEntity = null;
            drainCollision = null;
        }
        drainColor = tag.getInteger("draincolor");
        if (drainEntity != null) targetColor = new Color(drainColor);
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setString("nodeId", getId());
        tag.setByte("type", (byte) getNodeType().ordinal());
        tag.setByte("modifier", getNodeModifier() == null ? -1 : (byte) getNodeModifier().ordinal());
        aspects.writeToNBT(tag);
        if (drainEntity instanceof EntityPlayer p) tag.setString("drainer", p.getName());
        tag.setInteger("draincolor", drainColor);
    }

    // ---- wand tapping (called by the wand, stage 6) ----

    /**
     * One tap step of TC4 onUsingWandTick (every 5 ticks): moves up to {@code tap} vis of a random aspect the wand has
     * room for. {@code room} = aspects the wand can take, {@code adder} = wand.addVis (returns the amount left over).
     * @return true if something was drawn
     */
    public boolean tap(EntityPlayer player, AspectList room, int tap, boolean preserve, java.util.function.ToIntBiFunction<Aspect, Integer> adder) {
        boolean success = false;
        Aspect aspect = chooseRandomFilteredFromSource(room, preserve);
        if (aspect != null) {
            int amt = aspects.getAmount(aspect);
            if (tap > amt) tap = amt;
            if (preserve && tap == amt) tap--;
            if (tap > 0) {
                int rem = adder.applyAsInt(aspect, tap);
                if (rem < tap) {
                    drainColor = aspect.getColor();
                    if (!world.isRemote) {
                        takeFromContainer(aspect, tap - rem);
                        markBlockForUpdate();
                        markDirty();
                    }
                    success = true;
                }
            }
        }
        if (success) {
            drainEntity = player;
            drainCollision = getPos();
            targetColor = new Color(drainColor);
        } else {
            drainEntity = null;
            drainCollision = null;
        }
        return success;
    }

    /** Client: beam colour eases towards the drained aspect. */
    public void easeColor() {
        int r = (targetColor.getRed() + color.getRed() * 4) / 5;
        int g = (targetColor.getGreen() + color.getGreen() * 4) / 5;
        int b = (targetColor.getBlue() + color.getBlue() * 4) / 5;
        color = new Color(r, g, b);
    }

    public void stopDrain() {
        drainEntity = null;
        drainCollision = null;
    }

    // ---- behaviour ----

    /** TC4 ThaumcraftApiHelper.rayTraceIgnoringSource: block ray trace that skips the node's own block. */
    private RayTraceResult traceFromNode(int tx, int ty, int tz) {
        Vec3d from = new Vec3d(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5);
        Vec3d to = new Vec3d(tx + 0.5, ty + 0.5, tz + 0.5);
        for (int i = 0; i < 4; i++) {
            RayTraceResult mop = world.rayTraceBlocks(from, to, true, false, false);
            if (mop == null || mop.typeOfHit != RayTraceResult.Type.BLOCK) return null;
            if (!mop.getBlockPos().equals(pos)) return mop;
            Vec3d dir = to.subtract(from).normalize();
            from = mop.hitVec.add(dir.scale(0.01));
            if (from.squareDistanceTo(to) < 1.0E-4) return null;
        }
        return null;
    }

    private BlockPos hungryTarget() {
        int tx = xCoord + world.rand.nextInt(16) - world.rand.nextInt(16);
        int ty = yCoord + world.rand.nextInt(16) - world.rand.nextInt(16);
        int tz = zCoord + world.rand.nextInt(16) - world.rand.nextInt(16);
        BlockPos col = new BlockPos(tx, 0, tz);
        if (!world.isBlockLoaded(col)) return null;
        ty = Math.min(ty, world.getHeight(tx, tz));
        RayTraceResult mop = traceFromNode(tx, ty, tz);
        if (mop == null) return null;
        BlockPos b = mop.getBlockPos();
        return getDistanceSq(b.getX(), b.getY(), b.getZ()) < 256.0 ? b : null;
    }

    private boolean handleHungryNodeFirst(boolean change) {
        if (getNodeType() != NodeType.HUNGRY) return change;
        if (world.isRemote) {
            BlockPos b = hungryTarget();
            if (b != null) {
                IBlockState s = world.getBlockState(b);
                if (!s.getBlock().isAir(s, world, b)) hungryFx.fx(world, b, pos, s);
            }
        }
        if (TC4Config.hardNode) {
            List<Entity> ents = world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(pos).grow(15.0));
            for (Entity eo : ents) {
                if (eo instanceof EntityPlayer p && p.capabilities.disableDamage) continue;
                if (eo.isEntityAlive() && !eo.getIsInvulnerable()) {
                    double d = getDistanceTo(eo.posX, eo.posY, eo.posZ);
                    if (d < 2.0) {
                        eo.attackEntityFrom(DamageSource.OUT_OF_WORLD, 1.0F);
                        if (!eo.isEntityAlive() && !world.isRemote) change = feedOn(eo) || change;
                    }
                }
                double vx = (xCoord + 0.5 - eo.posX) / 15.0, vy = (yCoord + 0.5 - eo.posY) / 15.0, vz = (zCoord + 0.5 - eo.posZ) / 15.0;
                double len = Math.sqrt(vx * vx + vy * vy + vz * vz);
                double f = 1.0 - len;
                if (f > 0.0 && len > 0.0) {
                    f *= f;
                    eo.motionX += vx / len * f * 0.15;
                    eo.motionY += vy / len * f * 0.25;
                    eo.motionZ += vz / len * f * 0.15;
                }
            }
        }
        return change;
    }

    /** Hungry node ate an entity: refill or grow by one of its primal aspects. */
    private boolean feedOn(Entity eo) {
        AspectList al = ScanManager.getScanAspects(new ScanResult((byte) 2, 0, 0, eo, ""), world);
        if (al == null || al.size() == 0) return false;
        al = AspectMath.reduceToPrimals(al.copy());
        if (al == null || al.size() == 0) return false;
        Aspect a = al.getAspects()[world.rand.nextInt(al.size())];
        if (getAspects().getAmount(a) < getNodeVisBase(a)) {
            addToContainer(a, 1);
            return true;
        }
        if (world.rand.nextInt(1 + getNodeVisBase(a) * 2) < al.getAmount(a)) {
            aspectsBase.add(a, 1);
            return true;
        }
        return false;
    }

    private boolean isAiry(BlockPos p) {
        return world.getBlockState(p).getBlock() == ConfigBlocks.blockAiry;
    }

    private boolean handleDischarge(boolean change) {
        if (!isAiry(pos) || getLock() == 1) return change;
        if (getNodeModifier() == NodeModifier.FADING) return change;
        boolean shiny = getNodeType() == NodeType.HUNGRY || getNodeModifier() == NodeModifier.BRIGHT;
        int inc = getNodeModifier() == null ? 2 : (shiny ? 1 : (getNodeModifier() == NodeModifier.PALE ? 3 : 2));
        if (count % inc != 0) return change;
        int x = world.rand.nextInt(5) - world.rand.nextInt(5);
        int y = world.rand.nextInt(5) - world.rand.nextInt(5);
        int z = world.rand.nextInt(5) - world.rand.nextInt(5);
        if (getNodeModifier() == NodeModifier.PALE && world.rand.nextBoolean()) return change;
        if (x == 0 && y == 0 && z == 0) return change;
        BlockPos op = pos.add(x, y, z);
        if (!world.isBlockLoaded(op)) return change;
        TileEntity te = world.getTileEntity(op);
        if (!(te instanceof INode nd) || !isAiry(op)) return change;
        if (te instanceof TileNode tn && tn.getLock() > 0) return change;
        int ndavg = (nd.getAspects().visSize() + nd.getAspectsBase().visSize()) / 2;
        int thisavg = (getAspects().visSize() + getAspectsBase().visSize()) / 2;
        if (ndavg >= thisavg || nd.getAspects().size() == 0) return change;
        Aspect a = nd.getAspects().getAspects()[world.rand.nextInt(nd.getAspects().size())];
        boolean u = false;
        if (getAspects().getAmount(a) < getNodeVisBase(a) && nd.takeFromContainer(a, 1)) {
            addToContainer(a, 1);
            u = true;
        } else if (nd.takeFromContainer(a, 1)) {
            if (world.rand.nextInt(1 + (int) (getNodeVisBase(a) / (shiny ? 1.5 : 1.0))) == 0) {
                aspectsBase.add(a, 1);
                if (getNodeModifier() == NodeModifier.PALE && world.rand.nextInt(100) == 0) {
                    setNodeModifier(null);
                    regeneration = -1;
                }
                if (world.rand.nextInt(3) == 0) nd.setNodeVisBase(a, (short) (nd.getNodeVisBase(a) - 1));
            }
            u = true;
        }
        if (u) {
            if (te instanceof TileNode tn) {
                tn.wait = tn.regeneration / 2;
                tn.markBlockForUpdate();
            }
            te.markDirty();
            change = true;
            zapFx.zap(world, op.getX() + 0.5F, op.getY() + 0.5F, op.getZ() + 0.5F, xCoord + 0.5F, yCoord + 0.5F, zCoord + 0.5F);
        }
        return change;
    }

    private void addRandomMissing() {
        AspectList al = new AspectList();
        for (Aspect a : getAspects().getAspects()) if (getAspects().getAmount(a) < getNodeVisBase(a)) al.add(a, 1);
        if (al.size() > 0) addToContainer(al.getAspects()[world.rand.nextInt(al.size())], 1);
    }

    private boolean handleRecharge(boolean change) {
        if (regeneration < 0) {
            regeneration = regenFor(getNodeModifier());
            if (getLock() == 1) regeneration *= 2;
            if (getLock() == 2) regeneration *= 20;
        }
        if (catchUp) {
            catchUp = false;
            long inc = regeneration * 75L;
            int amt = inc > 0 ? (int) ((System.currentTimeMillis() - lastActive) / inc) : 0;
            for (int a = 0; a < Math.min(amt, aspectsBase.visSize()); a++) addRandomMissing();
            if (amt > 0) change = true;
        }
        if (count % 1200 == 0) {
            for (Aspect a : getAspects().getAspects()) {
                if (getAspects().getAmount(a) > 0) continue;
                setNodeVisBase(a, (short) (getNodeVisBase(a) - 1));
                if (world.rand.nextInt(20) == 0 || getNodeVisBase(a) <= 0) {
                    getAspects().remove(a);
                    if (world.rand.nextInt(5) == 0) {
                        if (getNodeModifier() == NodeModifier.BRIGHT) setNodeModifier(null);
                        else if (getNodeModifier() == null) setNodeModifier(NodeModifier.PALE);
                        if (getNodeModifier() == NodeModifier.PALE && world.rand.nextInt(5) == 0) setNodeModifier(NodeModifier.FADING);
                    }
                    nodeChange();
                    break;
                }
                nodeChange();
            }
            if (getAspects().size() <= 0) {
                Block b = world.getBlockState(pos).getBlock();
                if (b == ConfigBlocks.blockAiry) {
                    world.setBlockToAir(pos);
                } else if (b == ConfigBlocks.blockMagicalLog) {
                    // knot -> plain silverwood log (same block, so drop the tile ourselves)
                    LegacyMetaBlock.setMeta(world, pos, LegacyMetaBlock.meta(world, pos) - 1, 3);
                    world.removeTileEntity(pos);
                }
                return false;
            }
        }
        if (wait > 0) wait--;
        if (regeneration > 0 && wait == 0 && count % regeneration == 0) {
            lastActive = System.currentTimeMillis();
            int before = getAspects().visSize();
            addRandomMissing();
            if (getAspects().visSize() != before) change = true;
        }
        return change;
    }

    private boolean handleTaintNode(boolean change) {
        Biome taint = TC4Biomes.biomeTaint;
        if (taint == null) return change;
        if (getNodeType() == NodeType.TAINTED && count % 50 == 0) {
            int x = xCoord + world.rand.nextInt(8) - world.rand.nextInt(8);
            int z = zCoord + world.rand.nextInt(8) - world.rand.nextInt(8);
            BlockPos col = new BlockPos(x, 0, z);
            if (world.isBlockLoaded(col) && world.getBiome(col) != taint) WorldUtils.setBiomeAt(world, x, z, taint);
            if (TC4Config.hardNode && world.rand.nextBoolean()) {
                x = xCoord + world.rand.nextInt(5) - world.rand.nextInt(5);
                z = zCoord + world.rand.nextInt(5) - world.rand.nextInt(5);
                int y = yCoord + world.rand.nextInt(5) - world.rand.nextInt(5);
                if (world.isBlockLoaded(new BlockPos(x, y, z))) com.electrifiedded.thaumcraft4.blocks.BlockTaintFibres.spreadFibres(world, x, y, z);
            }
        } else if (getNodeType() != NodeType.PURE && getNodeType() != NodeType.TAINTED && count % 100 == 0) {
            if (world.getBiome(pos) == taint && world.rand.nextInt(500) == 0) {
                setNodeType(NodeType.TAINTED);
                nodeChange();
            }
        }
        return change;
    }

    private boolean handleNodeStability(boolean change) {
        if (count % 100 != 0) return change;
        if (getNodeType() == NodeType.UNSTABLE && world.rand.nextBoolean()) {
            if (getLock() == 0) {
                Aspect aspect = takeRandomPrimalFromSource();
                if (aspect != null) {
                    orbSpawner.spawn(world, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, aspect);
                    change = true;
                }
            } else if (world.rand.nextInt(10000 / getLock()) == 42) {
                setNodeType(NodeType.NORMAL);
                change = true;
            }
        }
        if (getNodeModifier() == NodeModifier.FADING && getLock() > 0 && world.rand.nextInt(12500 / getLock()) == 69) {
            setNodeModifier(NodeModifier.PALE);
            change = true;
        }
        return change;
    }

    private static boolean spreadsIn(int dimbl, int dim) {
        return dim != -1 && dim != 1 && dimbl != 0 && dimbl != 2;
    }

    private boolean handlePureNode(boolean change) {
        int dim = world.provider.getDimension();
        if (getNodeType() != NodeType.PURE || count % 50 != 0 || !spreadsIn(ThaumcraftWorldGenerator.getDimBlacklist(dim), dim)) return change;
        int x = xCoord + world.rand.nextInt(8) - world.rand.nextInt(8);
        int z = zCoord + world.rand.nextInt(8) - world.rand.nextInt(8);
        BlockPos col = new BlockPos(x, 0, z);
        if (!world.isBlockLoaded(col)) return change;
        Biome bg = world.getBiome(col);
        int biobl = ThaumcraftWorldGenerator.getBiomeBlacklist(Biome.getIdForBiome(bg));
        Biome mf = TC4Biomes.biomeMagicalForest;
        if (mf == null || biobl == 0 || biobl == 2 || bg == mf) return change;
        if (bg == TC4Biomes.biomeTaint || world.getBlockState(pos).getBlock() == ConfigBlocks.blockMagicalLog) {
            WorldUtils.setBiomeAt(world, x, z, mf);
        }
        return change;
    }

    private boolean handleDarkNode(boolean change) {
        int dim = world.provider.getDimension();
        if (getNodeType() != NodeType.DARK || count % 50 != 0 || !spreadsIn(ThaumcraftWorldGenerator.getDimBlacklist(dim), dim)) return change;
        int biobl = ThaumcraftWorldGenerator.getBiomeBlacklist(Biome.getIdForBiome(world.getBiome(pos)));
        if (biobl == 0 || biobl == 2) return change;
        Biome eerie = TC4Biomes.biomeEerie;
        int x = xCoord + world.rand.nextInt(12) - world.rand.nextInt(12);
        int z = zCoord + world.rand.nextInt(12) - world.rand.nextInt(12);
        BlockPos col = new BlockPos(x, 0, z);
        if (eerie != null && world.isBlockLoaded(col) && world.getBiome(col) != eerie) WorldUtils.setBiomeAt(world, x, z, eerie);
        if (TC4Config.hardNode && world.rand.nextBoolean() && world.getClosestPlayer(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, 24.0, false) != null) {
            net.minecraft.entity.EntityLiving entity = darkNodeMob.apply(world);
            if (entity != null) {
                int j = world.getEntitiesWithinAABB(entity.getClass(), new AxisAlignedBB(pos).grow(10.0, 6.0, 10.0)).size();
                if (j <= 3) {
                    double d0 = xCoord + (world.rand.nextDouble() - world.rand.nextDouble()) * 5.0;
                    double d3 = yCoord + world.rand.nextInt(3) - 1;
                    double d4 = zCoord + (world.rand.nextDouble() - world.rand.nextDouble()) * 5.0;
                    entity.setLocationAndAngles(d0, d3, d4, world.rand.nextFloat() * 360.0F, 0.0F);
                    if (entity.getCanSpawnHere()) {
                        world.spawnEntity(entity);
                        world.playEvent(2004, pos, 0);
                        entity.spawnExplosionParticle();
                    }
                }
            }
        }
        return change;
    }

    private boolean handleHungryNodeSecond(boolean change) {
        if (getNodeType() != NodeType.HUNGRY || count % 50 != 0) return change;
        BlockPos b = hungryTarget();
        if (b == null) return change;
        IBlockState s = world.getBlockState(b);
        if (!s.getBlock().isAir(s, world, b)) {
            float h = s.getBlockHardness(world, b);
            if (h >= 0.0F && h < 5.0F) world.destroyBlock(b, true);
        }
        return change;
    }

    public byte getLock() {
        return nodeLock;
    }

    public void checkLock() {
        if ((count <= 1 || count % 50 == 0) && yCoord > 0 && isAiry(pos)) {
            byte old = nodeLock;
            BlockPos below = pos.down();
            nodeLock = 0;
            if (world.getBlockState(below).getBlock() == com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockStoneDevice && !world.isBlockPowered(below)) {
                int md = com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.meta(world, below);
                nodeLock = (byte) (md == 9 ? 1 : md == 10 ? 2 : 0);
            }
            if (old != nodeLock) regeneration = -1;
        }
    }

    // ---- IWandable: wand tapping (6.3) ----

    @Override
    public int onWandRightClick(World w, net.minecraft.item.ItemStack wand, EntityPlayer player, int x, int y, int z, int side, int md) {
        return -1;
    }

    @Override
    public net.minecraft.item.ItemStack onWandRightClick(World w, net.minecraft.item.ItemStack wandstack, EntityPlayer player) {
        com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting wand = (com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting) wandstack.getItem();
        wand.setObjectInUse(wandstack, pos.getX(), pos.getY(), pos.getZ());
        player.setActiveHand(player.getHeldItemMainhand() == wandstack ? net.minecraft.util.EnumHand.MAIN_HAND : net.minecraft.util.EnumHand.OFF_HAND);
        return wandstack;
    }

    @Override
    public void onUsingWandTick(net.minecraft.item.ItemStack wandstack, EntityPlayer player, int count) {
        com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting wand = (com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting) wandstack.getItem();
        RayTraceResult mop = com.electrifiedded.thaumcraft4.items.ItemThaumometer.rayTraceFromPlayer(world, player, true);
        if (mop == null || mop.typeOfHit != RayTraceResult.Type.BLOCK || !mop.getBlockPos().equals(pos)) {
            player.stopActiveHand();
            return;
        }
        if (count % 5 == 0) {
            int tap = 1;
            if (com.electrifiedded.thaumcraft4.research.Knowledge.isResearchComplete(player, "NODETAPPER1")) tap++;
            if (com.electrifiedded.thaumcraft4.research.Knowledge.isResearchComplete(player, "NODETAPPER2")) tap++;
            boolean preserve = !player.isSneaking() && com.electrifiedded.thaumcraft4.research.Knowledge.isResearchComplete(player, "NODEPRESERVE")
                    && !wand.getRod(wandstack).getTag().equals("wood") && !wand.getCap(wandstack).getTag().equals("iron");
            boolean remote = world.isRemote;
            tap(player, wand.getAspectsWithRoom(wandstack), tap, preserve, (a, n) -> wand.addVis(wandstack, a, n, !remote));
        }
        if (world.isRemote) easeColor();
    }

    @Override
    public void onWandStoppedUsing(net.minecraft.item.ItemStack wand, World w, EntityPlayer player, int count) {
        stopDrain();
    }

    /** 1.7 Forge refreshed modded tiles on any meta change: node <-> energized node (BlockAiry 0 / 5) must swap tiles. */
    @Override
    public boolean shouldRefresh(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.state.IBlockState oldState, net.minecraft.block.state.IBlockState newState) {
        return oldState != newState;
    }
}
