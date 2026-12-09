package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlockLeaves;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** TC4 blockMagicalLeaves: bit 1 = 0 greatwood (biome foliage), 1 silverwood (light 7, fixed colour, sparkles). */
public class BlockMagicalLeaves extends LegacyBlockLeaves {
    public static final String[] leafType = {"greatwood", "silverwood"};
    @SideOnly(Side.CLIENT)
    public IIcon[] icon;

    public BlockMagicalLeaves() {
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    protected int typeMask() {
        return 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = new IIcon[4];
        icon[0] = ir.registerIcon("thaumcraft4:greatwoodleaves");
        icon[1] = ir.registerIcon("thaumcraft4:greatwoodleaveslow");
        icon[2] = ir.registerIcon("thaumcraft4:silverwoodleaves");
        icon[3] = ir.registerIcon("thaumcraft4:silverwoodleaveslow");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        int idx = fancy() ? 0 : 1;
        return (meta & 1) == 1 ? icon[idx + 2] : icon[idx];
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 1));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBlockColor() {
        return ColorizerFoliage.getFoliageColor(0.5, 1.0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderColor(int meta) {
        return (meta & 1) == 0 ? ColorizerFoliage.getFoliageColorBasic() : 8952234;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        if ((meta(world, new BlockPos(x, y, z)) & 1) == 1) return 8952234;
        int r = 0, g = 0, b = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dz = -1; dz <= 1; dz++)
            for (int dx = -1; dx <= 1; dx++) {
                p.setPos(x + dx, y, z + dz);
                int c = world.getBiome(p).getFoliageColorAtPos(p);
                r += (c & 0xFF0000) >> 16;
                g += (c & 0xFF00) >> 8;
                b += c & 0xFF;
            }
        return (r / 9 & 0xFF) << 16 | (g / 9 & 0xFF) << 8 | b / 9 & 0xFF;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return (meta(world, new BlockPos(x, y, z)) & 1) == 1 ? 7 : 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        super.randomDisplayTick(world, x, y, z, rand);
        int md = meta(world, new net.minecraft.util.math.BlockPos(x, y, z));
        if ((md & 1) == 1 && rand.nextInt(500) == 0)
            com.electrifiedded.thaumcraft4.client.fx.TC4Particles.sparkle(world, x + 0.5F + world.rand.nextFloat() - world.rand.nextFloat(), y + 0.5F + world.rand.nextFloat() - world.rand.nextFloat(),
                    z + 0.5F + world.rand.nextFloat() - world.rand.nextFloat(), 2.0F, 7, 0.0F);
    }

    /** TC4: only decaying natural leaves drop a sapling (greatwood 1/200, silverwood 1/250); nothing else. */
    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> ret = new ArrayList<>();
        if ((meta & 8) != 0 && (meta & 4) == 0) {
            if ((meta & 1) == 0 && world.rand.nextInt(200) == 0) ret.add(new ItemStack(ConfigBlocks.blockCustomPlant, 1, 0));
            else if ((meta & 1) == 1 && world.rand.nextInt(250) == 0) ret.add(new ItemStack(ConfigBlocks.blockCustomPlant, 1, 1));
        }
        return ret;
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
        return new ItemStack(this, 1, meta(state) & 1);
    }
}
