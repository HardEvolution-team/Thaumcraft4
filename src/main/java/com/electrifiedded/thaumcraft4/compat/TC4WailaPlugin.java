package com.electrifiedded.thaumcraft4.compat;

import com.electrifiedded.thaumcraft4.api.IGoggles;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.nodes.INode;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaPlugin;
import mcp.mobius.waila.api.IWailaRegistrar;
import mcp.mobius.waila.api.WailaPlugin;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import java.util.List;

/** HWYLA: shows the aspects of Thaumcraft containers and nodes while the player wears Goggles of Revealing (like the TC4 in-world tags). */
@WailaPlugin
public class TC4WailaPlugin implements IWailaPlugin, IWailaDataProvider {
    @Override
    public void register(IWailaRegistrar r) {
        r.registerBodyProvider(this, TileEntity.class);
    }

    @Override
    public List<String> getWailaBody(ItemStack stack, List<String> tip, IWailaDataAccessor acc, IWailaConfigHandler cfg) {
        TileEntity te = acc.getTileEntity();
        EntityPlayer p = acc.getPlayer();
        if (te == null || p == null) return tip;
        ItemStack head = p.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
        if (!(head.getItem() instanceof IGoggles g) || !g.showIngamePopups(head, p)) return tip;
        if (te instanceof INode n) tip.add("Node: " + n.getNodeType().name().toLowerCase());
        if (te instanceof IAspectContainer c) {
            AspectList al = c.getAspects();
            if (al != null) for (Aspect a : al.getAspectsSortedAmount()) tip.add(a.getName() + " x " + al.getAmount(a));
        }
        return tip;
    }
}
