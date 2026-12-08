package com.electrifiedded.thaumcraft4.config;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.Thaumcraft4;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.nodes.INode;
import com.electrifiedded.thaumcraft4.blocks.BlockMagicalLog;
import com.electrifiedded.thaumcraft4.entities.EntityFallingTaint;
import com.electrifiedded.thaumcraft4.entities.monster.*;
import com.electrifiedded.thaumcraft4.entities.projectile.*;
import com.electrifiedded.thaumcraft4.items.ItemWispEssence;
import com.electrifiedded.thaumcraft4.tiles.TileNode;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityRegistry;

/**
 * TC4 ConfigEntities: TC4 names, network ids in the order the entities got ported (append new ones at the END),
 * spawn eggs through the 1.12 entity egg (TC4 ItemSpawnerEgg colours). Spawn lists: {@link ConfigSpawns}.
 */
public final class ConfigEntities {
    private ConfigEntities() {}

    private static int id = 0;

    private static void reg(Class<? extends Entity> c, String name, int range, int freq, boolean vel) {
        EntityRegistry.registerModEntity(new ResourceLocation(Reference.MOD_ID, name), c, Reference.MOD_ID + "." + name, id++, Thaumcraft4.instance, range, freq, vel);
    }

    private static void reg(Class<? extends Entity> c, String name, int range, int freq, boolean vel, int egg1, int egg2) {
        EntityRegistry.registerModEntity(new ResourceLocation(Reference.MOD_ID, name), c, Reference.MOD_ID + "." + name, id++, Thaumcraft4.instance, range, freq, vel, egg1, egg2);
    }

    public static void init() {
        reg(EntityFallingTaint.class, "FallingTaint", 64, 3, true);
        reg(com.electrifiedded.thaumcraft4.entities.EntitySpecialItem.class, "SpecialItem", 64, 20, true);
        // ---- stage 12.1 ----
        reg(EntityPechBlast.class, "PechBlast", 64, 20, true);
        reg(EntityBrainyZombie.class, "BrainyZombie", 64, 3, true, 16761087, 32768);
        reg(EntityGiantBrainyZombie.class, "GiantBrainyZombie", 64, 3, true, 16761087, 16384);
        reg(EntityWisp.class, "Wisp", 64, 3, true, 16761087, 16777215);
        reg(EntityFireBat.class, "Firebat", 64, 3, true, 16761087, 12582912);
        reg(EntityPech.class, "Pech", 64, 3, true, 16761087, 4194368);
        reg(EntityEldritchCrab.class, "EldritchCrab", 64, 3, true, 5592405, 5570560);
        reg(EntityInhabitedZombie.class, "InhabitedZombie", 64, 3, true, 5601109, 5570560);
        reg(EntityThaumicSlime.class, "ThaumSlime", 64, 3, true, 16761087, 16744703);
        reg(EntityTaintSpider.class, "TaintSpider", 64, 3, true, 16761087, 4210752);
        reg(EntityTaintacle.class, "Taintacle", 64, 3, false, 16761087, 8388736);
        reg(EntityTaintacleSmall.class, "TaintacleTiny", 64, 3, false, 16761087, 8388752);
        reg(EntityTaintSpore.class, "TaintSpore", 64, 20, false, 16761087, 8388720);
        reg(EntityTaintSporeSwarmer.class, "TaintSwarmer", 64, 20, false, 16761087, 8388704);
        reg(EntityTaintSwarm.class, "TaintSwarm", 64, 3, true, 16761087, 8388688);
        reg(EntityTaintChicken.class, "TaintedChicken", 64, 3, true, 16761087, 12632256);
        reg(EntityTaintCow.class, "TaintedCow", 64, 3, true, 16761087, 8272443);
        reg(EntityTaintCreeper.class, "TaintedCreeper", 64, 3, true, 16761087, 65280);
        reg(EntityTaintPig.class, "TaintedPig", 64, 3, true, 16761087, 15702511);
        reg(EntityTaintSheep.class, "TaintedSheep", 64, 3, true, 16761087, 8421504);
        reg(EntityTaintVillager.class, "TaintedVillager", 64, 3, true, 16761087, 65535);
        // ---- stage 12.3 ----
        reg(EntityGolemOrb.class, "GolemOrb", 64, 5, true);
        reg(EntityEldritchOrb.class, "EldritchOrb", 64, 5, true);
        reg(EntityMindSpider.class, "MindSpider", 64, 3, true, 11184810, 4210752);
        reg(EntityEldritchGuardian.class, "EldritchGuardian", 64, 3, true, 2236962, 4210752);
        reg(EntityWatcher.class, "Watcher", 64, 3, true, 2236962, 5570560);
        reg(EntityCultistKnight.class, "CultistKnight", 64, 3, true, 16732245, 128);
        reg(EntityCultistCleric.class, "CultistCleric", 64, 3, true, 16732245, 8388608);
        reg(EntityAlumentum.class, "Alumentum", 64, 10, true);
        reg(EntityBottleTaint.class, "BottleTaint", 64, 10, true);
        reg(EntityShockOrb.class, "ShockOrb", 64, 10, true);
        reg(EntityExplosiveOrb.class, "ExplosiveOrb", 64, 10, true);
        reg(EntityEmber.class, "Ember", 64, 5, true);
        reg(EntityFrostShard.class, "FrostShard", 64, 5, true);
        reg(EntityPrimalOrb.class, "PrimalOrb", 64, 10, true);
        reg(EntityPrimalArrow.class, "PrimalArrow", 64, 20, true);
        reg(EntityDart.class, "Dart", 64, 20, true);
        reg(com.electrifiedded.thaumcraft4.entities.EntityAspectOrb.class, "AspectOrb", 64, 20, true);
        reg(com.electrifiedded.thaumcraft4.entities.EntityPermanentItem.class, "PermanentItem", 64, 20, true);
        reg(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityEldritchWarden.class, "EldritchWarden", 64, 3, true);
        reg(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityEldritchGolem.class, "EldritchGolem", 64, 3, true);
        reg(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityCultistLeader.class, "CultistLeader", 64, 3, true);
        reg(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityCultistPortal.class, "CultistPortal", 64, 3, false);
        reg(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityTaintacleGiant.class, "TaintacleGiant", 64, 3, true);
        reg(com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase.class, "Golem", 64, 3, true);
        reg(com.electrifiedded.thaumcraft4.entities.golems.EntityTravelingTrunk.class, "TravelingTrunk", 64, 3, true);
        reg(com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBobber.class, "GolemBobber", 64, 64, false);
        EntityCultist.leaderClass = com.electrifiedded.thaumcraft4.entities.monster.boss.EntityCultistLeader.class;
        com.electrifiedded.thaumcraft4.world.dim.BossRooms.bosses.golem = com.electrifiedded.thaumcraft4.entities.monster.boss.EntityEldritchGolem::new;
        com.electrifiedded.thaumcraft4.world.dim.BossRooms.bosses.warden = com.electrifiedded.thaumcraft4.entities.monster.boss.EntityEldritchWarden::new;
        com.electrifiedded.thaumcraft4.world.dim.BossRooms.bosses.cultistPortal = com.electrifiedded.thaumcraft4.entities.monster.boss.EntityCultistPortal::new;
        com.electrifiedded.thaumcraft4.world.dim.BossRooms.bosses.giant = com.electrifiedded.thaumcraft4.entities.monster.boss.EntityTaintacleGiant::new;
        EntityInhabitedZombie.cultistClass = EntityCultist.class;
        hooks();
    }

