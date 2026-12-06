package com.electrifiedded.thaumcraft4.api;

import net.minecraft.tileentity.TileEntity;

/** TC4 WorldCoordinates: dimension + block position as a map key. */
public class WorldCoordinates implements Comparable<WorldCoordinates> {
    public int x, y, z, dim;

    public WorldCoordinates() {}
    public WorldCoordinates(int x, int y, int z, int d) { this.x = x; this.y = y; this.z = z; this.dim = d; }
    public WorldCoordinates(TileEntity tile) { this(tile.getPos().getX(), tile.getPos().getY(), tile.getPos().getZ(), tile.getWorld().provider.getDimension()); }

    @Override
    public int compareTo(WorldCoordinates o) {
        return dim != o.dim ? dim - o.dim : x != o.x ? x - o.x : y != o.y ? y - o.y : z - o.z;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof WorldCoordinates w && w.x == x && w.y == y && w.z == z && w.dim == dim;
    }

    @Override public int hashCode() { return x * 8976890 + y * 981131 + z; }

    public float getDistanceSquared(int x, int y, int z) {
        float dx = this.x - x, dy = this.y - y, dz = this.z - z;
        return dx * dx + dy * dy + dz * dz;
    }

    public float getDistanceSquaredToWorldCoordinates(WorldCoordinates c) { return getDistanceSquared(c.x, c.y, c.z); }
}
