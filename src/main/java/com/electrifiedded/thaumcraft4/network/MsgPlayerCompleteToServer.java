package com.electrifiedded.thaumcraft4.network;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategories;
import com.electrifiedded.thaumcraft4.api.research.ResearchItem;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.PlayerKnowledge;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.function.BiPredicate;

/**
 * TC4 PacketPlayerCompleteToServer: type 0 = buy research with the aspect pool, type 1 = write a research note.
 * Unlike TC4 the player is always the sender (no username/dimension from the client) and the pool is checked here.
 */
public class MsgPlayerCompleteToServer implements IMessage {
    /** TC4 ResearchManager.createResearchNoteForPlayer (stage 5.5); false if nothing was created */
    public static BiPredicate<EntityPlayer, String> createNote = (p, key) -> false;

    public String key = "";
    public byte type;

    public MsgPlayerCompleteToServer() {}
    public MsgPlayerCompleteToServer(String key, byte type) { this.key = key; this.type = type; }

    @Override public void fromBytes(ByteBuf buf) { key = ByteBufUtils.readUTF8String(buf); type = buf.readByte(); }
    @Override public void toBytes(ByteBuf buf) { ByteBufUtils.writeUTF8String(buf, key); buf.writeByte(type); }

    public static class Handler implements IMessageHandler<MsgPlayerCompleteToServer, IMessage> {
        @Override
        public IMessage onMessage(MsgPlayerCompleteToServer m, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> handle(p, m.key, m.type));
            return null;
        }
    }

    /** @return true if something was learned/created (also used by the test command) */
    public static boolean handle(EntityPlayer p, String key, byte type) {
        ResearchItem ri = ResearchCategories.getResearch(key);
        PlayerKnowledge k = KnowledgeCap.get(p);
        if (ri == null || k.isResearchComplete(key)) return false;
        if (!Knowledge.hasRequisites(p, key)) {
            p.sendMessage(new TextComponentTranslation("tc.researcherror"));
            return false;
        }
        if (type == 0) {
            if (ri.tags == null) return false;
            for (Aspect a : ri.tags.getAspects()) if (k.getAspectPool(a) < ri.tags.getAmount(a)) return false;
            for (Aspect a : ri.tags.getAspects()) Knowledge.addAspectPool(p, a, (short) -ri.tags.getAmount(a));
            Knowledge.completeResearch(p, key);
            if (ri.siblings != null)
                for (String sib : ri.siblings)
                    if (ResearchCategories.getResearch(sib) != null && !k.isResearchComplete(sib) && Knowledge.hasRequisites(p, sib))
                        Knowledge.completeResearch(p, sib);
        } else if (type == 1) {
            return createNote.test(p, key);
        } else return false;
        SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", "learn"));
        if (s != null) p.world.playSound(null, p.posX, p.posY, p.posZ, s, SoundCategory.PLAYERS, 0.75F, 1.0F);
        return true;
    }
}
