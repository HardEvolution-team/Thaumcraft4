package com.electrifiedded.thaumcraft4.items.baubles;

import baubles.api.BaubleType;
import com.electrifiedded.thaumcraft4.api.IVisDiscountGear;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemBaubleBlanks: 0 amulet, 1 ring, 2 belt (mundane), 3..8 primal vis-discount rings (1% of their aspect). */
public class ItemBaubleBlanks extends TC4Bauble implements IVisDiscountGear {
    public ItemBaubleBlanks() { super(new int[]{0, 1, 2}, "bauble_amulet", "bauble_ring", "bauble_belt", "bauble_ring_iron"); }

    @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.COMMON; }

    @Override
    public BaubleType getBaubleType(ItemStack s) {
        int m = s.getMetadata();
        return m == 2 ? BaubleType.BELT : (m == 0 ? BaubleType.AMULET : BaubleType.RING);
    }

    static Aspect primal(ItemStack s) {
        int m = s.getMetadata();
        return m >= 3 && m <= 8 ? Aspect.getPrimalAspects().get(m - 3) : null;
    }

    @Override
    public int getVisDiscount(ItemStack stack, EntityPlayer player, Aspect aspect) { return primal(stack) == aspect && aspect != null ? 1 : 0; }

    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) { Aspect a = primal(stack); return a != null ? a.getColor() : 0xFFFFFF; }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        Aspect a = primal(stack);
        return a != null ? I18n.translateToLocal("item.ItemBaubleBlanks.3.name").replace("%TYPE", a.getName()) : super.getItemStackDisplayName(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> list, ITooltipFlag flag) {
        Aspect a = primal(stack);
        if (a != null) list.add(TextFormatting.DARK_PURPLE + I18n.translateToLocal("tc.visdiscount") + " (" + a.getName() + "): 1%");
    }
}
