package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaContainerItem;
import com.electrifiedded.thaumcraft4.blocks.BlockManaPod;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.tiles.TileManaPod;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** TC4 ItemManaBean: always-edible bean with one aspect; random potion, 25% to add its aspect to the pool; plants a pod under a log in a magical biome. */
public class ItemManaBean extends ItemFood implements IEssentiaContainerItem {
    private final Random rand = new Random();
    @SideOnly(Side.CLIENT)
    public IIcon icon;

    public ItemManaBean() {
        super(1, 0.5F, true);
        setMaxStackSize(64);
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(TC4Tab.TAB);
        setAlwaysEdible();
    }

    private static Aspect[] displayAspects() {
        return Aspect.aspects.values().toArray(new Aspect[0]);
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 10;
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return;
        List<Potion> all = new ArrayList<>();
        for (Potion p : Potion.REGISTRY) all.add(p);
        Potion p = all.get(world.rand.nextInt(all.size()));
        if (p.isInstant()) p.affectEntity(player, player, player, 2, 3.0);
        else player.addPotionEffect(new PotionEffect(p, 160 + world.rand.nextInt(80), 0));
        if (world.rand.nextFloat() < 0.25F) {
            AspectList al = getAspects(stack);
            if (al != null && al.size() > 0) Knowledge.addAspectPool(player, al.getAspects()[0], (short) 1);
        }
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:mana_bean");
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return icon;
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) items.add(new ItemStack(this, 1, 0));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> list, ITooltipFlag flag) {
        EntityPlayer player = net.minecraft.client.Minecraft.getMinecraft().player;
        AspectList aspects = getAspects(stack);
        if (aspects != null && aspects.size() > 0) {
            for (Aspect tag : aspects.getAspectsSorted()) {
                list.add(player != null && KnowledgeCap.get(player).hasDiscoveredAspect(tag) ? tag.getName() + " x" + aspects.getAmount(tag)
                        : I18n.translateToLocal("tc.aspect.unknown"));
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        AspectList al = getAspects(stack);
        if (al != null) return al.getAspects()[0].getColor();
        Aspect[] d = displayAspects();
        return d[(int) (System.currentTimeMillis() / 500L % d.length)].getColor();
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!world.isRemote && !stack.hasTagCompound()) {
            Aspect[] d = displayAspects();
            setAspects(stack, new AspectList().add(d[rand.nextInt(d.length)], 1));
        }
        super.onUpdate(stack, world, entity, slot, selected);
    }

    @Override
    public void onCreated(ItemStack stack, World world, EntityPlayer player) {
        if (!stack.hasTagCompound()) {
            Aspect[] d = displayAspects();
            setAspects(stack, new AspectList().add(d[rand.nextInt(d.length)], 1));
        }
    }

    @Override
    public AspectList getAspects(ItemStack stack) {
        if (!stack.hasTagCompound()) return null;
        AspectList a = new AspectList();
        a.readFromNBT(stack.getTagCompound());
        return a.size() > 0 ? a : null;
    }

    @Override
    public void setAspects(ItemStack stack, AspectList aspects) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        aspects.writeToNBT(stack.getTagCompound());
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        ItemStack stack = player.getHeldItem(hand);
        if (!player.canPlayerEdit(pos, side, stack) || side != EnumFacing.DOWN) return EnumActionResult.PASS;
        if (!BlockManaPod.magicBiome(world, pos) || !BlockManaPod.isLog(world.getBlockState(pos).getBlock())) return EnumActionResult.PASS;
        BlockPos down = pos.down();
        if (world.isAirBlock(down)) {
            world.setBlockState(down, LegacyMetaBlock.state(ConfigBlocks.blockManaPod, 0), 2);
            TileEntity tile = world.getTileEntity(down);
            AspectList al = getAspects(stack);
            if (tile instanceof TileManaPod pod && al != null && al.size() > 0) pod.aspect = al.getAspects()[0];
            if (!player.capabilities.isCreativeMode) stack.shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }
}
