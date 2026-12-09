package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.tiles.TileTubeBuffer;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.util.TubeHit;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemResonator: right-click an essentia tube/container side to read its essentia and suction. */
public class ItemResonator extends Item {
    public IIcon icon;
    public ItemResonator() { setMaxStackSize(1); setHasSubtypes(false); setMaxDamage(0); setCreativeTab(TC4Tab.TAB); }
    @SideOnly(Side.CLIENT) public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:resonator"); }
    public IIcon getIconFromDamage(int meta) { return icon; }
    @Override public EnumRarity getRarity(ItemStack stack) { return EnumRarity.UNCOMMON; }
    @Override public boolean hasEffect(ItemStack stack) { return stack.hasTagCompound(); }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, EnumHand hand) {
        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof IEssentiaTransport et)) return EnumActionResult.PASS;
        if (world.isRemote) { player.swingArm(hand); return EnumActionResult.SUCCESS; }
        EnumFacing face = side;
        int sub = TubeHit.subHit(world, player, pos, s -> true);
        if (sub >= 0 && sub < 6) face = EnumFacing.byIndex(sub);
        if (!(tile instanceof TileTubeBuffer) && et.getEssentiaType(face) != null) {
            player.sendMessage(new TextComponentTranslation("tc.resonator1", "" + et.getEssentiaAmount(face), et.getEssentiaType(face).getName()));
        } else if (tile instanceof TileTubeBuffer && ((IAspectContainer) tile).getAspects().size() > 0) {
            for (Aspect a : ((IAspectContainer) tile).getAspects().getAspectsSorted())
                player.sendMessage(new TextComponentTranslation("tc.resonator1", "" + ((IAspectContainer) tile).getAspects().getAmount(a), a.getName()));
        }
        String s = I18n.translateToLocal("tc.resonator3");
        if (et.getSuctionType(face) != null) s = et.getSuctionType(face).getName();
        player.sendMessage(new TextComponentTranslation("tc.resonator2", "" + et.getSuctionAmount(face), s));
        TC4Sounds.at(world, pos.getX(), pos.getY(), pos.getZ(), "alembicknock", 0.5F, 1.9F + world.rand.nextFloat() * 0.1F);
        return EnumActionResult.SUCCESS;
    }
}
