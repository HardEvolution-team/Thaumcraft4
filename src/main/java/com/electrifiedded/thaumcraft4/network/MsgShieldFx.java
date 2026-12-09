package com.electrifiedded.thaumcraft4.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketFXShield: runic shield bubble around an entity that absorbed a hit. */
public class MsgShieldFx implements IMessage {
    public int entity;
    public MsgShieldFx() {}
    public MsgShieldFx(int entity) { this.entity = entity; }
    @Override public void fromBytes(ByteBuf buf) { entity = buf.readInt(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeInt(entity); }

    public static class Handler implements IMessageHandler<MsgShieldFx, IMessage> {
        @Override public IMessage onMessage(MsgShieldFx m, MessageContext ctx) {
            ClientHandlers.shieldFx(m.entity);
            return null;
        }
    }
}
