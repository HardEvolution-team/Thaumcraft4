package com.electrifiedded.thaumcraft4.research;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.network.MsgKnowledgeUpdate;
import com.electrifiedded.thaumcraft4.network.TC4Network;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

/** Server-side knowledge changes that also notify the client (TC4 ResearchManager/PlayerKnowledge + its packets). */
public final class Knowledge {
    private Knowledge() {}

    private static void send(EntityPlayer p, MsgKnowledgeUpdate m) {
        if (p instanceof EntityPlayerMP && !(p instanceof net.minecraftforge.common.util.FakePlayer)) TC4Network.CHANNEL.sendTo(m, (EntityPlayerMP) p);
    }

    public static boolean isResearchComplete(EntityPlayer p, String key) { return KnowledgeCap.get(p).isResearchComplete(key); }

    /** TC4 ResearchManager.doesPlayerHaveRequisites: all parents and hidden parents complete (either side). */
    public static boolean hasRequisites(EntityPlayer p, String key) {
        com.electrifiedded.thaumcraft4.api.research.ResearchItem ri = com.electrifiedded.thaumcraft4.api.research.ResearchCategories.getResearch(key);
        if (ri == null) return false;
        PlayerKnowledge k = KnowledgeCap.get(p);
        for (String[] arr : new String[][]{ri.parents, ri.parentsHidden})
            if (arr != null) for (String s : arr) if (!k.isResearchComplete(s)) return false;
        return true;
    }

    public static boolean completeResearch(EntityPlayer p, String key) {
        if (!KnowledgeCap.get(p).completeResearch(key)) return false;
        send(p, MsgKnowledgeUpdate.research(key));
        return true;
    }

    public static boolean addAspectPool(EntityPlayer p, Aspect a, short amount) {
        PlayerKnowledge k = KnowledgeCap.get(p);
        if (!k.addAspectPool(a, amount)) return false;
        send(p, MsgKnowledgeUpdate.aspectPool(a, amount, k.getAspectPool(a)));
        return true;
    }

    public static boolean addDiscoveredAspect(EntityPlayer p, Aspect a) {
        if (!KnowledgeCap.get(p).addDiscoveredAspect(a)) return false;
        send(p, MsgKnowledgeUpdate.aspectDiscovery(a));
        return true;
    }

    /** type 0 perm, 1 sticky, 2 temp; also the TC4 warp chat message */
    public static void addWarp(EntityPlayer p, int type, int amount) { addWarp(p, type, amount, false); }

    /** @param silent no chat message and the warp counter is left alone (TC4 warp-event decay of temp warp) */
    public static void addWarp(EntityPlayer p, int type, int amount, boolean silent) {
        PlayerKnowledge k = KnowledgeCap.get(p);
        if (amount < 0 && type == 1 && k.warpSticky <= 0) return;
        if (amount < 0 && type == 2 && k.warpTemp <= 0 && !silent) return;
        int v;
        if (type == 0) { k.addWarpPerm(amount); v = k.warpPerm; }
        else if (type == 1) { k.addWarpSticky(amount); v = k.warpSticky; }
        else { k.addWarpTemp(amount); v = k.warpTemp; }
        send(p, MsgKnowledgeUpdate.warpSet(type, v));
        if (silent) return;
        send(p, MsgKnowledgeUpdate.warpMessage(type, amount));
        k.warpCounter = k.getWarpTotal();
    }

    /** @param kind MsgKnowledgeUpdate.SCAN_OBJECT / SCAN_ENTITY / SCAN_PHENOMENA */
    public static boolean addScanned(EntityPlayer p, byte kind, String key) {
        PlayerKnowledge k = KnowledgeCap.get(p);
        boolean added = kind == MsgKnowledgeUpdate.SCAN_OBJECT ? k.objectsScanned.add(key)
                : kind == MsgKnowledgeUpdate.SCAN_ENTITY ? k.entitiesScanned.add(key) : k.phenomenaScanned.add(key);
        if (added) send(p, new MsgKnowledgeUpdate(kind, key, 0, 0));
        return added;
    }

    public static void wipe(EntityPlayer p) {
        KnowledgeCap.get(p).wipe();
        KnowledgeCap.sync(p);
    }

    // ---------------------------------------------------------------- bulk grants (TC4 CommandThaumcraft / login), one sync

    /** TC4 giveRecursiveResearch: the key plus all parents, hidden parents and siblings. False if the key is unknown. */
    public static boolean completeRecursive(EntityPlayer p, String key) {
        if (com.electrifiedded.thaumcraft4.api.research.ResearchCategories.getResearch(key) == null) return false;
        recurse(KnowledgeCap.get(p), key);
        KnowledgeCap.sync(p);
        return true;
    }

    private static void recurse(PlayerKnowledge k, String key) {
        com.electrifiedded.thaumcraft4.api.research.ResearchItem ri = com.electrifiedded.thaumcraft4.api.research.ResearchCategories.getResearch(key);
        if (ri == null || !k.completeResearch(key)) return;
        for (String[] arr : new String[][]{ri.parents, ri.parentsHidden, ri.siblings})
            if (arr != null) for (String s : arr) recurse(k, s);
    }

    /** Completes every registered research (autoOnly: only the auto-unlock ones, as TC4 does on login/reset). Returns count added. */
    public static int completeAll(EntityPlayer p, boolean autoOnly, boolean sync) {
        PlayerKnowledge k = KnowledgeCap.get(p);
        int n = 0;
        for (com.electrifiedded.thaumcraft4.api.research.ResearchCategoryList cat : com.electrifiedded.thaumcraft4.api.research.ResearchCategories.researchCategories.values())
            for (com.electrifiedded.thaumcraft4.api.research.ResearchItem ri : cat.research.values())
                if ((!autoOnly || ri.isAutoUnlock()) && k.completeResearch(ri.key)) n++;
        if (sync && n > 0) KnowledgeCap.sync(p);
        return n;
    }
}
