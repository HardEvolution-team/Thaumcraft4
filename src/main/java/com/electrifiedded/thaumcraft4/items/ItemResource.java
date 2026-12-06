package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaContainerItem;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * TC4 ItemResource, metas: 0 Alumentum, 1 Nitor, 2 Thaumium ingot, 3 Quicksilver, 4 Tallow, 5 Zombie brain (hidden),
 * 6 Amber, 7 Enchanted fabric, 8 Filter, 9 Knowledge fragment, 10 Mirrored glass, 11 Tainted goo, 12 Taint tendril,
 * 13 Label, 14 Salis mundus, 15 Primal charm, 16 Void ingot, 17 Void seed, 18 Gold coin.
 */
public class ItemResource extends Item implements IEssentiaContainerItem {
    /** Late hooks for objects of later stages: Nitor light block (3.5), Alumentum projectile (12.5), aspect orb (12/14). */
    public static Supplier<Block> airyBlock = () -> null;
    public static Function<World, Function<EntityPlayer, Entity>> alumentum = w -> p -> null;
    public static BiConsumer<Entity, Aspect> aspectOrb = (e, a) -> {};

    private static final Aspect[] PRIMALS = {Aspect.AIR, Aspect.EARTH, Aspect.FIRE, Aspect.WATER, Aspect.ORDER, Aspect.ENTROPY};

    @SideOnly(Side.CLIENT)
    public IIcon[] icon;
    @SideOnly(Side.CLIENT)
    public IIcon iconOverlay;

