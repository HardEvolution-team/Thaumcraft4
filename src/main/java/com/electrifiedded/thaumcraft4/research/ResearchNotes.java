package com.electrifiedded.thaumcraft4.research;

import com.electrifiedded.thaumcraft4.api.IScribeTools;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategories;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategoryList;
import com.electrifiedded.thaumcraft4.api.research.ResearchItem;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

/** The research-note half of TC4 ResearchManager (notes NBT, hex grid generation, completion check, ink). */
public final class ResearchNotes {
    private ResearchNotes() {}

    private static List<ResearchItem> allHiddenResearch;

    public static boolean isNotes(ItemStack s) {
        return !s.isEmpty() && ConfigItems.itemResearchNotes != null && s.getItem() == ConfigItems.itemResearchNotes;
    }

    /** TC4 createResearchNoteForPlayer: an existing note of that research, or a new one for 1 paper + 1 ink. */
    public static ItemStack createResearchNoteForPlayer(World world, EntityPlayer player, String key) {
        int slot = getResearchSlot(player, key);
        if (slot >= 0) return player.inventory.getStackInSlot(slot);
        if (!consumeInkFromPlayer(player, false)) return ItemStack.EMPTY;
        int paper = -1;
        for (int i = 0; i < player.inventory.mainInventory.size(); i++)
            if (player.inventory.mainInventory.get(i).getItem() == Items.PAPER) { paper = i; break; }
        if (paper < 0) return ItemStack.EMPTY;
        ItemStack note = createNote(new ItemStack(ConfigItems.itemResearchNotes), key, world);
        if (note == null) return ItemStack.EMPTY;
        player.inventory.decrStackSize(paper, 1);
        consumeInkFromPlayer(player, true);
        if (!player.inventory.addItemStackToInventory(note)) player.dropItem(note, false);
        player.inventoryContainer.detectAndSendChanges();
        return note;
    }

    /** true if the player now has the note (hook for MsgPlayerCompleteToServer type 1) */
    public static boolean createNoteHook(EntityPlayer player, String key) {
        if (getResearchSlot(player, key) >= 0) return false;
        return !createResearchNoteForPlayer(player.world, player, key).isEmpty();
    }

    /** TC4 findHiddenResearch (unknown notes 24/42): a random hidden research with triggers, "FAIL" if none. */
    public static String findHiddenResearch(EntityPlayer player) {
        if (allHiddenResearch == null) {
            List<ResearchItem> l = new ArrayList<>();
            for (ResearchCategoryList cat : ResearchCategories.researchCategories.values())
                for (ResearchItem ri : cat.research.values())
                    if (ri.isHidden() && ri.tags != null && ri.tags.size() > 0) l.add(ri);
            allHiddenResearch = l;
        }
        List<String> keys = new ArrayList<>();
        for (ResearchItem r : allHiddenResearch)
            if (!Knowledge.isResearchComplete(player, r.key) && Knowledge.hasRequisites(player, r.key)
                    && (r.getItemTriggers() != null || r.getEntityTriggers() != null || r.getAspectTriggers() != null))
                keys.add(r.key);
        Random rand = new Random(player.world.getWorldTime() / 10L / 5L);
        return keys.isEmpty() ? "FAIL" : keys.get(rand.nextInt(keys.size()));
    }

    public static int getResearchSlot(EntityPlayer player, String key) {
        for (int a = 0; a < player.inventory.mainInventory.size(); a++) {
            ItemStack s = player.inventory.mainInventory.get(a);
            if (isNotes(s)) {
                ResearchNoteData d = getData(s);
                if (d != null && key.equals(d.key)) return a;
            }
        }
        return -1;
    }

    public static boolean hasScribeStuff(EntityPlayer player) {
        if (!consumeInkFromPlayer(player, false)) return false;
        for (ItemStack s : player.inventory.mainInventory) if (s.getItem() == Items.PAPER) return true;
        return false;
    }

