package com.electrifiedded.thaumcraft4.network;

import com.electrifiedded.thaumcraft4.items.armor.Hover;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketFlyToServer: the Thaumostatic Harness hover state of the sending player. */
public class MsgFlyToServer implements IMessage {
    public boolean hover;

    public MsgFlyToServer() {}
    public MsgFlyToServer(boolean hover) { this.hover = hover; }

    @Override public void fromBytes(ByteBuf b) { hover = b.readBoolean(); }
    @Override public void toBytes(ByteBuf b) { b.writeBoolean(hover); }

    public static class Handler implements IMessageHandler<MsgFlyToServer, IMessage> {
        @Override
        public IMessage onMessage(MsgFlyToServer m, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> Hover.setHover(p.getEntityId(), m.hover));
            return null;
        }
    }
}
