package com.electrifiedded.thaumcraft4.command;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.wands.WandCap;
import com.electrifiedded.thaumcraft4.api.wands.WandRod;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.items.wands.WandManager;
import net.minecraft.command.CommandException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** /tc4research &lt;p&gt; wand ... (stage 6.1 test aid). */
final class WandTest {
    private WandTest() {}

    static String run(EntityPlayer p, String[] args) throws CommandException {
        ItemWandCasting w = (ItemWandCasting) ConfigItems.itemWandCasting;
        switch (args[2]) {
            case "click": { // 6.4: wand click x y z [side] -> right click the block with the held wand (or a basic wand)
                if (args.length < 6) throw new CommandException("wand click x y z [side]");
                net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(Integer.parseInt(args[3]), Integer.parseInt(args[4]), Integer.parseInt(args[5]));
                net.minecraft.util.EnumFacing f = net.minecraft.util.EnumFacing.byIndex(args.length > 6 ? Integer.parseInt(args[6]) : 1);
                if (!(p.getHeldItemMainhand().getItem() instanceof ItemWandCasting)) p.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, new ItemStack(w));
                String before = p.world.getBlockState(pos).toString();
                net.minecraft.util.EnumActionResult res = w.onItemUseFirst(p, p.world, pos, f, 0.5F, 0.5F, 0.5F, net.minecraft.util.EnumHand.MAIN_HAND);
                StringBuilder ents = new StringBuilder();
                for (net.minecraft.entity.Entity e : p.world.getEntitiesWithinAABB(net.minecraft.entity.Entity.class, new net.minecraft.util.math.AxisAlignedBB(pos).grow(2)))
                    if (!(e instanceof EntityPlayer)) ents.append(' ').append(e.getClass().getSimpleName()).append(e instanceof net.minecraft.entity.item.EntityItem ei ? "(" + ei.getItem().getDisplayName() + ")" : "");
                return "click " + pos + " " + before + " -> " + res + " now=" + p.world.getBlockState(pos) + " te=" + p.world.getTileEntity(pos) + " entities:" + ents
                        + " held=" + p.getHeldItemMainhand().getDisplayName();
            }
            case "focus": { // 10.5: wand focus <fire|frost|pech|primal|shock|hellbat> [upgradeId...] -> right click (+3 channel ticks), report spawned entities + target hp
                if (args.length < 4) throw new CommandException("wand focus <name> [upgradeId...]");
                net.minecraft.item.Item fi = switch (args[3]) {
                    case "fire" -> ConfigItems.itemFocusFire; case "frost" -> ConfigItems.itemFocusFrost; case "pech" -> ConfigItems.itemFocusPech;
                    case "primal" -> ConfigItems.itemFocusPrimal; case "shock" -> ConfigItems.itemFocusShock; case "excavation" -> ConfigItems.itemFocusExcavation; case "hole" -> ConfigItems.itemFocusPortableHole; case "trade" -> ConfigItems.itemFocusTrade; case "warding" -> ConfigItems.itemFocusWarding; case "hellbat" -> ConfigItems.itemFocusHellbat;
                    default -> throw new CommandException("unknown focus");
                };
                ItemStack wand = make("thaumium", "silverwood", true);
                AspectList full = new AspectList();
                for (Aspect a : Aspect.getPrimalAspects()) full.add(a, 10000);
                w.storeAllVis(wand, full);
                ItemStack fs = new ItemStack(fi);
                com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic fb = (com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic) fi;
                for (int i = 4, rank = 1; i < args.length; i++, rank++)
                    fb.applyUpgrade(fs, com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType.types[Integer.parseInt(args[i])], rank);
                if (fi == ConfigItems.itemFocusWarding) // stone wall 3x3 two blocks ahead to ward
                    for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++)
                        p.world.setBlockState(new net.minecraft.util.math.BlockPos(p.posX + dx, (int) (p.posY + p.getEyeHeight()) + dy, p.posZ + 2), net.minecraft.init.Blocks.STONE.getDefaultState());
                if (fi == ConfigItems.itemFocusTrade) { // dirt wall 3x3 two blocks ahead, picked block = stone, 16 stone in the inventory
                    ((com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusTrade) fi).storePickedBlock(wand, new ItemStack(net.minecraft.init.Blocks.STONE));
                    p.inventory.setInventorySlotContents(5, new ItemStack(net.minecraft.init.Blocks.STONE, 16));
                    int ey = (int) (p.posY + p.getEyeHeight());
                    for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++)
                        p.world.setBlockState(new net.minecraft.util.math.BlockPos(p.posX + dx, ey + dy, p.posZ + 2), net.minecraft.init.Blocks.DIRT.getDefaultState());
                }
                w.setFocus(wand, fs);
                p.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, wand);
                p.setPositionAndRotation(p.posX, p.posY, p.posZ, 0, 0);
                net.minecraft.entity.monster.EntityZombie z = new net.minecraft.entity.monster.EntityZombie(p.world);
                z.setPosition(p.posX, p.posY, p.posZ + 4);
                p.world.spawnEntity(z);
                float hp0 = z.getHealth();
                WandManager.setCooldown(p, 0);
                w.onItemRightClick(p.world, p, net.minecraft.util.EnumHand.MAIN_HAND);
                String extra0 = "";
                int ticks = 3;
                net.minecraft.util.math.BlockPos stone = null;
                if (fi == ConfigItems.itemFocusExcavation) { // stone 2 blocks ahead at eye height, channel until it breaks
                    stone = new net.minecraft.util.math.BlockPos(p.posX, p.posY + p.getEyeHeight(), p.posZ + 2);
                    p.world.setBlockState(stone, net.minecraft.init.Blocks.STONE.getDefaultState());
                    ticks = 60;
                }
                if (fi == ConfigItems.itemFocusPortableHole) { // stone slab 5x5x8 ahead; the hole tunnels through it over the next ticks
                    int ey = (int) (p.posY + p.getEyeHeight());
                    for (int dx = -2; dx <= 2; dx++) for (int dy = -2; dy <= 2; dy++) for (int dz = 2; dz <= 9; dz++)
                        p.world.setBlockState(new net.minecraft.util.math.BlockPos(p.posX + dx, ey + dy, p.posZ + dz), net.minecraft.init.Blocks.STONE.getDefaultState());
                    ticks = 0;
                    WandManager.setCooldown(p, 0);
                    w.onItemRightClick(p.world, p, net.minecraft.util.EnumHand.MAIN_HAND);
                }
                for (int i = 0; i < ticks; i++) { WandManager.setCooldown(p, 0); fb.onUsingFocusTick(wand, p, i); }
                if (fi == ConfigItems.itemFocusWarding) { // report the warded block at the wall centre
                    net.minecraft.util.math.BlockPos c = new net.minecraft.util.math.BlockPos(p.posX, (int) (p.posY + p.getEyeHeight()), p.posZ + 2);
                    extra0 = " warded=" + p.world.getBlockState(c).getBlock().getRegistryName() + " tile=" + p.world.getTileEntity(c);
                }
                if (fi == ConfigItems.itemFocusTrade) // swaps run on world ticks: drive the handler by hand (the fake player does not survive between commands)
                    for (int t = 0; t < 12; t++) com.electrifiedded.thaumcraft4.events.BlockSwapEvents.worldTick(new net.minecraftforge.fml.common.gameevent.TickEvent.WorldTickEvent(net.minecraftforge.fml.relauncher.Side.SERVER, net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END, p.world));
                String extra = stone == null ? "" : " stone->" + p.world.getBlockState(stone).getBlock().getRegistryName();
                StringBuilder ents = new StringBuilder();
                for (net.minecraft.entity.Entity e : p.world.getEntitiesWithinAABB(net.minecraft.entity.Entity.class, p.getEntityBoundingBox().grow(12)))
                    if (e != p && e != z) ents.append(' ').append(e.getClass().getSimpleName());
                return "focus " + args[3] + " cost=" + describe(fb.getVisCost(fs)) + " vis-left=" + describe(w.getAllVis(wand)) + " zombie hp " + hp0 + "->" + z.getHealth() + " spawned:" + ents + extra + extra0 + (fi == ConfigItems.itemFocusTrade ? " | " + run(p, new String[]{"", "", "wall"}) : "");
            }
            case "holes": { // count BlockHole / stone in the slab built by `wand focus hole`
                int ey = (int) (p.posY + p.getEyeHeight()), holes = 0, stone = 0;
                for (int dx = -2; dx <= 2; dx++) for (int dy = -2; dy <= 2; dy++) for (int dz = 2; dz <= 9; dz++) {
                    net.minecraft.block.Block b = p.world.getBlockState(new net.minecraft.util.math.BlockPos(p.posX + dx, ey + dy, p.posZ + dz)).getBlock();
                    if (b == com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockHole) holes++; else if (b == net.minecraft.init.Blocks.STONE) stone++;
                }
                return "holes=" + holes + " stone=" + stone;
            }
            case "wall": { // count dirt/stone of the 3x3 wall built by `wand focus trade` + stone left in the inventory
                int ey = (int) (p.posY + p.getEyeHeight()), dirt = 0, st = 0;
                for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) {
                    net.minecraft.block.Block b = p.world.getBlockState(new net.minecraft.util.math.BlockPos(p.posX + dx, ey + dy, p.posZ + 2)).getBlock();
                    if (b == net.minecraft.init.Blocks.DIRT) dirt++; else if (b == net.minecraft.init.Blocks.STONE) st++;
                }
                int inv = 0;
                for (ItemStack is : p.inventory.mainInventory) if (is.getItem() == net.minecraft.item.Item.getItemFromBlock(net.minecraft.init.Blocks.STONE)) inv += is.getCount();
                int dirtInv = 0;
                for (ItemStack is : p.inventory.mainInventory) if (is.getItem() == net.minecraft.item.Item.getItemFromBlock(net.minecraft.init.Blocks.DIRT)) dirtInv += is.getCount();
                StringBuilder invs = new StringBuilder(); for (ItemStack is : p.inventory.mainInventory) if (!is.isEmpty()) invs.append(is.getDisplayName()).append('x').append(is.getCount()).append(',');
                return "wall inv[" + invs + "] sneaking=" + p.isSneaking() + " pos=" + p.getPosition() + " dirt=" + dirt + " stone=" + st + " inv stone=" + inv + " inv dirt=" + dirtInv;
            }
            case "info": {
                ItemStack s = p.getHeldItemMainhand();
                if (!(s.getItem() instanceof ItemWandCasting)) return "not holding a wand";
                return s.getDisplayName() + " max=" + w.getMaxVis(s) + " vis=" + describe(w.getAllVis(s)) + " nbt=" + s.getTagCompound();
            }
            case "test": {
                StringBuilder b = new StringBuilder();
                int fail = 0;
                ItemStack basic = new ItemStack(w);
                fail += check(b, "wood/iron max", w.getMaxVis(basic), 2500);
                fail += check(b, "name", w.getItemStackDisplayName(basic).isEmpty() ? 0 : 1, 1);
                ItemStack sc = make("thaumium", "silverwood", true);
                fail += check(b, "sceptre max", w.getMaxVis(sc), 15000);
                fail += check(b, "staff max", w.getMaxVis(make("void", "primal_staff", false)), 25000);
                fail += check(b, "leftover", w.addVis(basic, Aspect.FIRE, 30, true), 5);
                fail += check(b, "stored", w.getVis(basic, Aspect.FIRE), 2500);
                fail += check(b, "compound refused", w.addVis(basic, Aspect.MAGIC, 5, true), 0);
                // iron cap 1.1: 10 vis crafting cost = 1100 centivis
                ItemStack c = make("iron", "greatwood", false);
                w.addVis(c, Aspect.ORDER, 11, true);
                AspectList cost = new AspectList().add(Aspect.ORDER, 10);
                fail += check(b, "craft ok", w.consumeAllVisCrafting(c, null, cost, false) ? 1 : 0, 1);
                w.storeVis(c, Aspect.ORDER, 1099);
                fail += check(b, "craft short", w.consumeAllVisCrafting(c, null, cost, false) ? 1 : 0, 0);
                // thaumium sceptre: 0.9 - 0.1 = 0.8
                fail += check(b, "sceptre mod x100", Math.round(w.getConsumptionModifier(sc, null, Aspect.AIR, true) * 100), 80);
                // primal staff regains up to 10%
                ItemStack ps = make("gold", "primal_staff", false);
                int before = total(w, ps);
                int t0 = p.ticksExisted;
                for (int i = 0; i < 400; i++) { p.ticksExisted = 50 * i; w.getRod(ps).getOnUpdate().onUpdate(ps, p); }
                p.ticksExisted = t0;
                fail += check(b, "primal regen (6x2500)", total(w, ps) - before, 15000);
                ItemStack ob = make("gold", "obsidian", false);
                for (int i = 0; i < 100; i++) { p.ticksExisted = 200 * i; w.getRod(ob).getOnUpdate().onUpdate(ob, p); }
                p.ticksExisted = t0;
                fail += check(b, "obsidian earth regen (TC4 overshoots 10%)", w.getVis(ob, Aspect.EARTH), 800);
                fail += check(b, "obsidian air", w.getVis(ob, Aspect.AIR), 0);
                fail += check(b, "inventory vis (none)", WandManager.consumeVisFromInventory(p, new AspectList().add(Aspect.AIR, 1)) ? 1 : 0,
                        hasWand(p) ? 1 : 0);
                b.append("caps=").append(WandCap.caps.keySet()).append(" rods=").append(WandRod.rods.size());
                return (fail == 0 ? "WAND TEST OK: " : "WAND TEST FAILED " + fail + ": ") + b;
            }
            default: {
                if (args.length < 4) throw new CommandException("wand <cap> <rod> [sceptre] [empty]");
                boolean empty = java.util.Arrays.asList(args).contains("empty");
                if (!WandCap.caps.containsKey(args[2])) throw new CommandException("caps: " + WandCap.caps.keySet());
                if (!WandRod.rods.containsKey(args[3])) throw new CommandException("rods: " + WandRod.rods.keySet());
                ItemStack s = make(args[2], args[3], args.length > 4 && "sceptre".equals(args[4]));
                if (!empty) for (Aspect a : Aspect.getPrimalAspects()) w.addVis(s, a, w.getMaxVis(s), true);
                String name = s.getDisplayName() + " (max " + w.getMaxVis(s) / 100 + ")";
                if (!p.inventory.addItemStackToInventory(s)) p.dropItem(s, false);
                return "gave " + name;
            }
        }
    }

    private static boolean hasWand(EntityPlayer p) {
        for (ItemStack s : p.inventory.mainInventory) if (s.getItem() instanceof ItemWandCasting) return true;
        return false;
    }

    private static ItemStack make(String cap, String rod, boolean sceptre) {
        ItemWandCasting w = (ItemWandCasting) ConfigItems.itemWandCasting;
        ItemStack s = new ItemStack(w);
        w.setCap(s, WandCap.caps.get(cap));
        w.setRod(s, WandRod.rods.get(rod));
        if (sceptre) s.getTagCompound().setByte("sceptre", (byte) 1);
        return s;
    }

    private static int total(ItemWandCasting w, ItemStack s) {
        int t = 0;
        for (Aspect a : Aspect.getPrimalAspects()) t += w.getVis(s, a);
        return t;
    }

    private static String describe(AspectList al) {
        StringBuilder b = new StringBuilder();
        for (Aspect a : al.getAspects()) b.append(a.getTag()).append('=').append(al.getAmount(a)).append(' ');
        return b.toString().trim();
    }

    private static int check(StringBuilder b, String what, int got, int want) {
        if (got == want) return 0;
        b.append('[').append(what).append(": got ").append(got).append(" want ").append(want).append("] ");
        return 1;
    }
}
