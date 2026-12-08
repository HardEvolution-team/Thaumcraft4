package com.electrifiedded.thaumcraft4.events;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;

/** TC4 ServerTickEventsFML block swapper (Focus of Equal Trade): one swap per world tick, spreading to exposed same blocks while lifespan lasts. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class BlockSwapEvents {
    private BlockSwapEvents() {}

    static final Map<Integer, LinkedBlockingQueue<VirtualSwapper>> swapList = new HashMap<>();

    static final class VirtualSwapper {
        final int life, slot;
        final BlockPos pos;
        final IBlockState source;
        final ItemStack target;
        final EntityPlayer player;

        VirtualSwapper(BlockPos pos, IBlockState source, ItemStack target, int life, EntityPlayer player, int slot) {
            this.pos = pos; this.source = source; this.target = target; this.life = life; this.player = player; this.slot = slot;
        }
    }

    public static boolean isBlockExposed(World world, BlockPos pos) {
        for (EnumFacing d : EnumFacing.values()) if (!world.getBlockState(pos.offset(d)).isOpaqueCube()) return true;
        return false;
    }

    public static void addSwapper(World world, BlockPos pos, IBlockState bs, ItemStack target, int life, EntityPlayer player, int wandSlot) {
        if (bs.getBlock() != Blocks.AIR && bs.getBlockHardness(world, pos) >= 0.0F && !sameBlock(target, bs)) {
            swapList.computeIfAbsent(world.provider.getDimension(), k -> new LinkedBlockingQueue<>()).offer(new VirtualSwapper(pos, bs, target, life, player, wandSlot));
            TC4Sounds.atEntity(player, "wand", 0.25F, 1.0F);
        }
    }

    @SuppressWarnings("deprecation")
    private static boolean sameBlock(ItemStack target, IBlockState bs) {
        Block tb = Block.getBlockFromItem(target.getItem());
        return tb == bs.getBlock() && tb.getMetaFromState(bs) == target.getMetadata();
    }

    @SuppressWarnings("deprecation")
    @SubscribeEvent
    public static void worldTick(TickEvent.WorldTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.world.isRemote) return;
        World world = e.world;
        LinkedBlockingQueue<VirtualSwapper> queue = swapList.get(world.provider.getDimension());
        if (queue == null) return;
        boolean did = false;
        while (!did) {
            VirtualSwapper vs = queue.poll();
            if (vs == null) return;
            IBlockState cur = world.getBlockState(vs.pos);
            ItemStack wandStack = vs.player.inventory.getStackInSlot(vs.slot);
            if (wandStack.isEmpty() || !(wandStack.getItem() instanceof ItemWandCasting wand)) continue;
            ItemStack focusStack = wand.getFocusItem(wandStack);
            ItemFocusBasic focus = wand.getFocus(wandStack);
            if (focus == null || !world.isBlockModifiable(vs.player, vs.pos) || sameBlock(vs.target, cur)
                    || net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(vs.player, EnumHand.MAIN_HAND, vs.pos, EnumFacing.UP, net.minecraft.util.math.Vec3d.ZERO))
                    || !wand.consumeAllVis(wandStack, vs.player, focus.getVisCost(focusStack), false, false)) continue;
            int slot = -1;
            if (vs.player.capabilities.isCreativeMode) slot = 1;
            else for (int i = 0; i < vs.player.inventory.getSizeInventory(); i++) {
                ItemStack s = vs.player.inventory.getStackInSlot(i);
                if (!s.isEmpty() && s.isItemEqual(vs.target)) { slot = i; break; }
            }
            if (vs.source != cur || slot < 0) continue;
            did = true;
            if (!vs.player.capabilities.isCreativeMode) {
                int fortune = wand.getFocusTreasure(wandStack);
                boolean silk = focus.isUpgradedWith(focusStack, FocusUpgradeType.silktouch);
                vs.player.inventory.decrStackSize(slot, 1);
                NonNullList<ItemStack> drops = NonNullList.create();
                Block b = cur.getBlock();
                if (silk && b.canSilkHarvest(world, vs.pos, cur, vs.player)) {
                    ItemStack pick = b.getPickBlock(cur, null, world, vs.pos, vs.player);
                    if (!pick.isEmpty()) drops.add(pick);
                } else b.getDrops(drops, world, vs.pos, cur, fortune);
                for (ItemStack is : drops)
                    if (!vs.player.inventory.addItemStackToInventory(is))
                        world.spawnEntity(new EntityItem(world, vs.pos.getX() + 0.5, vs.pos.getY() + 0.5, vs.pos.getZ() + 0.5, is));
                wand.consumeAllVis(wandStack, vs.player, focus.getVisCost(focusStack), true, false);
            }
            Block tb = Block.getBlockFromItem(vs.target.getItem());
            world.playEvent(2001, vs.pos, Block.getStateId(cur));
            world.setBlockState(vs.pos, tb.getStateFromMeta(vs.target.getMetadata()), 3);
            tb.onBlockPlacedBy(world, vs.pos, world.getBlockState(vs.pos), vs.player, vs.target);
            MsgBlockSparkle.send(world, vs.pos, 12632319);
            if (vs.life > 0) {
                for (int xx = -1; xx <= 1; xx++) for (int yy = -1; yy <= 1; yy++) for (int zz = -1; zz <= 1; zz++) {
                    BlockPos n = vs.pos.add(xx, yy, zz);
                    if ((xx != 0 || yy != 0 || zz != 0) && world.getBlockState(n) == vs.source && isBlockExposed(world, n))
                        queue.offer(new VirtualSwapper(n, vs.source, vs.target, vs.life - 1, vs.player, vs.slot));
                }
            }
        }
    }
}
