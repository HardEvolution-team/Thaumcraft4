package com.electrifiedded.thaumcraft4.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketFXVisDrain: green sparkle from a drained vis node (x2,y2,z2) to the drainer (x,y,z). */
public class MsgVisDrain implements IMessage {
    public int x, y, z, dx, dy, dz, color;

    public MsgVisDrain() {}
    public MsgVisDrain(int x, int y, int z, int x2, int y2, int z2, int color) {
        this.x = x; this.y = y; this.z = z; this.color = color;
        dx = x2 - x; dy = y2 - y; dz = z2 - z;
    }

    @Override public void toBytes(ByteBuf b) {
        b.writeInt(x); b.writeInt(y); b.writeInt(z); b.writeByte(color); b.writeShort(dx); b.writeShort(dy); b.writeShort(dz);
    }
    @Override public void fromBytes(ByteBuf b) {
        x = b.readInt(); y = b.readInt(); z = b.readInt(); color = b.readByte(); dx = b.readShort(); dy = b.readShort(); dz = b.readShort();
    }

    public static class Handler implements IMessageHandler<MsgVisDrain, IMessage> {
        @Override public IMessage onMessage(MsgVisDrain m, MessageContext ctx) { ClientHandlers.visDrain(m); return null; }
    }
}
