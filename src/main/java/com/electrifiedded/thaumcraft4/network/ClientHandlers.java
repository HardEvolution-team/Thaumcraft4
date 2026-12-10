package com.electrifiedded.thaumcraft4.network;

import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Client-side message bodies (kept out of the handler classes, which the server also loads). */
@SideOnly(Side.CLIENT)
final class ClientHandlers {
    private ClientHandlers() {}

    static void openBook(String key, int page) {
        net.minecraft.client.Minecraft.getMinecraft().addScheduledTask(() -> {
            if (key.equals("#ICONS")) { // test aid: log every research icon whose item model is the missing model
                var mc = net.minecraft.client.Minecraft.getMinecraft();
                var missing = mc.getRenderItem().getItemModelMesher().getModelManager().getMissingModel();
                for (var cat : com.electrifiedded.thaumcraft4.api.research.ResearchCategories.researchCategories.values())
                    for (var ri : cat.research.values()) {
                        if (ri.icon_item == null || ri.icon_item.isEmpty()) continue;
                        var st = com.electrifiedded.thaumcraft4.client.gui.GuiResearchBrowser.cycleIcon(ri.icon_item);
                        var model = mc.getRenderItem().getItemModelWithOverrides(st, null, null);
                        if (model == missing)
                            com.electrifiedded.thaumcraft4.Thaumcraft4.LOG.warn("[tc4icons] missing model: {} -> {} meta {}", ri.key, st.getItem().getRegistryName(), st.getMetadata());
                    }
                com.electrifiedded.thaumcraft4.Thaumcraft4.LOG.info("[tc4icons] done");
                return;
            }
            if (key.startsWith("#")) { // test aid: open the Thaumonomicon map on a category ("#CAT"), page = map column
                com.electrifiedded.thaumcraft4.client.gui.GuiResearchBrowser.setCategory(key.substring(1));
                com.electrifiedded.thaumcraft4.client.gui.GuiResearchBrowser.lastX = page;
                net.minecraft.client.Minecraft.getMinecraft().displayGuiScreen(new com.electrifiedded.thaumcraft4.client.gui.GuiResearchBrowser());
                return;
            }
            com.electrifiedded.thaumcraft4.api.research.ResearchItem ri = com.electrifiedded.thaumcraft4.api.research.ResearchCategories.getResearch(key);
            if (ri == null) return;
            com.electrifiedded.thaumcraft4.client.gui.GuiResearchRecipe.history.clear();
            net.minecraft.client.Minecraft.getMinecraft().displayGuiScreen(
                    new com.electrifiedded.thaumcraft4.client.gui.GuiResearchRecipe(ri, page, -100, -100));
        });
    }

    static void runicCharge(int id, short amount, int max) {
        Minecraft.getMinecraft().addScheduledTask(() -> com.electrifiedded.thaumcraft4.client.lib.RunicHud.set(id, amount, max));
    }

