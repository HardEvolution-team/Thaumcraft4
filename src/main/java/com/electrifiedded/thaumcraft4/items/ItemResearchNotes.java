package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategories;
import com.electrifiedded.thaumcraft4.api.research.ResearchItem;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import com.electrifiedded.thaumcraft4.research.ResearchNoteData;
import com.electrifiedded.thaumcraft4.research.ResearchNotes;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

/**
 * TC4 ItemResearchNotes: meta &lt;64 = research notes (solved on the research table), 64 = discovery (right-click learns it),
 * 24/42 = unknown notes (right-click turns them into notes of a random hidden research, or into knowledge fragments).
 */
public class ItemResearchNotes extends Item {
    @SideOnly(Side.CLIENT) public IIcon iconNote, iconNoteOver, iconDiscovery, iconDiscoveryOver;

    public ItemResearchNotes() {
        setHasSubtypes(true);
        setMaxDamage(0);
        setMaxStackSize(1);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        iconNote = ir.registerIcon("thaumcraft4:researchnotes");
        iconNoteOver = ir.registerIcon("thaumcraft4:researchnotesoverlay");
        iconDiscovery = ir.registerIcon("thaumcraft4:discovery");
        iconDiscoveryOver = ir.registerIcon("thaumcraft4:discoveryoverlay");
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return meta / 64 == 0 ? iconNote : iconDiscovery; }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int meta, int pass) {
        return pass == 0 ? (meta / 64 == 0 ? iconNote : iconDiscovery) : (meta / 64 == 0 ? iconNoteOver : iconDiscoveryOver);
    }

    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() { return true; }

    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        if (pass != 1) return 0xFFFFFF;
        ResearchNoteData rd = ResearchNotes.getData(stack);
        return rd != null ? rd.color : 0x999999;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote) {
            ResearchNoteData rd = ResearchNotes.getData(stack);
            if (rd != null && rd.isComplete() && ResearchCategories.getResearch(rd.key) != null && !Knowledge.isResearchComplete(player, rd.key)) {
                if (Knowledge.hasRequisites(player, rd.key)) {
                    Knowledge.completeResearch(player, rd.key);
                    ResearchItem ri = ResearchCategories.getResearch(rd.key);
                    if (ri.siblings != null)
                        for (String sib : ri.siblings)
                            if (ResearchCategories.getResearch(sib) != null && !Knowledge.isResearchComplete(player, sib) && Knowledge.hasRequisites(player, sib))
                                Knowledge.completeResearch(player, sib);
                    stack.shrink(1);
                    TC4Sounds.atEntity(player, "learn", 0.75F, 1.0F);
                } else {
                    player.sendMessage(new TextComponentTranslation("tc.researcherror"));
                }
            } else if (stack.getMetadata() == 42 || stack.getMetadata() == 24) {
                String key = ResearchNotes.findHiddenResearch(player);
                if (key.equals("FAIL")) {
                    stack.shrink(1);
                    world.spawnEntity(new EntityItem(world, player.posX, player.posY + player.getEyeHeight() / 2.0F, player.posZ,
                            new ItemStack(ConfigItems.itemResource, 7 + world.rand.nextInt(3), 9)));
                    TC4Sounds.atEntity(player, "erase", 0.75F, 1.0F);
                } else {
                    stack.setItemDamage(0);
                    ResearchNotes.createNote(stack, key, world);
                    TC4Sounds.atEntity(player, "write", 0.75F, 1.0F);
                }
            }
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return I18n.translateToLocal(stack.getMetadata() < 64 ? "item.researchnotes.name" : "item.discovery.name");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> list, ITooltipFlag flag) {
        if (stack.getMetadata() == 24 || stack.getMetadata() == 42) {
            list.add(TextFormatting.GOLD + I18n.translateToLocal("item.researchnotes.unknown.1"));
            list.add(TextFormatting.BLUE + I18n.translateToLocal("item.researchnotes.unknown.2"));
        }
        ResearchNoteData rd = ResearchNotes.getData(stack);
        if (rd != null && rd.key != null && ResearchCategories.getResearch(rd.key) != null) {
            list.add("§6" + ResearchCategories.getResearch(rd.key).getName());
            list.add("§o" + ResearchCategories.getResearch(rd.key).getText());
            int warp = ThaumcraftApi.getWarp(rd.key);
            if (warp > 0) {
                if (warp > 5) warp = 5;
                String ws = I18n.translateToLocal("tc.forbidden");
                String wr = I18n.translateToLocal("tc.forbidden.level." + warp);
                list.add(TextFormatting.DARK_PURPLE + ws.replaceAll("%n", wr));
            }
        }
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) { return stack.getMetadata() < 64 ? EnumRarity.RARE : EnumRarity.EPIC; }
}
