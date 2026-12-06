package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaContainerItem;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

/** TC4 ItemCrystalEssence: one crystallised essentia, tinted by its aspect (random aspect when conjured without one). */
public class ItemCrystalEssence extends Item implements IEssentiaContainerItem {
    @SideOnly(Side.CLIENT) public IIcon icon;
    static Aspect[] displayAspects;
    final Random rand = new Random();

    public ItemCrystalEssence() {
        setMaxStackSize(64);
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(TC4Tab.TAB);
    }

    static Aspect[] all() {
        if (displayAspects == null) displayAspects = Aspect.aspects.values().toArray(new Aspect[0]);
        return displayAspects;
    }

    @SideOnly(Side.CLIENT) public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:crystalessence"); }
    @SideOnly(Side.CLIENT) public IIcon getIconFromDamage(int meta) { return icon; }

    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        AspectList al = getAspects(stack);
        if (al != null) return al.getAspects()[0].getColor();
        return all()[(int) (System.currentTimeMillis() / 500L % all().length)].getColor();
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) { if (isInCreativeTab(tab)) items.add(new ItemStack(this)); }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> list, ITooltipFlag flag) {
        EntityPlayer player = net.minecraft.client.Minecraft.getMinecraft().player;
        com.electrifiedded.thaumcraft4.research.PlayerKnowledge k = player == null ? null : com.electrifiedded.thaumcraft4.research.KnowledgeCap.get(player);
        AspectList aspects = getAspects(stack);
        if (aspects != null) for (Aspect tag : aspects.getAspectsSorted())
            list.add(k != null && k.hasDiscoveredAspect(tag) ? tag.getName() + " x" + aspects.getAmount(tag) : net.minecraft.client.resources.I18n.format("tc.aspect.unknown"));
    }

    @Override
    public AspectList getAspects(ItemStack stack) {
        if (!stack.hasTagCompound()) return null;
        AspectList al = new AspectList();
        al.readFromNBT(stack.getTagCompound());
        return al.size() > 0 ? al : null;
    }

    @Override
    public void setAspects(ItemStack stack, AspectList aspects) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        aspects.writeToNBT(stack.getTagCompound());
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity e, int slot, boolean held) {
        if (!world.isRemote && !stack.hasTagCompound()) setAspects(stack, new AspectList().add(all()[rand.nextInt(all().length)], 1));
    }

    @Override
    public void onCreated(ItemStack stack, World world, EntityPlayer p) {
        if (!stack.hasTagCompound()) setAspects(stack, new AspectList().add(all()[rand.nextInt(all().length)], 1));
    }
}
