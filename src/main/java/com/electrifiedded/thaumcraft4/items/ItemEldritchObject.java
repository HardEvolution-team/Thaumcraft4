package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.nodes.NodeModifier;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import com.electrifiedded.thaumcraft4.tiles.TileNode;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** TC4 ItemEldritchObject: 0 eldritch eye, 1 crimson rites, 2 runed tablet, 3 primordial pearl, 4 obelisk placer (creative). */
public class ItemEldritchObject extends Item {
    @SideOnly(Side.CLIENT) public IIcon[] icon;

    public ItemEldritchObject() {
        setMaxStackSize(1);
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        String[] n = {"eldritch_object", "crimson_rites", "eldritch_object_2", "eldritch_object_3", "ob_placer"};
        icon = new IIcon[5];
        for (int i = 0; i < 5; i++) icon[i] = ir.registerIcon("thaumcraft4:" + n[i]);
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int dmg) { return icon[dmg < icon.length ? dmg : 0]; }

    @Override public String getTranslationKey(ItemStack stack) { return super.getTranslationKey() + "." + stack.getMetadata(); }

    @Override
    public void getSubItems(CreativeTabs tab, net.minecraft.util.NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) return;
        for (int i = 0; i < 5; i++) items.add(new ItemStack(this, 1, i));
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return switch (stack.getMetadata()) { case 2 -> EnumRarity.RARE; case 3 -> EnumRarity.EPIC; default -> EnumRarity.UNCOMMON; };
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> list, ITooltipFlag flag) {
        String d = TextFormatting.DARK_PURPLE.toString();
        switch (stack.getMetadata()) {
            case 0 -> list.add(d + I18n.translateToLocal("item.ItemEldritchObject.text.1"));
            case 1 -> { list.add(d + I18n.translateToLocal("item.ItemEldritchObject.text.2")); list.add(TextFormatting.DARK_BLUE + I18n.translateToLocal("item.ItemEldritchObject.text.3")); }
            case 2 -> list.add(d + I18n.translateToLocal("item.ItemEldritchObject.text.4"));
            case 3 -> { list.add(d + I18n.translateToLocal("item.ItemEldritchObject.text.5")); list.add(d + I18n.translateToLocal("item.ItemEldritchObject.text.6")); }
            case 4 -> list.add("§oCreative Mode Only");
            default -> { }
        }
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote && stack.getMetadata() == 1 && !Knowledge.isResearchComplete(player, "CRIMSON")) {
            Knowledge.completeResearch(player, "CRIMSON");
            com.electrifiedded.thaumcraft4.util.TC4Sounds.atEntity(player, "learn", 0.75F, 1.0F);
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        if (stack.getMetadata() != 3) {
            if (side == EnumFacing.UP && stack.getMetadata() == 4) {
                player.swingArm(hand);
                for (int a = 1; a <= 6; a++) if (!world.isAirBlock(pos.up(a))) return EnumActionResult.PASS;
                world.setBlockState(pos.up(1), LegacyMetaBlock.state(ConfigBlocks.blockEldritch, 0), 3);
                world.setBlockState(pos.up(3), LegacyMetaBlock.state(ConfigBlocks.blockEldritch, 1), 3);
                for (int a = 4; a <= 7; a++) world.setBlockState(pos.up(a), LegacyMetaBlock.state(ConfigBlocks.blockEldritch, 2), 3);
                return world.isRemote ? EnumActionResult.PASS : EnumActionResult.SUCCESS;
            }
            return EnumActionResult.PASS;
        }
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileNode node) {
            player.swingArm(hand);
            if (!world.isRemote) {
                stack.shrink(1);
                boolean research = Knowledge.isResearchComplete(player, "PRIMNODE");
                for (Aspect ax : node.getAspects().getAspects()) {
                    int m = node.getNodeVisBase(ax);
                    if (!ax.isPrimal()) {
                        if (world.rand.nextBoolean()) node.setNodeVisBase(ax, (short) (m - 1));
                    } else {
                        m = m - 2 + world.rand.nextInt(research ? 9 : 6);
                        node.setNodeVisBase(ax, (short) m);
                    }
                }
                for (Aspect ax : Aspect.getPrimalAspects()) {
                    int m = node.getNodeVisBase(ax);
                    int r = world.rand.nextInt(research ? 4 : 3);
                    if (r > 0 && r > m) { node.setNodeVisBase(ax, (short) r); node.addToContainer(ax, 1); }
                }
                if (node.getNodeModifier() == NodeModifier.FADING && world.rand.nextBoolean()) node.setNodeModifier(NodeModifier.PALE);
                else if (node.getNodeModifier() == NodeModifier.PALE && world.rand.nextBoolean()) node.setNodeModifier(null);
                else if (node.getNodeModifier() == null && world.rand.nextInt(5) == 0) node.setNodeModifier(NodeModifier.BRIGHT);
                world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
                node.markDirty();
                world.createExplosion(null, x + 0.5, y + 1.5, z + 0.5, 3.0F + world.rand.nextFloat() * (research ? 3 : 5), true);
                for (int i = 0; i < 33; i++) {
                    BlockPos q = new BlockPos(x + world.rand.nextInt(6) - world.rand.nextInt(6), y + world.rand.nextInt(6) - world.rand.nextInt(6), z + world.rand.nextInt(6) - world.rand.nextInt(6));
                    if (world.isAirBlock(q))
                        world.setBlockState(q, LegacyMetaBlock.state(q.getY() < y ? ConfigBlocks.blockFluxGoo : ConfigBlocks.blockFluxGas, 8), 3);
                }
                return EnumActionResult.SUCCESS;
            }
        }
        return EnumActionResult.PASS;
    }
}
