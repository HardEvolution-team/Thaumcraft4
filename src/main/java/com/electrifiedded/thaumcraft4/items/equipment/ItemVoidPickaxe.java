package com.electrifiedded.thaumcraft4.items.equipment;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.IRepairable;
import com.electrifiedded.thaumcraft4.api.IWarpingGear;
import com.electrifiedded.thaumcraft4.items.armor.TC4Armor;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemVoidPickaxe. */
public class ItemVoidPickaxe extends net.minecraft.item.ItemPickaxe implements IRepairable, IWarpingGear {
    /** 1.7 tools were held like tools (1.12 only picks item/handheld for isFull3D). */
    @Override public boolean isFull3D() { return true; }

    public IIcon icon;

    public ItemVoidPickaxe(ToolMaterial m) {
        super(m);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:voidpick"); }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return icon; }

    @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.UNCOMMON; }

    @Override
    public boolean getIsRepairable(ItemStack a, ItemStack b) {
        ItemStack r = TC4Armor.resource(15);
        return !r.isEmpty() && r.isItemEqual(b) || super.getIsRepairable(a, b);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean sel) {
        super.onUpdate(stack, world, entity, slot, sel);
        if (stack.isItemDamaged() && entity != null && entity.ticksExisted % 20 == 0 && entity instanceof EntityLivingBase) {
            stack.damageItem(-1, (EntityLivingBase) entity);
        }
    }

    @Override public int getWarp(ItemStack s, EntityPlayer p) { return 1; }

    /** 1.7 onLeftClickEntity (tools) / hitEntity (sword): weakness */
    static boolean pvp(Entity target, Entity hitter) {
        return !(target instanceof EntityPlayer) || !(hitter instanceof EntityPlayer) || target.getServer() == null || target.getServer().isPVPEnabled();
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
        if (!player.world.isRemote && entity instanceof EntityLivingBase && pvp(entity, player)) {
            ((EntityLivingBase) entity).addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 80));
        }
        return super.onLeftClickEntity(stack, player, entity);
    }
}
