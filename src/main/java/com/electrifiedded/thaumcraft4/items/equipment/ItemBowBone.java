package com.electrifiedded.thaumcraft4.items.equipment;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.IRepairable;
import com.electrifiedded.thaumcraft4.items.armor.TC4Armor;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.util.ToolUtils;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.*;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Enchantments;
import net.minecraft.init.SoundEvents;

/** TC4 ItemBowBone: fully drawn in 10 ticks (auto-release after 18), +0.5 arrow damage. */
public class ItemBowBone extends ItemBow implements IRepairable {
    /** 1.7 tools were held like tools (1.12 only picks item/handheld for isFull3D). */
    @Override public boolean isFull3D() { return true; }

    public static final String[] bowPullIconNameArray = {"pulling_0", "pulling_1", "pulling_2"};
    @SideOnly(Side.CLIENT) private IIcon itemIcon;
    @SideOnly(Side.CLIENT) private IIcon[] iconArray;

    public ItemBowBone() {
        setMaxStackSize(1);
        setMaxDamage(512);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityLivingBase player, int count) {
        if (getMaxItemUseDuration(stack) - count > 18) player.stopActiveHand();
    }

    private ItemStack ammo(EntityPlayer p) {
        for (int i = 0; i < p.inventory.getSizeInventory(); i++) {
            ItemStack s = p.inventory.getStackInSlot(i);
            if (s.getItem() instanceof ItemArrow) return s;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityLivingBase living, int timeLeft) {
        if (!(living instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) living;
        boolean infinite = player.capabilities.isCreativeMode || EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, stack) > 0;
        ItemStack ammo = ammo(player);
        int j = net.minecraftforge.event.ForgeEventFactory.onArrowLoose(stack, world, player, getMaxItemUseDuration(stack) - timeLeft, !ammo.isEmpty() || infinite);
        if (j < 0 || (ammo.isEmpty() && !infinite)) return;
        if (ammo.isEmpty()) ammo = new ItemStack(Items.ARROW);
        float f = j / 10.0F;
        f = (f * f + f * 2.0F) / 3.0F;
        if (f < 0.1) return;
        if (f > 1.0F) f = 1.0F;
        if (!world.isRemote) {
            ItemArrow ia = ammo.getItem() instanceof ItemArrow ? (ItemArrow) ammo.getItem() : (ItemArrow) Items.ARROW;
            EntityArrow arrow = ia.createArrow(world, ammo, player);
            arrow.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, f * 2.5F, 1.0F);
            if (f == 1.0F) arrow.setIsCritical(true);
            arrow.setDamage(arrow.getDamage() + 0.5);
            int k = EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, stack);
            if (k > 0) arrow.setDamage(arrow.getDamage() + k * 0.5 + 0.5);
            int l = EnchantmentHelper.getEnchantmentLevel(Enchantments.PUNCH, stack);
            if (l > 0) arrow.setKnockbackStrength(l);
            if (EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, stack) > 0) arrow.setFire(100);
            stack.damageItem(1, player);
            if (infinite) arrow.pickupStatus = EntityArrow.PickupStatus.CREATIVE_ONLY;
            world.spawnEntity(arrow);
        }
        world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0F,
                1.0F / (itemRand.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
        if (!infinite && !player.capabilities.isCreativeMode) {
            ammo.shrink(1);
            if (ammo.isEmpty()) player.inventory.deleteStack(ammo);
        }
    }

    @Override public int getItemEnchantability() { return 3; }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        itemIcon = ir.registerIcon("thaumcraft4:bonebow");
        iconArray = new IIcon[bowPullIconNameArray.length];
        for (int i = 0; i < iconArray.length; i++) iconArray[i] = ir.registerIcon("thaumcraft4:bonebow_" + bowPullIconNameArray[i]);
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return itemIcon; }

    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass, EntityPlayer player, ItemStack using, int useRemaining) {
        int j = stack.getMaxItemUseDuration() - useRemaining;
        if (using == null || using.isEmpty()) return itemIcon;
        if (j >= 13) return iconArray[2];
        if (j > 7) return iconArray[1];
        return j > 0 ? iconArray[0] : itemIcon;
    }
}
