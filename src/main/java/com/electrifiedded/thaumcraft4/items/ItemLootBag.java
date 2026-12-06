package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.blocks.BlockLootItem;
import com.electrifiedded.thaumcraft4.world.TC4Loot;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

/** TC4 ItemLootBag: 0 common, 1 uncommon, 2 rare; right click drops 8..12 loot rolls. */
public class ItemLootBag extends Item {
    @SideOnly(Side.CLIENT)
    public IIcon[] icon;

    public ItemLootBag() {
        setMaxStackSize(16);
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icon = new IIcon[]{ir.registerIcon("thaumcraft4:lootbag"), ir.registerIcon("thaumcraft4:lootbagunc"), ir.registerIcon("thaumcraft4:lootbagrare")};
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return icon[Math.max(0, Math.min(2, meta))];
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return super.getTranslationKey() + "." + stack.getMetadata();
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) for (int a = 0; a <= 2; a++) items.add(new ItemStack(this, 1, a));
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return BlockLootItem.rarity(stack.getMetadata());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> list, ITooltipFlag flag) {
        list.add(I18n.format("tc.lootbag"));
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote) {
            int q = 8 + world.rand.nextInt(5);
            for (int a = 0; a < q; a++) {
                ItemStack is = TC4Loot.generateLoot(stack.getMetadata(), world.rand);
                if (!is.isEmpty()) world.spawnEntity(new EntityItem(world, player.posX, player.posY, player.posZ, is.copy()));
            }
            SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", "coins"));
            if (s != null) world.playSound(null, player.posX, player.posY, player.posZ, s, SoundCategory.PLAYERS, 0.75F, 1.0F);
        }
        stack.shrink(1);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
