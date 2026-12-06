package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;

/** TC4 TileTubeRestrict: halves the suction it passes on. */
public class TileTubeRestrict extends TileTube {
    @Override void calculateSuction(Aspect filter, boolean restrict, boolean dir) { super.calculateSuction(filter, true, dir); }
}
