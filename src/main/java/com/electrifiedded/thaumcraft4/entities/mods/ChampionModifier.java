package com.electrifiedded.thaumcraft4.entities.mods;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.entities.monster.EntityTaintSpider;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;

import java.util.Random;
import java.util.UUID;

/**
 * TC4 champion modifiers (13, indexed by id). Type: -1 cosmetic only, 0 every tick, 1 when the champion hits something,
 * 2 when the champion is hit by a living attacker. The champion attribute value = id (base -2 + modifier id+2).
 */
public class ChampionModifier {
    public interface Effect {
        float perform(EntityLivingBase mob, EntityLivingBase target, DamageSource source, float amount);

        /** client-side particles (TC4 sprite FX -> 14.3, approximated with vanilla coloured motes) */
        void showFX(EntityLivingBase mob);
    }

    public final String name;
    public final int id, type;
    public final Effect effect;
    public final AttributeModifier attributeMod;

    public static final AttributeModifier ATTRIBUTE_MOD_NONE = new AttributeModifier(UUID.fromString("1e645a3d-9115-4807-a61c-705172839f87"), "normal", 1.0, 0);

    public static final ChampionModifier[] mods = new ChampionModifier[]{
            new ChampionModifier(0, "bold", -1, new Fx(0.4F, 0.0F, 0.9F, 2, 3.0F) , "40289aa1-907f-4ac6-ad79-e6681efe2cbc"),
            new ChampionModifier(1, "spine", 2, new Spined(), "365eead5-3f15-42a8-9e68-36100faef945"),
            new ChampionModifier(2, "armor", 2, new Armored(), "4e23758d-348e-42a8-8de6-08ae0a59033c"),
            new ChampionModifier(3, "mighty", -1, new Fx(0.9F, 0.9F, 0.9F, 3, 1.0F), "6d2ffe79-f034-4a06-b288-e1916c21e385"),
            new ChampionModifier(4, "grim", 1, new Grim(), "0f23321e-f921-4246-90b8-21ef202de224"),
            new ChampionModifier(5, "warded", 0, new Warded(), "b622c4d8-abc6-4db7-b3ee-5cf71b8e5286"),
            new ChampionModifier(6, "warp", 1, new Warp(), "107da049-af7a-4409-989a-6de23c8fe036"),
            new ChampionModifier(7, "undying", 0, new Undying(), "cb9484d3-6255-4893-a4f2-3ecc375692ee"),
            new ChampionModifier(8, "fiery", 1, new Fiery(), "6b567fdf-9245-48f5-8314-f93fe5db1427"),
            new ChampionModifier(9, "sickly", 1, new Sickly(), "b5718868-9ab0-424c-af1f-8b35e836b46e"),
            new ChampionModifier(10, "venomous", 1, new Venomous(), "ab9a132e-c619-4c0a-a103-10cbbcfba1a2"),
            new ChampionModifier(11, "vampiric", 1, new Vampiric(), "3412251e-af81-4c3c-93ba-2e1c33b049ea"),
            new ChampionModifier(12, "infested", 2, new Infested(), "9c577fbe-ddbc-4ea2-a661-770ea775f43b")
    };

    public ChampionModifier(int id, String name, int type, Effect effect, String uuid) {
        this.name = name;
        this.id = id;
        this.type = type;
        this.effect = effect;
        this.attributeMod = new AttributeModifier(UUID.fromString(uuid), name, id + 2, 0);
    }

    public String getModNameLocalized() { return I18n.translateToLocal("champion.mod." + name); }

    // ---- FX helper -------------------------------------------------------------------------------------------------

    static void mote(EntityLivingBase b, float r, float g, float bl, float vy) {
        World w = b.world;
        if (!w.isRemote) return;
        Random rnd = w.rand;
        double x = b.getEntityBoundingBox().minX + rnd.nextFloat() * b.width;
        double y = b.getEntityBoundingBox().minY + rnd.nextFloat() * b.height;
        double z = b.getEntityBoundingBox().minZ + rnd.nextFloat() * b.width;
        MobFX.wisp(w, x, y, z, r, g, bl);
    }

    /** plain mote effect with no gameplay (bold / mighty) */
    static class Fx implements Effect {
        final float r, g, b, chance;
        final int every;

        Fx(float r, float g, float b, int every, float chance) { this.r = r; this.g = g; this.b = b; this.every = every; this.chance = chance; }

        @Override public float perform(EntityLivingBase m, EntityLivingBase t, DamageSource s, float a) { return a; }

        @Override
        public void showFX(EntityLivingBase m) {
            if (m.world.rand.nextInt(every) == 0) mote(m, r, g, b, 0);
        }
    }

    static class Spined extends Fx {
        Spined() { super(0.6F, 0.2F, 0.2F, 2, 1.0F); }

