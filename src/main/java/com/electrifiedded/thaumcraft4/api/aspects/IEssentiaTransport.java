package com.electrifiedded.thaumcraft4.api.aspects;

import net.minecraft.util.EnumFacing;

/** Essentia tube network participant; suction pulls essentia from lower to higher suction. */
public interface IEssentiaTransport {
    boolean isConnectable(EnumFacing face);

    boolean canInputFrom(EnumFacing face);

    boolean canOutputTo(EnumFacing face);

    void setSuction(Aspect aspect, int amount);

    Aspect getSuctionType(EnumFacing face);

    int getSuctionAmount(EnumFacing face);

    int takeEssentia(Aspect aspect, int amount, EnumFacing face);

    int addEssentia(Aspect aspect, int amount, EnumFacing face);

    Aspect getEssentiaType(EnumFacing face);

    int getEssentiaAmount(EnumFacing face);

    int getMinimumSuction();

    boolean renderExtendedTube();
}
