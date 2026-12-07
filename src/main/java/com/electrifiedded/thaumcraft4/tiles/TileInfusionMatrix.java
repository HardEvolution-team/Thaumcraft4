package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.crafting.IInfusionStabiliser;
import com.electrifiedded.thaumcraft4.api.crafting.InfusionEnchantmentRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.wands.IWandable;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.network.MsgBlockZap;
import com.electrifiedded.thaumcraft4.network.MsgInfusionSource;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import com.electrifiedded.thaumcraft4.util.EssentiaHandler;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * TC4 TileInfusionMatrix (stone device meta 2): the heart of the infusion altar. Wand click activates it (needs the central pedestal two
 * blocks below and the four pillars), a second click starts the infusion: it drains essentia (EssentiaHandler, range 12), pulls the
 * ingredients off the outer pedestals and finally turns the central item into the result. Instability (symmetry of the pedestals and
 * stabilisers, the recipe) makes it fire random events: ejecting items, zaps, flux, warp, explosions.
 */
public class TileInfusionMatrix extends TileThaumcraft implements IWandable, IAspectContainer {
    private final ArrayList<BlockPos> pedestals = new ArrayList<>();
    public boolean active = false;
    public boolean crafting = false;
    public boolean checkSurroundings = true;
    public int symmetry = 0;
    public int instability = 0;
    private AspectList recipeEssentia = new AspectList();
    private ArrayList<ItemStack> recipeIngredients = null;
    /** ItemStack (result), NBTBase (+ recipeOutputLabel = tag name) or Enchantment */
    private Object recipeOutput = null;
    private String recipePlayer = null;
    private String recipeOutputLabel = null;
    private ItemStack recipeInput = ItemStack.EMPTY;
    private int recipeInstability = 0;
    private int recipeXP = 0;
    private int recipeType = 0;
    public int count = 0;
    public int craftCount = 0;
    public float startUp;
    private int countDelay = 10;
    private int itemCount = 0;

    /** client FX: pedestal -> matrix particle streams (key = pedestal position or entity id) */
    public final HashMap<String, SourceFX> sourceFX = new HashMap<>();

    public static class SourceFX {
        public final BlockPos loc;
        public int ticks;
        public final int entity;
        public SourceFX(BlockPos loc, int ticks, int entity) { this.loc = loc; this.ticks = ticks; this.entity = entity; }
    }

