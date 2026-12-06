package com.electrifiedded.thaumcraft4.api.aspects;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/** Ordered aspect -&gt; amount map (TC4 semantics: add sums, merge keeps the larger amount). NBT format of TC4. */
public class AspectList {
    /** Object aspect lookup, installed by the object tag registry (stage 2.2). */
    public static Function<ItemStack, AspectList> objectLookup = s -> null;

    public final LinkedHashMap<Aspect, Integer> aspects = new LinkedHashMap<>();

    public AspectList() {}

    /** aspects of an item, as registered/generated (empty if none) */
    public AspectList(ItemStack stack) {
        AspectList t = stack == null || stack.isEmpty() ? null : objectLookup.apply(stack);
        if (t != null) add(t);
    }

    public AspectList copy() { return new AspectList().add(this); }

    public int size() { return aspects.size(); }

    /** total amount of all aspects */
    public int visSize() {
        int q = 0;
        for (int v : aspects.values()) q += v;
        return q;
    }

    public Aspect[] getAspects() { return aspects.keySet().toArray(new Aspect[0]); }

    public Aspect[] getPrimalAspects() {
        return aspects.keySet().stream().filter(Aspect::isPrimal).toArray(Aspect[]::new);
    }

    /** alphabetical by tag */
    public Aspect[] getAspectsSorted() {
        Aspect[] a = getAspects();
        Arrays.sort(a, Comparator.comparing(Aspect::getTag));
        return a;
    }

    /** largest amount first (stable) */
    public Aspect[] getAspectsSortedAmount() {
        Aspect[] a = getAspects();
        Arrays.sort(a, (x, y) -> Integer.compare(getAmount(y), getAmount(x)));
        return a;
    }

    public int getAmount(Aspect key) {
        Integer v = aspects.get(key);
        return v == null ? 0 : v;
    }

    /** subtract if enough is present; a key may stay with amount 0 (TC4 behaviour) */
    public boolean reduce(Aspect key, int amount) {
        int have = getAmount(key);
        if (have < amount) return false;
        aspects.put(key, have - amount);
        return true;
    }

    /** subtract, dropping the key when it reaches 0 */
    public AspectList remove(Aspect key, int amount) {
        int am = getAmount(key) - amount;
        if (am <= 0) aspects.remove(key);
        else aspects.put(key, am);
        return this;
    }

    public AspectList remove(Aspect key) {
        aspects.remove(key);
        return this;
    }

    public AspectList add(Aspect aspect, int amount) {
        if (aspect != null) aspects.merge(aspect, amount, Integer::sum);
        return this;
    }

    public AspectList merge(Aspect aspect, int amount) {
        if (aspect != null) aspects.merge(aspect, amount, Math::max);
        return this;
    }

    public AspectList add(AspectList in) {
        for (Map.Entry<Aspect, Integer> e : in.aspects.entrySet()) add(e.getKey(), e.getValue());
        return this;
    }

    public AspectList merge(AspectList in) {
        for (Map.Entry<Aspect, Integer> e : in.aspects.entrySet()) merge(e.getKey(), e.getValue());
        return this;
    }

    public void readFromNBT(NBTTagCompound nbt) { readFromNBT(nbt, "Aspects"); }

    /** unknown aspect tags (removed addons) are skipped */
    public void readFromNBT(NBTTagCompound nbt, String label) {
        aspects.clear();
        NBTTagList l = nbt.getTagList(label, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < l.tagCount(); i++) {
            NBTTagCompound t = l.getCompoundTagAt(i);
            if (t.hasKey("key")) add(Aspect.getAspect(t.getString("key")), t.getInteger("amount"));
        }
    }

    public void writeToNBT(NBTTagCompound nbt) { writeToNBT(nbt, "Aspects"); }

    public void writeToNBT(NBTTagCompound nbt, String label) {
        NBTTagList l = new NBTTagList();
        for (Map.Entry<Aspect, Integer> e : aspects.entrySet()) {
            NBTTagCompound t = new NBTTagCompound();
            t.setString("key", e.getKey().getTag());
            t.setInteger("amount", e.getValue());
            l.appendTag(t);
        }
        nbt.setTag(label, l);
    }

    @Override
    public String toString() { return aspects.toString(); }
}
