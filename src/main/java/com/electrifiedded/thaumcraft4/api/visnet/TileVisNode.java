package com.electrifiedded.thaumcraft4.api.visnet;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.WorldCoordinates;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;

/** TC4 TileVisNode: one node of the vis network (tree: a source and relays hanging off it). */
public abstract class TileVisNode extends TileThaumcraft {
    WeakReference<TileVisNode> parent = null;
    ArrayList<WeakReference<TileVisNode>> children = new ArrayList<>();
    protected int nodeCounter = 0;
    private boolean nodeRegged = false;
    public boolean nodeRefresh = false;

    public WorldCoordinates getLocation() { return new WorldCoordinates(this); }
    public abstract int getRange();
    public abstract boolean isSource();

    @Override public boolean isTicking() { return true; }

    public int consumeVis(Aspect aspect, int vis) {
        if (VisNetHandler.isNodeValid(getParent())) {
            int out = getParent().get().consumeVis(aspect, vis);
            if (out > 0) triggerConsumeEffect(aspect);
            return out;
        }
        return 0;
    }

    public void removeThisNode() {
        for (WeakReference<TileVisNode> n : getChildren()) if (n != null && n.get() != null) n.get().removeThisNode();
        children = new ArrayList<>();
        if (VisNetHandler.isNodeValid(getParent())) getParent().get().nodeRefresh = true;
        setParent(null);
        parentChanged();
        if (isSource() && world != null) {
            HashMap<WorldCoordinates, WeakReference<TileVisNode>> list = VisNetHandler.sources.get(world.provider.getDimension());
            if (list != null) list.remove(getLocation());
        }
        if (world != null && !world.isRemote) {
            net.minecraft.block.state.IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    @Override
    public void invalidate() {
        removeThisNode();
        super.invalidate();
    }

    public void triggerConsumeEffect(Aspect aspect) {}
    public WeakReference<TileVisNode> getParent() { return parent; }

    public WeakReference<TileVisNode> getRootSource() {
        return VisNetHandler.isNodeValid(getParent()) ? getParent().get().getRootSource() : isSource() ? new WeakReference<>(this) : null;
    }

    public void setParent(WeakReference<TileVisNode> parent) { this.parent = parent; }
    public ArrayList<WeakReference<TileVisNode>> getChildren() { return children; }

    @Override
    public void updateEntity() {
        if (world.isRemote || !(nodeCounter++ % 40 == 0 || nodeRefresh)) return;
        if (!nodeRefresh && children.size() > 0) {
            for (WeakReference<TileVisNode> n : children) {
                if (n == null || n.get() == null || !VisNetHandler.canNodeBeSeen(this, n.get())) { nodeRefresh = true; break; }
            }
        }
        if (nodeRefresh) {
            for (WeakReference<TileVisNode> n : children) if (n.get() != null) n.get().nodeRefresh = true;
            children.clear();
            parent = null;
        }
        if (isSource() && !nodeRegged) {
            VisNetHandler.addSource(getWorld(), this);
            nodeRegged = true;
        } else if (!isSource() && !VisNetHandler.isNodeValid(getParent())) {
            setParent(VisNetHandler.addNode(getWorld(), this));
            nodeRefresh = true;
        }
        if (nodeRefresh) {
            net.minecraft.block.state.IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
            parentChanged();
        }
        nodeRefresh = false;
    }

    public void parentChanged() {}
    public byte getAttunement() { return -1; }
}
