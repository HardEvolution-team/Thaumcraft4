package com.electrifiedded.thaumcraft4.blocks;

import net.minecraft.block.Block;

public class BlockCustomOreItem extends ItemBlockMeta {
    /** TC4 infused colours: [0] white, [1..6] air/fire/water/earth/order/entropy. */
    public static final int[] colors = new int[]{16777215, 16777086, 16727041, 37119, 40960, 15650047, 5592439};

    public BlockCustomOreItem(Block block) {
        super(block);
    }
}
