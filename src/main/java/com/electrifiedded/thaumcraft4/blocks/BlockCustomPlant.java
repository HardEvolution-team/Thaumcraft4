package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlockBush;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.world.WorldGenGreatwoodTrees;
import com.electrifiedded.thaumcraft4.world.WorldGenSilverwoodTrees;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/**
 * TC4 blockCustomPlant: 0 greatwood sapling, 1 silverwood sapling, 2 shimmerleaf, 3 cinderpearl (desert),
 * 4 ethereal bloom (TileEtherealBloom, cave; stage 9), 5 vishroom (cave, nausea on touch).
 */
public class BlockCustomPlant extends LegacyBlockBush {
    /** TileEtherealBloom (purifier, stage 9.x); while null meta 4 has no tile and is hidden from the tab. */

    @SideOnly(Side.CLIENT)
    public IIcon[] icon;
    @SideOnly(Side.CLIENT)
    public IIcon iconLeaves, iconStalk, blank;

    public BlockCustomPlant() {
        setStepSound(SoundType.PLANT);
        setCreativeTab(TC4Tab.TAB);
        float f = 0.4F;
        setBlockBounds(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, 0.8F, 0.5F + f);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = new IIcon[6];
        icon[0] = ir.registerIcon("thaumcraft4:greatwoodsapling");
        icon[1] = ir.registerIcon("thaumcraft4:silverwoodsapling");
        icon[2] = ir.registerIcon("thaumcraft4:shimmerleaf");
        icon[3] = ir.registerIcon("thaumcraft4:cinderpearl");
        icon[4] = ir.registerIcon("thaumcraft4:purifier_seed");
        icon[5] = ir.registerIcon("thaumcraft4:manashroom");
        iconLeaves = ir.registerIcon("thaumcraft4:purifier_leaves");
        iconStalk = ir.registerIcon("thaumcraft4:purifier_stalk");
        blank = ir.registerIcon("thaumcraft4:blank");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta == 4 && side == 0) return blank;
        return meta < icon.length ? icon[meta] : icon[0];
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int m = 0; m <= 5; m++) list.add(new ItemStack(item, 1, m));
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return meta(state) == 4;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return meta(state) == 4 ? new com.electrifiedded.thaumcraft4.tiles.TileEtherealBloom() : null;
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return Item.getItemFromBlock(this);
    }

    public static EnumPlantType plantType(int md) {
        if (md == 3) return EnumPlantType.Desert;
        return md == 4 ? EnumPlantType.Cave : EnumPlantType.Plains;
    }

    @Override
    public EnumPlantType getPlantType(IBlockAccess world, int x, int y, int z) {
        return plantType(meta(world, new BlockPos(x, y, z)));
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return true;
    }

    /** 1.7 Forge BlockBush: the soil decides through canSustainPlant and the plant type of this meta. */
    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        BlockPos down = new BlockPos(x, y - 1, z);
        IBlockState soil = world.getBlockState(down);
        return soil.getBlock().canSustainPlant(soil, world, down, EnumFacing.UP, this);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote) return;
        super.updateTick(world, x, y, z, random);
        BlockPos pos = new BlockPos(x, y, z);
        if (world.getBlockState(pos).getBlock() != this) return;
        int l = meta(world, pos);
        if (l == 0 && world.getLightFromNeighbors(pos.up()) >= 9 && random.nextInt(25) == 0) growGreatTree(world, x, y, z, random);
        else if (l == 1 && world.getLightFromNeighbors(pos.up()) >= 9 && random.nextInt(50) == 0) growSilverTree(world, x, y, z, random);
    }

    public void growGreatTree(World world, int x, int y, int z, Random random) {
        if (world == null || world.isRemote) return;
        BlockPos pos = new BlockPos(x, y, z);
        world.setBlockToAir(pos);
        if (!new WorldGenGreatwoodTrees(true).generate(world, random, x, y, z, false)) world.setBlockState(pos, state(this, 0), 4);
    }

    public void growSilverTree(World world, int x, int y, int z, Random random) {
        if (world == null || world.isRemote) return;
        BlockPos pos = new BlockPos(x, y, z);
        world.setBlockToAir(pos);
        if (!new WorldGenSilverwoodTrees(true, 7, 5).generate(world, random, x, y, z)) world.setBlockState(pos, state(this, 1), 4);
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        int md = meta(world, new BlockPos(x, y, z));
        if (md == 1 || md == 2 || md == 3 || md == 5) return 8;
        return md == 4 ? 15 : 0;
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (meta(world, new BlockPos(x, y, z)) == 5 && entity instanceof EntityLivingBase living) {
            living.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 200, 0));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int i, int j, int k, Random random) {
        int md = meta(world, new BlockPos(i, j, k));
        if (md == 2 && random.nextInt(3) == 0) {
            com.electrifiedded.thaumcraft4.client.fx.TC4Particles.wisp(world, i + 0.5F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.1F, j + 0.5F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.15F,
                    k + 0.5F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.1F, 0.2F, 0.3F + world.rand.nextFloat() * 0.3F, 0.7F + world.rand.nextFloat() * 0.3F,
                    0.7F + world.rand.nextFloat() * 0.3F);
        } else if (md == 5 && random.nextInt(3) == 0) {
            com.electrifiedded.thaumcraft4.client.fx.TC4Particles.wisp(world, i + 0.5F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.4F, j + 0.3F,
                    k + 0.5F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.4F, 0.1F, 0.5F, 0.3F, 0.8F, 0, 0, 0, false, null, 1, true, 0.015F);
        }
        if (md == 3 && random.nextBoolean()) {
            float xr = i + 0.5F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.1F;
            float yr = j + 0.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.1F;
            float zr = k + 0.5F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.1F;
            world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, xr, yr, zr, 0, 0, 0);
            world.spawnParticle(EnumParticleTypes.FLAME, xr, yr, zr, 0, 0, 0);
        }
    }

    @Override
    public int getFlammability(IBlockAccess world, BlockPos pos, EnumFacing face) {
        return 100;
    }

    @Override
    public int getFireSpreadSpeed(IBlockAccess world, BlockPos pos, EnumFacing face) {
        return 60;
    }
}
