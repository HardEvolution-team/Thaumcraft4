package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.blocks.BlockHole;
import com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusPortableHole;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;

/** TC4 TileHole: a Portable Hole cell; tunnels onward for {@link #count} cells and restores the old block after {@link #countdownmax} ticks. */
public class TileHole extends TileMemory {
    public short countdown = 0;
    public short countdownmax = 120;
    public byte count = 0;
    public byte direction = 0;

    public TileHole() {}

    public TileHole(IBlockState old, short max, byte count, byte direction) {
        super(old);
        this.count = count;
        this.countdownmax = max;
        this.direction = direction;
    }

    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        if (world.isRemote) {
            surroundWithSparkles();
            countdown++; // client mirrors the timer only for the closing sparkle
            if (countdown >= countdownmax) MsgBlockSparkle.clientSparkle(world, pos, 4194368);
            return;
        }
        if (countdown == 0 && count > 1 && direction != -1) {
            int ii = pos.getX(), jj = pos.getY(), kk = pos.getZ();
            if (direction >= 0 && direction <= 5) {
                EnumFacing.Axis axis = EnumFacing.byIndex(direction).getAxis();
                for (int a = 0; a < 9; a++) {
                    if (a / 3 == 1 && a % 3 == 1) continue;
                    int u = a / 3 - 1, v = a % 3 - 1;
                    BlockPos p = axis == EnumFacing.Axis.Y ? new BlockPos(ii + u, jj, kk + v)
                            : axis == EnumFacing.Axis.Z ? new BlockPos(ii + u, jj + v, kk) : new BlockPos(ii, jj + u, kk + v);
                    ItemFocusPortableHole.createHole(world, p, -1, (byte) 1, countdownmax);
                }
                // 1.7 stepped OPPOSITE to the face that was hit: 0 -> +y, 1 -> -y, 2 -> +z, 3 -> -z, 4 -> +x, 5 -> -x
                BlockPos next = pos.offset(EnumFacing.byIndex(direction).getOpposite());
                if (!ItemFocusPortableHole.createHole(world, next, direction, (byte) (count - 1), countdownmax)) count = 0;
            }
        }
        countdown++;
        if (countdown >= countdownmax) {
            world.setBlockState(pos, oldstate, 3);
            world.neighborChanged(pos, oldstate.getBlock(), pos);
        }
    }

    private void surroundWithSparkles() {
        if (world.rand.nextInt(3) != 0) return;
        EnumFacing[] dirs = EnumFacing.values();
        for (int i = 0; i < 6; i++) {
            for (int j = i + 1; j < 6; j++) {
                EnumFacing a = dirs[i], b = dirs[j];
                if (a.getAxis() == b.getAxis()) continue;
                boolean oa = world.getBlockState(pos.offset(a)).isOpaqueCube(), ob = world.getBlockState(pos.offset(b)).isOpaqueCube();
                if (oa == ob) continue;
                EnumFacing open = oa ? b : a;
                if (world.getBlockState(pos.offset(open)).getBlock() instanceof BlockHole) continue;
                double[] c = {pos.getX() + world.rand.nextFloat(), pos.getY() + world.rand.nextFloat(), pos.getZ() + world.rand.nextFloat()};
                c[a.getAxis().ordinal()] = (a.getAxisDirection() == EnumFacing.AxisDirection.POSITIVE ? 1 : 0) + base(a);
                c[b.getAxis().ordinal()] = (b.getAxisDirection() == EnumFacing.AxisDirection.POSITIVE ? 1 : 0) + base(b);
                world.spawnParticle(EnumParticleTypes.SPELL_WITCH, c[0], c[1], c[2], 0, 0, 0);
            }
        }
    }

    private double base(EnumFacing f) {
        return switch (f.getAxis()) { case X -> pos.getX(); case Y -> pos.getY(); default -> pos.getZ(); };
    }

    @Override
    public void readLegacyNBT(NBTTagCompound tag) {
        super.readLegacyNBT(tag);
        readCustomNBT(tag);
    }

    @Override
    public void writeLegacyNBT(NBTTagCompound tag) {
        super.writeLegacyNBT(tag);
        writeCustomNBT(tag);
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        countdown = tag.getShort("countdown");
        countdownmax = tag.getShort("countdownmax");
        count = tag.getByte("count");
        direction = tag.getByte("direction");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setShort("countdown", countdown);
        tag.setShort("countdownmax", countdownmax);
        tag.setByte("count", count);
        tag.setByte("direction", direction);
    }
}