    public ItemResource() {
        setMaxStackSize(64);
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        String[] n = {"alumentum", "nitor", "thaumiumingot", "quicksilver", "tallow", "brain", "amber", "cloth", "filter",
                "knowledgefragment", "mirrorglass", "taint_slime", "taint_tendril", "label", "dust", "charm", "voidingot", "voidseed", "coin"};
        icon = new IIcon[n.length];
        for (int i = 0; i < n.length; i++) icon[i] = ir.registerIcon("thaumcraft4:" + n[i]);
        iconOverlay = ir.registerIcon("thaumcraft4:label_over");
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return icon[Math.min(meta, icon.length - 1)];
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) return;
        for (int a = 0; a <= 18; a++) if (a != 5) items.add(new ItemStack(this, 1, a));
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return super.getTranslationKey() + "." + stack.getMetadata();
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.onUpdate(stack, world, entity, slot, selected);
        if (world.isRemote) return;
        int md = stack.getMetadata();
        if ((md == 11 || md == 12) && entity instanceof EntityLivingBase living && !living.isEntityUndead()
                && TC4Potions.FLUX_TAINT != null && !living.isPotionActive(TC4Potions.FLUX_TAINT)
                && world.rand.nextInt(4321) <= stack.getCount()) {
            living.addPotionEffect(new PotionEffect(TC4Potions.FLUX_TAINT, 120, 0, false, true));
            if (entity instanceof EntityPlayer player) {
                String s = I18n.translateToLocal("tc.taint_item_poison").replace("%s", "§5§o" + stack.getDisplayName() + "§r");
                player.sendMessage(new TextComponentString(s));
                consumeInventoryItem(player, this, md);
            }
        } else if (md == 15) {
            int r = world.rand.nextInt(20000);
            if (stack.hasTagCompound() && stack.getTagCompound().hasKey("blurb")) stack.getTagCompound().removeTag("blurb");
            if (r < 20) {
                aspectOrb.accept(entity, PRIMALS[world.rand.nextInt(6)]);
            } else if (r == 42 && entity instanceof EntityPlayer player
                    && !Knowledge.isResearchComplete(player, "FOCUSPRIMAL") && !Knowledge.isResearchComplete(player, "@FOCUSPRIMAL")) {
                player.sendMessage(new TextComponentString("§5§o" + I18n.translateToLocal("tc.primalcharm.trigger")));
                Knowledge.completeResearch(player, "@FOCUSPRIMAL");
            }
        }
    }

    /** TC4 InventoryUtils.consumeInventoryItem. */
    static void consumeInventoryItem(EntityPlayer player, Item item, int meta) {
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack s = player.inventory.getStackInSlot(i);
            if (!s.isEmpty() && s.getItem() == item && s.getMetadata() == meta) {
                s.shrink(1);
                if (s.isEmpty()) player.inventory.setInventorySlotContents(i, ItemStack.EMPTY);
                return;
            }
        }
    }

    /** Nitor (meta 1) places the TC4 "airy" light block, like an ItemBlock. */
    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        ItemStack stack = player.getHeldItem(hand);
        Block airy = airyBlock.get();
        if (stack.getMetadata() != 1 || airy == null) return EnumActionResult.PASS;
        Block b = world.getBlockState(pos).getBlock();
        if (b == Blocks.SNOW_LAYER && world.getBlockState(pos).getValue(net.minecraft.block.BlockSnow.LAYERS) < 1) {
            facing = EnumFacing.UP;
        } else if (b != Blocks.VINE && b != Blocks.TALLGRASS && b != Blocks.DEADBUSH && !b.isReplaceable(world, pos)) {
            pos = pos.offset(facing);
        }
        if (stack.isEmpty() || !player.canPlayerEdit(pos, facing, stack)) return EnumActionResult.FAIL;
        if (!world.mayPlace(airy, pos, false, facing, player)) return EnumActionResult.FAIL;
        if (!world.setBlockState(pos, com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(airy, 1), 3)) return EnumActionResult.FAIL;
        if (world.getBlockState(pos).getBlock() == airy) airy.onBlockPlacedBy(world, pos, world.getBlockState(pos), player, stack);
        SoundType st = airy.getSoundType(world.getBlockState(pos), world, pos, player);
        world.playSound(null, pos, st.getPlaceSound(), SoundCategory.BLOCKS, (st.getVolume() + 1.0F) / 2.0F, st.getPitch() * 0.8F);
        stack.shrink(1);
        return EnumActionResult.SUCCESS;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (stack.getMetadata() == 0) {
            Entity proj = world.isRemote ? null : alumentum.apply(world).apply(player);
            if (!world.isRemote && proj == null) return new ActionResult<>(EnumActionResult.PASS, stack); // projectile not ported yet
            if (!player.capabilities.isCreativeMode) stack.shrink(1);
            world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS,
                    0.3F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
            if (proj != null) world.spawnEntity(proj);
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        } else if (stack.getMetadata() == 9) {
            if (!player.capabilities.isCreativeMode) stack.shrink(1);
            if (!world.isRemote) {
                for (Aspect a : PRIMALS) Knowledge.addAspectPool(player, a, (short) (world.rand.nextInt(2) + 1));
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> list, ITooltipFlag flag) {
        EntityPlayer player = net.minecraft.client.Minecraft.getMinecraft().player;
        AspectList aspects = getAspects(stack);
        if (aspects != null && aspects.size() > 0) {
            for (Aspect tag : aspects.getAspectsSorted()) {
                list.add(player != null && KnowledgeCap.get(player).hasDiscoveredAspect(tag) ? tag.getName()
                        : I18n.translateToLocal("tc.aspect.unknown"));
            }
        }
        if (stack.getMetadata() == 15 && player != null) {
            Random rand = new Random(stack.hashCode() + player.ticksExisted / 120);
            if (rand.nextInt(200) < 25) list.add("§6" + I18n.translateToLocal("tc.primalcharm." + rand.nextInt(5)));
        }
    }

    @Override
    public AspectList getAspects(ItemStack stack) {
        if (!stack.hasTagCompound()) return null;
        AspectList aspects = new AspectList();
        aspects.readFromNBT(stack.getTagCompound());
        return aspects.size() > 0 ? aspects : null;
    }

    @Override
    public void setAspects(ItemStack stack, AspectList aspects) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        aspects.writeToNBT(stack.getTagCompound());
    }

    @Override
    public int getItemStackLimit(ItemStack stack) {
        return stack.getMetadata() == 15 ? 1 : super.getItemStackLimit(stack);
    }
}