    public static boolean consumeInkFromPlayer(EntityPlayer player, boolean doit) {
        for (ItemStack s : player.inventory.mainInventory) {
            if (s.getItem() instanceof IScribeTools && s.getItemDamage() < s.getMaxDamage()) {
                if (doit) s.damageItem(1, player);
                return true;
            }
        }
        return false;
    }

    public static boolean consumeInkFromTable(ItemStack stack, boolean doit) {
        if (!stack.isEmpty() && stack.getItem() instanceof IScribeTools && stack.getItemDamage() < stack.getMaxDamage()) {
            if (doit) stack.setItemDamage(stack.getItemDamage() + 1);
            return true;
        }
        return false;
    }

    /** Aspects link when one is a component of the other and the player knows both. */
    public static boolean linked(PlayerKnowledge k, Aspect a1, Aspect a2) {
        return a1 != null && a2 != null && k.hasDiscoveredAspect(a1) && k.hasDiscoveredAspect(a2)
                && (!a1.isPrimal() && (a1.getComponents()[0] == a2 || a1.getComponents()[1] == a2)
                || !a2.isPrimal() && (a2.getComponents()[0] == a1 || a2.getComponents()[1] == a1));
    }

    /** TC4 checkResearchCompletion: all research hexes connected by a chain; strips unconnected hexes and marks complete. */
    public static boolean checkResearchCompletion(ItemStack contents, ResearchNoteData note, PlayerKnowledge k) {
        List<String> checked = new ArrayList<>(), main = new ArrayList<>(), remains = new ArrayList<>();
        for (HexUtils.Hex hex : note.hexes.values()) if (note.hexEntries.get(hex.toString()).type == 1) main.add(hex.toString());
        for (HexUtils.Hex hex : note.hexes.values()) {
            if (note.hexEntries.get(hex.toString()).type == 1) {
                main.remove(hex.toString());
                checkConnections(note, hex, checked, main, remains, k);
                break;
            }
        }
        if (!main.isEmpty()) return false;
        List<String> remove = new ArrayList<>();
        for (HexUtils.Hex hex : note.hexes.values())
            if (note.hexEntries.get(hex.toString()).type != 1 && !remains.contains(hex.toString())) remove.add(hex.toString());
        for (String s : remove) {
            note.hexEntries.remove(s);
            note.hexes.remove(s);
        }
        note.complete = true;
        updateData(contents, note);
        return true;
    }

    private static void checkConnections(ResearchNoteData note, HexUtils.Hex hex, List<String> checked, List<String> main,
                                         List<String> remains, PlayerKnowledge k) {
        checked.add(hex.toString());
        for (int a = 0; a < 6; a++) {
            HexUtils.Hex target = hex.getNeighbour(a);
            ResearchNoteData.HexEntry te = note.hexEntries.get(target.toString());
            if (!checked.contains(target.toString()) && te != null && te.type >= 1
                    && linked(k, note.hexEntries.get(hex.toString()).aspect, te.aspect)) {
                remains.add(target.toString());
                if (te.type == 1) main.remove(target.toString());
                checkConnections(note, target, checked, main, remains, k);
            }
        }
    }

