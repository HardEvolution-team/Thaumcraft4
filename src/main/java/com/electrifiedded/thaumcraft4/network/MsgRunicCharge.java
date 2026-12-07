package com.electrifiedded.thaumcraft4.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketRunicCharge: current/max runic shield of a player (for the HUD bar). */
public class MsgRunicCharge implements IMessage {
    public int id, max;
    public short amount;

    public MsgRunicCharge() {}
    public MsgRunicCharge(int id, short amount, int max) { this.id = id; this.amount = amount; this.max = max; }

    @Override public void fromBytes(ByteBuf b) { id = b.readInt(); amount = b.readShort(); max = b.readInt(); }
    @Override public void toBytes(ByteBuf b) { b.writeInt(id); b.writeShort(amount); b.writeInt(max); }

    public static class Handler implements IMessageHandler<MsgRunicCharge, IMessage> {
        @Override
        public IMessage onMessage(MsgRunicCharge m, MessageContext ctx) {
            ClientHandlers.runicCharge(m.id, m.amount, m.max);
            return null;
        }
    }
}
