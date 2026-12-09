package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategories;
import com.electrifiedded.thaumcraft4.api.research.ResearchItem;
import com.electrifiedded.thaumcraft4.client.gui.GuiResearchBrowser;
import com.electrifiedded.thaumcraft4.network.MsgKnowledgeUpdate;
import com.electrifiedded.thaumcraft4.research.ScanManager;
import net.minecraft.client.Minecraft;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Client side of TC4 PacketResearchComplete / PacketAspectPool / PacketAspectDiscovery / PacketWarpMessage. */
@SideOnly(Side.CLIENT)
public final class ClientNotifications {
    private ClientNotifications() {}
    private static long lastSound;

    public static void install() {
        MinecraftForge.EVENT_BUS.register(NotifyHud.INSTANCE);
        MinecraftForge.EVENT_BUS.register(RunicHud.INSTANCE);
        MinecraftForge.EVENT_BUS.register(WandHud.INSTANCE);
        MinecraftForge.EVENT_BUS.register(GoggleTags.INSTANCE);
        MinecraftForge.EVENT_BUS.register(ArchitectOverlay.INSTANCE);
        MinecraftForge.EVENT_BUS.register(MarkerOverlay.INSTANCE);
        ScanManager.notifier = PlayerNotifications::addNotification;
        MsgKnowledgeUpdate.LISTENERS.add(ClientNotifications::onUpdate);
    }

    private static void play(String tcSound, SoundEvent fallback, float vol, float pitch) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;
        SoundEvent s = tcSound == null ? fallback : ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", tcSound));
        if (s != null) mc.player.playSound(s, vol, pitch);
    }

    static void onUpdate(MsgKnowledgeUpdate m) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;
        switch (m.op) {
            case MsgKnowledgeUpdate.RESEARCH: {
                if (m.key.startsWith("@")) {
                    PlayerNotifications.addNotification("§a" + I18n.translateToLocal("tc.addclue"));
                    play("learn", null, 0.2F, 1.0F + mc.world.rand.nextFloat() * 0.1F);
                } else {
                    ResearchItem ri = ResearchCategories.getResearch(m.key);
                    if (ri != null && !ri.isVirtual()) {
                        if (NotifyHud.popup == null) NotifyHud.popup = new GuiResearchPopup(mc);
                        NotifyHud.popup.queueResearchInformation(ri);
                        GuiResearchBrowser.highlightedItem.add(m.key);
                        GuiResearchBrowser.highlightedItem.add(ri.category);
                    }
                }
                if (mc.currentScreen instanceof GuiResearchBrowser) ((GuiResearchBrowser) mc.currentScreen).updateResearch();
                break;
            }
            case MsgKnowledgeUpdate.ASPECT_POOL: {
                Aspect a = Aspect.getAspect(m.key);
                if (a == null || m.a <= 0) break;
                String text = I18n.translateToLocal("tc.addaspectpool").replaceAll("%s", String.valueOf(m.a)).replaceAll("%n", a.getName());
                PlayerNotifications.addNotification(text, a);
                for (int i = 0; i < Math.min(m.a, 32); i++) PlayerNotifications.addAspectNotification(a);
                if (System.currentTimeMillis() > lastSound) {
                    play(null, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.1F, 0.9F + mc.world.rand.nextFloat() * 0.2F);
                    lastSound = System.currentTimeMillis() + 100L;
                }
                break;
            }
            case MsgKnowledgeUpdate.ASPECT_DISCOVERY: {
                Aspect a = Aspect.getAspect(m.key);
                if (a == null) break;
                PlayerNotifications.addNotification("§6" + I18n.translateToLocal("tc.addaspectdiscovery").replaceAll("%n", a.getName()), a);
                play(null, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.2F, 0.5F + mc.world.rand.nextFloat() * 0.2F);
                GuiResearchBrowser.highlightedItem.add("ASPECTS");
                GuiResearchBrowser.highlightedItem.add("BASICS");
                break;
            }
            case MsgKnowledgeUpdate.WARP_MESSAGE: {
                int data = m.a, type = m.b;
                if (data == 0) break;
                String suffix = type == 0 ? "warp" : type == 1 ? "warpsticky" : "warptemp";
                if (data > 0) {
                    PlayerNotifications.addNotification(I18n.translateToLocal("tc.add" + suffix));
                    if (type != 2) play("whispers", null, 0.5F, 1.0F);
                } else if (type == 1) {
                    PlayerNotifications.addNotification(I18n.translateToLocal("tc.remove" + suffix));
                }
                break;
            }
            default:
        }
    }
}
