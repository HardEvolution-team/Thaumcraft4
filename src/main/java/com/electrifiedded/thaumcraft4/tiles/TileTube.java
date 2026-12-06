package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.api.wands.IWandable;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.util.TubeHit;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Random;

/**
 * TC4 TileTube (Essentia Tube): moves essentia towards the higher suction. Every 2 ticks it takes the strongest suction of its
 * neighbours minus 1, every 5 ticks it pulls one essentia from a neighbour with a lower suction. Wand clicks open/close the sides
 * (sub-part under the crosshair) or turn the facing (centre). Two tubes with the same suction but different aspects vent.
 */
public class TileTube extends TileThaumcraft implements IEssentiaTransport, IWandable {
    public static final ArrayList<Aspect> aspectOrder = new ArrayList<>();

    public static int aspectIndex(Aspect a) {
        if (aspectOrder.isEmpty()) aspectOrder.addAll(Aspect.aspects.values());
        return aspectOrder.indexOf(a);
    }

    public EnumFacing facing = EnumFacing.NORTH;
    public boolean[] openSides = {true, true, true, true, true, true};
    Aspect essentiaType = null;
    int essentiaAmount = 0;
    Aspect suctionType = null;
    int suction = 0;
    int venting = 0;
    protected int count = 0;
    int ventColor = 0;

