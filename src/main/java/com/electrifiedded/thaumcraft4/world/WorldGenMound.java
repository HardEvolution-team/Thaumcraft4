package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.Thaumcraft4;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TC4 WorldGenMound (barrow): 19x19 grassy mound with a cobblestone crypt, two spawners (skeleton, zombie), a chest
 * (1 in 3 a trapped chest over TNT) and two loot urns/crates. TC4 had ~2400 literal setBlock calls; they are data now
 * (assets/thaumcraft4/structures/mound.txt, made by tools/conv_mound.py) and placed in the same order.
 */
public class WorldGenMound {
    private static final Block[] VALID = {Blocks.STONE, Blocks.GRASS, Blocks.DIRT};
    private static int[] xyz;
    private static IBlockState[] states;

    @SuppressWarnings("deprecation")
    private static synchronized void load() {
        if (states != null) return;
        List<int[]> pos = new ArrayList<>();
        List<IBlockState> st = new ArrayList<>();
        try (InputStream in = WorldGenMound.class.getResourceAsStream("/assets/thaumcraft4/structures/mound.txt");
             BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split(" ");
                Block b = Block.REGISTRY.getObject(new ResourceLocation(p[3]));
                pos.add(new int[]{Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])});
                st.add(b.getStateFromMeta(Integer.parseInt(p[4])));
            }
        } catch (Exception e) {
            Thaumcraft4.LOG.error("Could not read the mound structure", e);
        }
        int[] a = new int[pos.size() * 3];
        for (int n = 0; n < pos.size(); n++) System.arraycopy(pos.get(n), 0, a, n * 3, 3);
        xyz = a;
        states = st.toArray(new IBlockState[0]);
    }

    private static boolean valid(World w, int i, int j, int k) {
        return StructureUtil.validSpawn(w, i, j, k, VALID);
    }

    /** test-command diagnostics: the five ground checks */
    public static String diag(World w, int i, int j, int k) {
        return "" + valid(w, i + 9, j + 9, k + 9) + valid(w, i, j + 9, k) + valid(w, i + 18, j + 9, k) + valid(w, i + 18, j + 9, k + 18) + valid(w, i, j + 9, k + 18)
                + " top=" + w.getBlockState(new net.minecraft.util.math.BlockPos(i + 9, j + 8, k + 9)).getBlock().getRegistryName();
    }

    public boolean generate(World world, Random rand, int i, int j, int k) {
        if (!(valid(world, i + 9, j + 9, k + 9) && valid(world, i, j + 9, k) && valid(world, i + 18, j + 9, k)
                && valid(world, i + 18, j + 9, k + 18) && valid(world, i, j + 9, k + 18))) return false;
        load();
        for (int n = 0; n < states.length; n++) StructureUtil.set(world, i + xyz[n * 3], j + xyz[n * 3 + 1], k + xyz[n * 3 + 2], states[n]);
        for (int z : new int[]{7, 11}) {
            float rr = rand.nextFloat();
            int md = rr < 0.1F ? 2 : rr < 0.33F ? 1 : 0;
            Block b = rand.nextFloat() < 0.3F ? ConfigBlocks.blockLootCrate : ConfigBlocks.blockLootUrn;
            StructureUtil.set(world, i + 9, j + 1, k + z, LegacyMetaBlock.state(b, md));
        }
        if (rand.nextInt(3) == 0) {
            StructureUtil.chest(world, i + 10, j + 1, k + 9, Blocks.TRAPPED_CHEST, "dungeonChest", rand);
            StructureUtil.set(world, i + 10, j - 1, k + 9, Blocks.TNT.getDefaultState());
        } else {
            StructureUtil.chest(world, i + 10, j + 1, k + 9, Blocks.CHEST, "dungeonChest", rand);
        }
        StructureUtil.spawner(world, i + 4, j + 5, k + 4, "skeleton");
        StructureUtil.spawner(world, i + 4, j + 5, k + 14, "zombie");
        return true;
    }
}
