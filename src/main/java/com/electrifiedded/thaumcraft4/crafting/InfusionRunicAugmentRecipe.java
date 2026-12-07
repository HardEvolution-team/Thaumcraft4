package com.electrifiedded.thaumcraft4.crafting;

import com.electrifiedded.thaumcraft4.api.IRunicArmor;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.events.RunicEvents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.world.World;

/** TC4 InfusionRunicAugmentRecipe: +1 runic hardening (RS.HARDEN) for diamond + (1 + current charge) salis mundus. */
public class InfusionRunicAugmentRecipe extends InfusionRecipe {
    private final ItemStack[] comps;

    public InfusionRunicAugmentRecipe(ItemStack in) {
        super("RUNICAUGMENTATION", null, 0, null, in, components(in));
        comps = components(in);
    }

    public static ItemStack[] components(ItemStack input) {
        List<ItemStack> com = new ArrayList<>();
        com.add(new ItemStack(Items.DIAMOND));
        com.add(new ItemStack(ConfigItems.itemResource, 1, 14));
        int fc = input == null || input.isEmpty() ? 0 : RunicEvents.getFinalCharge(input);
        for (int c = 0; c < fc; c++) com.add(new ItemStack(ConfigItems.itemResource, 1, 14));
        return com.toArray(new ItemStack[0]);
    }

    @Override
    public boolean matches(List<ItemStack> input, ItemStack central, World world, EntityPlayer player) {
        if (!ThaumcraftApiHelper.isResearchComplete(player, research)) return false;
        if (central.isEmpty() || !(central.getItem() instanceof IRunicArmor)) return false;
        ArrayList<ItemStack> ii = new ArrayList<>();
        for (ItemStack is : input) ii.add(is.copy());
        for (ItemStack comp : components(central)) {
            boolean b = false;
            for (int a = 0; a < ii.size(); a++) {
                if (areItemStacksEqual(ii.get(a), comp, true)) { ii.remove(a); b = true; break; }
            }
            if (!b) return false;
        }
        return ii.isEmpty();
    }

    @Override
    public Object getRecipeOutput(ItemStack input) {
        if (input == null || input.isEmpty()) return null;
        ItemStack out = input.copy();
        out.setTagInfo("RS.HARDEN", new NBTTagByte((byte) (RunicEvents.getHardening(input) + 1)));
        return out;
    }

    @Override
    public AspectList getAspects(ItemStack input) {
        AspectList out = new AspectList();
        int vis = (int) (32.0 * Math.pow(2.0, input == null || input.isEmpty() ? 0 : RunicEvents.getFinalCharge(input)));
        if (vis > 0) { out.add(Aspect.ARMOR, vis / 2); out.add(Aspect.MAGIC, vis / 2); out.add(Aspect.ENERGY, vis); }
        return out;
    }

    @Override
    public int getInstability(ItemStack input) { return 5 + (input == null || input.isEmpty() ? 0 : RunicEvents.getFinalCharge(input)) / 2; }

    @Override
    public ItemStack[] getComponents() { return comps; }
}
