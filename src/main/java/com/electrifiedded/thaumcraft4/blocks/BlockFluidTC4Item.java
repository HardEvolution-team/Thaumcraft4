package com.electrifiedded.thaumcraft4.blocks;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;

/** TC4 BlockFluxGooItem/BlockFluxGasItem: always places a full (meta 8) finite fluid block. */
public class BlockFluidTC4Item extends ItemBlock {
    private final int placeMeta;

    public BlockFluidTC4Item(Block block, int placeMeta) {
        super(block);
        this.placeMeta = placeMeta;
        setHasSubtypes(true);
    }

    @Override public boolean isFull3D() { return true; }
    @Override public int getMetadata(int damage) { return placeMeta; }
}
