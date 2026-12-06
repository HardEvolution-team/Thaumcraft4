package com.electrifiedded.thaumcraft4.world.dim;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.IChunkGenerator;

import java.util.List;

/** TC4 ChunkProviderOuter: empty chunks (the maze is placed by the world generator hook MazeHandler.generateEldritch). */
public class ChunkProviderOuter implements IChunkGenerator {
    private final World world;

    public ChunkProviderOuter(World world) { this.world = world; }

    @Override
    public Chunk generateChunk(int x, int z) {
        Chunk chunk = new Chunk(world, new ChunkPrimer(), x, z);
        byte[] biomes = chunk.getBiomeArray();
        byte id = (byte) Biome.getIdForBiome(world.getBiomeProvider().getBiome(new BlockPos(x * 16, 0, z * 16)));
        java.util.Arrays.fill(biomes, id);
        chunk.generateSkylightMap();
        return chunk;
    }

    @Override public void populate(int x, int z) {}
    @Override public boolean generateStructures(Chunk chunk, int x, int z) { return false; }
    @Override public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType type, BlockPos pos) { return world.getBiome(pos).getSpawnableList(type); }
    @Override public BlockPos getNearestStructurePos(World w, String name, BlockPos pos, boolean find) { return null; }
    @Override public void recreateStructures(Chunk chunk, int x, int z) {}
    @Override public boolean isInsideStructure(World w, String name, BlockPos pos) { return false; }
}
