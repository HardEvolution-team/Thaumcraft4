package com.electrifiedded.thaumcraft4.research;

import com.electrifiedded.archaiclib.legacy.registry.LegacyEntityNames;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.research.ScanResult;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import com.electrifiedded.thaumcraft4.network.MsgKnowledgeUpdate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityWitherSkeleton;
import net.minecraft.entity.monster.EntityZombieVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTPrimitive;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.Random;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/**
 * TC4 ScanManager: object/entity/phenomena hashes, scan validity ("@" thaumometer, "#" clue/other scans) and
 * completing a scan (aspect discovery + pool points with the TC4 soft cap). Entities are matched by the 1.7 names of
 * the registered entity tags (LegacyEntityNames), 1.12 split mobs are mapped back (wither skeleton = Skeleton with
 * SkeletonType 1, zombie villager = Zombie + VILLAGER).
 */
public final class ScanManager {
    private ScanManager() {}

    /** client notifications (TC4 PlayerNotifications; set by the client) */
    public static Consumer<String> notifier = s -> { };
    /** node aspects for "NODE&lt;id&gt;" phenomena (TileNode, stage 4.3): (world, node id) -&gt; aspects */
    public static BiFunction<World, String, AspectList> nodeAspects = (w, id) -> null;
    /** research clue from a scan (ResearchManager.createClue, stage 5): (player, clue object, aspects gained) */
    public interface ClueHook { void create(World world, EntityPlayer player, Object clue, AspectList aspects); }
    public static ClueHook clueHook = (w, p, c, a) -> { };
    /** ResearchManager.completeAspect (aspect-triggered research, stage 5): (player, aspect, pool) */
    public interface AspectHook { void complete(EntityPlayer player, Aspect aspect, int pool); }
    public static AspectHook aspectHook = (p, a, n) -> { };

    // ---- hashes ----

    /** 1.12 entity registry key with 1.7 merged mobs mapped back to the 1.7 entity. */
    private static String entityKey(Entity e) {
        if (e instanceof EntityWitherSkeleton) return "minecraft:skeleton";
        if (e instanceof EntityZombieVillager) return "minecraft:zombie";
        ResourceLocation rl = EntityList.getKey(e);
        return rl == null ? "generic" : rl.toString();
    }

    private static NBTTagCompound entityNBT(Entity e) {
        NBTTagCompound tc = new NBTTagCompound();
        try {
            e.writeToNBT(tc);
        } catch (Exception ignored) {
        }
        if (e instanceof EntityWitherSkeleton) tc.setByte("SkeletonType", (byte) 1);
        return tc;
    }

    private static Object nbtValue(NBTTagCompound tc, String name) {
        NBTBase b = tc.getTag(name);
        if (b instanceof NBTTagString s) return s.getString();
        if (b instanceof NBTPrimitive p) {
            return switch (b.getId()) {
                case 1 -> p.getByte();
                case 2 -> p.getShort();
                case 3 -> p.getInt();
                case 4 -> p.getLong();
                case 5 -> p.getFloat();
                default -> p.getDouble();
            };
        }
        return b;
    }

    private static boolean nbtMatches(NBTTagCompound tc, ThaumcraftApi.EntityTagsNBT[] nbts) {
        for (ThaumcraftApi.EntityTagsNBT nbt : nbts) {
            if (!tc.hasKey(nbt.name)) return false;
            Object v = nbtValue(tc, nbt.name);
            if (v == null || !v.equals(nbt.value)) return false;
        }
        return true;
    }

    private static boolean nameMatches(ThaumcraftApi.EntityTags et, String key) {
        return key.equals(LegacyEntityNames.toModern(et.entityName));
    }

    static int generateEntityHash(Entity entity) {
        String key = entityKey(entity);
        String hash = key;
        if (entity instanceof EntityPlayer pl) hash = "player_" + pl.getName();
        NBTTagCompound tc = null;
        for (ThaumcraftApi.EntityTags et : ThaumcraftApi.scanEntities) {
            if (!nameMatches(et, key) || et.nbts == null || et.nbts.length == 0) continue;
            if (tc == null) tc = entityNBT(entity);
            if (!nbtMatches(tc, et.nbts)) continue;
            for (ThaumcraftApi.EntityTagsNBT nbt : et.nbts) hash = hash + nbt.name + nbt.value;
        }
        if (entity instanceof EntityLivingBase le && le.isChild()) hash = hash + "CHILD";
        if (entity instanceof EntityZombieVillager) hash = hash + "VILLAGER";
        if (entity instanceof EntityCreeper c) {
            if (c.getCreeperState() == 1) hash = hash + "FLASHING";
            if (c.getPowered()) hash = hash + "POWERED";
        }
        for (BiFunction<Entity, String, String> h : ENTITY_HASH) hash = h.apply(entity, hash);
        return hash.hashCode();
    }

    /** extra entity hash suffixes (golem type, stage 11): (entity, hash) -&gt; hash */
    public static final java.util.List<BiFunction<Entity, String, String>> ENTITY_HASH = new java.util.ArrayList<>();

