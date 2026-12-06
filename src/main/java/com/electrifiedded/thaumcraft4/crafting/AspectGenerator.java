package com.electrifiedded.thaumcraft4.crafting;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaContainerItem;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.*;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;

import java.util.*;
import java.util.function.BiFunction;

/**
 * TC4 aspect generation for objects without registered aspects (ThaumcraftCraftingManager.generateTags): the
 * cheapest crafting recipe's ingredients x0.75 / output count, capped at 64, stored back into the registry.
 * Lazy (on first lookup) with an output-item recipe index, so nothing runs at startup. TC4's own recipe types
 * (crucible, arcane, infusion) plug in through {@link #SOURCES}, ahead of crafting, in TC4 order.
 */
public final class AspectGenerator {
    /** (item, meta, history) -&gt; aspects or null; tried in order before crafting recipes */
    public interface Source { AspectList generate(Item item, int meta, List<List<Object>> history); }

    public static final List<Source> SOURCES = new ArrayList<>();
    private static Map<Item, List<IRecipe>> recipeIndex;

    private AspectGenerator() {}

    public static void install() {
        ThaumcraftApi.generator = (item, meta) -> generateTags(item, meta);
    }

    /** call if recipes change after the first lookup (e.g. CraftTweaker reload) */
    public static synchronized void invalidateIndex() { recipeIndex = null; }

    private static synchronized List<IRecipe> recipesFor(Item item) {
        if (recipeIndex == null) {
            recipeIndex = new IdentityHashMap<>();
            for (IRecipe r : ForgeRegistries.RECIPES.getValuesCollection()) {
                ItemStack out = r.getRecipeOutput();
                if (!out.isEmpty()) recipeIndex.computeIfAbsent(out.getItem(), k -> new ArrayList<>()).add(r);
            }
        }
        return recipeIndex.getOrDefault(item, Collections.emptyList());
    }

    public static AspectList generateTags(Item item, int meta) {
        return generateTags(item, meta, new ArrayList<>());
    }

    public static AspectList generateTags(Item item, int meta, List<List<Object>> history) {
        int tmeta = !item.isDamageable() && item.getHasSubtypes() ? meta : OreDictionary.WILDCARD_VALUE;
        if (ThaumcraftApi.exists(item, tmeta)) {
            return ThaumcraftApi.getObjectTags(new ItemStack(item, 1, tmeta));
        }
        List<Object> key = Arrays.asList(item, tmeta);
        if (history.contains(key) || history.size() >= 99) return null;
        history.add(key);
        AspectList ret = capAspects(fromRecipes(item, tmeta == OreDictionary.WILDCARD_VALUE ? 0 : meta, history), 64);
        ThaumcraftApi.registerObjectTag(new ItemStack(item, 1, tmeta), ret);
        return ret;
    }

    private static AspectList fromRecipes(Item item, int meta, List<List<Object>> history) {
        for (Source s : SOURCES) {
            AspectList r = s.generate(item, meta, history);
            if (r != null) return r;
        }
        return fromCraftingRecipes(item, meta, history);
    }

    private static AspectList fromCraftingRecipes(Item item, int meta, List<List<Object>> history) {
        AspectList ret = null;
        int value = Integer.MAX_VALUE;
        int idS = meta == OreDictionary.WILDCARD_VALUE ? 0 : meta;
        for (IRecipe recipe : recipesFor(item)) {
            ItemStack out = recipe.getRecipeOutput();
            int idR = out.getMetadata() == OreDictionary.WILDCARD_VALUE ? 0 : out.getMetadata();
            if (idR != idS) continue;
            List<ItemStack> ingredients = new ArrayList<>();
            NonNullList<Ingredient> ins = recipe.getIngredients();
            for (int i = 0; i < ins.size() && i < 9; i++) {
                ItemStack[] options = ins.get(i).getMatchingStacks();
                if (options.length == 0) continue;
                if (options.length == 1) { // a plain stack in TC4: used even without aspects
                    ItemStack is = options[0].copy(); is.setCount(1); ingredients.add(is);
                    continue;
                }
                for (ItemStack it : options) { // an ore list in TC4: the first option that has aspects
                    AspectList obj = generateTags(it.getItem(), it.getMetadata(), history);
                    if (obj != null && obj.size() > 0) {
                        ItemStack is = it.copy(); is.setCount(1); ingredients.add(is);
                        break;
                    }
                }
            }
            AspectList ph = fromIngredients(ingredients, out, history);
            removeNonPositive(ph);
            if (ph.visSize() < value && ph.visSize() > 0) {
                ret = ph;
                value = ph.visSize();
            }
        }
        return ret;
    }

