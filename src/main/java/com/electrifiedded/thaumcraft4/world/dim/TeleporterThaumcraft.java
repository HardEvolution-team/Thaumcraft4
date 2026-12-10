package com.electrifiedded.thaumcraft4.world.dim;

import com.electrifiedded.thaumcraft4.tiles.TileEldritchPortal;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ITeleporter;

/** TC4 TeleporterThaumcraft: puts the entity beside the nearest eldritch portal (no portal creation). */
public class TeleporterThaumcraft implements ITeleporter {
    private final WorldServer target;

    public TeleporterThaumcraft(WorldServer target) { this.target = target; }

    @Override
    public void placeEntity(World world, Entity e, float yaw) {
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        // TC4 scanned +-128 blocks with getBlock(), which loads/generates the chunks; do the same chunk-wise, nearest ring first
        // A chunk is populated (maze rooms, the portal) only once its +x/+z neighbours are loaded, so ring r is scanned
        // after ring r+1 has been loaded (before 1.0.2 the ring was scanned too early -> no portal -> player put on top).
        int ccx = MathHelper.floor(e.posX) >> 4, ccz = MathHelper.floor(e.posZ) >> 4;
        Block portal = com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockEldritchPortal;
        loadRing(ccx, ccz, 0);
        for (int r = 0; r <= 8 && best == null; r++) {
            loadRing(ccx, ccz, r + 1);
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    Chunk c = target.getChunk(ccx + dx, ccz + dz);
                    for (TileEntity te : new java.util.ArrayList<>(c.getTileEntityMap().values())) {
                        if (!(te instanceof TileEldritchPortal)) continue;
                        double d = te.getDistanceSq(e.posX, e.posY, e.posZ);
                        if (d < bd) { bd = d; best = te.getPos(); }
                    }
                    if (best == null && portal != null) {
                        // portal block whose tile is not created yet (TC4 looked for the block itself)
                        for (net.minecraft.world.chunk.storage.ExtendedBlockStorage s : c.getBlockStorageArray()) {
                            if (s == null || s.isEmpty()) continue;
                            for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
                                if (s.get(x, y, z).getBlock() != portal) continue;
                                BlockPos p = new BlockPos((c.x << 4) + x, s.getYLocation() + y, (c.z << 4) + z);
                                double d = p.distanceSqToCenter(e.posX, e.posY, e.posZ);
                                if (d < bd) { bd = d; best = p; }
                            }
                        }
                    }
                }
            }
        }
        e.motionX = e.motionY = e.motionZ = 0.0;
        if (best != null) {
            e.setLocationAndAngles(best.getX() + 0.5 + (target.rand.nextBoolean() ? 1 : -1), best.getY(), best.getZ() + 0.5 + (target.rand.nextBoolean() ? 1 : -1), yaw, e.rotationPitch);
        } else {
            BlockPos top = target.getTopSolidOrLiquidBlock(new BlockPos(e.posX, 0, e.posZ));
            e.setLocationAndAngles(top.getX() + 0.5, top.getY() + 1, top.getZ() + 0.5, yaw, 0.0F);
        }
    }

    private void loadRing(int ccx, int ccz, int r) {
        for (int dx = -r; dx <= r; dx++)
            for (int dz = -r; dz <= r; dz++)
                if (Math.max(Math.abs(dx), Math.abs(dz)) == r) target.getChunk(ccx + dx, ccz + dz);
    }
}
