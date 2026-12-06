package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnaceAdvanced;
import com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnaceAdvancedNozzle;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Random;

/**
 * TC4 blockAlchemyFurnace: the Alchemical Construct built by a wand. Metas: 0 = centre (TileAlchemyFurnaceAdvanced, drawn by its
 * TESR over the whole 3x3x2), 1 = nozzle, 2/3/4 = frame parts. The block has no item; breaking it hands back the plain blocks.
 */
public class BlockAlchemyFurnace extends LegacyBlock {
    @SideOnly(Side.CLIENT) public IIcon icon;

    public BlockAlchemyFurnace() {
        super(Material.IRON);
        setHardness(3.0F);
        setResistance(17.0F);
        setStepSound(SoundType.METAL);
    }

    @Override @SideOnly(Side.CLIENT) public void registerBlockIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:metalbase"); }
    @Override @SideOnly(Side.CLIENT) public IIcon getIcon(int side, int meta) { return icon; }

    @Override public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {}
    @Override public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.ENTITYBLOCK_ANIMATED; }
    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) { return BlockFaceShape.UNDEFINED; }

    @Override
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> list, Entity entity, boolean isActualState) {
        boolean lowered = meta(state) == 0 && !(entity instanceof EntityLivingBase);
        addCollisionBoxToList(pos, entityBox, list, lowered ? new AxisAlignedBB(0, 0, 0, 1, 0.7, 1) : FULL_BLOCK_AABB);
    }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (meta(state) == 0 && world.getTileEntity(pos) instanceof TileAlchemyFurnaceAdvanced t && t.heat > 100)
            return (int) ((float) t.heat / t.maxPower * 12.0F);
        return super.getLightValue(state, world, pos);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (world.isRemote || meta(world, new BlockPos(x, y, z)) != 0) return;
        if (world.getTileEntity(new BlockPos(x, y, z)) instanceof TileAlchemyFurnaceAdvanced tile && entity instanceof EntityItem ei && tile.process(ei.getItem())) {
            ItemStack s = ei.getItem();
            s.shrink(1);
            TC4Sounds.atEntity(entity, "bubble", 0.2F, 1.0F + world.rand.nextFloat() * 0.4F);
            if (s.getCount() <= 0) ei.setDead(); else ei.setItem(s);
        }
    }

    /** what a part turns back into: centre = alchemical furnace, 1/2/3/4 = tube-metal device metas 3/1/9/3 (TC4 getItemDropped/damageDropped) */
    @Override
    public Item getItemDropped(int md, Random rand, int fortune) {
        if (md == 0) return Item.getItemFromBlock(ConfigBlocks.blockStoneDevice);
        return md >= 1 && md <= 4 ? Item.getItemFromBlock(ConfigBlocks.blockMetalDevice) : Items_AIR;
    }

    private static final Item Items_AIR = net.minecraft.init.Items.AIR;

    @Override
    public int damageDropped(int md) { return md == 1 || md == 4 ? 3 : md == 3 ? 9 : md == 2 ? 1 : 0; }

    /** put the plain block of this part back (TC4 setBlock(getBlockFromItem(getItemDropped), damageDropped)) */
    public void restore(World world, BlockPos p) {
        IBlockState st = world.getBlockState(p);
        if (st.getBlock() != this) return;
        int m = meta(st);
        Block b = Block.getBlockFromItem(getItemDropped(m, world.rand, 0));
        world.setBlockState(p, b == net.minecraft.init.Blocks.AIR ? net.minecraft.init.Blocks.AIR.getDefaultState() : LegacyMetaBlock.state(b, damageDropped(m)), 3);
    }

    @Override public boolean hasTileEntity(IBlockState state) { return meta(state) <= 1; }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        int m = meta(state);
        return m == 0 ? new TileAlchemyFurnaceAdvanced() : m == 1 ? new TileAlchemyFurnaceAdvancedNozzle() : null;
    }

    @Override public boolean hasComparatorInputOverride(IBlockState state) { return true; }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        if (world.getTileEntity(pos) instanceof TileAlchemyFurnaceAdvancedNozzle n && n.furnace != null) {
            float r = (float) n.furnace.vis / n.furnace.maxVis;
            return MathHelper.floor(r * 14.0F) + (n.furnace.vis > 0 ? 1 : 0);
        }
        return 0;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block bl, int md) {
        if (world.isRemote) return;
        BlockPos pos = new BlockPos(x, y, z);
        if (md != 0) {
            // a frame part: tell the centre to collapse the rest
            for (int a = -1; a <= 1; a++)
                for (int b = -1; b <= 1; b++)
                    for (int c = -1; c <= 1; c++) {
                        BlockPos p = pos.add(a, b, c);
                        if (world.getBlockState(p).getBlock() == this && meta(world, p) == 0 && world.getTileEntity(p) instanceof TileAlchemyFurnaceAdvanced t) {
                            t.destroy = true;
                            return;
                        }
                    }
        } else {
            for (int a = -1; a <= 1; a++)
                for (int b = 0; b <= 1; b++)
                    for (int c = -1; c <= 1; c++) if (a != 0 || b != 0 || c != 0) restore(world, pos.add(a, b, c));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        if (meta(world, new BlockPos(x, y, z)) != 0 || !(world.getTileEntity(new BlockPos(x, y, z)) instanceof TileAlchemyFurnaceAdvanced t) || t.vis <= 0) return;
        world.spawnParticle(EnumParticleTypes.SPELL_MOB, x + rand.nextFloat(), y + 1, z + rand.nextFloat(), 0.6F - rand.nextFloat() * 0.2F, 0.0, 0.6F + rand.nextFloat() * 0.2F);
        if (rand.nextInt(50) == 0)
            world.playSound(x + rand.nextFloat(), y + 0.7, z + rand.nextFloat(), SoundEvents.BLOCK_LAVA_POP, SoundCategory.BLOCKS, 0.1F + rand.nextFloat() * 0.1F, 0.9F + rand.nextFloat() * 0.15F, false);
        int q = rand.nextInt(2), w = rand.nextInt(2);
        world.spawnParticle(EnumParticleTypes.SPELL_MOB, x - 0.6 + rand.nextFloat() * 0.2 + q * 2, y + 2, z - 0.6 + rand.nextFloat() * 0.2 + w * 2, 0.6F - rand.nextFloat() * 0.2F, 0.0, 0.6F + rand.nextFloat() * 0.2F);
    }
}
