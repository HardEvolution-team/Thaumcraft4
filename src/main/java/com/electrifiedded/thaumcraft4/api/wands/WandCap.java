package com.electrifiedded.thaumcraft4.api.wands;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.List;

/** TC4 WandCap: vis cost modifier (+ special modifier for some aspects). */
public class WandCap {
    private String tag;
    private int craftCost;
    float baseCostModifier;
    List<Aspect> specialCostModifierAspects;
    float specialCostModifier;
    ResourceLocation texture;
    ItemStack item;
    public static LinkedHashMap<String, WandCap> caps = new LinkedHashMap<>();

    public WandCap(String tag, float discount, List<Aspect> specialAspects, float discountSpecial, ItemStack item, int craftCost) {
        this.tag = tag;
        this.baseCostModifier = discount;
        this.specialCostModifierAspects = specialAspects;
        this.specialCostModifier = discountSpecial;
        this.texture = new ResourceLocation("thaumcraft4", "textures/models/wand_cap_" + tag + ".png");
        this.item = item;
        this.craftCost = craftCost;
        caps.put(tag, this);
    }

    public WandCap(String tag, float discount, ItemStack item, int craftCost) { this(tag, discount, null, 0F, item, craftCost); }

    public float getBaseCostModifier() { return baseCostModifier; }
    public List<Aspect> getSpecialCostModifierAspects() { return specialCostModifierAspects; }
    public float getSpecialCostModifier() { return specialCostModifier; }
    public ResourceLocation getTexture() { return texture; }
    public void setTexture(ResourceLocation texture) { this.texture = texture; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public ItemStack getItem() { return item; }
    public void setItem(ItemStack item) { this.item = item; }
    public int getCraftCost() { return craftCost; }
    public void setCraftCost(int craftCost) { this.craftCost = craftCost; }
    public String getResearch() { return "CAP_" + tag; }
}
