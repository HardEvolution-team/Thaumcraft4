package com.electrifiedded.thaumcraft4.api.research;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.translation.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.LinkedHashMap;

public final class ResearchCategories {
    private static final Logger LOG = LogManager.getLogger("thaumcraft4");
    public static final LinkedHashMap<String, ResearchCategoryList> researchCategories = new LinkedHashMap<>();
    /** key -&gt; item index (TC4 scanned every category on each lookup). */
    private static final HashMap<String, ResearchItem> byKey = new HashMap<>();

    private ResearchCategories() {}

    public static ResearchCategoryList getResearchList(String key) { return researchCategories.get(key); }

    @SuppressWarnings("deprecation")
    public static String getCategoryName(String key) { return I18n.translateToLocal("tc.research_category." + key); }

    public static ResearchItem getResearch(String key) { return key == null ? null : byKey.get(key); }

    public static void registerCategory(String key, ResourceLocation icon, ResourceLocation background) {
        if (getResearchList(key) == null) researchCategories.put(key, new ResearchCategoryList(icon, background));
    }

    public static void addResearch(ResearchItem ri) {
        ResearchCategoryList rl = getResearchList(ri.category);
        if (rl == null || rl.research.containsKey(ri.key)) return;
        if (!ri.isVirtual()) {
            for (ResearchItem rr : rl.research.values()) {
                if (rr.displayColumn == ri.displayColumn && rr.displayRow == ri.displayRow) {
                    LOG.fatal("[Thaumcraft] Research [{}] not added as it overlaps with existing research [{}]", ri.key, rr.key);
                    return;
                }
            }
        }
        rl.research.put(ri.key, ri);
        byKey.putIfAbsent(ri.key, ri);
        if (ri.displayColumn < rl.minDisplayColumn) rl.minDisplayColumn = ri.displayColumn;
        if (ri.displayRow < rl.minDisplayRow) rl.minDisplayRow = ri.displayRow;
        if (ri.displayColumn > rl.maxDisplayColumn) rl.maxDisplayColumn = ri.displayColumn;
        if (ri.displayRow > rl.maxDisplayRow) rl.maxDisplayRow = ri.displayRow;
    }
}
