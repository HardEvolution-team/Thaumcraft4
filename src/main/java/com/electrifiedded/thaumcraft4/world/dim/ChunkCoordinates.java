package com.electrifiedded.thaumcraft4.world.dim;

/** 1.7 ChunkCoordinates (mutable block position list entries). */
public class ChunkCoordinates {
    public int posX, posY, posZ;

    public ChunkCoordinates(int x, int y, int z) { posX = x; posY = y; posZ = z; }

    @Override public boolean equals(Object o) { return o instanceof ChunkCoordinates c && c.posX == posX && c.posY == posY && c.posZ == posZ; }
    @Override public int hashCode() { return posX + posZ * 31 + posY * 961; }
}
