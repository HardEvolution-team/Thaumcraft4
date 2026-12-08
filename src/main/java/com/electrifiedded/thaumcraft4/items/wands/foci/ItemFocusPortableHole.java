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
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;

/** TC4 ItemFocusPortableHole: tunnels through a line of blocks (3x3 per cell) for a while. */
public class ItemFocusPortableHole extends ItemFocusBasic {
    IIcon depthIcon = null;
    private static final AspectList cost = new AspectList().add(Aspect.ENTROPY, 10).add(Aspect.AIR, 10);

    public ItemFocusPortableHole() { setCreativeTab(TC4Tab.TAB); }

    @Override public String getSortingHelper(ItemStack s) { return "BPH" + super.getSortingHelper(s); }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        depthIcon = ir.registerIcon("thaumcraft4:focus_portablehole_depth");
        icon = ir.registerIcon("thaumcraft4:focus_portablehole");
    }

    @Override @SideOnly(Side.CLIENT) public IIcon getFocusDepthLayerIcon(ItemStack s) { return depthIcon; }
    @Override public int getFocusColor(ItemStack s) { return 594985; }
    @Override public AspectList getVisCost(ItemStack s) { return cost.copy(); }

    private static boolean blocked(World world, BlockPos pos, IBlockState bi) {
        if (!world.isBlockLoaded(pos)) return true;
        return TC4Config.portableHoleBlacklist.contains(String.valueOf(bi.getBlock().getRegistryName())) || bi.getBlock() == Blocks.BEDROCK
                || bi.getBlock() == ConfigBlocks.blockHole || bi.getBlock().isAir(bi, world, pos) || bi.getBlockHardness(world, pos) == -1.0F;
    }

    public static boolean createHole(World world, BlockPos pos, int side, byte count, int max) {
        IBlockState bi = world.getBlockState(pos);
        if (world.getTileEntity(pos) == null && !blocked(world, pos, bi) && !bi.getBlock().isReplaceable(world, pos)) {
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
            if (world.setBlockState(pos, ConfigBlocks.blockHole.getDefaultState(), 3)
                    && world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileHole th) {
                th.oldstate = bi;
                th.countdownmax = (short) max;
                th.count = count;
                th.direction = (byte) side;
                th.markDirty();
            }
            world.notifyBlockUpdate(pos, bi, world.getBlockState(pos), 3);
            if (!world.isRemote) MsgBlockSparkle.send(world, pos, 4194368);
            return true;
        }
        return false;
    }

    @Override
    public ItemStack onFocusRightClick(ItemStack itemstack, World world, EntityPlayer player, RayTraceResult mop) {
        ItemWandCasting wand = (ItemWandCasting) itemstack.getItem();
        if (mop != null && mop.typeOfHit == RayTraceResult.Type.BLOCK) {
            BlockPos start = mop.getBlockPos();
            if (world.provider.getDimension() == TC4Config.dimensionOuterId) {
                if (!world.isRemote) TC4Sounds.atEntityPos(world, start, "wandfail", 1.0F, 1.0F);
                player.swingArm(EnumHand.MAIN_HAND);
                return itemstack;
            }
            int maxdis = 33 + wand.getFocusEnlarge(itemstack) * 8;
            EnumFacing step = mop.sideHit.getOpposite();
            BlockPos p = start;
            int distance;
            for (distance = 0; distance < maxdis; distance++) {
                if (blocked(world, p, world.getBlockState(p))) break;
                p = p.offset(step);
            }
            AspectList c = getVisCost(itemstack);
            for (Aspect a : c.getAspects()) c.merge(a, c.getAmount(a) * distance);
            if (wand.consumeAllVis(itemstack, player, c, true, false)) {
                int di = getUpgradeLevel(wand.getFocusItem(itemstack), FocusUpgradeType.extend);
                createHole(world, start, mop.sideHit.getIndex(), (byte) (distance + 1), (short) (120 + 60 * di));
            }
            player.swingArm(EnumHand.MAIN_HAND);
            if (!world.isRemote) world.playSound(null, start, net.minecraft.init.SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        return itemstack;
    }

    @Override
    public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack s, int rank) {
        return rank < 1 || rank > 5 ? null : new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.enlarge, FocusUpgradeType.extend};
    }
}
