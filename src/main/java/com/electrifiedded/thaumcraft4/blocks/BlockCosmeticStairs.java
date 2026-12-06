package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;

/** TC4 cosmetic stairs (arcane stone, eldritch; greatwood/silverwood with the planks). Model: generated blockstate JSON. */
public class BlockCosmeticStairs extends BlockStairs {
    public BlockCosmeticStairs(IBlockState ref) {
        super(ref);
        setLightOpacity(0);
        useNeighborBrightness = true;
        setCreativeTab(TC4Tab.TAB);
    }
}
