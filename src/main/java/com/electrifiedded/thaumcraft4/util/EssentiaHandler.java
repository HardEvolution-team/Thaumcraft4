package com.electrifiedded.thaumcraft4.util;

import com.electrifiedded.thaumcraft4.api.WorldCoordinates;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectSource;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * TC4 EssentiaHandler: machines pull essentia out of IAspectSource tiles (jars, reservoirs...) within a range without
 * tubes. Sources are cached per machine and re-scanned 5 s after a failed lookup. direction == null = all around (TC4 UNKNOWN).
 * The TC4 mirror special case and the FX packet (PacketFXEssentiaSource) come with 9.2 / 14.3.
 */
public class EssentiaHandler {
    private static final long DELAY = 5000L;
    private static final HashMap<WorldCoordinates, ArrayList<WorldCoordinates>> sources = new HashMap<>();
    private static final HashMap<WorldCoordinates, Long> sourcesDelay = new HashMap<>();

    /** hook for the essentia FX (14.3): (world, tile, source position, aspect colour) */

    public static boolean drainEssentia(TileEntity tile, Aspect aspect, EnumFacing direction, int range) {
        return drainEssentia(tile, aspect, direction, range, false);
    }

    public static boolean drainEssentia(TileEntity tile, Aspect aspect, EnumFacing direction, int range, boolean ignoreMirror) {
        WorldCoordinates loc = new WorldCoordinates(tile);
        if (!sources.containsKey(loc)) {
            getSources(tile.getWorld(), loc, direction, range);
            return sources.containsKey(loc) && drainEssentia(tile, aspect, direction, range, ignoreMirror);
        }
        for (WorldCoordinates source : sources.get(loc)) {
            TileEntity st = tile.getWorld().getTileEntity(new net.minecraft.util.math.BlockPos(source.x, source.y, source.z));
            if (!(st instanceof IAspectSource as)) break;
            if (ignoreMirror && st.getClass().getSimpleName().equals("TileMirrorEssentia")) continue;
            if (as.takeFromContainer(aspect, 1)) {
                com.electrifiedded.thaumcraft4.network.TC4Network.CHANNEL.sendToAllAround(new com.electrifiedded.thaumcraft4.network.MsgEssentiaSource(
                        tile.getPos().getX(), tile.getPos().getY(), tile.getPos().getZ(), tile.getPos().getX() - source.x, tile.getPos().getY() - source.y,
                        tile.getPos().getZ() - source.z, aspect.getColor()), new net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint(
                        tile.getWorld().provider.getDimension(), tile.getPos().getX(), tile.getPos().getY(), tile.getPos().getZ(), 32.0));
                return true;
            }
        }
        sources.remove(loc);
        sourcesDelay.put(loc, System.currentTimeMillis() + DELAY);
        return false;
    }

    public static boolean findEssentia(TileEntity tile, Aspect aspect, EnumFacing direction, int range) {
        WorldCoordinates loc = new WorldCoordinates(tile);
        if (!sources.containsKey(loc)) {
            getSources(tile.getWorld(), loc, direction, range);
            return sources.containsKey(loc) && findEssentia(tile, aspect, direction, range);
        }
        for (WorldCoordinates source : sources.get(loc)) {
            TileEntity st = tile.getWorld().getTileEntity(new net.minecraft.util.math.BlockPos(source.x, source.y, source.z));
            if (!(st instanceof IAspectSource as)) break;
            if (as.doesContainerContainAmount(aspect, 1)) return true;
        }
        sources.remove(loc);
        sourcesDelay.put(loc, System.currentTimeMillis() + DELAY);
        return false;
    }

    private static void getSources(World world, WorldCoordinates loc, EnumFacing direction, int range) {
        Long d = sourcesDelay.get(loc);
        if (d != null) {
            if (d > System.currentTimeMillis()) return;
            sourcesDelay.remove(loc);
        }
        ArrayList<WorldCoordinates> list = new ArrayList<>();
        int start = 0;
        if (direction == null) {
            start = -range;
            direction = EnumFacing.UP;
        }
        for (int aa = -range; aa <= range; aa++)
            for (int bb = -range; bb <= range; bb++)
                for (int cc = start; cc < range; cc++) {
                    if (aa == 0 && bb == 0 && cc == 0) continue;
                    int xx = loc.x, yy = loc.y, zz = loc.z;
                    if (direction.getYOffset() != 0) {
                        xx += aa; yy += cc * direction.getYOffset(); zz += bb;
                    } else if (direction.getXOffset() == 0) {
                        xx += aa; yy += bb; zz += cc * direction.getZOffset();
                    } else {
                        xx += cc * direction.getXOffset(); yy += aa; zz += bb;
                    }
                    net.minecraft.util.math.BlockPos p = new net.minecraft.util.math.BlockPos(xx, yy, zz);
                    if (!world.isBlockLoaded(p)) continue;
                    if (world.getTileEntity(p) instanceof IAspectSource) list.add(new WorldCoordinates(xx, yy, zz, loc.dim));
                }
        if (!list.isEmpty()) sources.put(loc, list);
        else sourcesDelay.put(loc, System.currentTimeMillis() + DELAY);
    }

    public static void refreshSources(TileEntity tile) {
        sources.remove(new WorldCoordinates(tile));
    }
}