    /** sum of ingredient aspects x0.75 / output count; container items (buckets...) are subtracted as in TC4 */
    public static AspectList fromIngredients(List<ItemStack> ingredients, ItemStack recipeOut, List<List<Object>> history) {
        AspectList out = new AspectList();
        AspectList mid = new AspectList();
        for (ItemStack is : ingredients) {
            AspectList obj = generateTags(is.getItem(), is.getMetadata(), history);
            Item cont = is.getItem().getContainerItem();
            if (cont != null && cont != Items.AIR) {
                if (cont == is.getItem()) continue; // self-container ingredients (TC4: not counted)
                // TC4: the container's aspects are reduced from the output (which is still empty here, so in
                // practice nothing happens); the ingredient itself still counts
                AspectList objC = generateTags(cont, OreDictionary.WILDCARD_VALUE, history);
                if (objC != null) for (Aspect a : objC.getAspects()) out.reduce(a, objC.getAmount(a));
            }
            if (obj != null) for (Aspect a : obj.getAspects()) mid.add(a, obj.getAmount(a));
        }
        int count = Math.max(1, recipeOut.getCount());
        for (Aspect a : mid.getAspects()) out.add(a, (int) (mid.getAmount(a) * 0.75F / count));
        removeNonPositive(out);
        return out;
    }

    /** TC4 "sqrt(aspect)/count" share of a TC4 recipe's own aspects (crucible/arcane/infusion sources) */
    public static void addRecipeAspects(AspectList into, AspectList recipeAspects, int outputCount) {
        if (recipeAspects == null) return;
        for (Aspect a : recipeAspects.getAspects())
            into.add(a, (int) (Math.sqrt(recipeAspects.getAmount(a)) / Math.max(1, outputCount)));
        removeNonPositive(into);
    }

    public static void removeNonPositive(AspectList l) {
        for (Aspect a : l.getAspects()) if (l.getAmount(a) <= 0) l.remove(a);
    }

    public static AspectList capAspects(AspectList src, int amount) {
        if (src == null) return null;
        AspectList out = new AspectList();
        for (Aspect a : src.getAspects()) out.merge(a, Math.min(amount, src.getAmount(a)));
        return out;
    }

    // ---- full lookup with per-stack bonuses (TC4 getObjectTags + getBonusTags) ----

    /** extra per-stack aspects (wands, stage 6); (stack, aspects so far) -&gt; aspects */
    public static final List<BiFunction<ItemStack, AspectList, AspectList>> STACK_BONUS = new ArrayList<>();

    /** Aspects of a concrete stack as TC4 shows/scans them: registry + potion effects + gear/enchantment bonuses, culled to 6. */
    public static AspectList getAspects(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        AspectList tmp = ThaumcraftApi.getObjectTags(stack);
        tmp = tmp == null ? null : tmp.copy();
        for (BiFunction<ItemStack, AspectList, AspectList> b : STACK_BONUS) tmp = b.apply(stack, tmp);
        Item item = stack.getItem();
        if (item instanceof ItemPotion) {
            if (tmp == null) tmp = new AspectList();
            tmp.merge(Aspect.WATER, 1);
            List<PotionEffect> effects = PotionUtils.getEffectsFromStack(stack);
            if (!effects.isEmpty()) {
                if (item instanceof ItemSplashPotion || item instanceof ItemLingeringPotion) tmp.merge(Aspect.ENTROPY, 2);
                for (PotionEffect e : effects) potionAspect(tmp, e);
            }
        }
        tmp = capAspects(tmp, 64);
        return bonusTags(stack, tmp);
    }

