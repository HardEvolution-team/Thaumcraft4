package com.electrifiedded.thaumcraft4.items.armor;

import com.electrifiedded.thaumcraft4.Thaumcraft4;
import com.electrifiedded.thaumcraft4.api.IVisDiscountGear;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.items.ItemJarFilled;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** TC4 ItemHoverHarness (Thaumostatic Harness): chest piece, right click opens the jar GUI (GUI 17), H toggles flight. */
public class ItemHoverHarness extends TC4Armor implements IVisDiscountGear {
    public static final int GUI_HARNESS = 17;

    public ItemHoverHarness(ArmorMaterial m, int r, int type) {
        super(m, r, type, "hoverharness");
        setMaxDamage(400);
        rarity(EnumRarity.EPIC).repair(() -> new ItemStack(Items.GOLD_INGOT)).texture("thaumcraft4:textures/models/hoverharness.png");
    }

    @Override public int getVisDiscount(ItemStack stack, EntityPlayer player, Aspect aspect) { return aspect == Aspect.AIR ? 5 : 2; }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel17(EntityLivingBase e, ItemStack stack, int slot) {
        if (model == null) model = new com.electrifiedded.thaumcraft4.client.model.gear.ModelHoverHarness();
        return prepare(model, e, slot);
    }

    @SideOnly(Side.CLIENT) private ModelBiped model;

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote && hand == EnumHand.MAIN_HAND)
            player.openGui(Thaumcraft4.instance, GUI_HARNESS, world, MathHelper.floor(player.posX), MathHelper.floor(player.posY), MathHelper.floor(player.posZ));
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
        if (!player.capabilities.isCreativeMode) Hover.handleHoverArmor(player, player.inventory.armorInventory.get(2));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack is, @Nullable World world, List<String> list, ITooltipFlag flag) {
        if (is.hasTagCompound() && is.getTagCompound().hasKey("jar")) {
            ItemStack jar = new ItemStack(is.getTagCompound().getCompoundTag("jar"));
            if (jar.getItem() instanceof ItemJarFilled j) {
                EntityPlayer player = net.minecraft.client.Minecraft.getMinecraft().player;
                com.electrifiedded.thaumcraft4.research.PlayerKnowledge k = player == null ? null : com.electrifiedded.thaumcraft4.research.KnowledgeCap.get(player);
                AspectList aspects = j.getAspects(jar);
                if (aspects != null && aspects.size() > 0) for (Aspect tag : aspects.getAspectsSorted())
                    list.add(k != null && k.hasDiscoveredAspect(tag) ? tag.getName() + " x " + aspects.getAmount(tag) : net.minecraft.client.resources.I18n.format("tc.aspect.unknown"));
            }
        }
        list.add(TextFormatting.DARK_PURPLE + net.minecraft.util.text.translation.I18n.translateToLocal("tc.visdiscount") + " (Aer): " + getVisDiscount(is, null, Aspect.AIR) + "%");
        super.addInformation(is, world, list, flag);
    }
}
