package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.world.biomes.BiomeHandler;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockMatcher;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;

import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.nodes.NodeModifier;
import com.electrifiedded.thaumcraft4.api.nodes.NodeType;
import com.electrifiedded.thaumcraft4.tiles.TileNode;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.gen.ChunkProviderServer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

/**
 * TC4 ThaumcraftWorldGenerator (IWorldGenerator, weight 0). So far: ores (4.1), aura nodes (4.3); vegetation
 * (4.2), aura nodes (4.3), structures (4.5), nether and the Outer Lands come with their stages. 1.12 population
 * convention: positions are chunk-local + the vanilla +8 inside WorldGenMinable, so veins stay in loaded chunks.
 */
public final class ThaumcraftWorldGenerator implements IWorldGenerator {
    public static final ThaumcraftWorldGenerator INSTANCE = new ThaumcraftWorldGenerator();
    private static final BlockMatcher STONE = BlockMatcher.forBlock(Blocks.STONE);
    private static final HashMap<Integer, Integer> dimensionBlacklist = new HashMap<>();
    private static final HashMap<Integer, Integer> biomeBlacklist = new HashMap<>();

    private ThaumcraftWorldGenerator() {}

    // ---- aura nodes (4.3) ----

    private static final List<Aspect> basicAspects = new ArrayList<>(), complexAspects = new ArrayList<>();

    private static void sortAspects() {
        if (!basicAspects.isEmpty()) return;
        for (Aspect as : Aspect.aspects.values()) (as.getComponents() != null ? complexAspects : basicAspects).add(as);
    }

