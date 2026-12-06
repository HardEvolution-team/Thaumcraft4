package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;

/** TC4 TileTubeOneway: passes suction/essentia only in the direction of its facing. */
public class TileTubeOneway extends TileTube {
    @Override void calculateSuction(Aspect filter, boolean restrict, boolean directional) { super.calculateSuction(filter, restrict, true); }
    @Override void equalizeWithNeighbours(boolean directional) { super.equalizeWithNeighbours(true); }
}
