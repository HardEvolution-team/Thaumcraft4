package com.electrifiedded.thaumcraft4.crafting;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;

/** TC4 ThaumcraftCraftingManager.findMatchingCrucibleRecipe (by player name, as the item remembers its thrower). */
public final class CrucibleCrafting {
    private CrucibleCrafting() {}

    public static CrucibleRecipe find(String username, AspectList aspects, ItemStack lastDrop) {
        MinecraftServer s = FMLCommonHandler.instance().getMinecraftServerInstance();
        EntityPlayer p = s == null || username == null || username.isEmpty() ? null : s.getPlayerList().getPlayerByUsername(username);
        for (Object o : ThaumcraftApi.getCraftingRecipes()) {
            if (o instanceof CrucibleRecipe cr && cr.matches(aspects, lastDrop)
                    && (p != null && Knowledge.isResearchComplete(p, cr.key))) return cr;
        }
        return null;
    }
}
