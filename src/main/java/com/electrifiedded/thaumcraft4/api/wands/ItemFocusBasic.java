package com.electrifiedded.thaumcraft4.api.wands;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.List;

/** TC4 ItemFocusBasic: base of all wand foci (focus items themselves: stage 10.5). Upgrades in NBT "upgrade" list. */
@SuppressWarnings("deprecation")
public class ItemFocusBasic extends Item {
    @SideOnly(Side.CLIENT)
    public IIcon icon;

    public ItemFocusBasic() {
        setMaxStackSize(1);
        setNoRepair();
        setMaxDamage(0);
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return icon; }

    @Override
    public boolean isDamageable() { return false; }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> list, ITooltipFlag flag) {
        AspectList al = getVisCost(stack);
        if (al != null && al.size() > 0) {
            list.add(I18n.translateToLocal(isVisCostPerTick(stack) ? "item.Focus.cost2" : "item.Focus.cost1"));
            DecimalFormat f = new DecimalFormat("#####.##");
            for (Aspect aspect : al.getAspectsSorted())
                list.add(" §" + aspect.getChatcolor() + aspect.getName() + "§r x " + f.format(al.getAmount(aspect) / 100.0F));
        }
        addFocusInformation(stack, null, list, flag.isAdvanced());
    }

    public void addFocusInformation(ItemStack focusstack, EntityPlayer player, List<String> list, boolean adv) {
        LinkedHashMap<Short, Integer> map = new LinkedHashMap<>();
        for (short id : getAppliedUpgrades(focusstack)) if (id >= 0) map.merge(id, 1, Integer::sum);
        for (Short idx : map.keySet()) {
            if (idx >= FocusUpgradeType.types.length || FocusUpgradeType.types[idx] == null) continue;
            list.add(TextFormatting.DARK_PURPLE + FocusUpgradeType.types[idx].getLocalizedName()
                    + (map.get(idx) > 1 ? " " + I18n.translateToLocal("enchantment.level." + map.get(idx)) : ""));
        }
    }

    public boolean isVisCostPerTick(ItemStack focusstack) { return false; }

    @Override
    public EnumRarity getRarity(ItemStack focusstack) { return EnumRarity.RARE; }

    public int getFocusColor(ItemStack focusstack) { return 0; }

    @SideOnly(Side.CLIENT)
    public IIcon getOrnament(ItemStack focusstack) { return null; }

    @SideOnly(Side.CLIENT)
    public IIcon getFocusDepthLayerIcon(ItemStack focusstack) { return null; }

    public WandFocusAnimation getAnimation(ItemStack focusstack) { return WandFocusAnimation.WAVE; }

    public String getSortingHelper(ItemStack focusstack) {
        StringBuilder out = new StringBuilder();
        for (short id : getAppliedUpgrades(focusstack)) out.append(id);
        return out.toString();
    }

    public AspectList getVisCost(ItemStack focusstack) { return null; }

    public int getActivationCooldown(ItemStack focusstack) { return 0; }

    public int getMaxAreaSize(ItemStack focusstack) { return 1; }

    public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focusstack, int rank) { return null; }

    public short[] getAppliedUpgrades(ItemStack focusstack) {
        short[] l = {-1, -1, -1, -1, -1};
        NBTTagList list = getFocusUpgradeTagList(focusstack);
        if (list == null) return l;
        for (int j = 0; j < list.tagCount() && j < 5; j++) l[j] = list.getCompoundTagAt(j).getShort("id");
        return l;
    }

    public boolean applyUpgrade(ItemStack focusstack, FocusUpgradeType type, int rank) {
        if (rank < 1 || rank > 5) return false;
        short[] upgrades = getAppliedUpgrades(focusstack);
        if (upgrades[rank - 1] != -1) return false;
        upgrades[rank - 1] = type.id;
        setFocusUpgradeTagList(focusstack, upgrades);
        return true;
    }

    public boolean canApplyUpgrade(ItemStack focusstack, EntityPlayer player, FocusUpgradeType type, int rank) { return true; }

    public boolean isUpgradedWith(ItemStack focusstack, FocusUpgradeType type) { return getUpgradeLevel(focusstack, type) > 0; }

    public int getUpgradeLevel(ItemStack focusstack, FocusUpgradeType type) {
        int level = 0;
        for (short id : getAppliedUpgrades(focusstack)) if (id == type.id) level++;
        return level;
    }

    /** @return null = not handled, else the new held wand stack */
    public ItemStack onFocusRightClick(ItemStack wandstack, World world, EntityPlayer player, RayTraceResult mop) { return null; }

    public void onUsingFocusTick(ItemStack wandstack, EntityPlayer player, int count) { }

    public void onPlayerStoppedUsingFocus(ItemStack wandstack, World world, EntityPlayer player, int count) { }

    public boolean onFocusBlockStartBreak(ItemStack wandstack, int x, int y, int z, EntityPlayer player) { return false; }

    private NBTTagList getFocusUpgradeTagList(ItemStack focusstack) {
        return focusstack.getTagCompound() == null ? null : focusstack.getTagCompound().getTagList("upgrade", 10);
    }

    private void setFocusUpgradeTagList(ItemStack focusstack, short[] upgrades) {
        if (!focusstack.hasTagCompound()) focusstack.setTagCompound(new NBTTagCompound());
        NBTTagList tlist = new NBTTagList();
        for (short id : upgrades) {
            NBTTagCompound f = new NBTTagCompound();
            f.setShort("id", id);
            tlist.appendTag(f);
        }
        focusstack.getTagCompound().setTag("upgrade", tlist);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (stack.getTagCompound() != null && stack.getTagCompound().hasKey("ench")) stack.getTagCompound().removeTag("ench");
        super.onUpdate(stack, world, entity, slot, selected);
    }

    /** TC4 BlockUtils.getTargetBlock (server-safe: Entity.rayTrace is client-only in 1.12) */
    public static RayTraceResult trace(EntityPlayer p, double dist) {
        net.minecraft.util.math.Vec3d eye = p.getPositionEyes(1.0F), look = p.getLook(1.0F);
        return p.world.rayTraceBlocks(eye, eye.add(look.x * dist, look.y * dist, look.z * dist), false, false, true);
    }

    /** 1.7 p.setItemInUse(wand, MAX): channel the wand in whichever hand holds it. */
    protected static void startUsing(EntityPlayer p, ItemStack wand) {
        p.setActiveHand(p.getHeldItemMainhand() == wand ? net.minecraft.util.EnumHand.MAIN_HAND : net.minecraft.util.EnumHand.OFF_HAND);
    }

    public enum WandFocusAnimation { WAVE, CHARGE }
}
