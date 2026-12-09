package com.electrifiedded.thaumcraft4.network;

import com.electrifiedded.thaumcraft4.entities.golems.ItemGolemBell;
import com.electrifiedded.thaumcraft4.items.equipment.ItemElementalShovel;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.items.wands.WandManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketItemKeyToServer: key 0 = golem bell reset, key 1 = wand architect toggle / elemental shovel orientation. */
public class MsgItemKey implements IMessage {
    public byte key;

    public MsgItemKey() {}
    public MsgItemKey(int key) { this.key = (byte) key; }

    @Override public void fromBytes(ByteBuf b) { key = b.readByte(); }
    @Override public void toBytes(ByteBuf b) { b.writeByte(key); }

    public static class Handler implements IMessageHandler<MsgItemKey, IMessage> {
        @Override
        public IMessage onMessage(MsgItemKey m, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> {
                ItemStack held = p.getHeldItemMainhand();
                if (held.isEmpty()) return;
                if (m.key == 0 && held.getItem() instanceof ItemGolemBell) ItemGolemBell.resetMarkers(held, p.world, p);
                if (m.key == 1 && held.getItem() instanceof ItemWandCasting) WandManager.toggleMisc(held, p.world, p);
                if (m.key == 1 && held.getItem() instanceof ItemElementalShovel) ItemElementalShovel.setOrientation(held, (byte) (ItemElementalShovel.getOrientation(held) + 1));
            });
            return null;
        }
    }
}
