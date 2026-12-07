package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.tiles.TileOwned;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Random;

/**
 * TC4 BlockArcaneDoor: an iron door that only opens for its owner / the access list (and next to a warded arcane-wood block of the same owner).
 * Built on the vanilla 1.12 door (two halves, hinge, open state); both halves carry a {@link TileOwned}.
 */
public class BlockArcaneDoor extends BlockDoor {
    public BlockArcaneDoor() {
        super(Material.IRON);
        setSoundType(SoundType.METAL);
        disableStats();
        setResistance(999.0F);
        setHardness(TC4Config.wardedStone ? -1.0F : 15.0F);
    }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new TileOwned(); }

    private static TileOwned owned(IBlockAccess w, BlockPos p) {
        return w.getTileEntity(p) instanceof TileOwned t ? t : null;
    }

    private static boolean allowed(TileOwned t, EntityPlayer p) {
        String n = p.getName();
        return n.equals(t.owner) || t.accessList.contains("0" + n) || t.accessList.contains("1" + n);
    }

    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer p, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        if (w.isRemote) return true;
        TileOwned t = owned(w, pos);
        if (t == null) return true;
        if (!allowed(t, p)) {
            p.sendStatusMessage(new TextComponentString("The door refuses to budge."), false);
            TC4Sounds.atEntityPos(w, pos, "doorfail", 0.66F, 1.0F);
            return true;
        }
        BlockPos lower = state.getValue(HALF) == EnumDoorHalf.LOWER ? pos : pos.down();
        IBlockState ls = w.getBlockState(lower);
        if (ls.getBlock() != this) return true;
        toggleDoor(w, lower, !ls.getValue(OPEN));
        return true;
    }

    /** neighbour changed: keep the two halves together; a warded arcane-wood block of the same owner next to the door opens (meta 3) / closes (meta 2) it */
    @Override
    public void neighborChanged(IBlockState state, World w, BlockPos pos, Block blockIn, BlockPos fromPos) {
        boolean lowerHalf = state.getValue(HALF) == EnumDoorHalf.LOWER;
        if (ConfigBlocks.blockWoodenDevice != null && blockIn == ConfigBlocks.blockWoodenDevice) {
            ArrayList<String> users = new ArrayList<>();
            TileOwned t = owned(w, pos);
            if (t != null) {
                users.add(t.owner);
                for (String u : t.accessList) users.add(u.substring(1));
            }
            int open = 0;
            outer:
            for (EnumFacing dir : EnumFacing.HORIZONTALS) {
                BlockPos np = pos.offset(dir);
                if (w.getBlockState(np).getBlock() != ConfigBlocks.blockWoodenDevice) continue;
                int md = LegacyMetaBlock.meta(w, np);
                if (md != 2 && md != 3) continue;
                TileOwned to = owned(w, np);
                if (to == null) continue;
                for (String u : users) {
                    if (to.owner.equals(u) || to.accessList.contains(u)) {
                        open = md == 3 ? 1 : -1;
                        if (md == 3) break outer;
                        break;
                    }
                }
            }
            if (open != 0) {
                BlockPos lower = lowerHalf ? pos : pos.down();
                IBlockState ls = w.getBlockState(lower);
                if (ls.getBlock() == this && ls.getValue(OPEN) != (open == 1)) {
                    w.setBlockState(lower, ls.withProperty(OPEN, open == 1), 10);
                    w.markBlockRangeForRenderUpdate(lower, pos);
                    w.playEvent(null, 1003, pos, 0);
                }
            }
        } else if (lowerHalf) {
            if (w.getBlockState(pos.up()).getBlock() != this) {
                w.setBlockToAir(pos);
                if (!w.isRemote) dropBlockAsItem(w, pos, state, 0);
            }
        } else if (w.getBlockState(pos.down()).getBlock() != this) {
            w.setBlockToAir(pos);
        }
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return TC4Config.wardedStone || state.getValue(HALF) == EnumDoorHalf.UPPER ? Items.AIR : ConfigItems.itemArcaneDoor;
    }

    @Override
    public ItemStack getItem(World w, BlockPos pos, IBlockState state) {
        return new ItemStack(ConfigItems.itemArcaneDoor);
    }

    @Override public boolean canHarvestBlock(IBlockAccess world, BlockPos pos, EntityPlayer player) { return true; }
    @Override public boolean canEntityDestroy(IBlockState state, IBlockAccess world, BlockPos pos, Entity entity) { return false; }
    @Override public void onBlockExploded(World world, BlockPos pos, Explosion explosion) {}
}
