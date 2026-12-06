package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.research.AspectMath;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

/** TC4 TileManaPod: the pod's aspect; at stage 3 it mixes with neighbouring pods (combinations twice as likely). */
public class TileManaPod extends TileThaumcraft implements IAspectContainer {
    public Aspect aspect = null;

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        aspect = Aspect.getAspect(tag.getString("aspect"));
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        if (aspect != null) tag.setString("aspect", aspect.getTag());
    }

    private void sync() {
        markDirty();
        if (world != null) world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
    }

    public void checkGrowth() {
        BlockPos p = getPos();
        int l = LegacyMetaBlock.meta(world, p);
        if (l < 7) LegacyMetaBlock.setMeta(world, p, ++l, 3);
        if (l <= 2) return;
        if (l == 3) {
            AspectList al = new AspectList();
            if (aspect != null) al.add(aspect, 1);
            for (EnumFacing f : EnumFacing.HORIZONTALS) {
                TileEntity t = world.getTileEntity(p.offset(f));
                if (t instanceof TileManaPod pod && pod.aspect != null) al.add(pod.aspect, 1);
            }
            if (al.size() > 1) {
                Aspect[] aa = al.getAspects();
                List<Aspect> out = new ArrayList<>();
                for (int i = 0; i < aa.length; i++) {
                    out.add(aa[i]);
                    for (int j = 0; j < aa.length; j++) {
                        if (i == j) continue;
                        Aspect combo = AspectMath.getCombinationResult(aa[i], aa[j]);
                        if (combo != null) {
                            out.add(combo);
                            out.add(combo);
                        }
                    }
                }
                if (!out.isEmpty()) {
                    aspect = out.get(world.rand.nextInt(out.size()));
                    sync();
                }
            }
            if (al.size() >= 1 && aspect == null) {
                aspect = al.getAspectsSortedAmount()[0];
                sync();
            }
        }
        if (aspect == null) {
            if (world.rand.nextInt(8) == 0) aspect = Aspect.PLANT;
            else {
                List<Aspect> primals = Aspect.getPrimalAspects();
                aspect = primals.get(world.rand.nextInt(primals.size()));
            }
            sync();
        }
    }

    @Override
    public AspectList getAspects() {
        return aspect != null && getBlockMetadata() == 7 ? new AspectList().add(aspect, 1) : null;
    }

    @Override public void setAspects(AspectList aspects) { }
    @Override public boolean doesContainerAccept(Aspect tag) { return false; }
    @Override public int addToContainer(Aspect tag, int amount) { return 0; }
    @Override public boolean takeFromContainer(Aspect tag, int amount) { return false; }
    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amount) { return false; }
    @Override public boolean doesContainerContain(AspectList ot) { return false; }
    @Override public int containerContains(Aspect tag) { return 0; }
}
