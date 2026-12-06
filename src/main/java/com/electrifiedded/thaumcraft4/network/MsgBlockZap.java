package com.electrifiedded.thaumcraft4.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketFXBlockZap: a lightning bolt between two points, server -&gt; client. */
public class MsgBlockZap implements IMessage {
    public float x, y, z, tx, ty, tz;

    public MsgBlockZap() {}
    public MsgBlockZap(float x, float y, float z, float tx, float ty, float tz) { this.x = x; this.y = y; this.z = z; this.tx = tx; this.ty = ty; this.tz = tz; }

    @Override public void fromBytes(ByteBuf b) { x = b.readFloat(); y = b.readFloat(); z = b.readFloat(); tx = b.readFloat(); ty = b.readFloat(); tz = b.readFloat(); }
    @Override public void toBytes(ByteBuf b) { b.writeFloat(x); b.writeFloat(y); b.writeFloat(z); b.writeFloat(tx); b.writeFloat(ty); b.writeFloat(tz); }

    public static void send(World w, float x, float y, float z, float tx, float ty, float tz) {
        TC4Network.CHANNEL.sendToAllAround(new MsgBlockZap(x, y, z, tx, ty, tz),
                new NetworkRegistry.TargetPoint(w.provider.getDimension(), x, y, z, 32.0));
    }

    public static class Handler implements IMessageHandler<MsgBlockZap, IMessage> {
        @Override
        public IMessage onMessage(MsgBlockZap m, MessageContext ctx) {
            ClientHandlers.blockZap(m);
            return null;
        }
    }
}
