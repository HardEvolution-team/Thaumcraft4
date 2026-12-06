package com.electrifiedded.thaumcraft4.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** test/admin: opens a research's Thaumonomicon pages on the client (`/tc4research <p> book <key> [page]`). */
public class MsgOpenBook implements IMessage {
    public String key;
    public int page;

    public MsgOpenBook() {}
    public MsgOpenBook(String key, int page) { this.key = key; this.page = page; }

    @Override public void fromBytes(ByteBuf buf) { key = ByteBufUtils.readUTF8String(buf); page = buf.readShort(); }
    @Override public void toBytes(ByteBuf buf) { ByteBufUtils.writeUTF8String(buf, key); buf.writeShort(page); }

    public static class Handler implements IMessageHandler<MsgOpenBook, IMessage> {
        @Override
        public IMessage onMessage(MsgOpenBook m, MessageContext ctx) {
            ClientHandlers.openBook(m.key, m.page); // client classes only behind ClientHandlers (dedicated server)
            return null;
        }
    }
}
