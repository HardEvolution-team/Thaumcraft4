package com.electrifiedded.thaumcraft4.items.wands.foci;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.items.wands.WandManager;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.electrifiedded.thaumcraft4.api.IArchitect;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import com.electrifiedded.thaumcraft4.tiles.TileWarded;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/** TC4 ItemFocusWarding: turns solid tile-less blocks into unbreakable warded copies owned by the caster (click one again to restore it). */
public class ItemFocusWarding extends ItemFocusBasic implements IArchitect {
    public IIcon iconOrnament;
    IIcon depthIcon = null;
    private static final AspectList cost = new AspectList().add(Aspect.EARTH, 25).add(Aspect.ORDER, 25).add(Aspect.WATER, 10);
    public static final HashMap<String, Long> delay = new HashMap<>();

    public ItemFocusWarding() { setCreativeTab(TC4Tab.TAB); }

    @Override public String getSortingHelper(ItemStack s) { return "BWA" + super.getSortingHelper(s); }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        depthIcon = ir.registerIcon("thaumcraft4:focus_warding_depth");
        icon = ir.registerIcon("thaumcraft4:focus_warding");
        iconOrnament = ir.registerIcon("thaumcraft4:focus_warding_orn");
    }

    @Override @SideOnly(Side.CLIENT) public IIcon getFocusDepthLayerIcon(ItemStack s) { return depthIcon; }
    @Override @SideOnly(Side.CLIENT) public IIcon getOrnament(ItemStack s) { return iconOrnament; }
    @Override public int getFocusColor(ItemStack s) { return 16771535; }
    @Override public AspectList getVisCost(ItemStack s) { return cost.copy(); }

    private static boolean wardable(World world, BlockPos p) {
        return world.getTileEntity(p) == null && world.isBlockNormalCube(p, true);
    }

    @Override
    public ItemStack onFocusRightClick(ItemStack itemstack, World world, EntityPlayer player, RayTraceResult mop) {
        ItemWandCasting wand = (ItemWandCasting) itemstack.getItem();
        player.swingArm(EnumHand.MAIN_HAND);
        if (world.isRemote || mop == null || mop.typeOfHit != RayTraceResult.Type.BLOCK) return itemstack;
        BlockPos pos = mop.getBlockPos();
        String key = pos.getX() + ":" + pos.getY() + ":" + pos.getZ() + ":" + world.provider.getDimension();
        Long until = delay.get(key);
        if (until != null && until > System.currentTimeMillis()) return itemstack;
        delay.put(key, System.currentTimeMillis() + 500L);
        int owner = player.getName().hashCode();
        TileEntity tt = world.getTileEntity(pos);
        if (tt == null && world.isBlockNormalCube(pos, true)) {
            for (BlockPos c : getBlocks(itemstack, world, pos, mop.sideHit.getIndex(), player)) {
                if (!wand.consumeAllVis(itemstack, player, getVisCost(itemstack), true, false)) break;
                if (wardable(world, c)) {
                    IBlockState bi = world.getBlockState(c);
                    int ll = bi.getLightValue(world, c);
                    world.setBlockState(c, ConfigBlocks.blockWarded.getDefaultState(), 3);
                    if (world.getTileEntity(c) instanceof TileWarded tw) {
                        tw.block = bi;
                        tw.light = (byte) ll;
                        tw.owner = owner;
                        tw.markDirty();
                        world.notifyBlockUpdate(c, bi, world.getBlockState(c), 3);
                        MsgBlockSparkle.send(world, c, 16556032);
                    }
                }
            }
            TC4Sounds.atEntityPos(world, pos, "zap", 0.25F, 1.0F);
        } else if (tt instanceof TileWarded tw && tw.owner == owner) {
            for (BlockPos c : getBlocks(itemstack, world, pos, mop.sideHit.getIndex(), player)) {
                if (world.getTileEntity(c) instanceof TileWarded tw2 && tw2.owner == owner) {
                    world.setBlockState(c, tw2.block, 3);
                    MsgBlockSparkle.send(world, c, 16556032);
                }
            }
            TC4Sounds.atEntityPos(world, pos, "zap", 0.25F, 1.0F);
        }
        return itemstack;
    }

    @Override
    public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack s, int rank) {
        switch (rank) {
            case 1: return new FocusUpgradeType[]{FocusUpgradeType.frugal};
            case 2: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.architect};
            case 3: case 4: case 5: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.enlarge};
            default: return null;
        }
    }

    @Override
    public boolean canApplyUpgrade(ItemStack f, EntityPlayer player, FocusUpgradeType type, int rank) {
        return !type.equals(FocusUpgradeType.enlarge) || isUpgradedWith(f, FocusUpgradeType.architect);
    }

    @Override public int getMaxAreaSize(ItemStack f) { return 3 + getUpgradeLevel(f, FocusUpgradeType.enlarge); }

    private ArrayList<BlockPos> getBlocks(ItemStack stack, World world, BlockPos pos, int side, EntityPlayer player) {
        return getArchitectBlocks(stack, world, pos.getX(), pos.getY(), pos.getZ(), side, player);
    }

    @Override
    public ArrayList<BlockPos> getArchitectBlocks(ItemStack stack, World world, int x, int y, int z, int side, EntityPlayer player) {
        ItemWandCasting wand = (ItemWandCasting) stack.getItem();
        ArrayList<BlockPos> out = new ArrayList<>();
        BlockPos origin = new BlockPos(x, y, z);
        TileEntity tt = world.getTileEntity(origin);
        boolean tiles = tt instanceof TileWarded;
        int sizeX = 0, sizeY = 0, sizeZ = 0;
        if (isUpgradedWith(wand.getFocusItem(stack), FocusUpgradeType.architect)) {
            sizeX = com.electrifiedded.thaumcraft4.items.wands.WandManager.getAreaX(stack);
            sizeY = com.electrifiedded.thaumcraft4.items.wands.WandManager.getAreaY(stack);
            sizeZ = com.electrifiedded.thaumcraft4.items.wands.WandManager.getAreaZ(stack);
        }
        Set<BlockPos> checked = new HashSet<>();
        if (side != 2 && side != 3) check(world, x, y, z, origin, side, sizeX, sizeY, sizeZ, out, player, tiles, checked);
        else check(world, x, y, z, origin, side, sizeZ, sizeY, sizeX, out, player, tiles, checked);
        return out;
    }

    private void check(World world, int x, int y, int z, BlockPos pos, int side, int sizeX, int sizeY, int sizeZ,
                       ArrayList<BlockPos> list, EntityPlayer player, boolean tiles, Set<BlockPos> checked) {
        if (!checked.add(pos)) return;
        switch (side) {
            case 0: case 1:
                if (Math.abs(pos.getX() - x) > sizeX || Math.abs(pos.getZ() - z) > sizeZ || Math.abs(pos.getY() - y) > sizeY) return;
                break;
            case 2: case 3:
                if (Math.abs(pos.getX() - x) > sizeX || Math.abs(pos.getY() - y) > sizeZ || Math.abs(pos.getZ() - z) > sizeY) return;
                break;
            default:
                if (Math.abs(pos.getY() - y) > sizeX || Math.abs(pos.getZ() - z) > sizeZ || Math.abs(pos.getX() - x) > sizeY) return;
        }
        TileEntity tt = world.getTileEntity(pos);
        boolean solid = world.isBlockNormalCube(pos, true);
        if (tiles ? !(tt instanceof TileWarded) : !(tt == null && solid)) return;
        if (tiles && ((TileWarded) tt).owner != player.getName().hashCode()) return;
        if (world.isAirBlock(pos)) return;
        list.add(pos);
        for (EnumFacing dir : EnumFacing.values()) check(world, x, y, z, pos.offset(dir), side, sizeX, sizeY, sizeZ, list, player, tiles, checked);
    }

    @Override
    public boolean showAxis(ItemStack stack, World world, EntityPlayer player, int side, EnumAxis axis) {
        int dim = com.electrifiedded.thaumcraft4.items.wands.WandManager.getAreaDim(stack);
        if (dim == 0) return true;
        switch (side) {
            case 0: case 1: return axis == EnumAxis.X && dim == 1 || axis == EnumAxis.Z && dim == 2 || axis == EnumAxis.Y && dim == 3;
            case 2: case 3: return axis == EnumAxis.Y && dim == 1 || axis == EnumAxis.X && dim == 2 || axis == EnumAxis.Z && dim == 3;
            default: return axis == EnumAxis.Y && dim == 1 || axis == EnumAxis.Z && dim == 2 || axis == EnumAxis.X && dim == 3;
        }
    }
}
