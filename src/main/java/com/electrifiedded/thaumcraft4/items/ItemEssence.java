package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileAlembic;
import com.electrifiedded.thaumcraft4.tiles.TileJarFillable;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemEssence: empty phial (meta 0) / phial of 8 essentia (meta 1); fills from alembics and jars, empties into jars. */
public class ItemEssence extends ItemCrystalEssence {
    @SideOnly(Side.CLIENT) public IIcon iconOverlay;

    @SideOnly(Side.CLIENT) @Override
    public void registerIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:phial");
        iconOverlay = ir.registerIcon("thaumcraft4:essence");
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int meta, int pass) { return meta != 0 && pass != 0 ? iconOverlay : icon; }

    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() { return true; }

    @SideOnly(Side.CLIENT) @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        if (stack.getMetadata() == 0 || pass == 0) return 0xFFFFFF;
        AspectList al = getAspects(stack);
        return stack.getMetadata() == 1 && al != null ? al.getAspects()[0].getColor() : 0xFFFFFF;
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) return;
        items.add(new ItemStack(this, 1, 0));
        for (Aspect tag : Aspect.aspects.values()) {
            ItemStack i = new ItemStack(this, 1, 1);
            setAspects(i, new AspectList().add(tag, 8));
            items.add(i);
        }
    }

    @Override public String getTranslationKey(ItemStack stack) { return super.getTranslationKey() + "." + stack.getMetadata(); }
    @Override public void onUpdate(ItemStack stack, World world, net.minecraft.entity.Entity e, int slot, boolean held) {}
    @Override public void onCreated(ItemStack stack, World world, EntityPlayer p) {}

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        TileEntity te = world.getTileEntity(pos);
        if (stack.getMetadata() == 0 && te instanceof TileAlembic a && a.amount >= 8 && a.aspect != null) {
            if (world.isRemote) { player.swingArm(hand); return EnumActionResult.PASS; }
            Aspect asp = a.aspect;
            if (a.takeFromContainer(asp, 8)) return give(player, world, pos, stack, filled(asp));
        }
        if (stack.getMetadata() == 0 && te instanceof TileJarFillable j && isFillJar(world, pos) && j.amount >= 8 && j.aspect != null) {
            if (world.isRemote) { player.swingArm(hand); return EnumActionResult.PASS; }
            Aspect asp = Aspect.getAspect(j.aspect.getTag());
            if (j.takeFromContainer(asp, 8)) return give(player, world, pos, stack, filled(asp));
        }
        AspectList al = getAspects(stack);
        if (al != null && al.size() == 1 && stack.getMetadata() != 0 && te instanceof TileJarFillable j && isFillJar(world, pos)) {
            Aspect aspect = al.getAspects()[0];
            if (j.amount <= j.maxAmount - 8 && j.doesContainerAccept(aspect)) {
                if (world.isRemote) { player.swingArm(hand); return EnumActionResult.PASS; }
                if (j.addToContainer(aspect, 8) == 0) {
                    world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
                    j.markDirty();
                    return give(player, world, pos, stack, new ItemStack(this, 1, 0));
                }
            }
        }
        return EnumActionResult.PASS;
    }

    private static boolean isFillJar(World world, BlockPos pos) {
        int md = world.getBlockState(pos).getBlock().getMetaFromState(world.getBlockState(pos));
        return world.getBlockState(pos).getBlock() == ConfigBlocks.blockJar && (md == 0 || md == 3);
    }

    private ItemStack filled(Aspect asp) {
        ItemStack phial = new ItemStack(this, 1, 1);
        setAspects(phial, new AspectList().add(asp, 8));
        return phial;
    }

    private static EnumActionResult give(EntityPlayer player, World world, BlockPos pos, ItemStack used, ItemStack out) {
        used.shrink(1);
        if (!player.inventory.addItemStackToInventory(out))
            world.spawnEntity(new EntityItem(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, out));
        world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_GENERIC_SWIM, SoundCategory.PLAYERS, 0.25F, 1.0F);
        player.inventoryContainer.detectAndSendChanges();
        return EnumActionResult.SUCCESS;
    }
}
