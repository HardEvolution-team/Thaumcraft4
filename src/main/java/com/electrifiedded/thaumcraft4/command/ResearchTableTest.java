package com.electrifiedded.thaumcraft4.command;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.blocks.BlockTable;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.research.HexUtils;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.PlayerKnowledge;
import com.electrifiedded.thaumcraft4.research.ResearchNoteData;
import com.electrifiedded.thaumcraft4.research.ResearchNotes;
import com.electrifiedded.thaumcraft4.tiles.TileResearchTable;
import net.minecraft.command.CommandException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.*;

/** Test aid: /tc4research &lt;p&gt; table x y z make|note &lt;key&gt;|place q r tag|erase q r|combine a b|solve|show|take. */
final class ResearchTableTest {
    private ResearchTableTest() {}

    static String run(EntityPlayer p, String[] a) throws CommandException {
        if (a.length < 6) throw new CommandException("table x y z make|note <key>|place q r tag|erase q r|combine a b|solve|open|show|take (x y z may be ~rel)");
        World w = p.world;
        BlockPos pos = new BlockPos(coord(a[2], p.posX), coord(a[3], p.posY), coord(a[4], p.posZ));
        String op = a[5];
        if (op.equals("make")) {
            w.setBlockState(pos, LegacyMetaBlock.state(ConfigBlocks.blockTable, 0), 3);
            w.setBlockState(pos.east(), LegacyMetaBlock.state(ConfigBlocks.blockTable, 0), 3);
            ItemStack tools = new ItemStack(ConfigItems.itemInkwell);
            boolean ok = BlockTable.makeResearchTable(w, pos, p, tools);
            return "make: " + ok + " meta=" + LegacyMetaBlock.meta(w, pos) + "/" + LegacyMetaBlock.meta(w, pos.east()) + " tile=" + w.getTileEntity(pos);
        }
        TileEntity te = w.getTileEntity(pos);
        if (!(te instanceof TileResearchTable t)) throw new CommandException("no research table at " + pos + " (" + te + ")");
        switch (op) {
            case "note": {
                ItemStack n = ResearchNotes.createNote(new ItemStack(ConfigItems.itemResearchNotes), a[6], w);
                if (n == null) return "note: research " + a[6] + " has no aspects";
                t.setInventorySlotContents(1, n);
                t.sync();
                return "note " + a[6] + ": " + show(t, p);
            }
            case "place":
                t.placeAspect(Integer.parseInt(a[6]), Integer.parseInt(a[7]), Aspect.getAspect(a[8]), p);
                return show(t, p);
            case "erase":
                t.placeAspect(Integer.parseInt(a[6]), Integer.parseInt(a[7]), null, p);
                return show(t, p);
            case "combine": {
                Aspect x = Aspect.getAspect(a[6]), y = Aspect.getAspect(a[7]);
                PlayerKnowledge k = KnowledgeCap.get(p);
                int before = k.getAspectsDiscovered().size();
                t.combine(p, x, y);
                return "combine " + a[6] + "+" + a[7] + ": discovered " + before + "->" + k.getAspectsDiscovered().size()
                        + " pool " + a[6] + "=" + k.getAspectPool(x) + " " + a[7] + "=" + k.getAspectPool(y);
            }
            case "open":
                if (!(p instanceof net.minecraft.entity.player.EntityPlayerMP) || p instanceof net.minecraftforge.common.util.FakePlayer) return "open: needs a real player";
                p.openGui(com.electrifiedded.thaumcraft4.Thaumcraft4.instance, BlockTable.GUI_RESEARCH_TABLE, w, pos.getX(), pos.getY(), pos.getZ());
                return "opened " + pos;
            case "solve":
                return solve(t, p) + " | " + show(t, p);
            case "take": {
                ItemStack s = t.removeStackFromSlot(1);
                t.sync();
                if (!p.inventory.addItemStackToInventory(s)) p.dropItem(s, false);
                return "took " + s + " meta " + s.getMetadata();
            }
            case "show":
            default:
                return show(t, p);
        }
    }

    /** absolute or ~relative (to the player) block coordinate */
    private static int coord(String s, double base) {
        if (s.startsWith("~")) return (int) Math.floor(base) + (s.length() > 1 ? Integer.parseInt(s.substring(1)) : 0);
        return Integer.parseInt(s);
    }

    static String show(TileResearchTable t, EntityPlayer p) {
        ItemStack n = t.getStackInSlot(1);
        ResearchNoteData d = ResearchNotes.getData(n);
        StringBuilder b = new StringBuilder("ink=" + (t.getStackInSlot(0).isEmpty() ? "none" : t.getStackInSlot(0).getItemDamage() + "/100"));
        b.append(" bonus=").append(t.bonusAspects);
        if (d == null) return b.append(" no notes").toString();
        b.append(" notes meta=").append(n.getMetadata()).append(" key=").append(d.key).append(" complete=").append(d.complete).append(" grid=");
        List<String> keys = new ArrayList<>(d.hexes.keySet());
        Collections.sort(keys);
        for (String k : keys) {
            ResearchNoteData.HexEntry e = d.hexEntries.get(k);
            b.append(k).append(e.type == 1 ? "*" : e.type == 2 ? "+" : "").append(e.aspect == null ? "" : e.aspect.getTag()).append(' ');
        }
        return b.toString().trim();
    }

