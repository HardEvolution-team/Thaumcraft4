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
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraft.world.GameType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/** TC4 ItemFocusExcavation: channelled mining beam (server counters; client beam FX -> 14.3). */
public class ItemFocusExcavation extends ItemFocusBasic {
    private static final AspectList cost = new AspectList().add(Aspect.EARTH, 15);
    private static AspectList costDowse = null;
    private static AspectList costSilk = null;
    static final HashMap<String, Long> soundDelay = new HashMap<>();
    static final HashMap<String, Float> breakcount = new HashMap<>();
    static final HashMap<String, BlockPos> last = new HashMap<>();
    public static FocusUpgradeType dowsing = new FocusUpgradeType(20, new ResourceLocation("thaumcraft4", "textures/foci/dowsing.png"),
            "focus.upgrade.dowsing.name", "focus.upgrade.dowsing.text", new AspectList().add(Aspect.MINE, 1));

    /** client beam hook (14.3) */
    public interface BeamFx { void beam(EntityPlayer p, double x, double y, double z, int impact); }
    public static BeamFx beamFx = (p, x, y, z, i) -> { };

    public ItemFocusExcavation() { setCreativeTab(TC4Tab.TAB); }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:focus_excavation"); }

    @Override public String getSortingHelper(ItemStack s) { return "BE" + super.getSortingHelper(s); }
    @Override public int getFocusColor(ItemStack s) { return 409606; }

    @Override
    public AspectList getVisCost(ItemStack s) {
        if (isUpgradedWith(s, FocusUpgradeType.silktouch)) {
            if (costSilk == null) {
                costSilk = new AspectList().add(Aspect.AIR, 1).add(Aspect.FIRE, 1).add(Aspect.EARTH, 1).add(Aspect.WATER, 1).add(Aspect.ORDER, 1).add(Aspect.ENTROPY, 1);
                costSilk.add(cost);
            }
            return costSilk;
        } else if (isUpgradedWith(s, dowsing)) {
            if (costDowse == null) {
                costDowse = new AspectList().add(Aspect.FIRE, 2).add(Aspect.ORDER, 2);
                costDowse.add(cost);
            }
            return costDowse;
        }
        return cost;
    }

    @Override public boolean isVisCostPerTick(ItemStack s) { return true; }
    @Override public WandFocusAnimation getAnimation(ItemStack s) { return WandFocusAnimation.CHARGE; }

    @Override
    public ItemStack onFocusRightClick(ItemStack itemstack, World world, EntityPlayer p, RayTraceResult mop) {
        startUsing(p, itemstack);
        return itemstack;
    }

    private static String key(EntityPlayer p) { return p.getName(); }

    @Override
    public void onUsingFocusTick(ItemStack stack, EntityPlayer p, int count) {
        ItemWandCasting wand = (ItemWandCasting) stack.getItem();
        if (!wand.consumeAllVis(stack, p, getVisCost(stack), false, false)) {
            p.stopActiveHand();
            return;
        }
        if (p.world.isRemote) {
            RayTraceResult cm = trace(p, 10.0);
            net.minecraft.util.math.Vec3d end = cm != null ? cm.hitVec : p.getPositionEyes(1.0F).add(p.getLookVec().scale(10.0));
            beamFx.beam(p, end.x, end.y, end.z, cm != null && cm.typeOfHit == RayTraceResult.Type.BLOCK ? 3 : 0);
            return;
        } // all logic server-side (the original client counter only drove crack FX)
        String pp = key(p);
        RayTraceResult mop = trace(p, 10.0);
        if (mop == null || mop.typeOfHit != RayTraceResult.Type.BLOCK || !p.world.isBlockModifiable(p, mop.getBlockPos())) {
            if (mop == null) soundDelay.put(pp, 0L);
            reset(p, pp);
            return;
        }
        BlockPos pos = mop.getBlockPos();
        if (soundDelay.getOrDefault(pp, 0L) < System.currentTimeMillis()) {
            TC4Sounds.at(p.world, mop.hitVec.x, mop.hitVec.y, mop.hitVec.z, "rumble", 0.3F, 1.0F);
            soundDelay.put(pp, System.currentTimeMillis() + 1200L);
        }
        IBlockState state = p.world.getBlockState(pos);
        float hardness = state.getBlockHardness(p.world, pos);
        if (hardness < 0.0F) { reset(p, pp); return; }
        int pot = wand.getFocusPotency(stack);
        float speed = 0.05F + pot * 0.1F;
        Material m = state.getMaterial();
        if (m == Material.ROCK || m == Material.GRASS || m == Material.GROUND || m == Material.SAND) speed = 0.25F + pot * 0.25F;
        if (state.getBlock() == Blocks.OBSIDIAN) speed *= 3.0F;
        if (!pos.equals(last.get(pp))) {
            last.put(pp, pos);
            breakcount.put(pp, 0.0F);
            return;
        }
        float bc = breakcount.getOrDefault(pp, 0.0F);
        p.world.sendBlockBreakProgress(p.getEntityId(), pos, hardness <= 0 ? 9 : Math.min(9, (int) (bc / hardness * 9.0F)));
        if (bc >= hardness && wand.consumeAllVis(stack, p, getVisCost(stack), true, false)) {
            if (excavate(p.world, stack, p, state, pos)) {
                for (int a = 0; a < wand.getFocusEnlarge(stack); a++)
                    if (wand.consumeAllVis(stack, p, getVisCost(stack), false, false) && breakNeighbour(p, pos, state, stack))
                        wand.consumeAllVis(stack, p, getVisCost(stack), true, false);
            }
            p.world.sendBlockBreakProgress(p.getEntityId(), pos, -1);
            last.remove(pp);
            breakcount.put(pp, 0.0F);
        } else breakcount.put(pp, bc + speed);
    }

