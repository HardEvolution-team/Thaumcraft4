package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.research.IScanEventHandler;
import com.electrifiedded.thaumcraft4.api.research.ScanResult;
import com.electrifiedded.thaumcraft4.network.MsgScannedToServer;
import com.electrifiedded.thaumcraft4.network.TC4Network;
import com.electrifiedded.thaumcraft4.research.ScanManager;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.List;
import java.util.function.BiFunction;

/** TC4 ItemThaumometer: hold right click on an entity, block or node for 20 ticks to scan it (client predicts, server completes). */
public class ItemThaumometer extends Item {
    /** TC4 proxy.blockRunes FX (stage 14.3): (world, x, y, z, r, g, b, duration, gravity) */
    public interface RunesFx { void runes(World w, double x, double y, double z, float r, float g, float b, int dur, float grav); }
    public static RunesFx runesFx = (w, x, y, z, r, g, b, d, gr) -> { };
    /** INode id of the tile at a position, or null (TileNode, stage 4.3) */
    public static BiFunction<World, BlockPos, String> nodeId = (w, p) -> null;

    /** the client's own player (set by ClientInit; keeps client classes out of this common class) */
    public static java.util.function.Predicate<EntityPlayer> isLocalPlayer = p -> false;

    private ScanResult startScan = null;

    public ItemThaumometer() {
        setMaxStackSize(1);
        setNoRepair();
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.UNCOMMON;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 25;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.NONE;
    }

    // ---- targeting (TC4 EntityUtils) ----

