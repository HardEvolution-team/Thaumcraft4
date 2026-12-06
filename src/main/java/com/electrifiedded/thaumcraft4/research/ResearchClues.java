package com.electrifiedded.thaumcraft4.research;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategories;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategoryList;
import com.electrifiedded.thaumcraft4.api.research.ResearchItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * TC4 ResearchManager.createClue: a scan (thaumometer or "#" scan) of an item/entity/aspect that matches the
 * triggers of a hidden or lost research the player lacks grants the clue "@KEY" (book shows it, notes can be made).
 */
public final class ResearchClues {
    private ResearchClues() {}

    public static void install() {
        ScanManager.clueHook = ResearchClues::createClue;
    }

    /** 1.7 entity strings in the research triggers vs 1.12 names: "Thaumcraft.X" == "thaumcraft4.X", case-insensitive. */
    static String normEntity(String s) {
        if (s == null) return "";
        String l = s.toLowerCase(Locale.ROOT);
        if (l.startsWith("thaumcraft.")) l = "thaumcraft4." + l.substring(11);
        return l;
    }

    static boolean stackMatches(ItemStack trigger, ItemStack clue) {
        if (trigger == null || trigger.isEmpty() || clue == null || clue.isEmpty()) return false;
        if (trigger.getItem() != clue.getItem()) return false;
        int m = trigger.getItemDamage();
        return m == 32767 || m == clue.getItemDamage();   // TC4 areItemStacksEqual(..., fuzzy, nbt-ignored)
    }

    public static boolean createClue(World world, EntityPlayer player, Object clue, AspectList aspects) {
        PlayerKnowledge k = KnowledgeCap.get(player);
        List<String> keys = new ArrayList<>();
        for (ResearchCategoryList rcl : ResearchCategories.researchCategories.values()) {
            next:
            for (ResearchItem ri : rcl.research.values()) {
                boolean valid = ri.tags != null && ri.tags.size() > 0 && (ri.isLost() || ri.isHidden())
                        && !k.isResearchComplete(ri.key) && !k.isResearchComplete("@" + ri.key);
                if (!valid) continue;
                if (clue instanceof ItemStack && ri.getItemTriggers() != null && ri.getItemTriggers().length > 0) {
                    for (ItemStack st : ri.getItemTriggers()) if (stackMatches(st, (ItemStack) clue)) { keys.add(ri.key); continue next; }
                } else if (clue instanceof String && ri.getEntityTriggers() != null && ri.getEntityTriggers().length > 0) {
                    String c = normEntity((String) clue);
                    for (String e : ri.getEntityTriggers()) if (c.equals(normEntity(e))) { keys.add(ri.key); continue next; }
                }
                if (aspects != null && aspects.size() > 0 && ri.getAspectTriggers() != null) {
                    for (Aspect a : ri.getAspectTriggers()) if (a != null && aspects.getAmount(a) > 0) { keys.add(ri.key); break; }
                }
            }
        }
        if (keys.isEmpty()) return false;
        return Knowledge.completeResearch(player, "@" + keys.get(world.rand.nextInt(keys.size())));
    }
}