    /** Connect every research hex to the first one: hex BFS through empty hexes + aspect walk of matching length. */
    static String solve(TileResearchTable t, EntityPlayer p) {
        PlayerKnowledge k = KnowledgeCap.get(p);
        ResearchNoteData d = t.data;
        if (d == null) return "no notes";
        List<HexUtils.Hex> fixed = new ArrayList<>();
        for (HexUtils.Hex h : d.hexes.values()) if (d.hexEntries.get(h.toString()).type == 1) fixed.add(h);
        if (fixed.isEmpty()) return "no research hexes";
        Set<String> comp = new HashSet<>();
        comp.add(fixed.get(0).toString());
        int placed = 0;
        for (int i = 1; i < fixed.size(); i++) {
            if (t.data == null || t.data.isComplete()) break;
            d = t.data;
            HexUtils.Hex target = fixed.get(i);
            if (comp.contains(target.toString())) continue;
            List<HexUtils.Hex> path = null;
            // BFS from the target through empty hexes until a component hex is adjacent
            Map<String, HexUtils.Hex> prev = new HashMap<>();
            Deque<HexUtils.Hex> q = new ArrayDeque<>();
            q.add(target);
            prev.put(target.toString(), null);
            outer:
            while (!q.isEmpty()) {
                HexUtils.Hex h = q.poll();
                for (int n = 0; n < 6; n++) {
                    HexUtils.Hex nb = h.getNeighbour(n);
                    String ns = nb.toString();
                    if (prev.containsKey(ns) || !d.hexes.containsKey(ns)) continue;
                    if (comp.contains(ns)) {
                        // try this route
                        List<HexUtils.Hex> route = new ArrayList<>();
                        for (HexUtils.Hex c = h; c != null; c = prev.get(c.toString())) route.add(c);
                        // route: h ... target; empty hexes = all but the last (target)
                        List<HexUtils.Hex> empties = route.subList(0, route.size() - 1);
                        Aspect from = d.hexEntries.get(ns).aspect, to = d.hexEntries.get(target.toString()).aspect;
                        List<Aspect> walk = walk(k, from, to, empties.size());
                        if (walk != null) {
                            for (int j = 0; j < empties.size(); j++) {
                                HexUtils.Hex e = empties.get(j);
                                t.placeAspect(e.q, e.r, walk.get(j), p);
                                placed++;
                                comp.add(e.toString());
                            }
                            comp.add(target.toString());
                            path = empties;
                            break outer;
                        }
                        continue;
                    }
                    if (d.hexEntries.get(ns).type != 0) continue;
                    prev.put(ns, h);
                    q.add(nb);
                }
            }
            if (path == null) return "solve: no route for research hex " + target + " (placed " + placed + ")";
        }
        return "solve: placed " + placed;
    }

    /** aspects a1..aL with from-a1, ai-ai+1, aL-to all linked (L = 0: from-to linked directly). */
    static List<Aspect> walk(PlayerKnowledge k, Aspect from, Aspect to, int len) {
        if (len == 0) return ResearchNotes.linked(k, from, to) ? new ArrayList<>() : null;
        List<Aspect> all = new ArrayList<>();
        for (Aspect a : k.getAspectsDiscovered().getAspects()) if (k.getAspectPool(a) > 2) all.add(a);
        // reach[s] = aspects reachable at step s (1-based) with predecessor
        List<Map<Aspect, Aspect>> reach = new ArrayList<>();
        Map<Aspect, Aspect> s1 = new HashMap<>();
        for (Aspect a : all) if (ResearchNotes.linked(k, from, a)) s1.put(a, from);
        reach.add(s1);
        for (int s = 1; s < len; s++) {
            Map<Aspect, Aspect> nx = new HashMap<>();
            for (Aspect b : reach.get(s - 1).keySet()) for (Aspect a : all) if (!nx.containsKey(a) && ResearchNotes.linked(k, b, a)) nx.put(a, b);
            reach.add(nx);
        }
        Aspect end = null;
        for (Aspect a : reach.get(len - 1).keySet()) if (ResearchNotes.linked(k, a, to)) { end = a; break; }
        if (end == null) return null;
        LinkedList<Aspect> out = new LinkedList<>();
        for (int s = len - 1; s >= 0; s--) {
            out.addFirst(end);
            end = reach.get(s).get(end);
        }
        return out;
    }
}