        @Override
        public float perform(EntityLivingBase mob, EntityLivingBase target, DamageSource source, float amount) {
            if (target != null && !"thorns".equalsIgnoreCase(source.damageType)) {
                target.attackEntityFrom(DamageSource.causeThornsDamage(mob), 1 + mob.world.rand.nextInt(3));
                target.playSound(SoundEvents.ENCHANT_THORNS_HIT, 0.5F, 1.0F);
            }
            return amount;
        }
    }

    static class Armored extends Fx {
        Armored() { super(0.9F, 0.9F, 1.0F, 4, 1.0F); }

        @Override
        public float perform(EntityLivingBase mob, EntityLivingBase target, DamageSource source, float amount) {
            return source.isUnblockable() ? amount : amount * 19.0F / 25.0F;
        }
    }

    static class Grim extends Fx {
        Grim() { super(0.1F, 0.1F, 0.1F, 2, 1.0F); }

        @Override
        public float perform(EntityLivingBase mob, EntityLivingBase target, DamageSource source, float amount) {
            if (mob.world.rand.nextFloat() < 0.4F) target.addPotionEffect(new PotionEffect(MobEffects.WITHER, 200));
            return amount;
        }
    }

    static class Warded extends Fx {
        Warded() { super(0.55F, 0.55F, 0.55F, 2, 1.0F); }

        @Override
        public float perform(EntityLivingBase mob, EntityLivingBase target, DamageSource source, float amount) {
            if (mob.hurtResistantTime <= 0 && mob.ticksExisted % 25 == 0) {
                int bh = (int) mob.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getBaseValue() / 2;
                if (mob.getAbsorptionAmount() < bh) mob.setAbsorptionAmount(mob.getAbsorptionAmount() + 1.0F);
            }
            return amount;
        }
    }

    static class Warp extends Fx {
        Warp() { super(0.9F, 0.0F, 0.95F, 2, 1.0F); }

        @Override
        public float perform(EntityLivingBase mob, EntityLivingBase target, DamageSource source, float amount) {
            if (mob.world.rand.nextFloat() < 0.33F && target instanceof EntityPlayer)
                ThaumcraftApiHelper.addWarpToPlayer((EntityPlayer) target, 1 + mob.world.rand.nextInt(3), true);
            return amount;
        }
    }

    static class Undying extends Fx {
        Undying() { super(0.15F, 0.9F, 0.15F, 2, 1.0F); }

        @Override
        public float perform(EntityLivingBase mob, EntityLivingBase target, DamageSource source, float amount) {
            if (mob.ticksExisted % 20 == 0) mob.heal(1.0F);
            return amount;
        }
    }

    static class Fiery extends Fx {
        Fiery() { super(1.0F, 0.6F, 0.1F, 1, 1.0F); }

        @Override
        public float perform(EntityLivingBase mob, EntityLivingBase target, DamageSource source, float amount) {
            if (mob.world.rand.nextFloat() < 0.4F) target.setFire(4);
            return amount;
        }
    }

    static class Sickly extends Fx {
        Sickly() { super(0.2F, 0.65F, 0.2F, 2, 1.0F); }

        @Override
        public float perform(EntityLivingBase mob, EntityLivingBase target, DamageSource source, float amount) {
            if (mob.world.rand.nextFloat() < 0.4F) target.addPotionEffect(new PotionEffect(MobEffects.HUNGER, 500));
            return amount;
        }
    }

    static class Venomous extends Fx {
        Venomous() { super(0.2F, 0.65F, 0.25F, 2, 1.0F); }

        @Override
        public float perform(EntityLivingBase mob, EntityLivingBase target, DamageSource source, float amount) {
            if (mob.world.rand.nextFloat() < 0.4F) target.addPotionEffect(new PotionEffect(MobEffects.POISON, 100));
            return amount;
        }
    }

    static class Vampiric extends Fx {
        Vampiric() { super(0.95F, 0.0F, 0.0F, 5, 1.0F); }

        @Override
        public float perform(EntityLivingBase mob, EntityLivingBase target, DamageSource source, float amount) {
            mob.heal(Math.max(2.0F, amount / 2.0F));
            return amount;
        }
    }

    static class Infested extends Fx {
        Infested() { super(0.5F, 0.0F, 0.6F, 2, 1.0F); }

        @Override
        public float perform(EntityLivingBase mob, EntityLivingBase target, DamageSource source, float amount) {
            if (mob.world.rand.nextFloat() < 0.4F && !mob.world.isRemote) {
                EntityTaintSpider spiderling = new EntityTaintSpider(mob.world);
                spiderling.setLocationAndAngles(mob.posX, mob.posY + mob.height / 2.0F, mob.posZ, mob.world.rand.nextFloat() * 360.0F, 0.0F);
                mob.world.spawnEntity(spiderling);
                TC4Sounds.atEntity(mob, "gore", 0.5F, 1.0F);
            }
            return amount;
        }

        @Override
        public void showFX(EntityLivingBase m) {
            if (m.world.rand.nextBoolean()) MobFX.slimeJump(m, 0);
        }
    }
}
