package com.electrifiedded.thaumcraft4.items.wands;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.IArchitect;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType;
import com.electrifiedded.thaumcraft4.api.wands.IWandable;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.api.wands.StaffRod;
import com.electrifiedded.thaumcraft4.api.wands.WandCap;
import com.electrifiedded.thaumcraft4.api.wands.WandRod;
import com.electrifiedded.thaumcraft4.api.wands.WandTriggerRegistry;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.tiles.TileOwned;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * TC4 ItemWandCasting: wands, sceptres (NBT "sceptre") and staves (StaffRod). Vis stored per primal as centivis ints
 * under the aspect tag, rod/cap as NBT strings - same NBT as TC4. 3D rendering: stage 6.2.
 */
@SuppressWarnings("deprecation")
public class ItemWandCasting extends Item implements IArchitect {
    @SideOnly(Side.CLIENT)
    private IIcon icon;
    final DecimalFormat myFormatter = new DecimalFormat("#######.##");
    public ItemFocusBasic.WandFocusAnimation animation = null;

    public ItemWandCasting() {
        setMaxStackSize(1);
        setMaxDamage(0);
        setHasSubtypes(true);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    public boolean isDamageable() { return false; }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:blank"); }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return icon; }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isFull3D() { return true; }

    public int getMaxVis(ItemStack stack) {
        return getRod(stack).getCapacity() * (isSceptre(stack) ? 150 : 100);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) { return EnumRarity.UNCOMMON; }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) return;
        ItemStack w1 = new ItemStack(this, 1, 0);
        ItemStack w2 = new ItemStack(this, 1, 9);
        ItemStack w3 = new ItemStack(this, 1, 54);
        setCap(w2, ConfigItems.WAND_CAP_GOLD);
        setCap(w3, ConfigItems.WAND_CAP_THAUMIUM);
        setRod(w2, ConfigItems.WAND_ROD_GREATWOOD);
        setRod(w3, ConfigItems.WAND_ROD_SILVERWOOD);
        ItemStack sceptre = new ItemStack(this, 1, 128);
        setCap(sceptre, ConfigItems.WAND_CAP_THAUMIUM);
        setRod(sceptre, ConfigItems.WAND_ROD_SILVERWOOD);
        sceptre.getTagCompound().setByte("sceptre", (byte) 1);
        for (ItemStack s : new ItemStack[]{w1, w2, w3, sceptre}) {
            for (Aspect aspect : Aspect.getPrimalAspects()) addVis(s, aspect, getMaxVis(s), true);
            items.add(s);
        }
    }

    @Override
    public String getItemStackDisplayName(ItemStack is) {
        String name = I18n.translateToLocal("item.Wand.name");
        name = name.replace("%CAP", I18n.translateToLocal("item.Wand." + getCap(is).getTag() + ".cap"));
        String rod = getRod(is).getTag();
        if (rod.contains("_staff")) rod = rod.substring(0, rod.indexOf("_staff"));
        name = name.replace("%ROD", I18n.translateToLocal("item.Wand." + rod + ".rod"));
        return name.replace("%OBJ", isStaff(is) ? I18n.translateToLocal("item.Wand.staff.obj")
                : isSceptre(is) ? I18n.translateToLocal("item.Wand.sceptre.obj") : I18n.translateToLocal("item.Wand.wand.obj"));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> list, ITooltipFlag flag) {
        EntityPlayer player = net.minecraft.client.Minecraft.getMinecraft().player;
        boolean shift = GuiScreen.isShiftKeyDown();
        int pos = list.size();
        String tt2 = "";
        if (stack.hasTagCompound()) {
            StringBuilder tt = new StringBuilder();
            int tot = 0, num = 0;
            for (Aspect aspect : Aspect.getPrimalAspects()) {
                if (!stack.getTagCompound().hasKey(aspect.getTag())) continue;
                String amount = myFormatter.format(stack.getTagCompound().getInteger(aspect.getTag()) / 100.0F);
                float mod = getConsumptionModifier(stack, player, aspect, false);
                String consumption = myFormatter.format(mod * 100.0F);
                num++;
                tot = (int) (tot + mod * 100.0F);
                String text = "";
                ItemStack focus = getFocusItem(stack);
                if (focus != null) {
                    AspectList cost = ((ItemFocusBasic) focus.getItem()).getVisCost(focus);
                    int amt = cost == null ? 0 : cost.getAmount(aspect);
                    if (amt > 0) text = "§r, " + myFormatter.format(amt * mod / 100.0F) + " "
                            + I18n.translateToLocal(((ItemFocusBasic) focus.getItem()).isVisCostPerTick(focus) ? "item.Focus.cost2" : "item.Focus.cost1");
                }
                if (shift) {
                    list.add(" §" + aspect.getChatcolor() + aspect.getName() + "§r x " + amount + ", §o(" + consumption + "% "
                            + I18n.translateToLocal("tc.vis.cost") + ")" + text);
                } else {
                    if (tt.length() > 0) tt.append(" | ");
                    tt.append("§").append(aspect.getChatcolor()).append(amount).append("§r");
                }
            }
            if (!shift && num > 0) {
                list.add(tt.toString());
                tot /= num;
                tt2 = " (" + tot + "% " + I18n.translateToLocal("tc.vis.costavg") + ")";
            }
        }
        list.add(pos, TextFormatting.GOLD + I18n.translateToLocal("item.capacity.text") + " " + getMaxVis(stack) / 100 + "§r" + tt2);
        ItemFocusBasic focus = getFocus(stack);
        if (focus != null) {
            ItemStack fs = getFocusItem(stack);
            list.add(TextFormatting.BOLD + "" + TextFormatting.ITALIC + TextFormatting.GREEN + focus.getItemStackDisplayName(fs));
            if (shift) focus.addFocusInformation(fs, player, list, flag.isAdvanced());
        }
    }

    // ---- vis ----

    public AspectList getAllVis(ItemStack is) {
        AspectList out = new AspectList();
        for (Aspect aspect : Aspect.getPrimalAspects()) out.merge(aspect, getVis(is, aspect));
        return out;
    }

    public AspectList getAspectsWithRoom(ItemStack wandstack) {
        AspectList out = new AspectList();
        AspectList cur = getAllVis(wandstack);
        for (Aspect aspect : cur.getAspects()) if (cur.getAmount(aspect) < getMaxVis(wandstack)) out.add(aspect, 1);
        return out;
    }

    public void storeAllVis(ItemStack is, AspectList in) {
        for (Aspect aspect : in.getAspects()) storeVis(is, aspect, in.getAmount(aspect));
    }

    public int getVis(ItemStack is, Aspect aspect) {
        if (is == null || aspect == null || !is.hasTagCompound()) return 0;
        return is.getTagCompound().getInteger(aspect.getTag());
    }

    public void storeVis(ItemStack is, Aspect aspect, int amount) {
        tag(is).setInteger(aspect.getTag(), amount);
    }

    public float getConsumptionModifier(ItemStack is, EntityPlayer player, Aspect aspect, boolean crafting) {
        WandCap cap = getCap(is);
        float m = cap.getSpecialCostModifierAspects() != null && cap.getSpecialCostModifierAspects().contains(aspect)
                ? cap.getSpecialCostModifier() : cap.getBaseCostModifier();
        if (player != null) m -= WandManager.getTotalVisDiscount(player, aspect);
        if (getFocus(is) != null && !crafting) m -= getFocusFrugal(is) / 10.0F;
        if (isSceptre(is)) m -= 0.1F;
        return Math.max(m, 0.1F);
    }

    public int getFocusPotency(ItemStack s) {
        return getFocus(s) == null ? 0 : getFocus(s).getUpgradeLevel(getFocusItem(s), FocusUpgradeType.potency) + (hasRunes(s) ? 1 : 0);
    }

    public int getFocusTreasure(ItemStack s) { return upgrade(s, FocusUpgradeType.treasure); }
    public int getFocusFrugal(ItemStack s) { return upgrade(s, FocusUpgradeType.frugal); }
    public int getFocusEnlarge(ItemStack s) { return upgrade(s, FocusUpgradeType.enlarge); }
    public int getFocusExtend(ItemStack s) { return upgrade(s, FocusUpgradeType.extend); }

    private int upgrade(ItemStack s, FocusUpgradeType t) {
        return getFocus(s) == null ? 0 : getFocus(s).getUpgradeLevel(getFocusItem(s), t);
    }

    public boolean consumeVis(ItemStack is, EntityPlayer player, Aspect aspect, int amount, boolean crafting) {
        amount = (int) (amount * getConsumptionModifier(is, player, aspect, crafting));
        if (getVis(is, aspect) < amount) return false;
        storeVis(is, aspect, getVis(is, aspect) - amount);
        return true;
    }

    /** aspects in whole vis (arcane recipe cost) */
    public boolean consumeAllVisCrafting(ItemStack is, EntityPlayer player, AspectList aspects, boolean doit) {
        if (aspects == null || aspects.size() == 0) return false;
        AspectList nl = new AspectList();
        for (Aspect aspect : aspects.getAspects()) nl.add(aspect, aspects.getAmount(aspect) * 100);
        return consumeAllVis(is, player, nl, doit, true);
    }

    /** aspects in centivis */
    public boolean consumeAllVis(ItemStack is, EntityPlayer player, AspectList aspects, boolean doit, boolean crafting) {
        if (aspects == null || aspects.size() == 0) return false;
        AspectList nl = new AspectList();
        for (Aspect aspect : aspects.getAspects())
            nl.add(aspect, (int) (aspects.getAmount(aspect) * getConsumptionModifier(is, player, aspect, crafting)));
        for (Aspect aspect : nl.getAspects()) if (getVis(is, aspect) < nl.getAmount(aspect)) return false;
        if (doit && !player.world.isRemote)
            for (Aspect aspect : nl.getAspects()) storeVis(is, aspect, getVis(is, aspect) - nl.getAmount(aspect));
        return true;
    }

    /** amount in whole vis; returns the leftover in whole vis */
    public int addVis(ItemStack is, Aspect aspect, int amount, boolean doit) {
        if (!aspect.isPrimal()) return 0;
        int storeAmount = getVis(is, aspect) + amount * 100;
        int leftover = Math.max(storeAmount - getMaxVis(is), 0);
        if (doit) storeVis(is, aspect, Math.min(storeAmount, getMaxVis(is)));
        return leftover / 100;
    }

    /** amount in centivis */
    public int addRealVis(ItemStack is, Aspect aspect, int amount, boolean doit) {
        if (!aspect.isPrimal()) return 0;
        int storeAmount = getVis(is, aspect) + amount;
        int leftover = Math.max(storeAmount - getMaxVis(is), 0);
        if (doit) storeVis(is, aspect, Math.min(storeAmount, getMaxVis(is)));
        return leftover;
    }

    @Override
    public void onUpdate(ItemStack is, World w, Entity e, int slot, boolean currentItem) {
        if (!w.isRemote && e instanceof EntityPlayer player && getRod(is).getOnUpdate() != null) getRod(is).getOnUpdate().onUpdate(is, player);
    }

    // ---- clicks ----

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing facing, float hx, float hy, float hz, EnumHand hand) {
        ItemStack itemstack = player.getHeldItem(hand);
        IBlockState state = world.getBlockState(pos);
        Block bi = state.getBlock();
        int md = LegacyMetaBlock.meta(world, pos);
        int x = pos.getX(), y = pos.getY(), z = pos.getZ(), side = facing.getIndex();
        if (bi instanceof IWandable wb) {
            int ret = wb.onWandRightClick(world, itemstack, player, x, y, z, side, md);
            if (ret >= 0) return ret == 1 ? EnumActionResult.SUCCESS : EnumActionResult.FAIL;
        }
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof IWandable wt) {
            int ret = wt.onWandRightClick(world, itemstack, player, x, y, z, side, md);
            if (ret >= 0) return ret == 1 ? EnumActionResult.SUCCESS : EnumActionResult.FAIL;
        }
        if (WandTriggerRegistry.hasTrigger(bi, md))
            return WandTriggerRegistry.performTrigger(world, itemstack, player, x, y, z, side, bi, md) ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
        // TC4: the owner (or anyone if warding is off) picks up warded stone / arcane wood
        boolean warded = bi == ConfigBlocks.blockCosmeticOpaque && md == 2
                || ConfigBlocks.blockWoodenDevice != null && bi == ConfigBlocks.blockWoodenDevice && md == 2;
        if (warded && (!TC4Config.wardedStone || tile instanceof TileOwned to && player.getName().equals(to.owner))) {
            if (!world.isRemote) {
                if (tile instanceof TileOwned to) to.safeToRemove = true;
                world.spawnEntity(new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, new ItemStack(bi, 1, md)));
                world.playEvent(2001, pos, Block.getStateId(state));
                world.setBlockToAir(pos);
            } else player.swingArm(hand);
            return EnumActionResult.SUCCESS;
        }
        if (bi == ConfigBlocks.blockArcaneDoor && (!TC4Config.wardedStone || tile instanceof TileOwned to && player.getName().equals(to.owner))) {
            if (!world.isRemote) {
                if (tile instanceof TileOwned to) to.safeToRemove = true;
                BlockPos other = state.getValue(net.minecraft.block.BlockDoor.HALF) == net.minecraft.block.BlockDoor.EnumDoorHalf.LOWER ? pos.up() : pos.down();
                if (world.getTileEntity(other) instanceof TileOwned to2) to2.safeToRemove = true;
                if (TC4Config.wardedStone || state.getValue(net.minecraft.block.BlockDoor.HALF) == net.minecraft.block.BlockDoor.EnumDoorHalf.LOWER)
                    world.spawnEntity(new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, new ItemStack(ConfigItems.itemArcaneDoor)));
                world.playEvent(2001, pos, Block.getStateId(state));
                world.setBlockToAir(pos);
            } else player.swingArm(hand);
            return EnumActionResult.SUCCESS;
        }
        return EnumActionResult.PASS;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack itemstack = player.getHeldItem(hand);
        RayTraceResult mop = rayTrace(world, player, true);
        if (mop != null && mop.typeOfHit == RayTraceResult.Type.BLOCK) {
            BlockPos p = mop.getBlockPos();
            Block bi = world.getBlockState(p).getBlock();
            if (bi instanceof IWandable wb) {
                ItemStack is = wb.onWandRightClick(world, itemstack, player);
                if (is != null) return new ActionResult<>(EnumActionResult.SUCCESS, is);
            }
            TileEntity tile = world.getTileEntity(p);
            if (tile instanceof IWandable wt) {
                ItemStack is = wt.onWandRightClick(world, itemstack, player);
                if (is != null) return new ActionResult<>(EnumActionResult.SUCCESS, is);
            }
        }
        ItemFocusBasic focus = getFocus(itemstack);
        if (focus != null && !WandManager.isOnCooldown(player)) {
            WandManager.setCooldown(player, focus.getActivationCooldown(getFocusItem(itemstack)));
            ItemStack ret = focus.onFocusRightClick(itemstack, world, player, mop);
            if (ret != null) return new ActionResult<>(EnumActionResult.SUCCESS, ret);
        }
        return new ActionResult<>(EnumActionResult.PASS, itemstack);
    }

    // ---- focus ----

    public ItemFocusBasic getFocus(ItemStack stack) {
        ItemStack f = getFocusItem(stack);
        return f != null && f.getItem() instanceof ItemFocusBasic fb ? fb : null;
    }

    public ItemStack getFocusItem(ItemStack stack) {
        if (!stack.hasTagCompound() || !stack.getTagCompound().hasKey("focus")) return null;
        ItemStack f = new ItemStack(stack.getTagCompound().getCompoundTag("focus"));
        return f.isEmpty() ? null : f;
    }

    public void setFocus(ItemStack stack, ItemStack focus) {
        if (focus == null || focus.isEmpty()) {
            if (stack.hasTagCompound()) stack.getTagCompound().removeTag("focus");
        } else tag(stack).setTag("focus", focus.writeToNBT(new NBTTagCompound()));
    }

    // ---- rod / cap ----

    public WandRod getRod(ItemStack stack) {
        WandRod r = stack.hasTagCompound() && stack.getTagCompound().hasKey("rod") ? WandRod.rods.get(stack.getTagCompound().getString("rod")) : null;
        return r != null ? r : ConfigItems.WAND_ROD_WOOD;
    }

    public boolean isStaff(ItemStack stack) { return getRod(stack) instanceof StaffRod; }

    public boolean isSceptre(ItemStack stack) { return stack.hasTagCompound() && stack.getTagCompound().hasKey("sceptre"); }

    public boolean hasRunes(ItemStack stack) { return getRod(stack) instanceof StaffRod s && s.hasRunes(); }

    /** TC4 also wrote a +6 attack damage AttributeModifiers NBT for staves; here it is getAttributeModifiers. */
    public void setRod(ItemStack stack, WandRod rod) { tag(stack).setString("rod", rod.getTag()); }

    public WandCap getCap(ItemStack stack) {
        WandCap c = stack.hasTagCompound() && stack.getTagCompound().hasKey("cap") ? WandCap.caps.get(stack.getTagCompound().getString("cap")) : null;
        return c != null ? c : ConfigItems.WAND_CAP_IRON;
    }

    public void setCap(ItemStack stack, WandCap cap) { tag(stack).setString("cap", cap.getTag()); }

    private static NBTTagCompound tag(ItemStack s) {
        if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
        return s.getTagCompound();
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        Multimap<String, AttributeModifier> m = HashMultimap.create();
        if (slot == EntityEquipmentSlot.MAINHAND && isStaff(stack))
            m.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", 6.0, 0));
        return m;
    }

    // ---- continuous use (nodes, foci) ----

    public void setObjectInUse(ItemStack stack, int x, int y, int z) {
        NBTTagCompound t = tag(stack);
        t.setInteger("IIUX", x);
        t.setInteger("IIUY", y);
        t.setInteger("IIUZ", z);
    }

    public void clearObjectInUse(ItemStack stack) {
        NBTTagCompound t = tag(stack);
        t.removeTag("IIUX");
        t.removeTag("IIUY");
        t.removeTag("IIUZ");
    }

    public IWandable getObjectInUse(ItemStack stack, World world) {
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey("IIUX")) {
            NBTTagCompound t = stack.getTagCompound();
            TileEntity te = world.getTileEntity(new BlockPos(t.getInteger("IIUX"), t.getInteger("IIUY"), t.getInteger("IIUZ")));
            if (te instanceof IWandable w) return w;
        }
        return null;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityLivingBase entity, int count) {
        if (!(entity instanceof EntityPlayer player)) return;
        IWandable tv = getObjectInUse(stack, player.world);
        if (tv != null) {
            animation = ItemFocusBasic.WandFocusAnimation.WAVE;
            tv.onUsingWandTick(stack, player, count);
        } else {
            ItemFocusBasic focus = getFocus(stack);
            if (focus != null && !WandManager.isOnCooldown(player)) {
                WandManager.setCooldown(player, focus.getActivationCooldown(getFocusItem(stack)));
                focus.onUsingFocusTick(stack, player, count);
            }
        }
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityLivingBase entity, int count) {
        if (!(entity instanceof EntityPlayer player)) return;
        IWandable tv = getObjectInUse(stack, world);
        if (tv != null) {
            tv.onWandStoppedUsing(stack, world, player, count);
            animation = null;
        } else {
            ItemFocusBasic focus = getFocus(stack);
            if (focus != null) focus.onPlayerStoppedUsingFocus(stack, world, player, count);
        }
        clearObjectInUse(stack);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.BOW; }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) { return Integer.MAX_VALUE; }

    /** 1.12: vis changes replace the client stack every tap; 1.7 kept using the item, so keep the active hand while it is still a wand. */
    @Override
    public boolean canContinueUsing(ItemStack oldStack, ItemStack newStack) {
        return newStack.getItem() == this;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        // vis changes every tick while charging - only re-equip on a real swap
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
        ItemStack focus = getFocusItem(stack);
        if (focus != null && !WandManager.isOnCooldown(entity)) {
            WandManager.setCooldown(entity, getFocus(stack).getActivationCooldown(focus));
            return focus.getItem().onEntitySwing(entity, stack);
        }
        return super.onEntitySwing(entity, stack);
    }

    @Override
    public boolean onBlockStartBreak(ItemStack itemstack, BlockPos pos, EntityPlayer player) {
        ItemFocusBasic focus = getFocus(itemstack);
        if (focus != null && !WandManager.isOnCooldown(player)) {
            WandManager.setCooldown(player, focus.getActivationCooldown(getFocusItem(itemstack)));
            return focus.onFocusBlockStartBreak(itemstack, pos.getX(), pos.getY(), pos.getZ(), player);
        }
        return false;
    }

    @Override
    public boolean canHarvestBlock(IBlockState state, ItemStack stack) {
        ItemStack f = getFocusItem(stack);
        return f != null && f.getItem().canHarvestBlock(state, stack);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, IBlockState state) {
        ItemStack f = getFocusItem(stack);
        return f != null ? f.getItem().getDestroySpeed(stack, state) : super.getDestroySpeed(stack, state);
    }

    // ---- IArchitect (focus with the architect upgrade) ----

    @Override
    public ArrayList<BlockPos> getArchitectBlocks(ItemStack stack, World world, int x, int y, int z, int side, EntityPlayer player) {
        ItemFocusBasic focus = getFocus(stack);
        return focus instanceof IArchitect a && focus.isUpgradedWith(getFocusItem(stack), FocusUpgradeType.architect)
                ? a.getArchitectBlocks(stack, world, x, y, z, side, player) : null;
    }

    @Override
    public boolean showAxis(ItemStack stack, World world, EntityPlayer player, int side, EnumAxis axis) {
        ItemFocusBasic focus = getFocus(stack);
        return focus instanceof IArchitect a && focus.isUpgradedWith(getFocusItem(stack), FocusUpgradeType.architect)
                && a.showAxis(stack, world, player, side, axis);
    }
}
