package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import net.minecraft.nbt.NBTTagCompound;

/** TC4 TileTubeFilter: only lets the label's aspect through (suction of other aspects is ignored). */
public class TileTubeFilter extends TileTube implements IAspectContainer {
    public Aspect aspectFilter = null;

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        super.readCustomNBT(tag);
        aspectFilter = Aspect.getAspect(tag.getString("AspectFilter"));
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        super.writeCustomNBT(tag);
        if (aspectFilter != null) tag.setString("AspectFilter", aspectFilter.getTag());
    }

    @Override void calculateSuction(Aspect filter, boolean restrict, boolean dir) { super.calculateSuction(aspectFilter, restrict, dir); }

    @Override public AspectList getAspects() { return aspectFilter != null ? new AspectList().add(aspectFilter, -1) : null; }
    @Override public void setAspects(AspectList aspects) {}
    @Override public boolean doesContainerAccept(Aspect tag) { return false; }
    @Override public int addToContainer(Aspect tag, int amount) { return 0; }
    @Override public boolean takeFromContainer(Aspect tag, int amount) { return false; }
    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amount) { return false; }
    @Override public boolean doesContainerContain(AspectList ot) { return false; }
    @Override public int containerContains(Aspect tag) { return 0; }
}
