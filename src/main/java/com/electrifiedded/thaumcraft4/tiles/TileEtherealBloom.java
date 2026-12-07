package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.world.WorldUtils;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.init.Biomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

/** TC4 TileEtherealBloom: cleanses taint / eerie / magical-forest biome columns within 9 blocks back to normal biomes; client grow animation. */
public class TileEtherealBloom extends TileThaumcraft {
    public int counter = 0;
    public int growthCounter = 0;

    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (counter == 0) counter = world.rand.nextInt(100);
        counter++;
        if (!world.isRemote && counter % 20 == 0) {
            int x = world.rand.nextInt(8) - world.rand.nextInt(8);
            int z = world.rand.nextInt(8) - world.rand.nextInt(8);
            BlockPos col = new BlockPos(x + xCoord, 0, z + zCoord);
            if (world.isBlockLoaded(col)) {
                Biome b = world.getBiome(col);
                if ((b == TC4Biomes.biomeTaint || b == TC4Biomes.biomeEerie || b == TC4Biomes.biomeMagicalForest)
                        && getDistanceSq(x + xCoord + 0.5, yCoord, z + zCoord + 0.5) <= 81.0) {
                    // TC4 re-reads the generator's biome and swaps taint for plains
                    Biome base = world.getBiomeProvider().getBiomes(null, x + xCoord, z + zCoord, 1, 1, false)[0];
                    if (base == null || base == TC4Biomes.biomeTaint) base = Biomes.PLAINS;
                    WorldUtils.setBiomeAt(world, x + xCoord, z + zCoord, base);
                }
            }
        }
        if (world.isRemote && growthCounter == 0) TC4Sounds.local(world, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, "roots", 1.0F, 0.6F);
        growthCounter++;
    }
}
