package com.electrifiedded.thaumcraft4.entities;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.blocks.BlockTaint;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

/**
 * TC4 EntityFallingTaint: a crusted-taint block that drops (or slides off a ledge), bounces once and settles.
 * Removes its source block on the first tick, re-places itself where it lands. Landing splat FX -> stage 14.3.
 */
public class EntityFallingTaint extends Entity implements IEntityAdditionalSpawnData {
    public Block block;
    public int metadata;
    public int oldX, oldY, oldZ;
    public int fallTime = 0;

    public EntityFallingTaint(World world) {
        super(world);
    }

    public EntityFallingTaint(World world, double x, double y, double z, Block block, int md, int ox, int oy, int oz) {
        super(world);
        this.block = block;
        this.metadata = md;
        this.preventEntitySpawning = true;
        setSize(0.98F, 0.98F);
        // 1.7 yOffset = height/2 with posY at the block centre: 1.12 posY is the feet -> drop by half the height
        setPosition(x, y - 0.49, z);
        motionX = motionY = motionZ = 0;
        prevPosX = x;
        prevPosY = y - 0.49;
        prevPosZ = z;
        oldX = ox;
        oldY = oy;
        oldZ = oz;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeInt(Block.getIdFromBlock(block));
        data.writeByte(metadata);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        try {
            block = Block.getBlockById(data.readInt());
            metadata = data.readByte();
        } catch (Exception ignored) {
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isDead;
    }

    @Override
    public void onUpdate() {
        if (block == null || block == Blocks.AIR) {
            setDead();
            return;
        }
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
        fallTime++;
        motionY -= 0.04F;
        move(MoverType.SELF, motionX, motionY, motionZ);
        motionX *= 0.98F;
        motionY *= 0.98F;
        motionZ *= 0.98F;
        if (world.isRemote) return; // landing FX (TC4 taintLandFX) -> 14.3
        int i = MathHelper.floor(posX), j = MathHelper.floor(posY), k = MathHelper.floor(posZ);
        BlockPos here = new BlockPos(i, j, k);
        if (fallTime == 1) {
            BlockPos old = new BlockPos(oldX, oldY, oldZ);
            if (world.getBlockState(old).getBlock() != block) {
                setDead();
                return;
            }
            world.setBlockToAir(old);
        }
        net.minecraft.block.state.IBlockState below = world.getBlockState(here.down());
        boolean deepGoo = below.getBlock() == ConfigBlocks.blockFluxGoo && LegacyMetaBlock.meta(below) >= 4;
        if (!onGround && !deepGoo) {
            if (fallTime > 100 && (j < 1 || j > 256) || fallTime > 600) setDead();
            return;
        }
        motionX *= 0.7F;
        motionZ *= 0.7F;
        motionY *= -0.5;
        Block at = world.getBlockState(here).getBlock();
        if (at == Blocks.PISTON || at == Blocks.PISTON_EXTENSION || at == Blocks.PISTON_HEAD) return;
        SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", "gore"));
        if (s != null) world.playSound(null, posX, posY, posZ, s, SoundCategory.BLOCKS, 0.5F, ((rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F) * 0.8F);
        setDead();
        if (canPlace(here) && !BlockTaint.canFallBelow(world, i, j - 1, k)
                && world.setBlockState(here, LegacyMetaBlock.state(block, metadata), 3) && block instanceof BlockTaint bt) {
            bt.onFinishFalling(world, i, j, k, metadata);
        }
    }

    private boolean canPlace(BlockPos p) {
        Block b = world.getBlockState(p).getBlock();
        return b == ConfigBlocks.blockTaintFibres || b == ConfigBlocks.blockFluxGoo || world.mayPlace(block, p, true, EnumFacing.UP, null);
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt) {
        nbt.setString("Block", String.valueOf(block.getRegistryName()));
        nbt.setByte("Data", (byte) metadata);
        nbt.setByte("Time", (byte) fallTime);
        nbt.setInteger("OldX", oldX);
        nbt.setInteger("OldY", oldY);
        nbt.setInteger("OldZ", oldZ);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt) {
        if (nbt.hasKey("Block")) block = Block.getBlockFromName(nbt.getString("Block"));
        metadata = nbt.getByte("Data") & 255;
        fallTime = nbt.getByte("Time") & 255;
        oldX = nbt.getInteger("OldX");
        oldY = nbt.getInteger("OldY");
        oldZ = nbt.getInteger("OldZ");
        if (block == null) block = ConfigBlocks.blockTaint;
    }

    @Override
    public void addEntityCrashInfo(CrashReportCategory cat) {
        super.addEntityCrashInfo(cat);
        cat.addCrashSection("Imitating block", String.valueOf(block != null ? block.getRegistryName() : null));
        cat.addCrashSection("Imitating block data", metadata);
    }

    @Override
    public boolean canRenderOnFire() {
        return false;
    }
}
