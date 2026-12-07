package com.electrifiedded.thaumcraft4.items.armor;

import java.util.HashMap;

/**
 * TC4 Hover: per-player hover state of the Thaumostatic Harness. Only the state map is ported so far
 * (the harness itself, its jar GUI and the toggle key are a later item); Boots of the Traveller read it.
 */
public class Hover {
    static final HashMap<Integer, Boolean> hovering = new HashMap<>();

    public static void setHover(int playerId, boolean hover) { hovering.put(playerId, hover); }

    public static boolean getHover(int playerId) { return hovering.getOrDefault(playerId, false); }
}