    /** TC4 createNote: hex grid of radius 1+min(3,complexity), research aspects spread on the outer ring, complexity*2 holes. Null if the research has no aspects. */
    public static ItemStack createNote(ItemStack stack, String key, World world) {
        ResearchItem rr = ResearchCategories.getResearch(key);
        if (rr == null || rr.tags == null || rr.tags.size() == 0) return null;
        Aspect primary = rr.getResearchPrimaryTag();
        if (primary == null) return null;
        NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
        tag.setString("key", key);
        tag.setInteger("color", primary.getColor());
        tag.setBoolean("complete", false);
        tag.setInteger("copies", 0);
        int radius = 1 + Math.min(3, rr.getComplexity());
        HashMap<String, HexUtils.Hex> hexLocs = HexUtils.generateHexes(radius);
        List<HexUtils.Hex> outerRing = HexUtils.distributeRingRandomly(radius, rr.tags.size(), world.rand);
        HashMap<String, ResearchNoteData.HexEntry> hexEntries = new HashMap<>();
        HashMap<String, HexUtils.Hex> hexes = new HashMap<>();
        for (HexUtils.Hex hex : hexLocs.values()) {
            hexes.put(hex.toString(), hex);
            hexEntries.put(hex.toString(), new ResearchNoteData.HexEntry(null, 0));
        }
        Aspect[] tags = rr.tags.getAspects();
        int count = 0;
        for (HexUtils.Hex hex : outerRing) {
            hexes.put(hex.toString(), hex);
            hexEntries.put(hex.toString(), new ResearchNoteData.HexEntry(tags[count], 1));
            count++;
        }
        if (rr.getComplexity() > 1) {
            int blanks = rr.getComplexity() * 2;
            HexUtils.Hex[] temp = hexes.values().toArray(new HexUtils.Hex[0]);
            int guard = 10000; // TC4 could spin forever on a grid without removable hexes
            while (blanks > 0 && guard-- > 0) {
                int indx = world.rand.nextInt(temp.length);
                ResearchNoteData.HexEntry e = hexEntries.get(temp[indx].toString());
                if (e != null && e.type == 0) {
                    boolean gtg = true;
                    for (int n = 0; n < 6; n++) {
                        HexUtils.Hex nb = temp[indx].getNeighbour(n);
                        if (hexes.containsKey(nb.toString()) && hexEntries.get(nb.toString()).type == 1) {
                            int cc = 0;
                            for (int q = 0; q < 6; q++) {
                                if (hexes.containsKey(hexes.get(nb.toString()).getNeighbour(q).toString())) cc++;
                                if (cc >= 2) break;
                            }
                            if (cc < 2) { gtg = false; break; }
                        }
                    }
                    if (gtg) {
                        hexes.remove(temp[indx].toString());
                        hexEntries.remove(temp[indx].toString());
                        temp = hexes.values().toArray(new HexUtils.Hex[0]);
                        blanks--;
                    }
                }
            }
        }
        tag.setTag("hexgrid", writeGrid(hexes, hexEntries));
        stack.setTagCompound(tag);
        return stack;
    }

    private static NBTTagList writeGrid(HashMap<String, HexUtils.Hex> hexes, HashMap<String, ResearchNoteData.HexEntry> entries) {
        NBTTagList grid = new NBTTagList();
        for (HexUtils.Hex hex : hexes.values()) {
            ResearchNoteData.HexEntry e = entries.get(hex.toString());
            NBTTagCompound gt = new NBTTagCompound();
            gt.setByte("hexq", (byte) hex.q);
            gt.setByte("hexr", (byte) hex.r);
            gt.setByte("type", (byte) e.type);
            if (e.aspect != null) gt.setString("aspect", e.aspect.getTag());
            grid.appendTag(gt);
        }
        return grid;
    }

    public static ResearchNoteData getData(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTagCompound()) return null;
        NBTTagCompound t = stack.getTagCompound();
        ResearchNoteData data = new ResearchNoteData();
        data.key = t.getString("key");
        data.color = t.getInteger("color");
        data.complete = t.getBoolean("complete");
        data.copies = t.getInteger("copies");
        NBTTagList grid = t.getTagList("hexgrid", 10);
        for (int x = 0; x < grid.tagCount(); x++) {
            NBTTagCompound nbt = grid.getCompoundTagAt(x);
            HexUtils.Hex hex = new HexUtils.Hex(nbt.getByte("hexq"), nbt.getByte("hexr"));
            Aspect aspect = nbt.hasKey("aspect") ? Aspect.getAspect(nbt.getString("aspect")) : null;
            data.hexEntries.put(hex.toString(), new ResearchNoteData.HexEntry(aspect, nbt.getByte("type")));
            data.hexes.put(hex.toString(), hex);
        }
        return data;
    }

    public static void updateData(ItemStack stack, ResearchNoteData data) {
        NBTTagCompound t = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
        t.setString("key", data.key);
        t.setInteger("color", data.color);
        t.setBoolean("complete", data.complete);
        t.setInteger("copies", data.copies);
        t.setTag("hexgrid", writeGrid(data.hexes, data.hexEntries));
        stack.setTagCompound(t);
    }
}