    private static void potionAspect(AspectList t, PotionEffect e) {
        int l = e.getAmplifier() + 1;
        Potion p = e.getPotion();
        t.merge(Aspect.MAGIC, l * 2);
        if (p == MobEffects.BLINDNESS) t.merge(Aspect.DARKNESS, l * 3);
        else if (p == MobEffects.NAUSEA) t.merge(Aspect.ELDRITCH, l * 3);
        else if (p == MobEffects.STRENGTH) t.merge(Aspect.WEAPON, l * 3);
        else if (p == MobEffects.MINING_FATIGUE) t.merge(Aspect.TRAP, l * 3);
        else if (p == MobEffects.HASTE) t.merge(Aspect.TOOL, l * 3);
        else if (p == MobEffects.FIRE_RESISTANCE) { t.merge(Aspect.ARMOR, l); t.merge(Aspect.FIRE, l * 2); }
        else if (p == MobEffects.INSTANT_DAMAGE) t.merge(Aspect.DEATH, l * 3);
        else if (p == MobEffects.INSTANT_HEALTH) t.merge(Aspect.HEAL, l * 3);
        else if (p == MobEffects.HUNGER) t.merge(Aspect.DEATH, l * 3);
        else if (p == MobEffects.INVISIBILITY) t.merge(Aspect.SENSES, l * 3);
        else if (p == MobEffects.JUMP_BOOST) t.merge(Aspect.FLIGHT, l * 3);
        else if (p == MobEffects.SLOWNESS) t.merge(Aspect.TRAP, l * 3);
        else if (p == MobEffects.SPEED) t.merge(Aspect.MOTION, l * 3);
        else if (p == MobEffects.NIGHT_VISION) t.merge(Aspect.SENSES, l * 3);
        else if (p == MobEffects.POISON) t.merge(Aspect.POISON, l * 3);
        else if (p == MobEffects.REGENERATION) t.merge(Aspect.HEAL, l * 3);
        else if (p == MobEffects.RESISTANCE) t.merge(Aspect.ARMOR, l * 3);
        else if (p == MobEffects.WATER_BREATHING) t.merge(Aspect.AIR, l * 3);
        else if (p == MobEffects.WEAKNESS) t.merge(Aspect.DEATH, l * 3);
    }

    /** enchantment -&gt; aspect, TC4 table; TC4's own enchantments (haste, repair) are added in stage 2.7 */
    public static final Map<Enchantment, Aspect> ENCHANT_ASPECTS = new IdentityHashMap<>();

    static {
        ENCHANT_ASPECTS.put(Enchantments.AQUA_AFFINITY, Aspect.WATER);
        ENCHANT_ASPECTS.put(Enchantments.BANE_OF_ARTHROPODS, Aspect.BEAST);
        ENCHANT_ASPECTS.put(Enchantments.BLAST_PROTECTION, Aspect.ARMOR);
        ENCHANT_ASPECTS.put(Enchantments.EFFICIENCY, Aspect.TOOL);
        ENCHANT_ASPECTS.put(Enchantments.FEATHER_FALLING, Aspect.FLIGHT);
        ENCHANT_ASPECTS.put(Enchantments.FIRE_ASPECT, Aspect.FIRE);
        ENCHANT_ASPECTS.put(Enchantments.FIRE_PROTECTION, Aspect.ARMOR);
        ENCHANT_ASPECTS.put(Enchantments.FLAME, Aspect.FIRE);
        ENCHANT_ASPECTS.put(Enchantments.FORTUNE, Aspect.GREED);
        ENCHANT_ASPECTS.put(Enchantments.INFINITY, Aspect.CRAFT);
        ENCHANT_ASPECTS.put(Enchantments.KNOCKBACK, Aspect.AIR);
        ENCHANT_ASPECTS.put(Enchantments.LOOTING, Aspect.GREED);
        ENCHANT_ASPECTS.put(Enchantments.POWER, Aspect.WEAPON);
        ENCHANT_ASPECTS.put(Enchantments.PROJECTILE_PROTECTION, Aspect.ARMOR);
        ENCHANT_ASPECTS.put(Enchantments.PROTECTION, Aspect.ARMOR);
        ENCHANT_ASPECTS.put(Enchantments.PUNCH, Aspect.AIR);
        ENCHANT_ASPECTS.put(Enchantments.RESPIRATION, Aspect.AIR);
        ENCHANT_ASPECTS.put(Enchantments.SHARPNESS, Aspect.WEAPON);
        ENCHANT_ASPECTS.put(Enchantments.SILK_TOUCH, Aspect.EXCHANGE);
        ENCHANT_ASPECTS.put(Enchantments.THORNS, Aspect.WEAPON);
        ENCHANT_ASPECTS.put(Enchantments.SMITE, Aspect.ENTROPY);
        ENCHANT_ASPECTS.put(Enchantments.UNBREAKING, Aspect.EARTH);
        ENCHANT_ASPECTS.put(Enchantments.LUCK_OF_THE_SEA, Aspect.GREED);
        ENCHANT_ASPECTS.put(Enchantments.LURE, Aspect.BEAST);
    }

