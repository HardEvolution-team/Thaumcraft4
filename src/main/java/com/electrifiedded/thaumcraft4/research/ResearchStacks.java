package com.electrifiedded.thaumcraft4.research;

import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.crafting.IArcaneRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe;
import com.electrifiedded.thaumcraft4.api.nodes.NodeType;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import java.lang.reflect.Field;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Lookups used by the generated ConfigResearch. TC4 objects are resolved by their ConfigItems/ConfigBlocks field name
 * at init time, so research of later port stages is registered already now (icon = air until the object exists) and
 * picks the object up automatically once the field is added - no re-conversion needed.
 */
public final class ResearchStacks {
    private ResearchStacks() {}

    /** Stage 7.3 hook: builds TC4's InfusionRunicAugmentRecipe for the given armour stack. */
    public static Function<ItemStack, InfusionRecipe> runicAugment = in -> null;

    /** Stage 6.1 hook: the three SCEPTRE arcane recipes (iron/wood, gold/greatwood, thaumium/silverwood). */
    public static java.util.function.Supplier<java.util.List<IArcaneRecipe>> sceptreRecipes = java.util.ArrayList::new;

    public static Item item(String field) {
        Object o = field(ConfigItems.class, field);
        return o instanceof Item ? (Item) o : Items.AIR;
    }

    public static Block block(String field) {
        Object o = field(ConfigBlocks.class, field);
        return o instanceof Block ? (Block) o : Blocks.AIR;
    }

    private static Object field(Class<?> c, String name) {
        try {
            Field f = c.getField(name);
            return f.get(null);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    public static boolean found(String ore) { return !OreDictionary.getOres(ore, false).isEmpty(); }

    /** Wand stack with TC4 NBT ("cap"/"rod" tags, "sceptre" byte). */
    public static ItemStack wand(String cap, String rod, boolean sceptre) {
        ItemStack s = new ItemStack(item("itemWandCasting"));
        NBTTagCompound t = new NBTTagCompound();
        t.setString("cap", cap);
        t.setString("rod", rod);
        if (sceptre) t.setByte("sceptre", (byte) 1);
        s.setTagCompound(t);
        return s;
    }

    /** ItemJarNode stack with TC4 NBT (ItemJarNode.setAspects + setNodeAttributes). */
    public static ItemStack nodeJar(AspectList aspects, NodeType type, String id) {
        ItemStack s = new ItemStack(item("itemJarNode"));
        NBTTagCompound t = new NBTTagCompound();
        aspects.writeToNBT(t);
        t.setInteger("nodetype", type.ordinal());
        t.setString("nodeid", id);
        s.setTagCompound(t);
        return s;
    }
}
