package com.electrifiedded.thaumcraft4.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketFXInfusionSource: the matrix at (x,y,z) pulls from the pedestal at -(dx,dy,dz) (or from entity id), server -&gt; client. */
public class MsgInfusionSource implements IMessage {
    public int x, y, z, dx, dy, dz, entity;

    public MsgInfusionSource() {}
    public MsgInfusionSource(BlockPos m, int dx, int dy, int dz, int entity) {
        x = m.getX(); y = m.getY(); z = m.getZ(); this.dx = dx; this.dy = dy; this.dz = dz; this.entity = entity;
    }

    @Override public void fromBytes(ByteBuf b) { x = b.readInt(); y = b.readInt(); z = b.readInt(); dx = b.readInt(); dy = b.readInt(); dz = b.readInt(); entity = b.readInt(); }
    @Override public void toBytes(ByteBuf b) { b.writeInt(x); b.writeInt(y); b.writeInt(z); b.writeInt(dx); b.writeInt(dy); b.writeInt(dz); b.writeInt(entity); }

    public static void send(World w, BlockPos matrix, BlockPos pedestal, int entity) {
        TC4Network.CHANNEL.sendToAllAround(new MsgInfusionSource(matrix, matrix.getX() - pedestal.getX(), matrix.getY() - pedestal.getY(),
                        matrix.getZ() - pedestal.getZ(), entity),
                new NetworkRegistry.TargetPoint(w.provider.getDimension(), matrix.getX(), matrix.getY(), matrix.getZ(), 32.0));
    }

    public static class Handler implements IMessageHandler<MsgInfusionSource, IMessage> {
        @Override
        public IMessage onMessage(MsgInfusionSource m, MessageContext ctx) {
            ClientHandlers.infusionSource(m);
            return null;
        }
    }
}