    /** TC4 item hash: "registryname:meta" (-1 = any meta for damageable/non-subtype items, meta groups -&gt; first meta). */
    public static int generateItemHash(Item item, int meta) {
        ItemStack t = new ItemStack(item, 1, meta);
        if (t.isItemStackDamageable() || !t.getHasSubtypes()) meta = -1;
        int[] group = ThaumcraftApi.groupedObjectTags.get(Arrays.asList(item, meta));
        if (group != null) meta = group[0];
        String id = item.getRegistryName() != null ? item.getRegistryName().toString() : t.getTranslationKey();
        String hash = id + ":" + meta;
        if (meta == -1 && !ThaumcraftApi.objectTags.containsKey(Arrays.asList(item, ThaumcraftApi.WILDCARD))) {
            int index = 0;
            boolean found;
            do {
                found = ThaumcraftApi.objectTags.containsKey(Arrays.asList(item, index));
            } while (++index < 16 && !found);
            if (found) hash = id + ":" + index;
        }
        return hash.hashCode();
    }

    /** scanned as an item ("@hash") or as a block/clue ("#hash") */
    public static boolean isObjectScanned(EntityPlayer p, ItemStack s) {
        int h = generateItemHash(s.getItem(), s.getMetadata());
        PlayerKnowledge k = KnowledgeCap.get(p);
        return k.objectsScanned.contains("@" + h) || k.objectsScanned.contains("#" + h);
    }

    // ---- aspects of a scan ----

    public static AspectList generateEntityAspects(Entity entity) {
        if (entity instanceof EntityPlayer pl) {
            AspectList tags = new AspectList();
            tags.add(Aspect.MAN, 4);
            String n = pl.getName();
            if (n.equalsIgnoreCase("azanor")) tags.add(Aspect.ELDRITCH, 20);
            else if (n.equalsIgnoreCase("direwolf20")) tags.add(Aspect.BEAST, 20);
            else if (n.equalsIgnoreCase("pahimar")) tags.add(Aspect.EXCHANGE, 20);
            else {
                Random rand = new Random(("player_" + n).hashCode());
                Aspect[] posa = Aspect.aspects.values().toArray(new Aspect[0]);
                for (int i = 0; i < 3; i++) tags.add(posa[rand.nextInt(posa.length)], 4);
            }
            return tags;
        }
        String key = entityKey(entity);
        AspectList tags = null;
        NBTTagCompound tc = null;
        for (ThaumcraftApi.EntityTags et : ThaumcraftApi.scanEntities) {
            if (!nameMatches(et, key)) continue;
            if (et.nbts != null && et.nbts.length != 0) {
                if (tc == null) tc = entityNBT(entity);
                if (!nbtMatches(tc, et.nbts)) continue;
            }
            tags = et.aspects;
        }
        return tags;
    }

    private static ItemStack stackOf(ScanResult scan) {
        Item item = Item.getItemById(scan.id);
        int[] group = ThaumcraftApi.groupedObjectTags.get(Arrays.asList(item, scan.meta));
        if (group != null) scan.meta = group[0];
        return new ItemStack(item, 1, scan.meta);
    }

    private static ItemStack itemOf(EntityItem ei) {
        ItemStack t = ei.getItem().copy();
        t.setCount(1);
        int[] group = ThaumcraftApi.groupedObjectTags.get(Arrays.asList(t.getItem(), t.getMetadata()));
        if (group != null) t.setItemDamage(group[0]);
        return t;
    }

    public static AspectList getScanAspects(ScanResult scan, World world) {
        if (scan.type == 1) return AspectGenerator.getAspects(stackOf(scan));
        if (scan.type == 2) {
            if (scan.entity instanceof EntityItem ei && !ei.getItem().isEmpty()) return AspectGenerator.getAspects(itemOf(ei));
            return generateEntityAspects(scan.entity);
        }
        if (scan.type == 3 && scan.phenomena.startsWith("NODE")) return nodeAspects.apply(world, scan.phenomena.substring(4));
        return new AspectList();
    }

    // ---- validity ----

    private static boolean has(Set<String> set, String prefix, Object key) {
        return set.contains(prefix + key);
    }

    private static boolean scanned(EntityPlayer player, ScanResult scan, String prefix) {
        PlayerKnowledge k = KnowledgeCap.get(player);
        if (scan.type == 1) {
            ItemStack s = stackOf(scan);
            return has(k.objectsScanned, prefix, generateItemHash(s.getItem(), s.getMetadata()));
        }
        if (scan.type == 2) {
            if (scan.entity instanceof EntityItem ei) {
                ItemStack t = itemOf(ei);
                return has(k.objectsScanned, prefix, generateItemHash(t.getItem(), t.getMetadata()));
            }
            return has(k.entitiesScanned, prefix, generateEntityHash(scan.entity));
        }
        return scan.type == 3 && has(k.phenomenaScanned, prefix, scan.phenomena);
    }

