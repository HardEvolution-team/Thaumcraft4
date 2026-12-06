package com.electrifiedded.thaumcraft4.blocks;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

/** TC4 BlockTableItem: tile.blockTable.&lt;meta&gt;, research-table metas 2-9 -> tile.blockTable.research. */
public class BlockTableItem extends ItemBlockMeta {
    public BlockTableItem(Block block) { super(block); }

    @Override
    public String getTranslationKey(ItemStack stack) {
        int md = stack.getMetadata();
        return md >= 2 && md <= 9 ? getTranslationKey() + ".research" : getTranslationKey() + "." + md;
    }
}
