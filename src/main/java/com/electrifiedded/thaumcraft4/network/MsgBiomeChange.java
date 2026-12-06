package com.electrifiedded.thaumcraft4.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketBiomeChange: one biome column changed (taint spread, node aura), server -&gt; client. */
public class MsgBiomeChange implements IMessage {
    public int x, z;
    public short biome;

    public MsgBiomeChange() {}
    public MsgBiomeChange(int x, int z, short biome) { this.x = x; this.z = z; this.biome = biome; }

    @Override public void fromBytes(ByteBuf buf) { x = buf.readInt(); z = buf.readInt(); biome = buf.readShort(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeInt(x); buf.writeInt(z); buf.writeShort(biome); }

    public static class Handler implements IMessageHandler<MsgBiomeChange, IMessage> {
        @Override
        public IMessage onMessage(MsgBiomeChange m, MessageContext ctx) {
            ClientHandlers.biome(m);
            return null;
        }
    }
}
