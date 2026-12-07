package com.electrifiedded.thaumcraft4.entities.mods;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.monster.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.*;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiPredicate;

/**
 * TC4 champion mobs: EntityUtils.makeChampion + the EventHandlerEntity/EventHandlerRunic pieces that roll, tick, and
 * apply champion modifiers. The champion attribute is registered on every monster; value -2 = undecided, -1 = normal, 0..12 = modifier.
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class ChampionEvents {
    private ChampionEvents() {}

    public static final IAttribute CHAMPION_MOD = new RangedAttribute(null, "tc4.mobmod", -2.0, -2.0, 100.0).setDescription("Champion modifier").setShouldWatch(true);
    public static final AttributeModifier CHAMPION_HEALTH = new AttributeModifier(UUID.fromString("a62bef38-48cc-42a6-ac5e-ef913841c4fd"), "Champion health buff", 30.0, 0);
    public static final AttributeModifier CHAMPION_DAMAGE = new AttributeModifier(UUID.fromString("a340d2db-d881-4c25-ac62-f0ad14cd63b0"), "Champion damage buff", 2.0, 2);

    /** class -> level (0 = common ... higher = rarer; TC4 championModWhitelist) */
    public static final Map<Class<?>, Integer> whitelist = new HashMap<>();
        /** TC4 isDangerousLocation: Outer Lands maze cells with feature 6 / 8 */
    private static boolean dangerousLocation(World world, BlockPos pos) {
        if (world.provider.getDimension() != TC4Config.dimensionOuterId) return false;
        com.electrifiedded.thaumcraft4.world.dim.Cell c = com.electrifiedded.thaumcraft4.world.dim.MazeHandler.getFromHashMap(
                new com.electrifiedded.thaumcraft4.world.dim.CellLoc(pos.getX() >> 4, pos.getZ() >> 4));
        return c != null && (c.feature == 6 || c.feature == 8);
    }

    static {
        whitelist.put(EntityEnderman.class, 0);
        whitelist.put(AbstractSkeleton.class, 0);
        whitelist.put(EntityWitch.class, 1);
        whitelist.put(EntityEldritchCrab.class, 0);
        whitelist.put(EntityTaintacle.class, 2);
        whitelist.put(EntityWisp.class, 1);
        whitelist.put(EntityInhabitedZombie.class, 3);
        whitelist.put(EntityCultist.class, 1);
        whitelist.put(EntityWatcher.class, 2);
        whitelist.put(EntityPech.class, 1);
    }

    public static int getMod(EntityLivingBase e) {
        IAttributeInstance a = e.getEntityAttribute(CHAMPION_MOD);
        if (a == null) return -2;
        int v = (int) a.getAttributeValue();
        return v >= ChampionModifier.mods.length ? -1 : v;
    }

    public static boolean isChampion(EntityLivingBase e) { return getMod(e) >= 0; }

    private static boolean isBoss(Entity e) { return e instanceof com.electrifiedded.thaumcraft4.entities.monster.boss.EntityThaumcraftBoss; }

    /** TC4 EntityUtils.makeChampion */
    public static void makeChampion(EntityMob entity, boolean persist) {
        int type = entity.world.rand.nextInt(ChampionModifier.mods.length);
        if (entity instanceof EntityCreeper) type = 0;
        IAttributeInstance modai = entity.getEntityAttribute(CHAMPION_MOD);
        if (modai == null) modai = entity.getAttributeMap().registerAttribute(CHAMPION_MOD);
        modai.removeModifier(ChampionModifier.mods[type].attributeMod);
        modai.applyModifier(ChampionModifier.mods[type].attributeMod);
        if (!isBoss(entity)) {
            IAttributeInstance hp = entity.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH);
            hp.removeModifier(CHAMPION_HEALTH);
            hp.applyModifier(CHAMPION_HEALTH);
            IAttributeInstance dmg = entity.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
            if (dmg != null) {
                dmg.removeModifier(CHAMPION_DAMAGE);
                dmg.applyModifier(CHAMPION_DAMAGE);
            }
            entity.heal(25.0F);
            entity.setCustomNameTag(ChampionModifier.mods[type].getModNameLocalized() + " " + entity.getName());
        }
        if (persist) entity.enablePersistence();
    }

    @SubscribeEvent
    public static void construct(EntityEvent.EntityConstructing event) {
        if (event.getEntity() instanceof EntityMob) {
            EntityMob mob = (EntityMob) event.getEntity();
            mob.getAttributeMap().registerAttribute(CHAMPION_MOD).setBaseValue(-2.0);
        }
    }

    @SubscribeEvent
    public static void join(EntityJoinWorldEvent event) {
        World world = event.getWorld();
        if (world.isRemote || !(event.getEntity() instanceof EntityMob)) return;
        EntityMob mob = (EntityMob) event.getEntity();
        IAttributeInstance modai = mob.getEntityAttribute(CHAMPION_MOD);
        if (modai == null || modai.getAttributeValue() >= -1.0) return;
        int c = world.rand.nextInt(100);
        if (world.getDifficulty() == EnumDifficulty.EASY || !TC4Config.championMobs) c += 2;
        if (world.getDifficulty() == EnumDifficulty.HARD) c -= TC4Config.championMobs ? 2 : 0;
        if (world.provider.getDimension() == TC4Config.dimensionOuterId) c -= 3;
        BlockPos pos = new BlockPos(MathHelper.ceil(mob.posX), MathHelper.ceil(mob.posY), MathHelper.ceil(mob.posZ));
        Biome bg = world.getBiome(pos);
        if (BiomeDictionary.hasType(bg, BiomeDictionary.Type.SPOOKY) || BiomeDictionary.hasType(bg, BiomeDictionary.Type.NETHER)
                || BiomeDictionary.hasType(bg, BiomeDictionary.Type.END))
            c -= TC4Config.championMobs ? 2 : 1;
        if (dangerousLocation(world, pos)) c -= TC4Config.championMobs ? 10 : 3;
        int cc = 0;
        boolean whitelisted = false;
        for (Map.Entry<Class<?>, Integer> en : whitelist.entrySet()) {
            if (en.getKey().isAssignableFrom(mob.getClass())) {
                whitelisted = true;
                if (TC4Config.championMobs || isBoss(mob)) cc = Math.max(cc, en.getValue() - 1);
            }
        }
        c -= cc;
        if (whitelisted && c <= 0 && mob.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getBaseValue() >= 10.0) {
            makeChampion(mob, false);
        } else {
            modai.removeModifier(ChampionModifier.ATTRIBUTE_MOD_NONE);
            modai.applyModifier(ChampionModifier.ATTRIBUTE_MOD_NONE);
        }
    }

    @SubscribeEvent
    public static void tick(LivingEvent.LivingUpdateEvent event) {
        if (!(event.getEntityLiving() instanceof EntityMob) || event.getEntityLiving().isDead) return;
        EntityMob mob = (EntityMob) event.getEntityLiving();
        int t = getMod(mob);
        if (t < 0 || t >= ChampionModifier.mods.length) return;
        ChampionModifier m = ChampionModifier.mods[t];
        if (mob.world.isRemote) m.effect.showFX(mob);
        else if (m.type == 0) m.effect.perform(mob, null, null, 0.0F);
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        if (event.getEntity().world.isRemote) return;
        // champion is hit
        if (victim instanceof EntityMob && event.getSource().getImmediateSource() instanceof EntityLivingBase) {
            int t = getMod(victim);
            if (t >= 0 && t < ChampionModifier.mods.length && ChampionModifier.mods[t].type == 2)
                event.setAmount(ChampionModifier.mods[t].effect.perform(victim, (EntityLivingBase) event.getSource().getImmediateSource(), event.getSource(), event.getAmount()));
        }
        // champion hits
        if (event.getAmount() > 0.0F && event.getSource().getImmediateSource() instanceof EntityMob) {
            EntityMob mob = (EntityMob) event.getSource().getImmediateSource();
            int t = getMod(mob);
            if (t >= 0 && t < ChampionModifier.mods.length && ChampionModifier.mods[t].type == 1)
                event.setAmount(ChampionModifier.mods[t].effect.perform(mob, victim, event.getSource(), event.getAmount()));
        }
    }

    /** champions (not bosses) drop XP and a loot bag */
    @SubscribeEvent
    public static void drops(LivingDropsEvent event) {
        EntityLivingBase e = event.getEntityLiving();
        if (e.world.isRemote || !event.isRecentlyHit() || !(e instanceof EntityMob) || isBoss(e) || !isChampion(e)) return;
        if (event.getSource().getTrueSource() instanceof net.minecraftforge.common.util.FakePlayer) return;
        int i = 5 + e.world.rand.nextInt(3);
        while (i > 0) {
            int j = EntityXPOrb.getXPSplit(i);
            i -= j;
            e.world.spawnEntity(new EntityXPOrb(e.world, e.posX, e.posY, e.posZ, j));
        }
        int lb = Math.min(2, MathHelper.floor((e.world.rand.nextInt(9) + event.getLootingLevel()) / 5.0F));
        event.getDrops().add(new EntityItem(e.world, e.posX, e.posY + e.getEyeHeight(), e.posZ, new ItemStack(ConfigItems.itemLootbag, 1, lb)));
    }
}
