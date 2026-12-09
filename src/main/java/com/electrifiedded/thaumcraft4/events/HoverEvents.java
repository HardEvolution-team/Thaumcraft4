package com.electrifiedded.thaumcraft4.events;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.items.armor.Hover;
import com.electrifiedded.thaumcraft4.items.armor.ItemHoverHarness;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** TC4 EventHandlerEntity hover bits: no flying in the Outer Lands, hover ends with the harness, 5x break speed while hovering. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class HoverEvents {
    private HoverEvents() {}

    @SubscribeEvent
    public static void livingTick(LivingEvent.LivingUpdateEvent e) {
        if (!(e.getEntity() instanceof EntityPlayer player)) return;
        int id = player.getEntityId();
        if (player.world.provider.getDimension() == TC4Config.dimensionOuterId && !player.capabilities.isCreativeMode
                && player.ticksExisted % 20 == 0 && (player.capabilities.isFlying || Hover.getHover(id))) {
            player.capabilities.isFlying = false;
            Hover.setHover(id, false);
            if (!player.world.isRemote) {
                TextComponentTranslation t = new TextComponentTranslation("tc.break.fly");
                t.getStyle().setItalic(true).setColor(TextFormatting.GRAY);
                player.sendMessage(t);
            }
        }
        if (Hover.getHover(id) && !(player.inventory.armorInventory.get(2).getItem() instanceof ItemHoverHarness)) {
            Hover.setHover(id, false);
            if (!player.capabilities.isCreativeMode) player.capabilities.isFlying = false;
        }
    }

    @SubscribeEvent
    public static void breakSpeed(PlayerEvent.BreakSpeed e) {
        if (!e.getEntityPlayer().onGround && Hover.getHover(e.getEntityPlayer().getEntityId())) e.setNewSpeed(e.getOriginalSpeed() * 5.0F);
    }
}
