package com.electrifiedded.thaumcraft4.research;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;

import java.util.HashMap;

/** TC4 ResearchNoteData + ResearchManager.HexEntry. Hex entry type: 0 = empty, 1 = research aspect (fixed), 2 = placed by the player. */
public class ResearchNoteData {
    public String key;
    public int color;
    public HashMap<String, HexEntry> hexEntries = new HashMap<>();
    public HashMap<String, HexUtils.Hex> hexes = new HashMap<>();
    public boolean complete;
    public int copies;

    public boolean isComplete() { return complete; }

    public static class HexEntry {
        public Aspect aspect;
        public int type;

        public HexEntry(Aspect aspect, int type) {
            this.aspect = aspect;
            this.type = type;
        }
    }
}
