package com.electrifiedded.thaumcraft4.client;

import com.electrifiedded.thaumcraft4.TC4GuiHandler;
import com.electrifiedded.thaumcraft4.client.entity.*;
import com.electrifiedded.thaumcraft4.client.gui.GuiPech;
import com.electrifiedded.thaumcraft4.entities.monster.*;
import com.electrifiedded.thaumcraft4.entities.projectile.*;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

/** Stage 12 client registrations: mob/projectile renderers and entity GUIs. */
public final class ClientMobs {
    private ClientMobs() {}

    public static void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityWisp.class, RenderWisp::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityFireBat.class, RenderFireBat::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityPech.class, RenderPech::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityPechBlast.class, RenderNothing::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityBrainyZombie.class, rm -> new RenderBrainyZombie(rm, RenderBrainyZombie.BRAINY));
        RenderingRegistry.registerEntityRenderingHandler(EntityGiantBrainyZombie.class, rm -> new RenderBrainyZombie(rm, RenderBrainyZombie.BRAINY));
        RenderingRegistry.registerEntityRenderingHandler(EntityInhabitedZombie.class, rm -> new RenderBrainyZombie(rm, RenderBrainyZombie.INHABITED));
        RenderingRegistry.registerEntityRenderingHandler(EntityThaumicSlime.class, RenderThaumicSlime::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityEldritchCrab.class, RenderEldritchCrab::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityTaintChicken.class, RenderTaintMobs.Chicken::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityTaintCow.class, rm -> new RenderTaintMobs.Simple<>(rm, new net.minecraft.client.model.ModelCow(), 0.7F, "cow"));
        RenderingRegistry.registerEntityRenderingHandler(EntityTaintPig.class, rm -> new RenderTaintMobs.Simple<>(rm, new net.minecraft.client.model.ModelPig(), 0.7F, "pig"));
        RenderingRegistry.registerEntityRenderingHandler(EntityTaintSheep.class, RenderTaintMobs.Sheep::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityTaintCreeper.class, RenderTaintMobs.Creeper::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityTaintVillager.class, RenderTaintMobs.Villager::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityTaintSpider.class, RenderTaintMobs.Spider::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityTaintacle.class, rm -> new RenderTaintMobs.Taintacle(rm, 0.6F, 10));
        RenderingRegistry.registerEntityRenderingHandler(EntityTaintacleSmall.class, rm -> new RenderTaintMobs.Taintacle(rm, 0.2F, 6));
        RenderingRegistry.registerEntityRenderingHandler(EntityTaintSpore.class, RenderTaintMobs.Spore::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityTaintSporeSwarmer.class, RenderTaintMobs.Swarmer::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityTaintSwarm.class, RenderNothing::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityCultistKnight.class, RenderEldritchMobs.Cultist::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityCultistCleric.class, RenderEldritchMobs.Cultist::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityEldritchGuardian.class, RenderEldritchMobs.Guardian::new);
        RenderingRegistry.registerEntityRenderingHandler(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityEldritchWarden.class, RenderEldritchMobs.Warden::new);
        RenderingRegistry.registerEntityRenderingHandler(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityEldritchGolem.class, RenderEldritchMobs.Golem::new);
        RenderingRegistry.registerEntityRenderingHandler(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityCultistPortal.class, RenderEldritchMobs.Portal::new);
        RenderingRegistry.registerEntityRenderingHandler(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityCultistLeader.class, RenderEldritchMobs.Leader::new);
        RenderingRegistry.registerEntityRenderingHandler(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityTaintacleGiant.class, rm -> new RenderTaintMobs.Taintacle(rm, 1.0F, 14));
        RenderingRegistry.registerEntityRenderingHandler(EntityMindSpider.class, RenderEldritchMobs.MindSpider::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityWatcher.class, RenderEldritchMobs.Watcher::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityEldritchOrb.class, RenderEldritchOrb::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityGolemOrb.class, RenderProjectiles.ElectricOrb::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityShockOrb.class, RenderProjectiles.ElectricOrb::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityAlumentum.class, RenderNothing::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityBottleTaint.class, rm -> new net.minecraft.client.renderer.entity.RenderSnowball<>(rm,
                com.electrifiedded.thaumcraft4.config.ConfigItems.itemBottleTaint, net.minecraft.client.Minecraft.getMinecraft().getRenderItem()));
        RenderingRegistry.registerEntityRenderingHandler(EntityExplosiveOrb.class, RenderProjectiles.ExplosiveOrb::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityEmber.class, RenderProjectiles.Ember::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityFrostShard.class, RenderProjectiles.FrostShard::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityPrimalOrb.class, RenderProjectiles.PrimalOrb::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityPrimalArrow.class, RenderProjectiles.PrimalArrow::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityDart.class, RenderProjectiles.Dart::new);
        RenderingRegistry.registerEntityRenderingHandler(com.electrifiedded.thaumcraft4.entities.EntityAspectOrb.class, RenderProjectiles.AspectOrb::new);
        RenderingRegistry.registerEntityRenderingHandler(com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase.class, com.electrifiedded.thaumcraft4.client.entity.RenderGolemBase::new);
        RenderingRegistry.registerEntityRenderingHandler(com.electrifiedded.thaumcraft4.entities.golems.EntityTravelingTrunk.class, com.electrifiedded.thaumcraft4.client.entity.RenderTravelingTrunk::new);
        RenderingRegistry.registerEntityRenderingHandler(com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBobber.class, com.electrifiedded.thaumcraft4.client.entity.RenderGolemBobber::new);
        TC4GuiHandler.ENTITY_CLIENT.put(com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase.GUI_GOLEM, (p, w, e) -> e instanceof com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase g ? new com.electrifiedded.thaumcraft4.client.gui.GuiGolem(p, g) : null);
        TC4GuiHandler.ENTITY_CLIENT.put(com.electrifiedded.thaumcraft4.entities.golems.EntityTravelingTrunk.GUI_TRUNK, (p, w, e) -> e instanceof com.electrifiedded.thaumcraft4.entities.golems.EntityTravelingTrunk t ? new com.electrifiedded.thaumcraft4.client.gui.GuiTravelingTrunk(p, t) : null);
        TC4GuiHandler.ENTITY_CLIENT.put(EntityPech.GUI_PECH, (p, w, e) -> e instanceof EntityPech pech ? new GuiPech(p.inventory, w, pech) : null);
    }
}
