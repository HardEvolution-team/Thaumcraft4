package com.electrifiedded.thaumcraft4.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketMiscEvent: 0 warp event (vignette + heartbeat), 1 mist (long fog), 2 short mist. */
public class MsgMiscEvent implements IMessage {
    public static final short WARP_EVENT = 0, MIST_EVENT = 1, MIST_EVENT_SHORT = 2;
    public short type;

    public MsgMiscEvent() {}
    public MsgMiscEvent(short type) { this.type = type; }

    @Override public void fromBytes(ByteBuf buf) { type = buf.readShort(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeShort(type); }

    public static class Handler implements IMessageHandler<MsgMiscEvent, IMessage> {
        @Override
        public IMessage onMessage(MsgMiscEvent m, MessageContext ctx) {
            ClientHandlers.miscEvent(m.type);
            return null;
        }
    }
}
