package com.electrifiedded.thaumcraft4.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketFXBlockSparkle: sparkles around a block (color -9999 = random), server -&gt; client. */
public class MsgBlockSparkle implements IMessage {
    public int x, y, z, color;

    public MsgBlockSparkle() {}
    public MsgBlockSparkle(int x, int y, int z, int color) { this.x = x; this.y = y; this.z = z; this.color = color; }

    @Override public void fromBytes(ByteBuf buf) { x = buf.readInt(); y = buf.readInt(); z = buf.readInt(); color = buf.readInt(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeInt(x); buf.writeInt(y); buf.writeInt(z); buf.writeInt(color); }

    /** sendToAllAround(32) like TC4 */
    public static void send(World world, BlockPos pos, int color) {
        TC4Network.CHANNEL.sendToAllAround(new MsgBlockSparkle(pos.getX(), pos.getY(), pos.getZ(), color),
                new NetworkRegistry.TargetPoint(world.provider.getDimension(), pos.getX(), pos.getY(), pos.getZ(), 32.0));
    }

    /** client-side TC4 block event "sparkle" */
    public static void clientSparkle(World world, BlockPos pos, int color) {
        ClientHandlers.blockSparkle(new MsgBlockSparkle(pos.getX(), pos.getY(), pos.getZ(), color));
    }

    public static class Handler implements IMessageHandler<MsgBlockSparkle, IMessage> {
        @Override
        public IMessage onMessage(MsgBlockSparkle m, MessageContext ctx) {
            ClientHandlers.blockSparkle(m);
            return null;
        }
    }
}
