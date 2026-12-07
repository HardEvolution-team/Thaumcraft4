package com.electrifiedded.thaumcraft4.items.armor;

import com.electrifiedded.thaumcraft4.api.*;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.nodes.IRevealer;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.ISpecialArmor;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemRobeArmor (Thaumaturge robes): dyeable, 2-pass icons, vis discount. */
public class ItemRobeArmor extends TC4Armor implements IVisDiscountGear {
    public static final int DEFAULT_COLOR = 6961280;
    protected final String[] over;
    protected com.electrifiedded.archaiclib.v1710.api.client.IIcon[] overIcons;

    public ItemRobeArmor(ArmorMaterial m, int r, int type) {
        this(m, r, type, new String[]{null, "clothchest", "clothlegs", "clothboots"}, new String[]{null, "clothchestover", "clothlegsover", "clothbootsover"});
        repair(() -> resource(7));
    }

    protected ItemRobeArmor(ArmorMaterial m, int r, int type, String[] base, String[] over) {
        super(m, r, type, base);
        this.over = over;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerIcons(com.electrifiedded.archaiclib.v1710.api.client.IIconRegister ir) {
        super.registerIcons(ir);
        overIcons = new com.electrifiedded.archaiclib.v1710.api.client.IIcon[over.length];
        for (int i = 0; i < over.length; i++) if (over[i] != null) overIcons[i] = ir.registerIcon("thaumcraft4:" + over[i]);
    }

    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() { return true; }

    @SideOnly(Side.CLIENT)
    public com.electrifiedded.archaiclib.v1710.api.client.IIcon getIconFromDamageForRenderPass(int meta, int pass) {
        return pass == 0 ? icons[armorType17] : overIcons[armorType17];
    }

    /** 1.7 ItemArmor.getColorFromItemStack: dye on pass 0 only. */
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return pass == 0 ? getColor(stack) : 0xFFFFFF;
    }

    @Override public boolean hasColor(ItemStack stack) { return true; }
    @Override public int getColor(ItemStack stack) { return dyeColor(stack, DEFAULT_COLOR); }
    @Override public void removeColor(ItemStack stack) { removeDyeColor(stack); }
    @Override public void setColor(ItemStack stack, int color) { setDyeColor(stack, color); }
    /** 1.12 layer draws the "overlay" texture only when this is true. */
    @Override public boolean hasOverlay(ItemStack stack) { return true; }

    @Override
    public String getArmorTexture17(ItemStack stack, Entity entity, int slot, String type) {
        String n = stack.getItem() == ConfigItems.itemLegsRobe ? "robes_2" : "robes_1";
        return "thaumcraft4:textures/models/" + n + (type == null ? "" : "_overlay") + ".png";
    }

    @Override
    public int getVisDiscount(ItemStack stack, EntityPlayer player, Aspect aspect) { return armorType17 == 3 ? 1 : 2; }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, EnumHand hand) {
        EnumActionResult r = washInCauldron(player, world, pos, hand);
        return r == EnumActionResult.SUCCESS ? r : super.onItemUseFirst(player, world, pos, side, hx, hy, hz, hand);
    }
}
