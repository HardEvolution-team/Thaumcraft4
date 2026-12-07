package com.electrifiedded.thaumcraft4.items.baubles;

import baubles.api.BaubleType;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.tiles.TileVisRelay;
import java.text.DecimalFormat;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemAmuletVis: 0 lesser (25 vis), 1 Amulet of Vis Storage (250 vis); feeds the held wand, fills from a nearby vis relay. */
public class ItemAmuletVis extends TC4Bauble {
    private static final DecimalFormat FMT = new DecimalFormat("#######.##");

    public ItemAmuletVis() { super(new int[]{0, 1}, "vis_amulet_lesser", "vis_amulet"); }

    @Override public EnumRarity getRarity(ItemStack s) { return s.getMetadata() == 0 ? EnumRarity.UNCOMMON : EnumRarity.RARE; }
    @Override public BaubleType getBaubleType(ItemStack s) { return BaubleType.AMULET; }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase player) {
        if (player.world.isRemote || player.ticksExisted % 5 != 0) return;
        ItemStack held = player.getHeldItemMainhand();
        if (!held.isEmpty() && held.getItem() instanceof ItemWandCasting wand) {
            for (Aspect aspect : wand.getAspectsWithRoom(held).getAspects()) {
                if (aspect == null || getVis(stack, aspect) <= 0) continue;
                int amt = Math.min(5, wand.getMaxVis(held) - wand.getVis(held, aspect));
                amt = Math.min(amt, getVis(stack, aspect));
                storeVis(stack, aspect, getVis(stack, aspect) - amt);
                wand.storeVis(held, aspect, wand.getVis(held, aspect) + amt); // TC4 read the amulet's NBT here (bug: wand lost vis)
            }
        }
        java.lang.ref.WeakReference<TileVisRelay> ref = TileVisRelay.nearbyPlayers.get(player.getEntityId());
        if (ref != null) {
            TileVisRelay relay = ref.get();
            if (relay != null && relay.getDistanceSq(player.posX, player.posY, player.posZ) < 26.0) {
                for (Aspect aspect : getAspectsWithRoom(stack).getAspects()) {
                    if (aspect == null) continue;
                    int amt = relay.consumeVis(aspect, Math.min(5, getMaxVis(stack) - getVis(stack, aspect)));
                    if (amt > 0) { addRealVis(stack, aspect, amt, true); relay.triggerConsumeEffect(aspect); }
                }
            } else TileVisRelay.nearbyPlayers.remove(player.getEntityId());
        }
    }

    @Override
    public boolean canEquip(ItemStack stack, EntityLivingBase player) {
        return stack.getMetadata() != 1 || !(player instanceof EntityPlayer p) || ThaumcraftApiHelper.isResearchComplete(p, "VISAMULET");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> list, ITooltipFlag flag) {
        if (stack.getMetadata() == 0) list.add(TextFormatting.AQUA + I18n.translateToLocal("item.ItemAmuletVis.text"));
        list.add(TextFormatting.GOLD + I18n.translateToLocal("item.capacity.text") + " " + getMaxVis(stack) / 100);
        if (stack.hasTagCompound())
            for (Aspect a : Aspect.getPrimalAspects())
                if (stack.getTagCompound().hasKey(a.getTag()))
                    list.add(" §" + a.getChatcolor() + a.getName() + "§r x " + FMT.format(stack.getTagCompound().getInteger(a.getTag()) / 100.0F));
    }

    public int getMaxVis(ItemStack s) { return s.getMetadata() == 1 ? 25000 : 2500; }

    public int getVis(ItemStack is, Aspect aspect) {
        return is.hasTagCompound() && is.getTagCompound().hasKey(aspect.getTag()) ? is.getTagCompound().getInteger(aspect.getTag()) : 0;
    }

    public void storeVis(ItemStack is, Aspect aspect, int amount) { is.setTagInfo(aspect.getTag(), new NBTTagInt(amount)); }

    public AspectList getAllVis(ItemStack is) {
        AspectList out = new AspectList();
        for (Aspect a : Aspect.getPrimalAspects()) out.merge(a, getVis(is, a));
        return out;
    }

    public AspectList getAspectsWithRoom(ItemStack is) {
        AspectList out = new AspectList();
        AspectList cur = getAllVis(is);
        for (Aspect a : cur.getAspects()) if (cur.getAmount(a) < getMaxVis(is)) out.add(a, 1);
        return out;
    }

    public boolean consumeAllVis(ItemStack is, EntityPlayer player, AspectList aspects, boolean doit, boolean crafting) {
        if (aspects == null || aspects.size() == 0) return false;
        for (Aspect a : aspects.getAspects()) if (getVis(is, a) < aspects.getAmount(a)) return false;
        if (doit) for (Aspect a : aspects.getAspects()) storeVis(is, a, getVis(is, a) - aspects.getAmount(a));
        return true;
    }

    public int addVis(ItemStack is, Aspect aspect, int amount, boolean doit) {
        return aspect.isPrimal() ? addRealVis(is, aspect, amount * 100, doit) / 100 : 0;
    }

    public int addRealVis(ItemStack is, Aspect aspect, int amount, boolean doit) {
        if (!aspect.isPrimal()) return 0;
        int store = getVis(is, aspect) + amount;
        int left = Math.max(store - getMaxVis(is), 0);
        if (doit) storeVis(is, aspect, Math.min(store, getMaxVis(is)));
        return left;
    }

    /** wires WandManager's amulet hooks (stage 6.1) */
    public static void hook() {
        com.electrifiedded.thaumcraft4.items.wands.WandManager.isVisAmulet = (s, p) -> s.getItem() instanceof ItemAmuletVis;
        com.electrifiedded.thaumcraft4.items.wands.WandManager.amuletConsume = (s, p, c) -> ((ItemAmuletVis) s.getItem()).consumeAllVis(s, p, c, true, true);
    }
}
