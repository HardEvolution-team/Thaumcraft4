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

    /** GUIs bound to an entity (TC4 passed the entity id as x): pech trade (1), golems/trunk later. */
    public interface EntityFactory { Object make(EntityPlayer player, World world, net.minecraft.entity.Entity e); }

    public static final Map<Integer, EntityFactory> ENTITY_SERVER = new HashMap<>(), ENTITY_CLIENT = new HashMap<>();

    static {
        ENTITY_SERVER.put(com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase.GUI_GOLEM, (p, w, e) ->
                e instanceof com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase g ? new com.electrifiedded.thaumcraft4.entities.golems.ContainerGolem(p.inventory, g.inventory) : null);
        ENTITY_SERVER.put(com.electrifiedded.thaumcraft4.entities.golems.EntityTravelingTrunk.GUI_TRUNK, (p, w, e) ->
                e instanceof com.electrifiedded.thaumcraft4.entities.golems.EntityTravelingTrunk t ? new com.electrifiedded.thaumcraft4.entities.golems.ContainerTravelingTrunk(p.inventory, w, t) : null);
        ENTITY_SERVER.put(com.electrifiedded.thaumcraft4.entities.monster.EntityPech.GUI_PECH, (p, w, e) ->
                e instanceof com.electrifiedded.thaumcraft4.entities.monster.EntityPech pech ? new com.electrifiedded.thaumcraft4.container.ContainerPech(p.inventory, w, pech) : null);
        SERVER.put(com.electrifiedded.thaumcraft4.items.ItemHandMirror.GUI_HAND_MIRROR, (p, w, te) -> new com.electrifiedded.thaumcraft4.container.ContainerHandMirror(p.inventory, w));
        SERVER.put(com.electrifiedded.thaumcraft4.items.armor.ItemHoverHarness.GUI_HARNESS, (p, w, te) -> new com.electrifiedded.thaumcraft4.container.ContainerHoverHarness(p.inventory, w));
        SERVER.put(com.electrifiedded.thaumcraft4.items.baubles.ItemFocusPouch.GUI_POUCH, (p, w, te) -> new com.electrifiedded.thaumcraft4.container.ContainerFocusPouch(p.inventory, w));
        SERVER.put(BlockTable.GUI_RESEARCH_TABLE, (p, w, te) -> te instanceof TileResearchTable t ? new ContainerResearchTable(p.inventory, t) : null);
        SERVER.put(BlockTable.GUI_ARCANE_WORKBENCH, (p, w, te) -> te instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneWorkbench t ? new com.electrifiedded.thaumcraft4.container.ContainerArcaneWorkbench(p.inventory, t) : null);
        SERVER.put(BlockTable.GUI_DECONSTRUCTION_TABLE, (p, w, te) -> te instanceof com.electrifiedded.thaumcraft4.tiles.TileDeconstructionTable t ? new com.electrifiedded.thaumcraft4.container.ContainerDeconstructionTable(p.inventory, t) : null);
        SERVER.put(com.electrifiedded.thaumcraft4.blocks.BlockStoneDevice.GUI_ALCHEMY_FURNACE, (p, w, te) -> te instanceof com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnace t ? new com.electrifiedded.thaumcraft4.container.ContainerAlchemyFurnace(p.inventory, t) : null);
        SERVER.put(com.electrifiedded.thaumcraft4.blocks.BlockWoodenDevice.GUI_BORE, (p, w, te) -> te instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneBore t ? new com.electrifiedded.thaumcraft4.container.ContainerArcaneBore(p.inventory, t) : null);
        SERVER.put(com.electrifiedded.thaumcraft4.blocks.BlockStoneDevice.GUI_SPA, (p, w, te) -> te instanceof com.electrifiedded.thaumcraft4.tiles.TileSpa t ? new com.electrifiedded.thaumcraft4.container.ContainerSpa(p.inventory, t) : null);
        SERVER.put(com.electrifiedded.thaumcraft4.blocks.BlockStoneDevice.GUI_FOCAL_MANIPULATOR, (p, w, te) -> te instanceof com.electrifiedded.thaumcraft4.tiles.TileFocalManipulator t ? new com.electrifiedded.thaumcraft4.container.ContainerFocalManipulator(p.inventory, t) : null);
        SERVER.put(com.electrifiedded.thaumcraft4.blocks.BlockMetalDevice.GUI_THAUMATORIUM, (p, w, te) -> te instanceof com.electrifiedded.thaumcraft4.tiles.TileThaumatorium t ? new com.electrifiedded.thaumcraft4.container.ContainerThaumatorium(p.inventory, t) : null);
    }

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        EntityFactory ef = ENTITY_SERVER.get(id);
        if (ef != null) return ef.make(player, world, world.getEntityByID(x));
        Factory f = SERVER.get(id);
        return f == null ? null : f.make(player, world, world.getTileEntity(new BlockPos(x, y, z)));
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        EntityFactory ef = ENTITY_CLIENT.get(id);
        if (ef != null) return ef.make(player, world, world.getEntityByID(x));
        Factory f = CLIENT.get(id);
        return f == null ? null : f.make(player, world, world.getTileEntity(new BlockPos(x, y, z)));
    }
}
