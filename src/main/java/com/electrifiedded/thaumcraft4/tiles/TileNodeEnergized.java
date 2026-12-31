package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.nodes.NodeModifier;
import com.electrifiedded.thaumcraft4.api.nodes.NodeType;
import com.electrifiedded.thaumcraft4.api.visnet.TileVisNode;
import com.electrifiedded.thaumcraft4.research.AspectMath;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.MathHelper;

/** TC4 TileNodeEnergized: an aura node turned into a vis network source (BlockAiry meta 5). */
public class TileNodeEnergized extends TileVisNode implements IAspectContainer {
    private AspectList auraBase = new AspectList().add(Aspect.AIR, 20).add(Aspect.FIRE, 20).add(Aspect.EARTH, 20)
            .add(Aspect.WATER, 20).add(Aspect.ORDER, 20).add(Aspect.ENTROPY, 20);
    AspectList visBase = new AspectList();
    AspectList vis = new AspectList();
    private NodeType nodeType = NodeType.NORMAL;
    private NodeModifier nodeModifier = null;
    String id = "blank";

    /** drawn after translucent blocks, like {@link TileNode#shouldRenderInPass} */
    @Override
    public boolean shouldRenderInPass(int pass) { return pass == 1; }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (world.isRemote) return;
        if (getNodeType() == NodeType.UNSTABLE && world.rand.nextInt(500) == 1) visBase = new AspectList();
        if (visBase.size() == 0 && getAuraBase().size() > 0) setupNode();
        vis = visBase.copy();
    }

    public void setupNode() {
        visBase = new AspectList();
        AspectList temp = AspectMath.reduceToPrimals(getAuraBase(), true);
        for (Aspect aspect : temp.getAspects()) {
            int amt = temp.getAmount(aspect);
            if (getNodeModifier() == NodeModifier.BRIGHT) amt = (int) (amt * 1.2F);
            if (getNodeModifier() == NodeModifier.PALE) amt = (int) (amt * 0.8F);
            if (getNodeModifier() == NodeModifier.FADING) amt = (int) (amt * 0.5F);
            amt = MathHelper.floor(MathHelper.sqrt(amt));
            if (getNodeType() == NodeType.UNSTABLE) amt += world.rand.nextInt(5) - 2;
            if (amt >= 1) visBase.merge(aspect, amt);
        }
        markDirty();
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        id = tag.getString("nodeId");
        setNodeType(NodeType.values()[tag.getByte("type")]);
        byte mod = tag.getByte("modifier");
        setNodeModifier(mod >= 0 ? NodeModifier.values()[mod] : null);
        visBase.aspects.clear();
        NBTTagList list = tag.getTagList("AEB", 10);
        for (int j = 0; j < list.tagCount(); j++) {
            NBTTagCompound rs = list.getCompoundTagAt(j);
            if (rs.hasKey("key")) visBase.add(Aspect.getAspect(rs.getString("key")), rs.getInteger("amount"));
        }
        getAuraBase().readFromNBT(tag);
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setString("nodeId", id);
        tag.setByte("type", (byte) getNodeType().ordinal());
        tag.setByte("modifier", getNodeModifier() == null ? -1 : (byte) getNodeModifier().ordinal());
        NBTTagList list = new NBTTagList();
        tag.setTag("AEB", list);
        for (Aspect aspect : visBase.getAspects()) {
            if (aspect == null) continue;
            NBTTagCompound f = new NBTTagCompound();
            f.setString("key", aspect.getTag());
            f.setInteger("amount", visBase.getAmount(aspect));
            list.appendTag(f);
        }
        getAuraBase().writeToNBT(tag);
    }

    public NodeType getNodeType() { return nodeType; }
    public void setNodeType(NodeType t) { nodeType = t; }
    public NodeModifier getNodeModifier() { return nodeModifier; }
    public void setNodeModifier(NodeModifier m) { nodeModifier = m; }
    @Override public int getRange() { return 8; }
    @Override public boolean isSource() { return true; }

    @Override
    public int consumeVis(Aspect aspect, int amount) {
        int drain = Math.min(vis.getAmount(aspect), amount);
        if (drain > 0) vis.reduce(aspect, drain);
        return drain;
    }

    public AspectList getAuraBase() { return auraBase; }
    @Override public AspectList getAspects() { return visBase; }
    @Override public void setAspects(AspectList aspects) { auraBase = aspects; }
    @Override public boolean doesContainerAccept(Aspect tag) { return false; }
    @Override public int addToContainer(Aspect tag, int amount) { return 0; }
    @Override public boolean takeFromContainer(Aspect tag, int amount) { return false; }
    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amount) { return false; }
    @Override public boolean doesContainerContain(AspectList ot) { return false; }
    @Override public int containerContains(Aspect tag) { return 0; }

    /** 1.7 Forge refreshed modded tiles on any meta change: node <-> energized node (BlockAiry 0 / 5) must swap tiles. */
    @Override
    public boolean shouldRefresh(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.state.IBlockState oldState, net.minecraft.block.state.IBlockState newState) {
        return oldState != newState;
    }
}
