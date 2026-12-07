package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.blocks.BlockArcaneDoor;
import com.electrifiedded.thaumcraft4.tiles.TileOwned;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemDoor;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemArcaneDoor: places a {@link BlockArcaneDoor} owned by the placing player. */
public class ItemArcaneDoor extends ItemDoor {
    @SideOnly(Side.CLIENT)
    public IIcon icon;

    public ItemArcaneDoor(BlockArcaneDoor door) {
        super(door);
        setMaxStackSize(1);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:arcanedoor");
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return icon;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        BlockPos at = world.getBlockState(pos).getBlock().isReplaceable(world, pos) ? pos : pos.offset(facing);
        EnumActionResult r = super.onItemUse(player, world, pos, hand, facing, hx, hy, hz);
        if (r == EnumActionResult.SUCCESS && !world.isRemote) {
            for (BlockPos p : new BlockPos[]{at, at.up()})
                if (world.getTileEntity(p) instanceof TileOwned t) { t.owner = player.getName(); t.markDirty(); }
        }
        return r;
    }
}
