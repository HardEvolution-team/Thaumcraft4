package com.electrifiedded.thaumcraft4.entities;

/** Eldritch guardian-model mobs (guardian, warden): arm raise amounts and whether the hood eye glows. */
public interface IArmLift {
    float armLiftL();
    float armLiftR();
    boolean glowingHood();
}
