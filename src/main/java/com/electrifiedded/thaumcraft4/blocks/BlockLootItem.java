package com.electrifiedded.thaumcraft4.blocks;

import net.minecraft.block.Block;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.List;

/** TC4 BlockLootItem: rarity by meta, rarity name in the tooltip. */
public class BlockLootItem extends ItemBlockMeta {
    public BlockLootItem(Block block) {
        super(block);
    }

    public static EnumRarity rarity(int meta) {
        return meta == 1 ? EnumRarity.UNCOMMON : meta == 2 ? EnumRarity.RARE : EnumRarity.COMMON;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return rarity(stack.getMetadata());
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return getTranslationKey();
    }

    @Override
    public void addInformation(ItemStack stack, World world, List<String> list, ITooltipFlag flag) {
        super.addInformation(stack, world, list, flag);
        list.add(getRarity(stack).rarityName);
    }
}
