package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.block.ArchaicRenderPart;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TC4 blockCustomOre: 0 Cinnabar, 1..6 Infused Stone (air/fire/water/earth/order/entropy), 7 Amber.
 * The TC4 ISBRH (stone + tinted infused overlay) is a two-box baked model here (see getArchaicRenderParts).
 */
public class BlockCustomOre extends LegacyBlock {
    @SideOnly(Side.CLIENT)
    public IIcon[] icon;
    private final Random rand = new Random();

    public BlockCustomOre() {
        super(Material.ROCK);
        setResistance(5.0F);
        setHardness(1.5F);
        setStepSound(SoundType.STONE);
        setCreativeTab(TC4Tab.TAB);
        setTickRandomly(true);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = new IIcon[5];
        icon[0] = ir.registerIcon("thaumcraft4:cinnibar");
        icon[1] = ir.registerIcon("thaumcraft4:infusedorestone");
        icon[2] = ir.registerIcon("thaumcraft4:infusedore");
        icon[3] = ir.registerIcon("thaumcraft4:amberore");
        icon[4] = ir.registerIcon("thaumcraft4:frostshard");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta == 0) return icon[0];
        if (meta == 7) return icon[3];
        return meta == 15 ? icon[4] : icon[1];
    }

    /** TC4 BlockCustomOreRenderer: infused metas = stone + overlay tinted with BlockCustomOreItem.colors[meta]. */
    @Override
    @SideOnly(Side.CLIENT)
    public List<ArchaicRenderPart> getArchaicRenderParts(int key) {
        if (key <= 0 || key >= 7) return null;
        List<ArchaicRenderPart> parts = new ArrayList<>();
        parts.add(ArchaicRenderPart.box(0, 0, 0, 1, 1, 1, icon[1]));
        parts.add(ArchaicRenderPart.box(0, 0, 0, 1, 1, 1, icon[2]).color(BlockCustomOreItem.colors[key]));
        return parts;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public net.minecraft.util.BlockRenderLayer getRenderLayer() {
        return net.minecraft.util.BlockRenderLayer.CUTOUT_MIPPED;
    }

    @Override
    public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        return true;
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int m = 0; m <= 7; m++) list.add(new ItemStack(item, 1, m));
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int md, int fortune) {
        ArrayList<ItemStack> ret = new ArrayList<>();
        Random r = world != null ? world.rand : rand;
        if (md == 0) {
            ret.add(new ItemStack(ConfigBlocks.blockCustomOre, 1, 0));
        } else if (md == 7) {
            ret.add(new ItemStack(ConfigItems.itemResource, 1 + r.nextInt(fortune + 1), 6));
        } else {
            int q = 1 + r.nextInt(2 + fortune);
            for (int a = 0; a < q; a++) ret.add(new ItemStack(ConfigItems.itemShard, 1, md - 1));
        }
        return ret;
    }

    @Override
    public int getExpDrop(IBlockAccess world, int md, int fortune) {
        if (md != 0 && md != 7) return MathHelper.getInt(rand, 0, 3);
        return md == 7 ? MathHelper.getInt(rand, 1, 4) : 0;
    }

    @Override
    public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return true;
    }
}
