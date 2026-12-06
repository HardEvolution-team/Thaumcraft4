package com.electrifiedded.thaumcraft4.items.wands;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.wands.IWandRodOnUpdate;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** TC4: elemental rods slowly regain their aspect up to 10% (every 200 ticks); primal staff any primal (every 50). */
public class WandRodPrimalOnUpdate implements IWandRodOnUpdate {
    final Aspect aspect;
    List<Aspect> primals;

    public WandRodPrimalOnUpdate(Aspect aspect) { this.aspect = aspect; }

    public WandRodPrimalOnUpdate() {
        this.aspect = null;
        this.primals = Aspect.getPrimalAspects();
    }

    @Override
    public void onUpdate(ItemStack stack, EntityPlayer player) {
        ItemWandCasting wand = (ItemWandCasting) stack.getItem();
        if (aspect != null) {
            if (player.ticksExisted % 200 == 0 && wand.getVis(stack, aspect) < wand.getMaxVis(stack) / 10) wand.addVis(stack, aspect, 1, true);
        } else if (player.ticksExisted % 50 == 0) {
            ArrayList<Aspect> q = new ArrayList<>();
            for (Aspect as : primals) if (wand.getVis(stack, as) < wand.getMaxVis(stack) / 10) q.add(as);
            if (!q.isEmpty()) wand.addVis(stack, q.get(player.world.rand.nextInt(q.size())), 1, true);
        }
    }
}
