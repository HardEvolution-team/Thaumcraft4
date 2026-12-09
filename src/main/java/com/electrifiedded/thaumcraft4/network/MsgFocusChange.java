package com.electrifiedded.thaumcraft4.network;

import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.items.wands.WandManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** TC4 PacketFocusChangeToServer: swap the held wand's focus (sorting-helper key) or "REMOVE" it. The sender is the acting player. */
public class MsgFocusChange implements IMessage {
    public String focus = "";

    public MsgFocusChange() {}
    public MsgFocusChange(String focus) { this.focus = focus; }

    @Override public void fromBytes(ByteBuf b) { focus = ByteBufUtils.readUTF8String(b); }
    @Override public void toBytes(ByteBuf b) { ByteBufUtils.writeUTF8String(b, focus); }

    public static class Handler implements IMessageHandler<MsgFocusChange, IMessage> {
        @Override
        public IMessage onMessage(MsgFocusChange m, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> {
                var held = p.getHeldItemMainhand();
                if (held.getItem() instanceof ItemWandCasting w && !w.isSceptre(held)) WandManager.changeFocus(held, p.world, p, m.focus);
            });
            return null;
        }
    }
}
