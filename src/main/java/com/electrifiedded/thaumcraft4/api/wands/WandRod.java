package com.electrifiedded.thaumcraft4.api.wands;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.LinkedHashMap;

/** TC4 WandRod. Default texture: thaumcraft4:textures/models/wand_rod_&lt;tag&gt;.png (TC4 domain "thaumcraft"). */
public class WandRod {
    private String tag;
    private int craftCost;
    int capacity;
    protected ResourceLocation texture;
    ItemStack item;
    IWandRodOnUpdate onUpdate;
    boolean glow;
    public static LinkedHashMap<String, WandRod> rods = new LinkedHashMap<>();

    public WandRod(String tag, int capacity, ItemStack item, int craftCost, IWandRodOnUpdate onUpdate, ResourceLocation texture) {
        this.tag = tag;
        this.capacity = capacity;
        this.item = item;
        this.craftCost = craftCost;
        this.onUpdate = onUpdate;
        this.texture = texture != null ? texture : new ResourceLocation("thaumcraft4", "textures/models/wand_rod_" + tag + ".png");
        rods.put(tag, this);
    }

    public WandRod(String tag, int capacity, ItemStack item, int craftCost, ResourceLocation texture) { this(tag, capacity, item, craftCost, null, texture); }
    public WandRod(String tag, int capacity, ItemStack item, int craftCost) { this(tag, capacity, item, craftCost, null, null); }
    public WandRod(String tag, int capacity, ItemStack item, int craftCost, IWandRodOnUpdate onUpdate) { this(tag, capacity, item, craftCost, onUpdate, null); }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public ResourceLocation getTexture() { return texture; }
    public void setTexture(ResourceLocation texture) { this.texture = texture; }
    public ItemStack getItem() { return item; }
    public void setItem(ItemStack item) { this.item = item; }
    public int getCraftCost() { return craftCost; }
    public void setCraftCost(int craftCost) { this.craftCost = craftCost; }
    public IWandRodOnUpdate getOnUpdate() { return onUpdate; }
    public void setOnUpdate(IWandRodOnUpdate onUpdate) { this.onUpdate = onUpdate; }
    public boolean isGlowing() { return glow; }
    public void setGlowing(boolean hasGlow) { this.glow = hasGlow; }
    public String getResearch() { return "ROD_" + tag; }
}