    @Override public boolean isTicking() { return true; }

    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos.add(-1, -1, -1), pos.add(2, 2, 2)); }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        active = tag.getBoolean("active");
        crafting = tag.getBoolean("crafting");
        instability = tag.getShort("instability");
        recipeEssentia.readFromNBT(tag);
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setBoolean("active", active);
        tag.setBoolean("crafting", crafting);
        tag.setShort("instability", (short) instability);
        recipeEssentia.writeToNBT(tag);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        NBTTagList l = tag.getTagList("recipein", 10);
        recipeIngredients = new ArrayList<>();
        for (int i = 0; i < l.tagCount(); i++) recipeIngredients.add(new ItemStack(l.getCompoundTagAt(i)));
        String rot = tag.getString("rotype");
        if (rot.equals("@")) recipeOutput = new ItemStack(tag.getCompoundTag("recipeout"));
        else if (!rot.isEmpty()) {
            recipeOutputLabel = rot;
            recipeOutput = tag.getTag("recipeout");
        }
        if (tag.hasKey("recipeenchant")) recipeOutput = Enchantment.getEnchantmentByID(tag.getInteger("recipeenchant"));
        recipeInput = new ItemStack(tag.getCompoundTag("recipeinput"));
        recipeInstability = tag.getInteger("recipeinst");
        recipeType = tag.getInteger("recipetype");
        recipeXP = tag.getInteger("recipexp");
        recipePlayer = tag.getString("recipeplayer");
        if (recipePlayer.isEmpty()) recipePlayer = null;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (recipeIngredients != null && !recipeIngredients.isEmpty()) {
            NBTTagList l = new NBTTagList();
            for (ItemStack s : recipeIngredients) if (!s.isEmpty()) l.appendTag(s.writeToNBT(new NBTTagCompound()));
            tag.setTag("recipein", l);
        }
        if (recipeOutput instanceof ItemStack s) {
            tag.setString("rotype", "@");
            tag.setTag("recipeout", s.writeToNBT(new NBTTagCompound()));
        } else if (recipeOutput instanceof NBTBase b) {
            tag.setString("rotype", recipeOutputLabel);
            tag.setTag("recipeout", b);
        } else if (recipeOutput instanceof Enchantment e) {
            tag.setInteger("recipeenchant", Enchantment.getEnchantmentID(e));
        }
        tag.setTag("recipeinput", recipeInput.writeToNBT(new NBTTagCompound()));
        tag.setInteger("recipeinst", recipeInstability);
        tag.setInteger("recipetype", recipeType);
        tag.setInteger("recipexp", recipeXP);
        tag.setString("recipeplayer", recipePlayer == null ? "" : recipePlayer);
        return tag;
    }

    private void sync() {
        markDirty();
        IBlockStateHelper.update(world, pos);
    }

    private static final class IBlockStateHelper {
        static void update(World w, BlockPos p) {
            net.minecraft.block.state.IBlockState s = w.getBlockState(p);
            w.notifyBlockUpdate(p, s, s, 3);
        }
    }

    @Override
    public void updateEntity() {
        count++;
        if (checkSurroundings) {
            checkSurroundings = false;
            getSurroundings();
        }
        if (world.isRemote) {
            doEffects();
            return;
        }
        if (count % (crafting ? 20 : 100) == 0 && !validLocation()) {
            active = false;
            sync();
            return;
        }
        if (active && crafting && count % countDelay == 0) {
            craftCycle();
            markDirty();
        }
    }

    public static boolean isPedestal(TileEntity t) { return t instanceof TilePedestal; }

    /** the central pedestal two blocks below and the four pillars in the corners */
    public boolean validLocation() {
        if (!(world.getTileEntity(pos.down(2)) instanceof TilePedestal)) return false;
        return world.getTileEntity(pos.add(1, -2, 1)) instanceof TileInfusionPillar
                && world.getTileEntity(pos.add(1, -2, -1)) instanceof TileInfusionPillar
                && world.getTileEntity(pos.add(-1, -2, -1)) instanceof TileInfusionPillar
                && world.getTileEntity(pos.add(-1, -2, 1)) instanceof TileInfusionPillar;
    }

    public void craftingStart(EntityPlayer player) {
        if (!validLocation()) {
            active = false;
            sync();
            return;
        }
        getSurroundings();
        recipeInput = ItemStack.EMPTY;
        if (world.getTileEntity(pos.down(2)) instanceof TilePedestal ped && !ped.getStackInSlot(0).isEmpty()) recipeInput = ped.getStackInSlot(0).copy();
        if (recipeInput.isEmpty()) return;
        ArrayList<ItemStack> components = new ArrayList<>();
        for (BlockPos cc : pedestals)
            if (world.getTileEntity(cc) instanceof TilePedestal ped && !ped.getStackInSlot(0).isEmpty()) components.add(ped.getStackInSlot(0).copy());
        if (components.isEmpty()) return;

        InfusionRecipe recipe = findRecipe(components, player);
        if (recipe != null) {
            recipeType = 0;
            recipeIngredients = new ArrayList<>();
            for (ItemStack ing : recipe.getComponents()) recipeIngredients.add(ing.copy());
            Object out = recipe.getRecipeOutput(recipeInput);
            if (out instanceof Object[] obj) {
                recipeOutputLabel = (String) obj[0];
                recipeOutput = obj[1];
            } else {
                recipeOutput = out;
            }
            recipeInstability = recipe.getInstability(recipeInput);
            recipeEssentia = recipe.getAspects(recipeInput).copy();
            recipePlayer = player.getName();
            instability = symmetry + recipeInstability;
            crafting = true;
            TC4Sounds.atEntityPos(world, pos, "craftstart", 0.5F, 1.0F);
            sync();
            return;
        }
        InfusionEnchantmentRecipe recipe2 = findEnchantRecipe(components, player);
        if (recipe2 != null) {
            recipeType = 1;
            recipeIngredients = new ArrayList<>();
            for (ItemStack ing : recipe2.components) recipeIngredients.add(ing.copy());
            recipeOutput = recipe2.getEnchantment();
            recipeInstability = recipe2.calcInstability(recipeInput);
            AspectList cost = recipe2.aspects.copy();
            float mod = recipe2.getEssentiaMod(recipeInput);
            for (Aspect as : cost.getAspects()) cost.add(as, (int) (cost.getAmount(as) * mod));
            recipeEssentia = cost;
            recipeXP = recipe2.calcXP(recipeInput);
            recipePlayer = player.getName();
            instability = symmetry + recipeInstability;
            crafting = true;
            TC4Sounds.atEntityPos(world, pos, "craftstart", 0.5F, 1.0F);
            sync();
        }
    }

    /** TC4 ThaumcraftCraftingManager.findMatchingInfusionRecipe */
    public static InfusionRecipe findRecipe(ArrayList<ItemStack> items, EntityPlayer player, ItemStack input) {
        for (Object r : ThaumcraftApi.getCraftingRecipes())
            if (r instanceof InfusionRecipe ir && ir.matches(items, input, player.world, player)) return ir;
        if (input.isEmpty() || !(input.getItem() instanceof com.electrifiedded.thaumcraft4.api.IRunicArmor)) return null;
        com.electrifiedded.thaumcraft4.crafting.InfusionRunicAugmentRecipe r = new com.electrifiedded.thaumcraft4.crafting.InfusionRunicAugmentRecipe(input);
        return r.matches(items, input, player.world, player) ? r : null;
    }

    private InfusionRecipe findRecipe(ArrayList<ItemStack> items, EntityPlayer player) { return findRecipe(items, player, recipeInput); }

    private InfusionEnchantmentRecipe findEnchantRecipe(ArrayList<ItemStack> items, EntityPlayer player) {
        for (Object r : ThaumcraftApi.getCraftingRecipes())
            if (r instanceof InfusionEnchantmentRecipe ir && ir.matches(items, recipeInput, player.world, player)) return ir;
        return null;
    }


    private static boolean sameForCrafting(ItemStack a, ItemStack b, boolean useNbt) {
        if (a.isEmpty() || b.isEmpty()) return a.isEmpty() && b.isEmpty();
        if (a.getItem() != b.getItem()) return false;
        if (b.getMetadata() != 32767 && a.getMetadata() != b.getMetadata()) return false;
        return !useNbt || ItemStack.areItemStackTagsEqual(a, b);
    }

    public void craftCycle() {
        boolean valid = false;
        if (world.getTileEntity(pos.down(2)) instanceof TilePedestal ped && !ped.getStackInSlot(0).isEmpty()) {
            ItemStack i2 = ped.getStackInSlot(0).copy();
            if (recipeInput.getMetadata() == 32767) i2.setItemDamage(32767);
            if (sameForCrafting(i2, recipeInput, false)) valid = true;
        }
        if (!valid || instability > 0 && world.rand.nextInt(500) <= instability) {
            switch (world.rand.nextInt(21)) {
                case 0, 2, 10, 13 -> inEvEjectItem(0);
                case 1, 11 -> inEvEjectItem(2);
                case 3, 8, 14 -> inEvZap(false);
                case 4, 15 -> inEvEjectItem(5);
                case 5, 16 -> inEvHarm(false);
                case 6, 17 -> inEvEjectItem(1);
                case 7 -> inEvEjectItem(4);
                case 9 -> world.createExplosion(null, pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F, 1.5F + world.rand.nextFloat(), false);
                case 12 -> inEvZap(true);
                case 18 -> inEvHarm(true);
                case 19 -> inEvEjectItem(3);
                case 20 -> inEvWarp();
                default -> { }
            }
            if (valid) return;
        }
        if (!valid) {
            instability = 0;
            crafting = false;
            recipeEssentia = new AspectList();
            TC4Sounds.atEntityPos(world, pos, "craftfail", 1.0F, 0.6F);
            sync();
        } else if (recipeType == 1 && recipeXP > 0) {
            List<EntityPlayer> targets = world.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(pos).grow(10.0));
            if (!targets.isEmpty()) {
                for (EntityPlayer target : targets) {
                    if (target.experienceLevel > 0) {
                        target.addExperienceLevel(-1);
                        recipeXP--;
                        target.attackEntityFrom(DamageSource.MAGIC, world.rand.nextInt(2));
                        MsgInfusionSource.send(world, pos, pos, target.getEntityId());
                        world.playSound(null, target.posX, target.posY, target.posZ, net.minecraft.init.SoundEvents.BLOCK_FIRE_EXTINGUISH,
                                net.minecraft.util.SoundCategory.PLAYERS, 1.0F, 2.0F + world.rand.nextFloat() * 0.4F);
                        countDelay = 20;
                        return;
                    }
                }
                Aspect[] ingEss = recipeEssentia.getAspects();
                if (ingEss != null && ingEss.length > 0 && world.rand.nextInt(3) == 0) {
                    recipeEssentia.add(ingEss[world.rand.nextInt(ingEss.length)], 1);
                    if (world.rand.nextInt(50 - recipeInstability * 2) == 0) instability++;
                    if (instability > 25) instability = 25;
                    sync();
                }
            }
        } else {
            if (recipeType == 1 && recipeXP == 0) countDelay = 10;
            if (recipeEssentia.visSize() > 0) {
                for (Aspect aspect : recipeEssentia.getAspects()) {
                    if (recipeEssentia.getAmount(aspect) > 0) {
                        if (EssentiaHandler.drainEssentia(this, aspect, null, 12)) {
                            recipeEssentia.reduce(aspect, 1);
                            sync();
                            return;
                        }
                        if (world.rand.nextInt(100 - recipeInstability * 3) == 0) instability++;
                        if (instability > 25) instability = 25;
                        sync();
                    }
                }
                checkSurroundings = true;
            } else if (recipeIngredients.size() <= 0) {
                instability = 0;
                crafting = false;
                craftingFinish(recipeOutput, recipeOutputLabel);
                recipeOutput = null;
                sync();
            } else {
                for (int a = 0; a < recipeIngredients.size(); a++) {
                    for (BlockPos cc : pedestals) {
                        if (world.getTileEntity(cc) instanceof TilePedestal te && !te.getStackInSlot(0).isEmpty()
                                && InfusionRecipe.areItemStacksEqual(te.getStackInSlot(0), recipeIngredients.get(a), true)) {
                            if (itemCount == 0) {
                                itemCount = 5;
                                MsgInfusionSource.send(world, pos, cc, 0);
                            } else if (itemCount-- <= 1) {
                                ItemStack in = te.getStackInSlot(0);
                                ItemStack container = in.getItem().hasContainerItem(in) ? in.getItem().getContainerItem(in) : ItemStack.EMPTY;
                                te.setInventorySlotContents(0, container.isEmpty() ? ItemStack.EMPTY : container.copy());
                                recipeIngredients.remove(a);
                            }
                            return;
                        }
                    }
                    Aspect[] ingEss = recipeEssentia.getAspects();
                    if (ingEss != null && ingEss.length > 0 && world.rand.nextInt(1 + a) == 0) {
                        recipeEssentia.add(ingEss[world.rand.nextInt(ingEss.length)], 1);
                        if (world.rand.nextInt(50 - recipeInstability * 2) == 0) instability++;
                        if (instability > 25) instability = 25;
                        sync();
                    }
                }
            }
        }
    }

    private void inEvZap(boolean all) {
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, new AxisAlignedBB(pos).grow(10.0));
        for (Entity target : targets) {
            MsgBlockZap.send(world, pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F, (float) target.posX, (float) target.posY + target.height / 2.0F, (float) target.posZ);
            target.attackEntityFrom(DamageSource.MAGIC, 4 + world.rand.nextInt(4));
            if (!all) break;
        }
    }

    private void inEvHarm(boolean all) {
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, new AxisAlignedBB(pos).grow(10.0));
        for (EntityLivingBase target : targets) {
            if (world.rand.nextBoolean()) {
                if (TC4Potions.FLUX_TAINT != null) target.addPotionEffect(new PotionEffect(TC4Potions.FLUX_TAINT, 120, 0, false, true));
            } else if (TC4Potions.VIS_EXHAUST != null) {
                PotionEffect pe = new PotionEffect(TC4Potions.VIS_EXHAUST, 2400, 0, true, true);
                pe.setCurativeItems(new ArrayList<>());
                target.addPotionEffect(pe);
            }
            if (!all) break;
        }
    }

    private void inEvWarp() {
        List<EntityPlayer> targets = world.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(pos).grow(10.0));
        if (targets.isEmpty()) return;
        EntityPlayer target = targets.get(world.rand.nextInt(targets.size()));
        if (world.rand.nextFloat() < 0.25F) com.electrifiedded.thaumcraft4.research.Knowledge.addWarp(target, 1, 1);
        else com.electrifiedded.thaumcraft4.research.Knowledge.addWarp(target, 2, 1 + world.rand.nextInt(5));
    }

    private void inEvEjectItem(int type) {
        for (int q = 0; q < 50 && !pedestals.isEmpty(); q++) {
            BlockPos cc = pedestals.get(world.rand.nextInt(pedestals.size()));
            if (!(world.getTileEntity(cc) instanceof TilePedestal te) || te.getStackInSlot(0).isEmpty()) continue;
            if (type >= 3 && type != 5) te.setInventorySlotContents(0, ItemStack.EMPTY);
            else te.dropContents();
            if (type == 1 || type == 3) {
                if (ConfigBlocks.blockFluxGoo != null) world.setBlockState(cc.up(), LegacyMetaBlock.state(ConfigBlocks.blockFluxGoo, 7), 3);
                world.playSound(null, cc, net.minecraft.init.SoundEvents.ENTITY_GENERIC_SWIM, net.minecraft.util.SoundCategory.BLOCKS, 0.3F, 1.0F);
            } else if (type == 2 || type == 4) {
                if (ConfigBlocks.blockFluxGas != null) world.setBlockState(cc.up(), LegacyMetaBlock.state(ConfigBlocks.blockFluxGas, 7), 3);
                world.playSound(null, cc, net.minecraft.init.SoundEvents.BLOCK_FIRE_EXTINGUISH, net.minecraft.util.SoundCategory.BLOCKS, 0.3F, 1.0F);
            } else if (type == 5) {
                world.createExplosion(null, cc.getX() + 0.5F, cc.getY() + 0.5F, cc.getZ() + 0.5F, 1.0F, false);
            }
            world.addBlockEvent(cc, ConfigBlocks.blockStoneDevice, 11, 0);
            MsgBlockZap.send(world, pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F, cc.getX() + 0.5F, cc.getY() + 1.5F, cc.getZ() + 0.5F);
            return;
        }
    }

    public void craftingFinish(Object out, String label) {
        if (!(world.getTileEntity(pos.down(2)) instanceof TilePedestal te)) return;
        BlockPos pp = pos.down(2);
        if (out instanceof ItemStack s) {
            te.setFromInfusion(s.copy());
        } else if (out instanceof NBTBase tag) {
            ItemStack temp = te.getStackInSlot(0);
            temp.setTagInfo(label, tag);
            te.sync();
        } else if (out instanceof Enchantment e) {
            ItemStack temp = te.getStackInSlot(0);
            Map<Enchantment, Integer> ench = EnchantmentHelper.getEnchantments(temp);
            ench.put(e, EnchantmentHelper.getEnchantmentLevel(e, temp) + 1);
            EnchantmentHelper.setEnchantments(ench, temp);
            te.sync();
        }
        if (recipePlayer != null) {
            EntityPlayer p = world.getPlayerEntityByName(recipePlayer);
            if (p != null) {
                ItemStack res = te.getStackInSlot(0);
                net.minecraftforge.fml.common.FMLCommonHandler.instance().firePlayerCraftingEvent(p, res.copy(), new net.minecraft.inventory.InventoryBasic("tc4infusion", false, 1));
            }
        }
        recipeEssentia = new AspectList();
        sync();
        world.addBlockEvent(pp, ConfigBlocks.blockStoneDevice, 12, 0);
    }

    private static boolean stabilises(World w, BlockPos p) {
        Block b = w.getBlockState(p).getBlock();
        return b == Blocks.SKULL || b instanceof IInfusionStabiliser s && s.canStabaliseInfusion(w, p.getX(), p.getY(), p.getZ());
    }

    /** TC4 getSurroundings: collect the pedestals (up to 8 blocks around) and score the symmetry of pedestals and stabilisers (skulls...) */
    private void getSurroundings() {
        ArrayList<BlockPos> stuff = new ArrayList<>();
        pedestals.clear();
        for (int xx = -12; xx <= 12; xx++)
            for (int zz = -12; zz <= 12; zz++) {
                boolean skip = false;
                for (int yy = -5; yy <= 10; yy++) {
                    if (xx == 0 && zz == 0) continue;
                    BlockPos p = new BlockPos(pos.getX() + xx, pos.getY() - yy, pos.getZ() + zz);
                    if (!world.isBlockLoaded(p)) continue;
                    if (!skip && yy > 0 && Math.abs(xx) <= 8 && Math.abs(zz) <= 8 && world.getTileEntity(p) instanceof TilePedestal) {
                        pedestals.add(p);
                        skip = true;
                    } else if (stabilises(world, p)) {
                        stuff.add(p);
                    }
                }
            }
        symmetry = 0;
        for (BlockPos cc : pedestals) {
            boolean items = false;
            int x = pos.getX() - cc.getX(), z = pos.getZ() - cc.getZ();
            if (world.getTileEntity(cc) instanceof TilePedestal te) {
                symmetry += 2;
                if (!te.getStackInSlot(0).isEmpty()) {
                    symmetry++;
                    items = true;
                }
            }
            if (world.getTileEntity(new BlockPos(pos.getX() + x, cc.getY(), pos.getZ() + z)) instanceof TilePedestal te2) {
                symmetry -= 2;
                if (!te2.getStackInSlot(0).isEmpty() && items) symmetry--;
            }
        }
        float sym = 0.0F;
        for (BlockPos cc : stuff) {
            int x = pos.getX() - cc.getX(), z = pos.getZ() - cc.getZ();
            if (stabilises(world, cc)) sym += 0.1F;
            if (stabilises(world, new BlockPos(pos.getX() + x, cc.getY(), pos.getZ() + z))) sym -= 0.2F;
        }
        symmetry = (int) (symmetry + sym);
    }

    @Override
    public int onWandRightClick(World world, ItemStack wand, EntityPlayer player, int x, int y, int z, int side, int md) {
        if (!world.isRemote && active && !crafting) {
            craftingStart(player);
            return 0;
        } else if (!world.isRemote && !active && validLocation()) {
            active = true;
            sync();
            return 0;
        }
        return -1;
    }

    @Override public ItemStack onWandRightClick(World world, ItemStack wand, EntityPlayer player) { return wand; }
    @Override public void onUsingWandTick(ItemStack wand, EntityPlayer player, int count) {}
    @Override public void onWandStoppedUsing(ItemStack wand, World world, EntityPlayer player, int count) {}

    /** client: a source stream starts (pedestal pos, or the entity id for an XP draw) */
    @SideOnly(Side.CLIENT)
    public void addSourceFX(BlockPos loc, int entity) {
        sourceFX.put(entity != 0 ? "e" + entity : loc.toString(), new SourceFX(loc, 5, entity));
    }

    @SideOnly(Side.CLIENT)
    private void doEffects() {
        if (crafting) {
            if (craftCount == 0) com.electrifiedded.thaumcraft4.util.TC4Sounds.local(world, pos.getX(), pos.getY(), pos.getZ(), "infuserstart", 0.5F, 1.0F);
            else if (craftCount % 65 == 0) com.electrifiedded.thaumcraft4.util.TC4Sounds.local(world, pos.getX(), pos.getY(), pos.getZ(), "infuser", 0.5F, 1.0F);
            craftCount++;
            com.electrifiedded.thaumcraft4.items.ItemThaumometer.runesFx.runes(world, pos.getX(), pos.getY() - 2, pos.getZ(),
                    0.5F + world.rand.nextFloat() * 0.2F, 0.1F, 0.7F + world.rand.nextFloat() * 0.3F, 25, -0.03F);
        } else if (craftCount > 0) {
            craftCount = Math.min(Math.max(craftCount - 2, 0), 50);
        }
        if (active && startUp != 1.0F) {
            if (startUp < 1.0F) startUp += Math.max(startUp / 10.0F, 0.001F);
            if (startUp > 0.999) startUp = 1.0F;
        }
        if (!active && startUp > 0.0F) {
            startUp -= startUp / 10.0F;
            if (startUp < 0.001) startUp = 0.0F;
        }
        for (String key : sourceFX.keySet().toArray(new String[0])) {
            SourceFX fx = sourceFX.get(key);
            if (fx.ticks <= 0) {
                sourceFX.remove(key);
                continue;
            }
            double tx = pos.getX() + 0.5, ty = pos.getY() + 0.5, tz = pos.getZ() + 0.5;
            if (fx.entity != 0) {
                Entity e = world.getEntityByID(fx.entity);
                if (e != null) {
                    for (int a = 0; a < 3; a++) stream(e.posX + (world.rand.nextFloat() - world.rand.nextFloat()) * e.width,
                            e.getEntityBoundingBox().minY + world.rand.nextFloat() * e.height,
                            e.posZ + (world.rand.nextFloat() - world.rand.nextFloat()) * e.width, tx, ty, tz);
                }
            } else if (world.getTileEntity(fx.loc) instanceof TilePedestal ped) {
                if (!ped.getStackInSlot(0).isEmpty()) {
                    for (int a = 0; a < 3; a++) stream(fx.loc.getX() + world.rand.nextFloat(), fx.loc.getY() + world.rand.nextFloat() + 1.0F,
                            fx.loc.getZ() + world.rand.nextFloat(), tx, ty, tz);
                }
            } else {
                fx.ticks = 0;
            }
            fx.ticks--;
        }
        if (crafting && instability > 0 && world.rand.nextInt(200) <= instability) {
            float bx = pos.getX() + 0.5F, by = pos.getY() + 0.5F, bz = pos.getZ() + 0.5F;
            for (int a = 0; a < 8; a++)
                world.spawnParticle(EnumParticleTypes.REDSTONE, bx + (world.rand.nextFloat() - world.rand.nextFloat()) * 1.5F,
                        by + (world.rand.nextFloat() - world.rand.nextFloat()) * 1.5F, bz + (world.rand.nextFloat() - world.rand.nextFloat()) * 1.5F, 0.7F, 0.2F, 1.0F);
        }
    }

    /** enchant-table style stream: the particle flies from the source to the matrix */
    @SideOnly(Side.CLIENT)
    private void stream(double sx, double sy, double sz, double tx, double ty, double tz) {
        world.spawnParticle(EnumParticleTypes.ENCHANTMENT_TABLE, tx, ty + 0.4, tz, sx - tx, sy - ty - 0.4, sz - tz);
    }

    // IAspectContainer: only a view of the essentia the recipe still needs
    @Override public AspectList getAspects() { return recipeEssentia; }
    @Override public void setAspects(AspectList aspects) {}
    @Override public int addToContainer(Aspect tag, int amount) { return 0; }
    @Override public boolean takeFromContainer(Aspect tag, int amount) { return false; }
    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amount) { return false; }
    @Override public boolean doesContainerContain(AspectList ot) { return false; }
    @Override public int containerContains(Aspect tag) { return 0; }
    @Override public boolean doesContainerAccept(Aspect tag) { return true; }
}
