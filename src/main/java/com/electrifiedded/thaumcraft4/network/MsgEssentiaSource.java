package com.electrifiedded.thaumcraft4.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketFXEssentiaSource: consumer position, offset to the drained container, aspect colour. */
public class MsgEssentiaSource implements IMessage {
    public int x, y, z, color, dx, dy, dz;

    public MsgEssentiaSource() {}
    public MsgEssentiaSource(int x, int y, int z, int dx, int dy, int dz, int color) {
        this.x = x; this.y = y; this.z = z; this.dx = dx; this.dy = dy; this.dz = dz; this.color = color;
    }

    @Override public void toBytes(ByteBuf b) {
        b.writeInt(x); b.writeInt(y); b.writeInt(z); b.writeInt(color); b.writeShort(dx); b.writeShort(dy); b.writeShort(dz);
    }
    @Override public void fromBytes(ByteBuf b) {
        x = b.readInt(); y = b.readInt(); z = b.readInt(); color = b.readInt(); dx = b.readShort(); dy = b.readShort(); dz = b.readShort();
    }

    public static class Handler implements IMessageHandler<MsgEssentiaSource, IMessage> {
        @Override public IMessage onMessage(MsgEssentiaSource m, MessageContext ctx) { ClientHandlers.essentiaSource(m); return null; }
    }
}
