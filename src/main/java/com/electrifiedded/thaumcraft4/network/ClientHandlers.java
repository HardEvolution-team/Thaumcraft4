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
                mc.world.spawnParticle(net.minecraft.util.EnumParticleTypes.REDSTONE,
                        m.x - 0.1F + r.nextFloat() * 1.2F, m.y - 0.1F + r.nextFloat() * 1.2F, m.z - 0.1F + r.nextFloat() * 1.2F,
                        Math.max(0.01F, cr), cg, cb);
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

    /** TC4 nodeBolt: a jagged line of violet sparks (the real bolt renderer is 14.3) */
    static void blockZap(MsgBlockZap m) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.world == null) return;
            java.util.Random r = mc.world.rand;
            int n = 14;
            for (int a = 0; a <= n; a++) {
                float f = a / (float) n;
                mc.world.spawnParticle(net.minecraft.util.EnumParticleTypes.REDSTONE,
                        m.x + (m.tx - m.x) * f + (r.nextFloat() - 0.5F) * 0.3F, m.y + (m.ty - m.y) * f + (r.nextFloat() - 0.5F) * 0.3F,
                        m.z + (m.tz - m.z) * f + (r.nextFloat() - 0.5F) * 0.3F, 0.6F, 0.4F, 1.0F);
            }
        });
    }
}