    /** Hooks earlier stages left for the mobs. */
    private static void hooks() {
        com.electrifiedded.thaumcraft4.items.ItemResource.alumentum = w -> p -> {
            EntityAlumentum e = new EntityAlumentum(w, p);
            e.shoot(p, p.rotationPitch, p.rotationYaw, 0.0F, 0.75F, 1.0F);
            return e;
        };
        com.electrifiedded.thaumcraft4.items.ItemResource.aspectOrb = (e, a) ->
                e.world.spawnEntity(new com.electrifiedded.thaumcraft4.entities.EntityAspectOrb(e.world, e.posX, e.posY + 0.5, e.posZ, a, 1));
        TileNode.orbSpawner = (w, x, y, z, a) -> w.spawnEntity(new com.electrifiedded.thaumcraft4.entities.EntityAspectOrb(w, x, y, z, a, 1));
        TileNode.darkNodeMob = EntityGiantBrainyZombie::new;
        com.electrifiedded.thaumcraft4.blocks.BlockTaint.swarmerSpawner = (world, x, y, z) -> {
            net.minecraft.util.math.BlockPos p = new net.minecraft.util.math.BlockPos(x, y, z);
            if (!world.getEntitiesWithinAABB(EntityTaintSporeSwarmer.class, new net.minecraft.util.math.AxisAlignedBB(p).grow(16.0)).isEmpty()) return false;
            world.setBlockToAir(p);
            EntityTaintSporeSwarmer spore = new EntityTaintSporeSwarmer(world);
            spore.setLocationAndAngles(x + 0.5F, y, z + 0.5F, 0.0F, 0.0F);
            world.spawnEntity(spore);
            com.electrifiedded.thaumcraft4.util.TC4Sounds.atEntity(spore, "roots", 0.1F, 0.9F + world.rand.nextFloat() * 0.2F);
            return true;
        };
        com.electrifiedded.thaumcraft4.blocks.BlockTaintFibres.sporeSpawner = (world, x, y, z) -> {
            EntityTaintSpore spore = new EntityTaintSpore(world);
            spore.setLocationAndAngles(x + 0.5F, y + 1, z + 0.5F, 0.0F, 0.0F);
            return world.spawnEntity(spore);
        };
        com.electrifiedded.thaumcraft4.blocks.BlockTaintFibres.hasSpore = (world, x, y, z) ->
                !world.getEntitiesWithinAABB(EntityTaintSpore.class, new net.minecraft.util.math.AxisAlignedBB(x, y + 1, z, x + 1, y + 2, z + 1)).isEmpty();
        BlockMagicalLog.knotHarvest = (world, pos, te) -> {
            if (!(te instanceof INode) || ((INode) te).getAspects().size() == 0) return;
            AspectList al = ((INode) te).getAspects();
            for (Aspect aspect : al.getAspects()) {
                for (int a = 0; a <= al.getAmount(aspect) / 10; a++) {
                    if (al.getAmount(aspect) >= 5) {
                        ItemStack ess = new ItemStack(ConfigItems.itemWispEssence);
                        ((ItemWispEssence) ess.getItem()).setAspects(ess, new AspectList().add(aspect, 2));
                        Block.spawnAsEntity(world, pos, ess);
                    }
                }
            }
        };
    }
}
