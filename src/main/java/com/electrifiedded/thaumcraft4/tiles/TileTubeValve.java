package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.util.TubeHit;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

/** TC4 TileTubeValve: a tube a redstone signal (or a click) shuts; it does not connect on its facing side. */
public class TileTubeValve extends TileTube {
    public boolean allowFlow = true;
    boolean wasPoweredLastTick = false;
    public float rotation = 0.0F;

    @Override
    public void updateEntity() {
        if (!world.isRemote && count % 5 == 0) {
            boolean power = world.isBlockPowered(pos);
            if (wasPoweredLastTick && !power && !allowFlow) flip(true);
            if (!wasPoweredLastTick && power && allowFlow) flip(false);
            wasPoweredLastTick = power;
        }
        if (world.isRemote) {
            if (!allowFlow && rotation < 360.0F) rotation += 20.0F;
            else if (allowFlow && rotation > 0.0F) rotation -= 20.0F;
        }
        super.updateEntity();
    }

    public void flip(boolean flow) {
        allowFlow = flow;
        TC4Sounds.atEntityPos(world, pos, "squeek", 0.7F, 0.9F + world.rand.nextFloat() * 0.2F);
        sync();
    }

    @Override
    public int onWandRightClick(World world, ItemStack wand, EntityPlayer player, int x, int y, int z, int side, int md) {
        int hit = TubeHit.subHit(world, player, pos, i -> canConnectSide(EnumFacing.byIndex(i)));
        if (hit >= 0 && hit < 6) return super.onWandRightClick(world, wand, player, x, y, z, side, md);
        if (hit == 6) {
            toolSound(world, player);
            player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
            int a = facing.getIndex();
            while (++a < 20) {
                if (!canConnectSide(EnumFacing.byIndex(a % 6))) {
                    facing = EnumFacing.byIndex(a % 6);
                    sync();
                    break;
                }
            }
        }
        return 0;
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        super.readCustomNBT(tag);
        allowFlow = tag.getBoolean("flow");
        wasPoweredLastTick = tag.getBoolean("hadpower");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        super.writeCustomNBT(tag);
        tag.setBoolean("flow", allowFlow);
        tag.setBoolean("hadpower", wasPoweredLastTick);
    }

    @Override public boolean isConnectable(EnumFacing face) { return face != facing && super.isConnectable(face); }
    @Override public void setSuction(Aspect aspect, int amount) { if (allowFlow) super.setSuction(aspect, amount); }
}
