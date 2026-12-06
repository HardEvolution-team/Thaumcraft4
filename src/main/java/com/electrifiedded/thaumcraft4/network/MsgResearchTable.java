package com.electrifiedded.thaumcraft4.network;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.container.ContainerResearchTable;
import com.electrifiedded.thaumcraft4.tiles.TileResearchTable;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/**
 * TC4 PacketAspectPlaceToServer (op 0: place/erase at q,r) and PacketAspectCombinationToServer (op 1: combine a1+a2).
 * The sender is the player (no entity/dimension ids from the client) and must have this table's GUI open.
 */
public class MsgResearchTable implements IMessage {
    public byte op;
    public BlockPos pos = BlockPos.ORIGIN;
    public byte q, r;
    public String a1 = "", a2 = "";

    public MsgResearchTable() {}

    public static MsgResearchTable place(BlockPos pos, int q, int r, Aspect a) {
        MsgResearchTable m = new MsgResearchTable();
        m.op = 0; m.pos = pos; m.q = (byte) q; m.r = (byte) r; m.a1 = a == null ? "" : a.getTag();
        return m;
    }

    public static MsgResearchTable combine(BlockPos pos, Aspect a1, Aspect a2) {
        MsgResearchTable m = new MsgResearchTable();
        m.op = 1; m.pos = pos; m.a1 = a1.getTag(); m.a2 = a2.getTag();
        return m;
    }

    @Override
    public void fromBytes(ByteBuf b) {
        op = b.readByte(); pos = BlockPos.fromLong(b.readLong()); q = b.readByte(); r = b.readByte();
        a1 = ByteBufUtils.readUTF8String(b); a2 = ByteBufUtils.readUTF8String(b);
    }

    @Override
    public void toBytes(ByteBuf b) {
        b.writeByte(op); b.writeLong(pos.toLong()); b.writeByte(q); b.writeByte(r);
        ByteBufUtils.writeUTF8String(b, a1); ByteBufUtils.writeUTF8String(b, a2);
    }

    public static class Handler implements IMessageHandler<MsgResearchTable, IMessage> {
        @Override
        public IMessage onMessage(MsgResearchTable m, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> {
                if (!(p.openContainer instanceof ContainerResearchTable c) || !c.tileEntity.getPos().equals(m.pos)) return;
                TileResearchTable t = c.tileEntity;
                if (m.op == 0) {
                    t.placeAspect(m.q, m.r, m.a1.isEmpty() ? null : Aspect.getAspect(m.a1), p);
                } else if (m.op == 1) {
                    Aspect x = Aspect.getAspect(m.a1), y = Aspect.getAspect(m.a2);
                    if (x != null && y != null) t.combine(p, x, y);
                }
            });
            return null;
        }
    }
}
