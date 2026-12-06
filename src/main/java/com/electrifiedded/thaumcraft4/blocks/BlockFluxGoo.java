package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidFinite;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * TC4 flux goo: finite, slows and vis-exhausts what wades through it, evaporates into flux gas, levels 2-5 / 6+ turn
 * into thaumic slimes (4.7), level 6+ may taint the biome into fibrous taint (4.6). Slime-feeding and the slime itself
 * come through the hooks below.
 */
public class BlockFluxGoo extends BlockFluidFinite {
    /** Spawn a thaumic slime of that size at pos (stage 4.7); null = not yet. Returns the entity or null. */
    public static SlimeSpawner slimeSpawner = (world, pos, size) -> null;
    /** Grows a thaumic slime that touches the goo: returns true if it ate one quanta (stage 4.7). */
    public static SlimeFeeder slimeFeeder = (world, pos, entity, level) -> false;
    /** Is this entity a thaumic slime (feeds instead of being slowed) */
    public static java.util.function.Predicate<Entity> isThaumicSlime = e -> false;
    /** Set the biome to taint and place fibrous taint (stage 4.6); false = not available yet. */
    public static Tainter tainter = (world, pos) -> false;

    public interface SlimeSpawner { @Nullable Entity spawn(World world, BlockPos pos, int size); }
    public interface SlimeFeeder { boolean feed(World world, BlockPos pos, Entity slime, int level); }
    public interface Tainter { boolean taint(World world, BlockPos pos); }

    private SoundType gore;

    public BlockFluxGoo(Fluid fluid) {
        super(fluid, MaterialTaint.FLUX_GOO);
        setCreativeTab(TC4Tab.TAB);
    }

    static SoundEvent sound(String name) {
        return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", name));
    }

    @Override
    public SoundType getSoundType(IBlockState state, World world, BlockPos pos, @Nullable Entity entity) {
        if (gore == null) {
            SoundEvent s = sound("gore");
            if (s == null) return SoundType.SLIME;
            gore = new SoundType(1.0F, 1.0F, s, s, s, s, s);
        }
        return gore;
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        int md = state.getValue(LEVEL);
        if (isThaumicSlime.test(entity)) {
            if (!world.isRemote && world.rand.nextBoolean() && slimeFeeder.feed(world, pos, entity, md)) {
                if (md > 1) world.setBlockState(pos, state.withProperty(LEVEL, md - 1), 3);
                else world.setBlockToAir(pos);
            }
            return;
        }
        float q = getQuantaPercentage(world, pos);
        entity.motionX *= 1.0F - q;
        entity.motionZ *= 1.0F - q;
        if (entity instanceof EntityLivingBase && TC4Potions.VIS_EXHAUST != null) {
            PotionEffect pe = new PotionEffect(TC4Potions.VIS_EXHAUST, 600, md / 3, true, true);
            pe.setCurativeItems(new java.util.ArrayList<>());
            ((EntityLivingBase) entity).addPotionEffect(pe);
        }
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        super.updateTick(world, pos, state, rand);
        state = world.getBlockState(pos);
        if (state.getBlock() != this) return;
        int meta = state.getValue(LEVEL);
        boolean airAbove = world.isAirBlock(pos.up());
        if (meta >= 2 && meta < 6 && airAbove && rand.nextInt(25) == 0) {
            spawnSlime(world, pos, 1);
        } else if (meta >= 6 && airAbove) {
            if (rand.nextInt(25) == 0) spawnSlime(world, pos, 2);
            else if (TC4Config.taintFromFlux && rand.nextInt(50) == 0) tainter.taint(world, pos);
        } else if (rand.nextInt(30) == 0) {
            if (meta == 0) world.setBlockToAir(pos);
            else {
                world.setBlockState(pos, state.withProperty(LEVEL, meta - 1), 3);
                Block gas = BlockAiry.fluxGas.get();
                if (gas != null && rand.nextBoolean() && world.isAirBlock(pos.up())) world.setBlockState(pos.up(), gas.getDefaultState(), 3);
            }
        }
    }

    private void spawnSlime(World world, BlockPos pos, int size) {
        if (slimeSpawner.spawn(world, pos, size) == null) return; // no slime yet (4.7): goo stays
        world.setBlockToAir(pos);
        SoundEvent s = sound("gore");
        if (s != null) world.playSound(null, pos, s, net.minecraft.util.SoundCategory.HOSTILE, 1.0F, 1.0F);
    }

    @Override
    public boolean isReplaceable(IBlockAccess world, BlockPos pos) {
        return world.getBlockState(pos).getValue(LEVEL) < 2;
    }
}
