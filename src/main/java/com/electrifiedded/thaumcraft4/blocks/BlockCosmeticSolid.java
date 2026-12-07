package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Random;
import java.util.function.IntFunction;

/**
 * TC4 blockCosmeticSolid metas: 0 obsidian tile (totem), 1 obsidian totem, 2 paving stone of travel, 3 paving stone of
 * warding, 4 thaumium block, 5 tallow block, 6 arcane stone block, 7 arcane stone bricks, 8 totem with node (drops 1),
 * 9/10 golem fetter (off/powered), 11 eldritch stone tile, 12 eldritch carved, 13 eldritch tile (no spawns),
 * 14 crusted stone, 15 eldritch pillar.
 */
public class BlockCosmeticSolid extends LegacyBlock {

    @SideOnly(Side.CLIENT)
    public IIcon[] icon;

    public BlockCosmeticSolid() {
        super(Material.ROCK);
        setResistance(10.0F);
        setHardness(2.0F);
        setStepSound(SoundType.STONE);
        setCreativeTab(TC4Tab.TAB);
        setTickRandomly(true);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        String[] n = {"obsidiantile", "obsidiantotembase", "obsidiantotem1", "obsidiantotem2", "obsidiantotem3", "obsidiantotem4",
                "obsidiantotembaseshaded", "paving_stone_travel", "paving_stone_warding", "thaumiumblock", "tallowblock",
                "tallowblock_top", "pedestal_top", "arcane_stone", "golem_stone_top", "golem_stone_side", "golem_stone_top_active",
                "es_1", "es_2", "es_3", "es_4", "er_1", "er_2", "er_3", "er_4", "crust", "es_p"};
        icon = new IIcon[n.length];
        for (int i = 0; i < n.length; i++) icon[i] = ir.registerIcon("thaumcraft4:" + n[i]);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta <= 1 || meta == 8) return icon[0];
        if (meta == 2) return icon[7];
        if (meta == 3) return icon[8];
        if (meta == 4) return icon[9];
        if (meta == 5) return side > 1 ? icon[10] : icon[11];
        if (meta == 6) return icon[12];
        if (meta == 7) return icon[13];
        if (meta == 9 || meta == 10) return side == 0 ? icon[13] : side == 1 ? (meta == 9 ? icon[14] : icon[16]) : icon[15];
        if (meta == 11 || meta == 13) return icon[17];
        if (meta == 12) return icon[21];
        if (meta == 14) return icon[25];
        return side <= 1 ? icon[17] : icon[26];
    }

    /** TC4: stacked obsidian totems, position-random eldritch tiles, 2x2 carved eldritch pattern. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess ba, int x, int y, int z, int side) {
        int md = LegacyMetaBlock.meta(ba, new BlockPos(x, y, z));
        if ((md == 0 || md == 8) && side > 1 && side < 100) {
            if (!isTotem(ba, x, y + 1, z)) {
                return isTotem(ba, x, y - 1, z) ? icon[2 + Math.abs((side + x % 4 + z % 4 + y % 4) % 4)] : icon[1];
            }
            return icon[6];
        } else if (md == 11 || md == 13 || side >= 100) {
            String l = x + "" + y + "" + z;
            Random r1 = new Random(Math.abs(l.hashCode() * 100) + 1);
            int i = r1.nextInt(12345 + side) % 4;
            return icon[17 + i];
        } else if (md == 12) {
            switch (side) {
                case 0: case 1: return icon[21 + Math.abs(x % 2) + Math.abs(z % 2) * 2];
                case 2: case 3: return icon[21 + Math.abs(x % 2) + Math.abs(y % 2) * 2];
                default: return icon[21 + Math.abs(z % 2) + Math.abs(y % 2) * 2];
            }
        }
        return getIcon(side, md);
    }

    private boolean isTotem(IBlockAccess ba, int x, int y, int z) {
        IBlockState s = ba.getBlockState(new BlockPos(x, y, z));
        if (s.getBlock() != this) return false;
        int m = LegacyMetaBlock.meta(s);
        return m == 0 || m == 8;
    }

    @Override
    public boolean canCreatureSpawn(net.minecraft.entity.EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
        int md = LegacyMetaBlock.meta(world, new BlockPos(x, y, z));
        return md != 2 && md != 3 && md != 13 && super.canCreatureSpawn(type, world, x, y, z);
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int m : new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 11, 12, 14, 15}) list.add(new ItemStack(item, 1, m));
    }

    @Override
    @SuppressWarnings("deprecation")
    public float getBlockHardness(IBlockState state, World world, BlockPos pos) {
        int md = LegacyMetaBlock.meta(state);
        if (md <= 1 || md == 8) return 30.0F;
        return md == 4 || md == 6 || md == 7 ? 4.0F : super.getBlockHardness(state, world, pos);
    }

    @Override
    public float getExplosionResistance(World world, BlockPos pos, Entity exploder, Explosion explosion) {
        IBlockState s = world.getBlockState(pos);
        if (s.getBlock() != this) return 20.0F;
        int md = LegacyMetaBlock.meta(s);
        if (md <= 1 || md == 8) return 999.0F;
        return md == 4 || md == 6 || md == 7 ? 20.0F : super.getExplosionResistance(world, pos, exploder, explosion);
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        int md = LegacyMetaBlock.meta(world, new BlockPos(x, y, z));
        return md == 2 ? 9 : md == 14 ? 4 : 0;
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random rand) {
        return 1;
    }

    @Override
    public int damageDropped(int meta) {
        return meta == 8 ? 1 : meta == 10 ? 9 : meta;
    }

    @Override
    public void onEntityWalking(World world, int x, int y, int z, Entity e) {
        if (LegacyMetaBlock.meta(world, new BlockPos(x, y, z)) == 2 && e instanceof EntityLivingBase living) {
            // TC4 also sparkles on the client (FX, stage 14.3)
            living.addPotionEffect(new PotionEffect(MobEffects.SPEED, 40, 1));
            living.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 40, 0));
        }
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        int md = LegacyMetaBlock.meta(state);
        return md == 3 || md == 8;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        int md = LegacyMetaBlock.meta(state);
        return md == 8 ? new com.electrifiedded.thaumcraft4.tiles.TileNode() : md == 3 ? new com.electrifiedded.thaumcraft4.tiles.TileWardingStone() : null;
    }

    @Override
    public boolean isBeaconBase(IBlockAccess world, BlockPos pos, BlockPos beacon) {
        return true;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
        BlockPos p = new BlockPos(x, y, z);
        int md = LegacyMetaBlock.meta(world, p);
        if (md == 9 && world.isBlockPowered(p)) LegacyMetaBlock.setMeta(world, p, 10, 3);
        else if (md == 10 && !world.isBlockPowered(p)) LegacyMetaBlock.setMeta(world, p, 9, 3);
    }
}