    public static boolean isValidScanTarget(EntityPlayer player, ScanResult scan, String prefix) {
        if (scan == null) return false;
        if (prefix.equals("@") && !isValidScanTarget(player, scan, "#")) return false;
        return !scanned(player, scan, prefix);
    }

    public static boolean hasBeenScanned(EntityPlayer player, ScanResult scan) {
        return scanned(player, scan, "@") || scanned(player, scan, "#");
    }

    /**
     * Runs on both sides like TC4 (the client predicts, the server decides). Server side marks the object scanned
     * (synced to the client) and adds the aspects.
     */
    public static boolean completeScan(EntityPlayer player, ScanResult scan, String prefix) {
        AspectList aspects = null;
        boolean ret = false;
        boolean scannedByThaumometer = prefix.equals("#") && !isValidScanTarget(player, scan, "@");
        Object clue = null;
        boolean server = !player.world.isRemote;
        if (scan.type == 1) {
            ItemStack s = stackOf(scan);
            aspects = AspectGenerator.getAspects(s);
            if (validScan(aspects, player)) {
                clue = s;
                if (server) Knowledge.addScanned(player, MsgKnowledgeUpdate.SCAN_OBJECT, prefix + generateItemHash(s.getItem(), s.getMetadata()));
                ret = true;
            }
        } else if (scan.type == 2) {
            if (scan.entity instanceof EntityItem ei) {
                ItemStack t = itemOf(ei);
                aspects = AspectGenerator.getAspects(t);
                if (validScan(aspects, player)) {
                    clue = ei.getItem();
                    if (server) Knowledge.addScanned(player, MsgKnowledgeUpdate.SCAN_OBJECT, prefix + generateItemHash(t.getItem(), t.getMetadata()));
                    ret = true;
                }
            } else {
                aspects = generateEntityAspects(scan.entity);
                if (validScan(aspects, player)) {
                    clue = EntityList.getEntityString(scan.entity);
                    if (server) Knowledge.addScanned(player, MsgKnowledgeUpdate.SCAN_ENTITY, prefix + generateEntityHash(scan.entity));
                    ret = true;
                }
            }
        } else if (scan.type == 3 && scan.phenomena.startsWith("NODE")) {
            aspects = nodeAspects.apply(player.world, scan.phenomena.substring(4));
            if (validScan(aspects, player)) {
                if (server) Knowledge.addScanned(player, MsgKnowledgeUpdate.SCAN_PHENOMENA, prefix + scan.phenomena);
                ret = true;
            }
        }
        if (server && ret && aspects != null) {
            PlayerKnowledge rp = KnowledgeCap.get(player);
            AspectList aspectsFinal = new AspectList();
            for (Aspect aspect : aspects.getAspects()) {
                if (!rp.hasDiscoveredParentAspects(aspect)) continue;
                int amt = aspects.getAmount(aspect);
                if (scannedByThaumometer) amt = 0;
                if (prefix.equals("#")) amt++;
                int a = checkAndSyncAspectKnowledge(player, aspect, amt);
                if (a > 0) aspectsFinal.merge(aspect, a);
            }
            if (clue != null) clueHook.create(player.world, player, clue, aspectsFinal);
        }
        return ret;
    }

    public static int checkAndSyncAspectKnowledge(EntityPlayer player, Aspect aspect, int amount) {
        PlayerKnowledge rp = KnowledgeCap.get(player);
        int save = 0;
        if (!rp.hasDiscoveredAspect(aspect)) {
            Knowledge.addDiscoveredAspect(player, aspect);
            amount += 2;
            save = amount;
        }
        if (rp.getAspectPool(aspect) >= TC4Config.aspectTotalCap) amount = (int) Math.sqrt(amount);
        if (amount > 1 && rp.getAspectPool(aspect) >= TC4Config.aspectTotalCap * 1.25F) amount = 1;
        if (Knowledge.addAspectPool(player, aspect, (short) amount)) save = amount;
        if (save > 0) aspectHook.complete(player, aspect, rp.getAspectPool(aspect));
        return save;
    }

    public static boolean validScan(AspectList aspects, EntityPlayer player) {
        PlayerKnowledge rp = KnowledgeCap.get(player);
        if (aspects != null && aspects.size() > 0) {
            for (Aspect aspect : aspects.getAspects()) {
                if (aspect != null && !aspect.isPrimal() && !rp.hasDiscoveredParentAspects(aspect)) {
                    if (player.world.isRemote) {
                        for (Aspect parent : aspect.getComponents()) {
                            if (!rp.hasDiscoveredAspect(parent)) {
                                notifier.accept(net.minecraft.util.text.translation.I18n.translateToLocalFormatted("tc.discoveryerror",
                                        net.minecraft.util.text.translation.I18n.translateToLocal("tc.aspect.help." + parent.getTag())));
                                break;
                            }
                        }
                    }
                    return false;
                }
            }
            return true;
        }
        if (player.world.isRemote) notifier.accept(net.minecraft.util.text.translation.I18n.translateToLocal("tc.unknownobject"));
        return false;
    }
}
