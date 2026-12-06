package com.electrifiedded.thaumcraft4.world.dim;

import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeProviderSingle;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 WorldProviderOuter: The Outer Lands - a sky-less void dimension that only holds the eldritch maze. */
public class WorldProviderOuter extends WorldProvider {
    public static DimensionType TYPE;

    @Override
    protected void init() {
        biomeProvider = new BiomeProviderSingle(TC4Biomes.biomeEldritchLands);
        hasSkyLight = false;
    }

    @Override public DimensionType getDimensionType() { return TYPE; }
    @Override public IChunkGenerator createChunkGenerator() { return new ChunkProviderOuter(world); }
    @Override public boolean canRespawnHere() { return false; }
    @Override public boolean isSurfaceWorld() { return false; }
    @Override public float calculateCelestialAngle(long worldTime, float partialTicks) { return 0.0F; }
    @Override public boolean canDoLightning(net.minecraft.world.chunk.Chunk chunk) { return false; }
    @Override public boolean canDoRainSnowIce(net.minecraft.world.chunk.Chunk chunk) { return false; }
    @Override public boolean canBlockFreeze(BlockPos pos, boolean byWater) { return false; }
    @Override public boolean canSnowAt(BlockPos pos, boolean checkLight) { return false; }
    @Override public int getAverageGroundLevel() { return 50; }
    @Override public boolean isSkyColored() { return false; }
    @Override @SideOnly(Side.CLIENT) public float getCloudHeight() { return 1.0F; }
    @Override @SideOnly(Side.CLIENT) public boolean doesXZShowFog(int x, int z) { return true; }
    @Override @SideOnly(Side.CLIENT) public float[] calcSunriseSunsetColors(float celestialAngle, float partialTicks) { return null; }
    @Override public boolean canCoordinateBeSpawn(int x, int z) { return world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z)).getY() > 0; }
    @Override public BlockPos getSpawnCoordinate() { return null; }

    @Override
    @SideOnly(Side.CLIENT)
    public Vec3d getFogColor(float celestialAngle, float partialTicks) {
        int i = 10518688;
        float f2 = MathHelper.clamp(MathHelper.cos(celestialAngle * (float) Math.PI * 2.0F) * 2.0F + 0.5F, 0.0F, 1.0F);
        float k = f2 * 0.0F + 0.15F;
        return new Vec3d((i >> 16 & 0xFF) / 255.0F * k, (i >> 8 & 0xFF) / 255.0F * k, (i & 0xFF) / 255.0F * k);
    }
}
