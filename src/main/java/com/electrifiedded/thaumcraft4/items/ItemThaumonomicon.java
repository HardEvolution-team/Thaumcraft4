package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategories;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategoryList;
import com.electrifiedded.thaumcraft4.api.research.ResearchItem;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.PlayerKnowledge;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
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

/** TC4 ItemThaumonomicon: meta 0 = the book, meta 42 = cheat sheet (all research + aspects; config allow_cheat_sheet). */
public class ItemThaumonomicon extends Item {
    /** opens GuiResearchBrowser on the client (set by ClientInit) */
    public static Runnable openBook = () -> { };

    @SideOnly(Side.CLIENT) public IIcon icon;
    @SideOnly(Side.CLIENT) public IIcon iconCheat;

    public ItemThaumonomicon() {
        setHasSubtypes(true);
        setMaxDamage(0);
        setMaxStackSize(1);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:thaumonomicon");
        iconCheat = ir.registerIcon("thaumcraft4:thaumonomiconcheat");
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return meta != 42 ? icon : iconCheat; }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) return;
        items.add(new ItemStack(this, 1, 0));
        if (TC4Config.allowCheatSheet) items.add(new ItemStack(this, 1, 42));
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote) {
            PlayerKnowledge k = KnowledgeCap.get(player);
            if (TC4Config.allowCheatSheet && stack.getMetadata() == 42) {
                for (ResearchCategoryList cat : ResearchCategories.researchCategories.values())
                    for (ResearchItem ri : cat.research.values()) k.completeResearch(ri.key);
                for (Aspect a : Aspect.aspects.values())
                    if (!k.hasDiscoveredAspect(a)) { k.addDiscoveredAspect(a); k.addAspectPool(a, (short) 50); }
            } else {
                for (ResearchCategoryList cat : ResearchCategories.researchCategories.values())
                    for (ResearchItem ri : cat.research.values())
                        if (k.isResearchComplete(ri.key) && ri.siblings != null)
                            for (String sib : ri.siblings) k.completeResearch(sib);
            }
            KnowledgeCap.sync(player);
        } else {
            SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", "page"));
            if (s != null) world.playSound(player.posX, player.posY, player.posZ, s, SoundCategory.PLAYERS, 1.0F, 1.0F, false);
            openBook.run();
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) { return stack.getMetadata() != 42 ? EnumRarity.UNCOMMON : EnumRarity.EPIC; }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
        if (stack.getMetadata() == 42) tooltip.add("Cheat Sheet");
    }
}
