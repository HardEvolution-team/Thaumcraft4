package com.electrifiedded.thaumcraft4.research;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Per-player TC4 knowledge (TC4 kept it in name-keyed maps + a .thaum file; here it is a player capability).
 * NBT layout = the TC4 .thaum file (THAUMCRAFT.RESEARCH / ASPECTS / SCAN.*, Thaumcraft.eldritch*, shielding),
 * stored under the capability key thaumcraft4:knowledge, so it never touches Thaumcraft 6 data.
 */
public class PlayerKnowledge {
    public final Set<String> research = new LinkedHashSet<>();
    public final AspectList aspects = new AspectList();
    public final Set<String> objectsScanned = new LinkedHashSet<>();
    public final Set<String> entitiesScanned = new LinkedHashSet<>();
    public final Set<String> phenomenaScanned = new LinkedHashSet<>();
    public int warpPerm, warpSticky, warpTemp, warpCounter;
    public int runicCharge = -1; // -1 = none stored (TC4 only saved it when present)

    // ---- research ----
    public boolean isResearchComplete(String key) { return research.contains(key); }
    /** @return true if newly completed */
    public boolean completeResearch(String key) { return key != null && !key.isEmpty() && research.add(key); }

    // ---- aspects (discovered aspects; amount = research pool) ----
    public AspectList getAspectsDiscovered() {
        if (aspects.size() <= 6) addDiscoveredPrimalAspects();
        return aspects;
    }

    public void addDiscoveredPrimalAspects() {
        for (Aspect a : new Aspect[]{Aspect.AIR, Aspect.FIRE, Aspect.EARTH, Aspect.WATER, Aspect.ORDER, Aspect.ENTROPY})
            if (!aspects.aspects.containsKey(a)) aspects.aspects.put(a, 0);
    }

    public boolean hasDiscoveredAspect(Aspect a) { return getAspectsDiscovered().aspects.containsKey(a); }

    public boolean hasDiscoveredParentAspects(Aspect a) {
        if (a == null) return false;
        Aspect[] c = a.getComponents();
        return c == null || Arrays.asList(getAspectsDiscovered().getAspects()).containsAll(Arrays.asList(c));
    }

    public boolean addDiscoveredAspect(Aspect a) {
        AspectList k = getAspectsDiscovered();
        if (k.aspects.containsKey(a)) return false;
        k.aspects.put(a, 0);
        return true;
    }

    public short getAspectPool(Aspect a) { return (short) getAspectsDiscovered().getAmount(a); }

    public boolean addAspectPool(Aspect a, short amount) {
        if (a == null || amount == 0) return false;
        AspectList al = getAspectsDiscovered();
        if (amount > 0) { al.add(a, amount); return true; }
        if (al.getAmount(a) > 0) { al.reduce(a, -amount); return true; }
        return false;
    }

    public boolean setAspectPool(Aspect a, short amount) {
        if (a == null) return false;
        getAspectsDiscovered().aspects.put(a, (int) amount);
        return true;
    }

    // ---- warp ----
    public int getWarpTotal() { return warpPerm + warpTemp + warpSticky; }
    public void addWarpPerm(int n) { warpPerm = Math.max(0, warpPerm + n); }
    public void addWarpSticky(int n) { warpSticky = Math.max(0, warpSticky + n); }
    public void addWarpTemp(int n) { warpTemp = Math.max(0, warpTemp + n); }

    public void wipe() {
        research.clear(); aspects.aspects.clear(); objectsScanned.clear(); entitiesScanned.clear(); phenomenaScanned.clear();
        warpPerm = warpSticky = warpTemp = 0;
    }

    public void copyFrom(PlayerKnowledge o) { readNBT(o.writeNBT()); }

    // ---- NBT (TC4 .thaum layout) ----
    public NBTTagCompound writeNBT() {
        NBTTagCompound d = new NBTTagCompound();
        d.setTag("THAUMCRAFT.RESEARCH", keys(research));
        NBTTagList al = new NBTTagList();
        for (Aspect a : aspects.getAspects()) {
            NBTTagCompound f = new NBTTagCompound();
            f.setString("key", a.getTag());
            f.setShort("amount", (short) aspects.getAmount(a));
            al.appendTag(f);
        }
        d.setTag("THAUMCRAFT.ASPECTS", al);
        d.setTag("THAUMCRAFT.SCAN.OBJECTS", keys(objectsScanned));
        d.setTag("THAUMCRAFT.SCAN.ENTITIES", keys(entitiesScanned));
        d.setTag("THAUMCRAFT.SCAN.PHENOMENA", keys(phenomenaScanned));
        if (runicCharge >= 0) d.setInteger("Thaumcraft.shielding", runicCharge);
        d.setInteger("Thaumcraft.eldritch", warpPerm);
        d.setInteger("Thaumcraft.eldritch.temp", warpTemp);
        d.setInteger("Thaumcraft.eldritch.sticky", warpSticky);
        d.setInteger("Thaumcraft.eldritch.counter", warpCounter);
        return d;
    }

    public void readNBT(NBTTagCompound d) {
        wipe();
        readKeys(d, "THAUMCRAFT.RESEARCH", research);
        NBTTagList al = d.getTagList("THAUMCRAFT.ASPECTS", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < al.tagCount(); i++) {
            NBTTagCompound f = al.getCompoundTagAt(i);
            Aspect a = Aspect.getAspect(f.getString("key"));
            if (a != null) aspects.aspects.put(a, (int) f.getShort("amount"));
        }
        readKeys(d, "THAUMCRAFT.SCAN.OBJECTS", objectsScanned);
        readKeys(d, "THAUMCRAFT.SCAN.ENTITIES", entitiesScanned);
        readKeys(d, "THAUMCRAFT.SCAN.PHENOMENA", phenomenaScanned);
        runicCharge = d.hasKey("Thaumcraft.shielding") ? d.getInteger("Thaumcraft.shielding") : -1;
        warpPerm = d.getInteger("Thaumcraft.eldritch");
        warpTemp = d.getInteger("Thaumcraft.eldritch.temp");
        warpSticky = d.getInteger("Thaumcraft.eldritch.sticky");
        warpCounter = d.getInteger("Thaumcraft.eldritch.counter");
    }

    private static NBTTagList keys(Set<String> s) {
        NBTTagList l = new NBTTagList();
        for (String k : s) {
            NBTTagCompound f = new NBTTagCompound();
            f.setString("key", k);
            l.appendTag(f);
        }
        return l;
    }

    private static void readKeys(NBTTagCompound d, String tag, Set<String> into) {
        NBTTagList l = d.getTagList(tag, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < l.tagCount(); i++) if (l.getCompoundTagAt(i).hasKey("key")) into.add(l.getCompoundTagAt(i).getString("key"));
    }
}
