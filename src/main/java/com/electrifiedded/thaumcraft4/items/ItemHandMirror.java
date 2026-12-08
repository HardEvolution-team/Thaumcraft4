package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.Thaumcraft4;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileMirror;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** TC4 ItemHandMirror: bind it to an item mirror, then right-click to drop a stack through the GUI slot into that mirror's spot. */
public class ItemHandMirror extends Item {
    public static final int GUI_HAND_MIRROR = 16;
    @SideOnly(Side.CLIENT) public IIcon icon;

    public ItemHandMirror() {
        setMaxStackSize(1);
        setHasSubtypes(false);
        setMaxDamage(0);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT) public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:mirrorhand"); }
    @SideOnly(Side.CLIENT) public IIcon getIconFromDamage(int meta) { return icon; }

    @Override public EnumRarity getRarity(ItemStack stack) { return EnumRarity.UNCOMMON; }
    @Override public boolean hasEffect(ItemStack stack) { return stack.hasTagCompound(); }

    private static TextComponentTranslation msg(String key) {
        TextComponentTranslation t = new TextComponentTranslation(key);
        t.getStyle().setColor(net.minecraft.util.text.TextFormatting.DARK_PURPLE).setItalic(true);
        return t;
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, EnumHand hand) {
        if (world.getBlockState(pos).getBlock() != ConfigBlocks.blockMirror) return EnumActionResult.PASS;
        if (world.isRemote) { player.swingArm(hand); return EnumActionResult.PASS; }
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileMirror) {
            ItemStack stack = player.getHeldItem(hand);
            stack.setTagInfo("linkX", new NBTTagInt(pos.getX()));
            stack.setTagInfo("linkY", new NBTTagInt(pos.getY()));
            stack.setTagInfo("linkZ", new NBTTagInt(pos.getZ()));
            stack.setTagInfo("linkDim", new NBTTagInt(world.provider.getDimension()));
            stack.setTagInfo("dimname", new NBTTagString(world.provider.getDimensionType().getName()));
            TC4Sounds.atEntityPos(world, pos, "jar", 1.0F, 2.0F);
            player.sendMessage(msg("tc.handmirrorlinked"));
            player.inventoryContainer.detectAndSendChanges();
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote && stack.hasTagCompound() && hand == EnumHand.MAIN_HAND) {
            NBTTagCompound t = stack.getTagCompound();
            World tw = world.getMinecraftServer().getWorld(t.getInteger("linkDim"));
            if (tw == null) return new ActionResult<>(EnumActionResult.PASS, stack);
            if (!(tw.getTileEntity(new BlockPos(t.getInteger("linkX"), t.getInteger("linkY"), t.getInteger("linkZ"))) instanceof TileMirror)) {
                stack.setTagCompound(null);
                TC4Sounds.atEntity(player, "zap", 1.0F, 0.8F);
                player.sendMessage(msg("tc.handmirrorerror"));
                return new ActionResult<>(EnumActionResult.PASS, stack);
            }
            player.openGui(Thaumcraft4.instance, GUI_HAND_MIRROR, world, MathHelper.floor(player.posX), MathHelper.floor(player.posY), MathHelper.floor(player.posZ));
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> list, ITooltipFlag flag) {
        if (stack.hasTagCompound()) {
            NBTTagCompound t = stack.getTagCompound();
            list.add(net.minecraft.client.resources.I18n.format("tc.handmirrorlinkedto") + " " + t.getInteger("linkX") + "," + t.getInteger("linkY") + ","
                    + t.getInteger("linkZ") + " in " + t.getString("dimname"));
        }
    }

    /** drops a stack at the partner mirror (called from the container); false (and the mirror forgets its target) when that mirror is gone */
    public static boolean transport(ItemStack mirror, ItemStack items, EntityPlayer player, World world) {
        if (!mirror.hasTagCompound()) return false;
        NBTTagCompound t = mirror.getTagCompound();
        int lx = t.getInteger("linkX"), ly = t.getInteger("linkY"), lz = t.getInteger("linkZ");
        World tw = world.getMinecraftServer().getWorld(t.getInteger("linkDim"));
        if (tw == null) return false;
        BlockPos lp = new BlockPos(lx, ly, lz);
        if (tw.getTileEntity(lp) instanceof TileMirror) {
            EnumFacing f = EnumFacing.byIndex(com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.meta(tw, lp) % 6);
            EntityItem e = new EntityItem(tw, lx + 0.5 - f.getXOffset() * 0.3, ly + 0.5 - f.getYOffset() * 0.3, lz + 0.5 - f.getZOffset() * 0.3, items.copy());
            e.motionX = f.getXOffset() * 0.15F;
            e.motionY = f.getYOffset() * 0.15F;
            e.motionZ = f.getZOffset() * 0.15F;
            e.timeUntilPortal = 20;
            tw.spawnEntity(e);
            TC4Sounds.atEntity(player, "mob.endermen.portal", 0.1F, 1.0F);
            tw.addBlockEvent(lp, ConfigBlocks.blockMirror, 1, 0);
            return true;
        }
        mirror.setTagCompound(null);
        TC4Sounds.atEntity(player, "zap", 1.0F, 0.8F);
        player.sendMessage(msg("tc.handmirrorerror"));
        return false;
    }
}
