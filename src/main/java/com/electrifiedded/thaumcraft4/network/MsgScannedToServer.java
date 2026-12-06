package com.electrifiedded.thaumcraft4.network;

import com.electrifiedded.thaumcraft4.api.research.ScanResult;
import com.electrifiedded.thaumcraft4.items.ItemThaumometer;
import com.electrifiedded.thaumcraft4.research.ScanManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/**
 * TC4 PacketScannedToServer: the client finished a Thaumometer scan, the server completes it. Unlike TC4 the sender
 * is the scanning player (not a client-chosen entity id), it must hold a Thaumometer and scanned entities must be near.
 */
public class MsgScannedToServer implements IMessage {
    public byte type;
    public int id, md, entityId;
    public String phenomena = "";

    public MsgScannedToServer() {}

    public MsgScannedToServer(ScanResult scan) {
        type = scan.type;
        id = scan.id;
        md = scan.meta;
        entityId = scan.entity == null ? 0 : scan.entity.getEntityId();
        phenomena = scan.phenomena == null ? "" : scan.phenomena;
    }

    @Override public void fromBytes(ByteBuf buf) { type = buf.readByte(); id = buf.readInt(); md = buf.readInt(); entityId = buf.readInt(); phenomena = ByteBufUtils.readUTF8String(buf); }
    @Override public void toBytes(ByteBuf buf) { buf.writeByte(type); buf.writeInt(id); buf.writeInt(md); buf.writeInt(entityId); ByteBufUtils.writeUTF8String(buf, phenomena); }

    public static class Handler implements IMessageHandler<MsgScannedToServer, IMessage> {
        @Override
        public IMessage onMessage(MsgScannedToServer m, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> {
                if (!(p.getHeldItemMainhand().getItem() instanceof ItemThaumometer) && !(p.getHeldItemOffhand().getItem() instanceof ItemThaumometer)) return;
                Entity e = m.entityId != 0 ? p.world.getEntityByID(m.entityId) : null;
                if (m.type == 2 && (e == null || e.getDistanceSq(p) > 16 * 16)) return;
                ScanManager.completeScan(p, new ScanResult(m.type, m.id, m.md, e, m.phenomena), "@");
            });
            return null;
        }
    }
}
