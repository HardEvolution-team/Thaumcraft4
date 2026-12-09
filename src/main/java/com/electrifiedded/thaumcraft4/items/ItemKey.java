package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.tiles.TileOwned;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/**
 * TC4 ItemKey: 0 iron / 1 gold key. An unlinked key used by the owner (or a gold key holder) on an arcane door / arcane pressure plate-ish
 * warded device links itself to it; a linked key used by someone else adds them to the access list (iron: door and both halves, gold: gold access).
 */
public class ItemKey extends Item {
    public IIcon iconIron, iconGold;

    public ItemKey() {
        setMaxStackSize(64);
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        iconIron = ir.registerIcon("thaumcraft4:keyiron");
        iconGold = ir.registerIcon("thaumcraft4:keygold");
    }

    public IIcon getIconFromDamage(int meta) { return meta == 0 ? iconIron : iconGold; }

    @Override public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) { items.add(new ItemStack(this, 1, 0)); items.add(new ItemStack(this, 1, 1)); }
    }

    @Override public String getTranslationKey(ItemStack stack) { return super.getTranslationKey() + "." + stack.getMetadata(); }
    @Override public boolean hasEffect(ItemStack stack) { return stack.hasTagCompound(); }
    @Override public EnumRarity getRarity(ItemStack stack) { return EnumRarity.UNCOMMON; }

    private static void say(EntityPlayer p, String key, String extra) {
        p.sendMessage(new TextComponentString("§5§o" + I18n.translateToLocal(key) + extra));
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        IBlockState st = world.getBlockState(pos);
        Block bi = st.getBlock();
        boolean door = bi == ConfigBlocks.blockArcaneDoor;
        if (!door && !(bi == ConfigBlocks.blockWoodenDevice && (LegacyMetaBlock.meta(st) == 2 || LegacyMetaBlock.meta(st) == 3))) return EnumActionResult.PASS;
        int mod = 0, mod2 = 1;
        byte type = 0;
        if (door) {
            if (st.getValue(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.UPPER) { mod = -1; mod2 = 0; }
        } else type = 1;
        BlockPos tp = pos.up(mod);
        String loc = pos.getX() + "," + tp.getY() + "," + pos.getZ();
        TileEntity tile = world.getTileEntity(tp);
        if (!(tile instanceof TileOwned owned)) return world.isRemote ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
        String name = player.getName();
        int meta = stack.getMetadata();
        if (!stack.hasTagCompound()) {
            if (name.equals(owned.owner) || (owned.accessList.contains("1" + name) && meta == 0)) {
                ItemStack linked = new ItemStack(ConfigItems.itemKey, 1, meta);
                linked.setTagInfo("location", new NBTTagString(loc));
                linked.setTagInfo("type", new NBTTagByte(type));
                if (!player.inventory.addItemStackToInventory(linked) && !world.isRemote)
                    world.spawnEntity(new EntityItem(world, player.posX, player.posY, player.posZ, linked));
                if (!player.capabilities.isCreativeMode) stack.shrink(1);
                if (!world.isRemote) {
                    say(player, type == 0 ? "tc.key1" : "tc.key2", "");
                    TC4Sounds.at(world, pos.getX(), pos.getY(), pos.getZ(), "key", 1.0F, 0.9F);
                }
                player.swingArm(hand);
            }
        } else if (!name.equals(owned.owner) && !owned.accessList.contains(meta + name) && !owned.accessList.contains("1" + name)
                && loc.equals(stack.getTagCompound().getString("location"))) {
            owned.accessList.add(meta + name);
            if (type == 0 && world.getTileEntity(pos.up(mod2)) instanceof TileOwned t2) {
                t2.accessList.add(meta + name);
                t2.markDirty();
                world.notifyBlockUpdate(pos.up(mod2), world.getBlockState(pos.up(mod2)), world.getBlockState(pos.up(mod2)), 3);
            }
            owned.markDirty();
            world.notifyBlockUpdate(tp, world.getBlockState(tp), world.getBlockState(tp), 3);
            if (!world.isRemote) {
                say(player, type == 0 ? "tc.key3" : "tc.key5", meta == 0 ? "" : I18n.translateToLocal(type == 0 ? "tc.key4" : "tc.key6"));
                TC4Sounds.at(world, pos.getX(), pos.getY(), pos.getZ(), "key", 1.0F, 1.1F);
            }
            if (!player.capabilities.isCreativeMode) stack.shrink(1);
            player.swingArm(hand);
        } else if (!world.isRemote) {
            say(player, !loc.equals(stack.getTagCompound().getString("location")) ? "tc.key7" : "tc.key8", "");
        }
        return world.isRemote ? EnumActionResult.SUCCESS : EnumActionResult.SUCCESS;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> list, ITooltipFlag flag) {
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey("location")) {
            String location = stack.getTagCompound().getString("location");
            try { String[] ss = location.split(","); location = "x " + ss[0] + ", z " + ss[2] + ", y " + ss[1]; } catch (Exception ignored) {}
            byte type = stack.getTagCompound().getByte("type");
            list.add("§5§o" + I18n.translateToLocal("tc.key9"));
            list.add("§5§o" + I18n.translateToLocal(type == 0 ? "tc.key10" : "tc.key11"));
            list.add("§5§o" + location);
        }
    }
}