    /** TC4 createRandomNodeAt: type/modifier/aspects from rarity config, biome aura and surroundings. */
    public static void createRandomNodeAt(World world, int x, int y, int z, Random random, boolean silverwood, boolean eerie, boolean small) {
        sortAspects();
        NodeType type = NodeType.NORMAL;
        if (silverwood) type = NodeType.PURE;
        else if (eerie) type = NodeType.DARK;
        else if (random.nextInt(TC4Config.specialNodeRarity) == 0) {
            int r = random.nextInt(10);
            type = r < 3 ? NodeType.DARK : r < 6 ? NodeType.UNSTABLE : r < 9 ? NodeType.PURE : NodeType.HUNGRY;
        }
        NodeModifier modifier = null;
        if (random.nextInt(Math.max(1, TC4Config.specialNodeRarity / 2)) == 0) modifier = NodeModifier.values()[random.nextInt(3)];
        Biome bg = world.getBiome(new BlockPos(x, 0, z));
        int baura = BiomeHandler.getBiomeAura(bg);
        if (type != NodeType.PURE && bg == TC4Biomes.biomeTaint) {
            baura = (int) (baura * 1.5F);
            if (random.nextBoolean()) {
                type = NodeType.TAINTED;
                baura = (int) (baura * 1.5F);
            }
        }
        if (silverwood || small) baura /= 4;
        baura = Math.max(baura, 2);
        int value = random.nextInt(baura / 2) + baura / 2;
        Aspect ra = BiomeHandler.getRandomBiomeTag(bg, random);
        AspectList al = new AspectList();
        if (ra != null) al.add(ra, 2);
        else {
            al.add(complexAspects.get(random.nextInt(complexAspects.size())), 1);
            al.add(basicAspects.get(random.nextInt(basicAspects.size())), 1);
        }
        for (int a = 0; a < 3; a++) {
            if (random.nextBoolean()) {
                List<Aspect> from = random.nextInt(TC4Config.specialNodeRarity) == 0 ? complexAspects : basicAspects;
                al.merge(from.get(random.nextInt(from.size())), 1);
            }
        }
        if (type == NodeType.HUNGRY) {
            al.merge(Aspect.HUNGER, 2);
            if (random.nextBoolean()) al.merge(Aspect.GREED, 1);
        } else if (type == NodeType.PURE) {
            al.merge(random.nextBoolean() ? Aspect.LIFE : Aspect.ORDER, 2);
        } else if (type == NodeType.DARK) {
            if (random.nextBoolean()) al.merge(Aspect.DEATH, 1);
            if (random.nextBoolean()) al.merge(Aspect.UNDEAD, 1);
            if (random.nextBoolean()) al.merge(Aspect.ENTROPY, 1);
            if (random.nextBoolean()) al.merge(Aspect.DARKNESS, 1);
        }
        int water = 0, lava = 0, stone = 0, foliage = 0;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int xx = -5; xx <= 5; xx++)
            for (int yy = -5; yy <= 5; yy++)
                for (int zz = -5; zz <= 5; zz++) {
                    m.setPos(x + xx, y + yy, z + zz);
                    if (m.getY() < 0 || m.getY() > 255 || !world.isBlockLoaded(m)) continue;
                    IBlockState s = world.getBlockState(m);
                    Material mat = s.getMaterial();
                    if (mat == Material.WATER) water++;
                    else if (mat == Material.LAVA) lava++;
                    else if (s.getBlock() == Blocks.STONE) stone++;
                    if (s.getBlock().isFoliage(world, m)) foliage++;
                }
        if (water > 100) al.merge(Aspect.WATER, 1);
        if (lava > 100) {
            al.merge(Aspect.FIRE, 1);
            al.merge(Aspect.EARTH, 1);
        }
        if (stone > 500) al.merge(Aspect.EARTH, 1);
        if (foliage > 100) al.merge(Aspect.PLANT, 1);
        Aspect[] sorted = al.getAspectsSorted();
        int[] spread = new int[sorted.length];
        float total = 0.0F;
        for (int i = 0; i < sorted.length; i++) {
            spread[i] = al.getAmount(sorted[i]) == 2 ? 50 + random.nextInt(25) : 25 + random.nextInt(50);
            total += spread[i];
        }
        for (int i = 0; i < sorted.length; i++) al.merge(sorted[i], (int) (spread[i] / total * value));
        createNodeAt(world, x, y, z, type, modifier, al);
    }

    /** TC4 createNodeAt: an airy node block if the spot is empty (else the block's own node tile: knot, totem). */
    public static void createNodeAt(World world, int x, int y, int z, NodeType nt, NodeModifier nm, AspectList al) {
        BlockPos p = new BlockPos(x, y, z);
        if (world.isAirBlock(p)) world.setBlockState(p, LegacyMetaBlock.state(ConfigBlocks.blockAiry, 0), 2 | 16);
        TileEntity te = world.getTileEntity(p);
        if (te instanceof TileNode node) {
            node.setNodeType(nt);
            node.setNodeModifier(nm);
            node.setAspects(al);
            node.markDirty();
        }
        IBlockState s = world.getBlockState(p);
        world.notifyBlockUpdate(p, s, s, 3);
    }

    /** TC4 generateWildNodes: 1 in nodeRarity chunks, on the first uncovered spot, up to 3 blocks above. */
    private static boolean generateWildNodes(World world, Random random, int chunkX, int chunkZ, boolean auraGen) {
        if (!TC4Config.genAura || random.nextInt(TC4Config.nodeRarity) != 0 || auraGen) return false;
        int x = chunkX * 16 + 8 + random.nextInt(16), z = chunkZ * 16 + 8 + random.nextInt(16);
        int q = firstUncoveredY(world, x, z);
        if (q < 2) q = world.provider.getAverageGroundLevel() + random.nextInt(64) - 32 + firstUncoveredY(world, x, z);
        if (q < 2) q = 32 + random.nextInt(64);
        if (world.isAirBlock(new BlockPos(x, q + 1, z))) q++;
        int p = random.nextInt(4);
        BlockPos bp = new BlockPos(x, q + p, z);
        if (world.isAirBlock(bp) || world.getBlockState(bp).getBlock().isReplaceable(world, bp)) q += p;
        if (q > world.getActualHeight() - 1) return false;
        createRandomNodeAt(world, x, q, z, random, false, false, false);
        return true;
    }

    /** TC4 Utils.getFirstUncoveredY: the first y (from 5 up) with air above. */
    private static int firstUncoveredY(World world, int x, int z) {
        int y = 5;
        while (y < world.getActualHeight() - 1 && !world.isAirBlock(new BlockPos(x, y + 1, z))) y++;
        return y;
    }

    /**
     * TC4 put one node above every scattered feature (temple/hut) via MapGenScatteredFeature.getNearestInstance per
     * chunk (slow). Here: the north-west-most populated chunk whose centre lies in a "Temple" structure gets it.
     */
    private static boolean generateStructureNode(World world, Random random, int chunkX, int chunkZ) {
        if (!(world.getChunkProvider() instanceof ChunkProviderServer cps)) return false;
        int cx = chunkX * 16 + 16, cz = chunkZ * 16 + 16; // centre of the populated 2x2 area
        BlockPos c = new BlockPos(cx, 64, cz);
        try {
            if (!cps.isInsideStructure(world, "Temple", c)) return false;
            if (cps.isInsideStructure(world, "Temple", c.west(16)) || cps.isInsideStructure(world, "Temple", c.north(16))) return false;
        } catch (RuntimeException e) {
            return false;
        }
        createRandomNodeAt(world, cx, world.getHeight(cx, cz) + 3, cz, random, false, false, false);
        return true;
    }

    // ---- blacklists (TC4 API / IMC): level 0 = nothing, 1 = no trees/vegetation, 2 = no ores/aura ----

    public static void addDimBlacklist(int dim, int level) { dimensionBlacklist.put(dim, level); }

    public static int getDimBlacklist(int dim) { return dimensionBlacklist.getOrDefault(dim, -1); }

    public static void addBiomeBlacklist(int biome, int level) { biomeBlacklist.put(biome, level); }

    public static int getBiomeBlacklist(int biome) { return biomeBlacklist.getOrDefault(biome, -1); }

    // ---- generation ----

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator gen, IChunkProvider provider) {
        worldGeneration(random, chunkX, chunkZ, world, true);
    }

    public void worldGeneration(Random random, int chunkX, int chunkZ, World world, boolean newGen) {
        int dim = world.provider.getDimension();
        if (dim == TC4Config.dimensionOuterId) {
            if (newGen) com.electrifiedded.thaumcraft4.world.dim.MazeHandler.generateEldritch(world, random, chunkX, chunkZ);
            return;
        }
        if (dim == 1) return;
        if (dim == -1) {
            // TC4 called generateTotem here too, but its dimension check (0 or 1) never let a totem into the nether
            if (newGen || TC4Config.regenAura) generateWildNodes(world, random, chunkX, chunkZ, false);
            return;
        }
        generateSurface(world, random, chunkX, chunkZ, newGen);
    }

    private void generateSurface(World world, Random random, int chunkX, int chunkZ, boolean newGen) {
        int blacklist = getDimBlacklist(world.provider.getDimension());
        boolean flat = world.getWorldType() == net.minecraft.world.WorldType.FLAT;
        if (blacklist == -1 && TC4Config.genTrees && !flat && (newGen || TC4Config.regenTrees)) generateVegetation(world, random, chunkX, chunkZ);
        if (blacklist != 0 && blacklist != 2) generateOres(world, random, chunkX, chunkZ, newGen);
        boolean auraGen = false;
        if (blacklist != 0 && blacklist != 2 && TC4Config.genAura && (newGen || TC4Config.regenAura)) {
            auraGen = generateStructureNode(world, random, chunkX, chunkZ);
            auraGen = generateWildNodes(world, random, chunkX, chunkZ, auraGen) || auraGen;
        }
        if (blacklist == -1 && TC4Config.genStructure && world.provider.getDimension() == 0 && !flat && (newGen || TC4Config.regenStructure)) {
            auraGen = generateStructures(world, random, chunkX, chunkZ) || auraGen;
            generateTotem(world, random, chunkX, chunkZ, auraGen, newGen);
        }
    }

    // ---- vegetation outside the TC4 biomes (TC4 generateVegetation) ----

    /** Positions are offset into the populated 2x2 area (TC4 used the bare chunk corner -> cascading gen); big trees at +12..19 so crowns stay inside. */
    private static void generateVegetation(World world, Random random, int chunkX, int chunkZ) {
        Biome bgb = world.getBiome(new BlockPos(chunkX * 16 + 8, 0, chunkZ * 16 + 8));
        if (getBiomeBlacklist(Biome.getIdForBiome(bgb)) != -1) return;
        if (random.nextInt(60) == 3) generateSilverwood(world, random, chunkX, chunkZ);
        if (random.nextInt(25) == 7) generateGreatwood(world, random, chunkX, chunkZ);
        int x = chunkX * 16 + 8 + random.nextInt(16), z = chunkZ * 16 + 8 + random.nextInt(16);
        int y = world.getHeight(x, z);
        if (y <= world.getActualHeight()) {
            Biome b = world.getBiome(new BlockPos(x, 0, z));
            if (b.topBlock.getBlock() == Blocks.SAND && b.getDefaultTemperature() > 1.0F && random.nextInt(30) == 0)
                new WorldGenCustomFlowers(ConfigBlocks.blockCustomPlant, 3).generate(world, random, x, y, z);
        }
    }

    public static boolean generateGreatwood(World world, Random random, int chunkX, int chunkZ) {
        int x = chunkX * 16 + 12 + random.nextInt(8), z = chunkZ * 16 + 12 + random.nextInt(8);
        int y = world.getHeight(x, z);
        Biome bio = world.getBiome(new BlockPos(x, 0, z));
        return BiomeHandler.getBiomeSupportsGreatwood(bio) > random.nextFloat() && areaLoaded(world, x, z, 16)
                && new WorldGenGreatwoodTrees(false).generate(world, random, x, y, z, random.nextInt(8) == 0);
    }

    public static boolean generateSilverwood(World world, Random random, int chunkX, int chunkZ) {
        int x = chunkX * 16 + 12 + random.nextInt(8), z = chunkZ * 16 + 12 + random.nextInt(8);
        int y = world.getHeight(x, z);
        Biome bio = world.getBiome(new BlockPos(x, 0, z));
        if (bio == TC4Biomes.biomeMagicalForest || bio == TC4Biomes.biomeTaint
                || !net.minecraftforge.common.BiomeDictionary.hasType(bio, net.minecraftforge.common.BiomeDictionary.Type.MAGICAL)
                && bio != net.minecraft.init.Biomes.FOREST_HILLS && bio != net.minecraft.init.Biomes.BIRCH_FOREST_HILLS) return false;
        return areaLoaded(world, x, z, 16) && new WorldGenSilverwoodTrees(false, 7, 4).generate(world, random, x, y, z);
    }

    /** Big trees reach past the populated 2x2 chunks: grow only if every chunk within r blocks is already loaded. */
    private static boolean areaLoaded(World w, int x, int z, int r) {
        for (int cx = (x - r) >> 4; cx <= (x + r) >> 4; cx++)
            for (int cz = (z - r) >> 4; cz <= (z + r) >> 4; cz++)
                if (!com.electrifiedded.archaiclib.legacy.world.LegacyGenUtil.chunkLoaded(w, cx, cz)) return false;
        return true;
    }

    // ---- structures (4.5) ----

    /**
     * TC4: 1/150 barrow mound, else 1/66 eldritch ring (with its Outer Lands maze -> stage 13), else 1/40 hilltop
     * stones. Origins stay inside the populated 2x2 chunk area (mound 19x19 at chunk + 0..12, hilltop +-3 at +8..23).
     */
    private static boolean generateStructures(World world, Random random, int chunkX, int chunkZ) {
        int x = chunkX * 16 + 8 + random.nextInt(16), z = chunkZ * 16 + 8 + random.nextInt(16);
        int y = world.getHeight(x, z) - 9;
        if (y >= world.getActualHeight()) return false;
        if (random.nextInt(150) == 0) {
            int mx = chunkX * 16 + random.nextInt(13), mz = chunkZ * 16 + random.nextInt(13);
            int my = world.getHeight(mx + 9, mz + 9) - 9;
            if (new WorldGenMound().generate(world, random, mx, my, mz)) {
                createRandomNodeAt(world, mx + 9, my + 8, mz + 9, random, false, true, false);
                return true;
            }
        } else if (random.nextInt(66) == 0) {
            if (ELDRITCH_RING.generate(world, random, chunkX, chunkZ, x, y + 8, z)) {
                // the dark node floating above the altar that the Oculus wand trigger needs
                createRandomNodeAt(world, x, y + 8 + 2, z, random, false, true, false);
                return true;
            }
        } else if (random.nextInt(40) == 0) {
            y += 9;
            if (new WorldGenHilltopStones().generate(world, random, x, y, z)) {
                createRandomNodeAt(world, x, y + 5, z, random, false, true, false);
                return true;
            }
        }
        return false;
    }

    private static final WorldGenEldritchRing ELDRITCH_RING = new WorldGenEldritchRing();

    private static boolean isTotemGround(net.minecraft.block.Block b) {
        return b == Blocks.GRASS || b == Blocks.SAND || b == Blocks.DIRT || b == Blocks.STONE || b == Blocks.NETHERRACK;
    }

    private static boolean totemFree(World world, int x, int y, int z) {
        BlockPos p = new BlockPos(x, y, z);
        net.minecraft.block.Block b = world.getBlockState(p).getBlock();
        return world.isAirBlock(p) || b == Blocks.SNOW_LAYER || b == Blocks.TALLGRASS;
    }

    /** TC4 generateTotem: 1 in nodeRarity*10 chunks without another aura feature, obsidian totem with a node on top. */
    private static void generateTotem(World world, Random random, int chunkX, int chunkZ, boolean auraGen, boolean newGen) {
        if (!newGen || auraGen || random.nextInt(TC4Config.nodeRarity * 10) != 0) return;
        totemAt(world, random, chunkX * 16 + 8 + random.nextInt(16), chunkZ * 16 + 8 + random.nextInt(16));
    }

    private static boolean totemAt(World world, Random random, int x, int z) {
        int topy = world.getHeight(x, z) - 1;
        if (topy > world.getActualHeight() || topy < 1) return false;
        BlockPos tp = new BlockPos(x, topy, z);
        IBlockState ts = world.getBlockState(tp);
        if (ts.getBlock().isLeaves(ts, world, tp)) {
            do topy--; while (world.getBlockState(new BlockPos(x, topy, z)).getBlock() != Blocks.GRASS && topy > 40);
        }
        net.minecraft.block.Block b = world.getBlockState(new BlockPos(x, topy, z)).getBlock();
        if (b == Blocks.SNOW_LAYER || b == Blocks.TALLGRASS) topy--;
        if (!isTotemGround(world.getBlockState(new BlockPos(x, topy, z)).getBlock())) return false;
        int count = 1;
        while (totemFree(world, x, topy + count, z) && count < 3) count++;
        if (count < 2) return false;
        IBlockState tile = LegacyMetaBlock.state(ConfigBlocks.blockCosmeticSolid, 1), totem = LegacyMetaBlock.state(ConfigBlocks.blockCosmeticSolid, 0),
                nodeTotem = LegacyMetaBlock.state(ConfigBlocks.blockCosmeticSolid, 8);
        world.setBlockState(new BlockPos(x, topy, z), tile, 2);
        count = 1;
        boolean placed = false;
        while (totemFree(world, x, topy + count, z) && count < 5) {
            world.setBlockState(new BlockPos(x, topy + count, z), totem, 2);
            if (count > 1 && random.nextInt(4) == 0) {
                world.setBlockState(new BlockPos(x, topy + count, z), nodeTotem, 2);
                createRandomNodeAt(world, x, topy + count, z, random, false, true, false);
                count = 5;
                placed = true;
            }
            if (++count >= 5 && !placed) {
                world.setBlockState(new BlockPos(x, topy + 5, z), nodeTotem, 2);
                createRandomNodeAt(world, x, topy + 5, z, random, false, true, false);
            }
        }
        return true;
    }

    /** Test command hook: place one structure at a position (no chance rolls). */
    public static boolean generateStructureAt(String kind, World world, Random r, int x, int y, int z) {
        switch (kind) {
            case "mound" -> {
                if (!new WorldGenMound().generate(world, r, x, y, z)) return false;
                createRandomNodeAt(world, x + 9, y + 8, z + 9, r, false, true, false);
                return true;
            }
            case "hilltop" -> {
                if (!new WorldGenHilltopStones().generate(world, r, x, y, z)) return false;
                createRandomNodeAt(world, x, y + 5, z, r, false, true, false);
                return true;
            }
            case "totem" -> {
                return totemAt(world, r, x, z);
            }
            default -> { return false; }
        }
    }

    private static IBlockState ore(int meta) {
        return LegacyMetaBlock.state(ConfigBlocks.blockCustomOre, meta);
    }

    private static boolean replaceable(World world, BlockPos p) {
        IBlockState s = world.getBlockState(p);
        return s.getBlock().isReplaceableOreGen(s, world, p, STONE);
    }

    public static void generateOres(World world, Random random, int chunkX, int chunkZ, boolean newGen) {
        Biome bgb = world.getBiome(new BlockPos(chunkX * 16 + 8, 0, chunkZ * 16 + 8));
        int bl = getBiomeBlacklist(Biome.getIdForBiome(bgb));
        if (bl == 0 || bl == 2) return;
        if (TC4Config.genCinnibar && (newGen || TC4Config.regenCinnibar)) {
            for (int i = 0; i < 18; i++) {
                BlockPos p = new BlockPos(chunkX * 16 + random.nextInt(16), random.nextInt(world.getHeight() / 5), chunkZ * 16 + random.nextInt(16));
                if (replaceable(world, p)) world.setBlockState(p, ore(0), 2 | 16);
            }
        }
        if (TC4Config.genAmber && (newGen || TC4Config.regenAmber)) {
            for (int i = 0; i < 20; i++) {
                int x = chunkX * 16 + random.nextInt(16), z = chunkZ * 16 + random.nextInt(16);
                int y = world.getHeight(x, z) - random.nextInt(25);
                if (y < 0) continue;
                BlockPos p = new BlockPos(x, y, z);
                if (replaceable(world, p)) world.setBlockState(p, ore(7), 2 | 16);
            }
        }
        if (TC4Config.genInfusedStone && (newGen || TC4Config.regenInfusedStone)) {
            for (int i = 0; i < 8; i++) {
                int x = chunkX * 16 + random.nextInt(16), z = chunkZ * 16 + random.nextInt(16);
                int y = random.nextInt(Math.max(5, world.getHeight(x, z) - 5));
                int md = random.nextInt(6) + 1;
                if (random.nextInt(3) == 0) {
                    // biome of the vein centre (1.7 looked it up without the +8)
                    Aspect tag = BiomeHandler.getRandomBiomeTag(world.getBiome(new BlockPos(x + 8, 0, z + 8)), random);
                    if (tag == null) md = 1 + random.nextInt(6);
                    else if (tag == Aspect.AIR) md = 1;
                    else if (tag == Aspect.FIRE) md = 2;
                    else if (tag == Aspect.WATER) md = 3;
                    else if (tag == Aspect.EARTH) md = 4;
                    else if (tag == Aspect.ORDER) md = 5;
                    else if (tag == Aspect.ENTROPY) md = 6;
                }
                // 1.7 vein position (x, y, z) = 1.12 (x - 8, y, z - 8) + the +8 WorldGenMinable adds; keep the chunk-local origin
                new WorldGenMinable(ore(md), 6, STONE).generate(world, random, new BlockPos(x, y, z));
            }
        }
    }
}
