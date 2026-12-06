package com.electrifiedded.thaumcraft4.world.dim;

import com.electrifiedded.archaiclib.legacy.world.LegacyWorld;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.entities.monster.EntityTaintacle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.function.Function;

/** The four boss rooms of the Outer Lands (TC4 TileEldritchLock.spawn*BossRoom); the bosses themselves are set by stage 13.5. */
public final class BossRooms {
   private BossRooms() {}

   /** boss factories (13.5) */
   public static final class bosses {
      public static Function<World, EntityLiving> golem = w -> null, warden = w -> null;
      public static Function<World, Entity> cultistPortal = w -> null;
      public static Function<World, EntityTaintacle> giant = w -> null;
   }

   private static final int[][] PED = {{2, 2, 2}, {0, -1, 1}, {3, 3, 3}};

   public static void spawn(World world, int lx, int ly, int lz) {
      int cx = lx >> 4, cz = lz >> 4, centerx = cx, centerz = cz, exit = 0;
      for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) {
         Cell c = MazeHandler.getFromHashMap(new CellLoc(cx + a, cz + b));
         if (c != null && c.feature == 2) { centerx = cx + a; centerz = cz + b; }
         if (c != null && c.feature >= 2 && c.feature <= 5 && (c.north || c.south || c.east || c.west)) exit = c.feature;
      }
      MapBossData mbd = (MapBossData) world.getMapStorage().getOrLoadData(MapBossData.class, "BossMapData");
      if (mbd == null) {
         mbd = new MapBossData("BossMapData");
         world.getMapStorage().setData("BossMapData", mbd);
      }
      mbd.bossCount++;
      if (world.rand.nextFloat() < 0.25F) mbd.bossCount++;
      mbd.markDirty();
      switch (mbd.bossCount % 4) {
         case 0 -> spawnGolemBossRoom(world, lx, ly, lz, centerx, centerz, exit);
         case 1 -> spawnWardenBossRoom(world, lx, ly, lz, centerx, centerz, exit);
         case 2 -> spawnCultistBossRoom(world, lx, ly, lz, centerx, centerz, exit);
         default -> spawnTaintBossRoom(world, lx, ly, lz, centerx, centerz, exit);
      }
   }

   private static void spawnWardenBossRoom(World world, int lx, int ly, int lz, int cx, int cz, int exit) {
      for (EntityPlayer ep : world.playerEntities) if (ep.getDistanceSq(lx, ly, lz) < 300.0) ep.sendMessage(new TextComponentTranslation("tc.boss.warden"));

      int x = cx * 16 + 16;
      int y = 50;
      int z = cz * 16 + 16;
      int x2 = x;
      int z2 = z;
      switch (exit) {
         case 2:
            x2 = x + 8;
            z2 = z + 8;
            break;
         case 3:
            x2 = x - 8;
            z2 = z + 8;
            break;
         case 4:
            x2 = x + 8;
            z2 = z - 8;
            break;
         case 5:
            x2 = x - 8;
            z2 = z - 8;
      }

      GenCommon.genObelisk(world, x2, y + 4, z);
      GenCommon.genObelisk(world, x, y + 4, z2);
      LegacyWorld.setBlock(world, x2, y + 2, z, ConfigBlocks.blockEldritch, 3, 3);
      LegacyWorld.setBlock(world, x, y + 2, z2, ConfigBlocks.blockEldritch, 3, 3);

      for (int a = -1; a <= 1; a++) {
         for (int b = -1; b <= 1; b++) {
            if (a != 0 && b != 0 && world.rand.nextFloat() < 0.9F) {
               float rr = world.rand.nextFloat();
               int md = rr < 0.1F ? 2 : (rr < 0.3F ? 1 : 0);
               LegacyWorld.setBlock(world, x2 + a, y + 2, z + b, ConfigBlocks.blockLootUrn, md, 3);
            }

            if (a != 0 && b != 0 && world.rand.nextFloat() < 0.9F) {
               float rr = world.rand.nextFloat();
               int md = rr < 0.1F ? 2 : (rr < 0.3F ? 1 : 0);
               LegacyWorld.setBlock(world, x + a, y + 2, z2 + b, ConfigBlocks.blockLootUrn, md, 3);
            }
         }
      }

      LegacyWorld.setBlock(world, x - 2, y + 3, z - 2, ConfigBlocks.blockEldritch, 10, 3);
      LegacyWorld.setBlock(world, x - 2, y + 3, z + 2, ConfigBlocks.blockEldritch, 10, 3);
      LegacyWorld.setBlock(world, x + 2, y + 3, z + 2, ConfigBlocks.blockEldritch, 10, 3);
      LegacyWorld.setBlock(world, x + 2, y + 3, z - 2, ConfigBlocks.blockEldritch, 10, 3);
      LegacyWorld.setBlock(world, x - 2, y + 2, z - 2, ConfigBlocks.blockCosmeticSolid, 15, 3);
      LegacyWorld.setBlock(world, x - 2, y + 2, z + 2, ConfigBlocks.blockCosmeticSolid, 15, 3);
      LegacyWorld.setBlock(world, x + 2, y + 2, z + 2, ConfigBlocks.blockCosmeticSolid, 15, 3);
      LegacyWorld.setBlock(world, x + 2, y + 2, z - 2, ConfigBlocks.blockCosmeticSolid, 15, 3);

      for (int a = 0; a < 3; a++) {
         for (int b = 0; b < 3; b++) {
            if (PED[a][b] < 0) {
               LegacyWorld.setBlock(world, x2 - 1 + b, y + 2, z2 - 1 + a, ConfigBlocks.blockEldritch, 4, 3);
            } else {
               LegacyWorld.setBlock(world, x2 - 1 + b, y + 2, z2 - 1 + a, ConfigBlocks.blockStairsEldritch, PED[a][b], 3);
            }
         }
      }

      EntityLiving boss = bosses.warden.apply(world);
      if (boss == null) return;
      double d0 = lx - (x2 + 0.5);
      double d1 = ly - (y + 3 + boss.getEyeHeight());
      double d2 = lz - (z2 + 0.5);
      double d3 = MathHelper.sqrt(d0 * d0 + d2 * d2);
      float f = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
      float f1 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
      boss.setLocationAndAngles(x2 + 0.5, y + 3, z2 + 0.5, f, f1);
      boss.onInitialSpawn(world.getDifficultyForLocation(boss.getPosition()), null);
      ((net.minecraft.entity.EntityCreature) boss).setHomePosAndDistance(new BlockPos(x, y + 2, z), 32);
      world.spawnEntity(boss);
   }

   private static void spawnGolemBossRoom(World world, int lx, int ly, int lz, int cx, int cz, int exit) {
      for (EntityPlayer ep : world.playerEntities) if (ep.getDistanceSq(lx, ly, lz) < 300.0) ep.sendMessage(new TextComponentTranslation("tc.boss.golem"));

      int x = cx * 16 + 16;
      int y = 50;
      int z = cz * 16 + 16;
      int x2 = 0;
      int z2 = 0;
      switch (exit) {
         case 2:
            x2 = 8;
            z2 = 8;
            break;
         case 3:
            x2 = -8;
            z2 = 8;
            break;
         case 4:
            x2 = 8;
            z2 = -8;
            break;
         case 5:
            x2 = -8;
            z2 = -8;
      }

      GenCommon.genObelisk(world, x + x2, y + 4, z + z2);
      GenCommon.genObelisk(world, x - x2, y + 4, z + z2);
      GenCommon.genObelisk(world, x + x2, y + 4, z - z2);
      LegacyWorld.setBlock(world, x + x2, y + 2, z + z2, ConfigBlocks.blockEldritch, 3, 3);
      LegacyWorld.setBlock(world, x - x2, y + 2, z + z2, ConfigBlocks.blockEldritch, 3, 3);
      LegacyWorld.setBlock(world, x + x2, y + 2, z - z2, ConfigBlocks.blockEldritch, 3, 3);

      for (int a = 0; a < 3; a++) {
         for (int b = 0; b < 3; b++) {
            if (PED[a][b] < 0) {
               LegacyWorld.setBlock(world, x - 1 + b, y + 2, z - 1 + a, ConfigBlocks.blockEldritch, 4, 3);
            } else {
               LegacyWorld.setBlock(world, x - 1 + b, y + 2, z - 1 + a, ConfigBlocks.blockStairsEldritch, PED[a][b], 3);
            }
         }
      }

      for (int a = -10; a <= 10; a++) {
         for (int bx = -10; bx <= 10; bx++) {
            if ((a < -2 && bx < -2 || a > 2 && bx > 2 || a < -2 && bx > 2 || a > 2 && bx < -2)
               && world.rand.nextFloat() < 0.15F
               && LegacyWorld.isAirBlock(world, x + a, y + 2, z + bx)) {
               float rr = world.rand.nextFloat();
               int md = rr < 0.05F ? 2 : (rr < 0.2F ? 1 : 0);
               LegacyWorld.setBlock(world, 
                     x + a,
                     y + 2,
                     z + bx,
                     world.rand.nextFloat() < 0.3F ? ConfigBlocks.blockLootCrate : ConfigBlocks.blockLootUrn,
                     md,
                     3
                  );
            }
         }
      }

      EntityLiving boss = bosses.golem.apply(world);
      if (boss == null) return;
      double d0 = lx - (x + 0.5);
      double d1 = ly - (y + 3 + boss.getEyeHeight());
      double d2 = lz - (z + 0.5);
      double d3 = MathHelper.sqrt(d0 * d0 + d2 * d2);
      float f = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
      float f1 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
      boss.setLocationAndAngles(x + 0.5, y + 3, z + 0.5, f, f1);
      boss.onInitialSpawn(world.getDifficultyForLocation(boss.getPosition()), null);
      world.spawnEntity(boss);
   }

   private static void spawnCultistBossRoom(World world, int lx, int ly, int lz, int cx, int cz, int exit) {
      for (EntityPlayer ep : world.playerEntities) if (ep.getDistanceSq(lx, ly, lz) < 300.0) ep.sendMessage(new TextComponentTranslation("tc.boss.crimson"));

      int x = cx * 16 + 16;
      int y = 50;
      int z = cz * 16 + 16;

      for (int a = -4; a <= 4; a++) {
         for (int b = -4; b <= 4; b++) {
            if ((Math.abs(a) != 2 && Math.abs(b) != 2 || !world.rand.nextBoolean())
               && (Math.abs(a) != 3 && Math.abs(b) != 3 || !(world.rand.nextFloat() > 0.33F))
               && (Math.abs(a) != 4 && Math.abs(b) != 4 || !(world.rand.nextFloat() > 0.25F))) {
               LegacyWorld.setBlock(world, x + b, y + 1, z + a, ConfigBlocks.blockEldritch, 7, 3);
            }
         }
      }

      for (int a = 0; a < 5; a++) {
         for (int bx = 0; bx < 5; bx++) {
            if (a == 0 || a == 4 || bx == 0 || bx == 4) {
               LegacyWorld.setBlock(world, x - 8 + bx * 4, y + 2, z - 8 + a * 4, ConfigBlocks.blockCosmeticSolid, 11, 3);
               LegacyWorld.setBlock(world, x - 8 + bx * 4, y + 3, z - 8 + a * 4, ConfigBlocks.blockEldritch, 5, 3);
               LegacyWorld.setBlock(world, x - 8 + bx * 4, y + 4, z - 8 + a * 4, ConfigBlocks.blockSlabStone, 1, 3);
               LegacyWorld.setBlock(world, x - 8 + bx * 4, y + 10, z - 8 + a * 4, ConfigBlocks.blockCosmeticSolid, 11, 3);
               LegacyWorld.setBlock(world, x - 8 + bx * 4, y + 9, z - 8 + a * 4, ConfigBlocks.blockEldritch, 5, 3);
               LegacyWorld.setBlock(world, x - 8 + bx * 4, y + 8, z - 8 + a * 4, ConfigBlocks.blockSlabStone, 9, 3);
            }
         }
      }

      Entity boss = bosses.cultistPortal.apply(world);
      if (boss == null) return;
      boss.setLocationAndAngles(x + 0.5, y + 2, z + 0.5, 0.0F, 0.0F);
      world.spawnEntity(boss);
   }

   private static void spawnTaintBossRoom(World world, int lx, int ly, int lz, int cx, int cz, int exit) {
      for (EntityPlayer ep : world.playerEntities) if (ep.getDistanceSq(lx, ly, lz) < 300.0) ep.sendMessage(new TextComponentTranslation("tc.boss.taint"));

      int x = cx * 16 + 16;
      int y = 50;
      int z = cz * 16 + 16;

      for (int a = -12; a <= 12; a++) {
         for (int b = -12; b <= 12; b++) {
            Utils.setBiomeAt(world, x + b, z + a, com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes.biomeTaint);

            for (int c = 0; c < 9; c++) {
               if (LegacyWorld.isAirBlock(world, x + b, y + 2 + c, z + a)
                  && BlockUtils.isAdjacentToSolidBlock(world, x + b, y + 2 + c, z + a)
                  && world.rand.nextInt(3) != 0) {
                  LegacyWorld.setBlock(world, x + b, y + 2 + c, z + a, ConfigBlocks.blockTaintFibres, world.rand.nextInt(4) == 0 ? 1 : 0, 3);
               }
            }

            if (world.rand.nextFloat() < 0.15) {
               LegacyWorld.setBlock(world, x + b, y + 2, z + a, ConfigBlocks.blockTaint, 0, 3);
               if (world.rand.nextFloat() < 0.2) {
                  LegacyWorld.setBlock(world, x + b, y + 3, z + a, ConfigBlocks.blockTaint, 0, 3);
               }
            }

            if ((Math.abs(a) != 4 && Math.abs(b) != 4 || !world.rand.nextBoolean())
               && (Math.abs(a) < 5 && Math.abs(b) < 5 || !(world.rand.nextFloat() > 0.33F))
               && (Math.abs(a) < 7 && Math.abs(b) < 7 || !(world.rand.nextFloat() > 0.25F))) {
               LegacyWorld.setBlock(world, x + b, y + 1, z + a, ConfigBlocks.blockTaint, 1, 3);
            }
         }
      }

      EntityTaintacle boss1 = (EntityTaintacle)(world.getDifficulty() != EnumDifficulty.HARD ? new EntityTaintacle(world) : bosses.giant.apply(world));
      boss1.setLocationAndAngles(x + 0.5, y + 3, z + 0.5, 0.0F, 0.0F);
      com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents.makeChampion(boss1, true);
      world.spawnEntity(boss1);
      EntityTaintacle boss2 = (EntityTaintacle)(world.rand.nextBoolean()
         ? new EntityTaintacle(world)
         : bosses.giant.apply(world));
      boss2.setLocationAndAngles(x + 3.5, y + 3, z + 3.5, 0.0F, 0.0F);
      com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents.makeChampion(boss2, true);
      world.spawnEntity(boss2);
      EntityTaintacle boss3 = (EntityTaintacle)(boss2.getClass() != EntityTaintacle.class
         ? new EntityTaintacle(world)
         : bosses.giant.apply(world));
      boss3.setLocationAndAngles(x - 2.5, y + 3, z + 3.5, 0.0F, 0.0F);
      com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents.makeChampion(boss3, true);
      world.spawnEntity(boss3);
      EntityTaintacle boss4 = (EntityTaintacle)(world.rand.nextBoolean()
         ? new EntityTaintacle(world)
         : bosses.giant.apply(world));
      boss4.setLocationAndAngles(x + 3.5, y + 3, z - 2.5, 0.0F, 0.0F);
      com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents.makeChampion(boss4, true);
      world.spawnEntity(boss4);
      EntityTaintacle boss5 = (EntityTaintacle)(boss4.getClass() != EntityTaintacle.class
         ? new EntityTaintacle(world)
         : bosses.giant.apply(world));
      boss5.setLocationAndAngles(x - 2.5, y + 3, z - 2.5, 0.0F, 0.0F);
      com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents.makeChampion(boss5, true);
      world.spawnEntity(boss5);
   }
}
