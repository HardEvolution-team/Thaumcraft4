package com.electrifiedded.thaumcraft4.world.dim;

/** 1.7 ForgeDirection (the ported maze generators index and offset by it). */
public enum ForgeDirection {
    DOWN(0, -1, 0), UP(0, 1, 0), NORTH(0, 0, -1), SOUTH(0, 0, 1), WEST(-1, 0, 0), EAST(1, 0, 0), UNKNOWN(0, 0, 0);

    public final int offsetX, offsetY, offsetZ;
    public static final ForgeDirection[] VALID_DIRECTIONS = {DOWN, UP, NORTH, SOUTH, WEST, EAST};
    private static final int[] OPP = {1, 0, 3, 2, 5, 4, 6};

    ForgeDirection(int x, int y, int z) { offsetX = x; offsetY = y; offsetZ = z; }

    public static ForgeDirection getOrientation(int i) { return i >= 0 && i < 6 ? VALID_DIRECTIONS[i] : UNKNOWN; }
    public ForgeDirection getOpposite() { return getOrientation(OPP[ordinal()]); }
}
