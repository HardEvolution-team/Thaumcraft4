package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.PlayerKnowledge;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** TC4 purifying fluid: a player stepping into a source gets Warp Ward (200000/sqrt(perm warp) ticks), the source is used up. */
public class BlockFluidPure extends BlockFluidClassic {
    public BlockFluidPure(Fluid fluid) {
        super(fluid, Material.WATER);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        if (world.isRemote || !isSourceBlock(world, pos) || !(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;
        if (TC4Potions.WARP_WARD == null || player.isPotionActive(TC4Potions.WARP_WARD)) return;
        PlayerKnowledge k = KnowledgeCap.get(player);
        int warp = k == null ? 0 : k.warpPerm;
        int div = warp > 0 ? Math.max(1, (int) Math.sqrt(warp)) : 1;
        player.addPotionEffect(new PotionEffect(TC4Potions.WARP_WARD, Math.min(32000, 200000 / div), 0, true, true));
        world.setBlockToAir(pos);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        // FXBubble -> 14.3
        if (rand.nextInt(25) == 0)
            world.playSound(pos.getX() + rand.nextFloat(), pos.getY() + 1.0, pos.getZ() + rand.nextFloat(), SoundEvents.BLOCK_LAVA_POP,
                    SoundCategory.BLOCKS, 0.1F + rand.nextFloat() * 0.1F, 0.9F + rand.nextFloat() * 0.15F, false);
        super.randomDisplayTick(state, world, pos, rand);
    }
}
