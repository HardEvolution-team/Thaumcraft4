package com.electrifiedded.thaumcraft4.entities.ai.interact;

import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBobber;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootTableList;

import java.util.List;
import java.util.Random;

/**
 * TC4 AIFish (fisher core): casts a bobber at water near home; catch chance grows with open water / sky / depth and
 * golem strength. TC4's hardcoded junk/treasure/fish lists → the 1.12 fishing loot tables (same three categories,
 * same junk/treasure odds incl. the luck upgrades).
 */
public class AIFish extends EntityAIBase {
    private final EntityGolemBase theGolem;
    private final World world;
    private final float distance;
    private BlockPos target;
    private EntityGolemBobber bobber;
    private float quality;
    private int count;

    public AIFish(EntityGolemBase golem) {
        theGolem = golem;
        world = golem.world;
        setMutexBits(3);
        distance = MathHelper.ceil(golem.getRange() / 2.0F);
    }

    private boolean water(BlockPos p) { return world.getBlockState(p).getMaterial() == Material.WATER; }

    @Override
    public boolean shouldExecute() {
        if (target != null || count > 0 || theGolem.ticksExisted % TC4Config.golemDelay > 0 || !theGolem.getNavigator().noPath()) return false;
        if (bobber != null) bobber.setDead();
        BlockPos v = findWater();
        if (v == null) return false;
        target = v;
        quality = 0.0F;
        for (EnumFacing dir : EnumFacing.HORIZONTALS) {
            BlockPos n = v.offset(dir);
            if (water(n) && world.isAirBlock(n.up())) {
                quality += 3.0E-5F;
                if (world.canSeeSky(n.up())) quality += 3.0E-5F;
                for (int depth = 1; depth <= 3; depth++) if (water(n.down(depth))) quality += 1.5E-5F;
            }
        }
        world.playSound(null, theGolem.posX, theGolem.posY, theGolem.posZ, SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.NEUTRAL, 0.5F, 0.4F / (world.rand.nextFloat() * 0.4F + 0.8F));
        bobber = new EntityGolemBobber(world, theGolem, v.getX(), v.getY(), v.getZ());
        return world.spawnEntity(bobber);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return bobber != null && !bobber.isDead && target != null && count-- > 0;
    }

    @Override
    public void updateTask() {
        if (target == null) return;
        theGolem.getLookHelper().setLookPosition(target.getX() + 0.5, target.getY() + 1.0, target.getZ() + 0.5, 30.0F, 30.0F);
        float chance = quality + theGolem.getGolemStrength() * 1.5E-4F;
        if (world.rand.nextFloat() >= chance) return;
        theGolem.startRightArmTimer();
        int qq = 1;
        if (theGolem.getUpgradeAmount(0) > 0 && world.rand.nextInt(10) < theGolem.getUpgradeAmount(0)) qq++;
        for (int a = 0; a < qq; a++) {
            ItemStack fs = getFishingResult();
            if (fs.isEmpty()) continue;
            if (theGolem.getUpgradeAmount(2) > 0) {
                ItemStack sr = FurnaceRecipes.instance().getSmeltingResult(fs);
                if (!sr.isEmpty()) fs = sr.copy();
            }
            EntityItem ei = new EntityItem(world, target.getX() + 0.5, target.getY() + 1.0, target.getZ() + 0.5, fs);
            if (theGolem.getUpgradeAmount(2) > 0) ei.setFire(2);
            ei.setPickupDelay(20);
            double d1 = theGolem.posX + world.rand.nextFloat() - world.rand.nextFloat() - target.getX() + 0.5;
            double d3 = theGolem.posY - target.getY() + 1.0;
            double d5 = theGolem.posZ + world.rand.nextFloat() - world.rand.nextFloat() - target.getZ() + 0.5;
            double d7 = MathHelper.sqrt(d1 * d1 + d3 * d3 + d5 * d5);
            ei.motionX = d1 * 0.1;
            ei.motionY = d3 * 0.1 + MathHelper.sqrt(d7) * 0.08;
            ei.motionZ = d5 * 0.1;
            world.spawnEntity(ei);
        }
        if (bobber != null) {
            bobber.playSound(SoundEvents.ENTITY_BOBBER_SPLASH, 0.15F, 1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.4F);
            ((WorldServer) world).spawnParticle(EnumParticleTypes.WATER_SPLASH, bobber.posX, bobber.posY + 0.5, bobber.posZ, 20 + world.rand.nextInt(20), 0.1, 0.0, 0.1, 0.0);
            bobber.setDead();
        }
        target = null;
    }

    @Override
    public void resetTask() {
        if (bobber != null) bobber.setDead();
        target = null;
        count = -1;
    }

    @Override
    public void startExecuting() {
        count = 300 + world.rand.nextInt(200);
        theGolem.startRightArmTimer();
    }

    private BlockPos findWater() {
        Random rand = theGolem.getRNG();
        BlockPos h = theGolem.getHomePosition();
        for (int i = 0; i < distance * 2.0F; i++) {
            int x = (int) (h.getX() + rand.nextInt((int) (1.0F + distance * 2.0F)) - distance);
            int y = (int) (h.getY() + rand.nextInt((int) (1.0F + distance)) - distance / 2.0F);
            int z = (int) (h.getZ() + rand.nextInt((int) (1.0F + distance * 2.0F)) - distance);
            BlockPos p = new BlockPos(x, y, z);
            if (water(p) && world.isAirBlock(p.up())) return p;
        }
        return null;
    }

    private ItemStack getFishingResult() {
        float f = world.rand.nextFloat();
        float f1 = 0.1F - theGolem.getUpgradeAmount(5) * 0.025F;
        float f2 = 0.05F + theGolem.getUpgradeAmount(4) * 0.0125F;
        for (EnumFacing dir : EnumFacing.HORIZONTALS) {
            BlockPos n = target.offset(dir);
            if (water(n) && world.isAirBlock(n.up())) {
                f1 -= 0.005F;
                f2 += 0.00125F;
                if (world.canSeeSky(n.up())) {
                    f1 -= 0.005F;
                    f2 += 0.00125F;
                }
                for (int depth = 1; depth <= 3; depth++) if (water(n.down(depth))) f2 += 0.001F;
            }
        }
        f1 = MathHelper.clamp(f1, 0.0F, 1.0F);
        f2 = MathHelper.clamp(f2, 0.0F, 1.0F);
        ResourceLocation table = f < f1 ? LootTableList.GAMEPLAY_FISHING_JUNK : f - f1 < f2 ? LootTableList.GAMEPLAY_FISHING_TREASURE : LootTableList.GAMEPLAY_FISHING_FISH;
        List<ItemStack> l = world.getLootTableManager().getLootTableFromLocation(table).generateLootForPools(world.rand, new LootContext.Builder((WorldServer) world).build());
        return l.isEmpty() ? ItemStack.EMPTY : l.get(0);
    }
}
