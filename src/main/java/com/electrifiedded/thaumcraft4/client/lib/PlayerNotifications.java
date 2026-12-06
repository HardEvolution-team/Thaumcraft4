package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.Random;

/** TC4 PlayerNotifications: bottom-right text notifications and aspect "orbs" flying to the book icon. */
@SideOnly(Side.CLIENT)
public final class PlayerNotifications {
    private PlayerNotifications() {}

    public static ArrayList<Notification> notificationList = new ArrayList<>();
    public static ArrayList<AspectNotification> aspectList = new ArrayList<>();
    private static final Random RAND = new Random();

    public static void addNotification(String text) { addNotification(text, null, 0xFFFFFF); }
    public static void addNotification(String text, Aspect aspect) { addNotification(text, aspect.getImage(), aspect.getColor()); }
    public static void addNotification(String text, ResourceLocation image) { addNotification(text, image, 0xFFFFFF); }

    public static void addNotification(String text, ResourceLocation image, int color) {
        long time = System.nanoTime() / 1000000L;
        long bonus = notificationList.isEmpty() ? TC4Config.notificationDelay / 2 : 0L;
        notificationList.add(new Notification(text, image, time + TC4Config.notificationDelay + bonus, time + TC4Config.notificationDelay / 4, color));
    }

    public static void addAspectNotification(Aspect aspect) {
        Random r = Minecraft.getMinecraft().world != null ? Minecraft.getMinecraft().world.rand : RAND;
        long time = System.nanoTime() / 1000000L + r.nextInt(1000);
        aspectList.add(new AspectNotification(aspect, 0.4F + r.nextFloat() * 0.2F, 0.4F + r.nextFloat() * 0.2F, time, time + 1500L));
    }

    public static ArrayList<Notification> getListAndUpdate(long time) {
        ArrayList<Notification> temp = new ArrayList<>();
        boolean first = true;
        for (Notification li : notificationList) {
            if (li.expire >= time) {
                temp.add(first ? li : new Notification(li.text, li.image, time + TC4Config.notificationDelay, li.created, li.color));
            }
            first = false;
        }
        notificationList = temp;
        return temp;
    }

    public static ArrayList<AspectNotification> getAspectListAndUpdate(long time) {
        ArrayList<AspectNotification> temp = new ArrayList<>();
        for (AspectNotification li : aspectList) if (li.expire >= time) temp.add(li);
        aspectList = temp;
        return temp;
    }

    public static class AspectNotification {
        public final Aspect aspect; public final float startX, startY; public final long created, expire;
        public AspectNotification(Aspect aspect, float startX, float startY, long created, long expire) {
            this.aspect = aspect; this.startX = startX; this.startY = startY; this.created = created; this.expire = expire;
        }
    }

    public static class Notification {
        public final String text; public final ResourceLocation image; public final long expire, created; public final int color;
        public Notification(String text, ResourceLocation image, long expire, long created, int color) {
            this.text = text; this.image = image; this.expire = expire; this.created = created; this.color = color;
        }
    }
}
