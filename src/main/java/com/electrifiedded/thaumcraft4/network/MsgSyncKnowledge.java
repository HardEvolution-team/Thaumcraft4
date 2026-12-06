package com.electrifiedded.thaumcraft4.network;

import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Full knowledge sync (replaces TC4 PacketSyncResearch/Aspects/Scanned-*, Warp, Wipe, sent on login etc.). */
public class MsgSyncKnowledge implements IMessage {
    NBTTagCompound data;

    public MsgSyncKnowledge() {}
    public MsgSyncKnowledge(NBTTagCompound data) { this.data = data; }

    @Override public void fromBytes(ByteBuf b) { data = ByteBufUtils.readTag(b); }
    @Override public void toBytes(ByteBuf b) { ByteBufUtils.writeTag(b, data); }

    public static class Handler implements IMessageHandler<MsgSyncKnowledge, IMessage> {
        @Override
        public IMessage onMessage(MsgSyncKnowledge m, MessageContext ctx) {
            ClientHandlers.sync(m);
            return null;
        }
    }
}
