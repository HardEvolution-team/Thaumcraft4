package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Client state of the warp events: the mist (fog) and the vignette timer (drawn by 13.2/14.4). */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Side.CLIENT)
public final class WarpClient {
    public static int warpVignette = 0;
    public static boolean fogFiddled = false;
    public static int fogDuration = 0;
    private static final SoundEvent HEARTBEAT = new SoundEvent(new ResourceLocation(Reference.MOD_ID, "heartbeat"));

    private WarpClient() {}

    public static void event(short type) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;
        switch (type) {
            case 0:
                warpVignette = 100;
                mc.world.playSound(mc.player.posX, mc.player.posY, mc.player.posZ, HEARTBEAT, net.minecraft.util.SoundCategory.MASTER, 1.0F, 1.0F, false);
                break;
            case 1: fogFiddled = true; fogDuration = 2400; break;
            case 2: fogFiddled = true; if (fogDuration < 200) fogDuration = 200; break;
            default: break;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (warpVignette > 0) warpVignette--;
        if (fogDuration > 0) fogDuration--;
        else fogFiddled = false;
    }

    /** TC4 RenderEventHandler: fog closes to a few blocks while the mist lasts, fading in/out over 100 ticks */
    @SubscribeEvent
    public static void fog(EntityViewRenderEvent.FogDensity e) {
        if (!fogFiddled || fogDuration <= 0) return;
        float f = fogDuration > 2300 ? (2400 - fogDuration) / 100.0F : fogDuration < 100 ? fogDuration / 100.0F : 1.0F;
        e.setDensity(0.02F + 0.1F * f);
        e.setCanceled(true);
    }
}
