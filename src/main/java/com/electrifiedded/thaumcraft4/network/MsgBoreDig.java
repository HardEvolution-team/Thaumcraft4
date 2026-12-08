package com.electrifiedded.thaumcraft4.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketBoreDig: the block an Arcane Bore is about to dig (offsets +64 packed in c), server -&gt; client. */
public class MsgBoreDig implements IMessage {
    public int x, y, z, c;

    public MsgBoreDig() {}
    public MsgBoreDig(int x, int y, int z, int c) { this.x = x; this.y = y; this.z = z; this.c = c; }

    @Override public void fromBytes(ByteBuf b) { x = b.readInt(); y = b.readInt(); z = b.readInt(); c = b.readInt(); }
    @Override public void toBytes(ByteBuf b) { b.writeInt(x); b.writeInt(y); b.writeInt(z); b.writeInt(c); }

    public static void send(World w, BlockPos p, int c) {
        TC4Network.CHANNEL.sendToAllAround(new MsgBoreDig(p.getX(), p.getY(), p.getZ(), c),
                new NetworkRegistry.TargetPoint(w.provider.getDimension(), p.getX(), p.getY(), p.getZ(), 64.0));
    }

    public static class Handler implements IMessageHandler<MsgBoreDig, IMessage> {
        @Override
        public IMessage onMessage(MsgBoreDig m, MessageContext ctx) {
            ClientHandlers.boreDig(m);
            return null;
        }
    }
}