    /** TC4 EntityUtils.getPointedEntity(world, player, minRange, range, padding, nonCollide) */
    public static Entity getPointedEntity(World world, Entity player, double minrange, double range, float padding, boolean nonCollide) {
        Entity pointed = null;
        Vec3d eye = new Vec3d(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3d look = player.getLookVec();
        Vec3d end = eye.add(look.x * range, look.y * range, look.z * range);
        List<Entity> list = world.getEntitiesWithinAABBExcludingEntity(player,
                player.getEntityBoundingBox().expand(look.x * range, look.y * range, look.z * range).grow(padding));
        double d2 = 0.0;
        for (Entity entity : list) {
            if (entity.getDistance(player) < minrange || !(entity.canBeCollidedWith() || nonCollide)) continue;
            if (world.rayTraceBlocks(eye, new Vec3d(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ), false, true, false) != null) continue;
            float f2 = Math.max(0.8F, entity.getCollisionBorderSize());
            AxisAlignedBB bb = entity.getEntityBoundingBox().grow(f2);
            RayTraceResult hit = bb.calculateIntercept(eye, end);
            if (bb.contains(eye)) {
                pointed = entity;
                d2 = 0.0;
            } else if (hit != null) {
                double d3 = eye.distanceTo(hit.hitVec);
                if (d3 < d2 || d2 == 0.0) {
                    pointed = entity;
                    d2 = d3;
                }
            }
        }
        return pointed;
    }

    /** TC4 EntityUtils.getMovingObjectPositionFromPlayer (block reach, liquids when {@code liquids}). */
    public static RayTraceResult rayTraceFromPlayer(World world, EntityPlayer p, boolean liquids) {
        Vec3d eye = new Vec3d(p.posX, p.posY + p.getEyeHeight(), p.posZ);
        double reach = p instanceof EntityPlayerMP mp ? mp.interactionManager.getBlockReachDistance() : 5.0;
        Vec3d look = p.getLookVec();
        return world.rayTraceBlocks(eye, eye.add(look.x * reach, look.y * reach, look.z * reach), liquids, !liquids, false);
    }

    /** What the Thaumometer points at (no validity check), like ItemThaumometerRenderer.doScan. */
    public static ScanResult target(ItemStack stack, World world, EntityPlayer p) {
        Entity pointed = getPointedEntity(world, p, 0.5, 10.0, 0.0F, true);
        if (pointed != null) return new ScanResult((byte) 2, 0, 0, pointed, "");
        RayTraceResult mop = rayTraceFromPlayer(world, p, true);
        if (mop != null && mop.typeOfHit == RayTraceResult.Type.BLOCK) {
            BlockPos pos = mop.getBlockPos();
            String node = nodeId.apply(world, pos);
            if (node != null) {
                IBlockState ns = world.getBlockState(pos);
                Item ni = Item.getItemFromBlock(ns.getBlock());
                return new ScanResult((byte) 3, ni != net.minecraft.init.Items.AIR ? Item.getIdFromItem(ni) : 0, LegacyMetaBlock.meta(ns), null, "NODE" + node);
            }
            IBlockState state = world.getBlockState(pos);
            if (!state.getBlock().isAir(state, world, pos)) {
                ItemStack is = ItemStack.EMPTY;
                try {
                    is = state.getBlock().getPickBlock(state, mop, world, pos, p);
                } catch (Exception ignored) {
                }
                if (is.isEmpty()) {
                    Item item = Item.getItemFromBlock(state.getBlock());
                    if (item != net.minecraft.init.Items.AIR) is = new ItemStack(item, 1, LegacyMetaBlock.meta(state));
                }
                return is.isEmpty() ? null : new ScanResult((byte) 1, Item.getIdFromItem(is.getItem()), is.getMetadata(), null, "");
            }
        }
        for (IScanEventHandler seh : ThaumcraftApi.scanEventhandlers) {
            ScanResult scan = seh.scanPhenomena(stack, world, p);
            if (scan != null) return scan;
        }
        return null;
    }

    private ScanResult doScan(ItemStack stack, World world, EntityPlayer p) {
        ScanResult sr = target(stack, world, p);
        if (sr == null || !ScanManager.isValidScanTarget(p, sr, "@")) return null;
        float r = 0.3F + world.rand.nextFloat() * 0.7F, b = 0.3F + world.rand.nextFloat() * 0.7F;
        if (sr.type == 2) {
            Entity e = sr.entity;
            runesFx.runes(world, e.posX - 0.5, e.posY + e.getEyeHeight() / 2.0F, e.posZ - 0.5, r, 0.0F, b, (int) (e.height * 15.0F), 0.03F);
        } else {
            RayTraceResult mop = rayTraceFromPlayer(world, p, true);
            if (mop != null && mop.typeOfHit == RayTraceResult.Type.BLOCK) {
                BlockPos bp = mop.getBlockPos();
                runesFx.runes(world, bp.getX(), bp.getY() + 0.25, bp.getZ(), r, 0.0F, b, 15, 0.03F);
            }
        }
        return sr;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer p, EnumHand hand) {
        ItemStack stack = p.getHeldItem(hand);
        if (world.isRemote) {
            ScanResult scan = doScan(stack, world, p);
            if (scan != null) startScan = scan;
        }
        p.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityLivingBase living, int count) {
        if (!(living instanceof EntityPlayer p) || !p.world.isRemote || !isLocalPlayer.test(p)) return;
        ScanResult scan = doScan(stack, p.world, p);
        if (scan != null && scan.equals(startScan)) {
            if (count <= 5) {
                startScan = null;
                p.stopActiveHand();
                if (ScanManager.completeScan(p, scan, "@")) TC4Network.CHANNEL.sendToServer(new MsgScannedToServer(scan));
            }
            if (count % 2 == 0) {
                SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", "cameraticks"));
                if (s != null) p.world.playSound(p.posX, p.posY, p.posZ, s, SoundCategory.PLAYERS, 0.2F, 0.45F + p.world.rand.nextFloat() * 0.1F, false);
            }
        } else {
            startScan = null;
        }
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityLivingBase living, int timeLeft) {
        super.onPlayerStoppedUsing(stack, world, living, timeLeft);
        startScan = null;
    }
}
