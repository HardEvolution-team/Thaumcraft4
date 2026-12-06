package com.electrifiedded.thaumcraft4;

import com.electrifiedded.thaumcraft4.blocks.BlockTable;
import com.electrifiedded.thaumcraft4.container.ContainerResearchTable;
import com.electrifiedded.thaumcraft4.tiles.TileResearchTable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

import java.util.HashMap;
import java.util.Map;

/** TC4 CommonProxy/ClientProxy getServer/ClientGuiElement (same GUI ids); client screens are added by ClientInit. */
public class TC4GuiHandler implements IGuiHandler {
    public interface Factory { Object make(EntityPlayer player, World world, TileEntity te); }

    public static final Map<Integer, Factory> SERVER = new HashMap<>(), CLIENT = new HashMap<>();

    static {
        SERVER.put(BlockTable.GUI_RESEARCH_TABLE, (p, w, te) -> te instanceof TileResearchTable t ? new ContainerResearchTable(p.inventory, t) : null);
        SERVER.put(BlockTable.GUI_ARCANE_WORKBENCH, (p, w, te) -> te instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneWorkbench t ? new com.electrifiedded.thaumcraft4.container.ContainerArcaneWorkbench(p.inventory, t) : null);
        SERVER.put(BlockTable.GUI_DECONSTRUCTION_TABLE, (p, w, te) -> te instanceof com.electrifiedded.thaumcraft4.tiles.TileDeconstructionTable t ? new com.electrifiedded.thaumcraft4.container.ContainerDeconstructionTable(p.inventory, t) : null);
        SERVER.put(com.electrifiedded.thaumcraft4.blocks.BlockStoneDevice.GUI_ALCHEMY_FURNACE, (p, w, te) -> te instanceof com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnace t ? new com.electrifiedded.thaumcraft4.container.ContainerAlchemyFurnace(p.inventory, t) : null);
        SERVER.put(com.electrifiedded.thaumcraft4.blocks.BlockMetalDevice.GUI_THAUMATORIUM, (p, w, te) -> te instanceof com.electrifiedded.thaumcraft4.tiles.TileThaumatorium t ? new com.electrifiedded.thaumcraft4.container.ContainerThaumatorium(p.inventory, t) : null);
    }

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        Factory f = SERVER.get(id);
        return f == null ? null : f.make(player, world, world.getTileEntity(new BlockPos(x, y, z)));
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        Factory f = CLIENT.get(id);
        return f == null ? null : f.make(player, world, world.getTileEntity(new BlockPos(x, y, z)));
    }
}