    @Override public boolean isTicking() { return true; }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        essentiaType = Aspect.getAspect(tag.getString("type"));
        essentiaAmount = tag.getInteger("amount");
        facing = EnumFacing.byIndex(tag.getInteger("side"));
        byte[] sides = tag.getByteArray("open");
        if (sides.length == 6) for (int a = 0; a < 6; a++) openSides[a] = sides[a] == 1;
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        if (essentiaType != null) tag.setString("type", essentiaType.getTag());
        tag.setInteger("amount", essentiaAmount);
        byte[] sides = new byte[6];
        for (int a = 0; a < 6; a++) sides[a] = (byte) (openSides[a] ? 1 : 0);
        tag.setInteger("side", facing.getIndex());
        tag.setByteArray("open", sides);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        suctionType = Aspect.getAspect(tag.getString("stype"));
        suction = tag.getInteger("samount");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (suctionType != null) tag.setString("stype", suctionType.getTag());
        tag.setInteger("samount", suction);
        return tag;
    }

    protected void sync() {
        markDirty();
        if (world != null && !world.isRemote) {
            net.minecraft.block.state.IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    @Override
    public void updateEntity() {
        if (venting > 0) venting--;
        if (count == 0) count = world.rand.nextInt(10);
        if (!world.isRemote) {
            if (venting <= 0) {
                if (++count % 2 == 0) {
                    calculateSuction(null, false, false);
                    checkVenting();
                    if (essentiaType != null && essentiaAmount == 0) essentiaType = null;
                }
                if (count % 5 == 0 && suction > 0) equalizeWithNeighbours(false);
            }
        } else if (venting > 0) {
            Random r = new Random(hashCode() * 4L);
            float rp = r.nextFloat() * 360.0F, ry = r.nextFloat() * 360.0F;
            double fx = -Math.sin(ry / 180.0F * Math.PI) * Math.cos(rp / 180.0F * Math.PI);
            double fz = Math.cos(ry / 180.0F * Math.PI) * Math.cos(rp / 180.0F * Math.PI);
            double fy = -Math.sin(rp / 180.0F * Math.PI);
            float cr = (ventColor >> 16 & 255) / 255.0F, cg = (ventColor >> 8 & 255) / 255.0F, cb = (ventColor & 255) / 255.0F;
            world.spawnParticle(EnumParticleTypes.REDSTONE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, Math.max(0.01F, cr), cg, cb);
            world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, fx / 5.0, fy / 5.0, fz / 5.0);
        }
    }

    void calculateSuction(Aspect filter, boolean restrict, boolean directional) {
        suction = 0;
        suctionType = null;
        for (EnumFacing loc : EnumFacing.VALUES) {
            if ((directional && facing != loc.getOpposite()) || !isConnectable(loc)) continue;
            TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos, loc);
            if (te == null) continue;
            IEssentiaTransport ic = (IEssentiaTransport) te;
            Aspect their = ic.getSuctionType(loc.getOpposite());
            if ((filter == null || their == null || their == filter)
                    && (filter != null || getEssentiaAmount(loc) <= 0 || their == null || getEssentiaType(loc) == their)
                    && (filter == null || getEssentiaAmount(loc) <= 0 || getEssentiaType(loc) == null || their == null || getEssentiaType(loc) == their)) {
                int suck = ic.getSuctionAmount(loc.getOpposite());
                if (suck > 0 && suck > suction + 1) {
                    Aspect st = their == null ? filter : their;
                    setSuction(st, restrict ? suck / 2 : suck - 1);
                }
            }
        }
    }

    void checkVenting() {
        for (EnumFacing loc : EnumFacing.VALUES) {
            if (!isConnectable(loc)) continue;
            TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos, loc);
            if (te == null) continue;
            IEssentiaTransport ic = (IEssentiaTransport) te;
            int suck = ic.getSuctionAmount(loc.getOpposite());
            if (suction > 0 && (suck == suction || suck == suction - 1) && suctionType != ic.getSuctionType(loc.getOpposite())) {
                int c = suctionType != null ? aspectIndex(suctionType) : -1;
                world.addBlockEvent(pos, ConfigBlocks.blockTube, 1, c);
                venting = 40;
            }
        }
    }

    void equalizeWithNeighbours(boolean directional) {
        if (essentiaAmount > 0) return;
        for (EnumFacing loc : EnumFacing.VALUES) {
            if ((directional && facing == loc.getOpposite()) || !isConnectable(loc)) continue;
            TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos, loc);
            if (te == null) continue;
            IEssentiaTransport ic = (IEssentiaTransport) te;
            if (ic.canOutputTo(loc.getOpposite())
                    && (getSuctionType(null) == null || getSuctionType(null) == ic.getEssentiaType(loc.getOpposite()) || ic.getEssentiaType(loc.getOpposite()) == null)
                    && getSuctionAmount(null) > ic.getSuctionAmount(loc.getOpposite())
                    && getSuctionAmount(null) >= ic.getMinimumSuction()) {
                Aspect a = getSuctionType(null);
                if (a == null) {
                    a = ic.getEssentiaType(loc.getOpposite());
                    if (a == null) a = ic.getEssentiaType(null);
                }
                int am = addEssentia(a, ic.takeEssentia(a, 1, loc.getOpposite()), loc);
                if (am > 0) {
                    if (world.rand.nextInt(100) == 0) world.addBlockEvent(pos, ConfigBlocks.blockTube, 0, 0);
                    return;
                }
            }
        }
    }

    @Override public boolean isConnectable(EnumFacing face) { return face != null && openSides[face.getIndex()]; }
    @Override public boolean canInputFrom(EnumFacing face) { return face != null && openSides[face.getIndex()]; }
    @Override public boolean canOutputTo(EnumFacing face) { return face != null && openSides[face.getIndex()]; }
    @Override public void setSuction(Aspect aspect, int amount) { suctionType = aspect; suction = amount; }
    @Override public Aspect getSuctionType(EnumFacing loc) { return suctionType; }
    @Override public int getSuctionAmount(EnumFacing loc) { return suction; }
    @Override public Aspect getEssentiaType(EnumFacing loc) { return essentiaType; }
    @Override public int getEssentiaAmount(EnumFacing loc) { return essentiaAmount; }

    @Override
    public int takeEssentia(Aspect aspect, int amount, EnumFacing face) {
        if (canOutputTo(face) && essentiaType == aspect && essentiaAmount > 0 && amount > 0) {
            essentiaAmount--;
            if (essentiaAmount <= 0) essentiaType = null;
            markDirty();
            return 1;
        }
        return 0;
    }

    @Override
    public int addEssentia(Aspect aspect, int amount, EnumFacing face) {
        if (canInputFrom(face) && essentiaAmount == 0 && amount > 0) {
            essentiaType = aspect;
            essentiaAmount++;
            markDirty();
            return 1;
        }
        return 0;
    }

    @Override public int getMinimumSuction() { return 0; }
    @Override public boolean renderExtendedTube() { return false; }

    @Override
    public boolean receiveClientEvent(int id, int param) {
        if (id == 0) {
            if (world.isRemote) TC4Sounds.local(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, "creak", 1.0F, 1.3F + world.rand.nextFloat() * 0.2F);
            return true;
        } else if (id == 1) {
            if (world.isRemote) {
                if (venting <= 0)
                    world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.1F, 1.0F + world.rand.nextFloat() * 0.1F, false);
                venting = 50;
                ventColor = param != -1 && param < aspectOrder.size() ? aspectOrder.get(param).getColor() : 11184810;
            }
            return true;
        }
        return super.receiveClientEvent(id, param);
    }

    /** wand: a side arm toggles that side (and the neighbour tube's opposite side), the centre cycles the facing */
    @Override
    public int onWandRightClick(World world, ItemStack wand, EntityPlayer player, int x, int y, int z, int side, int md) {
        int hit = TubeHit.subHit(world, player, pos, i -> canConnectSide(EnumFacing.byIndex(i)));
        if (hit < 0) return 0;
        if (hit < 6) {
            toolSound(world, player);
            player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
            openSides[hit] = !openSides[hit];
            EnumFacing dir = EnumFacing.byIndex(hit);
            TileEntity tile = world.getTileEntity(pos.offset(dir));
            if (tile instanceof TileTube t) {
                t.openSides[dir.getOpposite().getIndex()] = openSides[hit];
                t.sync();
            } else if (tile instanceof TileTubeBuffer b) {
                b.openSides[dir.getOpposite().getIndex()] = openSides[hit];
                b.sync();
            }
            sync();
        } else {
            toolSound(world, player);
            player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
            int a = facing.getIndex();
            while (++a < 20) {
                if (canFace(EnumFacing.byIndex(a % 6))) {
                    facing = EnumFacing.byIndex(a % 6);
                    sync();
                    break;
                }
            }
        }
        return 0;
    }

    /** a facing is selectable when there is a transport behind it that this tube connects to */
    protected boolean canFace(EnumFacing f) { return canConnectSide(f.getOpposite()) && isConnectable(f.getOpposite()); }

    static void toolSound(World world, EntityPlayer player) {
        if (!world.isRemote) TC4Sounds.atEntityPos(world, player.getPosition(), "tool", 0.5F, 0.9F + world.rand.nextFloat() * 0.2F);
    }

    @Override public ItemStack onWandRightClick(World world, ItemStack wand, EntityPlayer player) { return wand; }
    @Override public void onUsingWandTick(ItemStack wand, EntityPlayer player, int count) {}
    @Override public void onWandStoppedUsing(ItemStack wand, World world, EntityPlayer player, int count) {}

    public boolean canConnectSide(EnumFacing side) {
        return world.getTileEntity(pos.offset(side)) instanceof IEssentiaTransport;
    }
}
