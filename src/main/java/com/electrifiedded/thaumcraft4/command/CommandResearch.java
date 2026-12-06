package com.electrifiedded.thaumcraft4.command;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.PlayerKnowledge;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

/**
 * /tc4research &lt;player&gt; show | give &lt;key&gt; | aspect &lt;tag&gt; &lt;amount&gt; | warp &lt;perm|sticky|temp&gt; &lt;amount&gt; | reset.
 * give  * "give all" arrives with the research list (stage 5.7).lt;key * "give all" arrives with the research list (stage 5.7).gt; = TC4 recursive give (parents/siblings too), give all, aspect all, list, reset re-grants auto-unlock research.
 */
public class CommandResearch extends CommandBase {
    @Override public String getName() { return "tc4research"; }
    @Override public String getUsage(ICommandSender s) { return "/tc4research <player> show|give <key|all>|aspect <tag|all> <n>|warp <perm|sticky|temp> <n>|scan <item> [meta]|scanblock <x> <y> <z>|scanentity <selector>|buy <key>|book <key> [page]|table x y z make|note <key>|place q r tag|erase q r|combine a b|solve|open|show|take|clue item <id> [meta]|entity <name>|aspect <tag>|wand <cap> <rod> [sceptre]|wand test|wand info|reset; /tc4research - list|stats = research registry check (player \"fake\" = FakePlayer for tests)"; }
    @Override public int getRequiredPermissionLevel() { return 2; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 2) throw new CommandException(getUsage(sender));
        if ("list".equals(args[1])) {
            StringBuilder b = new StringBuilder();
            for (com.electrifiedded.thaumcraft4.api.research.ResearchCategoryList cat : com.electrifiedded.thaumcraft4.api.research.ResearchCategories.researchCategories.values())
                for (String k : cat.research.keySet()) b.append(k).append(' ');
            sender.sendMessage(new net.minecraft.util.text.TextComponentString(b.toString().trim()));
            return;
        }
        if ("stats".equals(args[1])) { sender.sendMessage(new net.minecraft.util.text.TextComponentString(researchStats())); return; }
        EntityPlayerMP p = "fake".equals(args[0]) ? net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(server.getWorld(0))
                : getPlayer(server, sender, args[0]);
        String r;
        switch (args[1]) {
            case "show": {
                PlayerKnowledge k = KnowledgeCap.get(p);
                StringBuilder b = new StringBuilder();
                for (Aspect a : k.getAspectsDiscovered().getAspects()) b.append(a.getTag()).append('=').append(k.getAspectPool(a)).append(' ');
                r = p.getName() + ": research=" + k.research + " aspects=[" + b.toString().trim() + "] warp perm/sticky/temp="
                        + k.warpPerm + "/" + k.warpSticky + "/" + k.warpTemp + " scanned=" + k.objectsScanned.size() + "/"
                        + k.entitiesScanned.size() + "/" + k.phenomenaScanned.size();
                break;
            }
            case "give":
                if (args.length < 3) throw new CommandException(getUsage(sender));
                if ("all".equalsIgnoreCase(args[2])) r = "completed " + Knowledge.completeAll(p, false, true) + " research";
                else if (!Knowledge.completeRecursive(p, args[2])) throw new CommandException("Research does not exist: " + args[2]);
                else r = "completed " + args[2] + " and its requisites";
                break;
            case "aspect": {
                if (args.length < 4) throw new CommandException(getUsage(sender));
                if ("all".equalsIgnoreCase(args[2])) {
                    short n = (short) parseInt(args[3]);
                    for (Aspect x : Aspect.aspects.values()) { Knowledge.addDiscoveredAspect(p, x); Knowledge.addAspectPool(p, x, n); }
                    r = "gave " + n + " of all aspects";
                    break;
                }
                Aspect a = Aspect.getAspect(args[2]);
                if (a == null) for (Aspect x : Aspect.aspects.values()) if (x.getName().equalsIgnoreCase(args[2])) a = x;
                if (a == null) throw new CommandException("unknown aspect " + args[2]);
                Knowledge.addDiscoveredAspect(p, a);
                Knowledge.addAspectPool(p, a, (short) parseInt(args[3]));
                r = a.getTag() + " pool " + KnowledgeCap.get(p).getAspectPool(a);
                break;
            }
            case "warp": {
                if (args.length < 4) throw new CommandException(getUsage(sender));
                int type = "perm".equals(args[2]) ? 0 : "sticky".equals(args[2]) ? 1 : 2;
                Knowledge.addWarp(p, type, parseInt(args[3]));
                r = "warp total " + KnowledgeCap.get(p).getWarpTotal();
                break;
            }
            case "warpevent": { // test aid: pump the counter and roll n warp events (scheduled on the server thread)
                int n = args.length > 2 ? parseInt(args[2]) : 1;
                if (!(p instanceof net.minecraft.entity.player.EntityPlayerMP)) throw new CommandException("not a server player");
                net.minecraft.entity.player.EntityPlayerMP mp = (net.minecraft.entity.player.EntityPlayerMP) p;
                if (mp.connection == null) new net.minecraft.network.NetHandlerPlayServer(server,
                        new net.minecraft.network.NetworkManager(net.minecraft.network.EnumPacketDirection.SERVERBOUND), mp) {
                    @Override public void sendPacket(net.minecraft.network.Packet<?> pk) {}
                };
                server.addScheduledTask(() -> {
                    for (int i = 0; i < n; i++) {
                        KnowledgeCap.get(mp).warpCounter = 10000;
                        com.electrifiedded.thaumcraft4.events.WarpEvents.checkWarpEvent(mp);
                    }
                    com.electrifiedded.thaumcraft4.Thaumcraft4.LOG.info("[tc4warp] done " + n + " effects=" + mp.getActivePotionEffects() + " warp=" + KnowledgeCap.get(mp).getWarpTotal());
                });
                r = "warp events queued: " + n;
                break;
            }
            case "scan": { // test aid: mark an item as scanned (the Thaumometer comes in stage 3.8)
                if (args.length < 3) throw new CommandException(getUsage(sender));
                net.minecraft.item.Item it = getItemByText(sender, args[2]);
                int meta = args.length > 3 ? parseInt(args[3]) : 0;
                int h = com.electrifiedded.thaumcraft4.research.ScanManager.generateItemHash(it, meta);
                Knowledge.addScanned(p, com.electrifiedded.thaumcraft4.network.MsgKnowledgeUpdate.SCAN_OBJECT, "@" + h);
                r = "scanned " + args[2] + " (@" + h + ")";
                break;
            }
            case "scanblock": { // server side of a Thaumometer scan of the block at x y z
                if (args.length < 5) throw new CommandException(getUsage(sender));
                net.minecraft.util.math.BlockPos pos = parseBlockPos(sender, args, 2, false);
                net.minecraft.block.state.IBlockState st = p.world.getBlockState(pos);
                net.minecraft.item.ItemStack is = st.getBlock().getPickBlock(st, null, p.world, pos, p);
                if (is.isEmpty()) throw new CommandException("no item for block");
                com.electrifiedded.thaumcraft4.api.research.ScanResult sr = new com.electrifiedded.thaumcraft4.api.research.ScanResult(
                        (byte) 1, net.minecraft.item.Item.getIdFromItem(is.getItem()), is.getMetadata(), null, "");
                r = scanReport(p, sr, is.getDisplayName());
                break;
            }
            case "scanentity": {
                if (args.length < 3) throw new CommandException(getUsage(sender));
                net.minecraft.entity.Entity e = getEntity(server, sender, args[2]);
                r = scanReport(p, new com.electrifiedded.thaumcraft4.api.research.ScanResult((byte) 2, 0, 0, e, ""), e.getName());
                break;
            }
            case "buy": { // Thaumonomicon purchase path (MsgPlayerCompleteToServer type 0)
                if (args.length < 3) throw new CommandException(getUsage(sender));
                boolean ok = com.electrifiedded.thaumcraft4.network.MsgPlayerCompleteToServer.handle(p, args[2], (byte) 0);
                r = "buy " + args[2] + ": " + (ok ? "learned" : "refused") + ", complete=" + Knowledge.isResearchComplete(p, args[2]);
                break;
            }
            case "book": { // client test: open the research's pages
                if (args.length < 3) throw new CommandException(getUsage(sender));
                int pg = args.length > 3 ? Integer.parseInt(args[3]) : 0;
                if (!(p instanceof net.minecraft.entity.player.EntityPlayerMP mp)) throw new CommandException("needs a real player");
                com.electrifiedded.thaumcraft4.network.TC4Network.CHANNEL.sendTo(new com.electrifiedded.thaumcraft4.network.MsgOpenBook(args[2], pg), mp);
                r = "book " + args[2] + " page " + pg;
                break;
            }
            case "table": { // research table (5.5) test aid; world changes on the server thread, reply also in the log
                final EntityPlayerMP fp = p;
                server.addScheduledTask(() -> {
                    String res;
                    try { res = ResearchTableTest.run(fp, args); } catch (Exception ex) { res = "error: " + ex; }
                    com.electrifiedded.thaumcraft4.Thaumcraft4.LOG.info("[tc4table] {}", res);
                    sender.sendMessage(new TextComponentString(res));
                });
                return;
            }
            case "arcane": { // 7.1 arcane workbench test aid
                final EntityPlayerMP fp = p;
                server.addScheduledTask(() -> {
                    String res;
                    try { res = ArcaneTest.run(fp, args); } catch (Exception ex) { res = "error: " + ex; }
                    com.electrifiedded.thaumcraft4.Thaumcraft4.LOG.info("[tc4arcane] {}", res);
                    sender.sendMessage(new TextComponentString(res));
                });
                return;
            }
            case "clue": { // 5.6: ResearchManager.createClue with an item / 1.7 entity string / aspect
                if (args.length < 4) throw new CommandException("clue item <id> [meta] | entity <name> | aspect <tag>");
                Object clue = null; com.electrifiedded.thaumcraft4.api.aspects.AspectList al = null;
                if ("item".equals(args[2])) {
                    net.minecraft.item.Item it = getItemByText(sender, args[3]);
                    clue = new net.minecraft.item.ItemStack(it, 1, args.length > 4 ? parseInt(args[4]) : 0);
                } else if ("entity".equals(args[2])) clue = args[3];
                else {
                    Aspect a = Aspect.getAspect(args[3]);
                    if (a == null) throw new CommandException("unknown aspect " + args[3]);
                    al = new com.electrifiedded.thaumcraft4.api.aspects.AspectList().add(a, 1);
                }
                java.util.Set<String> before = new java.util.HashSet<>(KnowledgeCap.get(p).research);
                boolean ok = com.electrifiedded.thaumcraft4.research.ResearchClues.createClue(p.world, p, clue, al);
                java.util.List<String> gained = new java.util.ArrayList<>(KnowledgeCap.get(p).research); gained.removeAll(before);
                r = "clue " + args[2] + " " + args[3] + ": " + (ok ? "gained " + gained : "no matching hidden/lost research");
                break;
            }
            case "wand": { // 6.1: wand <cap> <rod> [sceptre] gives a full wand | wand test = vis arithmetic self-test | wand info = held wand
                if (args.length < 3) throw new CommandException(getUsage(sender));
                r = com.electrifiedded.thaumcraft4.command.WandTest.run(p, args);
                break;
            }
            case "reset":
                Knowledge.wipe(p);
                Knowledge.completeAll(p, true, true);
                r = "knowledge wiped (auto-unlock research re-granted)";
                break;
            default:
                throw new CommandException(getUsage(sender));
        }
        sender.sendMessage(new TextComponentString(r));
    }

    private static String scanReport(EntityPlayerMP p, com.electrifiedded.thaumcraft4.api.research.ScanResult sr, String name) {
        boolean valid = com.electrifiedded.thaumcraft4.research.ScanManager.isValidScanTarget(p, sr, "@");
        com.electrifiedded.thaumcraft4.api.aspects.AspectList al = com.electrifiedded.thaumcraft4.research.ScanManager.getScanAspects(sr, p.world);
        boolean done = valid && com.electrifiedded.thaumcraft4.research.ScanManager.completeScan(p, sr, "@");
        StringBuilder b = new StringBuilder();
        if (al != null) for (Aspect a : al.getAspects()) b.append(a.getTag()).append(al.getAmount(a)).append(' ');
        PlayerKnowledge k = KnowledgeCap.get(p);
        StringBuilder pool = new StringBuilder();
        for (Aspect a : k.getAspectsDiscovered().getAspects()) pool.append(a.getTag()).append('=').append(k.getAspectPool(a)).append(' ');
        return "scan " + name + ": valid=" + valid + " completed=" + done + " aspects=[" + b.toString().trim() + "] pool=[" + pool.toString().trim() + "]";
    }

    /** Registry sanity check: research per category, dangling parent/sibling keys, air icons, pages waiting for recipes. */
    static String researchStats() {
        StringBuilder b = new StringBuilder("[tc4research] stats:");
        int total = 0, dangling = 0, airIcons = 0, missingPages = 0;
        StringBuilder bad = new StringBuilder();
        for (java.util.Map.Entry<String, com.electrifiedded.thaumcraft4.api.research.ResearchCategoryList> e
                : com.electrifiedded.thaumcraft4.api.research.ResearchCategories.researchCategories.entrySet()) {
            b.append(' ').append(e.getKey()).append('=').append(e.getValue().research.size());
            for (com.electrifiedded.thaumcraft4.api.research.ResearchItem ri : e.getValue().research.values()) {
                total++;
                for (String[] arr : new String[][]{ri.parents, ri.parentsHidden, ri.siblings})
                    if (arr != null) for (String k : arr)
                        if (com.electrifiedded.thaumcraft4.api.research.ResearchCategories.getResearch(k) == null) { dangling++; bad.append(' ').append(ri.key).append("->").append(k); }
                if (ri.icon_resource == null && (ri.icon_item == null || ri.icon_item.isEmpty())) airIcons++;
                if (ri.getPages() != null) for (com.electrifiedded.thaumcraft4.api.research.ResearchPage pg : ri.getPages()) if (pg.isMissingRecipe()) missingPages++;
            }
        }
        b.append(" | total=").append(total).append(" dangling=").append(dangling).append(bad)
         .append(" airIcons=").append(airIcons).append(" pagesWithoutRecipe=").append(missingPages);
        com.electrifiedded.thaumcraft4.Thaumcraft4.LOG.info(b.toString());
        return b.toString();
    }
}
