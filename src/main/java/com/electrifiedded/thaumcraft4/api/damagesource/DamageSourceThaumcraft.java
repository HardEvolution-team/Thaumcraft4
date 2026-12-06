package com.electrifiedded.thaumcraft4.api.damagesource;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;

/** TC4 damage types; death messages death.attack.taint/tentacle/swarm/dissolve come from the original lang. */
public class DamageSourceThaumcraft extends DamageSource {
    public static final DamageSource taint = new DamageSourceThaumcraft("taint").setDamageBypassesArmor().setMagicDamage();
    public static final DamageSource tentacle = new DamageSourceThaumcraft("tentacle");
    public static final DamageSource swarm = new DamageSourceThaumcraft("swarm");
    public static final DamageSource dissolve = new DamageSourceThaumcraft("dissolve").setDamageBypassesArmor();

    protected DamageSourceThaumcraft(String type) { super(type); }

    public static DamageSource causeSwarmDamage(EntityLivingBase e) { return new EntityDamageSource("swarm", e); }
    public static DamageSource causeTentacleDamage(EntityLivingBase e) { return new EntityDamageSource("tentacle", e); }
}
