package com.electrifiedded.thaumcraft4.blocks;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

/** TC4 BlockMagicalLogItem / BlockMagicalLeavesItem: translation key "tile.X.<name of meta & mask>". */
public class ItemBlockNamed extends ItemBlock {
    private final String[] names;
    private final int mask;

    public ItemBlockNamed(Block block, String[] names, int mask) {
        super(block);
        this.names = names;
        this.mask = mask;
        setMaxDamage(0);
        setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int meta) {
        return meta;
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        int m = stack.getMetadata() & mask;
        if (m >= names.length) m = 0;
        return super.getTranslationKey() + "." + names[m];
    }
}
