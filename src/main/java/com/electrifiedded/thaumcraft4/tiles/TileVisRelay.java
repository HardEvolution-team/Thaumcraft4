package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.visnet.TileVisNode;
import com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler;
import com.electrifiedded.thaumcraft4.api.wands.IWandable;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;

/** TC4 TileVisRelay: relay that links to the closest in-range node of the same attunement; shards set the colour. */
public class TileVisRelay extends TileVisNode implements IWandable {
    public short orientation = 1;
    public byte color = -1;
    /** player entity id -> closest relay (used by the Amulet of Vis Storage, 10.4) */
    public static HashMap<Integer, WeakReference<TileVisRelay>> nearbyPlayers = new HashMap<>();
    public int pulse;
    public float pRed = 0.5F, pGreen = 0.5F, pBlue = 0.5F;
    public static final int[] colors = {16777086, 16727041, 37119, 40960, 15650047, 5592439};
    protected int px, py, pz;
    protected boolean parentLoaded = false;

    @Override public byte getAttunement() { return color; }
    @Override public int getRange() { return 8; }
    @Override public boolean isSource() { return false; }
    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos).grow(8); }

    @Override
    public void parentChanged() {
        if (world != null && world.isRemote) world.checkLightFor(net.minecraft.world.EnumSkyBlock.BLOCK, pos);
    }

    @Override
    public void updateEntity() {
        clientParent();
        super.updateEntity();
        if (!world.isRemote && nodeCounter % 20 == 0) {
            List<EntityPlayer> near = world.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(pos).grow(5.0));
            for (EntityPlayer player : near) {
                WeakReference<TileVisRelay> cur = nearbyPlayers.get(player.getEntityId());
                if (cur == null || cur.get() == null || !(cur.get().getDistanceSq(player.posX, player.posY, player.posZ) < getDistanceSq(player.posX, player.posY, player.posZ)))
                    nearbyPlayers.put(player.getEntityId(), new WeakReference<>(this));
            }
        }
        if (pulse > 0) pulse--;
        if (world.isRemote) {
            pRed = Math.min(1.0F, pRed + 0.025F);
            pGreen = Math.min(1.0F, pGreen + 0.025F);
            pBlue = Math.min(1.0F, pBlue + 0.025F);
        }
    }

    /** client: the parent is sent as an offset, resolve it once the tile exists */
    private void clientParent() {
        if (world.isRemote && parentLoaded) {
            if (px == 0 && py == 0 && pz == 0) setParent(null);
            else if (world.getTileEntity(pos.add(-px, -py, -pz)) instanceof TileVisNode t) setParent(new WeakReference<>(t));
            parentLoaded = false;
            parentChanged();
        }
    }

    @Override public void triggerConsumeEffect(Aspect aspect) { addPulse(aspect); }

    protected void addPulse(Aspect aspect) {
        int c = Aspect.getPrimalAspects().indexOf(aspect);
        if (c >= 0 && pulse == 0) {
            pulse = 5;
            world.addBlockEvent(pos, getBlockType(), 0, c);
        }
    }

    @Override
    public boolean receiveClientEvent(int i, int j) {
        if (i != 0) return super.receiveClientEvent(i, j);
        if (world.isRemote) {
            int c = colors[j];
            pulse = 5;
            pRed = (c >> 16 & 255) / 255.0F;
            pGreen = (c >> 8 & 255) / 255.0F;
            pBlue = (c & 255) / 255.0F;
            for (WeakReference<TileVisNode> vr = getParent(); VisNetHandler.isNodeValid(vr) && vr.get() instanceof TileVisRelay r && r.pulse == 0; vr = vr.get().getParent()) {
                r.pRed = pRed; r.pGreen = pGreen; r.pBlue = pBlue; r.pulse = 5;
            }
        }
        return true;
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        orientation = tag.getShort("orientation");
        color = tag.getByte("color");
        px = tag.getByte("px");
        py = tag.getByte("py");
        pz = tag.getByte("pz");
        parentLoaded = true;
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setShort("orientation", orientation);
        tag.setByte("color", color);
        if (VisNetHandler.isNodeValid(getParent())) {
            TileVisNode p = getParent().get();
            tag.setByte("px", (byte) (pos.getX() - p.getPos().getX()));
            tag.setByte("py", (byte) (pos.getY() - p.getPos().getY()));
            tag.setByte("pz", (byte) (pos.getZ() - p.getPos().getZ()));
        } else {
            tag.setByte("px", (byte) 0);
            tag.setByte("py", (byte) 0);
            tag.setByte("pz", (byte) 0);
        }
    }

    /** cycles the attunement colour and re-links */
    public void setColor(int c) {
        color = (byte) c;
        removeThisNode();
        nodeRefresh = true;
        markDirty();
        net.minecraft.block.state.IBlockState s = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, s, s, 3);
        TC4Sounds.atEntityPos(world, pos, "crystal", 0.2F, 1.0F);
    }

    @Override
    public int onWandRightClick(World world, ItemStack wandstack, EntityPlayer player, int x, int y, int z, int side, int md) {
        if (!world.isRemote) {
            int c = color + 1;
            setColor(c > 5 ? -1 : c);
        }
        return 0;
    }

    @Override public ItemStack onWandRightClick(World world, ItemStack wandstack, EntityPlayer player) { return null; }
    @Override public void onUsingWandTick(ItemStack wandstack, EntityPlayer player, int count) {}
    @Override public void onWandStoppedUsing(ItemStack wandstack, World world, EntityPlayer player, int count) {}
}
