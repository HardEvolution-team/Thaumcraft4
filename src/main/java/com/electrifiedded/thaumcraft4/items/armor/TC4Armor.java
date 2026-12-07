package com.electrifiedded.thaumcraft4.items.armor;

import com.electrifiedded.archaiclib.legacy.item.LegacyArmor;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.IRepairable;
import com.electrifiedded.thaumcraft4.api.IRunicArmor;
import com.electrifiedded.thaumcraft4.api.IVisDiscountGear;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Shared body of the TC4 armor classes (ItemThaumiumArmor, ItemVoidArmor, ItemGoggles, ...): every TC4 armor piece
 * is IRepairable + IRunicArmor with one icon per armor type, a repair material, rarity and a model texture.
 * The concrete 1.7 classes below only add their own behaviour.
 */
public class TC4Armor extends LegacyArmor implements IRepairable, IRunicArmor {
    /** icon name per 1.7 armor type (index 0..3), null = unused */
    protected final String[] iconNames;
    protected IIcon[] icons;
    protected EnumRarity rarity = EnumRarity.UNCOMMON;
    protected Supplier<ItemStack> repair = () -> ItemStack.EMPTY;
    protected String texture;
    protected int visDiscount = -1;
    protected int warp;

    public TC4Armor(ArmorMaterial mat, int renderIndex, int type, String... iconNames) {
        super(mat, renderIndex, type);
        this.iconNames = iconNames;
        setCreativeTab(TC4Tab.TAB);
    }

    public TC4Armor rarity(EnumRarity r) { rarity = r; return this; }
    public TC4Armor repair(Supplier<ItemStack> s) { repair = s; return this; }
    public TC4Armor texture(String t) { texture = t; return this; }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icons = new IIcon[iconNames.length];
        for (int i = 0; i < iconNames.length; i++) if (iconNames[i] != null) icons[i] = ir.registerIcon("thaumcraft4:" + iconNames[i]);
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        if (icons.length == 1) return icons[0];
        int t = Math.min(armorType17, icons.length - 1);
        return icons[t] != null ? icons[t] : icons[icons.length - 1];
    }

    @Override
    public String getArmorTexture17(ItemStack stack, Entity entity, int slot, String type) {
        return texture;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) { return rarity; }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repairWith) {
        ItemStack r = repair.get();
        return !r.isEmpty() && r.isItemEqual(repairWith) || super.getIsRepairable(toRepair, repairWith);
    }

    @Override
    public int getRunicCharge(ItemStack stack) { return 0; }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> list, ITooltipFlag flag) {
        if (this instanceof IVisDiscountGear) {
            list.add(TextFormatting.DARK_PURPLE + I18n.translateToLocal("tc.visdiscount") + ": "
                    + ((IVisDiscountGear) this).getVisDiscount(stack, null, null) + "%");
        }
        super.addInformation(stack, world, list, flag);
    }

    /** ItemVoidArmor/ItemVoidRobeArmor self repair: 1 durability a second, in inventory and worn. */
    protected static void voidRepair(ItemStack stack, World world, Entity entity) {
        if (!world.isRemote && stack.isItemDamaged() && entity.ticksExisted % 20 == 0 && entity instanceof EntityLivingBase) {
            stack.damageItem(-1, (EntityLivingBase) entity);
        }
    }

    /** 1.7 onItemUseFirst on a filled cauldron: wash the dye off (robes). */
    protected static EnumActionResult washInCauldron(EntityPlayer player, World world, BlockPos pos, EnumHand hand) {
        IBlockState s = world.getBlockState(pos);
        if (!world.isRemote && s.getBlock() == Blocks.CAULDRON && s.getValue(BlockCauldron.LEVEL) > 0) {
            removeDyeColor(player.getHeldItem(hand));
            Blocks.CAULDRON.setWaterLevel(world, pos, s, s.getValue(BlockCauldron.LEVEL) - 1);
            return EnumActionResult.SUCCESS;
        }
        return EnumActionResult.PASS;
    }

    /** Lazily created pair of 1.7 armor models (1.0 for chest/boots, 0.5 for helmet/legs), like the TC4 classes. */
    @SideOnly(Side.CLIENT)
    protected static final class Models {
        private final Function<Float, ModelBiped> f;
        private ModelBiped m1, m2;
        public Models(Function<Float, ModelBiped> f) { this.f = f; }
        public ModelBiped get(int type, EntityLivingBase e, int slot) {
            if (m1 == null) { m1 = f.apply(1.0F); m2 = f.apply(0.5F); }
            return prepare(type != 1 && type != 3 ? m2 : m1, e, slot);
        }
    }

    public static ItemStack resource(int meta) {
        return ConfigItems.itemResource == null ? ItemStack.EMPTY : new ItemStack(ConfigItems.itemResource, 1, meta);
    }

    public static Supplier<ItemStack> item(Item i) { return () -> new ItemStack(i); }
}
