package com.electrifiedded.thaumcraft4.api.wands;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/** TC4 WandTriggerRegistry: (block, meta or -1) -> (manager, event), grouped by mod id. */
public class WandTriggerRegistry {
    private static final HashMap<String, HashMap<List<Object>, List<Object>>> triggers = new HashMap<>();
    private static final String DEFAULT = "default";

    public static void registerWandBlockTrigger(IWandTriggerManager manager, int event, Block block, int meta, String modid) {
        triggers.computeIfAbsent(modid, k -> new HashMap<>()).put(Arrays.asList(block, meta), Arrays.asList(manager, event));
    }

    public static void registerWandBlockTrigger(IWandTriggerManager manager, int event, Block block, int meta) {
        registerWandBlockTrigger(manager, event, block, meta, DEFAULT);
    }

    public static boolean hasTrigger(Block block, int meta) {
        for (HashMap<List<Object>, List<Object>> t : triggers.values())
            if (t.containsKey(Arrays.asList(block, meta)) || t.containsKey(Arrays.asList(block, -1))) return true;
        return false;
    }

    public static boolean hasTrigger(Block block, int meta, String modid) {
        HashMap<List<Object>, List<Object>> t = triggers.get(modid);
        return t != null && (t.containsKey(Arrays.asList(block, meta)) || t.containsKey(Arrays.asList(block, -1)));
    }

    public static boolean performTrigger(World world, ItemStack wand, EntityPlayer player, int x, int y, int z, int side, Block block, int meta) {
        for (String modid : triggers.keySet())
            if (performTrigger(world, wand, player, x, y, z, side, block, meta, modid)) return true;
        return false;
    }

    public static boolean performTrigger(World world, ItemStack wand, EntityPlayer player, int x, int y, int z, int side, Block block, int meta, String modid) {
        HashMap<List<Object>, List<Object>> t = triggers.get(modid);
        if (t == null) return false;
        List<Object> l = t.get(Arrays.asList(block, meta));
        if (l == null) l = t.get(Arrays.asList(block, -1));
        if (l == null) return false;
        return ((IWandTriggerManager) l.get(0)).performTrigger(world, wand, player, x, y, z, side, (Integer) l.get(1));
    }
}
