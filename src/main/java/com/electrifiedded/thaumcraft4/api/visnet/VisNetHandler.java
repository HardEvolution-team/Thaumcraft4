package com.electrifiedded.thaumcraft4.api.visnet;

import com.electrifiedded.thaumcraft4.api.WorldCoordinates;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;

/** TC4 VisNetHandler: tree of source nodes and relays, drains vis from the closest node of each network in range. */
public class VisNetHandler {
    public static HashMap<Integer, HashMap<WorldCoordinates, WeakReference<TileVisNode>>> sources = new HashMap<>();
    static ArrayList<WorldCoordinates> cache = new ArrayList<>();
    private static final HashMap<WorldCoordinates, ArrayList<WeakReference<TileVisNode>>> nearbyNodes = new HashMap<>();

    /** TC4 generateVisEffect: PacketFXVisDrain to everyone within 32 blocks of the drainer (offsets fit a short). */
    public static void visEffect(World world, int x, int y, int z, int x2, int y2, int z2, int color) {
        if (world.isRemote || Math.abs(x2 - x) > 32000 || Math.abs(y2 - y) > 32000 || Math.abs(z2 - z) > 32000) return;
        com.electrifiedded.thaumcraft4.network.TC4Network.CHANNEL.sendToAllAround(
                new com.electrifiedded.thaumcraft4.network.MsgVisDrain(x, y, z, x2, y2, z2, color),
                new net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint(world.provider.getDimension(), x, y, z, 32.0));
    }

    public static int drainVis(World world, int x, int y, int z, Aspect aspect, int amount) {
        int drained = 0;
        WorldCoordinates drainer = new WorldCoordinates(x, y, z, world.provider.getDimension());
        if (!nearbyNodes.containsKey(drainer)) calculateNearbyNodes(world, x, y, z);
        ArrayList<WeakReference<TileVisNode>> nodes = nearbyNodes.get(drainer);
        if (nodes != null) {
            for (WeakReference<TileVisNode> ref : nodes) {
                TileVisNode node = ref.get();
                if (node == null) continue;
                int a = node.consumeVis(aspect, amount);
                drained += a;
                amount -= a;
                if (a > 0) {
                    BlockPos np = node.getPos();
                    visEffect(world, x, y, z, np.getX(), np.getY(), np.getZ(), Aspect.getPrimalAspects().indexOf(aspect));
                }
                if (amount <= 0) break;
            }
        }
        return drained;
    }

    public static void addSource(World world, TileVisNode vs) {
        HashMap<WorldCoordinates, WeakReference<TileVisNode>> list = sources.computeIfAbsent(world.provider.getDimension(), k -> new HashMap<>());
        list.put(vs.getLocation(), new WeakReference<>(vs));
        nearbyNodes.clear();
    }

    public static boolean isNodeValid(WeakReference<TileVisNode> node) {
        return node != null && node.get() != null && !node.get().isInvalid();
    }

    public static WeakReference<TileVisNode> addNode(World world, TileVisNode vn) {
        WeakReference<TileVisNode> ref = new WeakReference<>(vn);
        HashMap<WorldCoordinates, WeakReference<TileVisNode>> list = sources.get(world.provider.getDimension());
        if (list == null) return null;
        ArrayList<Object[]> nearby = new ArrayList<>();
        for (WeakReference<TileVisNode> root : new ArrayList<>(list.values())) {
            if (!isNodeValid(root)) continue;
            TileVisNode source = root.get();
            float r = inRange(vn.getLocation(), source.getLocation(), vn.getRange());
            if (r > 0.0F) nearby.add(new Object[]{source, r - vn.getRange() * 2});
            nearby = findClosestNodes(vn, source, nearby);
            cache.clear();
        }
        float dist = Float.MAX_VALUE;
        TileVisNode closest = null;
        for (Object[] o : nearby) {
            TileVisNode c = (TileVisNode) o[0];
            if ((Float) o[1] < dist && (vn.getAttunement() == -1 || c.getAttunement() == -1 || vn.getAttunement() == c.getAttunement())
                    && canNodeBeSeen(vn, c)) {
                dist = (Float) o[1];
                closest = c;
            }
        }
        if (closest != null) {
            closest.getChildren().add(ref);
            nearbyNodes.clear();
            return new WeakReference<>(closest);
        }
        return null;
    }

