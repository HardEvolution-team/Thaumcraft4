"""conv_maze.py: mechanical 1.7 -> 1.12 conversion of TC4 lib/world/dim sources into world/dim (then hand fixes)."""
import re,sys,os
src='D:/OldVersionsPORT/_decomp/thaumcraft4/src/thaumcraft/common/lib/world/dim/'
dst='D:/OldVersionsPORT/Thaumcraft4/src/main/java/com/electrifiedded/thaumcraft4/world/dim/'
files=['GenCommon','Gen2x2','GenPassage','GenPortal','GenBossRoom','GenKeyRoom','GenLibraryRoom','GenNestRoom','MazeGenerator','Cell','CellLoc','MapBossData','MazeThread','MazeHandler']
HEAD='''package com.electrifiedded.thaumcraft4.world.dim;

import com.electrifiedded.archaiclib.legacy.world.LegacyWorld;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.EntityPermanentItem;
import com.electrifiedded.thaumcraft4.entities.monster.EntityEldritchGuardian;
import com.electrifiedded.thaumcraft4.tiles.*;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.*;
'''
for f in files:
    if f in ('MapBossData','MazeHandler'): continue
    s=open(src+f+'.java',encoding='utf8').read()
    s=re.sub(r'^package [^\n]*\n','',s)
    s=re.sub(r'^import [^\n]*\n','',s,flags=re.M)
    s=s.replace('world.setBlock(','LegacyWorld.setBlock(world, ')
    s=s.replace('world.getBlock(','LegacyWorld.getBlock(world, ')
    s=s.replace('world.getTileEntity(','LegacyWorld.getTileEntity(world, ')
    s=s.replace('world.isAirBlock(','LegacyWorld.isAirBlock(world, ')
    s=s.replace('world.spawnEntityInWorld(','world.spawnEntity(')
    s=s.replace('Blocks.air','Blocks.AIR').replace('Blocks.bedrock','Blocks.BEDROCK').replace('Blocks.web','Blocks.WEB').replace('Blocks.mob_spawner','Blocks.MOB_SPAWNER')
    s=s.replace('MathHelper.getRandomIntegerInRange','MathHelper.getInt').replace('MathHelper.floor_double','MathHelper.floor')
    s=s.replace('world.difficultySetting','world.getDifficulty')
    s=s.replace('eg.onSpawnWithEgg((IEntityLivingData)null);','eg.onInitialSpawn(world.getDifficultyForLocation(eg.getPosition()), null);')
    s=s.replace('EntityUtils.makeChampion(','com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents.makeChampion(')
    s=s.replace('world.getDifficulty ==','world.getDifficulty() ==')
    s=s.replace('eg.setHomeArea(x + 8, y + 2, z + 8, 16);','eg.setHomePosAndDistance(new BlockPos(x + 8, y + 2, z + 8), 16);')
    s=s.replace('ThaumcraftWorldGenerator.biomeTaint','TC4Biomes.biomeTaint')
    s=s.replace('var12.func_145881_a().setEntityName("Thaumcraft.MindSpider");','var12.getSpawnerBaseLogic().setEntityId(new net.minecraft.util.ResourceLocation("thaumcraft4:MindSpider"));')
    s=s.replace('world.notifyBlockChange(x + a, y + cxxxx, z + b, Blocks.AIR);','world.notifyNeighborsOfStateChange(new BlockPos(x + a, y + cxxxx, z + b), Blocks.AIR, true);')
    s=s.replace(').isOpaqueCube()', ').getDefaultState().isOpaqueCube()')
    out=HEAD+'\n'+s
    open(dst+f+'.java','w',encoding='utf8').write(out)
print('ok')
