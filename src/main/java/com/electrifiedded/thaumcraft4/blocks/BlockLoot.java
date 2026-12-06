package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.block.ArchaicRenderPart;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.world.TC4Loot;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

/**
 * TC4 BlockLoot: blockLootUrn (renderType 1) / blockLootCrate (2), meta 0 common, 1 uncommon, 2 rare; breaks into
 * 1 + meta + 0..2 loot rolls. The ISBRH renderers (BlockLootUrnRenderer / BlockLootCrateRenderer) are baked parts.
 */
public class BlockLoot extends LegacyBlock {
    private static final float W1 = 1 / 16F, W2 = 2 / 16F, W3 = 3 / 16F, W4 = 4 / 16F, W12 = 12 / 16F, W13 = 13 / 16F,
            W14 = 14 / 16F, W15 = 15 / 16F;
    private final String iconPre;
    private final int renderType;
    @SideOnly(Side.CLIENT)
    public IIcon[] icon;

    public BlockLoot(Material mat, String ip, int rt) {
        super(mat);
        setHardness(0.15F);
        setResistance(0.0F);
        iconPre = ip;
        renderType = rt;
        setCreativeTab(TC4Tab.TAB);
        if (rt == 1) setBlockBounds(W2, W1, W2, W14, W13, W14);
        else setBlockBounds(W1, 0.0F, W1, W15, W14, W15);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = new IIcon[4];
        icon[0] = ir.registerIcon("thaumcraft4:" + iconPre + "_top");
        for (int i = 0; i < 3; i++) icon[i + 1] = ir.registerIcon("thaumcraft4:" + iconPre + "_side_" + i);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side <= 1 ? icon[0] : icon[Math.min(meta, 2) + 1];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public List<ArchaicRenderPart> getArchaicRenderParts(int key) {
        int meta = key & 3;
        IIcon[] faces = new IIcon[6];
        for (int s = 0; s < 6; s++) faces[s] = getIcon(s, meta);
        List<ArchaicRenderPart> parts = new ArrayList<>();
        if (renderType == 1) {
            parts.add(ArchaicRenderPart.box(new AxisAlignedBB(W3, 0, W3, W13, W1, W13), faces));
            parts.add(ArchaicRenderPart.box(new AxisAlignedBB(W2, W1, W2, W14, W13, W14), faces));
            parts.add(ArchaicRenderPart.box(new AxisAlignedBB(W4, W13, W4, W12, 1, W12), faces));
        } else {
            parts.add(ArchaicRenderPart.box(new AxisAlignedBB(W1, 0, W1, W15, W14, W15), faces));
        }
        return parts;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int i = 0; i < 3; i++) list.add(new ItemStack(item, 1, i));
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int md, int fortune) {
        ArrayList<ItemStack> ret = new ArrayList<>();
        int q = 1 + md + world.rand.nextInt(3);
        for (int a = 0; a < q; a++) {
            ItemStack is = TC4Loot.generateLoot(md, world.rand);
            if (!is.isEmpty()) ret.add(is.copy());
        }
        return ret;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return false;
    }

    /** TC4 setBlockBounds(0..1) after rendering: the collision box stays a full block. */
    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return new AxisAlignedBB(x, y, z, x + 1, y + 1, z + 1);
    }

    @Override
    public SoundType getSoundType(IBlockState state, World world, BlockPos pos, net.minecraft.entity.Entity entity) {
        if (renderType == 1) {
            net.minecraft.util.SoundEvent s = net.minecraftforge.fml.common.registry.ForgeRegistries.SOUND_EVENTS.getValue(
                    new net.minecraft.util.ResourceLocation("thaumcraft4", "urnbreak"));
            if (s != null) return new SoundType(1.0F, 0.7F, s, SoundType.STONE.getStepSound(), SoundType.STONE.getPlaceSound(),
                    SoundType.STONE.getHitSound(), SoundType.STONE.getFallSound());
        }
        return super.getSoundType(state, world, pos, entity);
    }
}