    public static ArrayList<Object[]> findClosestNodes(TileVisNode target, TileVisNode parent, ArrayList<Object[]> in) {
        if (cache.size() > 512 || cache.contains(new WorldCoordinates(parent))) return in;
        cache.add(new WorldCoordinates(parent));
        for (WeakReference<TileVisNode> cw : parent.getChildren()) {
            TileVisNode child = cw.get();
            if (child != null && !child.equals(target) && !child.equals(parent)) {
                float r2 = inRange(child.getLocation(), target.getLocation(), target.getRange());
                if (r2 > 0.0F) in.add(new Object[]{child, r2});
                in = findClosestNodes(target, child, in);
            }
        }
        return in;
    }

    private static float inRange(WorldCoordinates a, WorldCoordinates b, int range) {
        float d = a.getDistanceSquaredToWorldCoordinates(b);
        return d > range * range ? -1.0F : d;
    }

    private static void calculateNearbyNodes(World world, int x, int y, int z) {
        HashMap<WorldCoordinates, WeakReference<TileVisNode>> list = sources.get(world.provider.getDimension());
        if (list == null) return;
        ArrayList<WeakReference<TileVisNode>> cn = new ArrayList<>();
        WorldCoordinates drainer = new WorldCoordinates(x, y, z, world.provider.getDimension());
        for (WeakReference<TileVisNode> root : new ArrayList<>(list.values())) {
            if (!isNodeValid(root)) continue;
            TileVisNode source = root.get();
            TileVisNode closest = null;
            float range = Float.MAX_VALUE;
            float r = inRange(drainer, source.getLocation(), source.getRange());
            if (r > 0.0F) { range = r; closest = source; }
            for (WeakReference<TileVisNode> child : getAllChildren(source, new ArrayList<>())) {
                TileVisNode n = child.get();
                if (n != null && !n.equals(source)) {
                    float r2 = inRange(n.getLocation(), drainer, n.getRange());
                    if (r2 > 0.0F && r2 < range) { range = r2; closest = n; }
                }
            }
            if (closest != null) cn.add(new WeakReference<>(closest));
        }
        nearbyNodes.put(drainer, cn);
    }

    private static ArrayList<WeakReference<TileVisNode>> getAllChildren(TileVisNode source, ArrayList<WeakReference<TileVisNode>> list) {
        for (WeakReference<TileVisNode> child : source.getChildren()) {
            TileVisNode n = child.get();
            if (n != null && n.getWorld() != null && n.getWorld().isBlockLoaded(n.getPos())) {
                list.add(child);
                list = getAllChildren(n, list);
            }
        }
        return list;
    }

    /** line of sight between two nodes: only the target block may be hit (the source block is ignored) */
    public static boolean canNodeBeSeen(TileVisNode source, TileVisNode target) {
        World w = source.getWorld();
        Vec3d a = new Vec3d(source.getPos()).add(0.5, 0.5, 0.5), b = new Vec3d(target.getPos()).add(0.5, 0.5, 0.5);
        Vec3d dir = b.subtract(a).normalize();
        RayTraceResult mop = w.rayTraceBlocks(a.add(dir.scale(0.6)), b, false, true, false);
        return mop == null || mop.typeOfHit == RayTraceResult.Type.BLOCK && mop.getBlockPos().equals(target.getPos());
    }

    public static void clearWorld(int dim) {
        sources.remove(dim);
        nearbyNodes.clear();
    }
}