    /** TC4 table entries for its own enchantments (called once they are registered) */
    public static void addOwnEnchantments() {
        ENCHANT_ASPECTS.put(com.electrifiedded.thaumcraft4.enchantment.TC4Enchantments.HASTE, Aspect.MOTION);
        ENCHANT_ASPECTS.put(com.electrifiedded.thaumcraft4.enchantment.TC4Enchantments.REPAIR, Aspect.TOOL);
    }

    /** TC4 getBonusTags: essentia contents, armor/weapon/tool/harvest values, enchantments; culled to 6 */
    public static AspectList bonusTags(ItemStack stack, AspectList source) {
        Item item = stack.getItem();
        AspectList tmp = null;
        if (item instanceof IEssentiaContainerItem) {
            tmp = ((IEssentiaContainerItem) item).getAspects(stack);
            if (tmp != null) { tmp = tmp.copy(); removeNonPositive(tmp); }
        }
        if (tmp == null) tmp = new AspectList();
        if (source != null) tmp.add(source);
        if (item instanceof ItemArmor) {
            tmp.merge(Aspect.ARMOR, ((ItemArmor) item).damageReduceAmount);
        } else if (item instanceof ItemSword && ((ItemSword) item).getAttackDamage() + 1.0F > 0.0F) {
            tmp.merge(Aspect.WEAPON, (int) (((ItemSword) item).getAttackDamage() + 1.0F));
        } else if (item instanceof ItemBow) {
            tmp.merge(Aspect.WEAPON, 3).merge(Aspect.FLIGHT, 1);
        } else if (item instanceof ItemPickaxe) {
            Item.ToolMaterial tm = material(((ItemTool) item).getToolMaterialName());
            if (tm != null) tmp.merge(Aspect.MINE, tm.getHarvestLevel() + 1);
        } else if (item instanceof ItemTool) {
            Item.ToolMaterial tm = material(((ItemTool) item).getToolMaterialName());
            if (tm != null) tmp.merge(Aspect.TOOL, tm.getHarvestLevel() + 1);
        } else if (item instanceof ItemShears || item instanceof ItemHoe) {
            int d = item.getMaxDamage();
            if (d <= Item.ToolMaterial.WOOD.getMaxUses()) tmp.merge(Aspect.HARVEST, 1);
            else if (d <= Item.ToolMaterial.STONE.getMaxUses() || d <= Item.ToolMaterial.GOLD.getMaxUses()) tmp.merge(Aspect.HARVEST, 2);
            else if (d <= Item.ToolMaterial.IRON.getMaxUses()) tmp.merge(Aspect.HARVEST, 3);
            else tmp.merge(Aspect.HARVEST, 4);
        }
        NBTTagList ench = item instanceof ItemEnchantedBook ? ItemEnchantedBook.getEnchantments(stack) : stack.getEnchantmentTagList();
        int total = 0;
        for (int i = 0; i < ench.tagCount(); i++) {
            Enchantment e = Enchantment.getEnchantmentByID(ench.getCompoundTagAt(i).getShort("id"));
            short lvl = ench.getCompoundTagAt(i).getShort("lvl");
            Aspect a = e == null ? null : ENCHANT_ASPECTS.get(e);
            if (a != null) tmp.merge(a, lvl);
            total += lvl;
        }
        if (total > 0) tmp.merge(Aspect.MAGIC, total);
        return cullTags(tmp);
    }

    private static Item.ToolMaterial material(String name) {
        for (Item.ToolMaterial tm : Item.ToolMaterial.values()) if (tm.toString().equals(name)) return tm;
        return null;
    }

    /** keep at most 6 aspects, dropping the lowest-weighted (primals x0.9, deep compounds x1.1/x1.05) */
    public static AspectList cullTags(AspectList temp) {
        AspectList t = new AspectList().add(temp);
        while (t.size() > 6) {
            Aspect lowest = null;
            float low = 32767.0F;
            for (Aspect a : t.getAspects()) {
                float ta = t.getAmount(a);
                if (a.isPrimal()) ta *= 0.9F;
                else {
                    for (Aspect c : a.getComponents()) {
                        if (!c.isPrimal()) {
                            ta *= 1.1F;
                            if (!c.getComponents()[0].isPrimal()) ta *= 1.05F;
                            if (!c.getComponents()[1].isPrimal()) ta *= 1.05F;
                        }
                    }
                }
                if (ta < low) { low = ta; lowest = a; }
            }
            t.aspects.remove(lowest);
        }
        return t;
    }
}
