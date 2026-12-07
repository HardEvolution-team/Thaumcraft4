package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.nodes.INode;
import com.electrifiedded.thaumcraft4.api.nodes.NodeModifier;
import com.electrifiedded.thaumcraft4.api.nodes.NodeType;
import com.electrifiedded.thaumcraft4.api.wands.IWandable;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** TC4 TileJarNode (blockJar 2): a captured aura node; it does not recharge, a wand click releases it back into an aura node. */
public class TileJarNode extends TileJar implements INode, IWandable {
    private AspectList aspects = new AspectList();
    private AspectList aspectsBase = new AspectList();
    private NodeType nodeType = NodeType.NORMAL;
    private NodeModifier nodeModifier = null;
    private String id = "";
    public long animate = 0L;
    public boolean drop = true;

    @Override
    public void readCustomNBT(NBTTagCompound t) {
        aspects.readFromNBT(t);
        id = t.getString("nodeId");
        AspectList al = new AspectList();
        NBTTagList tlist = t.getTagList("AspectsBase", 10);
        for (int j = 0; j < tlist.tagCount(); j++) {
            NBTTagCompound rs = tlist.getCompoundTagAt(j);
            if (rs.hasKey("key")) al.add(Aspect.getAspect(rs.getString("key")), rs.getInteger("amount"));
        }
        short oldBase = t.getShort("nodeVisBase");
        aspectsBase = new AspectList();
        if (oldBase > 0 && al.size() == 0) for (Aspect a : aspects.getAspects()) aspectsBase.merge(a, oldBase);
        else aspectsBase = al.copy();
        setNodeType(NodeType.values()[t.getByte("type")]);
        byte mod = t.getByte("modifier");
        setNodeModifier(mod >= 0 ? NodeModifier.values()[mod] : null);
    }

    @Override
    public void writeCustomNBT(NBTTagCompound t) {
        aspects.writeToNBT(t);
        t.setString("nodeId", id);
        NBTTagList tlist = new NBTTagList();
        t.setTag("AspectsBase", tlist);
        for (Aspect a : aspectsBase.getAspects()) {
            if (a == null) continue;
            NBTTagCompound f = new NBTTagCompound();
            f.setString("key", a.getTag());
            f.setInteger("amount", aspectsBase.getAmount(a));
            tlist.appendTag(f);
        }
        t.setByte("type", (byte) getNodeType().ordinal());
        t.setByte("modifier", getNodeModifier() == null ? -1 : (byte) getNodeModifier().ordinal());
    }

    private void sync() {
        markDirty();
        if (world != null) {
            net.minecraft.block.state.IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    @Override public AspectList getAspects() { return aspects; }
    @Override public AspectList getAspectsBase() { return aspectsBase; }

    @Override
    public void setAspects(AspectList a) {
        aspects = a.copy();
        aspectsBase = a.copy();
    }

    @Override
    public int addToContainer(Aspect tt, int am) {
        int out = 0;
        if (aspects.getAmount(tt) + am > aspectsBase.getAmount(tt)) out = aspects.getAmount(tt) + am - aspectsBase.getAmount(tt);
        aspects.add(tt, am - out);
        sync();
        return out;
    }

    @Override
    public boolean takeFromContainer(Aspect tt, int am) {
        if (aspects.getAmount(tt) < am) return false;
        aspects.remove(tt, am);
        sync();
        return true;
    }

    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amt) { return aspects.getAmount(tag) >= amt; }

    @Override
    public boolean doesContainerContain(AspectList ot) {
        for (Aspect tt : ot.getAspects()) if (aspects.getAmount(tt) < ot.getAmount(tt)) return false;
        return true;
    }

    @Override public int containerContains(Aspect tag) { return aspects.getAmount(tag); }
    @Override public boolean doesContainerAccept(Aspect tag) { return true; }
    @Override public NodeType getNodeType() { return nodeType; }
    @Override public void setNodeType(NodeType t) { nodeType = t; }
    @Override public void setNodeModifier(NodeModifier m) { nodeModifier = m; }
    @Override public NodeModifier getNodeModifier() { return nodeModifier; }
    @Override public int getNodeVisBase(Aspect aspect) { return aspectsBase.getAmount(aspect); }
    @Override public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    @Override
    public void setNodeVisBase(Aspect aspect, short base) {
        if (aspectsBase.getAmount(aspect) < base) aspectsBase.merge(aspect, base);
        else aspectsBase.reduce(aspect, aspectsBase.getAmount(aspect) - base);
    }

    /** block event 9: the node was just jarred (sparkles all over the former glass box, jar pops in) */
    @Override
    public boolean receiveClientEvent(int i, int j) {
        if (i != 9) return super.receiveClientEvent(i, j);
        if (world.isRemote) {
            for (int yy = -1; yy < 3; yy++)
                for (int xx = -1; xx < 2; xx++)
                    for (int zz = -1; zz < 2; zz++)
                        com.electrifiedded.thaumcraft4.network.MsgBlockSparkle.clientSparkle(world, pos.add(xx, yy, zz), -9999);
            animate = System.currentTimeMillis() + 1000L;
        }
        return true;
    }

    /** TC4: a wand click breaks the jar and frees the node */
    @Override
    public int onWandRightClick(World world, ItemStack wandstack, EntityPlayer player, int x, int y, int z, int side, int md) {
        BlockPos p = new BlockPos(x, y, z);
        if (!world.isRemote) {
            drop = false;
            AspectList a = getAspects();
            NodeType t = getNodeType();
            NodeModifier m = getNodeModifier();
            String nid = getId();
            world.setBlockState(p, LegacyMetaBlock.state(ConfigBlocks.blockAiry, 0), 3);
            if (world.getTileEntity(p) instanceof TileNode tn) {
                tn.setAspects(a);
                tn.setNodeModifier(m);
                tn.setNodeType(t);
                tn.id = nid;
                tn.markDirty();
                net.minecraft.block.state.IBlockState s = world.getBlockState(p);
                world.notifyBlockUpdate(p, s, s, 3);
            }
        }
        world.playEvent(2001, p, Block.getStateId(LegacyMetaBlock.state(ConfigBlocks.blockJar, 0)));
        world.playSound(x + 0.5, y + 0.5, z + 0.5, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.BLOCKS, 1.0F, 0.9F + world.rand.nextFloat() * 0.2F, false);
        player.swingArm(EnumHand.MAIN_HAND);
        return 0;
    }

    @Override public ItemStack onWandRightClick(World world, ItemStack wandstack, EntityPlayer player) { return null; }
    @Override public void onUsingWandTick(ItemStack wandstack, EntityPlayer player, int count) {}
    @Override public void onWandStoppedUsing(ItemStack wandstack, World world, EntityPlayer player, int count) {}
}
