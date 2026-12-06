package com.electrifiedded.thaumcraft4.network;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.PlayerKnowledge;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Incremental knowledge change, server -&gt; client (TC4 PacketResearchComplete, PacketAspectPool, PacketAspectDiscovery,
 * PacketSyncWarp, PacketWarpMessage, scanned-object adds). Client notifications/popups (stage 5) subscribe via {@link #LISTENERS}.
 */
public class MsgKnowledgeUpdate implements IMessage {
    public static final byte RESEARCH = 0, ASPECT_POOL = 1, ASPECT_DISCOVERY = 2, WARP_SET = 3, WARP_MESSAGE = 4,
            SCAN_OBJECT = 5, SCAN_ENTITY = 6, SCAN_PHENOMENA = 7;

    /** client-side reaction (notification, sound, research popup); (message) */
    public interface Listener { void onUpdate(MsgKnowledgeUpdate m); }
    public static final List<Listener> LISTENERS = new ArrayList<>();

    public byte op;
    public String key = "";
    /** amount / warp type */
    public int a, b;

    public MsgKnowledgeUpdate() {}
    public MsgKnowledgeUpdate(byte op, String key, int a, int b) { this.op = op; this.key = key == null ? "" : key; this.a = a; this.b = b; }

    public static MsgKnowledgeUpdate research(String key) { return new MsgKnowledgeUpdate(RESEARCH, key, 0, 0); }
    public static MsgKnowledgeUpdate aspectPool(Aspect asp, int amount, int total) { return new MsgKnowledgeUpdate(ASPECT_POOL, asp.getTag(), amount, total); }
    public static MsgKnowledgeUpdate aspectDiscovery(Aspect asp) { return new MsgKnowledgeUpdate(ASPECT_DISCOVERY, asp.getTag(), 0, 0); }
    /** type 0 perm, 1 sticky, 2 temp */
    public static MsgKnowledgeUpdate warpSet(int type, int value) { return new MsgKnowledgeUpdate(WARP_SET, "", value, type); }
    public static MsgKnowledgeUpdate warpMessage(int type, int change) { return new MsgKnowledgeUpdate(WARP_MESSAGE, "", change, type); }

    @Override public void fromBytes(ByteBuf buf) { op = buf.readByte(); key = ByteBufUtils.readUTF8String(buf); a = buf.readInt(); b = buf.readInt(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeByte(op); ByteBufUtils.writeUTF8String(buf, key); buf.writeInt(a); buf.writeInt(b); }

    /** applies the change to a knowledge instance (client copy) */
    public void apply(PlayerKnowledge k) {
        switch (op) {
            case RESEARCH: k.completeResearch(key); break;
            case ASPECT_POOL: k.setAspectPool(Aspect.getAspect(key), (short) b); break;
            case ASPECT_DISCOVERY: { Aspect asp = Aspect.getAspect(key); if (asp != null) k.addDiscoveredAspect(asp); break; }
            case WARP_SET: if (b == 0) k.warpPerm = Math.max(0, a); else if (b == 1) k.warpSticky = Math.max(0, a); else k.warpTemp = Math.max(0, a); break;
            case SCAN_OBJECT: k.objectsScanned.add(key); break;
            case SCAN_ENTITY: k.entitiesScanned.add(key); break;
            case SCAN_PHENOMENA: k.phenomenaScanned.add(key); break;
            default: break;
        }
    }

    public static class Handler implements IMessageHandler<MsgKnowledgeUpdate, IMessage> {
        @Override
        public IMessage onMessage(MsgKnowledgeUpdate m, MessageContext ctx) {
            ClientHandlers.update(m);
            return null;
        }
    }
}