    private static void reset(EntityPlayer p, String pp) {
        BlockPos old = last.remove(pp);
        if (old != null) p.world.sendBlockBreakProgress(p.getEntityId(), old, -1);
        breakcount.put(pp, 0.0F);
    }

    private boolean excavate(World world, ItemStack stack, EntityPlayer player, IBlockState state, BlockPos pos) {
        if (!(player instanceof EntityPlayerMP mp)) return false;
        GameType gt = mp.interactionManager.getGameType();
        int xp = mp instanceof FakePlayer ? 0 : ForgeHooks.onBlockBreakEvent(world, gt, mp, pos); // fake players have no connection
        if (xp == -1) return false;
        ItemWandCasting wand = (ItemWandCasting) stack.getItem();
        int fortune = wand.getFocusTreasure(stack);
        boolean silk = isUpgradedWith(wand.getFocusItem(stack), FocusUpgradeType.silktouch);
        Block block = state.getBlock();
        net.minecraft.tileentity.TileEntity te = world.getTileEntity(pos);
        // drop through a throw-away pickaxe carrying the wand's silk touch / fortune
        ItemStack tool = new ItemStack(Items.DIAMOND_PICKAXE);
        if (silk && block.canSilkHarvest(world, pos, state, player)) tool.addEnchantment(Enchantment.getEnchantmentByLocation("silk_touch"), 1);
        else if (fortune > 0) tool.addEnchantment(Enchantment.getEnchantmentByLocation("fortune"), fortune);
        world.playEvent(2001, pos, Block.getStateId(state));
        if (block.removedByPlayer(state, world, pos, player, true)) {
            block.onPlayerDestroy(world, pos, state);
            block.harvestBlock(world, player, pos, state, te, tool);
            if (xp > 0) block.dropXpOnBlockBreak(world, pos, xp);
            return true;
        }
        return false;
    }

    private boolean breakNeighbour(EntityPlayer p, BlockPos pos, IBlockState state, ItemStack stack) {
        List<EnumFacing> dirs = new ArrayList<>(java.util.Arrays.asList(EnumFacing.VALUES));
        Collections.shuffle(dirs, p.world.rand);
        for (EnumFacing dir : dirs) {
            BlockPos n = pos.offset(dir);
            if (p.world.getBlockState(n) == state && excavate(p.world, stack, p, state, n)) return true;
        }
        return false;
    }

    @Override
    public void onPlayerStoppedUsingFocus(ItemStack stack, World world, EntityPlayer p, int count) {
        if (!world.isRemote) reset(p, key(p));
    }

    @Override
    public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack s, int rank) {
        switch (rank) {
            case 1: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, FocusUpgradeType.treasure};
            case 2: case 4: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, FocusUpgradeType.enlarge};
            case 3: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, FocusUpgradeType.treasure, dowsing};
            case 5: return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, FocusUpgradeType.treasure, FocusUpgradeType.silktouch};
            default: return null;
        }
    }
}
