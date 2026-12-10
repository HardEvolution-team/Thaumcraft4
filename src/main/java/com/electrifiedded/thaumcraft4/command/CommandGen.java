package com.electrifiedded.thaumcraft4.command;

import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.blocks.BlockCustomPlant;
import com.electrifiedded.thaumcraft4.world.WorldGenGreatwoodTrees;
import com.electrifiedded.thaumcraft4.world.WorldGenSilverwoodTrees;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

import java.util.Random;

/**
 * /tc4gen &lt;feature&gt; x y z [seed] - runs a TC4 world feature at a point (test/admin). Features: greatwood,
 * greatwood_spiders, silverwood (worldgen variant, with shimmerleaf), sapling (grows the TC4 sapling standing there).
 */
public class CommandGen extends CommandBase {
    @Override public String getName() { return "tc4gen"; }
    @Override public String getUsage(ICommandSender s) { return "/tc4gen <greatwood|greatwood_spiders|silverwood|bigtree|sapling> <x> <y> <z> [seed] | orestats|biomestats <chunkX> <chunkZ> <radius> | findbiome <regname> <radiusBlocks> | setbiome <regname> <x> <z> | node <x> <y> <z> [type|random] [modifier|none] | nodeinfo|nodetick <x> <y> <z> [ticks] | nodestats <chunkX> <chunkZ> <radius> | mound|hilltop|totem <x> <y> <z> [seed] | structstats <chunkX> <chunkZ> <radius> | loot <rarity> <n> | taint <x> <z> <radius> <ticks> (taint biome + crust patch at surface, then random ticks)"; }
    @Override public int getRequiredPermissionLevel() { return 2; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length >= 4 && args[0].equals("orestats")) {
            int cx = (int) parseLong(args[1]), cz = (int) parseLong(args[2]), rr = (int) parseLong(args[3]);
            // main thread (1.12 runs RCON commands on the RCON thread)
            server.addScheduledTask(() -> orestats(server, sender, cx, cz, rr));
            return;
        }
        if (args.length >= 3 && args[0].equals("findbiome")) {
            String name = args[1]; int rad = (int) parseLong(args[2]);
            BlockPos c = sender.getPosition();
            server.addScheduledTask(() -> findbiome(sender, name, c, rad));
            return;
        }
        if (args.length >= 4 && args[0].equals("setbiome")) {
            net.minecraft.world.biome.Biome b = net.minecraft.world.biome.Biome.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(args[1]));
            if (b == null) throw new CommandException("unknown biome " + args[1]);
            int x = (int) parseLong(args[2]), z = (int) parseLong(args[3]);
            World w = sender.getEntityWorld();
            server.addScheduledTask(() -> {
                com.electrifiedded.thaumcraft4.world.WorldUtils.setBiomeAt(w, x, z, b);
                reply(sender, ("biome at " + x + " " + z + " = " + w.getBiome(new BlockPos(x, 64, z)).getRegistryName()));
            });
            return;
        }
        if (args.length >= 5 && args[0].equals("taint")) {
            int x = (int) parseLong(args[1]), z = (int) parseLong(args[2]), r = (int) parseLong(args[3]), n = (int) parseLong(args[4]);
            World w = sender.getEntityWorld();
            server.addScheduledTask(() -> taintTest(sender, w, x, z, r, n));
            return;
        }
        if (args.length >= 4 && args[0].equals("biomestats")) {
            int cx = (int) parseLong(args[1]), cz = (int) parseLong(args[2]), rr = (int) parseLong(args[3]);
            server.addScheduledTask(() -> biomestats(sender, cx, cz, rr));
            return;
        }
        if (args.length >= 4 && args[0].startsWith("node")) {
            String sub = args[0];
            if (sub.equals("nodestats")) {
                int cx = (int) parseLong(args[1]), cz = (int) parseLong(args[2]), rr = (int) parseLong(args[3]);
                server.addScheduledTask(() -> nodestats(sender, cx, cz, rr));
                return;
            }
            BlockPos np = parseBlockPos(sender, args, 1, false);
            World nw = sender.getEntityWorld();
            String a4 = args.length > 4 ? args[4] : "", a5 = args.length > 5 ? args[5] : "";
            server.addScheduledTask(() -> node(sender, nw, sub, np, a4, a5));
            return;
        }
        if (args.length >= 3 && args[0].equals("loot")) {
            int rarity = (int) parseLong(args[1]), n = (int) parseLong(args[2]);
            java.util.Map<String, Integer> m = new java.util.TreeMap<>();
            Random lr = new Random();
            for (int i = 0; i < n; i++) {
                net.minecraft.item.ItemStack is = com.electrifiedded.thaumcraft4.world.TC4Loot.generateLoot(rarity, lr);
                m.merge(is.isEmpty() ? "EMPTY" : is.getItem().getRegistryName() + ":" + is.getMetadata() + "x" + is.getCount(), 1, Integer::sum);
            }
            reply(sender, "loot r" + rarity + " x" + n + ": " + m);
            return;
        }
        if (args.length >= 3 && args[0].equals("maze")) {
            int mx = Integer.parseInt(args[1]), mz = Integer.parseInt(args[2]);
            int w = args.length > 3 ? Integer.parseInt(args[3]) : 15, h = args.length > 4 ? Integer.parseInt(args[4]) : 15;
            long seed = args.length > 5 ? Long.parseLong(args[5]) : 1234L;
            new com.electrifiedded.thaumcraft4.world.dim.MazeThread(mx, mz, w, h, seed).run();
            int n = 0;
            for (java.util.Map.Entry<com.electrifiedded.thaumcraft4.world.dim.CellLoc, Short> en : com.electrifiedded.thaumcraft4.world.dim.MazeHandler.labyrinth.entrySet()) if (en.getValue() > 0) n++;
            reply(sender, "[tc4gen] maze cells: " + n);
            return;
        }
        if (args.length >= 2 && args[0].equals("enter")) {
            net.minecraft.entity.player.EntityPlayerMP pl = getPlayer(server, sender, args[1]);
            server.addScheduledTask(() -> {
                int dim = pl.dimension == com.electrifiedded.thaumcraft4.config.TC4Config.dimensionOuterId ? 0 : com.electrifiedded.thaumcraft4.config.TC4Config.dimensionOuterId;
                pl.timeUntilPortal = 100; // like TileEldritchPortal, else the portal beside the arrival point sends the player straight back
                pl.changeDimension(dim, new com.electrifiedded.thaumcraft4.world.dim.TeleporterThaumcraft(server.getWorld(dim)));
                reply(sender, "[tc4gen] enter dim=" + pl.dimension + " at " + pl.getPosition() + " below=" + pl.world.getBlockState(pl.getPosition().down()).getBlock().getRegistryName());
            });
            return;
        }
        if (args.length >= 5 && args[0].equals("outer")) {
            net.minecraft.entity.player.EntityPlayerMP pl = getPlayer(server, sender, args[1]);
            double ox = Double.parseDouble(args[2]), oy = Double.parseDouble(args[3]), oz = Double.parseDouble(args[4]);
            server.addScheduledTask(() -> {
                int dim = pl.dimension == com.electrifiedded.thaumcraft4.config.TC4Config.dimensionOuterId ? 0 : com.electrifiedded.thaumcraft4.config.TC4Config.dimensionOuterId;
                pl.changeDimension(dim, new com.electrifiedded.thaumcraft4.world.dim.TeleporterThaumcraft(server.getWorld(dim)));
                pl.setPositionAndUpdate(ox, oy, oz);
            });
            return;
        }
        if (args.length >= 4 && args[0].equals("structstats")) {
            int cx = (int) parseLong(args[1]), cz = (int) parseLong(args[2]), rr = (int) parseLong(args[3]);
            server.addScheduledTask(() -> structstats(sender, cx, cz, rr));
            return;
        }
        if (args.length >= 4 && (args[0].equals("mound") || args[0].equals("hilltop") || args[0].equals("totem"))) {
            BlockPos sp = parseBlockPos(sender, args, 1, false);
            Random sr = args.length > 4 ? new Random(parseLong(args[4])) : new Random();
            World sw = sender.getEntityWorld();
            String kind = args[0];
            server.addScheduledTask(() -> {
                for (int dx = 0; dx <= 1; dx++) for (int dz = 0; dz <= 1; dz++) sw.getChunk((sp.getX() >> 4) + dx, (sp.getZ() >> 4) + dz);
                // y = 0: surface like the world generator (mound: height at its centre - 9)
                int y = sp.getY() > 0 ? sp.getY() : kind.equals("mound") ? sw.getHeight(sp.getX() + 9, sp.getZ() + 9) - 9 : sw.getHeight(sp.getX(), sp.getZ());
                boolean ok = com.electrifiedded.thaumcraft4.world.ThaumcraftWorldGenerator.generateStructureAt(kind, sw, sr, sp.getX(), y, sp.getZ());
                reply(sender, kind + " at " + sp.getX() + " " + y + " " + sp.getZ() + ": " + (ok ? "generated" : "failed")
                        + (!ok && kind.equals("mound") ? " " + com.electrifiedded.thaumcraft4.world.WorldGenMound.diag(sw, sp.getX(), y, sp.getZ()) : ""));
            });
            return;
        }
        if (args.length >= 5 && args[0].equals("champion")) {
            int id = (int) parseLong(args[1]);
            BlockPos cp = parseBlockPos(sender, args, 2, false);
            World cw = sender.getEntityWorld();
            server.addScheduledTask(() -> {
                java.util.List<net.minecraft.entity.monster.EntityMob> l = cw.getEntitiesWithinAABB(net.minecraft.entity.monster.EntityMob.class, new net.minecraft.util.math.AxisAlignedBB(cp).grow(4));
                if (l.isEmpty()) { reply(sender, "[tc4gen] champion: no mob near"); return; }
                l.removeIf(x -> com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents.isChampion(x) && !x.getCustomNameTag().isEmpty() && x.ticksExisted > 0 && x.getEntityData().getBoolean("tc4done"));
                net.minecraft.entity.monster.EntityMob m = l.get(0);
                m.getEntityData().setBoolean("tc4done", true);
                com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents.makeChampion(m, true);
                if (id >= 0) {
                    net.minecraft.entity.ai.attributes.IAttributeInstance a = m.getEntityAttribute(com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents.CHAMPION_MOD);
                    for (com.electrifiedded.thaumcraft4.entities.mods.ChampionModifier cm : com.electrifiedded.thaumcraft4.entities.mods.ChampionModifier.mods) a.removeModifier(cm.attributeMod);
                    a.applyModifier(com.electrifiedded.thaumcraft4.entities.mods.ChampionModifier.mods[id].attributeMod);
                    m.setCustomNameTag(com.electrifiedded.thaumcraft4.entities.mods.ChampionModifier.mods[id].getModNameLocalized() + " " + m.getName());
                }
                // attack test: effect on a victim (a second mob / the sender)
                int t = com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents.getMod(m);
                net.minecraft.entity.EntityLivingBase victim = l.size() > 1 ? l.get(1) : null; if (victim != null) victim.setHealth(victim.getMaxHealth());
                String res = "";
                if (victim != null) {
                    float before = victim.getHealth();
                    float out = 0; for (int q = 0; q < 30; q++) out = com.electrifiedded.thaumcraft4.entities.mods.ChampionModifier.mods[t].effect.perform(m, victim, net.minecraft.util.DamageSource.causeMobDamage(m), 4.0F);
                    res = " effect(4.0)=" + out + " victim hp " + before + "->" + victim.getHealth() + " fire=" + victim.isBurning() + " effects=" + victim.getActivePotionEffects();
                }
                reply(sender, "[tc4gen] champion " + t + " name=" + m.getCustomNameTag() + " maxhp=" + m.getMaxHealth() + res);
            });
            return;
        }
        if (args.length < 4) throw new CommandException(getUsage(sender));
        BlockPos p = parseBlockPos(sender, args, 1, false);
        Random r = args.length > 4 ? new Random(parseLong(args[4])) : new Random();
        World w = sender.getEntityWorld();
        boolean ok;
        switch (args[0]) {
            case "ring" -> ok = new com.electrifiedded.thaumcraft4.world.WorldGenEldritchRing().generate(w, r, p.getX() >> 4, p.getZ() >> 4, p.getX(), p.getY(), p.getZ());
            case "greatwood" -> ok = new WorldGenGreatwoodTrees(false).generate(w, r, p.getX(), p.getY(), p.getZ(), false);
            case "greatwood_spiders" -> ok = new WorldGenGreatwoodTrees(false).generate(w, r, p.getX(), p.getY(), p.getZ(), true);
            case "bigtree" -> ok = new com.electrifiedded.thaumcraft4.world.WorldGenBigMagicTree(false).generate(w, r, p.getX(), p.getY(), p.getZ());
            case "silverwood" -> ok = new WorldGenSilverwoodTrees(false, 7, 4).generate(w, r, p.getX(), p.getY(), p.getZ());
            case "sapling" -> {
                if (w.getBlockState(p).getBlock() != ConfigBlocks.blockCustomPlant) throw new CommandException("no TC4 sapling at " + p);
                BlockCustomPlant b = (BlockCustomPlant) ConfigBlocks.blockCustomPlant;
                int m = b.getMetaFromState(w.getBlockState(p));
                if (m == 0) b.growGreatTree(w, p.getX(), p.getY(), p.getZ(), r);
                else if (m == 1) b.growSilverTree(w, p.getX(), p.getY(), p.getZ(), r);
                ok = w.getBlockState(p).getBlock() != ConfigBlocks.blockCustomPlant;
            }
            default -> throw new CommandException(getUsage(sender));
        }
        reply(sender, (args[0] + " at " + p.getX() + " " + p.getY() + " " + p.getZ() + ": " + (ok ? "generated" : "failed")));
    }

    /** loads/generates chunks like orestats and counts structure markers: loot urns/crates (2 per mound), spawners, totem blocks, node totems */
    private static void structstats(ICommandSender sender, int cx, int cz, int r) {
        World w = sender.getEntityWorld();
        long t = System.nanoTime();
        for (int x = cx - r - 1; x <= cx + r + 1; x++) for (int z = cz - r - 1; z <= cz + r + 1; z++) w.getChunk(x, z);
        long ms = (System.nanoTime() - t) / 1000000;
        int loot = 0, spawners = 0, totem = 0, nodeTotem = 0, chests = 0;
        for (int x = cx - r; x <= cx + r; x++) for (int z = cz - r; z <= cz + r; z++) {
            net.minecraft.world.chunk.Chunk c = w.getChunk(x, z);
            for (net.minecraft.world.chunk.storage.ExtendedBlockStorage s : c.getBlockStorageArray()) {
                if (s == null) continue;
                for (int i = 0; i < 4096; i++) {
                    net.minecraft.block.state.IBlockState st = s.get(i & 15, i >> 8, (i >> 4) & 15);
                    net.minecraft.block.Block b = st.getBlock();
                    if (b == ConfigBlocks.blockLootUrn || b == ConfigBlocks.blockLootCrate) loot++;
                    else if (b == net.minecraft.init.Blocks.MOB_SPAWNER) spawners++;
                    else if (b == net.minecraft.init.Blocks.CHEST || b == net.minecraft.init.Blocks.TRAPPED_CHEST) chests++;
                    else if (b == ConfigBlocks.blockCosmeticSolid) {
                        int m = b.getMetaFromState(st);
                        if (m == 0) totem++;
                        else if (m == 8) nodeTotem++;
                    }
                }
            }
        }
        int n = (2 * r + 1) * (2 * r + 1);
        reply(sender, "structstats " + n + " chunks (" + ms + " ms): loot blocks " + loot + " (~" + loot / 2 + " mounds), spawners " + spawners
                + ", chests " + chests + ", totem blocks " + totem + ", node totems " + nodeTotem);
    }

    /** loads/generates a (2r+3)^2 chunk square and counts TC4 ores (per meta) in the inner (2r+1)^2 populated chunks */
    private static void orestats(MinecraftServer server, ICommandSender sender, int cx, int cz, int r) {
        World w = sender.getEntityWorld();
        long t = System.nanoTime();
        for (int x = cx - r - 1; x <= cx + r + 1; x++) for (int z = cz - r - 1; z <= cz + r + 1; z++) w.getChunk(x, z);
        long ms = (System.nanoTime() - t) / 1000000;
        int[] n = new int[16];
        int chunks = 0, coal = 0, populated = 0;
        for (int x = cx - r; x <= cx + r; x++) for (int z = cz - r; z <= cz + r; z++) {
            net.minecraft.world.chunk.Chunk c = w.getChunk(x, z);
            chunks++;
            if (c.isPopulated()) populated++;
            for (int bx = 0; bx < 16; bx++) for (int bz = 0; bz < 16; bz++) for (int by = 0; by < 256; by++) {
                net.minecraft.block.state.IBlockState st = c.getBlockState(bx, by, bz);
                if (st.getBlock() == net.minecraft.init.Blocks.COAL_ORE) coal++;
                if (st.getBlock() == ConfigBlocks.blockCustomOre) n[st.getBlock().getMetaFromState(st)]++;
            }
        }
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < 16; i++) if (n[i] > 0) b.append(i).append('=').append(n[i]).append(' ');
        String msg = ("orestats " + chunks + " chunks (gen " + ms + " ms): " + b.toString().trim()
                + " | coal " + coal + " populated " + populated + " | per chunk cinnabar " + String.format("%.1f", n[0] / (float) chunks) + ", amber " + String.format("%.1f", n[7] / (float) chunks));
        org.apache.logging.log4j.LogManager.getLogger("thaumcraft4").info(msg);
        reply(sender, (msg));
    }

    /** nearest column of the biome on a 16-block grid (biome provider only, no chunk generation) */
    private static void findbiome(ICommandSender sender, String name, BlockPos c, int rad) {
        World w = sender.getEntityWorld();
        net.minecraft.world.biome.BiomeProvider bp = w.getBiomeProvider();
        long t = System.nanoTime();
        int found = 0; BlockPos best = null; double bd = Double.MAX_VALUE;
        for (int x = -rad; x <= rad; x += 16) for (int z = -rad; z <= rad; z += 16) {
            BlockPos q = c.add(x, 0, z);
            net.minecraft.world.biome.Biome b = bp.getBiome(q);
            if (b.getRegistryName() != null && b.getRegistryName().toString().equals(name)) {
                found++;
                double d = (double) x * x + (double) z * z;
                if (d < bd) { bd = d; best = q; }
            }
        }
        reply(sender, ("findbiome " + name + ": " + found + " columns, nearest " + (best == null ? "none" : best.getX() + " " + best.getZ())
                + " (" + (System.nanoTime() - t) / 1000000 + " ms)"));
    }

    /** generates a (2r+3)^2 chunk square and counts biome features in the inner populated chunks, with biome histogram */
    private static void biomestats(ICommandSender sender, int cx, int cz, int r) {
        World w = sender.getEntityWorld();
        long t = System.nanoTime();
        for (int x = cx - r - 1; x <= cx + r + 1; x++) for (int z = cz - r - 1; z <= cz + r + 1; z++) w.getChunk(x, z);
        long gen = (System.nanoTime() - t) / 1000000;
        java.util.Map<String, Integer> biomes = new java.util.TreeMap<>(), blocks = new java.util.TreeMap<>();
        for (int x = (cx - r) * 16; x < (cx + r + 1) * 16; x++) for (int z = (cz - r) * 16; z < (cz + r + 1) * 16; z++) {
            biomes.merge(String.valueOf(w.getBiome(new BlockPos(x, 64, z)).getRegistryName()), 1, Integer::sum);
            for (int y = 40; y < 140; y++) {
                net.minecraft.block.Block b = w.getBlockState(new BlockPos(x, y, z)).getBlock();
                String n = b == ConfigBlocks.blockCustomPlant ? "custom_plant:" + b.getMetaFromState(w.getBlockState(new BlockPos(x, y, z)))
                        : b == ConfigBlocks.blockManaPod ? "mana_pod" : b == ConfigBlocks.blockMagicalLog ? "magical_log"
                        : b == net.minecraft.init.Blocks.MOSSY_COBBLESTONE ? "mossy" : b == net.minecraft.init.Blocks.RED_MUSHROOM_BLOCK || b == net.minecraft.init.Blocks.BROWN_MUSHROOM_BLOCK ? "mushroom_block"
                        : b == net.minecraft.init.Blocks.RED_FLOWER ? "red_flower" : b == net.minecraft.init.Blocks.YELLOW_FLOWER ? "yellow_flower" : null;
                if (n != null) blocks.merge(n, 1, Integer::sum);
            }
        }
        reply(sender, ("biomestats " + cx + "," + cz + " r" + r + " gen " + gen + " ms; biomes " + biomes + "; blocks " + blocks));
    }

    /** RCON replies of scheduled tasks are lost (the RCON call has returned), so results also go to the log */
    private static String describe(com.electrifiedded.thaumcraft4.tiles.TileNode n) {
        StringBuilder b = new StringBuilder(n.getId() + " " + n.getNodeType() + "/" + n.getNodeModifier() + " lock=" + n.getLock() + " vis:");
        for (com.electrifiedded.thaumcraft4.api.aspects.Aspect a : n.getAspectsBase().getAspects())
            b.append(' ').append(a.getTag()).append('=').append(n.getAspects().getAmount(a)).append('/').append(n.getNodeVisBase(a));
        for (com.electrifiedded.thaumcraft4.api.aspects.Aspect a : n.getAspects().getAspects())
            if (n.getAspectsBase().getAmount(a) == 0 && n.getAspects().getAmount(a) > 0) b.append(' ').append(a.getTag()).append('=').append(n.getAspects().getAmount(a)).append("/0");
        return b.toString();
    }

    private static void node(ICommandSender sender, World w, String sub, BlockPos p, String type, String mod) {
        if (sub.equals("node")) {
            com.electrifiedded.thaumcraft4.world.ThaumcraftWorldGenerator.createRandomNodeAt(w, p.getX(), p.getY(), p.getZ(), w.rand, false, false, false);
            if (w.getTileEntity(p) instanceof com.electrifiedded.thaumcraft4.tiles.TileNode n) {
                if (!type.isEmpty() && !type.equals("random")) n.setNodeType(com.electrifiedded.thaumcraft4.api.nodes.NodeType.valueOf(type.toUpperCase(java.util.Locale.ROOT)));
                if (mod.equals("none")) n.setNodeModifier(null);
                else if (!mod.isEmpty()) n.setNodeModifier(com.electrifiedded.thaumcraft4.api.nodes.NodeModifier.valueOf(mod.toUpperCase(java.util.Locale.ROOT)));
                n.nodeChange();
                reply(sender, "node " + describe(n));
            } else reply(sender, "node: no node tile at " + p);
            return;
        }
        if (!(w.getTileEntity(p) instanceof com.electrifiedded.thaumcraft4.tiles.TileNode n)) {
            reply(sender, sub + ": no node at " + p);
            return;
        }
        if (sub.equals("nodetick")) {
            int t = type.isEmpty() ? 1200 : Integer.parseInt(type);
            for (int i = 0; i < t && !n.isInvalid() && w.getTileEntity(p) == n; i++) n.updateEntity();
            if (w.getTileEntity(p) != n) {
                reply(sender, "nodetick: node vanished, block now " + w.getBlockState(p));
                return;
            }
        }
        reply(sender, sub + " " + describe(n));
    }

    private static void nodestats(ICommandSender sender, int cx, int cz, int r) {
        World w = sender.getEntityWorld();
        for (int x = cx - r; x <= cx + r; x++) for (int z = cz - r; z <= cz + r; z++) w.getChunk(x, z);
        int count = 0;
        java.util.Map<String, Integer> types = new java.util.TreeMap<>();
        int minX = (cx - r) * 16, maxX = (cx + r) * 16 + 15, minZ = (cz - r) * 16, maxZ = (cz + r) * 16 + 15;
        for (net.minecraft.tileentity.TileEntity te : new java.util.ArrayList<>(w.loadedTileEntityList)) {
            if (!(te instanceof com.electrifiedded.thaumcraft4.tiles.TileNode n)) continue;
            BlockPos q = te.getPos();
            if (q.getX() < minX || q.getX() > maxX || q.getZ() < minZ || q.getZ() > maxZ) continue;
            count++;
            types.merge(n.getNodeType() + "/" + n.getNodeModifier(), 1, Integer::sum);
            if (count <= 5) reply(sender, describe(n));
        }
        int chunks = (2 * r + 1) * (2 * r + 1);
        reply(sender, "nodestats: " + count + " nodes in " + chunks + " chunks (1 per " + (count > 0 ? chunks / count : chunks) + ") " + types);
    }

    private static void reply(ICommandSender sender, String msg) {
        com.electrifiedded.thaumcraft4.Thaumcraft4.LOG.info("[tc4gen] " + msg);
        sender.sendMessage(new TextComponentString(msg));
    }

    /** 4.6 test: taint biome in a radius, crusted taint 3x3 at the surface + a soil pillar, then n random-tick rounds. */
    private void taintTest(ICommandSender sender, World w, int x, int z, int r, int n) {
        net.minecraft.block.Block taint = com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockTaint;
        net.minecraft.block.Block fib = com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockTaintFibres;
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++)
            com.electrifiedded.thaumcraft4.world.WorldUtils.setBiomeAt(w, x + dx, z + dz, com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes.biomeTaint);
        int y = w.getHeight(x, z);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
            w.setBlockState(new BlockPos(x + dx, y - 1, z + dz), com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(taint, 0), 3);
        // a floating crust block to test falling
        w.setBlockState(new BlockPos(x + r / 2, y + 4, z), com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(taint, 0), 3);
        java.util.Random rand = new java.util.Random(1);
        int ticks = 0;
        for (int i = 0; i < n; i++) {
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) for (int dy = -4; dy <= 6; dy++) {
                BlockPos p = new BlockPos(x + dx, y + dy, z + dz);
                net.minecraft.block.state.IBlockState st = w.getBlockState(p);
                if ((st.getBlock() == taint || st.getBlock() == fib) && rand.nextInt(16) == 0) { st.getBlock().randomTick(w, p, st, rand); ticks++; }
            }
        }
        int[] c = new int[4]; // crust/soil/fibres/goo
        int falling = w.getEntities(com.electrifiedded.thaumcraft4.entities.EntityFallingTaint.class, e -> true).size();
        int biome = 0;
        for (int dx = -r - 2; dx <= r + 2; dx++) for (int dz = -r - 2; dz <= r + 2; dz++) {
            if (w.getBiome(new BlockPos(x + dx, 64, z + dz)) == com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes.biomeTaint) biome++;
            for (int dy = -4; dy <= 6; dy++) {
                net.minecraft.block.state.IBlockState st = w.getBlockState(new BlockPos(x + dx, y + dy, z + dz));
                if (st.getBlock() == taint) c[com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.meta(st) == 1 ? 1 : 0]++;
                else if (st.getBlock() == fib) c[2]++;
                else if (st.getBlock() == com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockFluxGoo) c[3]++;
            }
        }
        reply(sender, "taint test at " + x + " " + y + " " + z + ": ticks=" + ticks + " crust=" + c[0] + " soil=" + c[1] + " fibres=" + c[2]
                + " goo=" + c[3] + " fallingEntities=" + falling + " taintBiomeCols=" + biome + "/" + (2 * r + 5) * (2 * r + 5));
    }
}
