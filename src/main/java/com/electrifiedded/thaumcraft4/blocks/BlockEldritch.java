package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.items.ItemEldritchObject;
import com.electrifiedded.thaumcraft4.tiles.*;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TC4 blockEldritch: 0 altar, 1 obelisk (bottom), 2 obelisk body, 3 capstone, 4 glowing crusted stone, 5 glyphed stone,
 * 6 (unused deco), 7 ancient doorway, 8 locking mechanism, 9 crusted opening (crab spawner), 10 runed stone (trap).
 * 0, 1, 3, 8, 9 are drawn by TESRs; 4-10 are cubes.
 */
public class BlockEldritch extends LegacyBlock {
    @SideOnly(Side.CLIENT) public IIcon icon;
    @SideOnly(Side.CLIENT) public IIcon[] insIcon;
    private final Random rnd = new Random();

    public BlockEldritch() {
        super(Material.ROCK);
        setResistance(20000.0F);
        setHardness(50.0F);
        setStepSound(SoundType.STONE);
        setTickRandomly(true);
        setLightOpacity(0);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:obsidiantile");
        String[] n = {"es_i_1", "es_i_2", "deco_1", "deco_2", "deco_3", "es_5", "es_6", "es_7", "es_8"};
        insIcon = new IIcon[9];
        for (int i = 0; i < 9; i++) insIcon[i] = ir.registerIcon("thaumcraft4:" + n[i]);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return switch (meta) {
            case 4 -> insIcon[0];
            case 5 -> insIcon[1];
            case 6 -> insIcon[2];
            case 7 -> insIcon[4];
            case 8 -> insIcon[3];
            case 9 -> ConfigBlocks.blockCosmeticSolid instanceof LegacyBlock b ? b.getIcon(side, 14) : icon;
            case 10 -> insIcon[5];
            default -> icon;
        };
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        BlockPos p = new BlockPos(x, y, z);
        int md = meta(world, p);
        if (md == 8) {
            TileEntity te = world.getTileEntity(p);
            return te instanceof TileEldritchLock l && l.getFacing() == side ? insIcon[3] : insIcon[4];
        } else if (md == 10) {
            String l = x + "" + y + "" + z;
            Random r1 = new Random(Math.abs(l.hashCode() * 100) + 1);
            return insIcon[5 + r1.nextInt(12345 + side) % 4];
        }
        return super.getIcon(world, x, y, z, side);
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) { list.add(new ItemStack(item, 1, 4)); }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        int meta = meta(state);
        if (meta == 4 || meta == 5 || meta == 7) return 12;
        if (meta == 6 || meta == 8) return 5;
        if (meta == 9) return 4;
        return meta == 10 ? 0 : 8;
    }

    @Override public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) { return false; }

    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }
    @Override public int damageDropped(int meta) { return meta == 2 ? 1 : meta; }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        int m = meta(state);
        return m == 0 || m == 1 || m == 2 || m == 3 || m == 8 || m == 9 ? (m == 8 || m == 9 ? EnumBlockRenderType.ENTITYBLOCK_ANIMATED : EnumBlockRenderType.ENTITYBLOCK_ANIMATED) : super.getRenderType(state);
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) { return BlockFaceShape.UNDEFINED; }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        int m = meta(state);
        return m == 0 || m == 1 || m == 3 || m == 8 || m == 9 || m == 10;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return switch (meta(state)) {
            case 0 -> new TileEldritchAltar();
            case 1 -> new TileEldritchObelisk();
            case 3 -> new TileEldritchCap();
            case 8 -> new TileEldritchLock();
            case 9 -> new TileEldritchCrabSpawner();
            case 10 -> new TileEldritchTrap();
            default -> null;
        };
    }

    @Override
    public Item getItemDropped(int md, Random rand, int fortune) {
        return md == 4 ? Item.getItemFromBlock(this) : md == 5 ? ConfigItems.itemResource : Items_air();
    }

    private static Item Items_air() { return net.minecraft.init.Items.AIR; }

    @Override
    public int getExpDrop(IBlockAccess world, int metadata, int fortune) {
        if (metadata == 5 || metadata == 10) return MathHelper.getInt(rnd, 1, 4);
        return metadata == 9 ? MathHelper.getInt(rnd, 6, 10) : super.getExpDrop(world, metadata, fortune);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int md, int fortune) {
        ArrayList<ItemStack> ret = new ArrayList<>();
        if (md == 5) { ret.add(new ItemStack(ConfigItems.itemResource, 1, 9)); return ret; }
        return super.getDrops(world, x, y, z, md, fortune);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (!world.isRemote && meta < 4) {
            for (int xx = x - 3; xx <= x + 3; xx++) for (int yy = y - 2; yy <= y + 2; yy++) for (int zz = z - 3; zz <= z + 3; zz++) {
                BlockPos p = new BlockPos(xx, yy, zz);
                IBlockState s = world.getBlockState(p);
                if (s.getBlock() == this && meta(s) < 4) world.setBlockToAir(p);
            }
            world.createExplosion(null, x + 0.5, y + 0.5, z + 0.5, 1.0F, false);
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public float getBlockHardness(IBlockState state, World world, BlockPos pos) {
        int meta = meta(state);
        if (meta == 4 || meta == 5) return 2.0F;
        if (meta == 6) return 4.0F;
        if (meta == 7 || meta == 8) return -1.0F;
        return meta != 9 && meta != 10 ? super.getBlockHardness(state, world, pos) : 15.0F;
    }

    @Override
    public float getExplosionResistance(World world, BlockPos pos, Entity exploder, Explosion explosion) {
        int meta = meta(world, pos);
        if (meta == 4 || meta == 5 || meta == 9 || meta == 10) return 30.0F;
        if (meta == 6) return 100.0F;
        return meta != 7 && meta != 8 ? super.getExplosionResistance(world, pos, exploder, explosion) : Float.MAX_VALUE;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
        BlockPos pos = new BlockPos(x, y, z);
        int metadata = meta(world, pos);
        ItemStack held = player.getHeldItemMainhand();
        if (metadata == 0 && !world.isRemote && !player.isSneaking() && held.getItem() instanceof ItemEldritchObject && held.getMetadata() == 0
                && world.getTileEntity(pos) instanceof TileEldritchAltar tile && tile.getEyes() < 4) {
            if (tile.getEyes() >= 2) { tile.setSpawner(true); tile.setSpawnType((byte) 1); }
            tile.setEyes((byte) (tile.getEyes() + 1));
            tile.checkForMaze();
            held.shrink(1);
            tile.markDirty();
            world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
            TC4Sounds.atEntityPos(world, pos, "crystal", 0.2F, 1.0F);
        }
        if (metadata == 8 && held.getItem() instanceof ItemEldritchObject && held.getMetadata() == 2
                && world.getTileEntity(pos) instanceof TileEldritchLock lock && lock.count < 0) {
            lock.count = 0;
            world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
            lock.markDirty();
            held.shrink(1);
            TC4Sounds.atEntityPos(world, pos, "runicShieldCharge", 1.0F, 1.0F);
        }
        return super.onBlockActivated(world, x, y, z, player, side, hx, hy, hz);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World w, int i, int j, int k, Random r) {
        int md = meta(w, new BlockPos(i, j, k));
        if (md == 8) {
            if (!(w.getTileEntity(new BlockPos(i, j, k)) instanceof TileEldritchLock l) || l.count < 0) return;
            w.spawnParticle(net.minecraft.util.EnumParticleTypes.REDSTONE, i + w.rand.nextFloat(), j + w.rand.nextFloat(), k + w.rand.nextFloat(), 0.65, 1.0, 1.0);
        } else if (md == 10) {
            int x = i + r.nextInt(2) - r.nextInt(2), y = j + r.nextInt(2) - r.nextInt(2), z = k + r.nextInt(2) - r.nextInt(2);
            if (w.isAirBlock(new BlockPos(x, y, z)))
                w.spawnParticle(net.minecraft.util.EnumParticleTypes.SPELL_WITCH, x + r.nextFloat(), y + r.nextFloat(), z + r.nextFloat(), 0, 0, 0);
        }
    }
}
