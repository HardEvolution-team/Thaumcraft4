package com.electrifiedded.thaumcraft4.research;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.network.MsgSyncKnowledge;
import com.electrifiedded.thaumcraft4.network.TC4Network;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;

/** Capability "thaumcraft4:knowledge" holding {@link PlayerKnowledge}; kept on death, synced on login/respawn/dimension change. */
public final class KnowledgeCap {
    public static final ResourceLocation KEY = new ResourceLocation(Reference.MOD_ID, "knowledge");

    @CapabilityInject(PlayerKnowledge.class)
    public static Capability<PlayerKnowledge> CAP = null;

    private KnowledgeCap() {}

    public static void register() {
        CapabilityManager.INSTANCE.register(PlayerKnowledge.class, new Capability.IStorage<PlayerKnowledge>() {
            @Override public NBTBase writeNBT(Capability<PlayerKnowledge> c, PlayerKnowledge k, EnumFacing s) { return k.writeNBT(); }
            @Override public void readNBT(Capability<PlayerKnowledge> c, PlayerKnowledge k, EnumFacing s, NBTBase n) {
                if (n instanceof NBTTagCompound) k.readNBT((NBTTagCompound) n);
            }
        }, PlayerKnowledge::new);
        MinecraftForge.EVENT_BUS.register(new KnowledgeCap.Events());
    }

    /** never null for players (an empty, unsaved instance if the capability is missing) */
    public static PlayerKnowledge get(EntityPlayer p) {
        PlayerKnowledge k = p == null || CAP == null ? null : p.getCapability(CAP, null);
        return k == null ? new PlayerKnowledge() : k;
    }

    public static void sync(EntityPlayer p) {
        if (p instanceof EntityPlayerMP) TC4Network.CHANNEL.sendTo(new MsgSyncKnowledge(get(p).writeNBT()), (EntityPlayerMP) p);
    }

    private static final class Provider implements ICapabilitySerializable<NBTTagCompound> {
        final PlayerKnowledge k = new PlayerKnowledge();
        @Override public boolean hasCapability(Capability<?> c, EnumFacing f) { return c == CAP; }
        @Override public <T> T getCapability(Capability<T> c, EnumFacing f) { return c == CAP ? CAP.cast(k) : null; }
        @Override public NBTTagCompound serializeNBT() { return k.writeNBT(); }
        @Override public void deserializeNBT(NBTTagCompound n) { k.readNBT(n); }
    }

    public static final class Events {
        @SubscribeEvent
        public void attach(AttachCapabilitiesEvent<Entity> e) {
            if (e.getObject() instanceof EntityPlayer) e.addCapability(KEY, new Provider());
        }

        @SubscribeEvent
        public void clone(PlayerEvent.Clone e) { get(e.getEntityPlayer()).copyFrom(get(e.getOriginal())); }

        @SubscribeEvent
        public void login(PlayerLoggedInEvent e) { Knowledge.completeAll(e.player, true, false); sync(e.player); }

        @SubscribeEvent
        public void respawn(PlayerRespawnEvent e) { sync(e.player); }

        @SubscribeEvent
        public void dim(PlayerChangedDimensionEvent e) { sync(e.player); }
    }
}