    static void shieldFx(int id) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            Minecraft mc = Minecraft.getMinecraft();
            net.minecraft.entity.Entity e = mc.world == null ? null : mc.world.getEntityByID(id);
            if (e == null) return;
            java.util.Random r = mc.world.rand;
            for (int i = 0; i < 24; i++) {
                double th = r.nextDouble() * Math.PI * 2, ph = Math.acos(2 * r.nextDouble() - 1);
                double rad = e.width * 0.9 + 0.3;
                com.electrifiedded.thaumcraft4.client.fx.TC4Particles.spark(mc.world,
                        e.posX + rad * Math.sin(ph) * Math.cos(th), e.posY + e.height / 2 + rad * Math.cos(ph) * 1.1, e.posZ + rad * Math.sin(ph) * Math.sin(th),
                        0.6F, 1.0F, 0.75F, 0.24F, 0.8F);
            }
        });
    }

    static void miscEvent(short type) {
        Minecraft.getMinecraft().addScheduledTask(() -> com.electrifiedded.thaumcraft4.client.lib.WarpClient.event(type));
    }

    static void sync(MsgSyncKnowledge m) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> { if (mc.player != null && m.data != null) KnowledgeCap.get(mc.player).readNBT(m.data); });
    }

    static void update(MsgKnowledgeUpdate m) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.player == null) return;
            m.apply(KnowledgeCap.get(mc.player));
            for (MsgKnowledgeUpdate.Listener l : MsgKnowledgeUpdate.LISTENERS) l.onUpdate(m);
        });
    }

    static void biome(MsgBiomeChange m) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            net.minecraft.world.biome.Biome b = net.minecraft.world.biome.Biome.getBiome(m.biome);
            if (mc.world != null && b != null) com.electrifiedded.thaumcraft4.world.WorldUtils.setBiomeAt(mc.world, m.x, m.z, b);
        });
    }

    static void boreDig(MsgBoreDig m) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.world != null && mc.world.getTileEntity(new net.minecraft.util.math.BlockPos(m.x, m.y, m.z)) instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneBore b) b.getDigEvent(m.c);
        });
    }

    /** TC4 proxy.blockSparkle(..., 7): generic sparkle particles -> coloured reddust until the TC4 particle sheet FX (14.3). */
    static void blockSparkle(MsgBlockSparkle m) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.world == null) return;
            java.util.Random r = mc.world.rand;
            java.awt.Color c = new java.awt.Color(m.color);
            int count = mc.gameSettings.particleSetting == 0 ? 7 : mc.gameSettings.particleSetting == 1 ? 4 : 2;
            for (int a = 0; a < count; a++) {
                float cr = c.getRed() / 255.0F, cg = c.getGreen() / 255.0F, cb = c.getBlue() / 255.0F;
                if (m.color == -9999) { cr = 0.33F + r.nextFloat() * 0.67F; cg = 0.33F + r.nextFloat() * 0.67F; cb = 0.33F + r.nextFloat() * 0.67F; }
                com.electrifiedded.thaumcraft4.client.fx.TC4Particles.sparkleRgb(mc.world, m.x - 0.1F + r.nextFloat() * 1.2F, m.y - 0.1F + r.nextFloat() * 1.2F,
                        m.z - 0.1F + r.nextFloat() * 1.2F, 1.0F, cr, cg, cb);
            }
        });
    }

    static void infusionSource(MsgInfusionSource m) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.world != null && mc.world.getTileEntity(new net.minecraft.util.math.BlockPos(m.x, m.y, m.z))
                    instanceof com.electrifiedded.thaumcraft4.tiles.TileInfusionMatrix t)
                t.addSourceFX(new net.minecraft.util.math.BlockPos(m.x - m.dx, m.y - m.dy, m.z - m.dz), m.entity);
        });
    }

    /** TC4 ClientProxy.nodeBolt(world, x, y, z, x2, y2, z2): a violet fractal bolt */
    static void blockZap(MsgBlockZap m) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.world == null) return;
            com.electrifiedded.thaumcraft4.client.fx.FXLightningBolt bolt = new com.electrifiedded.thaumcraft4.client.fx.FXLightningBolt(
                    mc.world, m.x, m.y, m.z, m.tx, m.ty, m.tz, mc.world.rand.nextLong(), 10, 4.0F, 5);
            bolt.defaultFractal();
            bolt.setType(0);
            bolt.finalizeBolt();
        });
    }

    static void visDrain(MsgVisDrain m) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.world == null) return;
            java.util.Random r = mc.world.rand;
            java.util.List<com.electrifiedded.thaumcraft4.api.aspects.Aspect> prim = com.electrifiedded.thaumcraft4.api.aspects.Aspect.getPrimalAspects();
            int color = m.color >= 0 && m.color < prim.size() ? prim.get(m.color).getColor() : 0xFFFFFF;
            com.electrifiedded.thaumcraft4.client.fx.TC4Fx.visSparkle(mc.world,
                    m.x + m.dx + 0.4 + r.nextFloat() * 0.2F, m.y + m.dy + 0.4 + r.nextFloat() * 0.2F, m.z + m.dz + 0.4 + r.nextFloat() * 0.2F,
                    m.x + r.nextFloat(), m.y + r.nextFloat(), m.z + r.nextFloat(), color);
        });
    }

    static void essentiaSource(MsgEssentiaSource m) {
        Minecraft.getMinecraft().addScheduledTask(() -> com.electrifiedded.thaumcraft4.client.fx.TC4Fx.essentiaSource(
                new net.minecraft.util.math.BlockPos(m.x, m.y, m.z), new net.minecraft.util.math.BlockPos(m.x - m.dx, m.y - m.dy, m.z - m.dz), m.color));
    }
}
